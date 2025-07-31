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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.foundation.Image
import com.vik.sbg.ui.theme.PrimaryOrange
import com.vik.sbg.R
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@Composable
fun DailyShlokScreen(
    viewModel: DailyShlokViewModel = hiltViewModel(),
    onShlokClick: (chapter: Int, shlok: Int) -> Unit
) {
    val dailyShlokState by viewModel.dailyShlokState.collectAsState()
    val context = LocalContext.current
    
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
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
                    text = "आज का श्लोक",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = getTodayDate(),
                    fontSize = 16.sp,
                    color = Color.White.copy(alpha = 0.9f)
                )
                Text(
                    text = "भगवद्गीता से प्रेरित दैनिक ज्ञान",
                    fontSize = 14.sp,
                    color = Color.White.copy(alpha = 0.8f),
                    textAlign = TextAlign.Center
                )
            }
        }
        
        // Daily Shlok Content
        if (dailyShlokState.isLoading) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = PrimaryOrange)
            }
        } else if (dailyShlokState.error != null) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "त्रुटि",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color.Red
                    )
                    Text(
                        text = dailyShlokState.error ?: "अज्ञात त्रुटि",
                        fontSize = 14.sp,
                        color = Color.Gray,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
        } else {
            dailyShlokState.dailyShlok?.let { dailyShlok ->
                // Krishna and Arjuna Image
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(200.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.krishna_arjuna),
                            contentDescription = "Krishna and Arjuna",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                        // Overlay for better text readability
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Color.Black.copy(alpha = 0.3f))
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
                    Button(
                        onClick = {
                            if (dailyShlokState.isFavorite) {
                                viewModel.removeFromFavorites(dailyShlok.chapterNumber, dailyShlok.shlokNumber)
                            } else {
                                viewModel.addToFavorites(dailyShlok)
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (dailyShlokState.isFavorite) Color.Red else PrimaryOrange
                        ),
                        shape = RoundedCornerShape(25.dp)
                    ) {
                        Icon(
                            imageVector = if (dailyShlokState.isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                            contentDescription = "Favorite",
                            tint = Color.White
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (dailyShlokState.isFavorite) "पसंदीदा से हटाएं" else "पसंदीदा में जोड़ें",
                            color = Color.White
                        )
                    }
                    
                    // Share Button
                    Button(
                        onClick = {
                            shareDailyShlok(context, dailyShlok)
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color.Green
                        ),
                        shape = RoundedCornerShape(25.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Share,
                            contentDescription = "Share",
                            tint = Color.White
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "शेयर करें",
                            color = Color.White
                        )
                    }
                }
                
                // View Full Shlok Button
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                        .clickable { onShlokClick(dailyShlok.chapterNumber, dailyShlok.shlokNumber) },
                    colors = CardDefaults.cardColors(
                        containerColor = PrimaryOrange.copy(alpha = 0.1f)
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = "पूरा श्लोक देखें",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium,
                        color = PrimaryOrange,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
        }
        
        // Add bottom padding to prevent overlap with bottom navigation
        Spacer(modifier = Modifier.height(100.dp))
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