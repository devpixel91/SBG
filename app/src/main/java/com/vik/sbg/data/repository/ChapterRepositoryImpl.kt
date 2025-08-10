package com.vik.sbg.data.repository

import com.vik.sbg.data.local.LocalDataSource
import com.vik.sbg.data.remote.FirebaseDataSource
import com.vik.sbg.domain.model.Chapter
import com.vik.sbg.domain.repository.ChapterRepository
import com.vik.sbg.domain.repository.SearchResult
import com.vik.sbg.domain.repository.MatchType
import kotlinx.coroutines.flow.Flow

class ChapterRepositoryImpl(
    private val dataSource: LocalDataSource,
    firebaseDataSource: FirebaseDataSource
) : ChapterRepository {
    override suspend fun getAllChapters(): Flow<List<Chapter>> {
        return dataSource.getChapters()
    }
    
    override suspend fun searchChaptersByShlok(query: String): List<Chapter> {
        return dataSource.searchChaptersByShlok(query)
    }
    
    override suspend fun globalSearch(query: String): List<SearchResult> {
        return dataSource.globalSearch(query)
    }
}
