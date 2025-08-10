package com.vik.sbg.presentation.profile

import android.util.Log
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import com.vik.sbg.ui.theme.*
import com.vik.sbg.ui.components.*
import com.vik.sbg.util.AuthManager
import androidx.compose.ui.tooling.preview.Preview
import com.vik.sbg.ui.theme.ShreemadBhagwatGeetaTheme

@Composable
fun ProfileScreen(
    onSignOut: () -> Unit,
    viewModel: ProfileViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val authManager = remember { AuthManager(context) }
    val currentUser by authManager.currentUser.collectAsState()
    val profileData by viewModel.profileData.collectAsState()
    
    LaunchedEffect(currentUser) {
        // Load profile data when user authentication state changes
        if (currentUser != null) {
            viewModel.loadProfileData()
        } else {
            Log.d("TAG", "ProfileScreen: curent user is null")
        }
    }
    
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFFF5F5DC), // Light beige background
                        Color(0xFFF0F0D0)
                    )
                )
            )
    ) {
        if (currentUser == null) {
            // Show login prompt when user is not authenticated
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Person,
                    contentDescription = "लॉगिन आवश्यक",
                    modifier = Modifier.size(80.dp),
                    tint = PrimaryOrange
                )
                
                Spacer(modifier = Modifier.height(16.dp))
                
                Text(
                    text = "प्रोफाइल देखने के लिए लॉगिन करें",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black,
                    textAlign = TextAlign.Center
                )
                
                Spacer(modifier = Modifier.height(8.dp))
                
                Text(
                    text = "अपनी प्रगति देखने के लिए Google खाते से लॉगिन करें",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color.Gray,
                    textAlign = TextAlign.Center
                )
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp)
            ) {
                // Profile Header Card
                ProfileHeaderCard(
                    user = currentUser,
                    profileData = profileData
                )
                
                Spacer(modifier = Modifier.height(16.dp))
                
                // Reading Statistics Card
                ReadingStatisticsCard(
                    profileData = profileData
                )
                
                Spacer(modifier = Modifier.height(16.dp))
                
                // Progress Bars Card
                ProgressBarsCard(
                    profileData = profileData
                )
                
                Spacer(modifier = Modifier.height(16.dp))
                
                // Account Information Card
                AccountInformationCard(
                    user = currentUser,
                    profileData = profileData
                )
                
                Spacer(modifier = Modifier.height(16.dp))
                
                // Sign Out Button
                SignOutButton(
                    onSignOut = {
                        authManager.signOut()
                        onSignOut()
                    }
                )
                
                Spacer(modifier = Modifier.height(100.dp)) // Extra space for bottom navigation
            }
        }
    }
}

@Preview(showBackground = true, name = "Profile - Logged Out")
@Composable
fun ProfileScreenLoggedOutPreview() {
    ShreemadBhagwatGeetaTheme {
        // Minimal static preview showing logged out state; avoids Hilt
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(imageVector = Icons.Default.Person, contentDescription = null, tint = PrimaryOrange)
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = "प्रोफाइल देखने के लिए लॉगिन करें")
        }
    }
}

@Preview(showBackground = true, name = "Profile - Progress Cards")
@Composable
fun ProfileScreenProgressPreview() {
    ShreemadBhagwatGeetaTheme {
        Column(modifier = Modifier
            .verticalScroll(rememberScrollState())
            .padding(16.dp)) {
            ProgressBarsCard(
                profileData = ProfileData(
                    readingStreak = 2,
                    shloksRead = 120,
                    totalReadingTime = 10,
                    completedChapters = listOf(1,2,3)
                )
            )
        }
    }
}

