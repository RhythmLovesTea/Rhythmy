/*
 * Metrolist Project (C) 2026
 * Adapted from Rhythm PlayerScreen over Metrolist PlayerViewModel & PlayerPlatform (GPL-3.0)
 */

@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package com.metrolist.android.ui.rhythm.player

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.metrolist.android.LocalPlaylistAdder
import com.metrolist.android.playback.LocalPlayerConnection
import com.metrolist.android.playback.launchSystemEqualizer
import com.metrolist.android.ui.component.rememberMetroEqProfilePicker
import com.metrolist.shared.api.artwork.CanvasContentSource
import com.metrolist.shared.cast.CastState
import com.metrolist.shared.generated.resources.Res
import com.metrolist.shared.generated.resources.cast
import com.metrolist.shared.generated.resources.mute
import com.metrolist.shared.generated.resources.playback_reconnecting
import com.metrolist.shared.generated.resources.switch_to_audio
import com.metrolist.shared.generated.resources.switch_to_video
import com.metrolist.shared.generated.resources.system_equalizer_unavailable
import com.metrolist.shared.generated.resources.unmute
import com.metrolist.shared.model.isLive
import com.metrolist.shared.playback.LocalPlayerSession
import com.metrolist.shared.playback.SleepTimerState
import com.metrolist.shared.settings.PlayerThumbnailStyle
import com.metrolist.shared.settings.PlayerType
import com.metrolist.shared.settings.Settings
import com.metrolist.shared.ui.LocalIsInPipMode
import com.metrolist.shared.ui.LocalIsTv
import com.metrolist.shared.ui.components.BottomSheet
import com.metrolist.shared.ui.components.BottomSheetState
import com.metrolist.shared.ui.components.COLLAPSED_ANCHOR
import com.metrolist.shared.ui.components.PlayerMenuAction
import com.metrolist.shared.ui.components.PopupVisibility
import com.metrolist.shared.ui.components.SleepTimerDialog
import com.metrolist.shared.ui.components.TempoPitchControls
import com.metrolist.shared.ui.components.rememberBottomSheetState
import com.metrolist.shared.ui.equalizer.EqualizerDialog
import com.metrolist.shared.ui.equalizer.MetroEqSheet
import com.metrolist.shared.ui.icons.MetrolistIcons
import com.metrolist.shared.ui.navigation.NavigationBackHandler
import com.metrolist.shared.ui.navigation.blockInput
import com.metrolist.shared.ui.player.FullscreenPlayerContent
import com.metrolist.shared.ui.player.LocalPlayerPlatform
import com.metrolist.shared.ui.player.LocalPlayerPositionActive
import com.metrolist.shared.ui.player.PlayerArtworkCrossfade
import com.metrolist.shared.ui.player.QueueScreen
import com.metrolist.shared.ui.player.rememberQueueSession
import com.metrolist.shared.ui.player.shouldShowMusicVideoSurface
import com.metrolist.shared.viewmodels.PlayerViewModel
import com.metrolist.shared.youtube.playback.PlaybackNetworkStateStore
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import org.jetbrains.compose.resources.stringResource
import kotlin.time.Duration.Companion.milliseconds
import com.metrolist.shared.ui.player.PlayerScreen as ClassicSharedPlayerScreen

/**
 * Android host for Rhythm's Expressive and Material full-screen player variants wired directly to
 * Metrolist's [PlayerViewModel], [PlayerPlatform], Queue, Lyrics, Video/Canvas, Cast, and Audio effects.
 *
 * Falls back cleanly to Metrolist's shared [ClassicSharedPlayerScreen] when running on Android TV,
 * Desktop form factor, or when [PlayerType.CLASSIC] is explicitly selected.
 */
