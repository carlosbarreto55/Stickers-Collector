package com.example.fwc_2026.presentation.repeatedcards

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.fwc_2026.domain.usecase.DecrementStickerUseCase
import com.example.fwc_2026.domain.usecase.GetRepeatedStickersUseCase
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
class RepeatedCardsViewModel @Inject constructor(
    private val getRepeatedStickersUseCase: GetRepeatedStickersUseCase,
    private val decrementStickerUseCase: DecrementStickerUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(RepeatedCardsUiState())
    val state: StateFlow<RepeatedCardsUiState> = _state.asStateFlow()

    private val _effects = Channel<RepeatedCardsEffect>(Channel.BUFFERED)
    val effects = _effects.receiveAsFlow()

    init {
        observeStickers()
    }

    private fun observeStickers() {
        viewModelScope.launch {
            getRepeatedStickersUseCase().collect { stickers ->
                _state.update { it.copy(isLoading = false, stickers = stickers) }
            }
        }
    }

    fun onAction(action: RepeatedCardsAction) {
        when (action) {
            is RepeatedCardsAction.OnStickerClick -> {
                viewModelScope.launch {
                    val sticker = _state.value.stickers.find { it.id == action.stickerId }
                    if (sticker != null) {
                        _effects.send(
                            RepeatedCardsEffect.ShowConfirmDialog(
                                stickerId = action.stickerId,
                                label = sticker.displayLabel
                            )
                        )
                    }
                }
            }
            is RepeatedCardsAction.OnConfirmDecrement -> {
                viewModelScope.launch {
                    try {
                        decrementStickerUseCase(action.stickerId)
                        _effects.send(RepeatedCardsEffect.HideConfirmDialog)
                    } catch (e: Exception) {
                        _effects.send(RepeatedCardsEffect.ShowError("Failed to remove sticker: ${e.message}"))
                    }
                }
            }
            RepeatedCardsAction.OnDismissDialog -> {
                viewModelScope.launch {
                    _effects.send(RepeatedCardsEffect.HideConfirmDialog)
                }
            }
        }
    }
}
