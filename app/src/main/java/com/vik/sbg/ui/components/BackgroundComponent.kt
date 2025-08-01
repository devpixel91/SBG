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
fun ParchmentBackground(
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.background(
            Brush.verticalGradient(
                colors = listOf(
                    ParchmentBackground,
                    CreamBackground,
                    ParchmentBackground.copy(alpha = 0.8f)
                )
            )
        )
    )
}





@Composable
fun WisdomBackground(
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.background(
            Brush.verticalGradient(
                colors = listOf(
                    Color(0xFFF3E5F5), // Light purple
                    Color(0xFFFAFAFA), // Very light gray
                    ParchmentBackground
                )
            )
        )
    )
} 