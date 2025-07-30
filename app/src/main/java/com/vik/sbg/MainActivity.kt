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
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.navigation.compose.rememberNavController
import com.vik.sbg.presentation.AppNavGraph
import com.vik.sbg.ui.theme.ShreemadBhagwatGeetaTheme
import com.vik.sbg.util.AdManager
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val navHostController = rememberNavController()
            ShreemadBhagwatGeetaTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    AppNavGraph(
                        navController = navHostController,
                        modifier = Modifier.padding(innerPadding)
                    )
                }
                
                // Show app open ad when app starts
                LaunchedEffect(Unit) {
                    // Delay to ensure app is fully loaded
                    kotlinx.coroutines.delay(1000)
                    AdManager.showAppOpenAd(this@MainActivity)
                }
            }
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