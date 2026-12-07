/*
 * Metrolist Project (C) 2026
 * Adapted from Rhythm AlbumDetailScreen & PlaylistDetailScreen for Metrolist (GPL-3.0)
 */

@file:OptIn(
    ExperimentalFoundationApi::class,
    ExperimentalMaterial3Api::class,
    ExperimentalMaterial3ExpressiveApi::class,
)

package com.metrolist.android.ui.rhythm.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.metrolist.android.ui.rhythm.components.ExpressiveScrollBar
import com.metrolist.android.ui.rhythm.components.RhythmButtonSize
import com.metrolist.android.ui.rhythm.components.RhythmButtonType
import com.metrolist.android.ui.rhythm.components.RhythmButtonWeighted
import com.metrolist.android.ui.rhythm.components.RhythmGroupedButton
import com.metrolist.android.ui.rhythm.components.RhythmMediaGridCard
import com.metrolist.android.ui.rhythm.components.RhythmSearchPillBar
import com.metrolist.android.ui.rhythm.components.RhythmSongRow
import com.metrolist.android.ui.rhythm.theme.ExpressiveShapeTarget
import com.metrolist.android.ui.rhythm.theme.RhythmExpressiveShapeTokens
import com.metrolist.android.ui.rhythm.theme.isNonConvexRhythmOutline
import com.metrolist.android.ui.rhythm.theme.rememberRhythmExpressiveShapeFor
import com.metrolist.android.ui.rhythm.theme.safeRhythmShadowElevation
import com.metrolist.shared.generated.resources.Res
import com.metrolist.shared.generated.resources.add
import com.metrolist.shared.generated.resources.add_a_song
import com.metrolist.shared.generated.resources.add_to_library
import com.metrolist.shared.generated.resources.album_order_original
import com.metrolist.shared.generated.resources.more_options
import com.metrolist.shared.generated.resources.n_hidden_song
import com.metrolist.shared.generated.resources.partial_song_count
import com.metrolist.shared.generated.resources.playlist_direction_ascending
import com.metrolist.shared.generated.resources.playlist_direction_descending
import com.metrolist.shared.generated.resources.remove_from_library
import com.metrolist.shared.generated.resources.search_no_results
import com.metrolist.shared.generated.resources.search_songs
import com.metrolist.shared.generated.resources.song_count_with_hidden
import com.metrolist.shared.model.AlbumItem
import com.metrolist.shared.model.PlaylistItem
import com.metrolist.shared.model.PlaylistSongSort
import com.metrolist.shared.model.SongItem
import com.metrolist.shared.model.SortDirection
import com.metrolist.shared.model.albumTotalDuration
import com.metrolist.shared.model.canEdit
import com.metrolist.shared.model.filterForPlaylistSearch
import com.metrolist.shared.model.matchesSongQuery
import com.metrolist.shared.model.playlistLazyItemKeys
import com.metrolist.shared.model.playlistTotalDuration
import com.metrolist.shared.model.sortedForPlaylist
import com.metrolist.shared.model.withLocalArtwork
import com.metrolist.shared.state.SongMetadataState
import com.metrolist.shared.ui.components.BlurredArtworkBackground
import com.metrolist.shared.ui.components.CollectionPreviews
import com.metrolist.shared.ui.components.ExpandableText
import com.metrolist.shared.ui.components.LocalPlaylistArtwork
import com.metrolist.shared.ui.components.PlaylistCoverImage
import com.metrolist.shared.ui.components.images.AsyncImage
import com.metrolist.shared.ui.components.libraryArtwork
import com.metrolist.shared.ui.haptics.HapticEvent
import com.metrolist.shared.ui.haptics.rememberMetrolistHaptics
import com.metrolist.shared.ui.icons.MetrolistIcons
import com.metrolist.shared.ui.menu.groupedMenuItemShapes
import com.metrolist.shared.ui.navigation.AdaptivePanes
import com.metrolist.shared.ui.navigation.AdaptiveWidthBreakpoint
import com.metrolist.shared.ui.navigation.ContentMaxWidth
import com.metrolist.shared.ui.navigation.NavigationBackHandler
import com.metrolist.shared.ui.navigation.widthBreakpoint
import com.metrolist.shared.ui.screens.AlbumContentText
import com.metrolist.shared.ui.screens.PlaylistContentText
import com.metrolist.shared.ui.screens.playlistOrderControlsText
import com.metrolist.shared.ui.tv.tvFocusHighlight
import com.metrolist.shared.ui.utils.artworkBlur
import com.metrolist.shared.ui.utils.supportsNativeBlur
import com.metrolist.shared.utils.formatDuration
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource
import sh.calvin.reorderable.ReorderableItem
import sh.calvin.reorderable.ReorderableLazyListState
import sh.calvin.reorderable.rememberReorderableLazyListState

private val RhythmAlbumSortOptions =
    listOf(
        PlaylistSongSort.ORIGINAL,
        PlaylistSongSort.TITLE,
        PlaylistSongSort.ARTIST,
        PlaylistSongSort.DURATION,
        PlaylistSongSort.LISTENING_TIME,
    )

