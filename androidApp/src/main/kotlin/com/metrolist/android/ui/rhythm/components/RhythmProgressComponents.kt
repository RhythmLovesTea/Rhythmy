/*
 * Metrolist Project (C) 2026
 * Adapted from Rhythm WaveSlider, ProgressBarStyles, SliderDragPolicy, Loaders, and PlayingEqIcon (GPL-3.0)
 */

@file:OptIn(ExperimentalMaterial3ExpressiveApi::class, ExperimentalMaterial3Api::class)

package com.metrolist.android.ui.rhythm.components

import android.view.View
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularWavyProgressIndicator
import androidx.compose.material3.ContainedLoadingIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.LinearWavyProgressIndicator
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ProgressIndicatorDefaults
import androidx.compose.material3.SliderState
import androidx.compose.material3.WavyProgressIndicatorDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableFloatState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.setProgress
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.lerp
import androidx.compose.ui.unit.max
import com.metrolist.android.ui.rhythm.theme.RhythmExpressiveShapeProvider
import com.metrolist.android.ui.rhythm.theme.RhythmPrimaryLight
import com.metrolist.shared.ui.haptics.HapticEvent
import com.metrolist.shared.ui.haptics.rememberMetrolistHaptics
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.isActive
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt

internal object SliderDragPolicy {
    fun coerceSliderValue(
        value: Float,
        valueRange: ClosedFloatingPointRange<Float>,
    ): Float {
        if (!value.isFinite()) return valueRange.start
        return value.coerceIn(valueRange.start, valueRange.endInclusive)
    }

    fun normalizedFractionForX(
        rawX: Float,
        widthPx: Float,
        edgePaddingPx: Float = 0f,
    ): Float {
        if (!rawX.isFinite() || !widthPx.isFinite() || widthPx <= 0f) return 0f
        val safePadding =
            if (edgePaddingPx.isFinite()) {
                edgePaddingPx.coerceIn(0f, widthPx / 2f)
            } else {
                0f
            }
        val trackStart = safePadding
        val trackEnd = widthPx - safePadding
        val trackWidth = (trackEnd - trackStart).coerceAtLeast(1f)
        return ((rawX - trackStart) / trackWidth).coerceIn(0f, 1f)
    }

    fun hapticTickForNormalized(normalized: Float): Int = (normalized.coerceIn(0f, 1f) * 100f).roundToInt()
}

@Composable
fun rememberSyncedSliderState(
    value: Float,
    steps: Int = 0,
    valueRange: ClosedFloatingPointRange<Float> = 0f..1f,
): SliderState {
    val coerced = SliderDragPolicy.coerceSliderValue(value, valueRange)
    val state =
        remember(steps, valueRange) {
            SliderState(
                value = coerced,
                steps = steps,
                trackRange = valueRange,
            )
        }
    state.value = coerced
    return state
}

@Composable
internal fun Modifier.horizontalSliderScrubbing(
    enabled: Boolean,
    edgePaddingPx: Float,
    valueRange: ClosedFloatingPointRange<Float> = 0f..1f,
    onPointerSeekingChange: (Boolean) -> Unit,
    onNormalizedProgress: ((Float) -> Unit)? = null,
    onValueChange: (Float) -> Unit,
    onValueChangeFinished: () -> Unit,
): Modifier {
    if (!enabled) return this

    val haptics = rememberMetrolistHaptics()
    val view: View = LocalView.current

    val latestOnSeekingChange = rememberUpdatedState(onPointerSeekingChange)
    val latestOnNormalizedProgress = rememberUpdatedState(onNormalizedProgress)
    val latestOnValueChange = rememberUpdatedState(onValueChange)
    val latestOnValueChangeFinished = rememberUpdatedState(onValueChangeFinished)

    return pointerInput(enabled, view, valueRange, edgePaddingPx) {
        var lastHapticTick = Int.MIN_VALUE

        awaitEachGesture {
            try {
                val down = awaitFirstDown(requireUnconsumed = false)
                view.parent?.requestDisallowInterceptTouchEvent(true)
                latestOnSeekingChange.value(true)
                down.consume()

                val initialNormalized =
                    SliderDragPolicy.normalizedFractionForX(
                        rawX = down.position.x,
                        widthPx = size.width.toFloat(),
                        edgePaddingPx = edgePaddingPx,
                    )
                latestOnNormalizedProgress.value?.invoke(initialNormalized)
                val initialValue =
                    valueRange.start + initialNormalized * (valueRange.endInclusive - valueRange.start)
                latestOnValueChange.value(initialValue)
                lastHapticTick = SliderDragPolicy.hapticTickForNormalized(initialNormalized)
                haptics.perform(HapticEvent.PRESS)

                var pointerId = down.id
                while (true) {
                    val event = awaitPointerEvent()
                    val change =
                        event.changes.firstOrNull { it.id == pointerId }
                            ?: event.changes.firstOrNull { it.pressed }
                            ?: break

                    pointerId = change.id
                    if (!change.pressed) {
                        change.consume()
                        break
                    }

                    if (change.position != change.previousPosition) {
                        change.consume()
                        val normalized =
                            SliderDragPolicy.normalizedFractionForX(
                                rawX = change.position.x,
                                widthPx = size.width.toFloat(),
                                edgePaddingPx = edgePaddingPx,
                            )
                        latestOnNormalizedProgress.value?.invoke(normalized)
                        val mappedValue =
                            valueRange.start + normalized * (valueRange.endInclusive - valueRange.start)
                        latestOnValueChange.value(mappedValue)
                        val newTick = SliderDragPolicy.hapticTickForNormalized(normalized)
                        if (newTick != lastHapticTick) {
                            haptics.perform(HapticEvent.SEGMENT_TICK)
                            lastHapticTick = newTick
                        }
                    }
                }

                latestOnValueChangeFinished.value()
            } finally {
                latestOnSeekingChange.value(false)
                view.parent?.requestDisallowInterceptTouchEvent(false)
            }
        }
    }
}

/**
 * Interactive M3 Expressive wavy seek slider with deferred progress reads and morphing thumb.
 */
@Composable
fun WaveSlider(
    value: Float,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    interactionSource: MutableInteractionSource? = null,
    valueRange: ClosedFloatingPointRange<Float> = 0f..1f,
    onValueChangeFinished: (() -> Unit)? = null,
    onValueCommit: ((Float) -> Unit)? = null,
    activeTrackColor: Color = RhythmPrimaryLight,
    inactiveTrackColor: Color = MaterialTheme.colorScheme.surfaceVariant,
    thumbColor: Color = MaterialTheme.colorScheme.primary,
    isPlaying: Boolean = true,
    strokeWidth: Dp = 5.dp,
    thumbRadius: Dp = 8.dp,
    trackEdgePadding: Dp = thumbRadius,
    wavelength: Dp = WavyProgressIndicatorDefaults.LinearDeterminateWavelength,
    waveSpeed: Dp = WavyProgressIndicatorDefaults.LinearDeterminateWavelength / 2f,
    waveAmplitudeWhenPlaying: Dp = 4.dp,
    thumbLineHeightWhenInteracting: Dp = 24.dp,
    semanticsLabel: String? = null,
    semanticsProgressStep: Float = 0.01f,
) {
    WaveSlider(
        valueProvider = { value },
        onValueChange = onValueChange,
        modifier = modifier,
        enabled = enabled,
        interactionSource = interactionSource,
        valueRange = valueRange,
        onValueChangeFinished = onValueChangeFinished,
        onValueCommit = onValueCommit,
        activeTrackColor = activeTrackColor,
        inactiveTrackColor = inactiveTrackColor,
        thumbColor = thumbColor,
        isPlaying = isPlaying,
        strokeWidth = strokeWidth,
        thumbRadius = thumbRadius,
        trackEdgePadding = trackEdgePadding,
        wavelength = wavelength,
        waveSpeed = waveSpeed,
        waveAmplitudeWhenPlaying = waveAmplitudeWhenPlaying,
        thumbLineHeightWhenInteracting = thumbLineHeightWhenInteracting,
        semanticsLabel = semanticsLabel,
        semanticsProgressStep = semanticsProgressStep,
    )
}

