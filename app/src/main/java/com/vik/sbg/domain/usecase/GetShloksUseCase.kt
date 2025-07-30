package com.vik.sbg.domain.usecase


import com.vik.sbg.domain.model.Shlok
import com.vik.sbg.domain.repository.ShlokRepository
import kotlinx.coroutines.flow.Flow

class GetShloksUseCase(private val repository: ShlokRepository) {
    suspend operator fun invoke(chapter: Int): Flow<List<Shlok>> =
        repository.getShloksByChapter(chapter)
}
