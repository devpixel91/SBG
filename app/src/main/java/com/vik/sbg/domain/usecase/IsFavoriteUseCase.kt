package com.vik.sbg.domain.usecase

import com.vik.sbg.domain.repository.FavoritesRepository
import javax.inject.Inject

class IsFavoriteUseCase @Inject constructor(
    private val repository: FavoritesRepository
) {
    suspend operator fun invoke(chapterNumber: Int, shlokNumber: Int): Boolean {
        return repository.isFavorite(chapterNumber, shlokNumber)
    }
} 