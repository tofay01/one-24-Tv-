package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.credentials.CredentialManager
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import coil.Coil
import com.example.data.remote.attemptAutoSignIn
import com.example.data.remote.authStateFlow
import com.example.data.remote.onGoogleSignInClicked
import com.example.di.AppContainer
import com.example.domain.model.MediaContentType
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.example.ui.navigation.AccountRoute
import com.example.ui.navigation.BouquetsRoute
import com.example.ui.navigation.CatalogRoute
import com.example.ui.navigation.DashboardRoute
import com.example.ui.navigation.FavoritesRoute
import com.example.ui.navigation.LoginRoute
import com.example.ui.navigation.MovieDetailRoute
import com.example.ui.navigation.PlayerRoute
import com.example.ui.navigation.SeriesDetailRoute
import com.example.ui.navigation.SettingsRoute
import com.example.ui.navigation.SplashRoute
import com.example.data.remote.NetworkModule
import com.example.ui.components.ProvideAppLocale
import com.example.ui.components.findActivity
import com.example.ui.screens.AccountScreen
import com.example.ui.screens.BouquetsScreen
import com.example.ui.screens.CatalogScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.FavoritesScreen
import com.example.ui.screens.LoginScreen
import com.example.ui.screens.MovieDetailScreen
import com.example.ui.screens.PlayerScreen
import com.example.ui.screens.SeriesDetailScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SplashIntroScreen
import com.example.ui.theme.CrimsonPrimary
import com.example.ui.theme.ObsidianBackground
import com.example.ui.theme.One24TvTheme
import com.example.ui.viewmodel.CatalogViewModel
import com.example.ui.viewmodel.MainViewModel
import com.example.ui.viewmodel.MovieDetailViewModel
import com.example.ui.viewmodel.PlayerViewModel
import com.example.ui.viewmodel.SeriesDetailViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.Transparent.toArgb()),
            navigationBarStyle = SystemBarStyle.dark(Color.Transparent.toArgb())
        )
        val container = AppContainer.get(applicationContext)
        Coil.setImageLoader { container.imageLoader }
        lifecycleScope.launch(Dispatchers.IO) {
            container.warmUpStorageAndDns(NetworkModule.DEFAULT_HOST_URL)
        }
        setContent {
            One24TvTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = Color.Black
                ) {
                    One24TvApp(container = container)
                }
            }
        }
    }
}

