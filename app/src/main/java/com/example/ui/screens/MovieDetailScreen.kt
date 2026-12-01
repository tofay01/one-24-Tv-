package com.example.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.remote.NetworkModule
import com.example.domain.model.VodInfoDetail
import com.example.ui.components.FormatUtils
import com.example.ui.theme.AmberGold
import com.example.ui.theme.CrimsonPrimary
import com.example.ui.theme.ObsidianBackground
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.ObsidianSurfaceElevated
import com.example.ui.theme.TextSecondary

@Composable
fun MovieDetailScreen(
    detail: VodInfoDetail,
    isLoading: Boolean,
    isFavorite: Boolean,
    savedPositionMs: Long,
    onBack: () -> Unit,
    onToggleFavorite: () -> Unit,
    onPlay: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBackground)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
        ) {
            val resolvedBackdrop = remember(detail.backdrop) { NetworkModule.resolvePosterUrl(detail.backdrop) }
            val resolvedCover = remember(detail.cover) { NetworkModule.resolvePosterUrl(detail.cover) }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(290.dp)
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
                                    ObsidianBackground.copy(alpha = 0.7f),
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
                        .clip(RoundedCornerShape(50))
                        .background(if (backFocused) Color(0xFFFF6D00) else Color.Black.copy(alpha = 0.55f))
                        .then(
                            if (backFocused) Modifier.border(2.dp, Color(0xFFFFE57F), RoundedCornerShape(50))
                            else Modifier
                        )
                        .minimumInteractiveComponentSize()
                        .testTag("movie_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = stringResource(R.string.back),
                        tint = Color.White
                    )
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Bottom
                ) {
                    var coverFailed by remember(resolvedCover) { mutableStateOf(false) }
                    var backdropCoverFailed by remember(resolvedBackdrop) { mutableStateOf(false) }
                    Box(
                        modifier = Modifier
                            .width(116.dp)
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
                        } else if (resolvedBackdrop.isNotBlank() && resolvedBackdrop != resolvedCover && !backdropCoverFailed) {
                            AsyncImage(
                                model = resolvedBackdrop,
                                contentDescription = detail.name,
                                contentScale = ContentScale.Crop,
                                onError = { backdropCoverFailed = true },
                                onSuccess = { backdropCoverFailed = false },
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Filled.Movie,
                                contentDescription = null,
                                tint = TextSecondary,
                                modifier = Modifier.size(40.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(16.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = detail.name,
                            style = MaterialTheme.typography.headlineMedium,
                            color = Color.White
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (detail.rating.isNotBlank() && detail.rating != "0") {
                                MetadataBadge(
                                    text = "★ ${detail.rating.take(4)}",
                                    tint = AmberGold
                                )
                            }
                            if (detail.releaseDate.isNotBlank()) {
                                MetadataBadge(
                                    text = detail.releaseDate.take(4),
                                    tint = Color.White
                                )
                            }
                            if (detail.duration.isNotBlank()) {
                                MetadataBadge(
                                    text = detail.duration,
                                    tint = TextSecondary
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    val playInteraction = remember { MutableInteractionSource() }
                    val playFocused by playInteraction.collectIsFocusedAsState()
                    val playScale by animateFloatAsState(targetValue = if (playFocused) 1.03f else 1f, label = "play_scale")

                    Button(
                        onClick = onPlay,
                        interactionSource = playInteraction,
                        shape = RoundedCornerShape(14.dp),
                        border = if (playFocused) BorderStroke(2.5.dp, Color(0xFFFFE57F)) else null,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (playFocused) Color(0xFFFF6D00) else CrimsonPrimary,
                            contentColor = Color.White
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .scale(playScale)
                            .height(52.dp)
                            .testTag("movie_play_button")
                    ) {
                        Icon(Icons.Filled.PlayArrow, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (savedPositionMs > 15_000L) {
                                "${stringResource(R.string.resume_from)} (${FormatUtils.formatDurationMs(savedPositionMs)})"
                            } else {
                                stringResource(R.string.play_now)
                            },
                            fontWeight = FontWeight.Bold
                        )
                    }

                    val favInteraction = remember { MutableInteractionSource() }
                    val favFocused by favInteraction.collectIsFocusedAsState()
                    val favScale by animateFloatAsState(targetValue = if (favFocused) 1.05f else 1f, label = "fav_scale")

                    OutlinedButton(
                        onClick = onToggleFavorite,
                        interactionSource = favInteraction,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(
                            width = if (favFocused) 2.5.dp else 1.dp,
                            color = if (favFocused) Color(0xFFFFE57F) else ObsidianBorder
                        ),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = if (favFocused) Color(0xFFFF6D00) else Color.Transparent
                        ),
                        modifier = Modifier
                            .scale(favScale)
                            .height(52.dp)
                            .testTag("movie_favorite_button")
                    ) {
                        Icon(
                            imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                            contentDescription = stringResource(
                                if (isFavorite) R.string.remove_favorite else R.string.add_favorite
                            ),
                            tint = if (isFavorite && !favFocused) CrimsonPrimary else Color.White
                        )
                    }
                }

                if (isLoading) {
                    Spacer(modifier = Modifier.height(16.dp))
                    CircularProgressIndicator(
                        color = AmberGold,
                        modifier = Modifier
                            .size(28.dp)
                            .align(Alignment.CenterHorizontally)
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = ObsidianCard,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, ObsidianBorder, RoundedCornerShape(16.dp))
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = detail.plot.ifBlank { stringResource(R.string.no_description) },
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        if (detail.genre.isNotBlank()) {
                            DetailKeyValue(stringResource(R.string.genre_label), detail.genre)
                        }
                        if (detail.director.isNotBlank()) {
                            DetailKeyValue(stringResource(R.string.director_label), detail.director)
                        }
                        if (detail.cast.isNotBlank()) {
                            DetailKeyValue(stringResource(R.string.cast_label), detail.cast)
                        }
                    }
                }

                Spacer(modifier = Modifier.windowInsetsPadding(WindowInsets.safeDrawing))
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}

@Composable
internal fun MetadataBadge(text: String, tint: Color) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = ObsidianSurfaceElevated
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            color = tint,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}

@Composable
internal fun DetailKeyValue(label: String, value: String) {
    Column {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = AmberGold
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary
        )
    }
}
