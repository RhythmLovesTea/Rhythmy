@file:OptIn(
    ExperimentalMaterial3Api::class,
    ExperimentalMaterial3ExpressiveApi::class,
)

package com.metrolist.android.ui.rhythm.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.focusGroup
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ContainedLoadingIndicator
import androidx.compose.material3.DropdownMenuGroup
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.DropdownMenuPopup
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalLocale
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.metrolist.android.ui.component.AdaptiveModalBottomSheet
import com.metrolist.android.ui.rhythm.components.ExpressiveScrollBar
import com.metrolist.android.ui.rhythm.components.PlayingEqIcon
import com.metrolist.android.ui.rhythm.components.RhythmButtonSize
import com.metrolist.android.ui.rhythm.components.RhythmButtonType
import com.metrolist.android.ui.rhythm.components.RhythmButtonWeighted
import com.metrolist.android.ui.rhythm.components.RhythmCollapsibleHeaderScreen
import com.metrolist.android.ui.rhythm.components.RhythmFilterPillRow
import com.metrolist.android.ui.rhythm.components.RhythmGroupedButton
import com.metrolist.android.ui.rhythm.components.RhythmHeaderAction
import com.metrolist.android.ui.rhythm.components.RhythmMediaGridCard
import com.metrolist.android.ui.rhythm.components.RhythmPillChip
import com.metrolist.android.ui.rhythm.components.RhythmSearchPillBar
import com.metrolist.android.ui.rhythm.components.RhythmSongRow
import com.metrolist.android.ui.rhythm.components.rhythmGroupRowShape
import com.metrolist.android.ui.rhythm.components.rhythmMediaSubtitle
import com.metrolist.android.ui.rhythm.theme.ExpressiveMaterialShape
import com.metrolist.android.ui.rhythm.theme.ExpressiveShapeTarget
import com.metrolist.android.ui.rhythm.theme.RhythmExpressiveShapeTokens
import com.metrolist.android.ui.rhythm.theme.isNonConvexRhythmOutline
import com.metrolist.android.ui.rhythm.theme.rememberRhythmExpressiveShape
import com.metrolist.android.ui.rhythm.theme.rememberRhythmExpressiveShapeFor
import com.metrolist.android.ui.rhythm.theme.safeRhythmShadowElevation
import com.metrolist.shared.constants.GridRowSpacing
import com.metrolist.shared.constants.GridTileSpacing
import com.metrolist.shared.constants.SectionGridCells
import com.metrolist.shared.constants.currentGridCells
import com.metrolist.shared.generated.resources.Res
import com.metrolist.shared.generated.resources.action_cannot_be_undone
import com.metrolist.shared.generated.resources.action_download
import com.metrolist.shared.generated.resources.add
import com.metrolist.shared.generated.resources.add_to_queue
import com.metrolist.shared.generated.resources.artist
import com.metrolist.shared.generated.resources.browse
import com.metrolist.shared.generated.resources.cancel
import com.metrolist.shared.generated.resources.close
import com.metrolist.shared.generated.resources.delete
import com.metrolist.shared.generated.resources.delete_selected_count
import com.metrolist.shared.generated.resources.edit
import com.metrolist.shared.generated.resources.episode_actions
import com.metrolist.shared.generated.resources.episode_duration_hours
import com.metrolist.shared.generated.resources.episode_duration_minutes
import com.metrolist.shared.generated.resources.history
import com.metrolist.shared.generated.resources.history_also_delete_from_youtube
import com.metrolist.shared.generated.resources.history_days_ago
import com.metrolist.shared.generated.resources.history_delete_items_title
import com.metrolist.shared.generated.resources.history_deleting_message
import com.metrolist.shared.generated.resources.history_deleting_title
import com.metrolist.shared.generated.resources.history_empty
import com.metrolist.shared.generated.resources.history_hours_ago
import com.metrolist.shared.generated.resources.history_just_now
import com.metrolist.shared.generated.resources.history_minutes_ago
import com.metrolist.shared.generated.resources.history_no_search_results
import com.metrolist.shared.generated.resources.history_refresh
import com.metrolist.shared.generated.resources.history_remote_delete_unavailable
import com.metrolist.shared.generated.resources.history_sort_date_listened
import com.metrolist.shared.generated.resources.history_sort_listening_time
import com.metrolist.shared.generated.resources.last_week
import com.metrolist.shared.generated.resources.loading
import com.metrolist.shared.generated.resources.more_options
import com.metrolist.shared.generated.resources.no_episode_description
import com.metrolist.shared.generated.resources.nothing_to_show
import com.metrolist.shared.generated.resources.play
import com.metrolist.shared.generated.resources.play_latest
import com.metrolist.shared.generated.resources.play_next
import com.metrolist.shared.generated.resources.podcast
import com.metrolist.shared.generated.resources.podcast_actions
import com.metrolist.shared.generated.resources.remove_from_saved_episodes
import com.metrolist.shared.generated.resources.retry
import com.metrolist.shared.generated.resources.save
import com.metrolist.shared.generated.resources.save_episode
import com.metrolist.shared.generated.resources.saved
import com.metrolist.shared.generated.resources.search_episodes
import com.metrolist.shared.generated.resources.search_history
import com.metrolist.shared.generated.resources.search_no_results
import com.metrolist.shared.generated.resources.share
import com.metrolist.shared.generated.resources.show_less
import com.metrolist.shared.generated.resources.show_more
import com.metrolist.shared.generated.resources.sort_options
import com.metrolist.shared.generated.resources.this_week
import com.metrolist.shared.generated.resources.title
import com.metrolist.shared.generated.resources.today
import com.metrolist.shared.generated.resources.yesterday
import com.metrolist.shared.model.AlbumItem
import com.metrolist.shared.model.BrowseItem
import com.metrolist.shared.model.BrowsePageData
import com.metrolist.shared.model.EpisodeItem
import com.metrolist.shared.model.HistoryDateBucket
import com.metrolist.shared.model.HistoryEntryUi
import com.metrolist.shared.model.HistorySortMode
import com.metrolist.shared.model.HomeSectionLayout
import com.metrolist.shared.model.PodcastPage
import com.metrolist.shared.model.SongItem
import com.metrolist.shared.model.SortDirection
import com.metrolist.shared.model.YTItem
import com.metrolist.shared.model.canonicalHomeItemId
import com.metrolist.shared.model.historyDateBucket
import com.metrolist.shared.model.historyEntryTimeText
import com.metrolist.shared.model.homeSectionLayout
import com.metrolist.shared.model.toSongItem
import com.metrolist.shared.model.toggleDisplayedHistorySelection
import com.metrolist.shared.ui.LocalIsTv
import com.metrolist.shared.ui.components.BlurredArtworkBackground
import com.metrolist.shared.ui.components.CollectionPreviews
import com.metrolist.shared.ui.components.EpisodePlayedIndicator
import com.metrolist.shared.ui.components.ExpandableText
import com.metrolist.shared.ui.components.GenreCard
import com.metrolist.shared.ui.components.LocalVisualWorkActive
import com.metrolist.shared.ui.components.PopupContent
import com.metrolist.shared.ui.components.PopupVisibility
import com.metrolist.shared.ui.components.RefreshIndicator
import com.metrolist.shared.ui.components.SectionTitle
import com.metrolist.shared.ui.components.episodeProgressFraction
import com.metrolist.shared.ui.components.images.AsyncImage
import com.metrolist.shared.ui.components.loadingShimmer
import com.metrolist.shared.ui.icons.MetrolistIcons
import com.metrolist.shared.ui.menu.SongSelectionMenuSheet
import com.metrolist.shared.ui.menu.groupedMenuItemShapes
import com.metrolist.shared.ui.menu.historySelectionMenuModel
import com.metrolist.shared.ui.navigation.AdaptiveWidthBreakpoint
import com.metrolist.shared.ui.navigation.NavigationBackHandler
import com.metrolist.shared.ui.navigation.navigationPopupSource
import com.metrolist.shared.ui.navigation.widthBreakpoint
import com.metrolist.shared.ui.screens.DeleteHistoryDialog
import com.metrolist.shared.ui.screens.EditHistoryDialog
import com.metrolist.shared.ui.selection.SelectionTopBar
import com.metrolist.shared.ui.tv.tvFocusHighlight
import com.metrolist.shared.ui.utils.DragScrollableColumn
import com.metrolist.shared.ui.utils.DragScrollableGrid
import com.metrolist.shared.ui.utils.desktopArrowScroll
import com.metrolist.shared.utils.containsNormalized
import com.metrolist.shared.utils.isDesktop
import com.metrolist.shared.utils.isPullToRefreshSupported
import com.metrolist.shared.utils.normalizeForSearch
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withTimeoutOrNull
import kotlinx.datetime.Month
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource
import kotlin.time.Clock
import kotlin.time.Instant

