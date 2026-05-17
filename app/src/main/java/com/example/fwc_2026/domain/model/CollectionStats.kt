package com.example.fwc_2026.domain.model

data class CollectionStats(
    val totalStickers: Int,
    val ownedUnique: Int,
    val ownedTotal: Int,
    val missingCount: Int,
    val repeatedCount: Int
) {
    val completionPercentage: Float
        get() = if (totalStickers > 0) (ownedUnique.toFloat() / totalStickers.toFloat()) * 100f else 0f
}
