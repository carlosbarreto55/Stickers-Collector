package com.example.fwc_2026.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "stickers")
data class StickerEntity(
    @PrimaryKey val id: String,
    val categoryCode: String,
    val categoryName: String,
    val number: Int,
    val quantity: Int,
    val isFoil: Boolean
)
