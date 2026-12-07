/*
 * Metrolist Project (C) 2026
 * Adapted from Rhythm LocalNavigation and ExpressiveNavigation (GPL-3.0)
 */

@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package com.metrolist.android.ui.rhythm.navigation

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationItemIconPosition
import androidx.compose.material3.ShortNavigationBar
import androidx.compose.material3.ShortNavigationBarArrangement
import androidx.compose.material3.ShortNavigationBarItem
import androidx.compose.material3.ShortNavigationBarItemDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteType
import androidx.compose.material3.ripple
import androidx.compose.material3.surfaceColorAtElevation
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.AbsoluteAlignment
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.metrolist.android.ui.rhythm.theme.ExpressiveMaterialShape
import com.metrolist.android.ui.rhythm.theme.rememberRhythmExpressiveShape
import com.metrolist.android.ui.rhythm.theme.safeRhythmShadow
import com.metrolist.shared.constants.WideNavigationRailCollapsedWidth
import com.metrolist.shared.constants.WideNavigationRailExpandedWidth
import com.metrolist.shared.settings.Settings
import com.metrolist.shared.ui.LocalIsTv
import com.metrolist.shared.ui.navigation.AdaptiveFormFactor
import com.metrolist.shared.ui.navigation.AdaptiveLayout
import com.metrolist.shared.ui.navigation.AdaptiveNavigationItem
import com.metrolist.shared.ui.navigation.isNavigationBar
import com.metrolist.shared.ui.navigation.isShortNavigationBar
import kotlin.math.roundToInt

private const val BASE_NAV_HEIGHT_DP = 64f
private const val COMPACT_NAV_HEIGHT_DP = 60f
private const val MIN_NAV_HEIGHT_DP = 60f
private const val MAX_NAV_HEIGHT_DP = 74f
private val DockedFilletRadius = 24.dp
private val SlimNavBarHeight = 56.dp

@Immutable
internal data class RhythmNavBarDimensions(
    val heightDp: Float,
    val selectedPillMinWidthDp: Float,
    val pillInnerHeightDp: Float,
    val pillHorizontalPaddingDp: Float,
    val unselectedHorizontalPaddingDp: Float,
)

internal fun resolveRhythmNavBarDimensions(
    windowWidthDp: Int,
    windowHeightDp: Int,
    fontScale: Float,
): RhythmNavBarDimensions {
    val isCompactViewport = (windowHeightDp in 1 until 640) || (windowWidthDp in 1 until 360)
    val baseHeight = if (isCompactViewport) COMPACT_NAV_HEIGHT_DP else BASE_NAV_HEIGHT_DP
    val safeFontScale = if (fontScale.isFinite() && fontScale > 0f) fontScale.coerceIn(0.85f, 1.35f) else 1f
    val extraFontHeadroom = (safeFontScale - 1f).coerceAtLeast(0f) * 14f
    val heightDp = (baseHeight + extraFontHeadroom).coerceIn(MIN_NAV_HEIGHT_DP, MAX_NAV_HEIGHT_DP)
    val isNarrowWidth = windowWidthDp in 1 until 360
    val isExpandedWidth = windowWidthDp >= 600
    return RhythmNavBarDimensions(
        heightDp = heightDp,
        selectedPillMinWidthDp =
            when {
                isNarrowWidth -> 96f
                isExpandedWidth -> 128f
                else -> 112f
            },
        pillInnerHeightDp = (heightDp - 16f).coerceIn(44f, 54f),
        pillHorizontalPaddingDp = if (isNarrowWidth) 14f else 18f,
        unselectedHorizontalPaddingDp = if (isNarrowWidth) 12f else 16f,
    )
}

@Composable
private fun rhythmFloatingNavContainerColor(): Color {
    val scheme = MaterialTheme.colorScheme
    // Pure black collapses surfaceContainer onto background; surfaceColorAtElevation preserves pill contrast.
    return if (scheme.surfaceContainer == scheme.background) {
        scheme.surfaceColorAtElevation(3.dp)
    } else {
        scheme.surfaceContainer
    }
}

