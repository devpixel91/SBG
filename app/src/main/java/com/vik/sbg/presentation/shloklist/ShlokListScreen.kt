package com.vik.sbg.presentation.shloklist

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material3.*
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vik.sbg.domain.model.Shlok
import com.vik.sbg.ui.components.*
import com.vik.sbg.ui.theme.*
import com.vik.sbg.util.SearchHelper
import androidx.compose.ui.tooling.preview.Preview
import com.vik.sbg.ui.theme.ShreemadBhagwatGeetaTheme
import androidx.compose.ui.text.style.TextAlign

@Composable
fun ShlokListScreen(
    chapter: Int,
    viewModel: ShlokListViewModel,
    onShlokClick: (Int) -> Unit
) {
    val shloks by viewModel.shloks.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val isSearching by viewModel.isSearching.collectAsState()
    val searchResults by viewModel.searchResults.collectAsState()
    
    val displayedShloks = viewModel.getDisplayedShloks()

    LaunchedEffect(Unit) {
        viewModel.fetchShloks(chapter)
    }

    Box(modifier = Modifier.fillMaxSize()) {
        // Beautiful background
        ParchmentBackground()
        
        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            // Top Bar with Chapter Info
            ChapterTopBar(chapter = chapter)
            
            // Search Bar
            CompactSearchBar(
                query = searchQuery,
                onQueryChange = { viewModel.onSearchQueryChange(it) },
                placeholder = "श्लोक में सर्च करें...",
                onClearClick = { viewModel.clearSearch() }
            )
            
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
            
            // Shloks List
            if (displayedShloks.isEmpty()) {
                if (isSearching) {
                    Box(
                        modifier = Modifier.weight(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                } else if (searchQuery.isNotEmpty()) {
                    Box(
                        modifier = Modifier.weight(1f),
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
                                text = "'$searchQuery' के लिए कोई श्लोक नहीं मिला",
                                fontSize = 14.sp,
                                color = Color.Gray,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(16.dp)
                            )
                        }
                    }
                } else {
                    Box(
                        modifier = Modifier.weight(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(bottom = 16.dp)
                ) {
                    itemsIndexed(displayedShloks) { index, shlok ->
                        EnhancedShlokCard(
                            shlok = shlok,
                            chapter = chapter,
                            index = index,
                            onClick = { onShlokClick(shlok.number) }
                        )
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true, name = "Shlok List - Preview")
@Composable
fun ShlokListScreenPreview() {
    ShreemadBhagwatGeetaTheme {
        Column(modifier = Modifier.fillMaxSize()) {
            ChapterTopBar(chapter = 1)
            LazyColumn(modifier = Modifier.weight(1f)) {
                itemsIndexed(listOf(
                    com.vik.sbg.domain.model.Shlok(number = 1, text = "धर्मक्षेत्रे कुरुक्षेत्रे..."),
                    com.vik.sbg.domain.model.Shlok(number = 2, text = "सञ्जय उवाच...")
                )) { index, shlok ->
                    EnhancedShlokCard(shlok = shlok, chapter = 1, index = index, onClick = {})
                }
            }
        }
    }
}

@Composable
private fun ChapterTopBar(chapter: Int) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        color = SecondaryOrange,
        shape = RoundedCornerShape(16.dp),
        shadowElevation = 6.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ChapterImageComponent(
                chapterNumber = chapter,
                modifier = Modifier.size(50.dp)
            )
            
            Spacer(modifier = Modifier.width(16.dp))
            
            Column {
                // Text(
                //     text = "अध्याय $chapter",
                //     fontSize = 18.sp,
                //     fontWeight = FontWeight.Bold,
                //     color = Color.White
                // )
                Text(
                    text = "श्लोकों की सूची",
                    fontSize = 14.sp,
                    color = Color.White.copy(alpha = 0.9f)
                )
            }
        }
    }
}

@Composable
fun EnhancedShlokCard(
    shlok: Shlok,
    chapter: Int,
    index: Int,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .shadow(
                elevation = 6.dp,
                shape = RoundedCornerShape(16.dp),
                spotColor = SecondaryOrange.copy(alpha = 0.3f)
            )
            .clip(RoundedCornerShape(16.dp))
            .clickable { onClick() },
        colors = CardDefaults.cardColors(
            containerColor = CreamBackground
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 6.dp
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Shlok Number Badge
            Surface(
                modifier = Modifier
                    .size(50.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                SecondaryOrange,
                                SecondaryOrange.copy(alpha = 0.8f)
                            )
                        )
                    ),
                color = androidx.compose.ui.graphics.Color.Transparent
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = "${shlok.number}",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }
            
            Spacer(modifier = Modifier.width(16.dp))
            
            // Shlok Content
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = "श्लोक ${shlok.number}",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = DarkBrown
                )
                
                Spacer(modifier = Modifier.height(4.dp))
                
                Text(
                    text = shlok.text,
                    fontSize = 13.sp,
                    color = WarmBrown,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                
                Spacer(modifier = Modifier.height(8.dp))
                
                // Chapter indicator - Hidden for now
                // Surface(
                //     modifier = Modifier
                //         .clip(RoundedCornerShape(8.dp))
                //         .background(
                //             brush = Brush.horizontalGradient(
                //                 colors = listOf(
                //                     PrimaryOrange.copy(alpha = 0.2f),
                //                     SecondaryOrange.copy(alpha = 0.2f)
                //                 )
                //             )
                //         ),
                //     color = androidx.compose.ui.graphics.Color.Transparent
                // ) {
                //     Text(
                //         text = "अध्याय $chapter",
                //         fontSize = 10.sp,
                //         fontWeight = FontWeight.Medium,
                //         color = PrimaryOrange,
                //         modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                //     )
                // }
            }
            
            Spacer(modifier = Modifier.width(8.dp))
            
            // Arrow icon
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = "View shlok",
                tint = SecondaryOrange,
                modifier = Modifier.size(24.dp)
            )
        }
    }
}

@Composable
fun CompactShlokCard(
    shlok: Shlok,
    index: Int,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 6.dp)
            .shadow(
                elevation = 4.dp,
                shape = RoundedCornerShape(12.dp)
            )
            .clip(RoundedCornerShape(12.dp))
            .clickable { onClick() },
        colors = CardDefaults.cardColors(
            containerColor = CreamBackground
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Shlok number
            Surface(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(SecondaryOrange),
                color = SecondaryOrange
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = "${shlok.number}",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }
            
            Spacer(modifier = Modifier.width(12.dp))
            
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = "श्लोक ${shlok.number}",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = DarkBrown
                )
                
                Text(
                    text = shlok.text,
                    fontSize = 11.sp,
                    color = WarmBrown,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