@Composable
fun WaveSlider(
    valueProvider: () -> Float,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    interactionSource: MutableInteractionSource? = null,
    valueRange: ClosedFloatingPointRange<Float> = 0f..1f,
    onValueChangeFinished: (() -> Unit)? = null,
    onValueCommit: ((Float) -> Unit)? = null,
    activeTrackColor: Color = RhythmPrimaryLight,
    inactiveTrackColor: Color = MaterialTheme.colorScheme.surfaceVariant,
    thumbColor: Color = MaterialTheme.colorScheme.primary,
    isPlaying: Boolean = true,
    strokeWidth: Dp = 5.dp,
    thumbRadius: Dp = 8.dp,
    trackEdgePadding: Dp = thumbRadius,
    wavelength: Dp = WavyProgressIndicatorDefaults.LinearDeterminateWavelength,
    waveSpeed: Dp = WavyProgressIndicatorDefaults.LinearDeterminateWavelength / 2f,
    waveAmplitudeWhenPlaying: Dp = 4.dp,
    thumbLineHeightWhenInteracting: Dp = 24.dp,
    semanticsLabel: String? = null,
    semanticsProgressStep: Float = 0.01f,
) {
    @Suppress("UNUSED_VARIABLE")
    val unusedAmplitudeHint = waveAmplitudeWhenPlaying

    @Suppress("UNUSED_VARIABLE")
    val externalInteraction = interactionSource
    val density = LocalDensity.current
    val strokeWidthPx = with(density) { strokeWidth.toPx() }
    val thumbRadiusPx = with(density) { thumbRadius.toPx() }
    val trackEdgePaddingPx = with(density) { trackEdgePadding.coerceAtLeast(0.dp).toPx() }
    val thumbLineHeightPx = with(density) { thumbLineHeightWhenInteracting.toPx() }

    val stroke = remember(strokeWidthPx) { Stroke(width = strokeWidthPx, cap = StrokeCap.Round) }

    val latestValueProvider by rememberUpdatedState(valueProvider)

    fun normalize(raw: Float): Float =
        if (valueRange.endInclusive == valueRange.start) {
            0f
        } else {
            ((raw - valueRange.start) / (valueRange.endInclusive - valueRange.start)).coerceIn(0f, 1f)
        }

    val safeSemanticsStep = semanticsProgressStep.coerceIn(0.005f, 0.25f)
    val semanticSliderValue by remember(safeSemanticsStep, valueRange) {
        derivedStateOf {
            val normalized = normalize(latestValueProvider())
            val quantized = ((normalized / safeSemanticsStep).roundToInt() * safeSemanticsStep).coerceIn(0f, 1f)
            valueRange.start + quantized * (valueRange.endInclusive - valueRange.start)
        }
    }
    val latestOnValueChange by rememberUpdatedState(onValueChange)
    val latestOnValueChangeFinished by rememberUpdatedState(onValueChangeFinished)
    val latestOnValueCommit by rememberUpdatedState(onValueCommit)
    var isPointerSeeking by remember { mutableStateOf(false) }
    var latestGestureValue by remember { mutableFloatStateOf(latestValueProvider()) }
    val isInteracting = isPointerSeeking

    val thumbInteractionFraction by animateFloatAsState(
        targetValue = if (isInteracting) 1f else 0f,
        animationSpec = tween(250, easing = FastOutSlowInEasing),
        label = "ThumbInteractionAnim",
    )
    val animatedAmplitude by animateFloatAsState(
        targetValue = if (enabled && isPlaying && !isInteracting) 1f else 0f,
        animationSpec = ProgressIndicatorDefaults.ProgressAnimationSpec,
        label = "amplitude",
    )

    val renderedNormalizedProgress =
        rememberInterpolatedNormalizedProgress(
            normalizedValueProvider = { normalize(latestValueProvider()) },
            enabled = enabled,
            isInteracting = isInteracting,
            isPointerSeeking = isPointerSeeking,
            extraKey = valueRange,
        )

    val containerHeight =
        max(
            WavyProgressIndicatorDefaults.LinearContainerHeight,
            max(thumbRadius * 2, thumbLineHeightWhenInteracting),
        )

    Box(
        modifier =
            modifier
                .fillMaxWidth()
                .height(containerHeight)
                .clearAndSetSemantics {
                    if (!semanticsLabel.isNullOrBlank()) contentDescription = semanticsLabel
                    progressBarRangeInfo =
                        ProgressBarRangeInfo(
                            current = semanticSliderValue,
                            range = valueRange.start..valueRange.endInclusive,
                            steps = 0,
                        )
                    if (enabled) {
                        setProgress { requested ->
                            val coerced = requested.coerceIn(valueRange.start, valueRange.endInclusive)
                            latestOnValueChange(coerced)
                            latestOnValueCommit?.invoke(coerced) ?: latestOnValueChangeFinished?.invoke()
                            true
                        }
                    }
                },
        contentAlignment = Alignment.Center,
    ) {
        LinearWavyProgressIndicator(
            progress = { renderedNormalizedProgress.floatValue },
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = trackEdgePadding.coerceAtLeast(0.dp))
                    .clearAndSetSemantics { },
            color = activeTrackColor,
            trackColor = inactiveTrackColor,
            stroke = stroke,
            trackStroke = stroke,
            gapSize = thumbRadius + 4.dp,
            stopSize = 3.dp,
            amplitude = { progress -> if (progress > 0f) animatedAmplitude else 0f },
            wavelength = wavelength,
            waveSpeed = waveSpeed,
        )

        Canvas(modifier = Modifier.fillMaxSize()) {
            val edgePaddingPx = trackEdgePaddingPx.coerceIn(0f, size.width / 2f)
            val trackStart = edgePaddingPx
            val trackEnd = size.width - edgePaddingPx
            val trackWidth = (trackEnd - trackStart).coerceAtLeast(0f)
            val thumbY = size.height / 2f
            val renderedProgress = renderedNormalizedProgress.floatValue

            val currentWidth =
                (thumbRadiusPx * 2f) + ((strokeWidthPx * 1.2f) - (thumbRadiusPx * 2f)) * thumbInteractionFraction
            val currentHeight =
                (thumbRadiusPx * 2f) + (thumbLineHeightPx - (thumbRadiusPx * 2f)) * thumbInteractionFraction
            val rawThumbX = trackStart + (trackWidth * renderedProgress)
            val minThumbCenter = (currentWidth / 2f).coerceAtMost(size.width / 2f)
            val maxThumbCenter = (size.width - currentWidth / 2f).coerceAtLeast(minThumbCenter)
            val thumbX = rawThumbX.coerceIn(minThumbCenter, maxThumbCenter)

            drawRoundRect(
                color = thumbColor,
                topLeft = Offset(thumbX - currentWidth / 2f, thumbY - currentHeight / 2f),
                size = Size(currentWidth, currentHeight),
                cornerRadius = CornerRadius(currentWidth / 2f),
            )
        }

        Box(
            modifier =
                Modifier
                    .fillMaxSize()
                    .horizontalSliderScrubbing(
                        enabled = enabled,
                        edgePaddingPx = trackEdgePaddingPx,
                        valueRange = valueRange,
                        onPointerSeekingChange = { isPointerSeeking = it },
                        onNormalizedProgress = { renderedNormalizedProgress.floatValue = it },
                        onValueChange = { mapped ->
                            latestGestureValue = mapped
                            latestOnValueChange(mapped)
                        },
                        onValueChangeFinished = {
                            latestOnValueCommit?.invoke(latestGestureValue) ?: latestOnValueChangeFinished?.invoke()
                        },
                    ),
        )
    }
}

enum class ProgressStyle {
    NORMAL,
    WAVY,
    ROUNDED,
    THIN,
    THICK,
    GRADIENT,
    SEGMENTED,
    DOTS,
    ;

    companion object {
        fun fromStorage(value: String?): ProgressStyle = entries.firstOrNull { it.name.equals(value, ignoreCase = true) } ?: NORMAL
    }
}

enum class ThumbStyle(
    val shapeId: String?,
    val sizeScale: Float = 1f,
) {
    NONE(null),
    DEFAULT(null),
    CIRCLE("CIRCLE"),
    SQUARE("SQUARE"),
    PILL("PILL", 1.25f),
    DIAMOND("DIAMOND", 1.25f),
    FLOWER("FLOWER", 1.25f),
    HEART("HEART", 1.25f),
    COOKIE("COOKIE_6", 1.25f),
    PUFFY("PUFFY", 1.25f),
    CLOVER("CLOVER_4_LEAF", 1.25f),
    CLOVER_8("CLOVER_8_LEAF", 1.25f),
    BURST("BURST", 1.25f),
    SOFT_BURST("SOFT_BURST", 1.25f),
    SUNNY("SUNNY", 1.25f),
    BOOM("BOOM", 1.25f),
    PUFFY_DIAMOND("PUFFY_DIAMOND", 1.25f),
    GEM("GEM", 1.25f),
    TRIANGLE("TRIANGLE", 1.25f),
    PENTAGON("PENTAGON", 1.25f),
    COOKIE_12("COOKIE_12", 1.25f),
    CLAM_SHELL("CLAM_SHELL", 1.25f),
    ;

    companion object {
        fun fromStorage(value: String?): ThumbStyle =
            when (value) {
                "NONE" -> NONE
                "DEFAULT", "GLOW", "ARROW" -> DEFAULT
                "OUTLINE", "DOT", "RING", "CIRCLE" -> CIRCLE
                "SQUARE" -> SQUARE
                "PILL", "LINE" -> PILL
                "DIAMOND" -> DIAMOND
                "FLOWER" -> FLOWER
                "HEART" -> HEART
                "COOKIE" -> COOKIE
                "PUFFY" -> PUFFY
                "CLOVER" -> CLOVER
                "CLOVER_8" -> CLOVER_8
                "BURST" -> BURST
                "SOFT_BURST" -> SOFT_BURST
                "SUNNY" -> SUNNY
                "BOOM" -> BOOM
                "PUFFY_DIAMOND" -> PUFFY_DIAMOND
                "GEM" -> GEM
                "TRIANGLE" -> TRIANGLE
                "PENTAGON" -> PENTAGON
                "COOKIE_12" -> COOKIE_12
                "CLAM_SHELL" -> CLAM_SHELL
                else -> DEFAULT
            }
    }
}

@Composable
fun M3Thumb(
    style: ThumbStyle,
    color: Color,
    size: Dp,
    modifier: Modifier = Modifier,
    isPlaying: Boolean = true,
    rotateWhenPlaying: Boolean = false,
    isInteracting: Boolean = false,
    interactionSource: MutableInteractionSource? = null,
) {
    if (style == ThumbStyle.NONE) return

    val effectiveSize = size * style.sizeScale
    val source = interactionSource ?: remember { MutableInteractionSource() }
    val isPressed by source.collectIsPressedAsState()
    val active = isInteracting || isPressed

    val thumbInteractionFraction by animateFloatAsState(
        targetValue = if (active) 1f else 0f,
        animationSpec = tween(250, easing = FastOutSlowInEasing),
        label = "M3ThumbInteraction",
    )

    val thumbScale by animateFloatAsState(
        targetValue = if (active) 1.25f else 1f,
        animationSpec =
            spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessMedium,
            ),
        label = "M3ThumbScale",
    )

    val rotation: Float =
        if (rotateWhenPlaying && isPlaying) {
            val infiniteTransition = rememberInfiniteTransition(label = "thumbRotate")
            infiniteTransition
                .animateFloat(
                    initialValue = 0f,
                    targetValue = 360f,
                    animationSpec =
                        infiniteRepeatable(
                            animation = tween(durationMillis = 6000, easing = LinearEasing),
                            repeatMode = RepeatMode.Restart,
                        ),
                    label = "thumbRotation",
                ).value
        } else {
            0f
        }

    val rotatedModifier = modifier.graphicsLayer { rotationZ = rotation }

    when (style) {
        ThumbStyle.NONE -> {
            return
        }

        ThumbStyle.DEFAULT, ThumbStyle.CIRCLE -> {
            val idleWidth = effectiveSize
            val idleHeight = effectiveSize
            val activeWidth = (effectiveSize * 0.42f).coerceIn(4.dp, 6.dp)
            val activeHeight = (effectiveSize * 1.7f).coerceIn(20.dp, 28.dp)

            val currentWidth = lerp(idleWidth, activeWidth, thumbInteractionFraction)
            val currentHeight = lerp(idleHeight, activeHeight, thumbInteractionFraction)

            Box(
                modifier =
                    rotatedModifier
                        .size(width = currentWidth, height = currentHeight)
                        .clip(RoundedCornerShape(percent = 50))
                        .background(color, RoundedCornerShape(percent = 50)),
            )
        }

        ThumbStyle.PILL -> {
            val idleWidth = 6.dp
            val idleHeight = effectiveSize.coerceAtLeast(16.dp)
            val activeWidth = 5.dp
            val activeHeight = (effectiveSize * 1.7f).coerceIn(22.dp, 28.dp)

            val currentWidth = lerp(idleWidth, activeWidth, thumbInteractionFraction)
            val currentHeight = lerp(idleHeight, activeHeight, thumbInteractionFraction)

            Box(
                modifier =
                    rotatedModifier
                        .size(width = currentWidth, height = currentHeight)
                        .clip(RoundedCornerShape(percent = 50))
                        .background(color, RoundedCornerShape(percent = 50)),
            )
        }

        else -> {
            val shape =
                remember(style) {
                    RhythmExpressiveShapeProvider.getShapeById(style.shapeId ?: "CIRCLE", CircleShape)
                }
            Box(
                modifier =
                    rotatedModifier
                        .size(effectiveSize * thumbScale)
                        .background(color, shape),
            )
        }
    }
}

private data class ThumbMorph(
    val effectiveSize: Dp,
    val halfWidth: Dp,
)

