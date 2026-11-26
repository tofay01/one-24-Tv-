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
import com.example.R
import com.example.data.local.UserSettings
import com.example.domain.model.MediaContentType
import com.example.ui.theme.CrimsonPrimary
import com.example.ui.theme.OutfitFontFamily
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val EspressoCenterGlow = Color(0xFF47270A)
private val EspressoDark = Color(0xFF190C03)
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
                        radius = 1600f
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
                val tileHeight: Dp
                val tileWidth: Dp
                if (isWide) {
                    val maxRowWidthForTiles = (maxWidth - arrowSize * 2 - tileSpacing * 4 - 44.dp).coerceAtLeast(280.dp)
                    val maxWidthPerTile = maxRowWidthForTiles / 3f
                    val desiredHeight = (containerHeight * 0.64f).coerceIn(200.dp, 380.dp)
                    val candidateWidth = desiredHeight * 0.64f
                    tileWidth = minOf(candidateWidth, maxWidthPerTile).coerceAtLeast(96.dp)
                    tileHeight = (tileWidth / 0.64f).coerceAtMost(containerHeight * 0.66f)
                } else {
                    tileWidth = ((maxWidth - 96.dp) / 3f).coerceIn(78.dp, 118.dp)
                    tileHeight = tileWidth * 1.54f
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
                    // 1. Luxury Top Bar: centered uppercase ONE 24 TV + 3 golden/amber circles right
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = if (isWide) 24.dp else 14.dp, vertical = 4.dp)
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
                                fontSize = if (isWide) 32.sp else 23.sp,
                                letterSpacing = 1.2.sp,
                                maxLines = 1,
                                modifier = Modifier
                                    .align(Alignment.Center)
                                    .testTag("dashboard_brand_title")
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
                                .padding(horizontal = if (isWide) 18.dp else 6.dp, vertical = 4.dp),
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

                            Spacer(modifier = Modifier.width(if (isWide) 18.dp else 6.dp))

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

                            Spacer(modifier = Modifier.width(if (isWide) 18.dp else 6.dp))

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

                    // 3. Luxury Bottom Bar (subtle Favorites & Logout left, Gold-lined Expire center, bright Gold Settings cog right)
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = if (isWide) 22.dp else 12.dp, vertical = 4.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(0.dp),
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
                                        tint = if (favFocused) Color.White else GoldPrimary.copy(alpha = 0.78f),
                                        modifier = Modifier.size(19.dp)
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
                                        tint = if (logoutFocused) Color.White else Color.White.copy(alpha = 0.65f),
                                        modifier = Modifier.size(19.dp)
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
                                    .widthIn(max = if (isWide) 460.dp else 250.dp)
                                    .padding(horizontal = if (isWide) 64.dp else 44.dp)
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
                                    fontSize = if (isWide) 14.sp else 12.sp,
                                    color = Color.White.copy(alpha = 0.96f),
                                    fontWeight = FontWeight.Medium,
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

                            val settingsInteraction = remember { MutableInteractionSource() }
                            val settingsFocused by settingsInteraction.collectIsFocusedAsState()
                            Box(
                                modifier = Modifier
                                    .align(Alignment.CenterEnd)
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
    val activeGlow = isFocused || isSelected
    val scale by animateFloatAsState(
        targetValue = if (isFocused) 1.045f else if (isSelected) 1.015f else 1f,
        label = "portrait_tile_scale"
    )
    val cardShape = RoundedCornerShape(20.dp)
    val outerGoldBrush = remember(activeGlow) {
        Brush.linearGradient(
            colors = if (activeGlow) {
                listOf(
                    Color(0xFFA87018),
                    Color(0xFFFFFCE0),
                    Color(0xFFF6C24E),
                    Color(0xFF9C6514),
                    Color(0xFFFFEA9E),
                    Color(0xFFCC8822)
                )
            } else {
                listOf(
                    Color(0xFF8C5D14),
                    Color(0xFFFFEEAC),
                    Color(0xFFE0A940),
                    Color(0xFF7B4E10),
                    Color(0xFFF5D178),
                    Color(0xFFB5781E)
                )
            }
        )
    }

    Box(
        modifier = Modifier
            .width(tileWidth)
            .height(tileHeight)
            .scale(scale)
            .shadow(
                elevation = if (isFocused) 30.dp else if (isSelected) 22.dp else 14.dp,
                shape = cardShape,
                ambientColor = GoldPrimary,
                spotColor = GoldHighlight
            )
            .clip(cardShape)
            .background(EspressoDark)
            .focusRequester(focusRequester)
            .onFocusChanged { if (it.isFocused) onFocused() }
            .clickable(
                interactionSource = interactionSource,
                indication = LocalIndication.current,
                onClick = onClick
            )
            .testTag(testTag)
    ) {
        // Artwork fills the entire portrait card cleanly
        Image(
            painter = painterResource(id = drawableRes),
            contentDescription = title,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        // Smooth glossy smoky-bronze gradient footer blending seamlessly over the bottom ~22%
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(tileHeight * 0.24f)
                .background(
                    Brush.verticalGradient(
                        0.0f to Color.Transparent,
                        0.28f to Color(0xFF281607).copy(alpha = 0.72f),
                        0.62f to Color(0xFF241305).copy(alpha = 0.94f),
                        1.0f to Color(0xFF170B02).copy(alpha = 0.98f)
                    )
                ),
            contentAlignment = Alignment.BottomCenter
        ) {
            Text(
                text = title,
                fontSize = if (isCompact) 11.sp else 16.sp,
                lineHeight = if (isCompact) 13.sp else 19.sp,
                color = Color(0xFFFFF7E6),
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = if (isCompact) 8.dp else 12.dp)
            )
        }

        // Thick shiny metallic golden frame around the vertical card + crisp specular inner bevel
        Box(
            modifier = Modifier
                .fillMaxSize()
                .border(
                    width = if (isFocused) 5.dp else 4.dp,
                    brush = outerGoldBrush,
                    shape = cardShape
                )
                .padding(if (isFocused) 5.dp else 4.dp)
                .border(
                    width = 1.dp,
                    color = Color(0xFFFFFAE0).copy(alpha = if (activeGlow) 0.85f else 0.55f),
                    shape = RoundedCornerShape(15.dp)
                )
        )
    }
}

