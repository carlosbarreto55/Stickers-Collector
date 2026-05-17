package com.example.fwc_2026.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.fwc_2026.domain.model.Sticker
import com.example.fwc_2026.ui.theme.FWC2026Theme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UpdateStickerSheet(
    sticker: Sticker?,
    onQuantityChange: (Int) -> Unit,
    onDismiss: () -> Unit,
    sheetState: SheetState = rememberModalBottomSheetState()
) {
    if (sticker == null) return

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = sticker.displayLabel,
                style = MaterialTheme.typography.titleLarge
            )

            Text(
                text = sticker.categoryName,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(24.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                TextButton(
                    onClick = { onQuantityChange(sticker.quantity - 1) },
                    enabled = sticker.quantity > 0
                ) {
                    Text(text = "-", style = MaterialTheme.typography.titleLarge)
                }

                Spacer(modifier = Modifier.width(24.dp))

                Text(
                    text = sticker.quantity.toString(),
                    style = MaterialTheme.typography.headlineLarge
                )

                Spacer(modifier = Modifier.width(24.dp))

                TextButton(
                    onClick = { onQuantityChange(sticker.quantity + 1) }
                ) {
                    Text(text = "+", style = MaterialTheme.typography.titleLarge)
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = onDismiss,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(text = "Done")
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Preview(showBackground = true)
@Composable
private fun UpdateStickerSheetPreview() {
    FWC2026Theme {
        UpdateStickerSheet(
            sticker = Sticker(
                id = "ARG_13",
                categoryCode = "ARG",
                categoryName = "Argentina",
                number = 13,
                quantity = 2,
                isFoil = false
            ),
            onQuantityChange = {},
            onDismiss = {}
        )
    }
}