@Composable
private fun rememberThumbMorph(
    thumbStyle: ThumbStyle,
    thumbSize: Dp,
    isInteracting: Boolean,
): ThumbMorph {
    val interactionFraction by animateFloatAsState(
        targetValue = if (isInteracting) 1f else 0f,
        animationSpec = tween(250, easing = FastOutSlowInEasing),
        label = "ThumbInteraction",
    )
    val interactionScale by animateFloatAsState(
        targetValue = if (isInteracting) 1.25f else 1f,
        animationSpec =
            spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessMedium,
            ),
        label = "ThumbScale",
    )

    val effectiveSize = thumbSize * thumbStyle.sizeScale
    val halfWidth =
        when (thumbStyle) {
            ThumbStyle.PILL -> {
                lerp(3.dp, 2.5.dp, interactionFraction)
            }

            ThumbStyle.DEFAULT, ThumbStyle.CIRCLE -> {
                val idleHalfWidth = effectiveSize / 2f
                val activeHalfWidth = (effectiveSize * 0.42f).coerceIn(4.dp, 6.dp) / 2f
                lerp(idleHalfWidth, activeHalfWidth, interactionFraction)
            }

            else -> {
                (effectiveSize * interactionScale) / 2f
            }
        }
    return ThumbMorph(effectiveSize, halfWidth)
}

private fun thumbContainerHeight(
    trackHeight: Dp,
    effectiveThumbSize: Dp,
): Dp = max(trackHeight.coerceAtLeast(24.dp), effectiveThumbSize * 2f)

fun styledProgressBarContainerHeight(
    style: ProgressStyle,
    height: Dp,
    showThumb: Boolean,
    thumbStyle: ThumbStyle,
    thumbSize: Dp = 12.dp,
    hasSeekGesture: Boolean = true,
): Dp {
    val hasThumb = showThumb && thumbStyle != ThumbStyle.NONE
    val effectiveThumbSize = if (hasThumb) thumbSize * thumbStyle.sizeScale else 0.dp
    return when {
        hasThumb -> thumbContainerHeight(height, effectiveThumbSize)
        style == ProgressStyle.WAVY -> height.coerceAtLeast(18.dp)
        style == ProgressStyle.DOTS -> height.coerceAtLeast(20.dp)
        style == ProgressStyle.THICK -> height.coerceAtLeast(10.dp)
        style == ProgressStyle.ROUNDED -> height.coerceAtLeast(6.dp)
        style == ProgressStyle.SEGMENTED -> height.coerceAtLeast(6.dp)
        hasSeekGesture -> height.coerceAtLeast(24.dp)
        else -> height
    }
}

private fun resolveThumbCenter(
    barWidth: Dp,
    trackInset: Dp,
    halfWidth: Dp,
    progress: Float,
): Dp {
    val travel = (barWidth - trackInset * 2).coerceAtLeast(0.dp)
    val rawCenter = trackInset + travel * progress.coerceIn(0f, 1f)
    val minCenter = halfWidth.coerceAtMost(barWidth / 2)
    val maxCenter = (barWidth - halfWidth).coerceAtLeast(minCenter)
    return rawCenter.coerceIn(minCenter, maxCenter)
}

@Composable
private fun PositionedThumb(
    center: Dp,
    thumbStyle: ThumbStyle,
    thumbSize: Dp,
    color: Color,
    isPlaying: Boolean,
    rotateThumbWhenPlaying: Boolean,
    isInteracting: Boolean,
) {
    Box(
        modifier =
            Modifier
                .offset(x = center)
                .graphicsLayer { translationX = -size.width / 2f }
                .fillMaxHeight(),
        contentAlignment = Alignment.Center,
    ) {
        M3Thumb(
            style = thumbStyle,
            color = color,
            size = thumbSize,
            isPlaying = isPlaying,
            rotateWhenPlaying = rotateThumbWhenPlaying,
            isInteracting = isInteracting,
        )
    }
}

@Composable
private fun rememberInterpolatedNormalizedProgress(
    normalizedValueProvider: () -> Float,
    enabled: Boolean,
    isInteracting: Boolean,
    isPointerSeeking: Boolean,
    extraKey: Any? = Unit,
): MutableFloatState {
    val latestProvider by rememberUpdatedState(normalizedValueProvider)
    val latestPointerSeeking by rememberUpdatedState(isPointerSeeking)
    val renderedProgress = remember { mutableFloatStateOf(latestProvider().coerceIn(0f, 1f)) }
    var lastProgressUpdateNanos by remember { mutableLongStateOf(0L) }

    LaunchedEffect(isInteracting, enabled, extraKey) {
        snapshotFlow { latestProvider().coerceIn(0f, 1f) }.collectLatest { target ->
            if (latestPointerSeeking) return@collectLatest
            if (!enabled || isInteracting) {
                renderedProgress.floatValue = target
                lastProgressUpdateNanos = System.nanoTime()
                return@collectLatest
            }

            val nowNanos = System.nanoTime()
            val intervalMs =
                if (lastProgressUpdateNanos == 0L) {
                    180L
                } else {
                    ((nowNanos - lastProgressUpdateNanos) / 1_000_000L).coerceAtLeast(1L)
                }
            lastProgressUpdateNanos = nowNanos

            val start = renderedProgress.floatValue
            if (abs(start - target) <= 0.0001f) {
                renderedProgress.floatValue = target
                return@collectLatest
            }

            val durationNanos = (intervalMs * 900_000L).coerceAtLeast(1_000_000L)
            var startFrameNanos = 0L
            while (isActive) {
                val frameNanos = withFrameNanos { it }
                if (startFrameNanos == 0L) startFrameNanos = frameNanos
                val elapsedNanos = (frameNanos - startFrameNanos).coerceAtLeast(0L)
                val fraction = (elapsedNanos.toDouble() / durationNanos.toDouble()).toFloat().coerceIn(0f, 1f)
                renderedProgress.floatValue = start + (target - start) * fraction
                if (fraction >= 1f) break
            }
            renderedProgress.floatValue = target
        }
    }

    return renderedProgress
}

/**
 * Deferred-read overload of [StyledProgressBar] to avoid 60fps recompositions during playback.
 */
@Composable
fun StyledProgressBar(
    valueProvider: () -> Float,
    style: ProgressStyle,
    modifier: Modifier = Modifier,
    progressColor: Color = MaterialTheme.colorScheme.primary,
    trackColor: Color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.1f),
    height: Dp = 4.dp,
    isPlaying: Boolean = true,
    animated: Boolean = true,
    showThumb: Boolean = false,
    thumbStyle: ThumbStyle = ThumbStyle.DEFAULT,
    thumbSize: Dp = 12.dp,
    rotateThumbWhenPlaying: Boolean = false,
    waveAmplitudeWhenPlaying: Dp = 3.dp,
    waveLength: Dp = 40.dp,
    enabled: Boolean = true,
    isInteracting: Boolean = false,
    onSeek: ((Float) -> Unit)? = null,
    onSeekFinished: (() -> Unit)? = null,
) {
    val density = LocalDensity.current

    val latestValueProvider by rememberUpdatedState(valueProvider)
    val latestOnSeek by rememberUpdatedState(onSeek)
    val latestOnSeekFinished by rememberUpdatedState(onSeekFinished)

    var isPointerSeeking by remember { mutableStateOf(false) }
    val effectiveInteracting = isInteracting || isPointerSeeking

    val effectiveThumbSize = if (showThumb && thumbStyle != ThumbStyle.NONE) thumbSize * thumbStyle.sizeScale else 0.dp
    val trackEdgePadding = effectiveThumbSize / 2f
    val trackEdgePaddingPx = with(density) { trackEdgePadding.toPx() }

    val renderedNormalizedProgress =
        rememberInterpolatedNormalizedProgress(
            normalizedValueProvider = { latestValueProvider().coerceIn(0f, 1f) },
            enabled = enabled,
            isInteracting = effectiveInteracting,
            isPointerSeeking = isPointerSeeking,
        )

    val hasThumb = showThumb && thumbStyle != ThumbStyle.NONE
    val delegatesToWaveSlider = style == ProgressStyle.WAVY && hasThumb
    val containerHeight =
        styledProgressBarContainerHeight(
            style = style,
            height = height,
            showThumb = showThumb,
            thumbStyle = thumbStyle,
            thumbSize = thumbSize,
            hasSeekGesture = onSeek != null,
        )

    val gestureModifier =
        if (onSeek != null && enabled && !delegatesToWaveSlider) {
            Modifier.horizontalSliderScrubbing(
                enabled = true,
                edgePaddingPx = trackEdgePaddingPx,
                onPointerSeekingChange = { isPointerSeeking = it },
                onNormalizedProgress = { renderedNormalizedProgress.floatValue = it },
                onValueChange = { latestOnSeek?.invoke(it) },
                onValueChangeFinished = { latestOnSeekFinished?.invoke() },
            )
        } else {
            Modifier
        }

    Box(
        modifier =
            modifier
                .fillMaxWidth()
                .height(containerHeight)
                .then(gestureModifier),
        contentAlignment = Alignment.Center,
    ) {
        val displayProgress = renderedNormalizedProgress.floatValue
        StyledProgressBarContent(
            displayProgress = displayProgress,
            style = style,
            progressColor = progressColor,
            trackColor = trackColor,
            height = height,
            isPlaying = isPlaying,
            animated = animated,
            showThumb = showThumb,
            thumbStyle = thumbStyle,
            thumbSize = thumbSize,
            rotateThumbWhenPlaying = rotateThumbWhenPlaying,
            waveAmplitudeWhenPlaying = waveAmplitudeWhenPlaying,
            waveLength = waveLength,
            enabled = enabled,
            effectiveInteracting = effectiveInteracting,
            onSeek = latestOnSeek,
            onSeekFinished = latestOnSeekFinished,
            valueProvider = { renderedNormalizedProgress.floatValue },
        )
    }
}

@Composable
fun StyledProgressBar(
    progress: Float,
    style: ProgressStyle,
    modifier: Modifier = Modifier,
    progressColor: Color = MaterialTheme.colorScheme.primary,
    trackColor: Color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.1f),
    height: Dp = 4.dp,
    isPlaying: Boolean = true,
    animated: Boolean = true,
    showThumb: Boolean = false,
    thumbStyle: ThumbStyle = ThumbStyle.DEFAULT,
    thumbSize: Dp = 12.dp,
    rotateThumbWhenPlaying: Boolean = false,
    waveAmplitudeWhenPlaying: Dp = 3.dp,
    waveLength: Dp = 40.dp,
    enabled: Boolean = true,
    isInteracting: Boolean = false,
    onSeek: ((Float) -> Unit)? = null,
    onSeekFinished: (() -> Unit)? = null,
) {
    StyledProgressBar(
        valueProvider = { progress },
        style = style,
        modifier = modifier,
        progressColor = progressColor,
        trackColor = trackColor,
        height = height,
        isPlaying = isPlaying,
        animated = animated,
        showThumb = showThumb,
        thumbStyle = thumbStyle,
        thumbSize = thumbSize,
        rotateThumbWhenPlaying = rotateThumbWhenPlaying,
        waveAmplitudeWhenPlaying = waveAmplitudeWhenPlaying,
        waveLength = waveLength,
        enabled = enabled,
        isInteracting = isInteracting,
        onSeek = onSeek,
        onSeekFinished = onSeekFinished,
    )
}

