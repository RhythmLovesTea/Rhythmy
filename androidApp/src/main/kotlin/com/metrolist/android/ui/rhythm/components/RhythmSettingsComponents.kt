/*
 * Metrolist Project (C) 2026
 * Adapted from Rhythm RhythmDesignComponents and Material3SettingsGroup (GPL-3.0)
 */

@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)

package com.metrolist.android.ui.rhythm.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.metrolist.shared.generated.resources.Res
import com.metrolist.shared.generated.resources.rhythm_scope_both
import com.metrolist.shared.generated.resources.rhythm_scope_local
import com.metrolist.shared.generated.resources.rhythm_scope_streaming
import com.metrolist.shared.ui.haptics.HapticEvent
import com.metrolist.shared.ui.haptics.rememberMetrolistHaptics
import com.metrolist.shared.ui.icons.MetrolistIcons
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

/**
 * Pixel-style luminous settings icon badge color pair.
 */
data class SettingsBadgePalette(
    val container: Color,
    val tint: Color,
)

/**
 * Predefined Pixel/Material 3 Expressive settings badge palettes.
 */
object SettingsPalettes {
    val Amber = SettingsBadgePalette(container = Color(0xFFFFDCBE), tint = Color(0xFF7C4113))
    val Yellow = SettingsBadgePalette(container = Color(0xFFFFF0A4), tint = Color(0xFF624F00))
    val Emerald = SettingsBadgePalette(container = Color(0xFFC4EED0), tint = Color(0xFF18532A))
    val Cyan = SettingsBadgePalette(container = Color(0xFFC0EAE6), tint = Color(0xFF006A6F))
    val SkyBlue = SettingsBadgePalette(container = Color(0xFFC2E7FF), tint = Color(0xFF004D77))
    val Indigo = SettingsBadgePalette(container = Color(0xFFD6E3FF), tint = Color(0xFF1D5FA9))
    val Purple = SettingsBadgePalette(container = Color(0xFFEEDCFF), tint = Color(0xFF5D367B))
    val Rose = SettingsBadgePalette(container = Color(0xFFF7D8EB), tint = Color(0xFF82276C))
    val Coral = SettingsBadgePalette(container = Color(0xFFFFD8E2), tint = Color(0xFF962846))
    val Lime = SettingsBadgePalette(container = Color(0xFFE0F3B8), tint = Color(0xFF3B5606))
    val Slate = SettingsBadgePalette(container = Color(0xFFE2E2E6), tint = Color(0xFF44474E))
    val Teal = SettingsBadgePalette(container = Color(0xFFBCEBEB), tint = Color(0xFF006874))
    val Orange = SettingsBadgePalette(container = Color(0xFFFFDAC5), tint = Color(0xFF763710))
}

object SettingsExpressiveShapes {
    val Circle: Shape = CircleShape
    val Squircle: Shape = RoundedCornerShape(12.dp)
}

