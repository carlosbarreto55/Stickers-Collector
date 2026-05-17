package com.example.fwc_2026.presentation.missingcards

sealed interface MissingCardsAction {
    data class OnStickerClick(val stickerId: String) : MissingCardsAction
    data class OnQuantityChange(val stickerId: String, val newQuantity: Int) : MissingCardsAction
    data object OnDismissSheet : MissingCardsAction
}
