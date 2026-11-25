package com.example.ui.navigation

import com.example.domain.model.MediaContentType
import kotlinx.serialization.Serializable

@Serializable
data object SplashRoute

@Serializable
data object LoginRoute

@Serializable
data object DashboardRoute

@Serializable
data class CatalogRoute(val contentType: MediaContentType)

@Serializable
data class MovieDetailRoute(
    val vodId: String,
    val name: String,
    val icon: String,
    val categoryId: String,
    val containerExtension: String,
    val directSource: String,
    val rating: String
)

@Serializable
data class SeriesDetailRoute(
    val seriesId: String,
    val name: String,
    val icon: String,
    val categoryId: String,
    val rating: String
)

@Serializable
data object FavoritesRoute

@Serializable
data object AccountRoute

@Serializable
data object SettingsRoute

@Serializable
data object BouquetsRoute

@Serializable
data class PlayerRoute(
    val contentType: MediaContentType,
    val streamId: String,
    val title: String,
    val icon: String,
    val categoryId: String = "",
    val containerExtension: String = "",
    val directSource: String = "",
    val seriesId: String = "",
    val seasonNum: Int = 0,
    val episodeNum: Int = 0,
    val initialShowChannels: Boolean = false
)
