package com.vik.sbg.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vik.sbg.ui.theme.*

@Composable
fun ChapterImageComponent(
    chapterNumber: Int,
    modifier: Modifier = Modifier
) {
    val chapterIcon = getChapterIcon(chapterNumber)
    val chapterColor = getChapterColor(chapterNumber)
    
    Box(
        modifier = modifier
            .size(60.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(chapterColor),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = chapterIcon,
            contentDescription = "Chapter $chapterNumber",
            tint = Color.White,
            modifier = Modifier.size(32.dp)
        )
    }
}

@Composable
fun ChapterImageWithNumber(
    chapterNumber: Int,
    modifier: Modifier = Modifier
) {
    val chapterIcon = getChapterIcon(chapterNumber)
    val chapterColor = getChapterColor(chapterNumber)
    
    Box(
        modifier = modifier
            .size(80.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(chapterColor),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = chapterIcon,
                contentDescription = "Chapter $chapterNumber",
                tint = Color.White,
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "$chapterNumber",
                color = Color.White,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

private fun getChapterIcon(chapterNumber: Int): ImageVector {
    return when (chapterNumber) {
        1 -> Icons.Default.MilitaryTech // War/Battle
        2 -> Icons.Default.Psychology // Knowledge/Wisdom
        3 -> Icons.Default.Work // Karma/Work
        4 -> Icons.Default.School // Knowledge
        5 -> Icons.Default.SelfImprovement // Self-improvement
        6 -> Icons.Default.Spa // Meditation
        7 -> Icons.Default.Lightbulb // Wisdom
        8 -> Icons.Default.Star // Divine
        9 -> Icons.Default.Star // Royal knowledge (using Star as Crown is not available)
        10 -> Icons.Default.AutoAwesome // Divine manifestations
        11 -> Icons.Default.Visibility // Cosmic vision
        12 -> Icons.Default.Favorite // Devotion
        13 -> Icons.Default.Nature // Nature/Field
        14 -> Icons.Default.Category // Gunas/Qualities
        15 -> Icons.Default.Person // Supreme person
        16 -> Icons.Default.Compare // Divine vs demonic
        17 -> Icons.Default.Favorite // Faith (using Favorite as Faith is not available)
        18 -> Icons.AutoMirrored.Filled.ExitToApp // Liberation
        else -> Icons.Default.Book
    }
}

private fun getChapterColor(chapterNumber: Int): Color {
    return when (chapterNumber) {
        1 -> PrimaryOrange
        2 -> SecondaryOrange
        3 -> WarmBrown
        4 -> GoldenYellow
        5 -> LightOrange
        6 -> PrimaryOrange.copy(alpha = 0.8f)
        7 -> SecondaryOrange.copy(alpha = 0.8f)
        8 -> GoldenYellow.copy(alpha = 0.8f)
        9 -> PrimaryOrange.copy(alpha = 0.9f)
        10 -> SecondaryOrange.copy(alpha = 0.9f)
        11 -> GoldenYellow.copy(alpha = 0.9f)
        12 -> LightOrange.copy(alpha = 0.8f)
        13 -> WarmBrown.copy(alpha = 0.8f)
        14 -> PrimaryOrange.copy(alpha = 0.7f)
        15 -> SecondaryOrange.copy(alpha = 0.7f)
        16 -> GoldenYellow.copy(alpha = 0.7f)
        17 -> LightOrange.copy(alpha = 0.7f)
        18 -> PrimaryOrange.copy(alpha = 0.6f)
        else -> PrimaryOrange
    }
} 