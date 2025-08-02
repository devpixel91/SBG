package com.vik.sbg.presentation.splash

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.vik.sbg.R
import com.vik.sbg.ui.theme.PrimaryOrange
import com.vik.sbg.ui.theme.ShreemadBhagwatGeetaTheme
import com.vik.sbg.util.AuthManager
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(
    onSplashComplete: (Boolean) -> Unit,
    viewModel: SplashViewModel = hiltViewModel()
) {
    var startAnimation by remember { mutableStateOf(false) }
    var showText by remember { mutableStateOf(false) }
    var showSubtitle by remember { mutableStateOf(false) }
    
    val context = LocalContext.current
    val isLoggedIn by viewModel.isLoggedIn.collectAsState()
    
    // Animation values
    val imageScale by animateFloatAsState(
        targetValue = if (startAnimation) 1f else 0.5f,
        animationSpec = tween(durationMillis = 1500, easing = EaseOutBack),
        label = "imageScale"
    )
    
    val imageAlpha by animateFloatAsState(
        targetValue = if (startAnimation) 1f else 0f,
        animationSpec = tween(durationMillis = 1000),
        label = "imageAlpha"
    )
    
    val textScale by animateFloatAsState(
        targetValue = if (showText) 1f else 0.3f,
        animationSpec = tween(durationMillis = 800, easing = EaseOutBack),
        label = "textScale"
    )
    
    val textAlpha by animateFloatAsState(
        targetValue = if (showText) 1f else 0f,
        animationSpec = tween(durationMillis = 600),
        label = "textAlpha"
    )
    
    val subtitleAlpha by animateFloatAsState(
        targetValue = if (showSubtitle) 1f else 0f,
        animationSpec = tween(durationMillis = 800),
        label = "subtitleAlpha"
    )
    
    // Infinite rotation animation for decorative elements
    val infiniteTransition = rememberInfiniteTransition(label = "infinite")
    val rotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(20000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "rotation"
    )
    
    // Pulse animation
    val pulse by infiniteTransition.animateFloat(
        initialValue = 0.8f,
        targetValue = 1.2f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = EaseInOut),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )
    
    LaunchedEffect(Unit) {
        // Check authentication status
        viewModel.checkLoginStatus()
        
        delay(500)
        startAnimation = true
        delay(1000)
        showText = true
        delay(800)
        showSubtitle = true
        delay(1000)
        
        // Complete splash and pass authentication status
        onSplashComplete(isLoggedIn)
    }
    
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = androidx.compose.ui.graphics.Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF1A1A1A),
                        Color(0xFF2D1B1B),
                        Color(0xFF1A1A1A)
                    )
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        // Decorative background elements
        Box(
            modifier = Modifier
                .size(300.dp)
                .graphicsLayer {
                    rotationZ = rotation
                }
                .alpha(0.1f)
        ) {
            // Decorative circles
            repeat(8) { index ->
                val angle = (index * 45f) * (Math.PI / 180f)
                val radius = 120f
                val x = (radius * kotlin.math.cos(angle)).toFloat()
                val y = (radius * kotlin.math.sin(angle)).toFloat()
                
                Box(
                    modifier = Modifier
                        .size(20.dp)
                        .graphicsLayer {
                            translationX = x
                            translationY = y
                        }
                        .background(
                            color = PrimaryOrange.copy(alpha = 0.3f),
                            shape = androidx.compose.foundation.shape.CircleShape
                        )
                )
            }
        }
        
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Main Image - Complete Image with Rounded Corners (No Animation)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .aspectRatio(16f / 9f) // Maintain proper aspect ratio
                    .alpha(imageAlpha)
                    .clip(RoundedCornerShape(24.dp))
                    .background(Color(0xFFF5F5DC)), // Light beige background
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = R.drawable.krishna_arjuna),
                    contentDescription = "Krishna and Arjuna",
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(20.dp), // Add padding to show complete image
                    contentScale = ContentScale.Fit // Show complete image without cropping
                )
                
                // Subtle overlay for better text readability
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            brush = androidx.compose.ui.graphics.Brush.verticalGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    Color.Black.copy(alpha = 0.05f)
                                )
                            )
                        )
                )
            }
            
            Spacer(modifier = Modifier.height(40.dp))
            
            // Main Title
            Text(
                text = "श्रीमद् भगवद् गीता",
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .scale(textScale)
                    .alpha(textAlpha)
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Subtitle
            AnimatedVisibility(
                visible = showSubtitle,
                enter = fadeIn(animationSpec = tween(800)) + slideInVertically(
                    animationSpec = tween(800),
                    initialOffsetY = { it / 2 }
                )
            ) {
                Text(
                    text = "Shreemad Bhagwat Geeta",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Medium,
                    color = PrimaryOrange,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.alpha(subtitleAlpha)
                )
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            
            // Additional subtitle
            AnimatedVisibility(
                visible = showSubtitle,
                enter = fadeIn(animationSpec = tween(800, delayMillis = 200)) + slideInVertically(
                    animationSpec = tween(800, delayMillis = 200),
                    initialOffsetY = { it / 2 }
                )
            ) {
                Text(
                    text = "The Song of the Lord",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Normal,
                    color = Color.White.copy(alpha = 0.7f),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.alpha(subtitleAlpha)
                )
            }
        }
        
        // Bottom decorative element
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 60.dp)
                .size(100.dp)
                .graphicsLayer {
                    rotationZ = -rotation * 0.5f
                }
                .alpha(0.2f)
        ) {
            // Om symbol or decorative element
            Box(
                modifier = Modifier
                    .size(60.dp)
                    .background(
                        color = PrimaryOrange.copy(alpha = 0.3f),
                        shape = androidx.compose.foundation.shape.CircleShape
                    )
            )
        }
    }
}