/**
 * Rhythm root navigation scaffold for touch, tablet, TV, and automotive layouts.
 * Keeps [content] under a single stable layout hierarchy across bar/rail and floating/docked transitions.
 */
@Composable
fun <T> RhythmNavigationScaffold(
    layout: AdaptiveLayout,
    items: List<AdaptiveNavigationItem<T>>,
    selectedKey: T?,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier,
    navigationVisible: Boolean = true,
    floatingNavigation: Boolean = false,
    floatingRail: Boolean = false,
    floatingSeparateKey: T? = null,
    onFloatingNavigationOccupiedHeightChanged: (Dp) -> Unit = {},
    navigationSuiteType: NavigationSuiteType = layout.navigationSuiteType,
    containerColor: Color = Color.Transparent,
    itemModifier: @Composable (T) -> Modifier = { Modifier },
    content: @Composable () -> Unit,
) {
    val hasBottomNavigation = navigationSuiteType.isNavigationBar
    val isFloatingBottomBar = hasBottomNavigation && floatingNavigation
    val isDockedBottomBar = hasBottomNavigation && !floatingNavigation
    val usesNavigationRail = !hasBottomNavigation && navigationSuiteType != NavigationSuiteType.None
    val isTv = LocalIsTv.current
    val isExpandedRail = navigationSuiteType == NavigationSuiteType.WideNavigationRailExpanded
    val isFloatingRail = usesNavigationRail && floatingRail && !isTv && !isExpandedRail && layout.formFactor == AdaptiveFormFactor.TOUCH
    val slimNavBar = navigationSuiteType.isShortNavigationBar

    LaunchedEffect(isFloatingBottomBar) {
        if (!isFloatingBottomBar) {
            onFloatingNavigationOccupiedHeightChanged(0.dp)
        }
    }

    val density = LocalDensity.current

    Row(modifier = modifier.fillMaxSize().background(containerColor)) {
        AnimatedVisibility(
            visible = usesNavigationRail && navigationVisible,
            enter =
                expandHorizontally(
                    animationSpec = spring(dampingRatio = 0.9f, stiffness = 500f),
                    expandFrom = Alignment.Start,
                ) + fadeIn(spring(dampingRatio = 0.9f, stiffness = 500f)),
            exit =
                shrinkHorizontally(
                    animationSpec = spring(dampingRatio = 0.9f, stiffness = 500f),
                    shrinkTowards = Alignment.Start,
                ) + fadeOut(spring(dampingRatio = 0.9f, stiffness = 500f)),
        ) {
            RhythmNavigationRail(
                items = items,
                selectedKey = selectedKey,
                onSelect = onSelect,
                isFloating = isFloatingRail,
                isExpanded = isExpandedRail,
                iconOnly = Settings.shared.slimNavBar && !isFloatingRail && !isExpandedRail,
                itemModifier = itemModifier,
            )
        }

        Column(modifier = Modifier.weight(1f).fillMaxHeight()) {
            Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                Box(
                    modifier =
                        Modifier
                            .fillMaxSize()
                            .then(if (hasBottomNavigation) Modifier.clipToBounds() else Modifier),
                ) {
                    CompositionLocalProvider(
                        LocalContentColor provides MaterialTheme.colorScheme.onSurface,
                        content = content,
                    )
                }

                // Signature 24dp concave fillets live inside the content box so they never inflate docked bar height.
                RhythmDockedConcaveFilletsOverlay(
                    visible = isDockedBottomBar && navigationVisible,
                    containerColor = MaterialTheme.colorScheme.surfaceContainer,
                    modifier = Modifier.align(Alignment.BottomCenter),
                )

                RhythmFloatingNavigationHost(
                    visible = isFloatingBottomBar && navigationVisible,
                    measureOccupiedHeight = isFloatingBottomBar,
                    items = items,
                    selectedKey = selectedKey,
                    onSelect = onSelect,
                    separateKey = floatingSeparateKey,
                    itemModifier = itemModifier,
                    onOccupiedHeightChanged = onFloatingNavigationOccupiedHeightChanged,
                    modifier = Modifier.align(Alignment.BottomCenter),
                )
            }

            AnimatedVisibility(
                visible = isDockedBottomBar && navigationVisible,
                enter =
                    expandVertically(
                        animationSpec = spring(dampingRatio = 0.9f, stiffness = 700f),
                        expandFrom = Alignment.Bottom,
                    ) + fadeIn(spring(dampingRatio = 0.9f, stiffness = 700f)),
                exit =
                    shrinkVertically(
                        animationSpec = spring(dampingRatio = 0.9f, stiffness = 700f),
                        shrinkTowards = Alignment.Bottom,
                    ) + fadeOut(spring(dampingRatio = 0.9f, stiffness = 700f)),
            ) {
                RhythmDockedNavigationBar(
                    items = items,
                    selectedKey = selectedKey,
                    onSelect = onSelect,
                    slim = slimNavBar,
                    isCompact = navigationSuiteType == NavigationSuiteType.ShortNavigationBarCompact,
                    itemModifier = itemModifier,
                )
            }
        }
    }
}

