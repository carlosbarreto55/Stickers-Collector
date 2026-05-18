package com.example.fwc_2026.domain.usecase

import androidx.paging.PagingData
import com.example.fwc_2026.domain.model.StickerListItem
import com.example.fwc_2026.domain.repository.StickerRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetMissingStickersPagedUseCase @Inject constructor(
    private val repository: StickerRepository
) {
    operator fun invoke(): Flow<PagingData<StickerListItem>> = repository.getMissingStickersPaged()
}
