package com.example.fwc_2026.data.local

import androidx.paging.PagingSource
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface StickerDao {
    @Query("SELECT * FROM stickers ORDER BY categoryCode, number")
    fun getAllStickers(): Flow<List<StickerEntity>>

    @Query("SELECT * FROM stickers ORDER BY categoryCode, number")
    fun getAllStickersPaged(): PagingSource<Int, StickerEntity>

    @Query("SELECT * FROM stickers WHERE quantity = 0 ORDER BY categoryCode, number")
    fun getMissingStickers(): Flow<List<StickerEntity>>

    @Query("SELECT * FROM stickers WHERE quantity = 0 ORDER BY categoryCode, number")
    fun getMissingStickersPaged(): PagingSource<Int, StickerEntity>

    @Query("SELECT * FROM stickers WHERE quantity > 1 ORDER BY categoryCode, number")
    fun getRepeatedStickers(): Flow<List<StickerEntity>>

    @Query("UPDATE stickers SET quantity = quantity + 1 WHERE id = :stickerId")
    suspend fun incrementQuantity(stickerId: String)

    @Query("UPDATE stickers SET quantity = quantity - 1 WHERE id = :stickerId AND quantity > 0")
    suspend fun decrementQuantity(stickerId: String)

    @Query("UPDATE stickers SET quantity = :quantity WHERE id = :stickerId")
    suspend fun setQuantity(stickerId: String, quantity: Int)

    @Query("SELECT COUNT(*) FROM stickers WHERE quantity > 0")
    fun getOwnedUniqueCount(): Flow<Int>

    @Query("SELECT SUM(quantity) FROM stickers")
    fun getOwnedTotalCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM stickers WHERE quantity = 0")
    fun getMissingCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM stickers WHERE quantity > 1")
    fun getRepeatedCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM stickers")
    suspend fun getStickerCount(): Int

    @Query("SELECT * FROM stickers WHERE id = :stickerId")
    fun getStickerById(stickerId: String): Flow<StickerEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(stickers: List<StickerEntity>)
}
