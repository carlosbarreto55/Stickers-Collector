package com.example.fwc_2026.ui.screens.missingcards

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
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
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.paging.LoadState
import androidx.paging.PagingData
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import com.example.fwc_2026.domain.model.Sticker
import kotlinx.coroutines.flow.flowOf
import com.example.fwc_2026.domain.model.StickerListItem
import com.example.fwc_2026.presentation.missingcards.MissingCardsAction
import com.example.fwc_2026.presentation.missingcards.MissingCardsEffect
import com.example.fwc_2026.presentation.missingcards.MissingCardsUiState
import com.example.fwc_2026.presentation.missingcards.MissingCardsViewModel
import com.example.fwc_2026.ui.components.StickerSlot
import com.example.fwc_2026.ui.components.UpdateStickerSheet
import com.example.fwc_2026.ui.theme.FWC2026Theme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MissingCardsScreen(
    viewModel: MissingCardsViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val lazyPagingItems = viewModel.stickers.collectAsLazyPagingItems()
    val selectedSticker by viewModel.selectedSticker.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        viewModel.effects.collect { effect ->
            when (effect) {
                is MissingCardsEffect.ShowError -> {
                    snackbarHostState.showSnackbar(effect.message)
                }
            }
        }
    }

    MissingCardsContent(
        lazyPagingItems = lazyPagingItems,
        state = state,
        selectedSticker = selectedSticker,
        snackbarHostState = snackbarHostState,
        onAction = viewModel::onAction
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MissingCardsContent(
    lazyPagingItems: LazyPagingItems<StickerListItem>,
    state: MissingCardsUiState,
    selectedSticker: Sticker?,
    snackbarHostState: SnackbarHostState,
    onAction: (MissingCardsAction) -> Unit
) {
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
            when {
                state.isLoading -> {
                    CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                }
                lazyPagingItems.itemCount == 0 && lazyPagingItems.loadState.refresh is LoadState.NotLoading -> {
                    Text(
                        text = "No missing stickers! Your collection is complete.",
                        modifier = Modifier.align(Alignment.Center),
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
                else -> {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(5),
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(
                            count = lazyPagingItems.itemCount,
                            key = { index -> lazyPagingItems[index]?.id ?: index },
                            span = { index ->
                                when (lazyPagingItems[index]) {
                                    is StickerListItem.CategoryHeader -> GridItemSpan(maxCurrentLineSpan)
                                    else -> GridItemSpan(1)
                                }
                            }
                        ) { index ->
                            when (val item = lazyPagingItems[index]) {
                                is StickerListItem.CategoryHeader -> {
                                    Text(
                                        text = item.categoryName,
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onBackground,
                                        modifier = Modifier.padding(vertical = 12.dp)
                                    )
                                }
                                is StickerListItem.StickerItem -> {
                                    StickerSlot(
                                        sticker = item.sticker,
                                        onClick = { onAction(MissingCardsAction.OnStickerClick(item.sticker.id)) }
                                    )
                                }
                                null -> {
                                    Box(modifier = Modifier.height(64.dp))
                                }
                            }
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
}

@OptIn(ExperimentalMaterial3Api::class)
@Preview(showBackground = true)
@Composable
private fun MissingCardsContentPreview() {
    FWC2026Theme {
        val emptyItems = flowOf(PagingData.empty<StickerListItem>()).collectAsLazyPagingItems()
        MissingCardsContent(
            lazyPagingItems = emptyItems,
            state = MissingCardsUiState(isLoading = false),
            selectedSticker = null,
            snackbarHostState = remember { SnackbarHostState() },
            onAction = {}
        )
    }
}