@Composable
private fun RhythmDockedConcaveFilletsOverlay(
    visible: Boolean,
    containerColor: Color,
    modifier: Modifier = Modifier,
) {
    AnimatedVisibility(
        visible = visible,
        modifier = modifier,
        enter = fadeIn(spring(dampingRatio = 0.9f, stiffness = 700f)),
        exit = fadeOut(spring(dampingRatio = 0.9f, stiffness = 700f)),
    ) {
        RhythmDockedConcaveFillets(containerColor = containerColor)
    }
}

@Composable
private fun <T> RhythmFloatingNavigationHost(
    visible: Boolean,
    measureOccupiedHeight: Boolean,
    items: List<AdaptiveNavigationItem<T>>,
    selectedKey: T?,
    onSelect: (T) -> Unit,
    separateKey: T?,
    itemModifier: @Composable (T) -> Modifier,
    onOccupiedHeightChanged: (Dp) -> Unit,
    modifier: Modifier = Modifier,
) {
    val density = LocalDensity.current
    Box(
        modifier =
            modifier.onSizeChanged { size ->
                if (measureOccupiedHeight) {
                    onOccupiedHeightChanged(with(density) { size.height.toDp() })
                }
            },
    ) {
        AnimatedVisibility(
            visible = visible,
            enter =
                expandVertically(
                    animationSpec = spring(dampingRatio = 0.9f, stiffness = 550f),
                    expandFrom = Alignment.Bottom,
                ) + fadeIn(spring(dampingRatio = 0.9f, stiffness = 550f)),
            exit =
                shrinkVertically(
                    animationSpec = spring(dampingRatio = 0.9f, stiffness = 550f),
                    shrinkTowards = Alignment.Bottom,
                ) + fadeOut(spring(dampingRatio = 0.9f, stiffness = 550f)),
        ) {
            RhythmFloatingNavigationBar(
                items = items,
                selectedKey = selectedKey,
                onSelect = onSelect,
                separateKey = separateKey,
                itemModifier = itemModifier,
            )
        }
    }
}

