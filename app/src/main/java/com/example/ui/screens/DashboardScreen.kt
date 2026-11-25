package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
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
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Mail
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.local.UserSettings
import com.example.domain.model.MediaContentType
import com.example.ui.theme.CrimsonPrimary
import com.example.ui.theme.OutfitFontFamily
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val EspressoCenterGlow = Color(0xFF3E2209)
private val EspressoDark = Color(0xFF170C03)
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
    onLogoutConfirm: () -> Unit
) {
    val snackbarHostState = remember { SnackbarHostState() }
    var showLogoutDialog by remember { mutableStateOf(false) }
    var selectedTileIndex by remember { mutableIntStateOf(0) }
    val tileFocusRequesters = remember { List(3) { FocusRequester() } }

    LaunchedEffect(Unit) {
        androidx.compose.runtime.withFrameNanos { }
        runCatching { tileFocusRequesters[selectedTileIndex].requestFocus() }
    }

    LaunchedEffect(refreshMessage) {
        if (refreshMessage != null) {
            snackbarHostState.showSnackbar(refreshMessage)
            onConsumeRefreshMessage()
        }
    }

    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            title = { Text(stringResource(R.string.logout_confirm_title)) },
            text = { Text(stringResource(R.string.logout_confirm_msg)) },
            confirmButton = {
                Button(
                    onClick = {
                        showLogoutDialog = false
                        onLogoutConfirm()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CrimsonPrimary),
                    modifier = Modifier.testTag("dashboard_confirm_logout_button")
                ) {
                    Text(stringResource(R.string.confirm))
                }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutDialog = false }) {
                    Text(stringResource(R.string.cancel))
                }
            }
        )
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
                .background(
                    Brush.radialGradient(
                        colors = listOf(EspressoCenterGlow, EspressoDark, LuxuryBgDeep),
                        radius = 1500f
                    )
                )
        ) {
            LuxuryMosaicGoldBackground(modifier = Modifier.fillMaxSize())

            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                val containerHeight = maxHeight
                val isWide = maxWidth >= 520.dp
                val arrowSize = if (isWide) 40.dp else 28.dp
                val tileSpacing = if (isWide) 18.dp else 8.dp
                val tileWidth = if (isWide) {
                    minOf(
                        (maxWidth * 0.68f - 36.dp) / 3f,
                        containerHeight * 0.42f,
                        196.dp
                    ).coerceAtLeast(108.dp)
                } else {
                    ((maxWidth - 88.dp) / 3f).coerceIn(82.dp, 114.dp)
                }
                val tileHeight = tileWidth * (if (isWide) 1.18f else 1.22f)

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .heightIn(min = containerHeight)
                        .padding(vertical = 8.dp),
                    verticalArrangement = Arrangement.SpaceBetween,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // 1. Luxury Top Bar: no server label, centered uppercase ONE 24 TV, 3 golden circle icons right
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 18.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = buildAnnotatedString {
                                    withStyle(
                                        SpanStyle(
                                            color = Color.White,
                                            fontWeight = FontWeight.Black
                                        )
                                    ) {
                                        append("ONE ")
                                    }
                                    withStyle(
                                        SpanStyle(
                                            color = GoldPrimary,
                                            fontWeight = FontWeight.ExtraBold
                                        )
                                    ) {
                                        append("24")
                                    }
                                    withStyle(
                                        SpanStyle(
                                            color = Color.White,
                                            fontWeight = FontWeight.Black
                                        )
                                    ) {
                                        append(" TV")
                                    }
                                },
                                fontFamily = OutfitFontFamily,
                                fontSize = if (isWide) 28.sp else 22.sp,
                                letterSpacing = 1.sp,
                                maxLines = 1,
                                modifier = Modifier
                                    .align(Alignment.Center)
                                    .testTag("dashboard_brand_title")
                            )

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(if (isWide) 10.dp else 6.dp),
                                modifier = Modifier.align(Alignment.CenterEnd)
                            ) {
                                GoldTopCircleButton(
                                    icon = Icons.Filled.AccessTime,
                                    contentDescription = stringResource(R.string.section_continue_watching),
                                    brightStyle = false,
                                    buttonSize = if (isWide) 38.dp else 32.dp,
                                    testTag = "dashboard_history_button",
                                    onClick = onOpenFavorites
                                )

                                GoldTopCircleButton(
                                    icon = Icons.Filled.Mail,
                                    contentDescription = stringResource(R.string.section_account),
                                    brightStyle = true,
                                    buttonSize = if (isWide) 38.dp else 32.dp,
                                    testTag = "dashboard_account_pill",
                                    onClick = onOpenAccount
                                )

                                val refreshCircleSize = if (isWide) 38.dp else 32.dp
                                val refreshInteraction = remember { MutableInteractionSource() }
                                val refreshFocused by refreshInteraction.collectIsFocusedAsState()
                                Box(
                                    modifier = Modifier
                                        .size(refreshCircleSize)
                                        .clip(CircleShape)
                                        .background(
                                            Brush.radialGradient(
                                                colors = if (refreshFocused) {
                                                    listOf(GoldPrimary, GoldBronze)
                                                } else {
                                                    listOf(Color(0xFF4F2B0B), Color(0xFF1A0D03))
                                                }
                                            )
                                        )
                                        .border(
                                            width = if (refreshFocused) 2.5.dp else 1.5.dp,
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
                                            tint = GoldHighlight,
                                            modifier = Modifier.size(if (isWide) 20.dp else 17.dp)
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
                                .padding(horizontal = 24.dp, vertical = 4.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(BronzeCardSurface.copy(alpha = 0.92f))
                                .border(1.dp, GoldBronze.copy(alpha = 0.5f), RoundedCornerShape(10.dp))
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

                    // 2. Center Carousel: Left Chevron + 3 Rounded-Oval Medallions + Right Chevron + Downward Triangle
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = if (isWide) 18.dp else 6.dp, vertical = 6.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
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
                                        selectedTileIndex = prev
                                        runCatching { tileFocusRequesters[prev].requestFocus() }
                                    }
                                )

                                Spacer(modifier = Modifier.width(if (isWide) 14.dp else 6.dp))

                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(tileSpacing, Alignment.CenterHorizontally),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    LuxuryPortraitTile(
                                        title = stringResource(R.string.tile_live_tv),
                                        drawableRes = R.drawable.img_tile_v3_tv,
                                        isCompact = !isWide,
                                        isSelected = selectedTileIndex == 0,
                                        focusRequester = tileFocusRequesters[0],
                                        onFocused = { selectedTileIndex = 0 },
                                        testTag = "card_live_tv",
                                        onClick = {
                                            selectedTileIndex = 0
                                            onOpenCatalog(MediaContentType.LIVE)
                                        },
                                        tileWidth = tileWidth,
                                        tileHeight = tileHeight
                                    )
                                    LuxuryPortraitTile(
                                        title = stringResource(R.string.tile_movies),
                                        drawableRes = R.drawable.img_tile_v3_movies,
                                        isCompact = !isWide,
                                        isSelected = selectedTileIndex == 1,
                                        focusRequester = tileFocusRequesters[1],
                                        onFocused = { selectedTileIndex = 1 },
                                        testTag = "card_movies",
                                        onClick = {
                                            selectedTileIndex = 1
                                            onOpenCatalog(MediaContentType.VOD)
                                        },
                                        tileWidth = tileWidth,
                                        tileHeight = tileHeight
                                    )
                                    LuxuryPortraitTile(
                                        title = stringResource(R.string.tile_series),
                                        drawableRes = R.drawable.img_tile_v3_series,
                                        isCompact = !isWide,
                                        isSelected = selectedTileIndex == 2,
                                        focusRequester = tileFocusRequesters[2],
                                        onFocused = { selectedTileIndex = 2 },
                                        testTag = "card_series",
                                        onClick = {
                                            selectedTileIndex = 2
                                            onOpenCatalog(MediaContentType.SERIES)
                                        },
                                        tileWidth = tileWidth,
                                        tileHeight = tileHeight
                                    )
                                }

                                Spacer(modifier = Modifier.width(if (isWide) 14.dp else 6.dp))

                                CarouselArrowButton(
                                    icon = Icons.Filled.ChevronRight,
                                    contentDescription = stringResource(R.string.play_now),
                                    size = arrowSize,
                                    testTag = "dashboard_next_tile_button",
                                    onClick = {
                                        val next = (selectedTileIndex + 1) % 3
                                        selectedTileIndex = next
                                        runCatching { tileFocusRequesters[next].requestFocus() }
                                    }
                                )
                            }
                        }

                        if (settings.lastChannelId.isNotBlank() && settings.lastChannelName.isNotBlank()) {
                            val resumeInteraction = remember { MutableInteractionSource() }
                            val resumeFocused by resumeInteraction.collectIsFocusedAsState()
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = if (resumeFocused) GoldBronze.copy(alpha = 0.92f) else BronzeCardSurface.copy(alpha = 0.88f),
                                modifier = Modifier
                                    .widthIn(max = 380.dp)
                                    .border(
                                        width = if (resumeFocused) 2.dp else 1.dp,
                                        color = if (resumeFocused) Color.White else GoldPrimary.copy(alpha = 0.55f),
                                        shape = RoundedCornerShape(50)
                                    )
                                    .clip(RoundedCornerShape(50))
                                    .clickable(
                                        interactionSource = resumeInteraction,
                                        indication = LocalIndication.current,
                                        onClick = onResumeLastChannel
                                    )
                                    .testTag("dashboard_resume_last_channel")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    if (settings.lastChannelIcon.isNotBlank()) {
                                        AsyncImage(
                                            model = settings.lastChannelIcon,
                                            contentDescription = settings.lastChannelName,
                                            contentScale = ContentScale.Fit,
                                            modifier = Modifier
                                                .size(20.dp)
                                                .clip(RoundedCornerShape(5.dp))
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                    }
                                    Text(
                                        text = "${stringResource(R.string.continue_last_channel)}: ${settings.lastChannelName}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = Color.White,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f, fill = false)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Icon(
                                        imageVector = Icons.Filled.PlayArrow,
                                        contentDescription = stringResource(R.string.play_now),
                                        tint = GoldHighlight,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }

                    // 3. Luxury Bottom Bar (Favorites & Logout left, Gold-lined Expire center, Gold Settings cog right)
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 6.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(2.dp),
                                modifier = Modifier.align(Alignment.CenterStart)
                            ) {
                                val favInteraction = remember { MutableInteractionSource() }
                                val favFocused by favInteraction.collectIsFocusedAsState()
                                IconButton(
                                    onClick = onOpenFavorites,
                                    interactionSource = favInteraction,
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .then(
                                            if (favFocused) {
                                                Modifier
                                                    .clip(CircleShape)
                                                    .background(GoldBronze.copy(alpha = 0.45f))
                                                    .border(2.dp, GoldHighlight, CircleShape)
                                            } else {
                                                Modifier
                                            }
                                        )
                                        .testTag("card_favorites")
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Favorite,
                                        contentDescription = "${stringResource(R.string.section_favorites)} (${favoritesCount + historyCount})",
                                        tint = if (favFocused) Color.White else GoldPrimary.copy(alpha = 0.9f),
                                        modifier = Modifier.size(21.dp)
                                    )
                                }

                                val logoutInteraction = remember { MutableInteractionSource() }
                                val logoutFocused by logoutInteraction.collectIsFocusedAsState()
                                IconButton(
                                    onClick = { showLogoutDialog = true },
                                    interactionSource = logoutInteraction,
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .then(
                                            if (logoutFocused) {
                                                Modifier
                                                    .clip(CircleShape)
                                                    .background(CrimsonPrimary.copy(alpha = 0.5f))
                                                    .border(2.dp, GoldHighlight, CircleShape)
                                            } else {
                                                Modifier
                                            }
                                        )
                                        .testTag("dashboard_logout_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.Logout,
                                        contentDescription = stringResource(R.string.dashboard_logout),
                                        tint = if (logoutFocused) Color.White else Color.White.copy(alpha = 0.72f),
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }

                            val accountInteraction = remember { MutableInteractionSource() }
                            val accountFocused by accountInteraction.collectIsFocusedAsState()
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center,
                                modifier = Modifier
                                    .align(Alignment.Center)
                                    .padding(horizontal = 72.dp)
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
                                if (isWide) {
                                    GoldLineWithDot(leftDot = false, modifier = Modifier.width(68.dp))
                                    Spacer(modifier = Modifier.width(10.dp))
                                }
                                Text(
                                    text = "${stringResource(R.string.expire_prefix)} $expDateFormatted",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Color.White.copy(alpha = 0.95f),
                                    fontWeight = FontWeight.Medium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                if (isWide) {
                                    Spacer(modifier = Modifier.width(10.dp))
                                    GoldLineWithDot(leftDot = true, modifier = Modifier.width(68.dp))
                                }
                            }

                            val settingsInteraction = remember { MutableInteractionSource() }
                            val settingsFocused by settingsInteraction.collectIsFocusedAsState()
                            Box(
                                modifier = Modifier
                                    .align(Alignment.CenterEnd)
                                    .minimumInteractiveComponentSize()
                                    .size(44.dp)
                                    .shadow(
                                        elevation = if (settingsFocused) 16.dp else 10.dp,
                                        shape = CircleShape,
                                        ambientColor = GoldPrimary,
                                        spotColor = GoldPrimary
                                    )
                                    .clip(CircleShape)
                                    .background(
                                        Brush.radialGradient(
                                            colors = listOf(GoldHighlight, GoldPrimary, GoldBronze, Color(0xFF5A300A))
                                        )
                                    )
                                    .border(
                                        width = if (settingsFocused) 2.5.dp else 1.5.dp,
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
                                    modifier = Modifier.size(24.dp)
                                )
                            }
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
            .clip(CircleShape)
            .background(
                Brush.radialGradient(
                    colors = if (isFocused) {
                        listOf(GoldPrimary, GoldBronze)
                    } else {
                        listOf(Color(0xFF47280C), Color(0xFF1A0D03))
                    }
                )
            )
            .border(
                width = if (isFocused) 2.dp else 1.4.dp,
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
                    .size(4.dp)
                    .clip(CircleShape)
                    .background(GoldHighlight)
            )
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(1.dp)
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(GoldPrimary, Color.Transparent)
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
                            colors = listOf(Color.Transparent, GoldPrimary)
                        )
                    )
            )
            Box(
                modifier = Modifier
                    .size(4.dp)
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
    buttonSize: Dp = 38.dp,
    testTag: String,
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()
    val bgBrush = if (brightStyle || isFocused) {
        Brush.radialGradient(colors = listOf(GoldPrimary, GoldBronze, Color(0xFF5D3109)))
    } else {
        Brush.radialGradient(colors = listOf(Color(0xFF4F2B0B), Color(0xFF1A0D03)))
    }
    Box(
        modifier = Modifier
            .size(buttonSize)
            .clip(CircleShape)
            .background(bgBrush)
            .border(
                width = if (isFocused) 2.5.dp else 1.5.dp,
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
            tint = if (brightStyle || isFocused) Color.White else GoldHighlight,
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
    val activeGlow = isFocused || isSelected
    val scale by animateFloatAsState(
        targetValue = if (isFocused) 1.06f else if (isSelected) 1.02f else 1f,
        label = "portrait_tile_scale"
    )
    val cardShape = RoundedCornerShape(16.dp)
    val footerHeight = if (isCompact) 30.dp else 42.dp

    Box(
        modifier = Modifier
            .width(tileWidth)
            .height(tileHeight)
            .scale(scale)
            .then(
                if (activeGlow) {
                    Modifier.shadow(
                        elevation = if (isFocused) 24.dp else 16.dp,
                        shape = cardShape,
                        ambientColor = GoldHighlight,
                        spotColor = GoldPrimary
                    )
                } else {
                    Modifier
                }
            )
            .clip(cardShape)
            .background(EspressoDark)
            .border(
                width = if (isFocused) 3.dp else if (isSelected) 2.2.dp else 1.2.dp,
                brush = Brush.linearGradient(
                    colors = if (activeGlow) {
                        listOf(Color(0xFFFFF8DC), GoldHighlight, GoldPrimary, GoldBronze, Color(0xFFFFF3C8))
                    } else {
                        listOf(GoldPrimary.copy(alpha = 0.65f), GoldDeep, GoldBronze.copy(alpha = 0.55f))
                    }
                ),
                shape = cardShape
            )
            .focusRequester(focusRequester)
            .onFocusChanged { if (it.isFocused) onFocused() }
            .clickable(
                interactionSource = interactionSource,
                indication = LocalIndication.current,
                onClick = onClick
            )
            .testTag(testTag)
    ) {
        Image(
            painter = painterResource(id = drawableRes),
            contentDescription = title,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = footerHeight - 2.dp)
        )

        // Subtle diagonal glass highlight across upper edge of artwork
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val sheenPath = Path().apply {
                moveTo(0f, 0f)
                lineTo(w * 0.72f, 0f)
                lineTo(w * 0.25f, h * 0.58f)
                lineTo(0f, h * 0.58f)
                close()
            }
            drawPath(
                path = sheenPath,
                brush = Brush.linearGradient(
                    colors = listOf(Color.White.copy(alpha = 0.11f), Color.Transparent),
                    start = Offset.Zero,
                    end = Offset(w * 0.5f, h * 0.5f)
                )
            )
        }

        // Sleek dark satin-bronze bottom caption bar
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(footerHeight)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFF331D0A).copy(alpha = 0.96f),
                            Color(0xFF1D0F04).copy(alpha = 0.98f),
                            Color(0xFF110802)
                        )
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                Color.Transparent,
                                GoldHighlight.copy(alpha = 0.65f),
                                Color.Transparent
                            )
                        )
                    )
            )
            Text(
                text = title,
                fontSize = if (isCompact) 10.5.sp else 14.sp,
                lineHeight = if (isCompact) 12.sp else 17.sp,
                color = Color(0xFFFFF4DC),
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 8.dp)
            )
        }
    }
}

