package com.example.data.remote

import android.util.Base64
import android.util.JsonReader
import android.util.JsonToken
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
import java.io.BufferedReader
import java.io.PushbackReader
import java.io.Reader
import java.io.StringReader
import java.nio.charset.StandardCharsets
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class ParsedM3uCatalog(
    val categories: Map<MediaContentType, List<CategoryItem>>,
    val channels: Map<MediaContentType, List<ChannelItem>>
)

object XtreamParser {

    fun cleanJsonStart(raw: String): String {
        return raw.trimStart('\uFEFF', ' ', '\t', '\r', '\n').trimEnd()
    }

    fun parseAuthResponse(rawJson: String): AccountDetails {
        val cleaned = cleanJsonStart(rawJson)
        val root = JSONObject(cleaned)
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
        return parseCategoriesStream(StringReader(rawJson), type) ?: emptyList()
    }

    fun parseCategoriesStream(rawReader: Reader, type: MediaContentType): List<CategoryItem>? {
        val reader = openLenientJsonReader(rawReader) ?: return null
        val result = ArrayList<CategoryItem>(64)
        return try {
            val token = reader.peek()
            when (token) {
                JsonToken.BEGIN_ARRAY -> {
                    reader.beginArray()
                    while (reader.hasNext()) {
                        if (reader.peek() == JsonToken.BEGIN_OBJECT) {
                            readCategoryObject(reader, type)?.let { result.add(it) }
                        } else {
                            reader.skipValue()
                        }
                    }
                    reader.endArray()
                    result
                }
                JsonToken.BEGIN_OBJECT -> {
                    reader.beginObject()
                    while (reader.hasNext()) {
                        val key = reader.nextName()
                        if (key == "user_info" || key == "server_info") {
                            reader.skipValue()
                            return if (result.isNotEmpty()) result else null
                        }
                        if (key == "error") {
                            val errVal = reader.nextStringSafe()
                            val hasError = errVal.isNotBlank() &&
                                !errVal.equals("false", ignoreCase = true) &&
                                errVal != "0"
                            if (hasError && result.isEmpty()) return null
                            continue
                        }
                        when (reader.peek()) {
                            JsonToken.BEGIN_OBJECT -> {
                                readCategoryObject(reader, type)?.let { result.add(it) }
                            }
                            JsonToken.BEGIN_ARRAY -> {
                                reader.beginArray()
                                while (reader.hasNext()) {
                                    if (reader.peek() == JsonToken.BEGIN_OBJECT) {
                                        readCategoryObject(reader, type)?.let { result.add(it) }
                                    } else {
                                        reader.skipValue()
                                    }
                                }
                                reader.endArray()
                            }
                            else -> reader.skipValue()
                        }
                    }
                    reader.endObject()
                    result
                }
                else -> null
            }
        } catch (_: Throwable) {
            if (result.isNotEmpty()) result else null
        }
    }

    private fun readCategoryObject(reader: JsonReader, type: MediaContentType): CategoryItem? {
        var id = ""
        var name = ""
        reader.beginObject()
        while (reader.hasNext()) {
            when (reader.nextName()) {
                "category_id", "id" -> id = reader.nextStringSafe()
                "category_name", "name" -> name = reader.nextStringSafe()
                else -> reader.skipValue()
            }
        }
        reader.endObject()
        if (id.isBlank()) return null
        return CategoryItem(
            categoryId = id,
            categoryName = name.ifBlank { "General" },
            type = type
        )
    }

    fun parseLiveStreams(rawJson: String): List<ChannelItem> {
        return parseStreamsStream(StringReader(rawJson), MediaContentType.LIVE) ?: emptyList()
    }

    fun parseVodStreams(rawJson: String): List<ChannelItem> {
        return parseStreamsStream(StringReader(rawJson), MediaContentType.VOD) ?: emptyList()
    }

    fun parseSeriesList(rawJson: String): List<ChannelItem> {
        return parseStreamsStream(StringReader(rawJson), MediaContentType.SERIES) ?: emptyList()
    }