@Composable
private fun <T> RhythmFloatingNavigationBar(
    items: List<AdaptiveNavigationItem<T>>,
    selectedKey: T?,
    onSelect: (T) -> Unit,
    separateKey: T?,
    itemModifier: @Composable (T) -> Modifier,
    modifier: Modifier = Modifier,
) {
    val containerSize = LocalWindowInfo.current.containerSize
    val density = LocalDensity.current
    val windowWidthDp =
        with(density) {
            containerSize.width
                .toDp()
                .value
                .roundToInt()
        }
    val windowHeightDp =
        with(density) {
            containerSize.height
                .toDp()
                .value
                .roundToInt()
        }
    val navBarDims =
        remember(windowWidthDp, windowHeightDp, density.fontScale) {
            resolveRhythmNavBarDimensions(
                windowWidthDp = windowWidthDp,
                windowHeightDp = windowHeightDp,
                fontScale = density.fontScale,
            )
        }
    val pillItems = items.filter { it.key != separateKey }
    val separateItem = items.firstOrNull { it.key == separateKey }
    val barHeight = navBarDims.heightDp.dp

    Box(
        modifier =
            modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.navigationBars.only(WindowInsetsSides.Bottom))
                .padding(top = 8.dp, bottom = 8.dp),
        contentAlignment = Alignment.BottomCenter,
    ) {
        Row(
            modifier =
                Modifier
                    .widthIn(max = 520.dp)
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally),
        ) {
            if (pillItems.isNotEmpty()) {
                Surface(
                    color = rhythmFloatingNavContainerColor(),
                    contentColor = MaterialTheme.colorScheme.onSurface,
                    shape = CircleShape,
                    tonalElevation = 3.dp,
                    shadowElevation = 3.dp,
                    modifier =
                        Modifier
                            .height(barHeight)
                            .weight(1f),
                ) {
                    Row(
                        modifier = Modifier.fillMaxSize().padding(horizontal = 4.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        pillItems.forEach { item ->
                            RhythmFloatingPillItem(
                                item = item,
                                isSelected = item.key == selectedKey,
                                navBarDims = navBarDims,
                                onClick = { onSelect(item.key) },
                                modifier = Modifier.weight(1f).then(itemModifier(item.key)),
                            )
                        }
                    }
                }
            }

            if (separateItem != null) {
                RhythmFloatingSearchButton(
                    item = separateItem,
                    isSelected = separateItem.key == selectedKey,
                    buttonSize = barHeight,
                    onClick = { onSelect(separateItem.key) },
                    modifier = itemModifier(separateItem.key),
                )
            }
        }
    }
}

