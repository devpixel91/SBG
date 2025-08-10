package com.vik.sbg.domain.usecase

import com.vik.sbg.domain.repository.ChapterRepository
import com.vik.sbg.domain.repository.SearchResult
import javax.inject.Inject

class GlobalSearchUseCase @Inject constructor(
    private val chapterRepository: ChapterRepository
) {
    suspend operator fun invoke(query: String): List<SearchResult> {
        return chapterRepository.globalSearch(query)
    }
}
