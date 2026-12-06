/*
 * Metrolist Project (C) 2026
 * Adapted from Rhythm EdgeBlend, MarqueeText, RhythmAdaptiveModalSheet, and RhythmGroupedMenu (GPL-3.0)
 */

package com.metrolist.android.ui.rhythm.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.MarqueeSpacing
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheetDefaults
import androidx.compose.material3.ModalBottomSheetProperties
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.SubcomposeLayout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import com.metrolist.android.ui.component.DensityAwareDialog
import com.metrolist.shared.generated.resources.Res
import com.metrolist.shared.generated.resources.close
import com.metrolist.shared.ui.LocalIsTv
import com.metrolist.shared.ui.components.ModalBottomSheet
import com.metrolist.shared.ui.components.ModalSheetState
import com.metrolist.shared.ui.components.rememberModalSheetState
import com.metrolist.shared.ui.haptics.HapticEvent
import com.metrolist.shared.ui.haptics.rememberMetrolistHaptics
import com.metrolist.shared.ui.icons.MetrolistIcons
import kotlinx.coroutines.delay
import org.jetbrains.compose.resources.stringResource

private const val EDGE_RAMP_STEPS = 10
private const val DEFAULT_EDGE_SOFTNESS = 2.5f

private val FadeInStops: Array<Pair<Float, Color>> =
    Array(EDGE_RAMP_STEPS + 1) { i ->
        val t = i / EDGE_RAMP_STEPS.toFloat()
        val eased = t * t * (3f - 2f * t)
        t to Color.Black.copy(alpha = eased)
    }

private val FadeOutStops: Array<Pair<Float, Color>> =
    Array(EDGE_RAMP_STEPS + 1) { i ->
        val t = i / EDGE_RAMP_STEPS.toFloat()
        val eased = 1f - t * t * (3f - 2f * t)
        t to Color.Black.copy(alpha = eased)
    }

/**
 * Blends leading and trailing horizontal scroll edges using smoothstep alpha masking.
 */
fun Modifier.horizontalEdgeBlend(
    lazyListState: LazyListState? = null,
    scrollState: ScrollState? = null,
    fadeWidth: Dp = 20.dp,
    softness: Float = DEFAULT_EDGE_SOFTNESS,
): Modifier =
    composed {
        val canScrollBackward by remember(lazyListState, scrollState) {
            derivedStateOf {
                lazyListState?.canScrollBackward ?: scrollState?.canScrollBackward ?: false
            }
        }
        val canScrollForward by remember(lazyListState, scrollState) {
            derivedStateOf {
                lazyListState?.canScrollForward ?: scrollState?.canScrollForward ?: false
            }
        }

        val startFade by animateDpAsState(
            targetValue = if (canScrollBackward) fadeWidth else 0.dp,
            animationSpec =
                spring(
                    dampingRatio = Spring.DampingRatioNoBouncy,
                    stiffness = Spring.StiffnessMedium,
                ),
            label = "HorizontalEdgeBlendStart",
        )

        val endFade by animateDpAsState(
            targetValue = if (canScrollForward) fadeWidth else 0.dp,
            animationSpec =
                spring(
                    dampingRatio = Spring.DampingRatioNoBouncy,
                    stiffness = Spring.StiffnessMedium,
                ),
            label = "HorizontalEdgeBlendEnd",
        )

        this
            .graphicsLayer {
                compositingStrategy =
                    if (startFade > 0.dp || endFade > 0.dp) {
                        CompositingStrategy.Offscreen
                    } else {
                        CompositingStrategy.Auto
                    }
            }.drawWithContent {
                drawContent()

                if (startFade > 0.dp) {
                    val width = startFade.toPx() * softness
                    drawRect(
                        brush =
                            Brush.horizontalGradient(
                                *FadeInStops,
                                startX = 0f,
                                endX = width,
                            ),
                        blendMode = BlendMode.DstIn,
                    )
                }

                if (endFade > 0.dp) {
                    val width = endFade.toPx() * softness
                    drawRect(
                        brush =
                            Brush.horizontalGradient(
                                *FadeOutStops,
                                startX = size.width - width,
                                endX = size.width,
                            ),
                        blendMode = BlendMode.DstIn,
                    )
                }
            }
    }

internal object MarqueePolicy {
    fun shouldAnimateMarquee(
        textWidthPx: Int,
        maxWidthPx: Int,
        effectivelyEnabled: Boolean,
    ): Boolean {
        if (!effectivelyEnabled) return false
        if (maxWidthPx <= 0 || maxWidthPx == Int.MAX_VALUE) return false
        return textWidthPx > maxWidthPx
    }