@Composable
fun RhythmAlbumContent(
    album: AlbumItem,
    songs: List<SongItem>,
    text: AlbumContentText,
    onPlayAll: (List<SongItem>) -> Unit,
    onShuffle: (List<SongItem>) -> Unit,
    onArtistClick: (String) -> Unit,
    onTrackClick: (SongItem, List<SongItem>, Int) -> Unit,
    onTrackMenuClick: (SongItem) -> Unit,
    modifier: Modifier = Modifier,
    paginationContent: (@Composable () -> Unit)? = null,
    onMoreOptions: (() -> Unit)? = null,
    isFavorite: Boolean = false,
    onFavorite: (() -> Unit)? = null,
    listState: LazyListState = rememberLazyListState(),
    contentPadding: PaddingValues = PaddingValues(0.dp),
    currentSongId: String? = null,
    isPlaying: Boolean = false,
    downloadedSongIds: Set<String> = emptySet(),
    description: String? = null,
    otherVersions: List<AlbumItem> = emptyList(),
    onAlbumClick: (String) -> Unit = {},
    onAlbumArtworkClick: ((String, String) -> Unit)? = null,
    header: @Composable (() -> Unit)? = null,
    trackContainer: @Composable (SongItem, @Composable () -> Unit) -> Unit = { _, content -> content() },
    searchQuery: String = "",
    onSearchQueryChange: ((String) -> Unit)? = null,
    searchAvailable: Boolean = true,
    sortAvailable: Boolean = true,
    onTrackLongClick: ((SongItem, List<SongItem>) -> Unit)? = null,
    selectionActive: Boolean = false,
    trackTrailingContent: @Composable ((SongItem, Int) -> Unit)? = null,
    isTrackSelected: (SongItem) -> Boolean = { false },
) {
    var sort by remember(album.id) { mutableStateOf(PlaylistSongSort.ORIGINAL) }
    var sortDirection by remember(album.id) { mutableStateOf(SortDirection.ASCENDING) }
    var isSearchOpen by remember(album.id, searchAvailable) {
        mutableStateOf(searchAvailable && searchQuery.isNotBlank())
    }
    var internalSearchQuery by remember(album.id) { mutableStateOf("") }
    val effectiveQuery = if (searchAvailable) onSearchQueryChange?.let { searchQuery } ?: internalSearchQuery else ""
    val updateQuery: (String) -> Unit = { q ->
        if (onSearchQueryChange != null) onSearchQueryChange(q) else internalSearchQuery = q
    }
    val toggleSearch = {
        isSearchOpen = !isSearchOpen
        if (!isSearchOpen) updateQuery("")
    }
    NavigationBackHandler(enabled = isSearchOpen, onBack = toggleSearch)

    val listeningTimes = SongMetadataState.listeningTimes(sort == PlaylistSongSort.LISTENING_TIME)
    val sortedSongs =
        remember(songs, sortAvailable, sort, sortDirection, listeningTimes) {
            if (sortAvailable) songs.sortedForPlaylist(sort, sortDirection, listeningTimes = listeningTimes) else songs
        }
    val songMetadataRevision by SongMetadataState.revision.collectAsState()
    val displayedSongs =
        remember(sortedSongs, effectiveQuery, songMetadataRevision) {
            sortedSongs.filterForPlaylistSearch(effectiveQuery)
        }
    val durationText = albumTotalDuration(album, songs)?.takeIf { it > 0 }?.let { formatDuration(it * 1000L) }
    val artistSummary = album.artists.joinToString(", ") { it.name }.takeIf(String::isNotBlank)
    val metadataLine =
        listOfNotNull(
            album.year?.takeIf(String::isNotBlank),
            "${album.songCount ?: songs.size} ${text.songs}".takeIf { (album.songCount ?: songs.size) > 0 },
            durationText,
        ).joinToString(" • ")

    val orderText =
        playlistOrderControlsText().let { base ->
            base.copy(
                sortLabels =
                    base.sortLabels.filterKeys { it in RhythmAlbumSortOptions } +
                        (PlaylistSongSort.ORIGINAL to stringResource(Res.string.album_order_original)),
            )
        }

    val heroBlock: @Composable (Boolean) -> Unit = { isWide ->
        RhythmCollectionHeroSection(
            title = album.title,
            subtitle = artistSummary,
            metadata = metadataLine,
            description = description,
            showMoreLabel = text.showMore,
            showLessLabel = text.showLess,
            thumbnailUrl = album.thumbnail,
            artworkShape = rememberRhythmExpressiveShapeFor(ExpressiveShapeTarget.ALBUM_ART, RoundedCornerShape(24.dp)),
            isWide = isWide,
            playLabel = text.play,
            shuffleLabel = text.shuffle,
            showPlayback = displayedSongs.isNotEmpty(),
            isFavorite = isFavorite,
            favoriteLabel = stringResource(if (isFavorite) Res.string.remove_from_library else Res.string.add_to_library),
            onPlayAll = { onPlayAll(displayedSongs) },
            onShuffle = { onShuffle(displayedSongs) },
            onFavorite = onFavorite,
            onMoreOptions = onMoreOptions,
            onSubtitleClick =
                album.artists.firstOrNull()?.id?.let { artistId ->
                    { onArtistClick(artistId) }
                },
            onArtworkClick =
                onAlbumArtworkClick?.let { click ->
                    album.thumbnail?.let { url -> { click(album.id, url) } }
                },
            artworkContent = {
                AsyncImage(
                    url = album.thumbnail,
                    contentDescription = album.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
            },
        )
    }

    val controlsBlock: @Composable () -> Unit = {
        Column(modifier = Modifier.fillMaxWidth()) {
            if (sortAvailable || searchAvailable) {
                RhythmCollectionControlsRow(
                    isSearchOpen = isSearchOpen,
                    query = effectiveQuery,
                    onQueryChange = updateQuery,
                    onSearchToggle = toggleSearch.takeIf { searchAvailable },
                    searchPlaceholder = stringResource(Res.string.search_songs),
                    sortControls =
                        if (sortAvailable) {
                            {
                                RhythmAlbumSortMenuPill(
                                    options = RhythmAlbumSortOptions,
                                    selected = sort,
                                    direction = sortDirection,
                                    labels = orderText.sortLabels,
                                    onSelect = { sort = it },
                                    onToggleDirection = {
                                        sortDirection =
                                            if (sortDirection == SortDirection.ASCENDING) {
                                                SortDirection.DESCENDING
                                            } else {
                                                SortDirection.ASCENDING
                                            }
                                    },
                                )
                            }
                        } else {
                            null
                        },
                )
            }
        }
    }

    val albumSongKeys = remember(displayedSongs) { displayedSongs.playlistLazyItemKeys() }

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val isWide = maxWidth.widthBreakpoint >= AdaptiveWidthBreakpoint.EXPANDED
        Box(Modifier.fillMaxSize()) {
            if (isWide) {
                AdaptivePanes(
                    modifier =
                        Modifier
                            .fillMaxHeight()
                            .widthIn(max = ContentMaxWidth)
                            .fillMaxWidth()
                            .align(Alignment.TopCenter)
                            .padding(top = contentPadding.calculateTopPadding()),
                    firstPaneWidth = 376.dp,
                    spacing = 8.dp,
                    firstPane = {
                        Column(
                            modifier =
                                Modifier
                                    .fillMaxSize()
                                    .verticalScroll(rememberScrollState())
                                    .padding(horizontal = 20.dp, vertical = 12.dp),
                        ) {
                            header?.invoke()
                            heroBlock(true)
                            Spacer(Modifier.height(contentPadding.calculateBottomPadding()))
                        }
                    },
                    secondPane = {
                        LazyColumn(
                            state = listState,
                            contentPadding = PaddingValues(top = 8.dp, bottom = contentPadding.calculateBottomPadding() + 24.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.fillMaxSize(),
                        ) {
                            item(key = "album_controls") { controlsBlock() }
                            renderRhythmCollectionTracks(
                                displayedSongs = displayedSongs,
                                songKeys = albumSongKeys,
                                currentSongId = currentSongId,
                                currentQueueItemId = null,
                                currentSongOccurrenceKey = null,
                                isPlaying = isPlaying,
                                downloadedSongIds = downloadedSongIds,
                                showArtwork = false,
                                isTrackSelected = isTrackSelected,
                                trackTrailingContent = trackTrailingContent,
                                trackContainer = { song, content -> trackContainer(song, content) },
                                onTrackClick = { song, idx -> onTrackClick(song, displayedSongs, idx) },
                                onTrackMenuClick = { song, _ -> onTrackMenuClick(song) },
                                onTrackLongClick = onTrackLongClick?.let { long -> { song -> long(song, displayedSongs) } },
                                emptyQuery = effectiveQuery,
                            )
                            if (paginationContent != null) {
                                item(key = "album_pagination") { paginationContent() }
                            }
                            renderOtherAlbumVersions(
                                otherVersions = otherVersions,
                                title = text.otherVersions,
                                currentSongId = currentSongId,
                                isPlaying = isPlaying,
                                onAlbumClick = onAlbumClick,
                            )
                        }
                    },
                )
            } else {
                LazyColumn(
                    state = listState,
                    contentPadding =
                        PaddingValues(
                            top = contentPadding.calculateTopPadding(),
                            bottom = contentPadding.calculateBottomPadding() + 24.dp,
                        ),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.fillMaxSize(),
                ) {
                    header?.let { block -> item(key = "album_top_header") { block() } }
                    item(key = "album_hero") { heroBlock(false) }
                    item(key = "album_controls") { controlsBlock() }
                    renderRhythmCollectionTracks(
                        displayedSongs = displayedSongs,
                        songKeys = albumSongKeys,
                        currentSongId = currentSongId,
                        currentQueueItemId = null,
                        currentSongOccurrenceKey = null,
                        isPlaying = isPlaying,
                        downloadedSongIds = downloadedSongIds,
                        showArtwork = false,
                        isTrackSelected = isTrackSelected,
                        trackTrailingContent = trackTrailingContent,
                        trackContainer = { song, content -> trackContainer(song, content) },
                        onTrackClick = { song, idx -> onTrackClick(song, displayedSongs, idx) },
                        onTrackMenuClick = { song, _ -> onTrackMenuClick(song) },
                        onTrackLongClick = onTrackLongClick?.let { long -> { song -> long(song, displayedSongs) } },
                        emptyQuery = effectiveQuery,
                    )
                    if (paginationContent != null) {
                        item(key = "album_pagination") { paginationContent() }
                    }
                    renderOtherAlbumVersions(
                        otherVersions = otherVersions,
                        title = text.otherVersions,
                        currentSongId = currentSongId,
                        isPlaying = isPlaying,
                        onAlbumClick = onAlbumClick,
                    )
                }
            }

            if (!selectionActive && displayedSongs.size > 12) {
                ExpressiveScrollBar(
                    listState = listState,
                    modifier =
                        Modifier
                            .align(Alignment.CenterEnd)
                            .padding(
                                top = contentPadding.calculateTopPadding() + 8.dp,
                                bottom = contentPadding.calculateBottomPadding() + 8.dp,
                            ),
                )
            }
        }
    }
}

@Composable
fun RhythmPlaylistContent(
    playlist: PlaylistItem?,
    songs: List<SongItem>,
    text: PlaylistContentText,
    onPlayAll: () -> Unit,
    onShuffle: () -> Unit,
    onTrackClick: (SongItem, Int) -> Unit,
    onTrackMenuClick: (SongItem, Int) -> Unit,
    modifier: Modifier = Modifier,
    artworkSongs: List<SongItem> = songs,
    durationSongs: List<SongItem> = artworkSongs,
    hasMoreSongs: Boolean = false,
    hiddenSongCount: Int = 0,
    loadedSongCount: Int = artworkSongs.size + hiddenSongCount,
    previewThumbnail: String? = null,
    loadingHeader: (@Composable () -> Unit)? = null,
    paginationContent: (@Composable () -> Unit)? = null,
    onTrackLongClick: ((SongItem) -> Unit)? = null,
    fallbackIcon: ImageVector? = null,
    cover: DrawableResource? = null,
    isFavorite: Boolean = false,
    onFavorite: (() -> Unit)? = null,
    listState: LazyListState = rememberLazyListState(),
    preparedSongKeys: List<String>? = null,
    contentPadding: PaddingValues = PaddingValues(0.dp),
    currentSongId: String? = null,
    currentQueueItemId: String? = null,
    currentSongOccurrenceKey: String? = null,
    isPlaying: Boolean = false,
    suggestions: List<SongItem> = emptyList(),
    onAddSuggestion: ((SongItem) -> Unit)? = null,
    isAddingSuggestion: Boolean = false,
    suggestionFooter: (@Composable () -> Unit)? = null,
    downloadedSongIds: Set<String> = emptySet(),
    header: @Composable (() -> Unit)? = null,
    orderControls: @Composable (() -> Unit)? = null,
    aboveOrderControls: @Composable (() -> Unit)? = null,
    selectionActive: Boolean = false,
    emptyContent: @Composable (() -> Unit)? = null,
    reorderMode: Boolean = false,
    searchEnabled: Boolean = true,
    onArtistClick: ((String) -> Unit)? = null,
    trackContainer: @Composable (SongItem, Boolean, @Composable () -> Unit) -> Unit = { _, _, content -> content() },
    isTrackSelected: (SongItem) -> Boolean = { false },
    trackTrailingContent: (@Composable (SongItem, Int) -> Unit)? = null,
    onReorder: (fromIndex: Int, toIndex: Int) -> Unit = { _, _ -> },
    onReorderDragStarted: () -> Unit = {},
    onReorderFinished: () -> Unit = {},
    searchQuery: String = "",
    onSearchQueryChange: ((String) -> Unit)? = null,
    searchOpen: Boolean? = null,
    onSearchOpenChange: (Boolean) -> Unit = {},
    onMoreOptions: (() -> Unit)? = null,
    onAddSong: (() -> Unit)? = null,
) {
    val canEdit = playlist?.canEdit == true
    val effectiveAddSong = onAddSong.takeIf { canEdit }
    val headerPlaylist = remember(playlist, artworkSongs) { playlist?.withLocalArtwork(artworkSongs) }
    val reportedSongCount = playlist?.songCount?.takeIf { it.isNotBlank() }
    val totalSongLabel =
        reportedSongCount?.toIntOrNull()?.let { text.songCount(it) }
            ?: reportedSongCount
            ?: if (hasMoreSongs) {
                stringResource(Res.string.partial_song_count, text.songCount(loadedSongCount))
            } else {
                text.songCount(loadedSongCount)
            }
    val songCountWithHidden =
        if (hiddenSongCount > 0) {
            stringResource(
                Res.string.song_count_with_hidden,
                totalSongLabel,
                pluralStringResource(Res.plurals.n_hidden_song, hiddenSongCount, hiddenSongCount),
            )
        } else {
            totalSongLabel
        }
    val duration =
        remember(durationSongs, hasMoreSongs, loadedSongCount) { playlistTotalDuration(durationSongs, hasMoreSongs, loadedSongCount) }
    val durationText =
        duration?.takeIf { it > 0 }?.let { formatDuration(it * 1000L) }
            ?: playlist?.durationText?.takeIf(String::isNotBlank)
    val metadataLine = listOfNotNull(playlist?.viewCount, songCountWithHidden, durationText).joinToString(" • ")

    var internalSearchOpen by remember(playlist?.id) { mutableStateOf(searchQuery.isNotBlank()) }
    val isSearchOpen = searchOpen ?: internalSearchOpen
    val setSearchOpen: (Boolean) -> Unit = { if (searchOpen != null) onSearchOpenChange(it) else internalSearchOpen = it }
    var internalSearchQuery by remember(playlist?.id) { mutableStateOf("") }
    val effectiveQuery = onSearchQueryChange?.let { searchQuery } ?: internalSearchQuery
    val updateQuery: (String) -> Unit = { q ->
        if (onSearchQueryChange != null) onSearchQueryChange(q) else internalSearchQuery = q
    }
    val toggleSearch = {
        setSearchOpen(!isSearchOpen)
        if (isSearchOpen) updateQuery("")
    }
    NavigationBackHandler(enabled = isSearchOpen, onBack = toggleSearch)
    LaunchedEffect(reorderMode, isSearchOpen) {
        if (reorderMode && isSearchOpen) {
            setSearchOpen(false)
            updateQuery("")
        }
    }

    val displayedSongs =
        remember(songs, effectiveQuery, onSearchQueryChange == null) {
            if (onSearchQueryChange == null && effectiveQuery.isNotBlank()) {
                val term = effectiveQuery.trim()
                songs.filter { it.matchesSongQuery(term) }
            } else {
                songs
            }
        }
    val effectiveSuggestions = suggestions.takeIf { effectiveQuery.isBlank() }.orEmpty()
    val songKeys = preparedSongKeys ?: remember(displayedSongs) { displayedSongs.playlistLazyItemKeys() }

    val haptics = rememberMetrolistHaptics()
    val reorderableState: ReorderableLazyListState? =
        if (reorderMode) {
            rememberReorderableLazyListState(listState) { from, to ->
                val fromIndex = songKeys.indexOf(from.key)
                val toIndex = songKeys.indexOf(to.key)
                if (fromIndex in displayedSongs.indices && toIndex in displayedSongs.indices) {
                    listState.requestScrollToItem(listState.firstVisibleItemIndex, listState.firstVisibleItemScrollOffset)
                    haptics.perform(HapticEvent.DRAG_SNAP)
                    onReorder(fromIndex, toIndex)
                }
            }
        } else {
            null
        }
    LaunchedEffect(reorderableState?.isAnyItemDragging) {
        if (reorderableState != null && !reorderableState.isAnyItemDragging) {
            onReorderFinished()
        }
    }

    val heroThumbnail =
        headerPlaylist?.let { libraryArtwork(it.id, it.thumbnail, it.customThumbnail) }
            ?: previewThumbnail
            ?: playlist?.thumbnail
    val onAddToLibrary = onFavorite.takeUnless { playlist?.isEditable == true || playlist?.isLocal == true }
    val artworkShape = rememberRhythmExpressiveShapeFor(ExpressiveShapeTarget.PLAYLIST_ART, RoundedCornerShape(24.dp))

    val heroBlock: @Composable (Boolean) -> Unit = { isWide ->
        if (loadingHeader != null) {
            loadingHeader()
        } else {
            RhythmCollectionHeroSection(
                title = playlist?.title.orEmpty(),
                subtitle = playlist?.author?.takeIf(String::isNotBlank),
                metadata = metadataLine,
                description = playlist?.description,
                showMoreLabel = null,
                showLessLabel = null,
                thumbnailUrl = heroThumbnail,
                artworkShape = artworkShape,
                isWide = isWide,
                playLabel = text.play,
                shuffleLabel = text.shuffle,
                showPlayback = displayedSongs.isNotEmpty(),
                isFavorite = isFavorite,
                favoriteLabel = stringResource(if (isFavorite) Res.string.remove_from_library else Res.string.add_to_library),
                onPlayAll = onPlayAll,
                onShuffle = onShuffle,
                onFavorite = onAddToLibrary,
                onMoreOptions = onMoreOptions,
                onAddSong = effectiveAddSong,
                addSongLabel = stringResource(Res.string.add_a_song),
                onSubtitleClick =
                    playlist?.authorId?.takeIf { it.isNotBlank() }?.let { artistId ->
                        onArtistClick?.let { click -> { click(artistId) } }
                    },
                artworkContent = {
                    when {
                        cover != null -> {
                            Image(
                                painter = painterResource(cover),
                                contentDescription = playlist?.title,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize(),
                            )
                        }

                        headerPlaylist != null && !headerPlaylist.customThumbnail.isNullOrBlank() -> {
                            PlaylistCoverImage(
                                url = headerPlaylist.customThumbnail,
                                modifier = Modifier.fillMaxSize(),
                            )
                        }

                        headerPlaylist?.isLocal == true && headerPlaylist.artworkThumbnails.isNotEmpty() -> {
                            LocalPlaylistArtwork(
                                thumbnails = headerPlaylist.artworkThumbnails,
                                modifier = Modifier.fillMaxSize(),
                                fallbackUrl = previewThumbnail ?: headerPlaylist.thumbnail,
                            )
                        }

                        fallbackIcon != null && heroThumbnail == null -> {
                            Box(
                                modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.secondaryContainer),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = fallbackIcon,
                                    contentDescription = playlist?.title,
                                    tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                    modifier = Modifier.size(64.dp),
                                )
                            }
                        }

                        else -> {
                            PlaylistCoverImage(
                                url = heroThumbnail,
                                previewUrl = previewThumbnail,
                                modifier = Modifier.fillMaxSize(),
                            )
                        }
                    }
                },
            )
        }
    }

    val controlsBlock: @Composable () -> Unit = {
        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            aboveOrderControls?.invoke()
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                if (orderControls != null) {
                    Box(Modifier.weight(1f)) { orderControls() }
                } else {
                    Spacer(Modifier.weight(1f))
                }
                if (searchEnabled && !reorderMode && searchOpen == null) {
                    FilledTonalIconButton(
                        onClick = toggleSearch,
                        shapes = IconButtonDefaults.shapes(),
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
                        modifier = Modifier.size(38.dp).tvFocusHighlight(CircleShape),
                    ) {
                        Icon(
                            imageVector = if (isSearchOpen) MetrolistIcons.Default.Close else MetrolistIcons.Outlined.Search,
                            contentDescription = stringResource(Res.string.search_songs),
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
            }
            AnimatedVisibility(
                visible = isSearchOpen,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically(),
            ) {
                RhythmSearchPillBar(
                    query = effectiveQuery,
                    onQueryChange = updateQuery,
                    placeholder = stringResource(Res.string.search_songs),
                    trailingActionIcon = MetrolistIcons.Default.Close,
                    trailingActionDescription = stringResource(Res.string.search_songs),
                    onTrailingActionClick = toggleSearch,
                )
            }
        }
    }

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val isWide = maxWidth.widthBreakpoint >= AdaptiveWidthBreakpoint.EXPANDED
        Box(Modifier.fillMaxSize()) {
            if (isWide) {
                AdaptivePanes(
                    modifier =
                        Modifier
                            .fillMaxHeight()
                            .widthIn(max = ContentMaxWidth)
                            .fillMaxWidth()
                            .align(Alignment.TopCenter)
                            .padding(top = contentPadding.calculateTopPadding()),
                    firstPaneWidth = 376.dp,
                    spacing = 8.dp,
                    firstPane = {
                        Column(
                            modifier =
                                Modifier
                                    .fillMaxSize()
                                    .verticalScroll(rememberScrollState())
                                    .padding(horizontal = 20.dp, vertical = 12.dp),
                        ) {
                            header?.invoke()
                            heroBlock(true)
                            Spacer(Modifier.height(contentPadding.calculateBottomPadding()))
                        }
                    },
                    secondPane = {
                        LazyColumn(
                            state = listState,
                            contentPadding = PaddingValues(top = 8.dp, bottom = contentPadding.calculateBottomPadding() + 24.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.fillMaxSize(),
                        ) {
                            if (loadingHeader == null) {
                                item(key = "playlist_controls") { controlsBlock() }
                            }
                            if (displayedSongs.isEmpty() && emptyContent != null && effectiveQuery.isBlank()) {
                                item(key = "playlist_empty") {
                                    Box(Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) { emptyContent() }
                                }
                            } else {
                                renderRhythmCollectionTracks(
                                    displayedSongs = displayedSongs,
                                    songKeys = songKeys,
                                    currentSongId = currentSongId,
                                    currentQueueItemId = currentQueueItemId,
                                    currentSongOccurrenceKey = currentSongOccurrenceKey,
                                    isPlaying = isPlaying,
                                    downloadedSongIds = downloadedSongIds,
                                    showArtwork = true,
                                    reorderableState = reorderableState,
                                    onReorderDragStarted = onReorderDragStarted,
                                    isTrackSelected = isTrackSelected,
                                    trackTrailingContent = trackTrailingContent,
                                    trackContainer = { song, content -> trackContainer(song, false, content) },
                                    onTrackClick = onTrackClick,
                                    onTrackMenuClick = onTrackMenuClick,
                                    onTrackLongClick = onTrackLongClick,
                                    emptyQuery = effectiveQuery,
                                )
                            }
                            if (paginationContent != null) {
                                item(key = "playlist_pagination") { paginationContent() }
                            }
                            renderPlaylistSuggestions(
                                suggestions = effectiveSuggestions,
                                title = text.suggestions,
                                currentSongId = currentSongId,
                                isPlaying = isPlaying,
                                baseTrackCount = displayedSongs.size,
                                downloadedSongIds = downloadedSongIds,
                                onTrackClick = onTrackClick,
                                onTrackMenuClick = onTrackMenuClick,
                                onAddSuggestion = onAddSuggestion,
                                isAddingSuggestion = isAddingSuggestion,
                                suggestionFooter = suggestionFooter,
                                trackContainer = { song, content -> trackContainer(song, true, content) },
                            )
                        }
                    },
                )
            } else {
                LazyColumn(
                    state = listState,
                    contentPadding =
                        PaddingValues(
                            top = contentPadding.calculateTopPadding(),
                            bottom = contentPadding.calculateBottomPadding() + 24.dp,
                        ),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.fillMaxSize(),
                ) {
                    header?.let { block -> item(key = "playlist_top_header") { block() } }
                    item(key = "playlist_hero") { heroBlock(false) }
                    if (loadingHeader == null) {
                        item(key = "playlist_controls") { controlsBlock() }
                    }
                    if (displayedSongs.isEmpty() && emptyContent != null && effectiveQuery.isBlank()) {
                        item(key = "playlist_empty") {
                            Box(Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) { emptyContent() }
                        }
                    } else {
                        renderRhythmCollectionTracks(
                            displayedSongs = displayedSongs,
                            songKeys = songKeys,
                            currentSongId = currentSongId,
                            currentQueueItemId = currentQueueItemId,
                            currentSongOccurrenceKey = currentSongOccurrenceKey,
                            isPlaying = isPlaying,
                            downloadedSongIds = downloadedSongIds,
                            showArtwork = true,
                            reorderableState = reorderableState,
                            onReorderDragStarted = onReorderDragStarted,
                            isTrackSelected = isTrackSelected,
                            trackTrailingContent = trackTrailingContent,
                            trackContainer = { song, content -> trackContainer(song, false, content) },
                            onTrackClick = onTrackClick,
                            onTrackMenuClick = onTrackMenuClick,
                            onTrackLongClick = onTrackLongClick,
                            emptyQuery = effectiveQuery,
                        )
                    }
                    if (paginationContent != null) {
                        item(key = "playlist_pagination") { paginationContent() }
                    }
                    renderPlaylistSuggestions(
                        suggestions = effectiveSuggestions,
                        title = text.suggestions,
                        currentSongId = currentSongId,
                        isPlaying = isPlaying,
                        baseTrackCount = displayedSongs.size,
                        downloadedSongIds = downloadedSongIds,
                        onTrackClick = onTrackClick,
                        onTrackMenuClick = onTrackMenuClick,
                        onAddSuggestion = onAddSuggestion,
                        isAddingSuggestion = isAddingSuggestion,
                        suggestionFooter = suggestionFooter,
                        trackContainer = { song, content -> trackContainer(song, true, content) },
                    )
                }
            }

            if (!selectionActive && !reorderMode && displayedSongs.size > 15) {
                ExpressiveScrollBar(
                    listState = listState,
                    modifier =
                        Modifier
                            .align(Alignment.CenterEnd)
                            .padding(
                                top = contentPadding.calculateTopPadding() + 8.dp,
                                bottom = contentPadding.calculateBottomPadding() + 8.dp,
                            ),
                )
            }
        }
    }
}