@Composable
private fun StyledProgressBarContent(
    displayProgress: Float,
    style: ProgressStyle,
    progressColor: Color,
    trackColor: Color,
    height: Dp,
    isPlaying: Boolean,
    animated: Boolean,
    showThumb: Boolean,
    thumbStyle: ThumbStyle,
    thumbSize: Dp,
    rotateThumbWhenPlaying: Boolean,
    waveAmplitudeWhenPlaying: Dp,
    waveLength: Dp,
    enabled: Boolean,
    effectiveInteracting: Boolean,
    onSeek: ((Float) -> Unit)?,
    onSeekFinished: (() -> Unit)?,
    valueProvider: () -> Float,
) {
    when (style) {
        ProgressStyle.NORMAL -> {
            NormalProgressBar(
                progress = displayProgress,
                modifier = Modifier.fillMaxWidth(),
                progressColor = progressColor,
                trackColor = trackColor,
                height = height,
                isPlaying = isPlaying,
                showThumb = showThumb,
                thumbStyle = thumbStyle,
                thumbSize = thumbSize,
                rotateThumbWhenPlaying = rotateThumbWhenPlaying,
                isInteracting = effectiveInteracting,
            )
        }

        ProgressStyle.WAVY -> {
            if (showThumb && thumbStyle != ThumbStyle.NONE) {
                WaveSlider(
                    valueProvider = valueProvider,
                    onValueChange = { onSeek?.invoke(it) },
                    onValueChangeFinished = { onSeekFinished?.invoke() },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = enabled && onSeek != null,
                    isPlaying = isPlaying && animated,
                    activeTrackColor = progressColor,
                    inactiveTrackColor = trackColor,
                    thumbColor = progressColor,
                )
            } else {
                WavyProgressBar(
                    progress = displayProgress,
                    modifier = Modifier.fillMaxWidth(),
                    progressColor = progressColor,
                    trackColor = trackColor,
                    height = height,
                    isPlaying = isPlaying && animated,
                    waveAmplitudeWhenPlaying = waveAmplitudeWhenPlaying,
                    waveLength = waveLength,
                )
            }
        }

        ProgressStyle.ROUNDED -> {
            RoundedProgressBar(
                progress = displayProgress,
                modifier = Modifier.fillMaxWidth(),
                progressColor = progressColor,
                trackColor = trackColor,
                height = height,
                isPlaying = isPlaying,
                showThumb = showThumb,
                thumbStyle = thumbStyle,
                thumbSize = thumbSize,
                rotateThumbWhenPlaying = rotateThumbWhenPlaying,
                isInteracting = effectiveInteracting,
            )
        }

        ProgressStyle.THIN -> {
            ThinProgressBar(
                progress = displayProgress,
                modifier = Modifier.fillMaxWidth(),
                progressColor = progressColor,
                trackColor = trackColor,
                isPlaying = isPlaying,
                showThumb = showThumb,
                thumbStyle = thumbStyle,
                thumbSize = thumbSize,
                rotateThumbWhenPlaying = rotateThumbWhenPlaying,
                isInteracting = effectiveInteracting,
            )
        }

        ProgressStyle.THICK -> {
            ThickProgressBar(
                progress = displayProgress,
                modifier = Modifier.fillMaxWidth(),
                progressColor = progressColor,
                trackColor = trackColor,
                isPlaying = isPlaying,
                showThumb = showThumb,
                thumbStyle = thumbStyle,
                thumbSize = thumbSize,
                rotateThumbWhenPlaying = rotateThumbWhenPlaying,
                isInteracting = effectiveInteracting,
            )
        }

        ProgressStyle.GRADIENT -> {
            GradientProgressBar(
                progress = displayProgress,
                modifier = Modifier.fillMaxWidth(),
                trackColor = trackColor,
                height = height,
                isPlaying = isPlaying,
                showThumb = showThumb,
                thumbStyle = thumbStyle,
                thumbSize = thumbSize,
                rotateThumbWhenPlaying = rotateThumbWhenPlaying,
                isInteracting = effectiveInteracting,
            )
        }

        ProgressStyle.SEGMENTED -> {
            SegmentedProgressBar(
                progress = displayProgress,
                modifier = Modifier.fillMaxWidth(),
                progressColor = progressColor,
                trackColor = trackColor,
                height = height,
                isPlaying = isPlaying,
                showThumb = showThumb,
                thumbStyle = thumbStyle,
                thumbSize = thumbSize,
                rotateThumbWhenPlaying = rotateThumbWhenPlaying,
                isInteracting = effectiveInteracting,
            )
        }

        ProgressStyle.DOTS -> {
            DotsProgressBar(
                progress = displayProgress,
                modifier = Modifier.fillMaxWidth(),
                activeColor = progressColor,
                inactiveColor = trackColor,
                isPlaying = isPlaying,
                showThumb = showThumb,
                thumbStyle = thumbStyle,
                thumbSize = thumbSize,
                rotateThumbWhenPlaying = rotateThumbWhenPlaying,
                isInteracting = effectiveInteracting,
            )
        }
    }
}

@Composable
private fun ThumbTrackProgressBar(
    progress: Float,
    modifier: Modifier = Modifier,
    trackHeight: Dp,
    progressColor: Color,
    trackColor: Color,
    gradientColors: List<Color>? = null,
    isPlaying: Boolean = true,
    thumbStyle: ThumbStyle = ThumbStyle.DEFAULT,
    thumbSize: Dp = 12.dp,
    rotateThumbWhenPlaying: Boolean = false,
    isInteracting: Boolean = false,
) {
    val progressCoerced = progress.coerceIn(0f, 1f)
    val morph = rememberThumbMorph(thumbStyle, thumbSize, isInteracting)
    val trackEdgePaddingDp = morph.effectiveSize / 2f
    val totalGap = morph.halfWidth + 6.dp
    val containerHeight = thumbContainerHeight(trackHeight, morph.effectiveSize)

    BoxWithConstraints(
        modifier =
            modifier
                .fillMaxWidth()
                .height(containerHeight),
        contentAlignment = Alignment.CenterStart,
    ) {
        val thumbCenterDp = resolveThumbCenter(maxWidth, trackEdgePaddingDp, morph.halfWidth, progressCoerced)
        Canvas(Modifier.fillMaxSize()) {
            val strokePx = trackHeight.toPx()
            val centerY = size.height / 2f
            val trackEdgePaddingPx = trackEdgePaddingDp.toPx()
            val trackStart = trackEdgePaddingPx
            val trackEnd = (size.width - trackEdgePaddingPx).coerceAtLeast(trackStart)
            val thumbCenterXPx = thumbCenterDp.toPx()
            val totalGapPx = totalGap.toPx()

            val activeEndX = thumbCenterXPx.coerceAtMost(trackEnd)
            if (activeEndX > trackStart) {
                if (gradientColors != null && gradientColors.size >= 2) {
                    drawLine(
                        brush = Brush.horizontalGradient(gradientColors, startX = trackStart, endX = trackEnd),
                        start = Offset(trackStart, centerY),
                        end = Offset(activeEndX, centerY),
                        strokeWidth = strokePx,
                        cap = StrokeCap.Round,
                    )
                } else {
                    drawLine(
                        color = progressColor,
                        start = Offset(trackStart, centerY),
                        end = Offset(activeEndX, centerY),
                        strokeWidth = strokePx,
                        cap = StrokeCap.Round,
                    )
                }
            }

            val inactiveStartX = (thumbCenterXPx + totalGapPx + strokePx / 2f).coerceAtLeast(trackStart)
            if (inactiveStartX < trackEnd) {
                drawLine(
                    color = trackColor,
                    start = Offset(inactiveStartX, centerY),
                    end = Offset(trackEnd, centerY),
                    strokeWidth = strokePx,
                    cap = StrokeCap.Round,
                )
            }
        }

        PositionedThumb(
            center = thumbCenterDp,
            thumbStyle = thumbStyle,
            thumbSize = thumbSize,
            color = if (!gradientColors.isNullOrEmpty()) gradientColors.last() else progressColor,
            isPlaying = isPlaying,
            rotateThumbWhenPlaying = rotateThumbWhenPlaying,
            isInteracting = isInteracting,
        )
    }
}

@Composable
private fun NormalProgressBar(
    progress: Float,
    modifier: Modifier = Modifier,
    progressColor: Color,
    trackColor: Color,
    height: Dp,
    isPlaying: Boolean = true,
    showThumb: Boolean = false,
    thumbStyle: ThumbStyle = ThumbStyle.DEFAULT,
    thumbSize: Dp = 12.dp,
    rotateThumbWhenPlaying: Boolean = false,
    isInteracting: Boolean = false,
) {
    val progressCoerced = progress.coerceIn(0f, 1f)
    if (showThumb && thumbStyle != ThumbStyle.NONE) {
        ThumbTrackProgressBar(
            progress = progressCoerced,
            modifier = modifier,
            trackHeight = height,
            progressColor = progressColor,
            trackColor = trackColor,
            isPlaying = isPlaying,
            thumbStyle = thumbStyle,
            thumbSize = thumbSize,
            rotateThumbWhenPlaying = rotateThumbWhenPlaying,
            isInteracting = isInteracting,
        )
    } else {
        LinearProgressIndicator(
            progress = { progressCoerced },
            modifier =
                modifier
                    .fillMaxWidth()
                    .height(height),
            color = progressColor,
            trackColor = trackColor,
            strokeCap = StrokeCap.Round,
            gapSize = 4.dp,
        )
    }
}

@Composable
private fun WavyProgressBar(
    progress: Float,
    modifier: Modifier = Modifier,
    progressColor: Color,
    trackColor: Color,
    height: Dp,
    isPlaying: Boolean,
    waveAmplitudeWhenPlaying: Dp = 3.dp,
    waveLength: Dp = 40.dp,
) {
    @Suppress("UNUSED_VARIABLE")
    val unusedAmplitudeHint = waveAmplitudeWhenPlaying
    val animatedAmplitude by animateFloatAsState(
        targetValue = if (isPlaying) 1f else 0f,
        animationSpec = ProgressIndicatorDefaults.ProgressAnimationSpec,
        label = "amplitude",
    )

    val waveContainerHeight = max(height, max(WavyProgressIndicatorDefaults.LinearContainerHeight, 24.dp))

    LinearWavyProgressIndicator(
        progress = { progress.coerceIn(0f, 1f) },
        modifier =
            modifier
                .fillMaxWidth()
                .height(waveContainerHeight),
        color = progressColor,
        trackColor = trackColor,
        gapSize = 4.dp,
        stopSize = 3.dp,
        amplitude = { p -> if (p > 0f) animatedAmplitude else 0f },
        wavelength = waveLength,
    )
}

@Composable
private fun RoundedProgressBar(
    progress: Float,
    modifier: Modifier = Modifier,
    progressColor: Color,
    trackColor: Color,
    height: Dp,
    isPlaying: Boolean = true,
    showThumb: Boolean = false,
    thumbStyle: ThumbStyle = ThumbStyle.DEFAULT,
    thumbSize: Dp = 12.dp,
    rotateThumbWhenPlaying: Boolean = false,
    isInteracting: Boolean = false,
) {
    val actualHeight = height.coerceAtLeast(6.dp)
    val progressCoerced = progress.coerceIn(0f, 1f)

    if (showThumb && thumbStyle != ThumbStyle.NONE) {
        ThumbTrackProgressBar(
            progress = progressCoerced,
            modifier = modifier,
            trackHeight = actualHeight,
            progressColor = progressColor,
            trackColor = trackColor,
            isPlaying = isPlaying,
            thumbStyle = thumbStyle,
            thumbSize = thumbSize,
            rotateThumbWhenPlaying = rotateThumbWhenPlaying,
            isInteracting = isInteracting,
        )
    } else {
        LinearProgressIndicator(
            progress = { progressCoerced },
            modifier =
                modifier
                    .fillMaxWidth()
                    .height(actualHeight),
            color = progressColor,
            trackColor = trackColor,
            strokeCap = StrokeCap.Round,
            gapSize = 4.dp,
        )
    }
}