@Composable
private fun <T> RhythmFloatingPillItem(
    item: AdaptiveNavigationItem<T>,
    isSelected: Boolean,
    navBarDims: RhythmNavBarDimensions,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val animatedScale by animateFloatAsState(
        targetValue =
            when {
                isPressed -> 0.94f
                isSelected -> 1.05f
                else -> 1.0f
            },
        animationSpec =
            spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessLow,
            ),
        label = "floatingPillScale",
    )

    val animatedAlpha by animateFloatAsState(
        targetValue = if (isSelected) 1f else 0.7f,
        animationSpec =
            spring(
                dampingRatio = Spring.DampingRatioNoBouncy,
                stiffness = Spring.StiffnessLow,
            ),
        label = "floatingPillAlpha",
    )

    val pillWidth by animateDpAsState(
        targetValue = if (isSelected) navBarDims.selectedPillMinWidthDp.dp else 0.dp,
        animationSpec =
            spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessLow,
            ),
        label = "floatingPillWidth",
    )

    val iconColor by animateColorAsState(
        targetValue =
            if (isSelected) {
                MaterialTheme.colorScheme.onPrimaryContainer
            } else {
                MaterialTheme.colorScheme.onSurfaceVariant
            },
        animationSpec = tween(300),
        label = "floatingPillIconColor",
    )

    Box(
        modifier =
            modifier
                .fillMaxHeight()
                .padding(vertical = 4.dp)
                .clip(CircleShape)
                .selectable(
                    selected = isSelected,
                    onClick = onClick,
                    role = Role.Tab,
                    interactionSource = interactionSource,
                    indication = ripple(),
                ),
        contentAlignment = Alignment.Center,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier =
                Modifier
                    .graphicsLayer {
                        scaleX = animatedScale
                        scaleY = animatedScale
                        alpha = animatedAlpha
                    }.then(
                        if (isSelected) {
                            Modifier
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primaryContainer)
                                .heightIn(min = navBarDims.pillInnerHeightDp.dp)
                                .widthIn(min = pillWidth)
                                .padding(horizontal = navBarDims.pillHorizontalPaddingDp.dp, vertical = 6.dp)
                        } else {
                            Modifier.padding(horizontal = navBarDims.unselectedHorizontalPaddingDp.dp)
                        },
                    ),
        ) {
            Crossfade(
                targetState = isSelected,
                animationSpec =
                    spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessVeryLow,
                    ),
                label = "floatingPillIconCrossfade",
            ) { selected ->
                Icon(
                    imageVector = if (selected) item.selectedIcon else item.icon,
                    contentDescription = if (isSelected) null else item.label,
                    tint = iconColor,
                    modifier = Modifier.size(24.dp),
                )
            }

            AnimatedVisibility(
                visible = isSelected,
                enter =
                    fadeIn(
                        animationSpec =
                            spring(
                                dampingRatio = Spring.DampingRatioMediumBouncy,
                                stiffness = Spring.StiffnessMedium,
                            ),
                    ) +
                        expandHorizontally(
                            animationSpec =
                                spring(
                                    dampingRatio = Spring.DampingRatioMediumBouncy,
                                    stiffness = Spring.StiffnessLow,
                                ),
                        ),
                exit =
                    fadeOut(
                        animationSpec =
                            spring(
                                dampingRatio = Spring.DampingRatioNoBouncy,
                                stiffness = Spring.StiffnessLow,
                            ),
                    ) +
                        shrinkHorizontally(
                            animationSpec =
                                spring(
                                    dampingRatio = Spring.DampingRatioNoBouncy,
                                    stiffness = Spring.StiffnessLow,
                                ),
                        ),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = item.label,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = iconColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

@Composable
fun rhythmFloatingSearchButtonShape(): Shape =
    if (Settings.shared.rhythmExpressiveShapesEnabled) {
        rememberRhythmExpressiveShape(ExpressiveMaterialShape.COOKIE_9)
    } else {
        CircleShape
    }

@Composable
private fun <T> RhythmFloatingSearchButton(
    item: AdaptiveNavigationItem<T>,
    isSelected: Boolean,
    buttonSize: Dp,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val searchScale by animateFloatAsState(
        targetValue = if (isPressed) 0.88f else 1f,
        animationSpec =
            spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessMedium,
            ),
        label = "floatingSearchScale",
    )
    val containerColor by animateColorAsState(
        targetValue =
            if (isSelected) {
                MaterialTheme.colorScheme.primaryContainer
            } else {
                MaterialTheme.colorScheme.primary
            },
        animationSpec = spring(stiffness = Spring.StiffnessLow),
        label = "floatingSearchContainer",
    )
    val contentColor by animateColorAsState(
        targetValue =
            if (isSelected) {
                MaterialTheme.colorScheme.onPrimaryContainer
            } else {
                MaterialTheme.colorScheme.onPrimary
            },
        animationSpec = spring(stiffness = Spring.StiffnessLow),
        label = "floatingSearchContent",
    )
    val searchShape = rhythmFloatingSearchButtonShape()

    Box(
        modifier =
            Modifier
                .size(buttonSize)
                .graphicsLayer {
                    scaleX = searchScale
                    scaleY = searchScale
                }.then(modifier)
                .safeRhythmShadow(elevation = 3.dp, shape = searchShape, clip = false)
                .clip(searchShape)
                .background(containerColor)
                .selectable(
                    selected = isSelected,
                    onClick = onClick,
                    role = Role.Tab,
                    interactionSource = interactionSource,
                    indication = ripple(),
                ),
        contentAlignment = Alignment.Center,
    ) {
        Crossfade(
            targetState = isSelected,
            animationSpec =
                spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessVeryLow,
                ),
            label = "floatingSearchIcon",
        ) { selected ->
            Icon(
                imageVector = if (selected) item.selectedIcon else item.icon,
                contentDescription = item.label,
                tint = contentColor,
                modifier = Modifier.size(25.dp),
            )
        }
    }
}

