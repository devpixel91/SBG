package com.vik.sbg.data.local

import android.content.Context
import com.google.gson.reflect.TypeToken
import com.vik.sbg.data.PracticalExamplesDatabase
import com.vik.sbg.data.model.ChaptersListWrapper
import com.vik.sbg.data.model.ShlokListWrapper
import com.vik.sbg.domain.model.Chapter
import com.vik.sbg.domain.model.Shlok
import com.vik.sbg.domain.repository.SearchResult
import com.vik.sbg.domain.repository.MatchType
import com.vik.sbg.util.loadJsonFromAssets
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow

class LocalDataSource(private val context: Context) {

    private fun hasAsset(fileName: String): Boolean {
        return try {
            context.assets.list("")?.contains(fileName) == true
        } catch (_: Exception) {
            false
        }
    }

    suspend fun getChapters(): Flow<List<Chapter>> = flow {
        val type = object : TypeToken<ChaptersListWrapper>() {}.type
        val chapters: ChaptersListWrapper = loadJsonFromAssets(
            context = context,
            fileName = "chapters.json",
            type = type
        )
        emit(chapters.chapters)
    }

    suspend fun getShloksByChapter(chapter: Int): Flow<List<Shlok>> = flow {
        val type = object : TypeToken<ShlokListWrapper>() {}.type

        // Always load the complete shlok list first
        val completeWrapper: ShlokListWrapper = loadJsonFromAssets(context, "chapter_${chapter}.json", type)
        val completeShloks = completeWrapper.shlokas.toMutableList()

        // Check if enhanced file exists and merge its content
        val enhancedFileName = "chapter_${chapter}_enhanced.json"
        if (hasAsset(enhancedFileName)) {
            try {
                val enhancedWrapper: ShlokListWrapper = loadJsonFromAssets(context, enhancedFileName, type)
                
                // Create a map of enhanced shloks for quick lookup
                val enhancedShloksMap = enhancedWrapper.shlokas.associateBy { it.number }
                
                // Merge enhanced content with complete shloks
                completeShloks.forEachIndexed { index, shlok ->
                    val enhancedShlok = enhancedShloksMap[shlok.number]
                    if (enhancedShlok != null) {
                        // Replace with enhanced version if available
                        completeShloks[index] = enhancedShlok
                    } else {
                        // Fallback to practical examples database for shloks not in enhanced file
                        completeShloks[index] = shlok.copy(
                            practicalMeaning = PracticalExamplesDatabase.getPracticalMeaningForShlok(chapter, shlok.number),
                            examples = PracticalExamplesDatabase.getExamplesForShlok(chapter, shlok.number),
                            lifeLessons = PracticalExamplesDatabase.getLifeLessonsForShlok(chapter, shlok.number)
                        )
                    }
                }
            } catch (e: Exception) {
                // If enhanced file fails to load, fallback to practical examples database
                completeShloks.forEachIndexed { index, shlok ->
                    completeShloks[index] = shlok.copy(
                        practicalMeaning = PracticalExamplesDatabase.getPracticalMeaningForShlok(chapter, shlok.number),
                        examples = PracticalExamplesDatabase.getExamplesForShlok(chapter, shlok.number),
                        lifeLessons = PracticalExamplesDatabase.getLifeLessonsForShlok(chapter, shlok.number)
                    )
                }
            }
        } else {
            // No enhanced file, use practical examples database
            completeShloks.forEachIndexed { index, shlok ->
                completeShloks[index] = shlok.copy(
                    practicalMeaning = PracticalExamplesDatabase.getPracticalMeaningForShlok(chapter, shlok.number),
                    examples = PracticalExamplesDatabase.getExamplesForShlok(chapter, shlok.number),
                    lifeLessons = PracticalExamplesDatabase.getLifeLessonsForShlok(chapter, shlok.number)
                )
            }
        }

        emit(completeShloks)
    }

    suspend fun getShlokDetail(chapter: Int, number: Int): Shlok? {
        return getShloksByChapter(chapter).first().find { it.number == number }
    }
    
