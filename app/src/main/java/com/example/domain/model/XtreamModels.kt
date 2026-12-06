package com.example.domain.model

import com.example.data.remote.NetworkModule
import kotlinx.serialization.Serializable

@Serializable
enum class MediaContentType {
    LIVE,
    VOD,
    SERIES
}

enum class SortOrder {
    DEFAULT,
    ASC,
    DESC,
    NEWEST
}

data class ServerCredentials(
    val profileName: String = "",
    val hostUrl: String = NetworkModule.DEFAULT_HOST_URL,
    val username: String = "",
    val password: String = ""
)

data class AccountDetails(
    val username: String = "",
    val status: String = "",
    val auth: Int = 0,
    val expDateEpoch: Long = 0L,
    val isTrial: Boolean = false,
    val activeCons: String = "0",
    val maxConnections: String = "1",
    val createdAtEpoch: Long = 0L,
    val serverUrl: String = "",
    val serverProtocol: String = "http",
    val serverPort: String = "",
    val httpsPort: String = "",
    val timezone: String = ""
) {
    val isActive: Boolean
        get() = auth == 1 && (status.equals("Active", ignoreCase = true) || status.isBlank())
}

data class CategoryItem(
    val categoryId: String,
    val categoryName: String,
    val type: MediaContentType,
    val isLocked: Boolean = false
)

data class ChannelItem(
    val id: String,
    val name: String,
    val icon: String,
    val categoryId: String,
    val streamNumber: Int = 0,
    val directSource: String = "",
    val containerExtension: String = "",
    val rating: String = "",
    val epgChannelId: String = "",
    val hasArchive: Boolean = false,
    val addedTimestamp: Long = 0L,
    val type: MediaContentType = MediaContentType.LIVE,
    val isFavorite: Boolean = false
)

data class EpgProgram(
    val id: String,
    val title: String,
    val description: String,
    val startTimestamp: Long,
    val stopTimestamp: Long,
    val startTimeFormatted: String,
    val stopTimeFormatted: String
)

data class VodInfoDetail(
    val vodId: String,
    val name: String,
    val cover: String,
    val backdrop: String,
    val plot: String,
    val cast: String,
    val director: String,
    val genre: String,
    val releaseDate: String,
    val duration: String,
    val rating: String,
    val youtubeTrailer: String,
    val containerExtension: String,
    val directSource: String,
    val certification: String = "",
    val country: String = ""
)

data class EpisodeItem(
    val id: String,
    val episodeNum: Int,
    val seasonNum: Int,
    val title: String,
    val containerExtension: String,
    val plot: String,
    val duration: String,
    val rating: String,
    val cover: String,
    val directSource: String
)

data class SeriesInfoDetail(
    val seriesId: String,
    val name: String,
    val cover: String,
    val backdrop: String,
    val plot: String,
    val cast: String,
    val director: String,
    val genre: String,
    val releaseDate: String,
    val rating: String,
    val episodesBySeason: Map<Int, List<EpisodeItem>>
)

data class WatchHistoryEntry(
    val contentKey: String,
    val type: MediaContentType,
    val id: String,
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
) {
    val progressFraction: Float
        get() = if (durationMs > 0L) (positionMs.toFloat() / durationMs.toFloat()).coerceIn(0f, 1f) else 0f
}