fun getRhythmSectionPalette(sectionKey: String?): SettingsBadgePalette {
    if (sectionKey.isNullOrBlank()) return SettingsPalettes.Purple
    val lower = sectionKey.lowercase()
    return when {
        lower.contains("appearance") || lower.contains("theme") || lower.contains("look") ||
            lower.contains("shape") || lower.contains("style") -> {
            SettingsPalettes.Purple
        }

        lower.contains("home") || lower.contains("widget") || lower.contains("order") -> {
            SettingsPalettes.Orange
        }

        lower.contains("interface") || lower.contains("navigation") || lower.contains("control") ||
            lower.contains("gesture") -> {
            SettingsPalettes.SkyBlue
        }

        lower.contains("queue") || lower.contains("playback") || lower.contains("volume") ||
            lower.contains("persist") || lower.contains("gain") -> {
            SettingsPalettes.Emerald
        }

        lower.contains("audio") || lower.contains("sound") || lower.contains("lyrics") ||
            lower.contains("equalizer") || lower.contains("effect") || lower.contains("format") -> {
            SettingsPalettes.Rose
        }

        lower.contains("library") || lower.contains("media") || lower.contains("scan") ||
            lower.contains("artist") || lower.contains("playlist") || lower.contains("folder") -> {
            SettingsPalettes.Amber
        }

        lower.contains("notification") || lower.contains("alert") || lower.contains("service") -> {
            SettingsPalettes.Coral
        }

        lower.contains("storage") || lower.contains("data") || lower.contains("cache") ||
            lower.contains("backup") || lower.contains("stat") || lower.contains("privacy") -> {
            SettingsPalettes.Yellow
        }

        lower.contains("update") || lower.contains("about") || lower.contains("info") ||
            lower.contains("version") -> {
            SettingsPalettes.Slate
        }

        lower.contains("performance") || lower.contains("battery") || lower.contains("power") -> {
            SettingsPalettes.Lime
        }

        else -> {
            val all =
                listOf(
                    SettingsPalettes.Purple,
                    SettingsPalettes.SkyBlue,
                    SettingsPalettes.Emerald,
                    SettingsPalettes.Amber,
                    SettingsPalettes.Yellow,
                    SettingsPalettes.Coral,
                    SettingsPalettes.Cyan,
                    SettingsPalettes.Rose,
                    SettingsPalettes.Indigo,
                    SettingsPalettes.Teal,
                    SettingsPalettes.Orange,
                    SettingsPalettes.Lime,
                )
            val index = (sectionKey.hashCode().toLong() and 0x7FFFFFFF).toInt() % all.size
            all[index]
        }
    }
}

fun getRhythmIconPalette(icon: ImageVector?): SettingsBadgePalette {
    val rawName = icon?.name ?: return SettingsPalettes.Purple
    val lower = rawName.lowercase()
    return when {
        lower.contains("palette") || lower.contains("brush") || lower.contains("color") ||
            lower.contains("theme") || lower.contains("style") || lower.contains("shape") -> {
            SettingsPalettes.Purple
        }

        lower.contains("album") || lower.contains("image") || lower.contains("photo") ||
            lower.contains("favorite") || lower.contains("heart") -> {
            SettingsPalettes.Rose
        }

        lower.contains("audio") || lower.contains("equalizer") || lower.contains("volume") ||
            lower.contains("music") || lower.contains("playlist") -> {
            SettingsPalettes.Coral
        }

        lower.contains("wifi") || lower.contains("cloud") || lower.contains("download") ||
            lower.contains("language") || lower.contains("translate") || lower.contains("search") -> {
            SettingsPalettes.SkyBlue
        }

        lower.contains("queue") || lower.contains("list") || lower.contains("sort") ||
            lower.contains("shuffle") || lower.contains("repeat") -> {
            SettingsPalettes.Indigo
        }

        lower.contains("display") || lower.contains("contrast") || lower.contains("gradient") -> {
            SettingsPalettes.Amber
        }

        lower.contains("home") || lower.contains("timer") || lower.contains("clock") -> {
            SettingsPalettes.Orange
        }

        lower.contains("storage") || lower.contains("folder") || lower.contains("save") -> {
            SettingsPalettes.Yellow
        }

        lower.contains("security") || lower.contains("lock") || lower.contains("backup") ||
            lower.contains("sync") || lower.contains("check") -> {
            SettingsPalettes.Emerald
        }

        lower.contains("speed") || lower.contains("bolt") || lower.contains("battery") -> {
            SettingsPalettes.Lime
        }

        lower.contains("lyrics") || lower.contains("subtitle") || lower.contains("tune") -> {
            SettingsPalettes.Cyan
        }

        lower.contains("info") || lower.contains("settings") || lower.contains("code") -> {
            SettingsPalettes.Slate
        }

        else -> {
            val all =
                listOf(
                    SettingsPalettes.SkyBlue,
                    SettingsPalettes.Emerald,
                    SettingsPalettes.Amber,
                    SettingsPalettes.Coral,
                    SettingsPalettes.Purple,
                    SettingsPalettes.Cyan,
                    SettingsPalettes.Rose,
                    SettingsPalettes.Indigo,
                    SettingsPalettes.Yellow,
                    SettingsPalettes.Orange,
                    SettingsPalettes.Lime,
                    SettingsPalettes.Teal,
                )
            val index = (lower.hashCode().toLong() and 0x7FFFFFFF).toInt() % all.size
            all[index]
        }
    }
}

