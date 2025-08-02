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
import com.vik.sbg.util.AudioManager
import kotlinx.coroutines.delay

@Composable
fun AudioPlayerCard(
    audioManager: AudioManager,
    chapter: Int,
    shlokNumber: Int,
    modifier: Modifier = Modifier
) {
    var isPlaying by remember { mutableStateOf(false) }
    var currentPosition by remember { mutableStateOf(0L) }
    var duration by remember { mutableStateOf(0L) }
    var showPlayer by remember { mutableStateOf(false) }
    var isAudioAvailable by remember { mutableStateOf(false) }
    
    // Check if audio is available for this shlok
    LaunchedEffect(chapter, shlokNumber) {
        isAudioAvailable = audioManager.isAudioAvailable(chapter, shlokNumber)
    }
    
    // Update player state
    LaunchedEffect(Unit) {
        while (true) {
            if (audioManager.isCurrentlyPlaying()) {
                currentPosition = audioManager.getCurrentPosition()
                duration = audioManager.getDuration()
            }
            delay(100)
        }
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
                        contentDescription = "Audio",
                        tint = if (isAudioAvailable) PrimaryOrange else Color.Gray,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "श्लोक का पाठ",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isAudioAvailable) Color.DarkGray else Color.Gray
                    )
                }
                
                // Play/Pause Button or Coming Soon
                if (isAudioAvailable) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(PrimaryOrange)
                            .clickable {
                                if (audioManager.isCurrentlyPlaying()) {
                                    audioManager.pauseAudio()
                                    isPlaying = false
                                } else {
                                    audioManager.playShlokAudio(chapter, shlokNumber)
                                    isPlaying = true
                                    showPlayer = true
                                }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                            contentDescription = if (isPlaying) "Pause" else "Play",
                            tint = Color.White,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                } else {
                    // Coming Soon Button
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(Color.Gray)
                            .clickable { /* Show coming soon message */ },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = "Coming Soon",
                            tint = Color.White,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
            }
            
            // Coming Soon Message
            if (!isAudioAvailable) {
                AnimatedVisibility(
                    visible = true,
                    enter = expandVertically() + fadeIn(),
                    exit = shrinkVertically() + fadeOut()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 16.dp)
                    ) {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(
                                containerColor = Color(0xFFF0F0F0)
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
                                    tint = Color.Blue,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(
                                    text = "ऑडियो जल्द ही उपलब्ध होगा",
                                    fontSize = 14.sp,
                                    color = Color.DarkGray,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }
                }
            }
            
            // Progress Bar (shown when playing)
            AnimatedVisibility(
                visible = showPlayer && isPlaying && isAudioAvailable,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 16.dp)
                ) {
                    // Progress Slider
                    Slider(
                        value = if (duration > 0) currentPosition.toFloat() / duration.toFloat() else 0f,
                        onValueChange = { progress ->
                            val newPosition = (progress * duration).toLong()
                            audioManager.seekTo(newPosition)
                        },
                        colors = SliderDefaults.colors(
                            thumbColor = PrimaryOrange,
                            activeTrackColor = PrimaryOrange,
                            inactiveTrackColor = Color.LightGray
                        )
                    )
                    
                    // Time Display
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = formatTime(currentPosition),
                            fontSize = 12.sp,
                            color = Color.Gray
                        )
                        Text(
                            text = formatTime(duration),
                            fontSize = 12.sp,
                            color = Color.Gray
                        )
                    }
                    
                    // Control Buttons
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Speed Control
                        SpeedControlButton(audioManager)
                        
                        // Stop Button
                        IconButton(
                            onClick = {
                                audioManager.stopAudio()
                                isPlaying = false
                                showPlayer = false
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Default.Stop,
                                contentDescription = "Stop",
                                tint = Color.Red,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SpeedControlButton(audioManager: AudioManager) {
    var currentSpeed by remember { mutableStateOf(1.0f) }
    val speeds = listOf(0.5f, 0.75f, 1.0f, 1.25f, 1.5f, 2.0f)
    var showSpeedOptions by remember { mutableStateOf(false) }
    
    Box {
        IconButton(
            onClick = { showSpeedOptions = !showSpeedOptions }
        ) {
            Text(
                text = "${currentSpeed}x",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = PrimaryOrange
            )
        }
        
        DropdownMenu(
            expanded = showSpeedOptions,
            onDismissRequest = { showSpeedOptions = false }
        ) {
            speeds.forEach { speed ->
                DropdownMenuItem(
                    text = { Text("${speed}x") },
                    onClick = {
                        currentSpeed = speed
                        audioManager.setPlaybackSpeed(speed)
                        showSpeedOptions = false
                    }
                )
            }
        }
    }
}

private fun formatTime(timeMs: Long): String {
    val totalSeconds = timeMs / 1000
    val minutes = totalSeconds / 60
    val seconds = totalSeconds % 60
    return String.format("%02d:%02d", minutes, seconds)
}

@Composable
fun AudioControlsRow(
    audioManager: AudioManager,
    chapter: Int,
    shlokNumber: Int,
    modifier: Modifier = Modifier
) {
    var isPlaying by remember { mutableStateOf(false) }
    var isAudioAvailable by remember { mutableStateOf(false) }
    
    // Check if audio is available for this shlok
    LaunchedEffect(chapter, shlokNumber) {
        isAudioAvailable = audioManager.isAudioAvailable(chapter, shlokNumber)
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
            onClick = { /* Navigate to previous shlok */ }
        ) {
            Icon(
                imageVector = Icons.Default.SkipPrevious,
                contentDescription = "Previous",
                tint = if (isAudioAvailable) PrimaryOrange else Color.Gray,
                modifier = Modifier.size(32.dp)
            )
        }
        
        // Play/Pause Button or Coming Soon
        if (isAudioAvailable) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape)
                    .background(PrimaryOrange)
                    .clickable {
                        if (audioManager.isCurrentlyPlaying()) {
                            audioManager.pauseAudio()
                            isPlaying = false
                        } else {
                            audioManager.playShlokAudio(chapter, shlokNumber)
                            isPlaying = true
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
        } else {
            // Coming Soon Button
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape)
                    .background(Color.Gray)
                    .clickable { /* Show coming soon message */ },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Info,
                    contentDescription = "Coming Soon",
                    tint = Color.White,
                    modifier = Modifier.size(32.dp)
                )
            }
        }
        
        // Next Button
        IconButton(
            onClick = { /* Navigate to next shlok */ }
        ) {
            Icon(
                imageVector = Icons.Default.SkipNext,
                contentDescription = "Next",
                tint = if (isAudioAvailable) PrimaryOrange else Color.Gray,
                modifier = Modifier.size(32.dp)
            )
        }
    }
} 