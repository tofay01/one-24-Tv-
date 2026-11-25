package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.LiveTv
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.SportsSoccer
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Tv
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.domain.model.CategoryItem
import com.example.domain.model.MediaContentType
import com.example.ui.theme.OutfitFontFamily
import com.example.ui.viewmodel.LIVE_PKG_ALL
import com.example.ui.viewmodel.LIVE_PKG_FAVORITE
import java.util.Locale

private val BouquetsCharcoal = Color(0xFF101116)
private val BouquetsCrimsonShard = Color(0xFFC41827)
private val BouquetsCrimsonDeep = Color(0xFF6A0B16)
private val BouquetsSteelBlue = Color(0xFF3F5677)
private val BouquetsSteelDeep = Color(0xFF1F2B3E)
private val BouquetsCyanLine = Color(0xFF8EF0FF)
private val BouquetsRowHighlightLeft = Color(0xFFCF1C24)
private val BouquetsRowHighlightMid = Color(0xFF7B1117)
private val BouquetsThumbActive = Color(0xFFFF3647)
private val BouquetsTrackActive = Color(0xFF9E212B)
private val BouquetsTrackOff = Color(0xFF3B404C)
private val BouquetsThumbOff = Color(0xFF7F8694)

private data class BouquetDisplayRow(
    val id: String,
    val label: String,
    val icon: ImageVector,
    val badgeTint: Color
)