enum class RhythmSettingScope(
    val labelRes: StringResource,
) {
    LOCAL(Res.string.rhythm_scope_local),
    STREAMING(Res.string.rhythm_scope_streaming),
    BOTH(Res.string.rhythm_scope_both),
}

/**
 * Item model for [RhythmSettingsGroup].
 */
data class RhythmSettingsItem(
    val icon: ImageVector? = null,
    val iconTint: Color? = null,
    val iconBackgroundTint: Color? = null,
    val palette: SettingsBadgePalette? = null,
    val title: @Composable () -> Unit,
    val description: (@Composable () -> Unit)? = null,
    val trailingContent: (@Composable () -> Unit)? = null,
    val isHighlighted: Boolean = false,
    val iconShape: Shape? = null,
    val enabled: Boolean = true,
    val scope: RhythmSettingScope = RhythmSettingScope.BOTH,
    val leadingContent: (@Composable () -> Unit)? = null,
    val onClick: (() -> Unit)? = null,
)

/**
 * Rhythm animated Material 3 switch with spring thumb sizing and icon morph.
 */
@Composable
fun RhythmAnimatedSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val haptics = rememberMetrolistHaptics()
    Switch(
        checked = checked,
        onCheckedChange = { newValue ->
            haptics.toggle(newValue)
            onCheckedChange(newValue)
        },
        modifier = modifier,
        enabled = enabled,
        thumbContent = {
            val thumbSize by animateDpAsState(
                targetValue = if (checked) 28.dp else 24.dp,
                animationSpec =
                    spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessMediumLow,
                    ),
                label = "switch_thumb_size",
            )

            val iconColor by animateColorAsState(
                targetValue =
                    if (checked) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.surfaceContainerHighest
                    },
                animationSpec = spring(stiffness = Spring.StiffnessMedium),
                label = "switch_icon_color",
            )

            Box(
                modifier = Modifier.size(thumbSize),
                contentAlignment = Alignment.Center,
            ) {
                AnimatedContent(
                    targetState = checked,
                    transitionSpec = {
                        (
                            fadeIn(animationSpec = spring(stiffness = Spring.StiffnessMediumLow)) +
                                scaleIn(
                                    initialScale = 0.5f,
                                    animationSpec =
                                        spring(
                                            dampingRatio = Spring.DampingRatioHighBouncy,
                                            stiffness = Spring.StiffnessMediumLow,
                                        ),
                                )
                        ).togetherWith(
                            fadeOut(animationSpec = spring(stiffness = Spring.StiffnessMediumLow)) +
                                scaleOut(
                                    targetScale = 0.5f,
                                    animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                                ),
                        )
                    },
                    label = "switch_icon_anim",
                ) { isChecked ->
                    Icon(
                        imageVector = if (isChecked) MetrolistIcons.Filled.Check else MetrolistIcons.Outlined.Close,
                        contentDescription = null,
                        modifier = Modifier.size(if (isChecked) 18.dp else 16.dp),
                        tint = iconColor,
                    )
                }
            }
        },
        colors =
            SwitchDefaults.colors(
                checkedThumbColor = MaterialTheme.colorScheme.onPrimary,
                checkedTrackColor = MaterialTheme.colorScheme.primary,
                uncheckedThumbColor = MaterialTheme.colorScheme.outline,
                uncheckedTrackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                disabledUncheckedThumbColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f),
                disabledUncheckedTrackColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.06f),
            ),
    )
}

/**
 * Full-width settings toggle row matching Rhythm's design tokens and press morphing.
 */
