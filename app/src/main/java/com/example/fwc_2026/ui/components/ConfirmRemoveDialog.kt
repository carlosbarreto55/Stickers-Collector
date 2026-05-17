package com.example.fwc_2026.ui.components

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.example.fwc_2026.ui.theme.FWC2026Theme

@Composable
fun ConfirmRemoveDialog(
    label: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = "Remove 1 copy?") },
        text = {
            Text(
                text = "You have duplicates of $label. Remove 1 copy?",
                style = MaterialTheme.typography.bodyLarge
            )
        },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text(text = "Remove")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(text = "Cancel")
            }
        }
    )
}

@Preview(showBackground = true)
@Composable
private fun ConfirmRemoveDialogPreview() {
    FWC2026Theme {
        ConfirmRemoveDialog(
            label = "RSA 13",
            onConfirm = {},
            onDismiss = {}
        )
    }
}
