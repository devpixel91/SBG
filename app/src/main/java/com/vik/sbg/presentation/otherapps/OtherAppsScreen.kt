package com.vik.sbg.presentation.otherapps

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.automirrored.filled.LibraryBooks
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.vik.sbg.ui.theme.PrimaryOrange
import androidx.compose.ui.tooling.preview.Preview
import com.vik.sbg.ui.theme.ShreemadBhagwatGeetaTheme

@Composable
fun OtherAppsScreen(
    viewModel: OtherAppsViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    var showComingSoonDialog by remember { mutableStateOf(false) }
    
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
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "अन्य ऍप्स",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "हमारे अन्य उपयोगी ऍप्स देखें",
                    fontSize = 16.sp,
                    color = Color.White.copy(alpha = 0.9f),
                    textAlign = TextAlign.Center
                )
            }
        }
        
        // Apps List
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp, 16.dp, 16.dp, 100.dp), // Added bottom padding for bottom nav
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(getOtherApps()) { app ->
                AppCard(
                    app = app,
                    onAppClick = {
                        showComingSoonDialog = true
                    }
                )
            }
        }
    }
    
    // Coming Soon Dialog
    if (showComingSoonDialog) {
        AlertDialog(
            onDismissRequest = { showComingSoonDialog = false },
            title = {
                Text(
                    text = "जल्द आ रहा है",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
            },
            text = {
                Text(
                    text = "यह ऍप जल्द ही Google Play Store पर उपलब्ध होगा। कृपया बाद में फिर से जांचें।",
                    fontSize = 16.sp
                )
            },
            confirmButton = {
                TextButton(
                    onClick = { showComingSoonDialog = false }
                ) {
                    Text("ठीक है")
                }
            }
        )
    }
}

@Composable
private fun AppCard(
    app: OtherApp,
    onAppClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onAppClick() },
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // App Icon
            Surface(
                modifier = Modifier.size(60.dp),
                shape = RoundedCornerShape(12.dp),
                color = PrimaryOrange.copy(alpha = 0.1f)
            ) {
                Icon(
                    imageVector = app.icon,
                    contentDescription = app.name,
                    tint = PrimaryOrange,
                    modifier = Modifier
                        .padding(12.dp)
                        .size(36.dp)
                )
            }
            
            Spacer(modifier = Modifier.width(16.dp))
            
            // App Details
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = app.name,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = app.description,
                    fontSize = 14.sp,
                    color = Color.Gray,
                    maxLines = 2
                )
            }
            
            // Coming Soon Badge
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = Color(0xFFFF9800),
                modifier = Modifier.padding(start = 8.dp)
            ) {
                Text(
                    text = "जल्द आ रहा है",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
        }
    }
}

private fun getOtherApps(): List<OtherApp> {
    return listOf(
        OtherApp(
            name = "रामायण - श्री राम चरित मानस",
            description = "श्री राम चरित मानस का पूरा पाठ, अर्थ और भावार्थ के साथ",
            icon = Icons.Default.Book,
            rating = "4.8",
            downloads = "10K",
            playStoreUrl = "https://play.google.com/store/apps/details?id=com.vik.ramayan"
        ),
        OtherApp(
            name = "हनुमान चालीसा",
            description = "हनुमान चालीसा का पाठ, अर्थ और ऑडियो के साथ",
            icon = Icons.Default.MusicNote,
            rating = "4.9",
            downloads = "50K",
            playStoreUrl = "https://play.google.com/store/apps/details?id=com.vik.hanumanchalisa"
        ),
        OtherApp(
            name = "गायत्री मंत्र",
            description = "गायत्री मंत्र का पाठ, अर्थ और जाप के लिए टाइमर",
            icon = Icons.Default.Timer,
            rating = "4.7",
            downloads = "25K",
            playStoreUrl = "https://play.google.com/store/apps/details?id=com.vik.gayatri"
        ),
        OtherApp(
            name = "वेद मंत्र",
            description = "वेदों के महत्वपूर्ण मंत्रों का संग्रह",
            icon = Icons.AutoMirrored.Filled.LibraryBooks,
            rating = "4.6",
            downloads = "15K",
            playStoreUrl = "https://play.google.com/store/apps/details?id=com.vik.vedmantra"
        ),
        OtherApp(
            name = "पुराण कथाएं",
            description = "18 पुराणों की कथाएं और शिक्षाएं",
            icon = Icons.Default.History,
            rating = "4.5",
            downloads = "20K",
            playStoreUrl = "https://play.google.com/store/apps/details?id=com.vik.puran"
        )
    )
}

data class OtherApp(
    val name: String,
    val description: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector,
    val rating: String,
    val downloads: String,
    val playStoreUrl: String
) 

@Preview(showBackground = true, name = "Other Apps - Preview")
@Composable
fun OtherAppsScreenPreview() {
    ShreemadBhagwatGeetaTheme {
        OtherAppsScreen()
    }
}