@Composable
private fun ThinProgressBar(
    progress: Float,
    modifier: Modifier = Modifier,
    progressColor: Color,
    trackColor: Color,
    isPlaying: Boolean = true,
    showThumb: Boolean = false,
    thumbStyle: ThumbStyle = ThumbStyle.DEFAULT,
    thumbSize: Dp = 10.dp,
    rotateThumbWhenPlaying: Boolean = false,
    isInteracting: Boolean = false,
) {
    val progressCoerced = progress.coerceIn(0f, 1f)
    val actualHeight = 2.5.dp
    if (showThumb && thumbStyle != ThumbStyle.NONE) {
        ThumbTrackProgressBar(
            progress = progressCoerced,
            modifier = modifier,
            trackHeight = actualHeight,
            progressColor = progressColor,
            trackColor = trackColor,
            isPlaying = isPlaying,
            thumbStyle = thumbStyle,
            thumbSize = thumbSize,
            rotateThumbWhenPlaying = rotateThumbWhenPlaying,
            isInteracting = isInteracting,
        )
    } else {
        LinearProgressIndicator(
            progress = { progressCoerced },
            modifier =
                modifier
                    .fillMaxWidth()
                    .height(actualHeight),
            color = progressColor,
            trackColor = trackColor,
            strokeCap = StrokeCap.Round,
            gapSize = 3.dp,
        )
    }
}

@Composable
private fun ThickProgressBar(
    progress: Float,
    modifier: Modifier = Modifier,
    progressColor: Color,
    trackColor: Color,
    isPlaying: Boolean = true,
    showThumb: Boolean = false,
    thumbStyle: ThumbStyle = ThumbStyle.DEFAULT,
    thumbSize: Dp = 14.dp,
    rotateThumbWhenPlaying: Boolean = false,
    isInteracting: Boolean = false,
) {
    val progressCoerced = progress.coerceIn(0f, 1f)
    val actualHeight = 10.dp
    if (showThumb && thumbStyle != ThumbStyle.NONE) {
        ThumbTrackProgressBar(
            progress = progressCoerced,
            modifier = modifier,
            trackHeight = actualHeight,
            progressColor = progressColor,
            trackColor = trackColor,
            isPlaying = isPlaying,
            thumbStyle = thumbStyle,
            thumbSize = thumbSize,
            rotateThumbWhenPlaying = rotateThumbWhenPlaying,
            isInteracting = isInteracting,
        )
    } else {
        LinearProgressIndicator(
            progress = { progressCoerced },
            modifier =
                modifier
                    .fillMaxWidth()
                    .height(actualHeight),
            color = progressColor,
            trackColor = trackColor,
            strokeCap = StrokeCap.Round,
            gapSize = 6.dp,
        )
    }
}

@Composable
private fun GradientProgressBar(
    progress: Float,
    modifier: Modifier = Modifier,
    trackColor: Color,
    height: Dp,
    isPlaying: Boolean = true,
    showThumb: Boolean = false,
    thumbStyle: ThumbStyle = ThumbStyle.DEFAULT,
    thumbSize: Dp = 12.dp,
    rotateThumbWhenPlaying: Boolean = false,
    isInteracting: Boolean = false,
) {
    val gradientColors =
        listOf(
            MaterialTheme.colorScheme.primary,
            MaterialTheme.colorScheme.secondary,
            MaterialTheme.colorScheme.tertiary,
        )
    val actualHeight = height.coerceAtLeast(6.dp)
    val progressCoerced = progress.coerceIn(0f, 1f)

    if (showThumb && thumbStyle != ThumbStyle.NONE) {
        ThumbTrackProgressBar(
            progress = progressCoerced,
            modifier = modifier,
            trackHeight = actualHeight,
            progressColor = gradientColors.first(),
            trackColor = trackColor,
            gradientColors = gradientColors,
            isPlaying = isPlaying,
            thumbStyle = thumbStyle,
            thumbSize = thumbSize,
            rotateThumbWhenPlaying = rotateThumbWhenPlaying,
            isInteracting = isInteracting,
        )
    } else {
        Canvas(
            modifier =
                modifier
                    .fillMaxWidth()
                    .height(actualHeight),
        ) {
            val centerY = size.height / 2f
            val strokePx = actualHeight.toPx()
            val progressWidth = size.width * progressCoerced

            val gapPx = 5.dp.toPx()
            val trackStartX = (progressWidth + gapPx).coerceAtMost(size.width)
            if (trackStartX < size.width - strokePx / 2f) {
                drawLine(
                    color = trackColor,
                    start = Offset(trackStartX, centerY),
                    end = Offset(size.width - strokePx / 2f, centerY),
                    strokeWidth = strokePx,
                    cap = StrokeCap.Round,
                )
            }

            if (progressWidth > strokePx / 2f) {
                drawLine(
                    brush = Brush.horizontalGradient(gradientColors, endX = size.width),
                    start = Offset(strokePx / 2f, centerY),
                    end = Offset(progressWidth, centerY),
                    strokeWidth = strokePx,
                    cap = StrokeCap.Round,
                )
            }
        }
    }
}

@Composable
private fun SegmentedProgressBar(
    progress: Float,
    modifier: Modifier = Modifier,
    progressColor: Color,
    trackColor: Color,
    height: Dp,
    isPlaying: Boolean = true,
    showThumb: Boolean = false,
    thumbStyle: ThumbStyle = ThumbStyle.DEFAULT,
    thumbSize: Dp = 12.dp,
    rotateThumbWhenPlaying: Boolean = false,
    isInteracting: Boolean = false,
) {
    val segments = 16
    val actualHeight = height.coerceAtLeast(5.dp)
    val progressCoerced = progress.coerceIn(0f, 1f)

    if (showThumb && thumbStyle != ThumbStyle.NONE) {
        val morph = rememberThumbMorph(thumbStyle, thumbSize, isInteracting)
        val trackEdgePaddingDp = morph.effectiveSize / 2f
        val totalGap = morph.halfWidth + 6.dp
        val containerHeight = thumbContainerHeight(actualHeight, morph.effectiveSize)

        BoxWithConstraints(
            modifier =
                modifier
                    .fillMaxWidth()
                    .height(containerHeight),
            contentAlignment = Alignment.CenterStart,
        ) {
            val thumbCenterDp = resolveThumbCenter(maxWidth, trackEdgePaddingDp, morph.halfWidth, progressCoerced)
            Canvas(Modifier.fillMaxSize()) {
                val trackEdgePaddingPx = trackEdgePaddingDp.toPx()
                val trackStart = trackEdgePaddingPx
                val trackEnd = (size.width - trackEdgePaddingPx).coerceAtLeast(trackStart)
                val trackWidth = (trackEnd - trackStart).coerceAtLeast(0f)
                val thumbCenterXPx = thumbCenterDp.toPx()
                val totalGapPx = totalGap.toPx()
                val activeEndX = thumbCenterXPx.coerceAtMost(trackEnd)
                val inactiveStartX = (thumbCenterXPx + totalGapPx).coerceAtLeast(trackStart)

                val gapPx = 4.dp.toPx()
                val totalGaps = (segments - 1) * gapPx
                val segmentWidth = (trackWidth - totalGaps) / segments
                val barHeight = actualHeight.toPx()
                val topY = (size.height - barHeight) / 2f
                val cornerRadius = CornerRadius(barHeight / 2f)

                for (i in 0 until segments) {
                    val segStartX = trackStart + i * (segmentWidth + gapPx)
                    val segEndX = segStartX + segmentWidth

                    if (segEndX > inactiveStartX) {
                        val drawStart = segStartX.coerceAtLeast(inactiveStartX)
                        val drawWidth = segEndX - drawStart
                        if (drawWidth > 0f) {
                            drawRoundRect(
                                color = trackColor,
                                topLeft = Offset(drawStart, topY),
                                size = Size(drawWidth, barHeight),
                                cornerRadius = cornerRadius,
                            )
                        }
                    } else if (segEndX <= activeEndX) {
                        drawRoundRect(
                            color = trackColor,
                            topLeft = Offset(segStartX, topY),
                            size = Size(segmentWidth, barHeight),
                            cornerRadius = cornerRadius,
                        )
                    }

                    val segmentProgressStart = i.toFloat() / segments
                    val fillFraction = ((progressCoerced - segmentProgressStart) * segments).coerceIn(0f, 1f)
                    if (fillFraction > 0f && segStartX < activeEndX) {
                        val activeRight = (segStartX + segmentWidth * fillFraction).coerceAtMost(activeEndX)
                        val drawWidth = activeRight - segStartX
                        if (drawWidth > 0f) {
                            drawRoundRect(
                                color = progressColor,
                                topLeft = Offset(segStartX, topY),
                                size = Size(drawWidth, barHeight),
                                cornerRadius = cornerRadius,
                            )
                        }
                    }
                }
            }

            PositionedThumb(
                center = thumbCenterDp,
                thumbStyle = thumbStyle,
                thumbSize = thumbSize,
                color = progressColor,
                isPlaying = isPlaying,
                rotateThumbWhenPlaying = rotateThumbWhenPlaying,
                isInteracting = isInteracting,
            )
        }
    } else {
        Canvas(
            modifier =
                modifier
                    .fillMaxWidth()
                    .height(actualHeight),
        ) {
            val gapPx = 4.dp.toPx()
            val totalGaps = (segments - 1) * gapPx
            val segmentWidth = (size.width - totalGaps) / segments
            val cornerRadius = CornerRadius(size.height / 2f)

            for (i in 0 until segments) {
                val segmentStartFraction = i.toFloat() / segments
                val x = i * (segmentWidth + gapPx)
                val fillFraction = ((progressCoerced - segmentStartFraction) * segments).coerceIn(0f, 1f)

                drawRoundRect(
                    color = trackColor,
                    topLeft = Offset(x, 0f),
                    size = Size(segmentWidth, size.height),
                    cornerRadius = cornerRadius,
                )

                if (fillFraction > 0f) {
                    drawRoundRect(
                        color = progressColor,
                        topLeft = Offset(x, 0f),
                        size = Size(segmentWidth * fillFraction, size.height),
                        cornerRadius = cornerRadius,
                    )
                }
            }
        }
    }
}

