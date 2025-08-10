package com.vik.sbg.presentation.profile

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject
import com.vik.sbg.data.remote.ProfileFirebaseService
import com.vik.sbg.util.ReadingProgressService
import timber.log.Timber

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val profileFirebaseService: ProfileFirebaseService,
    private val readingProgressService: ReadingProgressService
) : ViewModel() {
    private val TAG = "ProfileViewModel"
    private val _profileData = MutableStateFlow(ProfileData())
    val profileData: StateFlow<ProfileData> = _profileData.asStateFlow()
    
    init {
        // Don't load profile data immediately, wait for user to be authenticated
    }
    
    fun loadProfileData() {
        viewModelScope.launch {
            try {
                profileFirebaseService.getProfileData().collect { profileData ->
                    _profileData.value = profileData
                    Timber.tag(TAG).d("loadProfileData: ${profileData.readingStreak}")
                }
            } catch (e: Exception) {
                // Handle any errors gracefully
                _profileData.value = ProfileData()
                Timber.tag(TAG).d("loadProfileData: ${e.message}")
            }
        }
    }
    
    fun updateReadingStreak(streak: Int) {
        viewModelScope.launch {
            profileFirebaseService.updateReadingStreak(streak)
        }
    }
    
    fun updateShloksRead(count: Int) {
        viewModelScope.launch {
            profileFirebaseService.updateShloksRead(count)
        }
    }
    
    fun updateLastLogin() {
        viewModelScope.launch {
            profileFirebaseService.updateLastLogin()
        }
    }
    
    fun addToFavorites(chapter: Int, shlok: Int) {
        viewModelScope.launch {
            profileFirebaseService.addToFavorites(chapter, shlok)
        }
    }
    
    fun removeFromFavorites(chapter: Int, shlok: Int) {
        viewModelScope.launch {
            profileFirebaseService.removeFromFavorites(chapter, shlok)
        }
    }
    
    fun markChapterCompleted(chapter: Int) {
        viewModelScope.launch {
            profileFirebaseService.markChapterCompleted(chapter)
        }
    }
    
    fun updateReadingTime(minutes: Int) {
        viewModelScope.launch {
            profileFirebaseService.updateReadingTime(minutes)
        }
    }
    
    fun incrementShloksRead() {
        viewModelScope.launch {
            profileFirebaseService.incrementShloksRead()
        }
    }
    
    fun syncLocalProgress() {
        viewModelScope.launch {
            val currentStreak = readingProgressService.getCurrentStreak()
            val totalShloksRead = readingProgressService.getTotalShloksRead()
            val totalReadingTime = readingProgressService.getTotalReadingTime()
            
            profileFirebaseService.updateReadingStreak(currentStreak)
            profileFirebaseService.updateShloksRead(totalShloksRead)
            profileFirebaseService.updateReadingTime(totalReadingTime)
        }
    }
    
    fun recordShlokRead() {
        readingProgressService.recordShlokRead()
        syncLocalProgress()
    }
    
    fun recordReadingTime(minutes: Int) {
        readingProgressService.recordReadingTime(minutes)
        syncLocalProgress()
    }
}

data class ProfileData(
    val readingStreak: Int = 0,
    val shloksRead: Int = 0,
    val memberSince: String = "",
    val lastLogin: String = "",
    val totalReadingTime: Int = 0,
    val favoriteShloks: List<String> = emptyList(),
    val completedChapters: List<Int> = emptyList()
) 