package com.vik.sbg.domain.usecase

import com.vik.sbg.data.local.DailyShlokEntity
import com.vik.sbg.util.DailyShlokService
import javax.inject.Inject

class GetDailyShlokUseCase @Inject constructor(
    private val dailyShlokService: DailyShlokService
) {
    suspend operator fun invoke(): DailyShlokEntity {
        return dailyShlokService.getDailyShlok()
    }
} 