package com.example.ui.screens

import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.LiveTv
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Tv
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.remote.NetworkModule
import com.example.domain.model.ChannelItem
import com.example.domain.model.MediaContentType
import com.example.domain.model.WatchHistoryEntry
import com.example.ui.components.EmptyStateView
import com.example.ui.components.FormatUtils
import com.example.ui.theme.AmberGold
import com.example.ui.theme.CrimsonPrimary
import com.example.ui.theme.ObsidianBackground
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianSurfaceElevated
import com.example.ui.theme.TextSecondary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FavoritesScreen(
    favorites: List<ChannelItem>,
    watchHistory: List<WatchHistoryEntry>,
    onBack: () -> Unit,
    onFavoriteClick: (ChannelItem) -> Unit,
    onToggleFavorite: (ChannelItem) -> Unit,
    onHistoryClick: (WatchHistoryEntry) -> Unit,
    onRemoveHistory: (String) -> Unit
) {
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }

    Scaffold(
        containerColor = ObsidianBackground,
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(containerColor = ObsidianSurface),
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("favorites_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.back)
                        )
                    }
                },
                title = {
                    Text(
                        text = stringResource(R.string.section_favorites),
                        style = MaterialTheme.typography.titleLarge
                    )
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = ObsidianSurface,
                contentColor = CrimsonPrimary
            ) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = {
                        Text("${stringResource(R.string.section_favorites)} (${favorites.size})")
                    },
                    modifier = Modifier.testTag("tab_favorites")
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = {
                        Text("${stringResource(R.string.section_continue_watching)} (${watchHistory.size})")
                    },
                    modifier = Modifier.testTag("tab_continue_watching")
                )
            }

            if (selectedTab == 0) {
                if (favorites.isEmpty()) {
                    EmptyStateView(
                        icon = Icons.Filled.Favorite,
                        title = stringResource(R.string.empty_list_title),
                        subtitle = stringResource(R.string.empty_list_subtitle),
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(favorites, key = { "${it.type.name}_${it.id}" }) { item ->
                            FavoriteItemRow(
                                item = item,
                                onClick = { onFavoriteClick(item) },
                                onRemove = { onToggleFavorite(item) }
                            )
                        }
                    }
                }
            } else {
                if (watchHistory.isEmpty()) {
                    EmptyStateView(
                        icon = Icons.Filled.History,
                        title = stringResource(R.string.empty_list_title),
                        subtitle = stringResource(R.string.empty_list_subtitle),
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(watchHistory, key = { it.contentKey }) { entry ->
                            HistoryItemRow(
                                entry = entry,
                                onClick = { onHistoryClick(entry) },
                                onDelete = { onRemoveHistory(entry.contentKey) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FavoriteItemRow(
    item: ChannelItem,
    onClick: () -> Unit,
    onRemove: () -> Unit
) {
    val typeLabel = when (item.type) {
        MediaContentType.LIVE -> stringResource(R.string.section_live_tv)
        MediaContentType.VOD -> stringResource(R.string.section_movies)
        MediaContentType.SERIES -> stringResource(R.string.section_series)
    }
    val fallbackIcon = when (item.type) {
        MediaContentType.LIVE -> Icons.Filled.LiveTv
        MediaContentType.VOD -> Icons.Filled.Movie
        MediaContentType.SERIES -> Icons.Filled.Tv
    }

    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(if (isFocused) Color(0xFFFF6D00) else ObsidianCard)
            .border(
                width = if (isFocused) 2.5.dp else 1.dp,
                color = if (isFocused) Color(0xFFFFE57F) else ObsidianBorder,
                shape = RoundedCornerShape(16.dp)
            )
            .clickable(
                interactionSource = interactionSource,
                indication = LocalIndication.current,
                onClick = onClick
            )
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        val resolvedIcon = remember(item.icon) { NetworkModule.resolvePosterUrl(item.icon) }
        var imageFailed by remember(resolvedIcon) { mutableStateOf(false) }
        Box(
            modifier = Modifier
                .size(56.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(ObsidianSurfaceElevated),
            contentAlignment = Alignment.Center
        ) {
            if (resolvedIcon.isNotBlank() && !imageFailed) {
                AsyncImage(
                    model = resolvedIcon,
                    contentDescription = item.name,
                    contentScale = ContentScale.Crop,
                    onError = { imageFailed = true },
                    onSuccess = { imageFailed = false },
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                Icon(fallbackIcon, contentDescription = null, tint = TextSecondary)
            }
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = item.name,
                style = MaterialTheme.typography.titleMedium,
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = typeLabel,
                style = MaterialTheme.typography.labelMedium,
                color = AmberGold
            )
        }
        IconButton(
            onClick = onRemove,
            modifier = Modifier.minimumInteractiveComponentSize()
        ) {
            Icon(
                imageVector = Icons.Filled.Favorite,
                contentDescription = stringResource(R.string.remove_favorite),
                tint = CrimsonPrimary
            )
        }
    }
}

@Composable
private fun HistoryItemRow(
    entry: WatchHistoryEntry,
    onClick: () -> Unit,
    onDelete: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(if (isFocused) Color(0xFFFF6D00) else ObsidianCard)
            .border(
                width = if (isFocused) 2.5.dp else 1.dp,
                color = if (isFocused) Color(0xFFFFE57F) else ObsidianBorder,
                shape = RoundedCornerShape(16.dp)
            )
            .clickable(
                interactionSource = interactionSource,
                indication = LocalIndication.current,
                onClick = onClick
            )
            .padding(12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            val resolvedIcon = remember(entry.icon) { NetworkModule.resolvePosterUrl(entry.icon) }
            var imageFailed by remember(resolvedIcon) { mutableStateOf(false) }
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(ObsidianSurfaceElevated),
                contentAlignment = Alignment.Center
            ) {
                if (resolvedIcon.isNotBlank() && !imageFailed) {
                    AsyncImage(
                        model = resolvedIcon,
                        contentDescription = entry.name,
                        contentScale = ContentScale.Crop,
                        onError = { imageFailed = true },
                        onSuccess = { imageFailed = false },
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Icon(Icons.Filled.PlayArrow, contentDescription = null, tint = AmberGold)
                }
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = entry.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${FormatUtils.formatDurationMs(entry.positionMs)} / ${FormatUtils.formatDurationMs(entry.durationMs)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }
            IconButton(
                onClick = onDelete,
                modifier = Modifier.minimumInteractiveComponentSize()
            ) {
                Icon(
                    imageVector = Icons.Filled.DeleteOutline,
                    contentDescription = stringResource(R.string.clear_search),
                    tint = TextSecondary
                )
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        LinearProgressIndicator(
            progress = { entry.progressFraction },
            color = CrimsonPrimary,
            trackColor = ObsidianSurfaceElevated,
            modifier = Modifier
                .fillMaxWidth()
                .height(4.dp)
                .clip(RoundedCornerShape(50))
        )
    }
}
