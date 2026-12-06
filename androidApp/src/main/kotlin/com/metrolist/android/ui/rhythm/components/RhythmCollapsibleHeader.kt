/*
 * Metrolist Project (C) 2026
 * Adapted from Rhythm CollapsibleHeader (GPL-3.0)
 */

@file:OptIn(ExperimentalMaterial3Api::class)

package com.metrolist.android.ui.rhythm.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LargeTopAppBar
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.metrolist.shared.generated.resources.Res
import com.metrolist.shared.generated.resources.back
import com.metrolist.shared.ui.icons.MetrolistIcons
import kotlinx.coroutines.delay
import org.jetbrains.compose.resources.stringResource

/**
 * Single action item displayed inside [RhythmHeaderActionGroup].
 */
data class RhythmHeaderAction(
    val onClick: () -> Unit,
    val contentDescription: String? = null,
    val icon: ImageVector? = null,
    val text: String? = null,
    val enabled: Boolean = true,
    val content: (@Composable () -> Unit)? = null,
)

/**
 * Renders top-bar actions inside a connected Rhythm grouped pill container.
 */
@Composable
fun RhythmHeaderActionGroup(
    actions: List<RhythmHeaderAction>,
    modifier: Modifier = Modifier,
    size: RhythmButtonSize = RhythmButtonSize.Small,
    containerColor: Color = MaterialTheme.colorScheme.surfaceContainerHigh,
    contentColor: Color = MaterialTheme.colorScheme.onSurface,
) {
    if (actions.isEmpty()) return

    val segmentHeight = 40.dp
    val segmentIconSize = 22.dp

    RhythmGroupedButton(
        modifier = modifier.padding(end = 4.dp),
        size = size,
        isFillMaxWidth = false,
    ) {
        actions.forEachIndexed { index, action ->
            RhythmButtonWeighted(
                onClick = action.onClick,
                type = RhythmButtonType.Filled,
                size = size,
                text = action.text,
                icon = action.icon,
                enabled = action.enabled,
                containerColor = containerColor,
                contentColor = contentColor,
                height = segmentHeight,
                iconSize = segmentIconSize,
                isFirst = index == 0,
                isLast = index == actions.lastIndex,
                useWeight = false,
                contentDescription = action.contentDescription,
                content = action.content,
            )
        }
    }
}

/**
 * Rhythm collapsible large-header scaffold with dynamic blend gradient and safe WindowInsets handling.
 * Pass [topBarWindowInsets] explicitly if status bar insets are already consumed by an outer scaffold.
 */
@Composable
fun RhythmCollapsibleHeaderScreen(
    title: String,
    modifier: Modifier = Modifier,
    showBackButton: Boolean = false,
    onBackClick: () -> Unit = {},
    actions: @Composable () -> Unit = {},
    headerActions: List<RhythmHeaderAction> = emptyList(),
    filterDropdown: @Composable () -> Unit = {},
    headerContent: (@Composable () -> Unit)? = null,
    headerContentSpacing: Dp = 8.dp,
    startCollapsed: Boolean = false,
    entranceAnimation: Boolean = true,
    containerColor: Color = Color.Transparent,
    topBarWindowInsets: WindowInsets = TopAppBarDefaults.windowInsets,
    contentWindowInsets: WindowInsets = WindowInsets(0, 0, 0, 0),
    content: @Composable (Modifier) -> Unit,
) {
    val topAppBarState = rememberTopAppBarState()
    val scrollBehavior =
        TopAppBarDefaults.exitUntilCollapsedScrollBehavior(
            topAppBarState,
            canScroll = { true },
        )

    LaunchedEffect(startCollapsed) {
        if (startCollapsed) {
            topAppBarState.heightOffset = topAppBarState.heightOffsetLimit
        }
    }

    var showContent by remember { mutableStateOf(!entranceAnimation) }
    LaunchedEffect(entranceAnimation) {
        if (entranceAnimation) {
            delay(50)
            showContent = true
        }
    }

    val contentAlpha by animateFloatAsState(
        targetValue = if (showContent) 1f else 0f,
        animationSpec = tween(durationMillis = 400),
        label = "contentAlpha",
    )
    val contentOffset by animateFloatAsState(
        targetValue = if (showContent) 0f else 30f,
        animationSpec = tween(durationMillis = 450),
        label = "contentOffset",
    )

    val headerBlendHeight = 24.dp
    val headerBlendBaseColor =
        if (containerColor == Color.Transparent) {
            MaterialTheme.colorScheme.surface
        } else {
            containerColor
        }
    var expandedHeaderHeight by remember { mutableIntStateOf(0) }

    Scaffold(
        modifier = modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        containerColor = containerColor,
        contentWindowInsets = contentWindowInsets,
        topBar = {
            val collapsedFraction = scrollBehavior.state.collapsedFraction
            val fontSize = (24 + (32 - 24) * (1f - collapsedFraction)).sp

            Column(
                modifier =
                    Modifier.onGloballyPositioned { coordinates ->
                        if (scrollBehavior.state.heightOffset == 0f || expandedHeaderHeight == 0) {
                            expandedHeaderHeight =
                                coordinates.size.height - scrollBehavior.state.heightOffset.toInt()
                        }
                    },
            ) {
                LargeTopAppBar(
                    title = {
                        Text(
                            text = title,
                            style =
                                MaterialTheme.typography.headlineLarge.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = fontSize,
                                ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(start = 6.dp),
                        )
                    },
                    navigationIcon = {
                        if (showBackButton) {
                            IconButton(
                                onClick = onBackClick,
                                modifier = Modifier.padding(start = 12.dp),
                            ) {
                                Box(
                                    modifier =
                                        Modifier
                                            .size(40.dp)
                                            .clip(RoundedCornerShape(50))
                                            .background(MaterialTheme.colorScheme.surfaceContainerHigh),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        imageVector = MetrolistIcons.AutoMirrored.Filled.ArrowBack,
                                        contentDescription = stringResource(Res.string.back),
                                        tint = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.size(22.dp),
                                    )
                                }
                            }
                        }
                    },
                    actions = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(end = 12.dp),
                        ) {
                            filterDropdown()
                            RhythmHeaderActionGroup(headerActions)
                            actions()
                        }
                    },
                    windowInsets = topBarWindowInsets,
                    scrollBehavior = scrollBehavior,
                    colors =
                        TopAppBarDefaults.topAppBarColors(
                            containerColor = containerColor,
                            scrolledContainerColor = containerColor,
                        ),
                )

                if (headerContent != null) {
                    Spacer(modifier = Modifier.height(headerContentSpacing))
                    headerContent()
                }

                Box(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .height(headerBlendHeight)
                            .background(
                                Brush.verticalGradient(
                                    colors =
                                        listOf(
                                            headerBlendBaseColor,
                                            headerBlendBaseColor.copy(alpha = 0.72f),
                                            headerBlendBaseColor.copy(alpha = 0.32f),
                                            Color.Transparent,
                                        ),
                                ),
                            ),
                )
            }
        },
    ) { paddingValues ->
        val density = LocalDensity.current
        val baseTopPadding =
            remember(expandedHeaderHeight, paddingValues) {
                if (expandedHeaderHeight > 0) {
                    with(density) { expandedHeaderHeight.toDp() }
                } else {
                    paddingValues.calculateTopPadding()
                }
            }
        val dynamicTopPadding =
            with(density) {
                (baseTopPadding.toPx() + scrollBehavior.state.heightOffset)
                    .toDp()
                    .coerceAtLeast(headerBlendHeight)
            }

        Column(
            modifier =
                Modifier
                    .fillMaxSize()
                    .padding(top = (dynamicTopPadding - headerBlendHeight).coerceAtLeast(0.dp))
                    .graphicsLayer {
                        alpha = contentAlpha
                        translationY = contentOffset
                    },
        ) {
            content(Modifier.fillMaxSize())
        }
    }
}

