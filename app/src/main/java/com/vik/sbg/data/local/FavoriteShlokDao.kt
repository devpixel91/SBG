package com.vik.sbg.data.local

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface FavoriteShlokDao {
    
    @Query("SELECT * FROM favorite_shloks ORDER BY timestamp DESC")
    fun getAllFavorites(): Flow<List<FavoriteShlok>>
    
    @Query("SELECT * FROM favorite_shloks WHERE chapterNumber = :chapterNumber AND shlokNumber = :shlokNumber")
    suspend fun getFavoriteByChapterAndShlok(chapterNumber: Int, shlokNumber: Int): FavoriteShlok?
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFavorite(favoriteShlok: FavoriteShlok)
    
    @Delete
    suspend fun deleteFavorite(favoriteShlok: FavoriteShlok)
    
    @Query("DELETE FROM favorite_shloks WHERE chapterNumber = :chapterNumber AND shlokNumber = :shlokNumber")
    suspend fun deleteFavoriteByChapterAndShlok(chapterNumber: Int, shlokNumber: Int)
    
    @Query("SELECT COUNT(*) FROM favorite_shloks WHERE chapterNumber = :chapterNumber AND shlokNumber = :shlokNumber")
    suspend fun isFavorite(chapterNumber: Int, shlokNumber: Int): Int
} 