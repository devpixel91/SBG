package com.vik.sbg.domain.repository

import com.vik.sbg.domain.model.Chapter
import com.vik.sbg.domain.model.Shlok
import kotlinx.coroutines.flow.Flow

interface ChapterRepository {
    suspend fun getAllChapters(): Flow<List<Chapter>>
    
    /**
     * Search for chapters that contain shloks matching the query
     * @param query Search query in Hindi or Hinglish
     * @return List of chapters that contain matching shloks
     */
    suspend fun searchChaptersByShlok(query: String): List<Chapter>
    
    /**
     * Global search across all chapters and shloks
     * @param query Search query in Hindi or Hinglish
     * @return List of search results with chapter and shlok information
     */
    suspend fun globalSearch(query: String): List<SearchResult>
}

/**
 * Data class for search results
 */
data class SearchResult(
    val chapter: Chapter,
    val shlok: Shlok,
    val matchType: MatchType
)

/**
 * Enum for different types of matches to help rank search results
 */
enum class MatchType(val priority: Int) {
    EXACT_SHLOK_TEXT(1),
    MEANING(2),
    PRACTICAL_MEANING(3),
    EXAMPLES(4),
    LIFE_LESSONS(5),
    NO_MATCH(6)
}
