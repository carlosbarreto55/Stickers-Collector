package com.example.fwc_2026.domain.usecase

import com.example.fwc_2026.domain.model.CollectionStats
import com.example.fwc_2026.domain.repository.StickerRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetCollectionStatsUseCase @Inject constructor(
    private val repository: StickerRepository
) {
    operator fun invoke(): Flow<CollectionStats> = repository.getCollectionStats()
}
