package com.example

import androidx.compose.ui.input.key.Key
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.pressKey
import com.example.data.local.UserSettings
import com.example.domain.model.AccountDetails
import com.example.domain.model.CategoryItem
import com.example.domain.model.ChannelItem
import com.example.domain.model.MediaContentType
import com.example.domain.model.ServerCredentials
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

    @Test
    fun dashboardScreen_displaysAllThreeCompactTilesAndBars() {
        val settings = UserSettings(
            credentials = ServerCredentials(username = "demoUser", password = "secret"),
            accountDetails = AccountDetails(expDateEpoch = 1767225600L)
        )

        composeRule.setContent {
            One24TvTheme {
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

        composeRule.onNodeWithTag("card_live_tv").assertIsDisplayed()
        composeRule.onNodeWithTag("card_movies").assertIsDisplayed()
        composeRule.onNodeWithTag("card_series").assertIsDisplayed()
        composeRule.onNodeWithTag("dashboard_refresh_button").assertIsDisplayed()
        composeRule.onNodeWithTag("dashboard_settings_button").assertIsDisplayed()
        composeRule.onNodeWithTag("card_account").assertIsDisplayed()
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
                    onSwitchChannel = {},
                    onPlayNextEpisode = {},
                    onDismissResumePrompt = {},
                    onSaveProgress = { _, _ -> }
                )
            }
        }

        composeRule.onNodeWithTag("player_channels_overlay").assertDoesNotExist()
        composeRule.onNodeWithTag("player_root").performClick()
        composeRule.onNodeWithTag("player_channels_overlay").assertIsDisplayed()
        composeRule.onNodeWithTag("player_channel_row_101").assertIsDisplayed()

        composeRule.onNodeWithTag("player_root").performKeyInput {
            pressKey(Key.DirectionLeft)
        }
        composeRule.onNodeWithTag("player_packages_overlay").assertIsDisplayed()
        composeRule.onNodeWithTag("player_package_row_cat_bein").assertIsDisplayed()
    }
}
