package com.vik.sbg.ui.components

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vik.sbg.ui.theme.PrimaryOrange
import com.vik.sbg.util.TTSAudioManager
import kotlinx.coroutines.delay

@Composable
fun TTSAudioPlayerCard(
    ttsAudioManager: TTSAudioManager,
    chapter: Int,
    shlokNumber: Int,
    shlokText: String,
    hindiText: String = "",
    practicalText: String = "",
    modifier: Modifier = Modifier
) {
    val isPlaying by ttsAudioManager.isPlaying.collectAsState()
    val isReady by ttsAudioManager.isReady.collectAsState()
    val currentLanguage by ttsAudioManager.currentLanguage.collectAsState()
    val availableLanguages by ttsAudioManager.availableLanguages.collectAsState()
    val currentAudioType by ttsAudioManager.currentAudioType.collectAsState()
    
    var showSettings by remember { mutableStateOf(false) }
    var showLanguageSelector by remember { mutableStateOf(false) }
    
    // Initialize content only once when the component is first created
    // This prevents audio from restarting on scroll
    LaunchedEffect(Unit) {
        ttsAudioManager.initializeContent(
            chapter, shlokNumber, shlokText, hindiText, practicalText
        )
    }
    
    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier.padding(20.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.VolumeUp,
                        contentDescription = "TTS Audio",
                        tint = if (isReady) PrimaryOrange else Color.Gray,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "श्लोक का पाठ (TTS)",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isReady) Color.DarkGray else Color.Gray
                    )
                }
                
                // Settings Button
                IconButton(
                    onClick = { showSettings = !showSettings }
                ) {
                    Icon(
                        imageVector = Icons.Default.Settings,
                        contentDescription = "TTS Settings",
                        tint = if (isReady) PrimaryOrange else Color.Gray,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
            
            // Language Info
            if (isReady) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "भाषा: ${getLanguageDisplayName(currentLanguage)}",
                        fontSize = 12.sp,
                        color = Color.Gray
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "•",
                        fontSize = 12.sp,
                        color = Color.Gray
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "${availableLanguages.size} भाषाएं उपलब्ध",
                        fontSize = 12.sp,
                        color = Color.Gray
                    )
                }
            }
            
            // Audio Type Selector
            if (isReady) {
                AudioTypeSelector(
                    ttsAudioManager = ttsAudioManager,
                    currentAudioType = currentAudioType,
                    hasHindiTranslation = hindiText.isNotEmpty(),
                    hasPracticalMeaning = practicalText.isNotEmpty()
                )
            }
            
            // Main Play/Pause Button
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp),
                horizontalArrangement = Arrangement.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .background(if (isReady) PrimaryOrange else Color.Gray)
                        .clickable(
                            enabled = isReady
                        ) {
                            if (isPlaying) {
                                ttsAudioManager.pauseAudio()
                            } else {
                                ttsAudioManager.playAudioType(currentAudioType)
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                        contentDescription = if (isPlaying) "Pause" else "Play",
                        tint = Color.White,
                        modifier = Modifier.size(32.dp)
                    )
                }
            }
            
            // Settings Panel
            AnimatedVisibility(
                visible = showSettings && isReady,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 16.dp)
                ) {
                    // Language Selection
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = Color(0xFFF8F9FA)
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "भाषा चुनें",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = Color.DarkGray
                                )
                                IconButton(
                                    onClick = { showLanguageSelector = !showLanguageSelector }
                                ) {
                                    Icon(
                                        imageVector = if (showLanguageSelector) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                        contentDescription = "Toggle Language Selector",
                                        tint = PrimaryOrange
                                    )
                                }
                            }
                            
                            AnimatedVisibility(
                                visible = showLanguageSelector,
                                enter = expandVertically() + fadeIn(),
                                exit = shrinkVertically() + fadeOut()
                            ) {
                                Column(
                                    modifier = Modifier.padding(top = 8.dp)
                                ) {
                                    availableLanguages.forEach { languageCode ->
                                        LanguageOption(
                                            languageCode = languageCode,
                                            isSelected = languageCode == currentLanguage,
                                            onLanguageSelected = {
                                                ttsAudioManager.setLanguage(languageCode)
                                                showLanguageSelector = false
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(12.dp))
                    
                    // Speed and Pitch Controls
                    SpeedAndPitchControls(ttsAudioManager)
                }
            }
            
            // Status Message
            if (!isReady) {
                AnimatedVisibility(
                    visible = true,
                    enter = expandVertically() + fadeIn(),
                    exit = shrinkVertically() + fadeOut()
                ) {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = Color(0xFFFFF3CD)
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Info,
                                contentDescription = "Info",
                                tint = Color(0xFF856404),
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = "TTS इनिशियलाइज़ हो रहा है...",
                                fontSize = 14.sp,
                                color = Color(0xFF856404),
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AudioTypeSelector(
    ttsAudioManager: TTSAudioManager,
    currentAudioType: TTSAudioManager.AudioType,
    hasHindiTranslation: Boolean,
    hasPracticalMeaning: Boolean
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 12.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFFF0F8FF)
        ),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = "ऑडियो प्रकार चुनें",
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = Color.DarkGray
            )
            
            Spacer(modifier = Modifier.height(12.dp))
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                // Sanskrit Button
                AudioTypeButton(
                    text = "संस्कृत",
                    isSelected = currentAudioType == TTSAudioManager.AudioType.SANSKRIT,
                    isEnabled = true,
                    onClick = { 
                        ttsAudioManager.playAudioType(TTSAudioManager.AudioType.SANSKRIT)
                    }
                )
                
                // Hindi Button
                AudioTypeButton(
                    text = "हिंदी",
                    isSelected = currentAudioType == TTSAudioManager.AudioType.HINDI,
                    isEnabled = hasHindiTranslation,
                    onClick = { 
                        ttsAudioManager.playAudioType(TTSAudioManager.AudioType.HINDI)
                    }
                )
                
                // Practical Button
                AudioTypeButton(
                    text = "व्यावहारिक",
                    isSelected = currentAudioType == TTSAudioManager.AudioType.PRACTICAL,
                    isEnabled = hasPracticalMeaning,
                    onClick = { 
                        ttsAudioManager.playAudioType(TTSAudioManager.AudioType.PRACTICAL)
                    }
                )
            }
        }
    }
}

