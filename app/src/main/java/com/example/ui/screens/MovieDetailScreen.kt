package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.LiveTv
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.StarBorder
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.InputMode
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInputModeManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.remote.NetworkModule
import com.example.domain.model.VodInfoDetail
import com.example.ui.components.FormatUtils
import com.example.ui.components.onDpadConfirmKeyDown
import com.example.ui.theme.AmberGold
import kotlinx.coroutines.delay
import com.example.ui.theme.ObsidianBackground
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.ObsidianSurfaceElevated
import com.example.ui.theme.OutfitFontFamily
import com.example.ui.theme.TextSecondary

private val CinemaNavyTop = Color(0xD90A1C4A)
private val CinemaNavyMid = Color(0xEB071436)
private val CinemaNavyBottom = Color(0xFA03091B)
private val CinemaPillFill = Color(0x9935346B)
private val CinemaPillBorder = Color(0xCCA4ADFF)
private val CinemaFocusFill = Color(0xFFFF6D00)
private val CinemaFocusRim = Color(0xFFFFE57F)

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun MovieDetailScreen(
    detail: VodInfoDetail,
    isLoading: Boolean,
    isFavorite: Boolean,
    savedPositionMs: Long,
    castPhotos: Map<String, String> = emptyMap(),
    onBack: () -> Unit,
    onToggleFavorite: () -> Unit,
    onPlay: () -> Unit
) {
    val context = LocalContext.current
    val resolvedBackdrop = remember(detail.backdrop, detail.cover) {
        NetworkModule.resolvePosterUrl(detail.backdrop.ifBlank { detail.cover })
    }
    val resolvedCover = remember(detail.cover) {
        NetworkModule.resolvePosterUrl(detail.cover)
    }
    val trailerUri = remember(detail.youtubeTrailer) {
        buildYoutubeTrailerUrl(detail.youtubeTrailer)
    }
    val castMembers = remember(detail.cast) {
        detail.cast
            .split(',', '،', ';')
            .map { it.trim() }
            .filter { it.length >= 2 }
            .distinct()
            .take(12)
    }
    val inputModeManager = LocalInputModeManager.current
    val playFocusRequester = remember { FocusRequester() }
    var playHasFocus by remember(detail.vodId) { mutableStateOf(false) }
    var initialPlayFocusGranted by remember(detail.vodId) { mutableStateOf(false) }
    var canAcceptConfirmKey by remember(detail.vodId) { mutableStateOf(false) }
    var sawConfirmDownInsideDetail by remember(detail.vodId) { mutableStateOf(false) }

    LaunchedEffect(detail.vodId) {
        if (initialPlayFocusGranted) {
            canAcceptConfirmKey = true
            return@LaunchedEffect
        }
        repeat(16) { attempt ->
            withFrameNanos { }
            if (playHasFocus) {
                initialPlayFocusGranted = true
                canAcceptConfirmKey = true
                return@LaunchedEffect
            }
            runCatching {
                inputModeManager.requestInputMode(InputMode.Keyboard)
                playFocusRequester.requestFocus()
            }
            if (attempt >= 2) {
                delay(24L)
            }
        }
        canAcceptConfirmKey = true
    }

    val openTrailer: () -> Unit = {
        if (trailerUri != null) {
            runCatching {
                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(trailerUri)).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(intent)
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF040B20))
            .onPreviewKeyEvent { ev ->
                val isConfirm = ev.key == Key.DirectionCenter ||
                    ev.key == Key.Enter ||
                    ev.key == Key.NumPadEnter
                if (!isConfirm) return@onPreviewKeyEvent false
                when (ev.type) {
                    KeyEventType.KeyDown -> {
                        if (!canAcceptConfirmKey || ev.nativeKeyEvent.repeatCount > 0) {
                            true
                        } else {
                            sawConfirmDownInsideDetail = true
                            false
                        }
                    }
                    KeyEventType.KeyUp -> {
                        if (!sawConfirmDownInsideDetail) {
                            // Absorb orphan KeyUp carried over from CatalogScreen/FavoritesScreen
                            true
                        } else {
                            sawConfirmDownInsideDetail = false
                            false
                        }
                    }
                    else -> false
                }
            }
    ) {
        // Atmospheric full-bleed cinematic backdrop
        if (resolvedBackdrop.isNotBlank()) {
            AsyncImage(
                model = resolvedBackdrop,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .alpha(0.38f)
            )
        }
        // Rich royal-blue & deep obsidian readability overlay matching TV cinema aesthetics
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            CinemaNavyTop,
                            CinemaNavyMid,
                            CinemaNavyBottom
                        )
                    )
                )
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(
                            Color(0x55040B20),
                            Color(0x88061438),
                            Color(0xAA040A1E)
                        )
                    )
                )
        )

        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
        ) {
            val isWideTvLayout = maxWidth >= 560.dp

            if (isWideTvLayout) {
                val maxPosterHeight = (maxHeight - 36.dp).coerceAtLeast(180.dp)
                val posterWidth = minOf(
                    (maxWidth * 0.29f).coerceIn(170.dp, 300.dp),
                    maxPosterHeight * 0.67f
                )
                val rightScrollState = rememberScrollState()

                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 24.dp, vertical = 18.dp),
                    horizontalArrangement = Arrangement.spacedBy(24.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    // Left Pane: Large full-height Poster + accessible floating Back button
                    Box(
                        modifier = Modifier
                            .width(posterWidth)
                            .fillMaxHeight()
                    ) {
                        MoviePosterHeroCard(
                            title = detail.name,
                            resolvedCover = resolvedCover,
                            resolvedBackdrop = resolvedBackdrop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(0.67f)
                                .align(Alignment.TopCenter)
                        )

                        MovieBackButton(
                            onBack = onBack,
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(8.dp)
                        )
                    }

                    // Right Pane: Title, badges, actions, FULL unclipped description, credits, and cast strip
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .verticalScroll(rightScrollState)
                            .padding(end = 6.dp, bottom = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        MovieDetailsRightContent(
                            detail = detail,
                            isLoading = isLoading,
                            isFavorite = isFavorite,
                            savedPositionMs = savedPositionMs,
                            trailerAvailable = trailerUri != null,
                            castMembers = castMembers,
                            castPhotos = castPhotos,
                            playFocusRequester = playFocusRequester,
                            onPlayFocusChanged = { hasFocus ->
                                playHasFocus = hasFocus
                                if (hasFocus) initialPlayFocusGranted = true
                            },
                            onPlay = onPlay,
                            onWatchTrailer = openTrailer,
                            onToggleFavorite = onToggleFavorite
                        )
                    }
                }
            } else {
                // Compact portrait fallback layout (ensuring full description is still immediately readable)
                val compactScrollState = rememberScrollState()
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(compactScrollState)
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Box(modifier = Modifier.width(126.dp)) {
                            MoviePosterHeroCard(
                                title = detail.name,
                                resolvedCover = resolvedCover,
                                resolvedBackdrop = resolvedBackdrop,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .aspectRatio(0.67f)
                            )
                            MovieBackButton(
                                onBack = onBack,
                                modifier = Modifier
                                    .align(Alignment.TopStart)
                                    .padding(6.dp)
                            )
                        }

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            MovieHeaderTitleAndMeta(
                                detail = detail,
                                isLoading = isLoading
                            )
                        }
                    }

                    MovieActionButtonsRow(
                        isFavorite = isFavorite,
                        savedPositionMs = savedPositionMs,
                        trailerAvailable = trailerUri != null,
                        playFocusRequester = playFocusRequester,
                        onPlayFocusChanged = { hasFocus ->
                            playHasFocus = hasFocus
                            if (hasFocus) initialPlayFocusGranted = true
                        },
                        onPlay = onPlay,
                        onWatchTrailer = openTrailer,
                        onToggleFavorite = onToggleFavorite
                    )

                    MovieDescriptionAndCredits(
                        detail = detail,
                        castMembers = castMembers,
                        castPhotos = castPhotos
                    )
                }
            }
        }
    }
}

