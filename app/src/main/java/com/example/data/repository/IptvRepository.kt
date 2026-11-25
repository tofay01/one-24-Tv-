package com.example.data.repository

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
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.net.UnknownHostException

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
        val credentials = ServerCredentials(
            profileName = profileName,
            hostUrl = normalizedHost,
            username = username,
            password = password
        )

        try {
            val url = NetworkModule.buildPlayerApiUrl(normalizedHost)
            val response = api.callApi(
                url = url,
                params = mapOf("username" to username, "password" to password)
            )
            if (!response.isSuccessful) {
                return@withContext LoginResult.Error(
                    reason = if (response.code() in listOf(401, 403, 404)) {
                        LoginErrorReason.INVALID_CREDENTIALS
                    } else {
                        LoginErrorReason.NETWORK_ERROR
                    },
                    detail = "HTTP ${response.code()}"
                )
            }
            val body = response.body()?.string().orEmpty()
            if (body.isBlank() || !body.trimStart().startsWith("{")) {
                return@withContext LoginResult.Error(LoginErrorReason.NETWORK_ERROR, "Invalid server response")
            }

            val details = XtreamParser.parseAuthResponse(body)
            if (details.auth != 1) {
                return@withContext LoginResult.Error(LoginErrorReason.INVALID_CREDENTIALS)
            }
            if (details.status.isNotBlank() && !details.status.equals("Active", ignoreCase = true)) {
                return@withContext LoginResult.Error(LoginErrorReason.EXPIRED_OR_DISABLED, details.status)
            }

            prefs.saveSession(credentials, details)
            syncAllContentInternal(credentials)
            LoginResult.Success(details)
        } catch (e: UnknownHostException) {
            LoginResult.Error(LoginErrorReason.INVALID_URL, e.localizedMessage.orEmpty())
        } catch (e: Exception) {
            LoginResult.Error(LoginErrorReason.NETWORK_ERROR, e.localizedMessage.orEmpty())
        }
    }

    suspend fun refreshSessionAndContent(): Result<Unit> = withContext(Dispatchers.IO) {
        val current = prefs.settingsFlow.first()
        if (!current.isLoggedIn || current.credentials.hostUrl.isBlank()) {
            return@withContext Result.failure(IllegalStateException("Not logged in"))
        }
        try {
            val url = NetworkModule.buildPlayerApiUrl(current.credentials.hostUrl)
            val authResp = api.callApi(
                url = url,
                params = mapOf(
                    "username" to current.credentials.username,
                    "password" to current.credentials.password
                )
            )
            if (authResp.isSuccessful) {
                val raw = authResp.body()?.string().orEmpty()
                if (raw.trimStart().startsWith("{")) {
                    val details = XtreamParser.parseAuthResponse(raw)
                    if (details.auth == 1) {
                        prefs.updateAccountDetails(details)
                    }
                }
            }
            syncAllContentInternal(current.credentials)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun silentVerifyAccount() = withContext(Dispatchers.IO) {
        val current = prefs.settingsFlow.first()
        if (!current.isLoggedIn || current.credentials.hostUrl.isBlank()) return@withContext
        try {
            val url = NetworkModule.buildPlayerApiUrl(current.credentials.hostUrl)
            val resp = api.callApi(
                url = url,
                params = mapOf(
                    "username" to current.credentials.username,
                    "password" to current.credentials.password
                )
            )
            if (resp.isSuccessful) {
                val raw = resp.body()?.string().orEmpty()
                if (raw.trimStart().startsWith("{")) {
                    val details = XtreamParser.parseAuthResponse(raw)
                    if (details.auth == 1) {
                        prefs.updateAccountDetails(details)
                    }
                }
            }
        } catch (_: Throwable) {
            // Keep offline cache usable when server is temporarily unreachable
        }
    }

    private suspend fun syncAllContentInternal(credentials: ServerCredentials) = coroutineScope {
        val sKey = serverKeyFor(credentials)
        val url = NetworkModule.buildPlayerApiUrl(credentials.hostUrl)
        val baseParams = mapOf(
            "username" to credentials.username,
            "password" to credentials.password
        )

        val liveCatsDef = async { fetchSafe(url, baseParams + ("action" to "get_live_categories")) }
        val liveStreamsDef = async { fetchSafe(url, baseParams + ("action" to "get_live_streams")) }
        val vodCatsDef = async { fetchSafe(url, baseParams + ("action" to "get_vod_categories")) }
        val vodStreamsDef = async { fetchSafe(url, baseParams + ("action" to "get_vod_streams")) }
        val seriesCatsDef = async { fetchSafe(url, baseParams + ("action" to "get_series_categories")) }
        val seriesListDef = async { fetchSafe(url, baseParams + ("action" to "get_series")) }

        val liveJob = launch {
            val catsJson = liveCatsDef.await()
            val streamsJson = liveStreamsDef.await()
            if (catsJson != null || streamsJson != null) {
                saveParsedType(sKey, MediaContentType.LIVE, catsJson ?: "[]", streamsJson ?: "[]")
            }
        }
        val vodJob = launch {
            val catsJson = vodCatsDef.await()
            val streamsJson = vodStreamsDef.await()
            if (catsJson != null || streamsJson != null) {
                saveParsedType(sKey, MediaContentType.VOD, catsJson ?: "[]", streamsJson ?: "[]")
            }
        }
        val seriesJob = launch {
            val catsJson = seriesCatsDef.await()
            val seriesJson = seriesListDef.await()
            if (catsJson != null || seriesJson != null) {
                saveParsedType(sKey, MediaContentType.SERIES, catsJson ?: "[]", seriesJson ?: "[]")
            }
        }

        liveJob.join()
        vodJob.join()
        seriesJob.join()

        prefs.setLastContentUpdate(System.currentTimeMillis())
    }

    suspend fun ensureContentTypeSyncedIfEmpty(type: MediaContentType) = withContext(Dispatchers.IO) {
        val current = prefs.settingsFlow.first()
        if (!current.isLoggedIn || current.credentials.hostUrl.isBlank()) return@withContext
        val sKey = serverKeyFor(current.credentials)
        if (dao.getChannelCount(sKey, type.name) > 0) return@withContext

        val url = NetworkModule.buildPlayerApiUrl(current.credentials.hostUrl)
        val baseParams = mapOf(
            "username" to current.credentials.username,
            "password" to current.credentials.password
        )
        val (catsAction, itemsAction) = when (type) {
            MediaContentType.LIVE -> "get_live_categories" to "get_live_streams"
            MediaContentType.VOD -> "get_vod_categories" to "get_vod_streams"
            MediaContentType.SERIES -> "get_series_categories" to "get_series"
        }
        coroutineScope {
            val catsDef = async { fetchSafe(url, baseParams + ("action" to catsAction)) }
            val itemsDef = async { fetchSafe(url, baseParams + ("action" to itemsAction)) }
            val catsJson = catsDef.await()
            val itemsJson = itemsDef.await()
            if (catsJson != null || itemsJson != null) {
                saveParsedType(sKey, type, catsJson ?: "[]", itemsJson ?: "[]")
            }
        }
    }

    private suspend fun fetchSafe(url: String, params: Map<String, String>): String? {
        return try {
            val res = api.callApi(url, params)
            if (res.isSuccessful) res.body()?.string() else null
        } catch (_: Throwable) {
            null
        }
    }

    private suspend fun saveParsedType(
        serverKey: String,
        type: MediaContentType,
        categoriesJson: String,
        itemsJson: String
    ) {
        val cats = XtreamParser.parseCategories(categoriesJson, type)
        val items = when (type) {
            MediaContentType.LIVE -> XtreamParser.parseLiveStreams(itemsJson)
            MediaContentType.VOD -> XtreamParser.parseVodStreams(itemsJson)
            MediaContentType.SERIES -> XtreamParser.parseSeriesList(itemsJson)
        }
        val catEntities = cats.mapIndexed { idx, c ->
            CachedCategoryEntity(
                compositeKey = "${serverKey}_${type.name}_${c.categoryId}",
                serverKey = serverKey,
                contentType = type.name,
                categoryId = c.categoryId,
                categoryName = c.categoryName,
                sortOrder = idx
            )
        }
        val itemEntities = items.map { ch ->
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
        dao.replaceContent(serverKey, type.name, catEntities, itemEntities)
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
