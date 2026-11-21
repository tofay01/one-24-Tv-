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
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

const val CATEGORY_ALL = "__ALL__"
const val CATEGORY_FAVORITES = "__FAVORITES__"
const val CATEGORY_RECENT = "__RECENT__"

data class CatalogUiState(
    val categories: List<CategoryItem> = emptyList(),
    val selectedCategoryId: String = CATEGORY_ALL,
    val searchQuery: String = "",
    val sortOrder: SortOrder = SortOrder.DEFAULT,
    val items: List<ChannelItem> = emptyList(),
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

    private val settings: StateFlow<UserSettings> = repository.settingsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), UserSettings())

    private val categoriesFlow = settings.flatMapLatest { s ->
        if (!s.isLoggedIn) flowOf(emptyList())
        else repository.observeCategories(repository.serverKeyFor(s.credentials), contentType)
    }

    private val channelsFlow = settings.flatMapLatest { s ->
        if (!s.isLoggedIn) flowOf(emptyList())
        else repository.observeChannels(repository.serverKeyFor(s.credentials), contentType)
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
        channelsFlow,
        settings,
        filterControlsFlow
    ) { cats, allItems, userSettings, filters ->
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

            val byCategory = when (filters.selectedCategoryId) {
                CATEGORY_ALL -> allItems.filter { !lockedCatSet.contains(it.categoryId) }
                CATEGORY_FAVORITES -> allItems.filter { it.isFavorite && !lockedCatSet.contains(it.categoryId) }
                CATEGORY_RECENT -> allItems
                    .filter { !lockedCatSet.contains(it.categoryId) }
                    .sortedByDescending { it.addedTimestamp }
                    .take(120)
                else -> allItems.filter { it.categoryId == filters.selectedCategoryId }
            }

            val bySearch = if (filters.searchQuery.isBlank()) {
                byCategory
            } else {
                val q = filters.searchQuery.trim()
                byCategory.filter { it.name.contains(q, ignoreCase = true) }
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
            parentalEnabled = userSettings.parentalEnabled,
            parentalPin = userSettings.parentalPin,
            unlockedCategoryIds = filters.unlockedCategoryIds,
            pendingUnlockCategory = filters.pendingUnlockCategory
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), CatalogUiState())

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
