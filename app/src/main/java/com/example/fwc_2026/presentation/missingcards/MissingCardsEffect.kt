package com.example.fwc_2026.presentation.missingcards

sealed interface MissingCardsEffect {
    data class ShowError(val message: String) : MissingCardsEffect
}
