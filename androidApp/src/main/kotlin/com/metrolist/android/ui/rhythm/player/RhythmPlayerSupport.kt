/*
 * Metrolist Project (C) 2026
 * Adapted from Rhythm ExpressivePlayerPolicy, SeekIntervalPolicy, RhythmControlButton, and ExpressiveComponents (GPL-3.0)
 */

@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package com.metrolist.android.ui.rhythm.player

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonGroup
import androidx.compose.material3.ButtonGroupDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ToggleButton
import androidx.compose.material3.ToggleButtonDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.State
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.metrolist.android.ui.rhythm.components.AutoScrollingTextOnDemand
import com.metrolist.android.ui.rhythm.components.M3CircularLoader
import com.metrolist.android.ui.rhythm.components.M3LinearLoader
import com.metrolist.android.ui.rhythm.components.ProgressStyle
import com.metrolist.android.ui.rhythm.components.StyledProgressBar
import com.metrolist.android.ui.rhythm.components.ThumbStyle
import com.metrolist.android.ui.rhythm.components.WaveSlider
import com.metrolist.android.ui.rhythm.components.styledProgressBarContainerHeight
import com.metrolist.android.ui.rhythm.theme.ExpressiveShapeTarget
import com.metrolist.android.ui.rhythm.theme.isNonConvexRhythmOutline
import com.metrolist.android.ui.rhythm.theme.rememberRhythmExpressiveShapeFor
import com.metrolist.android.ui.rhythm.theme.safeRhythmShadowElevation
import com.metrolist.shared.api.artwork.CanvasContentSource
import com.metrolist.shared.api.artwork.animatedArtworkSource
import com.metrolist.shared.api.artwork.animatedCoverCacheQuality
import com.metrolist.shared.api.artwork.selectAnimatedCoverUrl
import com.metrolist.shared.generated.resources.Res
import com.metrolist.shared.generated.resources.action_like
import com.metrolist.shared.generated.resources.album_art
import com.metrolist.shared.generated.resources.cast
import com.metrolist.shared.generated.resources.collapse
import com.metrolist.shared.generated.resources.fullscreen
import com.metrolist.shared.generated.resources.local
import com.metrolist.shared.generated.resources.lyrics_auto_scroll_btn
import com.metrolist.shared.generated.resources.lyrics_not_found
import com.metrolist.shared.generated.resources.lyrics_provided_by
import com.metrolist.shared.generated.resources.menu_seek_backward
import com.metrolist.shared.generated.resources.menu_seek_forward
import com.metrolist.shared.generated.resources.more_lyrics_options
import com.metrolist.shared.generated.resources.more_options
import com.metrolist.shared.generated.resources.next
import com.metrolist.shared.generated.resources.now_playing
import com.metrolist.shared.generated.resources.pause
import com.metrolist.shared.generated.resources.play
import com.metrolist.shared.generated.resources.previous
import com.metrolist.shared.generated.resources.seek_feedback_description
import com.metrolist.shared.generated.resources.seek_feedback_seconds
import com.metrolist.shared.generated.resources.song
import com.metrolist.shared.generated.resources.unknown
import com.metrolist.shared.generated.resources.unlike
import com.metrolist.shared.generated.resources.video
import com.metrolist.shared.model.lyricsCuratorUrl
import com.metrolist.shared.model.lyricsProviderUrl
import com.metrolist.shared.playback.PendingSeekPosition
import com.metrolist.shared.playback.interpolatePlaybackPosition
import com.metrolist.shared.repository.isLocalLyricsProvider
import com.metrolist.shared.settings.PlayerBackgroundStyle
import com.metrolist.shared.settings.Settings
import com.metrolist.shared.settings.displayName
import com.metrolist.shared.ui.components.CrossfadeArtwork
import com.metrolist.shared.ui.components.LiveBadge
import com.metrolist.shared.ui.components.lyrics.LyricsOffsetEditor
import com.metrolist.shared.ui.components.lyrics.LyricsView
import com.metrolist.shared.ui.components.sliders.collectPlaybackDisplayState
import com.metrolist.shared.ui.components.sliders.progressAtPixel
import com.metrolist.shared.ui.components.sliders.rememberPendingSeekPosition
import com.metrolist.shared.ui.haptics.HapticEvent
import com.metrolist.shared.ui.haptics.rememberMetrolistHaptics
import com.metrolist.shared.ui.icons.MetrolistIcons
import com.metrolist.shared.ui.player.PlayerArtworkCrossfade
import com.metrolist.shared.ui.player.PlayerPlatform
import com.metrolist.shared.utils.formatDuration
import com.metrolist.shared.viewmodels.PlayerViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource
import kotlin.math.abs

@Immutable
data class RhythmPlayerContentState(
    val isVisible: Boolean,
    val isSettled: Boolean,
    val isActive: Boolean,
    val isPositionActive: Boolean,
)

fun resolveRhythmPlayerContentState(
    isContentVisible: Boolean,
    isSettledExpanded: Boolean,
    isScreenVisible: Boolean,
    isInPipMode: Boolean,
): RhythmPlayerContentState {
    val visible = isContentVisible && !isInPipMode
    val settled = visible && isSettledExpanded
    return RhythmPlayerContentState(visible, settled, settled && isScreenVisible, visible && isScreenVisible)
}

@Composable
fun <T> StateFlow<T>.collectWhileRhythmPlayerActive(active: Boolean): State<T> = collectPlaybackDisplayState(active) { it }

object RhythmSeekIntervalPolicy {
    val VALID_INTERVALS_SECONDS: List<Int> = listOf(5, 10, 15, 30)
    const val DEFAULT_INTERVAL_SECONDS: Int = 10

    fun sanitizeIntervalSeconds(seconds: Int): Int =
        if (seconds in VALID_INTERVALS_SECONDS) {
            seconds
        } else {
            VALID_INTERVALS_SECONDS.minByOrNull { abs(it - seconds) } ?: DEFAULT_INTERVAL_SECONDS
        }
}

@Stable
data class RhythmSeekFeedback(
    val deltaMs: Long,
    val nonce: Int,
)

@Stable
data class RhythmPlayerProgressController(
    val progress: () -> Float,
    val bufferedProgress: Float,
    val displayedSecond: Long,
    val durationMs: Long,
    val isScrubbing: Boolean,
    val onScrub: (Float) -> Unit,
    val onScrubFinished: (Float) -> Unit,
    val onQuickSeekMs: (Long) -> Unit,
)

/**
 * Coordinates deferred 60fps progress reads with Metrolist's pending-seek target hold
 * so scrubbing never snaps backward before Media3 acknowledges the target timestamp.
 */
