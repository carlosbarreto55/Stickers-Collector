package com.example.fwc_2026.domain.usecase

import com.example.fwc_2026.domain.model.Sticker
import com.example.fwc_2026.domain.repository.StickerRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetStickerByIdUseCase @Inject constructor(
    private val repository: StickerRepository
) {
    operator fun invoke(stickerId: String): Flow<Sticker?> = repository.getStickerById(stickerId)
}