@Composable
fun BouquetsScreen(
    categories: List<CategoryItem>,
    hiddenCategoryIds: Set<String>,
    onBack: () -> Unit,
    onToggleBouquet: (categoryId: String, enabled: Boolean) -> Unit
) {
    val favLabel = stringResource(R.string.category_favorites)
    val allLabel = stringResource(R.string.category_all)

    val rows = remember(categories, favLabel, allLabel) {
        buildList(categories.size + 2) {
            add(
                BouquetDisplayRow(
                    id = LIVE_PKG_FAVORITE,
                    label = favLabel.uppercase(Locale.getDefault()),
                    icon = Icons.Filled.Favorite,
                    badgeTint = Color(0xFFFF4057)
                )
            )
            add(
                BouquetDisplayRow(
                    id = LIVE_PKG_ALL,
                    label = allLabel.uppercase(Locale.getDefault()),
                    icon = Icons.Filled.LiveTv,
                    badgeTint = BouquetsCyanLine
                )
            )
            categories.forEach { cat ->
                add(
                    BouquetDisplayRow(
                        id = cat.categoryId,
                        label = cat.categoryName.uppercase(Locale.getDefault()),
                        icon = iconForBouquetName(cat.categoryName),
                        badgeTint = badgeTintForBouquet(cat.categoryName)
                    )
                )
            }
        }
    }

    val firstRowFocusRequester = remember { FocusRequester() }

    LaunchedEffect(rows.isNotEmpty()) {
        if (rows.isNotEmpty()) {
            androidx.compose.runtime.withFrameNanos { }
            runCatching { firstRowFocusRequester.requestFocus() }
        }
    }

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(BouquetsCharcoal)
                .testTag("bouquets_screen")
        ) {
            BouquetsGeometricShardBackground(modifier = Modifier.fillMaxSize())

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.safeDrawing)
                    .padding(horizontal = 24.dp, vertical = 14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = stringResource(R.string.bouquets_header),
                        fontFamily = OutfitFontFamily,
                        fontWeight = FontWeight.Black,
                        fontSize = 24.sp,
                        letterSpacing = 1.6.sp,
                        color = Color.White,
                        modifier = Modifier.testTag("bouquets_header_title")
                    )

                    val backInteraction = remember { MutableInteractionSource() }
                    val backFocused by backInteraction.collectIsFocusedAsState()
                    IconButton(
                        onClick = onBack,
                        interactionSource = backInteraction,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(CircleShape)
                            .background(
                                if (backFocused) BouquetsRowHighlightLeft
                                else Color.White.copy(alpha = 0.08f)
                            )
                            .border(
                                width = if (backFocused) 2.dp else 1.dp,
                                color = if (backFocused) BouquetsCyanLine else Color.White.copy(alpha = 0.22f),
                                shape = CircleShape
                            )
                            .testTag("bouquets_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.back),
                            tint = Color.White
                        )
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(2.5.dp)
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(
                                    BouquetsCyanLine,
                                    BouquetsCyanLine.copy(alpha = 0.85f),
                                    BouquetsCyanLine.copy(alpha = 0.35f)
                                )
                            )
                        )
                )

                Spacer(modifier = Modifier.height(10.dp))

                if (categories.isEmpty() && rows.size <= 2) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = stringResource(R.string.bouquets_empty),
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White.copy(alpha = 0.78f)
                        )
                    }
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(vertical = 4.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        itemsIndexed(
                            items = rows,
                            key = { _, item -> item.id }
                        ) { index, row ->
                            val isEnabled = row.id !in hiddenCategoryIds
                            BouquetToggleRow(
                                row = row,
                                enabled = isEnabled,
                                focusRequester = if (index == 0) firstRowFocusRequester else null,
                                onToggle = { onToggleBouquet(row.id, !isEnabled) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BouquetToggleRow(
    row: BouquetDisplayRow,
    enabled: Boolean,
    focusRequester: FocusRequester?,
    onToggle: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()

    val rowShape = RoundedCornerShape(4.dp)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .height(52.dp)
            .then(if (focusRequester != null) Modifier.focusRequester(focusRequester) else Modifier)
            .clip(rowShape)
            .then(
                if (isFocused) {
                    Modifier
                        .background(
                            Brush.horizontalGradient(
                                0.0f to BouquetsRowHighlightLeft.copy(alpha = 0.96f),
                                0.38f to BouquetsRowHighlightMid.copy(alpha = 0.76f),
                                0.78f to Color.Transparent
                            )
                        )
                        .border(
                            width = 1.dp,
                            brush = Brush.horizontalGradient(
                                colors = listOf(
                                    Color(0xFFFF7277),
                                    Color.Transparent
                                )
                            ),
                            shape = rowShape
                        )
                } else {
                    Modifier.background(Color.Transparent)
                }
            )
            .clickable(
                interactionSource = interactionSource,
                indication = LocalIndication.current,
                onClick = onToggle
            )
            .padding(horizontal = 14.dp)
            .testTag("bouquet_row_${row.id}"),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(CircleShape)
                .background(Color(0xFF0A0B0F).copy(alpha = 0.85f))
                .border(1.4.dp, Color.White.copy(alpha = if (isFocused) 0.95f else 0.78f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = row.icon,
                contentDescription = null,
                tint = if (enabled) row.badgeTint else Color.White.copy(alpha = 0.45f),
                modifier = Modifier.size(18.dp)
            )
        }

        Spacer(modifier = Modifier.width(14.dp))

        Text(
            text = row.label,
            fontFamily = OutfitFontFamily,
            fontWeight = if (isFocused) FontWeight.ExtraBold else FontWeight.Bold,
            fontSize = 15.5.sp,
            letterSpacing = 0.6.sp,
            color = if (enabled) Color.White else Color.White.copy(alpha = 0.52f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )

        Spacer(modifier = Modifier.width(12.dp))

        BouquetPillSwitch(
            checked = enabled,
            modifier = Modifier.testTag("bouquet_switch_${row.id}")
        )
    }
}

@Composable
private fun BouquetPillSwitch(
    checked: Boolean,
    modifier: Modifier = Modifier
) {
    val trackColor by animateColorAsState(
        targetValue = if (checked) BouquetsTrackActive else BouquetsTrackOff,
        label = "bouquet_track_color"
    )
    val thumbColor by animateColorAsState(
        targetValue = if (checked) BouquetsThumbActive else BouquetsThumbOff,
        label = "bouquet_thumb_color"
    )
    val thumbOffset by animateDpAsState(
        targetValue = if (checked) 18.dp else 2.dp,
        label = "bouquet_thumb_offset"
    )

    Box(
        modifier = modifier
            .width(42.dp)
            .height(22.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(14.dp)
                .clip(CircleShape)
                .background(trackColor)
        )
        Box(
            modifier = Modifier
                .offset(x = thumbOffset)
                .size(20.dp)
                .clip(CircleShape)
                .background(thumbColor)
                .border(0.75.dp, Color.White.copy(alpha = if (checked) 0.4f else 0.18f), CircleShape)
        )
    }
}

@Composable
private fun BouquetsGeometricShardBackground(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        if (w <= 0f || h <= 0f) return@Canvas

        // Ambient left crimson and bottom steel vignette
        drawRect(
            brush = Brush.linearGradient(
                colors = listOf(
                    Color(0xFF1F090E),
                    BouquetsCharcoal,
                    Color(0xFF101622)
                )
            )
        )

        // Large diagonal steel-blue shard bottom-right
        val blueShardRight = Path().apply {
            moveTo(w * 0.44f, h)
            lineTo(w, h * 0.38f)
            lineTo(w, h * 0.86f)
            lineTo(w * 0.72f, h)
            close()
        }
        drawPath(
            path = blueShardRight,
            brush = Brush.linearGradient(
                colors = listOf(BouquetsSteelBlue.copy(alpha = 0.56f), BouquetsSteelDeep.copy(alpha = 0.34f))
            )
        )

        // Secondary diagonal steel shard center-bottom
        val blueShardMid = Path().apply {
            moveTo(w * 0.08f, h * 0.72f)
            lineTo(w * 0.52f, h * 0.24f)
            lineTo(w * 0.34f, h * 0.88f)
            close()
        }
        drawPath(
            path = blueShardMid,
            brush = Brush.linearGradient(
                colors = listOf(BouquetsSteelBlue.copy(alpha = 0.32f), Color.Transparent)
            )
        )

        // Sweeping crimson geometric shard cutting diagonally across right-center
        val crimsonShardMain = Path().apply {
            moveTo(w * 0.20f, h)
            lineTo(w * 0.72f, h * 0.34f)
            lineTo(w * 0.58f, h * 0.86f)
            lineTo(w * 0.36f, h)
            close()
        }
        drawPath(
            path = crimsonShardMain,
            brush = Brush.linearGradient(
                colors = listOf(BouquetsCrimsonShard.copy(alpha = 0.58f), BouquetsCrimsonDeep.copy(alpha = 0.24f))
            )
        )

        // Left crimson glow triangle behind top rows
        val crimsonShardLeft = Path().apply {
            moveTo(0f, h * 0.22f)
            lineTo(w * 0.76f, h * 0.04f)
            lineTo(w * 0.28f, h * 0.56f)
            lineTo(0f, h * 0.64f)
            close()
        }
        drawPath(
            path = crimsonShardLeft,
            brush = Brush.linearGradient(
                colors = listOf(BouquetsCrimsonShard.copy(alpha = 0.35f), Color.Transparent)
            )
        )

        // Subtle crisp red accent facet edge
        val crimsonEdge = Path().apply {
            moveTo(w * 0.02f, h * 0.92f)
            lineTo(w * 0.84f, h * 0.14f)
            lineTo(w * 0.79f, h * 0.21f)
            lineTo(w * 0.08f, h * 0.96f)
            close()
        }
        drawPath(
            path = crimsonEdge,
            brush = Brush.horizontalGradient(
                colors = listOf(Color(0xFFFF3A49).copy(alpha = 0.34f), Color.Transparent)
            )
        )
    }
}

private fun iconForBouquetName(name: String): ImageVector {
    val upper = name.uppercase(Locale.US)
    return when {
        "SPORT" in upper || "LIGUE" in upper || "FOOT" in upper || "BEIN" in upper -> Icons.Filled.SportsSoccer
        "VIP" in upper || "4K" in upper || "UHD" in upper || "CINEMA" in upper -> Icons.Filled.Star
        "ARAB" in upper || "FRANCE" in upper || "UK" in upper || "USA" in upper || "TURK" in upper -> Icons.Filled.Public
        else -> Icons.Filled.Tv
    }
}

private fun badgeTintForBouquet(name: String): Color {
    val upper = name.uppercase(Locale.US)
    return when {
        "SPORT" in upper || "LIGUE" in upper || "BEIN" in upper -> Color(0xFFB4F047)
        "VIP" in upper || "4K" in upper -> Color(0xFFFFD54F)
        else -> Color.White
    }
}
