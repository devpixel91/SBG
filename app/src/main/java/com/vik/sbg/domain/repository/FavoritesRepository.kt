package com.vik.sbg.domain.repository

import com.vik.sbg.data.local.FavoriteShlok
import kotlinx.coroutines.flow.Flow

interface FavoritesRepository {
    fun getAllFavorites(): Flow<List<FavoriteShlok>>
    suspend fun addToFavorites(favoriteShlok: FavoriteShlok)
    suspend fun removeFromFavorites(chapterNumber: Int, shlokNumber: Int)
    suspend fun isFavorite(chapterNumber: Int, shlokNumber: Int): Boolean
} 