    fun computeSafeFadeEdgeWidthPx(
        requestedFadePx: Float,
        containerWidthPx: Float,
    ): Float {
        if (!requestedFadePx.isFinite() || !containerWidthPx.isFinite()) return 0f
        if (requestedFadePx <= 0f || containerWidthPx <= 0f) return 0f
        return minOf(requestedFadePx, containerWidthPx / 3f)
    }

    fun computeLeftMaskAlpha(isScrolling: Boolean): Float = if (isScrolling) 0f else 1f
}

/**
 * Single-line text that automatically enables edge-faded marquee scrolling only when overflowing.
 */
@Composable
fun AutoScrollingTextOnDemand(
    text: String,
    gradientEdgeColor: Color,
    modifier: Modifier = Modifier,
    style: TextStyle = LocalTextStyle.current,
    enabled: Boolean = true,
    textAlign: TextAlign = TextAlign.Start,
    respectGlobalSetting: Boolean = true,
    marqueeEnabled: Boolean = true,
) {
    val effectivelyEnabled = enabled && (!respectGlobalSetting || marqueeEnabled)

    if (!effectivelyEnabled) {
        Text(
            text = text,
            style = style,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = textAlign,
            modifier = modifier,
        )
    } else {
        AutoScrollingText(
            text = text,
            style = style,
            textAlign = textAlign,
            gradientEdgeColor = gradientEdgeColor,
            modifier = modifier,
        )
    }
}

/**
 * Single-line auto-scrolling marquee text with alpha-masked horizontal fade edges.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun AutoScrollingText(
    text: String,
    modifier: Modifier = Modifier,
    style: TextStyle = LocalTextStyle.current,
    textAlign: TextAlign? = null,
    gradientEdgeColor: Color = Color.Transparent,
    gradientWidth: Dp = 24.dp,
    initialDelayMillis: Int = 1500,
    velocity: Dp = 25.dp,
) {
    @Suppress("UNUSED_VARIABLE")
    val unusedEdgeHint = gradientEdgeColor
    val opaqueMask = Color.Black

    SubcomposeLayout(modifier = modifier.clipToBounds()) { constraints ->
        val textPlaceable =
            subcompose("measure_$text") {
                Text(text = text, style = style, maxLines = 1, softWrap = false)
            }[0].measure(constraints.copy(minWidth = 0, maxWidth = Int.MAX_VALUE))

        val isOverflowing =
            MarqueePolicy.shouldAnimateMarquee(
                textWidthPx = textPlaceable.width,
                maxWidthPx = constraints.maxWidth,
                effectivelyEnabled = true,
            )

        val content = @Composable {
            val fillModifier = if (constraints.hasFixedWidth || isOverflowing) Modifier.fillMaxWidth() else Modifier
            if (isOverflowing) {
                val fadeAnimationDuration = 500
                var isScrolling by remember(text, initialDelayMillis) { mutableStateOf(false) }
                LaunchedEffect(text, initialDelayMillis) {
                    isScrolling = false
                    delay(initialDelayMillis.toLong())
                    isScrolling = true
                }

                val leftMaskAlpha by animateFloatAsState(
                    targetValue = MarqueePolicy.computeLeftMaskAlpha(isScrolling),
                    animationSpec = tween(durationMillis = fadeAnimationDuration),
                    label = "LeftMaskAlpha",
                )

                Box(
                    modifier =
                        fillModifier
                            .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
                            .drawWithContent {
                                drawContent()
                                val fadeWidthPx =
                                    MarqueePolicy.computeSafeFadeEdgeWidthPx(
                                        requestedFadePx = gradientWidth.toPx(),
                                        containerWidthPx = size.width,
                                    )
                                if (fadeWidthPx > 0f) {
                                    drawRect(
                                        brush =
                                            Brush.horizontalGradient(
                                                colors = listOf(opaqueMask.copy(alpha = leftMaskAlpha), opaqueMask),
                                                startX = 0f,
                                                endX = fadeWidthPx,
                                            ),
                                        blendMode = BlendMode.DstIn,
                                    )
                                    drawRect(
                                        brush =
                                            Brush.horizontalGradient(
                                                colors = listOf(opaqueMask, Color.Transparent),
                                                startX = size.width - fadeWidthPx,
                                                endX = size.width,
                                            ),
                                        blendMode = BlendMode.DstIn,
                                    )
                                }
                            },
                ) {
                    Text(
                        text = text,
                        style = style,
                        textAlign = textAlign,
                        maxLines = 1,
                        softWrap = false,
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .basicMarquee(
                                    iterations = Int.MAX_VALUE,
                                    spacing = MarqueeSpacing(gradientWidth + 6.dp),
                                    velocity = velocity,
                                    initialDelayMillis = initialDelayMillis,
                                ),
                    )
                }
            } else {
                Text(
                    text = text,
                    style = style,
                    textAlign = textAlign,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = fillModifier,
                )
            }
        }

        val contentPlaceable = subcompose("content_${isOverflowing}_$text", content)[0].measure(constraints)
        layout(contentPlaceable.width, contentPlaceable.height) {
            contentPlaceable.place(0, 0)
        }
    }
}

@Composable
fun MarqueeText(
    text: String,
    modifier: Modifier = Modifier,
    style: TextStyle = LocalTextStyle.current,
    gradientEdgeColor: Color = Color.Transparent,
    enabled: Boolean = true,
) {
    AutoScrollingTextOnDemand(
        text = text,
        style = style,
        gradientEdgeColor = gradientEdgeColor,
        modifier = modifier,
        enabled = enabled,
    )
}

fun Modifier.rhythmMarquee(
    enabled: Boolean = true,
    iterations: Int = Int.MAX_VALUE,
    spacing: MarqueeSpacing = MarqueeSpacing(30.dp),
    velocity: Dp = 30.dp,
    initialDelayMillis: Int = 1200,
): Modifier =
    if (enabled) {
        basicMarquee(
            iterations = iterations,
            spacing = spacing,
            velocity = velocity,
            initialDelayMillis = initialDelayMillis,
        )
    } else {
        this
    }

/**
 * Adaptive display presentation tiers for Rhythm modal sheets on tablets and large screens.
 */
