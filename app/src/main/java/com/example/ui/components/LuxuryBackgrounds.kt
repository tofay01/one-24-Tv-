package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path

private val ShardObsidian = Color(0xFF090502)
private val ShardGold = Color(0xFFB57826)
private val ShardBronzeDeep = Color(0xFF472708)
private val ShardEspresso = Color(0xFF2B1707)
private val ShardEspressoShadow = Color(0xFF160B03)
private val ShardGoldLine = Color(0xFFFFE59E)

@Composable
fun LuxuryGeometricShardBackground(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        if (w <= 0f || h <= 0f) return@Canvas

        // Deep espresso-obsidian base matching Bouquets, Settings, and Account screens
        drawRect(
            brush = Brush.linearGradient(
                colors = listOf(
                    Color(0xFF231205),
                    ShardObsidian,
                    Color(0xFF1A0D04)
                )
            )
        )

        val espressoShardRight = Path().apply {
            moveTo(w * 0.44f, h)
            lineTo(w, h * 0.38f)
            lineTo(w, h * 0.86f)
            lineTo(w * 0.72f, h)
            close()
        }
        drawPath(
            path = espressoShardRight,
            brush = Brush.linearGradient(
                colors = listOf(
                    ShardEspresso.copy(alpha = 0.72f),
                    ShardEspressoShadow.copy(alpha = 0.45f)
                )
            )
        )

        val bronzeShardMid = Path().apply {
            moveTo(w * 0.08f, h * 0.72f)
            lineTo(w * 0.52f, h * 0.24f)
            lineTo(w * 0.34f, h * 0.88f)
            close()
        }
        drawPath(
            path = bronzeShardMid,
            brush = Brush.linearGradient(
                colors = listOf(ShardBronzeDeep.copy(alpha = 0.42f), Color.Transparent)
            )
        )

        val goldShardMain = Path().apply {
            moveTo(w * 0.20f, h)
            lineTo(w * 0.72f, h * 0.34f)
            lineTo(w * 0.58f, h * 0.86f)
            lineTo(w * 0.36f, h)
            close()
        }
        drawPath(
            path = goldShardMain,
            brush = Brush.linearGradient(
                colors = listOf(
                    ShardGold.copy(alpha = 0.36f),
                    ShardBronzeDeep.copy(alpha = 0.18f)
                )
            )
        )

        val goldShardLeft = Path().apply {
            moveTo(0f, h * 0.22f)
            lineTo(w * 0.76f, h * 0.04f)
            lineTo(w * 0.28f, h * 0.56f)
            lineTo(0f, h * 0.64f)
            close()
        }
        drawPath(
            path = goldShardLeft,
            brush = Brush.linearGradient(
                colors = listOf(ShardGold.copy(alpha = 0.26f), Color.Transparent)
            )
        )

        val goldEdge = Path().apply {
            moveTo(w * 0.02f, h * 0.92f)
            lineTo(w * 0.84f, h * 0.14f)
            lineTo(w * 0.79f, h * 0.21f)
            lineTo(w * 0.08f, h * 0.96f)
            close()
        }
        drawPath(
            path = goldEdge,
            brush = Brush.horizontalGradient(
                colors = listOf(ShardGoldLine.copy(alpha = 0.26f), Color.Transparent)
            )
        )
    }
}