    fun parseStreamsStream(rawReader: Reader, type: MediaContentType): List<ChannelItem>? {
        val reader = openLenientJsonReader(rawReader) ?: return null
        val list = ArrayList<ChannelItem>(256)
        return try {
            val token = reader.peek()
            when (token) {
                JsonToken.BEGIN_ARRAY -> {
                    reader.beginArray()
                    var index = 0
                    while (reader.hasNext()) {
                        if (reader.peek() == JsonToken.BEGIN_OBJECT) {
                            readChannelObject(reader, type, index)?.let { list.add(it) }
                            index++
                        } else {
                            reader.skipValue()
                        }
                    }
                    reader.endArray()
                    list
                }
                JsonToken.BEGIN_OBJECT -> {
                    reader.beginObject()
                    var index = 0
                    while (reader.hasNext()) {
                        val key = reader.nextName()
                        if (key == "user_info" || key == "server_info") {
                            reader.skipValue()
                            return if (list.isNotEmpty()) list else null
                        }
                        if (key == "error") {
                            val errVal = reader.nextStringSafe()
                            val hasError = errVal.isNotBlank() &&
                                !errVal.equals("false", ignoreCase = true) &&
                                errVal != "0"
                            if (hasError && list.isEmpty()) return null
                            continue
                        }
                        when (reader.peek()) {
                            JsonToken.BEGIN_OBJECT -> {
                                readChannelObject(reader, type, index)?.let { list.add(it) }
                                index++
                            }
                            JsonToken.BEGIN_ARRAY -> {
                                reader.beginArray()
                                while (reader.hasNext()) {
                                    if (reader.peek() == JsonToken.BEGIN_OBJECT) {
                                        readChannelObject(reader, type, index)?.let { list.add(it) }
                                        index++
                                    } else {
                                        reader.skipValue()
                                    }
                                }
                                reader.endArray()
                            }
                            else -> reader.skipValue()
                        }
                    }
                    reader.endObject()
                    list
                }
                else -> null
            }
        } catch (_: Throwable) {
            if (list.isNotEmpty()) list else null
        }
    }