@Composable
private fun DotsProgressBar(
    progress: Float,
    modifier: Modifier = Modifier,
    activeColor: Color,
    inactiveColor: Color,
    isPlaying: Boolean = true,
    showThumb: Boolean = false,
    thumbStyle: ThumbStyle = ThumbStyle.DEFAULT,
    thumbSize: Dp = 12.dp,
    rotateThumbWhenPlaying: Boolean = false,
    isInteracting: Boolean = false,
) {
    val dotCount = 14
    val progressCoerced = progress.coerceIn(0f, 1f)

    if (showThumb && thumbStyle != ThumbStyle.NONE) {
        val morph = rememberThumbMorph(thumbStyle, thumbSize, isInteracting)
        val trackEdgePaddingDp = morph.effectiveSize / 2f
        val totalGap = morph.halfWidth + 6.dp
        val containerHeight = thumbContainerHeight(0.dp, morph.effectiveSize)

        BoxWithConstraints(
            modifier =
                modifier
                    .fillMaxWidth()
                    .height(containerHeight),
            contentAlignment = Alignment.CenterStart,
        ) {
            val thumbCenterDp = resolveThumbCenter(maxWidth, trackEdgePaddingDp, morph.halfWidth, progressCoerced)
            Canvas(Modifier.fillMaxSize()) {
                val trackEdgePaddingPx = trackEdgePaddingDp.toPx()
                val trackStart = trackEdgePaddingPx
                val trackEnd = (size.width - trackEdgePaddingPx).coerceAtLeast(trackStart)
                val trackWidth = (trackEnd - trackStart).coerceAtLeast(0f)
                val thumbCenterXPx = thumbCenterDp.toPx()
                val totalGapPx = totalGap.toPx()
                val centerY = size.height / 2f

                for (i in 0 until dotCount) {
                    val dotX = trackStart + (i.toFloat() / (dotCount - 1).coerceAtLeast(1)) * trackWidth
                    if (dotX > thumbCenterXPx && dotX < thumbCenterXPx + totalGapPx + 2.5.dp.toPx()) {
                        continue
                    }
                    val dotThreshold = (i + 1).toFloat() / dotCount
                    val isActive = progressCoerced >= dotThreshold - (1f / dotCount / 2f)
                    val dotRadius = (if (isActive) 3.5.dp else 2.5.dp).toPx()
                    drawCircle(
                        color = if (isActive) activeColor else inactiveColor,
                        radius = dotRadius,
                        center = Offset(dotX, centerY),
                    )
                }
            }

            PositionedThumb(
                center = thumbCenterDp,
                thumbStyle = thumbStyle,
                thumbSize = thumbSize,
                color = activeColor,
                isPlaying = isPlaying,
                rotateThumbWhenPlaying = rotateThumbWhenPlaying,
                isInteracting = isInteracting,
            )
        }
    } else {
        Row(
            modifier =
                modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            for (i in 0 until dotCount) {
                val dotThreshold = (i + 1).toFloat() / dotCount
                val isActive = progressCoerced >= dotThreshold - (1f / dotCount / 2f)
                val animatedDotSize by animateDpAsState(
                    targetValue = if (isActive) 8.dp else 5.dp,
                    animationSpec =
                        spring(
                            dampingRatio = Spring.DampingRatioMediumBouncy,
                            stiffness = Spring.StiffnessMedium,
                        ),
                    label = "dotSize",
                )

                Box(
                    modifier =
                        Modifier
                            .size(animatedDotSize)
                            .clip(CircleShape)
                            .background(if (isActive) activeColor else inactiveColor),
                )
            }
        }
    }
}

@Composable
fun MiniProgressBar(
    progress: Float,
    style: String,
    modifier: Modifier = Modifier,
    progressColor: Color = MaterialTheme.colorScheme.primary,
    trackColor: Color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.1f),
    isPlaying: Boolean = true,
) {
    val progressStyle = ProgressStyle.fromStorage(style)
    StyledProgressBar(
        progress = progress,
        style = progressStyle,
        modifier = modifier,
        progressColor = progressColor,
        trackColor = trackColor,
        height =
            when (progressStyle) {
                ProgressStyle.THIN -> 2.dp
                ProgressStyle.THICK -> 6.dp
                ProgressStyle.WAVY -> 8.dp
                ProgressStyle.DOTS -> 6.dp
                ProgressStyle.SEGMENTED -> 4.dp
                else -> 4.dp
            },
        isPlaying = isPlaying,
        animated = true,
    )
}

@Composable
fun CircularStyledProgressBar(
    progress: Float,
    style: ProgressStyle,
    modifier: Modifier = Modifier,
    progressColor: Color = MaterialTheme.colorScheme.primary,
    trackColor: Color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.1f),
    strokeWidth: Dp = 3.dp,
    isPlaying: Boolean = true,
    cornerRadius: Dp = 50.dp,
    content: @Composable () -> Unit,
) {
    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center,
    ) {
        when (style) {
            ProgressStyle.WAVY -> {
                WavyCircularProgress(
                    progress = progress,
                    progressColor = progressColor,
                    trackColor = trackColor,
                    strokeWidth = strokeWidth,
                    isPlaying = isPlaying,
                    cornerRadius = cornerRadius,
                )
            }

            ProgressStyle.SEGMENTED -> {
                SegmentedCircularProgress(
                    progress = progress,
                    progressColor = progressColor,
                    trackColor = trackColor,
                    strokeWidth = strokeWidth,
                    cornerRadius = cornerRadius,
                )
            }

            ProgressStyle.DOTS -> {
                DottedCircularProgress(
                    progress = progress,
                    progressColor = progressColor,
                    trackColor = trackColor,
                    strokeWidth = strokeWidth,
                    cornerRadius = cornerRadius,
                )
            }

            ProgressStyle.GRADIENT -> {
                GradientCircularProgress(
                    progress = progress,
                    progressColor = progressColor,
                    trackColor = trackColor,
                    strokeWidth = strokeWidth,
                    cornerRadius = cornerRadius,
                )
            }

            ProgressStyle.THIN -> {
                NormalCircularProgress(
                    progress = progress,
                    progressColor = progressColor,
                    trackColor = trackColor,
                    strokeWidth = strokeWidth * 0.6f,
                    cornerRadius = cornerRadius,
                )
            }

            ProgressStyle.THICK -> {
                NormalCircularProgress(
                    progress = progress,
                    progressColor = progressColor,
                    trackColor = trackColor,
                    strokeWidth = strokeWidth * 1.5f,
                    cornerRadius = cornerRadius,
                )
            }

            ProgressStyle.ROUNDED -> {
                RoundedCircularProgress(
                    progress = progress,
                    progressColor = progressColor,
                    trackColor = trackColor,
                    strokeWidth = strokeWidth,
                    cornerRadius = cornerRadius,
                )
            }

            ProgressStyle.NORMAL -> {
                NormalCircularProgress(
                    progress = progress,
                    progressColor = progressColor,
                    trackColor = trackColor,
                    strokeWidth = strokeWidth,
                    cornerRadius = cornerRadius,
                )
            }
        }

        content()
    }
}

@Composable
private fun WavyCircularProgress(
    progress: Float,
    progressColor: Color,
    trackColor: Color,
    strokeWidth: Dp,
    isPlaying: Boolean,
    cornerRadius: Dp = 50.dp,
) {
    val isRoundedRect = cornerRadius < 40.dp
    if (!isRoundedRect) {
        val animatedAmplitude by animateFloatAsState(
            targetValue = if (isPlaying) 1f else 0f,
            animationSpec = ProgressIndicatorDefaults.ProgressAnimationSpec,
            label = "circularWavyAmplitude",
        )
        CircularWavyProgressIndicator(
            progress = { progress.coerceIn(0f, 1f) },
            modifier =
                Modifier
                    .fillMaxSize()
                    .padding(strokeWidth / 2),
            color = progressColor,
            trackColor = trackColor,
            gapSize = 4.dp,
            amplitude = { if (progress > 0f) animatedAmplitude else 0f },
        )
    } else {
        val phaseShiftAnim = remember { Animatable(0f) }
        val phaseShift = phaseShiftAnim.value

        val waveAmplitudeAnim by animateFloatAsState(
            targetValue = if (isPlaying) 0.3f else 0f,
            animationSpec =
                spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMedium,
                ),
            label = "waveAmplitude",
        )

        LaunchedEffect(isPlaying) {
            if (isPlaying) {
                val fullRotation = (2 * PI).toFloat()
                while (isPlaying) {
                    val start = (phaseShiftAnim.value % fullRotation).let { if (it < 0f) it + fullRotation else it }
                    phaseShiftAnim.snapTo(start)
                    phaseShiftAnim.animateTo(
                        targetValue = start + fullRotation,
                        animationSpec = tween(durationMillis = 4000, easing = LinearEasing),
                    )
                }
            }
        }

        Canvas(modifier = Modifier.fillMaxSize()) {
            val stroke = strokeWidth.toPx()
            val rectCornerRadius = cornerRadius.toPx().coerceAtMost(size.minDimension / 2f)
            drawRoundedRectProgress(
                progress = progress,
                progressColor = progressColor,
                trackColor = trackColor,
                strokeWidth = stroke,
                cornerRadius = rectCornerRadius,
                isWavy = true,
                waveOffset = phaseShift,
                waveAmplitude = waveAmplitudeAnim,
            )
        }
    }
}

@Composable
private fun SegmentedCircularProgress(
    progress: Float,
    progressColor: Color,
    trackColor: Color,
    strokeWidth: Dp,
    cornerRadius: Dp = 50.dp,
) {
    Canvas(modifier = Modifier.fillMaxSize()) {
        val stroke = strokeWidth.toPx()
        val rectCornerRadius = cornerRadius.toPx().coerceAtMost(size.minDimension / 2f)
        val isRoundedRect = rectCornerRadius < size.minDimension / 2f - 1f

        if (isRoundedRect) {
            drawRoundedRectSegmentedProgress(
                progress = progress,
                progressColor = progressColor,
                trackColor = trackColor,
                strokeWidth = stroke,
                cornerRadius = rectCornerRadius,
            )
        } else {
            val radius = (size.minDimension / 2f) - stroke
            val center = Offset(size.width / 2f, size.height / 2f)
            val segments = 20
            val segmentAngle = 360f / segments
            val gapAngle = 4f

            for (i in 0 until segments) {
                val startAngle = i * segmentAngle - 90f
                val segmentProgress = ((progress * segments) - i).coerceIn(0f, 1f)

                drawArc(
                    color = if (segmentProgress > 0f) progressColor else trackColor,
                    startAngle = startAngle + gapAngle / 2f,
                    sweepAngle = (segmentAngle - gapAngle) * segmentProgress.coerceAtLeast(0.01f),
                    useCenter = false,
                    style = Stroke(width = stroke, cap = StrokeCap.Round),
                    topLeft = Offset(center.x - radius, center.y - radius),
                    size = Size(radius * 2f, radius * 2f),
                )
            }
        }
    }
}

