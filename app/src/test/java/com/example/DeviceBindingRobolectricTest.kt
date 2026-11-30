package com.example

import android.content.Context
import android.provider.Settings
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.AppDatabase
import com.example.data.local.UserPreferencesRepository
import com.example.data.local.UserSettings
import com.example.data.remote.DeviceIdentityManager
import com.example.data.remote.XtreamApiService
import com.example.data.repository.DeviceLockManager
import com.example.data.repository.IptvRepository
import com.example.data.repository.LoginErrorReason
import com.example.data.repository.LoginResult
import com.example.domain.model.AccountDetails
import com.example.domain.model.DeviceBinding
import com.example.domain.model.DeviceBindingCheckResult
import com.example.domain.model.ServerCredentials
import com.example.ui.screens.AccountScreen
import com.example.ui.screens.LoginScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.theme.One24TvTheme
import com.example.ui.viewmodel.AuthUiState
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import okhttp3.ResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import retrofit2.Response

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class DeviceBindingRobolectricTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun deviceIdentityManager_generatesDeterministicValidVirtualMacAndBindingId() {
        val ctx = ApplicationProvider.getApplicationContext<Context>()
        Settings.Secure.putString(ctx.contentResolver, Settings.Secure.ANDROID_ID, "tv_box_unique_991122")

        val mgr1 = DeviceIdentityManager(ctx)
        val mgr2 = DeviceIdentityManager(ctx)

        val mac1 = mgr1.getVirtualMac()
        val mac2 = mgr2.getVirtualMac()
        assertEquals(mac1, mac2)
        assertTrue(DeviceIdentityManager.isValidVirtualMac(mac1))

        val id1 = mgr1.computeBindingId("http://line.r221126.biz:8080/", "UserAlpha")
        val id2 = mgr2.computeBindingId("http://line.r221126.biz:8080", "useralpha")
        assertEquals(id1, id2)
        assertEquals(64, id1.length)
        assertTrue(DeviceIdentityManager.isValidBindingId(id1))
    }

    @Test
    fun iptvRepository_loginAndSync_enforcesDeviceLockResults() = runBlocking {
        val ctx = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.inMemoryDatabaseBuilder(ctx, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        val prefs = UserPreferencesRepository(ctx)
        val fakeApi = object : XtreamApiService {
            override suspend fun callApi(
                url: String,
                params: Map<String, String>,
                userAgent: String
            ): Response<ResponseBody> {
                val action = params["action"].orEmpty()
                val json = when (action) {
                    "get_live_categories" -> """[{"category_id":"1","category_name":"News"}]"""
                    "get_live_streams" -> """[{"stream_id":101,"name":"Ch 1","stream_icon":"","category_id":"1","num":1}]"""
                    "get_vod_categories", "get_vod_streams", "get_series_categories", "get_series" -> "[]"
                    else -> """
                        {
                          "user_info":{"username":"vipUser","status":"Active","auth":1,"exp_date":"1893456000"},
                          "server_info":{"url":"line.r221126.biz","port":"8080","server_protocol":"http"}
                        }
                    """.trimIndent()
                }
                return Response.success(ResponseBody.create(null, json))
            }
        }

        var nextResult: DeviceBindingCheckResult = DeviceBindingCheckResult.GoogleSignInRequired
        var existingResult: DeviceBindingCheckResult = DeviceBindingCheckResult.Verified
        val fakeLock = object : DeviceLockManager {
            override fun getLocalVirtualMac(): String = "02:AA:BB:CC:DD:EE"
            override suspend fun verifyOrClaimBinding(hostUrl: String, username: String): DeviceBindingCheckResult = nextResult
            override suspend fun verifyExistingSessionBinding(hostUrl: String, username: String): DeviceBindingCheckResult = existingResult
        }

        try {
            val repo = IptvRepository(fakeApi, db.iptvDao(), prefs, fakeLock)
            val creds = ServerCredentials(
                profileName = "ONE 24 TV",
                hostUrl = "http://line.r221126.biz:8080",
                username = "vipUser",
                password = "secret"
            )

            // 1. Missing Google Sign-In blocks login
            val needGoogle = repo.loginAndSync(creds)
            assertTrue(needGoogle is LoginResult.Error)
            assertEquals(LoginErrorReason.GOOGLE_SIGN_IN_REQUIRED, (needGoogle as LoginResult.Error).reason)

            // 2. Account bound to another Virtual MAC blocks login
            nextResult = DeviceBindingCheckResult.RejectedAnotherDevice("02:11:22:33:44:55")
            val boundOther = repo.loginAndSync(creds)
            assertTrue(boundOther is LoginResult.Error)
            assertEquals(LoginErrorReason.DEVICE_BOUND_OTHER, (boundOther as LoginResult.Error).reason)

            // 3. Verified Virtual MAC allows login
            nextResult = DeviceBindingCheckResult.Verified
            val ok = repo.loginAndSync(creds)
            assertTrue(ok is LoginResult.Success)
            assertTrue(prefs.settingsFlow.first().isLoggedIn)

            // 4. Subsequent background session mismatch logs out and emits notice
            existingResult = DeviceBindingCheckResult.RejectedAnotherDevice("02:99:88:77:66:55")
            val sessionOk = repo.recoverPlaybackSession(forceRefresh = true)
            assertFalse(sessionOk)
            assertTrue(repo.deviceMismatchNotice.value)
            assertFalse(prefs.settingsFlow.first().isLoggedIn)
        } finally {
            db.close()
        }
    }

    @Test
    fun loginScreen_displaysVirtualMacAndGoogleSignIn() {
        var googleClicked = false

        composeRule.setContent {
            One24TvTheme {
                com.example.ui.components.ProvideAppLocale(languageCode = "en") {
                    LoginScreen(
                        savedCredentials = ServerCredentials(),
                        authState = AuthUiState.Error(LoginErrorReason.DEVICE_BOUND_OTHER),
                        selectedLanguage = "en",
                        virtualMac = "02:AA:BB:CC:DD:EE",
                        googleUserEmail = null,
                        onGoogleSignInClick = { googleClicked = true },
                        onLoginClick = { _, _, _, _ -> },
                        onLoginSuccess = {},
                        onClearError = {}
                    )
                }
            }
        }

        composeRule.onNodeWithTag("login_device_mac_badge").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("02:AA:BB:CC:DD:EE", substring = true).assertIsDisplayed()
        composeRule.onNodeWithTag("google_sign_in_button").performScrollTo().assertIsDisplayed().performClick()
        assertTrue(googleClicked)
        composeRule.onNodeWithText(
            "This subscription is already bound to another device and cannot be used on multiple devices"
        ).performScrollTo().assertIsDisplayed()
    }

    @Test
    fun accountScreen_displaysVirtualMacAndGoogleEmail() {
        composeRule.setContent {
            One24TvTheme {
                com.example.ui.components.ProvideAppLocale(languageCode = "en") {
                    AccountScreen(
                        settings = UserSettings(
                            isLoggedIn = true,
                            credentials = ServerCredentials(username = "vipUser"),
                            accountDetails = AccountDetails(username = "vipUser", status = "Active", auth = 1)
                        ),
                        virtualMac = "02:AA:BB:CC:DD:EE",
                        googleUserEmail = "viewer@gmail.com",
                        onBack = {}
                    )
                }
            }
        }

        composeRule.onNodeWithTag("account_virtual_mac_value").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("02:AA:BB:CC:DD:EE").assertIsDisplayed()
    }

    @Test
    fun settingsScreen_adminCanViewAndUnbindDeviceLocks() {
        var unboundUser = ""
        var unboundId = ""

        composeRule.setContent {
            One24TvTheme {
                com.example.ui.components.ProvideAppLocale(languageCode = "en") {
                    SettingsScreen(
                        settings = UserSettings(appLanguage = "en"),
                        liveCategories = emptyList(),
                        isRefreshing = false,
                        isAdminUser = true,
                        boundDevices = listOf(
                            DeviceBinding(
                                id = "hash1234",
                                ownerUid = "uid_1",
                                boundVirtualMac = "02:11:22:33:44:55",
                                deviceLabel = "Shield TV",
                                usernameHint = "vi***er",
                                status = "BOUND"
                            )
                        ),
                        onAdminUnbindByUsername = { user, cb ->
                            unboundUser = user
                            cb(Result.success(Unit))
                        },
                        onAdminUnbindById = { id, cb ->
                            unboundId = id
                            cb(Result.success(Unit))
                        },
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

        composeRule.onNodeWithTag("settings_admin_locks_button").assertIsDisplayed().performClick()
        composeRule.onNodeWithTag("admin_unbind_username_input").assertIsDisplayed().performTextInput("vipUser")
        composeRule.onNodeWithTag("admin_unbind_username_button").performClick()
        assertEquals("vipUser", unboundUser)

        composeRule.onNodeWithTag("admin_unbind_item_hash1234").assertIsDisplayed().performClick()
        assertEquals("hash1234", unboundId)
    }
}
