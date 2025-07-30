package com.vik.sbg.util

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay

object AnimationUtils {
    
    fun provideHapticFeedback(context: Context) {
        val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val vibratorManager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager
            vibratorManager.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
        }
        
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            vibrator.vibrate(VibrationEffect.createOneShot(50, VibrationEffect.DEFAULT_AMPLITUDE))
        } else {
            @Suppress("DEPRECATION")
            vibrator.vibrate(50)
        }
    }
    
    fun Modifier.animateClickable(
        onClick: () -> Unit,
        enabled: Boolean = true
    ): Modifier = composed {
        val interactionSource = remember { MutableInteractionSource() }
        val isPressed by interactionSource.collectIsPressedAsState()
        val context = LocalContext.current
        
        val scale by animateFloatAsState(
            targetValue = if (isPressed) 0.95f else 1f,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessLow
            ),
            label = "scale"
        )
        
        this
            .scale(scale)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                enabled = enabled
            ) {
                provideHapticFeedback(context)
                onClick()
            }
    }
    
    fun Modifier.animateEntrance(
        index: Int,
        animationDuration: Int = 300
    ): Modifier = composed {
        var isVisible by remember { mutableStateOf(false) }
        
        LaunchedEffect(Unit) {
            delay(index * 100L) // Staggered animation
            isVisible = true
        }
        
        val slideInOffset by animateDpAsState(
            targetValue = if (isVisible) 0.dp else 50.dp,
            animationSpec = tween(
                durationMillis = animationDuration,
                easing = EaseOutCubic
            ),
            label = "slideIn"
        )
        
        val alpha by animateFloatAsState(
            targetValue = if (isVisible) 1f else 0f,
            animationSpec = tween(
                durationMillis = animationDuration,
                easing = EaseOutCubic
            ),
            label = "alpha"
        )
        
        this
            .graphicsLayer {
                translationY = slideInOffset.toPx()
                this.alpha = alpha
            }
    }
    
    fun Modifier.pulseAnimation(
        isActive: Boolean = false
    ): Modifier = composed {
        val infiniteTransition = rememberInfiniteTransition(label = "pulse")
        val scale by infiniteTransition.animateFloat(
            initialValue = 1f,
            targetValue = if (isActive) 1.05f else 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(1000, easing = EaseInOut),
                repeatMode = RepeatMode.Reverse
            ),
            label = "pulse"
        )
        
        this.scale(scale)
    }
} 