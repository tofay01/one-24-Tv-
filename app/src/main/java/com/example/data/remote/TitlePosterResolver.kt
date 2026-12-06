package com.example.data.remote

import com.example.domain.model.MediaContentType
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import kotlinx.coroutines.withContext
import okhttp3.Request
import org.json.JSONArray
import org.json.JSONObject
import java.net.URLEncoder
import java.nio.charset.StandardCharsets
import java.text.Normalizer
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.TimeUnit

data class CleanedMediaTitle(
    val cleanTitle: String,
    val alternateTitle: String? = null,
    val year: Int? = null
)

object TitlePosterResolver {

    private const val DESKTOP_USER_AGENT =
        "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/126.0.0.0 Safari/537.36"

    private val lookupClient by lazy {
        NetworkModule.okHttpClient.newBuilder()
            .connectTimeout(8, TimeUnit.SECONDS)
            .readTimeout(10, TimeUnit.SECONDS)
            .callTimeout(12, TimeUnit.SECONDS)
            .build()
    }

    private val lookupSemaphore = Semaphore(3)
    private val resolvedCache = ConcurrentHashMap<String, List<String>>()
    private val actorPhotoCache = ConcurrentHashMap<String, String>()

    private val LEADING_CHANNEL_PREFIX_REGEX = Regex(
        """^\s*(?:[\[(]?(?:FR|EN|US|UK|AR|ES|DE|IT|PT|TR|NL|BE|CH|CA|VOD|VIP|TOP|NEW|4K|UHD|FHD|HD|SD|MULTI|VF|VFF|VOSTFR|SUB)[\])]?\s*[:|\-–—/]+\s*)+""",
        RegexOption.IGNORE_CASE
    )
    private val LEADING_BRACKET_TAG_REGEX = Regex("""^\s*(?:\[[^\]]{1,24}\]|\([^)]{1,18}\)|\|[^|]{1,20}\|)\s*""")
    private val TRAILING_PARENS_OR_BRACKETS_REGEX = Regex("""(?:\([^)]*\)|\[[^\]]*\]|\{[^}]*\})""")
    private val YEAR_REGEX = Regex("""\b(19\d{2}|20[0-3]\d)\b""")
    private val QUALITY_TOKENS_REGEX = Regex(
        """\b(?:2160p|1080p|720p|480p|4k|uhd|fhd|hd|sd|cam|ts|hdcam|web[- ]?dl|webrip|bluray|bdrip|dvdrip|remux|hdr10?|dv|hevc|h\.?264|h\.?265|x264|x265|aac|ac3|dts|multi|dual|truefrench|french|vostfr|vost|vff|vfq|vf|subbed|dubbed|extended|unrated|repack|proper|amzn|nf|dsnp|atvp|مترجم|مدبلج|اون\s*لاين|حصري)\b""",
        RegexOption.IGNORE_CASE
    )
    private val DIRECTOR_POSSESSIVE_REGEX = Regex("""^[A-Za-zÀ-ÖØ-öø-ÿ.'\-\s]{3,32}'s\s+(.+)$""")
    private val SEASON_SUFFIX_REGEX = Regex("""\b(?:S\d{1,2}(?:E\d{1,2})?|Season\s*\d+|Saison\s*\d+|الموسم\s*\d+)\b.*$""", RegexOption.IGNORE_CASE)
    private val MZSTATIC_SIZE_REGEX = Regex("""/\d+x\d+bb\.""", RegexOption.IGNORE_CASE)
    private val IMDB_SIZE_REGEX = Regex("""\._V1_.*\.""", RegexOption.IGNORE_CASE)
    private val FRENCH_HINT_REGEX = Regex(
        """(?:[àâäæçéèêëîïôœùûüÿ]|\b(?:le|la|les|un|une|des|du|aux|et|ou|dans|pour|avec|sans|sur|sous)\b)""",
        RegexOption.IGNORE_CASE
    )
    private val ARABIC_PREFIX_REGEX = Regex("""^(?:فيلم|مسلسل)\s+(.+)$""")

