package com.vik.sbg.presentation.favorites

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vik.sbg.data.local.FavoriteShlok
import com.vik.sbg.domain.usecase.GetFavoritesUseCase
import com.vik.sbg.domain.usecase.RemoveFromFavoritesUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class FavoritesViewModel @Inject constructor(
    private val getFavoritesUseCase: GetFavoritesUseCase,
    private val removeFromFavoritesUseCase: RemoveFromFavoritesUseCase
) : ViewModel() {
    
    private val _favoritesState = MutableStateFlow(FavoritesState())
    val favoritesState: StateFlow<FavoritesState> = _favoritesState.asStateFlow()
    
    init {
        loadFavorites()
    }
    
    private fun loadFavorites() {
        viewModelScope.launch {
            getFavoritesUseCase().collect { favorites ->
                _favoritesState.value = FavoritesState(favorites = favorites)
            }
        }
    }
    
    fun removeFromFavorites(chapterNumber: Int, shlokNumber: Int) {
        viewModelScope.launch {
            removeFromFavoritesUseCase(chapterNumber, shlokNumber)
        }
    }
}

data class FavoritesState(
    val favorites: List<FavoriteShlok> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
) 