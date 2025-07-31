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

@HiltViewModel
class DailyShlokViewModel @Inject constructor(
    private val getDailyShlokUseCase: GetDailyShlokUseCase,
    private val addToFavoritesUseCase: AddToFavoritesUseCase,
    private val removeFromFavoritesUseCase: RemoveFromFavoritesUseCase,
    private val isFavoriteUseCase: IsFavoriteUseCase
) : ViewModel() {
    
    private val _dailyShlokState = MutableStateFlow(DailyShlokState())
    val dailyShlokState: StateFlow<DailyShlokState> = _dailyShlokState.asStateFlow()
    
    init {
        loadDailyShlok()
    }
    
    private fun loadDailyShlok() {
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
}

data class DailyShlokState(
    val dailyShlok: DailyShlokEntity? = null,
    val isFavorite: Boolean = false,
    val isLoading: Boolean = false,
    val error: String? = null
) 