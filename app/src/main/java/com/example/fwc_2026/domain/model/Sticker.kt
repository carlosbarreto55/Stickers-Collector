package com.example.fwc_2026.domain.model

data class Sticker(
    val id: String,
    val categoryCode: String,
    val categoryName: String,
    val number: Int,
    val quantity: Int,
    val isFoil: Boolean
) {
    val displayLabel: String
        get() = "$categoryCode $number"
}
