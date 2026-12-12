package com.example

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.test.pressKey
import kotlinx.coroutines.flow.first
import com.example.data.local.UserSettings
import com.example.domain.model.AccountDetails
import com.example.domain.model.CategoryItem
import com.example.domain.model.ChannelItem
import com.example.domain.model.MediaContentType
import com.example.domain.model.ServerCredentials
import com.example.ui.screens.BouquetsScreen
import com.example.ui.screens.CatalogScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.PlayerScreen
import com.example.ui.theme.One24TvTheme
import com.example.ui.viewmodel.ActiveMediaItem
import com.example.ui.viewmodel.CatalogUiState
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class UiScreensRobolectricTest {

    @get:Rule
    val composeRule = createComposeRule()

    @org.junit.After
    fun tearDown() {
        val ctx = androidx.test.core.app.ApplicationProvider.getApplicationContext<android.content.Context>()
        com.example.di.AppContainer.get(ctx).releaseLivePlayer()
    }

    @Test
    fun dashboardScreen_displaysAllThreeCompactTilesAndBars() {
        val settings = UserSettings(
            credentials = ServerCredentials(username = "demoUser", password = "secret"),
            accountDetails = AccountDetails(expDateEpoch = 1767225600L)
        )

        composeRule.setContent {
            One24TvTheme {
                com.example.ui.components.ProvideAppLocale(languageCode = "ar") {
                    DashboardScreen(
                        settings = settings,
                        liveCount = 120,
                        vodCount = 80,
                        seriesCount = 40,
                        favoritesCount = 5,
                        historyCount = 2,
                        isRefreshing = false,
                        refreshMessage = null,
                        onConsumeRefreshMessage = {},
                        onOpenCatalog = {},
                        onOpenFavorites = {},
                        onOpenAccount = {},
                        onOpenSettings = {},
                        onRefreshClick = {},
                        onResumeLastChannel = {},
                        onLogoutConfirm = {}
                    )
                }
            }
        }

        composeRule.onNodeWithTag("dashboard_brand_banner").assertIsDisplayed()
        composeRule.onNodeWithTag("dashboard_brand_title").assertIsDisplayed()
        composeRule.onNodeWithText("ONE 24 TV ROYAL").assertIsDisplayed()
        val bannerBounds = composeRule.onNodeWithTag("dashboard_brand_banner").fetchSemanticsNode().boundsInRoot
        val historyBtnBounds = composeRule.onNodeWithTag("dashboard_history_button").fetchSemanticsNode().boundsInRoot
        org.junit.Assert.assertTrue(
            "Expected top royal banner ($bannerBounds) not to overlap right action buttons ($historyBtnBounds)",
            bannerBounds.right <= historyBtnBounds.left
        )
        composeRule.onNodeWithText("demoUser").assertDoesNotExist()
        composeRule.onNodeWithTag("card_favorites").assertDoesNotExist()
        composeRule.onNodeWithTag("dashboard_logout_button").assertDoesNotExist()
        composeRule.onNodeWithTag("dashboard_prev_tile_button").assertIsDisplayed()
        composeRule.onNodeWithTag("dashboard_next_tile_button").assertIsDisplayed()
        composeRule.onNodeWithTag("card_live_tv").assertIsDisplayed()
        composeRule.onNodeWithTag("card_movies").assertIsDisplayed()
        composeRule.onNodeWithTag("card_series").assertIsDisplayed()
        val liveBounds = composeRule.onNodeWithTag("card_live_tv").fetchSemanticsNode().boundsInRoot
        val moviesBounds = composeRule.onNodeWithTag("card_movies").fetchSemanticsNode().boundsInRoot
        val seriesBounds = composeRule.onNodeWithTag("card_series").fetchSemanticsNode().boundsInRoot
        org.junit.Assert.assertEquals(moviesBounds.width, seriesBounds.width, 1.5f)
        org.junit.Assert.assertEquals(moviesBounds.height, seriesBounds.height, 1.5f)
        org.junit.Assert.assertTrue(
            "Expected focused Live card width (${liveBounds.width}) to match or zoom over unfocused (${moviesBounds.width})",
            liveBounds.width >= moviesBounds.width - 1.5f && liveBounds.width <= moviesBounds.width * 1.12f
        )
        org.junit.Assert.assertTrue(
            "Expected portrait card height > width for mandala frame, got $moviesBounds",
            moviesBounds.height > moviesBounds.width
        )
        val liveArtBounds = composeRule.onNodeWithTag("card_live_tv_artwork", useUnmergedTree = true)
            .fetchSemanticsNode().boundsInRoot
        val liveLabelBounds = composeRule.onNodeWithTag("card_live_tv_label", useUnmergedTree = true)
            .fetchSemanticsNode().boundsInRoot
        org.junit.Assert.assertTrue(
            "Expected artwork ($liveArtBounds) to sit inside inner frame of Live card ($liveBounds)",
            liveArtBounds.width > liveBounds.width * 0.65f && liveArtBounds.height > liveBounds.height * 0.65f
        )
        org.junit.Assert.assertTrue(
            "Expected label ($liveLabelBounds) below artwork ($liveArtBounds) on bottom-right slot",
            liveLabelBounds.top >= liveArtBounds.bottom - 2f &&
                liveLabelBounds.left >= liveBounds.left + liveBounds.width * 0.30f
        )
        composeRule.onNodeWithText("التلفزيون").assertIsDisplayed()
        composeRule.onNodeWithText("مكتبة الأفلام").assertIsDisplayed()
        composeRule.onNodeWithText("مكتبة المسلسلات").assertIsDisplayed()
        composeRule.onNodeWithTag("dashboard_refresh_button").assertIsDisplayed()
        composeRule.onNodeWithTag("dashboard_settings_button").assertIsDisplayed()
        composeRule.onNodeWithTag("card_account").assertIsDisplayed()
        composeRule.onNodeWithTag("dashboard_copyright_banner").assertIsDisplayed()
    }

    @Test
    fun catalogScreen_displaysDualPackagesAndChannelsLists_andSearchToggle() {
        val state = CatalogUiState(
            categories = listOf(
                CategoryItem(
                    categoryId = "cat_sports",
                    categoryName = "Sports HD",
                    type = MediaContentType.LIVE
                )
            ),
            items = listOf(
                ChannelItem(
                    id = "101",
                    name = "beIN Sports 1",
                    icon = "",
                    type = MediaContentType.LIVE,
                    categoryId = "cat_sports",
                    streamNumber = 1
                )
            )
        )

        composeRule.setContent {
            One24TvTheme {
                CatalogScreen(
                    contentType = MediaContentType.LIVE,
                    uiState = state,
                    onBack = {},
                    onSelectCategory = { _, _ -> },
                    onVerifyPin = { true },
                    onDismissPinDialog = {},
                    onSearchChange = {},
                    onSortChange = {},
                    onToggleFavorite = {},
                    onItemClick = {}
                )
            }
        }

        composeRule.onNodeWithTag("category_chip_Sports HD").assertIsDisplayed()
        composeRule.onNodeWithTag("live_channel_card_101").assertIsDisplayed()
        composeRule.onNodeWithTag("catalog_search_toggle").assertIsDisplayed().performClick()
        composeRule.onNodeWithTag("catalog_search_input").assertIsDisplayed()
    }

    @Test
    fun catalogScreen_vod_displaysPackagesAndPosterGrid() {
        val state = CatalogUiState(
            categories = listOf(
                CategoryItem(
                    categoryId = "vod_action",
                    categoryName = "Action Movies",
                    type = MediaContentType.VOD
                )
            ),
            items = listOf(
                ChannelItem(
                    id = "202",
                    name = "Desert Horizon",
                    icon = "",
                    type = MediaContentType.VOD,
                    categoryId = "vod_action",
                    rating = "8.5"
                )
            )
        )

        composeRule.setContent {
            One24TvTheme {
                CatalogScreen(
                    contentType = MediaContentType.VOD,
                    uiState = state,
                    onBack = {},
                    onSelectCategory = { _, _ -> },
                    onVerifyPin = { true },
                    onDismissPinDialog = {},
                    onSearchChange = {},
                    onSortChange = {},
                    onToggleFavorite = {},
                    onItemClick = {}
                )
            }
        }

        composeRule.onNodeWithTag("catalog_brand_badge").assertIsDisplayed()
        composeRule.onNodeWithTag("category_chip_Action Movies").assertIsDisplayed()
        composeRule.onNodeWithTag("poster_card_202").assertIsDisplayed()
    }

    @OptIn(ExperimentalTestApi::class)
    @Test
    fun livePlayerScreen_tapShowsChannels_andLeftKeyShowsPackages() {
        val activeMedia = ActiveMediaItem(
            contentType = MediaContentType.LIVE,
            streamId = "101",
            title = "beIN:Sport1.4K",
            icon = "",
            categoryId = "cat_bein",
            containerExtension = "",
            directSource = ""
        )
        val categories = listOf(
            CategoryItem(categoryId = "cat_bein", categoryName = "BEIN SPORT", type = MediaContentType.LIVE)
        )
        val channels = listOf(
            ChannelItem(
                id = "101",
                name = "beIN:Sport1.4K",
                icon = "",
                type = MediaContentType.LIVE,
                categoryId = "cat_bein",
                streamNumber = 1
            )
        )

        var switchedChannelId: String? = null
        composeRule.setContent {
            One24TvTheme {
                PlayerScreen(
                    activeMedia = activeMedia,
                    epgPrograms = emptyList(),
                    liveChannels = channels,
                    liveCategories = categories,
                    initialShowChannels = false,
                    resumePromptPositionMs = null,
                    nextEpisode = null,
                    onBack = {},
                    onSwitchChannel = { switchedChannelId = it.id },
                    onPlayNextEpisode = {},
                    onDismissResumePrompt = {},
                    onSaveProgress = { _, _ -> }
                )
            }
        }

        // 1. Tap fullscreen -> shows channels only
        composeRule.onNodeWithTag("player_channels_overlay").assertDoesNotExist()
        composeRule.onNodeWithTag("player_root").performClick()
        composeRule.onNodeWithTag("player_channels_overlay").assertIsDisplayed()
        composeRule.onNodeWithTag("player_channel_row_101").assertIsDisplayed()

        // 2. Press Left on remote -> expands packages alongside channels
        composeRule.onNodeWithTag("player_root").performKeyInput {
            pressKey(Key.DirectionLeft)
        }
        composeRule.onNodeWithTag("player_packages_overlay").assertIsDisplayed()
        composeRule.onNodeWithTag("player_package_row_cat_bein").assertIsDisplayed()

        // 3. Selecting a channel switches stream AND hides BOTH channels & packages overlays
        composeRule.onNodeWithTag("player_channel_row_101").performClick()
        org.junit.Assert.assertEquals("101", switchedChannelId)
        composeRule.onNodeWithTag("player_channels_overlay").assertDoesNotExist()
        composeRule.onNodeWithTag("player_packages_overlay").assertDoesNotExist()

        // 4. Tapping fullscreen while playing re-opens channels; Left re-opens packages
        composeRule.onNodeWithTag("player_root").performClick()
        composeRule.onNodeWithTag("player_channels_overlay").assertIsDisplayed()
        composeRule.onNodeWithTag("player_packages_overlay").assertDoesNotExist()

        composeRule.onNodeWithTag("player_root").performKeyInput {
            pressKey(Key.DirectionLeft)
        }
        composeRule.onNodeWithTag("player_packages_overlay").assertIsDisplayed()
    }

    @OptIn(ExperimentalTestApi::class)
    @Test
    fun livePlayerScreen_okKeyOpensChannelsWithoutImmediateDismiss() {
        val activeMedia = ActiveMediaItem(
            contentType = MediaContentType.LIVE,
            streamId = "101",
            title = "beIN:Sport1.4K",
            icon = "",
            categoryId = "cat_bein",
            containerExtension = "",
            directSource = ""
        )
        val categories = listOf(
            CategoryItem(categoryId = "cat_bein", categoryName = "BEIN SPORT", type = MediaContentType.LIVE)
        )
        val channels = listOf(
            ChannelItem(
                id = "101",
                name = "beIN:Sport1.4K",
                icon = "",
                type = MediaContentType.LIVE,
                categoryId = "cat_bein",
                streamNumber = 1
            )
        )

        var switchedCount = 0
        composeRule.setContent {
            One24TvTheme {
                PlayerScreen(
                    activeMedia = activeMedia,
                    epgPrograms = emptyList(),
                    liveChannels = channels,
                    liveCategories = categories,
                    initialShowChannels = false,
                    resumePromptPositionMs = null,
                    nextEpisode = null,
                    onBack = {},
                    onSwitchChannel = { switchedCount++ },
                    onPlayNextEpisode = {},
                    onDismissResumePrompt = {},
                    onSaveProgress = { _, _ -> }
                )
            }
        }

        // Simulate realistic remote OK press (KeyDown -> frame settles & focuses row -> KeyUp)
        composeRule.onNodeWithTag("player_root").performKeyInput {
            keyDown(Key.DirectionCenter)
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("player_channels_overlay").assertIsDisplayed()
        composeRule.onNodeWithTag("player_root").performKeyInput {
            keyUp(Key.DirectionCenter)
        }
        composeRule.waitForIdle()

        // Must stay open and NOT immediately select channel on KeyUp
        composeRule.onNodeWithTag("player_channels_overlay").assertIsDisplayed()
        org.junit.Assert.assertEquals(0, switchedCount)

        // Pressing OK a second time on the focused channel selects it and hides overlay
        composeRule.onNodeWithTag("player_channel_row_101").performClick()
        org.junit.Assert.assertEquals(1, switchedCount)
        composeRule.onNodeWithTag("player_channels_overlay").assertDoesNotExist()
    }

    @OptIn(ExperimentalTestApi::class)
    @Test
    fun livePlayerScreen_singleOkPress_switchesPackageAndChannelImmediately() {
        val categories = listOf(
            CategoryItem("cat_bein", "BEIN SPORT", MediaContentType.LIVE),
            CategoryItem("cat_4k", "BEINSPORT 4k", MediaContentType.LIVE)
        )
        val allChannels = listOf(
            ChannelItem(id = "101", name = "beIN 1", icon = "", type = MediaContentType.LIVE, categoryId = "cat_bein", streamNumber = 1),
            ChannelItem(id = "201", name = "beIN 4K", icon = "", type = MediaContentType.LIVE, categoryId = "cat_4k", streamNumber = 2)
        )
        var selectedPkg by mutableStateOf("cat_bein")
        var switchedChannelId: String? = null
        var switchCount = 0

        composeRule.setContent {
            One24TvTheme {
                PlayerScreen(
                    activeMedia = ActiveMediaItem(
                        contentType = MediaContentType.LIVE,
                        streamId = "101",
                        title = "beIN 1",
                        icon = "",
                        categoryId = "cat_bein",
                        containerExtension = "",
                        directSource = ""
                    ),
                    epgPrograms = emptyList(),
                    liveChannels = allChannels.filter { it.categoryId == selectedPkg },
                    liveCategories = categories,
                    selectedPackageId = selectedPkg,
                    initialShowChannels = false,
                    resumePromptPositionMs = null,
                    nextEpisode = null,
                    onBack = {},
                    onSwitchChannel = {
                        switchedChannelId = it.id
                        switchCount++
                    },
                    onSelectPackage = { selectedPkg = it },
                    onPlayNextEpisode = {},
                    onDismissResumePrompt = {},
                    onSaveProgress = { _, _ -> }
                )
            }
        }

        // Open overlay via realistic remote OK press (KeyDown -> frame settles & focuses row -> KeyUp)
        composeRule.onNodeWithTag("player_root").performKeyInput {
            keyDown(Key.DirectionCenter)
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("player_channels_overlay").assertIsDisplayed()
        composeRule.onNodeWithTag("player_root").performKeyInput {
            keyUp(Key.DirectionCenter)
        }
        composeRule.waitForIdle()

        // Expand packages with DirectionLeft, move Down to cat_4k, and press OK once (KeyDown -> immediate switch)
        composeRule.onNodeWithTag("player_root").performKeyInput {
            pressKey(Key.DirectionLeft)
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("player_packages_overlay").assertIsDisplayed()

        composeRule.onNodeWithTag("player_root").performKeyInput {
            pressKey(Key.DirectionDown)
        }
        composeRule.waitForIdle()

        // Single OK keyDown must switch package immediately without requiring a second press or KeyUp
        composeRule.onNodeWithTag("player_package_row_cat_4k").performKeyInput {
            keyDown(Key.DirectionCenter)
        }
        composeRule.waitForIdle()
        org.junit.Assert.assertEquals("cat_4k", selectedPkg)
        composeRule.onNodeWithTag("player_package_row_cat_4k").performKeyInput {
            keyUp(Key.DirectionCenter)
        }
        composeRule.waitForIdle()
        org.junit.Assert.assertEquals("cat_4k", selectedPkg)

        // Move Right into the new package's channels list and press OK once -> switches channel immediately
        composeRule.onNodeWithTag("player_root").performKeyInput {
            pressKey(Key.DirectionRight)
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("player_channel_row_201").performKeyInput {
            pressKey(Key.DirectionCenter)
        }
        composeRule.waitForIdle()
        org.junit.Assert.assertEquals("201", switchedChannelId)
        org.junit.Assert.assertEquals(1, switchCount)
        composeRule.onNodeWithTag("player_channels_overlay").assertDoesNotExist()
    }

    @OptIn(ExperimentalTestApi::class)
    @Test
    fun livePlayerScreen_downAndUpZapsNextAndPreviousChannelSmoothly() {
        val channels = listOf(
            ChannelItem(id = "101", name = "Channel One", icon = "", type = MediaContentType.LIVE, categoryId = "cat_1", streamNumber = 1),
            ChannelItem(id = "102", name = "Channel Two", icon = "", type = MediaContentType.LIVE, categoryId = "cat_1", streamNumber = 2),
            ChannelItem(id = "103", name = "Channel Three", icon = "", type = MediaContentType.LIVE, categoryId = "cat_1", streamNumber = 3)
        )
        var currentMedia by mutableStateOf(
            ActiveMediaItem(
                contentType = MediaContentType.LIVE,
                streamId = "101",
                title = "Channel One",
                icon = "",
                categoryId = "cat_1",
                containerExtension = "",
                directSource = ""
            )
        )
        val switchedIds = mutableListOf<String>()

        composeRule.setContent {
            One24TvTheme {
                PlayerScreen(
                    activeMedia = currentMedia,
                    epgPrograms = emptyList(),
                    liveChannels = channels,
                    liveCategories = listOf(CategoryItem("cat_1", "News", MediaContentType.LIVE)),
                    initialShowChannels = false,
                    resumePromptPositionMs = null,
                    nextEpisode = null,
                    onBack = {},
                    onSwitchChannel = { ch ->
                        switchedIds += ch.id
                        currentMedia = ActiveMediaItem(
                            contentType = MediaContentType.LIVE,
                            streamId = ch.id,
                            title = ch.name,
                            icon = ch.icon,
                            categoryId = ch.categoryId,
                            containerExtension = "",
                            directSource = ""
                        )
                    },
                    onPlayNextEpisode = {},
                    onDismissResumePrompt = {},
                    onSaveProgress = { _, _ -> }
                )
            }
        }

        composeRule.waitForIdle()
        // Down -> switches from 101 to 102 and shows new lower-third zap banner (without DIRECT badge)
        composeRule.onNodeWithTag("player_root").performKeyInput {
            pressKey(Key.DirectionDown)
        }
        composeRule.waitForIdle()
        org.junit.Assert.assertEquals(listOf("102"), switchedIds)
        composeRule.onNodeWithTag("player_zap_banner").assertIsDisplayed()
        composeRule.onNodeWithTag("player_zap_banner_number", useUnmergedTree = true).assertIsDisplayed()
        composeRule.onNodeWithTag("player_zap_banner_title", useUnmergedTree = true).assertIsDisplayed()
        composeRule.onNodeWithText("002").assertIsDisplayed()
        composeRule.onNodeWithText("Channel Two").assertIsDisplayed()
        composeRule.onNodeWithText("DIRECT").assertDoesNotExist()
        composeRule.onNodeWithTag("player_channels_overlay").assertDoesNotExist()

        // Up twice -> 102 -> 101 -> wraps to 103
        composeRule.onNodeWithTag("player_root").performKeyInput {
            pressKey(Key.DirectionUp)
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("player_root").performKeyInput {
            pressKey(Key.DirectionUp)
        }
        composeRule.waitForIdle()
        org.junit.Assert.assertEquals(listOf("102", "101", "103"), switchedIds)
        composeRule.onNodeWithTag("player_zap_banner").assertIsDisplayed()
        composeRule.onNodeWithText("003").assertIsDisplayed()
        composeRule.onNodeWithText("Channel Three").assertIsDisplayed()

        // Center/OK still opens the channel list overlay; picking a channel shows fullscreen + banner
        composeRule.onNodeWithTag("player_root").performKeyInput {
            pressKey(Key.DirectionCenter)
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("player_channels_overlay").assertIsDisplayed()
        composeRule.onNodeWithTag("player_channel_row_101").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("player_channels_overlay").assertDoesNotExist()
        composeRule.onNodeWithTag("player_zap_banner").assertIsDisplayed()
        composeRule.onNodeWithText("001").assertIsDisplayed()
        composeRule.onNodeWithText("Channel One").assertIsDisplayed()
    }

    @Test
    fun livePlayerScreen_luxuryDock_togglesSearchAndQuickMenuPackages() {
        val activeMedia = ActiveMediaItem(
            contentType = MediaContentType.LIVE,
            streamId = "102",
            title = "beIN:Sport2.4K",
            icon = "",
            categoryId = "cat_bein_4k",
            containerExtension = "",
            directSource = ""
        )
        val categories = listOf(
            CategoryItem("cat_bein", "BEIN SPORT", MediaContentType.LIVE),
            CategoryItem("cat_bein_4k", "BEINSPORT 4k", MediaContentType.LIVE)
        )
        val channels = listOf(
            ChannelItem(id = "101", name = "beIN:Sport1.4K", icon = "", type = MediaContentType.LIVE, categoryId = "cat_bein_4k", streamNumber = 1),
            ChannelItem(id = "102", name = "beIN:Sport2.4K", icon = "", type = MediaContentType.LIVE, categoryId = "cat_bein_4k", streamNumber = 2)
        )

        composeRule.setContent {
            One24TvTheme {
                PlayerScreen(
                    activeMedia = activeMedia,
                    epgPrograms = emptyList(),
                    liveChannels = channels,
                    liveCategories = categories,
                    initialShowChannels = true,
                    resumePromptPositionMs = null,
                    nextEpisode = null,
                    onBack = {},
                    onSwitchChannel = {},
                    onPlayNextEpisode = {},
                    onDismissResumePrompt = {},
                    onSaveProgress = { _, _ -> }
                )
            }
        }

        composeRule.waitForIdle()
        composeRule.onNodeWithTag("player_channels_overlay").assertIsDisplayed()
        composeRule.onNodeWithTag("player_right_dock").assertIsDisplayed()
        composeRule.onNodeWithTag("player_dock_search").assertIsDisplayed()
        composeRule.onNodeWithTag("player_dock_menu").assertIsDisplayed()
        composeRule.onNodeWithTag("player_aspect_button").assertIsDisplayed()

        // Search icon reveals clean search pill inside channels card
        composeRule.onNodeWithTag("player_dock_search").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("player_live_search_input").assertIsDisplayed()

        // Menu (3 lines) icon opens quick menu with Packages toggle
        composeRule.onNodeWithTag("player_dock_menu").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("player_dock_quick_menu").assertIsDisplayed()
        composeRule.onNodeWithTag("player_packages_toggle_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("player_packages_overlay").assertIsDisplayed()
        composeRule.onNodeWithTag("player_package_row_cat_bein_4k").assertIsDisplayed()
    }

    @Test
    fun vodPlayerScreen_startsWithoutRedCenterOverlay_untilTapped() {
        val activeMedia = ActiveMediaItem(
            contentType = MediaContentType.VOD,
            streamId = "505",
            title = "Desert Horizon",
            icon = "",
            categoryId = "vod_action",
            containerExtension = "mp4",
            directSource = ""
        )

        composeRule.setContent {
            One24TvTheme {
                PlayerScreen(
                    activeMedia = activeMedia,
                    epgPrograms = emptyList(),
                    liveChannels = emptyList(),
                    resumePromptPositionMs = null,
                    nextEpisode = null,
                    onBack = {},
                    onSwitchChannel = {},
                    onPlayNextEpisode = {},
                    onDismissResumePrompt = {},
                    onSaveProgress = { _, _ -> }
                )
            }
        }

        composeRule.onNodeWithTag("player_play_pause_button").assertDoesNotExist()
        composeRule.onNodeWithTag("player_root").performClick()
        composeRule.onNodeWithTag("player_play_pause_button").assertIsDisplayed()
    }

    @Test
    fun settingsScreen_displaysLanguageChips_andSwitchingUpdatesLocale() {
        var lang by mutableStateOf("ar")

        composeRule.setContent {
            One24TvTheme {
                com.example.ui.components.ProvideAppLocale(languageCode = lang) {
                    com.example.ui.screens.SettingsScreen(
                        settings = UserSettings(appLanguage = lang),
                        liveCategories = emptyList(),
                        isRefreshing = false,
                        onBack = {},
                        onLanguageChange = { lang = it },
                        onStreamFormatChange = {},
                        onTimeFormat24hChange = {},
                        onAutoPlayLastChange = {},
                        onParentalEnabledChange = {},
                        onParentalPinChange = {},
                        onToggleCategoryLock = {},
                        onClearCacheRefresh = {},
                        onLogoutConfirm = {}
                    )
                }
            }
        }

        composeRule.onNodeWithTag("lang_chip_system").assertIsDisplayed()
        composeRule.onNodeWithTag("lang_chip_ar").assertIsDisplayed()
        composeRule.onNodeWithTag("lang_chip_fr").assertIsDisplayed()
        composeRule.onNodeWithTag("lang_chip_en").assertIsDisplayed()
        composeRule.onNodeWithText("الإعدادات").assertIsDisplayed()

        composeRule.onNodeWithTag("lang_chip_fr").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Paramètres").assertIsDisplayed()

        composeRule.onNodeWithTag("lang_chip_en").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Settings").assertIsDisplayed()
    }

    @Test
    fun systemLocaleResolution_followsDeviceSystemConfiguration() {
        val frConfig = android.content.res.Configuration().apply {
            setLocale(java.util.Locale.FRENCH)
        }
        val arConfig = android.content.res.Configuration().apply {
            setLocale(java.util.Locale("ar"))
        }
        val enConfig = android.content.res.Configuration().apply {
            setLocale(java.util.Locale.ENGLISH)
        }
        org.junit.Assert.assertEquals("fr", com.example.ui.components.resolveAppLanguageCode("system", frConfig))
        org.junit.Assert.assertEquals("ar", com.example.ui.components.resolveAppLanguageCode("system", arConfig))
        org.junit.Assert.assertEquals("en", com.example.ui.components.resolveAppLanguageCode("system", enConfig))
    }

    @Test
    fun loginScreen_goldenCard_displaysFieldsAndLanguageSwitcher() {
        var lang by mutableStateOf("ar")
        var submittedUser = ""
        var submittedPass = ""

        composeRule.setContent {
            One24TvTheme {
                com.example.ui.components.ProvideAppLocale(languageCode = lang) {
                    com.example.ui.screens.LoginScreen(
                        savedCredentials = ServerCredentials(),
                        authState = com.example.ui.viewmodel.AuthUiState.Idle,
                        selectedLanguage = lang,
                        onLanguageChange = { lang = it },
                        onLoginClick = { _, _, u, p ->
                            submittedUser = u
                            submittedPass = p
                        },
                        onLoginSuccess = {},
                        onClearError = {}
                    )
                }
            }
        }

        composeRule.onNodeWithTag("login_username_input").assertIsDisplayed().performClick()
        composeRule.onNodeWithTag("login_username_input").performTextInput("demoUser")
        composeRule.onNodeWithTag("login_password_input").assertIsDisplayed().performClick()
        composeRule.onNodeWithTag("login_password_input").performTextInput("secret123")
        composeRule.onNodeWithTag("login_submit_button").assertIsDisplayed().performClick()
        org.junit.Assert.assertEquals("demoUser", submittedUser)
        org.junit.Assert.assertEquals("secret123", submittedPass)

        composeRule.onNodeWithTag("login_brand_title").assertIsDisplayed()
        composeRule.onNodeWithText("ONE 24 TV ROYAL").assertIsDisplayed()
        composeRule.onNodeWithTag("login_lang_fr").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Connexion").assertIsDisplayed()
        composeRule.onNodeWithTag("login_lang_en").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Enter your username and password to access ONE 24 TV ROYAL").assertIsDisplayed()
    }

    @Test
    fun loginScreen_hidesServerUi_andSubmitsHiddenHostUrl() {
        var submittedHost = ""

        composeRule.setContent {
            One24TvTheme {
                com.example.ui.components.ProvideAppLocale(languageCode = "en") {
                    com.example.ui.screens.LoginScreen(
                        savedCredentials = ServerCredentials(),
                        authState = com.example.ui.viewmodel.AuthUiState.Error(
                            com.example.data.repository.LoginErrorReason.NETWORK_ERROR,
                            "HTTP 403"
                        ),
                        selectedLanguage = "en",
                        onLoginClick = { _, host, _, _ -> submittedHost = host },
                        onLoginSuccess = {},
                        onClearError = {}
                    )
                }
            }
        }

        composeRule.onNodeWithTag("login_server_dialog_button").assertDoesNotExist()
        composeRule.onNodeWithTag("login_error_change_server_button").assertDoesNotExist()
        composeRule.onNodeWithTag("server_host_dialog_input").assertDoesNotExist()

        composeRule.onNodeWithTag("login_username_input").performTextInput("userA")
        composeRule.onNodeWithTag("login_password_input").performTextInput("passA")
        composeRule.onNodeWithTag("login_submit_button").performClick()
        org.junit.Assert.assertEquals(
            com.example.data.remote.NetworkModule.DEFAULT_HOST_URL,
            submittedHost
        )
    }

    @Test
    fun settingsScreen_bouquetsRequires445566Passcode() {
        var openedBouquets = false

        composeRule.setContent {
            One24TvTheme {
                com.example.ui.components.ProvideAppLocale(languageCode = "en") {
                    com.example.ui.screens.SettingsScreen(
                        settings = UserSettings(appLanguage = "en"),
                        liveCategories = emptyList(),
                        isRefreshing = false,
                        onBack = {},
                        onLanguageChange = {},
                        onStreamFormatChange = {},
                        onTimeFormat24hChange = {},
                        onAutoPlayLastChange = {},
                        onParentalEnabledChange = {},
                        onParentalPinChange = {},
                        onToggleCategoryLock = {},
                        onOpenBouquets = { openedBouquets = true },
                        onClearCacheRefresh = {},
                        onLogoutConfirm = {}
                    )
                }
            }
        }

        composeRule.onNodeWithTag("settings_bouquets_button").assertIsDisplayed().performClick()
        composeRule.onNodeWithTag("bouquets_pin_input").assertIsDisplayed()

        composeRule.onNodeWithTag("bouquets_pin_input").performTextInput("123456")
        composeRule.onNodeWithTag("bouquets_pin_confirm_button").performClick()
        org.junit.Assert.assertFalse(openedBouquets)
        composeRule.onNodeWithText("Incorrect passcode").assertIsDisplayed()

        composeRule.onNodeWithTag("bouquets_pin_input").performClick()
        composeRule.onNodeWithTag("bouquets_pin_input").performTextReplacement("445566")
        composeRule.onNodeWithTag("bouquets_pin_confirm_button").performClick()
        org.junit.Assert.assertTrue(openedBouquets)
    }

    @Test
    fun bouquetsScreen_displaysHeaderAndTogglesBouquetVisibility() {
        val cats = listOf(
            CategoryItem(categoryId = "cat_fr", categoryName = "France HD", type = MediaContentType.LIVE),
            CategoryItem(categoryId = "cat_sp", categoryName = "France Sports", type = MediaContentType.LIVE)
        )
        var toggled: Pair<String, Boolean>? = null

        composeRule.setContent {
            One24TvTheme {
                com.example.ui.components.ProvideAppLocale(languageCode = "fr") {
                    BouquetsScreen(
                        categories = cats,
                        hiddenCategoryIds = setOf("cat_sp"),
                        onBack = {},
                        onToggleBouquet = { id, enabled -> toggled = id to enabled }
                    )
                }
            }
        }

        composeRule.onNodeWithTag("bouquets_header_title").assertIsDisplayed()
        composeRule.onNodeWithText("BOUQUETS").assertIsDisplayed()
        composeRule.onNodeWithText("FRANCE HD").assertIsDisplayed()
        composeRule.onNodeWithText("FRANCE SPORTS").assertIsDisplayed()

        composeRule.onNodeWithTag("bouquet_row_cat_fr").performClick()
        org.junit.Assert.assertEquals("cat_fr" to false, toggled)

        composeRule.onNodeWithTag("bouquet_row_cat_sp").performClick()
        org.junit.Assert.assertEquals("cat_sp" to true, toggled)
    }

    @OptIn(ExperimentalTestApi::class)
    @Test
    fun bouquetsScreen_okKeyTogglesImmediatelyOnSinglePress() {
        val cats = listOf(
            CategoryItem(categoryId = "cat_fr", categoryName = "France HD", type = MediaContentType.LIVE)
        )
        var toggleCount = 0
        var lastToggled: Pair<String, Boolean>? = null

        composeRule.setContent {
            One24TvTheme {
                com.example.ui.components.ProvideAppLocale(languageCode = "fr") {
                    BouquetsScreen(
                        categories = cats,
                        hiddenCategoryIds = emptySet(),
                        onBack = {},
                        onToggleBouquet = { id, enabled ->
                            toggleCount++
                            lastToggled = id to enabled
                        }
                    )
                }
            }
        }

        composeRule.waitForIdle()
        // Row 0 is Favorites; move Down twice to reach cat_fr and press OK once
        composeRule.onNodeWithTag("bouquet_row___pkg_fav__").performKeyInput {
            pressKey(Key.DirectionDown)
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("bouquet_row___pkg_all__").performKeyInput {
            pressKey(Key.DirectionDown)
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("bouquet_row_cat_fr").performKeyInput {
            pressKey(Key.DirectionCenter)
        }
        composeRule.waitForIdle()
        org.junit.Assert.assertEquals(1, toggleCount)
        org.junit.Assert.assertEquals("cat_fr" to false, lastToggled)
    }

    @Test
    fun iptvDao_preferredChannel_picksFirstChannelOfFirstBouquet_andSkipsHidden() =
        kotlinx.coroutines.runBlocking {
            val ctx = androidx.test.core.app.ApplicationProvider.getApplicationContext<android.content.Context>()
            val db = androidx.room.Room.inMemoryDatabaseBuilder(
                ctx,
                com.example.data.local.AppDatabase::class.java
            ).allowMainThreadQueries().build()
            try {
                val dao = db.iptvDao()
                val sKey = "srv_demo"
                val type = MediaContentType.LIVE.name
                dao.replaceContent(
                    serverKey = sKey,
                    type = type,
                    categories = listOf(
                        com.example.data.local.CachedCategoryEntity("${sKey}_${type}_b1", sKey, type, "b1", "First Bouquet", 0),
                        com.example.data.local.CachedCategoryEntity("${sKey}_${type}_b2", sKey, type, "b2", "Second Bouquet", 1)
                    ),
                    channels = listOf(
                        com.example.data.local.CachedChannelEntity("${sKey}_${type}_c20", sKey, type, "c20", "Second Bq Ch", "", "b2", 1, "", "", "", "", false, 0L),
                        com.example.data.local.CachedChannelEntity("${sKey}_${type}_c10", sKey, type, "c10", "First Bq Ch 1", "", "b1", 10, "", "", "", "", false, 0L),
                        com.example.data.local.CachedChannelEntity("${sKey}_${type}_c11", sKey, type, "c11", "First Bq Ch 2", "", "b1", 11, "", "", "", "", false, 0L)
                    )
                )

                val firstLaunch = dao.observePreferredChannel(sKey, type, "").first()
                org.junit.Assert.assertEquals("c10", firstLaunch?.itemId)

                val resumeLast = dao.observePreferredChannel(sKey, type, "c11").first()
                org.junit.Assert.assertEquals("c11", resumeLast?.itemId)

                dao.hideCategory(
                    com.example.data.local.HiddenCategoryEntity("${sKey}_${type}_b1", sKey, type, "b1")
                )
                val afterHidingFirst = dao.observePreferredChannel(sKey, type, "c11").first()
                org.junit.Assert.assertEquals("c20", afterHidingFirst?.itemId)
            } finally {
                db.close()
            }
        }

    @Test
    fun livePlayerPool_reusesWarmExoPlayerAndUsesDedicatedStreamingHttpClient() {
        val ctx = androidx.test.core.app.ApplicationProvider.getApplicationContext<android.content.Context>()
        val container = com.example.di.AppContainer.get(ctx)
        val first = container.acquireLivePlayer(ctx)
        val second = container.acquireLivePlayer(ctx)
        org.junit.Assert.assertSame(first, second)

        first.setMediaItem(androidx.media3.common.MediaItem.fromUri("http://line.r221126.biz:8080/live/u/p/101.m3u8"))
        org.junit.Assert.assertEquals(1, first.mediaItemCount)

        container.parkLivePlayer(first)
        org.junit.Assert.assertFalse(first.playWhenReady)
        org.junit.Assert.assertEquals(0, first.mediaItemCount)

        val streamHttp = com.example.data.remote.NetworkModule.streamingOkHttpClient
        val apiHttp = com.example.data.remote.NetworkModule.okHttpClient
        org.junit.Assert.assertNotSame(apiHttp, streamHttp)
        org.junit.Assert.assertEquals(5_000, streamHttp.connectTimeoutMillis)
        org.junit.Assert.assertEquals(10_000, streamHttp.readTimeoutMillis)

        container.releaseLivePlayer()
    }

    @Test
    fun accountAndSettings_keepServerHostSecret() {
        val secretHost = "http://line.r221126.biz:8080"
        val userSettings = UserSettings(
            isLoggedIn = true,
            credentials = ServerCredentials(
                profileName = "ONE 24 TV",
                hostUrl = secretHost,
                username = "vipUser",
                password = "secret"
            ),
            accountDetails = com.example.domain.model.AccountDetails(
                username = "vipUser",
                status = "Active",
                auth = 1
            ),
            appLanguage = "fr"
        )

        composeRule.setContent {
            One24TvTheme {
                com.example.ui.components.ProvideAppLocale(languageCode = "fr") {
                    androidx.compose.foundation.layout.Column {
                        com.example.ui.screens.AccountScreen(
                            settings = userSettings,
                            onBack = {}
                        )
                    }
                }
            }
        }

        composeRule.onNodeWithText("vipUser").assertIsDisplayed()
        composeRule.onNodeWithText(secretHost, substring = true).assertDoesNotExist()
        composeRule.onNodeWithText("Hôte du serveur").assertDoesNotExist()
    }

    @Test
    fun networkModule_resetConnectionsAndCookies_clearsCookiesAndTracksActiveUa() {
        val url = okhttp3.HttpUrl.Builder()
            .scheme("http")
            .host("line.r221126.biz")
            .port(8080)
            .addPathSegment("live")
            .build()
        val cookie = okhttp3.Cookie.Builder()
            .domain("line.r221126.biz")
            .path("/")
            .name("session_id")
            .value("stale_token")
            .build()

        val jar = com.example.data.remote.NetworkModule.streamingOkHttpClient.cookieJar
        jar.saveFromResponse(url, listOf(cookie))
        org.junit.Assert.assertEquals(1, jar.loadForRequest(url).size)

        com.example.data.remote.NetworkModule.activeUserAgent = "TiviMate/4.7.0"
        com.example.data.remote.NetworkModule.resetConnectionsAndCookies()
        org.junit.Assert.assertTrue(jar.loadForRequest(url).isEmpty())
        org.junit.Assert.assertEquals("TiviMate/4.7.0", com.example.data.remote.NetworkModule.activeUserAgent)

        com.example.data.remote.NetworkModule.activeUserAgent = com.example.data.remote.NetworkModule.IPTV_USER_AGENT
    }

    @Test
    fun livePlayerPool_recreatesPlayerAfterIdleTimeout() {
        val ctx = androidx.test.core.app.ApplicationProvider.getApplicationContext<android.content.Context>()
        val container = com.example.di.AppContainer.get(ctx)
        val first = container.acquireLivePlayer(ctx)
        container.parkLivePlayer(first)

        // Immediate acquire reuses warm player
        val second = container.acquireLivePlayer(ctx)
        org.junit.Assert.assertSame(first, second)

        container.parkLivePlayer(second)
        // Advance Robolectric SystemClock beyond 120_000 ms idle threshold
        org.robolectric.shadows.ShadowSystemClock.advanceBy(java.time.Duration.ofMillis(180_000L))

        val third = container.acquireLivePlayer(ctx)
        org.junit.Assert.assertNotSame(second, third)

        container.releaseLivePlayer()
    }

    @Test
    fun playerViewModel_recoverSessionAndReload_incrementsNonceAndUpdatesUrls() {
        val ctx = androidx.test.core.app.ApplicationProvider.getApplicationContext<android.content.Context>()
        val db = androidx.room.Room.inMemoryDatabaseBuilder(
            ctx,
            com.example.data.local.AppDatabase::class.java
        ).allowMainThreadQueries().build()
        val prefs = com.example.data.local.UserPreferencesRepository(ctx)
        var apiCalls = 0
        val fakeApi = object : com.example.data.remote.XtreamApiService {
            override suspend fun callApi(
                url: String,
                params: Map<String, String>,
                userAgent: String
            ): retrofit2.Response<okhttp3.ResponseBody> {
                apiCalls++
                val json = """
                    {
                      "user_info": {"username": "vipUser", "status": "Active", "auth": 1, "exp_date": "1893456000"},
                      "server_info": {"url": "line.r221126.biz", "port": "8080", "server_protocol": "http"}
                    }
                """.trimIndent()
                return retrofit2.Response.success(
                    okhttp3.ResponseBody.create(null, json)
                )
            }
        }
        try {
            kotlinx.coroutines.runBlocking(kotlinx.coroutines.Dispatchers.IO) {
                prefs.saveSession(
                    ServerCredentials(
                        profileName = "ONE 24 TV",
                        hostUrl = "http://line.r221126.biz:8080",
                        username = "vipUser",
                        password = "secret"
                    ),
                    AccountDetails(username = "vipUser", status = "Active", auth = 1)
                )
            }
            val repo = com.example.data.repository.IptvRepository(fakeApi, db.iptvDao(), prefs)
            val vm = com.example.ui.viewmodel.PlayerViewModel(
                repository = repo,
                initialContentType = MediaContentType.VOD,
                initialStreamId = "555",
                initialTitle = "Action Movie",
                initialIcon = "",
                initialCategoryId = "10",
                initialExtension = "mp4",
                initialDirectSource = "",
                initialSeriesId = "",
                initialSeasonNum = 0,
                initialEpisodeNum = 0
            )

            val initialNonce = vm.playbackReloadNonce.value
            var done = false
            vm.recoverSessionAndReload { done = true }
            val deadline = System.currentTimeMillis() + 5_000L
            while (!done && System.currentTimeMillis() < deadline) {
                org.robolectric.shadows.ShadowLooper.idleMainLooper()
                Thread.sleep(25L)
            }
            org.junit.Assert.assertTrue("recoverSessionAndReload did not complete in time", done)

            org.junit.Assert.assertTrue(apiCalls >= 1)
            org.junit.Assert.assertEquals(initialNonce + 1, vm.playbackReloadNonce.value)
            org.junit.Assert.assertTrue(vm.activeMedia.value.primaryUrl.contains("/movie/vipUser/secret/555.mp4"))
        } finally {
            db.close()
        }
    }

    @OptIn(ExperimentalTestApi::class)
    @Test
    fun dashboardScreen_carouselAndDpadFocus_movesAcrossCardsWithoutCrash() {
        val settings = UserSettings(
            credentials = ServerCredentials(username = "demoUser", password = "secret"),
            accountDetails = AccountDetails(expDateEpoch = 1767225600L)
        )

        composeRule.setContent {
            One24TvTheme {
                com.example.ui.components.ProvideAppLocale(languageCode = "ar") {
                    DashboardScreen(
                        settings = settings,
                        liveCount = 10,
                        vodCount = 20,
                        seriesCount = 30,
                        favoritesCount = 1,
                        historyCount = 1,
                        isRefreshing = false,
                        refreshMessage = null,
                        onConsumeRefreshMessage = {},
                        onOpenCatalog = {},
                        onOpenFavorites = {},
                        onOpenAccount = {},
                        onOpenSettings = {},
                        onRefreshClick = {},
                        onResumeLastChannel = {},
                        onLogoutConfirm = {}
                    )
                }
            }
        }

        composeRule.waitForIdle()
        composeRule.onNodeWithTag("dashboard_next_tile_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("dashboard_next_tile_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("dashboard_prev_tile_button").performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("card_live_tv").performKeyInput {
            pressKey(Key.DirectionRight)
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("dashboard_copyright_banner").assertIsDisplayed()
    }

    @OptIn(ExperimentalTestApi::class)
    @Test
    fun livePlayerScreen_tapAndDown_movesFocusDirectlyToNextChannel() {
        val channels = (1..12).map { num ->
            ChannelItem(
                id = (100 + num).toString(),
                name = "Channel $num",
                icon = "",
                type = MediaContentType.LIVE,
                categoryId = "cat_1",
                streamNumber = num
            )
        }
        val activeMedia = ActiveMediaItem(
            contentType = MediaContentType.LIVE,
            streamId = "102",
            title = "Channel 2",
            icon = "",
            categoryId = "cat_1",
            containerExtension = "",
            directSource = ""
        )

        composeRule.setContent {
            One24TvTheme {
                PlayerScreen(
                    activeMedia = activeMedia,
                    epgPrograms = emptyList(),
                    liveChannels = channels,
                    liveCategories = listOf(CategoryItem("cat_1", "General", MediaContentType.LIVE)),
                    initialShowChannels = false,
                    resumePromptPositionMs = null,
                    nextEpisode = null,
                    onBack = {},
                    onSwitchChannel = {},
                    onPlayNextEpisode = {},
                    onDismissResumePrompt = {},
                    onSaveProgress = { _, _ -> }
                )
            }
        }

        // 1. Tap screen to open channels overlay -> active channel 102 must have focus, and single Down must go directly to 103
        composeRule.onNodeWithTag("player_root").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("player_channels_overlay").assertIsDisplayed()
        composeRule.onNodeWithTag("player_channel_row_102").assertIsFocused()

        composeRule.onNodeWithTag("player_root").performKeyInput {
            pressKey(Key.DirectionDown)
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("player_channel_row_103").assertIsFocused()

        composeRule.onNodeWithTag("player_root").performKeyInput {
            pressKey(Key.DirectionDown)
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("player_channel_row_104").assertIsFocused()
    }

    @Test
    fun dashboardScreen_exitButton_opensConfirmDialogAndTriggersExit() {
        val settings = UserSettings(
            credentials = ServerCredentials(username = "demoUser", password = "secret"),
            accountDetails = AccountDetails(expDateEpoch = 1767225600L)
        )
        var exited = false

        composeRule.setContent {
            One24TvTheme {
                com.example.ui.components.ProvideAppLocale(languageCode = "ar") {
                    DashboardScreen(
                        settings = settings,
                        liveCount = 10,
                        vodCount = 20,
                        seriesCount = 30,
                        favoritesCount = 1,
                        historyCount = 1,
                        isRefreshing = false,
                        refreshMessage = null,
                        onConsumeRefreshMessage = {},
                        onOpenCatalog = {},
                        onOpenFavorites = {},
                        onOpenAccount = {},
                        onOpenSettings = {},
                        onRefreshClick = {},
                        onResumeLastChannel = {},
                        onLogoutConfirm = {},
                        onExitApp = { exited = true }
                    )
                }
            }
        }

        composeRule.onNodeWithTag("dashboard_exit_button").assertIsDisplayed().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("dashboard_confirm_exit_button").assertIsDisplayed().performClick()
        composeRule.waitForIdle()
        org.junit.Assert.assertTrue(exited)
    }

    @Test
    fun iptvRepository_recoverPlaybackSession_preservesActiveCookiesWhenSoft_andClearsWhenForced() {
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
                val json = """
                    {
                      "user_info": {"username": "vipUser", "status": "Active", "auth": 1, "exp_date": "1893456000"},
                      "server_info": {"url": "line.r221126.biz", "port": "8080", "server_protocol": "http"}
                    }
                """.trimIndent()
                return retrofit2.Response.success(
                    okhttp3.ResponseBody.create(null, json)
                )
            }
        }
        try {
            kotlinx.coroutines.runBlocking(kotlinx.coroutines.Dispatchers.IO) {
                prefs.saveSession(
                    ServerCredentials(
                        profileName = "ONE 24 TV",
                        hostUrl = "http://line.r221126.biz:8080",
                        username = "vipUser",
                        password = "secret"
                    ),
                    AccountDetails(username = "vipUser", status = "Active", auth = 1)
                )
                val url = okhttp3.HttpUrl.Builder()
                    .scheme("http")
                    .host("line.r221126.biz")
                    .port(8080)
                    .addPathSegment("live")
                    .build()
                val cookie = okhttp3.Cookie.Builder()
                    .domain("line.r221126.biz")
                    .path("/")
                    .name("active_stream_cookie")
                    .value("abc")
                    .build()
                val jar = com.example.data.remote.NetworkModule.streamingOkHttpClient.cookieJar
                jar.saveFromResponse(url, listOf(cookie))
                org.junit.Assert.assertEquals(1, jar.loadForRequest(url).size)

                val repo = com.example.data.repository.IptvRepository(fakeApi, db.iptvDao(), prefs)
                // Soft recovery must NOT wipe active streaming cookies mid-handshake
                val softOk = repo.recoverPlaybackSession(forceRefresh = false)
                org.junit.Assert.assertTrue(softOk)
                org.junit.Assert.assertEquals(1, jar.loadForRequest(url).size)

                // Forced recovery after stall/error MUST clear cookies and reset pool
                val forceOk = repo.recoverPlaybackSession(forceRefresh = true)
                org.junit.Assert.assertTrue(forceOk)
                org.junit.Assert.assertTrue(jar.loadForRequest(url).isEmpty())
            }
        } finally {
            db.close()
        }
    }

    @Test
    fun userPreferencesRepository_upgradesLegacyDefaultHostToNewServer() =
        kotlinx.coroutines.runBlocking {
            val ctx = androidx.test.core.app.ApplicationProvider.getApplicationContext<android.content.Context>()
            val prefs = com.example.data.local.UserPreferencesRepository(ctx)
            prefs.setHostUrl("http://20272028.com:2095")
            val loaded = prefs.settingsFlow.first()
            org.junit.Assert.assertEquals(
                "http://line.r221126.biz:8080",
                loaded.credentials.hostUrl
            )
        }

    @Test
    fun iptvRepository_subscriptionExpired_logsOutAndEmitsExpiryNotice() =
        kotlinx.coroutines.runBlocking {
            val ctx = androidx.test.core.app.ApplicationProvider.getApplicationContext<android.content.Context>()
            val db = androidx.room.Room.inMemoryDatabaseBuilder(
                ctx,
                com.example.data.local.AppDatabase::class.java
            ).allowMainThreadQueries().build()
            val prefs = com.example.data.local.UserPreferencesRepository(ctx)
            val expiredApi = object : com.example.data.remote.XtreamApiService {
                override suspend fun callApi(
                    url: String,
                    params: Map<String, String>,
                    userAgent: String
                ): retrofit2.Response<okhttp3.ResponseBody> {
                    val json = """
                        {
                          "user_info": {"username": "vipUser", "status": "Expired", "auth": 0, "exp_date": "1609459200"},
                          "server_info": {"url": "line.r221126.biz", "port": "8080", "server_protocol": "http"}
                        }
                    """.trimIndent()
                    return retrofit2.Response.success(okhttp3.ResponseBody.create(null, json))
                }
            }
            try {
                prefs.saveSession(
                    ServerCredentials(
                        profileName = "ONE 24 TV",
                        hostUrl = "http://line.r221126.biz:8080",
                        username = "vipUser",
                        password = "secret"
                    ),
                    AccountDetails(username = "vipUser", status = "Active", auth = 1, expDateEpoch = 1893456000L)
                )
                val repo = com.example.data.repository.IptvRepository(expiredApi, db.iptvDao(), prefs)
                val ok = repo.recoverPlaybackSession(forceRefresh = true)
                org.junit.Assert.assertFalse(ok)
                org.junit.Assert.assertTrue(repo.subscriptionExpiredNotice.value)
                org.junit.Assert.assertFalse(prefs.settingsFlow.first().isLoggedIn)

                repo.consumeSubscriptionExpiredNotice()
                org.junit.Assert.assertFalse(repo.subscriptionExpiredNotice.value)

                // Also verify local stored past expDateEpoch logs out automatically
                prefs.saveSession(
                    ServerCredentials(
                        profileName = "ONE 24 TV",
                        hostUrl = "http://line.r221126.biz:8080",
                        username = "vipUser",
                        password = "secret"
                    ),
                    AccountDetails(username = "vipUser", status = "Active", auth = 1, expDateEpoch = 1609459200L)
                )
                val expiredLocally = repo.checkStoredSubscriptionExpired()
                org.junit.Assert.assertTrue(expiredLocally)
                org.junit.Assert.assertTrue(repo.subscriptionExpiredNotice.value)
                org.junit.Assert.assertFalse(prefs.settingsFlow.first().isLoggedIn)
            } finally {
                db.close()
            }
        }

    @Test
    fun settingsScreen_doesNotShowRemovedStarOverlayControls() {
        composeRule.setContent {
            One24TvTheme {
                com.example.ui.components.ProvideAppLocale(languageCode = "en") {
                    com.example.ui.screens.SettingsScreen(
                        settings = UserSettings(appLanguage = "en"),
                        liveCategories = emptyList(),
                        isRefreshing = false,
                        onBack = {},
                        onStreamFormatChange = {},
                        onTimeFormat24hChange = {},
                        onAutoPlayLastChange = {},
                        onParentalEnabledChange = {},
                        onParentalPinChange = {},
                        onToggleCategoryLock = {},
                        onClearCacheRefresh = {},
                        onLogoutConfirm = {}
                    )
                }
            }
        }

        composeRule.waitForIdle()
        composeRule.onNodeWithTag("star_overlay_alpha_text").assertDoesNotExist()
        composeRule.onNodeWithTag("star_overlay_increase_btn").assertDoesNotExist()
        composeRule.onNodeWithTag("star_overlay_decrease_btn").assertDoesNotExist()
        composeRule.onNodeWithTag("star_overlay_color_row").assertDoesNotExist()
    }

    @OptIn(ExperimentalTestApi::class)
    @Test
    fun dashboardScreen_noCardOverlay_andRemoteFocusHighlightsActiveCardOnly() {
        composeRule.setContent {
            One24TvTheme {
                DashboardScreen(
                    settings = UserSettings(),
                    liveCount = 10,
                    vodCount = 10,
                    seriesCount = 10,
                    favoritesCount = 0,
                    historyCount = 0,
                    isRefreshing = false,
                    refreshMessage = null,
                    onConsumeRefreshMessage = {},
                    onOpenCatalog = {},
                    onOpenFavorites = {},
                    onOpenAccount = {},
                    onOpenSettings = {},
                    onRefreshClick = {},
                    onResumeLastChannel = {}
                )
            }
        }

        composeRule.waitForIdle()
        composeRule.onNodeWithTag("card_live_tv_overlay", useUnmergedTree = true).assertDoesNotExist()
        composeRule.onNodeWithTag("card_movies_overlay", useUnmergedTree = true).assertDoesNotExist()
        composeRule.onNodeWithTag("card_series_overlay", useUnmergedTree = true).assertDoesNotExist()

        composeRule.onNodeWithTag("card_live_tv").assertIsFocused()

        // Move remote focus to Movies via carousel next button and confirm focus & highlight shift cleanly
        composeRule.onNodeWithTag("dashboard_next_tile_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("card_movies").assertIsFocused()

        val focusedMoviesBounds = composeRule.onNodeWithTag("card_movies").fetchSemanticsNode().boundsInRoot
        val restingSeriesBounds = composeRule.onNodeWithTag("card_series").fetchSemanticsNode().boundsInRoot
        org.junit.Assert.assertTrue(
            "Expected focused card (${focusedMoviesBounds.width}) to scale prominently above resting card (${restingSeriesBounds.width})",
            focusedMoviesBounds.width > restingSeriesBounds.width + 2f
        )

        // Move to Series via D-pad Right
        composeRule.onNodeWithTag("card_movies").performKeyInput {
            pressKey(Key.DirectionRight)
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("card_series").assertIsFocused()
    }

    @Test
    fun loginScreen_languageSwitcher_isOnLeftAndDoesNotOverlapForm() {
        composeRule.setContent {
            One24TvTheme {
                com.example.ui.components.ProvideAppLocale(languageCode = "ar") {
                    com.example.ui.screens.LoginScreen(
                        savedCredentials = ServerCredentials(),
                        authState = com.example.ui.viewmodel.AuthUiState.Idle,
                        selectedLanguage = "ar",
                        onLoginClick = { _, _, _, _ -> },
                        onLoginSuccess = {},
                        onClearError = {}
                    )
                }
            }
        }

        composeRule.waitForIdle()
        val switcherBounds = composeRule.onNodeWithTag("login_lang_switcher")
            .fetchSemanticsNode().boundsInRoot
        val usernameBounds = composeRule.onNodeWithTag("login_username_input")
            .fetchSemanticsNode().boundsInRoot
        org.junit.Assert.assertTrue(
            "Expected language switcher on the left, got $switcherBounds",
            switcherBounds.left < 100f
        )
        org.junit.Assert.assertTrue(
            "Expected language switcher ($switcherBounds) to sit cleanly above username input ($usernameBounds)",
            switcherBounds.bottom <= usernameBounds.top
        )
    }

    @Test
    fun settingsScreen_updateCard_checksDefaultRepoAutomaticallyWithoutUserInput() {
        var checkedRepo = ""
        composeRule.setContent {
            One24TvTheme {
                com.example.ui.components.ProvideAppLocale(languageCode = "ar") {
                    com.example.ui.screens.SettingsScreen(
                        settings = UserSettings(appLanguage = "ar"),
                        liveCategories = emptyList(),
                        isRefreshing = false,
                        onBack = {},
                        onStreamFormatChange = {},
                        onTimeFormat24hChange = {},
                        onAutoPlayLastChange = {},
                        onParentalEnabledChange = {},
                        onParentalPinChange = {},
                        onToggleCategoryLock = {},
                        onClearCacheRefresh = {},
                        onLogoutConfirm = {},
                        updateState = com.example.update.AppUpdateUiState.UpToDate("1.0", 1),
                        onCheckForUpdate = { checkedRepo = it }
                    )
                }
            }
        }

        composeRule.onNodeWithTag("settings_updates_card").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("settings_update_repo_input").assertDoesNotExist()
        composeRule.onNodeWithTag("settings_check_update_button").performScrollTo().performClick()
        org.junit.Assert.assertEquals("tofay01/one-24-Tv-", checkedRepo)
    }

    @OptIn(ExperimentalTestApi::class)
    @Test
    fun livePlayerScreen_searchBarAutoFocuses_andUpDownMovesBetweenSearchAndChannels() {
        val activeMedia = ActiveMediaItem(
            contentType = MediaContentType.LIVE,
            streamId = "101",
            title = "Channel One",
            icon = "",
            categoryId = "cat_1",
            containerExtension = "",
            directSource = ""
        )
        val categories = listOf(
            CategoryItem(categoryId = "cat_1", categoryName = "Sports", type = MediaContentType.LIVE)
        )
        val channels = listOf(
            ChannelItem(id = "101", name = "Channel One", icon = "", type = MediaContentType.LIVE, categoryId = "cat_1", streamNumber = 1),
            ChannelItem(id = "102", name = "Channel Two", icon = "", type = MediaContentType.LIVE, categoryId = "cat_1", streamNumber = 2)
        )
        var searchQuery by mutableStateOf("")

        composeRule.setContent {
            One24TvTheme {
                PlayerScreen(
                    activeMedia = activeMedia,
                    epgPrograms = emptyList(),
                    liveChannels = channels,
                    liveCategories = categories,
                    initialShowChannels = true,
                    liveSearchQuery = searchQuery,
                    onLiveSearchChange = { searchQuery = it },
                    resumePromptPositionMs = null,
                    nextEpisode = null,
                    onBack = {},
                    onSwitchChannel = {},
                    onPlayNextEpisode = {},
                    onDismissResumePrompt = {},
                    onSaveProgress = { _, _ -> }
                )
            }
        }

        composeRule.waitForIdle()
        composeRule.onNodeWithTag("player_dock_search").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("player_live_search_input").assertIsDisplayed().assertIsFocused()

        composeRule.onNodeWithTag("player_live_search_input").performKeyInput {
            pressKey(Key.DirectionDown)
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("player_channel_row_101").assertIsFocused()

        composeRule.onNodeWithTag("player_channel_row_101").performKeyInput {
            pressKey(Key.DirectionUp)
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("player_live_search_input").assertIsFocused()
    }

    @OptIn(ExperimentalTestApi::class)
    @Test
    fun livePlayerScreen_leftFromRightDockFocusesChannelsWithoutOpeningPackages() {
        val activeMedia = ActiveMediaItem(
            contentType = MediaContentType.LIVE,
            streamId = "101",
            title = "Channel One",
            icon = "",
            categoryId = "cat_1",
            containerExtension = "",
            directSource = ""
        )
        val categories = listOf(
            CategoryItem(categoryId = "cat_1", categoryName = "Sports", type = MediaContentType.LIVE)
        )
        val channels = listOf(
            ChannelItem(id = "101", name = "Channel One", icon = "", type = MediaContentType.LIVE, categoryId = "cat_1", streamNumber = 1)
        )

        composeRule.setContent {
            One24TvTheme {
                PlayerScreen(
                    activeMedia = activeMedia,
                    epgPrograms = emptyList(),
                    liveChannels = channels,
                    liveCategories = categories,
                    initialShowChannels = true,
                    resumePromptPositionMs = null,
                    nextEpisode = null,
                    onBack = {},
                    onSwitchChannel = {},
                    onPlayNextEpisode = {},
                    onDismissResumePrompt = {},
                    onSaveProgress = { _, _ -> }
                )
            }
        }

        composeRule.waitForIdle()
        composeRule.onNodeWithTag("player_channel_row_101").assertIsFocused()

        composeRule.onNodeWithTag("player_channel_row_101").performKeyInput {
            pressKey(Key.DirectionRight)
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("player_dock_search").assertIsFocused()

        composeRule.onNodeWithTag("player_dock_search").performKeyInput {
            pressKey(Key.DirectionLeft)
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("player_channel_row_101").assertIsFocused()
        composeRule.onNodeWithTag("player_packages_overlay").assertDoesNotExist()
    }

    @Config(qualifiers = "w960dp-h540dp-land")
    @Test
    fun movieDetailScreen_tvLayout_displaysFullSynopsisActionsAndCastWithoutCutoff() {
        val longPlot = "Une adolescente se lie d'amitié avec un extraterrestre échoué et tente de le protéger contre des forces gouvernementales secrètes tout au long d'un voyage périlleux."
        val detail = com.example.domain.model.VodInfoDetail(
            vodId = "901",
            name = "XENO",
            cover = "",
            backdrop = "",
            plot = longPlot,
            cast = "Lulu Wilson, Wrenn Schmidt, Trae Romano, Omari Hardwick",
            director = "Matthew Loren Oates",
            genre = "Aventure, Drame, Science-Fiction",
            releaseDate = "2025-09-19",
            duration = "103 Min",
            rating = "6.8",
            youtubeTrailer = "dQw4w9WgXcQ",
            containerExtension = "mp4",
            directSource = "",
            certification = "PG-13+"
        )
        var playClicked = false
        var favoriteClicked = false

        composeRule.setContent {
            One24TvTheme {
                com.example.ui.components.ProvideAppLocale(languageCode = "fr") {
                    com.example.ui.screens.MovieDetailScreen(
                        detail = detail,
                        isLoading = false,
                        isFavorite = false,
                        savedPositionMs = 0L,
                        castPhotos = emptyMap(),
                        onBack = {},
                        onToggleFavorite = { favoriteClicked = true },
                        onPlay = { playClicked = true }
                    )
                }
            }
        }

        composeRule.waitForIdle()
        composeRule.onNodeWithTag("movie_title_text").assertIsDisplayed()
        composeRule.onNodeWithTag("movie_play_button").assertIsDisplayed().performClick()
        org.junit.Assert.assertTrue(playClicked)

        composeRule.onNodeWithTag("movie_trailer_button").assertIsDisplayed()
        composeRule.onNodeWithTag("movie_favorite_button").assertIsDisplayed().performClick()
        org.junit.Assert.assertTrue(favoriteClicked)

        // Full synopsis must be visible right on screen without bottom cutoff
        composeRule.onNodeWithTag("movie_description_section").assertIsDisplayed()
        composeRule.onNodeWithText(longPlot, substring = true).assertIsDisplayed()

        // Credits and cast strip must be visible
        composeRule.onNodeWithText("Matthew Loren Oates", substring = true).assertIsDisplayed()
        composeRule.onNodeWithTag("movie_cast_strip").assertIsDisplayed()
        composeRule.onNodeWithText("Lulu Wilson").assertIsDisplayed()
    }

    @Test
    fun titlePosterResolver_parseImdbActorPhotoJson_picksMatchingPersonHeadshot() {
        val sampleJson = """
            {
              "d": [
                {"id": "tt123456", "l": "Lulu Wilson Movie", "i": {"imageUrl": "https://m.media-amazon.com/images/M/movie.jpg"}},
                {"id": "nm5634211", "l": "Lulu Wilson", "i": {"imageUrl": "https://m.media-amazon.com/images/M/lulu._V1_.jpg"}}
              ]
            }
        """.trimIndent()
        val photo = com.example.data.remote.TitlePosterResolver.parseImdbActorPhotoJson(sampleJson, "Lulu Wilson")
        org.junit.Assert.assertEquals(
            "https://m.media-amazon.com/images/M/lulu._V1_QL80_UX450_.jpg",
            photo
        )
    }

    @OptIn(ExperimentalTestApi::class)
    @Config(qualifiers = "w960dp-h540dp-land")
    @Test
    fun movieDetailScreen_initialRemoteFocus_landsDirectlyOnPlayButtonAndConfirmPlays() {
        val detail = com.example.domain.model.VodInfoDetail(
            vodId = "902",
            name = "Atlas",
            cover = "",
            backdrop = "",
            plot = "Full movie overview.",
            cast = "Actor One",
            director = "Director One",
            genre = "Action",
            releaseDate = "2024-05-24",
            duration = "120 Min",
            rating = "7.5",
            youtubeTrailer = "dQw4w9WgXcQ",
            containerExtension = "mp4",
            directSource = "",
            certification = "PG-13"
        )
        var playCalls = 0

        composeRule.setContent {
            One24TvTheme {
                com.example.ui.components.ProvideAppLocale(languageCode = "ar") {
                    com.example.ui.screens.MovieDetailScreen(
                        detail = detail,
                        isLoading = false,
                        isFavorite = false,
                        savedPositionMs = 0L,
                        castPhotos = emptyMap(),
                        onBack = {},
                        onToggleFavorite = {},
                        onPlay = { playCalls++ }
                    )
                }
            }
        }

        composeRule.waitForIdle()
        composeRule.onNodeWithTag("movie_play_button").assertIsFocused()

        composeRule.onNodeWithTag("movie_play_button").performKeyInput {
            keyDown(Key.DirectionCenter)
        }
        composeRule.waitForIdle()
        org.junit.Assert.assertEquals(1, playCalls)

        composeRule.onNodeWithTag("movie_play_button").performKeyInput {
            keyUp(Key.DirectionCenter)
        }
        composeRule.waitForIdle()
        org.junit.Assert.assertEquals(1, playCalls)
    }

    @OptIn(ExperimentalTestApi::class)
    @Test
    fun livePlayerScreen_neverShowsCenterBufferingSpinner_whenLoadingOrZapping() {
        val channels = listOf(
            ChannelItem(id = "101", name = "Channel One", icon = "", type = MediaContentType.LIVE, categoryId = "cat_1", streamNumber = 1),
            ChannelItem(id = "102", name = "Channel Two", icon = "", type = MediaContentType.LIVE, categoryId = "cat_1", streamNumber = 2)
        )
        var currentMedia by mutableStateOf(
            ActiveMediaItem(
                contentType = MediaContentType.LIVE,
                streamId = "101",
                title = "Channel One",
                icon = "",
                categoryId = "cat_1",
                containerExtension = "",
                directSource = "",
                primaryUrl = "http://line.r221126.biz:8080/live/u/p/101.ts",
                fallbackUrl = "http://line.r221126.biz:8080/live/u/p/101.m3u8"
            )
        )

        composeRule.setContent {
            One24TvTheme {
                PlayerScreen(
                    activeMedia = currentMedia,
                    epgPrograms = emptyList(),
                    liveChannels = channels,
                    liveCategories = listOf(CategoryItem("cat_1", "Sports", MediaContentType.LIVE)),
                    initialShowChannels = false,
                    resumePromptPositionMs = null,
                    nextEpisode = null,
                    onBack = {},
                    onSwitchChannel = { ch ->
                        currentMedia = ActiveMediaItem(
                            contentType = MediaContentType.LIVE,
                            streamId = ch.id,
                            title = ch.name,
                            icon = ch.icon,
                            categoryId = ch.categoryId,
                            containerExtension = "",
                            directSource = "",
                            primaryUrl = "http://line.r221126.biz:8080/live/u/p/${ch.id}.ts",
                            fallbackUrl = "http://line.r221126.biz:8080/live/u/p/${ch.id}.m3u8"
                        )
                    },
                    onPlayNextEpisode = {},
                    onDismissResumePrompt = {},
                    onSaveProgress = { _, _ -> }
                )
            }
        }

        composeRule.waitForIdle()
        composeRule.onNodeWithTag("player_loading_indicator").assertDoesNotExist()

        composeRule.onNodeWithTag("player_root").performKeyInput {
            pressKey(Key.DirectionDown)
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("player_zap_banner").assertIsDisplayed()
        composeRule.onNodeWithTag("player_loading_indicator").assertDoesNotExist()
    }

    @OptIn(ExperimentalTestApi::class)
    @Test
    fun catalogScreen_vodCard_waitsForKeyUpBeforeSelecting() {
        val state = CatalogUiState(
            categories = listOf(
                CategoryItem(
                    categoryId = "vod_action",
                    categoryName = "Action Movies",
                    type = MediaContentType.VOD
                )
            ),
            items = listOf(
                ChannelItem(
                    id = "202",
                    name = "Desert Horizon",
                    icon = "",
                    type = MediaContentType.VOD,
                    categoryId = "vod_action",
                    rating = "8.5"
                )
            )
        )
        var selectedClicks = 0

        composeRule.setContent {
            One24TvTheme {
                CatalogScreen(
                    contentType = MediaContentType.VOD,
                    uiState = state,
                    onBack = {},
                    onSelectCategory = { _, _ -> },
                    onVerifyPin = { true },
                    onDismissPinDialog = {},
                    onSearchChange = {},
                    onSortChange = {},
                    onToggleFavorite = {},
                    onItemClick = { selectedClicks++ }
                )
            }
        }

        composeRule.waitForIdle()
        composeRule.onNodeWithTag("poster_card_202")
            .performSemanticsAction(androidx.compose.ui.semantics.SemanticsActions.RequestFocus)
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("poster_card_202").assertIsFocused()

        composeRule.onNodeWithTag("poster_card_202").performKeyInput {
            keyDown(Key.DirectionCenter)
        }
        composeRule.waitForIdle()
        org.junit.Assert.assertEquals(0, selectedClicks)

        composeRule.onNodeWithTag("poster_card_202").performKeyInput {
            keyUp(Key.DirectionCenter)
        }
        composeRule.waitForIdle()
        org.junit.Assert.assertEquals(1, selectedClicks)
    }

    @OptIn(ExperimentalTestApi::class)
    @Config(qualifiers = "w960dp-h540dp-land")
    @Test
    fun movieDetailScreen_ignoresOrphanConfirmKeyUp_untilFreshConfirmPress() {
        val detail = com.example.domain.model.VodInfoDetail(
            vodId = "903",
            name = "Solaris",
            cover = "",
            backdrop = "",
            plot = "Overview.",
            cast = "Actor One",
            director = "Director One",
            genre = "Sci-Fi",
            releaseDate = "2025-01-01",
            duration = "110 Min",
            rating = "8.0",
            youtubeTrailer = "",
            containerExtension = "mp4",
            directSource = "",
            certification = "PG-13"
        )
        var playCalls = 0
        lateinit var hostView: android.view.View

        composeRule.setContent {
            hostView = androidx.compose.ui.platform.LocalView.current
            One24TvTheme {
                com.example.ui.components.ProvideAppLocale(languageCode = "fr") {
                    com.example.ui.screens.MovieDetailScreen(
                        detail = detail,
                        isLoading = false,
                        isFavorite = false,
                        savedPositionMs = 0L,
                        castPhotos = emptyMap(),
                        onBack = {},
                        onToggleFavorite = {},
                        onPlay = { playCalls++ }
                    )
                }
            }
        }

        composeRule.waitForIdle()
        composeRule.onNodeWithTag("movie_play_button").assertIsFocused()

        // Orphan KeyUp & repeat KeyDown carried over from selecting the movie in catalog must NOT auto-play
        composeRule.runOnUiThread {
            hostView.dispatchKeyEvent(
                android.view.KeyEvent(android.view.KeyEvent.ACTION_UP, android.view.KeyEvent.KEYCODE_DPAD_CENTER)
            )
            hostView.dispatchKeyEvent(
                android.view.KeyEvent(android.view.KeyEvent.ACTION_UP, android.view.KeyEvent.KEYCODE_ENTER)
            )
            hostView.dispatchKeyEvent(
                android.view.KeyEvent(0L, 0L, android.view.KeyEvent.ACTION_DOWN, android.view.KeyEvent.KEYCODE_DPAD_CENTER, 1)
            )
        }
        composeRule.waitForIdle()
        org.junit.Assert.assertEquals(0, playCalls)

        // Fresh KeyDown + KeyUp inside MovieDetailScreen plays exactly once
        composeRule.onNodeWithTag("movie_play_button").performKeyInput {
            keyDown(Key.DirectionCenter)
        }
        composeRule.waitForIdle()
        org.junit.Assert.assertEquals(1, playCalls)

        composeRule.onNodeWithTag("movie_play_button").performKeyInput {
            keyUp(Key.DirectionCenter)
        }
        composeRule.waitForIdle()
        org.junit.Assert.assertEquals(1, playCalls)
    }

    @Test
    fun networkModule_evictStaleStreamingConnections_preservesActiveCookies() {
        val url = okhttp3.HttpUrl.Builder()
            .scheme("http")
            .host("line.r221126.biz")
            .port(8080)
            .addPathSegment("live")
            .build()
        val cookie = okhttp3.Cookie.Builder()
            .domain("line.r221126.biz")
            .path("/")
            .name("edge_session")
            .value("token_123")
            .build()

        val jar = com.example.data.remote.NetworkModule.streamingOkHttpClient.cookieJar
        jar.saveFromResponse(url, listOf(cookie))
        org.junit.Assert.assertEquals(1, jar.loadForRequest(url).size)

        com.example.data.remote.NetworkModule.evictStaleStreamingConnections()
        com.example.data.remote.NetworkModule.clearDnsCache()
        org.junit.Assert.assertEquals(1, jar.loadForRequest(url).size)

        com.example.data.remote.NetworkModule.resetConnectionsAndCookies()
        org.junit.Assert.assertTrue(jar.loadForRequest(url).isEmpty())
    }

    @Test
    fun livePlayerScreen_appliesSustainedLiveWindowConfig_forTsAndHls() {
        val ctx = androidx.test.core.app.ApplicationProvider.getApplicationContext<android.content.Context>()
        val channels = listOf(
            ChannelItem(id = "101", name = "Sports TS", icon = "", type = MediaContentType.LIVE, categoryId = "cat_1", streamNumber = 1),
            ChannelItem(id = "102", name = "News HLS", icon = "", type = MediaContentType.LIVE, categoryId = "cat_1", streamNumber = 2)
        )
        var currentMedia by mutableStateOf(
            ActiveMediaItem(
                contentType = MediaContentType.LIVE,
                streamId = "101",
                title = "Sports TS",
                icon = "",
                categoryId = "cat_1",
                containerExtension = "",
                directSource = "",
                primaryUrl = "http://line.r221126.biz:8080/live/u/p/101.ts",
                fallbackUrl = "http://line.r221126.biz:8080/live/u/p/101.m3u8"
            )
        )

        composeRule.setContent {
            One24TvTheme {
                PlayerScreen(
                    activeMedia = currentMedia,
                    epgPrograms = emptyList(),
                    liveChannels = channels,
                    liveCategories = listOf(CategoryItem("cat_1", "General", MediaContentType.LIVE)),
                    initialShowChannels = false,
                    resumePromptPositionMs = null,
                    nextEpisode = null,
                    onBack = {},
                    onSwitchChannel = {},
                    onPlayNextEpisode = {},
                    onDismissResumePrompt = {},
                    onSaveProgress = { _, _ -> }
                )
            }
        }

        composeRule.waitForIdle()
        val player = com.example.di.AppContainer.get(ctx).acquireLivePlayer(ctx)
        val tsLiveCfg = player.currentMediaItem?.liveConfiguration
        org.junit.Assert.assertNotNull(tsLiveCfg)
        org.junit.Assert.assertEquals(4_000L, tsLiveCfg!!.targetOffsetMs)
        org.junit.Assert.assertEquals(30_000L, tsLiveCfg.maxOffsetMs)
        org.junit.Assert.assertEquals(1.0f, tsLiveCfg.minPlaybackSpeed, 0.001f)
        org.junit.Assert.assertEquals(1.0f, tsLiveCfg.maxPlaybackSpeed, 0.001f)

        currentMedia = currentMedia.copy(
            streamId = "102",
            title = "News HLS",
            primaryUrl = "http://line.r221126.biz:8080/live/u/p/102.m3u8",
            fallbackUrl = "http://line.r221126.biz:8080/live/u/p/102.ts"
        )
        composeRule.waitForIdle()
        val hlsLiveCfg = player.currentMediaItem?.liveConfiguration
        org.junit.Assert.assertNotNull(hlsLiveCfg)
        org.junit.Assert.assertEquals(10_000L, hlsLiveCfg!!.targetOffsetMs)
        org.junit.Assert.assertEquals(45_000L, hlsLiveCfg.maxOffsetMs)
        org.junit.Assert.assertEquals(1.0f, hlsLiveCfg.minPlaybackSpeed, 0.001f)
        org.junit.Assert.assertEquals(1.0f, hlsLiveCfg.maxPlaybackSpeed, 0.001f)
        org.junit.Assert.assertEquals(androidx.media3.common.MimeTypes.APPLICATION_M3U8, player.currentMediaItem?.localConfiguration?.mimeType)
    }
}