@Composable
private fun ProfileHeaderCard(
    user: com.google.android.gms.auth.api.signin.GoogleSignInAccount?,
    profileData: ProfileData
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 8.dp
        ),
        shape = RoundedCornerShape(20.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Profile Picture
            Box(
                modifier = Modifier
                    .size(120.dp)
                    .clip(CircleShape)
                    .background(PrimaryOrange.copy(alpha = 0.1f)),
                contentAlignment = Alignment.Center
            ) {
                if (user?.photoUrl != null) {
                    AsyncImage(
                        model = user.photoUrl,
                        contentDescription = "प्रोफाइल फोटो",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = "प्रोफाइल फोटो",
                        modifier = Modifier.size(60.dp),
                        tint = PrimaryOrange
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // User Name
            Text(
                text = user?.displayName ?: "उपयोगकर्ता",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black,
                textAlign = TextAlign.Center
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            // User Email
            Text(
                text = user?.email ?: "ईमेल उपलब्ध नहीं",
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium,
                color = Color.Gray,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun ReadingStatisticsCard(
    profileData: ProfileData
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 8.dp
        ),
        shape = RoundedCornerShape(20.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp)
        ) {
            Text(
                text = "पठन आंकड़े",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black
            )
            
            Spacer(modifier = Modifier.height(20.dp))
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                // Reading Streak
                AnimatedStreakCard(
                    streak = profileData.readingStreak,
                    title = "पठन श्रृंखला",
                    icon = Icons.Default.LocalFireDepartment,
                    color = Color(0xFFFF6B35)
                )
                
                // Shloks Read
                AnimatedShloksCard(
                    shloksRead = profileData.shloksRead,
                    title = "पढ़े गए श्लोक",
                    icon = Icons.Default.Bookmark,
                    color = Color(0xFF4CAF50)
                )
            }
        }
    }
}

@Composable
private fun AnimatedStreakCard(
    streak: Int,
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    color: Color
) {
    var animatedStreak by remember { mutableStateOf(0) }
    
    LaunchedEffect(streak) {
        animate(
            initialValue = 0f,
            targetValue = streak.toFloat(),
            animationSpec = tween(
                durationMillis = 1500,
                easing = EaseOutBack
            )
        ) { value, _ ->
            animatedStreak = value.toInt()
        }
    }
    
    val infiniteTransition = rememberInfiniteTransition(label = "streak")
    val scale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.2f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = EaseInOut),
            repeatMode = RepeatMode.Reverse
        ),
        label = "scale"
    )
    
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp)
    ) {
        Box(
            modifier = Modifier
                .size(80.dp)
                .scale(scale)
                .clip(CircleShape)
                .background(color.copy(alpha = 0.1f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                modifier = Modifier.size(40.dp),
                tint = color
            )
        }
        
        Spacer(modifier = Modifier.height(12.dp))
        
        Text(
            text = animatedStreak.toString(),
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            color = color
        )
        
        Spacer(modifier = Modifier.height(4.dp))
        
        Text(
            text = title,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            color = Color.Gray,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun AnimatedShloksCard(
    shloksRead: Int,
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    color: Color
) {
    var animatedShloks by remember { mutableStateOf(0) }
    
    LaunchedEffect(shloksRead) {
        animate(
            initialValue = 0f,
            targetValue = shloksRead.toFloat(),
            animationSpec = tween(
                durationMillis = 1500,
                easing = EaseOutBack
            )
        ) { value, _ ->
            animatedShloks = value.toInt()
        }
    }
    
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp)
    ) {
        Box(
            modifier = Modifier
                .size(80.dp)
                .clip(CircleShape)
                .background(color.copy(alpha = 0.1f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                modifier = Modifier.size(40.dp),
                tint = color
            )
        }
        
        Spacer(modifier = Modifier.height(12.dp))
        
        Text(
            text = animatedShloks.toString(),
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            color = color
        )
        
        Spacer(modifier = Modifier.height(4.dp))
        
        Text(
            text = title,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            color = Color.Gray,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun ProgressBarsCard(
    profileData: ProfileData
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 8.dp
        ),
        shape = RoundedCornerShape(20.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp)
        ) {
            Text(
                text = "प्रगति रिपोर्ट",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black
            )
            
            Spacer(modifier = Modifier.height(20.dp))
            
            // Reading Streak Progress
            AnimatedStreakProgressBar(
                currentStreak = profileData.readingStreak,
                modifier = Modifier.padding(bottom = 12.dp)
            )
            
            // Shloks Read Progress
            AnimatedShloksProgressBar(
                shloksRead = profileData.shloksRead,
                modifier = Modifier.padding(bottom = 12.dp)
            )
            
            // Reading Time Progress
            AnimatedReadingTimeProgressBar(
                readingTimeMinutes = profileData.totalReadingTime,
                modifier = Modifier.padding(bottom = 12.dp)
            )
            
            // Chapters Completed Progress
            AnimatedChaptersProgressBar(
                completedChapters = profileData.completedChapters.size,
                modifier = Modifier.padding(bottom = 12.dp)
            )
        }
    }
}

@Composable
private fun AccountInformationCard(
    user: com.google.android.gms.auth.api.signin.GoogleSignInAccount?,
    profileData: ProfileData
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 8.dp
        ),
        shape = RoundedCornerShape(20.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp)
        ) {
            Text(
                text = "खाता जानकारी",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black
            )
            
            Spacer(modifier = Modifier.height(20.dp))
            
            // Email
            AccountInfoRow(
                icon = Icons.Default.Email,
                title = "ईमेल",
                value = user?.email ?: "उपलब्ध नहीं",
                color = PrimaryOrange
            )
            
            Spacer(modifier = Modifier.height(12.dp))
            
            // Google ID
            AccountInfoRow(
                icon = Icons.Default.Person,
                title = "Google ID",
                value = user?.id?.take(10) + "..." ?: "उपलब्ध नहीं",
                color = PrimaryOrange
            )
            
            Spacer(modifier = Modifier.height(12.dp))
            
            // Member Since
            AccountInfoRow(
                icon = Icons.Default.Schedule,
                title = "सदस्यता तिथि",
                value = profileData.memberSince,
                color = PrimaryOrange
            )
            
            Spacer(modifier = Modifier.height(12.dp))
            
            // Last Login
            AccountInfoRow(
                icon = Icons.Default.Schedule,
                title = "अंतिम लॉगिन",
                value = profileData.lastLogin,
                color = PrimaryOrange
            )
        }
    }
}

@Composable
private fun AccountInfoRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    value: String,
    color: Color
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = title,
            modifier = Modifier.size(24.dp),
            tint = color
        )
        
        Spacer(modifier = Modifier.width(12.dp))
        
        Column(
            modifier = Modifier.weight(1f)
        ) {
            Text(
                text = title,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = Color.Gray
            )
            
            Text(
                text = value,
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color.Black
            )
        }
    }
}

@Composable
private fun SignOutButton(
    onSignOut: () -> Unit
) {
    Button(
        onClick = onSignOut,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp)
            .height(56.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = Color(0xFFE57373)
        ),
        shape = RoundedCornerShape(16.dp)
    ) {
        Icon(
            imageVector = Icons.Default.Logout,
            contentDescription = "साइन आउट",
            modifier = Modifier.size(24.dp)
        )
        
        Spacer(modifier = Modifier.width(8.dp))
        
        Text(
            text = "साइन आउट करें",
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold
        )
    }
} 