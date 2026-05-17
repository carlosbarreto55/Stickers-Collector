package com.example.fwc_2026.presentation.allcards

sealed interface AllCardsEffect {
    data class ShowError(val message: String) : AllCardsEffect
    data class NavigateToAddSticker(val categoryCode: String? = null) : AllCardsEffect
}