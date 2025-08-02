package com.vik.sbg.data.repository


import com.vik.sbg.data.local.LocalDataSource
import com.vik.sbg.data.remote.FirebaseDataSource
import com.vik.sbg.domain.model.Chapter
import com.vik.sbg.domain.repository.ChapterRepository
import kotlinx.coroutines.flow.Flow

class ChapterRepositoryImpl(
    private val dataSource: LocalDataSource,
    firebaseDataSource: FirebaseDataSource
) : ChapterRepository {
    override suspend fun getAllChapters(): Flow<List<Chapter>> {
        return dataSource.getChapters()
    }
}
