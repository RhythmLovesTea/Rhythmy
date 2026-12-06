/*
 * Metrolist Project (C) 2026
 * Adapted from Rhythm SongOverflowBottomSheet & Material3SettingsGroup (GPL-3.0)
 */

@file:OptIn(
    ExperimentalMaterial3Api::class,
    ExperimentalFoundationApi::class,
    ExperimentalMaterial3ExpressiveApi::class,
)

package com.metrolist.android.ui.rhythm.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ContainedLoadingIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FilledTonalIconToggleButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.metrolist.android.ui.rhythm.theme.ExpressiveShapeTarget
import com.metrolist.android.ui.rhythm.theme.RhythmExpressiveShapeTokens
import com.metrolist.android.ui.rhythm.theme.rememberRhythmExpressiveShapeFor
import com.metrolist.shared.generated.resources.Res
import com.metrolist.shared.generated.resources.action_like
import com.metrolist.shared.generated.resources.explicit
import com.metrolist.shared.generated.resources.show_less
import com.metrolist.shared.generated.resources.show_more
import com.metrolist.shared.generated.resources.unlike
import com.metrolist.shared.ui.components.AutoPlaylistThumbnail
import com.metrolist.shared.ui.components.ExpandableText
import com.metrolist.shared.ui.components.PlayerMenuAction
import com.metrolist.shared.ui.components.images.AsyncImage
import com.metrolist.shared.ui.components.isAutoPlaylistIcon
import com.metrolist.shared.ui.components.playbackMarquee
import com.metrolist.shared.ui.components.squareArtworkSlot
import com.metrolist.shared.ui.haptics.HapticEvent
import com.metrolist.shared.ui.haptics.rememberMetrolistHaptics
import com.metrolist.shared.ui.icons.MetrolistIcons
import com.metrolist.shared.ui.icons.SongStatusIcons
import com.metrolist.shared.ui.menu.MediaMenuModel
import com.metrolist.shared.ui.tv.tvFocusHighlight
import org.jetbrains.compose.resources.stringResource

/**
 * Renders [MediaMenuModel] in Rhythm's expressive sheet layout with grouped action cards
 * and connected bouncy pill quick-actions.
 */
@Composable
fun RhythmMediaMenuSheetContent(
    model: MediaMenuModel,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth().padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        RhythmMediaMenuHeader(
            title = model.title,
            subtitle = model.subtitle,
            subtitleLinks = model.subtitleLinks,
            thumbnail = model.thumbnail,
            thumbnailAspectRatio = model.thumbnailAspectRatio,
            fallbackIcon = model.fallbackIcon,
            isExplicit = model.isExplicit,
            isArtist = model.artistId != null,
            actions = model.headerActions,
        )

        model.description?.takeIf(String::isNotBlank)?.let { description ->
            ExpandableText(
                text = description,
                showMoreText = stringResource(Res.string.show_more),
                showLessText = stringResource(Res.string.show_less),
                modifier = Modifier.padding(horizontal = 8.dp),
            )
        }

        if (model.primaryActions.isNotEmpty()) {
            RhythmMediaMenuPrimaryActions(actions = model.primaryActions)
        }

        model.actionGroups
            .filter { it.isNotEmpty() }
            .forEach { actions ->
                RhythmActionCardGroup(actions = actions)
            }
    }
}

