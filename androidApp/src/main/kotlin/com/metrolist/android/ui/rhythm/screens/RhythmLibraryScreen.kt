/*
 * Metrolist Project (C) 2026
 * Adapted from Rhythm LibraryScreen for Metrolist's YouTube Music + Offline Library (GPL-3.0)
 */

@file:OptIn(
    ExperimentalFoundationApi::class,
    ExperimentalMaterial3Api::class,
    ExperimentalMaterial3ExpressiveApi::class,
)

package com.metrolist.android.ui.rhythm.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ContainedLoadingIndicator
import androidx.compose.material3.DropdownMenuGroup
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.DropdownMenuPopup
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.metrolist.android.ui.rhythm.components.ExpressiveScrollBar
import com.metrolist.android.ui.rhythm.components.RhythmButtonSize
import com.metrolist.android.ui.rhythm.components.RhythmButtonType
import com.metrolist.android.ui.rhythm.components.RhythmButtonWeighted
import com.metrolist.android.ui.rhythm.components.RhythmFilterPillRow
import com.metrolist.android.ui.rhythm.components.RhythmGroupedButton
import com.metrolist.android.ui.rhythm.components.RhythmMediaGridCard
import com.metrolist.android.ui.rhythm.components.RhythmMediaRow
import com.metrolist.android.ui.rhythm.components.RhythmPillChip
import com.metrolist.android.ui.rhythm.components.RhythmSearchPillBar
import com.metrolist.android.ui.rhythm.theme.ExpressiveMaterialShape
import com.metrolist.android.ui.rhythm.theme.ExpressiveShapeTarget
import com.metrolist.android.ui.rhythm.theme.RhythmExpressiveShapeTokens
import com.metrolist.android.ui.rhythm.theme.RhythmShapes
import com.metrolist.android.ui.rhythm.theme.rememberRhythmExpressiveShape
import com.metrolist.android.ui.rhythm.theme.rememberRhythmExpressiveShapeFor
import com.metrolist.shared.constants.AlbumFilter
import com.metrolist.shared.constants.GridRowSpacing
import com.metrolist.shared.constants.GridTileSpacing
import com.metrolist.shared.constants.currentGridCells
import com.metrolist.shared.generated.resources.Res
import com.metrolist.shared.generated.resources.error_occurred
import com.metrolist.shared.generated.resources.filter_all
import com.metrolist.shared.generated.resources.filter_library
import com.metrolist.shared.generated.resources.library_albums_liked_empty
import com.metrolist.shared.generated.resources.liked
import com.metrolist.shared.generated.resources.move_down
import com.metrolist.shared.generated.resources.move_up
import com.metrolist.shared.generated.resources.playlist_direction_ascending
import com.metrolist.shared.generated.resources.playlist_direction_descending
import com.metrolist.shared.generated.resources.retry
import com.metrolist.shared.model.AlbumItem
import com.metrolist.shared.model.ArtistItem
import com.metrolist.shared.model.EpisodeItem
import com.metrolist.shared.model.PlaylistItem
import com.metrolist.shared.model.PodcastItem
import com.metrolist.shared.model.SongItem
import com.metrolist.shared.model.SortDirection
import com.metrolist.shared.model.YTItem
import com.metrolist.shared.model.exactSongCount
import com.metrolist.shared.model.filterForLibrarySearch
import com.metrolist.shared.model.isPodcast
import com.metrolist.shared.settings.ArtistNameAliases
import com.metrolist.shared.settings.BlockedContent
import com.metrolist.shared.settings.HiddenLibraryItem
import com.metrolist.shared.settings.HiddenLibraryItemKey
import com.metrolist.shared.settings.HiddenLibraryItemType
import com.metrolist.shared.settings.LibraryContentSort
import com.metrolist.shared.settings.LibraryFilterType
import com.metrolist.shared.settings.LibrarySorting
import com.metrolist.shared.settings.Settings
import com.metrolist.shared.settings.displayTitle
import com.metrolist.shared.settings.moveLibraryItems
import com.metrolist.shared.settings.orderLibraryItems
import com.metrolist.shared.state.SongLikeState
import com.metrolist.shared.ui.components.CollectionPreviews
import com.metrolist.shared.ui.components.images.AsyncImage
import com.metrolist.shared.ui.components.libraryArtwork
import com.metrolist.shared.ui.components.libraryCover
import com.metrolist.shared.ui.components.menuAnchorSemantics
import com.metrolist.shared.ui.haptics.HapticEvent
import com.metrolist.shared.ui.haptics.rememberMetrolistHaptics
import com.metrolist.shared.ui.icons.MetrolistIcons
import com.metrolist.shared.ui.icons.SongStatusIcons
import com.metrolist.shared.ui.menu.groupedMenuItemShapes
import com.metrolist.shared.ui.navigation.LocalRootContentActive
import com.metrolist.shared.ui.screens.LibraryAutoPlaylist
import com.metrolist.shared.ui.screens.LibraryContentText
import com.metrolist.shared.ui.screens.LibraryFilter
import com.metrolist.shared.ui.screens.LibrarySortType
import com.metrolist.shared.ui.tv.tvFocusHighlight
import com.metrolist.shared.utils.containsNormalized
import com.metrolist.shared.utils.normalizeForSearch
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.withContext
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import sh.calvin.reorderable.ReorderableItem
import sh.calvin.reorderable.rememberReorderableLazyGridState

