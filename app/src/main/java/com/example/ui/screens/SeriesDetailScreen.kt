package com.example.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Tv
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.remote.NetworkModule
import com.example.domain.model.EpisodeItem
import com.example.domain.model.SeriesInfoDetail
import com.example.ui.components.EmptyStateView
import com.example.ui.theme.AmberGold
import com.example.ui.theme.CrimsonPrimary
import com.example.ui.theme.ObsidianBackground
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.ObsidianSurfaceElevated
import com.example.ui.theme.OutfitFontFamily
import com.example.ui.theme.TextSecondary

@Composable
fun SeriesDetailScreen(
    detail: SeriesInfoDetail,
    isLoading: Boolean,
    selectedSeason: Int?,
    isFavorite: Boolean,
    episodeProgressMap: Map<String, Float>,
    onBack: () -> Unit,
    onSelectSeason: (Int) -> Unit,
    onToggleFavorite: () -> Unit,
    onPlayEpisode: (EpisodeItem) -> Unit
) {
    val seasons = detail.episodesBySeason.keys.toList()
    val activeSeason = selectedSeason ?: seasons.firstOrNull()
    val episodes = activeSeason?.let { detail.episodesBySeason[it] }.orEmpty()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBackground),
        contentPadding = PaddingValues(bottom = 32.dp)
    ) {
        item {
            val resolvedBackdrop = remember(detail.backdrop) { NetworkModule.resolvePosterUrl(detail.backdrop) }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(260.dp)
                    .background(ObsidianSurfaceElevated)
            ) {
                if (resolvedBackdrop.isNotBlank()) {
                    AsyncImage(
                        model = resolvedBackdrop,
                        contentDescription = detail.name,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color.Black.copy(alpha = 0.4f),
                                    ObsidianBackground.copy(alpha = 0.72f),
                                    ObsidianBackground
                                )
                            )
                        )
                )
                val backInteraction = remember { MutableInteractionSource() }
                val backFocused by backInteraction.collectIsFocusedAsState()
                IconButton(
                    onClick = onBack,
                    interactionSource = backInteraction,
                    modifier = Modifier
                        .windowInsetsPadding(WindowInsets.safeDrawing)
                        .padding(12.dp)
                        .clip(CircleShape)
                        .background(if (backFocused) Color(0xFFFF6D00) else Color.Black.copy(alpha = 0.55f))
                        .then(
                            if (backFocused) Modifier.border(2.dp, Color(0xFFFFE57F), CircleShape)
                            else Modifier
                        )
                        .minimumInteractiveComponentSize()
                        .testTag("series_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = stringResource(R.string.back),
                        tint = Color.White
                    )
                }
            }
        }

        item {
            Column(modifier = Modifier.padding(horizontal = 18.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Bottom
                ) {
                    val resolvedCover = remember(detail.cover) { NetworkModule.resolvePosterUrl(detail.cover) }
                    val resolvedCoverBackdrop = remember(detail.backdrop) { NetworkModule.resolvePosterUrl(detail.backdrop) }
                    var coverFailed by remember(resolvedCover) { mutableStateOf(false) }
                    var backdropCoverFailed by remember(resolvedCoverBackdrop) { mutableStateOf(false) }
                    Box(
                        modifier = Modifier
                            .width(104.dp)
                            .aspectRatio(0.68f)
                            .clip(RoundedCornerShape(14.dp))
                            .border(1.dp, ObsidianBorder, RoundedCornerShape(14.dp))
                            .background(ObsidianCard),
                        contentAlignment = Alignment.Center
                    ) {
                        if (resolvedCover.isNotBlank() && !coverFailed) {
                            AsyncImage(
                                model = resolvedCover,
                                contentDescription = detail.name,
                                contentScale = ContentScale.Crop,
                                onError = { coverFailed = true },
                                onSuccess = { coverFailed = false },
                                modifier = Modifier.fillMaxSize()
                            )
                        } else if (resolvedCoverBackdrop.isNotBlank() && resolvedCoverBackdrop != resolvedCover && !backdropCoverFailed) {
                            AsyncImage(
                                model = resolvedCoverBackdrop,
                                contentDescription = detail.name,
                                contentScale = ContentScale.Crop,
                                onError = { backdropCoverFailed = true },
                                onSuccess = { backdropCoverFailed = false },
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Filled.Tv,
                                contentDescription = null,
                                tint = TextSecondary,
                                modifier = Modifier.size(36.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(14.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = detail.name,
                            style = MaterialTheme.typography.headlineMedium,
                            color = Color.White
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            if (detail.rating.isNotBlank() && detail.rating != "0") {
                                MetadataBadge("★ ${detail.rating.take(4)}", AmberGold)
                            }
                            if (detail.releaseDate.isNotBlank()) {
                                MetadataBadge(detail.releaseDate.take(4), Color.White)
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        val favInteraction = remember { MutableInteractionSource() }
                        val favFocused by favInteraction.collectIsFocusedAsState()
                        OutlinedButton(
                            onClick = onToggleFavorite,
                            interactionSource = favInteraction,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(
                                width = if (favFocused) 2.5.dp else 1.dp,
                                color = if (favFocused) Color(0xFFFFE57F) else ObsidianBorder
                            ),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = if (favFocused) Color(0xFFFF6D00) else Color.Transparent,
                                contentColor = Color.White
                            ),
                            modifier = Modifier.testTag("series_favorite_button")
                        ) {
                            Icon(
                                imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                                contentDescription = null,
                                tint = if (isFavorite && !favFocused) CrimsonPrimary else Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = stringResource(
                                    if (isFavorite) R.string.remove_favorite else R.string.add_favorite
                                )
                            )
                        }
                    }
                }

                if (detail.plot.isNotBlank() || detail.genre.isNotBlank()) {
                    Spacer(modifier = Modifier.height(16.dp))
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = ObsidianCard,
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, ObsidianBorder, RoundedCornerShape(16.dp))
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            if (detail.plot.isNotBlank()) {
                                Text(
                                    text = detail.plot,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            if (detail.genre.isNotBlank()) {
                                DetailKeyValue(stringResource(R.string.genre_label), detail.genre)
                            }
                        }
                    }
                }
            }
        }

        if (isLoading) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = AmberGold)
                }
            }
        } else if (seasons.isEmpty()) {
            item {
                EmptyStateView(
                    icon = Icons.Filled.Tv,
                    title = stringResource(R.string.empty_list_title),
                    subtitle = stringResource(R.string.empty_list_subtitle)
                )
            }
        } else {
            item {
                Spacer(modifier = Modifier.height(16.dp))
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 18.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(seasons) { seasonNum ->
                        val chipInteraction = remember { MutableInteractionSource() }
                        val chipFocused by chipInteraction.collectIsFocusedAsState()
                        FilterChip(
                            selected = seasonNum == activeSeason,
                            onClick = { onSelectSeason(seasonNum) },
                            interactionSource = chipInteraction,
                            label = { Text(stringResource(R.string.season_label, seasonNum)) },
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = seasonNum == activeSeason,
                                borderColor = if (chipFocused) Color(0xFFFFE57F) else ObsidianBorder,
                                selectedBorderColor = if (chipFocused) Color(0xFFFFE57F) else Color.Transparent,
                                borderWidth = if (chipFocused) 2.5.dp else 1.dp,
                                selectedBorderWidth = if (chipFocused) 2.5.dp else 0.dp
                            ),
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = if (chipFocused) Color(0xFFFF6D00) else ObsidianCard,
                                labelColor = Color.White,
                                selectedContainerColor = if (chipFocused) Color(0xFFFF6D00) else Color(0xFF9A4D00),
                                selectedLabelColor = Color.White
                            ),
                            modifier = Modifier.testTag("season_chip_$seasonNum")
                        )
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
            }

            items(episodes, key = { it.id }) { ep ->
                val progress = episodeProgressMap[ep.id] ?: 0f
                EpisodeRowCard(
                    episode = ep,
                    progressFraction = progress,
                    onClick = { onPlayEpisode(ep) }
                )
            }
        }
    }
}

