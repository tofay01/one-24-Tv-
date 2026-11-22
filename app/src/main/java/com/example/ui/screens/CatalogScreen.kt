package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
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
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.ObsidianSurfaceElevated
import com.example.ui.theme.OutfitFontFamily
import com.example.ui.theme.TextSecondary
import com.example.ui.viewmodel.CATEGORY_ALL
import com.example.ui.viewmodel.CATEGORY_FAVORITES
import com.example.ui.viewmodel.CATEGORY_RECENT
import com.example.ui.viewmodel.CatalogUiState

private val CatalogBg = Color(0xFF070402)
private val CatalogHeaderBg = Color(0xFF120A04)
private val CatalogSidebarBg = Color(0xFF0E0803)
private val CatalogRowBg = Color(0xFF190E05)
private val CatalogSelectedBg = Color(0xFFF57C00)
private val CatalogNeonCyan = Color(0xFFFFE59E)
private val CatalogNeonBlue = Color(0xFFF5B951)
private val CatalogDeepBlue = Color(0xFFC87B24)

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
    var searchExpanded by rememberSaveable { mutableStateOf(false) }

    val screenTitle = when (contentType) {
        MediaContentType.LIVE -> stringResource(R.string.section_live_tv)
        MediaContentType.VOD -> stringResource(R.string.section_movies)
        MediaContentType.SERIES -> stringResource(R.string.section_series)
    }

    val activePackageTitle = when (uiState.selectedCategoryId) {
        CATEGORY_ALL -> stringResource(R.string.category_all)
        CATEGORY_FAVORITES -> stringResource(R.string.category_favorites)
        CATEGORY_RECENT -> stringResource(R.string.category_recent)
        else -> uiState.categories.firstOrNull { it.categoryId == uiState.selectedCategoryId }?.categoryName
            ?: screenTitle
    }

    if (uiState.pendingUnlockCategory != null) {
        ParentalPinDialog(
            onConfirm = onVerifyPin,
            onDismiss = onDismissPinDialog
        )
    }

    Scaffold(
        containerColor = CatalogBg,
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(CatalogHeaderBg)
                    .windowInsetsPadding(
                        WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal)
                    )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .padding(horizontal = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("catalog_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.back),
                            tint = Color.White
                        )
                    }

                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(end = 10.dp)
                        ) {
                            Text(
                                text = "oNe",
                                fontFamily = OutfitFontFamily,
                                fontWeight = FontWeight.Black,
                                fontSize = 18.sp,
                                color = Color.White
                            )
                            Spacer(modifier = Modifier.width(3.dp))
                            Text(
                                text = "24",
                                fontFamily = OutfitFontFamily,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 16.sp,
                                color = CatalogNeonCyan
                            )
                        }
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = activePackageTitle,
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = screenTitle,
                            style = MaterialTheme.typography.labelSmall,
                            color = CatalogNeonCyan.copy(alpha = 0.85f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(50),
                        color = CatalogSelectedBg,
                        modifier = Modifier.border(1.dp, CatalogNeonBlue.copy(alpha = 0.6f), RoundedCornerShape(50))
                    ) {
                        Text(
                            text = "${uiState.items.size}",
                            fontFamily = OutfitFontFamily,
                            style = MaterialTheme.typography.labelMedium,
                            color = CatalogNeonCyan,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                        )
                    }

                    IconButton(
                        onClick = {
                            if (searchExpanded && uiState.searchQuery.isNotEmpty()) {
                                onSearchChange("")
                            }
                            searchExpanded = !searchExpanded
                        },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("catalog_search_toggle")
                    ) {
                        Icon(
                            imageVector = if (searchExpanded) Icons.Filled.Close else Icons.Filled.Search,
                            contentDescription = stringResource(R.string.search_button),
                            tint = if (searchExpanded || uiState.searchQuery.isNotEmpty()) CatalogNeonCyan else Color.White
                        )
                    }

                    Box {
                        IconButton(
                            onClick = { sortMenuExpanded = true },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("catalog_sort_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Sort,
                                contentDescription = stringResource(R.string.sort_default),
                                tint = Color.White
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

                AnimatedVisibility(visible = searchExpanded || uiState.searchQuery.isNotEmpty()) {
                    SearchInputBar(
                        query = uiState.searchQuery,
                        onQueryChange = onSearchChange
                    )
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(1.5.dp)
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(
                                    CatalogDeepBlue.copy(alpha = 0.25f),
                                    CatalogNeonBlue,
                                    CatalogNeonCyan,
                                    CatalogNeonBlue,
                                    CatalogDeepBlue.copy(alpha = 0.25f)
                                )
                            )
                        )
                )
            }
        }
    ) { innerPadding ->
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        colors = listOf(Color(0xFF1F1004), CatalogBg),
                        radius = 1200f
                    )
                )
                .padding(innerPadding)
        ) {
            val boxWidth = maxWidth
            val isCompactPortrait = boxWidth < 500.dp
            val sidebarWidth = if (isCompactPortrait) {
                (boxWidth * 0.34f).coerceIn(114.dp, 138.dp)
            } else {
                (boxWidth * 0.26f).coerceIn(176.dp, 240.dp)
            }
            val contentWidth = (boxWidth - sidebarWidth - 1.dp).coerceAtLeast(180.dp)

            // Classic Dual-Pane Layout: Packages List + Channels / Movies / Series Content
            Row(modifier = Modifier.fillMaxSize()) {
                PackagesSidebar(
                    categories = uiState.categories,
                    selectedCategoryId = uiState.selectedCategoryId,
                    parentalEnabled = uiState.parentalEnabled,
                    unlockedIds = uiState.unlockedCategoryIds,
                    compact = isCompactPortrait,
                    onSelectCategory = onSelectCategory,
                    modifier = Modifier
                        .width(sidebarWidth)
                        .fillMaxHeight()
                        .background(CatalogSidebarBg)
                )

                Box(
                    modifier = Modifier
                        .width(1.dp)
                        .fillMaxHeight()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    CatalogNeonBlue.copy(alpha = 0.5f),
                                    ObsidianBorder,
                                    CatalogNeonBlue.copy(alpha = 0.25f)
                                )
                            )
                        )
                )

                CatalogContentArea(
                    contentType = contentType,
                    items = uiState.items,
                    availableWidthDp = contentWidth,
                    compact = isCompactPortrait,
                    onToggleFavorite = onToggleFavorite,
                    onItemClick = onItemClick,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                )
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
            Icon(
                imageVector = Icons.Filled.Search,
                contentDescription = null,
                tint = CatalogNeonCyan
            )
        },
        trailingIcon = {
            if (query.isNotEmpty()) {
                IconButton(onClick = { onQueryChange("") }) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = stringResource(R.string.clear_search),
                        tint = Color.White
                    )
                }
            }
        },
        singleLine = true,
        shape = RoundedCornerShape(10.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = CatalogNeonBlue,
            unfocusedBorderColor = ObsidianBorder,
            focusedContainerColor = CatalogRowBg,
            unfocusedContainerColor = CatalogRowBg
        ),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 6.dp)
            .testTag("catalog_search_input")
    )
}

