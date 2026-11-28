package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        CachedCategoryEntity::class,
        CachedChannelEntity::class,
        FavoriteEntity::class,
        WatchHistoryEntity::class,
        LockedCategoryEntity::class,
        HiddenCategoryEntity::class
    ],
    version = 3,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun iptvDao(): IptvDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `hidden_categories` (" +
                        "`compositeKey` TEXT NOT NULL, " +
                        "`serverKey` TEXT NOT NULL, " +
                        "`contentType` TEXT NOT NULL, " +
                        "`categoryId` TEXT NOT NULL, " +
                        "PRIMARY KEY(`compositeKey`))"
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS `index_hidden_categories_serverKey_contentType` " +
                        "ON `hidden_categories` (`serverKey`, `contentType`)"
                )
            }
        }

        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS `index_cached_channels_serverKey_contentType_streamNumber` " +
                        "ON `cached_channels` (`serverKey`, `contentType`, `streamNumber`)"
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS `index_cached_channels_serverKey_contentType_addedTimestamp` " +
                        "ON `cached_channels` (`serverKey`, `contentType`, `addedTimestamp`)"
                )
            }
        }

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "one24tv_database.db"
                )
                    .setJournalMode(JournalMode.WRITE_AHEAD_LOGGING)
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3)
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