@Composable
private fun RhythmDockedConcaveFillets(
    containerColor: Color,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier =
            modifier
                .fillMaxWidth()
                .height(DockedFilletRadius),
    ) {
        Box(
            modifier =
                Modifier
                    .size(DockedFilletRadius)
                    .align(AbsoluteAlignment.BottomLeft)
                    .drawWithCache {
                        val path =
                            Path().apply {
                                moveTo(0f, 0f)
                                lineTo(0f, size.height)
                                lineTo(size.width, size.height)
                                arcTo(
                                    rect = Rect(0f, -size.height, size.width * 2f, size.height),
                                    startAngleDegrees = 90f,
                                    sweepAngleDegrees = 90f,
                                    forceMoveTo = false,
                                )
                                close()
                            }
                        onDrawBehind {
                            drawPath(path = path, color = containerColor)
                        }
                    },
        )

        Box(
            modifier =
                Modifier
                    .size(DockedFilletRadius)
                    .align(AbsoluteAlignment.BottomRight)
                    .drawWithCache {
                        val path =
                            Path().apply {
                                moveTo(size.width, 0f)
                                lineTo(size.width, size.height)
                                lineTo(0f, size.height)
                                arcTo(
                                    rect = Rect(-size.width, -size.height, size.width, size.height),
                                    startAngleDegrees = 90f,
                                    sweepAngleDegrees = -90f,
                                    forceMoveTo = false,
                                )
                                close()
                            }
                        onDrawBehind {
                            drawPath(path = path, color = containerColor)
                        }
                    },
        )
    }
}

