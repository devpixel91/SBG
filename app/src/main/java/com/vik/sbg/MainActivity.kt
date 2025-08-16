package com.vik.sbg

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.navigation.compose.rememberNavController
import androidx.navigation.NavDestination.Companion.hierarchy
import android.util.Log
import android.content.Context
import kotlinx.coroutines.launch

import com.vik.sbg.presentation.AppNavGraph
import com.vik.sbg.presentation.Routes
import com.vik.sbg.ui.components.EnhancedBottomNavigation
import com.vik.sbg.ui.theme.ShreemadBhagwatGeetaTheme
import com.vik.sbg.util.AdManager
import com.vik.sbg.util.NotificationService
import com.vik.sbg.util.FirebaseDataUploader

import com.vik.sbg.util.AuthManager
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    

    private lateinit var authManager: AuthManager
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        
        // Initialize managers
        authManager = AuthManager(this)
        
        // Handle notification intent
        handleNotificationIntent(intent)
        
        setContent {
            val navHostController = rememberNavController()
            var currentRoute by remember { mutableStateOf(Routes.SPLASH) }
            
            // Track current route from navigation
            LaunchedEffect(navHostController) {
                navHostController.addOnDestinationChangedListener { _, destination, _ ->
                    currentRoute = destination.route ?: Routes.SPLASH
                }
            }
            
            ShreemadBhagwatGeetaTheme {
                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    bottomBar = {
                        // Only show bottom navigation when not on splash or login screen
                        if (currentRoute != Routes.SPLASH && currentRoute != Routes.LOGIN) {
                            EnhancedBottomNavigation(
                                currentRoute = currentRoute,
                                onItemClick = { route ->
                                    // Only navigate if not already on the selected route
                                    if (currentRoute != route) {
                                        currentRoute = route
                                        when (route) {
                                            Routes.CHAPTER_LIST -> {
                                                // Navigate to chapter list and clear entire back stack
                                                navHostController.navigate(Routes.CHAPTER_LIST) {
                                                    popUpTo(0) { inclusive = true }
                                                    launchSingleTop = true
                                                }
                                            }
                                            Routes.FAVORITES -> {
                                                navHostController.navigate(Routes.FAVORITES) {
                                                    launchSingleTop = true
                                                }
                                            }
                                            Routes.DAILY_SHLOK -> {
                                                navHostController.navigate(Routes.DAILY_SHLOK) {
                                                    launchSingleTop = true
                                                }
                                            }
                                            Routes.OTHER_APPS -> {
                                                navHostController.navigate(Routes.OTHER_APPS) {
                                                    launchSingleTop = true
                                                }
                                            }
                                            Routes.PROFILE -> {
                                                navHostController.navigate(Routes.PROFILE) {
                                                    launchSingleTop = true
                                                }
                                            }
                                        }
                                    }
                                },
                                onSignOut = {
                                    // Sign out and navigate to login
                                    authManager.signOut()
                                    navHostController.navigate(Routes.LOGIN) {
                                        popUpTo(0) { inclusive = true }
                                    }
                                }
                            )
                        }
                    }
                ) { innerPadding ->
                    AppNavGraph(
                        navController = navHostController,
                        modifier = Modifier.padding(innerPadding)
                    )
                }
                
                // Show app open ad when app starts (after splash)
                LaunchedEffect(currentRoute) {
                    if (currentRoute != Routes.SPLASH && currentRoute != Routes.LOGIN) {
                        // Delay to ensure app is fully loaded
                        kotlinx.coroutines.delay(1000)
                        AdManager.showAppOpenAd(this@MainActivity)
                        
                        // Schedule daily notifications
                        NotificationService.scheduleDailyNotification(this@MainActivity)
                        
                        // Upload Geeta data to Firebase (only once)
                        uploadGeetaDataToFirebase()
                    }
                }
            }
        }
    }
    
    private fun uploadGeetaDataToFirebase() {
        // Check if data has already been uploaded
        val sharedPrefs = getSharedPreferences("app_preferences", Context.MODE_PRIVATE)
        val isDataUploaded = sharedPrefs.getBoolean("geeta_data_uploaded", false)
        
        if (!isDataUploaded) {
            // Upload data in background
            kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.IO).launch {
                try {
                    val uploader = FirebaseDataUploader(this@MainActivity)
                    uploader.uploadAllData()
                    
                    // Mark as uploaded
                    sharedPrefs.edit().putBoolean("geeta_data_uploaded", true).apply()
                    Log.d("MainActivity", "Geeta data uploaded to Firebase successfully")
                } catch (e: Exception) {
                    Log.e("MainActivity", "Error uploading Geeta data to Firebase", e)
                }
            }
        }
    }
    

    
    private fun handleNotificationIntent(intent: android.content.Intent) {
        if (intent.getBooleanExtra("open_daily_shlok", false)) {
            val chapter = intent.getIntExtra("chapter", 1)
            val shlok = intent.getIntExtra("shlok", 1)
            // Navigate to daily shlok or specific shlok
        }
    }
}

@Composable
fun Greeting(name: String, modifier: Modifier = Modifier) {
    Text(
        text = "Hello $name!",
        modifier = modifier
    )
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    ShreemadBhagwatGeetaTheme {
        Greeting("Android")
    }
}