    fun parseCleanTitle(rawName: String): CleanedMediaTitle {
        var working = rawName.trim()
        if (working.isBlank()) return CleanedMediaTitle("")

        // Strip leading IPTV bouquet/country/quality prefixes like "FR | ", "[FR] ", "|AR| "
        repeat(3) {
            val prev = working
            working = working
                .replace(LEADING_CHANNEL_PREFIX_REGEX, "")
                .replace(LEADING_BRACKET_TAG_REGEX, "")
                .trim()
            if (working == prev) return@repeat
        }

        // Capture last plausible release year before stripping tags
        val allYears = YEAR_REGEX.findAll(working).mapNotNull { it.groupValues[1].toIntOrNull() }.toList()
        val year = allYears.lastOrNull()

        // Strip season suffix for series lookups (e.g. "Show Name S01" -> "Show Name")
        working = working.replace(SEASON_SUFFIX_REGEX, " ")

        // Remove parenthesized/bracketed tags like "(2023)", "[MULTI]", "(VOSTFR)"
        working = working.replace(TRAILING_PARENS_OR_BRACKETS_REGEX, " ")

        // Replace dot/underscore filename separators when the title has no spaces
        if (!working.contains(' ') && (working.count { it == '.' } >= 2 || working.count { it == '_' } >= 2)) {
            working = working.replace('.', ' ').replace('_', ' ')
        }

        // Remove release quality tokens
        working = working.replace(QUALITY_TOKENS_REGEX, " ")

        // Strip trailing standalone year only if other words remain (preserves titles like "1917" or "2012")
        if (year != null) {
            val withoutYear = working.replace(Regex("""(?:\s*[-|:]?\s*\b$year\b\s*)$"""), "").trim()
            if (withoutYear.length >= 2 && withoutYear.any { it.isLetterOrDigit() }) {
                working = withoutYear
            }
        }

        val cleaned = working
            .replace(Regex("""\s+"""), " ")
            .trim(' ', '-', ':', '|', '/', ',', '.')

        if (cleaned.isBlank()) {
            return CleanedMediaTitle(rawName.trim(), null, year)
        }

        // Build an optional fallback query (e.g. "Guy Ritchie's The Covenant" -> "The Covenant",
        // or "فيلم الفيل الازرق" -> "الفيل الازرق")
        val alternate = when {
            DIRECTOR_POSSESSIVE_REGEX.matches(cleaned) -> {
                DIRECTOR_POSSESSIVE_REGEX.find(cleaned)?.groupValues?.getOrNull(1)?.trim()
            }
            ARABIC_PREFIX_REGEX.matches(cleaned) -> {
                ARABIC_PREFIX_REGEX.find(cleaned)?.groupValues?.getOrNull(1)?.trim()
            }
            cleaned.contains(" - ") -> cleaned.substringBefore(" - ").trim().takeIf { it.length >= 3 }
            else -> null
        }?.takeIf { it.isNotBlank() && !it.equals(cleaned, ignoreCase = true) }

        return CleanedMediaTitle(
            cleanTitle = cleaned,
            alternateTitle = alternate,
            year = year
        )
    }

