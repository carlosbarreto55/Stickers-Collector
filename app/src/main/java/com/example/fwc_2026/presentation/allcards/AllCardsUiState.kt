package com.example.fwc_2026.presentation.allcards

import com.example.fwc_2026.domain.model.CollectionStats

data class AllCardsUiState(
    val isLoading: Boolean = true,
    val stats: CollectionStats = CollectionStats(
        totalStickers = 980,
        ownedUnique = 0,
        ownedTotal = 0,
        missingCount = 0,
        repeatedCount = 0
    ),
    val error: String? = null
)