@Composable
private fun DottedCircularProgress(
    progress: Float,
    progressColor: Color,
    trackColor: Color,
    strokeWidth: Dp,
    cornerRadius: Dp = 50.dp,
) {
    Canvas(modifier = Modifier.fillMaxSize()) {
        val stroke = strokeWidth.toPx()
        val rectCornerRadius = cornerRadius.toPx().coerceAtMost(size.minDimension / 2f)
        val isRoundedRect = rectCornerRadius < size.minDimension / 2f - 1f

        if (isRoundedRect) {
            drawRoundedRectDottedProgress(
                progress = progress,
                progressColor = progressColor,
                trackColor = trackColor,
                strokeWidth = stroke,
                cornerRadius = rectCornerRadius,
            )
        } else {
            val radius = (size.minDimension / 2f) - stroke
            val center = Offset(size.width / 2f, size.height / 2f)
            val dots = 24
            val dotRadius = stroke * 0.8f

            for (i in 0 until dots) {
                val angle = (i.toFloat() / dots) * 360f - 90f
                val angleRad = Math.toRadians(angle.toDouble())
                val dotProgress = ((progress * dots) - i).coerceIn(0f, 1f)

                val x = center.x + (radius * cos(angleRad)).toFloat()
                val y = center.y + (radius * sin(angleRad)).toFloat()

                drawCircle(
                    color = if (dotProgress > 0f) progressColor else trackColor,
                    radius = dotRadius * (0.5f + dotProgress * 0.5f),
                    center = Offset(x, y),
                )
            }
        }
    }
}

@Composable
private fun GradientCircularProgress(
    progress: Float,
    progressColor: Color,
    trackColor: Color,
    strokeWidth: Dp,
    cornerRadius: Dp = 50.dp,
) {
    Canvas(modifier = Modifier.fillMaxSize()) {
        val stroke = strokeWidth.toPx()
        val rectCornerRadius = cornerRadius.toPx().coerceAtMost(size.minDimension / 2f)
        val isRoundedRect = rectCornerRadius < size.minDimension / 2f - 1f

        if (isRoundedRect) {
            drawRoundedRectGradientProgress(
                progress = progress,
                progressColor = progressColor,
                trackColor = trackColor,
                strokeWidth = stroke,
                cornerRadius = rectCornerRadius,
            )
        } else {
            val radius = (size.minDimension / 2f) - stroke
            val center = Offset(size.width / 2f, size.height / 2f)

            drawCircle(
                color = trackColor,
                radius = radius,
                center = center,
                style = Stroke(width = stroke),
            )

            if (progress > 0f) {
                val sweepAngle = 360f * progress
                drawArc(
                    brush =
                        Brush.sweepGradient(
                            colors =
                                listOf(
                                    progressColor,
                                    progressColor.copy(alpha = 0.7f),
                                    progressColor.copy(alpha = 0.9f),
                                    progressColor,
                                ),
                            center = center,
                        ),
                    startAngle = -90f,
                    sweepAngle = sweepAngle,
                    useCenter = false,
                    style = Stroke(width = stroke, cap = StrokeCap.Round),
                    topLeft = Offset(center.x - radius, center.y - radius),
                    size = Size(radius * 2f, radius * 2f),
                )
            }
        }
    }
}

@Composable
private fun NormalCircularProgress(
    progress: Float,
    progressColor: Color,
    trackColor: Color,
    strokeWidth: Dp,
    cornerRadius: Dp = 50.dp,
) {
    Canvas(modifier = Modifier.fillMaxSize()) {
        val stroke = strokeWidth.toPx()
        val rectCornerRadius = cornerRadius.toPx().coerceAtMost(size.minDimension / 2f)
        val isRoundedRect = rectCornerRadius < size.minDimension / 2f - 1f

        if (isRoundedRect) {
            drawRoundedRectProgress(
                progress = progress,
                progressColor = progressColor,
                trackColor = trackColor,
                strokeWidth = stroke,
                cornerRadius = rectCornerRadius,
                isWavy = false,
                waveOffset = 0f,
            )
        } else {
            val radius = (size.minDimension / 2f) - stroke
            val center = Offset(size.width / 2f, size.height / 2f)

            drawCircle(
                color = trackColor,
                radius = radius,
                center = center,
                style = Stroke(width = stroke),
            )

            if (progress > 0f) {
                drawArc(
                    color = progressColor,
                    startAngle = -90f,
                    sweepAngle = 360f * progress,
                    useCenter = false,
                    style = Stroke(width = stroke, cap = StrokeCap.Butt),
                    topLeft = Offset(center.x - radius, center.y - radius),
                    size = Size(radius * 2f, radius * 2f),
                )
            }
        }
    }
}

@Composable
private fun RoundedCircularProgress(
    progress: Float,
    progressColor: Color,
    trackColor: Color,
    strokeWidth: Dp,
    cornerRadius: Dp = 50.dp,
) {
    Canvas(modifier = Modifier.fillMaxSize()) {
        val stroke = strokeWidth.toPx()
        val rectCornerRadius = cornerRadius.toPx().coerceAtMost(size.minDimension / 2f)
        val isRoundedRect = rectCornerRadius < size.minDimension / 2f - 1f

        if (isRoundedRect) {
            drawRoundedRectProgress(
                progress = progress,
                progressColor = progressColor,
                trackColor = trackColor,
                strokeWidth = stroke,
                cornerRadius = rectCornerRadius,
                isWavy = false,
                waveOffset = 0f,
                useRoundCap = true,
            )
        } else {
            val radius = (size.minDimension / 2f) - stroke
            val center = Offset(size.width / 2f, size.height / 2f)

            drawCircle(
                color = trackColor,
                radius = radius,
                center = center,
                style = Stroke(width = stroke),
            )

            if (progress > 0f) {
                drawArc(
                    color = progressColor,
                    startAngle = -90f,
                    sweepAngle = 360f * progress,
                    useCenter = false,
                    style = Stroke(width = stroke, cap = StrokeCap.Round),
                    topLeft = Offset(center.x - radius, center.y - radius),
                    size = Size(radius * 2f, radius * 2f),
                )
            }
        }
    }
}

private fun DrawScope.drawRoundedRectProgress(
    progress: Float,
    progressColor: Color,
    trackColor: Color,
    strokeWidth: Float,
    cornerRadius: Float,
    isWavy: Boolean = false,
    waveOffset: Float = 0f,
    useRoundCap: Boolean = false,
    waveAmplitude: Float = 0.2f,
) {
    val halfStroke = strokeWidth / 2f
    val left = halfStroke
    val top = halfStroke
    val right = size.width - halfStroke
    val bottom = size.height - halfStroke
    val cr = cornerRadius.coerceAtMost((size.minDimension - strokeWidth) / 2f)

    drawRoundRect(
        color = trackColor,
        topLeft = Offset(left, top),
        size = Size(right - left, bottom - top),
        cornerRadius = CornerRadius(cr),
        style = Stroke(width = strokeWidth),
    )

    if (progress > 0f) {
        val path =
            createRoundedRectProgressPath(
                left = left,
                top = top,
                right = right,
                bottom = bottom,
                cornerRadius = cr,
                progress = progress,
                isWavy = isWavy,
                waveOffset = waveOffset,
                strokeWidth = strokeWidth,
                waveAmplitude = waveAmplitude,
            )

        drawPath(
            path = path,
            color = progressColor,
            style =
                Stroke(
                    width = strokeWidth,
                    cap = if (useRoundCap) StrokeCap.Round else StrokeCap.Butt,
                ),
        )
    }
}

private fun DrawScope.drawRoundedRectSegmentedProgress(
    progress: Float,
    progressColor: Color,
    trackColor: Color,
    strokeWidth: Float,
    cornerRadius: Float,
) {
    val halfStroke = strokeWidth / 2f
    val left = halfStroke
    val top = halfStroke
    val right = size.width - halfStroke
    val bottom = size.height - halfStroke
    val cr = cornerRadius.coerceAtMost((size.minDimension - strokeWidth) / 2f)

    drawRoundRect(
        color = trackColor,
        topLeft = Offset(left, top),
        size = Size(right - left, bottom - top),
        cornerRadius = CornerRadius(cr),
        style = Stroke(width = strokeWidth),
    )

    val segments = 20
    val perimeter = calculateRoundedRectPerimeter(right - left, bottom - top, cr)
    val segmentLength = perimeter / segments
    val gapLength = segmentLength * 0.15f

    for (i in 0 until segments) {
        val segmentProgress = ((progress * segments) - i).coerceIn(0f, 1f)
        if (segmentProgress > 0f) {
            val startOffset = i * segmentLength + gapLength / 2f
            val endOffset = startOffset + (segmentLength - gapLength) * segmentProgress
            val path =
                createRoundedRectSegmentPath(
                    left = left,
                    top = top,
                    right = right,
                    bottom = bottom,
                    cornerRadius = cr,
                    startOffset = startOffset,
                    endOffset = endOffset,
                )

            drawPath(
                path = path,
                color = progressColor,
                style =
                    Stroke(
                        width = strokeWidth,
                        cap = StrokeCap.Round,
                        join = StrokeJoin.Round,
                        miter = 1f,
                    ),
            )
        }
    }
}

private fun DrawScope.drawRoundedRectDottedProgress(
    progress: Float,
    progressColor: Color,
    trackColor: Color,
    strokeWidth: Float,
    cornerRadius: Float,
) {
    val halfStroke = strokeWidth / 2f
    val left = halfStroke
    val top = halfStroke
    val right = size.width - halfStroke
    val bottom = size.height - halfStroke
    val cr = cornerRadius.coerceAtMost((size.minDimension - strokeWidth) / 2f)

    val dots = 24
    val dotRadius = strokeWidth * 0.8f
    val perimeter = calculateRoundedRectPerimeter(right - left, bottom - top, cr)

    for (i in 0 until dots) {
        val offset = (i.toFloat() / dots) * perimeter
        val point = getPointOnRoundedRect(left, top, right, bottom, cr, offset)
        val dotProgress = ((progress * dots) - i).coerceIn(0f, 1f)

        drawCircle(
            color = if (dotProgress > 0f) progressColor else trackColor,
            radius = dotRadius * (0.5f + dotProgress * 0.5f),
            center = point,
        )
    }
}

private fun DrawScope.drawRoundedRectGradientProgress(
    progress: Float,
    progressColor: Color,
    trackColor: Color,
    strokeWidth: Float,
    cornerRadius: Float,
) {
    val halfStroke = strokeWidth / 2f
    val left = halfStroke
    val top = halfStroke
    val right = size.width - halfStroke
    val bottom = size.height - halfStroke
    val cr = cornerRadius.coerceAtMost((size.minDimension - strokeWidth) / 2f)

    drawRoundRect(
        color = trackColor,
        topLeft = Offset(left, top),
        size = Size(right - left, bottom - top),
        cornerRadius = CornerRadius(cr),
        style = Stroke(width = strokeWidth),
    )

    if (progress > 0f) {
        val path =
            createRoundedRectProgressPath(
                left = left,
                top = top,
                right = right,
                bottom = bottom,
                cornerRadius = cr,
                progress = progress,
                isWavy = false,
                waveOffset = 0f,
                strokeWidth = strokeWidth,
            )

        drawPath(
            path = path,
            brush =
                Brush.linearGradient(
                    colors =
                        listOf(
                            progressColor,
                            progressColor.copy(alpha = 0.7f),
                            progressColor.copy(alpha = 0.9f),
                            progressColor,
                        ),
                ),
            style =
                Stroke(
                    width = strokeWidth,
                    cap = StrokeCap.Round,
                    join = StrokeJoin.Round,
                    miter = 1f,
                ),
        )
    }
}

