package com.example.fwc_2026.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.fwc_2026.domain.model.Sticker
import com.example.fwc_2026.ui.theme.FWC2026Theme

@Composable
fun CategorySection(
    categoryName: String,
    stickers: List<Sticker>,
    onStickerClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        Text(
            text = categoryName,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
        )

        Spacer(modifier = Modifier.height(8.dp))

        LazyVerticalGrid(
            columns = GridCells.Fixed(5),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            items(
                items = stickers,
                key = { it.id }
            ) { sticker ->
                StickerSlot(
                    sticker = sticker,
                    onClick = { onStickerClick(sticker.id) }
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun CategorySectionPreview() {
    FWC2026Theme {
        CategorySection(
            categoryName = "Argentina",
            stickers = (1..20).map {
                Sticker(
                    id = "ARG_$it",
                    categoryCode = "ARG",
                    categoryName = "Argentina",
                    number = it,
                    quantity = if (it <= 5) 1 else 0,
                    isFoil = it == 1
                )
            },
            onStickerClick = {}
        )
    }
}
