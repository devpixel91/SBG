package com.vik.sbg.presentation.login

import android.content.Intent
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vik.sbg.util.AuthManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val authManager: AuthManager
) : ViewModel() {

    // Auth state
    val isLoggedIn: StateFlow<Boolean> = authManager.isLoggedIn
    val currentUser: StateFlow<com.google.android.gms.auth.api.signin.GoogleSignInAccount?> = authManager.currentUser
    val authState: StateFlow<AuthManager.AuthState> = authManager.authState

    init {
        checkLoginStatus()
    }

    fun checkLoginStatus() {
        authManager.checkLoginStatus()
    }

    fun getSignInIntent(): Intent {
        return authManager.getSignInIntent()
    }

    fun handleSignInResult(data: Intent?) {
        authManager.handleSignInResult(data)
    }

    fun signOut() {
        authManager.signOut()
    }

    fun resetAuthState() {
        authManager.resetAuthState()
    }

    fun getUserEmail(): String? {
        return authManager.getUserEmail()
    }

    fun getUserName(): String? {
        return authManager.getUserName()
    }

    fun getUserPhotoUrl(): String? {
        return authManager.getUserPhotoUrl()
    }
} 