@Composable
fun RhythmMediaMenuHeader(
    title: String,
    subtitle: String?,
    thumbnail: String?,
    modifier: Modifier = Modifier,
    thumbnailAspectRatio: Float = 1f,
    fallbackIcon: ImageVector? = null,
    isExplicit: Boolean = false,
    isArtist: Boolean = false,
    subtitleLinks: AnnotatedString? = null,
    actions: List<PlayerMenuAction> = emptyList(),
    trailingBadge: String? = null,
    isLiked: Boolean? = null,
    onLike: (() -> Unit)? = null,
) {
    val haptics = rememberMetrolistHaptics()
    val artShape =
        rememberRhythmExpressiveShapeFor(
            target = if (isArtist) ExpressiveShapeTarget.ARTIST_ART else ExpressiveShapeTarget.ALBUM_ART,
            fallbackShape = RoundedCornerShape(if (isArtist) 36.dp else 16.dp),
        )

    Surface(
        shape = RhythmExpressiveShapeTokens.Large,
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        modifier = modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            when {
                thumbnail.isAutoPlaylistIcon() -> {
                    AutoPlaylistThumbnail(
                        iconIdentifier = thumbnail,
                        modifier = Modifier.size(64.dp),
                        shape = artShape,
                    )
                }

                thumbnail != null -> {
                    AsyncImage(
                        url = thumbnail,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        shape = artShape,
                        modifier =
                            Modifier
                                .squareArtworkSlot(if (isArtist) 72.dp else 64.dp, thumbnailAspectRatio)
                                .clip(artShape),
                    )
                }

                fallbackIcon != null -> {
                    Box(
                        modifier =
                            Modifier
                                .size(64.dp)
                                .clip(RoundedCornerShape(18.dp))
                                .background(MaterialTheme.colorScheme.secondaryContainer),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = fallbackIcon,
                            contentDescription = null,
                            modifier = Modifier.size(28.dp),
                            tint = MaterialTheme.colorScheme.onSecondaryContainer,
                        )
                    }
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = title,
                        style = if (isArtist) MaterialTheme.typography.titleLarge else MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier =
                            Modifier
                                .weight(1f, fill = false)
                                .playbackMarquee(iterations = 1, initialDelayMillis = 3000, velocity = 30.dp),
                    )
                    if (isExplicit && subtitle.isNullOrBlank()) {
                        Spacer(Modifier.width(6.dp))
                        RhythmExplicitBadge()
                    }
                }

                subtitle?.takeIf(String::isNotBlank)?.let { subtitleText ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = subtitleLinks ?: AnnotatedString(subtitleText),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier =
                                Modifier
                                    .weight(1f, fill = false)
                                    .then(
                                        if (subtitleLinks == null) {
                                            Modifier.playbackMarquee(iterations = 1, initialDelayMillis = 3000, velocity = 30.dp)
                                        } else {
                                            Modifier
                                        },
                                    ),
                        )
                        if (isExplicit) {
                            Spacer(Modifier.width(6.dp))
                            RhythmExplicitBadge()
                        }
                    }
                }

                trailingBadge?.takeIf(String::isNotBlank)?.let { badge ->
                    Text(
                        text = badge,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }

            if (onLike != null && isLiked != null) {
                IconButton(
                    onClick = {
                        haptics.perform(HapticEvent.CONFIRM)
                        onLike()
                    },
                    shapes = IconButtonDefaults.shapes(),
                    modifier = Modifier.tvFocusHighlight(CircleShape),
                ) {
                    Icon(
                        imageVector = if (isLiked) MetrolistIcons.Filled.Favorite else MetrolistIcons.Outlined.FavoriteBorder,
                        contentDescription = stringResource(if (isLiked) Res.string.unlike else Res.string.action_like),
                        tint = if (isLiked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            if (actions.isNotEmpty()) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    actions.forEach { action ->
                        RhythmHeaderIconAction(action = action)
                    }
                }
            }
        }
    }
}

