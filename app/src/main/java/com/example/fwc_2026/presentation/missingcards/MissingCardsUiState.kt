package com.example.fwc_2026.presentation.missingcards

import com.example.fwc_2026.domain.model.Sticker

data class MissingCardsUiState(
    val isLoading: Boolean = true,
    val stickers: List<Sticker> = emptyList(),
    val error: String? = null
)
