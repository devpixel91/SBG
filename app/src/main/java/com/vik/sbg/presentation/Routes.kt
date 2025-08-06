package com.vik.sbg.presentation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.hilt.navigation.compose.hiltViewModel
import com.vik.sbg.presentation.chapterlist.ChapterListScreen
import com.vik.sbg.presentation.chapterlist.ChapterListViewModel
import com.vik.sbg.presentation.shlokdetails.ShlokDetailScreen
import com.vik.sbg.presentation.shlokdetails.ShlokDetailViewModel
import com.vik.sbg.presentation.shloklist.ShlokListScreen
import com.vik.sbg.presentation.shloklist.ShlokListViewModel
import com.vik.sbg.presentation.favorites.FavoritesScreen
import com.vik.sbg.presentation.favorites.FavoritesViewModel
import com.vik.sbg.presentation.dailyshlok.DailyShlokScreen
import com.vik.sbg.presentation.dailyshlok.DailyShlokViewModel
import com.vik.sbg.presentation.otherapps.OtherAppsScreen
import com.vik.sbg.presentation.otherapps.OtherAppsViewModel
import com.vik.sbg.presentation.splash.SplashScreen
import com.vik.sbg.presentation.login.LoginScreen
import com.vik.sbg.presentation.login.LoginViewModel
import com.vik.sbg.presentation.profile.ProfileScreen
import com.vik.sbg.presentation.profile.ProfileViewModel

object Routes {
    const val SPLASH = "splash"
    const val LOGIN = "login"
    const val CHAPTER_LIST = "chapter_list"
    const val SHLOK_LIST = "shlok_list"
    const val SHLOK_DETAIL = "shlok_detail"
    const val FAVORITES = "favorites"
    const val DAILY_SHLOK = "daily_shlok"
    const val OTHER_APPS = "other_apps"
    const val PROFILE = "profile"
}

@Composable
fun AppNavGraph(navController: NavHostController, modifier: androidx.compose.ui.Modifier = androidx.compose.ui.Modifier) {
    NavHost(
        navController = navController, 
        startDestination = Routes.SPLASH,
        modifier = modifier
    ) {
        
        composable(Routes.SPLASH) {
            SplashScreen(
                onSplashComplete = { isLoggedIn ->
                    if (isLoggedIn) {
                        // User is already logged in, go to home screen
                        navController.navigate(Routes.CHAPTER_LIST) {
                            popUpTo(Routes.SPLASH) { inclusive = true }
                        }
                    } else {
                        // User needs to login
                        navController.navigate(Routes.LOGIN) {
                            popUpTo(Routes.SPLASH) { inclusive = true }
                        }
                    }
                }
            )
        }

        composable(Routes.LOGIN) {
            val vm: LoginViewModel = hiltViewModel()
            LoginScreen(viewModel = vm) {
                // Login successful, navigate to home screen
                navController.navigate(Routes.CHAPTER_LIST) {
                    popUpTo(Routes.LOGIN) { inclusive = true }
                }
            }
        }

        composable(Routes.CHAPTER_LIST) {
            val vm: ChapterListViewModel = hiltViewModel()
            ChapterListScreen(viewModel = vm) { chapterNumber ->
                navController.navigate("${Routes.SHLOK_LIST}/$chapterNumber")
            }
        }

        composable("${Routes.SHLOK_LIST}/{chapter}") { backStackEntry ->
            val chapter = backStackEntry.arguments?.getString("chapter")?.toIntOrNull() ?: 1
            val vm: ShlokListViewModel = hiltViewModel()
            ShlokListScreen(chapter = chapter, viewModel = vm) { shlokNumber ->
                navController.navigate("${Routes.SHLOK_DETAIL}/$chapter/$shlokNumber")
            }
        }

        composable("${Routes.SHLOK_DETAIL}/{chapter}/{shlokNumber}") { backStackEntry ->
            val chapter = backStackEntry.arguments?.getString("chapter")?.toIntOrNull() ?: 1
            val shlok = backStackEntry.arguments?.getString("shlokNumber")?.toIntOrNull() ?: 1
            val vm: ShlokDetailViewModel = hiltViewModel()
            ShlokDetailScreen(chapter = chapter, shlokNumber = shlok, viewModel = vm)
        }
        
        composable(Routes.FAVORITES) {
            val vm: FavoritesViewModel = hiltViewModel()
            FavoritesScreen(viewModel = vm) { chapter, shlok ->
                navController.navigate("${Routes.SHLOK_DETAIL}/$chapter/$shlok")
            }
        }
        
        composable(Routes.DAILY_SHLOK) {
            val vm: DailyShlokViewModel = hiltViewModel()
            DailyShlokScreen(viewModel = vm) { chapter, shlok ->
                navController.navigate("${Routes.SHLOK_DETAIL}/$chapter/$shlok")
            }
        }
        
        composable(Routes.OTHER_APPS) {
            val vm: OtherAppsViewModel = hiltViewModel()
            OtherAppsScreen(viewModel = vm)
        }
        
        composable(Routes.PROFILE) {
            val vm: ProfileViewModel = hiltViewModel()
            ProfileScreen(
                viewModel = vm,
                onSignOut = {
                    navController.navigate(Routes.LOGIN) {
                        popUpTo(Routes.CHAPTER_LIST) { inclusive = true }
                    }
                }
            )
        }
    }
}
