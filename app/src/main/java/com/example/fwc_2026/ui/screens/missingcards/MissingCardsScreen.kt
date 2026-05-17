package com.example.fwc_2026.ui.screens.missingcards

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.fwc_2026.domain.model.Sticker
import com.example.fwc_2026.presentation.missingcards.MissingCardsAction
import com.example.fwc_2026.presentation.missingcards.MissingCardsEffect
import com.example.fwc_2026.presentation.missingcards.MissingCardsUiState
import com.example.fwc_2026.presentation.missingcards.MissingCardsViewModel
import com.example.fwc_2026.ui.components.CategorySection
import com.example.fwc_2026.ui.components.UpdateStickerSheet
import com.example.fwc_2026.ui.theme.FWC2026Theme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MissingCardsScreen(
    viewModel: MissingCardsViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    var selectedStickerId by rememberSaveable { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        viewModel.effects.collect { effect ->
            when (effect) {
                is MissingCardsEffect.ShowError -> {
                    snackbarHostState.showSnackbar(effect.message)
                }
                is MissingCardsEffect.ShowUpdateSheet -> {
                    selectedStickerId = effect.stickerId
                }
                MissingCardsEffect.HideUpdateSheet -> {
                    selectedStickerId = null
                }
            }
        }
    }

    val selectedSticker = remember(state.stickers, selectedStickerId) {
        state.stickers.find { it.id == selectedStickerId }
    }

    MissingCardsContent(
        state = state,
        snackbarHostState = snackbarHostState,
        selectedSticker = selectedSticker,
        onAction = viewModel::onAction
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MissingCardsContent(
    state: MissingCardsUiState,
    snackbarHostState: SnackbarHostState,
    selectedSticker: Sticker?,
    onAction: (MissingCardsAction) -> Unit
) {
    val groupedStickers = state.stickers.groupBy { it.categoryCode }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(text = "Missing Cards") }
            )
        },
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            if (state.isLoading) {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
            } else if (state.stickers.isEmpty()) {
                Text(
                    text = "No missing stickers! Your collection is complete.",
                    modifier = Modifier.align(Alignment.Center),
                    style = MaterialTheme.typography.bodyLarge
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(
                        items = groupedStickers.toList(),
                        key = { it.first }
                    ) { (categoryCode, stickers) ->
                        val categoryName = stickers.firstOrNull()?.categoryName ?: categoryCode
                        CategorySection(
                            categoryName = categoryName,
                            stickers = stickers,
                            onStickerClick = { stickerId ->
                                onAction(MissingCardsAction.OnStickerClick(stickerId))
                            }
                        )
                    }
                }
            }
        }

        if (selectedSticker != null) {
            UpdateStickerSheet(
                sticker = selectedSticker,
                onQuantityChange = { newQuantity ->
                    onAction(MissingCardsAction.OnQuantityChange(selectedSticker.id, newQuantity))
                },
                onDismiss = { onAction(MissingCardsAction.OnDismissSheet) }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Preview(showBackground = true)
@Composable
private fun MissingCardsContentPreview() {
    FWC2026Theme {
        MissingCardsContent(
            state = MissingCardsUiState(
                isLoading = false,
                stickers = (6..20).map {
                    Sticker(
                        id = "ARG_$it",
                        categoryCode = "ARG",
                        categoryName = "Argentina",
                        number = it,
                        quantity = 0,
                        isFoil = it == 1
                    )
                }
            ),
            snackbarHostState = remember { SnackbarHostState() },
            selectedSticker = null,
            onAction = {}
        )
    }
}
