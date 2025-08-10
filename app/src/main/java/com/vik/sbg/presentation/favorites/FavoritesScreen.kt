package com.vik.sbg.presentation.favorites

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.vik.sbg.data.local.FavoriteShlok
import com.vik.sbg.ui.theme.PrimaryOrange
import androidx.compose.ui.tooling.preview.Preview
import com.vik.sbg.ui.theme.ShreemadBhagwatGeetaTheme
import com.vik.sbg.util.SearchHelper
import com.vik.sbg.ui.components.CompactSearchBar

@Composable
fun FavoritesScreen(
    viewModel: FavoritesViewModel = hiltViewModel(),
    onShlokClick: (chapter: Int, shlok: Int) -> Unit
) {
    val favoritesState by viewModel.favoritesState.collectAsState()
    var searchQuery by remember { mutableStateOf("") }
    
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Header
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = PrimaryOrange
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    imageVector = Icons.Default.Favorite,
                    contentDescription = "Favorites",
                    tint = Color.White,
                    modifier = Modifier.size(32.dp)
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "मेरे पसंदीदा श्लोक",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Text(
                    text = "आपके द्वारा सेव किए गए श्लोक",
                    fontSize = 14.sp,
                    color = Color.White.copy(alpha = 0.8f)
                )
            }
        }
        
        // Search Bar
        CompactSearchBar(
            query = searchQuery,
            onQueryChange = { searchQuery = it },
            placeholder = "पसंदीदा श्लोक में सर्च करें..."
        )
        
        // Favorites List
        if (favoritesState.favorites.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Default.Favorite,
                        contentDescription = "No Favorites",
                        tint = Color.Gray,
                        modifier = Modifier.size(64.dp)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "कोई पसंदीदा श्लोक नहीं",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color.Gray
                    )
                    Text(
                        text = "श्लोक को पसंदीदा बनाने के लिए हृदय आइकन पर टैप करें",
                        fontSize = 14.sp,
                        color = Color.Gray,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
        } else {
            val filteredFavorites = if (searchQuery.isEmpty()) {
                favoritesState.favorites
            } else {
                SearchHelper.searchFavorites(favoritesState.favorites, searchQuery)
            }
            
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp, 16.dp, 16.dp, 100.dp), // Added bottom padding for bottom nav
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(filteredFavorites) { favorite ->
                    FavoriteShlokCard(
                        favorite = favorite,
                        onShlokClick = onShlokClick,
                        onRemoveClick = { viewModel.removeFromFavorites(favorite.chapterNumber, favorite.shlokNumber) }
                    )
                }
            }
        }
    }
}

@Composable
fun FavoriteShlokCard(
    favorite: FavoriteShlok,
    onShlokClick: (chapter: Int, shlok: Int) -> Unit,
    onRemoveClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onShlokClick(favorite.chapterNumber, favorite.shlokNumber) },
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            // Header with chapter info and remove button
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = favorite.chapterTitle,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = PrimaryOrange
                    )
                    Text(
                        text = "अध्याय ${favorite.chapterNumber}, श्लोक ${favorite.shlokNumber}",
                        fontSize = 12.sp,
                        color = Color.Gray
                    )
                }
                
                IconButton(onClick = onRemoveClick) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Remove from favorites",
                        tint = Color.Red
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(12.dp))
            
            // Shlok text
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = Color.LightGray.copy(alpha = 0.1f)
                ),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(
                    text = favorite.shlokText,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.padding(12.dp),
                    lineHeight = 20.sp
                )
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            
            // Meaning
            Text(
                text = favorite.shlokMeaning,
                fontSize = 13.sp,
                color = Color.DarkGray,
                modifier = Modifier.padding(horizontal = 4.dp),
                maxLines = 3,
                overflow = TextOverflow.Ellipsis,
                lineHeight = 18.sp
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            // Timestamp
            Text(
                text = "सेव किया गया: ${formatTimestamp(favorite.timestamp)}",
                fontSize = 10.sp,
                color = Color.Gray,
                modifier = Modifier.align(Alignment.End)
            )
        }
    }
}

private fun formatTimestamp(timestamp: Long): String {
    val date = java.util.Date(timestamp)
    val formatter = java.text.SimpleDateFormat("dd MMM yyyy, HH:mm", java.util.Locale("hi"))
    return formatter.format(date)
} 

@Preview(showBackground = true, name = "Favorites - Empty State")
@Composable
fun FavoritesScreenEmptyPreview() {
    ShreemadBhagwatGeetaTheme {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
        ) {
            // Header
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = PrimaryOrange
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Default.Favorite,
                        contentDescription = "Favorites",
                        tint = Color.White,
                        modifier = Modifier.size(32.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "मेरे पसंदीदा श्लोक",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Text(
                        text = "आपके द्वारा सेव किए गए श्लोक",
                        fontSize = 14.sp,
                        color = Color.White.copy(alpha = 0.8f)
                    )
                }
            }
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text(text = "कोई पसंदीदा श्लोक नहीं", color = Color.Gray)
            }
        }
    }
}

@Preview(showBackground = true, name = "Favorites - With Items")
@Composable
fun FavoritesScreenWithItemsPreview() {
    ShreemadBhagwatGeetaTheme {
        val sample = listOf(
            FavoriteShlok(
                chapterNumber = 1,
                shlokNumber = 1,
                shlokText = "धृतराष्ट्र उवाच — धर्मक्षेत्रे...",
                shlokMeaning = "धृतराष्ट्र बोले — ...",
                chapterTitle = "अर्जुन विषाद योग",
                timestamp = System.currentTimeMillis()
            ),
            FavoriteShlok(
                chapterNumber = 2,
                shlokNumber = 47,
                shlokText = "कर्मण्येवाधिकारस्ते...",
                shlokMeaning = "तुम्हारा अधिकार कर्म करने में है...",
                chapterTitle = "सांख्य योग",
                timestamp = System.currentTimeMillis() - 86400000
            )
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(sample) { fav ->
                FavoriteShlokCard(
                    favorite = fav,
                    onShlokClick = { _, _ -> },
                    onRemoveClick = {}
                )
            }
        }
    }
}