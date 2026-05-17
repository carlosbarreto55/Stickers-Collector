package com.example.fwc_2026.presentation.repeatedcards

sealed interface RepeatedCardsAction {
    data class OnStickerClick(val stickerId: String) : RepeatedCardsAction
    data class OnConfirmDecrement(val stickerId: String) : RepeatedCardsAction
    data object OnDismissDialog : RepeatedCardsAction
}
