package com.vik.sbg.ui.components

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vik.sbg.ui.theme.*

@Composable
fun EnhancedLoadingScreen(
    message: String = "लोड हो रहा है...",
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // Animated loading indicator
        val infiniteTransition = rememberInfiniteTransition(label = "loading")
        val rotation by infiniteTransition.animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(
                animation = tween(2000, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "rotation"
        )
        
        Card(
            colors = CardDefaults.cardColors(
                containerColor = PrimaryOrange.copy(alpha = 0.1f)
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
            shape = MaterialTheme.shapes.large
        ) {
            Column(
                modifier = Modifier.padding(32.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    imageVector = Icons.Default.AutoAwesome,
                    contentDescription = "Loading",
                    tint = PrimaryOrange,
                    modifier = Modifier.size(48.dp)
                )
                
                Spacer(modifier = Modifier.height(16.dp))
                
                CircularProgressIndicator(
                    color = PrimaryOrange,
                    modifier = Modifier.size(40.dp)
                )
                
                Spacer(modifier = Modifier.height(16.dp))
                
                Text(
                    text = message,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium,
                    color = DarkBrown,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
fun EnhancedEmptyState(
    icon: @Composable () -> Unit,
    title: String,
    message: String,
    actionText: String? = null,
    onAction: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Card(
            colors = CardDefaults.cardColors(
                containerColor = Color.White.copy(alpha = 0.9f)
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
            shape = MaterialTheme.shapes.large
        ) {
            Column(
                modifier = Modifier.padding(32.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Animated icon
                var isVisible by remember { mutableStateOf(false) }
                LaunchedEffect(Unit) {
                    isVisible = true
                }
                
                AnimatedVisibility(
                    visible = isVisible,
                    enter = scaleIn(
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioMediumBouncy,
                            stiffness = Spring.StiffnessLow
                        )
                    ) + fadeIn()
                ) {
                    icon()
                }
                
                Spacer(modifier = Modifier.height(24.dp))
                
                Text(
                    text = title,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = DarkBrown,
                    textAlign = TextAlign.Center
                )
                
                Spacer(modifier = Modifier.height(8.dp))
                
                Text(
                    text = message,
                    fontSize = 14.sp,
                    color = Color.Gray,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
                
                if (actionText != null && onAction != null) {
                    Spacer(modifier = Modifier.height(24.dp))
                    
                    Button(
                        onClick = onAction,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = PrimaryOrange
                        ),
                        shape = MaterialTheme.shapes.medium
                    ) {
                        Text(
                            text = actionText,
                            color = Color.White,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun NoFavoritesEmptyState(
    onExploreClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    EnhancedEmptyState(
        icon = {
            Icon(
                imageVector = Icons.Default.Favorite,
                contentDescription = "No Favorites",
                tint = Color.Gray,
                modifier = Modifier.size(64.dp)
            )
        },
        title = "कोई पसंदीदा श्लोक नहीं",
        message = "अभी तक आपने कोई श्लोक पसंदीदा नहीं किया है। श्लोक को पसंदीदा बनाने के लिए हृदय आइकन पर टैप करें।",
        actionText = "अध्याय देखें",
        onAction = onExploreClick,
        modifier = modifier
    )
}

@Composable
fun NoSearchResultsEmptyState(
    searchQuery: String,
    modifier: Modifier = Modifier
) {
    EnhancedEmptyState(
        icon = {
            Icon(
                imageVector = Icons.Default.Search,
                contentDescription = "No Results",
                tint = Color.Gray,
                modifier = Modifier.size(64.dp)
            )
        },
        title = "कोई परिणाम नहीं मिला",
        message = "'$searchQuery' के लिए कोई परिणाम नहीं मिला। कृपया अलग कीवर्ड आज़माएं।",
        modifier = modifier
    )
}

@Composable
fun ErrorState(
    message: String,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    EnhancedEmptyState(
        icon = {
            Icon(
                imageVector = Icons.Default.Error,
                contentDescription = "Error",
                tint = Color.Red,
                modifier = Modifier.size(64.dp)
            )
        },
        title = "कुछ गलत हो गया",
        message = message,
        actionText = "पुनः प्रयास करें",
        onAction = onRetry,
        modifier = modifier
    )
} 