/*
 * Metrolist Project (C) 2026
 * Adapted from Rhythm MiniPlayerMotion & MiniPlayerMotionTokens (GPL-3.0)
 */

package com.metrolist.android.ui.rhythm.player

import androidx.compose.animation.ContentTransform
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.ui.unit.IntOffset

/**
 * Material 3 and M3 Expressive motion constants used by Rhythm mini-players and play/pause morphing.
 */
object RhythmMiniPlayerMotionTokens {
    val EasingEmphasizedDecelerate = CubicBezierEasing(0.05f, 0.7f, 0.1f, 1.0f)
    val EasingEmphasizedAccelerate = CubicBezierEasing(0.3f, 0.0f, 0.8f, 0.15f)

    const val DURATION_SHORT_3 = 150
    const val DURATION_SHORT_4 = 200
    const val DURATION_LONG_1 = 450

    const val STANDARD_SPATIAL_DAMPING = 0.9f
    const val STANDARD_SPATIAL_STIFFNESS = 700.0f
    const val STANDARD_FAST_SPATIAL_DAMPING = 0.9f
    const val STANDARD_FAST_SPATIAL_STIFFNESS = 1400.0f
    const val STANDARD_SLOW_SPATIAL_DAMPING = 0.9f
    const val STANDARD_SLOW_SPATIAL_STIFFNESS = 300.0f
    const val STANDARD_EFFECTS_DAMPING = 1.0f
    const val STANDARD_EFFECTS_STIFFNESS = 1600.0f
    const val STANDARD_FAST_EFFECTS_DAMPING = 1.0f
    const val STANDARD_FAST_EFFECTS_STIFFNESS = 3800.0f

    const val EXPRESSIVE_SPATIAL_DAMPING = 0.8f
    const val EXPRESSIVE_SPATIAL_STIFFNESS = 380.0f
    const val EXPRESSIVE_FAST_SPATIAL_DAMPING = 0.6f
    const val EXPRESSIVE_FAST_SPATIAL_STIFFNESS = 800.0f
    const val EXPRESSIVE_SLOW_SPATIAL_DAMPING = 0.8f
    const val EXPRESSIVE_SLOW_SPATIAL_STIFFNESS = 200.0f
    const val EXPRESSIVE_EFFECTS_DAMPING = 1.0f
    const val EXPRESSIVE_EFFECTS_STIFFNESS = 1600.0f
    const val EXPRESSIVE_FAST_EFFECTS_DAMPING = 1.0f
    const val EXPRESSIVE_FAST_EFFECTS_STIFFNESS = 3800.0f
}

/**
 * Direction of track changes for coordinated slide/scale transitions in the mini-player.
 */
enum class RhythmTrackChangeDirection {
    FORWARD,
    BACKWARD,
    NONE,
}

/**
 * Motion configuration resolved for either Material 3 Expressive or Standard styles.
 */
@Immutable
data class RhythmMiniPlayerMotionConfig(
    val isExpressive: Boolean,
    val spatialSpring: FiniteAnimationSpec<Float>,
    val fastSpatialSpring: FiniteAnimationSpec<Float>,
    val slowSpatialSpring: FiniteAnimationSpec<Float>,
    val effectsSpring: FiniteAnimationSpec<Float>,
    val fastEffectsSpring: FiniteAnimationSpec<Float>,
    val pressScale: Float,
)

object RhythmMiniPlayerMotion {
    @Composable
    fun resolveConfig(isExpressive: Boolean): RhythmMiniPlayerMotionConfig =
        remember(isExpressive) {
            if (isExpressive) {
                RhythmMiniPlayerMotionConfig(
                    isExpressive = true,
                    spatialSpring =
                        spring(
                            dampingRatio = RhythmMiniPlayerMotionTokens.EXPRESSIVE_SPATIAL_DAMPING,
                            stiffness = RhythmMiniPlayerMotionTokens.EXPRESSIVE_SPATIAL_STIFFNESS,
                        ),
                    fastSpatialSpring =
                        spring(
                            dampingRatio = RhythmMiniPlayerMotionTokens.EXPRESSIVE_FAST_SPATIAL_DAMPING,
                            stiffness = RhythmMiniPlayerMotionTokens.EXPRESSIVE_FAST_SPATIAL_STIFFNESS,
                        ),
                    slowSpatialSpring =
                        spring(
                            dampingRatio = RhythmMiniPlayerMotionTokens.EXPRESSIVE_SLOW_SPATIAL_DAMPING,
                            stiffness = RhythmMiniPlayerMotionTokens.EXPRESSIVE_SLOW_SPATIAL_STIFFNESS,
                        ),
                    effectsSpring =
                        spring(
                            dampingRatio = RhythmMiniPlayerMotionTokens.EXPRESSIVE_EFFECTS_DAMPING,
                            stiffness = RhythmMiniPlayerMotionTokens.EXPRESSIVE_EFFECTS_STIFFNESS,
                        ),
                    fastEffectsSpring =
                        spring(
                            dampingRatio = RhythmMiniPlayerMotionTokens.EXPRESSIVE_FAST_EFFECTS_DAMPING,
                            stiffness = RhythmMiniPlayerMotionTokens.EXPRESSIVE_FAST_EFFECTS_STIFFNESS,
                        ),
                    pressScale = 0.96f,
                )
            } else {
                RhythmMiniPlayerMotionConfig(
                    isExpressive = false,
                    spatialSpring =
                        spring(
                            dampingRatio = RhythmMiniPlayerMotionTokens.STANDARD_SPATIAL_DAMPING,
                            stiffness = RhythmMiniPlayerMotionTokens.STANDARD_SPATIAL_STIFFNESS,
                        ),
                    fastSpatialSpring =
                        spring(
                            dampingRatio = RhythmMiniPlayerMotionTokens.STANDARD_FAST_SPATIAL_DAMPING,
                            stiffness = RhythmMiniPlayerMotionTokens.STANDARD_FAST_SPATIAL_STIFFNESS,
                        ),
                    slowSpatialSpring =
                        spring(
                            dampingRatio = RhythmMiniPlayerMotionTokens.STANDARD_SLOW_SPATIAL_DAMPING,
                            stiffness = RhythmMiniPlayerMotionTokens.STANDARD_SLOW_SPATIAL_STIFFNESS,
                        ),
                    effectsSpring =
                        spring(
                            dampingRatio = RhythmMiniPlayerMotionTokens.STANDARD_EFFECTS_DAMPING,
                            stiffness = RhythmMiniPlayerMotionTokens.STANDARD_EFFECTS_STIFFNESS,
                        ),
                    fastEffectsSpring =
                        spring(
                            dampingRatio = RhythmMiniPlayerMotionTokens.STANDARD_FAST_EFFECTS_DAMPING,
                            stiffness = RhythmMiniPlayerMotionTokens.STANDARD_FAST_EFFECTS_STIFFNESS,
                        ),
                    pressScale = 0.985f,
                )
            }
        }

