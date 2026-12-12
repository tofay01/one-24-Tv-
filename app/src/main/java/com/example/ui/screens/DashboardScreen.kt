package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Mail
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.zIndex
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.local.UserSettings
import com.example.domain.model.MediaContentType
import com.example.ui.components.Luxury3DGoldText
import com.example.ui.components.TvConfirmButton
import com.example.ui.components.TvDialogDismissButton
import com.example.ui.components.rememberDashboardFocusAudioFeedback
import com.example.update.AppUpdateUiState
import com.example.update.RemoteAppUpdateInfo
import com.example.update.UpdateErrorReason
import com.example.ui.theme.CrimsonPrimary
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val LuxuryBgDeep = Color(0xFF0A0501)
private val GoldHighlight = Color(0xFFFFE7A6)
private val GoldPrimary = Color(0xFFF5B951)
private val GoldBronze = Color(0xFFC87B24)
private val GoldDeep = Color(0xFF5C2F08)
private val BronzeCardSurface = Color(0xFF211206)

@Composable
fun DashboardScreen(
    settings: UserSettings,
    liveCount: Int,
    vodCount: Int,
    seriesCount: Int,
    favoritesCount: Int,
    historyCount: Int,
    isRefreshing: Boolean,
    refreshMessage: String?,
    onConsumeRefreshMessage: () -> Unit,
    onOpenCatalog: (MediaContentType) -> Unit,
    onOpenFavorites: () -> Unit,
    onOpenAccount: () -> Unit,
    onOpenSettings: () -> Unit,
    onRefreshClick: () -> Unit,
    onResumeLastChannel: () -> Unit,
    onLogoutConfirm: () -> Unit = {},
    onExitApp: () -> Unit = {},
    updateState: AppUpdateUiState = AppUpdateUiState.Idle,
    onDownloadUpdate: (RemoteAppUpdateInfo) -> Unit = {},
    onRetryInstallUpdate: () -> Unit = {},
    onDismissUpdatePrompt: () -> Unit = {}
) {
    val snackbarHostState = remember { SnackbarHostState() }
    var showExitDialog by remember { mutableStateOf(false) }
    var selectedTileIndex by remember { mutableIntStateOf(0) }
    val tileFocusRequesters = remember { List(3) { FocusRequester() } }
    val focusAudioFeedback = rememberDashboardFocusAudioFeedback()
    val liveTitle = stringResource(R.string.tile_live_tv)
    val moviesTitle = stringResource(R.string.tile_movies)
    val seriesTitle = stringResource(R.string.tile_series)
    val tileTitles = remember(liveTitle, moviesTitle, seriesTitle) {
        listOf(liveTitle, moviesTitle, seriesTitle)
    }
    var lastAnnouncedTile by remember { mutableIntStateOf(-1) }
    var lastAnnouncedAtMs by remember { mutableStateOf(0L) }
    var initialFocusGranted by remember { mutableStateOf(false) }

    fun announceTileFocus(index: Int, playAudio: Boolean = true) {
        selectedTileIndex = index
        if (!playAudio) return
        val now = android.os.SystemClock.uptimeMillis()
        if (index == lastAnnouncedTile && (now - lastAnnouncedAtMs) < 220L) return
        lastAnnouncedTile = index
        lastAnnouncedAtMs = now
        focusAudioFeedback.playTileFocusTone(index)
    }

    LaunchedEffect(Unit) {
        androidx.compose.runtime.withFrameNanos { }
        runCatching { tileFocusRequesters[selectedTileIndex].requestFocus() }
        androidx.compose.runtime.withFrameNanos { }
        initialFocusGranted = true
    }

    LaunchedEffect(refreshMessage) {
        if (refreshMessage != null) {
            snackbarHostState.showSnackbar(refreshMessage)
            onConsumeRefreshMessage()
        }
    }

    if (showExitDialog) {
        AlertDialog(
            onDismissRequest = { showExitDialog = false },
            title = { Text(stringResource(R.string.exit_app_confirm_title)) },
            text = { Text(stringResource(R.string.exit_app_confirm_msg)) },
            confirmButton = {
                TvConfirmButton(
                    onClick = {
                        showExitDialog = false
                        onExitApp()
                    },
                    modifier = Modifier.testTag("dashboard_confirm_exit_button")
                ) {
                    Text(stringResource(R.string.confirm), fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TvDialogDismissButton(onClick = { showExitDialog = false }) {
                    Text(stringResource(R.string.cancel), fontWeight = FontWeight.SemiBold)
                }
            }
        )
    }

    when (updateState) {
        is AppUpdateUiState.Available -> {
            AlertDialog(
                onDismissRequest = onDismissUpdatePrompt,
                title = { Text(stringResource(R.string.setting_updates_available_title)) },
                text = {
                    Text(
                        stringResource(
                            R.string.setting_updates_available_msg,
                            updateState.update.versionName
                        )
                    )
                },
                confirmButton = {
                    TvConfirmButton(
                        onClick = { onDownloadUpdate(updateState.update) },
                        containerColor = GoldPrimary,
                        focusedContainerColor = Color(0xFFFFE082),
                        contentColor = LuxuryBgDeep,
                        focusedContentColor = LuxuryBgDeep,
                        modifier = Modifier.testTag("dashboard_update_install_button")
                    ) {
                        Text(stringResource(R.string.setting_updates_install_now), fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = {
                    TvDialogDismissButton(onClick = onDismissUpdatePrompt) {
                        Text(stringResource(R.string.setting_updates_later), fontWeight = FontWeight.SemiBold)
                    }
                }
            )
        }
        is AppUpdateUiState.Downloading -> {
            AlertDialog(
                onDismissRequest = {},
                title = { Text(stringResource(R.string.setting_updates_title)) },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(stringResource(R.string.setting_updates_downloading, updateState.progressPercent))
                        LinearProgressIndicator(
                            progress = { updateState.progressPercent / 100f },
                            color = GoldPrimary,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                },
                confirmButton = {}
            )
        }
        is AppUpdateUiState.ReadyToInstall -> {
            AlertDialog(
                onDismissRequest = onDismissUpdatePrompt,
                title = { Text(stringResource(R.string.setting_updates_available_title)) },
                text = {
                    Text(
                        if (updateState.needsPermission) {
                            stringResource(R.string.setting_updates_permission_needed)
                        } else {
                            stringResource(R.string.setting_updates_available_msg, updateState.update.versionName)
                        }
                    )
                },
                confirmButton = {
                    TvConfirmButton(
                        onClick = onRetryInstallUpdate,
                        containerColor = GoldPrimary,
                        focusedContainerColor = Color(0xFFFFE082),
                        contentColor = LuxuryBgDeep,
                        focusedContentColor = LuxuryBgDeep
                    ) {
                        Text(stringResource(R.string.setting_updates_retry_install), fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = {
                    TvDialogDismissButton(onClick = onDismissUpdatePrompt) {
                        Text(stringResource(R.string.setting_updates_later), fontWeight = FontWeight.SemiBold)
                    }
                }
            )
        }
        is AppUpdateUiState.Error -> {
            if (updateState.reason == UpdateErrorReason.SIGNATURE_MISMATCH ||
                updateState.reason == UpdateErrorReason.VERSION_DOWNGRADE ||
                updateState.reason == UpdateErrorReason.INVALID_APK ||
                updateState.reason == UpdateErrorReason.INSTALL_FAILED
            ) {
                val messageRes = when (updateState.reason) {
                    UpdateErrorReason.SIGNATURE_MISMATCH -> R.string.setting_updates_error_signature
                    UpdateErrorReason.VERSION_DOWNGRADE -> R.string.setting_updates_error_downgrade
                    UpdateErrorReason.INVALID_APK -> R.string.setting_updates_error_network
                    UpdateErrorReason.INSTALL_FAILED,
                    UpdateErrorReason.REPO_MISSING,
                    UpdateErrorReason.NETWORK_ERROR -> R.string.setting_updates_error_install
                }
                AlertDialog(
                    onDismissRequest = onDismissUpdatePrompt,
                    title = { Text(stringResource(R.string.setting_updates_title)) },
                    text = { Text(stringResource(messageRes)) },
                    confirmButton = {
                        TvConfirmButton(
                            onClick = onDismissUpdatePrompt,
                            containerColor = GoldPrimary,
                            focusedContainerColor = Color(0xFFFFE082),
                            contentColor = LuxuryBgDeep,
                            focusedContentColor = LuxuryBgDeep,
                            modifier = Modifier.testTag("dashboard_update_error_dismiss_button")
                        ) {
                            Text(stringResource(R.string.confirm), fontWeight = FontWeight.Bold)
                        }
                    }
                )
            }
        }
        else -> Unit
    }

    val unlimitedText = stringResource(R.string.unlimited_label)
    val activeLocale = LocalConfiguration.current.locales[0] ?: Locale.getDefault()
    val expDateFormatted = remember(settings.accountDetails.expDateEpoch, unlimitedText, activeLocale) {
        val epoch = settings.accountDetails.expDateEpoch
        if (epoch <= 0L) {
            unlimitedText
        } else {
            runCatching {
                val sdf = SimpleDateFormat("MMMM dd, yyyy", activeLocale)
                sdf.format(Date(epoch * 1000L))
            }.getOrDefault(unlimitedText)
        }
    }

    Scaffold(
        containerColor = LuxuryBgDeep,
        contentWindowInsets = WindowInsets.safeDrawing,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(LuxuryBgDeep)
        ) {
            Image(
                painter = painterResource(id = R.drawable.bg_dashboard_golden_rays),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            // Soft edge scrim so top header and bottom controls remain legible without dimming the golden glow
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            0.0f to Color(0xFF120802).copy(alpha = 0.38f),
                            0.22f to Color.Transparent,
                            0.78f to Color.Transparent,
                            1.0f to Color(0xFF100701).copy(alpha = 0.44f)
                        )
                    )
            )

            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                val containerWidth = maxWidth
                val containerHeight = maxHeight
                val isWide = maxWidth >= 520.dp
                val arrowSize = if (isWide) 40.dp else 26.dp
                val tileSpacing = if (isWide) 14.dp else 4.dp
                val cardAspect = 736f / 1030f
                val tileHeight: Dp
                val tileWidth: Dp
                if (isWide) {
                    val maxRowWidthForTiles = (maxWidth - arrowSize * 2 - tileSpacing * 4 - 44.dp).coerceAtLeast(280.dp)
                    val maxWidthPerTile = maxRowWidthForTiles / 3f
                    val desiredHeight = (containerHeight * 0.59f).coerceIn(185.dp, 360.dp)
                    val maxAllowedHeight = (containerHeight * 0.61f).coerceAtLeast(150.dp)
                    val candidateWidth = desiredHeight * cardAspect
                    val maxWidthForHeight = maxAllowedHeight * cardAspect
                    tileWidth = minOf(candidateWidth, maxWidthPerTile, maxWidthForHeight).coerceAtLeast(90.dp)
                    tileHeight = tileWidth / cardAspect
                } else {
                    val maxAllowedHeight = (containerHeight * 0.56f).coerceAtLeast(110.dp)
                    val availableCompactWidth = (maxWidth - 80.dp).coerceAtLeast(210.dp)
                    tileWidth = minOf(
                        (availableCompactWidth / 3f).coerceIn(70.dp, 134.dp),
                        maxAllowedHeight * cardAspect
                    ).coerceAtLeast(70.dp)
                    tileHeight = tileWidth / cardAspect
                }

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .heightIn(min = containerHeight)
                        .padding(vertical = if (isWide) 10.dp else 8.dp),
                    verticalArrangement = Arrangement.SpaceBetween,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // 1. Luxury Top Bar: Ornate Royal Crest Plaque ("ONE 24 TV ROYAL") + 3 golden circles right
                    val royalBannerAspect = 359f / 112f
                    val centerTopBanner = isWide && containerWidth >= 680.dp
                    val topBannerHeight: Dp
                    val topBannerWidth: Dp
                    if (centerTopBanner) {
                        val maxCenterBannerWidth = (containerWidth - 360.dp).coerceIn(200.dp, 320.dp)
                        val desiredBannerHeight = (containerHeight * 0.135f).coerceIn(58.dp, 86.dp)
                        topBannerWidth = minOf(desiredBannerHeight * royalBannerAspect, maxCenterBannerWidth)
                        topBannerHeight = topBannerWidth / royalBannerAspect
                    } else if (isWide) {
                        val availWidth = (containerWidth - 208.dp).coerceAtLeast(180.dp)
                        topBannerWidth = minOf(availWidth, 236.dp)
                        topBannerHeight = topBannerWidth / royalBannerAspect
                    } else {
                        val availWidth = (containerWidth - 146.dp).coerceAtLeast(148.dp)
                        topBannerWidth = minOf(availWidth, 210.dp)
                        topBannerHeight = topBannerWidth / royalBannerAspect
                    }

                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = if (isWide) 24.dp else 14.dp, vertical = 2.dp)
                        ) {
                            RoyalTopBrandBanner(
                                title = "ONE 24 TV ROYAL",
                                bannerWidth = topBannerWidth,
                                bannerHeight = topBannerHeight,
                                isCompact = !isWide,
                                modifier = Modifier.align(if (centerTopBanner) Alignment.Center else Alignment.CenterStart)
                            )

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(if (isWide) 12.dp else 6.dp),
                                modifier = Modifier.align(Alignment.CenterEnd)
                            ) {
                                GoldTopCircleButton(
                                    icon = Icons.Filled.AccessTime,
                                    contentDescription = stringResource(R.string.section_continue_watching),
                                    brightStyle = false,
                                    buttonSize = if (isWide) 40.dp else 32.dp,
                                    testTag = "dashboard_history_button",
                                    onClick = onOpenFavorites
                                )

                                GoldTopCircleButton(
                                    icon = Icons.Filled.Mail,
                                    contentDescription = stringResource(R.string.section_account),
                                    brightStyle = true,
                                    buttonSize = if (isWide) 40.dp else 32.dp,
                                    testTag = "dashboard_account_pill",
                                    onClick = onOpenAccount
                                )

                                val refreshCircleSize = if (isWide) 40.dp else 32.dp
                                val refreshInteraction = remember { MutableInteractionSource() }
                                val refreshFocused by refreshInteraction.collectIsFocusedAsState()
                                Box(
                                    modifier = Modifier
                                        .size(refreshCircleSize)
                                        .shadow(
                                            elevation = if (refreshFocused) 14.dp else 8.dp,
                                            shape = CircleShape,
                                            ambientColor = GoldBronze,
                                            spotColor = GoldPrimary
                                        )
                                        .clip(CircleShape)
                                        .background(
                                            Brush.radialGradient(
                                                colors = if (refreshFocused) {
                                                    listOf(GoldPrimary, GoldBronze)
                                                } else {
                                                    listOf(Color(0xFF6B3B12), Color(0xFF2B1404))
                                                }
                                            )
                                        )
                                        .border(
                                            width = if (refreshFocused) 2.5.dp else 1.4.dp,
                                            color = if (refreshFocused) Color.White else GoldPrimary,
                                            shape = CircleShape
                                        )
                                        .clickable(
                                            interactionSource = refreshInteraction,
                                            indication = LocalIndication.current,
                                            enabled = !isRefreshing,
                                            onClick = onRefreshClick
                                        )
                                        .testTag("dashboard_refresh_button"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (isRefreshing) {
                                        CircularProgressIndicator(
                                            strokeWidth = 2.dp,
                                            color = GoldHighlight,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    } else {
                                        Icon(
                                            imageVector = Icons.Filled.Refresh,
                                            contentDescription = stringResource(R.string.action_refresh),
                                            tint = Color.White,
                                            modifier = Modifier.size(if (isWide) 21.dp else 17.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    AnimatedVisibility(visible = isRefreshing) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 28.dp, vertical = 4.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(BronzeCardSurface.copy(alpha = 0.92f))
                                .border(1.dp, GoldBronze.copy(alpha = 0.55f), RoundedCornerShape(10.dp))
                                .padding(10.dp)
                        ) {
                            Text(
                                text = stringResource(R.string.refreshing_content),
                                style = MaterialTheme.typography.labelMedium,
                                color = GoldHighlight
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            LinearProgressIndicator(
                                modifier = Modifier.fillMaxWidth(),
                                color = GoldPrimary,
                                trackColor = GoldDeep
                            )
                        }
                    }

                    // 2. Center Carousel: Left Chevron + 3 Tall Portrait Cards + Right Chevron
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = if (isWide) 16.dp else 6.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            CarouselArrowButton(
                                icon = Icons.Filled.ChevronLeft,
                                contentDescription = stringResource(R.string.back),
                                size = arrowSize,
                                testTag = "dashboard_prev_tile_button",
                                onClick = {
                                    val prev = (selectedTileIndex + 2) % 3
                                    announceTileFocus(prev, playAudio = true)
                                    runCatching { tileFocusRequesters[prev].requestFocus() }
                                }
                            )

                            Spacer(modifier = Modifier.width(if (isWide) 12.dp else 4.dp))

                            Row(
                                horizontalArrangement = Arrangement.spacedBy(tileSpacing, Alignment.CenterHorizontally),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                LuxuryPortraitTile(
                                    title = liveTitle,
                                    drawableRes = R.drawable.img_dz_star_live,
                                    isCompact = !isWide,
                                    isSelected = selectedTileIndex == 0,
                                    focusRequester = tileFocusRequesters[0],
                                    onFocused = { announceTileFocus(0, playAudio = initialFocusGranted) },
                                    testTag = "card_live_tv",
                                    onClick = {
                                        selectedTileIndex = 0
                                        onOpenCatalog(MediaContentType.LIVE)
                                    },
                                    tileWidth = tileWidth,
                                    tileHeight = tileHeight
                                )
                                LuxuryPortraitTile(
                                    title = moviesTitle,
                                    drawableRes = R.drawable.img_dz_star_movies,
                                    isCompact = !isWide,
                                    isSelected = selectedTileIndex == 1,
                                    focusRequester = tileFocusRequesters[1],
                                    onFocused = { announceTileFocus(1, playAudio = initialFocusGranted) },
                                    testTag = "card_movies",
                                    onClick = {
                                        selectedTileIndex = 1
                                        onOpenCatalog(MediaContentType.VOD)
                                    },
                                    tileWidth = tileWidth,
                                    tileHeight = tileHeight
                                )
                                LuxuryPortraitTile(
                                    title = seriesTitle,
                                    drawableRes = R.drawable.img_dz_star_series,
                                    isCompact = !isWide,
                                    isSelected = selectedTileIndex == 2,
                                    focusRequester = tileFocusRequesters[2],
                                    onFocused = { announceTileFocus(2, playAudio = initialFocusGranted) },
                                    testTag = "card_series",
                                    onClick = {
                                        selectedTileIndex = 2
                                        onOpenCatalog(MediaContentType.SERIES)
                                    },
                                    tileWidth = tileWidth,
                                    tileHeight = tileHeight
                                )
                            }

                            Spacer(modifier = Modifier.width(if (isWide) 12.dp else 4.dp))

                            CarouselArrowButton(
                                icon = Icons.Filled.ChevronRight,
                                contentDescription = stringResource(R.string.play_now),
                                size = arrowSize,
                                testTag = "dashboard_next_tile_button",
                                onClick = {
                                    val next = (selectedTileIndex + 1) % 3
                                    announceTileFocus(next, playAudio = true)
                                    runCatching { tileFocusRequesters[next].requestFocus() }
                                }
                            )
                        }
                    }

                    // 3. Luxury Bottom Controls + Ornate Copyright Banner
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = if (isWide) 22.dp else 12.dp, vertical = 2.dp)
                            ) {
                                val accountInteraction = remember { MutableInteractionSource() }
                                val accountFocused by accountInteraction.collectIsFocusedAsState()
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center,
                                    modifier = Modifier
                                        .align(Alignment.Center)
                                        .widthIn(max = if (isWide) 520.dp else 310.dp)
                                        .padding(horizontal = if (isWide) 118.dp else 104.dp)
                                        .clip(RoundedCornerShape(50))
                                        .then(
                                            if (accountFocused) {
                                                Modifier
                                                    .background(GoldBronze.copy(alpha = 0.4f))
                                                    .border(1.5.dp, GoldHighlight, RoundedCornerShape(50))
                                            } else {
                                                Modifier
                                            }
                                        )
                                        .clickable(
                                            interactionSource = accountInteraction,
                                            indication = LocalIndication.current,
                                            onClick = onOpenAccount
                                        )
                                        .padding(horizontal = 6.dp, vertical = 6.dp)
                                        .testTag("card_account")
                                ) {
                                    GoldLineWithDot(
                                        leftDot = false,
                                        modifier = Modifier
                                            .weight(1f)
                                            .widthIn(min = 18.dp, max = if (isWide) 120.dp else 44.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "${stringResource(R.string.expire_prefix)} $expDateFormatted",
                                        style = TextStyle(
                                            fontSize = if (isWide) 14.sp else 12.sp,
                                            color = Color.White.copy(alpha = 0.97f),
                                            fontWeight = FontWeight.SemiBold,
                                            shadow = Shadow(
                                                color = Color(0xDD140802),
                                                offset = Offset(0f, 1.5f),
                                                blurRadius = 6f
                                            )
                                        ),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    GoldLineWithDot(
                                        leftDot = true,
                                        modifier = Modifier
                                            .weight(1f)
                                            .widthIn(min = 18.dp, max = if (isWide) 120.dp else 44.dp)
                                    )
                                }

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(if (isWide) 10.dp else 6.dp),
                                    modifier = Modifier.align(Alignment.CenterEnd)
                                ) {
                                    val exitInteraction = remember { MutableInteractionSource() }
                                    val exitFocused by exitInteraction.collectIsFocusedAsState()
                                    Box(
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .size(if (isWide) 48.dp else 44.dp)
                                            .shadow(
                                                elevation = if (exitFocused) 18.dp else 12.dp,
                                                shape = CircleShape,
                                                ambientColor = CrimsonPrimary,
                                                spotColor = GoldPrimary
                                            )
                                            .clip(CircleShape)
                                            .background(
                                                Brush.radialGradient(
                                                    colors = if (exitFocused) {
                                                        listOf(CrimsonPrimary, Color(0xFF6B1414), Color(0xFF280707))
                                                    } else {
                                                        listOf(Color(0xFF7B2014), Color(0xFF421209), Color(0xFF1F0A04))
                                                    }
                                                )
                                            )
                                            .border(
                                                width = if (exitFocused) 2.5.dp else 1.8.dp,
                                                color = if (exitFocused) Color.White else GoldHighlight.copy(alpha = 0.9f),
                                                shape = CircleShape
                                            )
                                            .clickable(
                                                interactionSource = exitInteraction,
                                                indication = LocalIndication.current,
                                                onClick = { showExitDialog = true }
                                            )
                                            .testTag("dashboard_exit_button"),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.PowerSettingsNew,
                                            contentDescription = stringResource(R.string.dashboard_exit_app),
                                            tint = Color.White,
                                            modifier = Modifier.size(if (isWide) 25.dp else 22.dp)
                                        )
                                    }

                                    val settingsInteraction = remember { MutableInteractionSource() }
                                    val settingsFocused by settingsInteraction.collectIsFocusedAsState()
                                    Box(
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .size(if (isWide) 48.dp else 44.dp)
                                            .shadow(
                                                elevation = if (settingsFocused) 18.dp else 12.dp,
                                                shape = CircleShape,
                                                ambientColor = GoldPrimary,
                                                spotColor = GoldPrimary
                                            )
                                            .clip(CircleShape)
                                            .background(
                                                Brush.radialGradient(
                                                    colors = listOf(Color(0xFF9E5A16), Color(0xFF4F2909), Color(0xFF1F0E03))
                                                )
                                            )
                                            .border(
                                                width = if (settingsFocused) 2.5.dp else 1.8.dp,
                                                color = if (settingsFocused) Color.White else GoldHighlight,
                                                shape = CircleShape
                                            )
                                            .clickable(
                                                interactionSource = settingsInteraction,
                                                indication = LocalIndication.current,
                                                onClick = onOpenSettings
                                            )
                                            .testTag("dashboard_settings_button"),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Settings,
                                            contentDescription = stringResource(R.string.section_settings),
                                            tint = Color.White,
                                            modifier = Modifier.size(if (isWide) 27.dp else 24.dp)
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(if (isWide) 4.dp else 2.dp))

                            Image(
                                painter = painterResource(id = R.drawable.bg_copyright_cartouche),
                                contentDescription = "Copyright © 2027. ONE 24 Tv GOLD . All rights reserved.",
                                contentScale = ContentScale.Fit,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .widthIn(max = if (isWide) 700.dp else 360.dp)
                                    .height(if (isWide) 42.dp else 30.dp)
                                    .padding(horizontal = if (isWide) 12.dp else 6.dp)
                                    .testTag("dashboard_copyright_banner")
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CarouselArrowButton(
    icon: ImageVector,
    contentDescription: String,
    size: Dp,
    testTag: String,
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()
    Box(
        modifier = Modifier
            .size(size)
            .shadow(
                elevation = if (isFocused) 14.dp else 8.dp,
                shape = CircleShape,
                ambientColor = GoldBronze,
                spotColor = GoldPrimary
            )
            .clip(CircleShape)
            .background(
                Brush.radialGradient(
                    colors = if (isFocused) {
                        listOf(GoldPrimary, GoldBronze)
                    } else {
                        listOf(Color(0xFF3E2209).copy(alpha = 0.9f), Color(0xFF160B03).copy(alpha = 0.95f))
                    }
                )
            )
            .border(
                width = if (isFocused) 2.2.dp else 1.4.dp,
                color = if (isFocused) GoldHighlight else GoldPrimary.copy(alpha = 0.85f),
                shape = CircleShape
            )
            .clickable(
                interactionSource = interactionSource,
                indication = LocalIndication.current,
                onClick = onClick
            )
            .testTag(testTag),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = Color.White,
            modifier = Modifier.size(size * 0.62f)
        )
    }
}

@Composable
private fun GoldLineWithDot(
    leftDot: Boolean,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (leftDot) {
            Box(
                modifier = Modifier
                    .size(3.5.dp)
                    .clip(CircleShape)
                    .background(GoldHighlight)
            )
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(1.dp)
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(GoldPrimary.copy(alpha = 0.9f), Color.Transparent)
                        )
                    )
            )
        } else {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(1.dp)
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(Color.Transparent, GoldPrimary.copy(alpha = 0.9f))
                        )
                    )
            )
            Box(
                modifier = Modifier
                    .size(3.5.dp)
                    .clip(CircleShape)
                    .background(GoldHighlight)
            )
        }
    }
}

@Composable
private fun GoldTopCircleButton(
    icon: ImageVector,
    contentDescription: String,
    brightStyle: Boolean,
    buttonSize: Dp = 40.dp,
    testTag: String,
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()
    val bgBrush = if (brightStyle || isFocused) {
        Brush.radialGradient(colors = listOf(Color(0xFFAE681F), Color(0xFF5D3109), Color(0xFF281304)))
    } else {
        Brush.radialGradient(colors = listOf(Color(0xFF6B3B12), Color(0xFF2B1404)))
    }
    Box(
        modifier = Modifier
            .size(buttonSize)
            .shadow(
                elevation = if (isFocused) 14.dp else 8.dp,
                shape = CircleShape,
                ambientColor = GoldBronze,
                spotColor = GoldPrimary
            )
            .clip(CircleShape)
            .background(bgBrush)
            .border(
                width = if (isFocused) 2.5.dp else 1.4.dp,
                color = if (isFocused) Color.White else if (brightStyle) GoldHighlight else GoldPrimary.copy(alpha = 0.85f),
                shape = CircleShape
            )
            .clickable(
                interactionSource = interactionSource,
                indication = LocalIndication.current,
                onClick = onClick
            )
            .testTag(testTag),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = if (brightStyle || isFocused) Color(0xFFFFF8E1) else Color.White,
            modifier = Modifier.size(buttonSize * 0.52f)
        )
    }
}

@Composable
private fun LuxuryPortraitTile(
    title: String,
    drawableRes: Int,
    isCompact: Boolean,
    isSelected: Boolean,
    focusRequester: FocusRequester,
    onFocused: () -> Unit,
    testTag: String,
    onClick: () -> Unit,
    tileWidth: Dp,
    tileHeight: Dp
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()
    var wasFocused by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (isFocused) 1.09f else 1f,
        label = "star_medallion_scale"
    )
    val cornerDp = if (isCompact) 10.dp else 14.dp
    val tileBoxShape = RoundedCornerShape(cornerDp)

    Box(
        modifier = Modifier
            .zIndex(if (isFocused) 2f else 0f)
            .width(tileWidth)
            .height(tileHeight)
            .scale(scale)
            .semantics { contentDescription = title }
            .drawBehind {
                if (isFocused || isSelected) {
                    val glowRadius = size.maxDimension * (if (isFocused) 0.74f else 0.56f)
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                Color(0xFFFFFCE0).copy(alpha = if (isFocused) 0.88f else 0.22f),
                                GoldPrimary.copy(alpha = if (isFocused) 0.45f else 0.08f),
                                Color.Transparent
                            ),
                            center = center,
                            radius = glowRadius
                        ),
                        radius = glowRadius,
                        center = center
                    )
                }
                if (isFocused) {
                    val outset = 4.dp.toPx()
                    val outerRadius = (cornerDp + 4.dp).toPx()
                    drawRoundRect(
                        color = Color(0xFFFFFCE6).copy(alpha = 0.94f),
                        topLeft = Offset(-outset, -outset),
                        size = Size(size.width + outset * 2f, size.height + outset * 2f),
                        cornerRadius = CornerRadius(outerRadius, outerRadius),
                        style = Stroke(width = 2.6.dp.toPx())
                    )
                }
            }
            .shadow(
                elevation = if (isFocused) 24.dp else 8.dp,
                shape = tileBoxShape,
                ambientColor = if (isFocused) Color(0xFF02091E) else Color(0xFF041432),
                spotColor = if (isFocused) Color(0xFFFFF5B8) else GoldPrimary
            )
            .clip(tileBoxShape)
            .border(
                width = if (isFocused) 3.4.dp else 1.2.dp,
                brush = if (isFocused) {
                    Brush.linearGradient(
                        colors = listOf(
                            Color.White,
                            GoldHighlight,
                            Color(0xFFFFD15C),
                            Color.White
                        )
                    )
                } else {
                    Brush.linearGradient(
                        colors = listOf(
                            GoldPrimary.copy(alpha = if (isSelected) 0.72f else 0.48f),
                            GoldBronze.copy(alpha = if (isSelected) 0.72f else 0.48f)
                        )
                    )
                },
                shape = tileBoxShape
            )
            .focusRequester(focusRequester)
            .onFocusChanged { focusState ->
                val nowFocused = focusState.isFocused
                if (nowFocused && !wasFocused) {
                    onFocused()
                }
                wasFocused = nowFocused
            }
            .clickable(
                interactionSource = interactionSource,
                indication = LocalIndication.current,
                onClick = onClick
            )
            .testTag(testTag)
    ) {
        // Ornate royal-blue & gold mandala outer card frame (736x1030)
        Image(
            painter = painterResource(id = R.drawable.bg_card_mandala_frame),
            contentDescription = null,
            contentScale = ContentScale.FillBounds,
            modifier = Modifier.fillMaxSize()
        )

        if (isFocused) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .border(
                        width = 1.4.dp,
                        color = Color(0xFF050F2B).copy(alpha = 0.85f),
                        shape = tileBoxShape
                    )
            )
        }

        // Inner gold-bordered rectangle bounds measured from bg_card_mandala_frame:
        // Left ~13.6%, Right ~14.1%, Top ~13.8%, Bottom ~13.8%, plus clean breathing inset
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(
                    start = tileWidth * 0.146f,
                    end = tileWidth * 0.150f,
                    top = tileHeight * 0.148f,
                    bottom = tileHeight * 0.148f
                ),
            contentAlignment = Alignment.Center
        ) {
            // Star medallion centered proportionally inside the inner gold rectangle
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth(0.94f)
                    .aspectRatio(580f / 540f),
                contentAlignment = Alignment.Center
            ) {
                val emblemWidth = maxWidth
                val emblemHeight = maxHeight
                val labelFontSp = remember(emblemWidth, isCompact) {
                    val raw = emblemWidth.value * (if (isCompact) 0.095f else 0.082f)
                    raw.coerceIn(6.5f, 13.5f).sp
                }

                Image(
                    painter = painterResource(id = drawableRes),
                    contentDescription = title,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxSize()
                )

                // Crisp localized golden title centered cleanly inside the dark emerald plaque
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = emblemHeight * 0.198f)
                        .width(emblemWidth * 0.50f)
                        .height(emblemHeight * 0.122f),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = title,
                        fontSize = labelFontSp,
                        lineHeight = labelFontSp * 1.15f,
                        color = if (isFocused) Color.White else GoldHighlight,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = if (isCompact) (-0.1).sp else 0.3.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.labelLarge.copy(
                            shadow = Shadow(
                                color = if (isFocused) Color(0xFF000000) else Color(0xFF020C03),
                                offset = Offset(0f, 2f),
                                blurRadius = if (isFocused) 7f else 4f
                            )
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}

@Composable
private fun RoyalTopBrandBanner(
    title: String,
    bannerWidth: Dp,
    bannerHeight: Dp,
    isCompact: Boolean,
    modifier: Modifier = Modifier
) {
    val fontSize = remember(bannerWidth) {
        (bannerWidth.value * 0.052f).coerceIn(8.5f, 17.5f).sp
    }
    val letterSpacing = remember(bannerWidth) {
        (bannerWidth.value * 0.0028f).coerceIn(0.3f, 1.0f).sp
    }
    val depthDp = remember(isCompact) {
        if (isCompact) 1.4.dp else 2.0.dp
    }

    Box(
        modifier = modifier
            .width(bannerWidth)
            .height(bannerHeight)
            .testTag("dashboard_brand_banner"),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(id = R.drawable.bg_top_royal_banner),
            contentDescription = null,
            contentScale = ContentScale.FillBounds,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxWidth(0.76f)
                .fillMaxHeight(0.46f),
            contentAlignment = Alignment.Center
        ) {
            Luxury3DGoldText(
                text = title,
                fontSize = fontSize,
                letterSpacing = letterSpacing,
                depthDp = depthDp,
                testTag = "dashboard_brand_title"
            )
        }
    }
}