@Composable
fun rememberRhythmPlayerProgress(
    viewModel: PlayerViewModel,
    songId: String?,
    durationMs: Long,
    isPlaying: Boolean,
    isPlaybackLoading: Boolean,
    isLive: Boolean,
    isCasting: Boolean,
    canSeek: Boolean,
    active: Boolean,
    positionActive: Boolean,
): RhythmPlayerProgressController {
    val currentPosition by key(songId) { viewModel.currentPosition.collectWhileRhythmPlayerActive(positionActive) }
    val playbackSpeed by viewModel.playbackSpeed.collectWhileRhythmPlayerActive(positionActive)
    val bufferedRaw by viewModel.bufferedProgress.collectWhileRhythmPlayerActive(positionActive)
    val interpolationSpeed = if (isCasting) 1f else playbackSpeed
    val isProgressAnimating = active && isPlaying && !isPlaybackLoading && !isLive

    val latestPosition by rememberUpdatedState(currentPosition)
    val latestSpeed by rememberUpdatedState(interpolationSpeed)
    val latestDuration by rememberUpdatedState(durationMs)
    val haptics = rememberMetrolistHaptics()
    val density = LocalDensity.current
    val trackWidthFallbackPx = with(density) { 320.dp.toPx().toInt() }

    val displayedPosition by
        produceState(
            currentPosition,
            songId,
            durationMs,
            interpolationSpeed,
            isProgressAnimating,
            currentPosition.takeUnless { isProgressAnimating },
        ) {
            value = currentPosition
            if (isProgressAnimating) {
                var sampledPosition = currentPosition
                var sampleFrameNanos = 0L
                while (true) {
                    withFrameNanos { frameNanos ->
                        val newSample = latestPosition
                        if (newSample != sampledPosition || sampleFrameNanos == 0L) {
                            sampledPosition = newSample
                            sampleFrameNanos = frameNanos
                        }
                        value =
                            interpolatePlaybackPosition(
                                sampledPositionMs = sampledPosition,
                                elapsedRealtimeMs = (frameNanos - sampleFrameNanos) / 1_000_000L,
                                playbackSpeed = latestSpeed,
                                durationMs = latestDuration,
                            )
                    }
                }
            }
        }

    var sliderValue by remember(songId, durationMs, isLive) { mutableFloatStateOf(0f) }
    var isDraggingSlider by remember(songId, durationMs, isLive) { mutableStateOf(false) }
    var pendingSeek by rememberPendingSeekPosition(
        songId = songId,
        durationMs = durationMs,
        enabled = canSeek && !isLive && durationMs > 0L,
        position = { currentPosition },
        renderedPosition = { displayedPosition },
    )

    val currentSecond by key(songId) {
        viewModel.currentPosition.collectWhileRhythmPlayerActive(positionActive)
    }

    val displayedSecond =
        when {
            isDraggingSlider -> (sliderValue.toDouble() * durationMs).toLong() / 1_000L
            pendingSeek != null -> pendingSeek!!.targetMs / 1_000L
            else -> currentSecond.coerceAtLeast(0L) / 1_000L
        }

    val progressProvider: () -> Float =
        remember(songId, durationMs, isLive) {
            {
                when {
                    isLive -> 1f
                    isDraggingSlider -> sliderValue.coerceIn(0f, 1f)
                    pendingSeek != null && durationMs > 0L -> (pendingSeek!!.targetMs.toFloat() / durationMs).coerceIn(0f, 1f)
                    durationMs > 0L -> progressAtPixel(displayedPosition.toFloat() / durationMs, trackWidthFallbackPx)
                    else -> 0f
                }
            }
        }

    return RhythmPlayerProgressController(
        progress = progressProvider,
        bufferedProgress = if (isLive) 1f else progressAtPixel(bufferedRaw, trackWidthFallbackPx),
        displayedSecond = displayedSecond,
        durationMs = durationMs,
        isScrubbing = isDraggingSlider,
        onScrub = { newFraction ->
            if (canSeek && !isLive && durationMs > 0L) {
                pendingSeek = null
                isDraggingSlider = true
                sliderValue = newFraction.coerceIn(0f, 1f)
            }
        },
        onScrubFinished = { commitFraction ->
            if (canSeek && !isLive && durationMs > 0L) {
                val target = commitFraction.coerceIn(0f, 1f)
                haptics.perform(HapticEvent.CONFIRM)
                val seek =
                    PendingSeekPosition(
                        targetMs = (target.toDouble() * durationMs).toLong(),
                        previousPositionMs = viewModel.currentPosition.value,
                    )
                if (viewModel.seekTo(target, durationMs, songId)) {
                    pendingSeek = seek
                }
            }
            isDraggingSlider = false
        },
        onQuickSeekMs = { deltaMs ->
            if (canSeek && !isLive && durationMs > 0L) {
                viewModel.seekBy(deltaMs)
            }
        },
    )
}

@Immutable
data class RhythmPlayerColors(
    val baseSurfaceColor: Color,
    val accentColor: Color,
    val textColor: Color,
    val secondaryTextColor: Color,
    val primaryControlContainer: Color,
    val primaryControlContent: Color,
    val secondaryControlContainer: Color,
    val secondaryControlContent: Color,
    val actionContainer: Color,
    val actionContent: Color,
    val activeActionContainer: Color,
    val activeActionContent: Color,
    val progressActive: Color,
    val progressTrack: Color,
    val lightStatusBars: Boolean?,
)

@Composable
fun rememberRhythmPlayerColors(
    dominantColor: Color,
    gradientColors: List<Color>,
    hasThumbnail: Boolean,
    isCanvasBackdropVisible: Boolean,
    isVideoSurfaceVisible: Boolean,
    isLyricsVisible: Boolean,
): RhythmPlayerColors {
    val palette = MaterialTheme.colorScheme
    val settings = Settings.shared
    val backgroundStyle = settings.playerBackgroundStyle
    val isDarkBackdrop =
        isCanvasBackdropVisible ||
            settings.rhythmAgslFluidBackdropEnabled ||
            backgroundStyle == PlayerBackgroundStyle.LIQUID ||
            backgroundStyle == PlayerBackgroundStyle.GRADIENT ||
            backgroundStyle == PlayerBackgroundStyle.ANIMATED_GRADIENT ||
            ((settings.rhythmAmbientBackdropEnabled || backgroundStyle == PlayerBackgroundStyle.BLURRED_ARTWORK) && hasThumbnail)

    val isLightSurface = palette.surface.luminance() >= 0.5f && !isDarkBackdrop
    val extractedAccent =
        gradientColors.firstOrNull()?.takeIf { hasThumbnail }
            ?: dominantColor.takeIf { hasThumbnail && it != Color.Transparent }
            ?: palette.primary

    val targetTextColor =
        if (isDarkBackdrop || (isVideoSurfaceVisible && isLyricsVisible)) {
            Color.White
        } else {
            palette.onSurface
        }
    val textColor by animateColorAsState(targetTextColor, label = "rhythmPlayerTextColor")
    val secondaryTextColor = textColor.copy(alpha = 0.72f)

    val baseSurfaceColor =
        if (isDarkBackdrop) {
            Color(0xFF0E0E12)
        } else {
            palette.surfaceContainerLow
        }
    val isLightBaseSurface = baseSurfaceColor.luminance() >= 0.5f
    val useMonochromeControls = !isDarkBackdrop && settings.monochromePlayerControls
    val monochromeForeground = if (isLightBaseSurface) Color(0xFF141418) else Color.White
    val monochromeInverse = if (isLightBaseSurface) Color.White else Color(0xFF141418)

    val primaryContainer =
        when {
            isDarkBackdrop -> lerp(palette.primaryContainer, extractedAccent, 0.35f).copy(alpha = 0.94f)
            useMonochromeControls -> monochromeForeground
            else -> palette.primaryContainer
        }
    val primaryContent =
        if (primaryContainer.luminance() > 0.55f) Color(0xFF141418) else Color.White

    val secondaryContainer =
        when {
            isDarkBackdrop -> Color.White.copy(alpha = 0.16f)
            useMonochromeControls -> monochromeForeground.copy(alpha = 0.10f)
            else -> palette.secondaryContainer
        }
    val secondaryContent =
        when {
            isDarkBackdrop -> Color.White
            useMonochromeControls -> monochromeForeground
            else -> palette.onSecondaryContainer
        }

    val actionContainer =
        when {
            isDarkBackdrop -> Color.White.copy(alpha = 0.14f)
            useMonochromeControls -> monochromeForeground.copy(alpha = 0.10f)
            else -> palette.surfaceContainerHighest
        }
    val actionContent =
        when {
            isDarkBackdrop -> Color.White
            useMonochromeControls -> monochromeForeground
            else -> palette.onSurfaceVariant
        }

    val activeActionContainer =
        when {
            isDarkBackdrop -> Color.White.copy(alpha = 0.90f)
            useMonochromeControls -> monochromeForeground
            else -> palette.primaryContainer
        }
    val activeActionContent =
        when {
            isDarkBackdrop -> Color(0xFF141418)
            useMonochromeControls -> monochromeInverse
            else -> palette.onPrimaryContainer
        }

    val progressActive =
        when {
            isDarkBackdrop -> Color.White
            useMonochromeControls -> monochromeForeground
            else -> palette.primary
        }
    val progressTrack =
        if (isDarkBackdrop) Color.White.copy(alpha = 0.24f) else palette.onSurface.copy(alpha = 0.18f)

    return RhythmPlayerColors(
        baseSurfaceColor = baseSurfaceColor,
        accentColor = extractedAccent,
        textColor = textColor,
        secondaryTextColor = secondaryTextColor,
        primaryControlContainer = primaryContainer,
        primaryControlContent = primaryContent,
        secondaryControlContainer = secondaryContainer,
        secondaryControlContent = secondaryContent,
        actionContainer = actionContainer,
        actionContent = actionContent,
        activeActionContainer = activeActionContainer,
        activeActionContent = activeActionContent,
        progressActive = progressActive,
        progressTrack = progressTrack,
        lightStatusBars = !isDarkBackdrop && !(isVideoSurfaceVisible && isLyricsVisible) && isLightBaseSurface,
    )
}