@Composable
private fun MovieDetailsRightContent(
    detail: VodInfoDetail,
    isLoading: Boolean,
    isFavorite: Boolean,
    savedPositionMs: Long,
    trailerAvailable: Boolean,
    castMembers: List<String>,
    castPhotos: Map<String, String>,
    playFocusRequester: FocusRequester,
    onPlayFocusChanged: (Boolean) -> Unit,
    onPlay: () -> Unit,
    onWatchTrailer: () -> Unit,
    onToggleFavorite: () -> Unit
) {
    MovieHeaderTitleAndMeta(detail = detail, isLoading = isLoading)

    MovieActionButtonsRow(
        isFavorite = isFavorite,
        savedPositionMs = savedPositionMs,
        trailerAvailable = trailerAvailable,
        playFocusRequester = playFocusRequester,
        onPlayFocusChanged = onPlayFocusChanged,
        onPlay = onPlay,
        onWatchTrailer = onWatchTrailer,
        onToggleFavorite = onToggleFavorite
    )

    MovieDescriptionAndCredits(
        detail = detail,
        castMembers = castMembers,
        castPhotos = castPhotos
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun MovieHeaderTitleAndMeta(
    detail: VodInfoDetail,
    isLoading: Boolean
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = detail.name,
            style = MaterialTheme.typography.headlineMedium.copy(
                fontFamily = OutfitFontFamily,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 0.5.sp
            ),
            color = Color.White,
            modifier = Modifier
                .weight(1f)
                .testTag("movie_title_text")
        )
        if (isLoading) {
            CircularProgressIndicator(
                color = AmberGold,
                strokeWidth = 2.5.dp,
                modifier = Modifier.size(22.dp)
            )
        }
    }

    // Certification + Genre row
    if (detail.certification.isNotBlank() || detail.genre.isNotBlank()) {
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            if (detail.certification.isNotBlank()) {
                Box(
                    modifier = Modifier
                        .align(Alignment.CenterVertically)
                        .border(1.2.dp, Color.White.copy(alpha = 0.85f), RoundedCornerShape(4.dp))
                        .padding(horizontal = 8.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = detail.certification.uppercase(),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }
            if (detail.genre.isNotBlank()) {
                Text(
                    text = detail.genre.replace(",", " ").uppercase(),
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 0.6.sp
                    ),
                    color = Color(0xFFF0F4FF),
                    modifier = Modifier.align(Alignment.CenterVertically)
                )
            }
        }
    }

    // Rating • Release Date • Duration row
    val metaParts = buildList {
        if (detail.rating.isNotBlank() && detail.rating != "0" && detail.rating != "0.0") {
            val formattedRating = if ("/" in detail.rating) detail.rating else "${detail.rating.take(5)}/10"
            add("★ $formattedRating")
        }
        if (detail.releaseDate.isNotBlank()) {
            add(detail.releaseDate.trim())
        }
        if (detail.duration.isNotBlank()) {
            add(detail.duration.trim())
        }
    }
    if (metaParts.isNotEmpty()) {
        Text(
            text = metaParts.joinToString("  •  "),
            fontFamily = OutfitFontFamily,
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
            color = Color(0xFFD6E2FF),
            modifier = Modifier.testTag("movie_meta_line")
        )
    }
}