@Composable
private fun RhythmHeaderIconAction(action: PlayerMenuAction) {
    val haptics = rememberMetrolistHaptics()
    when {
        action.selected != null -> {
            val isSelected = action.selected == true
            FilledTonalIconToggleButton(
                checked = isSelected,
                onCheckedChange = {
                    haptics.perform(HapticEvent.TOGGLE_ON)
                    action.onClick()
                },
                modifier = Modifier.size(48.dp).tvFocusHighlight(CircleShape),
                shapes = IconButtonDefaults.toggleableShapes(),
                colors =
                    IconButtonDefaults.filledTonalIconToggleButtonColors(
                        containerColor = MaterialTheme.colorScheme.surface,
                        checkedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                        checkedContentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    ),
            ) {
                if (action.isLoading) {
                    ContainedLoadingIndicator(Modifier.size(22.dp))
                } else {
                    Icon(
                        imageVector = action.icon,
                        contentDescription = action.title,
                        modifier = Modifier.size(22.dp),
                    )
                }
            }
        }

        action.prominent -> {
            FilledIconButton(
                onClick = {
                    haptics.perform(HapticEvent.PRESS)
                    action.onClick()
                },
                modifier = Modifier.size(48.dp).tvFocusHighlight(RoundedCornerShape(16.dp)),
                shapes = IconButtonDefaults.shapes(shape = RoundedCornerShape(16.dp)),
            ) {
                if (action.isLoading) {
                    ContainedLoadingIndicator(Modifier.size(24.dp))
                } else {
                    Icon(
                        imageVector = action.icon,
                        contentDescription = action.title,
                        modifier = Modifier.size(24.dp),
                    )
                }
            }
        }

        else -> {
            FilledTonalIconButton(
                onClick = {
                    haptics.perform(HapticEvent.PRESS)
                    action.onClick()
                },
                modifier = Modifier.size(48.dp).tvFocusHighlight(RoundedCornerShape(16.dp)),
                shapes = IconButtonDefaults.shapes(shape = RoundedCornerShape(16.dp)),
            ) {
                if (action.isLoading) {
                    ContainedLoadingIndicator(Modifier.size(22.dp))
                } else {
                    Icon(
                        imageVector = action.icon,
                        contentDescription = action.title,
                        modifier = Modifier.size(22.dp),
                    )
                }
            }
        }
    }
}

