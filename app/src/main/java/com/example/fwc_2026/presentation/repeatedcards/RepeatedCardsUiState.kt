package com.example.fwc_2026.presentation.repeatedcards

import com.example.fwc_2026.domain.model.Sticker

data class RepeatedCardsUiState(
    val isLoading: Boolean = true,
    val stickers: List<Sticker> = emptyList(),
    val error: String? = null
)
