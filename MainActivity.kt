package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LiveTv
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Subscriptions
import androidx.compose.material.icons.outlined.AddCircleOutline
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.LiveTv
import androidx.compose.material.icons.outlined.Movie
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Subscriptions
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.data.PreferencesManager
import com.example.data.SammyContentRepository
import com.example.data.SammyUserRepository
import com.example.data.authStateFlow
import com.example.data.model.CatalogMedia
import com.example.data.model.EpisodeItem
import com.example.data.model.LiveStream
import com.example.data.model.UiState
import com.example.data.model.Video
import com.example.data.signOut
import com.example.ui.components.PulsingLiveDot
import com.example.ui.components.SammyBrandHeader
import com.example.ui.screens.AdminDashboardScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.CatalogDetailPlayerScreen
import com.example.ui.screens.CreatorStudioScreen
import com.example.ui.screens.ExploreScreen
import com.example.ui.screens.GoLiveStudioScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LiveHubScreen
import com.example.ui.screens.LiveViewerScreen
import com.example.ui.screens.MoviesScreen
import com.example.ui.screens.NotificationsScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.SubscriptionsScreen
import com.example.ui.screens.UploadScreen
import com.example.ui.screens.VideoPlayerScreen
import com.example.ui.theme.SammyBlack
import com.example.ui.theme.SammyRed
import com.example.ui.theme.SammyRedContainer
import com.example.ui.theme.SammyStreamTheme
import com.example.ui.theme.SammySurface
import com.example.ui.theme.SammyTextSecondary
import com.example.ui.theme.SammyWhite
import com.example.ui.viewmodel.SammyViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

object Routes {
    const val HOME = "home"
    const val EXPLORE = "explore"
    const val MOVIES = "movies"
    const val LIVE = "live"
    const val UPLOAD = "upload"
    const val SUBSCRIPTIONS = "subscriptions"
    const val PROFILE = "profile"

    const val VIDEO_PLAYER = "video_player"
    const val CATALOG_PLAYER = "catalog_player"
    const val GO_LIVE = "go_live"
    const val LIVE_VIEWER = "live_viewer"
    const val CREATOR_STUDIO = "creator_studio"
    const val ADMIN_DASHBOARD = "admin_dashboard"
    const val NOTIFICATIONS = "notifications"
}

private data class NavItem(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val isLiveBadge: Boolean = false
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SammyStreamTheme {
                AppContent()
            }
        }
    }
}

@Composable
fun AppContent() {
    val auth = Firebase.auth
    val currentUser by auth.authStateFlow().collectAsStateWithLifecycle(initialValue = auth.currentUser)
    val user = currentUser

    if (user == null) {
        AuthScreen(onAuthSuccess = {})
    } else {
        key(user.uid) {
            val viewModel: SammyViewModel = viewModel(
                key = user.uid,
                factory = viewModelFactory {
                    initializer {
                        val app = checkNotNull(this[APPLICATION_KEY])
                        val databaseId = app.getString(R.string.firestore_database_id)
                        val db = FirebaseFirestore.getInstance(databaseId)
                        SammyViewModel(
                            userRepo = SammyUserRepository(db),
                            contentRepo = SammyContentRepository(db),
                            prefsManager = PreferencesManager(app),
                            currentUserId = user.uid
                        )
                    }
                }
            )
            SammyMainShell(viewModel = viewModel)
        }
    }
}

