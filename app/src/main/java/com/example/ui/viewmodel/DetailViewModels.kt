package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.UserSettings
import com.example.data.remote.TitlePosterResolver
import com.example.data.repository.IptvRepository
import com.example.domain.model.MediaContentType
import com.example.domain.model.SeriesInfoDetail
import com.example.domain.model.VodInfoDetail
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class MovieDetailViewModel(
    private val repository: IptvRepository,
    private val vodId: String,
    private val fallbackName: String,
    private val fallbackIcon: String,
    private val categoryId: String,
    private val containerExtension: String,
    private val directSource: String,
    private val rating: String
) : ViewModel() {

    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _detail = MutableStateFlow(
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
            rating = rating,
            youtubeTrailer = "",
            containerExtension = containerExtension.ifBlank { "mp4" },
            directSource = directSource
        )
    )
    val detail: StateFlow<VodInfoDetail> = _detail.asStateFlow()

    private val _savedPositionMs = MutableStateFlow(0L)
    val savedPositionMs: StateFlow<Long> = _savedPositionMs.asStateFlow()

    private val _castPhotos = MutableStateFlow<Map<String, String>>(emptyMap())
    val castPhotos: StateFlow<Map<String, String>> = _castPhotos.asStateFlow()

    private val settings: StateFlow<UserSettings> = repository.settingsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), UserSettings())

    val isFavorite: StateFlow<Boolean> = settings.flatMapLatest { s ->
        if (!s.isLoggedIn) flowOf(false)
        else repository.observeFavorites(repository.serverKeyFor(s.credentials)).map { list ->
            list.any { it.type == MediaContentType.VOD && it.id == vodId }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    init {
        loadDetail()
    }

    private fun loadDetail() {
        viewModelScope.launch {
            _isLoading.value = true
            val info = repository.getVodInfo(vodId, fallbackName, fallbackIcon)
            _detail.value = info.copy(
                containerExtension = info.containerExtension.ifBlank { containerExtension.ifBlank { "mp4" } },
                directSource = info.directSource.ifBlank { directSource },
                rating = info.rating.ifBlank { rating }
            )
            val sKey = repository.serverKeyFor(settings.value.credentials)
            _savedPositionMs.value = repository.getSavedPositionMs(sKey, MediaContentType.VOD, vodId)
            _isLoading.value = false
            val actorNames = info.cast
                .split(',', '،', ';')
                .map { it.trim() }
                .filter { it.length >= 2 }
                .distinct()
                .take(10)
            if (actorNames.isNotEmpty()) {
                val resolved = coroutineScope {
                    actorNames.map { actor ->
                        async {
                            actor to runCatching { TitlePosterResolver.resolveActorPhoto(actor) }.getOrDefault("")
                        }
                    }.awaitAll()
                }.filter { it.second.isNotBlank() }.toMap()
                if (resolved.isNotEmpty()) {
                    _castPhotos.value = resolved
                }
            }
        }
    }

    fun toggleFavorite() {
        viewModelScope.launch {
            val sKey = repository.serverKeyFor(settings.value.credentials)
            val d = _detail.value
            repository.toggleFavoriteByFields(
                serverKey = sKey,
                type = MediaContentType.VOD,
                id = vodId,
                name = d.name,
                icon = d.cover,
                categoryId = categoryId,
                containerExtension = d.containerExtension,
                directSource = d.directSource,
                rating = d.rating,
                currentlyFavorite = isFavorite.value
            )
        }
    }

    class Factory(
        private val repository: IptvRepository,
        private val vodId: String,
        private val fallbackName: String,
        private val fallbackIcon: String,
        private val categoryId: String,
        private val containerExtension: String,
        private val directSource: String,
        private val rating: String
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return MovieDetailViewModel(
                repository,
                vodId,
                fallbackName,
                fallbackIcon,
                categoryId,
                containerExtension,
                directSource,
                rating
            ) as T
        }
    }
}

@OptIn(ExperimentalCoroutinesApi::class)
class SeriesDetailViewModel(
    private val repository: IptvRepository,
    private val seriesId: String,
    private val fallbackName: String,
    private val fallbackIcon: String,
    private val categoryId: String,
    private val rating: String
) : ViewModel() {

    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _detail = MutableStateFlow(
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
            rating = rating,
            episodesBySeason = emptyMap()
        )
    )
    val detail: StateFlow<SeriesInfoDetail> = _detail.asStateFlow()

    private val _selectedSeason = MutableStateFlow<Int?>(null)
    val selectedSeason: StateFlow<Int?> = _selectedSeason.asStateFlow()

    private val settings: StateFlow<UserSettings> = repository.settingsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), UserSettings())

    val isFavorite: StateFlow<Boolean> = settings.flatMapLatest { s ->
        if (!s.isLoggedIn) flowOf(false)
        else repository.observeFavorites(repository.serverKeyFor(s.credentials)).map { list ->
            list.any { it.type == MediaContentType.SERIES && it.id == seriesId }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    val episodeProgressMap: StateFlow<Map<String, Float>> = settings.flatMapLatest { s ->
        if (!s.isLoggedIn) flowOf(emptyMap())
        else repository.observeWatchHistory(repository.serverKeyFor(s.credentials)).map { list ->
            list.filter { it.type == MediaContentType.SERIES }
                .associate { it.id to it.progressFraction }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyMap())

    init {
        loadDetail()
    }

    private fun loadDetail() {
        viewModelScope.launch {
            _isLoading.value = true
            val info = repository.getSeriesInfo(seriesId, fallbackName, fallbackIcon)
            _detail.value = info.copy(rating = info.rating.ifBlank { rating })
            if (_selectedSeason.value == null) {
                _selectedSeason.value = info.episodesBySeason.keys.firstOrNull()
            }
            _isLoading.value = false
        }
    }

    fun selectSeason(season: Int) {
        _selectedSeason.value = season
    }

    fun toggleFavorite() {
        viewModelScope.launch {
            val sKey = repository.serverKeyFor(settings.value.credentials)
            val d = _detail.value
            repository.toggleFavoriteByFields(
                serverKey = sKey,
                type = MediaContentType.SERIES,
                id = seriesId,
                name = d.name,
                icon = d.cover,
                categoryId = categoryId,
                rating = d.rating,
                currentlyFavorite = isFavorite.value
            )
        }
    }

    class Factory(
        private val repository: IptvRepository,
        private val seriesId: String,
        private val fallbackName: String,
        private val fallbackIcon: String,
        private val categoryId: String,
        private val rating: String
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return SeriesDetailViewModel(
                repository,
                seriesId,
                fallbackName,
                fallbackIcon,
                categoryId,
                rating
            ) as T
        }
    }
}
