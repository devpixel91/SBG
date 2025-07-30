package com.vik.sbg.domain.repository


import com.vik.sbg.domain.model.Chapter
import kotlinx.coroutines.flow.Flow

interface ChapterRepository {
    suspend fun getAllChapters(): Flow<List<Chapter>>
}
