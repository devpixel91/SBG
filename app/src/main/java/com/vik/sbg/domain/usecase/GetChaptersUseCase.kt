package com.vik.sbg.domain.usecase


import com.vik.sbg.domain.model.Chapter
import com.vik.sbg.domain.repository.ChapterRepository
import kotlinx.coroutines.flow.Flow

class GetChaptersUseCase(private val repository: ChapterRepository) {
    suspend operator fun invoke(): Flow<List<Chapter>> = repository.getAllChapters()
}
