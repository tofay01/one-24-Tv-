package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.UserSettings
import com.example.data.remote.NetworkModule
import com.example.data.repository.IptvRepository
import com.example.data.repository.LoginErrorReason
import com.example.data.repository.LoginResult
import com.example.domain.model.CategoryItem
import com.example.domain.model.ChannelItem
import com.example.domain.model.MediaContentType
import com.example.domain.model.ServerCredentials
import com.example.domain.model.WatchHistoryEntry
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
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
class MainViewModel(private val repository: IptvRepository) : ViewModel() {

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

    val subscriptionExpiredNotice: StateFlow<Boolean> = repository.subscriptionExpiredNotice

    fun consumeSubscriptionExpiredNotice() {
        repository.consumeSubscriptionExpiredNotice()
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

    fun logout(onComplete: () -> Unit) {
        viewModelScope.launch {
            initialSyncAttempted = false
            repository.logout()
            _authState.value = AuthUiState.Idle
            onComplete()
        }
    }

    class Factory(private val repository: IptvRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return MainViewModel(repository) as T
        }
    }
}
