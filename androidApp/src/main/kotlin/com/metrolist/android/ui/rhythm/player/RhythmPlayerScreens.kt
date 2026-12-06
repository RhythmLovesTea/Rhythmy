/*
 * Metrolist Project (C) 2026
 * Adapted from Rhythm ExpressivePlayerScreen and MaterialPlayerScreen (GPL-3.0)
 */

@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package com.metrolist.android.ui.rhythm.player

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.mandatorySystemGestures
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.metrolist.android.ui.rhythm.components.RhythmButtonSize
import com.metrolist.android.ui.rhythm.components.RhythmButtonType
import com.metrolist.android.ui.rhythm.components.RhythmDetailActionButton
import com.metrolist.android.ui.rhythm.components.RhythmGroupedButton
import com.metrolist.android.ui.rhythm.theme.ExpressiveShapeTarget
import com.metrolist.android.ui.rhythm.theme.rememberRhythmExpressiveShapeFor
import com.metrolist.shared.generated.resources.Res
import com.metrolist.shared.generated.resources.add_to_playlist
import com.metrolist.shared.generated.resources.cast
import com.metrolist.shared.generated.resources.equalizer
import com.metrolist.shared.generated.resources.lyrics
import com.metrolist.shared.generated.resources.more_options
import com.metrolist.shared.generated.resources.next
import com.metrolist.shared.generated.resources.previous
import com.metrolist.shared.generated.resources.queue
import com.metrolist.shared.generated.resources.repeat
import com.metrolist.shared.generated.resources.shuffle
import com.metrolist.shared.generated.resources.sleep_timer
import com.metrolist.shared.generated.resources.video
import com.metrolist.shared.playback.SleepTimerState
import com.metrolist.shared.settings.Settings
import com.metrolist.shared.ui.components.BottomSheetState
import com.metrolist.shared.ui.haptics.HapticEvent
import com.metrolist.shared.ui.haptics.rememberMetrolistHaptics
import com.metrolist.shared.ui.icons.MetrolistIcons
import com.metrolist.shared.ui.player.PlayerArtworkCrossfade
import com.metrolist.shared.ui.player.PlayerPlatform
import com.metrolist.shared.viewmodels.PlayerViewModel
import org.jetbrains.compose.resources.stringResource

@Stable
data class RhythmPlayerActions(
    val onCollapse: () -> Unit,
    val onTogglePlayPause: () -> Unit,
    val onSkipNext: () -> Unit,
    val onSkipPrevious: () -> Unit,
    val onToggleLike: () -> Unit,
    val onToggleShuffle: () -> Unit,
    val onToggleRepeat: () -> Unit,
    val onToggleLyrics: () -> Unit,
    val onToggleExpandLyrics: () -> Unit,
    val onOpenQueue: () -> Unit,
    val onShowSleepTimer: () -> Unit,
    val onShowEqualizer: () -> Unit,
    val onShowCast: () -> Unit,
    val onShowPlayerMenu: () -> Unit,
    val onShowLyricsMenu: () -> Unit,
    val onAddToPlaylist: () -> Unit,
    val onSetVideoMode: (Boolean) -> Unit,
    val onToggleFullscreen: (() -> Unit)?,
    val onEnterPiP: (() -> Unit)?,
    val onRetryCanvas: (String, String) -> Unit,
    val onLyricsOffsetChange: (Int) -> Unit,
    val onDoneLyricsOffset: () -> Unit,
    val onNavigateToAlbum: (String) -> Unit,
    val onNavigateToArtist: (String) -> Unit,
)

