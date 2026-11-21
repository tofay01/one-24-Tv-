package com.example.data.remote

import android.util.Base64
import com.example.domain.model.AccountDetails
import com.example.domain.model.CategoryItem
import com.example.domain.model.ChannelItem
import com.example.domain.model.EpgProgram
import com.example.domain.model.EpisodeItem
import com.example.domain.model.MediaContentType
import com.example.domain.model.SeriesInfoDetail
import com.example.domain.model.VodInfoDetail
import org.json.JSONArray
import org.json.JSONObject
import java.nio.charset.StandardCharsets
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object XtreamParser {

    fun parseAuthResponse(rawJson: String): AccountDetails {
        val root = JSONObject(rawJson)
        val userInfo = root.optJSONObject("user_info") ?: JSONObject()
        val serverInfo = root.optJSONObject("server_info") ?: JSONObject()

        val authRaw = userInfo.opt("auth")
        val authInt = when (authRaw) {
            is Number -> authRaw.toInt()
            is Boolean -> if (authRaw) 1 else 0
            else -> authRaw?.toString()?.toIntOrNull() ?: 0
        }

        val isTrialVal = userInfo.optStringSafe("is_trial")
        return AccountDetails(
            username = userInfo.optStringSafe("username"),
            status = userInfo.optStringSafe("status"),
            auth = authInt,
            expDateEpoch = userInfo.optLongSafe("exp_date"),
            isTrial = isTrialVal == "1" || isTrialVal.equals("true", ignoreCase = true),
            activeCons = userInfo.optStringSafe("active_cons", "0"),
            maxConnections = userInfo.optStringSafe("max_connections", "1"),
            createdAtEpoch = userInfo.optLongSafe("created_at"),
            serverUrl = serverInfo.optStringSafe("url"),
            serverProtocol = serverInfo.optStringSafe("server_protocol", "http"),
            serverPort = serverInfo.optStringSafe("port"),
            httpsPort = serverInfo.optStringSafe("https_port"),
            timezone = serverInfo.optStringSafe("timezone")
        )
    }

    fun parseCategories(rawJson: String, type: MediaContentType): List<CategoryItem> {
        val trimmed = rawJson.trim()
        if (!trimmed.startsWith("[")) return emptyList()
        val arr = JSONArray(trimmed)
        val list = ArrayList<CategoryItem>(arr.length())
        for (i in 0 until arr.length()) {
            val obj = arr.optJSONObject(i) ?: continue
            val id = obj.optStringSafe("category_id")
            val name = obj.optStringSafe("category_name").ifBlank { "General" }
            if (id.isNotBlank()) {
                list.add(CategoryItem(categoryId = id, categoryName = name, type = type))
            }
        }
        return list
    }

    fun parseLiveStreams(rawJson: String): List<ChannelItem> {
        val trimmed = rawJson.trim()
        if (!trimmed.startsWith("[")) return emptyList()
        val arr = JSONArray(trimmed)
        val list = ArrayList<ChannelItem>(arr.length())
        for (i in 0 until arr.length()) {
            val obj = arr.optJSONObject(i) ?: continue
            val id = obj.optStringSafe("stream_id")
            if (id.isBlank()) continue
            list.add(
                ChannelItem(
                    id = id,
                    name = obj.optStringSafe("name", "Channel $id"),
                    icon = obj.optStringSafe("stream_icon"),
                    categoryId = obj.optStringSafe("category_id", "0"),
                    streamNumber = obj.optIntSafe("num", i + 1),
                    directSource = obj.optStringSafe("direct_source"),
                    containerExtension = "",
                    rating = "",
                    epgChannelId = obj.optStringSafe("epg_channel_id"),
                    hasArchive = obj.optIntSafe("tv_archive", 0) == 1,
                    addedTimestamp = obj.optLongSafe("added", 0L),
                    type = MediaContentType.LIVE
                )
            )
        }
        return list
    }

    fun parseVodStreams(rawJson: String): List<ChannelItem> {
        val trimmed = rawJson.trim()
        if (!trimmed.startsWith("[")) return emptyList()
        val arr = JSONArray(trimmed)
        val list = ArrayList<ChannelItem>(arr.length())
        for (i in 0 until arr.length()) {
            val obj = arr.optJSONObject(i) ?: continue
            val id = obj.optStringSafe("stream_id")
            if (id.isBlank()) continue
            list.add(
                ChannelItem(
                    id = id,
                    name = obj.optStringSafe("name", "Movie $id"),
                    icon = obj.optStringSafe("stream_icon"),
                    categoryId = obj.optStringSafe("category_id", "0"),
                    streamNumber = obj.optIntSafe("num", i + 1),
                    directSource = obj.optStringSafe("direct_source"),
                    containerExtension = obj.optStringSafe("container_extension", "mp4"),
                    rating = obj.optStringSafe("rating"),
                    epgChannelId = "",
                    hasArchive = false,
                    addedTimestamp = obj.optLongSafe("added", 0L),
                    type = MediaContentType.VOD
                )
            )
        }
        return list
    }

    fun parseSeriesList(rawJson: String): List<ChannelItem> {
        val trimmed = rawJson.trim()
        if (!trimmed.startsWith("[")) return emptyList()
        val arr = JSONArray(trimmed)
        val list = ArrayList<ChannelItem>(arr.length())
        for (i in 0 until arr.length()) {
            val obj = arr.optJSONObject(i) ?: continue
            val id = obj.optStringSafe("series_id")
            if (id.isBlank()) continue
            list.add(
                ChannelItem(
                    id = id,
                    name = obj.optStringSafe("name", "Series $id"),
                    icon = obj.optStringSafe("cover"),
                    categoryId = obj.optStringSafe("category_id", "0"),
                    streamNumber = obj.optIntSafe("num", i + 1),
                    directSource = "",
                    containerExtension = "",
                    rating = obj.optStringSafe("rating"),
                    epgChannelId = "",
                    hasArchive = false,
                    addedTimestamp = obj.optLongSafe("last_modified", 0L),
                    type = MediaContentType.SERIES
                )
            )
        }
        return list
    }

    fun parseShortEpg(rawJson: String, use24h: Boolean): List<EpgProgram> {
        val trimmed = rawJson.trim()
        if (!trimmed.startsWith("{")) return emptyList()
        val root = JSONObject(trimmed)
        val listings = root.optJSONArray("epg_listings") ?: return emptyList()
        val pattern = if (use24h) "HH:mm" else "hh:mm a"
        val formatter = SimpleDateFormat(pattern, Locale.getDefault())

        val result = ArrayList<EpgProgram>(listings.length())
        for (i in 0 until listings.length()) {
            val item = listings.optJSONObject(i) ?: continue
            val rawTitle = item.optStringSafe("title")
            val rawDesc = item.optStringSafe("description")
            val startTs = item.optLongSafe("start_timestamp", 0L)
            val stopTs = item.optLongSafe("stop_timestamp", 0L)
            val startStr = if (startTs > 0L) {
                formatter.format(Date(startTs * 1000L))
            } else {
                extractHourMinute(item.optStringSafe("start"))
            }
            val stopStr = if (stopTs > 0L) {
                formatter.format(Date(stopTs * 1000L))
            } else {
                extractHourMinute(item.optStringSafe("end"))
            }
            result.add(
                EpgProgram(
                    id = item.optStringSafe("id", "$i"),
                    title = decodeBase64Safe(rawTitle),
                    description = decodeBase64Safe(rawDesc),
                    startTimestamp = startTs,
                    stopTimestamp = stopTs,
                    startTimeFormatted = startStr,
                    stopTimeFormatted = stopStr
                )
            )
        }
        return result
    }

    fun parseVodInfo(rawJson: String, vodId: String, fallbackName: String, fallbackIcon: String): VodInfoDetail {
        val trimmed = rawJson.trim()
        if (!trimmed.startsWith("{")) {
            return VodInfoDetail(
                vodId = vodId,
                name = fallbackName,
                cover = fallbackIcon,
                backdrop = fallbackIcon,
                plot = "",
                cast = "",
                director = "",
                genre = "",
                releaseDate = "",
                duration = "",
                rating = "",
                youtubeTrailer = "",
                containerExtension = "mp4",
                directSource = ""
            )
        }
        val root = JSONObject(trimmed)
        val info = root.optJSONObject("info") ?: JSONObject()
        val movieData = root.optJSONObject("movie_data") ?: JSONObject()

        val backdrop = extractBackdrop(info, fallbackIcon)
        val cover = info.optStringSafe("movie_image").ifBlank {
            info.optStringSafe("cover_big").ifBlank { fallbackIcon }
        }
        return VodInfoDetail(
            vodId = vodId,
            name = movieData.optStringSafe("name").ifBlank {
                info.optStringSafe("name").ifBlank { fallbackName }
            },
            cover = cover,
            backdrop = backdrop,
            plot = info.optStringSafe("plot").ifBlank { info.optStringSafe("description") },
            cast = info.optStringSafe("cast").ifBlank { info.optStringSafe("actors") },
            director = info.optStringSafe("director"),
            genre = info.optStringSafe("genre"),
            releaseDate = info.optStringSafe("releasedate").ifBlank { info.optStringSafe("releaseDate") },
            duration = info.optStringSafe("duration"),
            rating = info.optStringSafe("rating"),
            youtubeTrailer = info.optStringSafe("youtube_trailer"),
            containerExtension = movieData.optStringSafe("container_extension", "mp4"),
            directSource = movieData.optStringSafe("direct_source")
        )
    }

    fun parseSeriesInfo(
        rawJson: String,
        seriesId: String,
        fallbackName: String,
        fallbackIcon: String
    ): SeriesInfoDetail {
        val trimmed = rawJson.trim()
        if (!trimmed.startsWith("{")) {
            return SeriesInfoDetail(
                seriesId = seriesId,
                name = fallbackName,
                cover = fallbackIcon,
                backdrop = fallbackIcon,
                plot = "",
                cast = "",
                director = "",
                genre = "",
                releaseDate = "",
                rating = "",
                episodesBySeason = emptyMap()
            )
        }
        val root = JSONObject(trimmed)
        val info = root.optJSONObject("info") ?: JSONObject()

        val episodesMap = sortedMapOf<Int, MutableList<EpisodeItem>>()
        val episodesAny = root.opt("episodes")

        when (episodesAny) {
            is JSONObject -> {
                val keys = episodesAny.keys()
                while (keys.hasNext()) {
                    val seasonKey = keys.next()
                    val seasonNumFromKey = seasonKey.toIntOrNull() ?: 1
                    val arr = episodesAny.optJSONArray(seasonKey) ?: continue
                    collectEpisodesFromArray(arr, seasonNumFromKey, episodesMap)
                }
            }
            is JSONArray -> {
                for (i in 0 until episodesAny.length()) {
                    when (val elem = episodesAny.opt(i)) {
                        is JSONArray -> collectEpisodesFromArray(elem, i + 1, episodesMap)
                        is JSONObject -> addEpisodeObject(elem, elem.optIntSafe("season", 1), episodesMap)
                    }
                }
            }
        }

        val sortedEpisodes = episodesMap.mapValues { (_, list) ->
            list.sortedBy { it.episodeNum }
        }

        return SeriesInfoDetail(
            seriesId = seriesId,
            name = info.optStringSafe("name").ifBlank { fallbackName },
            cover = info.optStringSafe("cover").ifBlank { fallbackIcon },
            backdrop = extractBackdrop(info, fallbackIcon),
            plot = info.optStringSafe("plot"),
            cast = info.optStringSafe("cast"),
            director = info.optStringSafe("director"),
            genre = info.optStringSafe("genre"),
            releaseDate = info.optStringSafe("releaseDate").ifBlank { info.optStringSafe("release_date") },
            rating = info.optStringSafe("rating"),
            episodesBySeason = sortedEpisodes
        )
    }

    private fun collectEpisodesFromArray(
        arr: JSONArray,
        defaultSeason: Int,
        target: MutableMap<Int, MutableList<EpisodeItem>>
    ) {
        for (i in 0 until arr.length()) {
            val obj = arr.optJSONObject(i) ?: continue
            addEpisodeObject(obj, defaultSeason, target)
        }
    }

    private fun addEpisodeObject(
        obj: JSONObject,
        defaultSeason: Int,
        target: MutableMap<Int, MutableList<EpisodeItem>>
    ) {
        val epId = obj.optStringSafe("id")
        if (epId.isBlank()) return
        val seasonNum = obj.optIntSafe("season", defaultSeason).let { if (it <= 0) defaultSeason else it }
        val epNum = obj.optIntSafe("episode_num", 1)
        val epInfo = obj.optJSONObject("info")
        val episode = EpisodeItem(
            id = epId,
            episodeNum = epNum,
            seasonNum = seasonNum,
            title = obj.optStringSafe("title").ifBlank { "Episode $epNum" },
            containerExtension = obj.optStringSafe("container_extension", "mp4"),
            plot = epInfo?.optStringSafe("plot") ?: obj.optStringSafe("plot"),
            duration = epInfo?.optStringSafe("duration") ?: obj.optStringSafe("duration"),
            rating = epInfo?.optStringSafe("rating") ?: obj.optStringSafe("rating"),
            cover = epInfo?.optStringSafe("movie_image") ?: obj.optStringSafe("cover"),
            directSource = obj.optStringSafe("direct_source")
        )
        target.getOrPut(seasonNum) { mutableListOf() }.add(episode)
    }

    private fun extractBackdrop(info: JSONObject, fallback: String): String {
        val backdropAny = info.opt("backdrop_path")
        return when (backdropAny) {
            is JSONArray -> {
                val first = backdropAny.optString(0, "")
                if (first.isNotBlank() && first != "null") first else fallback
            }
            is String -> if (backdropAny.isNotBlank() && backdropAny != "null") backdropAny else fallback
            else -> info.optStringSafe("cover_big").ifBlank { fallback }
        }
    }

    fun decodeBase64Safe(raw: String): String {
        if (raw.isBlank()) return ""
        return try {
            val decodedBytes = Base64.decode(raw, Base64.DEFAULT)
            val decoded = String(decodedBytes, StandardCharsets.UTF_8).trim()
            if (decoded.any { it.code < 9 || it == '\uFFFD' }) raw else decoded
        } catch (_: Throwable) {
            raw
        }
    }

    private fun extractHourMinute(rawDateTime: String): String {
        val parts = rawDateTime.trim().split(" ")
        val timePart = parts.getOrNull(1) ?: return ""
        return timePart.take(5)
    }

    private fun JSONObject.optStringSafe(key: String, default: String = ""): String {
        if (!has(key) || isNull(key)) return default
        val raw = opt(key)?.toString()?.trim() ?: return default
        return if (raw.equals("null", ignoreCase = true)) default else raw
    }

    private fun JSONObject.optIntSafe(key: String, default: Int = 0): Int {
        if (!has(key) || isNull(key)) return default
        return when (val v = opt(key)) {
            is Number -> v.toInt()
            else -> v?.toString()?.trim()?.toIntOrNull() ?: default
        }
    }

    private fun JSONObject.optLongSafe(key: String, default: Long = 0L): Long {
        if (!has(key) || isNull(key)) return default
        return when (val v = opt(key)) {
            is Number -> v.toLong()
            else -> v?.toString()?.trim()?.toLongOrNull() ?: default
        }
    }
}