@Composable
private fun <T> RhythmDockedNavigationBar(
    items: List<AdaptiveNavigationItem<T>>,
    selectedKey: T?,
    onSelect: (T) -> Unit,
    slim: Boolean,
    isCompact: Boolean,
    itemModifier: @Composable (T) -> Modifier,
) {
    val navContainerColor = MaterialTheme.colorScheme.surfaceContainer

    if (slim) {
        val itemColors =
            ShortNavigationBarItemDefaults.colors(
                selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                selectedIndicatorColor = MaterialTheme.colorScheme.primaryContainer,
                unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        ShortNavigationBar(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .background(navContainerColor)
                    .windowInsetsPadding(WindowInsets.navigationBars.only(WindowInsetsSides.Bottom))
                    .height(SlimNavBarHeight),
            containerColor = navContainerColor,
            windowInsets = WindowInsets(0),
            arrangement =
                if (isCompact) {
                    ShortNavigationBarArrangement.EqualWeight
                } else {
                    ShortNavigationBarArrangement.Centered
                },
        ) {
            items.forEach { item ->
                val isSelected = item.key == selectedKey
                ShortNavigationBarItem(
                    selected = isSelected,
                    onClick = { onSelect(item.key) },
                    icon = {
                        Crossfade(
                            targetState = isSelected,
                            animationSpec =
                                spring(
                                    dampingRatio = Spring.DampingRatioMediumBouncy,
                                    stiffness = Spring.StiffnessVeryLow,
                                ),
                            label = "slimDockedIcon",
                        ) { selected ->
                            Icon(
                                imageVector = if (selected) item.selectedIcon else item.icon,
                                contentDescription = item.label,
                                modifier = Modifier.size(24.dp),
                            )
                        }
                    },
                    label = null,
                    iconPosition =
                        if (isCompact) {
                            NavigationItemIconPosition.Top
                        } else {
                            NavigationItemIconPosition.Start
                        },
                    colors = itemColors,
                    modifier = itemModifier(item.key),
                )
            }
        }
    } else {
        val itemColors =
            NavigationBarItemDefaults.colors(
                selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                selectedTextColor = MaterialTheme.colorScheme.onSurface,
                indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        NavigationBar(
            modifier = Modifier.fillMaxWidth(),
            containerColor = navContainerColor,
            windowInsets = WindowInsets.navigationBars.only(WindowInsetsSides.Bottom),
        ) {
            Spacer(modifier = Modifier.width(8.dp))
            items.forEach { item ->
                val isSelected = item.key == selectedKey
                NavigationBarItem(
                    selected = isSelected,
                    onClick = { onSelect(item.key) },
                    icon = {
                        Crossfade(
                            targetState = isSelected,
                            animationSpec =
                                spring(
                                    dampingRatio = Spring.DampingRatioMediumBouncy,
                                    stiffness = Spring.StiffnessVeryLow,
                                ),
                            label = "dockedIcon",
                        ) { selected ->
                            Icon(
                                imageVector = if (selected) item.selectedIcon else item.icon,
                                contentDescription = item.label,
                                modifier = Modifier.size(24.dp),
                            )
                        }
                    },
                    label = {
                        Text(
                            text = item.label,
                            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    },
                    colors = itemColors,
                    modifier = itemModifier(item.key),
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
        }
    }
}

@Composable
private fun <T> RhythmNavigationRail(
    items: List<AdaptiveNavigationItem<T>>,
    selectedKey: T?,
    onSelect: (T) -> Unit,
    isFloating: Boolean,
    isExpanded: Boolean,
    iconOnly: Boolean,
    itemModifier: @Composable (T) -> Modifier,
) {
    val verticalInsets = WindowInsets.statusBars.union(WindowInsets.navigationBars).only(WindowInsetsSides.Vertical)

    when {
        isExpanded -> {
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainer,
                tonalElevation = 1.dp,
                shadowElevation = 0.dp,
                shape = RectangleShape,
                modifier =
                    Modifier
                        .fillMaxHeight()
                        .width(WideNavigationRailExpandedWidth),
            ) {
                Box(
                    modifier =
                        Modifier
                            .fillMaxSize()
                            .windowInsetsPadding(verticalInsets)
                            .padding(vertical = 16.dp, horizontal = 12.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Column(
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .wrapContentHeight()
                                .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterVertically),
                    ) {
                        items.forEach { item ->
                            RhythmExpandedNavigationRailItem(
                                item = item,
                                isSelected = item.key == selectedKey,
                                onClick = { onSelect(item.key) },
                                modifier = itemModifier(item.key),
                            )
                        }
                    }
                }
            }
        }

        isFloating -> {
            Box(
                modifier =
                    Modifier
                        .fillMaxHeight()
                        .width(WideNavigationRailCollapsedWidth)
                        .windowInsetsPadding(verticalInsets)
                        .padding(start = 12.dp, end = 4.dp, top = 16.dp, bottom = 16.dp),
                contentAlignment = Alignment.Center,
            ) {
                Surface(
                    color = rhythmFloatingNavContainerColor(),
                    tonalElevation = 3.dp,
                    shadowElevation = 4.dp,
                    shape = RoundedCornerShape(28.dp),
                    modifier =
                        Modifier
                            .wrapContentHeight()
                            .width(80.dp),
                ) {
                    Column(
                        modifier =
                            Modifier
                                .wrapContentHeight()
                                .verticalScroll(rememberScrollState())
                                .padding(vertical = 16.dp, horizontal = 2.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterVertically),
                    ) {
                        items.forEach { item ->
                            RhythmNavigationRailItem(
                                item = item,
                                isSelected = item.key == selectedKey,
                                iconOnly = iconOnly,
                                onClick = { onSelect(item.key) },
                                modifier = itemModifier(item.key),
                            )
                        }
                    }
                }
            }
        }

        else -> {
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainer,
                tonalElevation = 1.dp,
                shadowElevation = 0.dp,
                shape = RectangleShape,
                modifier =
                    Modifier
                        .fillMaxHeight()
                        .width(WideNavigationRailCollapsedWidth),
            ) {
                Box(
                    modifier =
                        Modifier
                            .fillMaxSize()
                            .windowInsetsPadding(verticalInsets)
                            .padding(vertical = 16.dp, horizontal = 2.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Column(
                        modifier =
                            Modifier
                                .wrapContentHeight()
                                .verticalScroll(rememberScrollState()),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterVertically),
                    ) {
                        items.forEach { item ->
                            RhythmNavigationRailItem(
                                item = item,
                                isSelected = item.key == selectedKey,
                                iconOnly = iconOnly,
                                onClick = { onSelect(item.key) },
                                modifier = itemModifier(item.key),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun <T> RhythmNavigationRailItem(
    item: AdaptiveNavigationItem<T>,
    isSelected: Boolean,
    iconOnly: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val animatedScale by animateFloatAsState(
        targetValue =
            when {
                isPressed -> 0.90f
                isSelected -> 1.02f
                else -> 1.0f
            },
        animationSpec =
            spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessMedium,
            ),
        label = "railItemScale",
    )

    val iconColor by animateColorAsState(
        targetValue =
            if (isSelected) {
                MaterialTheme.colorScheme.onPrimaryContainer
            } else {
                MaterialTheme.colorScheme.onSurfaceVariant
            },
        animationSpec = spring(stiffness = Spring.StiffnessLow),
        label = "railItemIconColor",
    )

    val textColor by animateColorAsState(
        targetValue =
            if (isSelected) {
                MaterialTheme.colorScheme.onSurface
            } else {
                MaterialTheme.colorScheme.onSurfaceVariant
            },
        animationSpec = spring(stiffness = Spring.StiffnessLow),
        label = "railItemTextColor",
    )

    val pillWidth by animateDpAsState(
        targetValue = if (isSelected) 56.dp else 0.dp,
        animationSpec =
            spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessLow,
            ),
        label = "railItemPillWidth",
    )

    Column(
        modifier =
            Modifier
                .width(76.dp)
                .graphicsLayer {
                    scaleX = animatedScale
                    scaleY = animatedScale
                }.then(modifier)
                .clip(RoundedCornerShape(16.dp))
                .selectable(
                    selected = isSelected,
                    onClick = onClick,
                    role = Role.Tab,
                    interactionSource = interactionSource,
                    indication = null,
                ).padding(vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Box(
            modifier =
                Modifier
                    .height(32.dp)
                    .width(56.dp),
            contentAlignment = Alignment.Center,
        ) {
            if (pillWidth > 0.dp) {
                Box(
                    modifier =
                        Modifier
                            .width(pillWidth)
                            .height(32.dp)
                            .background(
                                color = MaterialTheme.colorScheme.primaryContainer,
                                shape = CircleShape,
                            ),
                )
            }

            Crossfade(
                targetState = isSelected,
                animationSpec =
                    spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessVeryLow,
                    ),
                label = "railItemIconCrossfade",
            ) { selected ->
                Icon(
                    imageVector = if (selected) item.selectedIcon else item.icon,
                    contentDescription = item.label,
                    tint = iconColor,
                    modifier = Modifier.size(24.dp),
                )
            }
        }

        if (!iconOnly) {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = item.label,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                color = textColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun <T> RhythmExpandedNavigationRailItem(
    item: AdaptiveNavigationItem<T>,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.96f else 1f,
        animationSpec =
            spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessMedium,
            ),
        label = "expandedRailScale",
    )

    val containerColor by animateColorAsState(
        targetValue =
            if (isSelected) {
                MaterialTheme.colorScheme.primaryContainer
            } else {
                Color.Transparent
            },
        animationSpec = spring(stiffness = Spring.StiffnessLow),
        label = "expandedRailContainer",
    )

    val contentColor by animateColorAsState(
        targetValue =
            if (isSelected) {
                MaterialTheme.colorScheme.onPrimaryContainer
            } else {
                MaterialTheme.colorScheme.onSurfaceVariant
            },
        animationSpec = spring(stiffness = Spring.StiffnessLow),
        label = "expandedRailContent",
    )

    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .heightIn(min = 52.dp)
                .graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                }.then(modifier)
                .clip(CircleShape)
                .background(containerColor)
                .selectable(
                    selected = isSelected,
                    onClick = onClick,
                    role = Role.Tab,
                    interactionSource = interactionSource,
                    indication = ripple(),
                ).padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Icon(
            imageVector = if (isSelected) item.selectedIcon else item.icon,
            contentDescription = null,
            tint = contentColor,
            modifier = Modifier.size(24.dp),
        )
        Text(
            text = item.label,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
            color = contentColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
