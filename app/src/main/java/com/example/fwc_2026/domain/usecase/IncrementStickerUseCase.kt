package com.example.fwc_2026.domain.usecase

import com.example.fwc_2026.domain.repository.StickerRepository
import javax.inject.Inject

class IncrementStickerUseCase @Inject constructor(
    private val repository: StickerRepository
) {
    suspend operator fun invoke(stickerId: String) {
        repository.incrementStickerQuantity(stickerId)
    }
}