    suspend fun resolvePosterCandidates(
        rawName: String,
        type: MediaContentType,
        alternateNames: List<String> = emptyList(),
        fetcher: (suspend (String) -> String?)? = null
    ): List<String> = withContext(Dispatchers.IO) {
        if (type == MediaContentType.LIVE) return@withContext emptyList()
        val parsed = parseCleanTitle(rawName)
        if (parsed.cleanTitle.isBlank()) return@withContext emptyList()

        val cacheKey = "${type.name}|${normalizeForMatch(parsed.cleanTitle)}|${parsed.year ?: 0}"
        if (fetcher == null) {
            resolvedCache[cacheKey]?.let { return@withContext it }
        }

        val effectiveFetch: suspend (String) -> String? = fetcher ?: { url -> fetchJsonDefault(url) }

        val queries = buildQueryList(parsed, alternateNames)
        val candidates = LinkedHashSet<String>()

        suspend fun runLookup() {
            // 1. IMDb Suggestion CDN (fast, multilingual, includes movies & TV series)
            for (q in queries) {
                val imdbResults = queryImdbSuggestions(q, parsed.cleanTitle, parsed.year, type, effectiveFetch)
                imdbResults.forEach { candidates.add(it) }
                if (candidates.size >= 2) break
            }

            // 2. Apple iTunes Search API (high-res vertical movie/TV posters from mzstatic CDN)
            if (candidates.size < 2) {
                val preferFranceStore = FRENCH_HINT_REGEX.containsMatchIn(parsed.cleanTitle) ||
                    FRENCH_HINT_REGEX.containsMatchIn(rawName)
                val stores = if (preferFranceStore) listOf("FR", "US") else listOf("US", "FR")
                for (q in queries.take(3)) {
                    for (store in stores) {
                        val itunesResults = queryItunesSearch(
                            query = q,
                            targetCleanTitle = parsed.cleanTitle,
                            targetYear = parsed.year,
                            type = type,
                            countryCode = store,
                            fetcher = effectiveFetch
                        )
                        itunesResults.forEach { candidates.add(it) }
                        if (itunesResults.isNotEmpty()) break
                    }
                    if (candidates.size >= 2) break
                }
            }

            // 3. TVMaze API fallback for Series
            if (type == MediaContentType.SERIES && candidates.isEmpty()) {
                for (q in queries.take(3)) {
                    val tvMazeResults = queryTvMaze(q, parsed.cleanTitle, parsed.year, effectiveFetch)
                    tvMazeResults.forEach { candidates.add(it) }
                    if (candidates.isNotEmpty()) break
                }
            }
        }

        if (fetcher != null) {
            runLookup()
        } else {
            lookupSemaphore.withPermit {
                resolvedCache[cacheKey]?.let { return@withContext it }
                runLookup()
                resolvedCache[cacheKey] = candidates.toList()
            }
        }

        candidates.toList()
    }

    suspend fun resolveActorPhoto(
        actorName: String,
        fetcher: (suspend (String) -> String?)? = null
    ): String = withContext(Dispatchers.IO) {
        val cleanName = actorName.trim().replace(Regex("""\s+"""), " ")
        if (cleanName.length < 2) return@withContext ""
        val cacheKey = normalizeForMatch(cleanName)
        if (cacheKey.isBlank()) return@withContext ""
        if (fetcher == null) {
            actorPhotoCache[cacheKey]?.let { return@withContext it }
        }
        val effectiveFetch: suspend (String) -> String? = fetcher ?: { url -> fetchJsonDefault(url) }
        val encoded = urlEncodePathSegment(cleanName.lowercase(Locale.ROOT))
        val url = "https://v3.sg.media-imdb.com/suggestion/x/$encoded.json"

        val resolved = if (fetcher != null) {
            effectiveFetch(url)?.let { parseImdbActorPhotoJson(it, cleanName) }.orEmpty()
        } else {
            lookupSemaphore.withPermit {
                actorPhotoCache[cacheKey]?.let { return@withPermit it }
                val photo = effectiveFetch(url)?.let { parseImdbActorPhotoJson(it, cleanName) }.orEmpty()
                actorPhotoCache[cacheKey] = photo
                photo
            }
        }
        resolved
    }

    internal fun parseImdbActorPhotoJson(rawJson: String, actorName: String): String {
        return runCatching {
            val root = JSONObject(XtreamParser.cleanJsonStart(rawJson))
            val arr = root.optJSONArray("d") ?: return ""
            val normTarget = normalizeForMatch(actorName)
            var bestScore = 0
            var bestUrl = ""
            for (i in 0 until arr.length()) {
                val obj = arr.optJSONObject(i) ?: continue
                val id = obj.optString("id", "").trim()
                if (!id.startsWith("nm")) continue
                val rawImg = obj.optJSONObject("i")?.optString("imageUrl", "")?.trim().orEmpty()
                if (rawImg.isBlank()) continue
                val candidateName = obj.optString("l", "").trim()
                val score = scoreTitleMatch(normTarget, normalizeForMatch(candidateName))
                if (score > bestScore) {
                    val resized = resizeImdbImageUrl(rawImg)
                    if (resized.isNotBlank()) {
                        bestScore = score
                        bestUrl = resized
                    }
                }
            }
            bestUrl
        }.getOrDefault("")
    }

