package com.vik.sbg.domain.usecase

import com.vik.sbg.domain.model.Shlok
import com.vik.sbg.domain.repository.ShlokRepository
import javax.inject.Inject

class SearchShloksInChapterUseCase @Inject constructor(
    private val shlokRepository: ShlokRepository
) {
    suspend operator fun invoke(chapter: Int, query: String): List<Shlok> {
        return shlokRepository.searchShloksInChapter(chapter, query)
    }
}
