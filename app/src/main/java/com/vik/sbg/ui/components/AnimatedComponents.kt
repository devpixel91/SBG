package com.vik.sbg.ui.components

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import com.vik.sbg.ui.theme.PrimaryOrange

@Composable
fun AnimatedChapterCard(
    chapterNumber: Int,
    title: String,
    description: String,
    shlokCount: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var isVisible by remember { mutableStateOf(false) }
    
    LaunchedEffect(Unit) {
        isVisible = true
    }
    
    AnimatedVisibility(
        visible = isVisible,
        enter = slideInVertically(
            initialOffsetY = { it * 2 },
            animationSpec = tween(durationMillis = 600, delayMillis = chapterNumber * 100)
        ) + fadeIn(
            animationSpec = tween(durationMillis = 600, delayMillis = chapterNumber * 100)
        ),
        modifier = modifier
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp)
                .graphicsLayer {
                    alpha = if (isVisible) 1f else 0f
                    translationY = if (isVisible) 0f else 50f
                },
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
        ) {
            // Your existing chapter card content here
            onClick()
        }
    }
}

@Composable
fun AnimatedShlokText(
    text: String,
    modifier: Modifier = Modifier
) {
    var isVisible by remember { mutableStateOf(false) }
    
    LaunchedEffect(Unit) {
        isVisible = true
    }
    
    AnimatedVisibility(
        visible = isVisible,
        enter = slideInHorizontally(
            initialOffsetX = { -it },
            animationSpec = tween(durationMillis = 800)
        ) + fadeIn(
            animationSpec = tween(durationMillis = 800)
        ),
        modifier = modifier
    ) {
        Text(
            text = text,
            modifier = Modifier.graphicsLayer {
                alpha = if (isVisible) 1f else 0f
            }
        )
    }
}

@Composable
fun PulsingFavoriteButton(
    isFavorite: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val scale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = if (isFavorite) 1.1f else 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000),
            repeatMode = RepeatMode.Reverse
        ),
        label = "scale"
    )
    
    Button(
        onClick = onClick,
        modifier = modifier.graphicsLayer {
            scaleX = scale
            scaleY = scale
        }
    ) {
        // Your favorite button content
    }
}

@Composable
fun AnimatedFloatingActionButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "float")
    var translationY = infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = -10f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000),
            repeatMode = RepeatMode.Reverse
        ),
        label = "float"
    )
    
    androidx.compose.material3.FloatingActionButton(
        onClick = onClick,
        modifier = modifier.graphicsLayer {
            translationY = translationY
        },
        containerColor = PrimaryOrange
    ) {
        // Your FAB content
    }
} 