    fun clearCache() {
        resolvedCache.clear()
        actorPhotoCache.clear()
    }

    private fun buildQueryList(parsed: CleanedMediaTitle, alternateNames: List<String>): List<String> {
        val queries = LinkedHashSet<String>()
        queries.add(parsed.cleanTitle)
        parsed.alternateTitle?.let { alt ->
            queries.add(alt)
        }
        alternateNames.forEach { altRaw ->
            val altParsed = parseCleanTitle(altRaw)
            if (altParsed.cleanTitle.isNotBlank() &&
                !altParsed.cleanTitle.equals(parsed.cleanTitle, ignoreCase = true)
            ) {
                queries.add(altParsed.cleanTitle)
            }
        }
        if (parsed.year != null) {
            queries.add("${parsed.cleanTitle} ${parsed.year}")
        }
        return queries.toList()
    }

    private suspend fun queryImdbSuggestions(
        query: String,
        targetCleanTitle: String,
        targetYear: Int?,
        type: MediaContentType,
        fetcher: suspend (String) -> String?
    ): List<String> {
        val encoded = urlEncodePathSegment(query.lowercase(Locale.ROOT))
        val url = "https://v3.sg.media-imdb.com/suggestion/x/$encoded.json"
        val raw = fetcher(url) ?: return emptyList()
        return parseImdbSuggestionsJson(raw, targetCleanTitle, targetYear, type, query)
    }

    internal fun parseImdbSuggestionsJson(
        rawJson: String,
        targetCleanTitle: String,
        targetYear: Int?,
        type: MediaContentType,
        queryTitle: String = targetCleanTitle
    ): List<String> {
        return runCatching {
            val root = JSONObject(XtreamParser.cleanJsonStart(rawJson))
            val arr = root.optJSONArray("d") ?: return emptyList()
            val scored = ArrayList<Pair<Int, String>>()
            val normTarget = normalizeForMatch(targetCleanTitle)
            val normQuery = normalizeForMatch(queryTitle)

            for (i in 0 until arr.length()) {
                val obj = arr.optJSONObject(i) ?: continue
                val imgObj = obj.optJSONObject("i") ?: continue
                val rawImg = imgObj.optString("imageUrl", "").trim()
                if (rawImg.isBlank()) continue
                val title = obj.optString("l", "").trim()
                val kind = obj.optString("q", "").trim().lowercase(Locale.ROOT)
                val resultYear = obj.optInt("y", 0).takeIf { it in 1900..2100 }

                val normTitle = normalizeForMatch(title)
                var score = maxOf(
                    scoreTitleMatch(normTarget, normTitle),
                    scoreTitleMatch(normQuery, normTitle)
                )
                if (score <= 0) continue

                score += when (type) {
                    MediaContentType.VOD -> when {
                        kind.contains("feature") || kind == "movie" || kind.contains("tv movie") -> 35
                        kind.contains("tv series") || kind.contains("tv mini") -> -20
                        else -> 0
                    }
                    MediaContentType.SERIES -> when {
                        kind.contains("tv series") || kind.contains("tv mini") -> 35
                        kind.contains("feature") -> -20
                        else -> 0
                    }
                    MediaContentType.LIVE -> 0
                }

                if (targetYear != null && resultYear != null) {
                    val diff = kotlin.math.abs(resultYear - targetYear)
                    score += when {
                        diff == 0 -> 45
                        diff == 1 -> 20
                        diff <= 2 -> 5
                        else -> -25
                    }
                }

                val resized = resizeImdbImageUrl(rawImg)
                if (resized.isNotBlank()) {
                    scored.add(score to resized)
                }
            }

            scored.sortedByDescending { it.first }
                .map { it.second }
                .distinct()
                .take(2)
        }.getOrElse { emptyList() }
    }

