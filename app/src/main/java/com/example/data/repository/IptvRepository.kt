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
import com.example.data.remote.TitlePosterResolver
import com.example.data.remote.XtreamApiService
import com.example.data.remote.XtreamParser
import com.example.domain.model.AccountDetails
import com.example.domain.model.CategoryItem
import com.example.domain.model.ChannelItem
import com.example.domain.model.DeviceBindingCheckResult
import com.example.domain.model.EpgProgram
import com.example.domain.model.MediaContentType
import com.example.domain.model.SeriesInfoDetail
import com.example.domain.model.ServerCredentials
import com.example.domain.model.VodInfoDetail
import com.example.domain.model.WatchHistoryEntry
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.sync.withPermit
import kotlinx.coroutines.withContext
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.UnknownHostException
import java.nio.charset.StandardCharsets
import java.util.concurrent.ConcurrentHashMap

private const val SESSION_IDLE_REVERIFY_MS = 300_000L
private const val CURRENT_POSTER_CACHE_VERSION = 5

class SubscriptionExpiredException : IllegalStateException("Subscription expired")
class DeviceBoundElsewhereException : IllegalStateException("Account bound to another device")

enum class LoginErrorReason {
    INVALID_URL,
    INVALID_CREDENTIALS,
    EXPIRED_OR_DISABLED,
    DEVICE_BOUND_OTHER,
    GOOGLE_SIGN_IN_REQUIRED,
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
    private val prefs: UserPreferencesRepository,
    private val deviceLockManager: DeviceLockManager? = null
) {
    @Volatile
    private var preferredUserAgent: String = NetworkModule.IPTV_USER_AGENT
        set(value) {
            field = value
            NetworkModule.activeUserAgent = value
        }

    @Volatile
    var latestSettings: UserSettings? = null
        private set

    @Volatile
    var lastVerifiedAtMs: Long = 0L
        private set

    private val sessionRefreshMutex = Mutex()
    private val posterMigrationMutex = Mutex()
    private val posterEnrichSemaphore = Semaphore(10)
    private val attemptedFallbackSignatureKeys = ConcurrentHashMap.newKeySet<String>()
    private val inFlightPosterEnrichKeys = ConcurrentHashMap.newKeySet<String>()
    private val titleLookupAttemptedKeys = ConcurrentHashMap.newKeySet<String>()
    private val failedPosterUrlsByKey = ConcurrentHashMap<String, MutableSet<String>>()
    private val discoveredPosterCandidatesByKey = ConcurrentHashMap<String, List<String>>()
    private val shortEpgCache = ConcurrentHashMap<String, Pair<Long, List<EpgProgram>>>()

    private val _subscriptionExpiredNotice = MutableStateFlow(false)
    val subscriptionExpiredNotice: StateFlow<Boolean> = _subscriptionExpiredNotice.asStateFlow()

    private val _deviceMismatchNotice = MutableStateFlow(false)
    val deviceMismatchNotice: StateFlow<Boolean> = _deviceMismatchNotice.asStateFlow()

    fun consumeSubscriptionExpiredNotice() {
        _subscriptionExpiredNotice.value = false
    }

    fun consumeDeviceMismatchNotice() {
        _deviceMismatchNotice.value = false
    }

    fun isSubscriptionExpired(
        details: AccountDetails,
        nowEpochSeconds: Long = System.currentTimeMillis() / 1000L
    ): Boolean {
        val statusLower = details.status.trim().lowercase()
        val isAllowedStatus = statusLower.isEmpty() ||
            statusLower == "active" ||
            statusLower == "trial" ||
            statusLower == "enabled" ||
            statusLower == "1"
        if (!isAllowedStatus) return true
        return details.expDateEpoch in 1L..nowEpochSeconds
    }

    private fun isRevokedOrExpiredAuthResponse(
        details: AccountDetails,
        expectedUsername: String,
        nowEpochSeconds: Long = System.currentTimeMillis() / 1000L
    ): Boolean {
        if (isSubscriptionExpired(details, nowEpochSeconds)) return true
        return details.auth == 0 && (
            details.username.equals(expectedUsername, ignoreCase = true) ||
                details.expDateEpoch > 0L ||
                details.status.isNotBlank()
            )
    }

    private suspend fun expireAndLogout() {
        logout()
        _subscriptionExpiredNotice.value = true
    }

    private suspend fun triggerDeviceMismatchLogout() {
        logout()
        _deviceMismatchNotice.value = true
    }

    suspend fun verifyActiveDeviceBinding(): Boolean {
        val lock = deviceLockManager ?: return true
        val current = prefs.settingsFlow.first()
        if (!current.isLoggedIn || current.credentials.hostUrl.isBlank() || current.credentials.username.isBlank()) {
            return true
        }
        return when (lock.verifyExistingSessionBinding(current.credentials.hostUrl, current.credentials.username)) {
            is DeviceBindingCheckResult.RejectedAnotherDevice -> {
                triggerDeviceMismatchLogout()
                false
            }
            else -> true
        }
    }

    suspend fun checkStoredSubscriptionExpired(): Boolean {
        val current = prefs.settingsFlow.first()
        if (current.isLoggedIn && isSubscriptionExpired(current.accountDetails)) {
            expireAndLogout()
            return true
        }
        return false
    }

    val settingsFlow: Flow<UserSettings> = prefs.settingsFlow
        .onEach { settings ->
            latestSettings = settings
            if (settings.credentials.hostUrl.isNotBlank()) {
                NetworkModule.activeHostUrl = NetworkModule.normalizeHostUrl(settings.credentials.hostUrl)
            }
        }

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

        val candidates = buildCandidateHosts(normalizedHost, null, null)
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
                    if (isSubscriptionExpired(details)) {
                        return@withContext LoginResult.Error(LoginErrorReason.EXPIRED_OR_DISABLED, details.status)
                    }
                    if (details.auth != 1) {
                        return@withContext LoginResult.Error(LoginErrorReason.INVALID_CREDENTIALS)
                    }

                    if (deviceLockManager != null) {
                        when (val lockRes = deviceLockManager.verifyOrClaimBinding(candidateHost, username)) {
                            DeviceBindingCheckResult.Verified -> Unit
                            DeviceBindingCheckResult.GoogleSignInRequired -> {
                                return@withContext LoginResult.Error(LoginErrorReason.GOOGLE_SIGN_IN_REQUIRED)
                            }
                            is DeviceBindingCheckResult.RejectedAnotherDevice -> {
                                return@withContext LoginResult.Error(
                                    LoginErrorReason.DEVICE_BOUND_OTHER,
                                    lockRes.boundMacHint.orEmpty()
                                )
                            }
                            is DeviceBindingCheckResult.TransientFailure -> {
                                return@withContext LoginResult.Error(
                                    LoginErrorReason.NETWORK_ERROR,
                                    lockRes.message
                                )
                            }
                        }
                    }

                    val initialCredentials = ServerCredentials(
                        profileName = profileName,
                        hostUrl = candidateHost,
                        username = username,
                        password = password
                    )
                    val syncOutcome = syncAllContentInternal(
                        credentials = initialCredentials,
                        details = details,
                        redirectedHost = authResult.redirectedHost
                    )
                    if (syncOutcome.validResponses == 0 || syncOutcome.totalItemsSaved == 0) {
                        return@withContext LoginResult.Error(
                            LoginErrorReason.NETWORK_ERROR,
                            syncOutcome.lastDetail.ifBlank { "No categories or channels returned" }
                        )
                    }

                    val finalCredentials = initialCredentials.copy(hostUrl = syncOutcome.effectiveHostUrl)
                    NetworkModule.activeHostUrl = finalCredentials.hostUrl
                    prefs.saveSession(finalCredentials, details)
                    prefs.setLastContentUpdate(System.currentTimeMillis())
                    prefs.setPosterCacheVersion(CURRENT_POSTER_CACHE_VERSION)
                    lastVerifiedAtMs = System.currentTimeMillis()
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

        // Last-resort M3U get.php fallback when player_api.php auth is blocked (e.g. 403)
        if (unknownHostCount < candidates.size && lastErrorCode != 401 && lastErrorCode != 404) {
            val baseParams = mapOf("username" to username, "password" to password)
            val primarySKey = NetworkModule.buildServerKey(candidates.first(), username)
            val m3uFallback = trySyncFromM3uFallback(
                serverKey = primarySKey,
                candidateHosts = candidates,
                baseParams = baseParams
            )
            if (m3uFallback != null && m3uFallback.itemsSaved > 0) {
                if (deviceLockManager != null) {
                    when (val lockRes = deviceLockManager.verifyOrClaimBinding(m3uFallback.hostUrl, username)) {
                        DeviceBindingCheckResult.Verified -> Unit
                        DeviceBindingCheckResult.GoogleSignInRequired -> {
                            return@withContext LoginResult.Error(LoginErrorReason.GOOGLE_SIGN_IN_REQUIRED)
                        }
                        is DeviceBindingCheckResult.RejectedAnotherDevice -> {
                            return@withContext LoginResult.Error(
                                LoginErrorReason.DEVICE_BOUND_OTHER,
                                lockRes.boundMacHint.orEmpty()
                            )
                        }
                        is DeviceBindingCheckResult.TransientFailure -> {
                            return@withContext LoginResult.Error(
                                LoginErrorReason.NETWORK_ERROR,
                                lockRes.message
                            )
                        }
                    }
                }
                val activeCreds = ServerCredentials(
                    profileName = profileName,
                    hostUrl = m3uFallback.hostUrl,
                    username = username,
                    password = password
                )
                val targetSKey = NetworkModule.buildServerKey(m3uFallback.hostUrl, username)
                if (targetSKey != primarySKey) {
                    trySyncFromM3uFallback(targetSKey, listOf(m3uFallback.hostUrl), baseParams)
                }
                val fallbackDetails = AccountDetails(
                    username = username,
                    status = "Active",
                    auth = 1
                )
                NetworkModule.activeHostUrl = activeCreds.hostUrl
                prefs.saveSession(activeCreds, fallbackDetails)
                prefs.setLastContentUpdate(System.currentTimeMillis())
                prefs.setPosterCacheVersion(CURRENT_POSTER_CACHE_VERSION)
                lastVerifiedAtMs = System.currentTimeMillis()
                return@withContext LoginResult.Success(fallbackDetails)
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
        if (isSubscriptionExpired(current.accountDetails)) {
            expireAndLogout()
            return@withContext Result.failure(SubscriptionExpiredException())
        }
        if (deviceLockManager != null) {
            val lockCheck = deviceLockManager.verifyExistingSessionBinding(
                current.credentials.hostUrl,
                current.credentials.username
            )
            if (lockCheck is DeviceBindingCheckResult.RejectedAnotherDevice) {
                triggerDeviceMismatchLogout()
                return@withContext Result.failure(DeviceBoundElsewhereException())
            }
        }
        try {
            var details = current.accountDetails
            var redirectedHost: String? = null
            val url = NetworkModule.buildPlayerApiUrl(current.credentials.hostUrl)
            val authRes = fetchAuthWithUaFallback(
                url = url,
                params = mapOf(
                    "username" to current.credentials.username,
                    "password" to current.credentials.password
                )
            )
            if (authRes is AuthFetchResult.SuccessJson) {
                redirectedHost = authRes.redirectedHost
                val parsed = XtreamParser.parseAuthResponse(authRes.json)
                if (isRevokedOrExpiredAuthResponse(parsed, current.credentials.username)) {
                    expireAndLogout()
                    return@withContext Result.failure(SubscriptionExpiredException())
                }
                if (parsed.auth == 1) {
                    details = parsed
                    prefs.updateAccountDetails(parsed)
                }
            } else if (authRes is AuthFetchResult.HttpFailure && authRes.code in listOf(401, 403, 404)) {
                // Continue into syncAllContentInternal so candidateHosts & M3U fallback still run
            }
            val syncOutcome = syncAllContentInternal(current.credentials, details, redirectedHost)
            if (syncOutcome.validResponses > 0 && syncOutcome.totalItemsSaved > 0) {
                NetworkModule.activeHostUrl = syncOutcome.effectiveHostUrl
                if (syncOutcome.effectiveHostUrl != current.credentials.hostUrl) {
                    prefs.saveSession(current.credentials.copy(hostUrl = syncOutcome.effectiveHostUrl), details)
                }
                prefs.setLastContentUpdate(System.currentTimeMillis())
                prefs.setPosterCacheVersion(CURRENT_POSTER_CACHE_VERSION)
                lastVerifiedAtMs = System.currentTimeMillis()
                Result.success(Unit)
            } else {
                val fallbackMsg = if (authRes is AuthFetchResult.HttpFailure) {
                    "HTTP ${authRes.code}"
                } else {
                    "No channels, movies, or series returned"
                }
                Result.failure(IllegalStateException(syncOutcome.lastDetail.ifBlank { fallbackMsg }))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun silentVerifyAccount(forceRefresh: Boolean = false) {
        recoverPlaybackSession(forceRefresh = forceRefresh)
    }

    suspend fun recoverPlaybackSession(forceRefresh: Boolean = true): Boolean = withContext(Dispatchers.IO) {
        val cachedSettings = latestSettings
        if (cachedSettings != null && cachedSettings.isLoggedIn && isSubscriptionExpired(cachedSettings.accountDetails)) {
            expireAndLogout()
            return@withContext false
        }
        val now = System.currentTimeMillis()
        if (!forceRefresh && lastVerifiedAtMs > 0L && (now - lastVerifiedAtMs) < SESSION_IDLE_REVERIFY_MS) {
            return@withContext true
        }
        sessionRefreshMutex.withLock {
            val current = prefs.settingsFlow.first()
            if (!current.isLoggedIn || current.credentials.hostUrl.isBlank()) {
                return@withLock false
            }
            if (isSubscriptionExpired(current.accountDetails)) {
                expireAndLogout()
                return@withLock false
            }
            val recheckNow = System.currentTimeMillis()
            if (!forceRefresh && lastVerifiedAtMs > 0L && (recheckNow - lastVerifiedAtMs) < SESSION_IDLE_REVERIFY_MS) {
                return@withLock true
            }

            // On forced recovery after playback error/stall, drop half-open sockets and expired session cookies.
            // On soft pre-idle re-verification, preserve warm TCP sockets so playback starts without cold handshakes.
            if (forceRefresh) {
                NetworkModule.resetConnectionsAndCookies()
            }

            val candidates = buildCandidateHosts(
                primaryHost = current.credentials.hostUrl,
                details = current.accountDetails,
                redirectedHost = null
            )
            val params = mapOf(
                "username" to current.credentials.username,
                "password" to current.credentials.password
            )
            for (candidateHost in candidates) {
                try {
                    val url = NetworkModule.buildPlayerApiUrl(candidateHost)
                    val res = fetchAuthWithUaFallback(url = url, params = params)
                    if (res is AuthFetchResult.SuccessJson) {
                        val details = XtreamParser.parseAuthResponse(res.json)
                        if (isRevokedOrExpiredAuthResponse(details, current.credentials.username)) {
                            expireAndLogout()
                            return@withLock false
                        }
                        if (details.auth == 1) {
                            val resolvedHost = res.redirectedHost
                                ?.let { NetworkModule.normalizeHostUrl(it) }
                                ?.takeIf { it.isNotBlank() }
                                ?: candidateHost
                            if (deviceLockManager != null) {
                                val lockCheck = deviceLockManager.verifyExistingSessionBinding(
                                    resolvedHost,
                                    current.credentials.username
                                )
                                if (lockCheck is DeviceBindingCheckResult.RejectedAnotherDevice) {
                                    triggerDeviceMismatchLogout()
                                    return@withLock false
                                }
                            }
                            NetworkModule.activeHostUrl = resolvedHost
                            if (resolvedHost != current.credentials.hostUrl) {
                                prefs.saveSession(current.credentials.copy(hostUrl = resolvedHost), details)
                            } else {
                                prefs.updateAccountDetails(details)
                            }
                            lastVerifiedAtMs = System.currentTimeMillis()
                            return@withLock true
                        }
                    }
                } catch (_: Throwable) {
                    // Try next candidate host; keep offline cache usable if server is temporarily unreachable
                }
            }
            false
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
        details: AccountDetails? = null,
        redirectedHost: String? = null
    ): SyncOutcome {
        val candidateHosts = buildCandidateHosts(credentials.hostUrl, details, redirectedHost)
        val baseParams = mapOf(
            "username" to credentials.username,
            "password" to credentials.password
        )
        var effectiveHost = NetworkModule.normalizeHostUrl(credentials.hostUrl).ifBlank { credentials.hostUrl }
        var validResponses = 0
        var totalItems = 0
        var lastDetail = ""

        // Step 1: Sync LIVE sequentially across candidate hosts until Live responds with content (or valid empty)
        var liveSynced = false
        var firstValidHost: String? = null
        var firstValidStats: TypeSyncStats? = null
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
            if (liveStats.itemsSaved > 0) {
                effectiveHost = host
                validResponses += liveStats.validResponses
                totalItems += liveStats.itemsSaved
                liveSynced = true
                break
            } else if (liveStats.validResponses > 0 && firstValidHost == null) {
                firstValidHost = host
                firstValidStats = liveStats
                if (liveStats.lastDetail.isNotBlank()) lastDetail = liveStats.lastDetail
            } else if (liveStats.lastDetail.isNotBlank()) {
                lastDetail = liveStats.lastDetail
            }
        }
        if (!liveSynced && firstValidHost != null && firstValidStats != null) {
            effectiveHost = firstValidHost
            validResponses += firstValidStats.validResponses
            liveSynced = true
        }

        val activeServerKey = NetworkModule.buildServerKey(effectiveHost, credentials.username)

        // Step 2: Sync VOD sequentially (try effectiveHost first, fall back to other hosts if empty/failed)
        val orderedVodHosts = listOf(effectiveHost) + candidateHosts.filter { it != effectiveHost }
        var vodBestValid = 0
        var vodSaved = 0
        for (host in orderedVodHosts) {
            val vodStats = syncTypeSequential(
                serverKey = activeServerKey,
                url = NetworkModule.buildPlayerApiUrl(host),
                baseParams = baseParams,
                type = MediaContentType.VOD,
                catsAction = "get_vod_categories",
                itemsAction = "get_vod_streams"
            )
            if (vodStats.validResponses > vodBestValid) vodBestValid = vodStats.validResponses
            if (vodStats.itemsSaved > 0) {
                vodSaved = vodStats.itemsSaved
                break
            }
            if (!liveSynced && vodStats.lastDetail.isNotBlank()) lastDetail = vodStats.lastDetail
        }
        validResponses += vodBestValid
        totalItems += vodSaved

        // Step 3: Sync SERIES sequentially (try effectiveHost first, fall back to other hosts if empty/failed)
        var seriesBestValid = 0
        var seriesSaved = 0
        for (host in orderedVodHosts) {
            val seriesStats = syncTypeSequential(
                serverKey = activeServerKey,
                url = NetworkModule.buildPlayerApiUrl(host),
                baseParams = baseParams,
                type = MediaContentType.SERIES,
                catsAction = "get_series_categories",
                itemsAction = "get_series"
            )
            if (seriesStats.validResponses > seriesBestValid) seriesBestValid = seriesStats.validResponses
            if (seriesStats.itemsSaved > 0) {
                seriesSaved = seriesStats.itemsSaved
                break
            }
            if (!liveSynced && seriesStats.lastDetail.isNotBlank()) lastDetail = seriesStats.lastDetail
        }
        validResponses += seriesBestValid
        totalItems += seriesSaved

        // Step 4: Fallback to M3U Plus playlist (get.php) if player_api.php returned 0 total items
        if (totalItems == 0) {
            val m3uOutcome = trySyncFromM3uFallback(
                serverKey = activeServerKey,
                candidateHosts = orderedVodHosts,
                baseParams = baseParams
            )
            if (m3uOutcome != null && m3uOutcome.itemsSaved > 0) {
                effectiveHost = m3uOutcome.hostUrl
                validResponses += m3uOutcome.validResponses
                totalItems += m3uOutcome.itemsSaved
                lastDetail = ""
            } else if (m3uOutcome != null && m3uOutcome.lastDetail.isNotBlank() && lastDetail.isBlank()) {
                lastDetail = m3uOutcome.lastDetail
            }
        }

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
        val itemsSynced: Boolean = false,
        val lastDetail: String = ""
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
        var itemsSynced = false
        var lastDetail = ""

        val catsFetch = fetchCategoriesWithFallback(url, baseParams + ("action" to catsAction), type)
        val itemsFetch = fetchStreamsWithFallback(url, baseParams + ("action" to itemsAction), type)

        val fetchedItems = itemsFetch.items
        val fetchedCats = catsFetch.items

        val resolvedCats: List<CategoryItem>? = when {
            !fetchedCats.isNullOrEmpty() -> fetchedCats
            !fetchedItems.isNullOrEmpty() -> synthesizeCategoriesFromItems(fetchedItems, type)
            fetchedCats != null -> fetchedCats
            else -> null
        }

        val existingCount = dao.getChannelCount(serverKey, type.name)

        if (resolvedCats != null) {
            valid++
            if (resolvedCats.isNotEmpty() || existingCount == 0) {
                val catEntities = resolvedCats.mapIndexed { idx, c ->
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
            }
        } else if (catsFetch.detail.isNotBlank()) {
            lastDetail = catsFetch.detail
        }

        if (fetchedItems != null) {
            valid++
            itemsSynced = true
            savedCount = fetchedItems.size
            if (fetchedItems.isNotEmpty() || existingCount == 0) {
                val baseHostForIcons = NetworkModule.normalizeHostUrl(url)
                val existingIcons = if (existingCount > 0 && type != MediaContentType.LIVE) {
                    dao.getNonBlankChannelIcons(serverKey, type.name)
                        .associate { it.itemId to it.icon }
                } else {
                    emptyMap()
                }
                val itemEntities = fetchedItems.map { ch ->
                    val compositeKey = "${serverKey}_${type.name}_${ch.id}"
                    val resolvedServerIcon = NetworkModule.resolvePosterUrl(ch.icon, baseHostForIcons)
                    val previousIcon = existingIcons[ch.id].orEmpty()
                    val serverIconPreviouslyFailed = resolvedServerIcon.isNotBlank() &&
                        resolvedServerIcon in failedPosterUrlsByKey[compositeKey].orEmpty()
                    val previousIsResolvedLookup = isResolvedFallbackPosterUrl(previousIcon)
                    val effectiveIcon = when {
                        resolvedServerIcon.isBlank() && previousIcon.isNotBlank() -> previousIcon
                        serverIconPreviouslyFailed && previousIcon.isNotBlank() -> previousIcon
                        resolvedServerIcon.isNotBlank() && !serverIconPreviouslyFailed -> resolvedServerIcon
                        previousIsResolvedLookup -> previousIcon
                        else -> resolvedServerIcon
                    }
                    CachedChannelEntity(
                        compositeKey = compositeKey,
                        serverKey = serverKey,
                        contentType = type.name,
                        itemId = ch.id,
                        name = ch.name,
                        icon = effectiveIcon,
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
            }
        } else if (itemsFetch.detail.isNotBlank()) {
            lastDetail = itemsFetch.detail
        }

        return TypeSyncStats(
            validResponses = valid,
            itemsSaved = savedCount,
            itemsSynced = itemsSynced,
            lastDetail = lastDetail
        )
    }

    private fun isResolvedFallbackPosterUrl(url: String): Boolean {
        if (url.isBlank()) return false
        return url.contains("media-amazon.com/", ignoreCase = true) ||
            url.contains("mzstatic.com/", ignoreCase = true) ||
            url.contains("tvmaze.com/", ignoreCase = true)
    }

    private fun synthesizeCategoriesFromItems(
        items: List<ChannelItem>,
        type: MediaContentType
    ): List<CategoryItem> {
        val seen = LinkedHashSet<String>()
        val result = ArrayList<CategoryItem>()
        for (item in items) {
            val catId = item.categoryId.ifBlank { "0" }
            if (seen.add(catId)) {
                val label = if (catId == "0") "General" else "Bouquet $catId"
                result.add(
                    CategoryItem(
                        categoryId = catId,
                        categoryName = label,
                        type = type
                    )
                )
            }
        }
        return result
    }

    private data class M3uSyncResult(
        val hostUrl: String,
        val validResponses: Int,
        val itemsSaved: Int,
        val lastDetail: String
    )

    private suspend fun trySyncFromM3uFallback(
        serverKey: String,
        candidateHosts: List<String>,
        baseParams: Map<String, String>
    ): M3uSyncResult? {
        val uas = buildUserAgentTryList()
        var lastDetail = ""
        for (host in candidateHosts) {
            val getPhpUrl = "${NetworkModule.normalizeHostUrl(host)}/get.php"
            for (outputFmt in listOf("ts", "m3u8")) {
                val params = baseParams + mapOf("type" to "m3u_plus", "output" to outputFmt)
                for ((idx, ua) in uas.withIndex()) {
                    try {
                        val res = api.callApi(url = getPhpUrl, params = params, userAgent = ua)
                        if (res.isSuccessful) {
                            val body = res.body()
                            if (body != null) {
                                val catalog = body.use { rb ->
                                    BufferedReader(InputStreamReader(rb.byteStream(), StandardCharsets.UTF_8), 64 * 1024).use { reader ->
                                        XtreamParser.parseM3uPlaylist(reader)
                                    }
                                }
                                if (catalog != null) {
                                    var totalSaved = 0
                                    var typesSaved = 0
                                    MediaContentType.entries.forEach { type ->
                                        val cats = catalog.categories[type].orEmpty()
                                        val chs = catalog.channels[type].orEmpty()
                                        if (chs.isNotEmpty()) {
                                            typesSaved++
                                            totalSaved += chs.size
                                            dao.replaceContent(
                                                serverKey = serverKey,
                                                type = type.name,
                                                categories = cats.mapIndexed { cIdx, c ->
                                                    CachedCategoryEntity(
                                                        compositeKey = "${serverKey}_${type.name}_${c.categoryId}",
                                                        serverKey = serverKey,
                                                        contentType = type.name,
                                                        categoryId = c.categoryId,
                                                        categoryName = c.categoryName,
                                                        sortOrder = cIdx
                                                    )
                                                },
                                                channels = chs.map { ch ->
                                                    CachedChannelEntity(
                                                        compositeKey = "${serverKey}_${type.name}_${ch.id}",
                                                        serverKey = serverKey,
                                                        contentType = type.name,
                                                        itemId = ch.id,
                                                        name = ch.name,
                                                        icon = NetworkModule.resolvePosterUrl(ch.icon, host),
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
                                            )
                                        }
                                    }
                                    if (totalSaved > 0) {
                                        preferredUserAgent = ua
                                        return M3uSyncResult(
                                            hostUrl = host,
                                            validResponses = typesSaved * 2,
                                            itemsSaved = totalSaved,
                                            lastDetail = ""
                                        )
                                    }
                                }
                            }
                        } else {
                            lastDetail = "HTTP ${res.code()}"
                        }
                    } catch (e: Throwable) {
                        lastDetail = e.localizedMessage.orEmpty()
                    }
                    if (idx < uas.lastIndex) delay(200L)
                }
            }
        }
        return if (lastDetail.isNotBlank()) M3uSyncResult("", 0, 0, lastDetail) else null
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

        val candidates = buildCandidateHosts(current.credentials.hostUrl, current.accountDetails, null)
        for (host in candidates) {
            val url = NetworkModule.buildPlayerApiUrl(host)
            val stats = syncTypeSequential(sKey, url, baseParams, type, catsAction, itemsAction)
            if (stats.itemsSaved > 0) {
                break
            }
        }
    }

    suspend fun ensureAllContentSyncedIfEmpty(): Result<Unit> = withContext(Dispatchers.IO) {
        val current = prefs.settingsFlow.first()
        if (!current.isLoggedIn || current.credentials.hostUrl.isBlank()) {
            return@withContext Result.success(Unit)
        }
        val sKey = serverKeyFor(current.credentials)
        val liveCount = dao.getChannelCount(sKey, MediaContentType.LIVE.name)
        val vodCount = dao.getChannelCount(sKey, MediaContentType.VOD.name)
        val seriesCount = dao.getChannelCount(sKey, MediaContentType.SERIES.name)
        if (liveCount == 0 && vodCount == 0 && seriesCount == 0) {
            val outcome = syncAllContentInternal(current.credentials, current.accountDetails, null)
            if (outcome.validResponses > 0 && outcome.totalItemsSaved > 0) {
                NetworkModule.activeHostUrl = outcome.effectiveHostUrl
                if (outcome.effectiveHostUrl != current.credentials.hostUrl) {
                    prefs.saveSession(
                        current.credentials.copy(hostUrl = outcome.effectiveHostUrl),
                        current.accountDetails
                    )
                }
                prefs.setLastContentUpdate(System.currentTimeMillis())
                prefs.setPosterCacheVersion(CURRENT_POSTER_CACHE_VERSION)
                Result.success(Unit)
            } else {
                Result.failure(
                    IllegalStateException(
                        outcome.lastDetail.ifBlank { "No channels, movies, or series returned" }
                    )
                )
            }
        } else {
            Result.success(Unit)
        }
    }

    suspend fun refreshVodAndSeriesPostersIfNeeded() = withContext(Dispatchers.IO) {
        posterMigrationMutex.withLock {
            val current = prefs.settingsFlow.first()
            if (!current.isLoggedIn || current.credentials.hostUrl.isBlank()) return@withLock
            if (current.posterCacheVersion >= CURRENT_POSTER_CACHE_VERSION) return@withLock
            if (isSubscriptionExpired(current.accountDetails)) return@withLock

            val candidates = buildCandidateHosts(current.credentials.hostUrl, current.accountDetails, null)
            val activeKey = serverKeyFor(current.credentials)
            val existingVodCount = dao.getChannelCount(activeKey, MediaContentType.VOD.name)
            val existingSeriesCount = dao.getChannelCount(activeKey, MediaContentType.SERIES.name)
            val baseParams = mapOf(
                "username" to current.credentials.username,
                "password" to current.credentials.password
            )
            var vodOk = false
            for (host in candidates) {
                val stats = syncTypeSequential(
                    serverKey = activeKey,
                    url = NetworkModule.buildPlayerApiUrl(host),
                    baseParams = baseParams,
                    type = MediaContentType.VOD,
                    catsAction = "get_vod_categories",
                    itemsAction = "get_vod_streams"
                )
                if (stats.itemsSynced) {
                    vodOk = true
                    break
                }
            }
            var seriesOk = false
            for (host in candidates) {
                val stats = syncTypeSequential(
                    serverKey = activeKey,
                    url = NetworkModule.buildPlayerApiUrl(host),
                    baseParams = baseParams,
                    type = MediaContentType.SERIES,
                    catsAction = "get_series_categories",
                    itemsAction = "get_series"
                )
                if (stats.itemsSynced) {
                    seriesOk = true
                    break
                }
            }
            val vodSatisfied = existingVodCount == 0 || vodOk
            val seriesSatisfied = existingSeriesCount == 0 || seriesOk
            if ((vodOk || seriesOk) && vodSatisfied && seriesSatisfied) {
                attemptedFallbackSignatureKeys.clear()
                failedPosterUrlsByKey.clear()
                discoveredPosterCandidatesByKey.clear()
                prefs.setPosterCacheVersion(CURRENT_POSTER_CACHE_VERSION)
            }
        }
    }

    private sealed interface AuthFetchResult {
        data class SuccessJson(val json: String, val redirectedHost: String? = null) : AuthFetchResult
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
                        val redirected = extractRedirectedBaseUrl(res)
                        return AuthFetchResult.SuccessJson(cleaned, redirected)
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

    private fun extractRedirectedBaseUrl(res: retrofit2.Response<*>): String? {
        return runCatching {
            val finalUrl = res.raw().request.url
            if (finalUrl.host.isBlank() || finalUrl.host.equals("localhost", ignoreCase = true)) {
                return@runCatching null
            }
            val portSuffix = if ((finalUrl.scheme == "http" && finalUrl.port != 80) ||
                (finalUrl.scheme == "https" && finalUrl.port != 443)
            ) {
                ":${finalUrl.port}"
            } else {
                ""
            }
            "${finalUrl.scheme}://${finalUrl.host}$portSuffix"
        }.getOrNull()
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
        details: AccountDetails?,
        redirectedHost: String?
    ): List<String> {
        val list = LinkedHashSet<String>()
        val normalized = NetworkModule.normalizeHostUrl(primaryHost)
        if (normalized.isNotBlank()) list.add(normalized)

        val normRedirected = redirectedHost?.let { NetworkModule.normalizeHostUrl(it) }.orEmpty()
        if (normRedirected.isNotBlank()) list.add(normRedirected)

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
                when (currentPort) {
                    2095 -> list.add("https://$hostOnly:2096")
                    8080 -> list.add("https://$hostOnly:8443")
                }
                list.add("https://$hostOnly")
                list.add("http://$hostOnly")
            } else if (normalized.startsWith("https://", ignoreCase = true)) {
                list.add("http://$hostOnly:8080")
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
                } else if (res.code() == 401 || res.code() == 404) {
                    return null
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
        val now = System.currentTimeMillis()
        val cached = shortEpgCache[streamId]
        if (cached != null && (now - cached.first) < 90_000L) {
            return@withContext cached.second
        }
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
            XtreamParser.parseShortEpg(raw, settings.timeFormat24h).also { list ->
                shortEpgCache[streamId] = System.currentTimeMillis() to list
            }
        } catch (_: Throwable) {
            emptyList()
        }
    }

    suspend fun getVodInfo(vodId: String, fallbackName: String, fallbackIcon: String): VodInfoDetail =
        withContext(Dispatchers.IO) {
            val settings = prefs.settingsFlow.first()
            val effectiveHost = settings.credentials.hostUrl.ifBlank { NetworkModule.activeHostUrl }
            val url = NetworkModule.buildPlayerApiUrl(effectiveHost)
            val raw = fetchSafe(
                url,
                mapOf(
                    "username" to settings.credentials.username,
                    "password" to settings.credentials.password,
                    "action" to "get_vod_info",
                    "vod_id" to vodId
                )
            )
            val resolvedFallbackIcon = NetworkModule.resolvePosterUrl(fallbackIcon, effectiveHost)
            if (raw.isNullOrBlank()) {
                val titleCover = if (resolvedFallbackIcon.isBlank()) {
                    TitlePosterResolver.resolvePosterCandidates(fallbackName, MediaContentType.VOD)
                        .firstOrNull()
                        .orEmpty()
                } else {
                    ""
                }
                val finalCover = resolvedFallbackIcon.ifBlank { titleCover }
                if (resolvedFallbackIcon.isBlank() && finalCover.isNotBlank() && settings.isLoggedIn) {
                    val sKey = serverKeyFor(settings.credentials)
                    runCatching { dao.updateChannelIcon("${sKey}_${MediaContentType.VOD.name}_$vodId", finalCover) }
                }
                return@withContext VodInfoDetail(
                    vodId = vodId,
                    name = fallbackName,
                    cover = finalCover,
                    backdrop = finalCover,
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
                val sKey = serverKeyFor(settings.credentials)
                val compKey = "${sKey}_${MediaContentType.VOD.name}_$vodId"
                val titleHints = XtreamParser.extractTitleHints(raw)
                val serverCandidates = XtreamParser.parseVodPosterCandidates(raw, resolvedFallbackIcon)
                    .map { NetworkModule.resolvePosterUrl(it, effectiveHost) }
                    .filter { it.isNotBlank() }
                    .distinct()
                val titleCandidates = if (serverCandidates.isEmpty()) {
                    TitlePosterResolver.resolvePosterCandidates(fallbackName, MediaContentType.VOD, titleHints)
                } else {
                    emptyList()
                }
                val candidates = (serverCandidates + titleCandidates).distinct()
                if (candidates.isNotEmpty()) {
                    discoveredPosterCandidatesByKey[compKey] = candidates
                }
                val parsed = XtreamParser.parseVodInfo(raw, vodId, fallbackName, resolvedFallbackIcon)
                var resolvedCover = NetworkModule.resolvePosterUrl(parsed.cover, effectiveHost)
                var resolvedBackdrop = NetworkModule.resolvePosterUrl(parsed.backdrop, effectiveHost)
                if (resolvedCover.isBlank() && titleCandidates.isNotEmpty()) {
                    resolvedCover = titleCandidates.first()
                }
                if (resolvedBackdrop.isBlank()) {
                    resolvedBackdrop = resolvedCover
                }
                if (resolvedCover.isNotBlank() && resolvedCover != resolvedFallbackIcon && settings.isLoggedIn) {
                    runCatching { dao.updateChannelIcon(compKey, resolvedCover) }
                }
                parsed.copy(
                    cover = resolvedCover,
                    backdrop = resolvedBackdrop
                )
            } catch (_: Throwable) {
                VodInfoDetail(
                    vodId = vodId,
                    name = fallbackName,
                    cover = resolvedFallbackIcon,
                    backdrop = resolvedFallbackIcon,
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
            val effectiveHost = settings.credentials.hostUrl.ifBlank { NetworkModule.activeHostUrl }
            val url = NetworkModule.buildPlayerApiUrl(effectiveHost)
            val raw = fetchSafe(
                url,
                mapOf(
                    "username" to settings.credentials.username,
                    "password" to settings.credentials.password,
                    "action" to "get_series_info",
                    "series_id" to seriesId
                )
            )
            val resolvedFallbackIcon = NetworkModule.resolvePosterUrl(fallbackIcon, effectiveHost)
            if (raw.isNullOrBlank()) {
                val titleCover = if (resolvedFallbackIcon.isBlank()) {
                    TitlePosterResolver.resolvePosterCandidates(fallbackName, MediaContentType.SERIES)
                        .firstOrNull()
                        .orEmpty()
                } else {
                    ""
                }
                val finalCover = resolvedFallbackIcon.ifBlank { titleCover }
                if (resolvedFallbackIcon.isBlank() && finalCover.isNotBlank() && settings.isLoggedIn) {
                    val sKey = serverKeyFor(settings.credentials)
                    runCatching { dao.updateChannelIcon("${sKey}_${MediaContentType.SERIES.name}_$seriesId", finalCover) }
                }
                return@withContext SeriesInfoDetail(
                    seriesId = seriesId,
                    name = fallbackName,
                    cover = finalCover,
                    backdrop = finalCover,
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
                val sKey = serverKeyFor(settings.credentials)
                val compKey = "${sKey}_${MediaContentType.SERIES.name}_$seriesId"
                val titleHints = XtreamParser.extractTitleHints(raw)
                val serverCandidates = XtreamParser.parseSeriesPosterCandidates(raw, resolvedFallbackIcon)
                    .map { NetworkModule.resolvePosterUrl(it, effectiveHost) }
                    .filter { it.isNotBlank() }
                    .distinct()
                val titleCandidates = if (serverCandidates.isEmpty()) {
                    TitlePosterResolver.resolvePosterCandidates(fallbackName, MediaContentType.SERIES, titleHints)
                } else {
                    emptyList()
                }
                val candidates = (serverCandidates + titleCandidates).distinct()
                if (candidates.isNotEmpty()) {
                    discoveredPosterCandidatesByKey[compKey] = candidates
                }
                val parsed = XtreamParser.parseSeriesInfo(raw, seriesId, fallbackName, resolvedFallbackIcon)
                var resolvedCover = NetworkModule.resolvePosterUrl(parsed.cover, effectiveHost)
                var resolvedBackdrop = NetworkModule.resolvePosterUrl(parsed.backdrop, effectiveHost)
                if (resolvedCover.isBlank() && titleCandidates.isNotEmpty()) {
                    resolvedCover = titleCandidates.first()
                }
                if (resolvedBackdrop.isBlank()) {
                    resolvedBackdrop = resolvedCover
                }
                if (resolvedCover.isNotBlank() && resolvedCover != resolvedFallbackIcon && settings.isLoggedIn) {
                    runCatching { dao.updateChannelIcon(compKey, resolvedCover) }
                }
                parsed.copy(
                    cover = resolvedCover,
                    backdrop = resolvedBackdrop
                )
            } catch (_: Throwable) {
                SeriesInfoDetail(
                    seriesId = seriesId,
                    name = fallbackName,
                    cover = resolvedFallbackIcon,
                    backdrop = resolvedFallbackIcon,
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

    suspend fun enrichMissingPoster(item: ChannelItem, failedUrl: String = "") = withContext(Dispatchers.IO) {
        if (item.type == MediaContentType.LIVE) return@withContext
        val current = prefs.settingsFlow.first()
        if (!current.isLoggedIn || current.credentials.hostUrl.isBlank()) return@withContext
        val effectiveHost = current.credentials.hostUrl
        val sKey = serverKeyFor(current.credentials)
        val compositeKey = "${sKey}_${item.type.name}_${item.id}"
        val resolvedFailed = NetworkModule.resolvePosterUrl(failedUrl, effectiveHost)
        val resolvedCurrentIcon = NetworkModule.resolvePosterUrl(item.icon, effectiveHost)

        val failedSet = failedPosterUrlsByKey.getOrPut(compositeKey) { ConcurrentHashMap.newKeySet() }
        if (resolvedFailed.isNotBlank()) {
            failedSet.add(resolvedFailed)
        } else if (failedUrl.isNotBlank()) {
            failedSet.add(failedUrl.trim())
        }

        val signatureKey = "$compositeKey|$resolvedFailed"
        if (signatureKey in attemptedFallbackSignatureKeys) return@withContext
        if (!inFlightPosterEnrichKeys.add(signatureKey)) return@withContext

        try {
            posterEnrichSemaphore.withPermit {
                if (signatureKey in attemptedFallbackSignatureKeys) return@withPermit
                runCatching {
                    var candidates = discoveredPosterCandidatesByKey[compositeKey]
                    var titleHints: List<String> = emptyList()
                    var serverFetchedOk = candidates != null
                    if (candidates == null) {
                        val apiUrl = NetworkModule.buildPlayerApiUrl(effectiveHost)
                        val params = when (item.type) {
                            MediaContentType.VOD -> mapOf(
                                "username" to current.credentials.username,
                                "password" to current.credentials.password,
                                "action" to "get_vod_info",
                                "vod_id" to item.id
                            )
                            MediaContentType.SERIES -> mapOf(
                                "username" to current.credentials.username,
                                "password" to current.credentials.password,
                                "action" to "get_series_info",
                                "series_id" to item.id
                            )
                            MediaContentType.LIVE -> return@runCatching
                        }
                        val raw = fetchSafe(apiUrl, params)
                        if (raw != null) {
                            serverFetchedOk = true
                            titleHints = XtreamParser.extractTitleHints(raw)
                            val extracted = when (item.type) {
                                MediaContentType.VOD -> XtreamParser.parseVodPosterCandidates(raw)
                                MediaContentType.SERIES -> XtreamParser.parseSeriesPosterCandidates(raw)
                                MediaContentType.LIVE -> emptyList()
                            }
                            candidates = extracted
                                .map { NetworkModule.resolvePosterUrl(it, effectiveHost) }
                                .filter { it.isNotBlank() }
                                .distinct()
                            discoveredPosterCandidatesByKey[compositeKey] = candidates
                        } else {
                            candidates = emptyList()
                        }
                    }

                    var nextCandidate = candidates.firstOrNull { candidate ->
                        candidate.isNotBlank() &&
                            candidate !in failedSet &&
                            candidate != resolvedFailed &&
                            candidate != resolvedCurrentIcon
                    }

                    // Fallback to public title-based poster lookup when panel has no working poster
                    if (nextCandidate == null && compositeKey !in titleLookupAttemptedKeys) {
                        val titleCandidates = TitlePosterResolver.resolvePosterCandidates(
                            rawName = item.name,
                            type = item.type,
                            alternateNames = titleHints
                        ).filter { it.isNotBlank() }
                        if (serverFetchedOk || titleCandidates.isNotEmpty()) {
                            titleLookupAttemptedKeys.add(compositeKey)
                        }
                        if (titleCandidates.isNotEmpty()) {
                            val merged = (candidates + titleCandidates).distinct()
                            discoveredPosterCandidatesByKey[compositeKey] = merged
                            candidates = merged
                            nextCandidate = merged.firstOrNull { candidate ->
                                candidate.isNotBlank() &&
                                    candidate !in failedSet &&
                                    candidate != resolvedFailed &&
                                    candidate != resolvedCurrentIcon
                            }
                        }
                    }

                    if (serverFetchedOk || nextCandidate != null) {
                        attemptedFallbackSignatureKeys.add(signatureKey)
                    }

                    if (!nextCandidate.isNullOrBlank()) {
                        dao.updateChannelIcon(compositeKey, nextCandidate)
                    }
                }
            }
        } finally {
            inFlightPosterEnrichKeys.remove(signatureKey)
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
    suspend fun setStarCardOverlayAlpha(alpha: Float) = prefs.setStarCardOverlayAlpha(alpha)
    suspend fun setStarCardOverlayColor(colorArgb: Long) = prefs.setStarCardOverlayColor(colorArgb)
    suspend fun setGithubUpdateRepo(repo: String) = prefs.setGithubUpdateRepo(repo)

    suspend fun setHostUrl(rawHostUrl: String) {
        val normalized = NetworkModule.normalizeHostUrl(rawHostUrl)
        if (normalized.isNotBlank()) {
            prefs.setHostUrl(normalized)
        }
    }

    suspend fun updateHostUrlAndSync(rawHostUrl: String): Result<Unit> = withContext(Dispatchers.IO) {
        val normalized = NetworkModule.normalizeHostUrl(rawHostUrl)
        if (normalized.isBlank() || (!normalized.startsWith("http://") && !normalized.startsWith("https://"))) {
            return@withContext Result.failure(IllegalArgumentException("Invalid host URL"))
        }
        val current = prefs.settingsFlow.first()
        val oldKey = serverKeyFor(current.credentials)
        dao.clearCachedCategories(oldKey)
        dao.clearCachedChannels(oldKey)
        if (current.isLoggedIn && current.credentials.username.isNotBlank()) {
            prefs.saveSession(current.credentials.copy(hostUrl = normalized), current.accountDetails)
            refreshSessionAndContent()
        } else {
            prefs.setHostUrl(normalized)
            Result.success(Unit)
        }
    }

    suspend fun clearCacheAndRefresh(): Result<Unit> = withContext(Dispatchers.IO) {
        val current = prefs.settingsFlow.first()
        val sKey = serverKeyFor(current.credentials)
        attemptedFallbackSignatureKeys.clear()
        inFlightPosterEnrichKeys.clear()
        titleLookupAttemptedKeys.clear()
        failedPosterUrlsByKey.clear()
        discoveredPosterCandidatesByKey.clear()
        TitlePosterResolver.clearCache()
        dao.clearCachedCategories(sKey)
        dao.clearCachedChannels(sKey)
        refreshSessionAndContent()
    }

    suspend fun logout() {
        lastVerifiedAtMs = 0L
        attemptedFallbackSignatureKeys.clear()
        inFlightPosterEnrichKeys.clear()
        titleLookupAttemptedKeys.clear()
        failedPosterUrlsByKey.clear()
        discoveredPosterCandidatesByKey.clear()
        TitlePosterResolver.clearCache()
        NetworkModule.resetConnectionsAndCookies()
        prefs.logoutKeepHost()
    }
}
