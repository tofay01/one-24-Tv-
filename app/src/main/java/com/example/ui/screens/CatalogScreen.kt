package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Sort
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.LiveTv
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Tv
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.domain.model.CategoryItem
import com.example.domain.model.ChannelItem
import com.example.domain.model.MediaContentType
import com.example.domain.model.SortOrder
import com.example.ui.components.EmptyStateView
import com.example.ui.components.ParentalPinDialog
import com.example.ui.theme.AmberGold
import com.example.ui.theme.CrimsonPrimary
import com.example.ui.theme.ObsidianBackground
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianSurfaceElevated
import com.example.ui.theme.OutfitFontFamily
import com.example.ui.theme.TextSecondary
import com.example.ui.viewmodel.CATEGORY_ALL
import com.example.ui.viewmodel.CATEGORY_FAVORITES
import com.example.ui.viewmodel.CATEGORY_RECENT
import com.example.ui.viewmodel.CatalogUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CatalogScreen(
    contentType: MediaContentType,
    uiState: CatalogUiState,
    onBack: () -> Unit,
    onSelectCategory: (String, CategoryItem?) -> Unit,
    onVerifyPin: (String) -> Boolean,
    onDismissPinDialog: () -> Unit,
    onSearchChange: (String) -> Unit,
    onSortChange: (SortOrder) -> Unit,
    onToggleFavorite: (ChannelItem) -> Unit,
    onItemClick: (ChannelItem) -> Unit
) {
    var sortMenuExpanded by remember { mutableStateOf(false) }

    val screenTitle = when (contentType) {
        MediaContentType.LIVE -> stringResource(R.string.section_live_tv)
        MediaContentType.VOD -> stringResource(R.string.section_movies)
        MediaContentType.SERIES -> stringResource(R.string.section_series)
    }

    if (uiState.pendingUnlockCategory != null) {
        ParentalPinDialog(
            onConfirm = onVerifyPin,
            onDismiss = onDismissPinDialog
        )
    }

    Scaffold(
        containerColor = ObsidianBackground,
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = ObsidianSurface,
                    titleContentColor = MaterialTheme.colorScheme.onSurface
                ),
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("catalog_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.back)
                        )
                    }
                },
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = screenTitle,
                            style = MaterialTheme.typography.titleLarge,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = ObsidianSurfaceElevated
                        ) {
                            Text(
                                text = "${uiState.items.size}",
                                fontFamily = OutfitFontFamily,
                                style = MaterialTheme.typography.labelMedium,
                                color = AmberGold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                    }
                },
                actions = {
                    Box {
                        IconButton(
                            onClick = { sortMenuExpanded = true },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("catalog_sort_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Sort,
                                contentDescription = stringResource(R.string.sort_default)
                            )
                        }
                        DropdownMenu(
                            expanded = sortMenuExpanded,
                            onDismissRequest = { sortMenuExpanded = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text(stringResource(R.string.sort_default)) },
                                onClick = {
                                    onSortChange(SortOrder.DEFAULT)
                                    sortMenuExpanded = false
                                }
                            )
                            DropdownMenuItem(
                                text = { Text(stringResource(R.string.sort_az)) },
                                onClick = {
                                    onSortChange(SortOrder.ASC)
                                    sortMenuExpanded = false
                                }
                            )
                            DropdownMenuItem(
                                text = { Text(stringResource(R.string.sort_za)) },
                                onClick = {
                                    onSortChange(SortOrder.DESC)
                                    sortMenuExpanded = false
                                }
                            )
                            DropdownMenuItem(
                                text = { Text(stringResource(R.string.sort_newest)) },
                                onClick = {
                                    onSortChange(SortOrder.NEWEST)
                                    sortMenuExpanded = false
                                }
                            )
                        }
                    }
                }
            )
        }
    ) { innerPadding ->
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            val boxWidth = maxWidth
            val isWideScreen = boxWidth >= 720.dp

            if (isWideScreen) {
                Row(modifier = Modifier.fillMaxSize()) {
                    CategorySidebar(
                        categories = uiState.categories,
                        selectedCategoryId = uiState.selectedCategoryId,
                        parentalEnabled = uiState.parentalEnabled,
                        unlockedIds = uiState.unlockedCategoryIds,
                        onSelectCategory = onSelectCategory,
                        modifier = Modifier
                            .width(240.dp)
                            .fillMaxHeight()
                            .background(ObsidianSurface)
                            .border(1.dp, ObsidianBorder)
                    )
                    Column(modifier = Modifier.weight(1f).fillMaxHeight()) {
                        SearchInputBar(
                            query = uiState.searchQuery,
                            onQueryChange = onSearchChange
                        )
                        CatalogContentArea(
                            contentType = contentType,
                            items = uiState.items,
                            availableWidthDp = boxWidth - 240.dp,
                            onToggleFavorite = onToggleFavorite,
                            onItemClick = onItemClick
                        )
                    }
                }
            } else {
                Column(modifier = Modifier.fillMaxSize()) {
                    SearchInputBar(
                        query = uiState.searchQuery,
                        onQueryChange = onSearchChange
                    )
                    CategoryChipsRow(
                        categories = uiState.categories,
                        selectedCategoryId = uiState.selectedCategoryId,
                        parentalEnabled = uiState.parentalEnabled,
                        unlockedIds = uiState.unlockedCategoryIds,
                        onSelectCategory = onSelectCategory
                    )
                    CatalogContentArea(
                        contentType = contentType,
                        items = uiState.items,
                        availableWidthDp = boxWidth,
                        onToggleFavorite = onToggleFavorite,
                        onItemClick = onItemClick
                    )
                }
            }
        }
    }
}