    private suspend fun queryItunesSearch(
        query: String,
        targetCleanTitle: String,
        targetYear: Int?,
        type: MediaContentType,
        countryCode: String,
        fetcher: suspend (String) -> String?
    ): List<String> {
        val encodedTerm = urlEncodeQueryParam(query)
        val media = if (type == MediaContentType.SERIES) "tvShow" else "movie"
        val entity = if (type == MediaContentType.SERIES) "tvSeason" else "movie"
        val url = "https://itunes.apple.com/search?term=$encodedTerm&country=$countryCode&media=$media&entity=$entity&limit=6"
        val raw = fetcher(url) ?: return emptyList()
        return parseItunesSearchJson(raw, targetCleanTitle, targetYear, query)
    }

    internal fun parseItunesSearchJson(
        rawJson: String,
        targetCleanTitle: String,
        targetYear: Int?,
        queryTitle: String = targetCleanTitle
    ): List<String> {
        return runCatching {
            val root = JSONObject(XtreamParser.cleanJsonStart(rawJson))
            val arr = root.optJSONArray("results") ?: return emptyList()
            val scored = ArrayList<Pair<Int, String>>()
            val normTarget = normalizeForMatch(targetCleanTitle)
            val normQuery = normalizeForMatch(queryTitle)

            for (i in 0 until arr.length()) {
                val obj = arr.optJSONObject(i) ?: continue
                val artwork = obj.optString("artworkUrl100", "").trim()
                    .ifBlank { obj.optString("artworkUrl60", "").trim() }
                if (artwork.isBlank()) continue

                val title = obj.optString("trackName", "").trim()
                    .ifBlank { obj.optString("collectionName", "").trim() }
                val releaseDate = obj.optString("releaseDate", "").trim()
                val resultYear = releaseDate.take(4).toIntOrNull()?.takeIf { it in 1900..2100 }

                val normTitle = normalizeForMatch(title)
                var score = maxOf(
                    scoreTitleMatch(normTarget, normTitle),
                    scoreTitleMatch(normQuery, normTitle)
                )
                if (score <= 0) continue

                if (targetYear != null && resultYear != null) {
                    val diff = kotlin.math.abs(resultYear - targetYear)
                    score += when {
                        diff == 0 -> 45
                        diff == 1 -> 20
                        diff <= 2 -> 5
                        else -> -25
                    }
                }

                val upgraded = resizeItunesArtworkUrl(artwork)
                if (upgraded.isNotBlank()) {
                    scored.add(score to upgraded)
                }
            }

            scored.sortedByDescending { it.first }
                .map { it.second }
                .distinct()
                .take(2)
        }.getOrElse { emptyList() }
    }

    private suspend fun queryTvMaze(
        query: String,
        targetCleanTitle: String,
        targetYear: Int?,
        fetcher: suspend (String) -> String?
    ): List<String> {
        val encoded = urlEncodeQueryParam(query)
        val url = "https://api.tvmaze.com/search/shows?q=$encoded"
        val raw = fetcher(url) ?: return emptyList()
        return parseTvMazeSearchJson(raw, targetCleanTitle, targetYear, query)
    }