private fun createRoundedRectProgressPath(
    left: Float,
    top: Float,
    right: Float,
    bottom: Float,
    cornerRadius: Float,
    progress: Float,
    isWavy: Boolean,
    waveOffset: Float,
    strokeWidth: Float,
    waveAmplitude: Float = 0.2f,
): Path {
    val path = Path()
    val perimeter = calculateRoundedRectPerimeter(right - left, bottom - top, cornerRadius)
    val targetLength = perimeter * progress

    var currentLength = 0f
    val steps = 200
    val stepLength = perimeter / steps

    for (i in 0..steps) {
        if (currentLength > targetLength) break

        val offset = i * stepLength
        var point = getPointOnRoundedRect(left, top, right, bottom, cornerRadius, offset)

        if (isWavy && waveAmplitude > 0f) {
            val wave = sin((offset / perimeter * 12 * PI) + waveOffset).toFloat() * strokeWidth * waveAmplitude
            val nextPoint =
                getPointOnRoundedRect(left, top, right, bottom, cornerRadius, (offset + 1f).coerceAtMost(perimeter))
            val dx = nextPoint.x - point.x
            val dy = nextPoint.y - point.y
            val len = sqrt(dx * dx + dy * dy).coerceAtLeast(0.001f)
            point = Offset(point.x + (-dy / len) * wave, point.y + (dx / len) * wave)
        }

        if (i == 0) {
            path.moveTo(point.x, point.y)
        } else {
            path.lineTo(point.x, point.y)
        }

        currentLength += stepLength
    }

    return path
}

private fun createRoundedRectSegmentPath(
    left: Float,
    top: Float,
    right: Float,
    bottom: Float,
    cornerRadius: Float,
    startOffset: Float,
    endOffset: Float,
): Path {
    val path = Path()
    val perimeter = calculateRoundedRectPerimeter(right - left, bottom - top, cornerRadius)
    val steps = 20
    val length = endOffset - startOffset
    val stepLength = length / steps

    for (i in 0..steps) {
        val offset = (startOffset + i * stepLength).coerceAtMost(perimeter)
        val point = getPointOnRoundedRect(left, top, right, bottom, cornerRadius, offset)
        if (i == 0) {
            path.moveTo(point.x, point.y)
        } else {
            path.lineTo(point.x, point.y)
        }
    }

    return path
}

private fun calculateRoundedRectPerimeter(
    width: Float,
    height: Float,
    cornerRadius: Float,
): Float {
    val cornerArc = 2f * PI.toFloat() * cornerRadius / 4f
    val straightWidth = (width - 2f * cornerRadius).coerceAtLeast(0f)
    val straightHeight = (height - 2f * cornerRadius).coerceAtLeast(0f)
    return 4f * cornerArc + 2f * straightWidth + 2f * straightHeight
}

private fun getPointOnRoundedRect(
    left: Float,
    top: Float,
    right: Float,
    bottom: Float,
    cornerRadius: Float,
    offset: Float,
): Offset {
    val width = right - left
    val height = bottom - top
    val cr = cornerRadius.coerceAtMost(min(width, height) / 2f)

    val cornerArc = PI.toFloat() * cr / 2f
    val straightWidth = (width - 2f * cr).coerceAtLeast(0f)
    val straightHeight = (height - 2f * cr).coerceAtLeast(0f)
    val perimeter = (4f * cornerArc + 2f * straightWidth + 2f * straightHeight).coerceAtLeast(1f)

    var pos = offset % perimeter
    if (pos < 0f) pos += perimeter

    val topCenterX = left + width / 2f
    val topRightStraight = straightWidth / 2f
    if (pos < topRightStraight) return Offset(topCenterX + pos, top)
    pos -= topRightStraight

    if (pos < cornerArc) {
        val angle = -PI.toFloat() / 2f + (pos / cornerArc) * (PI.toFloat() / 2f)
        return Offset(right - cr + cr * cos(angle), top + cr + cr * sin(angle))
    }
    pos -= cornerArc

    if (pos < straightHeight) return Offset(right, top + cr + pos)
    pos -= straightHeight

    if (pos < cornerArc) {
        val angle = (pos / cornerArc) * (PI.toFloat() / 2f)
        return Offset(right - cr + cr * cos(angle), bottom - cr + cr * sin(angle))
    }
    pos -= cornerArc

    if (pos < straightWidth) return Offset(right - cr - pos, bottom)
    pos -= straightWidth

    if (pos < cornerArc) {
        val angle = PI.toFloat() / 2f + (pos / cornerArc) * (PI.toFloat() / 2f)
        return Offset(left + cr + cr * cos(angle), bottom - cr + cr * sin(angle))
    }
    pos -= cornerArc

    if (pos < straightHeight) return Offset(left, bottom - cr - pos)
    pos -= straightHeight

    if (pos < cornerArc) {
        val angle = PI.toFloat() + (pos / cornerArc) * (PI.toFloat() / 2f)
        return Offset(left + cr + cr * cos(angle), top + cr + cr * sin(angle))
    }
    pos -= cornerArc

    return Offset(left + cr + pos, top)
}

@Composable
fun M3LinearLoader(
    modifier: Modifier = Modifier,
    progress: Float? = null,
    color: Color = MaterialTheme.colorScheme.primary,
    trackColor: Color = MaterialTheme.colorScheme.surfaceContainerHighest,
) {
    val targetProgress = progress?.coerceIn(0f, 1f) ?: 0f
    val animatedProgress by animateFloatAsState(
        targetValue = targetProgress,
        animationSpec = ProgressIndicatorDefaults.ProgressAnimationSpec,
        label = "m3_linear_loader_progress",
    )

    if (progress != null) {
        LinearWavyProgressIndicator(
            progress = { animatedProgress },
            modifier = modifier,
            color = color,
            trackColor = trackColor,
        )
    } else {
        LinearWavyProgressIndicator(
            modifier = modifier,
            color = color,
            trackColor = trackColor,
        )
    }
}

@Composable
fun M3CircularLoader(
    modifier: Modifier = Modifier,
    progress: Float? = null,
    color: Color = MaterialTheme.colorScheme.primary,
    trackColor: Color = MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.4f),
) {
    val targetProgress = progress?.coerceIn(0f, 1f) ?: 0f
    val animatedProgress by animateFloatAsState(
        targetValue = targetProgress,
        animationSpec = ProgressIndicatorDefaults.ProgressAnimationSpec,
        label = "m3_circular_loader_progress",
    )

    if (progress != null) {
        CircularWavyProgressIndicator(
            progress = { animatedProgress },
            modifier = modifier,
            color = color,
            trackColor = trackColor,
        )
    } else {
        CircularWavyProgressIndicator(
            modifier = modifier,
            color = color,
            trackColor = trackColor,
        )
    }
}

@Composable
fun M3FourColorCircularLoader(modifier: Modifier = Modifier) {
    LoadingIndicator(modifier = modifier)
}

@Composable
fun M3FourColorLinearLoader(modifier: Modifier = Modifier) {
    LinearWavyProgressIndicator(modifier = modifier)
}

@Composable
fun M3PulseLoader(
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.primary,
) {
    LoadingIndicator(modifier = modifier, color = color)
}

@Composable
fun SimpleCircularLoader(
    modifier: Modifier = Modifier,
    size: Dp = 16.dp,
) {
    ContainedLoadingIndicator(modifier = modifier.size(size))
}

@Composable
fun ActionProgressLoader(
    modifier: Modifier = Modifier,
    size: Dp = 16.dp,
    color: Color = MaterialTheme.colorScheme.primary,
    isExpressive: Boolean = true,
) {
    if (isExpressive) {
        ContainedLoadingIndicator(modifier = modifier.size(size))
    } else {
        CircularWavyProgressIndicator(modifier = modifier.size(size), color = color)
    }
}

@Composable
fun PlaybackBufferingLoader(
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.primary,
    isExpressive: Boolean = true,
) {
    if (isExpressive) {
        LoadingIndicator(modifier = modifier, color = color)
    } else {
        CircularWavyProgressIndicator(modifier = modifier, color = color)
    }
}

@Composable
fun ContentLoadingIndicator(
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.primary,
) {
    CircularWavyProgressIndicator(modifier = modifier, color = color)
}

object PlayingEqIconDefaults {
    data class EqLayout(
        val barW: Float,
        val gap: Float,
        val startX: Float,
        val totalBarsWidth: Float,
    )

    fun calculateEqLayout(
        width: Float,
        bars: Int = 3,
        gapFraction: Float = 0.30f,
    ): EqLayout {
        if (width <= 0f || bars <= 0) return EqLayout(0f, 0f, 0f, 0f)
        val totalUnits = bars + (bars - 1) * gapFraction
        val barW = width / totalUnits
        val gap = barW * gapFraction
        val totalBarsWidth = bars * barW + (bars - 1) * gap
        val startX = ((width - totalBarsWidth) / 2f).coerceAtLeast(0f)
        return EqLayout(barW, gap, startX, totalBarsWidth)
    }
}

/**
 * Pure Compose 3-bar playback activity indicator morphing smoothly between dancing bars and resting dots.
 */
@Composable
fun PlayingEqIcon(
    modifier: Modifier = Modifier,
    color: Color,
    isPlaying: Boolean = true,
    bars: Int = 3,
    minHeightFraction: Float = 0.28f,
    maxHeightFraction: Float = 1.0f,
    phaseDurationMillis: Int = 2400,
    wanderDurationMillis: Int = 8000,
    gapFraction: Float = 0.30f,
) {
    val infiniteTransition = rememberInfiniteTransition(label = "eqDriver")

    val phase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec =
            infiniteRepeatable(
                animation = tween(durationMillis = phaseDurationMillis, easing = LinearEasing),
                repeatMode = RepeatMode.Restart,
            ),
        label = "phase",
    )

    val wander by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec =
            infiniteRepeatable(
                animation = tween(durationMillis = wanderDurationMillis, easing = LinearEasing),
                repeatMode = RepeatMode.Restart,
            ),
        label = "wander",
    )

    val activity by animateFloatAsState(
        targetValue = if (isPlaying) 1f else 0f,
        animationSpec = tween(durationMillis = 240, easing = FastOutSlowInEasing),
        label = "activity",
    )

    val speeds = remember(bars) { List(bars) { (it + 1).toFloat() } }
    val shifts = remember(bars) { List(bars) { i -> i * 0.9f } }

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val layout = PlayingEqIconDefaults.calculateEqLayout(w, bars, gapFraction)
        val barW = layout.barW
        val gap = layout.gap
        val startX = layout.startX
        val corner = CornerRadius(barW / 2f, barW / 2f)

        repeat(bars) { i ->
            val slowShift = 0.6f * sin(wander + i * 0.4f)
            val slowAmp = 0.85f + 0.15f * sin(wander * 0.5f + 1.1f + i * 0.3f)
            val v = (sin(phase * speeds[i] + shifts[i] + slowShift) * slowAmp + 1f) * 0.5f
            val eased = v * v * (3f - 2f * v)
            val fracBars = minHeightFraction + (maxHeightFraction - minHeightFraction) * eased
            val barH = h * fracBars
            val dotH = barW
            val blendedH = dotH + (barH - dotH) * activity
            val top = (h - blendedH) / 2f
            val left = startX + i * (barW + gap)

            drawRoundRect(
                color = color,
                topLeft = Offset(left, top),
                size = Size(barW, blendedH),
                cornerRadius = corner,
            )
        }
    }
}