enum class SheetAdaptiveType(
    val defaultMaxWidth: Dp,
) {
    COMPACT_DIALOG(540.dp),
    AUTO_DIALOG(680.dp),
    WIDE_DIALOG(880.dp),
    TWO_PANE_DIALOG(1100.dp),
    BOTTOM_SHEET_ONLY(640.dp),
}

class RhythmAdaptiveSheetScope(
    val isTablet: Boolean,
    val isLandscapeTablet: Boolean,
    val adaptiveType: SheetAdaptiveType,
)

@Composable
fun AdaptiveSheetCloseButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isHovered by interactionSource.collectIsHoveredAsState()
    val isPressed by interactionSource.collectIsPressedAsState()
    val isActive = isHovered || isPressed
    val haptics = rememberMetrolistHaptics()

    val cornerRadius by animateDpAsState(
        targetValue = if (isActive) 18.dp else 10.dp,
        animationSpec =
            spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessMedium,
            ),
        label = "closeButtonCornerRadius",
    )

    val containerColor by animateColorAsState(
        targetValue =
            if (isActive) {
                MaterialTheme.colorScheme.errorContainer
            } else {
                MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.9f)
            },
        animationSpec =
            spring(
                dampingRatio = Spring.DampingRatioNoBouncy,
                stiffness = Spring.StiffnessMedium,
            ),
        label = "closeButtonContainerColor",
    )

    val iconColor by animateColorAsState(
        targetValue =
            if (isActive) {
                MaterialTheme.colorScheme.onErrorContainer
            } else {
                MaterialTheme.colorScheme.surfaceContainerHighest
            },
        animationSpec =
            spring(
                dampingRatio = Spring.DampingRatioNoBouncy,
                stiffness = Spring.StiffnessMedium,
            ),
        label = "closeButtonIconColor",
    )

    val scale by animateFloatAsState(
        targetValue =
            when {
                isPressed -> 0.92f
                isHovered -> 1.08f
                else -> 1f
            },
        animationSpec =
            spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessMedium,
            ),
        label = "closeButtonScale",
    )

    val rotation by animateFloatAsState(
        targetValue = if (isActive) 90f else 0f,
        animationSpec =
            spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessMedium,
            ),
        label = "closeButtonRotation",
    )

    Box(
        modifier =
            modifier
                .size(36.dp)
                .graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                }.clip(RoundedCornerShape(cornerRadius))
                .background(containerColor)
                .clickable(
                    interactionSource = interactionSource,
                    indication = null,
                    onClick = {
                        haptics.perform(HapticEvent.PRESS)
                        onClick()
                    },
                ),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = MetrolistIcons.Outlined.Close,
            contentDescription = stringResource(Res.string.close),
            tint = iconColor,
            modifier =
                Modifier
                    .size(18.dp)
                    .graphicsLayer {
                        rotationZ = rotation
                    },
        )
    }
}