@Composable
private fun SearchInputBar(
    query: String,
    onQueryChange: (String) -> Unit
) {
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        placeholder = { Text(stringResource(R.string.search_hint)) },
        leadingIcon = {
            Icon(Icons.Filled.Search, contentDescription = null)
        },
        trailingIcon = {
            if (query.isNotEmpty()) {
                IconButton(onClick = { onQueryChange("") }) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = stringResource(R.string.clear_search)
                    )
                }
            }
        },
        singleLine = true,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 8.dp)
            .testTag("catalog_search_input")
    )
}

@Composable
private fun CategoryChipsRow(
    categories: List<CategoryItem>,
    selectedCategoryId: String,
    parentalEnabled: Boolean,
    unlockedIds: Set<String>,
    onSelectCategory: (String, CategoryItem?) -> Unit
) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item(key = CATEGORY_ALL) {
            CategoryChip(
                label = stringResource(R.string.category_all),
                selected = selectedCategoryId == CATEGORY_ALL,
                locked = false,
                onClick = { onSelectCategory(CATEGORY_ALL, null) }
            )
        }
        item(key = CATEGORY_FAVORITES) {
            CategoryChip(
                label = stringResource(R.string.category_favorites),
                selected = selectedCategoryId == CATEGORY_FAVORITES,
                locked = false,
                onClick = { onSelectCategory(CATEGORY_FAVORITES, null) }
            )
        }
        item(key = CATEGORY_RECENT) {
            CategoryChip(
                label = stringResource(R.string.category_recent),
                selected = selectedCategoryId == CATEGORY_RECENT,
                locked = false,
                onClick = { onSelectCategory(CATEGORY_RECENT, null) }
            )
        }
        items(categories, key = { it.categoryId }) { cat ->
            val isLocked = parentalEnabled && cat.isLocked && !unlockedIds.contains(cat.categoryId)
            CategoryChip(
                label = cat.categoryName,
                selected = selectedCategoryId == cat.categoryId,
                locked = isLocked,
                onClick = { onSelectCategory(cat.categoryId, cat) }
            )
        }
    }
}

@Composable
private fun CategoryChip(
    label: String,
    selected: Boolean,
    locked: Boolean,
    onClick: () -> Unit
) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = {
            Text(
                text = label,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        },
        trailingIcon = if (locked) {
            {
                Icon(
                    imageVector = Icons.Filled.Lock,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
            }
        } else null,
        colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = CrimsonPrimary,
            selectedLabelColor = Color.White
        ),
        modifier = Modifier.testTag("category_chip_$label")
    )
}

@Composable
private fun CategorySidebar(
    categories: List<CategoryItem>,
    selectedCategoryId: String,
    parentalEnabled: Boolean,
    unlockedIds: Set<String>,
    onSelectCategory: (String, CategoryItem?) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        contentPadding = PaddingValues(10.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
        modifier = modifier
    ) {
        item {
            SidebarCategoryRow(
                label = stringResource(R.string.category_all),
                selected = selectedCategoryId == CATEGORY_ALL,
                locked = false,
                onClick = { onSelectCategory(CATEGORY_ALL, null) }
            )
        }
        item {
            SidebarCategoryRow(
                label = stringResource(R.string.category_favorites),
                selected = selectedCategoryId == CATEGORY_FAVORITES,
                locked = false,
                onClick = { onSelectCategory(CATEGORY_FAVORITES, null) }
            )
        }
        item {
            SidebarCategoryRow(
                label = stringResource(R.string.category_recent),
                selected = selectedCategoryId == CATEGORY_RECENT,
                locked = false,
                onClick = { onSelectCategory(CATEGORY_RECENT, null) }
            )
        }
        items(categories, key = { it.categoryId }) { cat ->
            val isLocked = parentalEnabled && cat.isLocked && !unlockedIds.contains(cat.categoryId)
            SidebarCategoryRow(
                label = cat.categoryName,
                selected = selectedCategoryId == cat.categoryId,
                locked = isLocked,
                onClick = { onSelectCategory(cat.categoryId, cat) }
            )
        }
    }
}