    private fun readChannelObject(
        reader: JsonReader,
        type: MediaContentType,
        index: Int
    ): ChannelItem? {
        var streamId = ""
        var fallbackId = ""
        var name = ""
        var streamIcon = ""
        var cover = ""
        var coverBig = ""
        var movieImage = ""
        var posterPath = ""
        var backdropPath = ""
        var extraPoster = ""
        var categoryId = ""
        var categoryIdsFirst = ""
        var streamNumber = index + 1
        var directSource = ""
        var containerExtension = if (type == MediaContentType.VOD) "mp4" else ""
        var rating = ""
        var epgChannelId = ""
        var hasArchive = false
        var addedTimestamp = 0L

        reader.beginObject()
        while (reader.hasNext()) {
            when (reader.nextName().lowercase(Locale.ROOT)) {
                "stream_id" -> if (type != MediaContentType.SERIES) streamId = reader.nextStringSafe() else reader.skipValue()
                "series_id" -> if (type == MediaContentType.SERIES) streamId = reader.nextStringSafe() else reader.skipValue()
                "id" -> fallbackId = reader.nextStringSafe()
                "name" -> name = reader.nextStringSafe()
                "stream_icon", "streamicon" -> streamIcon = normalizePosterCandidate(reader.readFirstArrayStringSafe())
                "cover" -> cover = normalizePosterCandidate(reader.readFirstArrayStringSafe())
                "cover_big" -> coverBig = normalizePosterCandidate(reader.readFirstArrayStringSafe())
                "movie_image" -> movieImage = normalizePosterCandidate(reader.readFirstArrayStringSafe())
                "poster_path" -> posterPath = normalizePosterCandidate(reader.readFirstArrayStringSafe(), isTmdbField = true)
                "backdrop_path" -> backdropPath = normalizePosterCandidate(reader.readFirstArrayStringSafe(), isTmdbField = true)
                "poster", "poster_big", "cover_url", "cover_tmdb", "tmdb_poster", "tmdb_poster_path",
                "tmdb_image", "poster_url", "movie_cover", "stream_logo", "image_url", "cover_path",
                "logo_url", "icon", "logo", "tvg_logo", "img", "image", "thumbnail", "thumb", "pic",
                "artwork", "fanart" -> {
                    val candidate = normalizePosterCandidate(reader.readFirstArrayStringSafe(), isTmdbField = true)
                    if (extraPoster.isBlank() && candidate.isNotBlank()) extraPoster = candidate
                }
                "backdrop" -> {
                    val candidate = normalizePosterCandidate(reader.readFirstArrayStringSafe(), isTmdbField = true)
                    if (backdropPath.isBlank() && candidate.isNotBlank()) backdropPath = candidate
                }
                "info", "movie_data" -> {
                    if (reader.peek() == JsonToken.BEGIN_OBJECT) {
                        reader.beginObject()
                        while (reader.hasNext()) {
                            when (reader.nextName().lowercase(Locale.ROOT)) {
                                "movie_image" -> {
                                    val c = normalizePosterCandidate(reader.readFirstArrayStringSafe())
                                    if (movieImage.isBlank() && c.isNotBlank()) movieImage = c
                                }
                                "cover", "movie_cover" -> {
                                    val c = normalizePosterCandidate(reader.readFirstArrayStringSafe())
                                    if (cover.isBlank() && c.isNotBlank()) cover = c
                                }
                                "cover_big" -> {
                                    val c = normalizePosterCandidate(reader.readFirstArrayStringSafe())
                                    if (coverBig.isBlank() && c.isNotBlank()) coverBig = c
                                }
                                "stream_icon", "streamicon" -> {
                                    val c = normalizePosterCandidate(reader.readFirstArrayStringSafe())
                                    if (streamIcon.isBlank() && c.isNotBlank()) streamIcon = c
                                }
                                "poster_path", "poster", "poster_big", "poster_url", "cover_url", "cover_tmdb", "tmdb_poster", "tmdb_poster_path" -> {
                                    val c = normalizePosterCandidate(reader.readFirstArrayStringSafe(), isTmdbField = true)
                                    if (posterPath.isBlank() && c.isNotBlank()) posterPath = c
                                }
                                "backdrop_path", "backdrop" -> {
                                    val c = normalizePosterCandidate(reader.readFirstArrayStringSafe(), isTmdbField = true)
                                    if (backdropPath.isBlank() && c.isNotBlank()) backdropPath = c
                                }
                                "image", "image_url", "tmdb_image", "img", "thumbnail", "thumb", "pic", "icon" -> {
                                    val c = normalizePosterCandidate(reader.readFirstArrayStringSafe(), isTmdbField = true)
                                    if (extraPoster.isBlank() && c.isNotBlank()) extraPoster = c
                                }
                                else -> reader.skipValue()
                            }
                        }
                        reader.endObject()
                    } else {
                        reader.skipValue()
                    }
                }
                "category_id" -> categoryId = reader.nextStringSafe()
                "category_ids" -> categoryIdsFirst = reader.readFirstArrayStringSafe()
                "num" -> streamNumber = reader.nextIntSafe(index + 1)
                "direct_source" -> directSource = reader.nextStringSafe()
                "container_extension" -> containerExtension = reader.nextStringSafe().ifBlank {
                    if (type == MediaContentType.VOD) "mp4" else ""
                }
                "rating" -> rating = reader.nextStringSafe()
                "epg_channel_id" -> epgChannelId = reader.nextStringSafe()
                "tv_archive" -> hasArchive = reader.nextIntSafe(0) == 1
                "added" -> if (type != MediaContentType.SERIES) addedTimestamp = reader.nextLongSafe(0L) else reader.skipValue()
                "last_modified" -> if (type == MediaContentType.SERIES) addedTimestamp = reader.nextLongSafe(0L) else reader.skipValue()
                else -> reader.skipValue()
            }
        }
        reader.endObject()

        val icon = if (type == MediaContentType.SERIES) {
            firstNonBlank(cover, coverBig, streamIcon, movieImage, posterPath, extraPoster, backdropPath)
        } else {
            firstNonBlank(streamIcon, movieImage, cover, coverBig, posterPath, extraPoster, backdropPath)
        }

        val resolvedId = streamId.ifBlank { fallbackId }
        if (resolvedId.isBlank()) return null

        val resolvedCategory = categoryId.ifBlank { categoryIdsFirst }.ifBlank { "0" }
        val defaultName = when (type) {
            MediaContentType.LIVE -> "Channel $resolvedId"
            MediaContentType.VOD -> "Movie $resolvedId"
            MediaContentType.SERIES -> "Series $resolvedId"
        }
        return ChannelItem(
            id = resolvedId,
            name = name.ifBlank { defaultName },
            icon = icon,
            categoryId = resolvedCategory,
            streamNumber = streamNumber,
            directSource = directSource,
            containerExtension = if (type == MediaContentType.LIVE) "" else containerExtension,
            rating = if (type == MediaContentType.LIVE) "" else rating,
            epgChannelId = if (type == MediaContentType.LIVE) epgChannelId else "",
            hasArchive = type == MediaContentType.LIVE && hasArchive,
            addedTimestamp = addedTimestamp,
            type = type
        )
    }