@Composable
fun AdaptiveSheetActionButton(
    onClick: () -> Unit,
    icon: ImageVector,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    normalContainerColor: Color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.9f),
    normalContentColor: Color = MaterialTheme.colorScheme.surfaceContainerHighest,
    activeContainerColor: Color = MaterialTheme.colorScheme.primaryContainer,
    activeContentColor: Color = MaterialTheme.colorScheme.onPrimaryContainer,
    enabled: Boolean = true,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isHovered by interactionSource.collectIsHoveredAsState()
    val isPressed by interactionSource.collectIsPressedAsState()
    val isActive = (isHovered || isPressed) && enabled
    val haptics = rememberMetrolistHaptics()

    val cornerRadius by animateDpAsState(
        targetValue = if (isActive) 18.dp else 10.dp,
        animationSpec =
            spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessMedium,
            ),
        label = "actionButtonCornerRadius",
    )

    val containerColor by animateColorAsState(
        targetValue =
            when {
                !enabled -> MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.4f)
                isActive -> activeContainerColor
                else -> normalContainerColor
            },
        animationSpec =
            spring(
                dampingRatio = Spring.DampingRatioNoBouncy,
                stiffness = Spring.StiffnessMedium,
            ),
        label = "actionButtonContainerColor",
    )

    val iconColor by animateColorAsState(
        targetValue =
            when {
                !enabled -> MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f)
                isActive -> activeContentColor
                else -> normalContentColor
            },
        animationSpec =
            spring(
                dampingRatio = Spring.DampingRatioNoBouncy,
                stiffness = Spring.StiffnessMedium,
            ),
        label = "actionButtonIconColor",
    )

    val scale by animateFloatAsState(
        targetValue =
            when {
                isPressed && enabled -> 0.92f
                isHovered && enabled -> 1.08f
                else -> 1f
            },
        animationSpec =
            spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessMedium,
            ),
        label = "actionButtonScale",
    )

    Box(
        modifier =
            modifier
                .size(36.dp)
                .graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                }.clip(RoundedCornerShape(cornerRadius))
                .background(containerColor)
                .clickable(
                    interactionSource = interactionSource,
                    indication = null,
                    enabled = enabled,
                    onClick = {
                        haptics.perform(HapticEvent.PRESS)
                        onClick()
                    },
                ),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = iconColor,
            modifier = Modifier.size(18.dp),
        )
    }
}

/**
 * Adaptive sheet container matching Rhythm's phone BottomSheet / tablet centered scaled Dialog.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RhythmAdaptiveModalSheet(
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    adaptiveType: SheetAdaptiveType = SheetAdaptiveType.AUTO_DIALOG,
    tabletMaxWidth: Dp? = null,
    showCloseButton: Boolean = true,
    sheetState: ModalSheetState =
        rememberModalSheetState(
            initialValue = SheetValue.Hidden,
            enabledValues = setOf(SheetValue.Hidden, SheetValue.Expanded),
        ),
    shape: Shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
    dialogShape: Shape = RoundedCornerShape(32.dp),
    containerColor: Color = MaterialTheme.colorScheme.surfaceContainer,
    contentColor: Color = MaterialTheme.colorScheme.onSurface,
    tonalElevation: Dp = 0.dp,
    scrimColor: Color = BottomSheetDefaults.ScrimColor,
    dragHandle: @Composable (() -> Unit)? = {
        BottomSheetDefaults.DragHandle(
            color = MaterialTheme.colorScheme.primary,
        )
    },
    properties: ModalBottomSheetProperties = ModalBottomSheetDefaults.properties,
    content: @Composable RhythmAdaptiveSheetScope.() -> Unit,
) {
    val density = LocalDensity.current
    val containerSize = LocalWindowInfo.current.containerSize
    val screenWidth = with(density) { containerSize.width.toDp() }
    val screenHeight = with(density) { containerSize.height.toDp() }
    val isTv = LocalIsTv.current
    val isTablet = screenWidth >= 600.dp || isTv
    val isLandscapeTablet = isTablet && screenWidth > screenHeight
    val effectiveMaxWidth = tabletMaxWidth ?: adaptiveType.defaultMaxWidth

    val scope =
        RhythmAdaptiveSheetScope(
            isTablet = isTablet,
            isLandscapeTablet = isLandscapeTablet,
            adaptiveType = adaptiveType,
        )

    if (isTablet && adaptiveType != SheetAdaptiveType.BOTTOM_SHEET_ONLY) {
        DensityAwareDialog(
            onDismissRequest = onDismissRequest,
            properties =
                DialogProperties(
                    dismissOnBackPress = true,
                    dismissOnClickOutside = true,
                    usePlatformDefaultWidth = false,
                ),
        ) {
            Box(
                modifier =
                    Modifier
                        .fillMaxSize()
                        .background(scrimColor.copy(alpha = 0.55f))
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = onDismissRequest,
                        ).navigationBarsPadding()
                        .imePadding()
                        .padding(
                            horizontal = if (isLandscapeTablet) 36.dp else 24.dp,
                            vertical = 24.dp,
                        ),
                contentAlignment = Alignment.Center,
            ) {
                Surface(
                    modifier =
                        modifier
                            .widthIn(max = effectiveMaxWidth)
                            .fillMaxWidth()
                            .wrapContentHeight()
                            .heightIn(max = screenHeight * 0.90f)
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                                onClick = {},
                            ),
                    shape = dialogShape,
                    color = containerColor,
                    contentColor = contentColor,
                    tonalElevation = tonalElevation,
                    shadowElevation = 16.dp,
                ) {
                    Column(
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .wrapContentHeight()
                                .padding(bottom = 16.dp),
                    ) {
                        if (showCloseButton) {
                            Row(
                                modifier =
                                    Modifier
                                        .fillMaxWidth()
                                        .padding(top = 16.dp, end = 16.dp),
                                horizontalArrangement = Arrangement.End,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                AdaptiveSheetCloseButton(onClick = onDismissRequest)
                            }
                        }

                        Column(
                            modifier =
                                Modifier
                                    .fillMaxWidth()
                                    .wrapContentHeight(),
                        ) {
                            scope.content()
                        }
                    }
                }
            }
        }
    } else {
        ModalBottomSheet(
            onDismissRequest = onDismissRequest,
            modifier =
                modifier
                    .widthIn(max = 640.dp)
                    .fillMaxWidth(),
            sheetState = sheetState,
            shape = shape,
            containerColor = containerColor,
            contentColor = contentColor,
            tonalElevation = tonalElevation,
            scrimColor = scrimColor,
            dragHandle = dragHandle,
            properties = properties,
        ) {
            Column(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .wrapContentHeight(),
            ) {
                scope.content()
            }
        }
    }
}

private val GroupedMenuOuterRadius = 16.dp
private val GroupedMenuInnerRadius = 4.dp
private val GroupedMenuRowSpacing = 3.dp

/**
 * Row model for [RhythmGroupedMenuContent].
 */