@Composable
private fun One24TvApp(container: AppContainer) {
    val navController = rememberNavController()
    val appContext = LocalContext.current
    val activityContext = appContext.findActivity() ?: appContext
    val authScope = rememberCoroutineScope()
    val credentialManager = remember(appContext) { CredentialManager.create(appContext) }
    val deviceBindingRepo = remember { container.deviceBindingRepositoryOrNull }
    val firebaseAuth = remember(deviceBindingRepo) { runCatching { Firebase.auth }.getOrNull() }
    val localVirtualMac = remember { container.deviceIdentityManager.getVirtualMac() }

    val mainViewModel: MainViewModel = viewModel(
        factory = MainViewModel.Factory(
            repository = container.iptvRepository,
            deviceBindingRepository = deviceBindingRepo,
            appUpdateManager = container.appUpdateManager
        )
    )
    val settings by mainViewModel.settings.collectAsStateWithLifecycle()
    val updateUiState by mainViewModel.updateUiState.collectAsStateWithLifecycle()
    val splashDest by mainViewModel.splashDest.collectAsStateWithLifecycle()
    val authState by mainViewModel.authState.collectAsStateWithLifecycle()
    val liveCount by mainViewModel.liveCount.collectAsStateWithLifecycle()
    val vodCount by mainViewModel.vodCount.collectAsStateWithLifecycle()
    val seriesCount by mainViewModel.seriesCount.collectAsStateWithLifecycle()
    val favorites by mainViewModel.favorites.collectAsStateWithLifecycle()
    val watchHistory by mainViewModel.watchHistory.collectAsStateWithLifecycle()
    val liveCategories by mainViewModel.liveCategories.collectAsStateWithLifecycle()
    val hiddenLiveIds by mainViewModel.hiddenLiveCategoryIds.collectAsStateWithLifecycle()
    val preferredLiveChannel by mainViewModel.preferredLiveChannel.collectAsStateWithLifecycle()
    val isRefreshing by mainViewModel.isRefreshing.collectAsStateWithLifecycle()
    val refreshMessage by mainViewModel.refreshMessage.collectAsStateWithLifecycle()
    val subscriptionExpiredNotice by mainViewModel.subscriptionExpiredNotice.collectAsStateWithLifecycle()
    val deviceMismatchNotice by mainViewModel.deviceMismatchNotice.collectAsStateWithLifecycle()
    val adminBindings by mainViewModel.adminBindings.collectAsStateWithLifecycle()

    val currentGoogleUser: FirebaseUser? by (firebaseAuth?.authStateFlow() ?: flowOf(null))
        .collectAsStateWithLifecycle(initialValue = firebaseAuth?.currentUser)
    val isAdminUser = currentGoogleUser != null &&
        (deviceBindingRepo?.isCurrentUserAdmin() == true)
    var isGoogleSignInLoading by remember { mutableStateOf(false) }
    var googleSignInError by remember { mutableStateOf<String?>(null) }

    var autoPlayedOnce by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(firebaseAuth) {
        if (firebaseAuth != null) {
            attemptAutoSignIn(
                context = activityContext,
                credentialManager = credentialManager,
                onAuthSuccess = { mainViewModel.onGoogleUserAuthenticated() },
                onUnauthenticated = {},
                scope = authScope
            )
        }
    }

    LaunchedEffect(currentGoogleUser?.uid, currentGoogleUser?.isEmailVerified) {
        mainViewModel.syncGoogleAuthSession(
            uid = currentGoogleUser?.uid,
            isAdmin = isAdminUser
        )
    }

    LaunchedEffect(subscriptionExpiredNotice) {
        if (subscriptionExpiredNotice) {
            container.releaseLivePlayer()
            mainViewModel.markSubscriptionExpiredError()
            navController.navigate(LoginRoute) {
                popUpTo(0) { inclusive = true }
                launchSingleTop = true
            }
        }
    }

    LaunchedEffect(deviceMismatchNotice) {
        if (deviceMismatchNotice) {
            container.releaseLivePlayer()
            mainViewModel.markDeviceMismatchError()
            navController.navigate(LoginRoute) {
                popUpTo(0) { inclusive = true }
                launchSingleTop = true
            }
        }
    }

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner, mainViewModel) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_START) {
                mainViewModel.onAppForegrounded()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    ProvideAppLocale(languageCode = settings.appLanguage) {
        val refreshSuccessText = stringResource(R.string.refresh_success)
        val refreshErrorText = stringResource(R.string.error_connection_failed)

        if (subscriptionExpiredNotice) {
            AlertDialog(
                onDismissRequest = { mainViewModel.consumeSubscriptionExpiredNotice() },
                title = { Text(stringResource(R.string.subscription_expired_title)) },
                text = { Text(stringResource(R.string.subscription_expired_logout_msg)) },
                confirmButton = {
                    com.example.ui.components.TvConfirmButton(
                        onClick = { mainViewModel.consumeSubscriptionExpiredNotice() },
                        modifier = Modifier.testTag("subscription_expired_ok_button")
                    ) {
                        Text(stringResource(R.string.ok_label))
                    }
                },
                modifier = Modifier.testTag("subscription_expired_dialog")
            )
        }

        if (deviceMismatchNotice) {
            AlertDialog(
                onDismissRequest = { mainViewModel.consumeDeviceMismatchNotice() },
                title = { Text(stringResource(R.string.device_mismatch_title)) },
                text = { Text(stringResource(R.string.device_mismatch_logout_msg)) },
                confirmButton = {
                    com.example.ui.components.TvConfirmButton(
                        onClick = { mainViewModel.consumeDeviceMismatchNotice() },
                        modifier = Modifier.testTag("device_mismatch_ok_button")
                    ) {
                        Text(stringResource(R.string.ok_label))
                    }
                },
                modifier = Modifier.testTag("device_mismatch_dialog")
            )
        }

        val activeGoogleErr = googleSignInError
        if (activeGoogleErr != null) {
            AlertDialog(
                onDismissRequest = { googleSignInError = null },
                title = { Text(stringResource(R.string.google_sign_in_button)) },
                text = { Text(activeGoogleErr) },
                confirmButton = {
                    com.example.ui.components.TvConfirmButton(
                        onClick = { googleSignInError = null }
                    ) {
                        Text(stringResource(R.string.ok_label))
                    }
                }
            )
        }

        val sessionUidKey = currentGoogleUser?.uid ?: "guest"
        val safePopBackStack: () -> Unit = {
            if (navController.previousBackStackEntry != null &&
                navController.currentBackStackEntry?.lifecycle?.currentState?.isAtLeast(Lifecycle.State.STARTED) == true
            ) {
                navController.popBackStack()
            }
        }

        NavHost(
            navController = navController,
            startDestination = SplashRoute,
            enterTransition = {
                fadeIn(animationSpec = tween(200, easing = FastOutSlowInEasing)) +
                    scaleIn(initialScale = 0.985f, animationSpec = tween(200, easing = FastOutSlowInEasing))
            },
            exitTransition = {
                fadeOut(animationSpec = tween(160, easing = FastOutSlowInEasing))
            },
            popEnterTransition = {
                fadeIn(animationSpec = tween(180, easing = FastOutSlowInEasing))
            },
            popExitTransition = {
                fadeOut(animationSpec = tween(160, easing = FastOutSlowInEasing))
            }
        ) {
            composable<SplashRoute>(
                exitTransition = {
                    fadeOut(animationSpec = tween(220, easing = FastOutSlowInEasing)) +
                        scaleOut(targetScale = 1.035f, animationSpec = tween(220, easing = FastOutSlowInEasing))
                }
            ) {
                SplashIntroScreen(
                    destination = splashDest,
                    onNavigateToLogin = {
                        navController.navigate(LoginRoute) {
                            popUpTo<SplashRoute> { inclusive = true }
                            launchSingleTop = true
                        }
                    },
                    onNavigateToDashboard = {
                        navController.navigate(DashboardRoute) {
                            popUpTo<SplashRoute> { inclusive = true }
                            launchSingleTop = true
                        }
                    }
                )
            }

            composable<LoginRoute>(
                enterTransition = {
                    fadeIn(animationSpec = tween(240, easing = FastOutSlowInEasing)) +
                        scaleIn(initialScale = 0.965f, animationSpec = tween(240, easing = FastOutSlowInEasing))
                }
            ) {
                LoginScreen(
                    savedCredentials = settings.credentials,
                    authState = authState,
                    selectedLanguage = settings.appLanguage,
                    virtualMac = localVirtualMac,
                    googleUserEmail = currentGoogleUser?.email,
                    isGoogleSignInLoading = isGoogleSignInLoading,
                    onGoogleSignInClick = {
                        if (!isGoogleSignInLoading) {
                            isGoogleSignInLoading = true
                            onGoogleSignInClicked(
                                context = activityContext,
                                credentialManager = credentialManager,
                                onAuthSuccess = {
                                    isGoogleSignInLoading = false
                                    mainViewModel.onGoogleUserAuthenticated()
                                },
                                onAuthError = { msg ->
                                    isGoogleSignInLoading = false
                                    googleSignInError = msg
                                },
                                scope = authScope,
                                onAuthCancelled = {
                                    isGoogleSignInLoading = false
                                }
                            )
                        }
                    },
                    onLanguageChange = { mainViewModel.setAppLanguage(it) },
                    onHostUrlChange = { mainViewModel.updateHostUrl(it) },
                    onLoginClick = { profile, host, user, pass ->
                        mainViewModel.login(profile, host, user, pass)
                    },
                    onLoginSuccess = {
                        mainViewModel.resetAuthState()
                        navController.navigate(DashboardRoute) {
                            popUpTo<LoginRoute> { inclusive = true }
                        }
                    },
                    onClearError = { mainViewModel.resetAuthState() }
                )
            }

        composable<DashboardRoute>(
            enterTransition = {
                fadeIn(animationSpec = tween(240, easing = FastOutSlowInEasing)) +
                    scaleIn(initialScale = 0.965f, animationSpec = tween(240, easing = FastOutSlowInEasing))
            }
        ) {
            val dashboardContext = LocalContext.current
            LaunchedEffect(Unit) {
                androidx.compose.runtime.withFrameNanos { }
                container.prewarmLivePlayerIfIdle(dashboardContext)
            }

            LaunchedEffect(settings.isLoggedIn, liveCount, vodCount, seriesCount) {
                if (settings.isLoggedIn && liveCount == 0 && vodCount == 0 && seriesCount == 0) {
                    mainViewModel.ensureInitialContentSynced(refreshErrorText)
                }
            }

            LaunchedEffect(settings.githubUpdateRepo) {
                mainViewModel.autoCheckAppUpdateIfConfigured()
            }

            LaunchedEffect(settings.isLoggedIn, settings.autoPlayLastChannel, settings.lastChannelId) {
                if (!autoPlayedOnce &&
                    settings.isLoggedIn &&
                    settings.autoPlayLastChannel &&
                    settings.lastChannelId.isNotBlank() &&
                    settings.lastChannelName.isNotBlank()
                ) {
                    autoPlayedOnce = true
                    navController.navigate(
                        PlayerRoute(
                            contentType = MediaContentType.LIVE,
                            streamId = settings.lastChannelId,
                            title = settings.lastChannelName,
                            icon = settings.lastChannelIcon
                        )
                    )
                }
            }

            DashboardScreen(
                settings = settings,
                liveCount = liveCount,
                vodCount = vodCount,
                seriesCount = seriesCount,
                favoritesCount = favorites.size,
                historyCount = watchHistory.size,
                isRefreshing = isRefreshing,
                refreshMessage = refreshMessage,
                onConsumeRefreshMessage = { mainViewModel.consumeRefreshMessage() },
                onOpenCatalog = { type ->
                    mainViewModel.preparePlaybackAfterIdle()
                    if (type == MediaContentType.LIVE) {
                        val ch = preferredLiveChannel
                        navController.navigate(
                            PlayerRoute(
                                contentType = MediaContentType.LIVE,
                                streamId = ch?.id ?: "",
                                title = ch?.name ?: "",
                                icon = ch?.icon ?: "",
                                categoryId = ch?.categoryId ?: "",
                                containerExtension = ch?.containerExtension ?: "",
                                directSource = ch?.directSource ?: "",
                                initialShowChannels = true
                            )
                        )
                    } else {
                        navController.navigate(CatalogRoute(contentType = type))
                    }
                },
                onOpenFavorites = {
                    mainViewModel.preparePlaybackAfterIdle()
                    navController.navigate(FavoritesRoute)
                },
                onOpenAccount = {
                    navController.navigate(AccountRoute)
                },
                onOpenSettings = {
                    navController.navigate(SettingsRoute)
                },
                onRefreshClick = {
                    mainViewModel.refreshContent(refreshSuccessText, refreshErrorText)
                },
                onResumeLastChannel = {
                    mainViewModel.preparePlaybackAfterIdle()
                    val ch = preferredLiveChannel
                    if (ch != null) {
                        navController.navigate(
                            PlayerRoute(
                                contentType = MediaContentType.LIVE,
                                streamId = ch.id,
                                title = ch.name,
                                icon = ch.icon,
                                categoryId = ch.categoryId,
                                containerExtension = ch.containerExtension,
                                directSource = ch.directSource
                            )
                        )
                    } else if (settings.lastChannelId.isNotBlank()) {
                        navController.navigate(
                            PlayerRoute(
                                contentType = MediaContentType.LIVE,
                                streamId = settings.lastChannelId,
                                title = settings.lastChannelName,
                                icon = settings.lastChannelIcon
                            )
                        )
                    }
                },
                onLogoutConfirm = {
                    mainViewModel.logout {
                        navController.navigate(LoginRoute) {
                            popUpTo(0) { inclusive = true }
                        }
                    }
                },
                onExitApp = {
                    container.releaseLivePlayer()
                    NetworkModule.resetConnectionsAndCookies()
                    dashboardContext.findActivity()?.finishAndRemoveTask()
                },
                updateState = updateUiState,
                onDownloadUpdate = { update ->
                    mainViewModel.downloadAndInstallUpdate(dashboardContext, update)
                },
                onRetryInstallUpdate = {
                    mainViewModel.retryLaunchInstaller(dashboardContext)
                },
                onDismissUpdatePrompt = {
                    mainViewModel.dismissUpdatePrompt()
                }
            )
        }

        composable<CatalogRoute> { entry ->
            val route = entry.toRoute<CatalogRoute>()
            val catalogVm: CatalogViewModel = viewModel(
                factory = CatalogViewModel.Factory(container.iptvRepository, route.contentType)
            )
            val uiState by catalogVm.uiState.collectAsStateWithLifecycle()

            CatalogScreen(
                contentType = route.contentType,
                uiState = uiState,
                onBack = safePopBackStack,
                onSelectCategory = { id, obj -> catalogVm.selectCategory(id, obj) },
                onVerifyPin = { pin -> catalogVm.verifyPinAndUnlock(pin) },
                onDismissPinDialog = { catalogVm.dismissPinDialog() },
                onSearchChange = { catalogVm.updateSearchQuery(it) },
                onSortChange = { catalogVm.updateSortOrder(it) },
                onToggleFavorite = { catalogVm.toggleFavorite(it) },
                onLoadMore = { catalogVm.loadMoreItems() },
                onRequestPosterFallback = { catalogVm.requestPosterFallback(it) },
                onRequestPosterFallbackWithUrl = { item, failedUrl ->
                    catalogVm.requestPosterFallback(item, failedUrl)
                },
                onRequestPosterFallbackSuspend = { item, failedUrl ->
                    catalogVm.enrichMissingPosterSuspend(item, failedUrl)
                },
                onItemClick = { item ->
                    val canNavigate = navController.currentBackStackEntry
                        ?.lifecycle?.currentState?.isAtLeast(Lifecycle.State.RESUMED) == true
                    if (!canNavigate) return@CatalogScreen
                    when (item.type) {
                        MediaContentType.LIVE -> {
                            navController.navigate(
                                PlayerRoute(
                                    contentType = MediaContentType.LIVE,
                                    streamId = item.id,
                                    title = item.name,
                                    icon = item.icon,
                                    categoryId = item.categoryId,
                                    containerExtension = item.containerExtension,
                                    directSource = item.directSource
                                )
                            ) {
                                launchSingleTop = true
                            }
                        }
                        MediaContentType.VOD -> {
                            navController.navigate(
                                MovieDetailRoute(
                                    vodId = item.id,
                                    name = item.name,
                                    icon = item.icon,
                                    categoryId = item.categoryId,
                                    containerExtension = item.containerExtension,
                                    directSource = item.directSource,
                                    rating = item.rating
                                )
                            ) {
                                launchSingleTop = true
                            }
                        }
                        MediaContentType.SERIES -> {
                            navController.navigate(
                                SeriesDetailRoute(
                                    seriesId = item.id,
                                    name = item.name,
                                    icon = item.icon,
                                    categoryId = item.categoryId,
                                    rating = item.rating
                                )
                            ) {
                                launchSingleTop = true
                            }
                        }
                    }
                }
            )
        }

        composable<MovieDetailRoute> { entry ->
            val route = entry.toRoute<MovieDetailRoute>()
            val vm: MovieDetailViewModel = viewModel(
                factory = MovieDetailViewModel.Factory(
                    repository = container.iptvRepository,
                    vodId = route.vodId,
                    fallbackName = route.name,
                    fallbackIcon = route.icon,
                    categoryId = route.categoryId,
                    containerExtension = route.containerExtension,
                    directSource = route.directSource,
                    rating = route.rating
                )
            )
            val detail by vm.detail.collectAsStateWithLifecycle()
            val isLoading by vm.isLoading.collectAsStateWithLifecycle()
            val isFavorite by vm.isFavorite.collectAsStateWithLifecycle()
            val savedPositionMs by vm.savedPositionMs.collectAsStateWithLifecycle()
            val castPhotos by vm.castPhotos.collectAsStateWithLifecycle()

            MovieDetailScreen(
                detail = detail,
                isLoading = isLoading,
                isFavorite = isFavorite,
                savedPositionMs = savedPositionMs,
                castPhotos = castPhotos,
                onBack = safePopBackStack,
                onToggleFavorite = { vm.toggleFavorite() },
                onPlay = {
                    navController.navigate(
                        PlayerRoute(
                            contentType = MediaContentType.VOD,
                            streamId = detail.vodId,
                            title = detail.name,
                            icon = detail.cover,
                            categoryId = route.categoryId,
                            containerExtension = detail.containerExtension,
                            directSource = detail.directSource
                        )
                    )
                }
            )
        }

        composable<SeriesDetailRoute> { entry ->
            val route = entry.toRoute<SeriesDetailRoute>()
            val vm: SeriesDetailViewModel = viewModel(
                factory = SeriesDetailViewModel.Factory(
                    repository = container.iptvRepository,
                    seriesId = route.seriesId,
                    fallbackName = route.name,
                    fallbackIcon = route.icon,
                    categoryId = route.categoryId,
                    rating = route.rating
                )
            )
            val detail by vm.detail.collectAsStateWithLifecycle()
            val isLoading by vm.isLoading.collectAsStateWithLifecycle()
            val selectedSeason by vm.selectedSeason.collectAsStateWithLifecycle()
            val isFavorite by vm.isFavorite.collectAsStateWithLifecycle()
            val episodeProgress by vm.episodeProgressMap.collectAsStateWithLifecycle()

            SeriesDetailScreen(
                detail = detail,
                isLoading = isLoading,
                selectedSeason = selectedSeason,
                isFavorite = isFavorite,
                episodeProgressMap = episodeProgress,
                onBack = safePopBackStack,
                onSelectSeason = { vm.selectSeason(it) },
                onToggleFavorite = { vm.toggleFavorite() },
                onPlayEpisode = { ep ->
                    navController.navigate(
                        PlayerRoute(
                            contentType = MediaContentType.SERIES,
                            streamId = ep.id,
                            title = "${detail.name} - ${ep.title}",
                            icon = ep.cover.ifBlank { detail.cover },
                            categoryId = route.categoryId,
                            containerExtension = ep.containerExtension,
                            directSource = ep.directSource,
                            seriesId = detail.seriesId,
                            seasonNum = ep.seasonNum,
                            episodeNum = ep.episodeNum
                        )
                    )
                }
            )
        }

        composable<FavoritesRoute> {
            FavoritesScreen(
                favorites = favorites,
                watchHistory = watchHistory,
                onBack = safePopBackStack,
                onFavoriteClick = { item ->
                    val canNavigate = navController.currentBackStackEntry
                        ?.lifecycle?.currentState?.isAtLeast(Lifecycle.State.RESUMED) == true
                    if (!canNavigate) return@FavoritesScreen
                    when (item.type) {
                        MediaContentType.LIVE -> navController.navigate(
                            PlayerRoute(
                                contentType = MediaContentType.LIVE,
                                streamId = item.id,
                                title = item.name,
                                icon = item.icon,
                                categoryId = item.categoryId,
                                containerExtension = item.containerExtension,
                                directSource = item.directSource
                            )
                        ) {
                            launchSingleTop = true
                        }
                        MediaContentType.VOD -> navController.navigate(
                            MovieDetailRoute(
                                vodId = item.id,
                                name = item.name,
                                icon = item.icon,
                                categoryId = item.categoryId,
                                containerExtension = item.containerExtension,
                                directSource = item.directSource,
                                rating = item.rating
                            )
                        ) {
                            launchSingleTop = true
                        }
                        MediaContentType.SERIES -> navController.navigate(
                            SeriesDetailRoute(
                                seriesId = item.id,
                                name = item.name,
                                icon = item.icon,
                                categoryId = item.categoryId,
                                rating = item.rating
                            )
                        ) {
                            launchSingleTop = true
                        }
                    }
                },
                onToggleFavorite = { mainViewModel.toggleFavorite(it) },
                onHistoryClick = { hist ->
                    navController.navigate(
                        PlayerRoute(
                            contentType = hist.type,
                            streamId = hist.id,
                            title = hist.name,
                            icon = hist.icon,
                            containerExtension = hist.containerExtension,
                            directSource = hist.directSource,
                            seriesId = hist.seriesId,
                            seasonNum = hist.seasonNum,
                            episodeNum = hist.episodeNum
                        )
                    )
                },
                onRemoveHistory = { mainViewModel.removeWatchHistory(it) }
            )
        }

        composable<AccountRoute> {
            key(sessionUidKey) {
                AccountScreen(
                    settings = settings,
                    virtualMac = localVirtualMac,
                    googleUserEmail = currentGoogleUser?.email,
                    onBack = safePopBackStack
                )
            }
        }

        composable<SettingsRoute> {
            key(sessionUidKey) {
                SettingsScreen(
                    settings = settings,
                    liveCategories = liveCategories,
                    isRefreshing = isRefreshing,
                    isAdminUser = isAdminUser,
                    boundDevices = adminBindings,
                    onAdminUnbindByUsername = { targetUser, onResult ->
                        mainViewModel.releaseDeviceBindingByUsername(targetUser, onResult)
                    },
                    onAdminUnbindById = { bindingId, onResult ->
                        mainViewModel.releaseDeviceBindingById(bindingId, onResult)
                    },
                    onBack = safePopBackStack,
                    onLanguageChange = { mainViewModel.setAppLanguage(it) },
                    onStreamFormatChange = { mainViewModel.setStreamFormat(it) },
                    onTimeFormat24hChange = { mainViewModel.setTimeFormat24h(it) },
                    onAutoPlayLastChange = { mainViewModel.setAutoPlayLastChannel(it) },
                    onParentalEnabledChange = { mainViewModel.setParentalEnabled(it) },
                    onParentalPinChange = { mainViewModel.setParentalPin(it) },
                    onToggleCategoryLock = { mainViewModel.toggleCategoryLock(it) },
                    onOpenBouquets = { navController.navigate(BouquetsRoute) },
                    onUpdateHostUrl = { newHost ->
                        mainViewModel.updateHostAndRefresh(newHost, refreshSuccessText, refreshErrorText)
                    },
                    onStarOverlayAlphaChange = { mainViewModel.setStarCardOverlayAlpha(it) },
                    onStarOverlayColorChange = { mainViewModel.setStarCardOverlayColor(it) },
                    refreshMessage = refreshMessage,
                    onConsumeRefreshMessage = { mainViewModel.consumeRefreshMessage() },
                    onClearCacheRefresh = {
                        mainViewModel.clearCacheAndRefresh(refreshSuccessText, refreshErrorText)
                    },
                    onLogoutConfirm = {
                        mainViewModel.logout {
                            navController.navigate(LoginRoute) {
                                popUpTo(0) { inclusive = true }
                            }
                        }
                    },
                    updateState = updateUiState,
                    onCheckForUpdate = { repo ->
                        mainViewModel.saveAndCheckForAppUpdate(repo)
                    },
                    onDownloadUpdate = { update ->
                        mainViewModel.downloadAndInstallUpdate(activityContext, update)
                    },
                    onRetryInstallUpdate = {
                        mainViewModel.retryLaunchInstaller(activityContext)
                    }
                )
            }
        }

        composable<BouquetsRoute> {
            LaunchedEffect(Unit) {
                mainViewModel.ensureLiveSynced()
            }
            BouquetsScreen(
                categories = liveCategories,
                hiddenCategoryIds = hiddenLiveIds,
                onBack = { navController.popBackStack() },
                onToggleBouquet = { categoryId, enabled ->
                    mainViewModel.setBouquetEnabled(categoryId, enabled)
                }
            )
        }

        composable<PlayerRoute> { entry ->
            val route = entry.toRoute<PlayerRoute>()
            val playerVm: PlayerViewModel = viewModel(
                factory = PlayerViewModel.Factory(
                    repository = container.iptvRepository,
                    contentType = route.contentType,
                    streamId = route.streamId,
                    title = route.title,
                    icon = route.icon,
                    categoryId = route.categoryId,
                    containerExtension = route.containerExtension,
                    directSource = route.directSource,
                    seriesId = route.seriesId,
                    seasonNum = route.seasonNum,
                    episodeNum = route.episodeNum
                )
            )
            val activeMedia by playerVm.activeMedia.collectAsStateWithLifecycle()
            val epgPrograms by playerVm.epgPrograms.collectAsStateWithLifecycle()
            val liveChannels by playerVm.filteredLiveChannels.collectAsStateWithLifecycle()
            val playerLiveCategories by playerVm.liveCategories.collectAsStateWithLifecycle()
            val playerHiddenLiveIds by playerVm.hiddenLiveCategoryIds.collectAsStateWithLifecycle()
            val selectedPackageId by playerVm.selectedPackageId.collectAsStateWithLifecycle()
            val liveSearchQuery by playerVm.liveSearchQuery.collectAsStateWithLifecycle()
            val resumePromptPos by playerVm.resumePromptPositionMs.collectAsStateWithLifecycle()
            val nextEpisode by playerVm.nextEpisode.collectAsStateWithLifecycle()
            val playbackReloadNonce by playerVm.playbackReloadNonce.collectAsStateWithLifecycle()

            PlayerScreen(
                activeMedia = activeMedia,
                epgPrograms = epgPrograms,
                liveChannels = liveChannels,
                liveCategories = playerLiveCategories,
                hiddenPackageIds = playerHiddenLiveIds,
                selectedPackageId = selectedPackageId,
                liveSearchQuery = liveSearchQuery,
                initialShowChannels = route.initialShowChannels,
                resumePromptPositionMs = resumePromptPos,
                nextEpisode = nextEpisode,
                playbackReloadNonce = playbackReloadNonce,
                onBack = { navController.popBackStack() },
                onSwitchChannel = { playerVm.switchLiveChannel(it) },
                onSelectPackage = { playerVm.selectPackage(it) },
                onLiveSearchChange = { playerVm.updateLiveSearchQuery(it) },
                onPlayNextEpisode = { playerVm.playNextEpisode() },
                onDismissResumePrompt = { playerVm.dismissResumePrompt() },
                onSaveProgress = { pos, dur -> playerVm.saveProgress(pos, dur) },
                onRecoverSession = { playerVm.recoverSessionAndReload() }
            )
        }
        }
    }
}
