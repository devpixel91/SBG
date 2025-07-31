package com.vik.sbg.domain.usecase

import com.vik.sbg.domain.repository.FavoritesRepository
import javax.inject.Inject

class RemoveFromFavoritesUseCase @Inject constructor(
    private val repository: FavoritesRepository
) {
    suspend operator fun invoke(chapterNumber: Int, shlokNumber: Int) {
        repository.removeFromFavorites(chapterNumber, shlokNumber)
    }
} 