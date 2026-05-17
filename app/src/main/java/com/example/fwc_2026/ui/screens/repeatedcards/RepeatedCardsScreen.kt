package com.example.fwc_2026.ui.screens.repeatedcards

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.fwc_2026.domain.model.Sticker
import com.example.fwc_2026.presentation.repeatedcards.RepeatedCardsAction
import com.example.fwc_2026.presentation.repeatedcards.RepeatedCardsEffect
import com.example.fwc_2026.presentation.repeatedcards.RepeatedCardsUiState
import com.example.fwc_2026.presentation.repeatedcards.RepeatedCardsViewModel
import com.example.fwc_2026.ui.components.ConfirmRemoveDialog
import com.example.fwc_2026.ui.theme.FWC2026Theme
import com.example.fwc_2026.ui.theme.OwnedGreen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RepeatedCardsScreen(
    viewModel: RepeatedCardsViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    var confirmDialogStickerId by rememberSaveable { mutableStateOf<String?>(null) }
    var confirmDialogLabel by rememberSaveable { mutableStateOf("") }

    LaunchedEffect(Unit) {
        viewModel.effects.collect { effect ->
            when (effect) {
                is RepeatedCardsEffect.ShowError -> {
                    snackbarHostState.showSnackbar(effect.message)
                }
                is RepeatedCardsEffect.ShowConfirmDialog -> {
                    confirmDialogStickerId = effect.stickerId
                    confirmDialogLabel = effect.label
                }
                RepeatedCardsEffect.HideConfirmDialog -> {
                    confirmDialogStickerId = null
                    confirmDialogLabel = ""
                }
            }
        }
    }

    RepeatedCardsContent(
        state = state,
        snackbarHostState = snackbarHostState,
        showConfirmDialog = confirmDialogStickerId != null,
        confirmDialogStickerId = confirmDialogStickerId,
        confirmDialogLabel = confirmDialogLabel,
        onAction = viewModel::onAction
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RepeatedCardsContent(
    state: RepeatedCardsUiState,
    snackbarHostState: SnackbarHostState,
    showConfirmDialog: Boolean,
    confirmDialogStickerId: String?,
    confirmDialogLabel: String,
    onAction: (RepeatedCardsAction) -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(text = "Repeated Cards") }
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
                    text = "No repeated stickers yet.",
                    modifier = Modifier.align(Alignment.Center),
                    style = MaterialTheme.typography.bodyLarge
                )
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(
                        items = state.stickers,
                        key = { it.id }
                    ) { sticker ->
                        RepeatedStickerCard(
                            sticker = sticker,
                            onClick = { onAction(RepeatedCardsAction.OnStickerClick(sticker.id)) }
                        )
                    }
                }
            }
        }

        if (showConfirmDialog) {
            ConfirmRemoveDialog(
                label = confirmDialogLabel,
                onConfirm = {
                    confirmDialogStickerId?.let {
                        onAction(RepeatedCardsAction.OnConfirmDecrement(it))
                    }
                },
                onDismiss = { onAction(RepeatedCardsAction.OnDismissDialog) }
            )
        }
    }
}

@Composable
private fun RepeatedStickerCard(
    sticker: Sticker,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(
                    text = sticker.displayLabel,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = sticker.categoryName,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .padding(end = 8.dp)
                        .width(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "x${sticker.quantity}",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = OwnedGreen
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Preview(showBackground = true)
@Composable
private fun RepeatedCardsContentPreview() {
    FWC2026Theme {
        RepeatedCardsContent(
            state = RepeatedCardsUiState(
                isLoading = false,
                stickers = listOf(
                    Sticker(
                        id = "ARG_10",
                        categoryCode = "ARG",
                        categoryName = "Argentina",
                        number = 10,
                        quantity = 3,
                        isFoil = false
                    ),
                    Sticker(
                        id = "RSA_13",
                        categoryCode = "RSA",
                        categoryName = "South Africa",
                        number = 13,
                        quantity = 2,
                        isFoil = false
                    )
                )
            ),
            snackbarHostState = remember { SnackbarHostState() },
            showConfirmDialog = false,
            confirmDialogStickerId = null,
            confirmDialogLabel = "",
            onAction = {}
        )
    }
}
