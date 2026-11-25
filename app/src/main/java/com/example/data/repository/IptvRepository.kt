package com.example.data.repository

import android.net.Uri
import com.example.data.local.CachedCategoryEntity
import com.example.data.local.CachedChannelEntity
import com.example.data.local.FavoriteEntity
import com.example.data.local.HiddenCategoryEntity
import com.example.data.local.IptvDao
import com.example.data.local.LockedCategoryEntity
import com.example.data.local.UserPreferencesRepository
import com.example.data.local.UserSettings
import com.example.data.local.WatchHistoryEntity
import com.example.data.remote.NetworkModule
import com.example.data.remote.XtreamApiService
import com.example.data.remote.XtreamParser
import com.example.domain.model.AccountDetails
import com.example.domain.model.CategoryItem
import com.example.domain.model.ChannelItem
import com.example.domain.model.EpgProgram
import com.example.domain.model.MediaContentType
import com.example.domain.model.SeriesInfoDetail
import com.example.domain.model.ServerCredentials
import com.example.domain.model.VodInfoDetail
import com.example.domain.model.WatchHistoryEntry
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.UnknownHostException
import java.nio.charset.StandardCharsets

enum class LoginErrorReason {
    INVALID_URL,
    INVALID_CREDENTIALS,
    EXPIRED_OR_DISABLED,
    NETWORK_ERROR
}

sealed interface LoginResult {
    data class Success(val accountDetails: AccountDetails) : LoginResult
    data class Error(val reason: LoginErrorReason, val detail: String = "") : LoginResult
}

data class PlaybackUrlPair(
    val primaryUrl: String,
    val fallbackUrl: String
)

