/*
 * Metrolist Project (C) 2026
 * Adapted from Rhythm ExpressiveMiniPlayer, MaterialMiniPlayer, MiniPlayerArtwork, MiniPlayerContent, and MiniPlayerProgress (GPL-3.0)
 */

package com.metrolist.android.ui.rhythm.player

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.media3.common.Player
import com.metrolist.android.ui.player.MusicVideoSurface
import com.metrolist.android.ui.rhythm.components.AutoScrollingTextOnDemand
import com.metrolist.android.ui.rhythm.components.ProgressStyle
import com.metrolist.android.ui.rhythm.components.StyledProgressBar
import com.metrolist.android.ui.rhythm.theme.ExpressiveShapeTarget
import com.metrolist.android.ui.rhythm.theme.rememberRhythmExpressiveShapeFor
import com.metrolist.shared.generated.resources.Res
import com.metrolist.shared.generated.resources.add_to_favorites
import com.metrolist.shared.generated.resources.add_to_playlist
import com.metrolist.shared.generated.resources.mini_player_subscribe_artist
import com.metrolist.shared.generated.resources.mini_player_unsubscribe_artist
import com.metrolist.shared.generated.resources.next
import com.metrolist.shared.generated.resources.previous
import com.metrolist.shared.generated.resources.remove_from_favorites
import com.metrolist.shared.generated.resources.unknown
import com.metrolist.shared.model.SongItem
import com.metrolist.shared.model.isLive
import com.metrolist.shared.model.previewThumbnailUrl
import com.metrolist.shared.settings.ExpressiveMiniPlayerButton
import com.metrolist.shared.settings.Settings
import com.metrolist.shared.settings.displayName
import com.metrolist.shared.settings.expressiveMiniPlayerButtons
import com.metrolist.shared.ui.LocalIsTv
import com.metrolist.shared.ui.components.CrossfadeArtwork
import com.metrolist.shared.ui.components.LiveBadge
import com.metrolist.shared.ui.components.PlayerSheetSurface
import com.metrolist.shared.ui.components.focusOutline
import com.metrolist.shared.ui.haptics.HapticEvent
import com.metrolist.shared.ui.haptics.rememberMetrolistHaptics
import com.metrolist.shared.ui.icons.MetrolistIcons
import com.metrolist.shared.ui.player.LocalPlayerPositionActive
import com.metrolist.shared.ui.tv.tvFocusHighlight
import com.metrolist.shared.utils.formatDuration
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource
import kotlin.math.abs

val RhythmExpressiveMiniPlayerHeight = 72.dp
val RhythmMaterialMiniPlayerHeight = 84.dp

private const val SWIPE_FLING_EXIT_DIVISOR = 1.8f
private const val SWIPE_SNAP_ENTRY_DIVISOR = 1.9f
private const val TABLET_WIDTH_DP = 600f
private const val EXTRA_ACTIONS_MIN_WIDTH_DP = 360f

/**
 * Rhythm-styled M3 Expressive floating pill mini-player with morphing play/pause button,
 * integrated deferred progress backdrop fill, expressive artwork shape, and horizontal track-swipe carousel physics.
 *
 * Vertical drag gestures are intentionally left unconsumed so the host BottomSheet handles
 * full-finger drag-to-expand and drag-down-to-dismiss cleanly.
 */
