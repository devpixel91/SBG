package com.vik.sbg.ui.components

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vik.sbg.ui.theme.PrimaryOrange

@Composable
fun AnimatedProgressBar(
    progress: Float,
    title: String,
    subtitle: String,
    color: Color = PrimaryOrange,
    modifier: Modifier = Modifier
) {
    var animatedProgress by remember { mutableStateOf(0f) }
    
    LaunchedEffect(progress) {
        animate(
            initialValue = 0f,
            targetValue = progress,
            animationSpec = tween(
                durationMillis = 1500,
                easing = EaseOutBack
            )
        ) { value, _ ->
            animatedProgress = value
        }
    }
    
    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 4.dp
        ),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            // Title and Progress Text
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black
                )
                
                Text(
                    text = "${(animatedProgress * 100).toInt()}%",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = color
                )
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            
            // Progress Bar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(Color.Gray.copy(alpha = 0.2f))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(animatedProgress)
                        .height(8.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(color)
                )
            }
            
            Spacer(modifier = Modifier.height(4.dp))
            
            // Subtitle
            Text(
                text = subtitle,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                color = Color.Gray
            )
        }
    }
}

@Composable
fun AnimatedStreakProgressBar(
    currentStreak: Int,
    targetStreak: Int = 7,
    title: String = "पठन श्रृंखला",
    color: Color = Color(0xFFFF6B35),
    modifier: Modifier = Modifier
) {
    val progress = (currentStreak.toFloat() / targetStreak).coerceIn(0f, 1f)
    val subtitle = "आपकी वर्तमान श्रृंखला: $currentStreak दिन"
    
    AnimatedProgressBar(
        progress = progress,
        title = title,
        subtitle = subtitle,
        color = color,
        modifier = modifier
    )
}

@Composable
fun AnimatedShloksProgressBar(
    shloksRead: Int,
    totalShloks: Int = 700,
    title: String = "पढ़े गए श्लोक",
    color: Color = Color(0xFF4CAF50),
    modifier: Modifier = Modifier
) {
    val progress = (shloksRead.toFloat() / totalShloks).coerceIn(0f, 1f)
    val subtitle = "कुल $totalShloks में से $shloksRead श्लोक पढ़े गए"
    
    AnimatedProgressBar(
        progress = progress,
        title = title,
        subtitle = subtitle,
        color = color,
        modifier = modifier
    )
}

@Composable
fun AnimatedReadingTimeProgressBar(
    readingTimeMinutes: Int,
    targetMinutes: Int = 60,
    title: String = "पठन समय",
    color: Color = Color(0xFF2196F3),
    modifier: Modifier = Modifier
) {
    val progress = (readingTimeMinutes.toFloat() / targetMinutes).coerceIn(0f, 1f)
    val hours = readingTimeMinutes / 60
    val minutes = readingTimeMinutes % 60
    val subtitle = "कुल पठन समय: ${hours} घंटे ${minutes} मिनट"
    
    AnimatedProgressBar(
        progress = progress,
        title = title,
        subtitle = subtitle,
        color = color,
        modifier = modifier
    )
}

@Composable
fun AnimatedChaptersProgressBar(
    completedChapters: Int,
    totalChapters: Int = 18,
    title: String = "पूर्ण अध्याय",
    color: Color = Color(0xFF9C27B0),
    modifier: Modifier = Modifier
) {
    val progress = (completedChapters.toFloat() / totalChapters).coerceIn(0f, 1f)
    val subtitle = "कुल $totalChapters में से $completedChapters अध्याय पूर्ण"
    
    AnimatedProgressBar(
        progress = progress,
        title = title,
        subtitle = subtitle,
        color = color,
        modifier = modifier
    )
} 