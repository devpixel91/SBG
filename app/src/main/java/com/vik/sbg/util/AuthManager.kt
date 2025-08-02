package com.vik.sbg.util

import android.content.Context
import android.content.Intent
import android.util.Log
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInAccount
import com.google.android.gms.auth.api.signin.GoogleSignInClient
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.ApiException
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthManager @Inject constructor(
    @ApplicationContext private val context: Context
) {
    
    companion object {
        private const val TAG = "AuthManager"
        private const val RC_SIGN_IN = 9001
    }
    
    private val _isLoggedIn = MutableStateFlow(false)
    val isLoggedIn: StateFlow<Boolean> = _isLoggedIn.asStateFlow()
    
    private val _currentUser = MutableStateFlow<GoogleSignInAccount?>(null)
    val currentUser: StateFlow<GoogleSignInAccount?> = _currentUser.asStateFlow()
    
    private val _authState = MutableStateFlow<AuthState>(AuthState.Idle)
    val authState: StateFlow<AuthState> = _authState.asStateFlow()
    
    private lateinit var googleSignInClient: GoogleSignInClient
    
    sealed class AuthState {
        object Idle : AuthState()
        object Loading : AuthState()
        object Success : AuthState()
        data class Error(val message: String) : AuthState()
    }
    
    init {
        setupGoogleSignIn()
        checkLoginStatus()
    }
    
    private fun setupGoogleSignIn() {
        val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestEmail()
            .requestProfile()
            .requestId()
            .build()
        
        googleSignInClient = GoogleSignIn.getClient(context, gso)
    }
    
    fun checkLoginStatus() {
        val account = GoogleSignIn.getLastSignedInAccount(context)
        if (account != null) {
            _currentUser.value = account
            _isLoggedIn.value = true
            Log.d(TAG, "User already logged in: ${account.email}")
        } else {
            _currentUser.value = null
            _isLoggedIn.value = false
            Log.d(TAG, "No user logged in")
        }
    }
    
    fun getSignInIntent(): Intent {
        _authState.value = AuthState.Loading
        return googleSignInClient.signInIntent
    }
    
    fun handleSignInResult(data: Intent?) {
        try {
            val task = GoogleSignIn.getSignedInAccountFromIntent(data)
            val account = task.getResult(ApiException::class.java)
            
            // Successfully signed in
            _currentUser.value = account
            _isLoggedIn.value = true
            _authState.value = AuthState.Success
            
            // Save user info to SharedPreferences
            saveUserInfo(account)
            
            Log.d(TAG, "Sign in successful: ${account.email}")
            
        } catch (e: ApiException) {
            // Sign in failed
            _authState.value = AuthState.Error("Sign in failed: ${e.statusCode}")
            Log.e(TAG, "Sign in failed: ${e.statusCode}")
        }
    }
    
    fun signOut() {
        googleSignInClient.signOut().addOnCompleteListener {
            _currentUser.value = null
            _isLoggedIn.value = false
            _authState.value = AuthState.Idle
            
            // Clear saved user info
            clearUserInfo()
            
            Log.d(TAG, "User signed out")
        }
    }
    
    private fun saveUserInfo(account: GoogleSignInAccount) {
        val sharedPrefs = context.getSharedPreferences("auth_preferences", Context.MODE_PRIVATE)
        sharedPrefs.edit().apply {
            putString("user_email", account.email)
            putString("user_name", account.displayName)
            putString("user_id", account.id)
            putString("user_photo", account.photoUrl?.toString())
            putBoolean("is_logged_in", true)
        }.apply()
    }
    
    private fun clearUserInfo() {
        val sharedPrefs = context.getSharedPreferences("auth_preferences", Context.MODE_PRIVATE)
        sharedPrefs.edit().clear().apply()
    }
    
    fun getUserEmail(): String? {
        return _currentUser.value?.email
    }
    
    fun getUserName(): String? {
        return _currentUser.value?.displayName
    }
    
    fun getUserPhotoUrl(): String? {
        return _currentUser.value?.photoUrl?.toString()
    }
    
    fun resetAuthState() {
        _authState.value = AuthState.Idle
    }
} 