@Composable
fun RhythmPlayButton(
    isPlaying: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    showBuffering: Boolean = false,
    enabled: Boolean = true,
    size: Dp = 64.dp,
    containerColor: Color = MaterialTheme.colorScheme.primaryContainer,
    contentColor: Color = MaterialTheme.colorScheme.onPrimaryContainer,
    overrideIcon: ImageVector? = null,
    overrideLabel: String? = null,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    var isTapped by remember { mutableStateOf(false) }
    val visualActive = isPressed || isTapped

    val animCorner by animateDpAsState(
        targetValue = if (visualActive && enabled) 18.dp else 0.dp,
        animationSpec = spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = Spring.StiffnessMedium),
        label = "rhythmPlayButtonCorner",
    )

    val labelText =
        overrideLabel ?: stringResource(if (isPlaying) Res.string.pause else Res.string.play)

    Surface(
        onClick = {
            if (enabled) {
                scope.launch {
                    isTapped = true
                    delay(120)
                    isTapped = false
                }
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                onClick()
            }
        },
        enabled = enabled,
        modifier = modifier.height(size),
        shape = RoundedCornerShape((size / 2 - animCorner).coerceAtLeast(12.dp)),
        color = containerColor,
        contentColor = contentColor,
        interactionSource = interactionSource,
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center,
        ) {
            if (showBuffering) {
                M3CircularLoader(
                    modifier = Modifier.size(34.dp),
                    color = contentColor,
                    trackColor = contentColor.copy(alpha = 0.24f),
                )
            } else {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        imageVector =
                            overrideIcon ?: if (isPlaying) MetrolistIcons.Rounded.Pause else MetrolistIcons.Rounded.PlayArrow,
                        contentDescription = null,
                        tint = contentColor,
                        modifier = Modifier.size(28.dp),
                    )
                    Text(
                        text = labelText,
                        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                        color = contentColor,
                        maxLines = 1,
                    )
                }
            }
        }
    }
}

@Composable
fun RhythmControlButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(50),
    containerColor: Color = MaterialTheme.colorScheme.secondaryContainer,
    contentColor: Color = MaterialTheme.colorScheme.onSecondaryContainer,
    size: Dp = 56.dp,
    enabled: Boolean = true,
    content: @Composable () -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    var isTapped by remember { mutableStateOf(false) }
    val visualActive = isPressed || isTapped

    val animScale by animateFloatAsState(
        targetValue = if (visualActive && enabled) 0.92f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow),
        label = "rhythmCtrlBtnScale",
    )

    val animCorner by animateDpAsState(
        targetValue = if (visualActive && enabled) 16.dp else 0.dp,
        animationSpec = spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = Spring.StiffnessMedium),
        label = "rhythmCtrlBtnCorner",
    )

    val animBg by animateColorAsState(
        targetValue = if (visualActive && enabled) lerp(containerColor, Color.Black, 0.16f) else containerColor,
        animationSpec = spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = Spring.StiffnessMedium),
        label = "rhythmCtrlBtnBg",
    )

    val resolvedShape =
        if (shape is RoundedCornerShape) {
            RoundedCornerShape((size / 2 - animCorner).coerceAtLeast(10.dp))
        } else {
            shape
        }

    Surface(
        onClick = {
            if (enabled) {
                scope.launch {
                    isTapped = true
                    delay(120)
                    isTapped = false
                }
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                onClick()
            }
        },
        enabled = enabled,
        modifier =
            modifier
                .size(size)
                .alpha(if (enabled) 1f else 0.45f)
                .graphicsLayer {
                    scaleX = animScale
                    scaleY = animScale
                },
        shape = resolvedShape,
        color = animBg,
        contentColor = contentColor,
        interactionSource = interactionSource,
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center,
        ) {
            content()
        }
    }
}

private enum class RhythmControlType { PREVIOUS, SEEK_BACK, PLAY_PAUSE, SEEK_FORWARD, NEXT }