@Composable
fun RhythmSettingsToggle(
    title: String,
    description: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    showDivider: Boolean = false,
    iconPalette: SettingsBadgePalette? = null,
    shape: Shape = RoundedCornerShape(28.dp),
) {
    val alpha = if (enabled) 1f else 0.38f
    val haptics = rememberMetrolistHaptics()
    val badgeBg =
        when {
            !enabled -> MaterialTheme.colorScheme.surfaceContainerHighest
            iconPalette != null -> iconPalette.container
            else -> MaterialTheme.colorScheme.secondaryContainer
        }
    val badgeTint =
        when {
            !enabled -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.38f)
            iconPalette != null -> iconPalette.tint
            else -> MaterialTheme.colorScheme.onSecondaryContainer
        }

    Column(modifier = modifier.fillMaxWidth()) {
        if (showDivider) {
            HorizontalDivider(
                modifier = Modifier.padding(horizontal = 16.dp),
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
            )
        }

        Row(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .clip(shape)
                    .clickable(enabled = enabled) {
                        haptics.toggle(!checked)
                        onCheckedChange(!checked)
                    }.padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Surface(
                modifier = Modifier.size(40.dp),
                shape = CircleShape,
                color = badgeBg,
            ) {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = badgeTint,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = alpha),
                )
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = alpha),
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            RhythmAnimatedSwitch(
                checked = checked,
                onCheckedChange = onCheckedChange,
                enabled = enabled,
            )
        }
    }
}

/**
 * Connected Material 3 Expressive settings group with outer 24dp / inner 6dp radii and press-corner morphing.
 */
@Composable
fun RhythmSettingsGroup(
    modifier: Modifier = Modifier,
    title: String? = null,
    items: List<RhythmSettingsItem>,
    containerColor: Color = MaterialTheme.colorScheme.surfaceContainer,
    palette: SettingsBadgePalette? = null,
    iconShape: Shape? = null,
    highlightedIndex: Int? = null,
) {
    val sectionPalette = palette ?: if (title != null) getRhythmSectionPalette(title) else null

    Column(modifier = modifier.fillMaxWidth()) {
        title?.let {
            Text(
                text = it,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(bottom = 8.dp, top = 18.dp),
            )
        }

        Column(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .animateContentSize(),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            items.forEachIndexed { index, item ->
                val isFirst = index == 0
                val isLast = index == items.lastIndex
                val interactionSource = remember { MutableInteractionSource() }
                val isPressed by interactionSource.collectIsPressedAsState()
                val isHighlighted = item.isHighlighted || highlightedIndex == index

                val topCorner by animateDpAsState(
                    targetValue =
                        resolveGroupCornerRadius(
                            isEdge = isFirst || items.size == 1,
                            isPressed = isPressed && item.enabled && item.onClick != null,
                        ),
                    animationSpec =
                        spring(
                            dampingRatio = Spring.DampingRatioMediumBouncy,
                            stiffness = Spring.StiffnessMedium,
                        ),
                    label = "settings_top_corner_$index",
                )
                val bottomCorner by animateDpAsState(
                    targetValue =
                        resolveGroupCornerRadius(
                            isEdge = isLast || items.size == 1,
                            isPressed = isPressed && item.enabled && item.onClick != null,
                        ),
                    animationSpec =
                        spring(
                            dampingRatio = Spring.DampingRatioMediumBouncy,
                            stiffness = Spring.StiffnessMedium,
                        ),
                    label = "settings_bottom_corner_$index",
                )
                val itemShape =
                    RoundedCornerShape(
                        topStart = topCorner,
                        topEnd = topCorner,
                        bottomStart = bottomCorner,
                        bottomEnd = bottomCorner,
                    )

                val resolvedContainerColor by animateColorAsState(
                    targetValue =
                        if (isHighlighted) {
                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.52f)
                        } else {
                            containerColor
                        },
                    label = "settings_highlight_bg_$index",
                )

                val itemPalette = item.palette ?: sectionPalette ?: getRhythmIconPalette(item.icon)

                Card(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .animateContentSize(),
                    shape = itemShape,
                    colors = CardDefaults.cardColors(containerColor = resolvedContainerColor),
                    border = if (isHighlighted) BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary) else null,
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                ) {
                    RhythmSettingsItemRow(
                        item = item,
                        fallbackPalette = itemPalette,
                        fallbackShape = item.iconShape ?: iconShape ?: CircleShape,
                        interactionSource = interactionSource,
                        isPressed = isPressed,
                    )
                }
            }
        }
    }
}

private fun resolveGroupCornerRadius(
    isEdge: Boolean,
    isPressed: Boolean,
): Dp =
    when {
        isPressed -> 16.dp
        isEdge -> 24.dp
        else -> 6.dp
    }

