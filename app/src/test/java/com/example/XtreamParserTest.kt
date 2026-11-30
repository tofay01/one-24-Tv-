package com.example

import com.example.data.remote.NetworkModule
import com.example.data.remote.XtreamParser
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
}