@Composable
fun ExpressivePlayerControlGroup(
    isPlaying: Boolean,
    showSeekButtons: Boolean,
    onPrevious: () -> Unit,
    onPlayPause: () -> Unit,
    onNext: () -> Unit,
    onSeekBack: () -> Unit,
    onSeekForward: () -> Unit,
    modifier: Modifier = Modifier,
    canPrevious: Boolean = true,
    canNext: Boolean = true,
    canSeek: Boolean = true,
    isLoading: Boolean = false,
    isCompactWidth: Boolean = false,
    isCompactHeight: Boolean = false,
    sizeScale: Float = 1f,
    seekIntervalSeconds: Int = RhythmSeekIntervalPolicy.DEFAULT_INTERVAL_SECONDS,
    colors: RhythmPlayerColors? = null,
    overridePlayIcon: ImageVector? = null,
    overridePlayLabel: String? = null,
) {
    var lastClicked by remember { mutableStateOf<RhythmControlType?>(null) }
    val isPlayPauseLocked =
        lastClicked == RhythmControlType.NEXT || lastClicked == RhythmControlType.PREVIOUS
    var playPauseVisualState by remember { mutableStateOf(isPlaying) }
    var pendingPlayPauseState by remember { mutableStateOf<Boolean?>(null) }

    LaunchedEffect(lastClicked) {
        if (lastClicked != null) {
            delay(220L)
            lastClicked = null
        }
    }

    LaunchedEffect(isPlaying) {
        pendingPlayPauseState = isPlaying
    }

    LaunchedEffect(isPlayPauseLocked, pendingPlayPauseState) {
        if (!isPlayPauseLocked) {
            pendingPlayPauseState?.let {
                playPauseVisualState = it
                pendingPlayPauseState = null
            }
        }
    }

    val containerHeight = (if (isCompactHeight) 64.dp else 74.dp) * sizeScale
    val buttonSpacing = if (isCompactWidth || isCompactHeight) 6.dp else 8.dp
    val intervalSec = RhythmSeekIntervalPolicy.sanitizeIntervalSeconds(seekIntervalSeconds)

    fun weightFor(button: RhythmControlType): Float =
        when (lastClicked) {
            button -> if (button == RhythmControlType.PLAY_PAUSE) 1.35f else 1.15f
            null -> if (button == RhythmControlType.PLAY_PAUSE) 1.25f else 1f
            else -> if (button == RhythmControlType.PLAY_PAUSE) 0.85f else 0.7f
        }

    val pressSpec: AnimationSpec<Float> =
        spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium)
    val prevWeight by animateFloatAsState(weightFor(RhythmControlType.PREVIOUS), pressSpec, label = "prevWeight")
    val seekBackWeight by animateFloatAsState(
        if (showSeekButtons) weightFor(RhythmControlType.SEEK_BACK) else 0f,
        pressSpec,
        label = "seekBackWeight",
    )
    val playWeight by animateFloatAsState(weightFor(RhythmControlType.PLAY_PAUSE), pressSpec, label = "playWeight")
    val seekForwardWeight by animateFloatAsState(
        if (showSeekButtons) weightFor(RhythmControlType.SEEK_FORWARD) else 0f,
        pressSpec,
        label = "seekForwardWeight",
    )
    val nextWeight by animateFloatAsState(weightFor(RhythmControlType.NEXT), pressSpec, label = "nextWeight")

    val playCorner by animateDpAsState(
        targetValue = if (playPauseVisualState) 22.dp else containerHeight / 2f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow),
        label = "groupPlayCorner",
    )

    val playContainer = colors?.primaryControlContainer ?: MaterialTheme.colorScheme.primary
    val playContent = colors?.primaryControlContent ?: MaterialTheme.colorScheme.onPrimary
    val skipContainer = colors?.secondaryControlContainer ?: MaterialTheme.colorScheme.secondaryContainer
    val skipContent = colors?.secondaryControlContent ?: MaterialTheme.colorScheme.onSecondaryContainer

    Row(
        modifier = modifier.fillMaxWidth().height(containerHeight),
        horizontalArrangement = Arrangement.spacedBy(buttonSpacing),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Surface(
            onClick = {
                lastClicked = RhythmControlType.PREVIOUS
                onPrevious()
            },
            enabled = canPrevious,
            shape = CircleShape,
            color = skipContainer,
            contentColor = skipContent,
            modifier = Modifier.weight(prevWeight).fillMaxHeight().alpha(if (canPrevious) 1f else 0.45f),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = MetrolistIcons.Rounded.SkipPrevious,
                    contentDescription = stringResource(Res.string.previous),
                    modifier = Modifier.size(26.dp),
                )
            }
        }

        if (showSeekButtons && seekBackWeight > 0.05f) {
            Surface(
                onClick = {
                    lastClicked = RhythmControlType.SEEK_BACK
                    onSeekBack()
                },
                enabled = canSeek,
                shape = CircleShape,
                color = skipContainer.copy(alpha = 0.72f),
                contentColor = skipContent,
                modifier = Modifier.weight(seekBackWeight).fillMaxHeight().alpha(if (canSeek) 1f else 0.45f),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = "-${intervalSec}s",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        maxLines = 1,
                    )
                }
            }
        }

        Surface(
            onClick = {
                lastClicked = RhythmControlType.PLAY_PAUSE
                onPlayPause()
            },
            shape = RoundedCornerShape(playCorner),
            color = playContainer,
            contentColor = playContent,
            modifier = Modifier.weight(playWeight).fillMaxHeight(),
        ) {
            Box(contentAlignment = Alignment.Center) {
                if (isLoading) {
                    M3CircularLoader(
                        modifier = Modifier.size(32.dp),
                        color = playContent,
                        trackColor = playContent.copy(alpha = 0.24f),
                    )
                } else {
                    Icon(
                        imageVector =
                            overridePlayIcon
                                ?: if (playPauseVisualState) MetrolistIcons.Rounded.Pause else MetrolistIcons.Rounded.PlayArrow,
                        contentDescription =
                            overrideLabelOrFallback(
                                overridePlayLabel,
                                isPlaying = playPauseVisualState,
                            ),
                        modifier = Modifier.size(34.dp),
                    )
                }
            }
        }

        if (showSeekButtons && seekForwardWeight > 0.05f) {
            Surface(
                onClick = {
                    lastClicked = RhythmControlType.SEEK_FORWARD
                    onSeekForward()
                },
                enabled = canSeek,
                shape = CircleShape,
                color = skipContainer.copy(alpha = 0.72f),
                contentColor = skipContent,
                modifier = Modifier.weight(seekForwardWeight).fillMaxHeight().alpha(if (canSeek) 1f else 0.45f),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = "+${intervalSec}s",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        maxLines = 1,
                    )
                }
            }
        }

        Surface(
            onClick = {
                lastClicked = RhythmControlType.NEXT
                onNext()
            },
            enabled = canNext,
            shape = CircleShape,
            color = skipContainer,
            contentColor = skipContent,
            modifier = Modifier.weight(nextWeight).fillMaxHeight().alpha(if (canNext) 1f else 0.45f),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = MetrolistIcons.Rounded.SkipNext,
                    contentDescription = stringResource(Res.string.next),
                    modifier = Modifier.size(26.dp),
                )
            }
        }
    }
}

@Composable
private fun overrideLabelOrFallback(
    overrideLabel: String?,
    isPlaying: Boolean,
): String = overrideLabel ?: stringResource(if (isPlaying) Res.string.pause else Res.string.play)

@Immutable
data class RhythmCanvasSelection(
    val songId: String,
    val url: String,
    val cacheKey: String?,
    val video: PlayerViewModel.MusicVideoCanvas?,
    val source: CanvasContentSource,
)

@Composable
fun rememberRhythmCanvasSelection(
    song: PlayerViewModel.SongUiModel?,
    platform: PlayerPlatform,
    artworkAllowedOnNetwork: Boolean,
    preferTall: Boolean,
    failedUrls: Set<String>,
): RhythmCanvasSelection? {
    if (!artworkAllowedOnNetwork || song == null) return null
    return remember(
        song,
        failedUrls,
        Settings.shared.isCanvasEnabled,
        Settings.shared.enableAnimatedCovers,
        Settings.shared.canvasContentOrder,
        Settings.shared.canvasEnabledSources,
        Settings.shared.musicVideoPlaybackEnabled,
        Settings.shared.animatedCoverResolution,
        preferTall,
    ) {
        val appleUrl =
            song.appleMusicTallAnimatedCoverUrl?.takeIf { preferTall && it !in failedUrls }
                ?: song.appleMusicAnimatedCoverUrl
        val url =
            selectAnimatedCoverUrl(
                canvasUrl = song.spotifyAnimatedCoverUrl,
                musicVideoUrl = song.musicVideoCanvas?.url,
                animatedCoverUrl = appleUrl,
                canvasState = song.canvasState,
                pendingSources = song.pendingCanvasSources,
                canvasEnabled = Settings.shared.isCanvasEnabled,
                animatedCoversEnabled = Settings.shared.enableAnimatedCovers,
                failedUrls = failedUrls,
                contentOrder = CanvasContentSource.parseOrder(Settings.shared.canvasContentOrder),
                enabledSources =
                    CanvasContentSource.parseEnabled(Settings.shared.canvasEnabledSources).let {
                        if (Settings.shared.musicVideoPlaybackEnabled) it else it - CanvasContentSource.YOUTUBE_MUSIC_VIDEO
                    },
            ) ?: return@remember null

        val video = song.musicVideoCanvas?.takeIf { it.url == url }
        val source = animatedArtworkSource(url, song.spotifyAnimatedCoverUrl, song.musicVideoCanvas?.url)
        val cacheKey =
            when (url) {
                video?.url -> {
                    video.cacheKey
                }

                song.spotifyAnimatedCoverUrl -> {
                    platform.canvasCacheKey(song.id, CanvasContentSource.SPOTIFY_CANVAS, "")
                }

                else -> {
                    platform.canvasCacheKey(
                        song.albumId ?: song.id,
                        CanvasContentSource.APPLE_MUSIC,
                        animatedCoverCacheQuality(Settings.shared.animatedCoverResolution, url == song.appleMusicTallAnimatedCoverUrl),
                    )
                }
            }
        RhythmCanvasSelection(song.id, url, cacheKey, video, source)
    }
}