@Composable
private fun PackagesSidebar(
    categories: List<CategoryItem>,
    selectedCategoryId: String,
    parentalEnabled: Boolean,
    unlockedIds: Set<String>,
    compact: Boolean,
    onSelectCategory: (String, CategoryItem?) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF160C04))
                .padding(horizontal = 10.dp, vertical = 8.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            Text(
                text = stringResource(R.string.packages_label),
                style = MaterialTheme.typography.labelLarge,
                color = CatalogNeonCyan,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        HorizontalDivider(color = ObsidianBorder.copy(alpha = 0.6f), thickness = 1.dp)

        LazyColumn(
            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            item(key = CATEGORY_ALL) {
                PackageRowItem(
                    label = stringResource(R.string.category_all),
                    selected = selectedCategoryId == CATEGORY_ALL,
                    locked = false,
                    compact = compact,
                    onClick = { onSelectCategory(CATEGORY_ALL, null) }
                )
            }
            item(key = CATEGORY_FAVORITES) {
                PackageRowItem(
                    label = stringResource(R.string.category_favorites),
                    selected = selectedCategoryId == CATEGORY_FAVORITES,
                    locked = false,
                    compact = compact,
                    onClick = { onSelectCategory(CATEGORY_FAVORITES, null) }
                )
            }
            item(key = CATEGORY_RECENT) {
                PackageRowItem(
                    label = stringResource(R.string.category_recent),
                    selected = selectedCategoryId == CATEGORY_RECENT,
                    locked = false,
                    compact = compact,
                    onClick = { onSelectCategory(CATEGORY_RECENT, null) }
                )
            }
            items(categories, key = { it.categoryId }) { cat ->
                val isLocked = parentalEnabled && cat.isLocked && !unlockedIds.contains(cat.categoryId)
                PackageRowItem(
                    label = cat.categoryName,
                    selected = selectedCategoryId == cat.categoryId,
                    locked = isLocked,
                    compact = compact,
                    onClick = { onSelectCategory(cat.categoryId, cat) }
                )
            }
        }
    }
}

