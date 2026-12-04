package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.UserSettings
import com.example.data.remote.NetworkModule
import com.example.data.repository.FirestoreDeviceBindingRepository
import com.example.data.repository.IptvRepository
import com.example.data.repository.LoginErrorReason
import com.example.data.repository.LoginResult
import com.example.domain.model.CategoryItem
import com.example.domain.model.ChannelItem
import com.example.domain.model.DeviceBinding
import com.example.domain.model.MediaContentType
import com.example.domain.model.ServerCredentials
import com.example.domain.model.WatchHistoryEntry
import android.content.Context
import com.example.update.AppUpdateManager
import com.example.update.AppUpdateUiState
import com.example.update.InstallLaunchResult
import com.example.update.RemoteAppUpdateInfo
import com.example.update.UpdateCheckOutcome
import com.example.update.UpdateErrorReason
import com.google.firebase.firestore.FirebaseFirestoreException
import java.io.File
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface AuthUiState {
    data object Idle : AuthUiState
    data object Loading : AuthUiState
    data object Success : AuthUiState
    data class Error(val reason: LoginErrorReason, val detail: String = "") : AuthUiState
}

sealed interface SplashDestination {
    data object Checking : SplashDestination
    data object ToLogin : SplashDestination
    data object ToDashboard : SplashDestination
}