    private fun openLenientJsonReader(rawReader: Reader): JsonReader? {
        val pushback = PushbackReader(rawReader.buffered(), 4)
        while (true) {
            val ch = pushback.read()
            if (ch == -1) return null
            val c = ch.toChar()
            if (c == '\uFEFF' || c.isWhitespace()) continue
            if (c != '[' && c != '{') {
                // Likely HTML error page (e.g., Cloudflare challenge or PHP fatal error)
                return null
            }
            pushback.unread(ch)
            break
        }
        return JsonReader(pushback).apply { isLenient = true }
    }

    private fun JsonReader.nextStringSafe(): String {
        return when (peek()) {
            JsonToken.NULL -> {
                nextNull()
                ""
            }
            JsonToken.STRING -> nextString().trim().let { if (it.equals("null", ignoreCase = true)) "" else it }
            JsonToken.NUMBER -> nextString().trim()
            JsonToken.BOOLEAN -> nextBoolean().toString()
            else -> {
                skipValue()
                ""
            }
        }
    }

    private fun JsonReader.nextIntSafe(default: Int): Int {
        return when (peek()) {
            JsonToken.NULL -> {
                nextNull()
                default
            }
            JsonToken.NUMBER -> nextString().trim().toIntOrNull() ?: default
            JsonToken.STRING -> nextString().trim().toIntOrNull() ?: default
            JsonToken.BOOLEAN -> if (nextBoolean()) 1 else 0
            else -> {
                skipValue()
                default
            }
        }
    }

    private fun JsonReader.nextLongSafe(default: Long): Long {
        return when (peek()) {
            JsonToken.NULL -> {
                nextNull()
                default
            }
            JsonToken.NUMBER -> nextString().trim().toLongOrNull() ?: default
            JsonToken.STRING -> nextString().trim().toLongOrNull() ?: default
            else -> {
                skipValue()
                default
            }
        }
    }

    private fun JsonReader.readFirstArrayStringSafe(): String {
        return when (peek()) {
            JsonToken.BEGIN_ARRAY -> {
                var first = ""
                beginArray()
                while (hasNext()) {
                    val v = nextStringSafe()
                    if (first.isBlank() && v.isNotBlank()) first = v
                }
                endArray()
                first
            }
            JsonToken.STRING, JsonToken.NUMBER -> nextStringSafe()
            else -> {
                skipValue()
                ""
            }
        }
    }