@Composable
private fun EpisodeRowCard(
    episode: EpisodeItem,
    progressFraction: Float,
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()
    val scale by animateFloatAsState(targetValue = if (isFocused) 1.02f else 1f, label = "ep_focus_scale")

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .scale(scale)
            .padding(horizontal = 18.dp, vertical = 5.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(if (isFocused) Color(0xFFFF6D00) else ObsidianCard)
            .border(
                width = if (isFocused) 2.5.dp else 1.dp,
                color = if (isFocused) Color(0xFFFFE57F) else ObsidianBorder,
                shape = RoundedCornerShape(14.dp)
            )
            .clickable(
                interactionSource = interactionSource,
                indication = LocalIndication.current,
                onClick = onClick
            )
            .padding(14.dp)
            .testTag("episode_card_${episode.id}")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(ObsidianSurfaceElevated),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "${episode.episodeNum}",
                    fontFamily = OutfitFontFamily,
                    style = MaterialTheme.typography.titleMedium,
                    color = AmberGold
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = episode.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                if (episode.duration.isNotBlank()) {
                    Text(
                        text = episode.duration,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
            }

            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(CrimsonPrimary),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.PlayArrow,
                    contentDescription = stringResource(R.string.play_now),
                    tint = Color.White
                )
            }
        }

        if (progressFraction > 0.01f) {
            Spacer(modifier = Modifier.height(10.dp))
            LinearProgressIndicator(
                progress = { progressFraction },
                color = CrimsonPrimary,
                trackColor = ObsidianSurfaceElevated,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .clip(RoundedCornerShape(50))
            )
        }
    }
}
