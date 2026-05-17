package com.example.fwc_2026.ui.screens.allcards

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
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
import com.example.fwc_2026.domain.model.CollectionStats
import com.example.fwc_2026.domain.model.Sticker
import com.example.fwc_2026.domain.model.StickerListItem
import com.example.fwc_2026.presentation.allcards.AllCardsAction
import com.example.fwc_2026.presentation.allcards.AllCardsEffect
import com.example.fwc_2026.presentation.allcards.AllCardsUiState
import com.example.fwc_2026.presentation.allcards.AllCardsViewModel
import com.example.fwc_2026.ui.components.StickerSlot
import com.example.fwc_2026.ui.components.UpdateStickerSheet
import com.example.fwc_2026.ui.theme.FWC2026Theme
import kotlinx.coroutines.flow.flowOf

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AllCardsScreen(
    viewModel: AllCardsViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val lazyPagingItems = viewModel.stickers.collectAsLazyPagingItems()
    val selectedSticker by viewModel.selectedSticker.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        viewModel.effects.collect { effect ->
            when (effect) {
                is AllCardsEffect.ShowError -> {
                    snackbarHostState.showSnackbar(effect.message)
                }
                is AllCardsEffect.NavigateToAddSticker -> {
                    // TODO: Implement add sticker dialog/navigation
                }
            }
        }
    }

    AllCardsContent(
        lazyPagingItems = lazyPagingItems,
        state = state,
        selectedSticker = selectedSticker,
        snackbarHostState = snackbarHostState,
        onAction = viewModel::onAction
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AllCardsContent(
    lazyPagingItems: LazyPagingItems<StickerListItem>,
    state: AllCardsUiState,
    selectedSticker: Sticker?,
    snackbarHostState: SnackbarHostState,
    onAction: (AllCardsAction) -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(text = "All Cards") },
                actions = {
                    Text(
                        text = "%.1f%%".format(state.stats.completionPercentage),
                        modifier = Modifier.padding(end = 16.dp),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { onAction(AllCardsAction.OnAddButtonClick) }) {
                Icon(imageVector = Icons.Default.Add, contentDescription = "Add sticker")
            }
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
                        text = "No stickers found",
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
                        item(span = { GridItemSpan(maxCurrentLineSpan) }) {
                            CollectionStatsBar(stats = state.stats)
                        }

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
                                    CategoryHeaderRow(name = item.categoryName)
                                }
                                is StickerListItem.StickerItem -> {
                                    StickerSlot(
                                        sticker = item.sticker,
                                        onClick = { onAction(AllCardsAction.OnStickerClick(item.sticker.id)) }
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
                        onAction(AllCardsAction.OnQuantityChange(selectedSticker.id, newQuantity))
                    },
                    onDismiss = { onAction(AllCardsAction.OnDismissSheet) }
                )
            }
        }
    }
}

@Composable
private fun CategoryHeaderRow(
    name: String,
    modifier: Modifier = Modifier
) {
    Text(
        text = name,
        style = MaterialTheme.typography.titleLarge,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onBackground,
        modifier = modifier.padding(vertical = 12.dp)
    )
}

@Composable
private fun CollectionStatsBar(
    stats: CollectionStats,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
    ) {
        Text(
            text = "Collection Progress",
            style = MaterialTheme.typography.titleMedium
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "${stats.ownedUnique}/${stats.totalStickers} unique stickers (${stats.missingCount} missing, ${stats.repeatedCount} repeated)",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "Total owned: ${stats.ownedTotal}",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}