@Composable
private fun SidebarCategoryRow(
    label: String,
    selected: Boolean,
    locked: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(if (selected) CrimsonPrimary else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        if (locked) {
            Icon(
                imageVector = Icons.Filled.Lock,
                contentDescription = null,
                tint = AmberGold,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

@Composable
private fun CatalogContentArea(
    contentType: MediaContentType,
    items: List<ChannelItem>,
    availableWidthDp: androidx.compose.ui.unit.Dp,
    onToggleFavorite: (ChannelItem) -> Unit,
    onItemClick: (ChannelItem) -> Unit
) {
    if (items.isEmpty()) {
        val emptyIcon = when (contentType) {
            MediaContentType.LIVE -> Icons.Filled.LiveTv
            MediaContentType.VOD -> Icons.Filled.Movie
            MediaContentType.SERIES -> Icons.Filled.Tv
        }
        EmptyStateView(
            icon = emptyIcon,
            title = stringResource(R.string.empty_list_title),
            subtitle = stringResource(R.string.empty_list_subtitle),
            modifier = Modifier.fillMaxSize()
        )
        return
    }

    if (contentType == MediaContentType.LIVE) {
        val columns = if (availableWidthDp >= 600.dp) 2 else 1
        LazyVerticalGrid(
            columns = GridCells.Fixed(columns),
            contentPadding = PaddingValues(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(items, key = { it.id }) { channel ->
                LiveChannelCard(
                    channel = channel,
                    onClick = { onItemClick(channel) },
                    onToggleFavorite = { onToggleFavorite(channel) }
                )
            }
        }
    } else {
        val columns = when {
            availableWidthDp >= 900.dp -> 5
            availableWidthDp >= 600.dp -> 4
            else -> 2
        }
        LazyVerticalGrid(
            columns = GridCells.Fixed(columns),
            contentPadding = PaddingValues(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(items, key = { it.id }) { item ->
                MediaPosterCard(
                    item = item,
                    onClick = { onItemClick(item) },
                    onToggleFavorite = { onToggleFavorite(item) }
                )
            }
        }
    }
}

@Composable
private fun LiveChannelCard(
    channel: ChannelItem,
    onClick: () -> Unit,
    onToggleFavorite: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(ObsidianCard)
            .border(1.dp, ObsidianBorder, RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(12.dp)
            .testTag("live_channel_card_${channel.id}"),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(56.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(ObsidianSurfaceElevated),
            contentAlignment = Alignment.Center
        ) {
            if (channel.icon.isNotBlank()) {
                AsyncImage(
                    model = channel.icon,
                    contentDescription = channel.name,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(4.dp)
                )
            } else {
                Icon(
                    imageVector = Icons.Filled.LiveTv,
                    contentDescription = channel.name,
                    tint = TextSecondary,
                    modifier = Modifier.size(28.dp)
                )
            }
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = CrimsonPrimary.copy(alpha = 0.2f)
                ) {
                    Text(
                        text = "#${channel.streamNumber}",
                        fontFamily = OutfitFontFamily,
                        style = MaterialTheme.typography.labelSmall,
                        color = CrimsonPrimary,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = channel.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        IconButton(
            onClick = onToggleFavorite,
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .testTag("fav_btn_${channel.id}")
        ) {
            Icon(
                imageVector = if (channel.isFavorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                contentDescription = stringResource(R.string.favorite_toggle),
                tint = if (channel.isFavorite) CrimsonPrimary else TextSecondary
            )
        }

        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(ObsidianSurfaceElevated),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Filled.PlayArrow,
                contentDescription = stringResource(R.string.play_now),
                tint = AmberGold,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
private fun MediaPosterCard(
    item: ChannelItem,
    onClick: () -> Unit,
    onToggleFavorite: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(ObsidianCard)
            .border(1.dp, ObsidianBorder, RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .testTag("poster_card_${item.id}")
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(0.68f)
                .background(ObsidianSurfaceElevated)
        ) {
            if (item.icon.isNotBlank()) {
                AsyncImage(
                    model = item.icon,
                    contentDescription = item.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                Icon(
                    imageVector = if (item.type == MediaContentType.VOD) Icons.Filled.Movie else Icons.Filled.Tv,
                    contentDescription = item.name,
                    tint = TextSecondary,
                    modifier = Modifier
                        .size(44.dp)
                        .align(Alignment.Center)
                )
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(64.dp)
                    .align(Alignment.BottomCenter)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.85f))
                        )
                    )
            )

            if (item.rating.isNotBlank() && item.rating != "0") {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = Color.Black.copy(alpha = 0.72f),
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(8.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Star,
                            contentDescription = null,
                            tint = AmberGold,
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(
                            text = item.rating.take(4),
                            fontFamily = OutfitFontFamily,
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White
                        )
                    }
                }
            }

            IconButton(
                onClick = onToggleFavorite,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .minimumInteractiveComponentSize()
                    .testTag("poster_fav_btn_${item.id}")
            ) {
                Icon(
                    imageVector = if (item.isFavorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                    contentDescription = stringResource(R.string.favorite_toggle),
                    tint = if (item.isFavorite) CrimsonPrimary else Color.White
                )
            }
        }

        Text(
            text = item.name,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp)
        )
    }
}
