package com.vik.sbg.presentation.login

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.vik.sbg.ui.components.ParchmentBackground
import com.vik.sbg.ui.theme.PrimaryOrange
import com.vik.sbg.util.AuthManager
import androidx.compose.ui.tooling.preview.Preview
import com.vik.sbg.ui.theme.ShreemadBhagwatGeetaTheme

@Composable
fun LoginScreen(
    viewModel: LoginViewModel = hiltViewModel(),
    onLoginSuccess: () -> Unit
) {
    val context = LocalContext.current
    val authState by viewModel.authState.collectAsState()
    val isLoggedIn by viewModel.isLoggedIn.collectAsState()
    
    // Handle login success
    LaunchedEffect(isLoggedIn) {
        if (isLoggedIn) {
            onLoginSuccess()
        }
    }
    
    // Google Sign-In launcher
    val googleSignInLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        viewModel.handleSignInResult(result.data)
    }
    
    Box(modifier = Modifier.fillMaxSize()) {
        // Beautiful background
        ParchmentBackground()
        
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // App Logo/Icon
            Box(
                modifier = Modifier
                    .size(120.dp)
                    .background(
                        color = PrimaryOrange.copy(alpha = 0.1f),
                        shape = RoundedCornerShape(60.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.AutoStories,
                    contentDescription = "Bhagavad Gita",
                    tint = PrimaryOrange,
                    modifier = Modifier.size(60.dp)
                )
            }
            
            Spacer(modifier = Modifier.height(32.dp))
            
            // Welcome Text
            Text(
                text = "श्रीमद् भगवद् गीता",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = Color.DarkGray,
                textAlign = TextAlign.Center
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Text(
                text = "Welcome to the Divine Wisdom",
                fontSize = 16.sp,
                color = Color.Gray,
                textAlign = TextAlign.Center
            )
            
            Spacer(modifier = Modifier.height(48.dp))
            
            // Features List
            Column(
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                FeatureItem(
                    icon = Icons.Default.Book,
                    text = "Complete 18 Chapters"
                )
                FeatureItem(
                    icon = Icons.Default.Headphones,
                    text = "Audio Recitations"
                )
                FeatureItem(
                    icon = Icons.Default.Star,
                    text = "Daily Shlok Wisdom"
                )
                FeatureItem(
                    icon = Icons.Default.Favorite,
                    text = "Save Favorites"
                )
            }
            
            Spacer(modifier = Modifier.height(48.dp))
            
            // Google Sign-In Button
            Button(
                onClick = {
                    googleSignInLauncher.launch(viewModel.getSignInIntent())
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.White
                ),
                shape = RoundedCornerShape(16.dp),
                enabled = authState !is AuthManager.AuthState.Loading
            ) {
                if (authState is AuthManager.AuthState.Loading) {
                    CircularProgressIndicator(
                        color = PrimaryOrange,
                        modifier = Modifier.size(24.dp)
                    )
                } else {
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Login,
                            contentDescription = "Google Sign-In",
                            tint = PrimaryOrange,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = "Continue with Google",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Medium,
                            color = PrimaryOrange
                        )
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Terms and Privacy
            Text(
                text = "By continuing, you agree to our Terms of Service and Privacy Policy",
                fontSize = 12.sp,
                color = Color.Gray,
                textAlign = TextAlign.Center,
                lineHeight = 16.sp
            )
            
            // Auth State Messages
            when (val currentAuthState = authState) {
                is AuthManager.AuthState.Success -> {
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "✅ Login successful!",
                        fontSize = 14.sp,
                        color = Color.Green,
                        textAlign = TextAlign.Center
                    )
                }
                is AuthManager.AuthState.Error -> {
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "❌ ${currentAuthState.message}",
                        fontSize = 14.sp,
                        color = Color.Red,
                        textAlign = TextAlign.Center
                    )
                }
                else -> {}
            }
        }
    }
}

@Preview(showBackground = true, name = "Login - Preview")
@Composable
fun LoginScreenPreview() {
    ShreemadBhagwatGeetaTheme {
        // Preview static layout by bypassing ViewModel actions
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            FeatureItem(icon = Icons.Default.Book, text = "Complete 18 Chapters")
            Spacer(modifier = Modifier.height(8.dp))
            FeatureItem(icon = Icons.Default.Headphones, text = "Audio Recitations")
            Spacer(modifier = Modifier.height(8.dp))
            FeatureItem(icon = Icons.Default.Star, text = "Daily Shlok Wisdom")
        }
    }
}

@Composable
private fun FeatureItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    text: String
) {
    Row(
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = PrimaryOrange,
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = text,
            fontSize = 14.sp,
            color = Color.DarkGray
        )
    }
} 