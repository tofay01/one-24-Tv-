package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.UserSettings
import com.example.data.remote.NetworkModule
import com.example.data.repository.IptvRepository
import com.example.domain.model.CategoryItem
import com.example.domain.model.ChannelItem
import com.example.domain.model.EpgProgram
import com.example.domain.model.EpisodeItem
import com.example.domain.model.MediaContentType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

const val LIVE_PKG_FAVORITE = "__pkg_fav__"
const val LIVE_PKG_ALL = "__pkg_all__"

data class ActiveMediaItem(
    val contentType: MediaContentType,
    val streamId: String,
    val title: String,
    val icon: String,
    val categoryId: String,
    val containerExtension: String,
    val directSource: String,
    val seriesId: String = "",
    val seasonNum: Int = 0,
    val episodeNum: Int = 0,
    val primaryUrl: String = "",
    val fallbackUrl: String = ""
)

@OptIn(ExperimentalCoroutinesApi::class)
class PlayerViewModel(
    private val repository: IptvRepository,
    initialContentType: MediaContentType,
    initialStreamId: String,
    initialTitle: String,
    initialIcon: String,
    initialCategoryId: String,
    initialExtension: String,
    initialDirectSource: String,
    initialSeriesId: String,
    initialSeasonNum: Int,
    initialEpisodeNum: Int
) : ViewModel() {

    private val _activeMedia = MutableStateFlow(
        ActiveMediaItem(
            contentType = initialContentType,
            streamId = initialStreamId,
            title = initialTitle,
            icon = initialIcon,
            categoryId = initialCategoryId,
            containerExtension = initialExtension,
            directSource = initialDirectSource,
            seriesId = initialSeriesId,
            seasonNum = initialSeasonNum,
            episodeNum = initialEpisodeNum
        )
    )
    val activeMedia: StateFlow<ActiveMediaItem> = _activeMedia.asStateFlow()

    private val _epgPrograms = MutableStateFlow<List<EpgProgram>>(emptyList())
    val epgPrograms: StateFlow<List<EpgProgram>> = _epgPrograms.asStateFlow()

    private val _resumePromptPositionMs = MutableStateFlow<Long?>(null)
    val resumePromptPositionMs: StateFlow<Long?> = _resumePromptPositionMs.asStateFlow()

    private val _nextEpisode = MutableStateFlow<EpisodeItem?>(null)
    val nextEpisode: StateFlow<EpisodeItem?> = _nextEpisode.asStateFlow()

    private val _playbackReloadNonce = MutableStateFlow(0)
    val playbackReloadNonce: StateFlow<Int> = _playbackReloadNonce.asStateFlow()

    private val settings: StateFlow<UserSettings> = repository.settingsFlow
        .stateIn(
            viewModelScope,
            SharingStarted.Eagerly,
            repository.latestSettings ?: UserSettings()
        )

    private val liveSessionKey: Flow<String?> = settings
        .map { s ->
            if (!s.isLoggedIn || initialContentType != MediaContentType.LIVE) null
            else repository.serverKeyFor(s.credentials)
        }
        .distinctUntilChanged()

    val hiddenLiveCategoryIds: StateFlow<Set<String>> = liveSessionKey.flatMapLatest { sKey ->
        if (sKey == null) flowOf(emptySet())
        else repository.observeHiddenCategoryIds(sKey, MediaContentType.LIVE)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptySet())

    val liveChannels: StateFlow<List<ChannelItem>> = liveSessionKey.flatMapLatest { sKey ->
        if (sKey == null) {
            flowOf(emptyList())
        } else {
            combine(
                repository.observeChannels(sKey, MediaContentType.LIVE),
                repository.observeHiddenCategoryIds(sKey, MediaContentType.LIVE)
            ) { channels, hiddenIds ->
                if (hiddenIds.isEmpty()) channels else channels.filterNot { it.categoryId in hiddenIds }
            }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val liveCategories: StateFlow<List<CategoryItem>> = liveSessionKey.flatMapLatest { sKey ->
        if (sKey == null) flowOf(emptyList())
        else repository.observeEnabledCategories(sKey, MediaContentType.LIVE)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _selectedPackageId = MutableStateFlow(
        initialCategoryId.ifBlank { LIVE_PKG_ALL }
    )
    val selectedPackageId: StateFlow<String> = _selectedPackageId.asStateFlow()

    private val _liveSearchQuery = MutableStateFlow("")
    val liveSearchQuery: StateFlow<String> = _liveSearchQuery.asStateFlow()

    val filteredLiveChannels: StateFlow<List<ChannelItem>> = combine(
        liveChannels,
        _selectedPackageId,
        _liveSearchQuery
    ) { channels, pkgId, query ->
        val byPkg = when (pkgId) {
            LIVE_PKG_ALL, "" -> channels
            LIVE_PKG_FAVORITE -> channels.filter { it.isFavorite }
            else -> channels.filter { it.categoryId == pkgId }
        }
        val trimmed = query.trim()
        if (trimmed.isEmpty()) byPkg
        else byPkg.filter { it.name.contains(trimmed, ignoreCase = true) }
    }
        .flowOn(Dispatchers.Default)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun selectPackage(packageId: String) {
        _selectedPackageId.value = packageId
    }

    fun updateLiveSearchQuery(query: String) {
        _liveSearchQuery.value = query
    }

    private var allSeriesEpisodes: Map<Int, List<EpisodeItem>> = emptyMap()
    private var prepareJob: Job? = null
    private var epgAndSaveJob: Job? = null
    private var recoverJob: Job? = null
    private var builtWithHostUrl: String = ""

    init {
        val lastVerified = repository.lastVerifiedAtMs
        val idleBeforePlayback = lastVerified == 0L || (System.currentTimeMillis() - lastVerified) > 90_000L
        if (idleBeforePlayback) {
            NetworkModule.evictIdleAndStaleConnections()
        }

        if (initialContentType == MediaContentType.LIVE && initialStreamId.isBlank()) {
            resolveAndPreparePreferredLiveChannel()
        } else {
            prepareActiveMedia(_activeMedia.value)
        }
        if (idleBeforePlayback) {
            viewModelScope.launch {
                val recovered = repository.recoverPlaybackSession(forceRefresh = false)
                if (recovered) {
                    val refreshed = repository.settingsFlow.first()
                    if (refreshed.isLoggedIn &&
                        refreshed.credentials.hostUrl.isNotBlank() &&
                        builtWithHostUrl.isNotBlank() &&
                        refreshed.credentials.hostUrl != builtWithHostUrl
                    ) {
                        val cur = _activeMedia.value
                        val urls = repository.buildPlaybackUrls(
                            credentials = refreshed.credentials,
                            streamFormat = refreshed.streamFormat,
                            type = cur.contentType,
                            streamId = cur.streamId,
                            directSource = cur.directSource,
                            containerExtension = cur.containerExtension
                        )
                        builtWithHostUrl = refreshed.credentials.hostUrl
                        _activeMedia.value = cur.copy(
                            primaryUrl = urls.primaryUrl,
                            fallbackUrl = urls.fallbackUrl
                        )
                        _playbackReloadNonce.value = _playbackReloadNonce.value + 1
                    }
                }
            }
        }
        if (initialContentType == MediaContentType.LIVE) {
            viewModelScope.launch {
                combine(hiddenLiveCategoryIds, liveCategories) { hidden, cats ->
                    hidden to cats
                }.collect { (hidden, cats) ->
                    if (_selectedPackageId.value in hidden) {
                        _selectedPackageId.value = resolveFallbackPackageId("", hidden, cats)
                    }
                }
            }
        }
        if (initialContentType == MediaContentType.SERIES && initialSeriesId.isNotBlank()) {
            loadSeriesEpisodes(initialSeriesId)
        }
    }

    private fun resolveFallbackPackageId(
        candidate: String,
        hiddenIds: Set<String>,
        enabledCategories: List<CategoryItem>
    ): String {
        if (candidate.isNotBlank() && candidate !in hiddenIds) return candidate
        if (LIVE_PKG_ALL !in hiddenIds) return LIVE_PKG_ALL
        if (LIVE_PKG_FAVORITE !in hiddenIds) return LIVE_PKG_FAVORITE
        return enabledCategories.firstOrNull()?.categoryId ?: LIVE_PKG_ALL
    }

    private fun resolveAndPreparePreferredLiveChannel() {
        viewModelScope.launch {
            repository.ensureContentTypeSyncedIfEmpty(MediaContentType.LIVE)
            val s = settings.value.takeIf { it.isLoggedIn && it.credentials.hostUrl.isNotBlank() }
                ?: repository.settingsFlow.first()
            if (!s.isLoggedIn) return@launch
            val sKey = repository.serverKeyFor(s.credentials)
            val preferred = repository.observePreferredLiveChannel(sKey, s.lastChannelId).first()
            if (preferred != null) {
                prepareActiveMedia(
                    ActiveMediaItem(
                        contentType = MediaContentType.LIVE,
                        streamId = preferred.id,
                        title = preferred.name,
                        icon = preferred.icon,
                        categoryId = preferred.categoryId,
                        containerExtension = preferred.containerExtension,
                        directSource = preferred.directSource
                    )
                )
                val hiddenIds = repository.observeHiddenCategoryIds(sKey, MediaContentType.LIVE).first()
                val enabledCats = repository.observeEnabledCategories(sKey, MediaContentType.LIVE).first()
                _selectedPackageId.value = resolveFallbackPackageId(preferred.categoryId, hiddenIds, enabledCats)
            }
        }
    }

    private fun prepareActiveMedia(item: ActiveMediaItem) {
        prepareJob?.cancel()
        epgAndSaveJob?.cancel()

        if (item.contentType == MediaContentType.LIVE) {
            if (_activeMedia.value.streamId != item.streamId) {
                _epgPrograms.value = emptyList()
            }
            _resumePromptPositionMs.value = null
        } else {
            _epgPrograms.value = emptyList()
            _resumePromptPositionMs.value = null
        }

        val cached = settings.value
        if (cached.isLoggedIn && cached.credentials.hostUrl.isNotBlank()) {
            builtWithHostUrl = cached.credentials.hostUrl
            val urls = repository.buildPlaybackUrls(
                credentials = cached.credentials,
                streamFormat = cached.streamFormat,
                type = item.contentType,
                streamId = item.streamId,
                directSource = item.directSource,
                containerExtension = item.containerExtension
            )
            _activeMedia.value = item.copy(
                primaryUrl = urls.primaryUrl,
                fallbackUrl = urls.fallbackUrl
            )
            epgAndSaveJob = viewModelScope.launch {
                if (item.contentType == MediaContentType.LIVE) {
                    delay(1_200L)
                    repository.saveWatchProgress(
                        serverKey = repository.serverKeyFor(cached.credentials),
                        type = MediaContentType.LIVE,
                        id = item.streamId,
                        name = item.title,
                        icon = item.icon,
                        containerExtension = "",
                        directSource = item.directSource,
                        seriesId = "",
                        seasonNum = 0,
                        episodeNum = 0,
                        positionMs = 0L,
                        durationMs = 0L
                    )
                    _epgPrograms.value = repository.getShortEpg(item.streamId)
                } else {
                    val savedPos = repository.getSavedPositionMs(
                        serverKey = repository.serverKeyFor(cached.credentials),
                        type = item.contentType,
                        id = item.streamId
                    )
                    _resumePromptPositionMs.value = if (savedPos > 15_000L) savedPos else null
                    updateNextEpisode(item.seasonNum, item.episodeNum)
                }
            }
            return
        }

        prepareJob = viewModelScope.launch {
            val s = repository.settingsFlow.first()
            builtWithHostUrl = s.credentials.hostUrl
            val urls = repository.buildPlaybackUrls(
                credentials = s.credentials,
                streamFormat = s.streamFormat,
                type = item.contentType,
                streamId = item.streamId,
                directSource = item.directSource,
                containerExtension = item.containerExtension
            )
            _activeMedia.value = item.copy(
                primaryUrl = urls.primaryUrl,
                fallbackUrl = urls.fallbackUrl
            )

            if (item.contentType == MediaContentType.LIVE) {
                delay(1_200L)
                repository.saveWatchProgress(
                    serverKey = repository.serverKeyFor(s.credentials),
                    type = MediaContentType.LIVE,
                    id = item.streamId,
                    name = item.title,
                    icon = item.icon,
                    containerExtension = "",
                    directSource = item.directSource,
                    seriesId = "",
                    seasonNum = 0,
                    episodeNum = 0,
                    positionMs = 0L,
                    durationMs = 0L
                )
                _epgPrograms.value = repository.getShortEpg(item.streamId)
            } else {
                val savedPos = repository.getSavedPositionMs(
                    serverKey = repository.serverKeyFor(s.credentials),
                    type = item.contentType,
                    id = item.streamId
                )
                _resumePromptPositionMs.value = if (savedPos > 15_000L) savedPos else null
                updateNextEpisode(item.seasonNum, item.episodeNum)
            }
        }
    }

    private fun loadSeriesEpisodes(seriesId: String) {
        viewModelScope.launch {
            val info = repository.getSeriesInfo(seriesId, _activeMedia.value.title, _activeMedia.value.icon)
            allSeriesEpisodes = info.episodesBySeason
            val cur = _activeMedia.value
            updateNextEpisode(cur.seasonNum, cur.episodeNum)
        }
    }

    private fun updateNextEpisode(currentSeason: Int, currentEpisodeNum: Int) {
        if (allSeriesEpisodes.isEmpty()) {
            _nextEpisode.value = null
            return
        }
        val currentList = allSeriesEpisodes[currentSeason].orEmpty()
        val nextInSeason = currentList.firstOrNull { it.episodeNum > currentEpisodeNum }
        if (nextInSeason != null) {
            _nextEpisode.value = nextInSeason
            return
        }
        val nextSeasonKey = allSeriesEpisodes.keys.firstOrNull { it > currentSeason }
        _nextEpisode.value = nextSeasonKey?.let { allSeriesEpisodes[it]?.firstOrNull() }
    }

    fun switchLiveChannel(channel: ChannelItem) {
        prepareActiveMedia(
            ActiveMediaItem(
                contentType = MediaContentType.LIVE,
                streamId = channel.id,
                title = channel.name,
                icon = channel.icon,
                categoryId = channel.categoryId,
                containerExtension = channel.containerExtension,
                directSource = channel.directSource
            )
        )
    }

    fun playNextEpisode() {
        val next = _nextEpisode.value ?: return
        val cur = _activeMedia.value
        prepareActiveMedia(
            ActiveMediaItem(
                contentType = MediaContentType.SERIES,
                streamId = next.id,
                title = next.title,
                icon = next.cover.ifBlank { cur.icon },
                categoryId = cur.categoryId,
                containerExtension = next.containerExtension,
                directSource = next.directSource,
                seriesId = cur.seriesId,
                seasonNum = next.seasonNum,
                episodeNum = next.episodeNum
            )
        )
    }

    fun dismissResumePrompt() {
        _resumePromptPositionMs.value = null
    }

    fun recoverSessionAndReload(onDone: (() -> Unit)? = null) {
        if (recoverJob?.isActive == true) return
        val targetStreamId = _activeMedia.value.streamId
        val previousHost = builtWithHostUrl
        recoverJob = viewModelScope.launch {
            try {
                repository.recoverPlaybackSession(forceRefresh = true)
                val s = repository.settingsFlow.first()
                val cur = _activeMedia.value
                val hostChanged = s.isLoggedIn &&
                    s.credentials.hostUrl.isNotBlank() &&
                    s.credentials.hostUrl != previousHost
                if (s.isLoggedIn && s.credentials.hostUrl.isNotBlank()) {
                    val urls = repository.buildPlaybackUrls(
                        credentials = s.credentials,
                        streamFormat = s.streamFormat,
                        type = cur.contentType,
                        streamId = cur.streamId,
                        directSource = cur.directSource,
                        containerExtension = cur.containerExtension
                    )
                    builtWithHostUrl = s.credentials.hostUrl
                    _activeMedia.value = cur.copy(
                        primaryUrl = urls.primaryUrl,
                        fallbackUrl = urls.fallbackUrl
                    )
                }
                if (cur.streamId == targetStreamId || hostChanged) {
                    _playbackReloadNonce.value = _playbackReloadNonce.value + 1
                }
            } finally {
                onDone?.invoke()
            }
        }
    }

    fun saveProgress(positionMs: Long, durationMs: Long) {
        val cur = _activeMedia.value
        if (cur.contentType == MediaContentType.LIVE) return
        viewModelScope.launch {
            val s = repository.settingsFlow.first()
            repository.saveWatchProgress(
                serverKey = repository.serverKeyFor(s.credentials),
                type = cur.contentType,
                id = cur.streamId,
                name = cur.title,
                icon = cur.icon,
                containerExtension = cur.containerExtension,
                directSource = cur.directSource,
                seriesId = cur.seriesId,
                seasonNum = cur.seasonNum,
                episodeNum = cur.episodeNum,
                positionMs = positionMs,
                durationMs = durationMs
            )
        }
    }

    class Factory(
        private val repository: IptvRepository,
        private val contentType: MediaContentType,
        private val streamId: String,
        private val title: String,
        private val icon: String,
        private val categoryId: String,
        private val containerExtension: String,
        private val directSource: String,
        private val seriesId: String,
        private val seasonNum: Int,
        private val episodeNum: Int
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return PlayerViewModel(
                repository,
                contentType,
                streamId,
                title,
                icon,
                categoryId,
                containerExtension,
                directSource,
                seriesId,
                seasonNum,
                episodeNum
            ) as T
        }
    }
}
