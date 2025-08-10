package com.vik.sbg.util

import com.vik.sbg.domain.model.Shlok

/**
 * Utility class for enhanced search functionality with Hinglish support
 * This allows users to search using both Hindi and English characters
 */
object SearchHelper {
    
    /**
     * Searches through a list of shloks using the given query
     * Supports both Hindi and Hinglish typing
     * 
     * @param shloks List of shloks to search through
     * @param query Search query (can be in Hindi or Hinglish)
     * @return Filtered list of shloks that match the search criteria
     */
    fun searchShloks(shloks: List<Shlok>, query: String): List<Shlok> {
        if (query.isEmpty()) return shloks
        
        // Create multiple search queries for better matching
        val searchQueries = HinglishTransliterator.createSearchQueries(query)
        
        // Debug logging
        android.util.Log.d("SearchHelper", "Original query: '$query'")
        android.util.Log.d("SearchHelper", "Generated search queries: $searchQueries")
        
        return shloks.filter { shlok ->
            searchQueries.any { searchQuery ->
                matchesShlok(shlok, searchQuery)
            }
        }
    }
    
    /**
     * Checks if a shlok matches the given search query
     * 
     * @param shlok The shlok to check
     * @param query The search query
     * @return true if the shlok matches the query, false otherwise
     */
    private fun matchesShlok(shlok: Shlok, query: String): Boolean {
        if (query.isEmpty()) return true
        
        val lowerQuery = query.lowercase()
        
        // Search in shlok number
        if (shlok.number.toString().contains(lowerQuery)) {
            return true
        }
        
        // Search in shlok text (Sanskrit)
        if (shlok.text.lowercase().contains(lowerQuery)) {
            return true
        }
        
        // Search in meaning (Hindi)
        if (shlok.meaning.lowercase().contains(lowerQuery)) {
            return true
        }
        
        // Search in practical meaning (Hindi)
        if (shlok.practicalMeaning.lowercase().contains(lowerQuery)) {
            return true
        }
        
        // Search in examples
        if (shlok.examples.any { example ->
            example.title.lowercase().contains(lowerQuery) ||
            example.description.lowercase().contains(lowerQuery)
        }) {
            return true
        }
        
        // Search in life lessons
        if (shlok.lifeLessons.any { lesson ->
            lesson.lowercase().contains(lowerQuery)
        }) {
            return true
        }
        
        return false
    }
    
    /**
     * Searches through a list of chapters using the given query
     * Supports both Hindi and Hinglish typing
     * 
     * @param chapters List of chapters to search through
     * @param query Search query (can be in Hindi or Hinglish)
     * @return Filtered list of chapters that match the search criteria
     */
    fun searchChapters(chapters: List<com.vik.sbg.domain.model.Chapter>, query: String): List<com.vik.sbg.domain.model.Chapter> {
        if (query.isEmpty()) return chapters
        
        // Create multiple search queries for better matching
        val searchQueries = HinglishTransliterator.createSearchQueries(query)
        
        return chapters.filter { chapter ->
            searchQueries.any { searchQuery ->
                matchesChapter(chapter, searchQuery)
            }
        }
    }
    
    /**
     * Checks if a chapter matches the given search query
     * 
     * @param chapter The chapter to check
     * @param query The search query
     * @return true if the chapter matches the query, false otherwise
     */
    private fun matchesChapter(chapter: com.vik.sbg.domain.model.Chapter, query: String): Boolean {
        if (query.isEmpty()) return true
        
        val lowerQuery = query.lowercase()
        
        // Search in chapter number
        if (chapter.chapter.toString().contains(lowerQuery)) {
            return true
        }
        
        // Search in chapter title
        if (chapter.title.lowercase().contains(lowerQuery)) {
            return true
        }
        
        // Search in total shlok count
        if (chapter.totalShlok.toString().contains(lowerQuery)) {
            return true
        }
        
        return false
    }
    
    /**
     * Searches through a list of favorite shloks using the given query
     * Supports both Hindi and Hinglish typing
     * 
     * @param favorites List of favorite shloks to search through
     * @param query Search query (can be in Hindi or Hinglish)
     * @return Filtered list of favorite shloks that match the search criteria
     */
    fun searchFavorites(favorites: List<com.vik.sbg.data.local.FavoriteShlok>, query: String): List<com.vik.sbg.data.local.FavoriteShlok> {
        if (query.isEmpty()) return favorites
        
        // Create multiple search queries for better matching
        val searchQueries = HinglishTransliterator.createSearchQueries(query)
        
        return favorites.filter { favorite ->
            searchQueries.any { searchQuery ->
                matchesFavorite(favorite, searchQuery)
            }
        }
    }
    
    /**
     * Checks if a favorite shlok matches the given search query
     * 
     * @param favorite The favorite shlok to check
     * @param query The search query
     * @return true if the favorite shlok matches the query, false otherwise
     */
    private fun matchesFavorite(favorite: com.vik.sbg.data.local.FavoriteShlok, query: String): Boolean {
        if (query.isEmpty()) return true
        
        val lowerQuery = query.lowercase()
        
        // Search in chapter number
        if (favorite.chapterNumber.toString().contains(lowerQuery)) {
            return true
        }
        
        // Search in shlok number
        if (favorite.shlokNumber.toString().contains(lowerQuery)) {
            return true
        }
        
        // Search in chapter title
        if (favorite.chapterTitle.lowercase().contains(lowerQuery)) {
            return true
        }
        
        // Search in shlok text
        if (favorite.shlokText.lowercase().contains(lowerQuery)) {
            return true
        }
        
        // Search in shlok meaning
        if (favorite.shlokMeaning.lowercase().contains(lowerQuery)) {
            return true
        }
        
        return false
    }
    
    /**
     * Highlights search terms in the given text
     * This can be used to show users where their search terms appear
     * 
     * @param text The text to highlight
     * @param query The search query
     * @return The text with highlighted search terms (basic implementation)
     */
    fun highlightSearchTerms(text: String, query: String): String {
        if (query.isEmpty()) return text
        
        val searchQueries = HinglishTransliterator.createSearchQueries(query)
        var highlightedText = text
        
        for (searchQuery in searchQueries) {
            if (searchQuery.isNotEmpty()) {
                // Simple highlighting - in a real app, you might want to use SpannableString
                highlightedText = highlightedText.replace(
                    searchQuery,
                    "**$searchQuery**",
                    ignoreCase = true
                )
            }
        }
        
        return highlightedText
    }
}