@Composable
fun RhythmMediaMenuPrimaryActions(
    actions: List<PlayerMenuAction>,
    modifier: Modifier = Modifier,
) {
    if (actions.isEmpty()) return
    val haptics = rememberMetrolistHaptics()

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        actions.forEachIndexed { index, action ->
            val interactionSource = remember { MutableInteractionSource() }
            val isPressed by interactionSource.collectIsPressedAsState()
            val radius by animateDpAsState(
                targetValue = if (isPressed) 14.dp else 20.dp,
                animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
                label = "rhythmPrimaryMenuActionRadius",
            )
            val scale by animateFloatAsState(
                targetValue = if (isPressed && action.enabled) 0.96f else 1f,
                animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
                label = "rhythmPrimaryMenuActionScale",
            )
            val containerColor by animateColorAsState(
                targetValue =
                    when {
                        !action.enabled -> MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.5f)
                        action.prominent || action.selected == true -> MaterialTheme.colorScheme.primaryContainer
                        else -> MaterialTheme.colorScheme.surfaceContainerHigh
                    },
                label = "rhythmPrimaryMenuActionContainer",
            )
            val contentColor =
                when {
                    !action.enabled -> MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f)
                    action.prominent || action.selected == true -> MaterialTheme.colorScheme.onPrimaryContainer
                    else -> MaterialTheme.colorScheme.onSurface
                }

            Surface(
                shape = RoundedCornerShape(radius),
                color = containerColor,
                contentColor = contentColor,
                modifier =
                    Modifier
                        .weight(1f)
                        .graphicsLayer {
                            scaleX = scale
                            scaleY = scale
                        }.clip(RoundedCornerShape(radius))
                        .combinedClickable(
                            interactionSource = interactionSource,
                            indication = null,
                            enabled = action.enabled,
                            onClick = {
                                haptics.perform(HapticEvent.PRESS)
                                action.onClick()
                            },
                            onLongClick =
                                action.onLongClick?.let { longClick ->
                                    {
                                        haptics.perform(HapticEvent.LONG_PRESS)
                                        longClick()
                                    }
                                },
                        ).tvFocusHighlight(RoundedCornerShape(radius)),
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    if (action.isLoading) {
                        ContainedLoadingIndicator(Modifier.size(20.dp))
                    } else {
                        Icon(
                            imageVector = action.icon,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                    Text(
                        text = action.title,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

@Composable
fun RhythmActionCardGroup(
    actions: List<PlayerMenuAction>,
    modifier: Modifier = Modifier,
) {
    if (actions.isEmpty()) return
    val haptics = rememberMetrolistHaptics()

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(3.dp),
    ) {
        actions.forEachIndexed { index, action ->
            val interactionSource = remember { MutableInteractionSource() }
            val isPressed by interactionSource.collectIsPressedAsState()
            val outerCorner = 24.dp
            val innerCorner = 8.dp
            val pressedCorner by animateDpAsState(
                targetValue = if (isPressed && action.enabled) 16.dp else innerCorner,
                animationSpec = spring(dampingRatio = Spring.DampingRatioLowBouncy, stiffness = Spring.StiffnessMedium),
                label = "rhythmMenuRowCorner",
            )
            val shape =
                when {
                    actions.size == 1 -> RoundedCornerShape(outerCorner)
                    index == 0 -> RoundedCornerShape(outerCorner, outerCorner, pressedCorner, pressedCorner)
                    index == actions.lastIndex -> RoundedCornerShape(pressedCorner, pressedCorner, outerCorner, outerCorner)
                    else -> RoundedCornerShape(pressedCorner)
                }

            val containerColor by animateColorAsState(
                targetValue =
                    when {
                        action.selected == true -> MaterialTheme.colorScheme.secondaryContainer
                        else -> MaterialTheme.colorScheme.surfaceContainerHigh
                    },
                label = "rhythmMenuRowBg",
            )
            val iconContainer =
                when {
                    action.selected == true -> MaterialTheme.colorScheme.primary
                    action.prominent -> MaterialTheme.colorScheme.primaryContainer
                    else -> MaterialTheme.colorScheme.surfaceContainer
                }
            val iconTint =
                when {
                    action.selected == true -> MaterialTheme.colorScheme.onPrimary
                    action.prominent -> MaterialTheme.colorScheme.onPrimaryContainer
                    else -> MaterialTheme.colorScheme.onSurfaceVariant
                }

            Card(
                shape = shape,
                colors =
                    CardDefaults.cardColors(
                        containerColor = containerColor,
                        contentColor = MaterialTheme.colorScheme.onSurface,
                    ),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .alpha(if (action.enabled) 1f else 0.4f)
                        .clip(shape)
                        .combinedClickable(
                            interactionSource = interactionSource,
                            indication = null,
                            enabled = action.enabled,
                            onClick = {
                                haptics.perform(HapticEvent.PRESS)
                                action.onClick()
                            },
                            onLongClick =
                                action.onLongClick?.let { longClick ->
                                    {
                                        haptics.perform(HapticEvent.LONG_PRESS)
                                        longClick()
                                    }
                                },
                        ).semantics { role = Role.Button }
                        .tvFocusHighlight(shape),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Surface(
                        shape = CircleShape,
                        color = iconContainer,
                        modifier = Modifier.size(36.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                            if (action.isLoading) {
                                ContainedLoadingIndicator(Modifier.size(18.dp))
                            } else {
                                Icon(
                                    imageVector = action.icon,
                                    contentDescription = null,
                                    tint = iconTint,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        }
                    }

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        Text(
                            text = action.title,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                        action.description?.takeIf(String::isNotBlank)?.let { desc ->
                            Text(
                                text = desc,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }

                    if (action.selected == true) {
                        Icon(
                            imageVector = MetrolistIcons.Filled.Check,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun RhythmQueueMenuSheetContent(
    model: MediaMenuModel,
    duration: String?,
    isLiked: Boolean,
    onLike: (() -> Unit)?,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier.fillMaxWidth().padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 8.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item(key = "queue_menu_header") {
            RhythmMediaMenuHeader(
                title = model.title,
                subtitle = model.subtitle,
                thumbnail = model.thumbnail,
                trailingBadge = duration,
                isLiked = isLiked,
                onLike = onLike,
            )
        }

        if (model.primaryActions.isNotEmpty()) {
            item(key = "queue_menu_primary") {
                RhythmMediaMenuPrimaryActions(actions = model.primaryActions)
            }
        }

        model.actionGroups
            .filter { it.isNotEmpty() }
            .forEachIndexed { index, actions ->
                item(key = "queue_menu_group_$index") {
                    RhythmActionCardGroup(actions = actions)
                }
            }
    }
}

@Composable
private fun RhythmExplicitBadge() {
    Icon(
        imageVector = SongStatusIcons.Explicit,
        contentDescription = stringResource(Res.string.explicit),
        tint = Color.Unspecified,
        modifier = Modifier.size(16.dp),
    )
}