// ---------------------------------------------------------------------------
// Podcast Screen
// ---------------------------------------------------------------------------

/**
 * Rhythm-styled podcast show screen featuring a collapsing header, ambient hero banner,
 * connected playback/save controls, inline episode search, and grouped episode cards.
 */
@Composable
fun RhythmPodcastScreen(
    page: PodcastPage?,
    isLoading: Boolean,
    isSaving: Boolean,
    error: String?,
    onBackClick: (() -> Unit)?,
    onRetry: () -> Unit,
    onPlay: () -> Unit,
    onToggleSaved: () -> Unit,
    onPodcastMenuClick: () -> Unit,
    onEpisodeClick: (EpisodeItem) -> Unit,
    onToggleEpisodeSaved: (EpisodeItem) -> Unit,
    onPlayNext: (EpisodeItem) -> Unit,
    onAddToQueue: (EpisodeItem) -> Unit,
    onDownload: ((EpisodeItem) -> Unit)?,
    onShare: (EpisodeItem) -> Unit,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(0.dp),
    currentEpisodeId: String? = null,
    isPlaying: Boolean = false,
    onChannelClick: ((String) -> Unit)? = null,
    detailsInDialog: Boolean = false,
    onLoadMore: (() -> Unit)? = null,
) {
    val listState = rememberLazyListState()
    LaunchedEffect(listState, page?.continuation, page?.episodes?.size, isLoading, error) {
        if (page?.continuation == null || isLoading || error != null || onLoadMore == null) return@LaunchedEffect
        snapshotFlow {
            val layout = listState.layoutInfo
            layout.visibleItemsInfo
                .lastOrNull()
                ?.index
                ?.let { layout.totalItemsCount > 0 && it >= layout.totalItemsCount - 5 } == true
        }.collect { nearEnd -> if (nearEnd) onLoadMore() }
    }

    var searchOpen by remember(page?.podcast?.id) { mutableStateOf(false) }
    var searchQuery by remember(page?.podcast?.id) { mutableStateOf("") }
    val closeSearch = {
        searchOpen = false
        searchQuery = ""
    }
    NavigationBackHandler(enabled = searchOpen, onBack = closeSearch)

    val episodes =
        remember(page?.episodes, searchQuery) {
            val term = searchQuery.trim().normalizeForSearch()
            page?.episodes.orEmpty().let { all ->
                if (term.isEmpty()) all else all.filter { it.title.containsNormalized(term) }
            }
        }
    LaunchedEffect(searchQuery.isNotBlank(), page?.continuation, isLoading, error) {
        if (searchQuery.isNotBlank() && page?.continuation != null && !isLoading && error == null) {
            onLoadMore?.invoke()
        }
    }

    var detailsEpisode by remember { mutableStateOf<EpisodeItem?>(null) }
    detailsEpisode?.let { episode ->
        RhythmEpisodeDetailsSheet(
            episode = episode,
            asDialog = detailsInDialog,
            onDismiss = { detailsEpisode = null },
            onPlay = {
                detailsEpisode = null
                onEpisodeClick(episode)
            },
            channelId = episode.author?.id?.takeIf { onChannelClick != null },
            onChannelClick = { id ->
                detailsEpisode = null
                onChannelClick?.invoke(id)
            },
        )
    }

    val headerActions =
        remember(page != null, searchOpen) {
            if (page == null) {
                emptyList()
            } else {
                listOf(
                    RhythmHeaderAction(
                        onClick = {
                            if (searchOpen) closeSearch() else searchOpen = true
                        },
                        contentDescription = null,
                        icon = if (searchOpen) MetrolistIcons.Default.Clear else MetrolistIcons.Default.Search,
                    ),
                    RhythmHeaderAction(
                        onClick = onPodcastMenuClick,
                        contentDescription = null,
                        icon = MetrolistIcons.Default.MoreVert,
                    ),
                )
            }
        }

    RhythmCollapsibleHeaderScreen(
        title = page?.podcast?.title ?: stringResource(Res.string.podcast),
        showBackButton = onBackClick != null,
        onBackClick = { onBackClick?.invoke() },
        headerActions = headerActions,
        containerColor = MaterialTheme.colorScheme.background,
        modifier = modifier,
    ) { bodyModifier ->
        Box(modifier = bodyModifier) {
            when {
                page == null && isLoading -> {
                    RhythmPodcastLoadingState(modifier = Modifier.fillMaxSize().padding(16.dp))
                }

                page == null && error != null -> {
                    Column(
                        modifier = Modifier.fillMaxSize().padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically),
                    ) {
                        Text(error, color = MaterialTheme.colorScheme.error, textAlign = TextAlign.Center)
                        Button(onClick = onRetry, shapes = ButtonDefaults.shapes()) {
                            Text(stringResource(Res.string.retry))
                        }
                    }
                }

                page != null -> {
                    LazyColumn(
                        state = listState,
                        contentPadding =
                            PaddingValues(
                                top = 12.dp,
                                bottom = contentPadding.calculateBottomPadding() + 24.dp,
                            ),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.fillMaxSize(),
                    ) {
                        item(key = "podcast_hero") {
                            RhythmPodcastHero(
                                page = page,
                                isSaving = isSaving,
                                onPlay = onPlay,
                                onToggleSaved = onToggleSaved,
                                onMenuClick = onPodcastMenuClick,
                                onChannelClick = onChannelClick,
                            )
                        }

                        if (searchOpen || searchQuery.isNotBlank()) {
                            item(key = "podcast_search") {
                                RhythmSearchPillBar(
                                    query = searchQuery,
                                    onQueryChange = { searchQuery = it },
                                    placeholder = stringResource(Res.string.search_episodes),
                                    trailingActionIcon = MetrolistIcons.Default.Close,
                                    trailingActionDescription = stringResource(Res.string.close),
                                    onTrailingActionClick = closeSearch,
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
                                )
                            }
                        }

                        if (episodes.isEmpty() && !isLoading) {
                            item(key = "podcast_no_results") {
                                Box(Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                                    Text(
                                        text = stringResource(Res.string.search_no_results),
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                        } else {
                            itemsIndexed(
                                items = episodes,
                                key = { index, ep -> "podcast_ep_${ep.id}_$index" },
                            ) { index, episode ->
                                Box(Modifier.padding(horizontal = 16.dp)) {
                                    RhythmPodcastEpisodeRow(
                                        episode = episode,
                                        indexInGroup = index,
                                        groupSize = episodes.size,
                                        isActive = episode.id == currentEpisodeId,
                                        isPlaying = isPlaying && episode.id == currentEpisodeId,
                                        onClick = { onEpisodeClick(episode) },
                                        onToggleSaved = { onToggleEpisodeSaved(episode) },
                                        onPlayNext = { onPlayNext(episode) },
                                        onAddToQueue = { onAddToQueue(episode) },
                                        onDownload = onDownload?.let { dl -> { dl(episode) } },
                                        onShare = { onShare(episode) },
                                        onShowDetails = { detailsEpisode = episode },
                                    )
                                }
                            }
                        }

                        if (error != null) {
                            item(key = "podcast_load_error") {
                                Column(
                                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Text(error, color = MaterialTheme.colorScheme.error)
                                    Button(onClick = onRetry, enabled = !isLoading, shapes = ButtonDefaults.shapes()) {
                                        Text(stringResource(Res.string.retry))
                                    }
                                }
                            }
                        } else if (page.continuation != null && onLoadMore != null) {
                            item(key = "podcast_load_more") {
                                Box(Modifier.fillMaxWidth().padding(16.dp), contentAlignment = Alignment.Center) {
                                    if (isLoading) ContainedLoadingIndicator()
                                }
                            }
                        }
                    }

                    if (episodes.size > 10) {
                        ExpressiveScrollBar(
                            listState = listState,
                            modifier =
                                Modifier
                                    .align(Alignment.CenterEnd)
                                    .padding(bottom = contentPadding.calculateBottomPadding() + 8.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun RhythmPodcastHero(
    page: PodcastPage,
    isSaving: Boolean,
    onPlay: () -> Unit,
    onToggleSaved: () -> Unit,
    onMenuClick: () -> Unit,
    onChannelClick: ((String) -> Unit)?,
) {
    val background = MaterialTheme.colorScheme.background
    val artworkShape = rememberRhythmExpressiveShapeFor(ExpressiveShapeTarget.ALBUM_ART, RoundedCornerShape(22.dp))
    Box(modifier = Modifier.fillMaxWidth()) {
        if (!page.podcast.thumbnail.isNullOrBlank()) {
            BlurredArtworkBackground(
                url = page.podcast.thumbnail,
                modifier = Modifier.matchParentSize().graphicsLayer(alpha = 0.24f),
                blurRadiusPx = with(LocalDensity.current) { 52.dp.toPx() },
                crossfade = true,
            )
            Box(
                modifier =
                    Modifier
                        .matchParentSize()
                        .background(
                            Brush.verticalGradient(
                                colors =
                                    listOf(
                                        background.copy(alpha = 0.25f),
                                        background.copy(alpha = 0.85f),
                                        background,
                                    ),
                            ),
                        ),
            )
        }

        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    shape = artworkShape,
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    shadowElevation = safeRhythmShadowElevation(artworkShape, 3.dp),
                    border =
                        if (isNonConvexRhythmOutline(artworkShape)) {
                            BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))
                        } else {
                            null
                        },
                    modifier = Modifier.size(104.dp).clip(artworkShape),
                ) {
                    AsyncImage(
                        url = page.podcast.thumbnail,
                        contentDescription = page.podcast.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(
                        text = page.podcast.title,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis,
                    )
                    page.podcast.author?.let { author ->
                        val channelId =
                            (
                                page.podcast.channelId
                                    ?: page.episodes.firstNotNullOfOrNull { e -> e.author?.id?.takeIf { it.startsWith("UC") } }
                            )?.takeIf { onChannelClick != null }
                        Text(
                            text = author,
                            style = MaterialTheme.typography.labelLarge,
                            color =
                                if (channelId !=
                                    null
                                ) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                },
                            modifier = if (channelId != null) Modifier.clickable { onChannelClick?.invoke(channelId) } else Modifier,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    page.podcast.episodeCount?.takeIf(String::isNotBlank)?.let { count ->
                        Text(
                            text = count,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }

            page.description?.takeIf(String::isNotBlank)?.let { description ->
                ExpandableText(
                    text = description,
                    collapsedMaxLines = 3,
                    showMoreText = stringResource(Res.string.show_more),
                    showLessText = stringResource(Res.string.show_less),
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                val saveLabel = stringResource(if (page.saved) Res.string.saved else Res.string.save)
                RhythmGroupedButton(
                    modifier = Modifier.weight(1f),
                    size = RhythmButtonSize.Medium,
                    isFillMaxWidth = true,
                ) {
                    RhythmButtonWeighted(
                        onClick = onPlay,
                        text = stringResource(Res.string.play_latest),
                        icon = MetrolistIcons.Rounded.PlayArrow,
                        type = RhythmButtonType.Filled,
                        enabled = page.episodes.any { !it.isUnavailable },
                        weight = 1.15f,
                    )
                    RhythmButtonWeighted(
                        onClick = onToggleSaved,
                        text = if (isSaving) stringResource(Res.string.loading) else saveLabel,
                        icon = if (page.saved) MetrolistIcons.Default.Check else MetrolistIcons.Filled.Add,
                        type = if (page.saved) RhythmButtonType.Filled else RhythmButtonType.Tonal,
                        enabled = !isSaving,
                        weight = 0.95f,
                    )
                }

                FilledTonalIconButton(
                    onClick = onMenuClick,
                    shapes = IconButtonDefaults.shapes(),
                    modifier = Modifier.size(46.dp).navigationPopupSource(),
                ) {
                    Icon(
                        imageVector = MetrolistIcons.Default.MoreVert,
                        contentDescription = stringResource(Res.string.podcast_actions),
                    )
                }
            }
        }
    }
}

@Composable
private fun RhythmPodcastEpisodeRow(
    episode: EpisodeItem,
    indexInGroup: Int,
    groupSize: Int,
    isActive: Boolean,
    isPlaying: Boolean,
    onClick: () -> Unit,
    onToggleSaved: () -> Unit,
    onPlayNext: () -> Unit,
    onAddToQueue: () -> Unit,
    onDownload: (() -> Unit)?,
    onShare: () -> Unit,
    onShowDetails: () -> Unit,
) {
    var showMenu by remember { mutableStateOf(false) }
    val shape =
        if (groupSize > 1) {
            rhythmGroupRowShape(index = indexInGroup, totalCount = groupSize)
        } else {
            RhythmExpressiveShapeTokens.Medium
        }
    val progress = episodeProgressFraction(episode.id, episode.duration, episode.playbackProgressPercent)
    val primaryTint =
        when {
            progress == null -> 0f
            progress >= 1f -> 0.18f
            else -> 0.09f
        }
    val containerColor =
        if (isActive) {
            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
        } else {
            lerp(MaterialTheme.colorScheme.surfaceContainerHigh, MaterialTheme.colorScheme.primary, primaryTint)
        }
    val thumbShape = RoundedCornerShape(14.dp)

    Surface(
        shape = shape,
        color = containerColor,
        modifier =
            Modifier
                .fillMaxWidth()
                .alpha(if (episode.isUnavailable) 0.45f else 1f)
                .clip(shape)
                .combinedClickable(
                    enabled = !episode.isUnavailable,
                    onClick = onClick,
                    onLongClick = { showMenu = true },
                    onLongClickLabel = stringResource(Res.string.episode_actions),
                ),
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(start = 12.dp, top = 10.dp, end = 6.dp, bottom = 10.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Box(modifier = Modifier.size(64.dp), contentAlignment = Alignment.Center) {
                    AsyncImage(
                        url = episode.thumbnail,
                        contentDescription = episode.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize().clip(thumbShape),
                    )
                    if (isActive) {
                        Box(
                            modifier =
                                Modifier
                                    .fillMaxSize()
                                    .clip(thumbShape)
                                    .background(MaterialTheme.colorScheme.scrim.copy(alpha = 0.45f)),
                            contentAlignment = Alignment.Center,
                        ) {
                            PlayingEqIcon(
                                isPlaying = isPlaying,
                                color = Color.White,
                                modifier = Modifier.size(22.dp),
                            )
                        }
                    }
                }

                Column(
                    modifier = Modifier.weight(1f).clickable(onClick = onShowDetails),
                    verticalArrangement = Arrangement.spacedBy(3.dp),
                ) {
                    Text(
                        text = episode.title,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = if (isActive) FontWeight.Bold else FontWeight.SemiBold,
                        color = if (isActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    val stats = rhythmEpisodeStats(episode)
                    if (stats.isNotBlank()) {
                        Text(
                            text = stats,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }

                Box {
                    IconButton(
                        onClick = { showMenu = true },
                        shapes = IconButtonDefaults.shapes(),
                        modifier = Modifier.navigationPopupSource(),
                    ) {
                        Icon(
                            imageVector = MetrolistIcons.Default.MoreVert,
                            contentDescription = stringResource(Res.string.episode_actions),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    val menuContent: @Composable ColumnScope.() -> Unit = {
                        val menuCount = if (onDownload == null) 4 else 5
                        DropdownMenuGroup(shapes = MenuDefaults.groupShape(0, 1)) {
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        stringResource(
                                            if (episode.saved) Res.string.remove_from_saved_episodes else Res.string.save_episode,
                                        ),
                                    )
                                },
                                shape = groupedMenuItemShapes(0, menuCount).shape,
                                onClick = {
                                    showMenu = false
                                    onToggleSaved()
                                },
                            )
                            DropdownMenuItem(
                                text = { Text(stringResource(Res.string.play_next)) },
                                enabled = !episode.isUnavailable,
                                shape = groupedMenuItemShapes(1, menuCount).shape,
                                onClick = {
                                    showMenu = false
                                    onPlayNext()
                                },
                            )
                            DropdownMenuItem(
                                text = { Text(stringResource(Res.string.add_to_queue)) },
                                enabled = !episode.isUnavailable,
                                shape = groupedMenuItemShapes(2, menuCount).shape,
                                onClick = {
                                    showMenu = false
                                    onAddToQueue()
                                },
                            )
                            if (onDownload != null) {
                                DropdownMenuItem(
                                    text = { Text(stringResource(Res.string.action_download)) },
                                    enabled = !episode.isUnavailable,
                                    shape = groupedMenuItemShapes(3, menuCount).shape,
                                    onClick = {
                                        showMenu = false
                                        onDownload()
                                    },
                                )
                            }
                            DropdownMenuItem(
                                text = { Text(stringResource(Res.string.share)) },
                                shape = groupedMenuItemShapes(menuCount - 1, menuCount).shape,
                                onClick = {
                                    showMenu = false
                                    onShare()
                                },
                            )
                        }
                    }
                    DropdownMenuPopup(
                        expanded = showMenu,
                        onDismissRequest = { showMenu = false },
                        content = menuContent,
                    )
                }
            }

            episode.description?.takeIf(String::isNotBlank)?.let { desc ->
                Spacer(Modifier.height(6.dp))
                Text(
                    text = desc,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(end = 8.dp),
                )
            }

            Spacer(Modifier.height(4.dp))
            EpisodePlayedIndicator(
                episodeId = episode.id,
                durationSeconds = episode.duration,
                serverProgressPercent = episode.playbackProgressPercent,
                modifier = Modifier.padding(end = 8.dp),
            )
        }
    }
}

@Composable
private fun RhythmEpisodeDetailsSheet(
    episode: EpisodeItem,
    asDialog: Boolean,
    onDismiss: () -> Unit,
    onPlay: () -> Unit,
    channelId: String?,
    onChannelClick: (String) -> Unit,
) {
    val body: @Composable (Modifier) -> Unit = { bodyModifier ->
        Column(bodyModifier, verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Box(
                modifier = Modifier.fillMaxWidth().aspectRatio(16f / 9f).clip(RhythmExpressiveShapeTokens.Large),
                contentAlignment = Alignment.Center,
            ) {
                AsyncImage(
                    url = episode.thumbnail,
                    contentDescription = episode.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
                FilledIconButton(
                    onClick = onPlay,
                    enabled = !episode.isUnavailable,
                    modifier = Modifier.size(56.dp),
                    shapes = IconButtonDefaults.shapes(),
                ) {
                    Icon(MetrolistIcons.Rounded.PlayArrow, stringResource(Res.string.play), Modifier.size(30.dp))
                }
            }
            Text(episode.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            episode.author?.name?.let { author ->
                Text(
                    text = author,
                    style = MaterialTheme.typography.labelLarge,
                    color = if (channelId != null) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = if (channelId != null) Modifier.clickable { onChannelClick(channelId) } else Modifier,
                )
            }
            rhythmEpisodeStats(episode).takeIf(String::isNotBlank)?.let { stats ->
                Text(stats, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            HorizontalDivider()
            val description = episode.description?.let(::cleanPodcastDescription)?.takeIf(String::isNotBlank)
            Column(Modifier.weight(1f, fill = false).verticalScroll(rememberScrollState())) {
                if (description != null) {
                    ExpandableText(
                        text = description,
                        collapsedMaxLines = Int.MAX_VALUE,
                        showMoreText = "",
                        showLessText = "",
                    )
                } else {
                    Text(
                        text = stringResource(Res.string.no_episode_description),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }

    if (asDialog) {
        AlertDialog(
            onDismissRequest = onDismiss,
            shape = RhythmExpressiveShapeTokens.ExtraLarge,
            text = { body(Modifier.width(420.dp)) },
            confirmButton = {
                TextButton(onClick = onDismiss, shapes = ButtonDefaults.shapes()) {
                    Text(stringResource(Res.string.close))
                }
            },
        )
    } else {
        AdaptiveModalBottomSheet(onDismissRequest = onDismiss) {
            body(Modifier.fillMaxWidth().padding(start = 20.dp, end = 20.dp, bottom = 20.dp).navigationBarsPadding())
        }
    }
}

@Composable
private fun rhythmEpisodeStats(episode: EpisodeItem): String =
    listOfNotNull(
        episode.subtitle
            ?: listOfNotNull(episode.viewCountText, episode.publishDateText).joinToString(" • ").takeIf(String::isNotBlank),
        episode.durationText ?: episode.duration?.let { formatPodcastDuration(it) },
    ).joinToString(" • ")

@Composable
private fun formatPodcastDuration(seconds: Long): String {
    val totalMinutes = (seconds / 60).toInt().coerceAtLeast(1)
    val hours = totalMinutes / 60
    val minutes = totalMinutes % 60
    return if (hours > 0) {
        val parts =
            listOfNotNull(
                pluralStringResource(Res.plurals.episode_duration_hours, hours, hours),
                minutes.takeIf { it > 0 }?.let { pluralStringResource(Res.plurals.episode_duration_minutes, it, it) },
            )
        parts.joinToString(" ")
    } else {
        pluralStringResource(Res.plurals.episode_duration_minutes, totalMinutes, totalMinutes)
    }
}

private fun cleanPodcastDescription(text: String): String =
    text
        .lines()
        .filterNot { line -> line.trim().let { it.length > 3 && it.all { c -> c in "=-_*~" } } }
        .joinToString("\n")
        .replace(Regex("\n{3,}"), "\n\n")
        .trim()

@Composable
private fun RhythmPodcastLoadingState(modifier: Modifier = Modifier) {
    val loadingText = stringResource(Res.string.loading)
    val placeholderColor = MaterialTheme.colorScheme.surfaceContainerHigh
    Column(
        modifier = modifier.semantics { contentDescription = loadingText }.loadingShimmer(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Spacer(Modifier.size(104.dp).clip(RoundedCornerShape(22.dp)).background(placeholderColor))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Spacer(
                    Modifier
                        .fillMaxWidth(0.85f)
                        .height(24.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(placeholderColor),
                )
                Spacer(
                    Modifier
                        .fillMaxWidth(0.55f)
                        .height(16.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(placeholderColor),
                )
            }
        }
        Spacer(
            Modifier
                .fillMaxWidth()
                .height(48.dp)
                .clip(CircleShape)
                .background(placeholderColor),
        )
        repeat(5) { idx ->
            Spacer(
                Modifier
                    .fillMaxWidth()
                    .height(86.dp)
                    .clip(rhythmGroupRowShape(idx, 5))
                    .background(placeholderColor),
            )
        }
    }
}

// ---------------------------------------------------------------------------
// Browse & Home Section Screen
// ---------------------------------------------------------------------------

/**
 * Rhythm-styled browse / home-section screen featuring collapsible header, expressive
 * category pills, grouped song rows, and responsive media grids.
 */
@Composable
fun RhythmBrowseScreen(
    page: BrowsePageData,
    isLoading: Boolean,
    isLoadingMore: Boolean,
    onBackClick: (() -> Unit)?,
    onItemClick: (YTItem, List<SongItem>) -> Unit,
    onItemLongClick: ((YTItem) -> Unit)?,
    onLoadMore: () -> Unit,
    modifier: Modifier = Modifier,
    title: String? = page.title,
    hasMore: Boolean = page.continuation != null || page.sections.any { it.continuation != null },
    contentPadding: PaddingValues = PaddingValues(0.dp),
    error: String? = null,
    onRetry: () -> Unit = {},
    loadMoreError: String? = null,
    onLoadMoreRetry: () -> Unit = onLoadMore,
    browseId: String? = null,
    sectionPage: Boolean = false,
    currentSongId: State<String?> = remember { mutableStateOf(null) },
    isPlaying: State<Boolean> = remember { mutableStateOf(false) },
    onArtistClick: ((String) -> Unit)? = null,
    onAlbumClick: ((String) -> Unit)? = null,
    onAlbumPlay: ((AlbumItem) -> Unit)? = null,
    isItemEnabled: (YTItem) -> Boolean = { true },
    headerContent: (@Composable () -> Unit)? = null,
    songContainer: @Composable (SongItem, @Composable () -> Unit) -> Unit = { _, content -> content() },
) {
    val layoutDirection = LocalLayoutDirection.current
    val isTv = LocalIsTv.current
    val contentFocusRequester = remember { FocusRequester() }
    val contentFocus = if (isTv) Modifier.focusRequester(contentFocusRequester).focusGroup() else Modifier
    val fitCategories = isDesktop || isTv
    val categoriesOnly =
        page.sections.any { it.items.isNotEmpty() } && page.sections.all { section -> section.items.all { it is BrowseItem } }
    val headerTitle = title.orEmpty().ifBlank { stringResource(Res.string.browse) }

    RhythmCollapsibleHeaderScreen(
        title = headerTitle,
        showBackButton = onBackClick != null,
        onBackClick = { onBackClick?.invoke() },
        containerColor = MaterialTheme.colorScheme.background,
        modifier = modifier,
    ) { bodyModifier ->
        when {
            error != null && page.sections.isEmpty() -> {
                Column(
                    modifier = bodyModifier.padding(contentPadding).padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically),
                ) {
                    Text(error, color = MaterialTheme.colorScheme.error, textAlign = TextAlign.Center)
                    Button(onClick = onRetry, shapes = ButtonDefaults.shapes()) {
                        Text(stringResource(Res.string.retry))
                    }
                }
            }

            isLoading && page.sections.isEmpty() -> {
                LazyVerticalGrid(
                    columns = if (sectionPage) SectionGridCells else currentGridCells(),
                    modifier = bodyModifier,
                    contentPadding =
                        PaddingValues(
                            start = contentPadding.calculateLeftPadding(layoutDirection) + 16.dp,
                            top = 12.dp,
                            end = contentPadding.calculateRightPadding(layoutDirection) + 16.dp,
                            bottom = contentPadding.calculateBottomPadding() + 16.dp,
                        ),
                    horizontalArrangement = Arrangement.spacedBy(GridTileSpacing),
                    verticalArrangement = Arrangement.spacedBy(GridRowSpacing),
                ) {
                    if (browseId?.startsWith("FEmusic_moods") == true) {
                        items(18, span = { GridItemSpan(maxLineSpan) }) {
                            RhythmShimmerBox(Modifier.fillMaxWidth().height(54.dp), RhythmExpressiveShapeTokens.Medium)
                        }
                    } else {
                        repeat(3) {
                            item(span = { GridItemSpan(maxLineSpan) }) {
                                RhythmShimmerBox(Modifier.padding(vertical = 8.dp).fillMaxWidth(0.55f).height(26.dp))
                            }
                            items(9) {
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    RhythmShimmerBox(
                                        Modifier.fillMaxWidth().aspectRatio(1f),
                                        RhythmExpressiveShapeTokens.Medium,
                                    )
                                    RhythmShimmerBox(Modifier.fillMaxWidth(0.8f).height(16.dp))
                                }
                            }
                        }
                    }
                }
            }

            page.sections.all { it.items.isEmpty() } && !hasMore && !isLoadingMore -> {
                Box(bodyModifier.padding(contentPadding).then(contentFocus), contentAlignment = Alignment.Center) {
                    Text(stringResource(Res.string.nothing_to_show), color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }

            else -> {
                BoxWithConstraints(bodyModifier) {
                    val categoryInset = if (categoriesOnly) 18.dp else 34.dp
                    val categoryWidth =
                        maxWidth - contentPadding.calculateLeftPadding(layoutDirection) -
                            contentPadding.calculateRightPadding(layoutDirection) -
                            categoryInset * 2
                    val categoryColumns =
                        if (fitCategories) ((categoryWidth + GridTileSpacing) / (240.dp + GridTileSpacing)).toInt().coerceAtLeast(1) else 2
                    val gridState = rememberLazyGridState()

                    DragScrollableGrid(
                        state = gridState,
                        columns = if (sectionPage) SectionGridCells else currentGridCells(),
                        modifier =
                            Modifier
                                .fillMaxSize()
                                .padding(horizontal = if (categoriesOnly) 12.dp else 0.dp)
                                .desktopArrowScroll(gridState)
                                .then(contentFocus),
                        contentPadding =
                            PaddingValues(
                                start = contentPadding.calculateLeftPadding(layoutDirection) + 16.dp,
                                top = 12.dp,
                                end = contentPadding.calculateRightPadding(layoutDirection) + 16.dp,
                                bottom = contentPadding.calculateBottomPadding() + 20.dp,
                            ),
                        horizontalArrangement = Arrangement.spacedBy(GridTileSpacing),
                        verticalArrangement = Arrangement.spacedBy(if (categoriesOnly) 6.dp else GridRowSpacing),
                    ) {
                        if (headerContent != null) {
                            item(key = "section_actions", span = { GridItemSpan(maxLineSpan) }) {
                                headerContent()
                            }
                        }

                        page.sections.forEachIndexed { sectionIndex, section ->
                            if (section.items.isEmpty()) return@forEachIndexed
                            val songs = section.items.toPlayableBrowseSongs()
                            if (section.items.all { it is BrowseItem }) {
                                item(key = "browse_sec_${sectionIndex}_title", span = { GridItemSpan(maxLineSpan) }) {
                                    Text(
                                        text = section.title,
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onBackground,
                                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 10.dp),
                                    )
                                }
                                val categoryRows = section.items.chunked(categoryColumns)
                                itemsIndexed(
                                    items = categoryRows,
                                    key = { _, items -> "browse_cat_${sectionIndex}_${canonicalHomeItemId(items.first())}" },
                                    span = { _, _ -> GridItemSpan(maxLineSpan) },
                                    contentType = { _, _ -> "category_row" },
                                ) { row, items ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth().padding(bottom = 3.dp),
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    ) {
                                        items.forEachIndexed { column, item ->
                                            val lastRow = row == categoryRows.lastIndex
                                            GenreCard(
                                                title = item.title,
                                                onClick = { onItemClick(item, songs) },
                                                shape =
                                                    RoundedCornerShape(
                                                        topStart = if (row == 0 && column == 0) 18.dp else 6.dp,
                                                        topEnd = if (row == 0 && column == items.lastIndex) 18.dp else 6.dp,
                                                        bottomStart = if (lastRow && column == 0) 18.dp else 6.dp,
                                                        bottomEnd = if (lastRow && column == items.lastIndex) 18.dp else 6.dp,
                                                    ),
                                                modifier = Modifier.weight(1f),
                                            )
                                        }
                                        val emptyCols = categoryColumns - items.size
                                        if (!isDesktop && emptyCols > 0) Spacer(Modifier.weight(emptyCols.toFloat()))
                                    }
                                }
                            } else {
                                if (section.title.isNotBlank() && (page.sections.size > 1 || page.title.isNullOrBlank())) {
                                    item(key = "browse_sec_${sectionIndex}_title", span = { GridItemSpan(maxLineSpan) }) {
                                        SectionTitle(
                                            title = section.title,
                                            modifier = Modifier.padding(top = 12.dp, bottom = 4.dp),
                                        )
                                    }
                                }
                                val layout = section.items.homeSectionLayout()
                                val isList =
                                    if (sectionPage) {
                                        layout == HomeSectionLayout.LIST
                                    } else {
                                        section.isListStyle || section.items.all { it is SongItem || it is EpisodeItem }
                                    }
                                val isVideo = sectionPage && layout == HomeSectionLayout.VIDEOS
                                itemsIndexed(
                                    items = section.items,
                                    key = { index, item -> "browse_item_${sectionIndex}_${item.id}_$index" },
                                    span = { _, _ -> GridItemSpan(if (isList || isVideo) maxLineSpan else 1) },
                                    contentType = { _, item -> item::class },
                                ) { index, item ->
                                    val isCurrent = item.id == currentSongId.value
                                    val itemPlaying = isCurrent && isPlaying.value
                                    val enabled = !item.isUnavailable && isItemEnabled(item)
                                    val menuClick = onItemLongClick?.let { handler -> { handler(item) } }
                                    if (isList) {
                                        val rowContent: @Composable () -> Unit = {
                                            RhythmBrowseListItem(
                                                item = item,
                                                isCurrent = isCurrent,
                                                isPlaying = itemPlaying,
                                                enabled = enabled,
                                                indexInGroup = index,
                                                groupSize = section.items.size,
                                                onClick = { onItemClick(item, songs) },
                                                onLongClick = menuClick,
                                            )
                                        }
                                        if (item is SongItem && enabled) songContainer(item, rowContent) else rowContent()
                                    } else {
                                        RhythmMediaGridCard(
                                            item = item,
                                            isCurrent = isCurrent,
                                            isPlaying = itemPlaying,
                                            enabled = enabled,
                                            subtitleOverride = rhythmMediaSubtitle(item),
                                            aspectRatio = if (isVideo) 16f / 9f else null,
                                            onClick = {
                                                if (item is AlbumItem && onAlbumClick != null && onAlbumPlay == null) {
                                                    CollectionPreviews.record(item)
                                                    onAlbumClick(item.id)
                                                } else if (item is SongItem && item.artists.singleOrNull()?.id != null && !enabled &&
                                                    onArtistClick != null
                                                ) {
                                                    item.artists
                                                        .first()
                                                        .id
                                                        ?.let(onArtistClick)
                                                } else {
                                                    onItemClick(item, songs)
                                                }
                                            },
                                            onLongClick = menuClick,
                                            modifier = Modifier.fillMaxWidth().tvFocusHighlight(),
                                        )
                                    }
                                }
                            }
                        }

                        if (hasMore || isLoadingMore) {
                            item(key = "browse_pagination", span = { GridItemSpan(maxLineSpan) }) {
                                if (!isLoadingMore && loadMoreError != null) {
                                    Column(
                                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        Text(loadMoreError, color = MaterialTheme.colorScheme.error)
                                        Button(onClick = onLoadMoreRetry, shapes = ButtonDefaults.shapes()) {
                                            Text(stringResource(Res.string.retry))
                                        }
                                    }
                                } else {
                                    LaunchedEffect(page.continuation, page.sections.size) { onLoadMore() }
                                    Box(Modifier.fillMaxWidth().padding(16.dp), contentAlignment = Alignment.Center) {
                                        if (isLoadingMore) ContainedLoadingIndicator()
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RhythmShimmerBox(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(6.dp),
) {
    Spacer(modifier = modifier.clip(shape).background(MaterialTheme.colorScheme.surfaceContainerHigh).loadingShimmer())
}

@Composable
private fun RhythmBrowseListItem(
    item: YTItem,
    isCurrent: Boolean,
    isPlaying: Boolean,
    enabled: Boolean,
    indexInGroup: Int,
    groupSize: Int,
    onClick: () -> Unit,
    onLongClick: (() -> Unit)?,
) {
    if (item is SongItem) {
        RhythmSongRow(
            song = item,
            isCurrent = isCurrent,
            isPlaying = isPlaying,
            enabled = enabled,
            showArtwork = true,
            indexInGroup = indexInGroup,
            groupSize = groupSize,
            onClick = onClick,
            onLongClick = onLongClick,
            trailingContent = {
                onLongClick?.let { menu ->
                    IconButton(onClick = menu, shapes = IconButtonDefaults.shapes(), modifier = Modifier.navigationPopupSource()) {
                        Icon(
                            MetrolistIcons.Default.MoreVert,
                            contentDescription = stringResource(Res.string.more_options),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            },
        )
    } else {
        val rowShape =
            if (groupSize > 1) rhythmGroupRowShape(indexInGroup, groupSize) else RhythmExpressiveShapeTokens.Medium
        Surface(
            shape = rowShape,
            color =
                if (isCurrent) {
                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                } else {
                    MaterialTheme.colorScheme.surfaceContainerHigh
                },
            modifier =
                Modifier
                    .fillMaxWidth()
                    .alpha(if (enabled) 1f else 0.45f)
                    .clip(rowShape)
                    .combinedClickable(
                        enabled = enabled,
                        onClick = onClick,
                        onLongClick = onLongClick,
                        onLongClickLabel = stringResource(Res.string.more_options),
                    ),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                AsyncImage(
                    url = item.thumbnail,
                    contentDescription = item.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.size(52.dp).clip(RoundedCornerShape(12.dp)),
                )
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = item.title,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.SemiBold,
                        color = if (isCurrent) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    rhythmMediaSubtitle(item)?.let { sub ->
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
                onLongClick?.let { menu ->
                    IconButton(onClick = menu, shapes = IconButtonDefaults.shapes(), modifier = Modifier.navigationPopupSource()) {
                        Icon(
                            MetrolistIcons.Default.MoreVert,
                            contentDescription = stringResource(Res.string.more_options),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
    }
}

private fun List<YTItem>.toPlayableBrowseSongs(): List<SongItem> =
    mapNotNull { item ->
        when (item) {
            is SongItem -> item
            is EpisodeItem -> item.toSongItem()
            else -> null
        }
    }

// ---------------------------------------------------------------------------
// History Screen
// ---------------------------------------------------------------------------

/**
 * Rhythm-styled listening history screen with date buckets, inline search & sort pills,
 * multi-select delete controls, edit/delete dialogs, and expressive scroll bar.
 */
@Composable
fun RhythmHistoryScreen(
    entries: List<HistoryEntryUi>,
    displayedEntries: List<HistoryEntryUi>,
    query: String,
    sortMode: HistorySortMode,
    sortDirection: SortDirection,
    onSortDirectionChange: (SortDirection) -> Unit,
    selectedIds: Set<String>,
    isLoading: Boolean,
    isDeleting: Boolean,
    error: String?,
    canDeleteRemote: Boolean,
    onQueryChange: (String) -> Unit,
    onSortChange: (HistorySortMode) -> Unit,
    onRefresh: () -> Unit,
    onPlay: (HistoryEntryUi) -> Unit,
    onToggleSelection: (String) -> Unit,
    onSelectAll: (Set<String>) -> Unit,
    onUpdate: (HistoryEntryUi, String, String, String?) -> Unit,
    onDelete: (HistoryEntryUi, Boolean) -> Unit,
    onDeleteSelected: (Set<String>, Boolean) -> Unit,
    formatMonth: (Long) -> String,
    modifier: Modifier = Modifier,
    onNavigateBack: (() -> Unit)? = null,
    contentPadding: PaddingValues = PaddingValues(0.dp),
    selectionBottomPadding: Dp = contentPadding.calculateBottomPadding(),
    canRefresh: Boolean = true,
    onSongMenu: ((HistoryEntryUi) -> Unit)? = null,
    showInlineEntryMenu: Boolean = true,
    onLoadMore: (() -> Unit)? = null,
    headerActions: @Composable () -> Unit = {},
    selectedHasRemoteEntries: Boolean = entries.any { it.id in selectedIds && !it.remoteFeedbackToken.isNullOrBlank() },
) {
    var editingEntry by remember { mutableStateOf<HistoryEntryUi?>(null) }
    var deletingEntry by remember { mutableStateOf<HistoryEntryUi?>(null) }
    var showBulkDelete by remember { mutableStateOf(false) }
    var showSelectionMenu by remember { mutableStateOf(false) }
    var isSelectMode by remember { mutableStateOf(false) }
    var bulkDeletionRequested by remember { mutableStateOf(false) }
    var nowMs by remember { mutableLongStateOf(Clock.System.now().toEpochMilliseconds()) }
    val visibility = LocalVisualWorkActive.current
    val displayedIds = remember(displayedEntries) { displayedEntries.mapTo(mutableSetOf()) { it.id } }
    val showFullScreenState = entries.isEmpty() && query.isEmpty()

    LaunchedEffect(bulkDeletionRequested, isDeleting, selectedIds, error) {
        if (bulkDeletionRequested && !isDeleting) {
            if (selectedIds.isEmpty()) {
                isSelectMode = false
                bulkDeletionRequested = false
            } else if (error != null) {
                bulkDeletionRequested = false
            }
        }
    }

    LaunchedEffect(visibility) {
        visibility.collectLatest { shown ->
            if (!shown) return@collectLatest
            nowMs = Clock.System.now().toEpochMilliseconds()
            while (true) {
                delay(30_000)
                nowMs = Clock.System.now().toEpochMilliseconds()
            }
        }
    }

    val bucketLabels =
        mapOf(
            HistoryDateBucket.TODAY to stringResource(Res.string.today),
            HistoryDateBucket.YESTERDAY to stringResource(Res.string.yesterday),
            HistoryDateBucket.THIS_WEEK to stringResource(Res.string.this_week),
            HistoryDateBucket.LAST_WEEK to stringResource(Res.string.last_week),
        )
    val timeZone = TimeZone.currentSystemDefault()
    val day = Instant.fromEpochMilliseconds(nowMs).toLocalDateTime(timeZone).date
    val grouped =
        remember(displayedEntries, sortMode, day, timeZone, bucketLabels, formatMonth, LocalLocale.current) {
            if (sortMode == HistorySortMode.DATE_LISTENED) {
                groupHistoryEntries(displayedEntries, nowMs, bucketLabels, formatMonth, timeZone)
            } else {
                linkedMapOf("" to displayedEntries)
            }
        }

    NavigationBackHandler(enabled = isSelectMode) {
        isSelectMode = false
        onSelectAll(emptySet())
    }

    val sortLabels =
        mapOf(
            HistorySortMode.DATE_LISTENED to stringResource(Res.string.history_sort_date_listened),
            HistorySortMode.TITLE to stringResource(Res.string.title),
            HistorySortMode.ARTIST to stringResource(Res.string.artist),
            HistorySortMode.PLAY_TIME to stringResource(Res.string.history_sort_listening_time),
        )

    val bodyContent: @Composable (Modifier) -> Unit = { bodyModifier ->
        val historyBody = @Composable {
            Column(modifier = Modifier.fillMaxSize()) {
                if (error != null && !showFullScreenState) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(error, color = MaterialTheme.colorScheme.error, modifier = Modifier.weight(1f))
                        TextButton(onClick = onRefresh, shapes = ButtonDefaults.shapes()) {
                            Text(stringResource(Res.string.retry))
                        }
                    }
                }

                when {
                    error != null && showFullScreenState -> {
                        Column(
                            modifier = Modifier.fillMaxSize().padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically),
                        ) {
                            Text(error, color = MaterialTheme.colorScheme.error, textAlign = TextAlign.Center)
                            Button(onClick = onRefresh, shapes = ButtonDefaults.shapes()) {
                                Text(stringResource(Res.string.retry))
                            }
                        }
                    }

                    isLoading && showFullScreenState -> {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            ContainedLoadingIndicator()
                        }
                    }

                    showFullScreenState -> {
                        RhythmEmptyHistoryState(
                            onRefresh = if (canRefresh) onRefresh else null,
                            modifier = Modifier.fillMaxSize().padding(contentPadding),
                        )
                    }

                    else -> {
                        BoxWithConstraints(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
                            val isWide = maxWidth.widthBreakpoint >= AdaptiveWidthBreakpoint.MEDIUM
                            val listState = rememberLazyListState()
                            val listModifier = if (isWide) Modifier.widthIn(max = 840.dp) else Modifier.fillMaxWidth()

                            Box(modifier = Modifier.fillMaxSize()) {
                                DragScrollableColumn(
                                    state = listState,
                                    modifier = listModifier.align(Alignment.TopCenter).desktopArrowScroll(listState),
                                    verticalArrangement = Arrangement.spacedBy(6.dp),
                                    contentPadding =
                                        PaddingValues(
                                            start = 16.dp,
                                            top = 12.dp,
                                            end = 16.dp,
                                            bottom =
                                                (if (isSelectMode) selectionBottomPadding else contentPadding.calculateBottomPadding()) +
                                                    24.dp,
                                        ),
                                ) {
                                    item(key = "history_search") {
                                        RhythmSearchPillBar(
                                            query = query,
                                            onQueryChange = onQueryChange,
                                            placeholder = stringResource(Res.string.search_history),
                                        )
                                    }

                                    item(key = "history_sort") {
                                        val dirAngle by animateFloatAsState(
                                            targetValue = if (sortDirection == SortDirection.ASCENDING) 180f else 0f,
                                            animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
                                            label = "historyDirAngle",
                                        )
                                        RhythmFilterPillRow(
                                            options = HistorySortMode.entries,
                                            selectedOption = sortMode,
                                            onSelectionChange = { next ->
                                                if (next != null) {
                                                    if (next == sortMode) {
                                                        onSortDirectionChange(
                                                            if (sortDirection == SortDirection.DESCENDING) {
                                                                SortDirection.ASCENDING
                                                            } else {
                                                                SortDirection.DESCENDING
                                                            },
                                                        )
                                                    } else {
                                                        onSortChange(next)
                                                    }
                                                }
                                            },
                                            label = { mode -> sortLabels.getValue(mode) },
                                            contentPadding = PaddingValues(horizontal = 0.dp, vertical = 4.dp),
                                            leadingContent = {
                                                RhythmPillChip(
                                                    label = "",
                                                    selected = true,
                                                    onClick = {
                                                        onSortDirectionChange(
                                                            if (sortDirection == SortDirection.DESCENDING) {
                                                                SortDirection.ASCENDING
                                                            } else {
                                                                SortDirection.DESCENDING
                                                            },
                                                        )
                                                    },
                                                    leadingIcon = MetrolistIcons.Outlined.KeyboardArrowDown,
                                                    modifier =
                                                        Modifier.graphicsLayer {
                                                            rotationZ = dirAngle
                                                        },
                                                )
                                            },
                                        )
                                    }

                                    if (displayedEntries.isEmpty()) {
                                        item(key = "history_no_results") {
                                            Box(
                                                modifier = Modifier.fillMaxWidth().padding(vertical = 40.dp),
                                                contentAlignment = Alignment.Center,
                                            ) {
                                                Text(
                                                    text = stringResource(Res.string.history_no_search_results),
                                                    style = MaterialTheme.typography.bodyLarge,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                )
                                            }
                                        }
                                    } else {
                                        grouped.forEach { (bucketTitle, bucketEntries) ->
                                            if (bucketTitle.isNotEmpty()) {
                                                item(key = "history_bucket_$bucketTitle") {
                                                    Text(
                                                        text = bucketTitle,
                                                        style = MaterialTheme.typography.titleMedium,
                                                        fontWeight = FontWeight.Bold,
                                                        color = MaterialTheme.colorScheme.onBackground,
                                                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 8.dp),
                                                    )
                                                }
                                            }
                                            itemsIndexed(
                                                items = bucketEntries,
                                                key = { _, entry -> "history_entry_${entry.id}" },
                                                contentType = { _, _ -> "history_entry" },
                                            ) { index, entry ->
                                                val song = remember(entry) { entry.toSongItem() }
                                                val isSelected = isSelectMode && entry.id in selectedIds
                                                val timeLabel =
                                                    historyEntryTimeText(entry, sortMode) {
                                                        rhythmHistoryRelativeTime(entry.playedAt, nowMs)
                                                    }
                                                val subtitle =
                                                    listOfNotNull(
                                                        entry.artists.takeIf(String::isNotBlank),
                                                        timeLabel,
                                                    ).joinToString(" • ")

                                                RhythmSongRow(
                                                    song = song,
                                                    isCurrent = false,
                                                    isPlaying = false,
                                                    showArtwork = true,
                                                    isSelected = isSelected,
                                                    subtitleOverride = subtitle.takeIf(String::isNotBlank),
                                                    indexInGroup = index,
                                                    groupSize = bucketEntries.size,
                                                    onClick = {
                                                        if (isSelectMode) {
                                                            onToggleSelection(entry.id)
                                                        } else {
                                                            onPlay(entry)
                                                        }
                                                    },
                                                    onLongClick = {
                                                        if (isSelectMode) {
                                                            onToggleSelection(entry.id)
                                                        } else {
                                                            isSelectMode = true
                                                            onToggleSelection(entry.id)
                                                        }
                                                    },
                                                    trailingContent = {
                                                        if (isSelectMode) {
                                                            Checkbox(
                                                                checked = isSelected,
                                                                onCheckedChange = { onToggleSelection(entry.id) },
                                                            )
                                                        } else if (onSongMenu != null || showInlineEntryMenu) {
                                                            var inlineExpanded by remember { mutableStateOf(false) }
                                                            Box {
                                                                IconButton(
                                                                    onClick = {
                                                                        if (onSongMenu != null) {
                                                                            onSongMenu(entry)
                                                                        } else {
                                                                            inlineExpanded = true
                                                                        }
                                                                    },
                                                                    shapes = IconButtonDefaults.shapes(),
                                                                    modifier = Modifier.navigationPopupSource(),
                                                                ) {
                                                                    Icon(
                                                                        MetrolistIcons.Default.MoreVert,
                                                                        contentDescription = stringResource(Res.string.more_options),
                                                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                                                    )
                                                                }
                                                                if (showInlineEntryMenu && onSongMenu == null) {
                                                                    DropdownMenuPopup(
                                                                        expanded = inlineExpanded,
                                                                        onDismissRequest = { inlineExpanded = false },
                                                                    ) {
                                                                        DropdownMenuGroup(shapes = MenuDefaults.groupShape(0, 1)) {
                                                                            DropdownMenuItem(
                                                                                text = { Text(stringResource(Res.string.edit)) },
                                                                                shape = groupedMenuItemShapes(0, 2).shape,
                                                                                onClick = {
                                                                                    inlineExpanded = false
                                                                                    editingEntry = entry
                                                                                },
                                                                            )
                                                                            DropdownMenuItem(
                                                                                text = { Text(stringResource(Res.string.delete)) },
                                                                                shape = groupedMenuItemShapes(1, 2).shape,
                                                                                onClick = {
                                                                                    inlineExpanded = false
                                                                                    deletingEntry = entry
                                                                                },
                                                                            )
                                                                        }
                                                                    }
                                                                }
                                                            }
                                                        }
                                                    },
                                                )
                                            }
                                        }
                                    }

                                    if (onLoadMore != null) {
                                        item(key = "history_load_more") {
                                            LaunchedEffect(displayedEntries.size) { onLoadMore() }
                                            Box(Modifier.fillMaxWidth().padding(16.dp), contentAlignment = Alignment.Center) {
                                                ContainedLoadingIndicator()
                                            }
                                        }
                                    }
                                }

                                if (displayedEntries.size > 12) {
                                    ExpressiveScrollBar(
                                        listState = listState,
                                        modifier =
                                            Modifier
                                                .align(Alignment.CenterEnd)
                                                .padding(bottom = contentPadding.calculateBottomPadding() + 8.dp),
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        if (isPullToRefreshSupported && canRefresh) {
            var userRefreshing by remember { mutableStateOf(false) }
            val isLoadingNow by rememberUpdatedState(isLoading)
            LaunchedEffect(userRefreshing) {
                if (!userRefreshing) return@LaunchedEffect
                withTimeoutOrNull(1_500L) { snapshotFlow { isLoadingNow }.first { it } }
                snapshotFlow { isLoadingNow }.first { !it }
                userRefreshing = false
            }
            val refreshState = rememberPullToRefreshState()
            PullToRefreshBox(
                isRefreshing = userRefreshing,
                onRefresh = {
                    userRefreshing = true
                    if (!isLoadingNow) onRefresh()
                },
                state = refreshState,
                indicator = {
                    RefreshIndicator(
                        state = refreshState,
                        isRefreshing = userRefreshing,
                        modifier = Modifier.align(Alignment.TopCenter),
                    )
                },
                modifier = bodyModifier,
            ) {
                historyBody()
            }
        } else {
            Box(modifier = bodyModifier) { historyBody() }
        }
    }

    if (isSelectMode) {
        Column(modifier = modifier.fillMaxSize().windowInsetsPadding(WindowInsets.statusBars)) {
            SelectionTopBar(
                count = selectedIds.size,
                allSelected = displayedIds.isNotEmpty() && displayedIds.all(selectedIds::contains),
                onClose = {
                    isSelectMode = false
                    showSelectionMenu = false
                    onSelectAll(emptySet())
                },
                onSelectAll = { onSelectAll(toggleDisplayedHistorySelection(selectedIds, displayedIds)) },
                onMore = { showSelectionMenu = true },
                moreEnabled = true,
            )
            bodyContent(Modifier.fillMaxWidth().weight(1f))
        }
    } else {
        RhythmCollapsibleHeaderScreen(
            title = stringResource(Res.string.history),
            showBackButton = onNavigateBack != null,
            onBackClick = { onNavigateBack?.invoke() },
            actions = headerActions,
            containerColor = MaterialTheme.colorScheme.background,
            modifier = modifier,
            content = bodyContent,
        )
    }

    if (showSelectionMenu && isSelectMode) {
        val deleteLabel = stringResource(Res.string.delete_selected_count, selectedIds.size)
        SongSelectionMenuSheet(
            model =
                historySelectionMenuModel(
                    count = selectedIds.size,
                    deleteLabel = deleteLabel,
                    allDisplayedSelected = displayedIds.isNotEmpty() && displayedIds.all(selectedIds::contains),
                    onDismiss = { showSelectionMenu = false },
                    onToggleDisplayedSelection = { onSelectAll(toggleDisplayedHistorySelection(selectedIds, displayedIds)) },
                    onCancel = {
                        showSelectionMenu = false
                        isSelectMode = false
                        onSelectAll(emptySet())
                    },
                    onDelete = { showBulkDelete = true },
                ),
            onDismiss = { showSelectionMenu = false },
        )
    }

    PopupContent(editingEntry) { entry ->
        EditHistoryDialog(
            entry = entry,
            onDismiss = { editingEntry = null },
            onSave = { title, artists, album ->
                onUpdate(entry, title, artists, album)
                editingEntry = null
            },
        )
    }
    PopupContent(deletingEntry) { entry ->
        DeleteHistoryDialog(
            entry = entry,
            canDeleteRemote = canDeleteRemote && !entry.remoteFeedbackToken.isNullOrBlank(),
            onDismiss = { deletingEntry = null },
            onDelete = { alsoRemote ->
                deletingEntry = null
                onDelete(entry, alsoRemote)
            },
        )
    }
    PopupVisibility(visible = showBulkDelete) {
        RhythmBulkDeleteHistoryDialog(
            count = selectedIds.size,
            canDeleteRemote = canDeleteRemote && selectedHasRemoteEntries,
            onDismiss = { showBulkDelete = false },
            onDelete = { alsoRemote ->
                showBulkDelete = false
                bulkDeletionRequested = true
                onDeleteSelected(selectedIds, alsoRemote)
            },
        )
    }
    PopupVisibility(visible = isDeleting) {
        AlertDialog(
            onDismissRequest = {},
            shape = RhythmExpressiveShapeTokens.ExtraLarge,
            title = { Text(stringResource(Res.string.history_deleting_title)) },
            text = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    ContainedLoadingIndicator(Modifier.size(28.dp))
                    Spacer(Modifier.width(12.dp))
                    Text(stringResource(Res.string.history_deleting_message))
                }
            },
            confirmButton = {},
        )
    }
}

@Composable
private fun RhythmEmptyHistoryState(
    onRefresh: (() -> Unit)?,
    modifier: Modifier = Modifier,
) {
    val cookieShape = rememberRhythmExpressiveShape(ExpressiveMaterialShape.COOKIE_9)
    Column(
        modifier = modifier.padding(28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp, Alignment.CenterVertically),
    ) {
        Surface(
            shape = cookieShape,
            color = MaterialTheme.colorScheme.secondaryContainer,
            modifier = Modifier.size(84.dp),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = MetrolistIcons.Outlined.History,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSecondaryContainer,
                    modifier = Modifier.size(38.dp),
                )
            }
        }
        Text(
            text = stringResource(Res.string.history_empty),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        if (onRefresh != null) {
            Button(onClick = onRefresh, shapes = ButtonDefaults.shapes()) {
                Icon(MetrolistIcons.Outlined.Refresh, null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(stringResource(Res.string.history_refresh))
            }
        }
    }
}

@Composable
private fun RhythmBulkDeleteHistoryDialog(
    count: Int,
    canDeleteRemote: Boolean,
    onDismiss: () -> Unit,
    onDelete: (Boolean) -> Unit,
) {
    var alsoRemote by remember { mutableStateOf(false) }
    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RhythmExpressiveShapeTokens.ExtraLarge,
        title = { Text(pluralStringResource(Res.plurals.history_delete_items_title, count, count)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(stringResource(Res.string.action_cannot_be_undone))
                if (canDeleteRemote) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = alsoRemote, onCheckedChange = { alsoRemote = it })
                        Spacer(Modifier.width(6.dp))
                        Text(stringResource(Res.string.history_also_delete_from_youtube))
                    }
                } else {
                    Text(
                        text = stringResource(Res.string.history_remote_delete_unavailable),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onDelete(alsoRemote) },
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                shapes = ButtonDefaults.shapes(),
            ) {
                Text(stringResource(Res.string.delete))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, shapes = ButtonDefaults.shapes()) {
                Text(stringResource(Res.string.cancel))
            }
        },
    )
}

@Composable
private fun rhythmHistoryRelativeTime(
    playedAt: Long,
    nowMs: Long,
): String {
    val diff = (nowMs - playedAt).coerceAtLeast(0)
    return when {
        diff < 60_000 -> {
            stringResource(Res.string.history_just_now)
        }

        diff < 3_600_000 -> {
            val minutes = (diff / 60_000).toInt()
            pluralStringResource(Res.plurals.history_minutes_ago, minutes, minutes)
        }

        diff < 86_400_000 -> {
            val hours = (diff / 3_600_000).toInt()
            pluralStringResource(Res.plurals.history_hours_ago, hours, hours)
        }

        else -> {
            val days = (diff / 86_400_000).toInt()
            pluralStringResource(Res.plurals.history_days_ago, days, days)
        }
    }
}

private fun groupHistoryEntries(
    entries: List<HistoryEntryUi>,
    nowMs: Long,
    bucketLabels: Map<HistoryDateBucket, String>,
    formatMonth: (Long) -> String,
    timeZone: TimeZone,
): Map<String, List<HistoryEntryUi>> {
    val groups = LinkedHashMap<String, MutableList<HistoryEntryUi>>()
    val months = mutableMapOf<Pair<Int, Month>, String>()
    entries.forEach { entry ->
        val bucket = historyDateBucket(entry.playedAt, nowMs, timeZone)
        val title =
            if (bucket == HistoryDateBucket.MONTH) {
                val date = Instant.fromEpochMilliseconds(entry.playedAt).toLocalDateTime(timeZone).date
                months.getOrPut(date.year to date.month) { formatMonth(entry.playedAt) }
            } else {
                bucketLabels.getValue(bucket)
            }
        groups.getOrPut(title) { mutableListOf() }.add(entry)
    }
    return groups
}