@Composable
fun RhythmExpressiveMiniPlayer(
    song: SongItem,
    isPlaying: Boolean,
    isPlaybackLoading: Boolean,
    isLive: Boolean,
    durationMs: Long,
    active: Boolean,
    progress: () -> Float,
    nextArtworkUrl: String?,
    artworkCrossfadeProgress: () -> Float,
    videoPlayer: Player?,
    showVideo: Boolean,
    onTogglePlayPause: () -> Unit,
    onSkipNext: () -> Unit,
    onSkipPrevious: () -> Unit,
    canSkipNext: Boolean,
    canSkipPrevious: Boolean,
    onExpand: () -> Unit,
    onDpadExpand: () -> Unit,
    swipeThresholdPx: Float,
    isLiked: Boolean,
    isArtistSubscribed: Boolean,
    onLike: (() -> Unit)?,
    onAddToPlaylist: (() -> Unit)?,
    onSubscribeToggle: (() -> Unit)?,
    modifier: Modifier = Modifier,
    backgroundColor: Color = MaterialTheme.colorScheme.surfaceContainer,
    contentColor: Color = MaterialTheme.colorScheme.onSurface,
    secondaryContentColor: Color = MaterialTheme.colorScheme.onSurfaceVariant,
    backgroundOverlay: (@Composable BoxScope.() -> Unit)? = null,
    playbackActionLabel: String? = null,
    playbackActionIcon: ImageVector? = null,
    focusRequester: FocusRequester? = null,
) {
    val windowWidthDp =
        with(LocalDensity.current) {
            LocalWindowInfo.current.containerSize.width
                .toDp()
                .value
        }
    val isTablet = windowWidthDp >= TABLET_WIDTH_DP
    val allowExtraButtons = windowWidthDp >= EXTRA_ACTIONS_MIN_WIDTH_DP
    val layoutDirection = LocalLayoutDirection.current
    val isRtl = layoutDirection == LayoutDirection.Rtl
    val haptics = rememberMetrolistHaptics()
    val settings = Settings.shared
    val buttons = settings.expressiveMiniPlayerButtons
    val cornerRadius = RhythmExpressiveMiniPlayerHeight / 2

    var trackDirection by remember { mutableStateOf(RhythmTrackChangeDirection.NONE) }
    val artworkShape = rememberRhythmExpressiveShapeFor(ExpressiveShapeTarget.MINI_PLAYER, RoundedCornerShape(14.dp))
    val integratedFillColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.34f)
    val integratedAccentColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.55f)

    RhythmMiniPlayerSurfaceShell(
        cornerRadius = cornerRadius,
        backgroundColor = backgroundColor,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f)),
        isExpressive = true,
        canSkipPrevious = canSkipPrevious,
        canSkipNext = canSkipNext,
        swipeThresholdPx = swipeThresholdPx,
        onDirectionChange = { trackDirection = it },
        onSkipNext = onSkipNext,
        onSkipPrevious = onSkipPrevious,
        onExpand = onExpand,
        onDpadExpand = onDpadExpand,
        focusRequester = focusRequester,
        modifier = modifier.height(RhythmExpressiveMiniPlayerHeight),
    ) {
        backgroundOverlay?.invoke(this)

        if (!isLive && durationMs > 0L) {
            Box(
                modifier =
                    Modifier
                        .fillMaxSize()
                        .drawBehind {
                            val fraction = progress().coerceIn(0f, 1f)
                            if (fraction > 0f) {
                                val fillWidth = size.width * fraction
                                val left = if (isRtl) size.width - fillWidth else 0f
                                drawRect(
                                    color = integratedFillColor,
                                    topLeft = Offset(left, 0f),
                                    size = Size(fillWidth, size.height),
                                )
                                val barHeightPx = 2.dp.toPx()
                                drawRect(
                                    color = integratedAccentColor,
                                    topLeft = Offset(left, size.height - barHeightPx),
                                    size = Size(fillWidth, barHeightPx),
                                )
                            }
                        },
            )
        }

        Row(
            modifier =
                Modifier
                    .fillMaxSize()
                    .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            RhythmMiniPlayerArtwork(
                song = song,
                direction = trackDirection,
                isExpressive = true,
                active = active,
                size = if (isTablet) 48.dp else 44.dp,
                shape = artworkShape,
                nextArtworkUrl = nextArtworkUrl,
                artworkCrossfadeProgress = artworkCrossfadeProgress,
                videoPlayer = videoPlayer,
                showVideo = showVideo,
            )

            Spacer(modifier = Modifier.width(12.dp))

            RhythmMiniPlayerTrackText(
                song = song,
                direction = trackDirection,
                isExpressive = true,
                isLive = isLive,
                durationMs = durationMs,
                showDuration = false,
                active = active,
                gradientEdgeColor = backgroundColor,
                titleStyle =
                    MaterialTheme.typography.bodyMedium.copy(
                        color = contentColor,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp,
                        lineHeight = 18.sp,
                    ),
                artistStyle =
                    MaterialTheme.typography.bodySmall.copy(
                        color = secondaryContentColor,
                        fontSize = 12.sp,
                        lineHeight = 15.sp,
                    ),
                modifier = Modifier.weight(1f),
            )

            Spacer(modifier = Modifier.width(8.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                buttons.forEach { button ->
                    when (button) {
                        ExpressiveMiniPlayerButton.PREVIOUS -> {
                            if (canSkipPrevious) {
                                RhythmIconActionButton(
                                    icon = MetrolistIcons.Rounded.SkipPrevious,
                                    contentDescription = stringResource(Res.string.previous),
                                    tint = contentColor,
                                    buttonSize = 32.dp,
                                    iconSize = 20.dp,
                                    onClick = {
                                        trackDirection = RhythmTrackChangeDirection.BACKWARD
                                        haptics.perform(HapticEvent.PRESS)
                                        onSkipPrevious()
                                    },
                                )
                            }
                        }

                        ExpressiveMiniPlayerButton.PLAY_PAUSE -> {
                            RhythmMorphingPlayPauseButton(
                                isPlaying = isPlaying,
                                onClick = onTogglePlayPause,
                                size = 42.dp,
                                iconSize = 20.dp,
                                isMediaLoading = isPlaybackLoading,
                                isExpressive = settings.rhythmMorphingPlayButton,
                                active = active,
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary,
                                overrideIcon = playbackActionIcon,
                                contentDescription = playbackActionLabel,
                                modifier = Modifier.testTag("mini_player_play"),
                            )
                        }

                        ExpressiveMiniPlayerButton.NEXT -> {
                            RhythmTonalNextButton(
                                enabled = canSkipNext,
                                tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                buttonSize = 36.dp,
                                iconSize = 18.dp,
                                onClick = {
                                    trackDirection = RhythmTrackChangeDirection.FORWARD
                                    haptics.perform(HapticEvent.PRESS)
                                    onSkipNext()
                                },
                                modifier = Modifier.testTag("mini_player_skip_next"),
                            )
                        }

                        ExpressiveMiniPlayerButton.LIKE -> {
                            if (allowExtraButtons && onLike != null) {
                                RhythmIconActionButton(
                                    icon = if (isLiked) MetrolistIcons.Filled.Favorite else MetrolistIcons.Outlined.FavoriteBorder,
                                    contentDescription =
                                        stringResource(
                                            if (isLiked) Res.string.remove_from_favorites else Res.string.add_to_favorites,
                                        ),
                                    tint = if (isLiked) MaterialTheme.colorScheme.error else contentColor,
                                    buttonSize = 32.dp,
                                    iconSize = 18.dp,
                                    onClick = {
                                        haptics.toggle(!isLiked)
                                        onLike()
                                    },
                                )
                            }
                        }

                        ExpressiveMiniPlayerButton.PLAYLIST -> {
                            if (allowExtraButtons && onAddToPlaylist != null) {
                                RhythmIconActionButton(
                                    icon = MetrolistIcons.AutoMirrored.Outlined.PlaylistAdd,
                                    contentDescription = stringResource(Res.string.add_to_playlist),
                                    tint = contentColor,
                                    buttonSize = 32.dp,
                                    iconSize = 18.dp,
                                    onClick = {
                                        haptics.perform(HapticEvent.PRESS)
                                        onAddToPlaylist()
                                    },
                                )
                            }
                        }

                        ExpressiveMiniPlayerButton.SUBSCRIBE -> {
                            if (allowExtraButtons && onSubscribeToggle != null) {
                                RhythmIconActionButton(
                                    icon =
                                        if (isArtistSubscribed) {
                                            MetrolistIcons.Filled.PersonRemove
                                        } else {
                                            MetrolistIcons.Filled.PersonAdd
                                        },
                                    contentDescription =
                                        stringResource(
                                            if (isArtistSubscribed) {
                                                Res.string.mini_player_unsubscribe_artist
                                            } else {
                                                Res.string.mini_player_subscribe_artist
                                            },
                                        ),
                                    tint = if (isArtistSubscribed) MaterialTheme.colorScheme.primary else contentColor,
                                    buttonSize = 32.dp,
                                    iconSize = 18.dp,
                                    onClick = {
                                        haptics.toggle(!isArtistSubscribed)
                                        onSubscribeToggle()
                                    },
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Rhythm-styled Material 3 card mini-player featuring a top drag handle,
 * user-configurable styled linear/wavy progress bar, expressive artwork, duration badge,
 * quick actions, morphing play/pause button, and horizontal track-swipe physics.
 */
@Composable
fun RhythmMaterialMiniPlayer(
    song: SongItem,
    isPlaying: Boolean,
    isPlaybackLoading: Boolean,
    isLive: Boolean,
    durationMs: Long,
    active: Boolean,
    progress: () -> Float,
    nextArtworkUrl: String?,
    artworkCrossfadeProgress: () -> Float,
    videoPlayer: Player?,
    showVideo: Boolean,
    onTogglePlayPause: () -> Unit,
    onSkipNext: () -> Unit,
    onSkipPrevious: () -> Unit,
    canSkipNext: Boolean,
    canSkipPrevious: Boolean,
    onExpand: () -> Unit,
    onDpadExpand: () -> Unit,
    swipeThresholdPx: Float,
    isLiked: Boolean,
    isArtistSubscribed: Boolean,
    onLike: (() -> Unit)?,
    onAddToPlaylist: (() -> Unit)?,
    onSubscribeToggle: (() -> Unit)?,
    modifier: Modifier = Modifier,
    backgroundColor: Color = MaterialTheme.colorScheme.surfaceContainer,
    contentColor: Color = MaterialTheme.colorScheme.onSurface,
    secondaryContentColor: Color = MaterialTheme.colorScheme.onSurfaceVariant,
    backgroundOverlay: (@Composable BoxScope.() -> Unit)? = null,
    playbackActionLabel: String? = null,
    playbackActionIcon: ImageVector? = null,
    focusRequester: FocusRequester? = null,
) {
    val windowWidthDp =
        with(LocalDensity.current) {
            LocalWindowInfo.current.containerSize.width
                .toDp()
                .value
        }
    val isTablet = windowWidthDp >= TABLET_WIDTH_DP
    val allowExtraButtons = windowWidthDp >= EXTRA_ACTIONS_MIN_WIDTH_DP
    val haptics = rememberMetrolistHaptics()
    val settings = Settings.shared

    var trackDirection by remember { mutableStateOf(RhythmTrackChangeDirection.NONE) }
    val artworkShape = rememberRhythmExpressiveShapeFor(ExpressiveShapeTarget.MINI_PLAYER, RoundedCornerShape(12.dp))
    val progressStyle = ProgressStyle.fromStorage(settings.rhythmMiniPlayerProgressStyle)
    val progressBarHeight =
        when (progressStyle) {
            ProgressStyle.WAVY -> 10.dp
            ProgressStyle.THICK -> 5.dp
            ProgressStyle.ROUNDED -> 4.dp
            ProgressStyle.SEGMENTED -> 4.dp
            ProgressStyle.DOTS -> 6.dp
            ProgressStyle.THIN -> 2.dp
            ProgressStyle.NORMAL, ProgressStyle.GRADIENT -> 3.dp
        }

    RhythmMiniPlayerSurfaceShell(
        cornerRadius = 24.dp,
        backgroundColor = backgroundColor,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.28f)),
        isExpressive = false,
        canSkipPrevious = canSkipPrevious,
        canSkipNext = canSkipNext,
        swipeThresholdPx = swipeThresholdPx,
        onDirectionChange = { trackDirection = it },
        onSkipNext = onSkipNext,
        onSkipPrevious = onSkipPrevious,
        onExpand = onExpand,
        onDpadExpand = onDpadExpand,
        focusRequester = focusRequester,
        modifier = modifier.height(RhythmMaterialMiniPlayerHeight),
    ) {
        backgroundOverlay?.invoke(this)

        Column(modifier = Modifier.fillMaxSize()) {
            Spacer(modifier = Modifier.height(6.dp))

            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center,
            ) {
                Box(
                    modifier =
                        Modifier
                            .size(width = 36.dp, height = 4.dp)
                            .clip(CircleShape)
                            .background(contentColor.copy(alpha = 0.24f)),
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            Box(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                        .padding(horizontal = 18.dp),
                contentAlignment = Alignment.Center,
            ) {
                StyledProgressBar(
                    valueProvider = if (isLive) ({ 1f }) else progress,
                    style = progressStyle,
                    modifier = Modifier.fillMaxWidth(),
                    progressColor = MaterialTheme.colorScheme.primary,
                    trackColor = contentColor.copy(alpha = 0.12f),
                    height = progressBarHeight,
                    isPlaying = isPlaying && !isLive,
                    animated = active && isPlaying && !isLive,
                    waveAmplitudeWhenPlaying = 2.dp,
                    waveLength = 24.dp,
                )
            }

            Row(
                modifier =
                    Modifier
                        .fillMaxSize()
                        .padding(horizontal = 12.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                RhythmMiniPlayerArtwork(
                    song = song,
                    direction = trackDirection,
                    isExpressive = false,
                    active = active,
                    size = if (isTablet) 48.dp else 44.dp,
                    shape = artworkShape,
                    nextArtworkUrl = nextArtworkUrl,
                    artworkCrossfadeProgress = artworkCrossfadeProgress,
                    videoPlayer = videoPlayer,
                    showVideo = showVideo,
                )

                Spacer(modifier = Modifier.width(12.dp))

                RhythmMiniPlayerTrackText(
                    song = song,
                    direction = trackDirection,
                    isExpressive = false,
                    isLive = isLive,
                    durationMs = durationMs,
                    showDuration = true,
                    active = active,
                    gradientEdgeColor = backgroundColor,
                    titleStyle =
                        MaterialTheme.typography.bodyMedium.copy(
                            color = contentColor,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.sp,
                            lineHeight = 17.sp,
                        ),
                    artistStyle =
                        MaterialTheme.typography.bodySmall.copy(
                            color = secondaryContentColor,
                            fontSize = 12.sp,
                            lineHeight = 15.sp,
                        ),
                    modifier = Modifier.weight(1f),
                )

                Spacer(modifier = Modifier.width(6.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    if (allowExtraButtons && settings.showMiniPlayerPlaylistButton && onAddToPlaylist != null) {
                        RhythmIconActionButton(
                            icon = MetrolistIcons.AutoMirrored.Outlined.PlaylistAdd,
                            contentDescription = stringResource(Res.string.add_to_playlist),
                            tint = secondaryContentColor,
                            buttonSize = 30.dp,
                            iconSize = 18.dp,
                            onClick = {
                                haptics.perform(HapticEvent.PRESS)
                                onAddToPlaylist()
                            },
                        )
                    }

                    if (allowExtraButtons && settings.showMiniPlayerSubscribeButton && onSubscribeToggle != null) {
                        RhythmIconActionButton(
                            icon =
                                if (isArtistSubscribed) {
                                    MetrolistIcons.Filled.PersonRemove
                                } else {
                                    MetrolistIcons.Filled.PersonAdd
                                },
                            contentDescription =
                                stringResource(
                                    if (isArtistSubscribed) {
                                        Res.string.mini_player_unsubscribe_artist
                                    } else {
                                        Res.string.mini_player_subscribe_artist
                                    },
                                ),
                            tint = if (isArtistSubscribed) MaterialTheme.colorScheme.primary else secondaryContentColor,
                            buttonSize = 30.dp,
                            iconSize = 18.dp,
                            onClick = {
                                haptics.toggle(!isArtistSubscribed)
                                onSubscribeToggle()
                            },
                        )
                    }

                    if (allowExtraButtons && settings.showMiniPlayerLikeButton && onLike != null) {
                        RhythmIconActionButton(
                            icon = if (isLiked) MetrolistIcons.Filled.Favorite else MetrolistIcons.Outlined.FavoriteBorder,
                            contentDescription =
                                stringResource(
                                    if (isLiked) Res.string.remove_from_favorites else Res.string.add_to_favorites,
                                ),
                            tint = if (isLiked) MaterialTheme.colorScheme.error else secondaryContentColor,
                            buttonSize = 30.dp,
                            iconSize = 18.dp,
                            onClick = {
                                haptics.toggle(!isLiked)
                                onLike()
                            },
                        )
                    }

                    Spacer(modifier = Modifier.width(2.dp))

                    RhythmMorphingPlayPauseButton(
                        isPlaying = isPlaying,
                        onClick = onTogglePlayPause,
                        size = 42.dp,
                        iconSize = 20.dp,
                        isMediaLoading = isPlaybackLoading,
                        isExpressive = settings.rhythmMorphingPlayButton,
                        active = active,
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                        overrideIcon = playbackActionIcon,
                        contentDescription = playbackActionLabel,
                        modifier = Modifier.testTag("mini_player_play"),
                    )

                    Spacer(modifier = Modifier.width(2.dp))

                    RhythmTonalNextButton(
                        enabled = canSkipNext,
                        tint = MaterialTheme.colorScheme.onSecondaryContainer,
                        containerColor = MaterialTheme.colorScheme.secondaryContainer,
                        buttonSize = 36.dp,
                        iconSize = 18.dp,
                        onClick = {
                            trackDirection = RhythmTrackChangeDirection.FORWARD
                            haptics.perform(HapticEvent.PRESS)
                            onSkipNext()
                        },
                        modifier = Modifier.testTag("mini_player_skip_next"),
                    )
                }
            }
        }
    }
}

@Composable
private fun RhythmMiniPlayerSurfaceShell(
    cornerRadius: Dp,
    backgroundColor: Color,
    border: BorderStroke?,
    isExpressive: Boolean,
    canSkipPrevious: Boolean,
    canSkipNext: Boolean,
    swipeThresholdPx: Float,
    onDirectionChange: (RhythmTrackChangeDirection) -> Unit,
    onSkipNext: () -> Unit,
    onSkipPrevious: () -> Unit,
    onExpand: () -> Unit,
    onDpadExpand: () -> Unit,
    focusRequester: FocusRequester?,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    val isTv = LocalIsTv.current
    val motionConfig = RhythmMiniPlayerMotion.resolveConfig(isExpressive = isExpressive)
    val carouselOffsetX = remember { Animatable(0f) }
    var isCarouselFlinging by remember { mutableStateOf(false) }
    var widthPx by remember { mutableFloatStateOf(0f) }

    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()
    val isPressed by interactionSource.collectIsPressedAsState()
    val pressScale by animateFloatAsState(
        targetValue = if (isPressed) motionConfig.pressScale else 1f,
        animationSpec = motionConfig.fastSpatialSpring,
        label = "rhythmMiniPlayerPressScale",
    )

    val previousLabel = stringResource(Res.string.previous)
    val nextLabel = stringResource(Res.string.next)
    val shape = RoundedCornerShape(cornerRadius)

    PlayerSheetSurface(
        modifier =
            modifier
                .fillMaxWidth()
                .onSizeChanged { widthPx = it.width.toFloat() }
                .graphicsLayer {
                    translationX = carouselOffsetX.value
                    scaleX = pressScale
                    scaleY = pressScale
                }.clip(shape)
                .then(if (!isTv && focusRequester != null) Modifier.focusRequester(focusRequester) else Modifier)
                .focusProperties { canFocus = !isTv }
                .tvFocusHighlight(shape, scale = 1f)
                .testTag("mini_player_card")
                .focusOutline(shape, borderWidth = 4.dp)
                .rhythmCarouselSwipe(
                    carouselOffsetX = carouselOffsetX,
                    containerWidthPx = widthPx,
                    swipeThresholdPx = swipeThresholdPx,
                    isExpressive = isExpressive,
                    canSkipNext = canSkipNext,
                    canSkipPrevious = canSkipPrevious,
                    onDirectionChange = onDirectionChange,
                    onSkipNext = onSkipNext,
                    onSkipPrevious = onSkipPrevious,
                    onFlingStateChange = { isCarouselFlinging = it },
                ).onPreviewKeyEvent { event ->
                    if (isFocused && event.type == KeyEventType.KeyUp && (event.key == Key.Enter || event.key == Key.DirectionCenter)) {
                        onDpadExpand()
                        true
                    } else {
                        false
                    }
                }.clickable(
                    interactionSource = interactionSource,
                    indication = null,
                    enabled = !isCarouselFlinging,
                    onClick = onExpand,
                ).semantics {
                    selected = isFocused
                    customActions =
                        buildList {
                            if (canSkipPrevious) {
                                add(
                                    CustomAccessibilityAction(previousLabel) {
                                        onDirectionChange(RhythmTrackChangeDirection.BACKWARD)
                                        onSkipPrevious()
                                        true
                                    },
                                )
                            }
                            if (canSkipNext) {
                                add(
                                    CustomAccessibilityAction(nextLabel) {
                                        onDirectionChange(RhythmTrackChangeDirection.FORWARD)
                                        onSkipNext()
                                        true
                                    },
                                )
                            }
                        }
                },
        cornerRadius = cornerRadius,
        elevation = 6.dp,
        color = backgroundColor,
        border = border,
        expressive = isExpressive,
    ) {
        Box(modifier = Modifier.fillMaxSize(), content = content)
    }
}

private fun Modifier.rhythmCarouselSwipe(
    carouselOffsetX: Animatable<Float, *>,
    containerWidthPx: Float,
    swipeThresholdPx: Float,
    isExpressive: Boolean,
    canSkipNext: Boolean,
    canSkipPrevious: Boolean,
    onDirectionChange: (RhythmTrackChangeDirection) -> Unit,
    onSkipNext: () -> Unit,
    onSkipPrevious: () -> Unit,
    onFlingStateChange: (Boolean) -> Unit,
): Modifier =
    composed {
        val layoutDirection = LocalLayoutDirection.current
        val isRtl = layoutDirection == LayoutDirection.Rtl
        val haptics = rememberMetrolistHaptics()
        val coroutineScope = rememberCoroutineScope()

        val latestCanNext by rememberUpdatedState(canSkipNext)
        val latestCanPrevious by rememberUpdatedState(canSkipPrevious)
        val latestOnNext by rememberUpdatedState(onSkipNext)
        val latestOnPrevious by rememberUpdatedState(onSkipPrevious)
        val latestOnDirection by rememberUpdatedState(onDirectionChange)
        val latestOnFlingChange by rememberUpdatedState(onFlingStateChange)
        val fallbackWidthPx = with(LocalDensity.current) { 360.dp.toPx() }
        val flingSpanPx = (if (containerWidthPx > 0f) containerWidthPx else fallbackWidthPx)

        pointerInput(isRtl, swipeThresholdPx, isExpressive) {
            var midpointHapticSent = false

            detectHorizontalDragGestures(
                onDragStart = {
                    midpointHapticSent = false
                },
                onHorizontalDrag = { change, dragAmount ->
                    val rtlAdjustedDrag = if (isRtl) -dragAmount else dragAmount
                    val nextDragOffset =
                        if ((rtlAdjustedDrag < 0f && !latestCanNext && carouselOffsetX.value <= 0f) ||
                            (rtlAdjustedDrag > 0f && !latestCanPrevious && carouselOffsetX.value >= 0f)
                        ) {
                            dragAmount * 0.25f
                        } else {
                            dragAmount
                        }
                    change.consume()
                    coroutineScope.launch {
                        val updated = carouselOffsetX.value + nextDragOffset
                        carouselOffsetX.snapTo(updated)
                        if (!midpointHapticSent && abs(updated) >= swipeThresholdPx * 0.5f) {
                            midpointHapticSent = true
                            haptics.perform(HapticEvent.PRESS)
                        }
                    }
                },
                onDragCancel = {
                    coroutineScope.launch {
                        carouselOffsetX.animateTo(
                            targetValue = 0f,
                            animationSpec =
                                spring(
                                    dampingRatio = RhythmMiniPlayerMotionTokens.EXPRESSIVE_SPATIAL_DAMPING,
                                    stiffness = RhythmMiniPlayerMotionTokens.EXPRESSIVE_SPATIAL_STIFFNESS,
                                ),
                        )
                    }
                },
                onDragEnd = {
                    val visualDelta = if (isRtl) -carouselOffsetX.value else carouselOffsetX.value
                    val shouldNext = visualDelta <= -swipeThresholdPx && latestCanNext
                    val shouldPrevious = visualDelta >= swipeThresholdPx && latestCanPrevious

                    coroutineScope.launch {
                        if (shouldNext || shouldPrevious) {
                            latestOnFlingChange(true)
                            haptics.perform(HapticEvent.CONFIRM)
                            val exitDir =
                                if (shouldNext) {
                                    if (isRtl) 1f else -1f
                                } else {
                                    if (isRtl) -1f else 1f
                                }
                            latestOnDirection(
                                if (shouldNext) RhythmTrackChangeDirection.FORWARD else RhythmTrackChangeDirection.BACKWARD,
                            )
                            carouselOffsetX.animateTo(
                                targetValue = exitDir * (flingSpanPx / SWIPE_FLING_EXIT_DIVISOR),
                                animationSpec =
                                    tween(
                                        durationMillis = 160,
                                        easing = RhythmMiniPlayerMotionTokens.EasingEmphasizedDecelerate,
                                    ),
                            )
                            if (shouldNext) latestOnNext() else latestOnPrevious()
                            carouselOffsetX.snapTo(-exitDir * (flingSpanPx / SWIPE_SNAP_ENTRY_DIVISOR))
                            carouselOffsetX.animateTo(
                                targetValue = 0f,
                                animationSpec =
                                    spring(
                                        dampingRatio = RhythmMiniPlayerMotionTokens.EXPRESSIVE_SPATIAL_DAMPING,
                                        stiffness = RhythmMiniPlayerMotionTokens.EXPRESSIVE_SPATIAL_STIFFNESS,
                                    ),
                            )
                            latestOnFlingChange(false)
                        } else {
                            carouselOffsetX.animateTo(
                                targetValue = 0f,
                                animationSpec =
                                    spring(
                                        dampingRatio = RhythmMiniPlayerMotionTokens.EXPRESSIVE_SPATIAL_DAMPING,
                                        stiffness = RhythmMiniPlayerMotionTokens.EXPRESSIVE_SPATIAL_STIFFNESS,
                                    ),
                            )
                        }
                    }
                },
            )
        }
    }

@Composable
private fun RhythmMiniPlayerArtwork(
    song: SongItem,
    direction: RhythmTrackChangeDirection,
    isExpressive: Boolean,
    active: Boolean,
    size: Dp,
    shape: Shape,
    nextArtworkUrl: String?,
    artworkCrossfadeProgress: () -> Float,
    videoPlayer: Player?,
    showVideo: Boolean,
) {
    val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl

    Box(
        modifier =
            Modifier
                .size(size)
                .clip(shape)
                .background(MaterialTheme.colorScheme.surfaceContainerHighest),
        contentAlignment = Alignment.Center,
    ) {
        if (showVideo && videoPlayer != null) {
            CompositionLocalProvider(LocalPlayerPositionActive provides active) {
                MusicVideoSurface(
                    player = videoPlayer,
                    artworkUrl = song.previewThumbnailUrl,
                    modifier = Modifier.fillMaxSize(),
                    cornerRadius = 0.dp,
                    fillContainer = true,
                    showControls = false,
                )
            }
        } else {
            AnimatedContent(
                targetState = song,
                contentKey = { it.id },
                transitionSpec = {
                    RhythmMiniPlayerMotion.createTrackTransition(
                        direction = direction,
                        isExpressive = isExpressive,
                        isRtl = isRtl,
                    )
                },
                label = "rhythmMiniPlayerArtworkTransition",
            ) { targetSong ->
                CrossfadeArtwork(
                    currentUrl = targetSong.previewThumbnailUrl,
                    nextUrl = nextArtworkUrl,
                    progress = artworkCrossfadeProgress,
                    contentDescription = targetSong.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                    animate = active,
                )
            }
        }
    }
}

@Composable
private fun RhythmMiniPlayerTrackText(
    song: SongItem,
    direction: RhythmTrackChangeDirection,
    isExpressive: Boolean,
    isLive: Boolean,
    durationMs: Long,
    showDuration: Boolean,
    active: Boolean,
    gradientEdgeColor: Color,
    titleStyle: TextStyle,
    artistStyle: TextStyle,
    modifier: Modifier = Modifier,
) {
    val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val unknownArtist = stringResource(Res.string.unknown)

    AnimatedContent(
        targetState = song,
        contentKey = { it.id },
        transitionSpec = {
            RhythmMiniPlayerMotion.createTrackTransition(
                direction = direction,
                isExpressive = isExpressive,
                isRtl = isRtl,
            )
        },
        modifier = modifier,
        label = "rhythmMiniPlayerMetadataTransition",
    ) { targetSong ->
        val artistNames = targetSong.artists.joinToString { it.displayName }.takeIf { it.isNotBlank() } ?: unknownArtist
        val songIsLive = isLive || targetSong.isLive

        Column(verticalArrangement = Arrangement.spacedBy(2.dp, Alignment.CenterVertically)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                if (songIsLive) {
                    LiveBadge(compact = true)
                }
                AutoScrollingTextOnDemand(
                    text = targetSong.title,
                    gradientEdgeColor = gradientEdgeColor,
                    style = titleStyle,
                    marqueeEnabled = active,
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                AutoScrollingTextOnDemand(
                    text = artistNames,
                    gradientEdgeColor = gradientEdgeColor,
                    style = artistStyle,
                    marqueeEnabled = active,
                    modifier = Modifier.weight(1f, fill = false),
                )
                if (showDuration && !songIsLive && durationMs > 0L) {
                    Text(
                        text = "• ${formatDuration(durationMs)}",
                        style = artistStyle,
                        maxLines = 1,
                    )
                }
            }
        }
    }
}

@Composable
private fun RhythmIconActionButton(
    icon: ImageVector,
    contentDescription: String,
    tint: Color,
    buttonSize: Dp,
    iconSize: Dp,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    IconButton(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.size(buttonSize),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = tint,
            modifier = Modifier.size(iconSize),
        )
    }
}

@Composable
private fun RhythmTonalNextButton(
    enabled: Boolean,
    tint: Color,
    containerColor: Color,
    buttonSize: Dp,
    iconSize: Dp,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val nextLabel = stringResource(Res.string.next)
    FilledTonalIconButton(
        onClick = onClick,
        enabled = enabled,
        shape = CircleShape,
        colors =
            IconButtonDefaults.filledTonalIconButtonColors(
                containerColor = containerColor,
                contentColor = tint,
                disabledContainerColor = containerColor.copy(alpha = 0.38f),
                disabledContentColor = tint.copy(alpha = 0.38f),
            ),
        modifier =
            modifier
                .size(buttonSize)
                .alpha(if (enabled) 1f else 0.55f),
    ) {
        Icon(
            imageVector = MetrolistIcons.Rounded.SkipNext,
            contentDescription = nextLabel,
            modifier = Modifier.size(iconSize),
        )
    }
}