class IptvRepository(
    private val api: XtreamApiService,
    private val dao: IptvDao,
    private val prefs: UserPreferencesRepository
) {
    @Volatile
    private var preferredUserAgent: String = NetworkModule.IPTV_USER_AGENT

    val settingsFlow: Flow<UserSettings> = prefs.settingsFlow

    fun serverKeyFor(credentials: ServerCredentials): String {
        return NetworkModule.buildServerKey(credentials.hostUrl, credentials.username)
    }

    suspend fun loginAndSync(rawCredentials: ServerCredentials): LoginResult = withContext(Dispatchers.IO) {
        val normalizedHost = NetworkModule.normalizeHostUrl(rawCredentials.hostUrl)
        val username = rawCredentials.username.trim()
        val password = rawCredentials.password.trim()
        val profileName = rawCredentials.profileName.trim().ifBlank { normalizedHost }

        if (normalizedHost.isBlank() || (!normalizedHost.startsWith("http://") && !normalizedHost.startsWith("https://"))) {
            return@withContext LoginResult.Error(LoginErrorReason.INVALID_URL)
        }

        val candidates = buildCandidateHosts(normalizedHost, null)
        var lastErrorCode: Int? = null
        var lastErrorMsg = ""
        var unknownHostCount = 0

        for (candidateHost in candidates) {
            val url = NetworkModule.buildPlayerApiUrl(candidateHost)
            val authResult = fetchAuthWithUaFallback(
                url = url,
                params = mapOf("username" to username, "password" to password)
            )
            when (authResult) {
                is AuthFetchResult.SuccessJson -> {
                    val details = XtreamParser.parseAuthResponse(authResult.json)
                    if (details.auth != 1) {
                        return@withContext LoginResult.Error(LoginErrorReason.INVALID_CREDENTIALS)
                    }
                    if (details.status.isNotBlank() && !details.status.equals("Active", ignoreCase = true)) {
                        return@withContext LoginResult.Error(LoginErrorReason.EXPIRED_OR_DISABLED, details.status)
                    }

                    val initialCredentials = ServerCredentials(
                        profileName = profileName,
                        hostUrl = candidateHost,
                        username = username,
                        password = password
                    )
                    val syncOutcome = syncAllContentInternal(initialCredentials, details)
                    if (syncOutcome.validResponses == 0) {
                        return@withContext LoginResult.Error(
                            LoginErrorReason.NETWORK_ERROR,
                            syncOutcome.lastDetail.ifBlank { "No categories or channels returned" }
                        )
                    }

                    val finalCredentials = initialCredentials.copy(hostUrl = syncOutcome.effectiveHostUrl)
                    prefs.saveSession(finalCredentials, details)
                    prefs.setLastContentUpdate(System.currentTimeMillis())
                    return@withContext LoginResult.Success(details)
                }
                is AuthFetchResult.HttpFailure -> {
                    if (authResult.code == 401 || authResult.code == 404) {
                        return@withContext LoginResult.Error(
                            LoginErrorReason.INVALID_CREDENTIALS,
                            "HTTP ${authResult.code}"
                        )
                    }
                    lastErrorCode = authResult.code
                    lastErrorMsg = "HTTP ${authResult.code}"
                }
                is AuthFetchResult.NetworkFailure -> {
                    if (authResult.isUnknownHost) unknownHostCount++
                    lastErrorMsg = authResult.message
                }
            }
        }

        if (unknownHostCount == candidates.size) {
            LoginResult.Error(LoginErrorReason.INVALID_URL, lastErrorMsg)
        } else {
            LoginResult.Error(
                LoginErrorReason.NETWORK_ERROR,
                lastErrorMsg.ifBlank { lastErrorCode?.let { "HTTP $it" }.orEmpty() }
            )
        }
    }

    suspend fun refreshSessionAndContent(): Result<Unit> = withContext(Dispatchers.IO) {
        val current = prefs.settingsFlow.first()
        if (!current.isLoggedIn || current.credentials.hostUrl.isBlank()) {
            return@withContext Result.failure(IllegalStateException("Not logged in"))
        }
        try {
            var details = current.accountDetails
            val url = NetworkModule.buildPlayerApiUrl(current.credentials.hostUrl)
            val authRes = fetchAuthWithUaFallback(
                url = url,
                params = mapOf(
                    "username" to current.credentials.username,
                    "password" to current.credentials.password
                )
            )
            if (authRes is AuthFetchResult.SuccessJson) {
                val parsed = XtreamParser.parseAuthResponse(authRes.json)
                if (parsed.auth == 1) {
                    details = parsed
                    prefs.updateAccountDetails(parsed)
                }
            }
            val syncOutcome = syncAllContentInternal(current.credentials, details)
            if (syncOutcome.validResponses > 0) {
                if (syncOutcome.effectiveHostUrl != current.credentials.hostUrl) {
                    prefs.saveSession(current.credentials.copy(hostUrl = syncOutcome.effectiveHostUrl), details)
                }
                prefs.setLastContentUpdate(System.currentTimeMillis())
                Result.success(Unit)
            } else {
                Result.failure(IllegalStateException(syncOutcome.lastDetail.ifBlank { "Sync failed" }))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun silentVerifyAccount() = withContext(Dispatchers.IO) {
        val current = prefs.settingsFlow.first()
        if (!current.isLoggedIn || current.credentials.hostUrl.isBlank()) return@withContext
        try {
            val url = NetworkModule.buildPlayerApiUrl(current.credentials.hostUrl)
            val res = fetchAuthWithUaFallback(
                url = url,
                params = mapOf(
                    "username" to current.credentials.username,
                    "password" to current.credentials.password
                )
            )
            if (res is AuthFetchResult.SuccessJson) {
                val details = XtreamParser.parseAuthResponse(res.json)
                if (details.auth == 1) {
                    prefs.updateAccountDetails(details)
                }
            }
        } catch (_: Throwable) {
            // Keep offline cache usable when server is temporarily unreachable
        }
    }

    private data class SyncOutcome(
        val effectiveHostUrl: String,
        val validResponses: Int,
        val totalItemsSaved: Int,
        val lastDetail: String
    )

    private suspend fun syncAllContentInternal(
        credentials: ServerCredentials,
        details: AccountDetails? = null
    ): SyncOutcome {
        val candidateHosts = buildCandidateHosts(credentials.hostUrl, details)
        val baseParams = mapOf(
            "username" to credentials.username,
            "password" to credentials.password
        )
        var effectiveHost = credentials.hostUrl
        var validResponses = 0
        var totalItems = 0
        var lastDetail = ""

        // Step 1: Sync LIVE sequentially across candidate hosts until Live responds validly
        var liveSynced = false
        for (host in candidateHosts) {
            val sKey = NetworkModule.buildServerKey(host, credentials.username)
            val url = NetworkModule.buildPlayerApiUrl(host)
            val liveStats = syncTypeSequential(
                serverKey = sKey,
                url = url,
                baseParams = baseParams,
                type = MediaContentType.LIVE,
                catsAction = "get_live_categories",
                itemsAction = "get_live_streams"
            )
            if (liveStats.validResponses > 0) {
                effectiveHost = host
                validResponses += liveStats.validResponses
                totalItems += liveStats.itemsSaved
                liveSynced = true
                break
            } else if (liveStats.lastDetail.isNotBlank()) {
                lastDetail = liveStats.lastDetail
            }
        }

        // If working host differed from original credentials.hostUrl, keep consistent serverKey
        val activeServerKey = NetworkModule.buildServerKey(effectiveHost, credentials.username)
        val activeUrl = NetworkModule.buildPlayerApiUrl(effectiveHost)

        // Step 2: Sync VOD sequentially (avoid flooding Cloudflare/Xtream with 6 parallel calls)
        val vodStats = syncTypeSequential(
            serverKey = activeServerKey,
            url = activeUrl,
            baseParams = baseParams,
            type = MediaContentType.VOD,
            catsAction = "get_vod_categories",
            itemsAction = "get_vod_streams"
        )
        validResponses += vodStats.validResponses
        totalItems += vodStats.itemsSaved
        if (!liveSynced && vodStats.lastDetail.isNotBlank()) lastDetail = vodStats.lastDetail

        // Step 3: Sync SERIES sequentially
        val seriesStats = syncTypeSequential(
            serverKey = activeServerKey,
            url = activeUrl,
            baseParams = baseParams,
            type = MediaContentType.SERIES,
            catsAction = "get_series_categories",
            itemsAction = "get_series"
        )
        validResponses += seriesStats.validResponses
        totalItems += seriesStats.itemsSaved
        if (!liveSynced && seriesStats.lastDetail.isNotBlank()) lastDetail = seriesStats.lastDetail

        return SyncOutcome(
            effectiveHostUrl = effectiveHost,
            validResponses = validResponses,
            totalItemsSaved = totalItems,
            lastDetail = lastDetail
        )
    }

    private data class TypeSyncStats(
        val validResponses: Int,
        val itemsSaved: Int,
        val lastDetail: String
    )

    private suspend fun syncTypeSequential(
        serverKey: String,
        url: String,
        baseParams: Map<String, String>,
        type: MediaContentType,
        catsAction: String,
        itemsAction: String
    ): TypeSyncStats {
        var valid = 0
        var savedCount = 0
        var lastDetail = ""

        val catsFetch = fetchCategoriesWithFallback(url, baseParams + ("action" to catsAction), type)
        if (catsFetch.items != null) {
            valid++
            val catEntities = catsFetch.items.mapIndexed { idx, c ->
                CachedCategoryEntity(
                    compositeKey = "${serverKey}_${type.name}_${c.categoryId}",
                    serverKey = serverKey,
                    contentType = type.name,
                    categoryId = c.categoryId,
                    categoryName = c.categoryName,
                    sortOrder = idx
                )
            }
            dao.replaceCategories(serverKey, type.name, catEntities)
        } else if (catsFetch.detail.isNotBlank()) {
            lastDetail = catsFetch.detail
        }

        val itemsFetch = fetchStreamsWithFallback(url, baseParams + ("action" to itemsAction), type)
        if (itemsFetch.items != null) {
            valid++
            savedCount = itemsFetch.items.size
            val itemEntities = itemsFetch.items.map { ch ->
                CachedChannelEntity(
                    compositeKey = "${serverKey}_${type.name}_${ch.id}",
                    serverKey = serverKey,
                    contentType = type.name,
                    itemId = ch.id,
                    name = ch.name,
                    icon = ch.icon,
                    categoryId = ch.categoryId,
                    streamNumber = ch.streamNumber,
                    directSource = ch.directSource,
                    containerExtension = ch.containerExtension,
                    rating = ch.rating,
                    epgChannelId = ch.epgChannelId,
                    hasArchive = ch.hasArchive,
                    addedTimestamp = ch.addedTimestamp
                )
            }
            dao.replaceChannels(serverKey, type.name, itemEntities)
        } else if (itemsFetch.detail.isNotBlank()) {
            lastDetail = itemsFetch.detail
        }

        return TypeSyncStats(validResponses = valid, itemsSaved = savedCount, lastDetail = lastDetail)
    }

    suspend fun ensureContentTypeSyncedIfEmpty(type: MediaContentType) = withContext(Dispatchers.IO) {
        val current = prefs.settingsFlow.first()
        if (!current.isLoggedIn || current.credentials.hostUrl.isBlank()) return@withContext
        val sKey = serverKeyFor(current.credentials)
        if (dao.getChannelCount(sKey, type.name) > 0) return@withContext

        val baseParams = mapOf(
            "username" to current.credentials.username,
            "password" to current.credentials.password
        )
        val (catsAction, itemsAction) = when (type) {
            MediaContentType.LIVE -> "get_live_categories" to "get_live_streams"
            MediaContentType.VOD -> "get_vod_categories" to "get_vod_streams"
            MediaContentType.SERIES -> "get_series_categories" to "get_series"
        }

        val candidates = buildCandidateHosts(current.credentials.hostUrl, current.accountDetails)
        for (host in candidates) {
            val hostKey = NetworkModule.buildServerKey(host, current.credentials.username)
            val url = NetworkModule.buildPlayerApiUrl(host)
            val stats = syncTypeSequential(hostKey, url, baseParams, type, catsAction, itemsAction)
            if (stats.validResponses > 0) {
                if (host != current.credentials.hostUrl) {
                    prefs.saveSession(current.credentials.copy(hostUrl = host), current.accountDetails)
                }
                break
            }
        }
    }

    suspend fun ensureAllContentSyncedIfEmpty() = withContext(Dispatchers.IO) {
        val current = prefs.settingsFlow.first()
        if (!current.isLoggedIn || current.credentials.hostUrl.isBlank()) return@withContext
        val sKey = serverKeyFor(current.credentials)
        val liveCount = dao.getChannelCount(sKey, MediaContentType.LIVE.name)
        val vodCount = dao.getChannelCount(sKey, MediaContentType.VOD.name)
        val seriesCount = dao.getChannelCount(sKey, MediaContentType.SERIES.name)
        if (liveCount == 0 && vodCount == 0 && seriesCount == 0) {
            val outcome = syncAllContentInternal(current.credentials, current.accountDetails)
            if (outcome.validResponses > 0) {
                if (outcome.effectiveHostUrl != current.credentials.hostUrl) {
                    prefs.saveSession(
                        current.credentials.copy(hostUrl = outcome.effectiveHostUrl),
                        current.accountDetails
                    )
                }
                prefs.setLastContentUpdate(System.currentTimeMillis())
            }
        }
    }

    private sealed interface AuthFetchResult {
        data class SuccessJson(val json: String) : AuthFetchResult
        data class HttpFailure(val code: Int) : AuthFetchResult
        data class NetworkFailure(val message: String, val isUnknownHost: Boolean) : AuthFetchResult
    }

    private suspend fun fetchAuthWithUaFallback(
        url: String,
        params: Map<String, String>
    ): AuthFetchResult {
        val uas = buildUserAgentTryList()
        var lastResult: AuthFetchResult = AuthFetchResult.NetworkFailure("Connection failed", false)
        for ((index, ua) in uas.withIndex()) {
            try {
                val res = api.callApi(url = url, params = params, userAgent = ua)
                if (res.isSuccessful) {
                    val bodyStr = res.body()?.string().orEmpty()
                    val cleaned = XtreamParser.cleanJsonStart(bodyStr)
                    if (cleaned.startsWith("{")) {
                        preferredUserAgent = ua
                        return AuthFetchResult.SuccessJson(cleaned)
                    }
                    lastResult = AuthFetchResult.HttpFailure(403)
                } else {
                    lastResult = AuthFetchResult.HttpFailure(res.code())
                    if (res.code() == 401 || res.code() == 404) {
                        return lastResult
                    }
                }
            } catch (e: UnknownHostException) {
                lastResult = AuthFetchResult.NetworkFailure(e.localizedMessage.orEmpty(), true)
            } catch (e: Throwable) {
                lastResult = AuthFetchResult.NetworkFailure(e.localizedMessage.orEmpty(), false)
            }
            if (index < uas.lastIndex) delay(250L)
        }
        return lastResult
    }

    private data class ParsedFetch<T>(
        val items: List<T>?,
        val detail: String = ""
    )

    private suspend fun fetchCategoriesWithFallback(
        url: String,
        params: Map<String, String>,
        type: MediaContentType
    ): ParsedFetch<CategoryItem> {
        val uas = buildUserAgentTryList()
        var lastDetail = ""
        for ((idx, ua) in uas.withIndex()) {
            try {
                val res = api.callApi(url = url, params = params, userAgent = ua)
                if (res.isSuccessful) {
                    val body = res.body()
                    if (body != null) {
                        val parsed = body.use { rb ->
                            BufferedReader(InputStreamReader(rb.byteStream(), StandardCharsets.UTF_8), 32 * 1024).use { reader ->
                                XtreamParser.parseCategoriesStream(reader, type)
                            }
                        }
                        if (parsed != null) {
                            preferredUserAgent = ua
                            return ParsedFetch(parsed)
                        }
                    }
                    lastDetail = "Invalid JSON response"
                } else {
                    lastDetail = "HTTP ${res.code()}"
                }
            } catch (e: Throwable) {
                lastDetail = e.localizedMessage.orEmpty()
            }
            if (idx < uas.lastIndex) delay(300L)
        }
        return ParsedFetch(null, lastDetail)
    }

    private suspend fun fetchStreamsWithFallback(
        url: String,
        params: Map<String, String>,
        type: MediaContentType
    ): ParsedFetch<ChannelItem> {
        val uas = buildUserAgentTryList()
        var lastDetail = ""
        for ((idx, ua) in uas.withIndex()) {
            try {
                val res = api.callApi(url = url, params = params, userAgent = ua)
                if (res.isSuccessful) {
                    val body = res.body()
                    if (body != null) {
                        val parsed = body.use { rb ->
                            BufferedReader(InputStreamReader(rb.byteStream(), StandardCharsets.UTF_8), 64 * 1024).use { reader ->
                                XtreamParser.parseStreamsStream(reader, type)
                            }
                        }
                        if (parsed != null) {
                            preferredUserAgent = ua
                            return ParsedFetch(parsed)
                        }
                    }
                    lastDetail = "Invalid JSON response"
                } else {
                    lastDetail = "HTTP ${res.code()}"
                }
            } catch (e: Throwable) {
                lastDetail = e.localizedMessage.orEmpty()
            }
            if (idx < uas.lastIndex) delay(300L)
        }
        return ParsedFetch(null, lastDetail)
    }

    private fun buildUserAgentTryList(): List<String> {
        return buildList {
            add(preferredUserAgent)
            if (NetworkModule.IPTV_USER_AGENT != preferredUserAgent) {
                add(NetworkModule.IPTV_USER_AGENT)
            }
            NetworkModule.FALLBACK_USER_AGENTS.forEach { ua ->
                if (!contains(ua)) add(ua)
            }
        }
    }

    private fun buildCandidateHosts(
        primaryHost: String,
        details: AccountDetails?
    ): List<String> {
        val list = LinkedHashSet<String>()
        val normalized = NetworkModule.normalizeHostUrl(primaryHost)
        if (normalized.isNotBlank()) list.add(normalized)

        val hostOnly = runCatching { Uri.parse(normalized).host.orEmpty() }.getOrDefault("")
        val currentPort = runCatching { Uri.parse(normalized).port }.getOrDefault(-1)

        if (details != null && details.serverUrl.isNotBlank()) {
            val srvHost = details.serverUrl.trim()
                .removePrefix("http://")
                .removePrefix("https://")
                .trimEnd('/')
            val proto = details.serverProtocol.trim().lowercase().ifBlank { "http" }
            val port = if (proto == "https") {
                details.httpsPort.trim().ifBlank { details.serverPort.trim() }
            } else {
                details.serverPort.trim()
            }
            if (srvHost.isNotBlank()) {
                val portSuffix = if (port.isNotBlank() && port != "80" && port != "443") ":$port" else ""
                list.add("$proto://$srvHost$portSuffix")
                if (details.serverPort.isNotBlank() && details.serverPort != "80") {
                    list.add("http://$srvHost:${details.serverPort.trim()}")
                }
                if (details.httpsPort.isNotBlank() && details.httpsPort != "443") {
                    list.add("https://$srvHost:${details.httpsPort.trim()}")
                }
                list.add("https://$srvHost")
            }
        }

        if (hostOnly.isNotBlank()) {
            if (normalized.startsWith("http://", ignoreCase = true)) {
                if (currentPort == 2095) {
                    list.add("https://$hostOnly:2096")
                }
                list.add("https://$hostOnly")
                list.add("http://$hostOnly")
            } else if (normalized.startsWith("https://", ignoreCase = true)) {
                list.add("http://$hostOnly:2095")
                list.add("http://$hostOnly")
            }
        }
        return list.toList()
    }

    private suspend fun fetchSafe(url: String, params: Map<String, String>): String? {
        for (ua in buildUserAgentTryList()) {
            try {
                val res = api.callApi(url = url, params = params, userAgent = ua)
                if (res.isSuccessful) {
                    val str = res.body()?.string()
                    if (!str.isNullOrBlank()) {
                        val cleaned = XtreamParser.cleanJsonStart(str)
                        if (cleaned.startsWith("{") || cleaned.startsWith("[")) {
                            preferredUserAgent = ua
                            return cleaned
                        }
                    }
                }
            } catch (_: Throwable) {
                // try next UA
            }
        }
        return null
    }

    fun observeCategories(serverKey: String, type: MediaContentType): Flow<List<CategoryItem>> {
        return combine(
            dao.observeCategories(serverKey, type.name),
            dao.observeLockedCategoryIds(serverKey, type.name)
        ) { cats, lockedIds ->
            val lockedSet = lockedIds.toHashSet()
            cats.map {
                CategoryItem(
                    categoryId = it.categoryId,
                    categoryName = it.categoryName,
                    type = type,
                    isLocked = lockedSet.contains(it.categoryId)
                )
            }
        }
    }

    fun observeHiddenCategoryIds(serverKey: String, type: MediaContentType): Flow<Set<String>> {
        return dao.observeHiddenCategoryIds(serverKey, type.name)
            .map { it.toHashSet() }
    }

    fun observeEnabledCategories(serverKey: String, type: MediaContentType): Flow<List<CategoryItem>> {
        return combine(
            observeCategories(serverKey, type),
            observeHiddenCategoryIds(serverKey, type)
        ) { cats, hiddenIds ->
            if (hiddenIds.isEmpty()) cats else cats.filterNot { it.categoryId in hiddenIds }
        }
    }

    fun observeChannels(serverKey: String, type: MediaContentType): Flow<List<ChannelItem>> =
        combineChannelFlow(dao.observeChannels(serverKey, type.name), serverKey, type)

    fun observeChannelsByCategory(
        serverKey: String,
        type: MediaContentType,
        categoryId: String
    ): Flow<List<ChannelItem>> =
        combineChannelFlow(dao.observeChannelsByCategory(serverKey, type.name, categoryId), serverKey, type)

    fun observeRecentChannels(serverKey: String, type: MediaContentType): Flow<List<ChannelItem>> =
        combineChannelFlow(dao.observeRecentChannels(serverKey, type.name), serverKey, type)

    fun observeChannelsLimited(serverKey: String, type: MediaContentType, limit: Int): Flow<List<ChannelItem>> =
        combineChannelFlow(dao.observeChannelsLimited(serverKey, type.name, limit), serverKey, type)

    fun searchChannelsByName(serverKey: String, type: MediaContentType, query: String): Flow<List<ChannelItem>> =
        combineChannelFlow(dao.searchChannelsByName(serverKey, type.name, query), serverKey, type)

    fun observeFavoriteItemsByType(serverKey: String, type: MediaContentType): Flow<List<ChannelItem>> {
        return dao.observeFavoritesByType(serverKey, type.name).map { favs ->
            favs.map { fav ->
                ChannelItem(
                    id = fav.itemId,
                    name = fav.name,
                    icon = fav.icon,
                    categoryId = fav.categoryId,
                    directSource = fav.directSource,
                    containerExtension = fav.containerExtension,
                    rating = fav.rating,
                    type = type,
                    isFavorite = true
                )
            }
        }.flowOn(Dispatchers.Default)
    }

    fun observePreferredLiveChannel(serverKey: String, preferredId: String): Flow<ChannelItem?> {
        return dao.observePreferredChannel(serverKey, MediaContentType.LIVE.name, preferredId).map { entity ->
            entity?.let {
                ChannelItem(
                    id = it.itemId,
                    name = it.name,
                    icon = it.icon,
                    categoryId = it.categoryId,
                    streamNumber = it.streamNumber,
                    directSource = it.directSource,
                    containerExtension = it.containerExtension,
                    rating = it.rating,
                    epgChannelId = it.epgChannelId,
                    hasArchive = it.hasArchive,
                    addedTimestamp = it.addedTimestamp,
                    type = MediaContentType.LIVE,
                    isFavorite = false
                )
            }
        }
    }

    private fun combineChannelFlow(
        source: Flow<List<CachedChannelEntity>>,
        serverKey: String,
        type: MediaContentType
    ): Flow<List<ChannelItem>> {
        return combine(
            source,
            dao.observeFavoritesByType(serverKey, type.name)
        ) { channels, favs ->
            val favIds = favs.mapTo(HashSet()) { it.itemId }
            channels.map { entity ->
                ChannelItem(
                    id = entity.itemId,
                    name = entity.name,
                    icon = entity.icon,
                    categoryId = entity.categoryId,
                    streamNumber = entity.streamNumber,
                    directSource = entity.directSource,
                    containerExtension = entity.containerExtension,
                    rating = entity.rating,
                    epgChannelId = entity.epgChannelId,
                    hasArchive = entity.hasArchive,
                    addedTimestamp = entity.addedTimestamp,
                    type = type,
                    isFavorite = favIds.contains(entity.itemId)
                )
            }
        }.flowOn(Dispatchers.Default)
    }

    fun observeChannelCount(serverKey: String, type: MediaContentType): Flow<Int> =
        dao.observeChannelCount(serverKey, type.name)

    fun observeFavorites(serverKey: String): Flow<List<ChannelItem>> {
        return dao.observeFavorites(serverKey).map { list ->
            list.map { fav ->
                val type = runCatching { MediaContentType.valueOf(fav.contentType) }
                    .getOrDefault(MediaContentType.LIVE)
                ChannelItem(
                    id = fav.itemId,
                    name = fav.name,
                    icon = fav.icon,
                    categoryId = fav.categoryId,
                    directSource = fav.directSource,
                    containerExtension = fav.containerExtension,
                    rating = fav.rating,
                    type = type,
                    isFavorite = true
                )
            }
        }
    }

    fun observeWatchHistory(serverKey: String): Flow<List<WatchHistoryEntry>> {
        return dao.observeWatchHistory(serverKey).map { list ->
            list.map {
                WatchHistoryEntry(
                    contentKey = it.compositeKey,
                    type = runCatching { MediaContentType.valueOf(it.contentType) }
                        .getOrDefault(MediaContentType.VOD),
                    id = it.itemId,
                    name = it.name,
                    icon = it.icon,
                    containerExtension = it.containerExtension,
                    directSource = it.directSource,
                    seriesId = it.seriesId,
                    seasonNum = it.seasonNum,
                    episodeNum = it.episodeNum,
                    positionMs = it.positionMs,
                    durationMs = it.durationMs,
                    updatedAt = it.updatedAt
                )
            }
        }
    }

    suspend fun toggleFavorite(serverKey: String, item: ChannelItem) = withContext(Dispatchers.IO) {
        val key = "${serverKey}_${item.type.name}_${item.id}"
        if (item.isFavorite) {
            dao.deleteFavorite(key)
        } else {
            dao.upsertFavorite(
                FavoriteEntity(
                    compositeKey = key,
                    serverKey = serverKey,
                    contentType = item.type.name,
                    itemId = item.id,
                    name = item.name,
                    icon = item.icon,
                    categoryId = item.categoryId,
                    containerExtension = item.containerExtension,
                    directSource = item.directSource,
                    rating = item.rating,
                    addedAt = System.currentTimeMillis()
                )
            )
        }
    }

    suspend fun toggleFavoriteByFields(
        serverKey: String,
        type: MediaContentType,
        id: String,
        name: String,
        icon: String,
        categoryId: String = "",
        containerExtension: String = "",
        directSource: String = "",
        rating: String = "",
        currentlyFavorite: Boolean
    ) = withContext(Dispatchers.IO) {
        val key = "${serverKey}_${type.name}_${id}"
        if (currentlyFavorite) {
            dao.deleteFavorite(key)
        } else {
            dao.upsertFavorite(
                FavoriteEntity(
                    compositeKey = key,
                    serverKey = serverKey,
                    contentType = type.name,
                    itemId = id,
                    name = name,
                    icon = icon,
                    categoryId = categoryId,
                    containerExtension = containerExtension,
                    directSource = directSource,
                    rating = rating,
                    addedAt = System.currentTimeMillis()
                )
            )
        }
    }

    suspend fun toggleCategoryLock(serverKey: String, category: CategoryItem) = withContext(Dispatchers.IO) {
        val key = "${serverKey}_${category.type.name}_${category.categoryId}"
        if (category.isLocked) {
            dao.unlockCategory(key)
        } else {
            dao.lockCategory(
                LockedCategoryEntity(
                    compositeKey = key,
                    serverKey = serverKey,
                    contentType = category.type.name,
                    categoryId = category.categoryId
                )
            )
        }
    }

    suspend fun setCategoryHidden(
        serverKey: String,
        type: MediaContentType,
        categoryId: String,
        hidden: Boolean
    ) = withContext(Dispatchers.IO) {
        val key = "${serverKey}_${type.name}_$categoryId"
        if (hidden) {
            dao.hideCategory(
                HiddenCategoryEntity(
                    compositeKey = key,
                    serverKey = serverKey,
                    contentType = type.name,
                    categoryId = categoryId
                )
            )
        } else {
            dao.showCategory(key)
        }
    }

    suspend fun getShortEpg(streamId: String): List<EpgProgram> = withContext(Dispatchers.IO) {
        val settings = prefs.settingsFlow.first()
        if (!settings.isLoggedIn || settings.credentials.hostUrl.isBlank()) return@withContext emptyList()
        val url = NetworkModule.buildPlayerApiUrl(settings.credentials.hostUrl)
        val raw = fetchSafe(
            url,
            mapOf(
                "username" to settings.credentials.username,
                "password" to settings.credentials.password,
                "action" to "get_short_epg",
                "stream_id" to streamId,
                "limit" to "8"
            )
        ) ?: return@withContext emptyList()
        try {
            XtreamParser.parseShortEpg(raw, settings.timeFormat24h)
        } catch (_: Throwable) {
            emptyList()
        }
    }

    suspend fun getVodInfo(vodId: String, fallbackName: String, fallbackIcon: String): VodInfoDetail =
        withContext(Dispatchers.IO) {
            val settings = prefs.settingsFlow.first()
            val url = NetworkModule.buildPlayerApiUrl(settings.credentials.hostUrl)
            val raw = fetchSafe(
                url,
                mapOf(
                    "username" to settings.credentials.username,
                    "password" to settings.credentials.password,
                    "action" to "get_vod_info",
                    "vod_id" to vodId
                )
            )
            if (raw.isNullOrBlank()) {
                return@withContext VodInfoDetail(
                    vodId = vodId,
                    name = fallbackName,
                    cover = fallbackIcon,
                    backdrop = fallbackIcon,
                    plot = "",
                    cast = "",
                    director = "",
                    genre = "",
                    releaseDate = "",
                    duration = "",
                    rating = "",
                    youtubeTrailer = "",
                    containerExtension = "mp4",
                    directSource = ""
                )
            }
            try {
                XtreamParser.parseVodInfo(raw, vodId, fallbackName, fallbackIcon)
            } catch (_: Throwable) {
                VodInfoDetail(
                    vodId = vodId,
                    name = fallbackName,
                    cover = fallbackIcon,
                    backdrop = fallbackIcon,
                    plot = "",
                    cast = "",
                    director = "",
                    genre = "",
                    releaseDate = "",
                    duration = "",
                    rating = "",
                    youtubeTrailer = "",
                    containerExtension = "mp4",
                    directSource = ""
                )
            }
        }

    suspend fun getSeriesInfo(seriesId: String, fallbackName: String, fallbackIcon: String): SeriesInfoDetail =
        withContext(Dispatchers.IO) {
            val settings = prefs.settingsFlow.first()
            val url = NetworkModule.buildPlayerApiUrl(settings.credentials.hostUrl)
            val raw = fetchSafe(
                url,
                mapOf(
                    "username" to settings.credentials.username,
                    "password" to settings.credentials.password,
                    "action" to "get_series_info",
                    "series_id" to seriesId
                )
            )
            if (raw.isNullOrBlank()) {
                return@withContext SeriesInfoDetail(
                    seriesId = seriesId,
                    name = fallbackName,
                    cover = fallbackIcon,
                    backdrop = fallbackIcon,
                    plot = "",
                    cast = "",
                    director = "",
                    genre = "",
                    releaseDate = "",
                    rating = "",
                    episodesBySeason = emptyMap()
                )
            }
            try {
                XtreamParser.parseSeriesInfo(raw, seriesId, fallbackName, fallbackIcon)
            } catch (_: Throwable) {
                SeriesInfoDetail(
                    seriesId = seriesId,
                    name = fallbackName,
                    cover = fallbackIcon,
                    backdrop = fallbackIcon,
                    plot = "",
                    cast = "",
                    director = "",
                    genre = "",
                    releaseDate = "",
                    rating = "",
                    episodesBySeason = emptyMap()
                )
            }
        }

    fun buildPlaybackUrls(
        credentials: ServerCredentials,
        streamFormat: String,
        type: MediaContentType,
        streamId: String,
        directSource: String,
        containerExtension: String
    ): PlaybackUrlPair {
        val host = NetworkModule.normalizeHostUrl(credentials.hostUrl)
        val u = credentials.username
        val p = credentials.password
        return when (type) {
            MediaContentType.LIVE -> {
                val primaryFmt = if (streamFormat.equals("ts", ignoreCase = true)) "ts" else "m3u8"
                val altFmt = if (primaryFmt == "m3u8") "ts" else "m3u8"
                val builtPrimary = "$host/live/$u/$p/$streamId.$primaryFmt"
                val builtFallback = "$host/live/$u/$p/$streamId.$altFmt"
                if (directSource.isNotBlank()) {
                    PlaybackUrlPair(primaryUrl = directSource, fallbackUrl = builtPrimary)
                } else {
                    PlaybackUrlPair(primaryUrl = builtPrimary, fallbackUrl = builtFallback)
                }
            }
            MediaContentType.VOD -> {
                val ext = containerExtension.ifBlank { "mp4" }
                val builtPrimary = "$host/movie/$u/$p/$streamId.$ext"
                val builtFallback = "$host/movie/$u/$p/$streamId.mp4"
                if (directSource.isNotBlank()) {
                    PlaybackUrlPair(primaryUrl = directSource, fallbackUrl = builtPrimary)
                } else {
                    PlaybackUrlPair(primaryUrl = builtPrimary, fallbackUrl = builtFallback)
                }
            }
            MediaContentType.SERIES -> {
                val ext = containerExtension.ifBlank { "mp4" }
                val builtPrimary = "$host/series/$u/$p/$streamId.$ext"
                val builtFallback = "$host/series/$u/$p/$streamId.mp4"
                if (directSource.isNotBlank()) {
                    PlaybackUrlPair(primaryUrl = directSource, fallbackUrl = builtPrimary)
                } else {
                    PlaybackUrlPair(primaryUrl = builtPrimary, fallbackUrl = builtFallback)
                }
            }
        }
    }

    suspend fun getSavedPositionMs(serverKey: String, type: MediaContentType, id: String): Long =
        withContext(Dispatchers.IO) {
            val key = "${serverKey}_${type.name}_$id"
            dao.getWatchHistoryByKey(key)?.positionMs ?: 0L
        }

    suspend fun saveWatchProgress(
        serverKey: String,
        type: MediaContentType,
        id: String,
        name: String,
        icon: String,
        containerExtension: String,
        directSource: String,
        seriesId: String,
        seasonNum: Int,
        episodeNum: Int,
        positionMs: Long,
        durationMs: Long
    ) = withContext(Dispatchers.IO) {
        if (type == MediaContentType.LIVE) {
            prefs.setLastChannel(id, name, icon)
            return@withContext
        }
        val key = "${serverKey}_${type.name}_$id"
        if (durationMs > 60_000L && positionMs >= durationMs - 45_000L) {
            dao.deleteWatchHistory(key)
        } else if (positionMs > 15_000L) {
            dao.upsertWatchHistory(
                WatchHistoryEntity(
                    compositeKey = key,
                    serverKey = serverKey,
                    contentType = type.name,
                    itemId = id,
                    name = name,
                    icon = icon,
                    containerExtension = containerExtension,
                    directSource = directSource,
                    seriesId = seriesId,
                    seasonNum = seasonNum,
                    episodeNum = episodeNum,
                    positionMs = positionMs,
                    durationMs = durationMs,
                    updatedAt = System.currentTimeMillis()
                )
            )
        }
    }

    suspend fun removeWatchHistory(key: String) = withContext(Dispatchers.IO) {
        dao.deleteWatchHistory(key)
    }

    suspend fun setStreamFormat(format: String) = prefs.setStreamFormat(format)
    suspend fun setTimeFormat24h(enabled: Boolean) = prefs.setTimeFormat24h(enabled)
    suspend fun setAutoPlayLastChannel(enabled: Boolean) = prefs.setAutoPlayLastChannel(enabled)
    suspend fun setParentalEnabled(enabled: Boolean) = prefs.setParentalEnabled(enabled)
    suspend fun setParentalPin(pin: String) = prefs.setParentalPin(pin)
    suspend fun setAppLanguage(languageCode: String) = prefs.setAppLanguage(languageCode)

    suspend fun clearCacheAndRefresh(): Result<Unit> = withContext(Dispatchers.IO) {
        val current = prefs.settingsFlow.first()
        val sKey = serverKeyFor(current.credentials)
        dao.clearCachedCategories(sKey)
        dao.clearCachedChannels(sKey)
        refreshSessionAndContent()
    }

    suspend fun logout() {
        prefs.logoutKeepHost()
    }
}