@Composable
private fun AudioTypeButton(
    text: String,
    isSelected: Boolean,
    isEnabled: Boolean,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        enabled = isEnabled,
        colors = ButtonDefaults.buttonColors(
            containerColor = if (isSelected) PrimaryOrange else Color.LightGray,
            disabledContainerColor = Color.LightGray.copy(alpha = 0.5f)
        ),
        shape = RoundedCornerShape(8.dp),
        modifier = Modifier.padding(horizontal = 4.dp)
    ) {
        Text(
            text = text,
            fontSize = 12.sp,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
            color = if (isEnabled) Color.White else Color.Gray
        )
    }
}

@Composable
private fun LanguageOption(
    languageCode: String,
    isSelected: Boolean,
    onLanguageSelected: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onLanguageSelected() }
            .padding(vertical = 8.dp, horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        RadioButton(
            selected = isSelected,
            onClick = onLanguageSelected,
            colors = RadioButtonDefaults.colors(
                selectedColor = PrimaryOrange
            )
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = getLanguageDisplayName(languageCode),
            fontSize = 14.sp,
            color = if (isSelected) PrimaryOrange else Color.DarkGray,
            fontWeight = if (isSelected) FontWeight.Medium else FontWeight.Normal
        )
    }
}

@Composable
private fun SpeedAndPitchControls(ttsAudioManager: TTSAudioManager) {
    var speechRate by remember { mutableStateOf(0.7f) }
    var pitch by remember { mutableStateOf(1.0f) }
    
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFFF8F9FA)
        ),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = "गति और स्वर नियंत्रण",
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = Color.DarkGray
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Speech Rate Control
            Text(
                text = "बोलने की गति: ${String.format("%.1f", speechRate)}x",
                fontSize = 12.sp,
                color = Color.Gray
            )
            Slider(
                value = speechRate,
                onValueChange = { 
                    speechRate = it
                    ttsAudioManager.setSpeechRate(it)
                },
                valueRange = 0.5f..2.0f,
                steps = 14,
                colors = SliderDefaults.colors(
                    thumbColor = PrimaryOrange,
                    activeTrackColor = PrimaryOrange,
                    inactiveTrackColor = Color.LightGray
                )
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Pitch Control
            Text(
                text = "स्वर की ऊंचाई: ${String.format("%.1f", pitch)}x",
                fontSize = 12.sp,
                color = Color.Gray
            )
            Slider(
                value = pitch,
                onValueChange = { 
                    pitch = it
                    ttsAudioManager.setPitch(it)
                },
                valueRange = 0.5f..2.0f,
                steps = 14,
                colors = SliderDefaults.colors(
                    thumbColor = PrimaryOrange,
                    activeTrackColor = PrimaryOrange,
                    inactiveTrackColor = Color.LightGray
                )
            )
        }
    }
}

