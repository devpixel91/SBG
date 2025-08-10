package com.vik.sbg.presentation.dailyshlok

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.foundation.Image
import com.vik.sbg.ui.theme.PrimaryOrange
import com.vik.sbg.ui.theme.ShreemadBhagwatGeetaTheme
import com.vik.sbg.R
import com.vik.sbg.util.NotificationService
import com.vik.sbg.ui.components.SacredBackground
import com.vik.sbg.ui.components.EnhancedLoadingScreen
import com.vik.sbg.ui.components.ErrorState
import com.vik.sbg.ui.components.HeaderCard
import com.vik.sbg.ui.components.InteractiveCard
import com.vik.sbg.ui.components.CompactSearchBar
import com.vik.sbg.util.SearchHelper
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@Composable
fun DailyShlokScreen(
    viewModel: DailyShlokViewModel = hiltViewModel(),
    onShlokClick: (chapter: Int, shlok: Int) -> Unit
) {
    val dailyShlokState by viewModel.dailyShlokState.collectAsState()
    val context = LocalContext.current
    var searchQuery by remember { mutableStateOf("") }
    
    Box(
        modifier = Modifier.fillMaxSize()
    ) {
        // Beautiful background
        SacredBackground()
        
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
        ) {
        // Header
        HeaderCard(
            title = "आज का श्लोक",
            subtitle = "${getTodayDate()}\nभगवद्गीता से प्रेरित दैनिक ज्ञान"
        )
        
        // Search Bar
        CompactSearchBar(
            query = searchQuery,
            onQueryChange = { searchQuery = it },
            placeholder = "श्लोक में सर्च करें..."
        )
        
        // Daily Shlok Content
        if (dailyShlokState.isLoading) {
            EnhancedLoadingScreen(message = "आज का श्लोक लोड हो रहा है...")
        } else if (dailyShlokState.error != null) {
            ErrorState(
                message = dailyShlokState.error ?: "अज्ञात त्रुटि",
                onRetry = { viewModel.refreshDailyShlok() }
            )
        } else {
            dailyShlokState.dailyShlok?.let { dailyShlok ->
                // Record shlok read when daily shlok is displayed (only once per day)
                LaunchedEffect(dailyShlok.chapterNumber, dailyShlok.shlokNumber) {
                    viewModel.recordShlokRead()
                }
                
                // Record reading time when user spends time on the screen
                LaunchedEffect(Unit) {
                    viewModel.recordReadingTime()
                }
                // Krishna and Arjuna Image - Complete Image with Rounded Corners
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
                    shape = RoundedCornerShape(24.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(16f / 9f)
                            .clip(RoundedCornerShape(24.dp))
                            .background(Color(0xFFF5F5DC)) // Light beige background
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.krishna_arjuna),
                            contentDescription = "Krishna and Arjuna",
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(16.dp), // Add padding to show complete image
                            contentScale = ContentScale.Fit // Show complete image without cropping
                        )
                        
                        // Subtle gradient overlay for depth
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    brush = Brush.verticalGradient(
                                        colors = listOf(
                                            Color.Transparent,
                                            Color.Black.copy(alpha = 0.05f)
                                        ),
                                        startY = 0f,
                                        endY = Float.POSITIVE_INFINITY
                                    )
                                )
                        )
                        
                        // Elegant corner accent
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .size(50.dp)
                                .background(
                                    brush = Brush.radialGradient(
                                        colors = listOf(
                                            PrimaryOrange.copy(alpha = 0.2f),
                                            Color.Transparent
                                        )
                                    ),
                                    shape = androidx.compose.foundation.shape.CircleShape
                                )
                        )
                    }
                }
                
                // Chapter Info Card
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = Color.LightGray.copy(alpha = 0.1f)
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = dailyShlok.chapterTitle,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = PrimaryOrange
                        )
                        Text(
                            text = "अध्याय ${dailyShlok.chapterNumber}, श्लोक ${dailyShlok.shlokNumber}",
                            fontSize = 14.sp,
                            color = Color.Gray
                        )
                    }
                }
                
                // Shlok Text Card
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp)
                    ) {
                        Text(
                            text = "संस्कृत श्लोक",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color.Gray
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = dailyShlok.shlokText,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            lineHeight = 28.sp,
                            textAlign = TextAlign.Center,
                            color = Color.DarkGray
                        )
                    }
                }
                
                // Meaning Card
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp)
                    ) {
                        Text(
                            text = "हिंदी अर्थ",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color.Gray
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = dailyShlok.shlokMeaning,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Normal,
                            lineHeight = 24.sp,
                            textAlign = TextAlign.Justify,
                            color = Color.Gray
                        )
                    }
                }
                
                // Action Buttons
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    // Favorite Button
                    Card(
                        modifier = Modifier
                            .weight(1f)
                            .padding(end = 8.dp)
                            .clickable {
                                if (dailyShlokState.isFavorite) {
                                    viewModel.removeFromFavorites(dailyShlok.chapterNumber, dailyShlok.shlokNumber)
                                } else {
                                    viewModel.addToFavorites(dailyShlok)
                                }
                            },
                        colors = CardDefaults.cardColors(
                            containerColor = if (dailyShlokState.isFavorite) 
                                Color(0xFFE91E63) // Pink when favorited
                            else 
                                Color(0xFFFF6B35) // Orange when not favorited
                        ),
                        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
                        shape = RoundedCornerShape(20.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = if (dailyShlokState.isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                contentDescription = "Favorite",
                                tint = Color.White,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (dailyShlokState.isFavorite) "❤️ पसंदीदा" else "🤍 पसंदीदा में जोड़ें",
                                color = Color.White,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                    
                    // Share Button
                    Card(
                        modifier = Modifier
                            .weight(1f)
                            .padding(start = 8.dp)
                            .clickable {
                                shareDailyShlok(context, dailyShlok)
                            },
                        colors = CardDefaults.cardColors(
                            containerColor = Color(0xFF4CAF50) // Beautiful green
                        ),
                        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
                        shape = RoundedCornerShape(20.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Share,
                                contentDescription = "Share",
                                tint = Color.White,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "📤 शेयर करें",
                                color = Color.White,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
                
                // View Full Shlok Button
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                        .clickable { onShlokClick(dailyShlok.chapterNumber, dailyShlok.shlokNumber) },
                    colors = CardDefaults.cardColors(
                        containerColor = Color(0xFF2196F3) // Beautiful blue
                    ),
                    elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
                    shape = RoundedCornerShape(20.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = "View Full Shlok",
                            tint = Color.White,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "📖 पूरा श्लोक देखें",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color.White,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
        
        // Add bottom padding to prevent overlap with bottom navigation
        Spacer(modifier = Modifier.height(100.dp))
    }
    }
}

private fun getTodayDate(): String {
    val today = LocalDate.now()
    val formatter = DateTimeFormatter.ofPattern("EEEE, dd MMMM yyyy", java.util.Locale("hi"))
    return today.format(formatter)
}

private fun shareDailyShlok(context: android.content.Context, dailyShlok: com.vik.sbg.data.local.DailyShlokEntity) {
    val shareText = """
        आज का श्लोक - ${dailyShlok.chapterTitle}
        
        ${dailyShlok.shlokText}
        
        अर्थ: ${dailyShlok.shlokMeaning}
        
        अध्याय ${dailyShlok.chapterNumber}, श्लोक ${dailyShlok.shlokNumber}
        
        #भगवद्गीता #आजकाश्लोक #श्रीमद्भगवद्गीता
    """.trimIndent()
    
    val intent = android.content.Intent(android.content.Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(android.content.Intent.EXTRA_TEXT, shareText)
    }
    
    context.startActivity(android.content.Intent.createChooser(intent, "श्लोक शेयर करें"))
}

// Preview Functions for Different Layout Variations

@Preview(showBackground = true, name = "Daily Shlok - Current Layout")
@Composable
fun DailyShlokScreenPreview() {
    ShreemadBhagwatGeetaTheme {
        Box(
            modifier = Modifier.fillMaxSize()
        ) {
            SacredBackground()
            
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
            ) {
                HeaderCard(
                    title = "आज का श्लोक",
                    subtitle = "भगवद्गीता से प्रेरित दैनिक ज्ञान"
                )
                
                // Current Layout - Aspect Ratio
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
                    shape = RoundedCornerShape(24.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(16f / 9f)
                            .clip(RoundedCornerShape(24.dp))
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.krishna_arjuna),
                            contentDescription = "Krishna and Arjuna",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                        
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    brush = Brush.verticalGradient(
                                        colors = listOf(
                                            Color.Transparent,
                                            Color.Black.copy(alpha = 0.1f)
                                        ),
                                        startY = 0f,
                                        endY = Float.POSITIVE_INFINITY
                                    )
                                )
                        )
                    }
                }
                
                // Sample content
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp)
                    ) {
                        Text(
                            text = "संस्कृत श्लोक",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color.Gray
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "धृतराष्ट्र उवाच | धर्मक्षेत्रे कुरुक्षेत्रे समवेता युयुत्सवः | मामकाः पाण्डवाश्चैव किमकुर्वत सञ्जय ||",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Medium,
                            lineHeight = 24.sp,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true, name = "Daily Shlok - Square Image")
@Composable
fun DailyShlokSquareImagePreview() {
    ShreemadBhagwatGeetaTheme {
        Box(
            modifier = Modifier.fillMaxSize()
        ) {
            SacredBackground()
            
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
            ) {
                HeaderCard(
                    title = "आज का श्लोक",
                    subtitle = "भगवद्गीता से प्रेरित दैनिक ज्ञान"
                )
                
                // Square Image Layout
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
                    shape = RoundedCornerShape(24.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(1f) // Square aspect ratio
                            .clip(RoundedCornerShape(24.dp))
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.krishna_arjuna),
                            contentDescription = "Krishna and Arjuna",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                        
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    brush = Brush.verticalGradient(
                                        colors = listOf(
                                            Color.Transparent,
                                            Color.Black.copy(alpha = 0.1f)
                                        )
                                    )
                                )
                        )
                    }
                }
                
                // Sample content
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp)
                    ) {
                        Text(
                            text = "संस्कृत श्लोक",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color.Gray
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "धृतराष्ट्र उवाच | धर्मक्षेत्रे कुरुक्षेत्रे समवेता युयुत्सवः | मामकाः पाण्डवाश्चैव किमकुर्वत सञ्जय ||",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Medium,
                            lineHeight = 24.sp,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true, name = "Daily Shlok - Wide Image")
@Composable
fun DailyShlokWideImagePreview() {
    ShreemadBhagwatGeetaTheme {
        Box(
            modifier = Modifier.fillMaxSize()
        ) {
            SacredBackground()
            
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
            ) {
                HeaderCard(
                    title = "आज का श्लोक",
                    subtitle = "भगवद्गीता से प्रेरित दैनिक ज्ञान"
                )
                
                // Wide Image Layout
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
                    shape = RoundedCornerShape(24.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(21f / 9f) // Wide aspect ratio
                            .clip(RoundedCornerShape(24.dp))
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.krishna_arjuna),
                            contentDescription = "Krishna and Arjuna",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                        
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    brush = Brush.verticalGradient(
                                        colors = listOf(
                                            Color.Transparent,
                                            Color.Black.copy(alpha = 0.1f)
                                        )
                                    )
                                )
                        )
                    }
                }
                
                // Sample content
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp)
                    ) {
                        Text(
                            text = "संस्कृत श्लोक",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color.Gray
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "धृतराष्ट्र उवाच | धर्मक्षेत्रे कुरुक्षेत्रे समवेता युयुत्सवः | मामकाः पाण्डवाश्चैव किमकुर्वत सञ्जय ||",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Medium,
                            lineHeight = 24.sp,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true, name = "Daily Shlok - Tall Image")
@Composable
fun DailyShlokTallImagePreview() {
    ShreemadBhagwatGeetaTheme {
        Box(
            modifier = Modifier.fillMaxSize()
        ) {
            SacredBackground()
            
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
            ) {
                HeaderCard(
                    title = "आज का श्लोक",
                    subtitle = "भगवद्गीता से प्रेरित दैनिक ज्ञान"
                )
                
                // Tall Image Layout
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
                    shape = RoundedCornerShape(24.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(9f / 16f) // Tall aspect ratio
                            .clip(RoundedCornerShape(24.dp))
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.krishna_arjuna),
                            contentDescription = "Krishna and Arjuna",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.FillWidth
                        )
                        
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    brush = Brush.verticalGradient(
                                        colors = listOf(
                                            Color.Transparent,
                                            Color.Black.copy(alpha = 0.1f)
                                        )
                                    )
                                )
                        )
                    }
                }
                
                // Sample content
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp)
                    ) {
                        Text(
                            text = "संस्कृत श्लोक",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color.Gray
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "धृतराष्ट्र उवाच | धर्मक्षेत्रे कुरुक्षेत्रे समवेता युयुत्सवः | मामकाः पाण्डवाश्चैव किमकुर्वत सञ्जय ||",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Medium,
                            lineHeight = 24.sp,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    }
} 