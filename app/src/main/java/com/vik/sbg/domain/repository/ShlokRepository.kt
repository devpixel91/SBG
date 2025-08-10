package com.vik.sbg.domain.repository

import com.vik.sbg.domain.model.Shlok
import kotlinx.coroutines.flow.Flow

interface ShlokRepository {
    suspend fun getShloksByChapter(chapter: Int): Flow<List<Shlok>>
    suspend fun getShlokDetail(chapter: Int, shlokNumber: Int): Shlok?
    
    /**
     * Search for shloks within a specific chapter
     * @param chapter Chapter number
     * @param query Search query in Hindi or Hinglish
     * @return List of matching shloks
     */
    suspend fun searchShloksInChapter(chapter: Int, query: String): List<Shlok>
}