private fun getLanguageDisplayName(languageCode: String): String {
    return when (languageCode) {
        "sa-IN" -> "संस्कृत (भारत)"
        "hi-IN" -> "हिंदी (भारत)"
        "en-US" -> "English (US)"
        "en-IN" -> "English (India)"
        "bn-IN" -> "বাংলা (ভারত)"
        "gu-IN" -> "ગુજરાતી (ભારત)"
        "kn-IN" -> "ಕನ್ನಡ (ಭಾರತ)"
        "ml-IN" -> "മലയാളം (ഇന്ത്യ)"
        "mr-IN" -> "मराठी (भारत)"
        "pa-IN" -> "ਪੰਜਾਬੀ (ਭਾਰਤ)"
        "ta-IN" -> "தமிழ் (இந்தியா)"
        "te-IN" -> "తెలుగు (భారతదేశం)"
        else -> languageCode
    }
}

@Composable
fun TTSControlsRow(
    ttsAudioManager: TTSAudioManager,
    chapter: Int,
    shlokNumber: Int,
    shlokText: String,
    hindiText: String = "",
    practicalText: String = "",
    modifier: Modifier = Modifier
) {
    val isPlaying by ttsAudioManager.isPlaying.collectAsState()
    val isReady by ttsAudioManager.isReady.collectAsState()
    val currentAudioType by ttsAudioManager.currentAudioType.collectAsState()
    
    // Initialize content only once
    LaunchedEffect(Unit) {
        ttsAudioManager.initializeContent(
            chapter, shlokNumber, shlokText, hindiText, practicalText
        )
    }
    
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Previous Button
        IconButton(
            onClick = { /* Navigate to previous shlok */ },
            enabled = isReady
        ) {
            Icon(
                imageVector = Icons.Default.SkipPrevious,
                contentDescription = "Previous",
                tint = if (isReady) PrimaryOrange else Color.Gray,
                modifier = Modifier.size(32.dp)
            )
        }
        
        // Play/Pause Button
        Box(
            modifier = Modifier
                .size(64.dp)
                .clip(CircleShape)
                .background(if (isReady) PrimaryOrange else Color.Gray)
                .clickable(
                    enabled = isReady
                ) {
                    if (isPlaying) {
                        ttsAudioManager.pauseAudio()
                    } else {
                        ttsAudioManager.playAudioType(currentAudioType)
                    }
                },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                contentDescription = if (isPlaying) "Pause" else "Play",
                tint = Color.White,
                modifier = Modifier.size(32.dp)
            )
        }
        
        // Next Button
        IconButton(
            onClick = { /* Navigate to next shlok */ },
            enabled = isReady
        ) {
            Icon(
                imageVector = Icons.Default.SkipNext,
                contentDescription = "Next",
                tint = if (isReady) PrimaryOrange else Color.Gray,
                modifier = Modifier.size(32.dp)
            )
        }
    }
} 