package com.example.fwc_2026.domain.usecase

import com.example.fwc_2026.domain.repository.StickerRepository
import javax.inject.Inject

class SetStickerQuantityUseCase @Inject constructor(
    private val repository: StickerRepository
) {
    suspend operator fun invoke(stickerId: String, quantity: Int) {
        repository.setStickerQuantity(stickerId, quantity)
    }
}
