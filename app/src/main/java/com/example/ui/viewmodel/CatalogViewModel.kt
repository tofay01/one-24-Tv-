package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.UserSettings
import com.example.data.repository.IptvRepository
import com.example.domain.model.CategoryItem
import com.example.domain.model.ChannelItem
import com.example.domain.model.MediaContentType
import com.example.domain.model.SortOrder
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

const val CATEGORY_ALL = "__ALL__"
const val CATEGORY_FAVORITES = "__FAVORITES__"
const val CATEGORY_RECENT = "__RECENT__"
private const val INITIAL_ALL_PAGE_SIZE = 300
private const val PAGE_INCREMENT = 500

data class CatalogUiState(
    val categories: List<CategoryItem> = emptyList(),
    val selectedCategoryId: String = CATEGORY_ALL,
    val searchQuery: String = "",
    val sortOrder: SortOrder = SortOrder.DEFAULT,
    val items: List<ChannelItem> = emptyList(),
    val isLoading: Boolean = false,
    val parentalEnabled: Boolean = false,
    val parentalPin: String = "0000",
    val unlockedCategoryIds: Set<String> = emptySet(),
    val pendingUnlockCategory: CategoryItem? = null
)

@OptIn(ExperimentalCoroutinesApi::class)
class CatalogViewModel(
    private val repository: IptvRepository,
    private val contentType: MediaContentType
) : ViewModel() {

    private val selectedCategoryId = MutableStateFlow(CATEGORY_ALL)
    private val searchQuery = MutableStateFlow("")
    private val sortOrder = MutableStateFlow(SortOrder.DEFAULT)
    private val unlockedCategoryIds = MutableStateFlow<Set<String>>(emptySet())
    private val pendingUnlockCategory = MutableStateFlow<CategoryItem?>(null)
    private val allPageLimit = MutableStateFlow(INITIAL_ALL_PAGE_SIZE)
    private val isSyncingMissing = MutableStateFlow(false)

    private val settings: StateFlow<UserSettings> = repository.settingsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), UserSettings())

    private val categoriesFlow = settings.flatMapLatest { s ->
        if (!s.isLoggedIn) flowOf(emptyList())
        else repository.observeCategories(repository.serverKeyFor(s.credentials), contentType)
    }

    // Indexed SQLite query scoped strictly to the active category/search so switching sections takes <3ms
    private val scopedItemsFlow = combine(
        settings,
        selectedCategoryId,
        searchQuery,
        allPageLimit
    ) { s, catId, query, limit ->
        QuerySpec(s, catId, query.trim(), limit)
    }.flatMapLatest { spec ->
        val s = spec.settings
        if (!s.isLoggedIn) {
            flowOf(emptyList())
        } else {
            val sKey = repository.serverKeyFor(s.credentials)
            when (spec.categoryId) {
                CATEGORY_FAVORITES -> repository.observeFavoriteItemsByType(sKey, contentType)
                CATEGORY_RECENT -> repository.observeRecentChannels(sKey, contentType)
                CATEGORY_ALL -> {
                    if (spec.query.isNotEmpty()) {
                        repository.searchChannelsByName(sKey, contentType, spec.query)
                    } else {
                        repository.observeChannelsLimited(sKey, contentType, spec.limit)
                    }
                }
                else -> repository.observeChannelsByCategory(sKey, contentType, spec.categoryId)
            }
        }
    }

    private val filterControlsFlow = combine(
        selectedCategoryId,
        searchQuery,
        sortOrder,
        unlockedCategoryIds,
        pendingUnlockCategory
    ) { catId, query, sort, unlocked, pending ->
        FilterParams(catId, query, sort, unlocked, pending)
    }

    val uiState: StateFlow<CatalogUiState> = combine(
        categoriesFlow,
        scopedItemsFlow,
        settings,
        filterControlsFlow,
        isSyncingMissing
    ) { cats, scopedItems, userSettings, filters, syncing ->
        val selectedCatObj = cats.firstOrNull { it.categoryId == filters.selectedCategoryId }
        val isBlockedByParental = userSettings.parentalEnabled &&
            selectedCatObj?.isLocked == true &&
            !filters.unlockedCategoryIds.contains(selectedCatObj.categoryId)

        val filtered = if (isBlockedByParental) {
            emptyList()
        } else {
            val lockedCatSet = if (userSettings.parentalEnabled) {
                cats.filter { it.isLocked && !filters.unlockedCategoryIds.contains(it.categoryId) }
                    .mapTo(HashSet()) { it.categoryId }
            } else {
                emptySet()
            }

            val unlockedOnly = if (lockedCatSet.isEmpty()) {
                scopedItems
            } else {
                scopedItems.filter { !lockedCatSet.contains(it.categoryId) }
            }

            val bySearch = if (filters.searchQuery.isBlank() || filters.selectedCategoryId == CATEGORY_ALL) {
                unlockedOnly
            } else {
                val q = filters.searchQuery.trim()
                unlockedOnly.filter { it.name.contains(q, ignoreCase = true) }
            }

            when (filters.sortOrder) {
                SortOrder.DEFAULT -> bySearch
                SortOrder.ASC -> bySearch.sortedBy { it.name.lowercase() }
                SortOrder.DESC -> bySearch.sortedByDescending { it.name.lowercase() }
                SortOrder.NEWEST -> bySearch.sortedByDescending { it.addedTimestamp }
            }
        }

        CatalogUiState(
            categories = cats,
            selectedCategoryId = filters.selectedCategoryId,
            searchQuery = filters.searchQuery,
            sortOrder = filters.sortOrder,
            items = filtered,
            isLoading = syncing && filtered.isEmpty(),
            parentalEnabled = userSettings.parentalEnabled,
            parentalPin = userSettings.parentalPin,
            unlockedCategoryIds = filters.unlockedCategoryIds,
            pendingUnlockCategory = filters.pendingUnlockCategory
        )
    }
        .flowOn(Dispatchers.Default)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), CatalogUiState())

    init {
        viewModelScope.launch {
            isSyncingMissing.value = true
            try {
                repository.ensureContentTypeSyncedIfEmpty(contentType)
                if (contentType != MediaContentType.LIVE) {
                    repository.refreshVodAndSeriesPostersIfNeeded()
                }
            } finally {
                isSyncingMissing.value = false
            }
        }
    }

    fun selectCategory(categoryId: String, categoryObj: CategoryItem? = null) {
        val state = uiState.value
        if (state.parentalEnabled &&
            categoryObj != null &&
            categoryObj.isLocked &&
            !state.unlockedCategoryIds.contains(categoryId)
        ) {
            pendingUnlockCategory.value = categoryObj
        } else {
            selectedCategoryId.value = categoryId
        }
    }

    fun loadMoreItems() {
        if (selectedCategoryId.value == CATEGORY_ALL && searchQuery.value.isBlank()) {
            allPageLimit.value = (allPageLimit.value + PAGE_INCREMENT).coerceAtMost(20_000)
        }
    }

    fun verifyPinAndUnlock(enteredPin: String): Boolean {
        val state = uiState.value
        val target = state.pendingUnlockCategory ?: return false
        return if (enteredPin == state.parentalPin) {
            unlockedCategoryIds.value = state.unlockedCategoryIds + target.categoryId
            selectedCategoryId.value = target.categoryId
            pendingUnlockCategory.value = null
            true
        } else {
            false
        }
    }

    fun dismissPinDialog() {
        pendingUnlockCategory.value = null
    }

    fun updateSearchQuery(query: String) {
        searchQuery.value = query
    }

    fun updateSortOrder(order: SortOrder) {
        sortOrder.value = order
    }

    fun toggleFavorite(item: ChannelItem) {
        viewModelScope.launch {
            val sKey = repository.serverKeyFor(settings.value.credentials)
            repository.toggleFavorite(sKey, item)
        }
    }

    fun toggleCategoryLock(category: CategoryItem) {
        viewModelScope.launch {
            val sKey = repository.serverKeyFor(settings.value.credentials)
            repository.toggleCategoryLock(sKey, category)
        }
    }

    fun requestPosterFallback(item: ChannelItem, failedUrl: String = "") {
        if (item.type == MediaContentType.LIVE) return
        viewModelScope.launch {
            repository.enrichMissingPoster(item, failedUrl)
        }
    }

    suspend fun enrichMissingPosterSuspend(item: ChannelItem, failedUrl: String = "") {
        if (item.type == MediaContentType.LIVE) return
        repository.enrichMissingPoster(item, failedUrl)
    }

    private data class QuerySpec(
        val settings: UserSettings,
        val categoryId: String,
        val query: String,
        val limit: Int
    )

    private data class FilterParams(
        val selectedCategoryId: String,
        val searchQuery: String,
        val sortOrder: SortOrder,
        val unlockedCategoryIds: Set<String>,
        val pendingUnlockCategory: CategoryItem?
    )

    class Factory(
        private val repository: IptvRepository,
        private val contentType: MediaContentType
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return CatalogViewModel(repository, contentType) as T
        }
    }
}