@Composable
private fun RhythmSettingsItemRow(
    item: RhythmSettingsItem,
    fallbackPalette: SettingsBadgePalette,
    fallbackShape: Shape,
    interactionSource: MutableInteractionSource,
    isPressed: Boolean,
) {
    val haptics = rememberMetrolistHaptics()
    val defaultIconBg = item.palette?.container ?: fallbackPalette.container
    val defaultIconTint = item.palette?.tint ?: fallbackPalette.tint

    val scale by animateFloatAsState(
        targetValue = if (isPressed && item.enabled && item.onClick != null) 0.97f else 1f,
        animationSpec =
            spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessMedium,
            ),
        label = "setting_item_scale",
    )

    val iconBgColor by animateColorAsState(
        targetValue =
            when {
                !item.enabled -> MaterialTheme.colorScheme.surfaceContainerHighest
                isPressed -> (item.iconBackgroundTint ?: defaultIconBg).copy(alpha = 0.86f)
                else -> item.iconBackgroundTint ?: defaultIconBg
            },
        animationSpec =
            spring(
                dampingRatio = Spring.DampingRatioNoBouncy,
                stiffness = Spring.StiffnessMedium,
            ),
        label = "icon_bg_color",
    )

    val iconColor by animateColorAsState(
        targetValue =
            if (!item.enabled) {
                MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f)
            } else {
                item.iconTint ?: defaultIconTint
            },
        animationSpec =
            spring(
                dampingRatio = Spring.DampingRatioNoBouncy,
                stiffness = Spring.StiffnessMedium,
            ),
        label = "icon_color",
    )

    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                }.clickable(
                    enabled = item.enabled && item.onClick != null,
                    interactionSource = interactionSource,
                    indication = null,
                    onClick = {
                        haptics.perform(HapticEvent.PRESS)
                        item.onClick?.invoke()
                    },
                ).padding(horizontal = 21.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (item.leadingContent != null) {
            item.leadingContent.invoke()
            Spacer(modifier = Modifier.width(16.dp))
        } else {
            item.icon?.let { icon ->
                Surface(
                    modifier = Modifier.size(40.dp),
                    shape = item.iconShape ?: fallbackShape,
                    color = iconBgColor,
                    tonalElevation = if (item.isHighlighted) 2.dp else 0.dp,
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.fillMaxSize(),
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = iconColor,
                            modifier = Modifier.size(24.dp),
                        )
                    }
                }
                Spacer(modifier = Modifier.width(16.dp))
            }
        }

        Column(modifier = Modifier.weight(1f)) {
            ProvideTextStyle(
                MaterialTheme.typography.titleMedium.copy(
                    color =
                        if (!item.enabled) {
                            MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f)
                        } else {
                            MaterialTheme.colorScheme.onSurface
                        },
                ),
            ) {
                item.title()
            }

            if (item.scope != RhythmSettingScope.BOTH) {
                Spacer(modifier = Modifier.height(6.dp))
                Surface(
                    color =
                        when (item.scope) {
                            RhythmSettingScope.LOCAL -> MaterialTheme.colorScheme.secondaryContainer
                            RhythmSettingScope.STREAMING -> MaterialTheme.colorScheme.primaryContainer
                            RhythmSettingScope.BOTH -> MaterialTheme.colorScheme.surfaceVariant
                        },
                    shape = RoundedCornerShape(999.dp),
                ) {
                    Text(
                        text = stringResource(item.scope.labelRes),
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color =
                            when (item.scope) {
                                RhythmSettingScope.LOCAL -> MaterialTheme.colorScheme.onSecondaryContainer
                                RhythmSettingScope.STREAMING -> MaterialTheme.colorScheme.onPrimaryContainer
                                RhythmSettingScope.BOTH -> MaterialTheme.colorScheme.onSurfaceVariant
                            },
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    )
                }
            }

            item.description?.let { desc ->
                Spacer(modifier = Modifier.height(2.dp))
                ProvideTextStyle(
                    MaterialTheme.typography.bodyMedium.copy(
                        color =
                            if (!item.enabled) {
                                MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f)
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                    ),
                ) {
                    desc()
                }
            }
        }

        item.trailingContent?.let { trailing ->
            Spacer(modifier = Modifier.width(8.dp))
            trailing()
        }
    }
}
