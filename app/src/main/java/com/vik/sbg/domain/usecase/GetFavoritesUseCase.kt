package com.vik.sbg.domain.usecase

import com.vik.sbg.data.local.FavoriteShlok
import com.vik.sbg.domain.repository.FavoritesRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetFavoritesUseCase @Inject constructor(
    private val repository: FavoritesRepository
) {
    operator fun invoke(): Flow<List<FavoriteShlok>> {
        return repository.getAllFavorites()
    }
} 