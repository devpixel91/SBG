package com.vik.sbg.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import com.vik.sbg.ui.theme.*

@Composable
fun ParchmentBackground(
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(ParchmentBackground)
            .drawBehind {
                drawParchmentTexture()
                drawSubtlePattern()
            }
    )
}

private fun DrawScope.drawParchmentTexture() {
    val paint = Paint().apply {
        color = WarmBrown.copy(alpha = 0.1f)
        style = PaintingStyle.Fill
    }
    
    // Draw subtle texture lines
    for (i in 0..size.height.toInt() step 20) {
        drawLine(
            color = WarmBrown.copy(alpha = 0.1f),
            start = Offset(0f, i.toFloat()),
            end = Offset(size.width, i.toFloat()),
            strokeWidth = 1f
        )
    }
    
    // Draw vertical texture lines
    for (i in 0..size.width.toInt() step 30) {
        drawLine(
            color = WarmBrown.copy(alpha = 0.1f),
            start = Offset(i.toFloat(), 0f),
            end = Offset(i.toFloat(), size.height),
            strokeWidth = 1f
        )
    }
}

private fun DrawScope.drawSubtlePattern() {
    val paint = Paint().apply {
        color = GoldenYellow.copy(alpha = 0.05f)
        style = PaintingStyle.Fill
    }
    
    // Draw subtle decorative elements
    for (i in 0..size.width.toInt() step 100) {
        for (j in 0..size.height.toInt() step 100) {
            rotate(45f, Offset(i.toFloat(), j.toFloat())) {
                drawCircle(
                    color = GoldenYellow.copy(alpha = 0.05f),
                    radius = 20f,
                    center = Offset(i.toFloat(), j.toFloat())
                )
            }
        }
    }
}

@Composable
fun GradientBackground(
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        PrimaryOrange.copy(alpha = 0.1f),
                        SecondaryOrange.copy(alpha = 0.05f),
                        ParchmentBackground
                    )
                )
            )
    )
}

@Composable
fun AnimatedBackground(
    modifier: Modifier = Modifier
) {
    val density = LocalDensity.current
    
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(ParchmentBackground)
            .drawBehind {
                drawAnimatedPattern()
            }
    )
}

private fun DrawScope.drawAnimatedPattern() {
    val paint = Paint().apply {
        color = LightOrange.copy(alpha = 0.08f)
        style = PaintingStyle.Fill
    }
    
    // Draw flowing pattern
    for (i in 0..size.width.toInt() step 80) {
        for (j in 0..size.height.toInt() step 80) {
            drawCircle(
                color = LightOrange.copy(alpha = 0.08f),
                radius = 15f,
                center = Offset(i.toFloat(), j.toFloat())
            )
        }
    }
} 