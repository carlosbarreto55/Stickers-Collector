package com.example.fwc_2026.data.local

import android.content.Context
import android.content.SharedPreferences
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [StickerEntity::class],
    version = 1,
    exportSchema = true
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun stickerDao(): StickerDao

    companion object {
        private const val DATABASE_NAME = "sticker_database"

        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    DATABASE_NAME
                )
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}

class DatabaseSeedPreferences(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences(
        "db_seed_prefs",
        Context.MODE_PRIVATE
    )

    var isDatabaseSeeded: Boolean
        get() = prefs.getBoolean("is_database_seeded", false)
        set(value) = prefs.edit().putBoolean("is_database_seeded", value).apply()
}
