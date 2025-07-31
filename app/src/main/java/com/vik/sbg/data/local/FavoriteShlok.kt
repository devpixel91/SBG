package com.vik.sbg.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "favorite_shloks")
data class FavoriteShlok(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val chapterNumber: Int,
    val shlokNumber: Int,
    val shlokText: String,
    val shlokMeaning: String,
    val chapterTitle: String,
    val timestamp: Long = System.currentTimeMillis()
) 