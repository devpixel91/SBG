package com.vik.sbg.presentation.shlokdetails

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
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
import com.vik.sbg.ui.theme.PrimaryOrange
import com.vik.sbg.ui.components.PracticalMeaningCard
import com.vik.sbg.ui.components.AudioPlayerCard
import com.vik.sbg.ui.components.TTSAudioPlayerCard
import com.vik.sbg.util.AudioManager
import javax.inject.Inject
import androidx.compose.ui.tooling.preview.Preview
import com.vik.sbg.ui.theme.ShreemadBhagwatGeetaTheme

@Composable
fun ShlokDetailScreen(
    chapter: Int,
    shlokNumber: Int,
    viewModel: ShlokDetailViewModel
) {
    val shlok by viewModel.shlok.collectAsState()
    val isFavorite by viewModel.isFavorite.collectAsState()
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        viewModel.fetchShlokDetail(chapter, shlokNumber)
        viewModel.checkIfFavorite(chapter, shlokNumber)
    }
    
    LaunchedEffect(chapter, shlokNumber) {
        // Record shlok read when shlok data is loaded (only once per shlok)
        shlok?.let {
            viewModel.recordShlokRead()
        }
    }
    
    // Record reading time after user spends some time on the screen
    LaunchedEffect(Unit) {
        kotlinx.coroutines.delay(10000) // Wait 30 seconds before recording reading time
        viewModel.recordReadingTime()
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        shlok?.let { shlokData ->
            // Header
            item {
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
                        Text(
                            text = "अध्याय $chapter, श्लोक ${shlokData.number}",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Text(
                            text = getChapterTitle(chapter),
                            fontSize = 16.sp,
                            color = Color.White.copy(alpha = 0.9f)
                        )
                    }
                }
            }

            // Shlok Text
            item {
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
                            text = shlokData.text,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Medium,
                            lineHeight = 24.sp,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }

            // Meaning
            item {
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
                            text = shlokData.meaning,
                            fontSize = 15.sp,
                            lineHeight = 22.sp,
                            textAlign = TextAlign.Justify
                        )
                    }
                }
            }

            // TTS Audio Player Section (Primary)
            item {
                // Combine practical meaning with life lessons and examples for comprehensive audio
                // Build text in a more natural, conversational way without headings
                val comprehensivePracticalText = buildString {
                    if (shlokData.practicalMeaning.isNotEmpty()) {
                        append(shlokData.practicalMeaning)
                    }
                    if (shlokData.examples.isNotEmpty()) {
                        if (isNotEmpty()) append(" ")
                        append(shlokData.examples)
                    }
                    if (shlokData.lifeLessons.isNotEmpty()) {
                        if (isNotEmpty()) append(" ")
                        append(shlokData.lifeLessons)
                    }
                }
                
                TTSAudioPlayerCard(
                    ttsAudioManager = viewModel.ttsAudioManager,
                    chapter = chapter,
                    shlokNumber = shlokData.number,
                    shlokText = shlokData.text,
                    hindiText = shlokData.meaning,
                    practicalText = comprehensivePracticalText
                )
            }

            // Practical Meaning Section
            if (shlokData.practicalMeaning.isNotEmpty()) {
                item {
                    PracticalMeaningCard(
                        practicalMeaning = shlokData.practicalMeaning,
                        examples = shlokData.examples,
                        lifeLessons = shlokData.lifeLessons
                    )
                }
            }

            // Action Buttons
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    // Favorite Button
                    Button(
                        onClick = {
                            if (isFavorite) {
                                viewModel.removeFromFavorites(chapter, shlokNumber)
                            } else {
                                viewModel.addToFavorites(chapter, shlokNumber, shlokData)
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isFavorite) Color.Red else PrimaryOrange
                        ),
                        shape = RoundedCornerShape(25.dp)
                    ) {
                        Icon(
                            imageVector = if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                            contentDescription = "Favorite",
                            tint = Color.White
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (isFavorite) "पसंदीदा से हटाएं" else "पसंदीदा में जोड़ें",
                            color = Color.White
                        )
                    }

                    // Share Button
                    Button(
                        onClick = {
                            shareShlok(context, chapter, shlokNumber, shlokData)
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
            }
        } ?: run {
            item {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = PrimaryOrange)
                }
            }
        }
    }
}

@Preview(showBackground = true, name = "Shlok Detail - Preview")
@Composable
fun ShlokDetailScreenPreview() {
    ShreemadBhagwatGeetaTheme {
        // Static preview of core cards without VM
        LazyColumn(modifier = Modifier.fillMaxSize()) {
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    colors = CardDefaults.cardColors(containerColor = PrimaryOrange)
                ) {
                    Column(modifier = Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(text = "अध्याय 1, श्लोक 1", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                        Text(text = "अर्जुन विषाद योग", color = Color.White.copy(alpha = 0.9f))
                    }
                }
            }
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Text(text = "संस्कृत श्लोक", color = Color.Gray)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(text = "धर्मक्षेत्रे कुरुक्षेत्रे...", textAlign = TextAlign.Center)
                    }
                }
            }
        }
    }
}

private fun getChapterTitle(chapter: Int): String {
    return when (chapter) {
        1 -> "अर्जुन विषाद योग"
        2 -> "सांख्य योग"
        3 -> "कर्म योग"
        4 -> "ज्ञान कर्म संन्यास योग"
        5 -> "कर्म संन्यास योग"
        6 -> "आत्म संयम योग"
        7 -> "ज्ञान विज्ञान योग"
        8 -> "अक्षर ब्रह्म योग"
        9 -> "राज विद्या राज गुह्य योग"
        10 -> "विभूति योग"
        11 -> "विश्वरूप दर्शन योग"
        12 -> "भक्ति योग"
        13 -> "क्षेत्र क्षेत्रज्ञ विभाग योग"
        14 -> "गुण त्रय विभाग योग"
        15 -> "पुरुषोत्तम योग"
        16 -> "दैवासुर सम्पद्विभाग योग"
        17 -> "श्रद्धात्रय विभाग योग"
        18 -> "मोक्ष संन्यास योग"
        else -> "अध्याय $chapter"
    }
}

private fun shareShlok(
    context: android.content.Context,
    chapter: Int,
    shlokNumber: Int,
    shlok: com.vik.sbg.domain.model.Shlok
) {
    val shareText = """
        ${getChapterTitle(chapter)} - श्लोक $shlokNumber
        
        ${shlok.text}
        
        अर्थ: ${shlok.meaning}
        
        #भगवद्गीता #श्रीमद्भगवद्गीता
    """.trimIndent()

    val intent = android.content.Intent(android.content.Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(android.content.Intent.EXTRA_TEXT, shareText)
    }

    context.startActivity(android.content.Intent.createChooser(intent, "श्लोक शेयर करें"))
}
