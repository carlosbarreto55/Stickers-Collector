package com.example.fwc_2026.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.fwc_2026.domain.model.Sticker
import com.example.fwc_2026.ui.theme.FWC2026Theme
import com.example.fwc_2026.ui.theme.MissingGrey
import com.example.fwc_2026.ui.theme.OwnedGreen

@Composable
fun StickerSlot(
    sticker: Sticker,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isOwned = sticker.quantity > 0
    val backgroundColor = if (isOwned) OwnedGreen else MissingGrey
    val textColor = Color.White

    Box(
        modifier = modifier
            .size(64.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(backgroundColor)
            .border(
                width = if (sticker.isFoil) 2.dp else 0.dp,
                color = if (sticker.isFoil) MaterialTheme.colorScheme.primary else Color.Transparent,
                shape = RoundedCornerShape(8.dp)
            )
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = sticker.number.toString(),
            color = textColor,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold
        )

        if (sticker.quantity > 1) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(4.dp)
                    .size(20.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = sticker.quantity.toString(),
                    color = Color.White,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun StickerSlotOwnedPreview() {
    FWC2026Theme {
        StickerSlot(
            sticker = Sticker(
                id = "ARG_13",
                categoryCode = "ARG",
                categoryName = "Argentina",
                number = 13,
                quantity = 2,
                isFoil = false
            ),
            onClick = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun StickerSlotMissingPreview() {
    FWC2026Theme {
        StickerSlot(
            sticker = Sticker(
                id = "ARG_1",
                categoryCode = "ARG",
                categoryName = "Argentina",
                number = 1,
                quantity = 0,
                isFoil = true
            ),
            onClick = {}
        )
    }
}
