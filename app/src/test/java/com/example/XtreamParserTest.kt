package com.example

import com.example.data.remote.NetworkModule
import com.example.data.remote.XtreamParser
import kotlinx.coroutines.flow.first
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class XtreamParserTest {

    @Test
    fun normalizeHostUrl_handlesMissingSchemeAndTrailingApiPath() {
        assertEquals(
            "http://example.com:8080",
            NetworkModule.normalizeHostUrl("  example.com:8080/ ")
        )
        assertEquals(
            "https://tv.example.com",
            NetworkModule.normalizeHostUrl("https://tv.example.com/player_api.php?username=abc")
        )
    }

    @Test
    fun parseAuthResponse_handlesStringAndIntAuthValues() {
        val json = """
            {
              "user_info": {
                "username": "user1",
                "auth": "1",
                "status": "Active",
                "exp_date": "1893456000",
                "is_trial": "0",
                "active_cons": 1,
                "max_connections": "2"
              },
              "server_info": {
                "url": "tv.example.com",
                "port": "8080",
                "server_protocol": "http"
              }
            }
        """.trimIndent()

        val details = XtreamParser.parseAuthResponse(json)
        assertEquals(1, details.auth)
        assertTrue(details.isActive)
        assertEquals("user1", details.username)
        assertEquals("2", details.maxConnections)
    }

    @Test
    fun parseSeriesInfo_handlesJsonObjectAndJsonArrayEpisodes() {
        val objectStyleJson = """
            {
              "info": {"name": "Test Series", "rating": "8.5"},
              "episodes": {
                "1": [
                  {"id": "101", "episode_num": 1, "title": "Pilot", "container_extension": "mp4"},
                  {"id": "102", "episode_num": 2, "title": "Second", "container_extension": "mkv"}
                ],
                "2": [
                  {"id": "201", "episode_num": 1, "title": "S2E1", "container_extension": "mp4"}
                ]
              }
            }
        """.trimIndent()

        val parsedObj = XtreamParser.parseSeriesInfo(objectStyleJson, "10", "Fallback", "")
        assertEquals(2, parsedObj.episodesBySeason.size)
        assertEquals(2, parsedObj.episodesBySeason[1]?.size)
        assertEquals("mkv", parsedObj.episodesBySeason[1]?.get(1)?.containerExtension)

        val arrayStyleJson = """
            {
              "info": {"name": "Array Series"},
              "episodes": [
                [
                  {"id": "301", "episode_num": 1, "season": 1, "title": "Ep 1", "container_extension": "mp4"}
                ]
              ]
            }
        """.trimIndent()

        val parsedArr = XtreamParser.parseSeriesInfo(arrayStyleJson, "20", "Fallback", "")
        assertEquals(1, parsedArr.episodesBySeason[1]?.size)
        assertEquals("301", parsedArr.episodesBySeason[1]?.firstOrNull()?.id)
    }

    @Test
    fun streamingParsers_handleBomKeyedObjectsAndCategoryIds_andRejectHtml() {
        val catsWithBomAndObject = "\uFEFF" + """
            {
              "0": {"category_id": "10", "category_name": "Sports"},
              "1": {"id": "20", "name": "News"}
            }
        """.trimIndent()
        val cats = XtreamParser.parseCategories(catsWithBomAndObject, com.example.domain.model.MediaContentType.LIVE)
        assertEquals(2, cats.size)
        assertEquals("10", cats[0].categoryId)
        assertEquals("Sports", cats[0].categoryName)
        assertEquals("20", cats[1].categoryId)
        assertEquals("News", cats[1].categoryName)

        val streamsWithCategoryIds = "\uFEFF" + """
            [
              {"num": 1, "name": "beIN 1", "stream_id": 501, "category_id": "", "category_ids": [10, 99]},
              {"num": 2, "name": "News HD", "id": "502", "category_ids": ["20"]}
            ]
        """.trimIndent()
        val streams = XtreamParser.parseLiveStreams(streamsWithCategoryIds)
        assertEquals(2, streams.size)
        assertEquals("501", streams[0].id)
        assertEquals("10", streams[0].categoryId)
        assertEquals("502", streams[1].id)
        assertEquals("20", streams[1].categoryId)

        val htmlBlocked = "<!DOCTYPE html><html><title>Attention Required! | Cloudflare</title></html>"
        org.junit.Assert.assertNull(
            XtreamParser.parseCategoriesStream(
                java.io.StringReader(htmlBlocked),
                com.example.domain.model.MediaContentType.LIVE
            )
        )
    }

    @Test
    fun loginAndSync_retriesWithFallbackUserAgentWhenFirstReturns403() = kotlinx.coroutines.runBlocking {
        val ctx = androidx.test.core.app.ApplicationProvider.getApplicationContext<android.content.Context>()
        val db = androidx.room.Room.inMemoryDatabaseBuilder(
            ctx,
            com.example.data.local.AppDatabase::class.java
        ).allowMainThreadQueries().build()
        val prefs = com.example.data.local.UserPreferencesRepository(ctx)

        val fakeApi = object : com.example.data.remote.XtreamApiService {
            override suspend fun callApi(
                url: String,
                params: Map<String, String>,
                userAgent: String
            ): retrofit2.Response<okhttp3.ResponseBody> {
                if (userAgent == NetworkModule.IPTV_USER_AGENT) {
                    return retrofit2.Response.error(
                        403,
                        okhttp3.ResponseBody.create(null, "<html>403 Forbidden</html>")
                    )
                }
                val action = params["action"].orEmpty()
                val json = when (action) {
                    "" -> """{"user_info":{"username":"u1","auth":1,"status":"Active"},"server_info":{"url":"20272028.com","port":"2095","server_protocol":"http"}}"""
                    "get_live_categories" -> """[{"category_id":"1","category_name":"Arabic"}]"""
                    "get_live_streams" -> """[{"stream_id":10,"name":"Ch 1","category_id":"1","num":1}]"""
                    "get_vod_categories" -> """[]"""
                    "get_vod_streams" -> """[]"""
                    "get_series_categories" -> """[]"""
                    "get_series" -> """[]"""
                    else -> """[]"""
                }
                return retrofit2.Response.success(okhttp3.ResponseBody.create(null, json))
            }
        }

        try {
            val repo = com.example.data.repository.IptvRepository(fakeApi, db.iptvDao(), prefs)
            val result = repo.loginAndSync(
                com.example.domain.model.ServerCredentials(
                    hostUrl = "http://20272028.com:2095",
                    username = "u1",
                    password = "p1"
                )
            )
            assertTrue(result is com.example.data.repository.LoginResult.Success)
            val sKey = NetworkModule.buildServerKey("http://20272028.com:2095", "u1")
            assertEquals(1, db.iptvDao().getChannelCount(sKey, com.example.domain.model.MediaContentType.LIVE.name))
        } finally {
            db.close()
        }
    }

    @Test
    fun streamingParsers_handleWrapperArraysAndPartialRecovery() {
        val wrappedCats = """{"error": false, "data": [{"category_id": "1", "category_name": "Sports"}]}"""
        val cats = XtreamParser.parseCategories(wrappedCats, com.example.domain.model.MediaContentType.LIVE)
        assertEquals(1, cats.size)
        assertEquals("Sports", cats[0].categoryName)

        val truncatedStreams = """[{"stream_id": 11, "name": "Ch One", "category_id": "1"}, {"stream_id": 12"""
        val partial = XtreamParser.parseStreamsStream(
            java.io.StringReader(truncatedStreams),
            com.example.domain.model.MediaContentType.LIVE
        )
        assertEquals(1, partial?.size)
        assertEquals("11", partial?.firstOrNull()?.id)
    }

    @Test
    fun parseM3uPlaylist_classifiesLiveVodSeries() {
        val m3u = """
            #EXTM3U
            #EXTINF:-1 tvg-id="ch1" tvg-logo="http://img/1.png" group-title="Arabic",MBC 1
            http://srv.example.com:8080/live/u/p/101.ts
            #EXTINF:-1 group-title="Action",Desert Film
            http://srv.example.com:8080/movie/u/p/202.mp4
            #EXTINF:-1 group-title="Drama",Al Hayba S01E01
            http://srv.example.com:8080/series/u/p/303.mkv
        """.trimIndent()

        val parsed = XtreamParser.parseM3uPlaylist(java.io.StringReader(m3u))
        org.junit.Assert.assertNotNull(parsed)
        assertEquals(1, parsed?.channels?.get(com.example.domain.model.MediaContentType.LIVE)?.size)
        assertEquals(1, parsed?.channels?.get(com.example.domain.model.MediaContentType.VOD)?.size)
        assertEquals(1, parsed?.channels?.get(com.example.domain.model.MediaContentType.SERIES)?.size)
        assertEquals("MBC 1", parsed?.channels?.get(com.example.domain.model.MediaContentType.LIVE)?.first()?.name)
        assertEquals("mkv", parsed?.channels?.get(com.example.domain.model.MediaContentType.SERIES)?.first()?.containerExtension)
    }

    @Test
    fun loginAndSync_blocksEmptyDashboardAndUsesM3uFallbackWhenStreams403() = kotlinx.coroutines.runBlocking {
        val ctx = androidx.test.core.app.ApplicationProvider.getApplicationContext<android.content.Context>()
        val db = androidx.room.Room.inMemoryDatabaseBuilder(
            ctx,
            com.example.data.local.AppDatabase::class.java
        ).allowMainThreadQueries().build()
        val prefs = com.example.data.local.UserPreferencesRepository(ctx)

        val emptyApi = object : com.example.data.remote.XtreamApiService {
            override suspend fun callApi(
                url: String,
                params: Map<String, String>,
                userAgent: String
            ): retrofit2.Response<okhttp3.ResponseBody> {
                if (url.endsWith("/get.php")) {
                    return retrofit2.Response.error(403, okhttp3.ResponseBody.create(null, "Blocked"))
                }
                val action = params["action"].orEmpty()
                val json = when (action) {
                    "" -> """{"user_info":{"username":"u1","auth":1,"status":"Active"},"server_info":{"url":"alt.example.com","port":"2095","server_protocol":"http"}}"""
                    else -> """[]"""
                }
                return retrofit2.Response.success(okhttp3.ResponseBody.create(null, json))
            }
        }

        val m3uFallbackApi = object : com.example.data.remote.XtreamApiService {
            override suspend fun callApi(
                url: String,
                params: Map<String, String>,
                userAgent: String
            ): retrofit2.Response<okhttp3.ResponseBody> {
                if (url.endsWith("/get.php")) {
                    val m3u = """
                        #EXTM3U
                        #EXTINF:-1 group-title="Sports",Live One
                        http://alt.example.com:2095/live/u1/p1/55.ts
                    """.trimIndent()
                    return retrofit2.Response.success(okhttp3.ResponseBody.create(null, m3u))
                }
                val action = params["action"].orEmpty()
                return if (action.isEmpty()) {
                    retrofit2.Response.success(
                        okhttp3.ResponseBody.create(
                            null,
                            """{"user_info":{"username":"u1","auth":1,"status":"Active"},"server_info":{"url":"alt.example.com","port":"2095","server_protocol":"http"}}"""
                        )
                    )
                } else {
                    retrofit2.Response.error(403, okhttp3.ResponseBody.create(null, "403 Forbidden"))
                }
            }
        }

        try {
            val emptyRepo = com.example.data.repository.IptvRepository(emptyApi, db.iptvDao(), prefs)
            val emptyRes = emptyRepo.loginAndSync(
                com.example.domain.model.ServerCredentials(hostUrl = "http://alt.example.com:2095", username = "u1", password = "p1")
            )
            assertTrue(emptyRes is com.example.data.repository.LoginResult.Error)

            val m3uRepo = com.example.data.repository.IptvRepository(m3uFallbackApi, db.iptvDao(), prefs)
            val m3uRes = m3uRepo.loginAndSync(
                com.example.domain.model.ServerCredentials(hostUrl = "http://alt.example.com:2095", username = "u1", password = "p1")
            )
            assertTrue(m3uRes is com.example.data.repository.LoginResult.Success)
            val sKey = NetworkModule.buildServerKey("http://alt.example.com:2095", "u1")
            assertEquals(1, db.iptvDao().getChannelCount(sKey, com.example.domain.model.MediaContentType.LIVE.name))
        } finally {
            db.close()
        }
    }

    @Test
    fun loginAndSync_fallsBackToM3uWhenPlayerApiAuth403_andAcceptsTrialStatus() = kotlinx.coroutines.runBlocking {
        val ctx = androidx.test.core.app.ApplicationProvider.getApplicationContext<android.content.Context>()
        val db = androidx.room.Room.inMemoryDatabaseBuilder(
            ctx,
            com.example.data.local.AppDatabase::class.java
        ).allowMainThreadQueries().build()
        val prefs = com.example.data.local.UserPreferencesRepository(ctx)

        val apiBlockedAuth = object : com.example.data.remote.XtreamApiService {
            override suspend fun callApi(
                url: String,
                params: Map<String, String>,
                userAgent: String
            ): retrofit2.Response<okhttp3.ResponseBody> {
                if (url.endsWith("/get.php")) {
                    val m3u = """
                        #EXTM3U
                        #EXTINF:-1 group-title="General",Channel Alpha
                        http://host403.example.com:8080/live/u1/p1/77.ts
                    """.trimIndent()
                    return retrofit2.Response.success(okhttp3.ResponseBody.create(null, m3u))
                }
                return retrofit2.Response.error(403, okhttp3.ResponseBody.create(null, "403 Forbidden"))
            }
        }

        val apiTrialStatus = object : com.example.data.remote.XtreamApiService {
            override suspend fun callApi(
                url: String,
                params: Map<String, String>,
                userAgent: String
            ): retrofit2.Response<okhttp3.ResponseBody> {
                val action = params["action"].orEmpty()
                val json = when (action) {
                    "" -> """{"user_info":{"username":"u2","auth":1,"status":"Trial"},"server_info":{"url":"trial.example.com","port":"8080","server_protocol":"http"}}"""
                    "get_live_categories" -> """[{"category_id":"1","category_name":"Trial Bouquet"}]"""
                    "get_live_streams" -> """[{"stream_id":88,"name":"Trial Live","category_id":"1","num":1}]"""
                    else -> """[]"""
                }
                return retrofit2.Response.success(okhttp3.ResponseBody.create(null, json))
            }
        }

        try {
            val repoBlocked = com.example.data.repository.IptvRepository(apiBlockedAuth, db.iptvDao(), prefs)
            val blockedRes = repoBlocked.loginAndSync(
                com.example.domain.model.ServerCredentials(hostUrl = "http://host403.example.com:8080", username = "u1", password = "p1")
            )
            assertTrue(blockedRes is com.example.data.repository.LoginResult.Success)
            val blockedSKey = NetworkModule.buildServerKey("http://host403.example.com:8080", "u1")
            assertEquals(1, db.iptvDao().getChannelCount(blockedSKey, com.example.domain.model.MediaContentType.LIVE.name))

            val repoTrial = com.example.data.repository.IptvRepository(apiTrialStatus, db.iptvDao(), prefs)
            val trialRes = repoTrial.loginAndSync(
                com.example.domain.model.ServerCredentials(hostUrl = "http://trial.example.com:8080", username = "u2", password = "p2")
            )
            assertTrue(trialRes is com.example.data.repository.LoginResult.Success)
            val trialSKey = NetworkModule.buildServerKey("http://trial.example.com:8080", "u2")
            assertEquals(1, db.iptvDao().getChannelCount(trialSKey, com.example.domain.model.MediaContentType.LIVE.name))
        } finally {
            db.close()
        }
    }

    @Test
    fun parseVodAndSeries_preservesCoverOverBlankStreamIcon_andResolvesPosterUrls() {
        val vodJson = """
            [
              {
                "stream_id": 1001,
                "name": "Desert Film",
                "cover": "/images/posters/desert.jpg",
                "stream_icon": "",
                "category_id": "10"
              },
              {
                "stream_id": 1002,
                "name": "TMDB Film",
                "stream_icon": "null",
                "poster_path": "/k9xyz123.jpg",
                "category_id": "10"
              },
              {
                "stream_id": 1003,
                "name": "Backdrop Film",
                "stream_icon": "N/A",
                "backdrop_path": ["http://line.r221126.biz/images/backdrop.jpg"],
                "category_id": "10"
              }
            ]
        """.trimIndent()
        val movies = XtreamParser.parseVodStreams(vodJson)
        assertEquals(3, movies.size)
        assertEquals("/images/posters/desert.jpg", movies[0].icon)
        assertEquals("https://image.tmdb.org/t/p/w500/k9xyz123.jpg", movies[1].icon)
        assertEquals("http://line.r221126.biz/images/backdrop.jpg", movies[2].icon)

        val host = "http://line.r221126.biz:8080"
        assertEquals(
            "http://line.r221126.biz:8080/images/posters/desert.jpg",
            NetworkModule.resolvePosterUrl(movies[0].icon, host)
        )
        assertEquals(
            "https://image.tmdb.org/t/p/w500/k9xyz123.jpg",
            NetworkModule.resolvePosterUrl(movies[1].icon, host)
        )
        assertEquals(
            "http://line.r221126.biz:8080/images/backdrop.jpg",
            NetworkModule.resolvePosterUrl(movies[2].icon, host)
        )

        val seriesJson = """
            [
              {
                "series_id": 2001,
                "name": "Ramadan Series",
                "cover_big": "https:\/\/cdn.example.com\/series poster.jpg",
                "cover": "",
                "category_id": "20"
              }
            ]
        """.trimIndent()
        val series = XtreamParser.parseSeriesList(seriesJson)
        assertEquals(1, series.size)
        assertEquals("https://cdn.example.com/series%20poster.jpg", series[0].icon)
    }

    @Test
    fun parseVodAndSeries_handlesBareTmdbHash_nestedInfo_andEnrichesMissingPosterInDao() =
        kotlinx.coroutines.runBlocking {
            val complexVodJson = """
                [
                  {
                    "stream_id": 3001,
                    "name": "Hash Poster Movie",
                    "stream_icon": "9bO2pQ7rS8tU9vW0xY1zA2bC3dE.jpg",
                    "category_id": "10"
                  },
                  {
                    "stream_id": 3002,
                    "name": "Nested Info Movie",
                    "stream_icon": "[\"http://image.tmdb.org/t/p/w342/abc987.jpg\"]",
                    "category_id": "10"
                  },
                  {
                    "stream_id": 3003,
                    "name": "Deep Info Movie",
                    "info": { "poster": "t/p/w500/deep123.jpg" },
                    "category_id": "10"
                  }
                ]
            """.trimIndent()
            val parsed = XtreamParser.parseVodStreams(complexVodJson)
            assertEquals(3, parsed.size)
            assertEquals("https://image.tmdb.org/t/p/w500/9bO2pQ7rS8tU9vW0xY1zA2bC3dE.jpg", parsed[0].icon)
            assertEquals("https://image.tmdb.org/t/p/w342/abc987.jpg", parsed[1].icon)
            assertEquals("https://image.tmdb.org/t/p/w500/deep123.jpg", parsed[2].icon)

            val ctx = androidx.test.core.app.ApplicationProvider.getApplicationContext<android.content.Context>()
            val db = androidx.room.Room.inMemoryDatabaseBuilder(
                ctx,
                com.example.data.local.AppDatabase::class.java
            ).allowMainThreadQueries().build()
            val prefs = com.example.data.local.UserPreferencesRepository(ctx)

            val enrichApi = object : com.example.data.remote.XtreamApiService {
                override suspend fun callApi(
                    url: String,
                    params: Map<String, String>,
                    userAgent: String
                ): retrofit2.Response<okhttp3.ResponseBody> {
                    val action = params["action"].orEmpty()
                    val json = when {
                        action == "get_vod_info" && params["vod_id"] == "4001" ->
                            """{"info":{"movie_image":"/realPoster999.jpg"},"movie_data":{"stream_id":4001,"name":"Enriched Film"}}"""
                        action == "get_vod_info" && params["vod_id"] == "4002" ->
                            """{"info":{"poster_path":"/tmdbFallback88.jpg"},"movie_data":{"stream_id":4002,"name":"TMDB Enriched Film"}}"""
                        else -> """{}"""
                    }
                    return retrofit2.Response.success(okhttp3.ResponseBody.create(null, json))
                }
            }

            try {
                prefs.saveSession(
                    com.example.domain.model.ServerCredentials(
                        profileName = "ONE 24 TV",
                        hostUrl = "http://line.r221126.biz:8080",
                        username = "u1",
                        password = "p1"
                    ),
                    com.example.domain.model.AccountDetails(username = "u1", status = "Active", auth = 1)
                )
                val sKey = NetworkModule.buildServerKey("http://line.r221126.biz:8080", "u1")
                val compKey1 = "${sKey}_VOD_4001"
                val compKey2 = "${sKey}_VOD_4002"
                db.iptvDao().replaceContent(
                    serverKey = sKey,
                    type = com.example.domain.model.MediaContentType.VOD.name,
                    categories = emptyList(),
                    channels = listOf(
                        com.example.data.local.CachedChannelEntity(
                            compositeKey = compKey1,
                            serverKey = sKey,
                            contentType = com.example.domain.model.MediaContentType.VOD.name,
                            itemId = "4001",
                            name = "Enriched Film",
                            icon = "",
                            categoryId = "10",
                            streamNumber = 1,
                            directSource = "",
                            containerExtension = "mp4",
                            rating = "",
                            epgChannelId = "",
                            hasArchive = false,
                            addedTimestamp = 0L
                        ),
                        com.example.data.local.CachedChannelEntity(
                            compositeKey = compKey2,
                            serverKey = sKey,
                            contentType = com.example.domain.model.MediaContentType.VOD.name,
                            itemId = "4002",
                            name = "TMDB Enriched Film",
                            icon = "",
                            categoryId = "10",
                            streamNumber = 2,
                            directSource = "",
                            containerExtension = "mp4",
                            rating = "",
                            epgChannelId = "",
                            hasArchive = false,
                            addedTimestamp = 0L
                        )
                    )
                )

                val repo = com.example.data.repository.IptvRepository(enrichApi, db.iptvDao(), prefs)
                repo.enrichMissingPoster(
                    com.example.domain.model.ChannelItem(
                        id = "4001",
                        name = "Enriched Film",
                        icon = "",
                        type = com.example.domain.model.MediaContentType.VOD,
                        categoryId = "10"
                    )
                )
                repo.enrichMissingPoster(
                    com.example.domain.model.ChannelItem(
                        id = "4002",
                        name = "TMDB Enriched Film",
                        icon = "",
                        type = com.example.domain.model.MediaContentType.VOD,
                        categoryId = "10"
                    )
                )
                val vodRows = db.iptvDao()
                    .observeChannels(sKey, com.example.domain.model.MediaContentType.VOD.name)
                    .first()
                assertEquals(
                    "http://line.r221126.biz:8080/realPoster999.jpg",
                    vodRows.firstOrNull { it.compositeKey == compKey1 }?.icon
                )
                assertEquals(
                    "https://image.tmdb.org/t/p/w500/tmdbFallback88.jpg",
                    vodRows.firstOrNull { it.compositeKey == compKey2 }?.icon
                )
            } finally {
                db.close()
            }
        }

    @Test
    fun resolvePosterUrl_fixesSameHostHttpsOnHttpPort_brackets_andThemoviedbHost() {
        val host = "http://line.r221126.biz:8080"
        assertEquals(
            "http://line.r221126.biz:8080/images/movie.jpg",
            NetworkModule.resolvePosterUrl("https://line.r221126.biz:8080/images/movie.jpg", host)
        )
        assertEquals(
            "https://image.tmdb.org/t/p/w500/abc123.jpg",
            NetworkModule.resolvePosterUrl("http://https://www.themoviedb.org/t/p/w500/abc123.jpg", host)
        )
        assertEquals(
            "http://line.r221126.biz:8080/images/Action%20%5B2024%5D.jpg",
            NetworkModule.resolvePosterUrl("/images/Action [2024].jpg", host)
        )
        assertEquals(
            "",
            NetworkModule.resolvePosterUrl("https://image.tmdb.org/t/p/w600_and_h900_bestv2/null", host)
        )
        assertEquals(
            "",
            NetworkModule.resolvePosterUrl("https://image.tmdb.org/t/p/w500/", host)
        )

        val emptyPrefixVod = """
            [
              {
                "stream_id": 3010,
                "name": "Covenant",
                "stream_icon": "https://image.tmdb.org/t/p/w600_and_h900_bestv2",
                "poster_path": "/covenantReal123.jpg",
                "category_id": "10"
              }
            ]
        """.trimIndent()
        val parsed = XtreamParser.parseVodStreams(emptyPrefixVod)
        assertEquals("https://image.tmdb.org/t/p/w500/covenantReal123.jpg", parsed.first().icon)
    }

    @Test
    fun enrichMissingPoster_skipsBrokenInitialUrl_andAdvancesThroughCandidates() =
        kotlinx.coroutines.runBlocking {
            val ctx = androidx.test.core.app.ApplicationProvider.getApplicationContext<android.content.Context>()
            val db = androidx.room.Room.inMemoryDatabaseBuilder(
                ctx,
                com.example.data.local.AppDatabase::class.java
            ).allowMainThreadQueries().build()
            val prefs = com.example.data.local.UserPreferencesRepository(ctx)

            val brokenUrl = "http://dead.cdn.example/broken_poster.jpg"
            val tmdbPoster = "https://image.tmdb.org/t/p/w500/workingPoster99.jpg"
            val backdropPoster = "https://image.tmdb.org/t/p/w500/workingBackdrop77.jpg"
            var shouldFailFirstRequest = true

            val api = object : com.example.data.remote.XtreamApiService {
                override suspend fun callApi(
                    url: String,
                    params: Map<String, String>,
                    userAgent: String
                ): retrofit2.Response<okhttp3.ResponseBody> {
                    if (shouldFailFirstRequest) {
                        return retrofit2.Response.error(503, okhttp3.ResponseBody.create(null, "Busy"))
                    }
                    val json = """
                        {
                          "info": {
                            "movie_image": "$brokenUrl",
                            "poster_path": "/workingPoster99.jpg",
                            "backdrop_path": ["/workingBackdrop77.jpg"]
                          },
                          "movie_data": {
                            "stream_id": 5001,
                            "name": "Fallback Progression Film"
                          }
                        }
                    """.trimIndent()
                    return retrofit2.Response.success(okhttp3.ResponseBody.create(null, json))
                }
            }

            try {
                prefs.saveSession(
                    com.example.domain.model.ServerCredentials(
                        profileName = "ONE 24 TV",
                        hostUrl = "http://line.r221126.biz:8080",
                        username = "u1",
                        password = "p1"
                    ),
                    com.example.domain.model.AccountDetails(username = "u1", status = "Active", auth = 1)
                )
                val sKey = NetworkModule.buildServerKey("http://line.r221126.biz:8080", "u1")
                val compKey = "${sKey}_VOD_5001"
                db.iptvDao().replaceContent(
                    serverKey = sKey,
                    type = com.example.domain.model.MediaContentType.VOD.name,
                    categories = emptyList(),
                    channels = listOf(
                        com.example.data.local.CachedChannelEntity(
                            compositeKey = compKey,
                            serverKey = sKey,
                            contentType = com.example.domain.model.MediaContentType.VOD.name,
                            itemId = "5001",
                            name = "Fallback Progression Film",
                            icon = brokenUrl,
                            categoryId = "10",
                            streamNumber = 1,
                            directSource = "",
                            containerExtension = "mp4",
                            rating = "",
                            epgChannelId = "",
                            hasArchive = false,
                            addedTimestamp = 0L
                        )
                    )
                )

                val repo = com.example.data.repository.IptvRepository(api, db.iptvDao(), prefs)
                // Simulate transient 503 failure first; retry afterward must still succeed
                repo.enrichMissingPoster(
                    item = com.example.domain.model.ChannelItem(
                        id = "5001",
                        name = "Fallback Progression Film",
                        icon = brokenUrl,
                        type = com.example.domain.model.MediaContentType.VOD,
                        categoryId = "10"
                    ),
                    failedUrl = brokenUrl
                )
                shouldFailFirstRequest = false
                repo.enrichMissingPoster(
                    item = com.example.domain.model.ChannelItem(
                        id = "5001",
                        name = "Fallback Progression Film",
                        icon = brokenUrl,
                        type = com.example.domain.model.MediaContentType.VOD,
                        categoryId = "10"
                    ),
                    failedUrl = brokenUrl
                )
                val afterFirstFallback = db.iptvDao()
                    .observeChannels(sKey, com.example.domain.model.MediaContentType.VOD.name)
                    .first()
                assertEquals(tmdbPoster, afterFirstFallback.first { it.compositeKey == compKey }.icon)

                repo.enrichMissingPoster(
                    item = com.example.domain.model.ChannelItem(
                        id = "5001",
                        name = "Fallback Progression Film",
                        icon = tmdbPoster,
                        type = com.example.domain.model.MediaContentType.VOD,
                        categoryId = "10"
                    ),
                    failedUrl = tmdbPoster
                )
                val afterSecondFallback = db.iptvDao()
                    .observeChannels(sKey, com.example.domain.model.MediaContentType.VOD.name)
                    .first()
                assertEquals(backdropPoster, afterSecondFallback.first { it.compositeKey == compKey }.icon)
            } finally {
                db.close()
            }
        }

    @Test
    fun titlePosterResolver_parseCleanTitle_stripsIptvTagsAndExtractsYearAndAlternate() {
        val covenant = com.example.data.remote.TitlePosterResolver.parseCleanTitle(
            "|FR| Guy Ritchie's The Covenant (2023) [1080p] MULTI"
        )
        assertEquals("Guy Ritchie's The Covenant", covenant.cleanTitle)
        assertEquals("The Covenant", covenant.alternateTitle)
        assertEquals(2023, covenant.year)

        val interdit = com.example.data.remote.TitlePosterResolver.parseCleanTitle(
            "Interdit aux chiens et aux italiens (2023)"
        )
        assertEquals("Interdit aux chiens et aux italiens", interdit.cleanTitle)
        assertEquals(2023, interdit.year)

        val arabicMovie = com.example.data.remote.TitlePosterResolver.parseCleanTitle(
            "AR | فيلم الفيل الازرق 2 (2019) HD"
        )
        assertEquals("فيلم الفيل الازرق 2", arabicMovie.cleanTitle)
        assertEquals("الفيل الازرق 2", arabicMovie.alternateTitle)
        assertEquals(2019, arabicMovie.year)

        val numericTitle = com.example.data.remote.TitlePosterResolver.parseCleanTitle("1917 (2019)")
        assertEquals("1917", numericTitle.cleanTitle)
        assertEquals(2019, numericTitle.year)
    }

    @Test
    fun titlePosterResolver_resolvesAndScoresImdbItunesTvMaze_andExtractsTitleHints() =
        kotlinx.coroutines.runBlocking {
            val resolver = com.example.data.remote.TitlePosterResolver

            // 1. IMDb suggestion: picks exact year & feature film over older/series entries, resizes image
            val imdbJson = """
                {
                  "d": [
                    {
                      "l": "The Covenant",
                      "q": "feature",
                      "y": 2006,
                      "i": {"imageUrl": "https://m.media-amazon.com/images/M/old2006._V1_.jpg"}
                    },
                    {
                      "l": "Guy Ritchie's The Covenant",
                      "q": "feature",
                      "y": 2023,
                      "i": {"imageUrl": "https://m.media-amazon.com/images/M/covenant2023._V1_.jpg"}
                    }
                  ]
                }
            """.trimIndent()
            val imdbUrls = mutableListOf<String>()
            val imdbPosters = resolver.resolvePosterCandidates(
                rawName = "|FR| Guy Ritchie's The Covenant (2023) [MULTI]",
                type = com.example.domain.model.MediaContentType.VOD
            ) { url ->
                imdbUrls.add(url)
                if (url.contains("v3.sg.media-imdb.com")) imdbJson else null
            }
            assertTrue(imdbUrls.first().contains("v3.sg.media-imdb.com/suggestion/x/"))
            assertEquals(
                "https://m.media-amazon.com/images/M/covenant2023._V1_QL80_UX450_.jpg",
                imdbPosters.firstOrNull()
            )

            // 2. French title falls back to Apple iTunes FR store and upgrades artwork to 600x600bb
            val itunesUrls = mutableListOf<String>()
            val itunesFrJson = """
                {
                  "results": [
                    {
                      "trackName": "Interdit aux chiens et aux italiens",
                      "releaseDate": "2023-01-25T08:00:00Z",
                      "artworkUrl100": "https://is1-ssl.mzstatic.com/image/thumb/Video/poster/100x100bb.jpg"
                    }
                  ]
                }
            """.trimIndent()
            val itunesPosters = resolver.resolvePosterCandidates(
                rawName = "Interdit aux chiens et aux italiens (2023)",
                type = com.example.domain.model.MediaContentType.VOD
            ) { url ->
                itunesUrls.add(url)
                if (url.contains("itunes.apple.com/search") && url.contains("country=FR")) itunesFrJson else null
            }
            assertTrue(itunesUrls.any { it.contains("itunes.apple.com/search") && it.contains("country=FR") })
            assertEquals(
                listOf("https://is1-ssl.mzstatic.com/image/thumb/Video/poster/600x600bb.jpg"),
                itunesPosters
            )

            // 3. Series falls back to TVMaze and uses HTTPS image
            val tvMazeJson = """
                [
                  {
                    "show": {
                      "name": "La Traque",
                      "premiered": "2021-03-15",
                      "image": {
                        "medium": "http://static.tvmaze.com/uploads/images/medium_portrait/123/la_traque.jpg"
                      }
                    }
                  }
                ]
            """.trimIndent()
            val tvMazePosters = resolver.resolvePosterCandidates(
                rawName = "FR | La Traque (2021)",
                type = com.example.domain.model.MediaContentType.SERIES
            ) { url ->
                if (url.contains("api.tvmaze.com/search/shows")) tvMazeJson else null
            }
            assertEquals(
                listOf("https://static.tvmaze.com/uploads/images/medium_portrait/123/la_traque.jpg"),
                tvMazePosters
            )

            // 4. Cross-language alternate name hint matches IMDb English result
            val hintJson = """
                {
                  "info": {"o_name": "The Blue Elephant 2", "name": "فيلم الفيل الازرق 2"},
                  "movie_data": {"name": "فيلم الفيل الازرق 2"}
                }
            """.trimIndent()
            val hints = XtreamParser.extractTitleHints(hintJson)
            assertEquals(listOf("The Blue Elephant 2", "فيلم الفيل الازرق 2"), hints)

            val blueElephantImdb = """
                {
                  "d": [
                    {
                      "l": "The Blue Elephant 2",
                      "q": "feature",
                      "y": 2019,
                      "i": {"imageUrl": "https://m.media-amazon.com/images/M/blue2._V1_.jpg"}
                    }
                  ]
                }
            """.trimIndent()
            val crossLangPosters = resolver.resolvePosterCandidates(
                rawName = "فيلم الفيل الازرق 2 (2019)",
                type = com.example.domain.model.MediaContentType.VOD,
                alternateNames = hints
            ) { url ->
                if (url.contains("blue%20elephant%202")) blueElephantImdb else null
            }
            assertEquals(
                listOf("https://m.media-amazon.com/images/M/blue2._V1_QL80_UX450_.jpg"),
                crossLangPosters
            )
        }

    @Test
    fun refreshSessionAndContent_preservesResolvedPostersWhenServerIconBlank_andDnsCachesLookup() =
        kotlinx.coroutines.runBlocking {
            val resolvedFirst = NetworkModule.ipv4FirstDns.lookup("localhost")
            val resolvedSecond = NetworkModule.ipv4FirstDns.lookup("localhost")
            assertTrue(resolvedFirst.isNotEmpty())
            assertEquals(resolvedFirst, resolvedSecond)

            val ctx = androidx.test.core.app.ApplicationProvider.getApplicationContext<android.content.Context>()
            val db = androidx.room.Room.inMemoryDatabaseBuilder(
                ctx,
                com.example.data.local.AppDatabase::class.java
            ).allowMainThreadQueries().build()
            val prefs = com.example.data.local.UserPreferencesRepository(ctx)

            val preservedImdbPoster = "https://m.media-amazon.com/images/M/covenant2023._V1_QL80_UX450_.jpg"

            val refreshApi = object : com.example.data.remote.XtreamApiService {
                override suspend fun callApi(
                    url: String,
                    params: Map<String, String>,
                    userAgent: String
                ): retrofit2.Response<okhttp3.ResponseBody> {
                    val action = params["action"].orEmpty()
                    val json = when (action) {
                        "" -> """{"user_info":{"username":"u1","auth":1,"status":"Active"},"server_info":{"url":"line.r221126.biz","port":"8080","server_protocol":"http"}}"""
                        "get_live_categories" -> """[{"category_id":"1","category_name":"Live"}]"""
                        "get_live_streams" -> """[{"stream_id":10,"name":"Ch 1","category_id":"1","num":1}]"""
                        "get_vod_categories" -> """[{"category_id":"20","category_name":"Movies"}]"""
                        "get_vod_streams" -> """[{"stream_id":9001,"name":"Guy Ritchie's The Covenant (2023)","stream_icon":"","category_id":"20","num":1}]"""
                        "get_series_categories" -> """[]"""
                        "get_series" -> """[]"""
                        else -> """[]"""
                    }
                    return retrofit2.Response.success(okhttp3.ResponseBody.create(null, json))
                }
            }

            try {
                val creds = com.example.domain.model.ServerCredentials(
                    profileName = "ONE 24 TV",
                    hostUrl = "http://line.r221126.biz:8080",
                    username = "u1",
                    password = "p1"
                )
                prefs.saveSession(
                    creds,
                    com.example.domain.model.AccountDetails(username = "u1", status = "Active", auth = 1)
                )
                val sKey = NetworkModule.buildServerKey(creds.hostUrl, creds.username)
                val compKey = "${sKey}_VOD_9001"
                db.iptvDao().replaceContent(
                    serverKey = sKey,
                    type = com.example.domain.model.MediaContentType.VOD.name,
                    categories = listOf(
                        com.example.data.local.CachedCategoryEntity(
                            compositeKey = "${sKey}_VOD_20",
                            serverKey = sKey,
                            contentType = com.example.domain.model.MediaContentType.VOD.name,
                            categoryId = "20",
                            categoryName = "Movies",
                            sortOrder = 0
                        )
                    ),
                    channels = listOf(
                        com.example.data.local.CachedChannelEntity(
                            compositeKey = compKey,
                            serverKey = sKey,
                            contentType = com.example.domain.model.MediaContentType.VOD.name,
                            itemId = "9001",
                            name = "Guy Ritchie's The Covenant (2023)",
                            icon = preservedImdbPoster,
                            categoryId = "20",
                            streamNumber = 1,
                            directSource = "",
                            containerExtension = "mp4",
                            rating = "",
                            epgChannelId = "",
                            hasArchive = false,
                            addedTimestamp = 0L
                        )
                    )
                )

                val repo = com.example.data.repository.IptvRepository(refreshApi, db.iptvDao(), prefs)
                val refreshRes = repo.refreshSessionAndContent()
                assertTrue(refreshRes.isSuccess)

                val vodAfterRefresh = db.iptvDao()
                    .observeChannels(sKey, com.example.domain.model.MediaContentType.VOD.name)
                    .first()
                assertEquals(
                    preservedImdbPoster,
                    vodAfterRefresh.firstOrNull { it.compositeKey == compKey }?.icon
                )
            } finally {
                db.close()
            }
        }

    @Test
    fun resolvePosterUrl_fixesLocalhostLegacyHostHashFilenamesDataUriAndTmdbPresets() {
        val host = "http://line.r221126.biz:8080"
        assertEquals(
            "http://line.r221126.biz:8080/images/posters/film.jpg",
            NetworkModule.resolvePosterUrl("http://127.0.0.1:8080/images/posters/film.jpg", host)
        )
        assertEquals(
            "http://line.r221126.biz:8080/posters/series.png",
            NetworkModule.resolvePosterUrl("http://localhost/posters/series.png", host)
        )
        assertEquals(
            "http://line.r221126.biz:8080/images/legacy.jpg",
            NetworkModule.resolvePosterUrl("http://20272028.com:2095/images/legacy.jpg", host)
        )
        assertEquals(
            "http://line.r221126.biz:8080/posters/Movie%20%231.jpg",
            NetworkModule.resolvePosterUrl("/posters/Movie #1.jpg", host)
        )
        assertEquals(
            "https://image.tmdb.org/t/p/w600_and_h900_bestv2/abc123.jpg",
            NetworkModule.resolvePosterUrl("/w600_and_h900_bestv2/abc123.jpg", host)
        )
        val dataUri = "data:image/jpeg;base64,/9j/4AAQSkZJRgABAQAAAQABAAD/"
        assertEquals(
            dataUri,
            NetworkModule.resolvePosterUrl(dataUri, host)
        )
    }

    @Test
    fun parseVodStreams_handlesCaseInsensitiveKeysAndDataUri() {
        val vodJson = """
            [
              {
                "stream_id": 7001,
                "name": "Case Key Film",
                "StreamIcon": "",
                "Poster_Big": "/posters/case_film.jpg",
                "category_id": "10"
              },
              {
                "stream_id": 7002,
                "name": "TMDB Cover Film",
                "cover_tmdb": "/w500/tmdbCover42.jpg",
                "category_id": "10"
              },
              {
                "stream_id": 7003,
                "name": "Embedded Data Film",
                "movie_cover": "data:image/png;base64,iVBORw0KGgo=",
                "category_id": "10"
              }
            ]
        """.trimIndent()
        val parsed = XtreamParser.parseVodStreams(vodJson)
        assertEquals(3, parsed.size)
        assertEquals("/posters/case_film.jpg", parsed[0].icon)
        assertEquals("https://image.tmdb.org/t/p/w500/tmdbCover42.jpg", parsed[1].icon)
        assertEquals("data:image/png;base64,iVBORw0KGgo=", parsed[2].icon)
    }

    @Test
    fun refreshSessionAndContent_prefersValidServerIconOverOldLookup_andDropsAvifAccept() =
        kotlinx.coroutines.runBlocking {
            val ctx = androidx.test.core.app.ApplicationProvider.getApplicationContext<android.content.Context>()
            val db = androidx.room.Room.inMemoryDatabaseBuilder(
                ctx,
                com.example.data.local.AppDatabase::class.java
            ).allowMainThreadQueries().build()
            val prefs = com.example.data.local.UserPreferencesRepository(ctx)

            val oldLookupPoster = "https://m.media-amazon.com/images/M/oldLookup._V1_.jpg"
            val serverPoster = "http://line.r221126.biz:8080/posters/server_poster.jpg"

            val refreshApi = object : com.example.data.remote.XtreamApiService {
                override suspend fun callApi(
                    url: String,
                    params: Map<String, String>,
                    userAgent: String
                ): retrofit2.Response<okhttp3.ResponseBody> {
                    val action = params["action"].orEmpty()
                    val json = when (action) {
                        "" -> """{"user_info":{"username":"u1","auth":1,"status":"Active"},"server_info":{"url":"line.r221126.biz","port":"8080","server_protocol":"http"}}"""
                        "get_live_categories" -> """[{"category_id":"1","category_name":"Live"}]"""
                        "get_live_streams" -> """[{"stream_id":10,"name":"Ch 1","category_id":"1","num":1}]"""
                        "get_vod_categories" -> """[{"category_id":"20","category_name":"Movies"}]"""
                        "get_vod_streams" -> """[{"stream_id":9101,"name":"Server Embedded Movie","stream_icon":"/posters/server_poster.jpg","category_id":"20","num":1}]"""
                        "get_series_categories" -> """[]"""
                        "get_series" -> """[]"""
                        else -> """[]"""
                    }
                    return retrofit2.Response.success(okhttp3.ResponseBody.create(null, json))
                }
            }

            try {
                val creds = com.example.domain.model.ServerCredentials(
                    profileName = "ONE 24 TV",
                    hostUrl = "http://line.r221126.biz:8080",
                    username = "u1",
                    password = "p1"
                )
                prefs.saveSession(
                    creds,
                    com.example.domain.model.AccountDetails(username = "u1", status = "Active", auth = 1)
                )
                val sKey = NetworkModule.buildServerKey(creds.hostUrl, creds.username)
                val compKey = "${sKey}_VOD_9101"
                db.iptvDao().replaceContent(
                    serverKey = sKey,
                    type = com.example.domain.model.MediaContentType.VOD.name,
                    categories = listOf(
                        com.example.data.local.CachedCategoryEntity(
                            compositeKey = "${sKey}_VOD_20",
                            serverKey = sKey,
                            contentType = com.example.domain.model.MediaContentType.VOD.name,
                            categoryId = "20",
                            categoryName = "Movies",
                            sortOrder = 0
                        )
                    ),
                    channels = listOf(
                        com.example.data.local.CachedChannelEntity(
                            compositeKey = compKey,
                            serverKey = sKey,
                            contentType = com.example.domain.model.MediaContentType.VOD.name,
                            itemId = "9101",
                            name = "Server Embedded Movie",
                            icon = oldLookupPoster,
                            categoryId = "20",
                            streamNumber = 1,
                            directSource = "",
                            containerExtension = "mp4",
                            rating = "",
                            epgChannelId = "",
                            hasArchive = false,
                            addedTimestamp = 0L
                        )
                    )
                )

                val repo = com.example.data.repository.IptvRepository(refreshApi, db.iptvDao(), prefs)
                val refreshRes = repo.refreshSessionAndContent()
                assertTrue(refreshRes.isSuccess)

                val vodAfterRefresh = db.iptvDao()
                    .observeChannels(sKey, com.example.domain.model.MediaContentType.VOD.name)
                    .first()
                assertEquals(
                    serverPoster,
                    vodAfterRefresh.firstOrNull { it.compositeKey == compKey }?.icon
                )

                val capturedAccept = mutableListOf<String>()
                val inspectingClient = NetworkModule.imageOkHttpClient.newBuilder()
                    .addInterceptor { chain ->
                        capturedAccept += chain.request().header("Accept").orEmpty()
                        okhttp3.Response.Builder()
                            .request(chain.request())
                            .protocol(okhttp3.Protocol.HTTP_1_1)
                            .code(200)
                            .message("OK")
                            .header("Content-Type", "image/jpeg")
                            .body(okhttp3.ResponseBody.create(null, byteArrayOf(0xFF.toByte(), 0xD8.toByte())))
                            .build()
                    }
                    .build()
                kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                    inspectingClient.newCall(
                        okhttp3.Request.Builder().url("http://line.r221126.biz:8080/posters/test.jpg").build()
                    ).execute().close()
                }
                assertTrue(capturedAccept.isNotEmpty())
                assertTrue(capturedAccept.all { it.isNotBlank() && !it.contains("avif", ignoreCase = true) })
            } finally {
                db.close()
            }
        }

    @Test
    fun imageOkHttpClient_doesNotRetrySameHost404() = kotlinx.coroutines.runBlocking {
        val previousHost = NetworkModule.activeHostUrl
        NetworkModule.activeHostUrl = "http://line.r221126.biz:8080"
        var callCount = 0
        try {
            val client = NetworkModule.imageOkHttpClient.newBuilder()
                .addInterceptor { chain ->
                    callCount++
                    okhttp3.Response.Builder()
                        .request(chain.request())
                        .protocol(okhttp3.Protocol.HTTP_1_1)
                        .code(404)
                        .message("Not Found")
                        .body(okhttp3.ResponseBody.create(null, "Not Found"))
                        .build()
                }
                .build()
            val code = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                client.newCall(
                    okhttp3.Request.Builder().url("http://line.r221126.biz:8080/logos/missing.png").build()
                ).execute().use { it.code }
            }
            assertEquals(404, code)
            assertEquals(1, callCount)
        } finally {
            NetworkModule.activeHostUrl = previousHost
        }
    }
}
