package com.example.fwc_2026.domain.repository

import androidx.paging.PagingData
import com.example.fwc_2026.domain.model.CollectionStats
import com.example.fwc_2026.domain.model.Sticker
import com.example.fwc_2026.domain.model.StickerListItem
import kotlinx.coroutines.flow.Flow

interface StickerRepository {
    fun getAllStickers(): Flow<List<Sticker>>
    fun getAllStickersPaged(): Flow<PagingData<StickerListItem>>
    fun getMissingStickers(): Flow<List<Sticker>>
    fun getMissingStickersPaged(): Flow<PagingData<StickerListItem>>
    fun getRepeatedStickers(): Flow<List<Sticker>>
    fun getStickerById(stickerId: String): Flow<Sticker?>
    fun getCollectionStats(): Flow<CollectionStats>
    suspend fun incrementStickerQuantity(stickerId: String)
    suspend fun decrementStickerQuantity(stickerId: String)
    suspend fun setStickerQuantity(stickerId: String, quantity: Int)
    suspend fun seedDatabaseIfNeeded()
}
