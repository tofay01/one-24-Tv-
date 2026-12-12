package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.CinzelFontFamily
import com.example.ui.theme.OutfitFontFamily

internal val LoginGoldHighlight = Color(0xFFFFE59E)
internal val LoginGoldPrimary = Color(0xFFF5B951)
internal val LoginGoldBronze = Color(0xFFC87B24)
internal val LoginGoldDeep = Color(0xFF5C2F08)
internal val LoginBgDeep = Color(0xFF070301)
internal val LoginBgWarm = Color(0xFF211004)

@Composable
fun GoldenSilkBackdrop(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        if (w <= 0f || h <= 0f) return@Canvas

        // Upper-left sweeping gold wave ribbon
        val topRibbon = Path().apply {
            moveTo(0f, h * 0.24f)
            cubicTo(w * 0.14f, h * 0.08f, w * 0.28f, h * 0.14f, w * 0.44f, 0f)
            lineTo(w * 0.56f, 0f)
            cubicTo(w * 0.35f, h * 0.18f, w * 0.18f, h * 0.12f, 0f, h * 0.30f)
            close()
        }
        drawPath(
            path = topRibbon,
            brush = Brush.horizontalGradient(
                colors = listOf(
                    LoginGoldBronze.copy(alpha = 0.44f),
                    LoginGoldHighlight.copy(alpha = 0.26f),
                    LoginGoldDeep.copy(alpha = 0.18f)
                )
            )
        )
        drawPath(
            path = Path().apply {
                moveTo(0f, h * 0.24f)
                cubicTo(w * 0.14f, h * 0.08f, w * 0.28f, h * 0.14f, w * 0.44f, 0f)
            },
            brush = Brush.horizontalGradient(
                colors = listOf(
                    LoginGoldHighlight.copy(alpha = 0.92f),
                    LoginGoldPrimary.copy(alpha = 0.78f),
                    LoginGoldBronze.copy(alpha = 0.2f)
                )
            ),
            style = Stroke(width = 2.2.dp.toPx(), cap = StrokeCap.Round)
        )

        // Lower sweeping golden silk waves
        val bottomRibbon = Path().apply {
            moveTo(0f, h * 0.86f)
            cubicTo(w * 0.24f, h * 0.95f, w * 0.54f, h * 0.80f, w, h * 0.64f)
            lineTo(w, h * 0.74f)
            cubicTo(w * 0.62f, h * 0.88f, w * 0.28f, h * 1.00f, 0f, h * 0.92f)
            close()
        }
        drawPath(
            path = bottomRibbon,
            brush = Brush.horizontalGradient(
                colors = listOf(
                    LoginGoldDeep.copy(alpha = 0.35f),
                    LoginGoldBronze.copy(alpha = 0.42f),
                    LoginGoldPrimary.copy(alpha = 0.48f)
                )
            )
        )
        drawPath(
            path = Path().apply {
                moveTo(0f, h * 0.86f)
                cubicTo(w * 0.24f, h * 0.95f, w * 0.54f, h * 0.80f, w, h * 0.64f)
            },
            brush = Brush.horizontalGradient(
                colors = listOf(
                    LoginGoldPrimary.copy(alpha = 0.75f),
                    LoginGoldHighlight.copy(alpha = 0.94f),
                    LoginGoldPrimary.copy(alpha = 0.78f)
                )
            ),
            style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
        )

        // Subtle lower-right sweeping rim
        drawPath(
            path = Path().apply {
                moveTo(w * 0.28f, h)
                cubicTo(w * 0.58f, h * 0.86f, w * 0.80f, h * 0.94f, w, h * 0.80f)
            },
            brush = Brush.horizontalGradient(
                colors = listOf(
                    LoginGoldBronze.copy(alpha = 0.25f),
                    LoginGoldHighlight.copy(alpha = 0.82f),
                    LoginGoldBronze.copy(alpha = 0.45f)
                )
            ),
            style = Stroke(width = 1.6.dp.toPx(), cap = StrokeCap.Round)
        )

        // Golden dust particles in top-left & bottom-right corners
        val particles = listOf(
            Offset(0.03f, 0.08f), Offset(0.07f, 0.05f), Offset(0.11f, 0.09f), Offset(0.15f, 0.04f),
            Offset(0.06f, 0.14f), Offset(0.13f, 0.13f), Offset(0.20f, 0.06f), Offset(0.25f, 0.03f),
            Offset(0.84f, 0.89f), Offset(0.88f, 0.86f), Offset(0.92f, 0.82f), Offset(0.95f, 0.78f),
            Offset(0.86f, 0.95f), Offset(0.91f, 0.92f), Offset(0.96f, 0.88f), Offset(0.79f, 0.94f),
            Offset(0.94f, 0.96f), Offset(0.74f, 0.96f), Offset(0.04f, 0.92f), Offset(0.09f, 0.95f)
        )
        particles.forEachIndexed { idx, rel ->
            drawCircle(
                color = if (idx % 2 == 0) LoginGoldHighlight.copy(alpha = 0.56f) else LoginGoldPrimary.copy(alpha = 0.38f),
                radius = if (idx % 3 == 0) 2.2.dp.toPx() else 1.4.dp.toPx(),
                center = Offset(w * rel.x, h * rel.y)
            )
        }
    }
}