    /**
     * Global search across all chapters and shloks
     * @param query Search query in Hindi or Hinglish
     * @return List of search results with chapter and shlok information
     */
    suspend fun globalSearch(query: String): List<SearchResult> {
        if (query.isEmpty()) return emptyList()
        
        val results = mutableListOf<SearchResult>()
        
        // Get all chapters first
        val chapters = getChapters().first()
        
        // Search through each chapter
        for (chapter in chapters) {
            try {
                val shloks = getShloksByChapter(chapter.chapter).first()
                
                for (shlok in shloks) {
                    if (matchesSearchQuery(shlok, query)) {
                        results.add(
                            SearchResult(
                                chapter = chapter,
                                shlok = shlok,
                                matchType = determineMatchType(shlok, query)
                            )
                        )
                    }
                }
            } catch (e: Exception) {
                // Continue with next chapter if one fails
                continue
            }
        }
        
        return results.sortedBy { it.matchType.priority }
    }
    
    /**
     * Search for chapters that contain shloks matching the query
     * @param query Search query in Hindi or Hinglish
     * @return List of chapters that contain matching shloks
     */
    suspend fun searchChaptersByShlok(query: String): List<Chapter> {
        if (query.isEmpty()) return emptyList()
        
        val matchingChapters = mutableSetOf<Chapter>()
        val chapters = getChapters().first()
        
        for (chapter in chapters) {
            try {
                val shloks = getShloksByChapter(chapter.chapter).first()
                
                if (shloks.any { matchesSearchQuery(it, query) }) {
                    matchingChapters.add(chapter)
                }
            } catch (e: Exception) {
                continue
            }
        }
        
        return matchingChapters.toList()
    }
    
    /**
     * Search for shloks within a specific chapter
     * @param chapter Chapter number
     * @param query Search query in Hindi or Hinglish
     * @return List of matching shloks
     */
    suspend fun searchShloksInChapter(chapter: Int, query: String): List<Shlok> {
        if (query.isEmpty()) return emptyList()
        
        return try {
            val shloks = getShloksByChapter(chapter).first()
            shloks.filter { matchesSearchQuery(it, query) }
        } catch (e: Exception) {
            emptyList()
        }
    }
    
    /**
     * Check if a shlok matches the search query
     */
    private fun matchesSearchQuery(shlok: Shlok, query: String): Boolean {
        val searchQueries = com.vik.sbg.util.HinglishTransliterator.createSearchQueries(query)
        
        return searchQueries.any { searchQuery ->
            val lowerQuery = searchQuery.lowercase()
            
            shlok.number.toString().contains(lowerQuery) ||
            shlok.text.lowercase().contains(lowerQuery) ||
            shlok.meaning.lowercase().contains(lowerQuery) ||
            shlok.practicalMeaning.lowercase().contains(lowerQuery) ||
            shlok.examples.any { example ->
                example.title.lowercase().contains(lowerQuery) ||
                example.description.lowercase().contains(lowerQuery)
            } ||
            shlok.lifeLessons.any { lesson ->
                lesson.lowercase().contains(lowerQuery)
            }
        }
    }
    
    /**
     * Determine the type of match for ranking results
     */
    private fun determineMatchType(shlok: Shlok, query: String): MatchType {
        val searchQueries = com.vik.sbg.util.HinglishTransliterator.createSearchQueries(query)
        
        for (searchQuery in searchQueries) {
            val lowerQuery = searchQuery.lowercase()
            
            // Exact match in shlok text (highest priority)
            if (shlok.text.lowercase().contains(lowerQuery)) {
                return MatchType.EXACT_SHLOK_TEXT
            }
            
            // Match in meaning (high priority)
            if (shlok.meaning.lowercase().contains(lowerQuery)) {
                return MatchType.MEANING
            }
            
            // Match in practical meaning (medium priority)
            if (shlok.practicalMeaning.lowercase().contains(lowerQuery)) {
                return MatchType.PRACTICAL_MEANING
            }
            
            // Match in examples (lower priority)
            if (shlok.examples.any { example ->
                example.title.lowercase().contains(lowerQuery) ||
                example.description.lowercase().contains(lowerQuery)
            }) {
                return MatchType.EXAMPLES
            }
            
            // Match in life lessons (lowest priority)
            if (shlok.lifeLessons.any { lesson ->
                lesson.lowercase().contains(lowerQuery)
            }) {
                return MatchType.LIFE_LESSONS
            }
        }
        
        return MatchType.NO_MATCH
    }
}
