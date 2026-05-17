package com.example.fwc_2026.data.mapper

import com.example.fwc_2026.data.local.StickerEntity
import com.example.fwc_2026.domain.model.Sticker

object StickerMapper {
    fun toDomain(entity: StickerEntity): Sticker = Sticker(
        id = entity.id,
        categoryCode = entity.categoryCode,
        categoryName = entity.categoryName,
        number = entity.number,
        quantity = entity.quantity,
        isFoil = entity.isFoil
    )

    fun toEntity(domain: Sticker): StickerEntity = StickerEntity(
        id = domain.id,
        categoryCode = domain.categoryCode,
        categoryName = domain.categoryName,
        number = domain.number,
        quantity = domain.quantity,
        isFoil = domain.isFoil
    )
}