@Composable
private fun LuxuryMosaicGoldBackground(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        if (w <= 0f || h <= 0f) return@Canvas

        // Large 3D carved geometric Islamic 8-pointed star & diamond tessellation matching the reference artwork
        val cellSize = 112.dp.toPx()
        val half = cellSize * 0.5f
        val cols = (w / cellSize).toInt() + 2
        val rows = (h / cellSize).toInt() + 2

        for (r in -1..rows) {
            for (c in -1..cols) {
                val cx = c * cellSize + (if (r % 2 != 0) half else 0f)
                val cy = r * cellSize
                val isChampagneFacet = ((r + c) and 1) == 0

                val diamond = Path().apply {
                    moveTo(cx, cy - half * 0.94f)
                    lineTo(cx + half * 0.94f, cy)
                    lineTo(cx, cy + half * 0.94f)
                    lineTo(cx - half * 0.94f, cy)
                    close()
                }
                drawPath(
                    path = diamond,
                    brush = Brush.linearGradient(
                        colors = if (isChampagneFacet) {
                            listOf(
                                Color(0xFFB59A73).copy(alpha = 0.42f),
                                Color(0xFF7D623C).copy(alpha = 0.36f),
                                Color(0xFF3E2711).copy(alpha = 0.55f)
                            )
                        } else {
                            listOf(
                                Color(0xFF281608).copy(alpha = 0.78f),
                                Color(0xFF120802).copy(alpha = 0.88f)
                            )
                        },
                        start = Offset(cx - half, cy - half),
                        end = Offset(cx + half, cy + half)
                    )
                )

                // Brass/gold 8-pointed star bevel frame
                val starOuter = half * 0.62f
                val starSquareA = Path().apply {
                    moveTo(cx - starOuter * 0.71f, cy - starOuter * 0.71f)
                    lineTo(cx + starOuter * 0.71f, cy - starOuter * 0.71f)
                    lineTo(cx + starOuter * 0.71f, cy + starOuter * 0.71f)
                    lineTo(cx - starOuter * 0.71f, cy + starOuter * 0.71f)
                    close()
                }
                val starDiamondB = Path().apply {
                    moveTo(cx, cy - starOuter)
                    lineTo(cx + starOuter, cy)
                    lineTo(cx, cy + starOuter)
                    lineTo(cx - starOuter, cy)
                    close()
                }
                val starFrameBrush = Brush.linearGradient(
                    colors = listOf(
                        Color(0xFFA98436).copy(alpha = if (isChampagneFacet) 0.44f else 0.34f),
                        Color(0xFF634414).copy(alpha = 0.30f)
                    ),
                    start = Offset(cx - starOuter, cy - starOuter),
                    end = Offset(cx + starOuter, cy + starOuter)
                )
                drawPath(path = starSquareA, brush = starFrameBrush)
                drawPath(path = starDiamondB, brush = starFrameBrush)

                // Dark espresso recessed 8-pointed star core
                val innerR = half * 0.40f
                val innerSquare = Path().apply {
                    moveTo(cx - innerR * 0.71f, cy - innerR * 0.71f)
                    lineTo(cx + innerR * 0.71f, cy - innerR * 0.71f)
                    lineTo(cx + innerR * 0.71f, cy + innerR * 0.71f)
                    lineTo(cx - innerR * 0.71f, cy + innerR * 0.71f)
                    close()
                }
                val innerDiamond = Path().apply {
                    moveTo(cx, cy - innerR)
                    lineTo(cx + innerR, cy)
                    lineTo(cx, cy + innerR)
                    lineTo(cx - innerR, cy)
                    close()
                }
                drawPath(path = innerSquare, color = Color(0xFF130902).copy(alpha = 0.85f))
                drawPath(path = innerDiamond, color = Color(0xFF130902).copy(alpha = 0.85f))

                drawPath(
                    path = diamond,
                    color = GoldBronze.copy(alpha = if (isChampagneFacet) 0.28f else 0.14f),
                    style = Stroke(width = 0.9.dp.toPx())
                )
            }
        }

        // Warm central radial spotlight behind the logo and 3 cards
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color(0xFF6D3C12).copy(alpha = 0.48f),
                    Color(0xFF2B1505).copy(alpha = 0.35f),
                    Color.Transparent
                ),
                center = Offset(w * 0.5f, h * 0.12f),
                radius = w * 0.38f
            ),
            radius = w * 0.38f,
            center = Offset(w * 0.5f, h * 0.12f)
        )

        // Sweeping 3D liquid caramel-chocolate splash band behind the middle cards
        val midLiquidFill = Path().apply {
            moveTo(0f, h * 0.40f)
            cubicTo(w * 0.16f, h * 0.52f, w * 0.36f, h * 0.46f, w * 0.56f, h * 0.50f)
            cubicTo(w * 0.78f, h * 0.54f, w * 0.90f, h * 0.36f, w, h * 0.28f)
            lineTo(w, h * 0.64f)
            cubicTo(w * 0.86f, h * 0.66f, w * 0.68f, h * 0.72f, w * 0.48f, h * 0.70f)
            cubicTo(w * 0.24f, h * 0.68f, w * 0.10f, h * 0.64f, 0f, h * 0.70f)
            close()
        }
        drawPath(
            path = midLiquidFill,
            brush = Brush.horizontalGradient(
                colors = listOf(
                    Color(0xFF8C531D).copy(alpha = 0.58f),
                    Color(0xFF4F290A).copy(alpha = 0.65f),
                    Color(0xFF9C5E22).copy(alpha = 0.42f),
                    Color(0xFF6B3910).copy(alpha = 0.68f),
                    Color(0xFFA96A27).copy(alpha = 0.58f)
                )
            )
        )

        // Lower sweeping translucent liquid gold ribbon
        val bottomRibbonFill = Path().apply {
            moveTo(0f, h * 0.74f)
            cubicTo(w * 0.26f, h * 0.84f, w * 0.52f, h * 0.76f, w * 0.78f, h * 0.70f)
            cubicTo(w * 0.90f, h * 0.67f, w * 0.96f, h * 0.58f, w, h * 0.52f)
            lineTo(w, h * 0.66f)
            cubicTo(w * 0.88f, h * 0.75f, w * 0.72f, h * 0.84f, w * 0.48f, h * 0.87f)
            cubicTo(w * 0.24f, h * 0.90f, w * 0.10f, h * 0.86f, 0f, h * 0.82f)
            close()
        }
        drawPath(
            path = bottomRibbonFill,
            brush = Brush.horizontalGradient(
                colors = listOf(
                    GoldBronze.copy(alpha = 0.48f),
                    GoldPrimary.copy(alpha = 0.36f),
                    GoldHighlight.copy(alpha = 0.42f),
                    GoldBronze.copy(alpha = 0.54f)
                )
            )
        )
        drawPath(
            path = Path().apply {
                moveTo(0f, h * 0.74f)
                cubicTo(w * 0.26f, h * 0.84f, w * 0.52f, h * 0.76f, w * 0.78f, h * 0.70f)
                cubicTo(w * 0.90f, h * 0.67f, w * 0.96f, h * 0.58f, w, h * 0.52f)
            },
            brush = Brush.horizontalGradient(
                colors = listOf(
                    GoldBronze.copy(alpha = 0.60f),
                    GoldHighlight.copy(alpha = 0.90f),
                    GoldPrimary.copy(alpha = 0.72f),
                    GoldHighlight.copy(alpha = 0.85f)
                )
            ),
            style = Stroke(width = 1.8.dp.toPx(), cap = StrokeCap.Round)
        )

        // Edge vignette for depth & crisp foreground legibility
        drawRect(
            brush = Brush.verticalGradient(
                0.0f to Color(0xFF120802).copy(alpha = 0.42f),
                0.22f to Color.Transparent,
                0.76f to Color.Transparent,
                1.0f to Color(0xFF0E0602).copy(alpha = 0.62f)
            )
        )

        // Subtle golden bokeh sparkles around the waves and cards
        val dustOffsets = listOf(
            Offset(0.05f, 0.28f), Offset(0.10f, 0.37f), Offset(0.07f, 0.58f), Offset(0.12f, 0.73f),
            Offset(0.28f, 0.18f), Offset(0.49f, 0.17f), Offset(0.66f, 0.18f), Offset(0.84f, 0.26f),
            Offset(0.92f, 0.33f), Offset(0.95f, 0.47f), Offset(0.89f, 0.64f), Offset(0.77f, 0.76f),
            Offset(0.41f, 0.78f), Offset(0.24f, 0.80f), Offset(0.60f, 0.76f), Offset(0.90f, 0.72f)
        )
        dustOffsets.forEachIndexed { idx, rel ->
            val center = Offset(w * rel.x, h * rel.y)
            if (idx % 4 == 0) {
                drawCircle(
                    color = GoldHighlight.copy(alpha = 0.18f),
                    radius = 6.dp.toPx(),
                    center = center
                )
            }
            drawCircle(
                color = GoldHighlight.copy(alpha = if (idx % 2 == 0) 0.58f else 0.34f),
                radius = if (idx % 3 == 0) 1.9.dp.toPx() else 1.2.dp.toPx(),
                center = center
            )
        }
    }
}
