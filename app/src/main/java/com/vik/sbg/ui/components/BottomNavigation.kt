package com.vik.sbg.ui.components

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vik.sbg.ui.theme.*

data class BottomNavItem(
    val title: String,
    val icon: ImageVector,
    val route: String
)

@Composable
fun EnhancedBottomNavigation(
    currentRoute: String,
    onItemClick: (String) -> Unit,
    onSignOut: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val navItems = listOf(
        BottomNavItem(
            title = "अध्यायों की सूची",
            icon = Icons.Default.Book,
            route = "chapter_list"
        ),
        BottomNavItem(
            title = "फेवरेट / टिप्पणियां",
            icon = Icons.Default.Star,
            route = "favorites"
        ),
        BottomNavItem(
            title = "आज का श्लोक",
            icon = Icons.Default.Today,
            route = "daily_shlok"
        ),
        BottomNavItem(
            title = "अन्य ऍप्स",
            icon = Icons.Default.Download,
            route = "other_apps"
        ),
        BottomNavItem(
            title = "प्रोफाइल",
            icon = Icons.Default.Person,
            route = "profile"
        )
    )
    
    Card(
        modifier = modifier
            .fillMaxWidth()
            .shadow(
                elevation = 8.dp,
                shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
                spotColor = PrimaryOrange.copy(alpha = 0.3f)
            )
            .clip(RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)),
        colors = CardDefaults.cardColors(
            containerColor = PrimaryOrange
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            navItems.forEach { item ->
                BottomNavItem(
                    item = item,
                    isSelected = currentRoute == item.route,
                    onClick = { 
                        if (item.route == "profile") {
                            onSignOut()
                        } else {
                            onItemClick(item.route)
                        }
                    }
                )
            }
        }
    }
}

@Composable
private fun BottomNavItem(
    item: BottomNavItem,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val animatedScale by animateFloatAsState(
        targetValue = if (isSelected) 1.1f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "scale"
    )
    
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clickable { onClick() }
            .scale(animatedScale)
    ) {
        // Icon with background
        Surface(
            modifier = Modifier
                .size(if (isSelected) 48.dp else 40.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(
                    brush = if (isSelected) {
                        Brush.radialGradient(
                            colors = listOf(
                                Color.White.copy(alpha = 0.3f),
                                Color.Transparent
                            )
                        )
                    } else {
                        Brush.radialGradient(
                            colors = listOf(
                                Color.White.copy(alpha = 0.1f),
                                Color.Transparent
                            )
                        )
                    }
                ),
            color = androidx.compose.ui.graphics.Color.Transparent
        ) {
            Icon(
                imageVector = item.icon,
                contentDescription = item.title,
                tint = Color.White,
                modifier = Modifier
                    .padding(8.dp)
                    .size(24.dp)
            )
        }
        
        Spacer(modifier = Modifier.height(4.dp))
        
        // Title
        Text(
            text = item.title,
            fontSize = 10.sp,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
            color = Color.White,
            maxLines = 2
        )
    }
}

@Composable
fun CompactBottomNavigation(
    currentRoute: String,
    onItemClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val navItems = listOf(
        BottomNavItem("अध्याय", Icons.Default.Book, "chapter_list"),
        BottomNavItem("फेवरेट", Icons.Default.Star, "favorites"),
        BottomNavItem("आज का श्लोक", Icons.Default.Today, "daily_shlok"),
        BottomNavItem("ऍप्स", Icons.Default.Download, "other_apps")
    )
    
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .background(PrimaryOrange)
            .padding(vertical = 8.dp),
        color = PrimaryOrange
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            navItems.forEach { item ->
                CompactBottomNavItem(
                    item = item,
                    isSelected = currentRoute == item.route,
                    onClick = { onItemClick(item.route) }
                )
            }
        }
    }
}

@Composable
private fun CompactBottomNavItem(
    item: BottomNavItem,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.clickable { onClick() }
    ) {
        Icon(
            imageVector = item.icon,
            contentDescription = item.title,
            tint = Color.White,
            modifier = Modifier.size(24.dp)
        )
        
        Spacer(modifier = Modifier.height(2.dp))
        
        Text(
            text = item.title,
            fontSize = 8.sp,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
            color = Color.White
        )
    }
} 