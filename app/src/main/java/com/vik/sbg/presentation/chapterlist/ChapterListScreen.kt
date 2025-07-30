package com.vik.sbg.presentation.chapterlist

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vik.sbg.ui.components.*
import com.vik.sbg.ui.theme.*

@Composable
fun ChapterListScreen(
    viewModel: ChapterListViewModel,
    onChapterClick: (Int) -> Unit
) {
    val chapters by viewModel.chapters.collectAsState()
    var searchQuery by remember { mutableStateOf("") }
    var currentRoute by remember { mutableStateOf("chapter_list") }

    LaunchedEffect(Unit) {
        viewModel.fetchChapters()
    }

    Box(modifier = Modifier.fillMaxSize()) {
        // Beautiful background
        ParchmentBackground()
        
        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            // Top Bar with Title
            TopBar(
                title = "अध्यायों की सूची",
                onPremiumClick = { /* TODO: Implement premium */ }
            )
            
            // Search Bar
            AnimatedSearchBar(
                query = searchQuery,
                onQueryChange = { searchQuery = it }
            )
            
            // Ad Banner Placeholder (you can replace with actual ad)
            AdBannerPlaceholder()
            
            // Chapters List
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(bottom = 80.dp) // Space for bottom nav
            ) {
                itemsIndexed(chapters.filter { 
                    searchQuery.isEmpty() || 
                    it.title.contains(searchQuery, ignoreCase = true) ||
                    it.chapter.toString().contains(searchQuery)
                }) { index, chapter ->
                    EnhancedChapterCard(
                        chapter = chapter,
                        index = index,
                        onClick = { onChapterClick(chapter.chapter) }
                    )
                }
            }
            
            // Bottom Navigation
            EnhancedBottomNavigation(
                currentRoute = currentRoute,
                onItemClick = { route -> currentRoute = route }
            )
        }
    }
}

@Composable
private fun TopBar(
    title: String,
    onPremiumClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        color = PrimaryOrange,
        shape = RoundedCornerShape(16.dp),
        shadowElevation = 8.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = title,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
            
            // Premium Button
            Button(
                onClick = onPremiumClick,
                shape = RoundedCornerShape(20.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.White
                )
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Star,
                        contentDescription = "Premium",
                        tint = PrimaryOrange,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "No Ads",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = PrimaryOrange
                    )
                }
            }
        }
    }
}

@Composable
private fun AdBannerPlaceholder() {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        shape = RoundedCornerShape(12.dp),
        color = LightOrange.copy(alpha = 0.1f),
        border = BorderStroke(1.dp, PrimaryOrange.copy(alpha = 0.3f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.Games,
                contentDescription = "Ad",
                tint = PrimaryOrange,
                modifier = Modifier.size(24.dp)
            )
            
            Spacer(modifier = Modifier.width(8.dp))
            
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "350+ Free games!",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    color = DarkBrown
                )
                Text(
                    text = "G Gamezop",
                    fontSize = 12.sp,
                    color = WarmBrown
                )
            }
            
            Button(
                onClick = { /* TODO: Handle ad click */ },
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = PrimaryOrange
                )
            ) {
                Text(
                    text = "PLAY NOW",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }
        }
    }
}
