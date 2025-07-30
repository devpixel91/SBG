package com.vik.sbg.domain.repository


import com.vik.sbg.domain.model.Shlok
import kotlinx.coroutines.flow.Flow

interface ShlokRepository {
    suspend fun getShloksByChapter(chapter: Int): Flow<List<Shlok>>
    suspend fun getShlokDetail(chapter: Int, shlokNumber: Int): Shlok?
}
