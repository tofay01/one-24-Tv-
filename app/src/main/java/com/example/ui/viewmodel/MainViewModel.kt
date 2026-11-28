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
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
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

    val liveCount: StateFlow<Int> = settings
        .flatMapLatest { s ->
            if (!s.isLoggedIn) flowOf(0)
            else repository.observeChannelCount(repository.serverKeyFor(s.credentials), MediaContentType.LIVE)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val vodCount: StateFlow<Int> = settings
        .flatMapLatest { s ->
            if (!s.isLoggedIn) flowOf(0)
            else repository.observeChannelCount(repository.serverKeyFor(s.credentials), MediaContentType.VOD)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val seriesCount: StateFlow<Int> = settings
        .flatMapLatest { s ->
            if (!s.isLoggedIn) flowOf(0)
            else repository.observeChannelCount(repository.serverKeyFor(s.credentials), MediaContentType.SERIES)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val favorites: StateFlow<List<ChannelItem>> = settings
        .flatMapLatest { s ->
            if (!s.isLoggedIn) flowOf(emptyList())
            else repository.observeFavorites(repository.serverKeyFor(s.credentials))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val watchHistory: StateFlow<List<WatchHistoryEntry>> = settings
        .flatMapLatest { s ->
            if (!s.isLoggedIn) flowOf(emptyList())
            else repository.observeWatchHistory(repository.serverKeyFor(s.credentials))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val liveCategories: StateFlow<List<CategoryItem>> = settings
        .flatMapLatest { s ->
            if (!s.isLoggedIn) flowOf(emptyList())
            else repository.observeCategories(repository.serverKeyFor(s.credentials), MediaContentType.LIVE)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val hiddenLiveCategoryIds: StateFlow<Set<String>> = settings
        .flatMapLatest { s ->
            if (!s.isLoggedIn) flowOf(emptySet())
            else repository.observeHiddenCategoryIds(repository.serverKeyFor(s.credentials), MediaContentType.LIVE)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptySet())

    val preferredLiveChannel: StateFlow<ChannelItem?> = settings
        .flatMapLatest { s ->
            if (!s.isLoggedIn) flowOf(null)
            else repository.observePreferredLiveChannel(
                serverKey = repository.serverKeyFor(s.credentials),
                preferredId = s.lastChannelId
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
                _splashDest.value = SplashDestination.ToDashboard
                repository.silentVerifyAccount()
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
                repository.silentVerifyAccount(forceRefresh = false)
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
