package com.vik.sbg.data.repository


import com.vik.sbg.data.local.LocalDataSource
import com.vik.sbg.data.remote.FirebaseDataSource
import com.vik.sbg.domain.model.Shlok
import com.vik.sbg.domain.repository.ShlokRepository
import kotlinx.coroutines.flow.Flow

class ShlokRepositoryImpl(
    private val dataSource: LocalDataSource,
    firebaseDataSource: FirebaseDataSource
) : ShlokRepository {
    override suspend fun getShloksByChapter(chapter: Int): Flow<List<Shlok>> {
        return dataSource.getShloksByChapter(chapter)
    }

    override suspend fun getShlokDetail(chapter: Int, shlokNumber: Int): Shlok? {
        return dataSource.getShlokDetail(chapter, shlokNumber)
    }
    
    override suspend fun searchShloksInChapter(chapter: Int, query: String): List<Shlok> {
        return dataSource.searchShloksInChapter(chapter, query)
    }
}