    internal fun parseTvMazeSearchJson(
        rawJson: String,
        targetCleanTitle: String,
        targetYear: Int?,
        queryTitle: String = targetCleanTitle
    ): List<String> {
        return runCatching {
            val arr = JSONArray(XtreamParser.cleanJsonStart(rawJson))
            val scored = ArrayList<Pair<Int, String>>()
            val normTarget = normalizeForMatch(targetCleanTitle)
            val normQuery = normalizeForMatch(queryTitle)

            for (i in 0 until arr.length()) {
                val entry = arr.optJSONObject(i) ?: continue
                val show = entry.optJSONObject("show") ?: continue
                val image = show.optJSONObject("image") ?: continue
                val rawImg = image.optString("medium", "").trim()
                    .ifBlank { image.optString("original", "").trim() }
                    .let { if (it.startsWith("http://", ignoreCase = true)) "https://${it.substring(7)}" else it }
                if (rawImg.isBlank()) continue

                val name = show.optString("name", "").trim()
                val premiered = show.optString("premiered", "").trim()
                val resultYear = premiered.take(4).toIntOrNull()?.takeIf { it in 1900..2100 }

                val normTitle = normalizeForMatch(name)
                var score = maxOf(
                    scoreTitleMatch(normTarget, normTitle),
                    scoreTitleMatch(normQuery, normTitle)
                )
                if (score <= 0) continue

                if (targetYear != null && resultYear != null) {
                    val diff = kotlin.math.abs(resultYear - targetYear)
                    score += when {
                        diff == 0 -> 40
                        diff == 1 -> 18
                        else -> -15
                    }
                }
                scored.add(score to rawImg)
            }

            scored.sortedByDescending { it.first }
                .map { it.second }
                .distinct()
                .take(2)
        }.getOrElse { emptyList() }
    }

    private fun scoreTitleMatch(normTarget: String, normCandidate: String): Int {
        if (normTarget.isBlank() || normCandidate.isBlank()) return 0
        if (normTarget == normCandidate) return 100
        if (normCandidate.contains(normTarget) || normTarget.contains(normCandidate)) return 65

        val targetWords = normTarget.split(' ').filter { it.length >= 2 }.toSet()
        val candidateWords = normCandidate.split(' ').filter { it.length >= 2 }.toSet()
        if (targetWords.isEmpty() || candidateWords.isEmpty()) return 0
        val overlap = targetWords.intersect(candidateWords).size
        if (overlap == 0) return 0
        val ratio = (overlap * 100) / maxOf(targetWords.size, candidateWords.size)
        return if (ratio >= 40) ratio / 2 else 0
    }

    private fun normalizeForMatch(text: String): String {
        val decomposed = Normalizer.normalize(text, Normalizer.Form.NFD)
        val noMarks = decomposed.replace(Regex("""\p{Mn}+"""), "")
        return noMarks.lowercase(Locale.ROOT)
            .replace(Regex("""['’`]"""), "")
            .replace(Regex("""[^\p{L}\p{N}]+"""), " ")
            .trim()
    }

    internal fun resizeImdbImageUrl(rawUrl: String): String {
        val httpsUrl = if (rawUrl.startsWith("http://", ignoreCase = true)) {
            "https://${rawUrl.substring(7)}"
        } else {
            rawUrl
        }
        return if (IMDB_SIZE_REGEX.containsMatchIn(httpsUrl)) {
            httpsUrl.replace(IMDB_SIZE_REGEX, "._V1_QL80_UX450_.")
        } else {
            httpsUrl
        }
    }

    internal fun resizeItunesArtworkUrl(rawUrl: String): String {
        val httpsUrl = if (rawUrl.startsWith("http://", ignoreCase = true)) {
            "https://${rawUrl.substring(7)}"
        } else {
            rawUrl
        }
        return MZSTATIC_SIZE_REGEX.replace(httpsUrl, "/600x600bb.")
    }

    private fun urlEncodeQueryParam(value: String): String {
        return URLEncoder.encode(value, StandardCharsets.UTF_8.name())
    }

    private fun urlEncodePathSegment(value: String): String {
        return URLEncoder.encode(value, StandardCharsets.UTF_8.name()).replace("+", "%20")
    }

    private suspend fun fetchJsonDefault(url: String): String? {
        return try {
            val req = Request.Builder()
                .url(url)
                .header("User-Agent", DESKTOP_USER_AGENT)
                .header("Accept", "application/json, text/plain, */*")
                .header("Accept-Language", "fr-FR,fr;q=0.9,en-US;q=0.8,en;q=0.7,ar;q=0.6")
                .build()
            lookupClient.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return null
                val body = resp.body?.string()?.trim()
                if (body.isNullOrBlank()) null else body
            }
        } catch (ce: CancellationException) {
            throw ce
        } catch (_: Throwable) {
            null
        }
    }
}
