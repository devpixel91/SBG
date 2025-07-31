package com.vik.sbg.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.background
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vik.sbg.ui.theme.PrimaryOrange

@Composable
fun AchievementCard(
    title: String,
    description: String,
    isUnlocked: Boolean,
    icon: @Composable () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(8.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isUnlocked) 
                Color(0xFFFFD700).copy(alpha = 0.1f) 
            else 
                Color.Gray.copy(alpha = 0.1f)
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = if (isUnlocked) 8.dp else 2.dp
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Achievement Icon
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(
                        color = if (isUnlocked) Color(0xFFFFD700) else Color.Gray,
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                icon()
            }
            
            Spacer(modifier = Modifier.width(16.dp))
            
            // Achievement Details
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = title,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (isUnlocked) Color(0xFFFFD700) else Color.Gray
                )
                Text(
                    text = description,
                    fontSize = 14.sp,
                    color = if (isUnlocked) Color.DarkGray else Color.Gray
                )
            }
            
            // Lock/Unlock Icon
            Icon(
                imageVector = if (isUnlocked) Icons.Default.CheckCircle else Icons.Default.Lock,
                contentDescription = if (isUnlocked) "Unlocked" else "Locked",
                tint = if (isUnlocked) Color.Green else Color.Gray
            )
        }
    }
}

@Composable
fun LevelProgressCard(
    currentLevel: Int,
    currentXP: Int,
    xpToNextLevel: Int,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = PrimaryOrange.copy(alpha = 0.1f)
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Level $currentLevel",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = PrimaryOrange
                )
                
                Icon(
                    imageVector = Icons.Default.Star,
                    contentDescription = "Level",
                    tint = Color(0xFFFFD700),
                    modifier = Modifier.size(32.dp)
                )
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            
            LinearProgressIndicator(
                progress = currentXP.toFloat() / xpToNextLevel.toFloat(),
                modifier = Modifier.fillMaxWidth(),
                color = PrimaryOrange,
                trackColor = PrimaryOrange.copy(alpha = 0.3f)
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Text(
                text = "$currentXP / $xpToNextLevel XP",
                fontSize = 14.sp,
                color = Color.Gray
            )
        }
    }
}

@Composable
fun BadgeCollection(
    badges: List<Badge>,
    modifier: Modifier = Modifier
) {
    LazyRow(
        modifier = modifier,
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(badges) { badge ->
            BadgeItem(badge = badge)
        }
    }
}

@Composable
fun BadgeItem(
    badge: Badge,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.size(80.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (badge.isUnlocked) 
                Color(0xFFFFD700).copy(alpha = 0.1f) 
            else 
                Color.Gray.copy(alpha = 0.1f)
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = if (badge.isUnlocked) 4.dp else 1.dp
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = badge.icon,
                contentDescription = badge.title,
                tint = if (badge.isUnlocked) Color(0xFFFFD700) else Color.Gray,
                modifier = Modifier.size(32.dp)
            )
            
            Spacer(modifier = Modifier.height(4.dp))
            
            Text(
                text = badge.title,
                fontSize = 10.sp,
                fontWeight = FontWeight.Medium,
                color = if (badge.isUnlocked) Color.DarkGray else Color.Gray
            )
        }
    }
}

data class Badge(
    val title: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector,
    val isUnlocked: Boolean
) 