package com.example.fwc_2026.presentation.allcards

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import com.example.fwc_2026.domain.model.Sticker
import com.example.fwc_2026.domain.model.StickerListItem
import com.example.fwc_2026.domain.usecase.GetAllStickersPagedUseCase
import com.example.fwc_2026.domain.usecase.GetCollectionStatsUseCase
import com.example.fwc_2026.domain.usecase.GetStickerByIdUseCase
import com.example.fwc_2026.domain.usecase.IncrementStickerUseCase
import com.example.fwc_2026.domain.usecase.SeedDatabaseUseCase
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
class AllCardsViewModel @Inject constructor(
    private val getAllStickersPagedUseCase: GetAllStickersPagedUseCase,
    private val getCollectionStatsUseCase: GetCollectionStatsUseCase,
    private val getStickerByIdUseCase: GetStickerByIdUseCase,
    private val incrementStickerUseCase: IncrementStickerUseCase,
    private val setStickerQuantityUseCase: SetStickerQuantityUseCase,
    private val seedDatabaseUseCase: SeedDatabaseUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(AllCardsUiState())
    val state: StateFlow<AllCardsUiState> = _state.asStateFlow()

    private val _effects = Channel<AllCardsEffect>(Channel.BUFFERED)
    val effects = _effects.receiveAsFlow()

    val stickers: Flow<PagingData<StickerListItem>> = getAllStickersPagedUseCase()
        .cachedIn(viewModelScope)

    private val _selectedStickerId = MutableStateFlow<String?>(null)
    val selectedSticker: StateFlow<Sticker?> = _selectedStickerId
        .flatMapLatest { id ->
            if (id != null) getStickerByIdUseCase(id) else flowOf(null)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    init {
        viewModelScope.launch {
            try {
                seedDatabaseUseCase()
            } catch (e: Exception) {
                _effects.send(AllCardsEffect.ShowError("Failed to initialize database: ${e.message}"))
            }
        }
        observeStats()
    }

    private fun observeStats() {
        viewModelScope.launch {
            getCollectionStatsUseCase().collect { stats ->
                _state.update { it.copy(isLoading = false, stats = stats) }
            }
        }
    }

    fun onAction(action: AllCardsAction) {
        when (action) {
            is AllCardsAction.OnStickerClick -> {
                _selectedStickerId.value = action.stickerId
            }
            is AllCardsAction.OnQuantityChange -> {
                viewModelScope.launch {
                    try {
                        setStickerQuantityUseCase(action.stickerId, action.newQuantity)
                    } catch (e: Exception) {
                        _effects.send(AllCardsEffect.ShowError("Failed to update quantity: ${e.message}"))
                    }
                }
            }
            is AllCardsAction.OnAddSticker -> {
                viewModelScope.launch {
                    try {
                        val stickerId = "${action.categoryCode}_${action.number}"
                        incrementStickerUseCase(stickerId)
                    } catch (e: Exception) {
                        _effects.send(AllCardsEffect.ShowError("Failed to add sticker: ${e.message}"))
                    }
                }
            }
            AllCardsAction.OnAddButtonClick -> {
                viewModelScope.launch {
                    _effects.send(AllCardsEffect.NavigateToAddSticker())
                }
            }
            AllCardsAction.OnDismissSheet -> {
                _selectedStickerId.value = null
            }
        }
    }
}