    /**
     * Elastic spring transition for artwork and metadata when advancing to next or previous tracks.
     */
    fun createTrackTransition(
        direction: RhythmTrackChangeDirection,
        isExpressive: Boolean,
        isRtl: Boolean = false,
    ): ContentTransform {
        val rtlSign = if (isRtl) -1 else 1
        val enterSlideFactor = (if (direction == RhythmTrackChangeDirection.FORWARD) 0.40f else -0.40f) * rtlSign
        val exitSlideFactor = (if (direction == RhythmTrackChangeDirection.FORWARD) -0.35f else 0.35f) * rtlSign

        val enterOffsetSpring =
            if (isExpressive) {
                spring<IntOffset>(dampingRatio = 0.76f, stiffness = 420f)
            } else {
                spring<IntOffset>(dampingRatio = 0.90f, stiffness = 650f)
            }

        val enterFloatSpring =
            if (isExpressive) {
                spring<Float>(dampingRatio = 0.76f, stiffness = 420f)
            } else {
                spring<Float>(dampingRatio = 0.90f, stiffness = 650f)
            }

        val enterSlide =
            if (direction == RhythmTrackChangeDirection.NONE) {
                slideInHorizontally(
                    initialOffsetX = { 0 },
                    animationSpec = enterOffsetSpring,
                )
            } else {
                slideInHorizontally(
                    initialOffsetX = { (it * enterSlideFactor).toInt() },
                    animationSpec = enterOffsetSpring,
                )
            }

        val enterScale =
            scaleIn(
                initialScale = if (isExpressive) 0.90f else 0.96f,
                animationSpec = enterFloatSpring,
            )

        val enterFade =
            fadeIn(
                animationSpec =
                    tween(
                        durationMillis = RhythmMiniPlayerMotionTokens.DURATION_SHORT_4,
                        easing = RhythmMiniPlayerMotionTokens.EasingEmphasizedDecelerate,
                    ),
            )

        val exitOffsetSpec =
            tween<IntOffset>(
                durationMillis = RhythmMiniPlayerMotionTokens.DURATION_SHORT_4,
                easing = RhythmMiniPlayerMotionTokens.EasingEmphasizedAccelerate,
            )

        val exitSlide =
            if (direction == RhythmTrackChangeDirection.NONE) {
                slideOutHorizontally(
                    targetOffsetX = { 0 },
                    animationSpec = exitOffsetSpec,
                )
            } else {
                slideOutHorizontally(
                    targetOffsetX = { (it * exitSlideFactor).toInt() },
                    animationSpec = exitOffsetSpec,
                )
            }

        val exitScale =
            scaleOut(
                targetScale = if (isExpressive) 0.92f else 0.96f,
                animationSpec =
                    tween(
                        durationMillis = RhythmMiniPlayerMotionTokens.DURATION_SHORT_4,
                        easing = RhythmMiniPlayerMotionTokens.EasingEmphasizedAccelerate,
                    ),
            )

        val exitFade =
            fadeOut(
                animationSpec =
                    tween(
                        durationMillis = RhythmMiniPlayerMotionTokens.DURATION_SHORT_3,
                        easing = RhythmMiniPlayerMotionTokens.EasingEmphasizedAccelerate,
                    ),
            )

        return (enterSlide + enterScale + enterFade).togetherWith(exitSlide + exitScale + exitFade)
    }
}