@Composable
fun SammyMainShell(viewModel: SammyViewModel) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember { CredentialManager.create(context) }
    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }

    val myChannel by viewModel.myChannel.collectAsStateWithLifecycle()
    val userPrivate by viewModel.userPrivate.collectAsStateWithLifecycle()
    val activeChannels by viewModel.activeChannels.collectAsStateWithLifecycle()
    val subscriptions by viewModel.subscriptions.collectAsStateWithLifecycle()
    val watchlist by viewModel.watchlist.collectAsStateWithLifecycle()
    val watchHistory by viewModel.watchHistory.collectAsStateWithLifecycle()
    val playlists by viewModel.playlists.collectAsStateWithLifecycle()
    val notifications by viewModel.notifications.collectAsStateWithLifecycle()
    val videosState by viewModel.publishedVideosState.collectAsStateWithLifecycle()
    val recommendedVideos by viewModel.recommendedVideos.collectAsStateWithLifecycle()
    val myVideos by viewModel.myVideos.collectAsStateWithLifecycle()
    val liveStreamsState by viewModel.liveStreamsState.collectAsStateWithLifecycle()
    val fullCatalog by viewModel.fullCatalog.collectAsStateWithLifecycle()
    val categories by viewModel.categories.collectAsStateWithLifecycle()
    val activeComments by viewModel.activeComments.collectAsStateWithLifecycle()
    val activeLiveChat by viewModel.activeLiveChat.collectAsStateWithLifecycle()
    val adminReports by viewModel.adminReports.collectAsStateWithLifecycle()
    val prefs by viewModel.globalPrefs.collectAsStateWithLifecycle()
    val isAdmin by viewModel.isAdmin.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val selectedCategory by viewModel.selectedCategory.collectAsStateWithLifecycle()
    val likedVideoIds by viewModel.likedVideoIds.collectAsStateWithLifecycle()
    val dislikedVideoIds by viewModel.dislikedVideoIds.collectAsStateWithLifecycle()
    val actionMessage by viewModel.actionMessage.collectAsStateWithLifecycle()

    var selectedVideo by remember { mutableStateOf<Video?>(null) }
    var selectedCatalog by remember { mutableStateOf<CatalogMedia?>(null) }
    var selectedEpisode by remember { mutableStateOf<EpisodeItem?>(null) }
    var selectedStream by remember { mutableStateOf<LiveStream?>(null) }

    LaunchedEffect(actionMessage) {
        actionMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearMessage()
        }
    }

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route ?: Routes.HOME

    val topLevelNavItems = remember {
        listOf(
            NavItem(Routes.HOME, "Home", Icons.Filled.Home, Icons.Outlined.Home),
            NavItem(Routes.EXPLORE, "Explore", Icons.Filled.Explore, Icons.Outlined.Explore),
            NavItem(Routes.MOVIES, "Movies", Icons.Filled.Movie, Icons.Outlined.Movie),
            NavItem(Routes.LIVE, "LIVE", Icons.Filled.LiveTv, Icons.Outlined.LiveTv, isLiveBadge = true),
            NavItem(Routes.UPLOAD, "Upload", Icons.Filled.AddCircle, Icons.Outlined.AddCircleOutline),
            NavItem(Routes.SUBSCRIPTIONS, "Subs", Icons.Filled.Subscriptions, Icons.Outlined.Subscriptions),
            NavItem(Routes.PROFILE, "Profile", Icons.Filled.Person, Icons.Outlined.Person)
        )
    }

    val phoneBottomNavItems = remember {
        listOf(
            NavItem(Routes.HOME, "Home", Icons.Filled.Home, Icons.Outlined.Home),
            NavItem(Routes.EXPLORE, "Explore", Icons.Filled.Explore, Icons.Outlined.Explore),
            NavItem(Routes.LIVE, "LIVE", Icons.Filled.LiveTv, Icons.Outlined.LiveTv, isLiveBadge = true),
            NavItem(Routes.MOVIES, "Movies", Icons.Filled.Movie, Icons.Outlined.Movie),
            NavItem(Routes.PROFILE, "Profile", Icons.Filled.Person, Icons.Outlined.Person)
        )
    }

    fun navigateTopLevel(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    fun openVideo(video: Video) {
        selectedVideo = video
        viewModel.setActiveVideo(video.id)
        navController.navigate(Routes.VIDEO_PLAYER)
    }

    fun openCatalog(media: CatalogMedia, episode: EpisodeItem? = null) {
        selectedCatalog = media
        selectedEpisode = episode ?: media.episodes.firstOrNull()
        navController.navigate(Routes.CATALOG_PLAYER)
    }

    fun openLiveStream(stream: LiveStream) {
        selectedStream = stream
        viewModel.setActiveStream(stream.id)
        navController.navigate(Routes.LIVE_VIEWER)
    }

    val showChrome = currentRoute in setOf(
        Routes.HOME, Routes.EXPLORE, Routes.MOVIES, Routes.LIVE,
        Routes.UPLOAD, Routes.SUBSCRIPTIONS, Routes.PROFILE
    )

    val unreadCount = notifications.count { !it.readFlag }
    val allStreams = (liveStreamsState as? UiState.Success)?.data ?: emptyList()
    val myCurrentActiveStream = allStreams.firstOrNull {
        it.creatorId == viewModel.currentUserId && it.status == "live"
    }
    LaunchedEffect(myCurrentActiveStream?.id) {
        if (currentRoute == Routes.GO_LIVE && myCurrentActiveStream != null) {
            viewModel.setActiveStream(myCurrentActiveStream.id)
        }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(SammyBlack)
    ) {
        val isWideScreen = maxWidth >= 600.dp

        Row(modifier = Modifier.fillMaxSize()) {
            if (isWideScreen && showChrome) {
                NavigationRail(
                    containerColor = SammySurface,
                    modifier = Modifier.statusBarsPadding().navigationBarsPadding()
                ) {
                    topLevelNavItems.forEach { item ->
                        val selected = currentRoute == item.route
                        NavigationRailItem(
                            selected = selected,
                            onClick = { navigateTopLevel(item.route) },
                            icon = {
                                BadgedBox(
                                    badge = { if (item.isLiveBadge) PulsingLiveDot() }
                                ) {
                                    Icon(
                                        imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                        contentDescription = item.label
                                    )
                                }
                            },
                            label = {
                                Text(
                                    text = item.label,
                                    color = if (item.isLiveBadge && selected) SammyRed else SammyWhite,
                                    fontWeight = if (item.isLiveBadge) FontWeight.Bold else FontWeight.Medium
                                )
                            },
                            colors = NavigationRailItemDefaults.colors(
                                selectedIconColor = SammyRed,
                                indicatorColor = SammyRedContainer,
                                unselectedIconColor = SammyTextSecondary
                            )
                        )
                    }
                }
            }

            Scaffold(
                modifier = Modifier.weight(1f).fillMaxSize(),
                containerColor = SammyBlack,
                contentWindowInsets = WindowInsets(0, 0, 0, 0),
                snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                topBar = {
                    if (showChrome) {
                        SammyBrandHeader(
                            unreadNotifications = unreadCount,
                            avatarUrl = myChannel?.avatarUrl ?: "",
                            onSearchClick = { navigateTopLevel(Routes.EXPLORE) },
                            onUploadClick = { navigateTopLevel(Routes.UPLOAD) },
                            onSubscriptionsClick = { navigateTopLevel(Routes.SUBSCRIPTIONS) },
                            onNotificationsClick = { navController.navigate(Routes.NOTIFICATIONS) },
                            onProfileClick = { navigateTopLevel(Routes.PROFILE) }
                        )
                    }
                },
                bottomBar = {
                    if (!isWideScreen && showChrome) {
                        NavigationBar(
                            containerColor = SammySurface
                        ) {
                            phoneBottomNavItems.forEach { item ->
                                val selected = currentRoute == item.route
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { navigateTopLevel(item.route) },
                                    icon = {
                                        BadgedBox(
                                            badge = { if (item.isLiveBadge) PulsingLiveDot() }
                                        ) {
                                            Icon(
                                                imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                                contentDescription = item.label
                                            )
                                        }
                                    },
                                    label = {
                                        Text(
                                            text = item.label,
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = if (item.isLiveBadge || selected) FontWeight.Bold else FontWeight.Normal,
                                            color = if (item.isLiveBadge) SammyRed else if (selected) SammyWhite else SammyTextSecondary
                                        )
                                    },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = SammyRed,
                                        indicatorColor = SammyRedContainer,
                                        unselectedIconColor = if (item.isLiveBadge) SammyRed else SammyTextSecondary
                                    ),
                                    modifier = Modifier.testTag("nav_${item.route}")
                                )
                            }
                        }
                    }
                }
            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .let { mod ->
                            if (!showChrome) mod.statusBarsPadding().navigationBarsPadding() else mod
                        }
                ) {
                    NavHost(
                        navController = navController,
                        startDestination = Routes.HOME
                    ) {
                        composable(Routes.HOME) {
                            HomeScreen(
                                catalog = fullCatalog,
                                recommendedVideos = recommendedVideos,
                                videosState = videosState,
                                liveStreamsState = liveStreamsState,
                                channels = activeChannels,
                                subscriptions = subscriptions,
                                watchHistory = watchHistory,
                                watchlist = watchlist,
                                prefs = prefs,
                                onSearchClick = { navigateTopLevel(Routes.EXPLORE) },
                                onOpenCatalogItem = { openCatalog(it) },
                                onPlayCatalogItem = { openCatalog(it) },
                                onToggleWatchlist = { media ->
                                    viewModel.toggleWatchlist(media.id, media.mediaType, media.title, media.posterUrl)
                                },
                                onOpenVideo = { openVideo(it) },
                                onOpenLiveStream = { openLiveStream(it) },
                                onGoLiveClick = { navController.navigate(Routes.GO_LIVE) },
                                onToggleSubscribe = { viewModel.toggleSubscribe(it) },
                                onUploadClick = { navigateTopLevel(Routes.UPLOAD) },
                                onSeeAllMovies = { navigateTopLevel(Routes.MOVIES) },
                                onSeeAllLive = { navigateTopLevel(Routes.LIVE) }
                            )
                        }

                        composable(Routes.EXPLORE) {
                            ExploreScreen(
                                searchQuery = searchQuery,
                                selectedCategory = selectedCategory,
                                categories = categories,
                                videosState = videosState,
                                catalog = fullCatalog,
                                channels = activeChannels,
                                prefs = prefs,
                                onSearchChange = viewModel::setSearchQuery,
                                onCategoryChange = viewModel::setSelectedCategory,
                                onRegionChange = { region ->
                                    viewModel.updateGlobalPrefs(
                                        userPrivate?.phone ?: "",
                                        prefs.language,
                                        prefs.currency,
                                        prefs.timezone,
                                        region,
                                        prefs.quality,
                                        prefs.subtitlesEnabled
                                    )
                                },
                                onOpenVideo = { openVideo(it) },
                                onOpenCatalog = { openCatalog(it) }
                            )
                        }

                        composable(Routes.MOVIES) {
                            MoviesScreen(
                                catalog = fullCatalog,
                                watchlist = watchlist,
                                onOpenCatalog = { openCatalog(it) },
                                onPlayCatalog = { openCatalog(it) },
                                onToggleWatchlist = { media ->
                                    viewModel.toggleWatchlist(media.id, media.mediaType, media.title, media.posterUrl)
                                }
                            )
                        }

                        composable(Routes.LIVE) {
                            LiveHubScreen(
                                liveStreamsState = liveStreamsState,
                                onOpenStream = { openLiveStream(it) },
                                onGoLiveClick = { navController.navigate(Routes.GO_LIVE) }
                            )
                        }

                        composable(Routes.UPLOAD) {
                            UploadScreen(
                                categories = categories,
                                onPublish = { title, desc, cat, tags, country, lang, vUrl, tUrl, dur, shortFmt, vis ->
                                    viewModel.publishVideo(
                                        title, desc, cat, tags, country, lang, vUrl, tUrl, dur, shortFmt, vis
                                    ) {
                                        navigateTopLevel(Routes.HOME)
                                    }
                                }
                            )
                        }

                        composable(Routes.SUBSCRIPTIONS) {
                            SubscriptionsScreen(
                                subscriptions = subscriptions,
                                videosState = videosState,
                                liveStreamsState = liveStreamsState,
                                playlists = playlists,
                                watchHistory = watchHistory,
                                prefs = prefs,
                                onOpenVideo = { openVideo(it) },
                                onOpenLiveStream = { openLiveStream(it) },
                                onCreatePlaylist = { title, desc -> viewModel.createPlaylist(title, desc) },
                                onExploreCreators = { navigateTopLevel(Routes.EXPLORE) }
                            )
                        }

                        composable(Routes.PROFILE) {
                            ProfileScreen(
                                channel = myChannel,
                                userPrivate = userPrivate,
                                notifications = notifications,
                                prefs = prefs,
                                isAdmin = isAdmin,
                                onOpenCreatorStudio = { navController.navigate(Routes.CREATOR_STUDIO) },
                                onOpenAdminDashboard = { navController.navigate(Routes.ADMIN_DASHBOARD) },
                                onOpenNotifications = { navController.navigate(Routes.NOTIFICATIONS) },
                                onUpdateProfile = viewModel::updateChannelProfile,
                                onUpdateGlobalPrefs = viewModel::updateGlobalPrefs,
                                onDeleteAccountData = {
                                    viewModel.deleteAccountData {
                                        signOut(credentialManager, scope)
                                    }
                                },
                                onSignOut = {
                                    signOut(credentialManager, scope)
                                }
                            )
                        }

                        composable(Routes.VIDEO_PLAYER) {
                            val liveVideo = ((videosState as? UiState.Success)?.data ?: emptyList())
                                .find { it.id == selectedVideo?.id } ?: selectedVideo
                            if (liveVideo != null) {
                                VideoPlayerScreen(
                                    video = liveVideo,
                                    currentUserId = viewModel.currentUserId,
                                    channels = activeChannels,
                                    subscriptions = subscriptions,
                                    watchlist = watchlist,
                                    playlists = playlists,
                                    comments = activeComments,
                                    isLiked = liveVideo.id in likedVideoIds,
                                    isDisliked = liveVideo.id in dislikedVideoIds,
                                    prefs = prefs,
                                    onBack = { navController.popBackStack() },
                                    onRegisterView = { viewModel.registerVideoView(liveVideo.id) },
                                    onLike = { viewModel.toggleLikeVideo(liveVideo.id) },
                                    onDislike = { viewModel.toggleDislikeVideo(liveVideo.id) },
                                    onToggleSubscribe = { viewModel.toggleSubscribe(it) },
                                    onToggleWatchlist = {
                                        viewModel.toggleWatchlist(liveVideo.id, "video", liveVideo.title, liveVideo.thumbnailUrl)
                                    },
                                    onAddToPlaylist = { pl -> viewModel.addVideoToPlaylist(pl, liveVideo.id) },
                                    onCreatePlaylist = { t, d -> viewModel.createPlaylist(t, d, liveVideo.id) },
                                    onPostComment = { text, parentId -> viewModel.postComment(liveVideo.id, text, parentId) },
                                    onBlockUser = viewModel::blockUser,
                                    onReportVideo = { reason, details ->
                                        viewModel.submitReport("video", liveVideo.id, liveVideo.title, reason, details)
                                    },
                                    onQualityChange = { q ->
                                        viewModel.updateGlobalPrefs(
                                            userPrivate?.phone ?: "", prefs.language, prefs.currency,
                                            prefs.timezone, prefs.regionFilter, q, prefs.subtitlesEnabled
                                        )
                                    },
                                    onToggleSubtitles = {
                                        viewModel.updateGlobalPrefs(
                                            userPrivate?.phone ?: "", prefs.language, prefs.currency,
                                            prefs.timezone, prefs.regionFilter, prefs.quality, !prefs.subtitlesEnabled
                                        )
                                    },
                                    onProgressSample = { pos, dur ->
                                        viewModel.recordProgress(
                                            liveVideo.id, "video", liveVideo.title, liveVideo.thumbnailUrl, pos, dur
                                        )
                                    }
                                )
                            }
                        }

                        composable(Routes.CATALOG_PLAYER) {
                            val media = selectedCatalog
                            if (media != null) {
                                val savedPos = watchHistory.find { it.mediaId == media.id }?.progressMs ?: 0L
                                val isSaved = watchlist.any { it.mediaId == media.id }
                                CatalogDetailPlayerScreen(
                                    media = media,
                                    initialEpisode = selectedEpisode,
                                    initialPositionMs = savedPos,
                                    isSaved = isSaved,
                                    prefs = prefs,
                                    onBack = { navController.popBackStack() },
                                    onToggleWatchlist = {
                                        viewModel.toggleWatchlist(media.id, media.mediaType, media.title, media.posterUrl)
                                    },
                                    onQualityChange = { q ->
                                        viewModel.updateGlobalPrefs(
                                            userPrivate?.phone ?: "", prefs.language, prefs.currency,
                                            prefs.timezone, prefs.regionFilter, q, prefs.subtitlesEnabled
                                        )
                                    },
                                    onToggleSubtitles = {
                                        viewModel.updateGlobalPrefs(
                                            userPrivate?.phone ?: "", prefs.language, prefs.currency,
                                            prefs.timezone, prefs.regionFilter, prefs.quality, !prefs.subtitlesEnabled
                                        )
                                    },
                                    onProgressSample = { pos, dur, season, ep ->
                                        viewModel.recordProgress(
                                            media.id, media.mediaType, media.title, media.backdropUrl, pos, dur, season, ep
                                        )
                                    }
                                )
                            }
                        }

                        composable(Routes.GO_LIVE) {
                            GoLiveStudioScreen(
                                currentUserId = viewModel.currentUserId,
                                activeStream = myCurrentActiveStream,
                                liveChat = activeLiveChat,
                                categories = categories,
                                onBack = { navController.popBackStack() },
                                onStartOrSchedule = { title, desc, cat, country, url, scheduleOnly ->
                                    viewModel.startOrScheduleLiveStream(title, desc, cat, country, url, scheduleOnly) { streamId ->
                                        viewModel.setActiveStream(streamId)
                                        if (scheduleOnly) navController.popBackStack()
                                    }
                                },
                                onEndStream = { streamId ->
                                    viewModel.updateLiveStatus(streamId, "ended")
                                    navController.popBackStack()
                                },
                                onSendChat = { streamId, msg -> viewModel.sendLiveChat(streamId, msg, false) },
                                onBlockUser = viewModel::blockUser
                            )
                        }

                        composable(Routes.LIVE_VIEWER) {
                            val liveStream = allStreams.find { it.id == selectedStream?.id } ?: selectedStream
                            if (liveStream != null) {
                                LiveViewerScreen(
                                    stream = liveStream,
                                    currentUserId = viewModel.currentUserId,
                                    channels = activeChannels,
                                    subscriptions = subscriptions,
                                    liveChat = activeLiveChat,
                                    prefs = prefs,
                                    onBack = { navController.popBackStack() },
                                    onJoinLeave = { delta -> viewModel.joinOrLeaveLiveStream(liveStream.id, delta) },
                                    onSendChat = { msg, isReact -> viewModel.sendLiveChat(liveStream.id, msg, isReact) },
                                    onToggleSubscribe = { viewModel.toggleSubscribe(it) },
                                    onReportStream = { reason, details ->
                                        viewModel.submitReport("live_stream", liveStream.id, liveStream.title, reason, details)
                                    },
                                    onBlockUser = viewModel::blockUser
                                )
                            }
                        }

                        composable(Routes.CREATOR_STUDIO) {
                            val myStreams = allStreams.filter { it.creatorId == viewModel.currentUserId }
                            CreatorStudioScreen(
                                channel = myChannel,
                                myVideos = myVideos,
                                myStreams = myStreams,
                                prefs = prefs,
                                onBack = { navController.popBackStack() },
                                onUploadNew = {
                                    navController.popBackStack()
                                    navigateTopLevel(Routes.UPLOAD)
                                },
                                onGoLive = { navController.navigate(Routes.GO_LIVE) },
                                onEditVideo = viewModel::updateVideoMetadata,
                                onDeleteVideo = viewModel::deleteVideo,
                                onUpdateStreamStatus = viewModel::updateLiveStatus
                            )
                        }

                        composable(Routes.ADMIN_DASHBOARD) {
                            val allVideos = (videosState as? UiState.Success)?.data ?: emptyList()
                            AdminDashboardScreen(
                                isAdmin = isAdmin,
                                channels = activeChannels,
                                videos = allVideos,
                                liveStreams = allStreams,
                                reports = adminReports,
                                categories = categories,
                                onBack = { navController.popBackStack() },
                                onResolveReport = viewModel::adminResolveReport,
                                onModerateVideo = viewModel::adminModerateVideo,
                                onModerateStream = viewModel::updateLiveStatus,
                                onSetChannelStatus = viewModel::adminSetChannelStatus,
                                onPublishCatalogMedia = viewModel::adminPublishCatalogMedia,
                                onAddCategory = viewModel::adminAddCategory
                            )
                        }

                        composable(Routes.NOTIFICATIONS) {
                            NotificationsScreen(
                                notifications = notifications,
                                onBack = { navController.popBackStack() },
                                onMarkRead = viewModel::markNotificationRead
                            )
                        }
                    }
                }
            }
        }
    }
}
