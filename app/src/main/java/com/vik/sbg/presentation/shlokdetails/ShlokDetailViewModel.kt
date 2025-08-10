package com.vik.sbg.presentation.shlokdetails

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vik.sbg.data.local.FavoriteShlok
import com.vik.sbg.domain.model.Shlok
import com.vik.sbg.domain.usecase.GetShlokDetailUseCase
import com.vik.sbg.domain.usecase.AddToFavoritesUseCase
import com.vik.sbg.domain.usecase.RemoveFromFavoritesUseCase
import com.vik.sbg.domain.usecase.IsFavoriteUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject
import com.vik.sbg.util.AudioManager
import com.vik.sbg.util.TTSAudioManager
import com.vik.sbg.util.ReadingProgressService
import com.vik.sbg.data.remote.ProfileFirebaseService
import timber.log.Timber

@HiltViewModel
class ShlokDetailViewModel @Inject constructor(
    private val getShlokDetailUseCase: GetShlokDetailUseCase,
    private val addToFavoritesUseCase: AddToFavoritesUseCase,
    private val removeFromFavoritesUseCase: RemoveFromFavoritesUseCase,
    private val isFavoriteUseCase: IsFavoriteUseCase,
    private val readingProgressService: ReadingProgressService,
    private val profileFirebaseService: ProfileFirebaseService,
    val audioManager: AudioManager,
    val ttsAudioManager: TTSAudioManager
) : ViewModel() {

    private val _shlok = MutableStateFlow<Shlok?>(null)
    val shlok: StateFlow<Shlok?> = _shlok
    
    private val _isFavorite = MutableStateFlow(false)
    val isFavorite: StateFlow<Boolean> = _isFavorite

    fun fetchShlokDetail(chapter: Int, shlokNumber: Int) {
        viewModelScope.launch {
            _shlok.value = getShlokDetailUseCase(chapter, shlokNumber)
        }
    }
    
    fun checkIfFavorite(chapter: Int, shlokNumber: Int) {
        viewModelScope.launch {
            _isFavorite.value = isFavoriteUseCase(chapter, shlokNumber)
        }
    }
    
    fun addToFavorites(chapter: Int, shlokNumber: Int, shlok: Shlok) {
        viewModelScope.launch {
            val favoriteShlok = FavoriteShlok(
                chapterNumber = chapter,
                shlokNumber = shlokNumber,
                shlokText = shlok.text,
                shlokMeaning = shlok.meaning,
                chapterTitle = getChapterTitle(chapter)
            )
            addToFavoritesUseCase(favoriteShlok)
            _isFavorite.value = true
        }
    }
    
    fun removeFromFavorites(chapter: Int, shlokNumber: Int) {
        viewModelScope.launch {
            removeFromFavoritesUseCase(chapter, shlokNumber)
            _isFavorite.value = false
        }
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
        Log.d("TAG", "recordReadingTime: ")
        viewModelScope.launch {
            val currentStreak = readingProgressService.getCurrentStreak()
            val totalShloksRead = readingProgressService.getTotalShloksRead()
            val totalReadingTime = readingProgressService.getTotalReadingTime()
            Timber.d("syncProgressWithFirebase: $currentStreak $totalShloksRead $totalReadingTime")
            // Update Firebase with current progress
            profileFirebaseService.updateReadingStreak(currentStreak)
            profileFirebaseService.updateShloksRead(totalShloksRead)
            profileFirebaseService.updateReadingTime(totalReadingTime)
        }
    }
    
    fun getChapterTitle(chapter: Int): String {
        return when (chapter) {
            1 -> "अर्जुन विषाद योग"
            2 -> "सांख्य योग"
            3 -> "कर्म योग"
            4 -> "ज्ञान कर्म संन्यास योग"
            5 -> "कर्म संन्यास योग"
            6 -> "आत्म संयम योग"
            7 -> "ज्ञान विज्ञान योग"
            8 -> "अक्षर ब्रह्म योग"
            9 -> "राज विद्या राज गुह्य योग"
            10 -> "विभूति योग"
            11 -> "विश्वरूप दर्शन योग"
            12 -> "भक्ति योग"
            13 -> "क्षेत्र क्षेत्रज्ञ विभाग योग"
            14 -> "गुण त्रय विभाग योग"
            15 -> "पुरुषोत्तम योग"
            16 -> "दैवासुर सम्पद्विभाग योग"
            17 -> "श्रद्धात्रय विभाग योग"
            18 -> "मोक्ष संन्यास योग"
            else -> "अध्याय $chapter"
        }
    }
}