/**
 * Rhythm fixed top-bar scaffold variant for settings and detail forms.
 */
@Composable
fun RhythmFixedHeaderScreen(
    title: String,
    modifier: Modifier = Modifier,
    showBackButton: Boolean = false,
    onBackClick: () -> Unit = {},
    actions: @Composable () -> Unit = {},
    headerActions: List<RhythmHeaderAction> = emptyList(),
    entranceAnimation: Boolean = true,
    containerColor: Color = Color.Transparent,
    backButtonContainerColor: Color = MaterialTheme.colorScheme.surfaceContainerHigh,
    backButtonContentColor: Color = MaterialTheme.colorScheme.onSurface,
    topBarWindowInsets: WindowInsets = TopAppBarDefaults.windowInsets,
    contentWindowInsets: WindowInsets = WindowInsets(0, 0, 0, 0),
    content: @Composable (Modifier) -> Unit,
) {
    var showContent by remember { mutableStateOf(!entranceAnimation) }
    LaunchedEffect(entranceAnimation) {
        if (entranceAnimation) {
            delay(50)
            showContent = true
        }
    }

    val contentAlpha by animateFloatAsState(
        targetValue = if (showContent) 1f else 0f,
        animationSpec = tween(durationMillis = 400),
        label = "fixedHeaderAlpha",
    )
    val contentOffset by animateFloatAsState(
        targetValue = if (showContent) 0f else 30f,
        animationSpec = tween(durationMillis = 450),
        label = "fixedHeaderOffset",
    )

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = containerColor,
        contentWindowInsets = contentWindowInsets,
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.padding(start = 6.dp),
                    ) {
                        Text(
                            text = title,
                            style =
                                MaterialTheme.typography.headlineMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 24.sp,
                                ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                },
                navigationIcon = {
                    if (showBackButton) {
                        IconButton(
                            onClick = onBackClick,
                            modifier = Modifier.padding(start = 12.dp),
                        ) {
                            Box(
                                modifier =
                                    Modifier
                                        .size(40.dp)
                                        .clip(RoundedCornerShape(50))
                                        .background(backButtonContainerColor),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = MetrolistIcons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = stringResource(Res.string.back),
                                    tint = backButtonContentColor,
                                    modifier = Modifier.size(22.dp),
                                )
                            }
                        }
                    }
                },
                actions = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(end = 12.dp),
                    ) {
                        RhythmHeaderActionGroup(headerActions)
                        actions()
                    }
                },
                windowInsets = topBarWindowInsets,
                colors =
                    TopAppBarDefaults.topAppBarColors(
                        containerColor = containerColor,
                        scrolledContainerColor = containerColor,
                    ),
            )
        },
    ) { paddingValues ->
        Column(
            modifier =
                Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .graphicsLayer {
                        alpha = contentAlpha
                        translationY = contentOffset
                    },
        ) {
            content(Modifier.fillMaxSize())
        }
    }
}
