package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

data class ChannelIconEntry(
    val itemId: String,
    val icon: String
)

@Dao
interface IptvDao {

    @Query("SELECT * FROM cached_categories WHERE serverKey = :serverKey AND contentType = :type ORDER BY sortOrder ASC")
    fun observeCategories(serverKey: String, type: String): Flow<List<CachedCategoryEntity>>

    @Query("SELECT * FROM cached_channels WHERE serverKey = :serverKey AND contentType = :type ORDER BY streamNumber ASC")
    fun observeChannels(serverKey: String, type: String): Flow<List<CachedChannelEntity>>

    @Query(
        "SELECT ch.* FROM cached_channels ch " +
            "LEFT JOIN cached_categories cat ON cat.serverKey = ch.serverKey " +
            "AND cat.contentType = ch.contentType AND cat.categoryId = ch.categoryId " +
            "WHERE ch.serverKey = :serverKey AND ch.contentType = :type " +
            "AND NOT EXISTS (" +
            "SELECT 1 FROM hidden_categories h WHERE h.serverKey = ch.serverKey " +
            "AND h.contentType = ch.contentType AND h.categoryId = ch.categoryId" +
            ") " +
            "ORDER BY CASE WHEN :preferredId != '' AND ch.itemId = :preferredId THEN 0 ELSE 1 END, " +
            "COALESCE(cat.sortOrder, 999999) ASC, ch.streamNumber ASC, ch.rowid ASC LIMIT 1"
    )
    fun observePreferredChannel(serverKey: String, type: String, preferredId: String): Flow<CachedChannelEntity?>

    @Query(
        "SELECT * FROM cached_channels WHERE serverKey = :serverKey AND contentType = :type AND categoryId = :categoryId " +
            "ORDER BY streamNumber ASC"
    )
    fun observeChannelsByCategory(serverKey: String, type: String, categoryId: String): Flow<List<CachedChannelEntity>>

    @Query(
        "SELECT * FROM cached_channels WHERE serverKey = :serverKey AND contentType = :type " +
            "ORDER BY addedTimestamp DESC LIMIT 120"
    )
    fun observeRecentChannels(serverKey: String, type: String): Flow<List<CachedChannelEntity>>

    @Query(
        "SELECT * FROM cached_channels WHERE serverKey = :serverKey AND contentType = :type " +
            "ORDER BY streamNumber ASC LIMIT :limit"
    )
    fun observeChannelsLimited(serverKey: String, type: String, limit: Int): Flow<List<CachedChannelEntity>>

    @Query(
        "SELECT * FROM cached_channels WHERE serverKey = :serverKey AND contentType = :type " +
            "AND name LIKE '%' || :query || '%' ORDER BY streamNumber ASC LIMIT 300"
    )
    fun searchChannelsByName(serverKey: String, type: String, query: String): Flow<List<CachedChannelEntity>>

    @Query("SELECT COUNT(*) FROM cached_channels WHERE serverKey = :serverKey AND contentType = :type")
    fun observeChannelCount(serverKey: String, type: String): Flow<Int>

    @Query("SELECT COUNT(*) FROM cached_channels WHERE serverKey = :serverKey AND contentType = :type")
    suspend fun getChannelCount(serverKey: String, type: String): Int

    @Query("SELECT COUNT(*) FROM cached_categories WHERE serverKey = :serverKey AND contentType = :type")
    fun observeCategoryCount(serverKey: String, type: String): Flow<Int>

    @Query("SELECT itemId, icon FROM cached_channels WHERE serverKey = :serverKey AND contentType = :type AND icon != ''")
    suspend fun getNonBlankChannelIcons(serverKey: String, type: String): List<ChannelIconEntry>

    @Query("SELECT * FROM favorites WHERE serverKey = :serverKey ORDER BY addedAt DESC")
    fun observeFavorites(serverKey: String): Flow<List<FavoriteEntity>>

    @Query("SELECT * FROM favorites WHERE serverKey = :serverKey AND contentType = :type ORDER BY addedAt DESC")
    fun observeFavoritesByType(serverKey: String, type: String): Flow<List<FavoriteEntity>>

    @Query("SELECT * FROM watch_history WHERE serverKey = :serverKey ORDER BY updatedAt DESC")
    fun observeWatchHistory(serverKey: String): Flow<List<WatchHistoryEntity>>

    @Query("SELECT * FROM watch_history WHERE compositeKey = :key LIMIT 1")
    suspend fun getWatchHistoryByKey(key: String): WatchHistoryEntity?

    @Query("SELECT categoryId FROM locked_categories WHERE serverKey = :serverKey AND contentType = :type")
    fun observeLockedCategoryIds(serverKey: String, type: String): Flow<List<String>>

    @Query("SELECT categoryId FROM hidden_categories WHERE serverKey = :serverKey AND contentType = :type")
    fun observeHiddenCategoryIds(serverKey: String, type: String): Flow<List<String>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCategories(categories: List<CachedCategoryEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChannels(channels: List<CachedChannelEntity>)

    @Query("DELETE FROM cached_categories WHERE serverKey = :serverKey AND contentType = :type")
    suspend fun deleteCategories(serverKey: String, type: String)

    @Query("DELETE FROM cached_channels WHERE serverKey = :serverKey AND contentType = :type")
    suspend fun deleteChannels(serverKey: String, type: String)

    @Transaction
    suspend fun replaceCategories(
        serverKey: String,
        type: String,
        categories: List<CachedCategoryEntity>
    ) {
        deleteCategories(serverKey, type)
        if (categories.isNotEmpty()) insertCategories(categories)
    }

    @Transaction
    suspend fun replaceChannels(
        serverKey: String,
        type: String,
        channels: List<CachedChannelEntity>
    ) {
        deleteChannels(serverKey, type)
        if (channels.isNotEmpty()) insertChannels(channels)
    }

    @Transaction
    suspend fun replaceContent(
        serverKey: String,
        type: String,
        categories: List<CachedCategoryEntity>,
        channels: List<CachedChannelEntity>
    ) {
        deleteCategories(serverKey, type)
        deleteChannels(serverKey, type)
        if (categories.isNotEmpty()) insertCategories(categories)
        if (channels.isNotEmpty()) insertChannels(channels)
    }

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertFavorite(favorite: FavoriteEntity)

    @Query("DELETE FROM favorites WHERE compositeKey = :key")
    suspend fun deleteFavorite(key: String)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertWatchHistory(entry: WatchHistoryEntity)

    @Query("DELETE FROM watch_history WHERE compositeKey = :key")
    suspend fun deleteWatchHistory(key: String)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun lockCategory(entity: LockedCategoryEntity)

    @Query("DELETE FROM locked_categories WHERE compositeKey = :key")
    suspend fun unlockCategory(key: String)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun hideCategory(entity: HiddenCategoryEntity)

    @Query("DELETE FROM hidden_categories WHERE compositeKey = :key")
    suspend fun showCategory(key: String)

    @Query("UPDATE cached_channels SET icon = :icon WHERE compositeKey = :compositeKey")
    suspend fun updateChannelIcon(compositeKey: String, icon: String)

    @Query("DELETE FROM cached_categories WHERE serverKey = :serverKey")
    suspend fun clearCachedCategories(serverKey: String)

    @Query("DELETE FROM cached_channels WHERE serverKey = :serverKey")
    suspend fun clearCachedChannels(serverKey: String)
}
