package com.example.fwc_2026.data.repository

import android.content.Context
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.insertSeparators
import androidx.paging.map
import com.example.fwc_2026.data.local.AlbumConfig
import com.example.fwc_2026.data.local.AppDatabase
import com.example.fwc_2026.data.local.DatabaseSeedPreferences
import com.example.fwc_2026.data.local.StickerEntity
import com.example.fwc_2026.data.mapper.StickerMapper
import com.example.fwc_2026.domain.model.CollectionStats
import com.example.fwc_2026.domain.model.Sticker
import com.example.fwc_2026.domain.model.StickerListItem
import com.example.fwc_2026.domain.repository.StickerRepository
import com.example.fwc_2026.utils.JsonParser
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class StickerRepositoryImpl @Inject constructor(
    @ApplicationContext private val context: Context,
    database: AppDatabase,
    private val seedPreferences: DatabaseSeedPreferences
) : StickerRepository {

    private val dao = database.stickerDao()

    override fun getAllStickers(): Flow<List<Sticker>> =
        dao.getAllStickers().map { entities ->
            entities.map { StickerMapper.toDomain(it) }
        }

    override fun getAllStickersPaged(): Flow<PagingData<StickerListItem>> =
        Pager(
            config = PagingConfig(pageSize = 40, enablePlaceholders = false)
        ) {
            dao.getAllStickersPaged()
        }.flow.map { pagingData ->
            pagingData
                .map { entity -> StickerListItem.StickerItem(StickerMapper.toDomain(entity)) }
                .insertSeparators { before: StickerListItem.StickerItem?, after: StickerListItem.StickerItem? ->
                    if (after != null && (before == null || before.sticker.categoryCode != after.sticker.categoryCode)) {
                        StickerListItem.CategoryHeader(after.sticker.categoryCode, after.sticker.categoryName)
                    } else {
                        null
                    }
                }
        }

    override fun getMissingStickers(): Flow<List<Sticker>> =
        dao.getMissingStickers().map { entities ->
            entities.map { StickerMapper.toDomain(it) }
        }

    override fun getMissingStickersPaged(): Flow<PagingData<StickerListItem>> =
        Pager(
            config = PagingConfig(pageSize = 40, enablePlaceholders = false)
        ) {
            dao.getMissingStickersPaged()
        }.flow.map { pagingData ->
            pagingData
                .map { entity -> StickerListItem.StickerItem(StickerMapper.toDomain(entity)) }
                .insertSeparators { before: StickerListItem.StickerItem?, after: StickerListItem.StickerItem? ->
                    if (after != null && (before == null || before.sticker.categoryCode != after.sticker.categoryCode)) {
                        StickerListItem.CategoryHeader(after.sticker.categoryCode, after.sticker.categoryName)
                    } else {
                        null
                    }
                }
        }

    override fun getStickerById(stickerId: String): Flow<Sticker?> =
        dao.getStickerById(stickerId).map { entity ->
            entity?.let { StickerMapper.toDomain(it) }
        }

    override fun getRepeatedStickers(): Flow<List<Sticker>> =
        dao.getRepeatedStickers().map { entities ->
            entities.map { StickerMapper.toDomain(it) }
        }

    override fun getCollectionStats(): Flow<CollectionStats> = combine(
        dao.getOwnedUniqueCount(),
        dao.getOwnedTotalCount(),
        dao.getMissingCount(),
        dao.getRepeatedCount()
    ) { ownedUnique, ownedTotal, missing, repeated ->
        CollectionStats(
            totalStickers = TOTAL_STICKERS,
            ownedUnique = ownedUnique,
            ownedTotal = ownedTotal ?: 0,
            missingCount = missing,
            repeatedCount = repeated
        )
    }

    override suspend fun incrementStickerQuantity(stickerId: String) {
        dao.incrementQuantity(stickerId)
    }

    override suspend fun decrementStickerQuantity(stickerId: String) {
        dao.decrementQuantity(stickerId)
    }

    override suspend fun setStickerQuantity(stickerId: String, quantity: Int) {
        dao.setQuantity(stickerId, quantity)
    }

    override suspend fun seedDatabaseIfNeeded() {
        if (seedPreferences.isDatabaseSeeded) {
            return
        }

        val config: AlbumConfig = JsonParser.parseAsset(context, "album_config.json")
        val entities = mutableListOf<StickerEntity>()

        // Seed special sections
        config.specialSections.forEach { section ->
            (1..section.count).forEach { number ->
                entities.add(
                    StickerEntity(
                        id = "${section.code}_$number",
                        categoryCode = section.code,
                        categoryName = section.name,
                        number = number,
                        quantity = 0,
                        isFoil = section.code == "00" || section.code == "FWC" && number <= 5
                    )
                )
            }
        }

        // Seed teams
        config.teams.forEach { team ->
            (1..config.stickersPerTeam).forEach { number ->
                entities.add(
                    StickerEntity(
                        id = "${team.code}_$number",
                        categoryCode = team.code,
                        categoryName = team.name,
                        number = number,
                        quantity = 0,
                        isFoil = number == 1
                    )
                )
            }
        }

        dao.insertAll(entities)
        seedPreferences.isDatabaseSeeded = true
    }

    companion object {
        private const val TOTAL_STICKERS = 980
    }
}
