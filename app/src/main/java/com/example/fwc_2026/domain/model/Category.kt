package com.example.fwc_2026.domain.model

data class Category(
    val code: String,
    val name: String,
    val type: CategoryType,
    val stickerCount: Int
)

enum class CategoryType {
    SPECIAL,
    NATIONAL_TEAM
}
