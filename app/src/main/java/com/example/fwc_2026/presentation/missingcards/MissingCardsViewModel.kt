package com.example.fwc_2026.presentation.missingcards

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import com.example.fwc_2026.domain.model.Sticker
import com.example.fwc_2026.domain.model.StickerListItem
import com.example.fwc_2026.domain.usecase.GetMissingStickersPagedUseCase
import com.example.fwc_2026.domain.usecase.GetStickerByIdUseCase
import com.example.fwc_2026.domain.usecase.SetStickerQuantityUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MissingCardsViewModel @Inject constructor(
    private val getMissingStickersPagedUseCase: GetMissingStickersPagedUseCase,
    private val getStickerByIdUseCase: GetStickerByIdUseCase,
    private val setStickerQuantityUseCase: SetStickerQuantityUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(MissingCardsUiState())
    val state: StateFlow<MissingCardsUiState> = _state.asStateFlow()

    private val _effects = Channel<MissingCardsEffect>(Channel.BUFFERED)
    val effects = _effects.receiveAsFlow()

    val stickers: Flow<PagingData<StickerListItem>> = getMissingStickersPagedUseCase()
        .cachedIn(viewModelScope)

    private val _selectedStickerId = MutableStateFlow<String?>(null)
    val selectedSticker: StateFlow<Sticker?> = _selectedStickerId
        .flatMapLatest { id ->
            if (id != null) getStickerByIdUseCase(id) else flowOf(null)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    init {
        observeStickers()
    }

    private fun observeStickers() {
        viewModelScope.launch {
            getMissingStickersPagedUseCase().collect {
                _state.update { current -> current.copy(isLoading = false) }
            }
        }
    }

    fun onAction(action: MissingCardsAction) {
        when (action) {
            is MissingCardsAction.OnStickerClick -> {
                _selectedStickerId.value = action.stickerId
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
                _selectedStickerId.value = null
            }
        }
    }
}