@Composable
fun RhythmPlayerTopBar(
    onCollapse: () -> Unit,
    queuePositionText: String,
    queueContextTitle: String?,
    onQueueClick: () -> Unit,
    showVideoSwitch: Boolean,
    isVideoActive: Boolean,
    isVideoResolving: Boolean,
    onSetVideoMode: (Boolean) -> Unit,
    showCastButton: Boolean,
    isCastingOrConnected: Boolean,
    onCastClick: () -> Unit,
    onMoreClick: () -> Unit,
    colors: RhythmPlayerColors,
    modifier: Modifier = Modifier,
) {
    val haptics = rememberMetrolistHaptics()
    val fallbackTitle = stringResource(Res.string.now_playing)
    val contextLabel = queueContextTitle?.takeIf { it.isNotBlank() } ?: fallbackTitle

    Row(
        modifier = modifier.fillMaxWidth().padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        FilledTonalIconButton(
            onClick = {
                haptics.perform(HapticEvent.PRESS)
                onCollapse()
            },
            colors =
                IconButtonDefaults.filledTonalIconButtonColors(
                    containerColor = colors.actionContainer,
                    contentColor = colors.actionContent,
                ),
            modifier = Modifier.size(40.dp),
        ) {
            Icon(
                imageVector = MetrolistIcons.Outlined.KeyboardArrowDown,
                contentDescription = stringResource(Res.string.collapse),
            )
        }

        if (showVideoSwitch) {
            val songText = stringResource(Res.string.song)
            val videoText = stringResource(Res.string.video)
            Box(
                modifier = Modifier.weight(1f),
                contentAlignment = Alignment.Center,
            ) {
                ButtonGroup(
                    overflowIndicator = { menuState -> ButtonGroupDefaults.OverflowIndicator(menuState) },
                    horizontalArrangement = Arrangement.spacedBy(ButtonGroupDefaults.ConnectedSpaceBetween),
                    modifier = Modifier.height(38.dp),
                ) {
                    customItem(
                        buttonGroupContent = {
                            ToggleButton(
                                checked = !isVideoActive,
                                enabled = !isVideoResolving,
                                onCheckedChange = {
                                    haptics.perform(HapticEvent.PRESS)
                                    onSetVideoMode(false)
                                },
                                contentPadding = PaddingValues(horizontal = 12.dp),
                                colors =
                                    ToggleButtonDefaults.colors(
                                        containerColor = colors.actionContainer,
                                        contentColor = colors.actionContent,
                                        checkedContainerColor = colors.activeActionContainer,
                                        checkedContentColor = colors.activeActionContent,
                                    ),
                            ) {
                                if (isVideoResolving && isVideoActive) {
                                    LoadingIndicator(Modifier.size(16.dp))
                                } else {
                                    Icon(
                                        imageVector =
                                            if (!isVideoActive) MetrolistIcons.Filled.Headphones else MetrolistIcons.Outlined.Headphones,
                                        contentDescription = songText,
                                        modifier = Modifier.size(18.dp),
                                    )
                                }
                            }
                        },
                        menuContent = { state ->
                            DropdownMenuItem(
                                text = { Text(songText) },
                                onClick = {
                                    state.dismiss()
                                    onSetVideoMode(false)
                                },
                            )
                        },
                    )
                    customItem(
                        buttonGroupContent = {
                            ToggleButton(
                                checked = isVideoActive,
                                enabled = !isVideoResolving,
                                onCheckedChange = {
                                    haptics.perform(HapticEvent.PRESS)
                                    onSetVideoMode(true)
                                },
                                contentPadding = PaddingValues(horizontal = 12.dp),
                                colors =
                                    ToggleButtonDefaults.colors(
                                        containerColor = colors.actionContainer,
                                        contentColor = colors.actionContent,
                                        checkedContainerColor = colors.activeActionContainer,
                                        checkedContentColor = colors.activeActionContent,
                                    ),
                            ) {
                                if (isVideoResolving && !isVideoActive) {
                                    LoadingIndicator(Modifier.size(16.dp))
                                } else {
                                    Icon(
                                        imageVector =
                                            if (isVideoActive) MetrolistIcons.Filled.SmartDisplay else MetrolistIcons.Outlined.SmartDisplay,
                                        contentDescription = videoText,
                                        modifier = Modifier.size(18.dp),
                                    )
                                }
                            }
                        },
                        menuContent = { state ->
                            DropdownMenuItem(
                                text = { Text(videoText) },
                                onClick = {
                                    state.dismiss()
                                    onSetVideoMode(true)
                                },
                            )
                        },
                    )
                }
            }
        } else {
            Surface(
                onClick = {
                    haptics.perform(HapticEvent.PRESS)
                    onQueueClick()
                },
                shape = CircleShape,
                color = colors.actionContainer.copy(alpha = 0.85f),
                contentColor = colors.textColor,
                modifier = Modifier.weight(1f, fill = false),
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        text = contextLabel,
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = colors.textColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    if (queuePositionText.isNotEmpty()) {
                        Text(
                            text = queuePositionText,
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.secondaryTextColor,
                            maxLines = 1,
                        )
                    }
                }
            }
        }

        Row(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (showCastButton) {
                FilledTonalIconButton(
                    onClick = {
                        haptics.perform(HapticEvent.PRESS)
                        onCastClick()
                    },
                    colors =
                        IconButtonDefaults.filledTonalIconButtonColors(
                            containerColor = if (isCastingOrConnected) colors.activeActionContainer else colors.actionContainer,
                            contentColor = if (isCastingOrConnected) colors.activeActionContent else colors.actionContent,
                        ),
                    modifier = Modifier.size(40.dp),
                ) {
                    Icon(
                        imageVector = if (isCastingOrConnected) MetrolistIcons.Filled.Cast else MetrolistIcons.Outlined.Cast,
                        contentDescription = stringResource(Res.string.cast),
                        modifier = Modifier.size(20.dp),
                    )
                }
            }

            FilledTonalIconButton(
                onClick = {
                    haptics.perform(HapticEvent.PRESS)
                    onMoreClick()
                },
                colors =
                    IconButtonDefaults.filledTonalIconButtonColors(
                        containerColor = colors.actionContainer,
                        contentColor = colors.actionContent,
                    ),
                modifier = Modifier.size(40.dp),
            ) {
                Icon(
                    imageVector = MetrolistIcons.Rounded.MoreVert,
                    contentDescription = stringResource(Res.string.more_options),
                    modifier = Modifier.size(20.dp),
                )
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun RhythmPlayerSongHeader(
    song: PlayerViewModel.SongUiModel?,
    isLiked: Boolean,
    isExpressiveTitle: Boolean,
    colors: RhythmPlayerColors,
    onToggleLike: () -> Unit,
    onAlbumClick: (String) -> Unit,
    onArtistClick: (String) -> Unit,
    onMoreClick: () -> Unit,
    modifier: Modifier = Modifier,
    marqueeEnabled: Boolean = true,
) {
    val haptics = rememberMetrolistHaptics()
    val unknownTitle = stringResource(Res.string.unknown)
    val displayTitle = song?.title ?: unknownTitle
    val letterSpacing =
        if (isExpressiveTitle) {
            when {
                displayTitle.length > 32 -> (-0.2).sp
                displayTitle.length > 24 -> (-0.35).sp
                else -> (-0.5).sp
            }
        } else {
            0.sp
        }

    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            AutoScrollingTextOnDemand(
                text = displayTitle,
                gradientEdgeColor = colors.baseSurfaceColor,
                style =
                    MaterialTheme.typography.headlineSmall.copy(
                        fontWeight = FontWeight.Bold,
                        letterSpacing = letterSpacing,
                        color = colors.textColor,
                    ),
                marqueeEnabled = marqueeEnabled,
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .let { base ->
                            val albumId = song?.albumId
                            if (!albumId.isNullOrBlank()) {
                                base.clickable { onAlbumClick(albumId) }
                            } else {
                                base
                            }
                        },
            )

            val artists = song?.artists.orEmpty()
            if (artists.isNotEmpty()) {
                val primaryArtistId = artists.firstOrNull { !it.id.isNullOrBlank() }?.id
                AutoScrollingTextOnDemand(
                    text = artists.joinToString(", ") { it.displayName },
                    gradientEdgeColor = colors.baseSurfaceColor,
                    style =
                        MaterialTheme.typography.bodyLarge.copy(
                            color = colors.secondaryTextColor,
                            fontWeight = FontWeight.Medium,
                        ),
                    marqueeEnabled = marqueeEnabled,
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .let { base ->
                                if (!primaryArtistId.isNullOrBlank()) {
                                    base.clickable { onArtistClick(primaryArtistId) }
                                } else {
                                    base
                                }
                            },
                )
            } else {
                Text(
                    text = unknownTitle,
                    style = MaterialTheme.typography.bodyLarge,
                    color = colors.secondaryTextColor,
                    maxLines = 1,
                )
            }
        }

        Surface(
            shape = CircleShape,
            color = if (isLiked) colors.activeActionContainer else colors.actionContainer,
            contentColor = if (isLiked) MaterialTheme.colorScheme.error else colors.actionContent,
            modifier =
                Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .combinedClickable(
                        role = Role.Button,
                        onClick = {
                            haptics.toggle(!isLiked)
                            onToggleLike()
                        },
                        onLongClick = onMoreClick,
                    ),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = if (isLiked) MetrolistIcons.Rounded.Favorite else MetrolistIcons.Rounded.FavoriteBorder,
                    contentDescription = stringResource(if (isLiked) Res.string.unlike else Res.string.action_like),
                    modifier = Modifier.size(22.dp),
                )
            }
        }
    }
}

