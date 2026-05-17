package com.example.fwc_2026.domain.model

sealed interface StickerListItem {
    val id: String

    data class CategoryHeader(
        val categoryCode: String,
        val categoryName: String
    ) : StickerListItem {
        override val id: String = "header_$categoryCode"
    }

    data class StickerItem(
        val sticker: Sticker
    ) : StickerListItem {
        override val id: String = sticker.id
    }
}