@Composable
private fun RhythmCollectionHeroSection(
    title: String,
    subtitle: String?,
    metadata: String,
    description: String?,
    showMoreLabel: String?,
    showLessLabel: String?,
    thumbnailUrl: String?,
    artworkShape: androidx.compose.ui.graphics.Shape,
    isWide: Boolean,
    playLabel: String,
    shuffleLabel: String,
    showPlayback: Boolean,
    isFavorite: Boolean,
    favoriteLabel: String,
    onPlayAll: () -> Unit,
    onShuffle: () -> Unit,
    onFavorite: (() -> Unit)?,
    onMoreOptions: (() -> Unit)?,
    onAddSong: (() -> Unit)? = null,
    addSongLabel: String? = null,
    onSubtitleClick: (() -> Unit)? = null,
    onArtworkClick: (() -> Unit)? = null,
    artworkContent: @Composable () -> Unit,
) {
    val background = MaterialTheme.colorScheme.background
    val artworkSize = if (isWide) 224.dp else 196.dp

    Box(modifier = Modifier.fillMaxWidth()) {
        if (!isWide && !thumbnailUrl.isNullOrBlank()) {
            Box(modifier = Modifier.matchParentSize()) {
                if (!supportsNativeBlur()) {
                    BlurredArtworkBackground(
                        url = thumbnailUrl,
                        modifier = Modifier.fillMaxSize().graphicsLayer(alpha = 0.28f),
                        blurRadiusPx = with(LocalDensity.current) { 56.dp.toPx() },
                        crossfade = true,
                    )
                } else {
                    AsyncImage(
                        url = thumbnailUrl,
                        modifier =
                            Modifier
                                .fillMaxSize()
                                .artworkBlur(56.dp, background)
                                .graphicsLayer(alpha = 0.28f),
                        contentScale = ContentScale.Crop,
                    )
                }
                Box(
                    modifier =
                        Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors =
                                        listOf(
                                            background.copy(alpha = 0.3f),
                                            background.copy(alpha = 0.85f),
                                            background,
                                        ),
                                ),
                            ),
                )
            }
        }

        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 14.dp),
            horizontalAlignment = if (isWide) Alignment.Start else Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Surface(
                shape = artworkShape,
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                shadowElevation = safeRhythmShadowElevation(artworkShape, 4.dp),
                border =
                    if (isNonConvexRhythmOutline(artworkShape)) {
                        BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))
                    } else {
                        null
                    },
                modifier =
                    Modifier
                        .size(artworkSize)
                        .clip(artworkShape)
                        .then(if (onArtworkClick != null) Modifier.clickable(onClick = onArtworkClick) else Modifier),
            ) {
                artworkContent()
            }

            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = if (isWide) Alignment.Start else Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground,
                    textAlign = if (isWide) TextAlign.Start else TextAlign.Center,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )

                subtitle?.let { sub ->
                    Text(
                        text = sub,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color =
                            if (onSubtitleClick !=
                                null
                            ) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                        textAlign = if (isWide) TextAlign.Start else TextAlign.Center,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = if (onSubtitleClick != null) Modifier.clickable(onClick = onSubtitleClick) else Modifier,
                    )
                }

                if (metadata.isNotBlank()) {
                    Text(
                        text = metadata,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = if (isWide) TextAlign.Start else TextAlign.Center,
                    )
                }
            }

            description?.takeIf(String::isNotBlank)?.let { desc ->
                if (showMoreLabel != null && showLessLabel != null) {
                    ExpandableText(
                        text = desc,
                        showMoreText = showMoreLabel,
                        showLessText = showLessLabel,
                        collapsedMaxLines = 2,
                        modifier = Modifier.fillMaxWidth(),
                    )
                } else {
                    Text(
                        text = desc,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = if (isWide) TextAlign.Start else TextAlign.Center,
                    )
                }
            }

            val showActionRow = showPlayback || onFavorite != null || onMoreOptions != null
            if (showActionRow) {
                RhythmGroupedButton(
                    size = RhythmButtonSize.Medium,
                    isFillMaxWidth = true,
                ) {
                    if (showPlayback) {
                        RhythmButtonWeighted(
                            onClick = onPlayAll,
                            type = RhythmButtonType.Filled,
                            size = RhythmButtonSize.Medium,
                            text = playLabel,
                            icon = MetrolistIcons.Filled.PlayArrow,
                            isFirst = true,
                            isLast = false,
                        )
                        RhythmButtonWeighted(
                            onClick = onShuffle,
                            type = RhythmButtonType.Tonal,
                            size = RhythmButtonSize.Medium,
                            text = shuffleLabel,
                            icon = MetrolistIcons.Rounded.Shuffle,
                            isFirst = false,
                            isLast = onFavorite == null && onMoreOptions == null && onAddSong == null,
                        )
                    }
                    onFavorite?.let { toggleFav ->
                        RhythmButtonWeighted(
                            onClick = toggleFav,
                            selected = isFavorite,
                            type = if (isFavorite) RhythmButtonType.Filled else RhythmButtonType.Tonal,
                            size = RhythmButtonSize.Medium,
                            icon = if (isFavorite) MetrolistIcons.Filled.Favorite else MetrolistIcons.Outlined.FavoriteBorder,
                            contentDescription = favoriteLabel,
                            isFirst = !showPlayback,
                            isLast = onMoreOptions == null && onAddSong == null,
                            useWeight = false,
                        )
                    }
                    onAddSong?.let { addSong ->
                        RhythmButtonWeighted(
                            onClick = addSong,
                            type = RhythmButtonType.Tonal,
                            size = RhythmButtonSize.Medium,
                            icon = MetrolistIcons.Filled.Add,
                            contentDescription = addSongLabel,
                            isFirst = !showPlayback && onFavorite == null,
                            isLast = onMoreOptions == null,
                            useWeight = false,
                        )
                    }
                    onMoreOptions?.let { more ->
                        RhythmButtonWeighted(
                            onClick = more,
                            type = RhythmButtonType.Tonal,
                            size = RhythmButtonSize.Medium,
                            icon = MetrolistIcons.Default.MoreVert,
                            contentDescription = stringResource(Res.string.more_options),
                            isFirst = !showPlayback && onFavorite == null && onAddSong == null,
                            isLast = true,
                            useWeight = false,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun RhythmCollectionControlsRow(
    isSearchOpen: Boolean,
    query: String,
    onQueryChange: (String) -> Unit,
    onSearchToggle: (() -> Unit)?,
    searchPlaceholder: String,
    sortControls: (@Composable () -> Unit)?,
) {
    Column(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            if (sortControls != null) {
                Box(Modifier.weight(1f)) { sortControls() }
            } else {
                Spacer(Modifier.weight(1f))
            }
            onSearchToggle?.let { toggle ->
                FilledTonalIconButton(
                    onClick = toggle,
                    shapes = IconButtonDefaults.shapes(),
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
                    modifier = Modifier.size(38.dp).tvFocusHighlight(CircleShape),
                ) {
                    Icon(
                        imageVector = if (isSearchOpen) MetrolistIcons.Default.Close else MetrolistIcons.Outlined.Search,
                        contentDescription = searchPlaceholder,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
        }

        AnimatedVisibility(
            visible = isSearchOpen,
            enter = fadeIn() + expandVertically(),
            exit = fadeOut() + shrinkVertically(),
        ) {
            RhythmSearchPillBar(
                query = query,
                onQueryChange = onQueryChange,
                placeholder = searchPlaceholder,
                trailingActionIcon = MetrolistIcons.Default.Close,
                trailingActionDescription = searchPlaceholder,
                onTrailingActionClick = onSearchToggle,
            )
        }
    }
}

@Composable
private fun RhythmAlbumSortMenuPill(
    options: List<PlaylistSongSort>,
    selected: PlaylistSongSort,
    direction: SortDirection,
    labels: Map<PlaylistSongSort, String>,
    onSelect: (PlaylistSongSort) -> Unit,
    onToggleDirection: () -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }
    val ascending = direction == SortDirection.ASCENDING

    Box {
        RhythmGroupedButton(size = RhythmButtonSize.Small, isFillMaxWidth = false) {
            RhythmButtonWeighted(
                onClick = { expanded = true },
                type = RhythmButtonType.Tonal,
                size = RhythmButtonSize.Small,
                text = labels[selected] ?: selected.name,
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

        DropdownMenuPopup(expanded = expanded, onDismissRequest = { expanded = false }) {
            DropdownMenuGroup(shapes = MenuDefaults.groupShape(0, 1)) {
                options.forEachIndexed { idx, option ->
                    DropdownMenuItem(
                        onClick = {
                            onSelect(option)
                            expanded = false
                        },
                        text = { Text(labels[option] ?: option.name) },
                        shape = groupedMenuItemShapes(idx, options.size).shape,
                        trailingContent =
                            if (option == selected) {
                                { Icon(MetrolistIcons.Filled.Check, contentDescription = null) }
                            } else {
                                null
                            },
                    )
                }
            }
        }
    }
}

private fun LazyListScope.renderRhythmCollectionTracks(
    displayedSongs: List<SongItem>,
    songKeys: List<String>,
    currentSongId: String?,
    currentQueueItemId: String?,
    currentSongOccurrenceKey: String?,
    isPlaying: Boolean,
    downloadedSongIds: Set<String>,
    showArtwork: Boolean,
    reorderableState: ReorderableLazyListState? = null,
    onReorderDragStarted: () -> Unit = {},
    isTrackSelected: (SongItem) -> Boolean,
    trackTrailingContent: (@Composable (SongItem, Int) -> Unit)?,
    trackContainer: @Composable (SongItem, @Composable () -> Unit) -> Unit,
    onTrackClick: (SongItem, Int) -> Unit,
    onTrackMenuClick: (SongItem, Int) -> Unit,
    onTrackLongClick: ((SongItem) -> Unit)?,
    emptyQuery: String,
) {
    if (displayedSongs.isEmpty() && emptyQuery.isNotBlank()) {
        item(key = "collection_no_results") {
            Box(Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                Text(
                    text = stringResource(Res.string.search_no_results),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        return
    }

    itemsIndexed(
        items = displayedSongs,
        key = { index, _ -> songKeys[index] },
        contentType = { _, _ -> "collection_song" },
    ) { index, song ->
        val matchesOccurrence =
            currentSongOccurrenceKey != null && song.playlistOccurrenceId == currentSongOccurrenceKey
        val matchesQueueItem =
            currentQueueItemId != null && song.originalQueueItemId == currentQueueItemId
        val isCurrent = matchesOccurrence || matchesQueueItem || song.id == currentSongId
        val isDownloaded = song.id in downloadedSongIds

        val rowBlock: @Composable (Modifier) -> Unit = { dragHandleModifier ->
            Box(Modifier.padding(horizontal = 16.dp)) {
                trackContainer(song) {
                    RhythmSongRow(
                        song = song,
                        isCurrent = isCurrent,
                        isPlaying = isPlaying,
                        trackNumber = if (!showArtwork) index + 1 else null,
                        showArtwork = showArtwork,
                        isDownloaded = isDownloaded,
                        isSelected = isTrackSelected(song),
                        indexInGroup = index,
                        groupSize = displayedSongs.size,
                        onClick = { onTrackClick(song, index) },
                        onLongClick = onTrackLongClick?.let { handler -> { handler(song) } },
                        trailingContent = {
                            if (reorderableState != null) {
                                Icon(
                                    imageVector = MetrolistIcons.Outlined.DragHandle,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = dragHandleModifier.padding(end = 6.dp).size(20.dp),
                                )
                            } else {
                                trackTrailingContent?.invoke(song, index)
                            }
                        },
                    )
                }
            }
        }

        if (reorderableState != null) {
            ReorderableItem(reorderableState, key = songKeys[index]) {
                val handleMod = Modifier.draggableHandle(onDragStarted = { onReorderDragStarted() })
                rowBlock(handleMod)
            }
        } else {
            rowBlock(Modifier)
        }
    }
}

private fun LazyListScope.renderPlaylistSuggestions(
    suggestions: List<SongItem>,
    title: String,
    currentSongId: String?,
    isPlaying: Boolean,
    baseTrackCount: Int,
    downloadedSongIds: Set<String>,
    onTrackClick: (SongItem, Int) -> Unit,
    onTrackMenuClick: (SongItem, Int) -> Unit,
    onAddSuggestion: ((SongItem) -> Unit)?,
    isAddingSuggestion: Boolean,
    suggestionFooter: (@Composable () -> Unit)?,
    trackContainer: @Composable (SongItem, @Composable () -> Unit) -> Unit,
) {
    if (suggestions.isEmpty() && suggestionFooter == null) return
    item(key = "suggestions_header") {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp).padding(top = 18.dp, bottom = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.weight(1f),
            )
        }
    }

    itemsIndexed(
        items = suggestions,
        key = { idx, song -> "suggestion_${song.id}_$idx" },
        contentType = { _, _ -> "suggestion_song" },
    ) { idx, song ->
        val isCurrent = song.id == currentSongId
        Box(Modifier.padding(horizontal = 16.dp)) {
            trackContainer(song) {
                RhythmSongRow(
                    song = song,
                    isCurrent = isCurrent,
                    isPlaying = isPlaying,
                    showArtwork = true,
                    isDownloaded = song.id in downloadedSongIds,
                    indexInGroup = idx,
                    groupSize = suggestions.size,
                    onClick = { onTrackClick(song, baseTrackCount + idx) },
                    onLongClick = { onTrackMenuClick(song, baseTrackCount + idx) },
                    trailingContent = {
                        onAddSuggestion?.let { add ->
                            FilledTonalIconButton(
                                onClick = { add(song) },
                                enabled = !isAddingSuggestion,
                                shapes = IconButtonDefaults.shapes(),
                                modifier = Modifier.size(34.dp),
                            ) {
                                if (isAddingSuggestion) {
                                    ContainedLoadingIndicator(modifier = Modifier.size(16.dp))
                                } else {
                                    Icon(
                                        imageVector = MetrolistIcons.Filled.Add,
                                        contentDescription = stringResource(Res.string.add),
                                        modifier = Modifier.size(18.dp),
                                    )
                                }
                            }
                        }
                    },
                )
            }
        }
    }

    suggestionFooter?.let { footer ->
        item(key = "suggestions_footer") {
            Box(Modifier.fillMaxWidth().padding(12.dp), contentAlignment = Alignment.Center) {
                footer()
            }
        }
    }
}

private fun LazyListScope.renderOtherAlbumVersions(
    otherVersions: List<AlbumItem>,
    title: String,
    currentSongId: String?,
    isPlaying: Boolean,
    onAlbumClick: (String) -> Unit,
) {
    if (otherVersions.isEmpty()) return
    item(key = "other_versions_header") {
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp).padding(top = 18.dp, bottom = 6.dp),
        )
    }
    item(key = "other_versions_carousel") {
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            itemsIndexed(
                items = otherVersions,
                key = { idx, album -> "other_version_${album.id}_$idx" },
            ) { _, album ->
                RhythmMediaGridCard(
                    item = album,
                    isCurrent = false,
                    isPlaying = false,
                    onClick = {
                        CollectionPreviews.record(album)
                        onAlbumClick(album.id)
                    },
                    modifier = Modifier.width(152.dp),
                )
            }
        }
    }
}