@Composable
fun RhythmExpressivePlayerScreen(
    viewModel: PlayerViewModel,
    uiState: PlayerViewModel.PlayerUiState,
    platform: PlayerPlatform,
    bottomSheetState: BottomSheetState,
    progressController: RhythmPlayerProgressController,
    colors: RhythmPlayerColors,
    isPlaying: Boolean,
    isBuffering: Boolean,
    isListenTogetherGuest: Boolean,
    isCastingOrConnected: Boolean,
    showVideoButton: Boolean,
    isVideoModeActive: Boolean,
    isVideoModeResolving: Boolean,
    showVideoSurface: Boolean,
    canvasSelection: RhythmCanvasSelection?,
    artworkCrossfade: PlayerArtworkCrossfade,
    seekFeedback: RhythmSeekFeedback?,
    seekFeedbackVisible: Boolean,
    sleepTimerState: SleepTimerState,
    showLyricsOffsetEditor: Boolean,
    landscapeQueueVisible: Boolean,
    queuePanelWidth: Dp,
    active: Boolean,
    positionActive: Boolean,
    actions: RhythmPlayerActions,
    modifier: Modifier = Modifier,
    overridePlayIcon: ImageVector? = null,
    overridePlayLabel: String? = null,
) {
    var showRemainingTime by rememberSaveable { mutableStateOf(false) }
    val song = uiState.currentSong
    val settings = Settings.shared
    val controlsVisible = !uiState.isLyricsExpanded || !settings.lyricsHideStatusBarInFullscreen
    val playerControlShape =
        rememberRhythmExpressiveShapeFor(
            target = ExpressiveShapeTarget.PLAYER_CONTROLS,
            fallbackShape = CircleShape,
        )
    val seekDurationMs = settings.seekDurationSeconds * 1_000L
    val queuePositionText =
        if (uiState.queueItems.isNotEmpty() && uiState.currentQueueIndex >= 0) {
            "${uiState.currentQueueIndex + 1} / ${uiState.queueItems.size}"
        } else {
            ""
        }
    val canControl = !isListenTogetherGuest

    BoxWithConstraints(
        modifier =
            modifier
                .fillMaxSize()
                .padding(end = if (landscapeQueueVisible) queuePanelWidth else 0.dp)
                .then(
                    if (landscapeQueueVisible) {
                        Modifier.consumeWindowInsets(WindowInsets.safeDrawing.only(WindowInsetsSides.End))
                    } else {
                        Modifier
                    },
                ),
    ) {
        val isCompactWidth = maxWidth < 360.dp
        val isCompactHeight = maxHeight < 640.dp
        val isLandscapeTwoPane = maxWidth > maxHeight && maxWidth >= 520.dp
        val isTablet = maxWidth >= 600.dp
        val scrollsPortrait = !isLandscapeTwoPane && maxHeight < 560.dp

        val topBar = @Composable {
            RhythmPlayerTopBar(
                onCollapse = actions.onCollapse,
                queuePositionText = queuePositionText,
                queueContextTitle = uiState.queueTitle,
                onQueueClick = actions.onOpenQueue,
                showVideoSwitch = showVideoButton && (!settings.playerActionsAtBottom || isLandscapeTwoPane),
                isVideoActive = isVideoModeActive,
                isVideoResolving = isVideoModeResolving,
                onSetVideoMode = actions.onSetVideoMode,
                showCastButton =
                    !isListenTogetherGuest && platform.supportsCasting && settings.isPlayerCastButtonVisible &&
                        (!settings.playerActionsAtBottom || isLandscapeTwoPane),
                isCastingOrConnected = isCastingOrConnected,
                onCastClick = actions.onShowCast,
                onMoreClick = actions.onShowPlayerMenu,
                colors = colors,
            )
        }

        val stageContent = @Composable { stageModifier: Modifier ->
            AnimatedContent(
                targetState = uiState.isLyricsVisible,
                transitionSpec = {
                    fadeIn(tween(340, delayMillis = 60)).togetherWith(fadeOut(tween(260)))
                },
                label = "expressiveArtworkOrLyricsStage",
                modifier = stageModifier,
            ) { showLyrics ->
                if (showLyrics) {
                    RhythmLyricsStage(
                        viewModel = viewModel,
                        uiState = uiState,
                        platform = platform,
                        isPlaying = isPlaying,
                        isPositionActive = positionActive,
                        isCasting = isCastingOrConnected,
                        isBuffering = isBuffering,
                        colors = colors,
                        showOffsetEditor = showLyricsOffsetEditor,
                        canExpandLyrics = !isLandscapeTwoPane,
                        onShowLyricsMenu = actions.onShowLyricsMenu,
                        onToggleExpandLyrics = actions.onToggleExpandLyrics,
                        onLyricsOffsetChange = actions.onLyricsOffsetChange,
                        onDoneLyricsOffset = actions.onDoneLyricsOffset,
                    )
                } else {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center,
                    ) {
                        RhythmPlayerArtworkStage(
                            song = song,
                            isPlaying = isPlaying,
                            active = active,
                            showVideoSurface = showVideoSurface,
                            canvasSelection = canvasSelection,
                            platform = platform,
                            canSwipePrevious = canControl && uiState.currentQueueIndex > 0,
                            canSwipeNext = canControl && uiState.canSkipNext,
                            previousArtworkUrl = uiState.rhythmAdjacentArtworkUrl(-1),
                            nextArtworkUrl = uiState.rhythmAdjacentArtworkUrl(1),
                            artworkCrossfade = artworkCrossfade,
                            seekDurationMs = seekDurationMs,
                            seekFeedback = seekFeedback,
                            seekFeedbackVisible = seekFeedbackVisible,
                            colors = colors,
                            onSkipPrevious = actions.onSkipPrevious,
                            onSkipNext = actions.onSkipNext,
                            onSeekBy = progressController.onQuickSeekMs,
                            onToggleFullscreen = actions.onToggleFullscreen,
                            onEnterPiP = actions.onEnterPiP,
                            onRetryCanvas = actions.onRetryCanvas,
                            modifier = Modifier.fillMaxWidth(if (isTablet) 0.78f else 0.92f),
                        )
                    }
                }
            }
        }

        val transportBlock = @Composable {
            val controlSize = if (isCompactHeight) 56.dp else 64.dp
            val haptics = rememberMetrolistHaptics()
            val gap = if (isCompactWidth) 8.dp else 14.dp

            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(gap),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    RhythmPlayButton(
                        isPlaying = isPlaying,
                        showBuffering = isBuffering && !isListenTogetherGuest,
                        onClick = {
                            haptics.toggle(isPlaying)
                            actions.onTogglePlayPause()
                        },
                        containerColor = colors.primaryControlContainer,
                        contentColor = colors.primaryControlContent,
                        size = controlSize,
                        overrideIcon = overridePlayIcon,
                        overrideLabel = overridePlayLabel,
                        modifier = Modifier.weight(1f),
                    )
                    RhythmControlButton(
                        onClick = {
                            haptics.perform(HapticEvent.PRESS)
                            actions.onSkipNext()
                        },
                        shape = playerControlShape,
                        containerColor = colors.secondaryControlContainer,
                        contentColor = colors.secondaryControlContent,
                        size = controlSize,
                        enabled = canControl && uiState.canSkipNext,
                    ) {
                        Icon(
                            imageVector = MetrolistIcons.Rounded.SkipNext,
                            contentDescription = stringResource(Res.string.next),
                            modifier = Modifier.size(controlSize * 0.44f),
                        )
                    }
                }

                Spacer(modifier = Modifier.height(if (isCompactHeight) 10.dp else 14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(gap),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    RhythmControlButton(
                        onClick = {
                            haptics.perform(HapticEvent.PRESS)
                            actions.onSkipPrevious()
                        },
                        shape = playerControlShape,
                        containerColor = colors.secondaryControlContainer,
                        contentColor = colors.secondaryControlContent,
                        size = controlSize,
                        enabled = canControl,
                    ) {
                        Icon(
                            imageVector = MetrolistIcons.Rounded.SkipPrevious,
                            contentDescription = stringResource(Res.string.previous),
                            modifier = Modifier.size(controlSize * 0.44f),
                        )
                    }

                    RhythmPlayerSeekSection(
                        progressController = progressController,
                        isPlaying = isPlaying,
                        isBuffering = isBuffering && !isListenTogetherGuest,
                        isLive = uiState.isLive,
                        canSeek = canControl,
                        showSeekIntervalChips = !isCompactWidth && !isLandscapeTwoPane,
                        showRemainingTime = showRemainingTime,
                        onToggleRemainingTime = { showRemainingTime = !showRemainingTime },
                        colors = colors,
                        usePillTimers = false,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }

        val bottomPillBar = @Composable {
            RhythmPlayerBottomPill(
                isExpressive = true,
                isTablet = isTablet,
                isLyricsVisible = uiState.isLyricsVisible,
                isShuffleOn = uiState.isShuffleOn,
                repeatMode = uiState.repeatMode,
                isSleepTimerActive = sleepTimerState.isActive,
                isCastingOrConnected = isCastingOrConnected,
                showVideoQuickToggle = settings.playerActionsAtBottom && showVideoButton && !isLandscapeTwoPane,
                isVideoModeActive = isVideoModeActive,
                canControl = canControl,
                colors = colors,
                actions = actions,
            )
        }

        Column(
            modifier =
                Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.safeDrawing)
                    .windowInsetsPadding(WindowInsets.mandatorySystemGestures.only(WindowInsetsSides.Bottom))
                    .padding(horizontal = if (isCompactWidth) 14.dp else 20.dp, vertical = 8.dp),
        ) {
            topBar()

            if (isLandscapeTwoPane) {
                Row(
                    modifier = Modifier.fillMaxWidth().weight(1f).padding(top = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(24.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    stageContent(Modifier.weight(1.05f).fillMaxHeight())

                    Column(
                        modifier = Modifier.weight(0.95f).fillMaxHeight(),
                        verticalArrangement = Arrangement.Center,
                    ) {
                        RhythmPlayerSongHeader(
                            song = song,
                            isLiked = uiState.isLiked,
                            isExpressiveTitle = true,
                            colors = colors,
                            onToggleLike = actions.onToggleLike,
                            onAlbumClick = actions.onNavigateToAlbum,
                            onArtistClick = actions.onNavigateToArtist,
                            onMoreClick = actions.onShowPlayerMenu,
                            marqueeEnabled = active,
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        transportBlock()
                        Spacer(modifier = Modifier.height(16.dp))
                        bottomPillBar()
                    }
                }
            } else {
                val portraitScroll = rememberScrollState()
                Column(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .then(
                                if (scrollsPortrait) {
                                    Modifier
                                        .nestedScroll(bottomSheetState.preUpPostDownNestedScrollConnection)
                                        .verticalScroll(portraitScroll)
                                } else {
                                    Modifier
                                },
                            ),
                    verticalArrangement = Arrangement.Bottom,
                ) {
                    if (!uiState.isLyricsExpanded || !isTablet) {
                        stageContent(
                            if (scrollsPortrait) {
                                Modifier.fillMaxWidth().height(260.dp)
                            } else {
                                Modifier.fillMaxWidth().weight(1f)
                            },
                        )
                    } else {
                        stageContent(Modifier.fillMaxWidth().weight(1f))
                    }

                    AnimatedVisibility(
                        visible = controlsVisible,
                        enter = fadeIn(tween(240)) + slideInVertically { it / 3 },
                        exit = fadeOut(tween(200)) + slideOutVertically { it / 3 },
                    ) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            Spacer(modifier = Modifier.height(if (isCompactHeight) 8.dp else 14.dp))
                            RhythmPlayerSongHeader(
                                song = song,
                                isLiked = uiState.isLiked,
                                isExpressiveTitle = true,
                                colors = colors,
                                onToggleLike = actions.onToggleLike,
                                onAlbumClick = actions.onNavigateToAlbum,
                                onArtistClick = actions.onNavigateToArtist,
                                onMoreClick = actions.onShowPlayerMenu,
                                marqueeEnabled = active,
                            )
                            Spacer(modifier = Modifier.height(if (isCompactHeight) 10.dp else 16.dp))
                            transportBlock()
                            Spacer(modifier = Modifier.height(if (isCompactHeight) 12.dp else 18.dp))
                            bottomPillBar()
                            Spacer(modifier = Modifier.height(6.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun RhythmMaterialPlayerScreen(
    viewModel: PlayerViewModel,
    uiState: PlayerViewModel.PlayerUiState,
    platform: PlayerPlatform,
    bottomSheetState: BottomSheetState,
    progressController: RhythmPlayerProgressController,
    colors: RhythmPlayerColors,
    isPlaying: Boolean,
    isBuffering: Boolean,
    isListenTogetherGuest: Boolean,
    isCastingOrConnected: Boolean,
    showVideoButton: Boolean,
    isVideoModeActive: Boolean,
    isVideoModeResolving: Boolean,
    showVideoSurface: Boolean,
    canvasSelection: RhythmCanvasSelection?,
    artworkCrossfade: PlayerArtworkCrossfade,
    seekFeedback: RhythmSeekFeedback?,
    seekFeedbackVisible: Boolean,
    sleepTimerState: SleepTimerState,
    showLyricsOffsetEditor: Boolean,
    landscapeQueueVisible: Boolean,
    queuePanelWidth: Dp,
    active: Boolean,
    positionActive: Boolean,
    actions: RhythmPlayerActions,
    modifier: Modifier = Modifier,
    overridePlayIcon: ImageVector? = null,
    overridePlayLabel: String? = null,
) {
    var showRemainingTime by rememberSaveable { mutableStateOf(false) }
    val song = uiState.currentSong
    val settings = Settings.shared
    val controlsVisible = !uiState.isLyricsExpanded || !settings.lyricsHideStatusBarInFullscreen
    val seekDurationMs = settings.seekDurationSeconds * 1_000L
    val queuePositionText =
        if (uiState.queueItems.isNotEmpty() && uiState.currentQueueIndex >= 0) {
            "${uiState.currentQueueIndex + 1} / ${uiState.queueItems.size}"
        } else {
            ""
        }
    val canControl = !isListenTogetherGuest
    val haptics = rememberMetrolistHaptics()

    BoxWithConstraints(
        modifier =
            modifier
                .fillMaxSize()
                .padding(end = if (landscapeQueueVisible) queuePanelWidth else 0.dp)
                .then(
                    if (landscapeQueueVisible) {
                        Modifier.consumeWindowInsets(WindowInsets.safeDrawing.only(WindowInsetsSides.End))
                    } else {
                        Modifier
                    },
                ),
    ) {
        val isCompactWidth = maxWidth < 360.dp
        val isCompactHeight = maxHeight < 640.dp
        val isLandscapeTwoPane = maxWidth > maxHeight && maxWidth >= 500.dp
        val isTablet = maxWidth >= 600.dp
        val scrollsPortrait = !isLandscapeTwoPane && maxHeight < 560.dp

        val stageContent = @Composable { stageModifier: Modifier ->
            AnimatedContent(
                targetState = uiState.isLyricsVisible,
                transitionSpec = { fadeIn(tween(320)).togetherWith(fadeOut(tween(240))) },
                label = "materialArtworkOrLyricsStage",
                modifier = stageModifier,
            ) { showLyrics ->
                if (showLyrics) {
                    RhythmLyricsStage(
                        viewModel = viewModel,
                        uiState = uiState,
                        platform = platform,
                        isPlaying = isPlaying,
                        isPositionActive = positionActive,
                        isCasting = isCastingOrConnected,
                        isBuffering = isBuffering,
                        colors = colors,
                        showOffsetEditor = showLyricsOffsetEditor,
                        canExpandLyrics = !isLandscapeTwoPane,
                        onShowLyricsMenu = actions.onShowLyricsMenu,
                        onToggleExpandLyrics = actions.onToggleExpandLyrics,
                        onLyricsOffsetChange = actions.onLyricsOffsetChange,
                        onDoneLyricsOffset = actions.onDoneLyricsOffset,
                    )
                } else {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        RhythmPlayerArtworkStage(
                            song = song,
                            isPlaying = isPlaying,
                            active = active,
                            showVideoSurface = showVideoSurface,
                            canvasSelection = canvasSelection,
                            platform = platform,
                            canSwipePrevious = canControl && uiState.currentQueueIndex > 0,
                            canSwipeNext = canControl && uiState.canSkipNext,
                            previousArtworkUrl = uiState.rhythmAdjacentArtworkUrl(-1),
                            nextArtworkUrl = uiState.rhythmAdjacentArtworkUrl(1),
                            artworkCrossfade = artworkCrossfade,
                            seekDurationMs = seekDurationMs,
                            seekFeedback = seekFeedback,
                            seekFeedbackVisible = seekFeedbackVisible,
                            colors = colors,
                            onSkipPrevious = actions.onSkipPrevious,
                            onSkipNext = actions.onSkipNext,
                            onSeekBy = progressController.onQuickSeekMs,
                            onToggleFullscreen = actions.onToggleFullscreen,
                            onEnterPiP = actions.onEnterPiP,
                            onRetryCanvas = actions.onRetryCanvas,
                            modifier = Modifier.fillMaxWidth(if (isTablet) 0.78f else 0.88f),
                        )
                    }
                }
            }
        }

        val materialTransport = @Composable {
            val intervalSec = RhythmSeekIntervalPolicy.sanitizeIntervalSeconds(settings.seekDurationSeconds)
            val intervalMs = intervalSec * 1_000L
            Column(modifier = Modifier.fillMaxWidth()) {
                RhythmPlayerSeekSection(
                    progressController = progressController,
                    isPlaying = isPlaying,
                    isBuffering = isBuffering && !isListenTogetherGuest,
                    isLive = uiState.isLive,
                    canSeek = canControl,
                    showSeekIntervalChips = false,
                    showRemainingTime = showRemainingTime,
                    onToggleRemainingTime = { showRemainingTime = !showRemainingTime },
                    colors = colors,
                    usePillTimers = true,
                )

                Spacer(modifier = Modifier.height(if (isCompactHeight) 10.dp else 14.dp))

                ExpressivePlayerControlGroup(
                    isPlaying = isPlaying,
                    showSeekButtons = !uiState.isLive && progressController.durationMs > 0L && !isCompactWidth,
                    canPrevious = canControl,
                    canNext = canControl && uiState.canSkipNext,
                    canSeek = canControl && !uiState.isLive && progressController.durationMs > 0L,
                    onPrevious = {
                        haptics.perform(HapticEvent.PRESS)
                        actions.onSkipPrevious()
                    },
                    onPlayPause = {
                        haptics.toggle(isPlaying)
                        actions.onTogglePlayPause()
                    },
                    onNext = {
                        haptics.perform(HapticEvent.PRESS)
                        actions.onSkipNext()
                    },
                    onSeekBack = {
                        haptics.perform(HapticEvent.PRESS)
                        progressController.onQuickSeekMs(-intervalMs)
                    },
                    onSeekForward = {
                        haptics.perform(HapticEvent.PRESS)
                        progressController.onQuickSeekMs(intervalMs)
                    },
                    isLoading = isBuffering && !isListenTogetherGuest,
                    isCompactWidth = isCompactWidth,
                    isCompactHeight = isCompactHeight,
                    seekIntervalSeconds = intervalSec,
                    colors = colors,
                    overridePlayIcon = overridePlayIcon,
                    overridePlayLabel = overridePlayLabel,
                )
            }
        }

        val bottomBar = @Composable {
            RhythmPlayerBottomPill(
                isExpressive = false,
                isTablet = isTablet,
                isLyricsVisible = uiState.isLyricsVisible,
                isShuffleOn = uiState.isShuffleOn,
                repeatMode = uiState.repeatMode,
                isSleepTimerActive = sleepTimerState.isActive,
                isCastingOrConnected = isCastingOrConnected,
                showVideoQuickToggle = settings.playerActionsAtBottom && showVideoButton && !isLandscapeTwoPane,
                isVideoModeActive = isVideoModeActive,
                canControl = canControl,
                colors = colors,
                actions = actions,
            )
        }

        Column(
            modifier =
                Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.safeDrawing)
                    .windowInsetsPadding(WindowInsets.mandatorySystemGestures.only(WindowInsetsSides.Bottom))
                    .padding(horizontal = if (isCompactWidth) 14.dp else 20.dp, vertical = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            if (!isLandscapeTwoPane) {
                Box(
                    modifier =
                        Modifier
                            .padding(top = 4.dp, bottom = 6.dp)
                            .size(width = 36.dp, height = 4.dp)
                            .clip(CircleShape)
                            .background(colors.secondaryTextColor.copy(alpha = 0.35f)),
                )
            }

            RhythmPlayerTopBar(
                onCollapse = actions.onCollapse,
                queuePositionText = queuePositionText,
                queueContextTitle = uiState.queueTitle,
                onQueueClick = actions.onOpenQueue,
                showVideoSwitch = showVideoButton && (!settings.playerActionsAtBottom || isLandscapeTwoPane),
                isVideoActive = isVideoModeActive,
                isVideoResolving = isVideoModeResolving,
                onSetVideoMode = actions.onSetVideoMode,
                showCastButton =
                    !isListenTogetherGuest && platform.supportsCasting && settings.isPlayerCastButtonVisible &&
                        (!settings.playerActionsAtBottom || isLandscapeTwoPane),
                isCastingOrConnected = isCastingOrConnected,
                onCastClick = actions.onShowCast,
                onMoreClick = actions.onShowPlayerMenu,
                colors = colors,
            )

            if (isLandscapeTwoPane) {
                Row(
                    modifier = Modifier.fillMaxWidth().weight(1f).padding(top = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(24.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    stageContent(Modifier.weight(1f).fillMaxHeight())
                    Column(
                        modifier = Modifier.weight(1f).fillMaxHeight(),
                        verticalArrangement = Arrangement.Center,
                    ) {
                        RhythmPlayerSongHeader(
                            song = song,
                            isLiked = uiState.isLiked,
                            isExpressiveTitle = false,
                            colors = colors,
                            onToggleLike = actions.onToggleLike,
                            onAlbumClick = actions.onNavigateToAlbum,
                            onArtistClick = actions.onNavigateToArtist,
                            onMoreClick = actions.onShowPlayerMenu,
                            marqueeEnabled = active,
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        materialTransport()
                        Spacer(modifier = Modifier.height(14.dp))
                        bottomBar()
                    }
                }
            } else {
                val portraitScroll = rememberScrollState()
                Column(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .then(
                                if (scrollsPortrait) {
                                    Modifier
                                        .nestedScroll(bottomSheetState.preUpPostDownNestedScrollConnection)
                                        .verticalScroll(portraitScroll)
                                } else {
                                    Modifier
                                },
                            ),
                    verticalArrangement = Arrangement.Bottom,
                ) {
                    stageContent(
                        if (scrollsPortrait) {
                            Modifier.fillMaxWidth().height(250.dp)
                        } else {
                            Modifier.fillMaxWidth().weight(1f)
                        },
                    )

                    AnimatedVisibility(
                        visible = controlsVisible,
                        enter = fadeIn(tween(240)) + slideInVertically { it / 3 },
                        exit = fadeOut(tween(200)) + slideOutVertically { it / 3 },
                    ) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            Spacer(modifier = Modifier.height(if (isCompactHeight) 8.dp else 14.dp))
                            RhythmPlayerSongHeader(
                                song = song,
                                isLiked = uiState.isLiked,
                                isExpressiveTitle = false,
                                colors = colors,
                                onToggleLike = actions.onToggleLike,
                                onAlbumClick = actions.onNavigateToAlbum,
                                onArtistClick = actions.onNavigateToArtist,
                                onMoreClick = actions.onShowPlayerMenu,
                                marqueeEnabled = active,
                            )
                            Spacer(modifier = Modifier.height(if (isCompactHeight) 10.dp else 16.dp))
                            materialTransport()
                            Spacer(modifier = Modifier.height(if (isCompactHeight) 12.dp else 18.dp))
                            bottomBar()
                            Spacer(modifier = Modifier.height(6.dp))
                        }
                    }
                }
            }
        }
    }
}

private enum class RhythmBottomPin {
    LYRICS,
    SHUFFLE,
    QUEUE,
    REPEAT,
    TIMER,
    EQUALIZER,
    CAST,
    VIDEO,
    ADD_TO_PLAYLIST,
    MORE,
}

@Composable
private fun RhythmPlayerBottomPill(
    isExpressive: Boolean,
    isTablet: Boolean,
    isLyricsVisible: Boolean,
    isShuffleOn: Boolean,
    repeatMode: Int,
    isSleepTimerActive: Boolean,
    isCastingOrConnected: Boolean,
    showVideoQuickToggle: Boolean,
    isVideoModeActive: Boolean,
    canControl: Boolean,
    colors: RhythmPlayerColors,
    actions: RhythmPlayerActions,
    modifier: Modifier = Modifier,
) {
    val haptics = rememberMetrolistHaptics()
    val pins =
        buildList {
            add(RhythmBottomPin.LYRICS)
            add(RhythmBottomPin.QUEUE)
            if (isExpressive) {
                add(RhythmBottomPin.SHUFFLE)
                add(RhythmBottomPin.REPEAT)
                if (isTablet) {
                    add(RhythmBottomPin.TIMER)
                    add(RhythmBottomPin.EQUALIZER)
                    add(RhythmBottomPin.ADD_TO_PLAYLIST)
                }
            } else {
                add(RhythmBottomPin.CAST)
                add(RhythmBottomPin.EQUALIZER)
                if (isTablet) {
                    add(RhythmBottomPin.SHUFFLE)
                    add(RhythmBottomPin.REPEAT)
                    add(RhythmBottomPin.TIMER)
                }
            }
            if (showVideoQuickToggle) add(RhythmBottomPin.VIDEO)
            add(RhythmBottomPin.MORE)
        }
    val pillMaxWidth = (pins.size * 58 + 20).dp.coerceIn(220.dp, 540.dp)

    Box(
        modifier = modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center,
    ) {
        RhythmGroupedButton(
            size = RhythmButtonSize.Small,
            isFillMaxWidth = false,
            modifier = Modifier.widthIn(max = pillMaxWidth),
        ) {
            pins.forEachIndexed { index, pin ->
                val isFirst = index == 0
                val isLast = index == pins.lastIndex
                when (pin) {
                    RhythmBottomPin.LYRICS -> {
                        RhythmDetailActionButton(
                            onClick = {
                                haptics.toggle(!isLyricsVisible)
                                actions.onToggleLyrics()
                            },
                            weight = 1f,
                            height = 44.dp,
                            isFirst = isFirst,
                            isLast = isLast,
                            type = RhythmButtonType.Tonal,
                            icon = if (isLyricsVisible) MetrolistIcons.Filled.Lyrics else MetrolistIcons.Outlined.Lyrics,
                            iconSize = 20.dp,
                            contentDescription = stringResource(Res.string.lyrics),
                            containerColor = if (isLyricsVisible) colors.activeActionContainer else colors.actionContainer,
                            contentColor = if (isLyricsVisible) colors.activeActionContent else colors.actionContent,
                        )
                    }

                    RhythmBottomPin.QUEUE -> {
                        RhythmDetailActionButton(
                            onClick = {
                                haptics.perform(HapticEvent.PRESS)
                                actions.onOpenQueue()
                            },
                            weight = 1f,
                            height = 44.dp,
                            isFirst = isFirst,
                            isLast = isLast,
                            type = RhythmButtonType.Tonal,
                            icon = MetrolistIcons.AutoMirrored.Outlined.QueueMusic,
                            iconSize = 20.dp,
                            contentDescription = stringResource(Res.string.queue),
                            containerColor = colors.actionContainer,
                            contentColor = colors.actionContent,
                        )
                    }

                    RhythmBottomPin.SHUFFLE -> {
                        RhythmDetailActionButton(
                            onClick = {
                                haptics.toggle(!isShuffleOn)
                                actions.onToggleShuffle()
                            },
                            enabled = canControl,
                            weight = 1f,
                            height = 44.dp,
                            isFirst = isFirst,
                            isLast = isLast,
                            type = RhythmButtonType.Tonal,
                            icon = MetrolistIcons.Rounded.Shuffle,
                            iconSize = 20.dp,
                            contentDescription = stringResource(Res.string.shuffle),
                            containerColor = if (isShuffleOn) colors.activeActionContainer else colors.actionContainer,
                            contentColor = if (isShuffleOn) colors.activeActionContent else colors.actionContent,
                        )
                    }

                    RhythmBottomPin.REPEAT -> {
                        val isRepeatActive = repeatMode != 0
                        RhythmDetailActionButton(
                            onClick = {
                                haptics.perform(HapticEvent.PRESS)
                                actions.onToggleRepeat()
                            },
                            enabled = canControl,
                            weight = 1f,
                            height = 44.dp,
                            isFirst = isFirst,
                            isLast = isLast,
                            type = RhythmButtonType.Tonal,
                            icon = if (repeatMode == 1) MetrolistIcons.Rounded.RepeatOne else MetrolistIcons.Rounded.Repeat,
                            iconSize = 20.dp,
                            contentDescription = stringResource(Res.string.repeat),
                            containerColor = if (isRepeatActive) colors.activeActionContainer else colors.actionContainer,
                            contentColor = if (isRepeatActive) colors.activeActionContent else colors.actionContent,
                        )
                    }

                    RhythmBottomPin.TIMER -> {
                        RhythmDetailActionButton(
                            onClick = {
                                haptics.perform(HapticEvent.PRESS)
                                actions.onShowSleepTimer()
                            },
                            enabled = canControl,
                            weight = 1f,
                            height = 44.dp,
                            isFirst = isFirst,
                            isLast = isLast,
                            type = RhythmButtonType.Tonal,
                            icon = if (isSleepTimerActive) MetrolistIcons.Filled.Bedtime else MetrolistIcons.Outlined.Bedtime,
                            iconSize = 20.dp,
                            contentDescription = stringResource(Res.string.sleep_timer),
                            containerColor = if (isSleepTimerActive) colors.activeActionContainer else colors.actionContainer,
                            contentColor = if (isSleepTimerActive) colors.activeActionContent else colors.actionContent,
                        )
                    }

                    RhythmBottomPin.EQUALIZER -> {
                        RhythmDetailActionButton(
                            onClick = {
                                haptics.perform(HapticEvent.PRESS)
                                actions.onShowEqualizer()
                            },
                            weight = 1f,
                            height = 44.dp,
                            isFirst = isFirst,
                            isLast = isLast,
                            type = RhythmButtonType.Tonal,
                            icon = MetrolistIcons.Outlined.Equalizer,
                            iconSize = 20.dp,
                            contentDescription = stringResource(Res.string.equalizer),
                            containerColor = colors.actionContainer,
                            contentColor = colors.actionContent,
                        )
                    }

                    RhythmBottomPin.CAST -> {
                        RhythmDetailActionButton(
                            onClick = {
                                haptics.perform(HapticEvent.PRESS)
                                actions.onShowCast()
                            },
                            enabled = canControl,
                            weight = 1f,
                            height = 44.dp,
                            isFirst = isFirst,
                            isLast = isLast,
                            type = RhythmButtonType.Tonal,
                            icon = if (isCastingOrConnected) MetrolistIcons.Filled.Cast else MetrolistIcons.Outlined.Cast,
                            iconSize = 20.dp,
                            contentDescription = stringResource(Res.string.cast),
                            containerColor = if (isCastingOrConnected) colors.activeActionContainer else colors.actionContainer,
                            contentColor = if (isCastingOrConnected) colors.activeActionContent else colors.actionContent,
                        )
                    }

                    RhythmBottomPin.VIDEO -> {
                        RhythmDetailActionButton(
                            onClick = {
                                haptics.toggle(!isVideoModeActive)
                                actions.onSetVideoMode(!isVideoModeActive)
                            },
                            enabled = canControl,
                            weight = 1f,
                            height = 44.dp,
                            isFirst = isFirst,
                            isLast = isLast,
                            type = RhythmButtonType.Tonal,
                            icon =
                                if (isVideoModeActive) MetrolistIcons.Filled.SmartDisplay else MetrolistIcons.Outlined.SmartDisplay,
                            iconSize = 20.dp,
                            contentDescription = stringResource(Res.string.video),
                            containerColor = if (isVideoModeActive) colors.activeActionContainer else colors.actionContainer,
                            contentColor = if (isVideoModeActive) colors.activeActionContent else colors.actionContent,
                        )
                    }

                    RhythmBottomPin.ADD_TO_PLAYLIST -> {
                        RhythmDetailActionButton(
                            onClick = {
                                haptics.perform(HapticEvent.PRESS)
                                actions.onAddToPlaylist()
                            },
                            weight = 1f,
                            height = 44.dp,
                            isFirst = isFirst,
                            isLast = isLast,
                            type = RhythmButtonType.Tonal,
                            icon = MetrolistIcons.AutoMirrored.Outlined.PlaylistAdd,
                            iconSize = 20.dp,
                            contentDescription = stringResource(Res.string.add_to_playlist),
                            containerColor = colors.actionContainer,
                            contentColor = colors.actionContent,
                        )
                    }

                    RhythmBottomPin.MORE -> {
                        RhythmDetailActionButton(
                            onClick = {
                                haptics.perform(HapticEvent.PRESS)
                                actions.onShowPlayerMenu()
                            },
                            weight = 1f,
                            height = 44.dp,
                            isFirst = isFirst,
                            isLast = isLast,
                            type = RhythmButtonType.Tonal,
                            icon = MetrolistIcons.Default.MoreHoriz,
                            iconSize = 20.dp,
                            contentDescription = stringResource(Res.string.more_options),
                            containerColor = colors.actionContainer,
                            contentColor = colors.actionContent,
                        )
                    }
                }
            }
        }
    }
}