private class RhythmLibraryReorderScrollConnection(
    private val isDragging: () -> Boolean,
) : NestedScrollConnection {
    override fun onPostScroll(
        consumed: Offset,
        available: Offset,
        source: NestedScrollSource,
    ): Offset = if (isDragging()) Offset(0f, available.y) else Offset.Zero
}

@Composable
fun RhythmLibraryScreen(
    text: LibraryContentText,
    items: List<YTItem>,
    autoPlaylists: List<LibraryAutoPlaylist>,
    hiddenItemKeys: Set<HiddenLibraryItemKey>,
    isLoading: Boolean,
    error: Boolean,
    onRetry: (() -> Unit)?,
    isGridView: Boolean,
    selectedFilter: LibraryFilter?,
    manualOrder: String,
    topPadding: Dp,
    onFilterChange: (LibraryFilter?) -> Unit,
    onGridViewChange: (Boolean) -> Unit,
    onManualOrderChange: (String) -> Unit,
    onItemClick: (YTItem) -> Unit,
    onPlaySongs: (List<SongItem>, Int) -> Unit,
    currentSongId: String?,
    isPlaying: Boolean,
    onAutoPlaylistClick: (String) -> Unit,
    itemContainer: @Composable (HiddenLibraryItem, YTItem?, Boolean, () -> Unit, @Composable () -> Unit) -> Unit,
    scrollState: LazyGridState,
    modifier: Modifier = Modifier,
    albumItems: List<AlbumItem>? = null,
    downloadedItems: List<SongItem> = emptyList(),
    bottomPadding: Dp = 0.dp,
    extraBottomPadding: Dp = 96.dp,
    searchQuery: String = "",
    isSearchOpen: Boolean = false,
    onSearchQueryChange: ((String) -> Unit)? = null,
    onSearchToggle: () -> Unit = {},
    contentMatchedSongs: List<SongItem> = emptyList(),
    contentSearchHasMore: Boolean = false,
    onLoadMoreContentMatches: () -> Unit = {},
    onSearchDescendingChange: (Boolean) -> Unit = {},
    onPlayAlbum: ((AlbumItem) -> Unit)? = null,
) {
    val rootActive = LocalRootContentActive.current
    val haptics = rememberMetrolistHaptics()
    val sortingFilter = selectedFilter?.let { LibraryFilterType.valueOf(it.name) } ?: LibraryFilterType.ALL
    val sorting = Settings.shared.librarySorting(sortingFilter)
    val sortType = LibrarySortType.valueOf(sorting.sort.name)
    val sortDirection = sorting.direction
    val contentFilterVersion by BlockedContent.version.collectAsStateWithLifecycle()
    val effectiveFilter = selectedFilter.takeUnless { it == LibraryFilter.PODCASTS && Settings.shared.hidePodcasts }
    val effectiveSortType = sortType.takeIf { it.isAvailableForFilter(effectiveFilter) } ?: LibrarySortType.RECENTLY_ADDED
    val likedSongs by SongLikeState.likedSongsFlow.collectAsStateWithLifecycle()
    val contentItems =
        when (effectiveFilter) {
            LibraryFilter.ALBUMS -> {
                albumItems ?: items
            }

            LibraryFilter.DOWNLOADED -> {
                downloadedItems
            }

            LibraryFilter.LIKED -> {
                remember(items, likedSongs, downloadedItems) {
                    val storedSongs = (items.filterIsInstance<SongItem>() + downloadedItems).associateBy(SongItem::id)
                    likedSongs.map { storedSongs[it.id] ?: it }
                }
            }

            else -> {
                items
            }
        }
    val searchMatches = contentMatchedSongs.takeIf { effectiveFilter == null || effectiveFilter == LibraryFilter.TRACKS }.orEmpty()
    val showsLikedAlbums = effectiveFilter == LibraryFilter.ALBUMS && Settings.shared.albumFilter == AlbumFilter.LIKED
    val reorderEnabled = effectiveSortType == LibrarySortType.MANUAL && searchQuery.isBlank()

    var reorderOrder by remember(manualOrder) { mutableStateOf(manualOrder) }
    val pendingOrderState by rememberUpdatedState(reorderOrder)
    val savedManualOrder by rememberUpdatedState(manualOrder)
    val saveManualOrder by rememberUpdatedState(onManualOrderChange)
    DisposableEffect(Unit) {
        onDispose {
            if (pendingOrderState != savedManualOrder) saveManualOrder(pendingOrderState)
        }
    }

    val orderableItems =
        remember(items, contentItems, effectiveSortType) {
            if (effectiveSortType == LibrarySortType.MANUAL) {
                (items + contentItems)
                    .distinctBy { HiddenLibraryItem.from(it).key }
                    .filterNot { it is EpisodeItem || (it is SongItem && it.isPodcast) }
            } else {
                emptyList()
            }
        }

    val artistAliases =
        if (effectiveSortType == LibrarySortType.NAME && (effectiveFilter == null || effectiveFilter == LibraryFilter.ARTISTS)) {
            ArtistNameAliases.aliases
        } else {
            emptyMap()
        }

    val preparedItems by key(effectiveFilter) {
        produceState<List<YTItem>?>(
            initialValue = null,
            contentItems,
            effectiveFilter,
            hiddenItemKeys,
            effectiveSortType,
            sortDirection,
            manualOrder,
            contentFilterVersion,
            searchQuery,
            searchMatches,
            artistAliases,
            rootActive,
            isLoading,
        ) {
            if (!rootActive || (isLoading && contentItems.isEmpty())) return@produceState
            value =
                withContext(Dispatchers.Default) {
                    prepareRhythmLibraryItems(
                        items = contentItems,
                        filter = effectiveFilter,
                        hiddenItemKeys = hiddenItemKeys,
                        sort = effectiveSortType,
                        manualOrder = manualOrder,
                        direction = sortDirection,
                        query = searchQuery,
                        contentMatchedSongs = searchMatches,
                        artistAliases = artistAliases,
                    )
                }
        }
    }

    LaunchedEffect(effectiveSortType, sortDirection) {
        onSearchDescendingChange(effectiveSortType == LibrarySortType.NAME && sortDirection == SortDirection.DESCENDING)
    }

    LaunchedEffect(
        scrollState,
        preparedItems,
        contentMatchedSongs.size,
        contentSearchHasMore,
        rootActive,
        searchQuery,
        effectiveFilter,
    ) {
        val searchesSongs = effectiveFilter == null || effectiveFilter == LibraryFilter.TRACKS
        if (!rootActive || !searchesSongs || searchQuery.trim().length < 2 || !contentSearchHasMore || preparedItems == null) {
            return@LaunchedEffect
        }
        snapshotFlow {
            val layout = scrollState.layoutInfo
            (layout.visibleItemsInfo.lastOrNull()?.index ?: 0) >= layout.totalItemsCount - 12
        }.distinctUntilChanged().collect { nearEnd ->
            if (nearEnd) onLoadMoreContentMatches()
        }
    }

    val visibleAutoPlaylists =
        remember(autoPlaylists, hiddenItemKeys, effectiveFilter, contentFilterVersion) {
            if (effectiveFilter != null && effectiveFilter != LibraryFilter.PLAYLISTS) {
                emptyList()
            } else {
                autoPlaylists.filterNot {
                    (Settings.shared.hidePodcasts && it.type in setOf("podcasts", "SE")) ||
                        HiddenLibraryItemKey(HiddenLibraryItemType.AUTO, it.type) in hiddenItemKeys
                }
            }
        }
    val searchedAutoPlaylists =
        remember(visibleAutoPlaylists, searchQuery) {
            val term = searchQuery.trim().normalizeForSearch()
            if (term.isEmpty()) {
                visibleAutoPlaylists
            } else {
                visibleAutoPlaylists.filter { it.title.containsNormalized(term) }
            }
        }

    val toggleSearch = {
        if (isSearchOpen) onSearchQueryChange?.invoke("")
        onSearchToggle()
    }

    Box(modifier = modifier.fillMaxSize()) {
        val prepared = preparedItems
        if (prepared == null) {
            ContainedLoadingIndicator(Modifier.align(Alignment.Center))
            return@Box
        }

        val displayedItems =
            remember(prepared, reorderEnabled, reorderOrder) {
                if (reorderEnabled) orderLibraryItems(prepared, reorderOrder) else prepared
            }

        fun moveItem(
            from: YTItem,
            to: YTItem,
            persist: Boolean = true,
        ) {
            scrollState.requestScrollToItem(scrollState.firstVisibleItemIndex, scrollState.firstVisibleItemScrollOffset)
            reorderOrder =
                moveLibraryItems(
                    orderableItems,
                    displayedItems,
                    reorderOrder,
                    HiddenLibraryItem.from(from).key,
                    HiddenLibraryItem.from(to).key,
                )
            haptics.perform(HapticEvent.DRAG_SNAP)
            if (persist) onManualOrderChange(reorderOrder)
        }

        val reorderState =
            rememberReorderableLazyGridState(
                scrollState,
                scrollThresholdPadding = PaddingValues(top = topPadding, bottom = bottomPadding + extraBottomPadding),
            ) { from, to ->
                if (reorderEnabled) {
                    val fromItem = displayedItems.firstOrNull { it.rhythmLibraryKey == from.key }
                    val toItem = displayedItems.firstOrNull { it.rhythmLibraryKey == to.key }
                    if (fromItem != null && toItem != null) moveItem(fromItem, toItem, persist = false)
                }
            }

        LaunchedEffect(reorderState.isAnyItemDragging) {
            if (!reorderState.isAnyItemDragging && reorderOrder != manualOrder) {
                onManualOrderChange(reorderOrder)
            }
        }

        val reorderScrollConnection = remember(reorderState) { RhythmLibraryReorderScrollConnection { reorderState.isAnyItemDragging } }
        val columns = if (isGridView) currentGridCells() else GridCells.Fixed(1)
        val filterOptions =
            remember(effectiveFilter, Settings.shared.hidePodcasts) {
                if (effectiveFilter == LibraryFilter.ALBUMS) {
                    listOf(LibraryFilter.ALBUMS)
                } else {
                    LibraryFilter.entries
                        .filterNot { it == LibraryFilter.TRACKS || (it == LibraryFilter.PODCASTS && Settings.shared.hidePodcasts) } +
                        LibraryFilter.TRACKS
                }
            }
        val showAlphaLabels = effectiveSortType == LibrarySortType.NAME || effectiveSortType == LibrarySortType.ARTIST
        val headerItemCount =
            2 +
                (if (isSearchOpen) 1 else 0) +
                searchedAutoPlaylists.size

        LazyVerticalGrid(
            columns = columns,
            state = scrollState,
            contentPadding = PaddingValues(top = topPadding + 4.dp, bottom = bottomPadding + extraBottomPadding),
            horizontalArrangement = Arrangement.spacedBy(if (isGridView) 12.dp else 0.dp),
            verticalArrangement = Arrangement.spacedBy(if (isGridView) 12.dp else 8.dp),
            modifier =
                Modifier
                    .fillMaxSize()
                    .nestedScroll(reorderScrollConnection),
        ) {
            item(key = "library_filter_pills", span = { GridItemSpan(maxLineSpan) }) {
                RhythmFilterPillRow(
                    options = filterOptions,
                    selectedOption = effectiveFilter,
                    onSelectionChange = onFilterChange,
                    allLabel = if (effectiveFilter == LibraryFilter.ALBUMS) null else stringResource(Res.string.filter_all),
                    allowDeselect = true,
                    label = { text.filterLabels.getValue(it) },
                    trailingContent =
                        if (effectiveFilter == LibraryFilter.ALBUMS) {
                            {
                                AlbumFilter.entries.forEach { albumFilter ->
                                    RhythmPillChip(
                                        label =
                                            stringResource(
                                                when (albumFilter) {
                                                    AlbumFilter.LIKED -> Res.string.liked
                                                    AlbumFilter.LIBRARY -> Res.string.filter_library
                                                },
                                            ),
                                        selected = Settings.shared.albumFilter == albumFilter,
                                        onClick = { Settings.shared.albumFilter = albumFilter },
                                    )
                                }
                            }
                        } else {
                            null
                        },
                )
            }

            item(key = "library_order_controls", span = { GridItemSpan(maxLineSpan) }) {
                RhythmLibraryOrderBar(
                    selectedFilter = effectiveFilter,
                    sortType = effectiveSortType,
                    sortDirection = sortDirection,
                    text = text,
                    isGridView = isGridView,
                    isSearchOpen = isSearchOpen,
                    onSortSelect = { option ->
                        Settings.shared.setLibrarySorting(
                            sortingFilter,
                            LibrarySorting(LibraryContentSort.valueOf(option.name), option.defaultLibraryDirection),
                        )
                    },
                    onToggleDirection = {
                        val nextDir =
                            if (sortDirection == SortDirection.ASCENDING) SortDirection.DESCENDING else SortDirection.ASCENDING
                        Settings.shared.setLibrarySorting(
                            sortingFilter,
                            LibrarySorting(LibraryContentSort.valueOf(effectiveSortType.name), nextDir),
                        )
                    },
                    onSearchToggle = toggleSearch,
                    onGridViewChange = onGridViewChange,
                    modifier = Modifier.padding(horizontal = 16.dp),
                )
            }

            item(key = "library_search_bar", span = { GridItemSpan(maxLineSpan) }) {
                AnimatedVisibility(
                    visible = isSearchOpen,
                    enter = fadeIn() + expandVertically(),
                    exit = fadeOut() + shrinkVertically(),
                ) {
                    RhythmSearchPillBar(
                        query = searchQuery,
                        onQueryChange = { onSearchQueryChange?.invoke(it) },
                        placeholder = text.searchPlaceholder,
                        trailingActionIcon = MetrolistIcons.Default.Close,
                        trailingActionDescription = text.search,
                        onTrailingActionClick = toggleSearch,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
                    )
                }
            }

            if (error && items.isEmpty()) {
                item(key = "library_error", span = { GridItemSpan(maxLineSpan) }) {
                    Surface(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                        shape = MaterialTheme.shapes.extraLarge,
                        color = MaterialTheme.colorScheme.errorContainer,
                        contentColor = MaterialTheme.colorScheme.onErrorContainer,
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 24.dp, vertical = 16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Text(text = stringResource(Res.string.error_occurred))
                            onRetry?.let { retry ->
                                TextButton(
                                    onClick = retry,
                                    modifier = Modifier.align(Alignment.End),
                                    shapes = ButtonDefaults.shapes(),
                                    colors =
                                        ButtonDefaults.textButtonColors(
                                            contentColor = MaterialTheme.colorScheme.onErrorContainer,
                                        ),
                                ) {
                                    Text(stringResource(Res.string.retry))
                                }
                            }
                        }
                    }
                }
            }

            items(
                count = searchedAutoPlaylists.size,
                key = { idx -> "auto_${searchedAutoPlaylists[idx].type}" },
                span = { GridItemSpan(1) },
            ) { idx ->
                val autoPlaylist = searchedAutoPlaylists[idx]
                val hiddenItem =
                    HiddenLibraryItem(
                        HiddenLibraryItemType.AUTO,
                        autoPlaylist.type,
                        autoPlaylist.title,
                        subtitle = autoPlaylist.subtitle,
                    )
                Box(
                    modifier =
                        Modifier
                            .animateItem()
                            .padding(
                                start =
                                    if (isGridView && idx % 2 == 0) {
                                        16.dp
                                    } else if (!isGridView) {
                                        16.dp
                                    } else {
                                        0.dp
                                    },
                                end =
                                    if (isGridView && idx % 2 == 1) {
                                        16.dp
                                    } else if (!isGridView) {
                                        16.dp
                                    } else {
                                        0.dp
                                    },
                            ),
                ) {
                    itemContainer(
                        hiddenItem,
                        null,
                        isGridView,
                        { onAutoPlaylistClick(autoPlaylist.type) },
                    ) {
                        RhythmAutoPlaylistItemCard(
                            playlist = autoPlaylist,
                            isGridView = isGridView,
                        )
                    }
                }
            }

            if (displayedItems.isEmpty() && searchedAutoPlaylists.isEmpty() && !error) {
                item(key = "library_empty", span = { GridItemSpan(maxLineSpan) }) {
                    val emptyShape = rememberRhythmExpressiveShape(ExpressiveMaterialShape.COOKIE_9)
                    Box(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 48.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        if (isLoading) {
                            ContainedLoadingIndicator(
                                modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                            )
                        } else {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(16.dp),
                            ) {
                                Surface(
                                    shape = emptyShape,
                                    color = MaterialTheme.colorScheme.secondaryContainer,
                                    modifier = Modifier.size(92.dp),
                                ) {
                                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = MetrolistIcons.Outlined.LibraryMusic,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                            modifier = Modifier.size(38.dp),
                                        )
                                    }
                                }
                                Text(
                                    text =
                                        when {
                                            searchQuery.isNotBlank() -> text.searchNoResults
                                            showsLikedAlbums -> stringResource(Res.string.library_albums_liked_empty)
                                            else -> text.empty
                                        },
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                                )
                            }
                        }
                    }
                }
            } else {
                items(
                    count = displayedItems.size,
                    key = { idx -> displayedItems[idx].rhythmLibraryKey },
                    span = { GridItemSpan(1) },
                ) { idx ->
                    val item = displayedItems[idx]
                    val isDownloaded = (item as? PlaylistItem)?.isDownloaded == true || (item as? AlbumItem)?.isDownloaded == true
                    val effectiveThumbnail =
                        (item as? PlaylistItem)?.let {
                            libraryArtwork(it.id, it.thumbnail, it.customThumbnail)
                        } ?: item.thumbnail
                    val itemForUi =
                        when (item) {
                            is PlaylistItem -> item.copy(thumbnail = effectiveThumbnail)
                            else -> item
                        }
                    val subtitleOverride =
                        when (item) {
                            is ArtistItem -> text.artist
                            else -> null
                        }
                    val isCurrentSong = item is SongItem && item.id == currentSongId && !Settings.shared.uiEnhancements

                    ReorderableItem(reorderState, key = item.rhythmLibraryKey, enabled = reorderEnabled) {
                        val dragHandleModifier =
                            Modifier.draggableHandle(
                                enabled = reorderEnabled,
                                onDragStarted = { haptics.perform(HapticEvent.DRAG_START) },
                            )
                        Box(
                            modifier =
                                Modifier.padding(
                                    horizontal = if (isGridView) 8.dp else 16.dp,
                                ),
                        ) {
                            itemContainer(
                                HiddenLibraryItem.from(item),
                                item,
                                isGridView,
                                {
                                    if (item is SongItem) {
                                        val songs = displayedItems.filterIsInstance<SongItem>()
                                        onPlaySongs(songs, songs.indexOf(item).coerceAtLeast(0))
                                    } else {
                                        CollectionPreviews.record(item)
                                        onItemClick(item)
                                    }
                                },
                            ) {
                                if (isGridView) {
                                    Box {
                                        RhythmMediaGridCard(
                                            item = itemForUi,
                                            isCurrent = isCurrentSong,
                                            isPlaying = isPlaying,
                                            subtitleOverride = subtitleOverride,
                                            onPlayClick =
                                                (item as? AlbumItem)?.let { album ->
                                                    onPlayAlbum?.let { play -> { play(album) } }
                                                },
                                            onClick = {
                                                if (item is SongItem) {
                                                    val songs = displayedItems.filterIsInstance<SongItem>()
                                                    onPlaySongs(songs, songs.indexOf(item).coerceAtLeast(0))
                                                } else {
                                                    CollectionPreviews.record(item)
                                                    onItemClick(item)
                                                }
                                            },
                                        )
                                        if (isDownloaded) {
                                            Icon(
                                                imageVector = SongStatusIcons.Downloaded,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.align(Alignment.TopEnd).padding(8.dp).size(18.dp),
                                            )
                                        }
                                        if (reorderEnabled && displayedItems.size > 1) {
                                            Box(modifier = Modifier.align(Alignment.TopStart).padding(6.dp)) {
                                                RhythmReorderDragHandle(
                                                    onMoveUp = displayedItems.getOrNull(idx - 1)?.let { { moveItem(item, it) } },
                                                    onMoveDown = displayedItems.getOrNull(idx + 1)?.let { { moveItem(item, it) } },
                                                    modifier = dragHandleModifier,
                                                )
                                            }
                                        }
                                    }
                                } else {
                                    RhythmMediaRow(
                                        item = itemForUi,
                                        isCurrent = isCurrentSong,
                                        isPlaying = isPlaying,
                                        subtitleOverride = subtitleOverride,
                                        onClick = {
                                            if (item is SongItem) {
                                                val songs = displayedItems.filterIsInstance<SongItem>()
                                                onPlaySongs(songs, songs.indexOf(item).coerceAtLeast(0))
                                            } else {
                                                CollectionPreviews.record(item)
                                                onItemClick(item)
                                            }
                                        },
                                        trailingContent = {
                                            if (isDownloaded) {
                                                Icon(
                                                    imageVector = SongStatusIcons.Downloaded,
                                                    contentDescription = null,
                                                    tint = MaterialTheme.colorScheme.primary,
                                                    modifier = Modifier.padding(end = 6.dp).size(18.dp),
                                                )
                                            }
                                            if (reorderEnabled && displayedItems.size > 1) {
                                                RhythmReorderDragHandle(
                                                    onMoveUp = displayedItems.getOrNull(idx - 1)?.let { { moveItem(item, it) } },
                                                    onMoveDown = displayedItems.getOrNull(idx + 1)?.let { { moveItem(item, it) } },
                                                    modifier = dragHandleModifier,
                                                )
                                            }
                                        },
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        ExpressiveScrollBar(
            gridState = scrollState,
            dragLabelProvider =
                if (showAlphaLabels) {
                    { index ->
                        val itemIndex = (index - headerItemCount).coerceAtLeast(0)
                        displayedItems
                            .getOrNull(itemIndex)
                            ?.displayTitle
                            ?.trimStart()
                            ?.firstOrNull()
                            ?.uppercaseChar()
                            ?.toString()
                    }
                } else {
                    null
                },
            modifier =
                Modifier
                    .align(Alignment.CenterEnd)
                    .padding(top = topPadding + 56.dp, bottom = bottomPadding + extraBottomPadding + 8.dp),
        )
    }
}

@Composable
private fun RhythmLibraryOrderBar(
    selectedFilter: LibraryFilter?,
    sortType: LibrarySortType,
    sortDirection: SortDirection,
    text: LibraryContentText,
    isGridView: Boolean,
    isSearchOpen: Boolean,
    onSortSelect: (LibrarySortType) -> Unit,
    onToggleDirection: () -> Unit,
    onSearchToggle: () -> Unit,
    onGridViewChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    var sortExpanded by remember { mutableStateOf(false) }
    val ascending = sortDirection == SortDirection.ASCENDING
    val directionRotation by animateFloatAsState(
        targetValue = if (ascending) 180f else 0f,
        label = "rhythmLibrarySortDir",
    )

    Row(
        modifier = modifier.fillMaxWidth().padding(vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Box {
            RhythmGroupedButton(size = RhythmButtonSize.Small, isFillMaxWidth = false) {
                RhythmButtonWeighted(
                    onClick = { sortExpanded = true },
                    type = RhythmButtonType.Tonal,
                    size = RhythmButtonSize.Small,
                    text = text.sortLabels.getValue(sortType),
                    icon = MetrolistIcons.Outlined.Tune,
                    isFirst = true,
                    isLast = false,
                    useWeight = false,
                )
                RhythmButtonWeighted(
                    onClick = onToggleDirection,
                    type = RhythmButtonType.Tonal,
                    size = RhythmButtonSize.Small,
                    icon = MetrolistIcons.Outlined.KeyboardArrowDown,
                    contentDescription =
                        stringResource(
                            if (ascending) Res.string.playlist_direction_descending else Res.string.playlist_direction_ascending,
                        ),
                    isFirst = false,
                    isLast = true,
                    useWeight = false,
                )
            }

            val options = LibrarySortType.entries.filter { it.isAvailableForFilter(selectedFilter) }
            DropdownMenuPopup(expanded = sortExpanded, onDismissRequest = { sortExpanded = false }) {
                DropdownMenuGroup(shapes = MenuDefaults.groupShape(0, 1)) {
                    options.forEachIndexed { index, option ->
                        DropdownMenuItem(
                            onClick = {
                                onSortSelect(option)
                                sortExpanded = false
                            },
                            text = { Text(text.sortLabels.getValue(option)) },
                            shape = groupedMenuItemShapes(index, options.size).shape,
                            trailingContent =
                                if (option == sortType) {
                                    { Icon(MetrolistIcons.Filled.Check, contentDescription = null) }
                                } else {
                                    null
                                },
                        )
                    }
                }
            }
        }

        Spacer(Modifier.weight(1f))

        FilledTonalIconButton(
            onClick = onSearchToggle,
            modifier = Modifier.size(36.dp).tvFocusHighlight(CircleShape),
            colors =
                IconButtonDefaults.filledTonalIconButtonColors(
                    containerColor =
                        if (isSearchOpen) {
                            MaterialTheme.colorScheme.primaryContainer
                        } else {
                            MaterialTheme.colorScheme.surfaceContainerHigh
                        },
                    contentColor =
                        if (isSearchOpen) {
                            MaterialTheme.colorScheme.onPrimaryContainer
                        } else {
                            MaterialTheme.colorScheme.onSurface
                        },
                ),
            shapes = IconButtonDefaults.shapes(),
        ) {
            Icon(
                imageVector = if (isSearchOpen) MetrolistIcons.Default.Close else MetrolistIcons.Outlined.Search,
                contentDescription = text.search,
                modifier = Modifier.size(18.dp),
            )
        }

        RhythmGroupedButton(size = RhythmButtonSize.Small, isFillMaxWidth = false) {
            RhythmButtonWeighted(
                onClick = { onGridViewChange(false) },
                selected = !isGridView,
                type = if (!isGridView) RhythmButtonType.Filled else RhythmButtonType.Tonal,
                size = RhythmButtonSize.Small,
                icon = MetrolistIcons.AutoMirrored.Outlined.List,
                contentDescription = text.list,
                isFirst = true,
                isLast = false,
                useWeight = false,
            )
            RhythmButtonWeighted(
                onClick = { onGridViewChange(true) },
                selected = isGridView,
                type = if (isGridView) RhythmButtonType.Filled else RhythmButtonType.Tonal,
                size = RhythmButtonSize.Small,
                icon = MetrolistIcons.Default.GridView,
                contentDescription = text.grid,
                isFirst = false,
                isLast = true,
                useWeight = false,
            )
        }
    }
}

@Composable
private fun RhythmAutoPlaylistItemCard(
    playlist: LibraryAutoPlaylist,
    isGridView: Boolean,
    modifier: Modifier = Modifier,
) {
    val cover = libraryCover(playlist.type).takeIf { Settings.shared.collectionCovers[playlist.type] == null }
    val customThumb = Settings.shared.collectionCovers[playlist.type]
    val artShape = rememberRhythmExpressiveShapeFor(ExpressiveShapeTarget.PLAYLIST_ART, RoundedCornerShape(16.dp))

    if (isGridView) {
        Surface(
            shape = RhythmShapes.large,
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            modifier = modifier.fillMaxWidth(),
        ) {
            Box(Modifier.fillMaxWidth().padding(10.dp)) {
                Column(Modifier.fillMaxWidth()) {
                    Box(
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .aspectRatio(1f)
                                .clip(artShape)
                                .background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center,
                    ) {
                        when {
                            cover != null -> {
                                Image(
                                    painter = painterResource(cover),
                                    contentDescription = playlist.title,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize(),
                                )
                            }

                            customThumb != null -> {
                                AsyncImage(
                                    url = customThumb,
                                    contentDescription = playlist.title,
                                    shape = artShape,
                                    modifier = Modifier.fillMaxSize(),
                                )
                            }

                            else -> {
                                Icon(
                                    imageVector = playlist.icon,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.size(38.dp),
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = playlist.title,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = playlist.subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                playlist.badge?.let { badge ->
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.align(Alignment.TopEnd).padding(4.dp),
                    ) {
                        Text(
                            text = badge,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        )
                    }
                }
            }
        }
    } else {
        Surface(
            shape = RhythmExpressiveShapeTokens.Medium,
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            modifier = modifier.fillMaxWidth(),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Box(
                    modifier =
                        Modifier
                            .size(54.dp)
                            .clip(artShape)
                            .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center,
                ) {
                    when {
                        cover != null -> {
                            Image(
                                painter = painterResource(cover),
                                contentDescription = playlist.title,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize(),
                            )
                        }

                        customThumb != null -> {
                            AsyncImage(
                                url = customThumb,
                                contentDescription = playlist.title,
                                shape = artShape,
                                modifier = Modifier.fillMaxSize(),
                            )
                        }

                        else -> {
                            Icon(
                                imageVector = playlist.icon,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.size(26.dp),
                            )
                        }
                    }
                }
                Column(Modifier.weight(1f)) {
                    Text(
                        text = playlist.title,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = playlist.subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                playlist.badge?.let { badge ->
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    ) {
                        Text(
                            text = badge,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun RhythmReorderDragHandle(
    onMoveUp: (() -> Unit)?,
    onMoveDown: (() -> Unit)?,
    modifier: Modifier = Modifier,
) {
    var expanded by remember { mutableStateOf(false) }
    Box {
        Surface(
            shape = CircleShape,
            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f),
            modifier =
                modifier
                    .clickable { expanded = true }
                    .padding(6.dp),
        ) {
            Icon(
                imageVector = MetrolistIcons.Outlined.DragHandle,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.size(18.dp),
            )
        }
        DropdownMenuPopup(expanded = expanded, onDismissRequest = { expanded = false }) {
            DropdownMenuGroup(shapes = MenuDefaults.groupShape(0, 1)) {
                onMoveUp?.let { up ->
                    DropdownMenuItem(
                        shape = groupedMenuItemShapes(0, if (onMoveDown == null) 1 else 2).shape,
                        text = { Text(stringResource(Res.string.move_up)) },
                        onClick = {
                            expanded = false
                            up()
                        },
                    )
                }
                onMoveDown?.let { down ->
                    DropdownMenuItem(
                        shape = groupedMenuItemShapes(if (onMoveUp == null) 0 else 1, if (onMoveUp == null) 1 else 2).shape,
                        text = { Text(stringResource(Res.string.move_down)) },
                        onClick = {
                            expanded = false
                            down()
                        },
                    )
                }
            }
        }
    }
}

private val YTItem.rhythmLibraryKey: String
    get() = "${this::class.simpleName}_$id"

private fun LibrarySortType.isAvailableForFilter(filter: LibraryFilter?): Boolean =
    when (this) {
        LibrarySortType.DOWNLOADED -> {
            filter?.isSongFilter == true
        }

        LibrarySortType.ARTIST, LibrarySortType.YEAR, LibrarySortType.LENGTH -> {
            filter == LibraryFilter.ALBUMS
        }

        LibrarySortType.SONG_COUNT, LibrarySortType.PLAYTIME -> {
            filter in setOf(LibraryFilter.ARTISTS, LibraryFilter.ALBUMS, LibraryFilter.PLAYLISTS, null)
        }

        else -> {
            true
        }
    }

private val LibrarySortType.defaultLibraryDirection: SortDirection
    get() =
        if (this in setOf(LibrarySortType.RECENTLY_ADDED, LibrarySortType.LAST_UPDATED, LibrarySortType.DOWNLOADED)) {
            SortDirection.DESCENDING
        } else {
            SortDirection.ASCENDING
        }

private fun prepareRhythmLibraryItems(
    items: List<YTItem>,
    filter: LibraryFilter?,
    hiddenItemKeys: Set<HiddenLibraryItemKey>,
    sort: LibrarySortType,
    manualOrder: String,
    direction: SortDirection,
    query: String,
    contentMatchedSongs: List<SongItem>,
    artistAliases: Map<String, String>,
): List<YTItem> {
    val blocked = BlockedContent.snapshot()
    val filteredInput = BlockedContent.filterItems(items, blocked)
    val visible =
        filteredInput
            .filterNot { it is EpisodeItem || (it is SongItem && filter?.isSongFilter != true) }
            .filterRhythmLibrary(filter, hiddenItemKeys)
    val matches =
        if (query.isBlank()) {
            visible
        } else {
            visible.filterForLibrarySearch(query) +
                BlockedContent.filterSongs(contentMatchedSongs, blocked).filterRhythmLibrary(filter, hiddenItemKeys)
        }
    val deduped = matches.distinctBy { it::class to it.id }
    return when (sort) {
        LibrarySortType.DOWNLOADED -> {
            deduped.sortedLibraryBy(direction) { (it as? SongItem)?.downloadedAt }
        }

        LibrarySortType.RECENTLY_ADDED -> {
            deduped.sortedLibraryBy(direction, YTItem::libraryAddedAt)
        }

        LibrarySortType.NAME -> {
            deduped.sortedLibraryBy(direction) { item ->
                val title = if (item is ArtistItem) ArtistNameAliases.resolve(artistAliases, item.id, item.title) else item.title
                title.lowercase()
            }
        }

        LibrarySortType.LAST_UPDATED -> {
            deduped.sortedLibraryBy(direction, YTItem::libraryUpdatedAt)
        }

        LibrarySortType.ARTIST -> {
            deduped.sortedLibraryBy(direction) {
                (it as? AlbumItem)
                    ?.artists
                    ?.firstOrNull()
                    ?.name
                    ?.lowercase()
            }
        }

        LibrarySortType.YEAR -> {
            deduped.sortedLibraryBy(direction) { (it as? AlbumItem)?.year?.toIntOrNull() }
        }

        LibrarySortType.SONG_COUNT -> {
            deduped.sortedLibraryBy(direction) { item ->
                when (item) {
                    is ArtistItem -> item.songCount
                    is AlbumItem -> item.songCount
                    is PlaylistItem -> item.exactSongCount
                    else -> null
                }
            }
        }

        LibrarySortType.LENGTH -> {
            deduped.sortedLibraryBy(direction) { (it as? AlbumItem)?.duration }
        }

        LibrarySortType.PLAYTIME -> {
            deduped.sortedLibraryBy(direction) { item ->
                when (item) {
                    is ArtistItem -> item.playtime
                    is AlbumItem -> item.playtime
                    is PlaylistItem -> item.playtime
                    else -> null
                }
            }
        }

        LibrarySortType.MANUAL -> {
            orderLibraryItems(deduped, manualOrder)
        }
    }
}

private fun List<YTItem>.filterRhythmLibrary(
    filter: LibraryFilter?,
    hiddenItemKeys: Set<HiddenLibraryItemKey>,
): List<YTItem> =
    filter { item ->
        val isSysPlaylist =
            item is PlaylistItem &&
                (
                    item.id.equals("LM", true) ||
                        item.id.equals("VLLM", true) ||
                        item.id.startsWith("LM:") ||
                        item.id.equals("RDPN", true) ||
                        item.id.equals("VLRDPN", true) ||
                        item.id.equals("SE", true) ||
                        item.id.equals("VLSE", true)
                )
        !isSysPlaylist && HiddenLibraryItem.from(item).key !in hiddenItemKeys
    }.let { visible ->
        when (filter) {
            LibraryFilter.TRACKS,
            LibraryFilter.DOWNLOADED,
            LibraryFilter.LIKED,
            -> visible.filterIsInstance<SongItem>().filterNot { it.isPodcast }

            LibraryFilter.PLAYLISTS -> visible.filterIsInstance<PlaylistItem>()

            LibraryFilter.ARTISTS -> visible.filterIsInstance<ArtistItem>()

            LibraryFilter.ALBUMS -> visible.filterIsInstance<AlbumItem>()

            LibraryFilter.PODCASTS -> visible.filterIsInstance<PodcastItem>()

            null -> visible
        }
    }

private fun <T : Comparable<T>> List<YTItem>.sortedLibraryBy(
    direction: SortDirection,
    value: (YTItem) -> T?,
): List<YTItem> =
    map { it to value(it) }
        .sortedWith { first, second ->
            val left = first.second
            val right = second.second
            when {
                left == null && right == null -> 0
                left == null -> 1
                right == null -> -1
                direction == SortDirection.ASCENDING -> left.compareTo(right)
                else -> right.compareTo(left)
            }
        }.map { it.first }
