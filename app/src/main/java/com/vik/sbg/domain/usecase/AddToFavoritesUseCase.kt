package com.vik.sbg.domain.usecase

import com.vik.sbg.data.local.FavoriteShlok
import com.vik.sbg.domain.repository.FavoritesRepository
import javax.inject.Inject

class AddToFavoritesUseCase @Inject constructor(
    private val repository: FavoritesRepository
) {
    suspend operator fun invoke(favoriteShlok: FavoriteShlok) {
        repository.addToFavorites(favoriteShlok)
    }
} 