data class RhythmMenuItem(
    val title: String,
    val icon: ImageVector,
    val iconContainerColor: Color,
    val iconTint: Color,
    val isDestructive: Boolean = false,
    val onClick: () -> Unit,
)

/**
 * Connected grouped menu rows styled after Rhythm's overflow and header menus.
 */
@Composable
fun RhythmGroupedMenuContent(
    items: List<RhythmMenuItem>,
    modifier: Modifier = Modifier,
) {
    if (items.isEmpty()) return

    val haptics = rememberMetrolistHaptics()

    Column(
        modifier =
            modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(GroupedMenuRowSpacing),
    ) {
        items.forEachIndexed { index, item ->
            Surface(
                onClick = {
                    haptics.perform(HapticEvent.PRESS)
                    item.onClick()
                },
                shape = groupedMenuRowShape(index, items.size),
                color = MaterialTheme.colorScheme.surfaceContainer,
                contentColor = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Surface(
                        modifier = Modifier.size(28.dp),
                        shape = CircleShape,
                        color = item.iconContainerColor,
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.fillMaxSize(),
                        ) {
                            Icon(
                                imageVector = item.icon,
                                contentDescription = null,
                                tint = item.iconTint,
                                modifier = Modifier.size(16.dp),
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(10.dp))

                    Text(
                        text = item.title,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium,
                        color =
                            if (item.isDestructive) {
                                MaterialTheme.colorScheme.error
                            } else {
                                MaterialTheme.colorScheme.onSurface
                            },
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}

private fun groupedMenuRowShape(
    index: Int,
    totalItems: Int,
): RoundedCornerShape =
    when {
        totalItems <= 1 -> {
            RoundedCornerShape(GroupedMenuOuterRadius)
        }

        index == 0 -> {
            RoundedCornerShape(
                topStart = GroupedMenuOuterRadius,
                topEnd = GroupedMenuOuterRadius,
                bottomStart = GroupedMenuInnerRadius,
                bottomEnd = GroupedMenuInnerRadius,
            )
        }

        index == totalItems - 1 -> {
            RoundedCornerShape(
                topStart = GroupedMenuInnerRadius,
                topEnd = GroupedMenuInnerRadius,
                bottomStart = GroupedMenuOuterRadius,
                bottomEnd = GroupedMenuOuterRadius,
            )
        }

        else -> {
            RoundedCornerShape(GroupedMenuInnerRadius)
        }
    }
