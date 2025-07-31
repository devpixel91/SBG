package com.vik.sbg.data.repository

import com.vik.sbg.data.local.FavoriteShlok
import com.vik.sbg.data.local.FavoriteShlokDao
import com.vik.sbg.domain.repository.FavoritesRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class FavoritesRepositoryImpl @Inject constructor(
    private val favoriteShlokDao: FavoriteShlokDao
) : FavoritesRepository {
    
    override fun getAllFavorites(): Flow<List<FavoriteShlok>> {
        return favoriteShlokDao.getAllFavorites()
    }
    
    override suspend fun addToFavorites(favoriteShlok: FavoriteShlok) {
        favoriteShlokDao.insertFavorite(favoriteShlok)
    }
    
    override suspend fun removeFromFavorites(chapterNumber: Int, shlokNumber: Int) {
        favoriteShlokDao.deleteFavoriteByChapterAndShlok(chapterNumber, shlokNumber)
    }
    
    override suspend fun isFavorite(chapterNumber: Int, shlokNumber: Int): Boolean {
        return favoriteShlokDao.isFavorite(chapterNumber, shlokNumber) > 0
    }
} 