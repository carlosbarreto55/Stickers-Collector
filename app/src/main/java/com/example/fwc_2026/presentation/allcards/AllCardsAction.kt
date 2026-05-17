package com.example.fwc_2026.presentation.allcards

sealed interface AllCardsAction {
    data class OnStickerClick(val stickerId: String) : AllCardsAction
    data class OnQuantityChange(val stickerId: String, val newQuantity: Int) : AllCardsAction
    data class OnAddSticker(val categoryCode: String, val number: Int) : AllCardsAction
    data object OnAddButtonClick : AllCardsAction
    data object OnDismissSheet : AllCardsAction
}
