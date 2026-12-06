package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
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
import androidx.compose.foundation.layout.heightIn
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
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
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
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import kotlinx.coroutines.delay
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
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
import androidx.compose.ui.zIndex
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.R
import com.example.data.remote.NetworkModule
import com.example.domain.model.CategoryItem
import com.example.domain.model.ChannelItem
import com.example.domain.model.MediaContentType
import com.example.domain.model.SortOrder
import com.example.ui.components.EmptyStateView
import com.example.ui.components.ParentalPinDialog
import com.example.ui.components.onDpadConfirmKeyDown
import com.example.ui.components.onDpadConfirmKeyUp
import com.example.ui.theme.AmberGold
import com.example.ui.theme.CinzelFontFamily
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
private val CatalogSelectedBg = Color(0xFF9A4D00)
private val CatalogFocusedBg = Color(0xFFFF6D00)
private val CatalogFocusBorder = Color(0xFFFFE57F)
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
    onItemClick: (ChannelItem) -> Unit,
    onLoadMore: () -> Unit = {},
    onRequestPosterFallback: (ChannelItem) -> Unit = {},
    onRequestPosterFallbackWithUrl: ((ChannelItem, String) -> Unit)? = null,
    onRequestPosterFallbackSuspend: (suspend (ChannelItem, String) -> Unit)? = null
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
                        .heightIn(min = 60.dp)
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CatalogHeaderIconButton(
                        icon = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = stringResource(R.string.back),
                        tint = Color.White,
                        testTag = "catalog_back_button",
                        onClick = onBack
                    )

                    Spacer(modifier = Modifier.width(4.dp))

                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color(0xFF221307))
                                .border(1.dp, CatalogNeonBlue.copy(alpha = 0.65f), RoundedCornerShape(8.dp))
                                .padding(horizontal = 10.dp, vertical = 5.dp)
                                .testTag("catalog_brand_badge")
                        ) {
                            com.example.ui.components.Luxury3DGoldText(
                                text = "ONE 24 Tv GOLD",
                                fontSize = 13.sp,
                                letterSpacing = 0.8.sp,
                                depthDp = 1.4.dp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Box(
                        modifier = Modifier
                            .width(1.dp)
                            .height(26.dp)
                            .background(CatalogNeonBlue.copy(alpha = 0.45f))
                    )

                    Spacer(modifier = Modifier.width(12.dp))

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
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

                    Spacer(modifier = Modifier.width(8.dp))

                    Surface(
                        shape = RoundedCornerShape(50),
                        color = CatalogSelectedBg.copy(alpha = 0.45f),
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

                    CatalogHeaderIconButton(
                        icon = if (searchExpanded) Icons.Filled.Close else Icons.Filled.Search,
                        contentDescription = stringResource(R.string.search_button),
                        tint = if (searchExpanded || uiState.searchQuery.isNotEmpty()) CatalogNeonCyan else Color.White,
                        testTag = "catalog_search_toggle",
                        onClick = {
                            if (searchExpanded && uiState.searchQuery.isNotEmpty()) {
                                onSearchChange("")
                            }
                            searchExpanded = !searchExpanded
                        }
                    )

                    Box {
                        CatalogHeaderIconButton(
                            icon = Icons.AutoMirrored.Filled.Sort,
                            contentDescription = stringResource(R.string.sort_default),
                            tint = Color.White,
                            testTag = "catalog_sort_button",
                            onClick = { sortMenuExpanded = true }
                        )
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

                val searchFocusRequester = remember { FocusRequester() }
                LaunchedEffect(searchExpanded) {
                    if (searchExpanded) {
                        androidx.compose.runtime.withFrameNanos { }
                        runCatching { searchFocusRequester.requestFocus() }
                    }
                }
                AnimatedVisibility(visible = searchExpanded || uiState.searchQuery.isNotEmpty()) {
                    SearchInputBar(
                        query = uiState.searchQuery,
                        onQueryChange = onSearchChange,
                        focusRequester = searchFocusRequester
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
                (boxWidth * 0.25f).coerceIn(176.dp, 236.dp)
            }
            val contentWidth = (boxWidth - sidebarWidth - 1.dp).coerceAtLeast(180.dp)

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
                    selectedCategoryId = uiState.selectedCategoryId,
                    sortOrder = uiState.sortOrder,
                    isLoading = uiState.isLoading,
                    availableWidthDp = contentWidth,
                    compact = isCompactPortrait,
                    onLoadMore = onLoadMore,
                    onToggleFavorite = onToggleFavorite,
                    onItemClick = onItemClick,
                    onRequestPosterFallback = { item, failedUrl ->
                        if (onRequestPosterFallbackWithUrl != null) {
                            onRequestPosterFallbackWithUrl(item, failedUrl)
                        } else {
                            onRequestPosterFallback(item)
                        }
                    },
                    onRequestPosterFallbackSuspend = onRequestPosterFallbackSuspend,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                )
            }
        }
    }
}

