/*
 * Metrolist Project (C) 2026
 * Shared Rhythm list rows, grid cards, pill search bars, and filter pills for Android screens (GPL-3.0)
 */

@file:OptIn(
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
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.metrolist.android.ui.rhythm.theme.ExpressiveShapeTarget
import com.metrolist.android.ui.rhythm.theme.RhythmExpressiveShapeTokens
import com.metrolist.android.ui.rhythm.theme.RhythmMusicShapes
import com.metrolist.android.ui.rhythm.theme.RhythmShapes
import com.metrolist.android.ui.rhythm.theme.rememberRhythmExpressiveShapeFor
import com.metrolist.shared.generated.resources.Res
import com.metrolist.shared.generated.resources.back
import com.metrolist.shared.generated.resources.clear
import com.metrolist.shared.generated.resources.explicit
import com.metrolist.shared.generated.resources.more_options
import com.metrolist.shared.generated.resources.play
import com.metrolist.shared.model.AlbumItem
import com.metrolist.shared.model.ArtistItem
import com.metrolist.shared.model.BrowseItem
import com.metrolist.shared.model.EpisodeItem
import com.metrolist.shared.model.PlaylistItem
import com.metrolist.shared.model.PodcastItem
import com.metrolist.shared.model.SongItem
import com.metrolist.shared.model.YTItem
import com.metrolist.shared.settings.Settings
import com.metrolist.shared.state.SongLikeState
import com.metrolist.shared.state.SongMetadataState
import com.metrolist.shared.ui.components.AutoPlaylistThumbnail
import com.metrolist.shared.ui.components.CollectionPreviews
import com.metrolist.shared.ui.components.UnavailableSongTaps
import com.metrolist.shared.ui.components.images.AsyncImage
import com.metrolist.shared.ui.components.isAutoPlaylistIcon
import com.metrolist.shared.ui.components.isLikedAsState
import com.metrolist.shared.ui.haptics.HapticEvent
import com.metrolist.shared.ui.haptics.rememberMetrolistHaptics
import com.metrolist.shared.ui.icons.MetrolistIcons
import com.metrolist.shared.ui.icons.SongStatusIcons
import com.metrolist.shared.ui.tv.tvFocusHighlight
import com.metrolist.shared.utils.formatDuration
import org.jetbrains.compose.resources.stringResource

@Composable
fun RhythmSearchPillBar(
    query: String,
    onQueryChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    onSearch: () -> Unit = {},
    onBackClick: (() -> Unit)? = null,
    focusRequester: FocusRequester? = null,
    trailingActionIcon: ImageVector? = null,
    trailingActionDescription: String? = null,
    onTrailingActionClick: (() -> Unit)? = null,
) {
    Surface(
        shape = RhythmMusicShapes.SearchBar,
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        tonalElevation = 1.dp,
        modifier = modifier.fillMaxWidth().height(54.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxSize().padding(horizontal = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            if (onBackClick != null) {
                IconButton(
                    onClick = onBackClick,
                    shapes = IconButtonDefaults.shapes(),
                    modifier = Modifier.tvFocusHighlight(CircleShape),
                ) {
                    Icon(
                        imageVector = MetrolistIcons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = stringResource(Res.string.back),
                        tint = MaterialTheme.colorScheme.onSurface,
                    )
                }
            } else {
                Box(
                    modifier = Modifier.size(44.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = MetrolistIcons.Outlined.Search,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }

            val textFieldState = rememberTextFieldState(query)
            val latestQuery by rememberUpdatedState(query)
            val latestOnQueryChange by rememberUpdatedState(onQueryChange)
            LaunchedEffect(query) {
                if (textFieldState.text.toString() != query) {
                    textFieldState.setTextAndPlaceCursorAtEnd(query)
                }
            }
            LaunchedEffect(textFieldState) {
                snapshotFlow { textFieldState.text.toString() }.collect { current ->
                    if (current != latestQuery) {
                        latestOnQueryChange(current)
                    }
                }
            }

            Box(
                modifier = Modifier.weight(1f),
                contentAlignment = Alignment.CenterStart,
            ) {
                if (query.isEmpty()) {
                    Text(
                        text = placeholder,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                BasicTextField(
                    state = textFieldState,
                    lineLimits = TextFieldLineLimits.SingleLine,
                    textStyle =
                        MaterialTheme.typography.bodyLarge.copy(
                            color = MaterialTheme.colorScheme.onSurface,
                        ),
                    cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    onKeyboardAction = { onSearch() },
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .then(if (focusRequester != null) Modifier.focusRequester(focusRequester) else Modifier),
                )
            }

            if (query.isNotEmpty()) {
                IconButton(
                    onClick = {
                        textFieldState.setTextAndPlaceCursorAtEnd("")
                        onQueryChange("")
                    },
                    shapes = IconButtonDefaults.shapes(),
                    modifier = Modifier.tvFocusHighlight(CircleShape),
                ) {
                    Icon(
                        imageVector = MetrolistIcons.Filled.Clear,
                        contentDescription = stringResource(Res.string.clear),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            } else if (trailingActionIcon != null && onTrailingActionClick != null) {
                IconButton(
                    onClick = onTrailingActionClick,
                    shapes = IconButtonDefaults.shapes(),
                    modifier = Modifier.tvFocusHighlight(CircleShape),
                ) {
                    Icon(
                        imageVector = trailingActionIcon,
                        contentDescription = trailingActionDescription,
                        tint = MaterialTheme.colorScheme.primary,
                    )
                }
            }
        }
    }
}

@Composable
fun <T> RhythmFilterPillRow(
    options: List<T>,
    selectedOption: T?,
    onSelectionChange: (T?) -> Unit,
    label: @Composable (T) -> String,
    modifier: Modifier = Modifier,
    allLabel: String? = null,
    allowDeselect: Boolean = allLabel != null,
    contentPadding: PaddingValues = PaddingValues(horizontal = 16.dp),
    leadingContent: (@Composable () -> Unit)? = null,
    trailingContent: (@Composable () -> Unit)? = null,
) {
    val scrollState = rememberScrollState()
    Row(
        modifier =
            modifier
                .fillMaxWidth()
                .horizontalEdgeBlend(scrollState = scrollState)
                .horizontalScroll(scrollState)
                .padding(contentPadding),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        leadingContent?.invoke()
        allLabel?.let { text ->
            RhythmPillChip(
                label = text,
                selected = selectedOption == null,
                onClick = { onSelectionChange(null) },
            )
        }
        options.forEach { option ->
            val selected = selectedOption == option
            RhythmPillChip(
                label = label(option),
                selected = selected,
                onClick = {
                    onSelectionChange(if (selected && allowDeselect) null else option)
                },
            )
        }
        trailingContent?.invoke()
    }
}

@Composable
fun RhythmPillChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    leadingIcon: ImageVector? = null,
) {
    val haptics = rememberMetrolistHaptics()
    val containerColor by animateColorAsState(
        targetValue =
            if (selected) {
                MaterialTheme.colorScheme.primaryContainer
            } else {
                MaterialTheme.colorScheme.surfaceContainerHigh
            },
        label = "rhythmPillChipBg",
    )
    val contentColor by animateColorAsState(
        targetValue =
            if (selected) {
                MaterialTheme.colorScheme.onPrimaryContainer
            } else {
                MaterialTheme.colorScheme.onSurfaceVariant
            },
        label = "rhythmPillChipFg",
    )
    val radius by animateDpAsState(
        targetValue = if (selected) 20.dp else 14.dp,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
        label = "rhythmPillChipRadius",
    )

    Surface(
        onClick = {
            haptics.perform(HapticEvent.PRESS)
            onClick()
        },
        shape = RoundedCornerShape(radius),
        color = containerColor,
        contentColor = contentColor,
        modifier = modifier.height(36.dp).tvFocusHighlight(RoundedCornerShape(radius)),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = if (label.isEmpty()) 10.dp else 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            val icon = leadingIcon ?: if (selected) MetrolistIcons.Filled.Check else null
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                )
            }
            if (label.isNotEmpty()) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
fun RhythmSongRow(
    song: SongItem,
    isCurrent: Boolean,
    isPlaying: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    onLongClick: (() -> Unit)? = null,
    trackNumber: Int? = null,
    showArtwork: Boolean = true,
    isDownloaded: Boolean = false,
    enabled: Boolean = !song.isUnavailable,
    isSelected: Boolean = false,
    subtitleOverride: String? = null,
    indexInGroup: Int = 0,
    groupSize: Int = 1,
    trailingContent: (@Composable RowScope.() -> Unit)? = null,
) {
    val haptics = rememberMetrolistHaptics()
    val displayedSong = SongMetadataState.displayed(song)
    val isLiked = SongLikeState.isLikedAsState(song.id)
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val rowShape =
        if (groupSize > 1) {
            rhythmGroupRowShape(index = indexInGroup, totalCount = groupSize)
        } else {
            RhythmExpressiveShapeTokens.Medium
        }
    val scale by animateFloatAsState(
        targetValue = if (isPressed && enabled) 0.985f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
        label = "rhythmSongRowScale",
    )
    val artworkShape =
        rememberRhythmExpressiveShapeFor(
            target = ExpressiveShapeTarget.SONG_ART,
            fallbackShape = RoundedCornerShape(12.dp),
        )
    val containerColor =
        when {
            isSelected -> MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f)
            isCurrent -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
            else -> MaterialTheme.colorScheme.surfaceContainerHigh
        }
    val subtitle =
        subtitleOverride
            ?: listOfNotNull(
                displayedSong.artists.joinToString(", ") { it.name }.takeIf(String::isNotBlank),
                song.duration?.takeIf { it > 0 }?.let { formatDuration(it * 1000) },
            ).joinToString(" • ")

    Surface(
        shape = rowShape,
        color = containerColor,
        modifier =
            modifier
                .fillMaxWidth()
                .alpha(if (enabled) 1f else 0.42f)
                .graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                }.clip(rowShape)
                .combinedClickable(
                    interactionSource = interactionSource,
                    indication = null,
                    enabled = enabled || onLongClick != null || song.isUnavailable,
                    onClick = {
                        if (enabled) {
                            haptics.perform(HapticEvent.PRESS)
                            CollectionPreviews.record(song)
                            onClick()
                        } else if (song.isUnavailable) {
                            UnavailableSongTaps.tapped()
                        }
                    },
                    onLongClick =
                        onLongClick?.let { longClick ->
                            {
                                haptics.perform(HapticEvent.LONG_PRESS)
                                longClick()
                            }
                        },
                    onLongClickLabel = stringResource(Res.string.more_options),
                ).tvFocusHighlight(rowShape),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (trackNumber != null && !showArtwork) {
                Box(
                    modifier = Modifier.width(30.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    if (isCurrent) {
                        PlayingEqIcon(
                            isPlaying = isPlaying,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp),
                        )
                    } else {
                        Text(
                            text = trackNumber.toString(),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                        )
                    }
                }
            }

            if (showArtwork) {
                Box(
                    modifier = Modifier.size(52.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    AsyncImage(
                        url = song.thumbnail,
                        contentDescription = displayedSong.title,
                        shape = artworkShape,
                        modifier = Modifier.fillMaxSize().clip(artworkShape),
                    )
                    if (isCurrent) {
                        Box(
                            modifier =
                                Modifier
                                    .fillMaxSize()
                                    .clip(artworkShape)
                                    .background(MaterialTheme.colorScheme.scrim.copy(alpha = 0.45f)),
                            contentAlignment = Alignment.Center,
                        ) {
                            PlayingEqIcon(
                                isPlaying = isPlaying,
                                color = Color.White,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = displayedSong.title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.SemiBold,
                    color = if (isCurrent) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                    maxLines = if (Settings.shared.multilineSongTitles) 2 else 1,
                    overflow = TextOverflow.Ellipsis,
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    if (song.isExplicit) {
                        Icon(
                            imageVector = SongStatusIcons.Explicit,
                            contentDescription = stringResource(Res.string.explicit),
                            tint = Color.Unspecified,
                            modifier = Modifier.size(14.dp),
                        )
                    }
                    if (isLiked) {
                        Icon(
                            imageVector = SongStatusIcons.Liked,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(13.dp),
                        )
                    }
                    if (isDownloaded) {
                        Icon(
                            imageVector = SongStatusIcons.Downloaded,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(13.dp),
                        )
                    }
                    if (subtitle.isNotBlank()) {
                        Text(
                            text = subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }

            if (isCurrent && !showArtwork && trackNumber == null) {
                PlayingEqIcon(
                    isPlaying = isPlaying,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp),
                )
            }

            if (trailingContent != null) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    content = trailingContent,
                )
            }
        }
    }
}

@Composable
fun RhythmMediaRow(
    item: YTItem,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    onLongClick: (() -> Unit)? = null,
    isCurrent: Boolean = false,
    isPlaying: Boolean = false,
    enabled: Boolean = !item.isUnavailable,
    subtitleOverride: String? = null,
    indexInGroup: Int = 0,
    groupSize: Int = 1,
    trailingContent: (@Composable RowScope.() -> Unit)? = null,
) {
    if (item is SongItem) {
        RhythmSongRow(
            song = item,
            isCurrent = isCurrent,
            isPlaying = isPlaying,
            onClick = onClick,
            onLongClick = onLongClick,
            enabled = enabled,
            subtitleOverride = subtitleOverride,
            indexInGroup = indexInGroup,
            groupSize = groupSize,
            trailingContent = trailingContent,
            modifier = modifier,
        )
        return
    }

    val haptics = rememberMetrolistHaptics()
    val rowShape =
        if (groupSize > 1) {
            rhythmGroupRowShape(index = indexInGroup, totalCount = groupSize)
        } else {
            RhythmExpressiveShapeTokens.Medium
        }
    val artworkShape = rememberRhythmShapeForItem(item)
    val subtitle = subtitleOverride ?: rhythmMediaSubtitle(item)

    Surface(
        shape = rowShape,
        color =
            if (isCurrent) {
                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
            } else {
                MaterialTheme.colorScheme.surfaceContainerHigh
            },
        modifier =
            modifier
                .fillMaxWidth()
                .alpha(if (enabled) 1f else 0.42f)
                .clip(rowShape)
                .combinedClickable(
                    enabled = enabled || onLongClick != null || item.isUnavailable,
                    onClick = {
                        if (enabled) {
                            haptics.perform(HapticEvent.PRESS)
                            CollectionPreviews.record(item)
                            onClick()
                        } else if (item.isUnavailable) {
                            UnavailableSongTaps.tapped()
                        }
                    },
                    onLongClick =
                        onLongClick?.let { longClick ->
                            {
                                haptics.perform(HapticEvent.LONG_PRESS)
                                longClick()
                            }
                        },
                    onLongClickLabel = stringResource(Res.string.more_options),
                ).tvFocusHighlight(rowShape),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier.size(54.dp),
                contentAlignment = Alignment.Center,
            ) {
                if (item.thumbnail.isAutoPlaylistIcon()) {
                    AutoPlaylistThumbnail(
                        iconIdentifier = item.thumbnail,
                        modifier = Modifier.fillMaxSize(),
                        shape = artworkShape,
                    )
                } else {
                    AsyncImage(
                        url = item.thumbnail,
                        contentDescription = item.title,
                        shape = artworkShape,
                        modifier = Modifier.fillMaxSize().clip(artworkShape),
                    )
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = if (isCurrent) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                subtitle?.takeIf(String::isNotBlank)?.let { sub ->
                    Text(
                        text = sub,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            if (isCurrent) {
                PlayingEqIcon(
                    isPlaying = isPlaying,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp),
                )
            }

            if (trailingContent != null) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    content = trailingContent,
                )
            }
        }
    }
}

@Composable
fun RhythmMediaGridCard(
    item: YTItem,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    onLongClick: (() -> Unit)? = null,
    onPlayClick: (() -> Unit)? = null,
    isCurrent: Boolean = false,
    isPlaying: Boolean = false,
    enabled: Boolean = !item.isUnavailable,
    subtitleOverride: String? = null,
    aspectRatio: Float? = null,
) {
    val haptics = rememberMetrolistHaptics()
    val displayedSong = (item as? SongItem)?.let { SongMetadataState.displayed(it) }
    val title = displayedSong?.title ?: item.title
    val subtitle = subtitleOverride ?: rhythmMediaSubtitle(item, displayedSong)
    val artworkShape = rememberRhythmShapeForItem(item)
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed && enabled) 0.97f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
        label = "rhythmGridCardScale",
    )

    Surface(
        shape = RhythmShapes.large,
        color =
            if (isCurrent) {
                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
            } else {
                MaterialTheme.colorScheme.surfaceContainerHigh
            },
        modifier =
            modifier
                .fillMaxWidth()
                .alpha(if (enabled) 1f else 0.42f)
                .graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                }.clip(RhythmShapes.large)
                .combinedClickable(
                    interactionSource = interactionSource,
                    indication = null,
                    enabled = enabled || onLongClick != null || item.isUnavailable,
                    onClick = {
                        if (enabled) {
                            haptics.perform(HapticEvent.PRESS)
                            CollectionPreviews.record(item)
                            onClick()
                        } else if (item.isUnavailable) {
                            UnavailableSongTaps.tapped()
                        }
                    },
                    onLongClick =
                        onLongClick?.let { longClick ->
                            {
                                haptics.perform(HapticEvent.LONG_PRESS)
                                longClick()
                            }
                        },
                    onLongClickLabel = stringResource(Res.string.more_options),
                ).tvFocusHighlight(RhythmShapes.large),
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(10.dp)) {
            Box(
                modifier = Modifier.fillMaxWidth().aspectRatio(aspectRatio ?: 1f),
                contentAlignment = Alignment.Center,
            ) {
                if (item.thumbnail.isAutoPlaylistIcon()) {
                    AutoPlaylistThumbnail(
                        iconIdentifier = item.thumbnail,
                        modifier = Modifier.fillMaxSize(),
                        shape = artworkShape,
                    )
                } else {
                    AsyncImage(
                        url = item.thumbnail,
                        contentDescription = title,
                        shape = artworkShape,
                        modifier = Modifier.fillMaxSize().clip(artworkShape),
                    )
                }

                if ((onPlayClick != null || isCurrent) && enabled) {
                    Surface(
                        onClick = {
                            if (onPlayClick != null) {
                                haptics.perform(HapticEvent.CONFIRM)
                                onPlayClick()
                            } else {
                                onClick()
                            }
                        },
                        shape = CircleShape,
                        color =
                            if (isCurrent) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.surface.copy(alpha = 0.9f)
                            },
                        contentColor =
                            if (isCurrent) {
                                MaterialTheme.colorScheme.onPrimary
                            } else {
                                MaterialTheme.colorScheme.onSurface
                            },
                        shadowElevation = 2.dp,
                        modifier = Modifier.align(Alignment.BottomEnd).padding(6.dp).size(34.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            if (isCurrent) {
                                PlayingEqIcon(
                                    isPlaying = isPlaying,
                                    color = MaterialTheme.colorScheme.onPrimary,
                                    modifier = Modifier.size(16.dp),
                                )
                            } else {
                                Icon(
                                    imageVector = MetrolistIcons.Filled.PlayArrow,
                                    contentDescription = stringResource(Res.string.play),
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(10.dp))

            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = if (isCurrent) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                maxLines = if (Settings.shared.multilineSongTitles && item is SongItem) 2 else 1,
                overflow = TextOverflow.Ellipsis,
            )

            subtitle?.takeIf(String::isNotBlank)?.let { sub ->
                Spacer(Modifier.height(2.dp))
                Text(
                    text = sub,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun rememberRhythmShapeForItem(item: YTItem) =
    when (item) {
        is ArtistItem, is PodcastItem -> {
            rememberRhythmExpressiveShapeFor(ExpressiveShapeTarget.ARTIST_ART, CircleShape)
        }

        is PlaylistItem -> {
            rememberRhythmExpressiveShapeFor(ExpressiveShapeTarget.PLAYLIST_ART, RoundedCornerShape(18.dp))
        }

        is SongItem, is EpisodeItem -> {
            rememberRhythmExpressiveShapeFor(ExpressiveShapeTarget.SONG_ART, RoundedCornerShape(14.dp))
        }

        else -> {
            rememberRhythmExpressiveShapeFor(ExpressiveShapeTarget.ALBUM_ART, RoundedCornerShape(18.dp))
        }
    }

fun rhythmGroupRowShape(
    index: Int,
    totalCount: Int,
): RoundedCornerShape {
    val outer = 20.dp
    val inner = 6.dp
    return when {
        totalCount <= 1 -> RoundedCornerShape(outer)
        index == 0 -> RoundedCornerShape(outer, outer, inner, inner)
        index == totalCount - 1 -> RoundedCornerShape(inner, inner, outer, outer)
        else -> RoundedCornerShape(inner)
    }
}

@Composable
fun rhythmMediaSubtitle(
    item: YTItem,
    displayedSong: SongItem? = null,
): String? =
    when (item) {
        is SongItem -> {
            val song = displayedSong ?: SongMetadataState.displayed(item)
            listOfNotNull(
                song.artists.joinToString(", ") { it.name }.takeIf(String::isNotBlank),
                song.duration?.takeIf { it > 0 }?.let { formatDuration(it * 1000) },
            ).joinToString(" • ").takeIf(String::isNotBlank)
        }

        is AlbumItem -> {
            val artistNames = item.artists.joinToString(", ") { it.name }.takeIf(String::isNotBlank)
            listOfNotNull(artistNames, item.year?.takeIf(String::isNotBlank)).joinToString(" • ").takeIf(String::isNotBlank)
        }

        is PlaylistItem -> {
            item.subtitle?.takeIf(String::isNotBlank)
                ?: listOfNotNull(item.author?.takeIf(String::isNotBlank), item.songCount?.takeIf(String::isNotBlank))
                    .joinToString(" • ")
                    .takeIf(String::isNotBlank)
        }

        is ArtistItem -> {
            item.subscribers?.takeIf(String::isNotBlank) ?: item.monthlyListeners?.takeIf(String::isNotBlank)
        }

        is PodcastItem -> {
            listOfNotNull(item.author, item.episodeCount).joinToString(" • ").takeIf(String::isNotBlank)
        }

        is EpisodeItem -> {
            listOfNotNull(
                item.author?.name,
                item.subtitle
                    ?: listOfNotNull(item.publishDateText, item.viewCountText)
                        .joinToString(" • ")
                        .takeIf(String::isNotBlank),
                item.durationText ?: item.duration?.takeIf { it > 0 }?.let { formatDuration(it * 1000) },
            ).distinct().joinToString(" • ").takeIf(String::isNotBlank)
        }

        is BrowseItem -> {
            null
        }
    }