@Composable
fun RhythmFullPlayerHost(
    viewModel: PlayerViewModel,
    bottomSheetState: BottomSheetState,
    modifier: Modifier = Modifier,
    onClose: () -> Unit = {},
    onNavigateToAlbum: (String) -> Unit = {},
    onNavigateToArtist: (String) -> Unit = {},
    onNavigateToListenTogether: () -> Unit = {},
    onNavigateToIntegrations: () -> Unit = {},
    requestPlayPauseFocus: Boolean = false,
    onPlayPauseFocusRequested: () -> Unit = {},
    onLyricsVisibleChange: (Boolean) -> Unit = {},
    isScreenVisible: Boolean = true,
    supportsLandscapeLyricsExpansion: Boolean = true,
    useDesktopUi: Boolean = false,
) {
    val isTv = LocalIsTv.current
    val playerType = Settings.shared.playerType
    if (isTv || useDesktopUi || playerType == PlayerType.CLASSIC) {
        ClassicSharedPlayerScreen(
            viewModel = viewModel,
            bottomSheetState = bottomSheetState,
            onClose = onClose,
            onNavigateToAlbum = onNavigateToAlbum,
            onNavigateToArtist = onNavigateToArtist,
            onNavigateToListenTogether = onNavigateToListenTogether,
            onNavigateToIntegrations = onNavigateToIntegrations,
            modifier = modifier,
            requestPlayPauseFocus = requestPlayPauseFocus,
            onPlayPauseFocusRequested = onPlayPauseFocusRequested,
            onLyricsVisibleChange = onLyricsVisibleChange,
            isScreenVisible = isScreenVisible,
            supportsLandscapeLyricsExpansion = supportsLandscapeLyricsExpansion,
        )
        return
    }

    val isPlayerContentVisible by remember(bottomSheetState) {
        derivedStateOf { bottomSheetState.value > bottomSheetState.collapsedBound && !bottomSheetState.isCollapsed }
    }
    val isInPipMode = LocalIsInPipMode.current
    val contentState =
        resolveRhythmPlayerContentState(
            isContentVisible = isPlayerContentVisible,
            isSettledExpanded = bottomSheetState.isSettledExpanded,
            isScreenVisible = isScreenVisible,
            isInPipMode = isInPipMode,
        )
    val uiState by viewModel.uiState.collectWhileRhythmPlayerActive(contentState.isPositionActive)
    val currentSong = uiState.currentSong
    SideEffect { onLyricsVisibleChange(uiState.isLyricsVisible) }

    LaunchedEffect(bottomSheetState.isExpanded, requestPlayPauseFocus) {
        if (bottomSheetState.isExpanded && requestPlayPauseFocus) {
            onPlayPauseFocusRequested()
        }
    }

    val platform = LocalPlayerPlatform.current
    val playerSession = LocalPlayerSession.current
    val playerConnection = LocalPlayerConnection.current
    val isListenTogetherGuest = platform.isListenTogetherGuest()
    val isDeviceConnectActive = platform.isDeviceConnectActive()

    val isReconnecting by playerSession?.isReconnecting?.collectWhileRhythmPlayerActive(contentState.isPositionActive)
        ?: remember { mutableStateOf(false) }
    val isPlaybackLoading by playerSession?.isPlaybackLoading?.collectWhileRhythmPlayerActive(contentState.isPositionActive)
        ?: remember { mutableStateOf(false) }
    val wantsPlayback by viewModel.wantsPlaybackState.collectWhileRhythmPlayerActive(contentState.isPositionActive)
    val volume by playerSession?.volume?.collectWhileRhythmPlayerActive(contentState.isPositionActive)
        ?: remember { mutableFloatStateOf(1f) }
    val sleepTimerState by playerSession?.sleepTimerState?.collectWhileRhythmPlayerActive(contentState.isPositionActive)
        ?: remember { mutableStateOf(SleepTimerState()) }
    val playbackResource by playerSession?.currentPlaybackResource?.collectWhileRhythmPlayerActive(contentState.isPositionActive)
        ?: remember { mutableStateOf(null) }
    val videoPlaybackResource by playerSession?.videoPlaybackResource?.collectWhileRhythmPlayerActive(contentState.isPositionActive)
        ?: remember { mutableStateOf(null) }
    val isVideoViewerVisible by playerSession?.isVideoViewerVisible?.collectWhileRhythmPlayerActive(contentState.isPositionActive)
        ?: remember { mutableStateOf(true) }
    val castState by playerSession?.castState?.collectWhileRhythmPlayerActive(contentState.isPositionActive)
        ?: remember { mutableStateOf(CastState()) }
    val isVideoModeActive by playerSession?.isVideoModeActive?.collectWhileRhythmPlayerActive(contentState.isPositionActive)
        ?: remember { mutableStateOf(false) }
    val isVideoModeResolving by playerSession?.isVideoModeResolving?.collectWhileRhythmPlayerActive(contentState.isPositionActive)
        ?: remember { mutableStateOf(false) }
    val playbackSpeed by playerSession?.playbackSpeedFlow?.collectWhileRhythmPlayerActive(contentState.isPositionActive)
        ?: remember { mutableFloatStateOf(1f) }
    val playbackPitch by playerConnection?.playbackPitchFlow?.collectWhileRhythmPlayerActive(contentState.isPositionActive)
        ?: remember { mutableFloatStateOf(1f) }

    val isMuted = volume <= 0.01f
    val isPlaying =
        uiState.isPlaying ||
            (wantsPlayback && !castState.isConnected && (isPlaybackLoading || playbackResource == null))
    val isCastingOrConnected = castState.isConnected || isDeviceConnectActive

    val windowSize = LocalWindowInfo.current.containerSize
    val isLandscapeWindow = windowSize.width > windowSize.height
    val isImmersive = Settings.shared.immersivePlayer
    val allowArtworkExpansion = !isImmersive || !isLandscapeWindow || uiState.isVideoModeActive
    val isFullscreen = uiState.isFullscreen && allowArtworkExpansion
    LaunchedEffect(allowArtworkExpansion, uiState.isFullscreen) {
        if (!allowArtworkExpansion && uiState.isFullscreen) viewModel.setFullscreen(false)
    }
    LaunchedEffect(bottomSheetState.isCollapsed, bottomSheetState.isDismissed, isInPipMode) {
        if ((bottomSheetState.isCollapsed || bottomSheetState.isDismissed || isInPipMode) && uiState.isFullscreen) {
            viewModel.setFullscreen(false)
        }
    }

    val isSongLocalOrUploaded =
        currentSong?.isLocal == true || currentSong?.isUploaded == true ||
            currentSong?.id?.startsWith("local_") == true
    val showVideoButton =
        Settings.shared.showPlayerVideoButton &&
            platform.supportsVideoPlayback &&
            !isListenTogetherGuest &&
            !Settings.shared.hideVideoSongs &&
            Settings.shared.musicVideoPlaybackEnabled &&
            currentSong?.id != null &&
            !isSongLocalOrUploaded

    val shouldPresentMusicVideo =
        shouldShowMusicVideoSurface(
            isVideoModeActive = isVideoModeActive,
            isVideoViewerVisible = isVideoViewerVisible,
            hasVideo = videoPlaybackResource?.hasVideo == true,
            presentationAllowed = contentState.isVisible,
        )
    val showVideoSurface = shouldPresentMusicVideo && !uiState.isLyricsVisible

    var showDeviceConnectSheet by remember { mutableStateOf(false) }
    val openCastDialog = platform.rememberCastDialogLauncher { showDeviceConnectSheet = true }
    var showPlayerMenu by remember { mutableStateOf(false) }
    var showSongDetails by remember { mutableStateOf(false) }
    var showSleepTimerDialog by remember { mutableStateOf(false) }
    var showEqualizerSheet by remember { mutableStateOf(false) }
    var showLyricsMenu by remember { mutableStateOf(false) }
    var showLyricsOffsetEditor by rememberSaveable(currentSong?.id) { mutableStateOf(false) }

    var seekFeedback by remember { mutableStateOf<RhythmSeekFeedback?>(null) }
    var seekFeedbackVisible by remember { mutableStateOf(false) }
    LaunchedEffect(seekFeedback) {
        if (seekFeedback != null) {
            seekFeedbackVisible = true
            delay(650)
            seekFeedbackVisible = false
        }
    }

    val playbackNetwork by PlaybackNetworkStateStore.state.collectAsState()
    val artworkAllowedOnNetwork = Settings.shared.isAnimatedArtworkAllowedOnNetwork(playbackNetwork)
    var failedCanvasUrls by remember(currentSong?.id) { mutableStateOf<Set<String>>(emptySet()) }
    val preferTallCanvas = Settings.shared.playerThumbnailStyle == PlayerThumbnailStyle.FULLSCREEN && !isLandscapeWindow
    val canvasSelection =
        rememberRhythmCanvasSelection(
            song = currentSong,
            platform = platform,
            artworkAllowedOnNetwork = artworkAllowedOnNetwork,
            preferTall = preferTallCanvas,
            failedUrls = failedCanvasUrls,
        )
    val canvasVisible =
        artworkAllowedOnNetwork &&
            contentState.isActive &&
            !showVideoSurface &&
            !uiState.isLyricsVisible
    DisposableEffect(viewModel, canvasVisible) {
        viewModel.setCanvasVisible(canvasVisible)
        onDispose { viewModel.setCanvasVisible(false) }
    }
    val isCanvasBackdropVisible = canvasSelection != null && canvasVisible && canvasSelection.source != CanvasContentSource.APPLE_MUSIC

    val shouldFetchLyrics = contentState.isActive && (uiState.isLyricsVisible || uiState.isSubtitleActive)
    val shouldLoadLyrics = shouldFetchLyrics || (contentState.isActive && Settings.shared.showLyricsOnPlayer)
    LaunchedEffect(
        currentSong?.id,
        shouldLoadLyrics,
        Settings.shared.lyricsProviderOrder,
        Settings.shared.lyricsEnabledProviders,
        Settings.shared.lyricsYoutubeCaptionsEnabled,
        Settings.shared.preferWordSyncedLyrics,
    ) {
        if (shouldLoadLyrics && currentSong != null) {
            viewModel.loadLyrics(currentSong)
        }
    }
    val nextSong = uiState.queueItems.getOrNull(uiState.currentQueueIndex + 1)
    LaunchedEffect(currentSong?.id, nextSong?.id, shouldFetchLyrics) {
        if (shouldFetchLyrics && nextSong != null) {
            viewModel.currentPosition
                .map { it >= 30_000L }
                .distinctUntilChanged()
                .collectLatest { reached ->
                    if (reached) {
                        delay(1_000L.milliseconds)
                        viewModel.prefetchLyrics(nextSong)
                    }
                }
        }
    }

    val duration = uiState.duration.takeIf { it > 0L } ?: currentSong?.duration ?: 0L
    val isLive = uiState.isLive || currentSong?.isLive == true
    val colors =
        rememberRhythmPlayerColors(
            dominantColor = uiState.dominantColor,
            gradientColors = uiState.gradientColors,
            hasThumbnail = currentSong?.displayThumbnail != null,
            isCanvasBackdropVisible = isCanvasBackdropVisible,
            isVideoSurfaceVisible = showVideoSurface,
            isLyricsVisible = uiState.isLyricsVisible,
        )
    val shouldHideSystemBars =
        !isInPipMode &&
            ((isFullscreen && contentState.isVisible) || (bottomSheetState.isExpanded && (isImmersive || uiState.isLyricsExpanded)))

    val context = LocalContext.current
    val addToPlaylist = LocalPlaylistAdder.current
    val systemEqualizerUnavailable = stringResource(Res.string.system_equalizer_unavailable)
    val systemEqualizerLauncher = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) {}

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val screenWidth = maxWidth
        val maxHeight = maxHeight
        val isLandscapeTwoPane =
            (playerType == PlayerType.MODERN && screenWidth > maxHeight && screenWidth >= 520.dp) ||
                (playerType == PlayerType.VINTAGE && screenWidth > maxHeight && screenWidth >= 500.dp)
        val statusBarTopPadding = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
        val displayCutoutTopPadding = WindowInsets.displayCutout.asPaddingValues().calculateTopPadding()
        val queueSheetTopPadding =
            maxOf(
                statusBarTopPadding,
                if (displayCutoutTopPadding > 0.dp) displayCutoutTopPadding + 4.dp else 0.dp,
                if (isImmersive) 16.dp else 0.dp,
            )
        val queueSheetState =
            rememberBottomSheetState(
                dismissedBound = 0.dp,
                collapsedBound = 0.dp,
                expandedBound = if (isLandscapeTwoPane) maxHeight else (maxHeight - queueSheetTopPadding).coerceAtLeast(120.dp),
                initialAnchor = COLLAPSED_ANCHOR,
            )
        val queueSession = rememberQueueSession(viewModel)
        val queueOpen by remember(queueSheetState, isLandscapeTwoPane) {
            derivedStateOf { !isLandscapeTwoPane && queueSheetState.progress > 0f }
        }
        val queueHandlesBack by remember(queueSheetState, isLandscapeTwoPane) {
            derivedStateOf { !isLandscapeTwoPane && queueSheetState.progress > 0.2f }
        }
        val landscapeQueueVisible = isLandscapeTwoPane && !queueSheetState.isCollapsed && !queueSheetState.isDismissed
        val queueCoversPlayer = !isLandscapeTwoPane && queueSheetState.isSettledExpanded
        val playerCoversStatusBar =
            contentState.isVisible &&
                !queueCoversPlayer &&
                (
                    isFullscreen ||
                        bottomSheetState.isSettledExpanded ||
                        (!bottomSheetState.isCollapsed && !bottomSheetState.isDismissed && bottomSheetState.progress >= 0.9f)
                )
        val effectiveLightStatusBars =
            (if (isFullscreen) false else colors.lightStatusBars).takeIf { playerCoversStatusBar }
        platform.PlayerWindowEffects(
            hideSystemBars = shouldHideSystemBars,
            lockLandscape = isFullscreen && !bottomSheetState.isCollapsed && !bottomSheetState.isDismissed && !isInPipMode,
            lightStatusBars = effectiveLightStatusBars,
        )
        val queuePanelWidth = minOf(480.dp, screenWidth / 2)
        val queuePanelSlidePx = with(LocalDensity.current) { queuePanelWidth.toPx() } / 2f
        val queueSlideDirection = if (LocalLayoutDirection.current == LayoutDirection.Rtl) -1f else 1f
        val activeContent = contentState.isActive && !queueCoversPlayer
        val activePosition = contentState.isPositionActive && !queueCoversPlayer
        val artworkCrossfade =
            if (activeContent) {
                platform.artworkCrossfade(currentSong?.id)
            } else {
                PlayerArtworkCrossfade()
            }

        LaunchedEffect(isLandscapeTwoPane, supportsLandscapeLyricsExpansion, uiState.isLyricsExpanded) {
            if ((isLandscapeTwoPane || !supportsLandscapeLyricsExpansion) && uiState.isLyricsExpanded) {
                viewModel.setLyricsExpanded(false)
            }
        }

        val isPlayerBackHandlerEnabled by remember(bottomSheetState) {
            derivedStateOf { bottomSheetState.progress > 0.2f && !bottomSheetState.isDismissed }
        }
        NavigationBackHandler(enabled = isPlayerBackHandlerEnabled) {
            when {
                showEqualizerSheet -> showEqualizerSheet = false
                showSleepTimerDialog -> showSleepTimerDialog = false
                showDeviceConnectSheet -> showDeviceConnectSheet = false
                showPlayerMenu -> showPlayerMenu = false
                showSongDetails -> showSongDetails = false
                showLyricsMenu -> showLyricsMenu = false
                showLyricsOffsetEditor -> showLyricsOffsetEditor = false
                uiState.isLyricsExpanded -> viewModel.setLyricsExpanded(false)
                !queueSheetState.isCollapsed && !queueSheetState.isDismissed -> queueSheetState.collapseSoft()
                isFullscreen && !uiState.isLyricsVisible -> viewModel.toggleFullscreen()
                else -> onClose()
            }
        }

        val progressController =
            rememberRhythmPlayerProgress(
                viewModel = viewModel,
                songId = currentSong?.id,
                durationMs = duration,
                isPlaying = isPlaying,
                isPlaybackLoading = isPlaybackLoading,
                isLive = isLive,
                isCasting = castState.isConnected,
                canSeek = !isListenTogetherGuest,
                active = activeContent,
                positionActive = activePosition,
            )

        val landscapeMenuActions =
            if (isLandscapeTwoPane && !landscapeQueueVisible) {
                buildList {
                    if (showVideoButton) {
                        add(
                            PlayerMenuAction(
                                icon =
                                    if (isVideoModeActive) {
                                        MetrolistIcons.Outlined.Headphones
                                    } else {
                                        MetrolistIcons.Outlined.SmartDisplay
                                    },
                                title =
                                    stringResource(
                                        if (isVideoModeActive) Res.string.switch_to_audio else Res.string.switch_to_video,
                                    ),
                                isLoading = isVideoModeResolving,
                                onClick = {
                                    showPlayerMenu = false
                                    playerSession?.setVideoMode(!isVideoModeActive)
                                },
                            ),
                        )
                    }
                    if (!isListenTogetherGuest && platform.supportsCasting && Settings.shared.isPlayerCastButtonVisible) {
                        add(
                            PlayerMenuAction(
                                icon = if (isCastingOrConnected) MetrolistIcons.Filled.Cast else MetrolistIcons.Outlined.Cast,
                                title = stringResource(Res.string.cast),
                                onClick = {
                                    showPlayerMenu = false
                                    openCastDialog()
                                },
                            ),
                        )
                    }
                }
            } else {
                emptyList()
            }

        val playerActions =
            RhythmPlayerActions(
                onCollapse = onClose,
                onTogglePlayPause = {
                    if (isListenTogetherGuest) {
                        playerSession?.setVolume(if (isMuted) 1f else 0f)
                    } else {
                        viewModel.togglePlayPause()
                    }
                },
                onSkipNext = viewModel::next,
                onSkipPrevious = viewModel::previous,
                onToggleLike = viewModel::toggleLike,
                onToggleShuffle = viewModel::toggleShuffle,
                onToggleRepeat = viewModel::toggleRepeat,
                onToggleLyrics = { viewModel.setLyricsVisible(!uiState.isLyricsVisible) },
                onToggleExpandLyrics = { viewModel.setLyricsExpanded(!uiState.isLyricsExpanded) },
                onOpenQueue = {
                    if (!isLandscapeTwoPane && uiState.isLyricsExpanded) {
                        viewModel.setLyricsVisible(false)
                    }
                    if (queueSheetState.isCollapsed) queueSheetState.expandSoft() else queueSheetState.collapseSoft()
                },
                onShowSleepTimer = { showSleepTimerDialog = true },
                onShowEqualizer = { showEqualizerSheet = true },
                onShowCast = openCastDialog,
                onShowPlayerMenu = { showPlayerMenu = true },
                onShowLyricsMenu = { showLyricsMenu = true },
                onAddToPlaylist = { currentSong?.toSongItem()?.let { addToPlaylist(listOf(it)) } },
                onSetVideoMode = { wantVideo -> playerSession?.setVideoMode(wantVideo) },
                onToggleFullscreen = viewModel::toggleFullscreen.takeIf { allowArtworkExpansion },
                onEnterPiP =
                    if (platform.supportsPictureInPicture && showVideoSurface) {
                        { platform.enterPictureInPicture(isPlaying = isPlaying, hasVideo = true) }
                    } else {
                        null
                    },
                onRetryCanvas = { songId, url ->
                    failedCanvasUrls = failedCanvasUrls + url
                    viewModel.retryMusicVideoCanvas(songId, url)
                },
                onLyricsOffsetChange = { offset -> currentSong?.id?.let { viewModel.setLyricsOffset(it, offset) } },
                onDoneLyricsOffset = { showLyricsOffsetEditor = false },
                onNavigateToAlbum = { albumId ->
                    onClose()
                    onNavigateToAlbum(albumId)
                },
                onNavigateToArtist = { artistId ->
                    onClose()
                    onNavigateToArtist(artistId)
                },
            )

        val overridePlayIcon =
            if (isListenTogetherGuest) {
                if (isMuted) MetrolistIcons.AutoMirrored.Filled.VolumeOff else MetrolistIcons.AutoMirrored.Filled.VolumeUp
            } else {
                null
            }
        val overridePlayLabel =
            if (isListenTogetherGuest) {
                stringResource(if (isMuted) Res.string.unmute else Res.string.mute)
            } else {
                null
            }

        CompositionLocalProvider(LocalPlayerPositionActive provides activePosition) {
            Box(modifier = Modifier.fillMaxSize()) {
                RhythmPlayerBackdrop(
                    artworkUrl = currentSong?.displayThumbnail,
                    accentColor = colors.accentColor,
                    gradientColors = uiState.gradientColors,
                    baseColor = colors.baseSurfaceColor,
                    isPlaying = isPlaying,
                    isVisible = contentState.isVisible && !isFullscreen,
                    isActive = activeContent,
                    isLyricsVisible = uiState.isLyricsVisible,
                    isVideoSurfaceVisible = showVideoSurface,
                    isHorizontalLayout = isLandscapeTwoPane,
                    canvasOverlay =
                        canvasSelection.takeIf { isCanvasBackdropVisible }?.let { selection ->
                            {
                                platform.AnimatedCoverVideo(
                                    url = selection.url,
                                    headers =
                                        selection.video
                                            ?.resource
                                            ?.headers
                                            .orEmpty(),
                                    playbackResource = selection.video?.resource,
                                    cacheKey = selection.cacheKey,
                                    videoBytes = selection.video?.videoBytes,
                                    clips = selection.video?.clips.orEmpty(),
                                    playing = activeContent && isPlaying,
                                    onError = { playerActions.onRetryCanvas(selection.songId, selection.url) },
                                    onReadyChanged = null,
                                    onFrame = null,
                                    modifier = Modifier.fillMaxSize(),
                                )
                            }
                        },
                    modifier = Modifier.graphicsLayer { alpha = if (queueCoversPlayer) 0f else 1f },
                )

                val contentModifier =
                    Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            alpha = if (queueCoversPlayer) 0f else 1f
                            if (landscapeQueueVisible) {
                                translationX =
                                    (1f - queueSheetState.progress.coerceIn(0f, 1f)) *
                                    queuePanelSlidePx *
                                    queueSlideDirection
                            }
                        }

                if (isFullscreen) {
                    FullscreenPlayerContent(
                        canControlPlayback = !isListenTogetherGuest,
                        backHandlerEnabled = isPlayerBackHandlerEnabled,
                        viewModel = viewModel,
                        currentSong = currentSong,
                        isPlaying = isPlaying,
                        duration = duration,
                        isLiked = uiState.isLiked,
                        uiState = uiState,
                        textBackgroundColor = colors.textColor,
                        showVideoSurface = shouldPresentMusicVideo,
                        onNavigateToArtist = playerActions.onNavigateToArtist,
                        onToggleLike = viewModel::toggleLike,
                        onShareSong = { viewModel.shareSong() },
                        onAltShareSong = { onCopied -> if (viewModel.copySongLink() != null) onCopied() },
                        onToggleFullscreen = viewModel::toggleFullscreen,
                        onShowPlayerMenu = { showPlayerMenu = true },
                        onShowSleepTimer = { showSleepTimerDialog = true },
                        onOpenCast = openCastDialog,
                        isCasting = castState.isConnected,
                        isBuffering = castState.isBuffering,
                    )
                } else if (playerType == PlayerType.VINTAGE) {
                    RhythmMaterialPlayerScreen(
                        viewModel = viewModel,
                        uiState = uiState,
                        platform = platform,
                        bottomSheetState = bottomSheetState,
                        progressController = progressController,
                        colors = colors,
                        isPlaying = isPlaying,
                        isBuffering = isPlaybackLoading || castState.isBuffering,
                        isListenTogetherGuest = isListenTogetherGuest,
                        isCastingOrConnected = isCastingOrConnected,
                        showVideoButton = showVideoButton,
                        isVideoModeActive = isVideoModeActive,
                        isVideoModeResolving = isVideoModeResolving,
                        showVideoSurface = showVideoSurface,
                        canvasSelection = canvasSelection,
                        artworkCrossfade = artworkCrossfade,
                        seekFeedback = seekFeedback,
                        seekFeedbackVisible = seekFeedbackVisible,
                        sleepTimerState = sleepTimerState,
                        showLyricsOffsetEditor = showLyricsOffsetEditor,
                        landscapeQueueVisible = landscapeQueueVisible,
                        queuePanelWidth = queuePanelWidth,
                        active = activeContent,
                        positionActive = activePosition,
                        actions = playerActions,
                        modifier = contentModifier,
                        overridePlayIcon = overridePlayIcon,
                        overridePlayLabel = overridePlayLabel,
                    )
                } else {
                    RhythmExpressivePlayerScreen(
                        viewModel = viewModel,
                        uiState = uiState,
                        platform = platform,
                        bottomSheetState = bottomSheetState,
                        progressController = progressController,
                        colors = colors,
                        isPlaying = isPlaying,
                        isBuffering = isPlaybackLoading || castState.isBuffering,
                        isListenTogetherGuest = isListenTogetherGuest,
                        isCastingOrConnected = isCastingOrConnected,
                        showVideoButton = showVideoButton,
                        isVideoModeActive = isVideoModeActive,
                        isVideoModeResolving = isVideoModeResolving,
                        showVideoSurface = showVideoSurface,
                        canvasSelection = canvasSelection,
                        artworkCrossfade = artworkCrossfade,
                        seekFeedback = seekFeedback,
                        seekFeedbackVisible = seekFeedbackVisible,
                        sleepTimerState = sleepTimerState,
                        showLyricsOffsetEditor = showLyricsOffsetEditor,
                        landscapeQueueVisible = landscapeQueueVisible,
                        queuePanelWidth = queuePanelWidth,
                        active = activeContent,
                        positionActive = activePosition,
                        actions = playerActions,
                        modifier = contentModifier,
                        overridePlayIcon = overridePlayIcon,
                        overridePlayLabel = overridePlayLabel,
                    )
                }

                if (isReconnecting) {
                    Text(
                        text = stringResource(Res.string.playback_reconnecting),
                        style = MaterialTheme.typography.labelLarge,
                        color = colors.textColor,
                        modifier = Modifier.align(Alignment.TopCenter).statusBarsPadding().padding(8.dp),
                    )
                }

                if (!isFullscreen && !isLandscapeTwoPane) {
                    BottomSheet(
                        state = queueSheetState,
                        backHandlerEnabled = isPlayerBackHandlerEnabled && queueHandlesBack,
                        predictiveBack = true,
                        contentAlpha = { 1f },
                        isDraggableWhenCollapsed = false,
                        collapsedContent = {},
                    ) {
                        Surface(
                            modifier = Modifier.fillMaxSize().blockInput(!queueOpen),
                            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                        ) {
                            Column(modifier = Modifier.fillMaxSize()) {
                                Box(
                                    modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Box(
                                        modifier =
                                            Modifier
                                                .size(width = 36.dp, height = 4.dp)
                                                .clip(CircleShape)
                                                .background(MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)),
                                    )
                                }
                                if (contentState.isVisible && queueOpen) {
                                    QueueScreen(
                                        session = queueSession,
                                        viewModel = viewModel,
                                        onClose = { queueSheetState.collapseSoft() },
                                        onShowSleepTimer = { showSleepTimerDialog = true },
                                        onNavigateToAlbum = { albumId ->
                                            queueSheetState.collapseSoft()
                                            playerActions.onNavigateToAlbum(albumId)
                                        },
                                        onNavigateToArtist = { artistId ->
                                            queueSheetState.collapseSoft()
                                            playerActions.onNavigateToArtist(artistId)
                                        },
                                        onNavigateToListenTogether = {
                                            queueSheetState.collapseSoft()
                                            onClose()
                                            onNavigateToListenTogether()
                                        },
                                        modifier = Modifier.fillMaxWidth().weight(1f),
                                        nestedScrollConnection = queueSheetState.preUpPostDownNestedScrollConnection,
                                        backHandlerEnabled = isPlayerBackHandlerEnabled && queueHandlesBack,
                                        handleDismissalBack = false,
                                    )
                                }
                            }
                        }
                    }
                }

                if (!isFullscreen && isLandscapeTwoPane) {
                    Box(
                        Modifier
                            .align(Alignment.CenterEnd)
                            .width(queuePanelWidth)
                            .fillMaxHeight()
                            .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Vertical + WindowInsetsSides.End)),
                    ) {
                        BottomSheet(
                            state = queueSheetState,
                            backHandlerEnabled = isPlayerBackHandlerEnabled && landscapeQueueVisible,
                            predictiveBack = true,
                            isDraggableWhenCollapsed = false,
                            contentAlpha = { 1f },
                            collapsedContent = {},
                        ) {
                            Surface(
                                modifier = Modifier.fillMaxSize().blockInput(queueSheetState.isCollapsed),
                                shape = MaterialTheme.shapes.extraLarge,
                                color = MaterialTheme.colorScheme.surfaceContainerLow,
                            ) {
                                Column(modifier = Modifier.fillMaxSize()) {
                                    Box(
                                        modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Box(
                                            modifier =
                                                Modifier
                                                    .size(width = 36.dp, height = 4.dp)
                                                    .clip(CircleShape)
                                                    .background(MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)),
                                        )
                                    }
                                    if (contentState.isVisible && landscapeQueueVisible) {
                                        QueueScreen(
                                            session = queueSession,
                                            viewModel = viewModel,
                                            onClose = { queueSheetState.collapseSoft() },
                                            onShowSleepTimer = { showSleepTimerDialog = true },
                                            onNavigateToAlbum = { albumId ->
                                                queueSheetState.collapseSoft()
                                                playerActions.onNavigateToAlbum(albumId)
                                            },
                                            onNavigateToArtist = { artistId ->
                                                queueSheetState.collapseSoft()
                                                playerActions.onNavigateToArtist(artistId)
                                            },
                                            onNavigateToListenTogether = {
                                                queueSheetState.collapseSoft()
                                                onClose()
                                                onNavigateToListenTogether()
                                            },
                                            modifier = Modifier.fillMaxWidth().weight(1f),
                                            nestedScrollConnection = queueSheetState.preUpPostDownNestedScrollConnection,
                                            backHandlerEnabled = isPlayerBackHandlerEnabled && landscapeQueueVisible,
                                            handleDismissalBack = false,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                if (showDeviceConnectSheet) {
                    platform.DeviceConnectSheet(
                        onDismiss = { showDeviceConnectSheet = false },
                        onNavigateToIntegrations = {
                            showDeviceConnectSheet = false
                            onClose()
                            onNavigateToIntegrations()
                        },
                    )
                }

                if (showEqualizerSheet) {
                    EqualizerDialog(
                        onDismiss = { showEqualizerSheet = false },
                        rememberProfilePicker = { onPicked -> rememberMetroEqProfilePicker(onPicked) },
                        onOpenSystemEqualizer = {
                            if (!launchSystemEqualizer(context, playerConnection?.audioSessionId ?: 0) {
                                    systemEqualizerLauncher.launch(it)
                                }
                            ) {
                                Toast.makeText(context, systemEqualizerUnavailable, Toast.LENGTH_SHORT).show()
                            }
                        },
                        metroEqContent = { close, searchAutoEq ->
                            MetroEqSheet(
                                onDismiss = close,
                                varispeed = Settings.shared.varispeed,
                                rememberProfilePicker = { onPicked -> rememberMetroEqProfilePicker(onPicked) },
                                initialAutoEqSearch = searchAutoEq,
                            ) { onBack ->
                                TempoPitchControls(
                                    speed = playbackSpeed,
                                    pitch = playbackPitch,
                                    onSpeedChange = { speed -> playerSession?.setPlaybackSpeed(speed) },
                                    onPitchChange = { pitch -> playerConnection?.setPlaybackPitch(pitch) },
                                    speedEnabled = !isListenTogetherGuest,
                                    varispeed = Settings.shared.varispeed,
                                    onDone = onBack,
                                )
                            }
                        },
                    )
                }

                PopupVisibility(visible = showPlayerMenu) {
                    platform.PlayerMenu(
                        viewModel = viewModel,
                        onDismiss = { showPlayerMenu = false },
                        onNavigateToAlbum = playerActions.onNavigateToAlbum,
                        onNavigateToArtist = playerActions.onNavigateToArtist,
                        onNavigateToListenTogether = {
                            showPlayerMenu = false
                            onClose()
                            onNavigateToListenTogether()
                        },
                        onShowSongDetails = {
                            showPlayerMenu = false
                            showSongDetails = true
                        },
                        extraActions = landscapeMenuActions,
                    )
                }

                PopupVisibility(visible = showSongDetails) {
                    platform.SongDetailsSheet(viewModel = viewModel, onDismiss = { showSongDetails = false })
                }

                PopupVisibility(visible = showSleepTimerDialog) {
                    SleepTimerDialog(
                        state = sleepTimerState,
                        onDismiss = { showSleepTimerDialog = false },
                        onStart = { durationMs, fadeOut, finishCurrentSong ->
                            playerSession?.startSleepTimer(durationMs, fadeOut, finishCurrentSong)
                        },
                        onStopAfterCurrentSong = { fadeOut -> playerSession?.stopAfterCurrentSong(fadeOut) },
                        onCancelTimer = { playerSession?.cancelSleepTimer() },
                    )
                }

                PopupVisibility(visible = showLyricsMenu) {
                    platform.LyricsMenu(
                        viewModel = viewModel,
                        onDismiss = { showLyricsMenu = false },
                        onShowLyricsOffset = {
                            showLyricsMenu = false
                            showLyricsOffsetEditor = true
                        },
                    )
                }
            }
        }
    }
}