@Composable
private fun MovieActionButtonsRow(
    isFavorite: Boolean,
    savedPositionMs: Long,
    trailerAvailable: Boolean,
    playFocusRequester: FocusRequester,
    onPlayFocusChanged: (Boolean) -> Unit,
    onPlay: () -> Unit,
    onWatchTrailer: () -> Unit,
    onToggleFavorite: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        val playLabel = if (savedPositionMs > 15_000L) {
            "${stringResource(R.string.resume_from)} (${FormatUtils.formatDurationMs(savedPositionMs)})"
        } else {
            stringResource(R.string.play_now)
        }
        MoviePillActionButton(
            label = playLabel,
            icon = Icons.Filled.PlayArrow,
            iconTint = Color.White,
            onClick = onPlay,
            modifier = Modifier
                .weight(1.15f)
                .focusRequester(playFocusRequester)
                .onFocusChanged { onPlayFocusChanged(it.hasFocus) }
                .testTag("movie_play_button")
        )

        if (trailerAvailable) {
            MoviePillActionButton(
                label = stringResource(R.string.watch_trailer),
                icon = Icons.Filled.LiveTv,
                iconTint = Color.White,
                onClick = onWatchTrailer,
                modifier = Modifier
                    .weight(1f)
                    .testTag("movie_trailer_button")
            )
        }

        MoviePillActionButton(
            label = stringResource(R.string.favorite_toggle),
            icon = if (isFavorite) Icons.Filled.Star else Icons.Outlined.StarBorder,
            iconTint = if (isFavorite) AmberGold else Color.White,
            onClick = onToggleFavorite,
            modifier = Modifier
                .weight(0.95f)
                .testTag("movie_favorite_button")
        )
    }
}

