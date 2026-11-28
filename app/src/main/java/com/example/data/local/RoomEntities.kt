package com.example.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "cached_categories",
    indices = [Index(value = ["serverKey", "contentType"])]
)
data class CachedCategoryEntity(
    @PrimaryKey val compositeKey: String,
    val serverKey: String,
    val contentType: String,
    val categoryId: String,
    val categoryName: String,
    val sortOrder: Int
)

@Entity(
    tableName = "cached_channels",
    indices = [
        Index(value = ["serverKey", "contentType", "categoryId"]),
        Index(value = ["serverKey", "contentType", "streamNumber"]),
        Index(value = ["serverKey", "contentType", "addedTimestamp"])
    ]
)
data class CachedChannelEntity(
    @PrimaryKey val compositeKey: String,
    val serverKey: String,
    val contentType: String,
    val itemId: String,
    val name: String,
    val icon: String,
    val categoryId: String,
    val streamNumber: Int,
    val directSource: String,
    val containerExtension: String,
    val rating: String,
    val epgChannelId: String,
    val hasArchive: Boolean,
    val addedTimestamp: Long
)

@Entity(
    tableName = "favorites",
    indices = [Index(value = ["serverKey", "contentType"])]
)
data class FavoriteEntity(
    @PrimaryKey val compositeKey: String,
    val serverKey: String,
    val contentType: String,
    val itemId: String,
    val name: String,
    val icon: String,
    val categoryId: String,
    val containerExtension: String,
    val directSource: String,
    val rating: String,
    val addedAt: Long
)

@Entity(
    tableName = "watch_history",
    indices = [Index(value = ["serverKey", "updatedAt"])]
)
data class WatchHistoryEntity(
    @PrimaryKey val compositeKey: String,
    val serverKey: String,
    val contentType: String,
    val itemId: String,
    val name: String,
    val icon: String,
    val containerExtension: String,
    val directSource: String,
    val seriesId: String,
    val seasonNum: Int,
    val episodeNum: Int,
    val positionMs: Long,
    val durationMs: Long,
    val updatedAt: Long
)

@Entity(
    tableName = "locked_categories",
    indices = [Index(value = ["serverKey", "contentType"])]
)
data class LockedCategoryEntity(
    @PrimaryKey val compositeKey: String,
    val serverKey: String,
    val contentType: String,
    val categoryId: String
)

@Entity(
    tableName = "hidden_categories",
    indices = [Index(value = ["serverKey", "contentType"])]
)
data class HiddenCategoryEntity(
    @PrimaryKey val compositeKey: String,
    val serverKey: String,
    val contentType: String,
    val categoryId: String
)

