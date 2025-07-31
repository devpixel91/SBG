package com.vik.sbg.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.vik.sbg.ui.theme.*

@Composable
fun SacredBackground(
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.background(
            Brush.verticalGradient(
                colors = listOf(
                    Color(0xFF1A1A2E), // Dark blue
                    Color(0xFF16213E), // Navy blue
                    Color(0xFF0F3460), // Deep blue
                    PrimaryOrange.copy(alpha = 0.1f) // Orange tint
                )
            )
        )
    )
}

@Composable
fun OmSymbolBackground(
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.background(
            Brush.radialGradient(
                colors = listOf(
                    Color(0xFF2C1810), // Dark brown
                    Color(0xFF8B4513), // Saddle brown
                    Color(0xFFD2691E), // Chocolate
                    PrimaryOrange.copy(alpha = 0.3f) // Orange glow
                )
            )
        )
    )
}

@Composable
fun LotusBackground(
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.background(
            Brush.linearGradient(
                colors = listOf(
                    Color(0xFF4A148C), // Deep purple
                    Color(0xFF7B1FA2), // Purple
                    Color(0xFF9C27B0), // Light purple
                    Color(0xFFE1BEE7)  // Very light purple
                )
            )
        )
    )
}

@Composable
fun SunriseBackground(
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.background(
            Brush.verticalGradient(
                colors = listOf(
                    Color(0xFFFF6B35), // Orange
                    Color(0xFFF7931E), // Light orange
                    Color(0xFFFFD700), // Gold
                    Color(0xFFFFF8DC)  // Cornsilk
                )
            )
        )
    )
}

@Composable
fun MeditationBackground(
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.background(
            Brush.radialGradient(
                colors = listOf(
                    Color(0xFF2E8B57), // Sea green
                    Color(0xFF3CB371), // Medium sea green
                    Color(0xFF98FB98), // Pale green
                    Color(0xFFF0FFF0)  // Honeydew
                )
            )
        )
    )
} 