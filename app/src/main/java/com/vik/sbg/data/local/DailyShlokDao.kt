package com.vik.sbg.data.local

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface DailyShlokDao {
    
    @Query("SELECT * FROM daily_shlok WHERE date = :date")
    suspend fun getDailyShlokByDate(date: String): DailyShlokEntity?
    
    @Query("SELECT * FROM daily_shlok ORDER BY date DESC LIMIT 1")
    suspend fun getLatestDailyShlok(): DailyShlokEntity?
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDailyShlok(dailyShlok: DailyShlokEntity)
    
    @Query("DELETE FROM daily_shlok WHERE date < :date")
    suspend fun deleteOldDailyShloks(date: String)
} 