@Composable
private fun PackageRowItem(
    label: String,
    selected: Boolean,
    locked: Boolean,
    compact: Boolean,
    onClick: () -> Unit
) {
    var isFocused by remember { mutableStateOf(false) }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(8.dp))
            .background(
                when {
                    selected -> CatalogSelectedBg
                    isFocused -> CatalogRowBg
                    else -> Color.Transparent
                }
            )
            .border(
                width = if (isFocused || selected) 1.dp else 0.dp,
                color = when {
                    isFocused -> CatalogNeonCyan
                    selected -> CatalogNeonBlue.copy(alpha = 0.7f)
                    else -> Color.Transparent
                },
                shape = RoundedCornerShape(8.dp)
            )
            .onFocusChanged { isFocused = it.isFocused }
            .focusable()
            .clickable(onClick = onClick)
            .padding(horizontal = if (compact) 8.dp else 10.dp, vertical = 10.dp)
            .testTag("category_chip_$label"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (selected) {
                Box(
                    modifier = Modifier
                        .width(3.dp)
                        .height(18.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(CatalogNeonCyan)
                )
                Spacer(modifier = Modifier.width(6.dp))
            }
            Text(
                text = label,
                fontSize = if (compact) 12.sp else 13.5.sp,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                color = if (selected) Color.White else Color(0xFFC5D0E0),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
        if (locked) {
            Spacer(modifier = Modifier.width(4.dp))
            Icon(
                imageVector = Icons.Filled.Lock,
                contentDescription = null,
                tint = AmberGold,
                modifier = Modifier.size(14.dp)
            )
        }
    }
}

@Composable
private fun CatalogContentArea(
    contentType: MediaContentType,
    items: List<ChannelItem>,
    availableWidthDp: Dp,
    compact: Boolean,
    onToggleFavorite: (ChannelItem) -> Unit,
    onItemClick: (ChannelItem) -> Unit,
    modifier: Modifier = Modifier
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
            modifier = modifier.fillMaxSize()
        )
        return
    }

    if (contentType == MediaContentType.LIVE) {
        val columns = if (availableWidthDp >= 560.dp) 2 else 1
        LazyVerticalGrid(
            columns = GridCells.Fixed(columns),
            contentPadding = PaddingValues(if (compact) 8.dp else 12.dp),
            verticalArrangement = Arrangement.spacedBy(7.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = modifier
        ) {
            items(items, key = { it.id }) { channel ->
                LiveChannelCard(
                    channel = channel,
                    compact = compact,
                    onClick = { onItemClick(channel) },
                    onToggleFavorite = { onToggleFavorite(channel) }
                )
            }
        }
    } else {
        val columns = when {
            availableWidthDp >= 720.dp -> 5
            availableWidthDp >= 520.dp -> 4
            availableWidthDp >= 350.dp -> 3
            else -> 2
        }
        LazyVerticalGrid(
            columns = GridCells.Fixed(columns),
            contentPadding = PaddingValues(if (compact) 8.dp else 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = modifier
        ) {
            items(items, key = { it.id }) { item ->
                MediaPosterCard(
                    item = item,
                    compact = compact,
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
    compact: Boolean,
    onClick: () -> Unit,
    onToggleFavorite: () -> Unit
) {
    var isFocused by remember { mutableStateOf(false) }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(10.dp))
            .background(if (isFocused) CatalogSelectedBg else CatalogRowBg)
            .border(
                width = if (isFocused) 1.5.dp else 1.dp,
                color = if (isFocused) CatalogNeonCyan else ObsidianBorder.copy(alpha = 0.7f),
                shape = RoundedCornerShape(10.dp)
            )
            .onFocusChanged { isFocused = it.isFocused }
            .focusable()
            .clickable(onClick = onClick)
            .padding(horizontal = if (compact) 8.dp else 10.dp, vertical = 7.dp)
            .testTag("live_channel_card_${channel.id}"),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            shape = RoundedCornerShape(5.dp),
            color = CatalogSelectedBg.copy(alpha = 0.9f),
            modifier = Modifier.border(0.75.dp, CatalogNeonBlue.copy(alpha = 0.45f), RoundedCornerShape(5.dp))
        ) {
            Text(
                text = "${channel.streamNumber}",
                fontFamily = OutfitFontFamily,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = CatalogNeonCyan,
                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
            )
        }

        Spacer(modifier = Modifier.width(8.dp))

        Box(
            modifier = Modifier
                .size(if (compact) 38.dp else 44.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(Color.White.copy(alpha = 0.08f)),
            contentAlignment = Alignment.Center
        ) {
            if (channel.icon.isNotBlank()) {
                AsyncImage(
                    model = channel.icon,
                    contentDescription = channel.name,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(3.dp)
                )
            } else {
                Icon(
                    imageVector = Icons.Filled.LiveTv,
                    contentDescription = channel.name,
                    tint = TextSecondary,
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        Spacer(modifier = Modifier.width(10.dp))

        Text(
            text = channel.name,
            fontSize = if (compact) 13.sp else 14.5.sp,
            fontWeight = FontWeight.SemiBold,
            color = Color.White,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )

        IconButton(
            onClick = onToggleFavorite,
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .testTag("fav_btn_${channel.id}")
        ) {
            Icon(
                imageVector = if (channel.isFavorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                contentDescription = stringResource(R.string.favorite_toggle),
                tint = if (channel.isFavorite) CrimsonPrimary else TextSecondary,
                modifier = Modifier.size(19.dp)
            )
        }

        if (!compact) {
            Box(
                modifier = Modifier
                    .size(30.dp)
                    .clip(CircleShape)
                    .background(ObsidianSurfaceElevated)
                    .border(1.dp, CatalogNeonBlue.copy(alpha = 0.45f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.PlayArrow,
                    contentDescription = stringResource(R.string.play_now),
                    tint = CatalogNeonCyan,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
private fun MediaPosterCard(
    item: ChannelItem,
    compact: Boolean,
    onClick: () -> Unit,
    onToggleFavorite: () -> Unit
) {
    var isFocused by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(ObsidianCard)
            .border(
                width = if (isFocused) 2.dp else 1.dp,
                color = if (isFocused) CatalogNeonCyan else ObsidianBorder.copy(alpha = 0.75f),
                shape = RoundedCornerShape(10.dp)
            )
            .onFocusChanged { isFocused = it.isFocused }
            .focusable()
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
                        .size(38.dp)
                        .align(Alignment.Center)
                )
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .align(Alignment.BottomCenter)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.86f))
                        )
                    )
            )

            if (item.rating.isNotBlank() && item.rating != "0") {
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = Color.Black.copy(alpha = 0.74f),
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(6.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Star,
                            contentDescription = null,
                            tint = AmberGold,
                            modifier = Modifier.size(11.dp)
                        )
                        Spacer(modifier = Modifier.width(2.dp))
                        Text(
                            text = item.rating.take(4),
                            fontFamily = OutfitFontFamily,
                            fontSize = 10.sp,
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
                    tint = if (item.isFavorite) CrimsonPrimary else Color.White,
                    modifier = Modifier.size(18.dp)
                )
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF0A101B))
                .padding(horizontal = 6.dp, vertical = if (compact) 6.dp else 8.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = item.name,
                fontSize = if (compact) 11.5.sp else 12.5.sp,
                lineHeight = if (compact) 14.sp else 16.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color.White,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
