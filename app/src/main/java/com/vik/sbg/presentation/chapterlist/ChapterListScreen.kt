package com.vik.sbg.presentation.chapterlist

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.material3.TextButton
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
import com.vik.sbg.util.SearchHelper
import kotlinx.coroutines.delay
import androidx.compose.ui.tooling.preview.Preview
import com.vik.sbg.test.TestingFirebase
import com.vik.sbg.ui.theme.ShreemadBhagwatGeetaTheme
import com.vik.sbg.ui.components.ParchmentBackground
import com.vik.sbg.ui.components.AnimatedSearchBar
import com.vik.sbg.ui.components.EnhancedChapterCard
import com.vik.sbg.ui.components.SubscriptionDialog

@Composable
fun ChapterListScreen(
    viewModel: ChapterListViewModel = hiltViewModel(),
    onChapterClick: (chapter: Int) -> Unit
) {
    val chapters by viewModel.chapters.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val isSearching by viewModel.isSearching.collectAsState()
    val searchResults by viewModel.searchResults.collectAsState()
    val isPremiumUser by viewModel.isPremiumUser.collectAsState()
    val paymentStatus by viewModel.paymentStatus.collectAsState()
    
    val displayedChapters = viewModel.getDisplayedChapters()

    LaunchedEffect(Unit) {
        viewModel.fetchChapters()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Top Bar
        TopBar(
            title = "श्रीमद्भगवद्गीता",
            isPremiumUser = isPremiumUser,
            onPremiumClick = { /* Handle premium click */ }
        )
        
        // Search Bar
        AnimatedSearchBar(
            query = searchQuery,
            onQueryChange = { viewModel.onSearchQueryChange(it) },
            placeholder = "अध्याय या श्लोक में सर्च करें...",
            onClearClick = { viewModel.clearSearch() }
        )
        
        // Ad Banner
        AdBannerPlaceholder()
        
        // Search Status
        if (searchQuery.isNotEmpty()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (isSearching) "सर्च कर रहे हैं..." else "सर्च परिणाम",
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                )
                
                if (searchQuery.isNotEmpty()) {
                    TextButton(
                        onClick = { viewModel.clearSearch() }
                    ) {
                        Text("साफ़ करें")
                    }
                }
            }
        }

        // Content
        if (displayedChapters.isEmpty()) {
            if (isSearching) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            } else if (searchQuery.isNotEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = "No Results",
                            tint = Color.Gray,
                            modifier = Modifier.size(64.dp)
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "कोई परिणाम नहीं मिला",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color.Gray
                        )
                        Text(
                            text = "'$searchQuery' के लिए कोई अध्याय नहीं मिला",
                            fontSize = 14.sp,
                            color = Color.Gray,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                }
            } else {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp, 16.dp, 16.dp, 100.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                itemsIndexed(displayedChapters) { index, chapter ->
                    EnhancedChapterCard(
                        chapter = chapter,
                        index = index,
                        onClick = { onChapterClick(chapter.chapter) }
                    )
                }
            }
        }
    }

    // Subscription Dialog
    if (paymentStatus == PaymentManager.PaymentStatus.Success && !isPremiumUser) {
        SubscriptionDialog(
            isVisible = true,
            paymentStatus = paymentStatus,
            isPremiumUser = isPremiumUser,
            onDismiss = { viewModel.resetPaymentStatus() },
            onSubscribe = { viewModel.startSubscriptionPayment() }
        )
    }
}

@Preview(showBackground = true, name = "Chapter List - Preview")
@Composable
fun ChapterListScreenPreview() {
    ShreemadBhagwatGeetaTheme {
        Column(modifier = Modifier.fillMaxSize()) {
            TopBar(title = "अध्यायों की सूची", isPremiumUser = false, onPremiumClick = {})
            LazyColumn(modifier = Modifier.weight(1f)) {
                itemsIndexed(
                    listOf(
                        Chapter(chapter = 1, title = "अर्जुन विषाद योग", totalShlok = 47),
                        Chapter(chapter = 2, title = "सांख्य योग", totalShlok = 72)
                    )
                ) { index, chapter ->
                    EnhancedChapterCard(chapter = chapter, index = index, onClick = {})
                }
            }
        }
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

            Column(modifier = Modifier
                .weight(1f)
                .clickable {
                    TestingFirebase.readFromFirebase()
                }) {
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
                onClick = {
                    TestingFirebase.writeOnFirebase()
                },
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
