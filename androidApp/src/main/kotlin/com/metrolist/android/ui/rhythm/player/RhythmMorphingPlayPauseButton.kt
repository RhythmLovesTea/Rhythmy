/*
 * Metrolist Project (C) 2026
 * Adapted from Rhythm MorphingPlayPauseButton (GPL-3.0)
 */

@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package com.metrolist.android.ui.rhythm.player

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.toPath
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Matrix
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.graphics.shapes.Morph
import com.metrolist.android.ui.rhythm.components.M3CircularLoader
import com.metrolist.shared.generated.resources.Res
import com.metrolist.shared.generated.resources.loading
import com.metrolist.shared.generated.resources.pause
import com.metrolist.shared.generated.resources.play
import com.metrolist.shared.settings.Settings
import com.metrolist.shared.ui.icons.MetrolistIcons
import kotlinx.coroutines.isActive
import org.jetbrains.compose.resources.stringResource

/**
 * Play/pause action button matching Rhythm's Material 3 Expressive morphing pill/cookie physics.
 *
 * When [isExpressive] is enabled, the container morphs from [MaterialShapes.Circle] (paused)
 * to [MaterialShapes.Cookie9Sided] (playing), rotates slowly while [active] and playing,
 * and glides to an emphasized decelerated rest on pause. When [active] is false (sheet expanded
 * or app backgrounded), the rotation coroutine stops immediately.
 */
@Composable
fun RhythmMorphingPlayPauseButton(
    isPlaying: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 44.dp,
    iconSize: Dp = (size * 0.45f).coerceIn(18.dp, 30.dp),
    isMediaLoading: Boolean = false,
    isExpressive: Boolean = Settings.shared.rhythmMorphingPlayButton,
    active: Boolean = true,
    enabled: Boolean = true,
    containerColor: Color = MaterialTheme.colorScheme.primary,
    contentColor: Color = MaterialTheme.colorScheme.onPrimary,
    overrideIcon: ImageVector? = null,
    contentDescription: String? = null,
) {
    val morph = remember { Morph(MaterialShapes.Circle, MaterialShapes.Cookie9Sided) }
    val morphPath = remember { Path() }
    val matrix = remember { Matrix() }

    val showMorphingShape = isExpressive && overrideIcon == null
    val morphProgress by animateFloatAsState(
        targetValue = if (isPlaying && showMorphingShape) 1f else 0f,
        animationSpec =
            spring(
                dampingRatio = RhythmMiniPlayerMotionTokens.EXPRESSIVE_SPATIAL_DAMPING,
                stiffness = RhythmMiniPlayerMotionTokens.EXPRESSIVE_SPATIAL_STIFFNESS,
            ),
        label = "rhythmPlayPauseMorph",
    )

    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val pressScale by animateFloatAsState(
        targetValue =
            if (isPressed && enabled) {
                if (isExpressive) 0.92f else 0.96f
            } else {
                1f
            },
        animationSpec =
            spring(
                dampingRatio =
                    if (isExpressive) {
                        RhythmMiniPlayerMotionTokens.EXPRESSIVE_FAST_SPATIAL_DAMPING
                    } else {
                        RhythmMiniPlayerMotionTokens.STANDARD_FAST_SPATIAL_DAMPING
                    },
                stiffness =
                    if (isExpressive) {
                        RhythmMiniPlayerMotionTokens.EXPRESSIVE_FAST_SPATIAL_STIFFNESS
                    } else {
                        RhythmMiniPlayerMotionTokens.STANDARD_FAST_SPATIAL_STIFFNESS
                    },
            ),
        label = "rhythmPlayPausePressScale",
    )

    val rotationAngle = remember { Animatable(0f) }

    LaunchedEffect(active, isPlaying, showMorphingShape, isMediaLoading) {
        if (!showMorphingShape || !active || isMediaLoading) return@LaunchedEffect

        if (isPlaying) {
            while (isActive) {
                val baseAngle = rotationAngle.value % 360f
                if (baseAngle != rotationAngle.value) {
                    rotationAngle.snapTo(baseAngle)
                }
                rotationAngle.animateTo(
                    targetValue = baseAngle + 360f,
                    animationSpec = tween(durationMillis = 14_000, easing = LinearEasing),
                )
            }
        } else if (rotationAngle.value > 0f) {
            val baseAngle = rotationAngle.value % 360f
            if (baseAngle != rotationAngle.value) {
                rotationAngle.snapTo(baseAngle)
            }
            rotationAngle.animateTo(
                targetValue = baseAngle + 24f,
                animationSpec =
                    tween(
                        durationMillis = RhythmMiniPlayerMotionTokens.DURATION_LONG_1,
                        easing = RhythmMiniPlayerMotionTokens.EasingEmphasizedDecelerate,
                    ),
            )
        }
    }

    val resolvedDescription =
        contentDescription
            ?: when {
                isMediaLoading -> stringResource(Res.string.loading)
                isPlaying -> stringResource(Res.string.pause)
                else -> stringResource(Res.string.play)
            }

    Box(
        modifier =
            modifier
                .size(size)
                .graphicsLayer {
                    scaleX = pressScale
                    scaleY = pressScale
                }.clickable(
                    interactionSource = interactionSource,
                    indication = null,
                    enabled = enabled,
                    role = Role.Button,
                    onClickLabel = resolvedDescription,
                    onClick = onClick,
                ).semantics {
                    this.contentDescription = resolvedDescription
                },
        contentAlignment = Alignment.Center,
    ) {
        if (isMediaLoading) {
            Box(
                modifier =
                    Modifier
                        .fillMaxSize()
                        .clip(CircleShape)
                        .background(containerColor),
                contentAlignment = Alignment.Center,
            ) {
                M3CircularLoader(
                    modifier = Modifier.size(iconSize),
                    color = contentColor,
                    trackColor = contentColor.copy(alpha = 0.24f),
                )
            }
        } else {
            if (showMorphingShape) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    rotate(degrees = rotationAngle.value) {
                        morph.toPath(progress = morphProgress, path = morphPath)
                        matrix.reset()
                        matrix.scale(this.size.width, this.size.height)
                        morphPath.transform(matrix)
                        val bounds = morphPath.getBounds()
                        morphPath.translate(center - bounds.center)
                        drawPath(path = morphPath, color = containerColor, style = Fill)
                    }
                }
            } else {
                Box(
                    modifier =
                        Modifier
                            .fillMaxSize()
                            .clip(CircleShape)
                            .background(containerColor),
                )
            }

            if (overrideIcon != null) {
                Icon(
                    imageVector = overrideIcon,
                    contentDescription = null,
                    tint = contentColor,
                    modifier = Modifier.size(iconSize),
                )
            } else {
                Crossfade(
                    targetState = isPlaying,
                    animationSpec =
                        tween(
                            durationMillis =
                                if (isExpressive) {
                                    RhythmMiniPlayerMotionTokens.DURATION_SHORT_4
                                } else {
                                    RhythmMiniPlayerMotionTokens.DURATION_SHORT_3
                                },
                        ),
                    label = "rhythmPlayPauseIconMorph",
                ) { playing ->
                    Icon(
                        imageVector = if (playing) MetrolistIcons.Rounded.Pause else MetrolistIcons.Rounded.PlayArrow,
                        contentDescription = null,
                        tint = contentColor,
                        modifier = Modifier.size(iconSize),
                    )
                }
            }
        }
    }
}
