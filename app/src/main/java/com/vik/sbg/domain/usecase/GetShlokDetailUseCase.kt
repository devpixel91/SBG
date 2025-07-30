package com.vik.sbg.domain.usecase

import com.vik.sbg.domain.model.Shlok
import com.vik.sbg.domain.repository.ShlokRepository


class GetShlokDetailUseCase(private val repository: ShlokRepository) {
    suspend operator fun invoke(chapter: Int, shlokNumber: Int): Shlok? =
        repository.getShlokDetail(chapter, shlokNumber)
}