@Composable
private fun MoviePillActionButton(
    label: String,
    icon: ImageVector,
    iconTint: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val focused by interactionSource.collectIsFocusedAsState()
    val scale by animateFloatAsState(
        targetValue = if (focused) 1.04f else 1f,
        label = "movie_pill_scale"
    )
    OutlinedButton(
        onClick = onClick,
        interactionSource = interactionSource,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(
            width = if (focused) 2.5.dp else 1.2.dp,
            color = if (focused) CinemaFocusRim else CinemaPillBorder
        ),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = if (focused) CinemaFocusFill else CinemaPillFill,
            contentColor = Color.White
        ),
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
        modifier = modifier
            .scale(scale)
            .height(48.dp)
            .onDpadConfirmKeyDown(enabled = focused, onConfirm = onClick)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = if (focused) Color.White else iconTint,
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = label,
            fontWeight = FontWeight.Bold,
            fontSize = 13.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            color = Color.White
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun MovieDescriptionAndCredits(
    detail: VodInfoDetail,
    castMembers: List<String>,
    castPhotos: Map<String, String>
) {
    val descriptionInteraction = remember { MutableInteractionSource() }
    val descriptionFocused by descriptionInteraction.collectIsFocusedAsState()
    val descriptionLabel = stringResource(R.string.description_label)
    val plotText = detail.plot.ifBlank { stringResource(R.string.no_description) }

    // Full unclipped synopsis right beneath the action buttons
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(
                if (descriptionFocused) Color(0x5519347A) else Color(0x2E0B1A42)
            )
            .border(
                width = if (descriptionFocused) 1.5.dp else 1.dp,
                color = if (descriptionFocused) CinemaFocusRim else Color.White.copy(alpha = 0.14f),
                shape = RoundedCornerShape(12.dp)
            )
            .focusable(interactionSource = descriptionInteraction)
            .padding(horizontal = 14.dp, vertical = 10.dp)
            .testTag("movie_description_section")
    ) {
        Text(
            text = buildAnnotatedString {
                withStyle(
                    SpanStyle(
                        color = AmberGold,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 0.5.sp
                    )
                ) {
                    append(descriptionLabel)
                    append("  ")
                }
                withStyle(
                    SpanStyle(
                        color = Color(0xFFF3F6FF),
                        fontWeight = FontWeight.Normal
                    )
                ) {
                    append(plotText)
                }
            },
            style = MaterialTheme.typography.bodyLarge.copy(
                lineHeight = 23.sp
            ),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("movie_plot_text")
        )
    }

    // Horizontal Credits Row (Director, Country, Genre/Release) matching the reference screen
    val creditItems = buildList {
        if (detail.director.isNotBlank()) {
            add(stringResource(R.string.director_label) to detail.director.trim())
        }
        if (detail.country.isNotBlank()) {
            add(stringResource(R.string.country_label) to detail.country.trim())
        }
        if (detail.genre.isNotBlank() && detail.director.isBlank()) {
            add(stringResource(R.string.genre_label) to detail.genre.trim())
        }
    }
    if (creditItems.isNotEmpty()) {
        FlowRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 2.dp),
            horizontalArrangement = Arrangement.spacedBy(20.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            creditItems.forEach { (label, value) ->
                Text(
                    text = buildAnnotatedString {
                        withStyle(
                            SpanStyle(
                                color = Color(0xFFD6E2FF),
                                fontWeight = FontWeight.ExtraBold
                            )
                        ) {
                            append(label.uppercase())
                            append(" : ")
                        }
                        withStyle(
                            SpanStyle(
                                color = Color.White,
                                fontWeight = FontWeight.Medium
                            )
                        ) {
                            append(value)
                        }
                    },
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
    }

    // Cast Portrait Strip matching the reference photo's horizontal portrait row
    if (castMembers.isNotEmpty()) {
        LazyRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 4.dp)
                .testTag("movie_cast_strip"),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(end = 12.dp)
        ) {
            items(castMembers, key = { it }) { actorName ->
                CastPortraitCard(
                    actorName = actorName,
                    photoUrl = castPhotos[actorName].orEmpty()
                )
            }
        }
    }
}

