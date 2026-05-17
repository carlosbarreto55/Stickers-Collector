package com.example.fwc_2026.presentation.missingcards

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.fwc_2026.domain.usecase.GetMissingStickersUseCase
import com.example.fwc_2026.domain.usecase.SetStickerQuantityUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MissingCardsViewModel @Inject constructor(
    private val getMissingStickersUseCase: GetMissingStickersUseCase,
    private val setStickerQuantityUseCase: SetStickerQuantityUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(MissingCardsUiState())
    val state: StateFlow<MissingCardsUiState> = _state.asStateFlow()

    private val _effects = Channel<MissingCardsEffect>(Channel.BUFFERED)
    val effects = _effects.receiveAsFlow()

    init {
        observeStickers()
    }

    private fun observeStickers() {
        viewModelScope.launch {
            getMissingStickersUseCase().collect { stickers ->
                _state.update { it.copy(isLoading = false, stickers = stickers) }
            }
        }
    }

    fun onAction(action: MissingCardsAction) {
        when (action) {
            is MissingCardsAction.OnStickerClick -> {
                viewModelScope.launch {
                    _effects.send(MissingCardsEffect.ShowUpdateSheet(action.stickerId))
                }
            }
            is MissingCardsAction.OnQuantityChange -> {
                viewModelScope.launch {
                    try {
                        setStickerQuantityUseCase(action.stickerId, action.newQuantity)
                    } catch (e: Exception) {
                        _effects.send(MissingCardsEffect.ShowError("Failed to update quantity: ${e.message}"))
                    }
                }
            }
            MissingCardsAction.OnDismissSheet -> {
                viewModelScope.launch {
                    _effects.send(MissingCardsEffect.HideUpdateSheet)
                }
            }
        }
    }
}