// Preview Functions for Different Layout Variations

@Preview(showBackground = true, name = "Splash - Current Layout")
@Composable
fun SplashScreenPreview() {
    ShreemadBhagwatGeetaTheme {
        SplashScreen(onSplashComplete = {})
    }
}

@Preview(showBackground = true, name = "Splash - Square Image")
@Composable
fun SplashScreenSquareImagePreview() {
    ShreemadBhagwatGeetaTheme {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    brush = androidx.compose.ui.graphics.Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFF1A1A1A),
                            Color(0xFF2D1B1B),
                            Color(0xFF1A1A1A)
                        )
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                // Square Image Layout
                Box(
                    modifier = Modifier
                        .size(250.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .background(Color.Black.copy(alpha = 0.1f)),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.krishna_arjuna),
                        contentDescription = "Krishna and Arjuna",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                }
                
                Spacer(modifier = Modifier.height(40.dp))
                
                Text(
                    text = "श्रीमद् भगवद् गीता",
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Preview(showBackground = true, name = "Splash - Wide Image")
@Composable
fun SplashScreenWideImagePreview() {
    ShreemadBhagwatGeetaTheme {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    brush = androidx.compose.ui.graphics.Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFF1A1A1A),
                            Color(0xFF2D1B1B),
                            Color(0xFF1A1A1A)
                        )
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                // Wide Image Layout
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp)
                        .padding(horizontal = 20.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .background(Color.Black.copy(alpha = 0.1f)),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.krishna_arjuna),
                        contentDescription = "Krishna and Arjuna",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                }
                
                Spacer(modifier = Modifier.height(40.dp))
                
                Text(
                    text = "श्रीमद् भगवद् गीता",
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Preview(showBackground = true, name = "Splash - Tall Image")
@Composable
fun SplashScreenTallImagePreview() {
    ShreemadBhagwatGeetaTheme {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    brush = androidx.compose.ui.graphics.Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFF1A1A1A),
                            Color(0xFF2D1B1B),
                            Color(0xFF1A1A1A)
                        )
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                // Tall Image Layout
                Box(
                    modifier = Modifier
                        .width(200.dp)
                        .height(300.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .background(Color.Black.copy(alpha = 0.1f)),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.krishna_arjuna),
                        contentDescription = "Krishna and Arjuna",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                }
                
                Spacer(modifier = Modifier.height(40.dp))
                
                Text(
                    text = "श्रीमद् भगवद् गीता",
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
} 