@Composable
fun GoldenOne24Medallion(
    size: Dp = 176.dp,
    modifier: Modifier = Modifier
) {
    val scale = size.value / 176f
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Box(
            modifier = modifier
                .size(size)
                .drawBehind {
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                LoginGoldPrimary.copy(alpha = 0.42f),
                                LoginGoldBronze.copy(alpha = 0.16f),
                                Color.Transparent
                            ),
                            radius = this.size.minDimension * 0.72f
                        )
                    )
                }
                .clip(CircleShape)
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            Color(0xFF442208),
                            Color(0xFF1D0D03),
                            Color(0xFF0A0401)
                        )
                    )
                )
                .border(
                    width = (3.2f * scale).coerceAtLeast(2f).dp,
                    brush = Brush.linearGradient(
                        colors = listOf(
                            LoginGoldHighlight,
                            LoginGoldPrimary,
                            LoginGoldBronze,
                            Color(0xFFFFF3C4),
                            LoginGoldBronze
                        )
                    ),
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            // Subtle glossy swoosh lines inside the medallion
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = this.size.width
                val h = this.size.height
                drawPath(
                    path = Path().apply {
                        moveTo(w * 0.08f, h * 0.34f)
                        cubicTo(w * 0.36f, h * 0.18f, w * 0.68f, h * 0.22f, w * 0.94f, h * 0.14f)
                    },
                    brush = Brush.horizontalGradient(
                        colors = listOf(Color.Transparent, LoginGoldHighlight.copy(alpha = 0.42f), Color.Transparent)
                    ),
                    style = Stroke(width = 1.6.dp.toPx())
                )
                drawPath(
                    path = Path().apply {
                        moveTo(w * 0.10f, h * 0.72f)
                        cubicTo(w * 0.42f, h * 0.56f, w * 0.72f, h * 0.62f, w * 0.92f, h * 0.46f)
                    },
                    brush = Brush.horizontalGradient(
                        colors = listOf(Color.Transparent, LoginGoldPrimary.copy(alpha = 0.35f), Color.Transparent)
                    ),
                    style = Stroke(width = 1.4.dp.toPx())
                )
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    // Stylised 'O' with play triangle inside
                    Box(
                        modifier = Modifier
                            .size((34f * scale).dp)
                            .border(
                                width = (6.5f * scale).coerceAtLeast(3.5f).dp,
                                brush = Brush.verticalGradient(
                                    listOf(Color(0xFFFFF8E6), LoginGoldHighlight, LoginGoldPrimary)
                                ),
                                shape = CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Canvas(modifier = Modifier.size((11f * scale).dp)) {
                            val path = Path().apply {
                                moveTo(this@Canvas.size.width * 0.22f, this@Canvas.size.height * 0.12f)
                                lineTo(this@Canvas.size.width * 0.90f, this@Canvas.size.height * 0.50f)
                                lineTo(this@Canvas.size.width * 0.22f, this@Canvas.size.height * 0.88f)
                                close()
                            }
                            drawPath(
                                path = path,
                                color = LoginGoldHighlight
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width((2f * scale).dp))
                    Text(
                        text = "NE",
                        style = TextStyle(
                            fontFamily = OutfitFontFamily,
                            fontWeight = FontWeight.Black,
                            fontSize = (40f * scale).sp,
                            letterSpacing = (-1.2f * scale).sp,
                            brush = Brush.verticalGradient(
                                listOf(Color(0xFFFFFAF0), LoginGoldHighlight, LoginGoldPrimary)
                            )
                        )
                    )
                }
                Text(
                    text = "24",
                    style = TextStyle(
                        fontFamily = OutfitFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontStyle = FontStyle.Italic,
                        fontSize = (40f * scale).sp,
                        lineHeight = (40f * scale).sp,
                        brush = Brush.verticalGradient(
                            listOf(LoginGoldHighlight, LoginGoldPrimary, LoginGoldBronze)
                        )
                    )
                )
            }
        }
    }
}