    fun parseShortEpg(rawJson: String, use24h: Boolean): List<EpgProgram> {
        val trimmed = cleanJsonStart(rawJson)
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
        val cleanFallbackIcon = normalizePosterCandidate(fallbackIcon)
        val trimmed = cleanJsonStart(rawJson)
        if (!trimmed.startsWith("{")) {
            return VodInfoDetail(
                vodId = vodId,
                name = fallbackName,
                cover = cleanFallbackIcon,
                backdrop = cleanFallbackIcon,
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

        val candidates = extractVodPosterCandidatesFromRoot(root, cleanFallbackIcon)
        val cover = candidates.firstOrNull().orEmpty()
        val backdrop = extractBackdrop(info, cover.ifBlank { cleanFallbackIcon })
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
            directSource = movieData.optStringSafe("direct_source"),
            certification = firstNonBlank(
                info.optStringSafe("age"),
                info.optStringSafe("mpaa_rating"),
                info.optStringSafe("certification")
            ),
            country = info.optStringSafe("country")
        )
    }

    fun parseVodPosterCandidates(rawJson: String, fallbackIcon: String = ""): List<String> {
        val cleanFallbackIcon = normalizePosterCandidate(fallbackIcon)
        val trimmed = cleanJsonStart(rawJson)
        if (!trimmed.startsWith("{")) {
            return if (cleanFallbackIcon.isNotBlank()) listOf(cleanFallbackIcon) else emptyList()
        }
        return runCatching {
            val root = JSONObject(trimmed)
            extractVodPosterCandidatesFromRoot(root, cleanFallbackIcon)
        }.getOrElse {
            if (cleanFallbackIcon.isNotBlank()) listOf(cleanFallbackIcon) else emptyList()
        }
    }

    private fun extractVodPosterCandidatesFromRoot(root: JSONObject, cleanFallbackIcon: String): List<String> {
        val info = root.optJSONObject("info") ?: JSONObject()
        val movieData = root.optJSONObject("movie_data") ?: JSONObject()
        val result = LinkedHashSet<String>()

        fun addFrom(obj: JSONObject, key: String, isTmdbField: Boolean = false) {
            extractPosterList(obj, key, isTmdbField).forEach { candidate ->
                if (candidate.isNotBlank()) result.add(candidate)
            }
        }

        addFrom(info, "movie_image")
        addFrom(info, "cover_big")
        addFrom(info, "cover")
        addFrom(info, "stream_icon")
        addFrom(info, "poster_path", isTmdbField = true)
        addFrom(info, "poster", isTmdbField = true)
        addFrom(info, "poster_big", isTmdbField = true)
        addFrom(info, "poster_url", isTmdbField = true)
        addFrom(info, "cover_url", isTmdbField = true)
        addFrom(info, "tmdb_poster", isTmdbField = true)
        addFrom(info, "tmdb_image", isTmdbField = true)
        addFrom(info, "image_url", isTmdbField = true)
        addFrom(info, "image", isTmdbField = true)
        addFrom(movieData, "stream_icon")
        addFrom(movieData, "cover_big")
        addFrom(movieData, "cover")
        addFrom(movieData, "movie_image")
        addFrom(movieData, "cover_url", isTmdbField = true)
        addFrom(movieData, "poster_url", isTmdbField = true)
        addFrom(movieData, "poster_path", isTmdbField = true)
        addFrom(root, "stream_icon")
        addFrom(root, "cover_big")
        addFrom(root, "cover")
        addFrom(root, "movie_image")
        addFrom(root, "poster_path", isTmdbField = true)
        addFrom(info, "backdrop_path", isTmdbField = true)
        addFrom(info, "backdrop", isTmdbField = true)
        addFrom(movieData, "backdrop_path", isTmdbField = true)
        addFrom(root, "backdrop_path", isTmdbField = true)
        if (cleanFallbackIcon.isNotBlank()) result.add(cleanFallbackIcon)
        return result.toList()
    }

    fun parseSeriesInfo(
        rawJson: String,
        seriesId: String,
        fallbackName: String,
        fallbackIcon: String
    ): SeriesInfoDetail {
        val cleanFallbackIcon = normalizePosterCandidate(fallbackIcon)
        val trimmed = cleanJsonStart(rawJson)
        if (!trimmed.startsWith("{")) {
            return SeriesInfoDetail(
                seriesId = seriesId,
                name = fallbackName,
                cover = cleanFallbackIcon,
                backdrop = cleanFallbackIcon,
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

        val resolvedCover = extractSeriesPosterCandidatesFromRoot(root, cleanFallbackIcon).firstOrNull().orEmpty()

        return SeriesInfoDetail(
            seriesId = seriesId,
            name = info.optStringSafe("name").ifBlank { fallbackName },
            cover = resolvedCover,
            backdrop = extractBackdrop(info, resolvedCover.ifBlank { cleanFallbackIcon }),
            plot = info.optStringSafe("plot"),
            cast = info.optStringSafe("cast"),
            director = info.optStringSafe("director"),
            genre = info.optStringSafe("genre"),
            releaseDate = info.optStringSafe("releaseDate").ifBlank { info.optStringSafe("release_date") },
            rating = info.optStringSafe("rating"),
            episodesBySeason = sortedEpisodes
        )
    }

    fun parseSeriesPosterCandidates(rawJson: String, fallbackIcon: String = ""): List<String> {
        val cleanFallbackIcon = normalizePosterCandidate(fallbackIcon)
        val trimmed = cleanJsonStart(rawJson)
        if (!trimmed.startsWith("{")) {
            return if (cleanFallbackIcon.isNotBlank()) listOf(cleanFallbackIcon) else emptyList()
        }
        return runCatching {
            val root = JSONObject(trimmed)
            extractSeriesPosterCandidatesFromRoot(root, cleanFallbackIcon)
        }.getOrElse {
            if (cleanFallbackIcon.isNotBlank()) listOf(cleanFallbackIcon) else emptyList()
        }
    }

    private fun extractSeriesPosterCandidatesFromRoot(root: JSONObject, cleanFallbackIcon: String): List<String> {
        val info = root.optJSONObject("info") ?: JSONObject()
        val result = LinkedHashSet<String>()

        fun addFrom(obj: JSONObject, key: String, isTmdbField: Boolean = false) {
            extractPosterList(obj, key, isTmdbField).forEach { candidate ->
                if (candidate.isNotBlank()) result.add(candidate)
            }
        }

        addFrom(info, "cover")
        addFrom(info, "cover_big")
        addFrom(info, "stream_icon")
        addFrom(info, "movie_image")
        addFrom(info, "poster_path", isTmdbField = true)
        addFrom(info, "poster", isTmdbField = true)
        addFrom(info, "poster_url", isTmdbField = true)
        addFrom(info, "tmdb_poster", isTmdbField = true)
        addFrom(root, "cover")
        addFrom(root, "cover_big")
        addFrom(root, "stream_icon")
        addFrom(root, "poster_path", isTmdbField = true)
        addFrom(info, "backdrop_path", isTmdbField = true)
        addFrom(info, "backdrop", isTmdbField = true)
        addFrom(root, "backdrop_path", isTmdbField = true)
        if (cleanFallbackIcon.isNotBlank()) result.add(cleanFallbackIcon)
        return result.toList()
    }

    private fun extractPosterList(
        obj: JSONObject,
        key: String,
        isTmdbField: Boolean = false
    ): List<String> {
        if (!obj.has(key) || obj.isNull(key)) return emptyList()
        return when (val rawVal = obj.opt(key)) {
            is JSONArray -> {
                val out = ArrayList<String>(rawVal.length())
                for (i in 0 until rawVal.length()) {
                    val rawStr = rawVal.optString(i, "")
                    val norm = normalizePosterCandidate(rawStr, isTmdbField = isTmdbField)
                    if (norm.isNotBlank()) out.add(norm)
                }
                out
            }
            else -> {
                val rawStr = rawVal?.toString()?.trim().orEmpty()
                val norm = normalizePosterCandidate(rawStr, isTmdbField = isTmdbField)
                if (norm.isNotBlank()) listOf(norm) else emptyList()
            }
        }
    }

    fun extractTitleHints(rawJson: String): List<String> {
        val trimmed = cleanJsonStart(rawJson)
        if (!trimmed.startsWith("{")) return emptyList()
        return runCatching {
            val root = JSONObject(trimmed)
            val info = root.optJSONObject("info") ?: JSONObject()
            val movieData = root.optJSONObject("movie_data") ?: JSONObject()
            listOf(
                info.optStringSafe("o_name"),
                info.optStringSafe("original_name"),
                info.optStringSafe("name"),
                movieData.optStringSafe("name"),
                root.optStringSafe("name")
            ).filter { it.isNotBlank() }.distinct()
        }.getOrElse { emptyList() }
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
        val epCover = firstNonBlank(
            normalizePosterCandidate(epInfo?.optStringSafe("movie_image").orEmpty()),
            normalizePosterCandidate(epInfo?.optStringSafe("cover").orEmpty()),
            normalizePosterCandidate(obj.optStringSafe("movie_image")),
            normalizePosterCandidate(obj.optStringSafe("cover"))
        )
        val episode = EpisodeItem(
            id = epId,
            episodeNum = epNum,
            seasonNum = seasonNum,
            title = obj.optStringSafe("title").ifBlank { "Episode $epNum" },
            containerExtension = obj.optStringSafe("container_extension", "mp4"),
            plot = epInfo?.optStringSafe("plot")?.takeIf { it.isNotBlank() } ?: obj.optStringSafe("plot"),
            duration = epInfo?.optStringSafe("duration")?.takeIf { it.isNotBlank() } ?: obj.optStringSafe("duration"),
            rating = epInfo?.optStringSafe("rating")?.takeIf { it.isNotBlank() } ?: obj.optStringSafe("rating"),
            cover = epCover,
            directSource = obj.optStringSafe("direct_source")
        )
        target.getOrPut(seasonNum) { mutableListOf() }.add(episode)
    }

    private fun extractBackdrop(info: JSONObject, fallback: String): String {
        val backdropAny = info.opt("backdrop_path")
        val backdropCandidate = when (backdropAny) {
            is JSONArray -> {
                var found = ""
                for (i in 0 until backdropAny.length()) {
                    val candidate = normalizePosterCandidate(backdropAny.optString(i, ""), isTmdbField = true)
                    if (candidate.isNotBlank()) {
                        found = candidate
                        break
                    }
                }
                found
            }
            is String -> normalizePosterCandidate(backdropAny, isTmdbField = true)
            else -> ""
        }
        return firstNonBlank(
            backdropCandidate,
            normalizePosterCandidate(info.optStringSafe("cover_big")),
            normalizePosterCandidate(info.optStringSafe("cover")),
            normalizePosterCandidate(info.optStringSafe("movie_image")),
            normalizePosterCandidate(fallback)
        )
    }

    private val TMDB_SIZE_PATH_REGEX =
        Regex("""^/?(w\d+(?:_and_h\d+_[a-z0-9_]+)?|original)/[A-Za-z0-9_/-]+\.(jpg|jpeg|png|webp)(\?.*)?$""", RegexOption.IGNORE_CASE)

    private fun normalizePosterCandidate(raw: String, isTmdbField: Boolean = false): String {
        val cleaned = NetworkModule.sanitizeImageUrl(raw)
        if (cleaned.isBlank()) return ""
        if (cleaned.startsWith("data:image/", ignoreCase = true)) {
            return cleaned
        }
        if (cleaned.startsWith("http://image.tmdb.org/", ignoreCase = true)) {
            return "https://" + cleaned.substring("http://".length)
        }
        if (cleaned.startsWith("http://www.themoviedb.org/t/p/", ignoreCase = true) ||
            cleaned.startsWith("https://www.themoviedb.org/t/p/", ignoreCase = true) ||
            cleaned.startsWith("http://themoviedb.org/t/p/", ignoreCase = true) ||
            cleaned.startsWith("https://themoviedb.org/t/p/", ignoreCase = true)
        ) {
            return "https://image.tmdb.org/t/p/" + cleaned.substringAfter("/t/p/")
        }
        if (cleaned.startsWith("/t/p/", ignoreCase = true) ||
            cleaned.startsWith("t/p/", ignoreCase = true)
        ) {
            return "https://image.tmdb.org/${cleaned.trimStart('/')}"
        }
        if (TMDB_SIZE_PATH_REGEX.matches(cleaned)) {
            return "https://image.tmdb.org/t/p/${cleaned.trimStart('/')}"
        }
        val pathOnlyLower = cleaned.substringBefore('?').substringBefore('#').lowercase(Locale.ROOT)
        val hasImageExt = pathOnlyLower.endsWith(".jpg") || pathOnlyLower.endsWith(".jpeg") ||
            pathOnlyLower.endsWith(".png") || pathOnlyLower.endsWith(".webp")
        if (hasImageExt) {
            val pathNoQuery = cleaned.substringBefore('?').substringBefore('#')
            val isSingleSlashPath = pathNoQuery.startsWith("/") && pathNoQuery.indexOf('/', 1) == -1
            val isBareFilename = '/' !in pathNoQuery &&
                pathNoQuery.substringBeforeLast('.').all { it.isLetterOrDigit() || it == '_' || it == '-' }
            val isLongBareHash = isBareFilename && pathNoQuery.length >= 20
            if ((isTmdbField && (isSingleSlashPath || isBareFilename)) ||
                (isSingleSlashPath && pathNoQuery.length >= 20) ||
                isLongBareHash
            ) {
                return "https://image.tmdb.org/t/p/w500/${cleaned.trimStart('/')}"
            }
        }
        return cleaned
    }

    private fun firstNonBlank(vararg values: String): String {
        for (value in values) {
            if (value.isNotBlank()) return value
        }
        return ""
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

    fun parseM3uPlaylist(rawReader: Reader): ParsedM3uCatalog? {
        val buffered = BufferedReader(rawReader, 64 * 1024)
        var sawExtM3u = false
        var checkedFirstLine = false
        var pendingName = ""
        var pendingLogo = ""
        var pendingGroup = ""
        var pendingEpgId = ""
        var hasPendingExtInf = false

        val categoriesByType = mapOf(
            MediaContentType.LIVE to linkedMapOf<String, CategoryItem>(),
            MediaContentType.VOD to linkedMapOf<String, CategoryItem>(),
            MediaContentType.SERIES to linkedMapOf<String, CategoryItem>()
        )
        val channelsByType = mapOf(
            MediaContentType.LIVE to ArrayList<ChannelItem>(256),
            MediaContentType.VOD to ArrayList<ChannelItem>(128),
            MediaContentType.SERIES to ArrayList<ChannelItem>(64)
        )

        var streamIndex = 0
        while (true) {
            val rawLine = buffered.readLine() ?: break
            val line = rawLine.trimStart('\uFEFF').trim()
            if (line.isEmpty()) continue

            if (!checkedFirstLine) {
                checkedFirstLine = true
                if (line.startsWith("<", ignoreCase = true)) {
                    return null
                }
            }

            if (line.startsWith("#EXTM3U", ignoreCase = true)) {
                sawExtM3u = true
                continue
            }

            if (line.startsWith("#EXTINF", ignoreCase = true)) {
                hasPendingExtInf = true
                pendingLogo = normalizePosterCandidate(extractM3uAttr(line, "tvg-logo"))
                pendingGroup = extractM3uAttr(line, "group-title").ifBlank { "General" }
                pendingEpgId = extractM3uAttr(line, "tvg-id")
                val tvgName = extractM3uAttr(line, "tvg-name")
                val commaIdx = line.lastIndexOf(',')
                val displayName = if (commaIdx != -1 && commaIdx < line.lastIndex) {
                    line.substring(commaIdx + 1).trim()
                } else ""
                pendingName = displayName.ifBlank { tvgName }
                continue
            }

            if (line.startsWith("#")) {
                continue
            }

            if (line.startsWith("http://", ignoreCase = true) ||
                line.startsWith("https://", ignoreCase = true)
            ) {
                streamIndex++
                val lowerUrl = line.lowercase(Locale.ROOT)
                val type = when {
                    lowerUrl.contains("/movie/") -> MediaContentType.VOD
                    lowerUrl.contains("/series/") -> MediaContentType.SERIES
                    else -> MediaContentType.LIVE
                }
                val groupName = if (hasPendingExtInf && pendingGroup.isNotBlank()) pendingGroup else "General"
                val catMap = categoriesByType.getValue(type)
                val categoryItem = catMap.getOrPut(groupName.lowercase(Locale.ROOT)) {
                    CategoryItem(
                        categoryId = "m3u_${type.name.lowercase(Locale.ROOT)}_${catMap.size + 1}",
                        categoryName = groupName,
                        type = type
                    )
                }

                val pathPart = line.substringBefore('?').trimEnd('/')
                val lastSegment = pathPart.substringAfterLast('/')
                val dotIdx = lastSegment.lastIndexOf('.')
                val ext = if (dotIdx in 1 until lastSegment.lastIndex) {
                    lastSegment.substring(dotIdx + 1).lowercase(Locale.ROOT)
                } else ""
                val rawId = if (dotIdx > 0) lastSegment.substring(0, dotIdx) else lastSegment
                val resolvedId = if (rawId.isNotBlank() && rawId.all { it.isLetterOrDigit() || it == '_' || it == '-' }) {
                    rawId
                } else {
                    "m3u_${type.name.lowercase(Locale.ROOT)}_$streamIndex"
                }

                val itemList = channelsByType.getValue(type)
                itemList.add(
                    ChannelItem(
                        id = resolvedId,
                        name = pendingName.ifBlank { "Stream $streamIndex" },
                        icon = pendingLogo,
                        categoryId = categoryItem.categoryId,
                        streamNumber = itemList.size + 1,
                        directSource = line,
                        containerExtension = if (type == MediaContentType.LIVE) "" else ext.ifBlank { "mp4" },
                        epgChannelId = if (type == MediaContentType.LIVE) pendingEpgId else "",
                        type = type
                    )
                )
                hasPendingExtInf = false
                pendingName = ""
                pendingLogo = ""
                pendingGroup = ""
                pendingEpgId = ""
            }
        }

        val total = channelsByType.values.sumOf { it.size }
        if (!sawExtM3u && total == 0) return null
        if (total == 0) return null

        return ParsedM3uCatalog(
            categories = categoriesByType.mapValues { (_, map) -> map.values.toList() },
            channels = channelsByType
        )
    }

    private fun extractM3uAttr(line: String, attrName: String): String {
        val pattern = Regex("""(?i)\b${Regex.escape(attrName)}\s*=\s*"([^"]*)"""")
        val match = pattern.find(line) ?: return ""
        return match.groupValues.getOrNull(1)?.trim().orEmpty()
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