@OptIn(ExperimentalCoroutinesApi::class)
class MainViewModel(
    private val repository: IptvRepository,
    private val deviceBindingRepository: FirestoreDeviceBindingRepository? = null,
    private val appUpdateManager: AppUpdateManager = AppUpdateManager()
) : ViewModel() {

    val settings: StateFlow<UserSettings> = repository.settingsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), UserSettings())

    private val _splashDest = MutableStateFlow<SplashDestination>(SplashDestination.Checking)
    val splashDest: StateFlow<SplashDestination> = _splashDest.asStateFlow()

    private val _authState = MutableStateFlow<AuthUiState>(AuthUiState.Idle)
    val authState: StateFlow<AuthUiState> = _authState.asStateFlow()

    private val _isRefreshing = MutableStateFlow(false)
    val isRefreshing: StateFlow<Boolean> = _isRefreshing.asStateFlow()

    private val _refreshMessage = MutableStateFlow<String?>(null)
    val refreshMessage: StateFlow<String?> = _refreshMessage.asStateFlow()

    private val _updateUiState = MutableStateFlow<AppUpdateUiState>(AppUpdateUiState.Idle)
    val updateUiState: StateFlow<AppUpdateUiState> = _updateUiState.asStateFlow()

    private var autoUpdateCheckedOnce = false

    val subscriptionExpiredNotice: StateFlow<Boolean> = repository.subscriptionExpiredNotice

    val deviceMismatchNotice: StateFlow<Boolean> = repository.deviceMismatchNotice

    val virtualMac: String = deviceBindingRepository?.getLocalVirtualMac().orEmpty()

    private val adminSessionUid = MutableStateFlow<String?>(null)

    val adminBindings: StateFlow<List<DeviceBinding>> = adminSessionUid
        .flatMapLatest { uid ->
            if (uid.isNullOrBlank() || deviceBindingRepository == null) {
                flowOf(emptyList())
            } else {
                deviceBindingRepository.observeAllBindingsForAdmin()
                    .catch { error ->
                        val firestoreError = generateSequence(error) { it.cause }
                            .filterIsInstance<FirebaseFirestoreException>()
                            .firstOrNull()
                        if (firestoreError == null && error is CancellationException) {
                            throw error
                        }
                        emit(emptyList())
                    }
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun consumeSubscriptionExpiredNotice() {
        repository.consumeSubscriptionExpiredNotice()
    }

    fun consumeDeviceMismatchNotice() {
        repository.consumeDeviceMismatchNotice()
    }

    fun syncGoogleAuthSession(uid: String?, isAdmin: Boolean) {
        adminSessionUid.value = if (!uid.isNullOrBlank() && isAdmin) uid else null
        if (!uid.isNullOrBlank()) {
            onGoogleUserAuthenticated()
        }
    }

    fun onGoogleUserAuthenticated() {
        val currentAuth = _authState.value
        if (currentAuth is AuthUiState.Error && currentAuth.reason == LoginErrorReason.GOOGLE_SIGN_IN_REQUIRED) {
            _authState.value = AuthUiState.Idle
        }
        viewModelScope.launch {
            repository.verifyActiveDeviceBinding()
        }
    }

    fun releaseDeviceBindingByUsername(username: String, onResult: (Result<Unit>) -> Unit) {
        val repo = deviceBindingRepository
        if (repo == null) {
            onResult(Result.failure(IllegalStateException("Device binding service unavailable")))
            return
        }
        val activeHost = settings.value.credentials.hostUrl.ifBlank { NetworkModule.DEFAULT_HOST_URL }
        viewModelScope.launch {
            onResult(repo.releaseBindingByHostAndUsernameAsAdmin(activeHost, username))
        }
    }

    fun releaseDeviceBindingById(bindingId: String, onResult: (Result<Unit>) -> Unit) {
        val repo = deviceBindingRepository
        if (repo == null) {
            onResult(Result.failure(IllegalStateException("Device binding service unavailable")))
            return
        }
        viewModelScope.launch {
            onResult(repo.releaseBindingAsAdmin(bindingId))
        }
    }

    private val sessionServerKey: Flow<String?> = settings
        .map { s -> if (!s.isLoggedIn) null else repository.serverKeyFor(s.credentials) }
        .distinctUntilChanged()

    val liveCount: StateFlow<Int> = sessionServerKey
        .flatMapLatest { sKey ->
            if (sKey == null) flowOf(0)
            else repository.observeChannelCount(sKey, MediaContentType.LIVE)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val vodCount: StateFlow<Int> = sessionServerKey
        .flatMapLatest { sKey ->
            if (sKey == null) flowOf(0)
            else repository.observeChannelCount(sKey, MediaContentType.VOD)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val seriesCount: StateFlow<Int> = sessionServerKey
        .flatMapLatest { sKey ->
            if (sKey == null) flowOf(0)
            else repository.observeChannelCount(sKey, MediaContentType.SERIES)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val favorites: StateFlow<List<ChannelItem>> = sessionServerKey
        .flatMapLatest { sKey ->
            if (sKey == null) flowOf(emptyList())
            else repository.observeFavorites(sKey)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val watchHistory: StateFlow<List<WatchHistoryEntry>> = sessionServerKey
        .flatMapLatest { sKey ->
            if (sKey == null) flowOf(emptyList())
            else repository.observeWatchHistory(sKey)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val liveCategories: StateFlow<List<CategoryItem>> = sessionServerKey
        .flatMapLatest { sKey ->
            if (sKey == null) flowOf(emptyList())
            else repository.observeCategories(sKey, MediaContentType.LIVE)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val hiddenLiveCategoryIds: StateFlow<Set<String>> = sessionServerKey
        .flatMapLatest { sKey ->
            if (sKey == null) flowOf(emptySet())
            else repository.observeHiddenCategoryIds(sKey, MediaContentType.LIVE)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptySet())

    val preferredLiveChannel: StateFlow<ChannelItem?> = settings
        .map { s ->
            if (!s.isLoggedIn) null
            else repository.serverKeyFor(s.credentials) to s.lastChannelId
        }
        .distinctUntilChanged()
        .flatMapLatest { pair ->
            if (pair == null) flowOf(null)
            else repository.observePreferredLiveChannel(
                serverKey = pair.first,
                preferredId = pair.second
            )
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    init {
        checkInitialSession()
    }

    private fun checkInitialSession() {
        viewModelScope.launch {
            val current = repository.settingsFlow.first()
            if (current.isLoggedIn && current.credentials.hostUrl.isNotBlank() && current.credentials.username.isNotBlank()) {
                if (repository.checkStoredSubscriptionExpired()) {
                    _authState.value = AuthUiState.Error(LoginErrorReason.EXPIRED_OR_DISABLED)
                    _splashDest.value = SplashDestination.ToLogin
                    return@launch
                }
                _splashDest.value = SplashDestination.ToDashboard
                delay(250L)
                val verified = repository.recoverPlaybackSession(forceRefresh = true)
                if (verified) {
                    repository.refreshVodAndSeriesPostersIfNeeded()
                }
            } else {
                _splashDest.value = SplashDestination.ToLogin
            }
        }
    }

    fun onAppForegrounded() {
        NetworkModule.evictIdleAndStaleConnections()
        viewModelScope.launch {
            val current = repository.latestSettings ?: repository.settingsFlow.first()
            if (current.isLoggedIn && current.credentials.hostUrl.isNotBlank() && current.credentials.username.isNotBlank()) {
                if (repository.recoverPlaybackSession(forceRefresh = false)) {
                    repository.refreshVodAndSeriesPostersIfNeeded()
                }
            }
        }
    }

    fun preparePlaybackAfterIdle() {
        val lastVerified = repository.lastVerifiedAtMs
        val idleTooLong = lastVerified == 0L || (System.currentTimeMillis() - lastVerified) > 60_000L
        if (!idleTooLong) return
        NetworkModule.evictIdleAndStaleConnections()
        viewModelScope.launch {
            val current = repository.latestSettings ?: repository.settingsFlow.first()
            if (current.isLoggedIn && current.credentials.hostUrl.isNotBlank() && current.credentials.username.isNotBlank()) {
                repository.silentVerifyAccount(forceRefresh = false)
            }
        }
    }

    fun login(profileName: String, hostUrl: String, username: String, password: String) {
        viewModelScope.launch {
            _authState.value = AuthUiState.Loading
            val effectiveHost = hostUrl.trim().ifBlank { com.example.data.remote.NetworkModule.DEFAULT_HOST_URL }
            val res = repository.loginAndSync(
                ServerCredentials(
                    profileName = profileName,
                    hostUrl = effectiveHost,
                    username = username,
                    password = password
                )
            )
            _authState.value = when (res) {
                is LoginResult.Success -> AuthUiState.Success
                is LoginResult.Error -> AuthUiState.Error(res.reason, res.detail)
            }
        }
    }

    fun resetAuthState() {
        _authState.value = AuthUiState.Idle
    }

    private fun formatRefreshError(baseError: String, error: Throwable?): String {
        val detail = error?.message?.trim().orEmpty()
        return if (detail.isNotBlank() && !baseError.contains(detail)) {
            "$baseError ($detail)"
        } else {
            baseError
        }
    }

    fun refreshContent(successMsg: String, errorMsg: String) {
        if (_isRefreshing.value) return
        viewModelScope.launch {
            _isRefreshing.value = true
            val result = repository.refreshSessionAndContent()
            _isRefreshing.value = false
            _refreshMessage.value = if (result.isSuccess) {
                successMsg
            } else {
                formatRefreshError(errorMsg, result.exceptionOrNull())
            }
        }
    }

    fun clearCacheAndRefresh(successMsg: String, errorMsg: String) {
        if (_isRefreshing.value) return
        viewModelScope.launch {
            _isRefreshing.value = true
            val result = repository.clearCacheAndRefresh()
            _isRefreshing.value = false
            _refreshMessage.value = if (result.isSuccess) {
                successMsg
            } else {
                formatRefreshError(errorMsg, result.exceptionOrNull())
            }
        }
    }

    fun updateHostUrl(rawHostUrl: String) {
        viewModelScope.launch {
            repository.setHostUrl(rawHostUrl)
        }
    }

    fun updateHostAndRefresh(rawHostUrl: String, successMsg: String, errorMsg: String) {
        if (_isRefreshing.value) return
        viewModelScope.launch {
            _isRefreshing.value = true
            val result = repository.updateHostUrlAndSync(rawHostUrl)
            _isRefreshing.value = false
            _refreshMessage.value = if (result.isSuccess) {
                successMsg
            } else {
                formatRefreshError(errorMsg, result.exceptionOrNull())
            }
        }
    }

    fun consumeRefreshMessage() {
        _refreshMessage.value = null
    }

    fun toggleFavorite(item: ChannelItem) {
        viewModelScope.launch {
            val sKey = repository.serverKeyFor(settings.value.credentials)
            repository.toggleFavorite(sKey, item)
        }
    }

    fun removeWatchHistory(contentKey: String) {
        viewModelScope.launch {
            repository.removeWatchHistory(contentKey)
        }
    }

    fun setStreamFormat(format: String) {
        viewModelScope.launch { repository.setStreamFormat(format) }
    }

    fun setTimeFormat24h(enabled: Boolean) {
        viewModelScope.launch { repository.setTimeFormat24h(enabled) }
    }

    fun setAutoPlayLastChannel(enabled: Boolean) {
        viewModelScope.launch { repository.setAutoPlayLastChannel(enabled) }
    }

    fun setParentalEnabled(enabled: Boolean) {
        viewModelScope.launch { repository.setParentalEnabled(enabled) }
    }

    fun setParentalPin(pin: String) {
        viewModelScope.launch { repository.setParentalPin(pin) }
    }

    fun setAppLanguage(languageCode: String) {
        viewModelScope.launch { repository.setAppLanguage(languageCode) }
    }

    fun toggleCategoryLock(category: CategoryItem) {
        viewModelScope.launch {
            val sKey = repository.serverKeyFor(settings.value.credentials)
            repository.toggleCategoryLock(sKey, category)
        }
    }

    fun setBouquetEnabled(categoryId: String, enabled: Boolean) {
        viewModelScope.launch {
            val s = settings.value
            if (!s.isLoggedIn) return@launch
            val sKey = repository.serverKeyFor(s.credentials)
            repository.setCategoryHidden(
                serverKey = sKey,
                type = MediaContentType.LIVE,
                categoryId = categoryId,
                hidden = !enabled
            )
        }
    }

    fun setStarCardOverlayAlpha(alpha: Float) {
        viewModelScope.launch { repository.setStarCardOverlayAlpha(alpha) }
    }

    fun setStarCardOverlayColor(colorArgb: Long) {
        viewModelScope.launch { repository.setStarCardOverlayColor(colorArgb) }
    }

    fun saveAndCheckForAppUpdate(repoInput: String = "") {
        val currentState = _updateUiState.value
        if (currentState is AppUpdateUiState.Checking || currentState is AppUpdateUiState.Downloading) return
        val candidate = repoInput.ifBlank { settings.value.githubUpdateRepo }
            .ifBlank { AppUpdateManager.DEFAULT_GITHUB_REPO }
        val normalized = AppUpdateManager.normalizeGithubRepo(candidate)
            .ifBlank { AppUpdateManager.DEFAULT_GITHUB_REPO }
        viewModelScope.launch {
            repository.setGithubUpdateRepo(normalized)
            _updateUiState.value = AppUpdateUiState.Checking
            _updateUiState.value = when (val outcome = appUpdateManager.checkForUpdate(normalized)) {
                is UpdateCheckOutcome.RepoMissing -> AppUpdateUiState.Error(UpdateErrorReason.REPO_MISSING)
                is UpdateCheckOutcome.UpToDate -> AppUpdateUiState.UpToDate(
                    currentVersionName = outcome.currentVersionName,
                    currentVersionCode = outcome.currentVersionCode
                )
                is UpdateCheckOutcome.UpdateAvailable -> AppUpdateUiState.Available(outcome.update)
                is UpdateCheckOutcome.Failure -> AppUpdateUiState.Error(
                    reason = UpdateErrorReason.NETWORK_ERROR,
                    detail = outcome.detail
                )
            }
        }
    }

    fun autoCheckAppUpdateIfConfigured() {
        if (autoUpdateCheckedOnce) return
        val candidate = settings.value.githubUpdateRepo.ifBlank { AppUpdateManager.DEFAULT_GITHUB_REPO }
        val configured = AppUpdateManager.normalizeGithubRepo(candidate)
        if (configured.isBlank()) return
        autoUpdateCheckedOnce = true
        viewModelScope.launch {
            when (val outcome = appUpdateManager.checkForUpdate(configured)) {
                is UpdateCheckOutcome.UpdateAvailable -> {
                    if (_updateUiState.value is AppUpdateUiState.Idle ||
                        _updateUiState.value is AppUpdateUiState.UpToDate
                    ) {
                        _updateUiState.value = AppUpdateUiState.Available(outcome.update)
                    }
                }
                else -> Unit
            }
        }
    }

    fun downloadAndInstallUpdate(context: Context, update: RemoteAppUpdateInfo) {
        val currentState = _updateUiState.value
        if (currentState is AppUpdateUiState.Downloading) return
        val appCtx = context.applicationContext
        viewModelScope.launch {
            _updateUiState.value = AppUpdateUiState.Downloading(update, 0)
            val result = appUpdateManager.downloadApk(appCtx, update.downloadUrl) { pct ->
                _updateUiState.value = AppUpdateUiState.Downloading(update, pct)
            }
            val apkFile = result.getOrElse { err ->
                val msg = err.message.orEmpty()
                val reason = if (msg.contains("APK", ignoreCase = true)) {
                    UpdateErrorReason.INVALID_APK
                } else {
                    UpdateErrorReason.NETWORK_ERROR
                }
                _updateUiState.value = AppUpdateUiState.Error(reason, msg)
                return@launch
            }
            when (AppUpdateManager.launchApkInstaller(appCtx, apkFile)) {
                InstallLaunchResult.LAUNCHED -> {
                    _updateUiState.value = AppUpdateUiState.ReadyToInstall(
                        update = update,
                        apkPath = apkFile.absolutePath,
                        needsPermission = false
                    )
                }
                InstallLaunchResult.NEEDS_PERMISSION -> {
                    AppUpdateManager.openUnknownSourcesSettings(appCtx)
                    _updateUiState.value = AppUpdateUiState.ReadyToInstall(
                        update = update,
                        apkPath = apkFile.absolutePath,
                        needsPermission = true
                    )
                }
                InstallLaunchResult.SIGNATURE_MISMATCH -> {
                    _updateUiState.value = AppUpdateUiState.Error(UpdateErrorReason.SIGNATURE_MISMATCH)
                }
                InstallLaunchResult.VERSION_DOWNGRADE -> {
                    _updateUiState.value = AppUpdateUiState.Error(UpdateErrorReason.VERSION_DOWNGRADE)
                }
                InstallLaunchResult.INVALID_APK -> {
                    _updateUiState.value = AppUpdateUiState.Error(UpdateErrorReason.INVALID_APK)
                }
                InstallLaunchResult.FAILED -> {
                    _updateUiState.value = AppUpdateUiState.Error(UpdateErrorReason.INSTALL_FAILED)
                }
            }
        }
    }

    fun retryLaunchInstaller(context: Context) {
        val state = _updateUiState.value as? AppUpdateUiState.ReadyToInstall ?: return
        val apkFile = File(state.apkPath)
        val appCtx = context.applicationContext
        when (AppUpdateManager.launchApkInstaller(appCtx, apkFile)) {
            InstallLaunchResult.LAUNCHED -> {
                _updateUiState.value = state.copy(needsPermission = false)
            }
            InstallLaunchResult.NEEDS_PERMISSION -> {
                AppUpdateManager.openUnknownSourcesSettings(appCtx)
                _updateUiState.value = state.copy(needsPermission = true)
            }
            InstallLaunchResult.SIGNATURE_MISMATCH -> {
                _updateUiState.value = AppUpdateUiState.Error(UpdateErrorReason.SIGNATURE_MISMATCH)
            }
            InstallLaunchResult.VERSION_DOWNGRADE -> {
                _updateUiState.value = AppUpdateUiState.Error(UpdateErrorReason.VERSION_DOWNGRADE)
            }
            InstallLaunchResult.INVALID_APK -> {
                _updateUiState.value = AppUpdateUiState.Error(UpdateErrorReason.INVALID_APK)
            }
            InstallLaunchResult.FAILED -> {
                _updateUiState.value = AppUpdateUiState.Error(UpdateErrorReason.INSTALL_FAILED)
            }
        }
    }

    fun dismissUpdatePrompt() {
        _updateUiState.value = AppUpdateUiState.Idle
    }

    private var initialSyncAttempted = false

    fun ensureLiveSynced() {
        viewModelScope.launch {
            repository.ensureContentTypeSyncedIfEmpty(MediaContentType.LIVE)
        }
    }

    fun ensureInitialContentSynced(errorMsg: String = "") {
        if (initialSyncAttempted || _isRefreshing.value) return
        initialSyncAttempted = true
        viewModelScope.launch {
            _isRefreshing.value = true
            try {
                val res = repository.ensureAllContentSyncedIfEmpty()
                if (res.isFailure) {
                    val base = errorMsg.ifBlank { res.exceptionOrNull()?.message.orEmpty() }
                    if (base.isNotBlank()) {
                        _refreshMessage.value = formatRefreshError(base, res.exceptionOrNull())
                    }
                }
            } finally {
                _isRefreshing.value = false
            }
        }
    }

    fun markSubscriptionExpiredError() {
        initialSyncAttempted = false
        _authState.value = AuthUiState.Error(LoginErrorReason.EXPIRED_OR_DISABLED)
    }

    fun markDeviceMismatchError() {
        initialSyncAttempted = false
        _authState.value = AuthUiState.Error(LoginErrorReason.DEVICE_BOUND_OTHER)
    }

    fun logout(onComplete: () -> Unit) {
        viewModelScope.launch {
            initialSyncAttempted = false
            repository.logout()
            _authState.value = AuthUiState.Idle
            onComplete()
        }
    }

    class Factory(
        private val repository: IptvRepository,
        private val deviceBindingRepository: FirestoreDeviceBindingRepository? = null,
        private val appUpdateManager: AppUpdateManager = AppUpdateManager()
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return MainViewModel(repository, deviceBindingRepository, appUpdateManager) as T
        }
    }
}
