package com.vik.sbg.presentation.dailyshlok

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vik.sbg.data.local.DailyShlokEntity
import com.vik.sbg.data.local.FavoriteShlok
import com.vik.sbg.domain.usecase.GetDailyShlokUseCase
import com.vik.sbg.domain.usecase.AddToFavoritesUseCase
import com.vik.sbg.domain.usecase.RemoveFromFavoritesUseCase
import com.vik.sbg.domain.usecase.IsFavoriteUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject
import com.vik.sbg.util.ReadingProgressService
import com.vik.sbg.data.remote.ProfileFirebaseService

@HiltViewModel
class DailyShlokViewModel @Inject constructor(
    private val getDailyShlokUseCase: GetDailyShlokUseCase,
    private val addToFavoritesUseCase: AddToFavoritesUseCase,
    private val removeFromFavoritesUseCase: RemoveFromFavoritesUseCase,
    private val isFavoriteUseCase: IsFavoriteUseCase,
    private val readingProgressService: ReadingProgressService,
    private val profileFirebaseService: ProfileFirebaseService
) : ViewModel() {
    
    private val _dailyShlokState = MutableStateFlow(DailyShlokState())
    val dailyShlokState: StateFlow<DailyShlokState> = _dailyShlokState.asStateFlow()
    
    init {
        loadDailyShlok()
    }
    
    fun loadDailyShlok() {
        viewModelScope.launch {
            _dailyShlokState.value = _dailyShlokState.value.copy(isLoading = true)
            try {
                val dailyShlok = getDailyShlokUseCase()
                val isFavorite = isFavoriteUseCase(dailyShlok.chapterNumber, dailyShlok.shlokNumber)
                
                _dailyShlokState.value = DailyShlokState(
                    dailyShlok = dailyShlok,
                    isFavorite = isFavorite,
                    isLoading = false
                )
            } catch (e: Exception) {
                _dailyShlokState.value = DailyShlokState(
                    error = e.message ?: "कुछ गलत हो गया",
                    isLoading = false
                )
            }
        }
    }
    
    fun addToFavorites(dailyShlok: DailyShlokEntity) {
        viewModelScope.launch {
            try {
                val favoriteShlok = FavoriteShlok(
                    chapterNumber = dailyShlok.chapterNumber,
                    shlokNumber = dailyShlok.shlokNumber,
                    shlokText = dailyShlok.shlokText,
                    shlokMeaning = dailyShlok.shlokMeaning,
                    chapterTitle = dailyShlok.chapterTitle
                )
                addToFavoritesUseCase(favoriteShlok)
                _dailyShlokState.value = _dailyShlokState.value.copy(isFavorite = true)
            } catch (e: Exception) {
                // Handle error
            }
        }
    }
    
    fun removeFromFavorites(chapterNumber: Int, shlokNumber: Int) {
        viewModelScope.launch {
            try {
                removeFromFavoritesUseCase(chapterNumber, shlokNumber)
                _dailyShlokState.value = _dailyShlokState.value.copy(isFavorite = false)
            } catch (e: Exception) {
                // Handle error
            }
        }
    }
    
    fun refreshDailyShlok() {
        loadDailyShlok()
    }
    
    fun recordShlokRead() {
        readingProgressService.recordShlokRead()
        viewModelScope.launch {
            try { profileFirebaseService.incrementShloksRead() } catch (_: Exception) {}
        }
        // Sync with Firebase
        syncProgressWithFirebase()
    }
    
    fun recordReadingTime() {
        readingProgressService.recordReadingTime(1) // Record 1 minute of reading time
        // Sync with Firebase
        syncProgressWithFirebase()
    }
    
    private fun syncProgressWithFirebase() {
        viewModelScope.launch {
            val currentStreak = readingProgressService.getCurrentStreak()
            val totalShloksRead = readingProgressService.getTotalShloksRead()
            val totalReadingTime = readingProgressService.getTotalReadingTime()
            
            // Update Firebase with current progress
            profileFirebaseService.updateReadingStreak(currentStreak)
            profileFirebaseService.updateShloksRead(totalShloksRead)
            profileFirebaseService.updateReadingTime(totalReadingTime)
        }
    }
}

data class DailyShlokState(
    val dailyShlok: DailyShlokEntity? = null,
    val isFavorite: Boolean = false,
    val isLoading: Boolean = false,
    val error: String? = null
) 