@Composable
fun RhythmPlayerArtworkStage(
    song: PlayerViewModel.SongUiModel?,
    isPlaying: Boolean,
    active: Boolean,
    showVideoSurface: Boolean,
    canvasSelection: RhythmCanvasSelection?,
    platform: PlayerPlatform,
    canSwipePrevious: Boolean,
    canSwipeNext: Boolean,
    previousArtworkUrl: String?,
    nextArtworkUrl: String?,
    artworkCrossfade: PlayerArtworkCrossfade,
    seekDurationMs: Long,
    seekFeedback: RhythmSeekFeedback?,
    seekFeedbackVisible: Boolean,
    colors: RhythmPlayerColors,
    onSkipPrevious: () -> Unit,
    onSkipNext: () -> Unit,
    onSeekBy: (Long) -> Unit,
    onToggleFullscreen: (() -> Unit)?,
    onEnterPiP: (() -> Unit)?,
    onRetryCanvas: (String, String) -> Unit,
    modifier: Modifier = Modifier,
    usePillTimeContainer: Boolean = false,
) {
    val haptics = rememberMetrolistHaptics()
    val layoutDirection = LocalLayoutDirection.current
    val isRtl = layoutDirection == LayoutDirection.Rtl
    val swipeEnabled = Settings.shared.swipeThumbnail && !showVideoSurface
    val artworkScale by animateFloatAsState(
        targetValue = if (showVideoSurface || isPlaying) 1.0f else 0.88f,
        animationSpec = spring(dampingRatio = 0.72f, stiffness = 360f),
        label = "rhythmPlayerArtworkScale",
    )
    val dynamicCornerDp by animateDpAsState(
        targetValue = if (isPlaying) 28.dp else 44.dp,
        animationSpec = spring(dampingRatio = 0.75f, stiffness = 360f),
        label = "rhythmPlayerArtworkCorner",
    )
    val expressiveArtworkShape =
        rememberRhythmExpressiveShapeFor(
            target = ExpressiveShapeTarget.PLAYER_ART,
        )
    val effectiveShape =
        if (showVideoSurface || canvasSelection != null || !Settings.shared.rhythmExpressiveShapesEnabled) {
            RoundedCornerShape(if (showVideoSurface) 20.dp else dynamicCornerDp)
        } else {
            expressiveArtworkShape
        }
    val artworkShadowElevation =
        safeRhythmShadowElevation(
            shape = effectiveShape,
            elevation = if (isPlaying) 14.dp else 4.dp,
        )
    val showExpressiveOutlineTreatment = isNonConvexRhythmOutline(effectiveShape)

    val dragOffsetX = remember { Animatable(0f) }
    val coroutineScope = rememberCoroutineScope()
    var containerWidthPx by remember { mutableFloatStateOf(0f) }
    val sensitivityFactor = (173f - Settings.shared.swipeSensitivity) / 100f
    val swipeThresholdPx = with(LocalDensity.current) { 92.dp.toPx() } * sensitivityFactor

    Box(
        modifier =
            modifier
                .onSizeChanged { containerWidthPx = it.width.toFloat() }
                .aspectRatio(if (showVideoSurface) 16f / 9f else 1f, matchHeightConstraintsFirst = false)
                .graphicsLayer {
                    scaleX = artworkScale
                    scaleY = artworkScale
                    translationX = dragOffsetX.value
                }.let { base ->
                    if (!swipeEnabled) {
                        base
                    } else {
                        base.pointerInput(isRtl, swipeThresholdPx, canSwipeNext, canSwipePrevious) {
                            detectHorizontalDragGestures(
                                onHorizontalDrag = { change, dragAmount ->
                                    val visualDelta = if (isRtl) -dragAmount else dragAmount
                                    val resisting =
                                        (visualDelta < 0f && !canSwipeNext && dragOffsetX.value <= 0f) ||
                                            (visualDelta > 0f && !canSwipePrevious && dragOffsetX.value >= 0f)
                                    val delta = if (resisting) dragAmount * 0.25f else dragAmount
                                    change.consume()
                                    coroutineScope.launch { dragOffsetX.snapTo(dragOffsetX.value + delta) }
                                },
                                onDragCancel = {
                                    coroutineScope.launch {
                                        dragOffsetX.animateTo(0f, spring(dampingRatio = 0.8f, stiffness = 420f))
                                    }
                                },
                                onDragEnd = {
                                    val visualTotal = if (isRtl) -dragOffsetX.value else dragOffsetX.value
                                    val skipNext = visualTotal <= -swipeThresholdPx && canSwipeNext
                                    val skipPrev = visualTotal >= swipeThresholdPx && canSwipePrevious
                                    coroutineScope.launch {
                                        if (skipNext || skipPrev) {
                                            haptics.perform(HapticEvent.CONFIRM)
                                            val exitDir = if (skipNext) (if (isRtl) 1f else -1f) else (if (isRtl) -1f else 1f)
                                            val exitTarget = exitDir * (containerWidthPx.takeIf { it > 0f } ?: 720f)
                                            dragOffsetX.animateTo(exitTarget, tween(160, easing = FastOutSlowInEasing))
                                            if (skipNext) onSkipNext() else onSkipPrevious()
                                            dragOffsetX.snapTo(-exitDir * (containerWidthPx.takeIf { it > 0f } ?: 720f) * 0.5f)
                                            dragOffsetX.animateTo(0f, spring(dampingRatio = 0.8f, stiffness = 380f))
                                        } else {
                                            dragOffsetX.animateTo(0f, spring(dampingRatio = 0.8f, stiffness = 420f))
                                        }
                                    }
                                },
                            )
                        }
                    }
                }.let { base ->
                    if (showVideoSurface) {
                        base
                    } else {
                        base.pointerInput(song?.id, seekDurationMs) {
                            detectTapGestures(
                                onDoubleTap = { offset ->
                                    if (size.width > 0 && seekDurationMs > 0L) {
                                        val isForward =
                                            if (isRtl) offset.x < size.width / 2f else offset.x >= size.width / 2f
                                        onSeekBy(if (isForward) seekDurationMs else -seekDurationMs)
                                    }
                                },
                            )
                        }
                    }
                },
        contentAlignment = Alignment.Center,
    ) {
        Surface(
            modifier =
                Modifier
                    .fillMaxSize()
                    .then(
                        if (showExpressiveOutlineTreatment) {
                            Modifier.drawBehind {
                                val glowRadius = size.minDimension * 0.5f
                                if (glowRadius > 0f) {
                                    drawCircle(
                                        brush =
                                            Brush.radialGradient(
                                                colors =
                                                    listOf(
                                                        colors.accentColor.copy(alpha = if (isPlaying) 0.24f else 0.14f),
                                                        Color.Transparent,
                                                    ),
                                                radius = glowRadius,
                                            ),
                                        radius = glowRadius,
                                    )
                                }
                            }
                        } else {
                            Modifier
                        },
                    ),
            shape = effectiveShape,
            color = colors.actionContainer.copy(alpha = 0.35f),
            shadowElevation = artworkShadowElevation,
            border =
                if (showExpressiveOutlineTreatment) {
                    BorderStroke(1.dp, colors.textColor.copy(alpha = 0.14f))
                } else {
                    null
                },
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                when {
                    showVideoSurface -> {
                        platform.MusicVideoSurface(
                            modifier = Modifier.fillMaxSize(),
                            cornerRadius = 20.dp,
                            fillContainer = true,
                            showControls = true,
                            useSurfaceView = false,
                            onFullscreenClick = onToggleFullscreen,
                            onPiPClick = onEnterPiP,
                        )
                    }

                    canvasSelection != null -> {
                        CrossfadeArtwork(
                            currentUrl = song?.displayThumbnail,
                            nextUrl = artworkCrossfade.nextArtworkUrl ?: nextArtworkUrl ?: previousArtworkUrl,
                            progress = artworkCrossfade.progressProvider,
                            contentDescription = stringResource(Res.string.album_art),
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize(),
                            animate = active,
                        )
                        platform.AnimatedCoverVideo(
                            url = canvasSelection.url,
                            headers =
                                canvasSelection.video
                                    ?.resource
                                    ?.headers
                                    .orEmpty(),
                            playbackResource = canvasSelection.video?.resource,
                            cacheKey = canvasSelection.cacheKey,
                            videoBytes = canvasSelection.video?.videoBytes,
                            clips = canvasSelection.video?.clips.orEmpty(),
                            playing = active && isPlaying,
                            onError = { onRetryCanvas(canvasSelection.songId, canvasSelection.url) },
                            onReadyChanged = null,
                            onFrame = null,
                            modifier = Modifier.fillMaxSize(),
                        )
                    }

                    else -> {
                        CrossfadeArtwork(
                            currentUrl = song?.displayThumbnail,
                            nextUrl = artworkCrossfade.nextArtworkUrl ?: nextArtworkUrl ?: previousArtworkUrl,
                            progress = artworkCrossfade.progressProvider,
                            contentDescription = stringResource(Res.string.album_art),
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize(),
                            animate = active,
                        )
                    }
                }

                AnimatedVisibility(
                    visible = seekFeedbackVisible && seekFeedback != null,
                    enter = fadeIn(tween(150)) + scaleIn(initialScale = 0.85f),
                    exit = fadeOut(tween(220)) + scaleOut(targetScale = 0.9f),
                    modifier =
                        Modifier
                            .align(
                                if ((seekFeedback?.deltaMs ?: 0L) >= 0L) Alignment.CenterEnd else Alignment.CenterStart,
                            ).padding(horizontal = 24.dp),
                ) {
                    val deltaSec = ((seekFeedback?.deltaMs ?: 0L) / 1000L).toInt()
                    val dirLabel =
                        stringResource(
                            if (deltaSec >= 0) Res.string.menu_seek_forward else Res.string.menu_seek_backward,
                        )
                    val secText = stringResource(Res.string.seek_feedback_seconds, abs(deltaSec))
                    val semanticDesc = stringResource(Res.string.seek_feedback_description, dirLabel, secText)
                    Surface(
                        shape = CircleShape,
                        color = Color.Black.copy(alpha = 0.72f),
                        contentColor = Color.White,
                        modifier = Modifier.semantics { contentDescription = semanticDesc },
                    ) {
                        Text(
                            text = if (deltaSec >= 0) "+$secText" else "-$secText",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun RhythmPlayerSeekSection(
    progressController: RhythmPlayerProgressController,
    isPlaying: Boolean,
    isBuffering: Boolean,
    isLive: Boolean,
    canSeek: Boolean,
    showSeekIntervalChips: Boolean,
    showRemainingTime: Boolean,
    onToggleRemainingTime: () -> Unit,
    colors: RhythmPlayerColors,
    modifier: Modifier = Modifier,
    usePillTimers: Boolean = false,
) {
    val settings = Settings.shared
    val progressStyle = ProgressStyle.fromStorage(settings.rhythmProgressStyle)
    val thumbStyle = ThumbStyle.fromStorage(settings.rhythmProgressThumbStyle)
    val rotateThumb = settings.rhythmProgressThumbRotate
    val durationMs = progressController.durationMs
    val totalSeconds = (durationMs / 1000L).coerceAtLeast(0L)
    val currentSec = progressController.displayedSecond.coerceAtLeast(0L)
    val remainingSec = (totalSeconds - currentSec).coerceAtLeast(0L)
    val elapsedText = remember(currentSec) { formatDuration(currentSec * 1000L) }
    val totalText =
        if (showRemainingTime && durationMs > 0L) {
            remember(remainingSec) { "-${formatDuration(remainingSec * 1000L)}" }
        } else {
            remember(totalSeconds) { formatDuration(totalSeconds * 1000L) }
        }
    val trackHeight =
        when (progressStyle) {
            ProgressStyle.THIN -> 2.dp
            ProgressStyle.THICK -> 12.dp
            else -> 8.dp
        }
    val containerHeight =
        styledProgressBarContainerHeight(
            style = progressStyle,
            height = trackHeight,
            showThumb = thumbStyle != ThumbStyle.NONE,
            thumbStyle = thumbStyle,
            thumbSize = 18.dp,
        )

    val intervalSec = RhythmSeekIntervalPolicy.sanitizeIntervalSeconds(settings.seekDurationSeconds)
    val haptics = rememberMetrolistHaptics()

    Column(modifier = modifier.fillMaxWidth()) {
        if (isBuffering) {
            Box(
                modifier = Modifier.fillMaxWidth().height(containerHeight),
                contentAlignment = Alignment.Center,
            ) {
                M3LinearLoader(
                    modifier = Modifier.fillMaxWidth().height(trackHeight),
                    color = colors.progressActive,
                    trackColor = colors.progressTrack,
                )
            }
        } else if (progressStyle == ProgressStyle.WAVY && thumbStyle == ThumbStyle.DEFAULT) {
            WaveSlider(
                valueProvider = progressController.progress,
                onValueChange = progressController.onScrub,
                onValueChangeFinished = { progressController.onScrubFinished(progressController.progress()) },
                enabled = canSeek && !isLive && durationMs > 0L,
                isPlaying = isPlaying && !isLive,
                activeTrackColor = colors.progressActive,
                inactiveTrackColor = colors.progressTrack,
                thumbColor = colors.progressActive,
                modifier = Modifier.fillMaxWidth(),
            )
        } else {
            StyledProgressBar(
                valueProvider = progressController.progress,
                style = progressStyle,
                modifier = Modifier.fillMaxWidth(),
                progressColor = colors.progressActive,
                trackColor = colors.progressTrack,
                height = trackHeight,
                isPlaying = isPlaying && !isLive,
                animated = true,
                showThumb = thumbStyle != ThumbStyle.NONE,
                thumbStyle = thumbStyle,
                thumbSize = 18.dp,
                rotateThumbWhenPlaying = rotateThumb,
                waveAmplitudeWhenPlaying = 3.dp,
                waveLength = 54.dp,
                enabled = canSeek && !isLive && durationMs > 0L,
                isInteracting = progressController.isScrubbing,
                onSeek = progressController.onScrub,
                onSeekFinished = { progressController.onScrubFinished(progressController.progress()) },
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (isLive) {
                LiveBadge(compact = true)
            } else if (usePillTimers) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = colors.actionContainer,
                    contentColor = colors.textColor,
                ) {
                    Text(
                        text = elapsedText,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                    )
                }
            } else {
                Text(
                    text = elapsedText,
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.secondaryTextColor,
                )
            }

            if (showSeekIntervalChips && canSeek && !isLive && durationMs > 0L) {
                val secSuffix = stringResource(Res.string.seek_feedback_seconds, intervalSec)
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Surface(
                        onClick = {
                            haptics.perform(HapticEvent.PRESS)
                            progressController.onQuickSeekMs(-(intervalSec * 1000L))
                        },
                        shape = CircleShape,
                        color = colors.actionContainer,
                        contentColor = colors.textColor,
                    ) {
                        Text(
                            text = "-$secSuffix",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        )
                    }
                    Surface(
                        onClick = {
                            haptics.perform(HapticEvent.PRESS)
                            progressController.onQuickSeekMs(intervalSec * 1000L)
                        },
                        shape = CircleShape,
                        color = colors.actionContainer,
                        contentColor = colors.textColor,
                    ) {
                        Text(
                            text = "+$secSuffix",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        )
                    }
                }
            }

            if (isLive) {
                Text(
                    text = elapsedText,
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.secondaryTextColor,
                )
            } else if (usePillTimers) {
                Surface(
                    onClick = onToggleRemainingTime,
                    shape = RoundedCornerShape(10.dp),
                    color = colors.actionContainer,
                    contentColor = colors.textColor,
                ) {
                    Text(
                        text = totalText,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                    )
                }
            } else {
                Text(
                    text = totalText,
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.secondaryTextColor,
                    modifier = Modifier.clickable(onClick = onToggleRemainingTime).padding(vertical = 2.dp),
                )
            }
        }
    }
}

@Composable
fun RhythmLyricsStage(
    viewModel: PlayerViewModel,
    uiState: PlayerViewModel.PlayerUiState,
    platform: PlayerPlatform,
    isPlaying: Boolean,
    isPositionActive: Boolean,
    isCasting: Boolean,
    isBuffering: Boolean,
    colors: RhythmPlayerColors,
    showOffsetEditor: Boolean,
    canExpandLyrics: Boolean,
    onShowLyricsMenu: () -> Unit,
    onToggleExpandLyrics: () -> Unit,
    onLyricsOffsetChange: (Int) -> Unit,
    onDoneLyricsOffset: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val song = uiState.currentSong
    val shareLyrics = platform.lyricsShareAction(viewModel)
    val provider = uiState.lyricsProvider
    val displayedProvider = if (isLocalLyricsProvider(provider)) stringResource(Res.string.local) else provider
    val providedByText = displayedProvider?.let { stringResource(Res.string.lyrics_provided_by, it) }
    val playbackSpeed by viewModel.playbackSpeed.collectAsState()
    val haptics = rememberMetrolistHaptics()

    Column(modifier = modifier.fillMaxSize()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(bottom = 4.dp),
            horizontalArrangement = Arrangement.End,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (canExpandLyrics) {
                FilledTonalIconButton(
                    onClick = {
                        haptics.perform(HapticEvent.PRESS)
                        onToggleExpandLyrics()
                    },
                    colors =
                        IconButtonDefaults.filledTonalIconButtonColors(
                            containerColor = colors.actionContainer,
                            contentColor = colors.actionContent,
                        ),
                    modifier = Modifier.size(36.dp),
                ) {
                    Icon(
                        imageVector =
                            if (uiState.isLyricsExpanded) MetrolistIcons.Outlined.FullscreenExit else MetrolistIcons.Outlined.Fullscreen,
                        contentDescription =
                            stringResource(if (uiState.isLyricsExpanded) Res.string.collapse else Res.string.fullscreen),
                        modifier = Modifier.size(18.dp),
                    )
                }
                Spacer(modifier = Modifier.width(6.dp))
            }
            FilledTonalIconButton(
                onClick = {
                    haptics.perform(HapticEvent.PRESS)
                    onShowLyricsMenu()
                },
                colors =
                    IconButtonDefaults.filledTonalIconButtonColors(
                        containerColor = colors.actionContainer,
                        contentColor = colors.actionContent,
                    ),
                modifier = Modifier.size(36.dp),
            ) {
                Icon(
                    imageVector = MetrolistIcons.Default.MoreHoriz,
                    contentDescription = stringResource(Res.string.more_lyrics_options),
                    modifier = Modifier.size(18.dp),
                )
            }
        }

        Box(modifier = Modifier.fillMaxWidth().weight(1f)) {
            LyricsView(
                noLyricsText = stringResource(Res.string.lyrics_not_found),
                translationProgress = uiState.lyricsTranslationProgress,
                autoScrollText = stringResource(Res.string.lyrics_auto_scroll_btn),
                onShareSelection = shareLyrics,
                lyricsProvidedBy = { name -> providedByText?.takeIf { name == displayedProvider } ?: name },
                lyrics = uiState.lyrics,
                songwriters = uiState.lyricsSongwriters,
                agents = uiState.lyricsAgents,
                provider = displayedProvider,
                providerUrl = lyricsProviderUrl(provider, uiState.lyricsMeta?.sourceId, uiState.lyricsMeta?.lyricSource),
                lyricsMeta = uiState.lyricsMeta,
                lyricsCuratorUrl = lyricsCuratorUrl(provider, uiState.lyricsMeta?.lyricsCuratorId, uiState.lyricsMeta?.lyricSource),
                currentPositionFlow = viewModel.currentPosition,
                positionReader = viewModel::currentPositionMs,
                playbackSpeed = playbackSpeed,
                timingOffsetMs = uiState.lyricsOffsetMs,
                lyricsRetimed = uiState.mvLyricsRetimed,
                isPlaying = isPlaying,
                isVisible = isPositionActive,
                onSeek = viewModel::seekToPosition,
                isLoading = uiState.isLyricsLoading,
                textColor = colors.textColor,
                songId = song?.id,
                isCasting = isCasting,
                isBuffering = isBuffering,
                isLiquidBackground =
                    Settings.shared.rhythmAgslFluidBackdropEnabled ||
                        Settings.shared.playerBackgroundStyle == PlayerBackgroundStyle.LIQUID,
                modifier = Modifier.fillMaxSize(),
            )

            RhythmLyricsOffsetOverlay(
                visible = showOffsetEditor,
                offsetMs = uiState.lyricsOffsetMs,
                onOffsetChange = onLyricsOffsetChange,
                onDone = onDoneLyricsOffset,
                modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 12.dp),
            )
        }
    }
}

@Composable
private fun RhythmLyricsOffsetOverlay(
    visible: Boolean,
    offsetMs: Int,
    onOffsetChange: (Int) -> Unit,
    onDone: () -> Unit,
    modifier: Modifier = Modifier,
) {
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(180)) + slideInVertically { it / 4 },
        exit = fadeOut(tween(150)) + slideOutVertically { it / 4 },
        modifier = modifier,
    ) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.96f),
            shadowElevation = 8.dp,
        ) {
            LyricsOffsetEditor(
                offsetMs = offsetMs,
                onOffsetChange = onOffsetChange,
                onDone = onDone,
                modifier = Modifier.padding(12.dp),
            )
        }
    }
}

fun PlayerViewModel.PlayerUiState.rhythmAdjacentArtworkUrl(offset: Int): String? {
    if (queueItems.isEmpty() || currentQueueIndex !in queueItems.indices) return null
    val targetIndex =
        if (repeatMode == 2) {
            (currentQueueIndex + offset + queueItems.size) % queueItems.size
        } else {
            currentQueueIndex + offset
        }
    return queueItems.getOrNull(targetIndex)?.thumbnail
}