@Composable
fun GoldenBrandColumn(
    compact: Boolean,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        GoldenOne24Medallion(size = if (compact) 74.dp else 178.dp)

        Spacer(modifier = Modifier.height(if (compact) 6.dp else 18.dp))

        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(if (compact) 28.dp else 44.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .border(
                            width = 1.4.dp,
                            brush = Brush.linearGradient(listOf(LoginGoldHighlight, LoginGoldBronze)),
                            shape = RoundedCornerShape(8.dp)
                        )
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_one24_icon),
                        contentDescription = stringResource(R.string.app_name),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Luxury3DGoldText(
                    text = "ONE 24 TV ROYAL",
                    fontSize = if (compact) 16.sp else 23.sp,
                    letterSpacing = if (compact) 0.6.sp else 1.2.sp,
                    depthDp = if (compact) 1.6.dp else 2.2.dp,
                    testTag = "login_brand_title"
                )
            }
        }

        Spacer(modifier = Modifier.height(if (compact) 4.dp else 10.dp))

        Text(
            text = stringResource(R.string.brand_subtitle),
            fontSize = if (compact) 11.sp else 14.sp,
            fontWeight = FontWeight.Medium,
            color = Color(0xFFE7DBC8),
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 12.dp)
        )

        Spacer(modifier = Modifier.height(if (compact) 5.dp else 8.dp))

        Box(
            modifier = Modifier
                .width(if (compact) 120.dp else 190.dp)
                .height(1.5.dp)
                .background(
                    Brush.horizontalGradient(
                        listOf(Color.Transparent, LoginGoldHighlight, Color.Transparent)
                    )
                )
        )
    }
}

@Composable
fun Luxury3DGoldText(
    text: String,
    fontSize: TextUnit,
    modifier: Modifier = Modifier,
    letterSpacing: TextUnit = 1.6.sp,
    fontFamily: FontFamily = CinzelFontFamily,
    fontWeight: FontWeight = FontWeight.Black,
    depthDp: Dp = 2.4.dp,
    testTag: String? = null
) {
    val baseStyle = TextStyle(
        fontFamily = fontFamily,
        fontWeight = fontWeight,
        fontSize = fontSize,
        letterSpacing = letterSpacing
    )
    Box(modifier = modifier) {
        // 1. Deepest dark bronze extrusion & ambient drop shadow
        Text(
            text = text,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            style = baseStyle.copy(
                color = Color(0xFF2D1202),
                shadow = Shadow(
                    color = Color(0xE6050200),
                    offset = Offset(2f, 5f),
                    blurRadius = 10f
                )
            ),
            modifier = Modifier
                .offset(x = depthDp, y = depthDp * 1.15f)
                .clearAndSetSemantics {}
        )
        // 2. Mid bronze 3D bevel extrusion
        Text(
            text = text,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            style = baseStyle.copy(color = Color(0xFF6B3407)),
            modifier = Modifier
                .offset(x = depthDp * 0.65f, y = depthDp * 0.75f)
                .clearAndSetSemantics {}
        )
        // 3. Upper antique gold bevel edge
        Text(
            text = text,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            style = baseStyle.copy(color = Color(0xFFB56A14)),
            modifier = Modifier
                .offset(x = depthDp * 0.30f, y = depthDp * 0.35f)
                .clearAndSetSemantics {}
        )
        // 4. Top-left champagne specular rim highlight
        Text(
            text = text,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            style = baseStyle.copy(color = Color(0xFFFFFCE6).copy(alpha = 0.70f)),
            modifier = Modifier
                .offset(x = (-0.5).dp, y = (-0.6).dp)
                .clearAndSetSemantics {}
        )
        // 5. Front metallic 3D gold face with horizon reflection sheen
        Text(
            text = text,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            style = baseStyle.copy(
                brush = Brush.verticalGradient(
                    0.00f to Color(0xFFFFFEF2),
                    0.26f to Color(0xFFFFE485),
                    0.48f to Color(0xFFF6B737),
                    0.53f to Color(0xFFC47311),
                    0.78f to Color(0xFFFFD96E),
                    1.00f to Color(0xFFA0530A)
                )
            ),
            modifier = if (testTag != null) Modifier.testTag(testTag) else Modifier
        )
    }
}