@Composable
private fun CatalogHeaderIconButton(
    icon: ImageVector,
    contentDescription: String,
    tint: Color,
    testTag: String,
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()

    IconButton(
        onClick = onClick,
        interactionSource = interactionSource,
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .then(
                if (isFocused) {
                    Modifier
                        .clip(CircleShape)
                        .background(CatalogFocusedBg.copy(alpha = 0.45f))
                        .border(2.dp, CatalogFocusBorder, CircleShape)
                } else {
                    Modifier
                }
            )
            .testTag(testTag)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = tint
        )
    }
}

@Composable
private fun SearchInputBar(
    query: String,
    onQueryChange: (String) -> Unit,
    focusRequester: FocusRequester = remember { FocusRequester() }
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
            .focusRequester(focusRequester)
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
    val selectedRowFocusRequester = remember { FocusRequester() }

    LaunchedEffect(Unit) {
        androidx.compose.runtime.withFrameNanos { }
        runCatching { selectedRowFocusRequester.requestFocus() }
    }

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
                    focusRequester = if (selectedCategoryId == CATEGORY_ALL) selectedRowFocusRequester else null,
                    onClick = { onSelectCategory(CATEGORY_ALL, null) }
                )
            }
            item(key = CATEGORY_FAVORITES) {
                PackageRowItem(
                    label = stringResource(R.string.category_favorites),
                    selected = selectedCategoryId == CATEGORY_FAVORITES,
                    locked = false,
                    compact = compact,
                    focusRequester = if (selectedCategoryId == CATEGORY_FAVORITES) selectedRowFocusRequester else null,
                    onClick = { onSelectCategory(CATEGORY_FAVORITES, null) }
                )
            }
            item(key = CATEGORY_RECENT) {
                PackageRowItem(
                    label = stringResource(R.string.category_recent),
                    selected = selectedCategoryId == CATEGORY_RECENT,
                    locked = false,
                    compact = compact,
                    focusRequester = if (selectedCategoryId == CATEGORY_RECENT) selectedRowFocusRequester else null,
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
                    focusRequester = if (selectedCategoryId == cat.categoryId) selectedRowFocusRequester else null,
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
    focusRequester: FocusRequester? = null,
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()
    val scale by animateFloatAsState(targetValue = if (isFocused) 1.03f else 1f, label = "pkg_focus_scale")

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .then(if (focusRequester != null) Modifier.focusRequester(focusRequester) else Modifier)
            .scale(scale)
            .zIndex(if (isFocused) 2f else 0f)
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(8.dp))
            .background(
                when {
                    isFocused -> CatalogFocusedBg
                    selected -> CatalogSelectedBg
                    else -> Color.Transparent
                }
            )
            .border(
                width = when {
                    isFocused -> 2.5.dp
                    selected -> 1.dp
                    else -> 0.dp
                },
                color = when {
                    isFocused -> CatalogFocusBorder
                    selected -> CatalogNeonBlue.copy(alpha = 0.8f)
                    else -> Color.Transparent
                },
                shape = RoundedCornerShape(8.dp)
            )
            .onDpadConfirmKeyDown(onConfirm = onClick)
            .clickable(
                interactionSource = interactionSource,
                indication = LocalIndication.current,
                onClick = onClick
            )
            .padding(horizontal = if (compact) 8.dp else 10.dp, vertical = 10.dp)
            .testTag("category_chip_$label"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (selected || isFocused) {
                Box(
                    modifier = Modifier
                        .width(4.dp)
                        .height(18.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(if (isFocused) Color.White else CatalogNeonCyan)
                )
                Spacer(modifier = Modifier.width(6.dp))
            }
            Text(
                text = label,
                fontSize = if (compact) 12.sp else 13.5.sp,
                fontWeight = if (selected || isFocused) FontWeight.Bold else FontWeight.Medium,
                color = if (selected || isFocused) Color.White else Color(0xFFD6C8B8),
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
    selectedCategoryId: String,
    sortOrder: SortOrder,
    isLoading: Boolean,
    availableWidthDp: Dp,
    compact: Boolean,
    onLoadMore: () -> Unit,
    onToggleFavorite: (ChannelItem) -> Unit,
    onItemClick: (ChannelItem) -> Unit,
    onRequestPosterFallback: (ChannelItem, String) -> Unit,
    onRequestPosterFallbackSuspend: (suspend (ChannelItem, String) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    if (isLoading && items.isEmpty()) {
        Box(
            modifier = modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(color = CatalogNeonBlue)
        }
        return
    }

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

    val gridState = rememberLazyGridState()

    LaunchedEffect(selectedCategoryId, sortOrder) {
        gridState.scrollToItem(0)
    }

    val shouldLoadMore by remember(items.size) {
        derivedStateOf {
            val total = gridState.layoutInfo.totalItemsCount
            val lastVisible = gridState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0
            total > 0 && lastVisible >= total - 30
        }
    }

    LaunchedEffect(shouldLoadMore, items.size) {
        if (shouldLoadMore) {
            onLoadMore()
        }
    }

    if (contentType == MediaContentType.LIVE) {
        val columns = if (availableWidthDp >= 560.dp) 2 else 1
        LazyVerticalGrid(
            state = gridState,
            columns = GridCells.Fixed(columns),
            contentPadding = PaddingValues(if (compact) 8.dp else 12.dp),
            verticalArrangement = Arrangement.spacedBy(7.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = modifier
        ) {
            items(
                items = items,
                key = { it.id },
                contentType = { "live_card" }
            ) { channel ->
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
            state = gridState,
            columns = GridCells.Fixed(columns),
            contentPadding = PaddingValues(if (compact) 10.dp else 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = modifier
        ) {
            items(
                items = items,
                key = { it.id },
                contentType = { "poster_card" }
            ) { item ->
                MediaPosterCard(
                    item = item,
                    compact = compact,
                    onClick = { onItemClick(item) },
                    onToggleFavorite = { onToggleFavorite(item) },
                    onRequestPosterFallback = onRequestPosterFallback,
                    onRequestPosterFallbackSuspend = onRequestPosterFallbackSuspend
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
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()
    val scale by animateFloatAsState(targetValue = if (isFocused) 1.02f else 1f, label = "ch_card_scale")

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .scale(scale)
            .zIndex(if (isFocused) 2f else 0f)
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(10.dp))
            .background(if (isFocused) CatalogFocusedBg else CatalogRowBg)
            .border(
                width = if (isFocused) 2.5.dp else 1.dp,
                color = if (isFocused) CatalogFocusBorder else ObsidianBorder.copy(alpha = 0.7f),
                shape = RoundedCornerShape(10.dp)
            )
            .onDpadConfirmKeyDown(enabled = isFocused, onConfirm = onClick)
            .clickable(
                interactionSource = interactionSource,
                indication = LocalIndication.current,
                onClick = onClick
            )
            .padding(horizontal = if (compact) 8.dp else 10.dp, vertical = 7.dp)
            .testTag("live_channel_card_${channel.id}"),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            shape = RoundedCornerShape(5.dp),
            color = if (isFocused) Color.Black.copy(alpha = 0.35f) else CatalogSelectedBg.copy(alpha = 0.5f),
            modifier = Modifier.border(0.75.dp, CatalogNeonBlue.copy(alpha = 0.55f), RoundedCornerShape(5.dp))
        ) {
            Text(
                text = "${channel.streamNumber}",
                fontFamily = OutfitFontFamily,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = if (isFocused) Color.White else CatalogNeonCyan,
                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
            )
        }

        Spacer(modifier = Modifier.width(8.dp))

        val context = LocalContext.current
        val resolvedIconUrl = remember(channel.icon) {
            NetworkModule.resolvePosterUrl(channel.icon)
        }
        val iconModel = remember(resolvedIconUrl, context) {
            if (resolvedIconUrl.isBlank()) null
            else ImageRequest.Builder(context)
                .data(resolvedIconUrl)
                .size(96, 96)
                .crossfade(false)
                .build()
        }

        Box(
            modifier = Modifier
                .size(if (compact) 38.dp else 44.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(Color.White.copy(alpha = 0.90f)),
            contentAlignment = Alignment.Center
        ) {
            if (iconModel != null) {
                AsyncImage(
                    model = iconModel,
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
                    tint = Color(0xFF333333),
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        Spacer(modifier = Modifier.width(10.dp))

        Text(
            text = channel.name,
            fontSize = if (compact) 13.sp else 14.5.sp,
            fontWeight = if (isFocused) FontWeight.Bold else FontWeight.SemiBold,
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
                tint = if (channel.isFavorite) Color.White else TextSecondary,
                modifier = Modifier.size(19.dp)
            )
        }

        if (!compact) {
            Box(
                modifier = Modifier
                    .size(30.dp)
                    .clip(CircleShape)
                    .background(if (isFocused) Color.White else ObsidianSurfaceElevated)
                    .border(1.dp, CatalogNeonBlue.copy(alpha = 0.45f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.PlayArrow,
                    contentDescription = stringResource(R.string.play_now),
                    tint = if (isFocused) CatalogFocusedBg else CatalogNeonCyan,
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
    onToggleFavorite: () -> Unit,
    onRequestPosterFallback: (ChannelItem, String) -> Unit,
    onRequestPosterFallbackSuspend: (suspend (ChannelItem, String) -> Unit)? = null
) {
    val context = LocalContext.current
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()
    val scale by animateFloatAsState(targetValue = if (isFocused) 1.07f else 1f, label = "poster_focus_scale")
    val cardShape = RoundedCornerShape(10.dp)
    val resolvedPosterUrl = remember(item.icon) {
        NetworkModule.resolvePosterUrl(item.icon)
    }
    var imageFailed by remember(resolvedPosterUrl) { mutableStateOf(false) }
    var retryNonce by remember(resolvedPosterUrl) { mutableIntStateOf(0) }

    LaunchedEffect(item.id, resolvedPosterUrl, imageFailed, retryNonce) {
        if (item.type == MediaContentType.LIVE) return@LaunchedEffect
        if (resolvedPosterUrl.isBlank()) {
            if (onRequestPosterFallbackSuspend != null) {
                onRequestPosterFallbackSuspend(item, "")
            } else {
                onRequestPosterFallback(item, "")
            }
        } else if (imageFailed) {
            if (retryNonce == 0) {
                // Retry once before declaring the server poster dead so transient concurrency hiccups recover cleanly.
                delay(700L)
                retryNonce = 1
                imageFailed = false
            } else {
                if (onRequestPosterFallbackSuspend != null) {
                    onRequestPosterFallbackSuspend(item, resolvedPosterUrl)
                } else {
                    onRequestPosterFallback(item, resolvedPosterUrl)
                }
            }
        }
    }

    val posterModel = remember(resolvedPosterUrl, retryNonce, context) {
        if (resolvedPosterUrl.isBlank()) null
        else ImageRequest.Builder(context)
            .data(resolvedPosterUrl)
            .setParameter("retry_nonce", retryNonce, memoryCacheKey = null)
            .size(300, 440)
            .crossfade(false)
            .build()
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .zIndex(if (isFocused) 10f else 0f)
            .scale(scale)
            .then(
                if (isFocused) {
                    Modifier.shadow(
                        elevation = 18.dp,
                        shape = cardShape,
                        ambientColor = CatalogFocusBorder,
                        spotColor = CatalogFocusedBg
                    )
                } else {
                    Modifier
                }
            )
            .clip(cardShape)
            .background(if (isFocused) CatalogFocusedBg else ObsidianCard)
            .border(
                width = if (isFocused) 3.dp else 1.dp,
                color = if (isFocused) CatalogFocusBorder else Color(0xFF3B2412),
                shape = cardShape
            )
            .onDpadConfirmKeyUp(enabled = isFocused, onConfirm = onClick)
            .clickable(
                interactionSource = interactionSource,
                indication = LocalIndication.current,
                onClick = onClick
            )
            .testTag("poster_card_${item.id}")
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(0.68f)
                .background(ObsidianSurfaceElevated)
        ) {
            if (posterModel != null && !imageFailed) {
                AsyncImage(
                    model = posterModel,
                    contentDescription = item.name,
                    contentScale = ContentScale.Crop,
                    onError = { imageFailed = true },
                    onSuccess = { imageFailed = false },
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
                    .height(52.dp)
                    .align(Alignment.BottomCenter)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.88f))
                        )
                    )
            )

            // Prominent center focus play indicator so TV remote focus is unmistakable
            if (isFocused) {
                Box(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .size(46.dp)
                        .clip(CircleShape)
                        .background(CatalogFocusedBg.copy(alpha = 0.92f))
                        .border(2.dp, CatalogFocusBorder, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.PlayArrow,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }

            if (item.rating.isNotBlank() && item.rating != "0") {
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = Color.Black.copy(alpha = 0.78f),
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
                .background(if (isFocused) CatalogFocusedBg else Color(0xFF140B05))
                .padding(horizontal = 6.dp, vertical = if (compact) 6.dp else 8.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = item.name,
                fontSize = if (compact) 11.5.sp else 12.5.sp,
                lineHeight = if (compact) 14.sp else 16.sp,
                fontWeight = if (isFocused) FontWeight.ExtraBold else FontWeight.SemiBold,
                color = Color.White,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
