package com.vik.sbg.presentation.splash

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vik.sbg.util.AuthManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SplashViewModel @Inject constructor(
    private val authManager: AuthManager
) : ViewModel() {

    // Auth state
    val isLoggedIn: StateFlow<Boolean> = authManager.isLoggedIn
    val currentUser: StateFlow<com.google.android.gms.auth.api.signin.GoogleSignInAccount?> = authManager.currentUser

    fun checkLoginStatus() {
        authManager.checkLoginStatus()
    }
} 