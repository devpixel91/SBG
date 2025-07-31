package com.vik.sbg.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "daily_shlok")
data class DailyShlokEntity(
    @PrimaryKey
    val date: String, // Format: yyyy-MM-dd
    val chapterNumber: Int,
    val shlokNumber: Int,
    val shlokText: String,
    val shlokMeaning: String,
    val chapterTitle: String,
    val timestamp: Long = System.currentTimeMillis()
) 