@Composable
private fun CastPortraitCard(
    actorName: String,
    photoUrl: String
) {
    val interactionSource = remember { MutableInteractionSource() }
    val focused by interactionSource.collectIsFocusedAsState()
    val scale by animateFloatAsState(
        targetValue = if (focused) 1.05f else 1f,
        label = "cast_card_scale"
    )
    val initials = remember(actorName) {
        actorName.split(' ')
            .filter { it.isNotBlank() }
            .take(2)
            .joinToString("") { it.first().uppercaseChar().toString() }
            .ifBlank { "?" }
    }
    var photoFailed by remember(photoUrl) { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .width(98.dp)
            .aspectRatio(0.75f)
            .scale(scale)
            .clip(RoundedCornerShape(6.dp))
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFF1E3266), Color(0xFF0E1836))
                )
            )
            .border(
                width = if (focused) 2.2.dp else 1.dp,
                color = if (focused) CinemaFocusRim else Color.White.copy(alpha = 0.65f),
                shape = RoundedCornerShape(6.dp)
            )
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = {}
            )
    ) {
        if (photoUrl.isNotBlank() && !photoFailed) {
            AsyncImage(
                model = photoUrl,
                contentDescription = actorName,
                contentScale = ContentScale.Crop,
                onError = { photoFailed = true },
                onSuccess = { photoFailed = false },
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(bottom = 24.dp),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(Color(0x44FFFFFF))
                        .border(1.dp, Color.White.copy(alpha = 0.35f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = initials,
                        fontFamily = OutfitFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = Color.White
                    )
                }
            }
        }

        // Bottom readable nameplate band matching reference cast cards
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color.Transparent, Color(0xCC060D20), Color(0xEB040918))
                    )
                )
                .padding(horizontal = 6.dp, vertical = 5.dp)
        ) {
            Text(
                text = actorName,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.SemiBold,
                    lineHeight = 13.sp
                ),
                color = Color.White,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Start
            )
        }
    }
}

@Composable
private fun MoviePosterHeroCard(
    title: String,
    resolvedCover: String,
    resolvedBackdrop: String,
    modifier: Modifier = Modifier
) {
    var coverFailed by remember(resolvedCover) { mutableStateOf(false) }
    var backdropCoverFailed by remember(resolvedBackdrop) { mutableStateOf(false) }
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .border(1.2.dp, Color.White.copy(alpha = 0.42f), RoundedCornerShape(10.dp))
            .background(ObsidianCard),
        contentAlignment = Alignment.Center
    ) {
        if (resolvedCover.isNotBlank() && !coverFailed) {
            AsyncImage(
                model = resolvedCover,
                contentDescription = title,
                contentScale = ContentScale.Crop,
                onError = { coverFailed = true },
                onSuccess = { coverFailed = false },
                modifier = Modifier.fillMaxSize()
            )
        } else if (resolvedBackdrop.isNotBlank() && resolvedBackdrop != resolvedCover && !backdropCoverFailed) {
            AsyncImage(
                model = resolvedBackdrop,
                contentDescription = title,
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
                modifier = Modifier.size(54.dp)
            )
        }
    }
}

@Composable
private fun MovieBackButton(
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val backInteraction = remember { MutableInteractionSource() }
    val backFocused by backInteraction.collectIsFocusedAsState()
    IconButton(
        onClick = onBack,
        interactionSource = backInteraction,
        modifier = modifier
            .clip(CircleShape)
            .background(if (backFocused) CinemaFocusFill else Color(0x99050D24))
            .border(
                width = if (backFocused) 2.2.dp else 1.dp,
                color = if (backFocused) CinemaFocusRim else Color.White.copy(alpha = 0.35f),
                shape = CircleShape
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

private fun buildYoutubeTrailerUrl(rawTrailer: String): String? {
    val trimmed = rawTrailer.trim()
    if (trimmed.isBlank()) return null
    if (trimmed.startsWith("http://", ignoreCase = true) ||
        trimmed.startsWith("https://", ignoreCase = true)
    ) {
        return trimmed
    }
    val cleanedId = trimmed.substringAfter("v=").substringBefore('&').trim()
    if (cleanedId.isBlank() || cleanedId.any { it.isWhitespace() }) return null
    return "https://www.youtube.com/watch?v=$cleanedId"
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
