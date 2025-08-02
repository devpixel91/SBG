package com.vik.sbg.presentation.chapterlist

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.vik.sbg.domain.model.Chapter
import com.vik.sbg.ui.components.*
import com.vik.sbg.ui.theme.*
import com.vik.sbg.util.PaymentManager
import kotlinx.coroutines.delay

@Composable
fun ChapterListScreen(
    viewModel: ChapterListViewModel = hiltViewModel(),
    onChapterClick: (Int) -> Unit
) {
    val chapters by viewModel.chapters.collectAsState()
    var searchQuery by remember { mutableStateOf("") }
    var showSubscriptionDialog by remember { mutableStateOf(false) }
    
    // Payment state from ViewModel
    val isPremiumUser by viewModel.isPremiumUser.collectAsState()
    val paymentStatus by viewModel.paymentStatus.collectAsState()
    val context = LocalContext.current as android.app.Activity
    // Check premium status on first load
    LaunchedEffect(Unit) {
        viewModel.fetchChapters()
    }
    
    // Handle payment success
    LaunchedEffect(paymentStatus) {
        if (paymentStatus is PaymentManager.PaymentStatus.Success) {
            delay(2000) // Show success message for 2 seconds
            viewModel.resetPaymentStatus()
            showSubscriptionDialog = false
        }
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
                isPremiumUser = isPremiumUser,
                onPremiumClick = { showSubscriptionDialog = true }
            )
            
            // Search Bar
            AnimatedSearchBar(
                query = searchQuery,
                onQueryChange = { searchQuery = it }
            )
            
            // Ad Banner Placeholder (only show if not premium)
            if (!isPremiumUser) {
                AdBannerPlaceholder()
            }
            
            // Chapters List
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(bottom = 100.dp) // Increased padding to account for bottom navigation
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
        }
        
        // Subscription Dialog
        SubscriptionDialog(
            isVisible = showSubscriptionDialog,
            onDismiss = { showSubscriptionDialog = false },
            onSubscribe = { 
                viewModel.startSubscriptionPayment(context)
            },
            paymentStatus = paymentStatus,
            isPremiumUser = isPremiumUser
        )
    }
}

@Composable
private fun TopBar(
    title: String,
    isPremiumUser: Boolean,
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
                    containerColor = if (isPremiumUser) Color.Green else Color.White
                )
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = if (isPremiumUser) Icons.Default.Check else Icons.Default.Star,
                        contentDescription = if (isPremiumUser) "Premium Active" else "Premium",
                        tint = if (isPremiumUser) Color.White else PrimaryOrange,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = if (isPremiumUser) "Premium" else "No Ads",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isPremiumUser) Color.White else PrimaryOrange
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