@Composable
private fun LuxuryMosaicGoldBackground(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        if (w <= 0f || h <= 0f) return@Canvas

        // Geometric Islamic 8-pointed star & diamond tessellation in warm bronze/espresso
        val cellSize = 72.dp.toPx()
        val half = cellSize * 0.5f
        val cols = (w / cellSize).toInt() + 2
        val rows = (h / cellSize).toInt() + 2

        for (r in -1..rows) {
            for (c in -1..cols) {
                val cx = c * cellSize + (if (r % 2 != 0) half else 0f)
                val cy = r * cellSize
                val isWarmFacet = ((r + c) and 1) == 0

                val diamond = Path().apply {
                    moveTo(cx, cy - half * 0.92f)
                    lineTo(cx + half * 0.92f, cy)
                    lineTo(cx, cy + half * 0.92f)
                    lineTo(cx - half * 0.92f, cy)
                    close()
                }
                drawPath(
                    path = diamond,
                    brush = Brush.linearGradient(
                        colors = if (isWarmFacet) {
                            listOf(Color(0xFF47290D).copy(alpha = 0.52f), Color(0xFF1A0D04).copy(alpha = 0.72f))
                        } else {
                            listOf(Color(0xFF281507).copy(alpha = 0.60f), Color(0xFF0E0702).copy(alpha = 0.80f))
                        },
                        start = Offset(cx - half, cy - half),
                        end = Offset(cx + half, cy + half)
                    )
                )
                drawPath(
                    path = diamond,
                    color = GoldBronze.copy(alpha = if (isWarmFacet) 0.24f else 0.12f),
                    style = Stroke(width = 0.8.dp.toPx())
                )

                // Inner 8-point star rotated square accent on alternating cells
                if (isWarmFacet) {
                    val innerR = half * 0.44f
                    val starSquare = Path().apply {
                        moveTo(cx - innerR, cy - innerR)
                        lineTo(cx + innerR, cy - innerR)
                        lineTo(cx + innerR, cy + innerR)
                        lineTo(cx - innerR, cy + innerR)
                        close()
                    }
                    drawPath(
                        path = starSquare,
                        color = Color(0xFF6B3F16).copy(alpha = 0.22f)
                    )
                    drawPath(
                        path = starSquare,
                        color = GoldPrimary.copy(alpha = 0.16f),
                        style = Stroke(width = 0.7.dp.toPx())
                    )
                }
            }
        }

        // Soft top/bottom vignette over the mosaic pattern
        drawRect(
            brush = Brush.verticalGradient(
                0.0f to Color(0xFF2B1707).copy(alpha = 0.55f),
                0.28f to Color.Transparent,
                0.70f to Color.Transparent,
                1.0f to Color(0xFF160B03).copy(alpha = 0.72f)
            )
        )

        // Liquid caramel-bronze horizontal ribbon sweep behind the 3 portrait cards
        val midLiquidFill = Path().apply {
            moveTo(0f, h * 0.46f)
            cubicTo(w * 0.22f, h * 0.34f, w * 0.48f, h * 0.54f, w * 0.74f, h * 0.42f)
            cubicTo(w * 0.86f, h * 0.36f, w * 0.94f, h * 0.30f, w, h * 0.26f)
            lineTo(w, h * 0.62f)
            cubicTo(w * 0.86f, h * 0.58f, w * 0.72f, h * 0.64f, w * 0.50f, h * 0.68f)
            cubicTo(w * 0.28f, h * 0.72f, w * 0.12f, h * 0.60f, 0f, h * 0.68f)
            close()
        }
        drawPath(
            path = midLiquidFill,
            brush = Brush.horizontalGradient(
                colors = listOf(
                    GoldDeep.copy(alpha = 0.45f),
                    GoldBronze.copy(alpha = 0.52f),
                    GoldPrimary.copy(alpha = 0.30f),
                    GoldBronze.copy(alpha = 0.56f),
                    GoldDeep.copy(alpha = 0.42f)
                )
            )
        )

        // Lower sweeping liquid gold ribbon crest
        val bottomRibbonFill = Path().apply {
            moveTo(0f, h * 0.74f)
            cubicTo(w * 0.26f, h * 0.86f, w * 0.52f, h * 0.78f, w * 0.76f, h * 0.72f)
            cubicTo(w * 0.88f, h * 0.69f, w * 0.95f, h * 0.60f, w, h * 0.54f)
            lineTo(w, h * 0.66f)
            cubicTo(w * 0.90f, h * 0.74f, w * 0.78f, h * 0.84f, w * 0.56f, h * 0.88f)
            cubicTo(w * 0.32f, h * 0.92f, w * 0.14f, h * 0.90f, 0f, h * 0.84f)
            close()
        }
        drawPath(
            path = bottomRibbonFill,
            brush = Brush.horizontalGradient(
                colors = listOf(
                    GoldBronze.copy(alpha = 0.46f),
                    GoldPrimary.copy(alpha = 0.34f),
                    GoldHighlight.copy(alpha = 0.38f),
                    GoldBronze.copy(alpha = 0.52f)
                )
            )
        )
        drawPath(
            path = Path().apply {
                moveTo(0f, h * 0.74f)
                cubicTo(w * 0.26f, h * 0.86f, w * 0.52f, h * 0.78f, w * 0.76f, h * 0.72f)
                cubicTo(w * 0.88f, h * 0.69f, w * 0.95f, h * 0.60f, w, h * 0.54f)
            },
            brush = Brush.horizontalGradient(
                colors = listOf(
                    GoldBronze.copy(alpha = 0.55f),
                    GoldHighlight.copy(alpha = 0.85f),
                    GoldPrimary.copy(alpha = 0.65f),
                    GoldHighlight.copy(alpha = 0.80f)
                )
            ),
            style = Stroke(width = 1.8.dp.toPx(), cap = StrokeCap.Round)
        )

        // Subtle golden bokeh dust along the caramel waves
        val dustOffsets = listOf(
            Offset(0.04f, 0.28f), Offset(0.09f, 0.35f), Offset(0.06f, 0.58f), Offset(0.11f, 0.71f),
            Offset(0.32f, 0.22f), Offset(0.49f, 0.19f), Offset(0.66f, 0.21f), Offset(0.84f, 0.27f),
            Offset(0.92f, 0.33f), Offset(0.95f, 0.47f), Offset(0.89f, 0.62f), Offset(0.77f, 0.74f),
            Offset(0.41f, 0.76f), Offset(0.24f, 0.78f), Offset(0.60f, 0.75f), Offset(0.90f, 0.73f)
        )
        dustOffsets.forEachIndexed { idx, rel ->
            val center = Offset(w * rel.x, h * rel.y)
            if (idx % 4 == 0) {
                drawCircle(
                    color = GoldHighlight.copy(alpha = 0.15f),
                    radius = 5.5.dp.toPx(),
                    center = center
                )
            }
            drawCircle(
                color = GoldHighlight.copy(alpha = if (idx % 2 == 0) 0.52f else 0.30f),
                radius = if (idx % 3 == 0) 1.8.dp.toPx() else 1.1.dp.toPx(),
                center = center
            )
        }
    }
}

