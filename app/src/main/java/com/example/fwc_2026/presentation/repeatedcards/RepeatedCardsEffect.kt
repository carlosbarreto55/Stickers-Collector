package com.example.fwc_2026.presentation.repeatedcards

sealed interface RepeatedCardsEffect {
    data class ShowError(val message: String) : RepeatedCardsEffect
    data class ShowConfirmDialog(val stickerId: String, val label: String) : RepeatedCardsEffect
    data object HideConfirmDialog : RepeatedCardsEffect
}
