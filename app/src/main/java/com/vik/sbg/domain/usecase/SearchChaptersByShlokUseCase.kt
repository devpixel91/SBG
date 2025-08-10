package com.vik.sbg.domain.usecase

import com.vik.sbg.domain.model.Chapter
import com.vik.sbg.domain.repository.ChapterRepository
import javax.inject.Inject

class SearchChaptersByShlokUseCase @Inject constructor(
    private val chapterRepository: ChapterRepository
) {
    suspend operator fun invoke(query: String): List<Chapter> {
        return chapterRepository.searchChaptersByShlok(query)
    }
}
