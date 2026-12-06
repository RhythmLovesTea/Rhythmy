/*
 * Metrolist Project (C) 2026
 * Adapted from Rhythm UniversalSearchScreen for Metrolist's YouTube Music Search (GPL-3.0)
 */

@file:OptIn(
    ExperimentalFoundationApi::class,
    ExperimentalMaterial3Api::class,
    ExperimentalMaterial3ExpressiveApi::class,
)

package com.metrolist.android.ui.rhythm.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.EnterExitState
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.focusGroup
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ContainedLoadingIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.focusRestorer
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.metrolist.android.ui.rhythm.components.RhythmButtonSize
import com.metrolist.android.ui.rhythm.components.RhythmButtonType
import com.metrolist.android.ui.rhythm.components.RhythmButtonWeighted
import com.metrolist.android.ui.rhythm.components.RhythmFilterPillRow
import com.metrolist.android.ui.rhythm.components.RhythmGroupedButton
import com.metrolist.android.ui.rhythm.components.RhythmMediaRow
import com.metrolist.android.ui.rhythm.components.RhythmSearchPillBar
import com.metrolist.android.ui.rhythm.components.rhythmGroupRowShape
import com.metrolist.android.ui.rhythm.components.rhythmMediaSubtitle
import com.metrolist.android.ui.rhythm.theme.ExpressiveMaterialShape
import com.metrolist.android.ui.rhythm.theme.ExpressiveShapeTarget
import com.metrolist.android.ui.rhythm.theme.RhythmShapes
import com.metrolist.android.ui.rhythm.theme.rememberRhythmExpressiveShape
import com.metrolist.android.ui.rhythm.theme.rememberRhythmExpressiveShapeFor
import com.metrolist.shared.generated.resources.Res
import com.metrolist.shared.generated.resources.more_options
import com.metrolist.shared.generated.resources.retry
import com.metrolist.shared.generated.resources.search_load_more_failed
import com.metrolist.shared.generated.resources.search_online_failed
import com.metrolist.shared.generated.resources.youtube_request_failed
import com.metrolist.shared.model.AlbumItem
import com.metrolist.shared.model.ArtistItem
import com.metrolist.shared.model.EpisodeItem
import com.metrolist.shared.model.PlaylistItem
import com.metrolist.shared.model.PodcastItem
import com.metrolist.shared.model.SearchFilter
import com.metrolist.shared.model.SearchSuggestions
import com.metrolist.shared.model.SearchSummary
import com.metrolist.shared.model.SongItem
import com.metrolist.shared.model.YTItem
import com.metrolist.shared.model.filterAvailableSearchFilters
import com.metrolist.shared.model.isVideoShelf
import com.metrolist.shared.settings.Settings
import com.metrolist.shared.ui.components.BlurredArtworkBackground
import com.metrolist.shared.ui.components.CollectionPreviews
import com.metrolist.shared.ui.components.VideoShelf
import com.metrolist.shared.ui.components.images.AsyncImage
import com.metrolist.shared.ui.haptics.HapticEvent
import com.metrolist.shared.ui.haptics.rememberMetrolistHaptics
import com.metrolist.shared.ui.icons.MetrolistIcons
import com.metrolist.shared.ui.localizedYouTubeRequestError
import com.metrolist.shared.ui.navigation.ContentMaxWidth
import com.metrolist.shared.ui.navigation.acceptsInput
import com.metrolist.shared.ui.navigation.blockInput
import com.metrolist.shared.ui.navigation.rememberNavigationMotion
import com.metrolist.shared.ui.screens.SearchContentText
import com.metrolist.shared.ui.screens.SearchScreenText
import com.metrolist.shared.ui.tv.RequestTvFocus
import com.metrolist.shared.ui.tv.tvFocusHighlight
import com.metrolist.shared.ui.utils.artworkBlur
import com.metrolist.shared.ui.utils.supportsNativeBlur
import com.metrolist.shared.viewmodels.SearchPresentation
import com.metrolist.shared.viewmodels.SearchViewModel.SearchUiState
import com.metrolist.shared.viewmodels.searchPresentation
import kotlinx.coroutines.flow.distinctUntilChanged
import org.jetbrains.compose.resources.stringResource

@Composable
fun RhythmSearchScreen(
    uiState: SearchUiState,
    text: SearchScreenText,
    onQueryChange: (String) -> Unit,
    onSearch: (String) -> Unit,
    onBack: () -> Unit,
    onItemClick: (YTItem) -> Unit,
    onItemLongClick: (YTItem) -> Unit,
    onSongSave: (SongItem) -> Unit,
    onHistoryItemClick: (String) -> Unit,
    onHistoryItemInsert: (String) -> Unit,
    onClearHistory: () -> Unit,
    onFilterSelected: (SearchFilter?) -> Unit,
    onLoadMore: () -> Unit,
    onRetryLoadMore: () -> Unit,
    modifier: Modifier = Modifier,
    onVideoItemClick: (YTItem) -> Unit = onItemClick,
    onRemoveHistoryItem: (String) -> Unit = {},
    onRemoveRecentItem: (YTItem) -> Unit = {},
    onClearRecentItems: () -> Unit = {},
    currentSongId: String? = null,
    isPlaying: Boolean = false,
    contentPadding: PaddingValues = PaddingValues(0.dp),
    onArtistClick: ((String) -> Unit)? = null,
    onAlbumClick: ((String) -> Unit)? = null,
    onShuffleClick: (YTItem) -> Unit = {},
    onMixClick: (YTItem) -> Unit = {},
    itemContainer: @Composable (YTItem, @Composable () -> Unit) -> Unit = { _, content -> content() },
    onAlbumPlay: ((AlbumItem) -> Unit)? = null,
    onMicrophoneClick: () -> Unit = {},
    focusRequester: FocusRequester = remember { FocusRequester() },
    searchBarEndPadding: Dp = 0.dp,
    listState: LazyListState = rememberLazyListState(),
) {
    val contentText = text.contentText
    val query = uiState.query
    val isQuerySubmitted = uiState.isQuerySubmitted
    val contentState = searchPresentation(query, isQuerySubmitted)
    val motion = rememberNavigationMotion()

    Column(modifier = modifier.fillMaxSize()) {
        RhythmSearchPillBar(
            query = query,
            onQueryChange = onQueryChange,
            placeholder = text.searchPlaceholder,
            onSearch = { onSearch(query) },
            onBackClick = onBack,
            focusRequester = focusRequester,
            trailingActionIcon =
                if (Settings.shared.voiceSearchEnabled) {
                    MetrolistIcons.Rounded.Mic
                } else {
                    MetrolistIcons.Outlined.AudioCapture
                },
            trailingActionDescription = text.microphoneContentDescription,
            onTrailingActionClick = onMicrophoneClick,
            modifier =
                Modifier
                    .padding(start = 16.dp, end = 16.dp + searchBarEndPadding, top = 8.dp, bottom = 6.dp),
        )

        AnimatedContent(
            targetState = contentState,
            transitionSpec = { motion.transition() },
            modifier = Modifier.weight(1f).fillMaxWidth(),
            label = "rhythmSearchContent",
        ) { state ->
            Box(Modifier.fillMaxSize().blockInput(!transition.acceptsInput(EnterExitState.Visible))) {
                when (state) {
                    SearchPresentation.SUGGESTIONS -> {
                        RhythmSearchSuggestionsList(
                            suggestions = uiState.searchSuggestions,
                            text = contentText,
                            onSuggestionClick = onHistoryItemClick,
                            onSuggestionInsert = onHistoryItemInsert,
                            onItemClick = onItemClick,
                            bottomContentPadding = contentPadding.calculateBottomPadding(),
                        )
                    }

                    SearchPresentation.IDLE -> {
                        RhythmSearchIdleContent(
                            recentSearchItems = if (Settings.shared.hideRecentSearches) emptyList() else uiState.recentSearchItems,
                            searchHistory = uiState.searchHistory,
                            isClearingSearchHistory = uiState.isClearingSearchHistory,
                            text = contentText,
                            bottomContentPadding = contentPadding.calculateBottomPadding(),
                            onRecentItemClick = onItemClick,
                            onVideoItemClick = onVideoItemClick,
                            onItemLongClick = onItemLongClick,
                            onHistoryItemClick = onHistoryItemClick,
                            onHistoryItemInsert = onHistoryItemInsert,
                            onRemoveHistoryItem = onRemoveHistoryItem,
                            onClearHistory = onClearHistory,
                            onRemoveRecentItem = onRemoveRecentItem,
                            onClearRecentItems = onClearRecentItems,
                        )
                    }

                    SearchPresentation.RESULTS -> {
                        RhythmSearchResultsList(
                            uiState = uiState,
                            text = contentText,
                            listState = listState,
                            currentSongId = currentSongId,
                            isPlaying = isPlaying,
                            bottomContentPadding = contentPadding.calculateBottomPadding(),
                            onFilterSelected = onFilterSelected,
                            onItemClick = if (uiState.selectedFilter == SearchFilter.VIDEO) onVideoItemClick else onItemClick,
                            onVideoItemClick = onVideoItemClick,
                            onItemLongClick = onItemLongClick,
                            onSongSave = onSongSave,
                            onLoadMore = onLoadMore,
                            onRetryLoadMore = onRetryLoadMore,
                            onShuffleClick = onShuffleClick,
                            onMixClick = onMixClick,
                            itemContainer = itemContainer,
                            onAlbumPlay = onAlbumPlay,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun RhythmSearchIdleContent(
    recentSearchItems: List<YTItem>,
    searchHistory: List<String>,
    isClearingSearchHistory: Boolean,
    text: SearchContentText,
    bottomContentPadding: Dp,
    onRecentItemClick: (YTItem) -> Unit,
    onVideoItemClick: (YTItem) -> Unit,
    onItemLongClick: (YTItem) -> Unit,
    onHistoryItemClick: (String) -> Unit,
    onHistoryItemInsert: (String) -> Unit,
    onRemoveHistoryItem: (String) -> Unit,
    onClearHistory: () -> Unit,
    onRemoveRecentItem: (YTItem) -> Unit,
    onClearRecentItems: () -> Unit,
) {
    var historyItemToRemove by remember { mutableStateOf<String?>(null) }
    var recentItemToRemove by remember { mutableStateOf<YTItem?>(null) }
    var confirmClearHistory by remember { mutableStateOf(false) }
    var confirmClearRecent by remember { mutableStateOf(false) }

    historyItemToRemove?.let { query ->
        RhythmSearchConfirmDialog(
            title = text.removeRecentSearchQuestion,
            body = text.removeRecentSearchDescription(query),
            confirmLabel = text.delete,
            cancelLabel = text.cancel,
            onConfirm = {
                onRemoveHistoryItem(query)
                historyItemToRemove = null
            },
            onDismiss = { historyItemToRemove = null },
        )
    }

    recentItemToRemove?.let { item ->
        RhythmSearchConfirmDialog(
            title = text.removeFromRecentQuestion,
            body = text.removeRecentItemDescription(item.title),
            confirmLabel = text.delete,
            cancelLabel = text.cancel,
            onConfirm = {
                onRemoveRecentItem(item)
                recentItemToRemove = null
            },
            onDismiss = { recentItemToRemove = null },
        )
    }

    if (confirmClearHistory) {
        RhythmSearchConfirmDialog(
            title = text.clearRecentSearchesQuestion,
            body = text.deleteAllRecentSearchesQuestion,
            confirmLabel = text.clear,
            cancelLabel = text.cancel,
            onConfirm = {
                onClearHistory()
                confirmClearHistory = false
            },
            onDismiss = { confirmClearHistory = false },
        )
    }

    if (confirmClearRecent) {
        RhythmSearchConfirmDialog(
            title = text.clearRecentFromSearchesQuestion,
            body = text.deleteAllRecentFromSearchesQuestion,
            confirmLabel = text.clear,
            cancelLabel = text.cancel,
            onConfirm = {
                onClearRecentItems()
                confirmClearRecent = false
            },
            onDismiss = { confirmClearRecent = false },
        )
    }

    if (searchHistory.isEmpty() && recentSearchItems.isEmpty()) {
        val badgeShape = rememberRhythmExpressiveShape(ExpressiveMaterialShape.COOKIE_9)
        Box(
            modifier = Modifier.fillMaxSize().padding(bottom = bottomContentPadding),
            contentAlignment = Alignment.Center,
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.padding(horizontal = 32.dp),
            ) {
                Surface(
                    shape = badgeShape,
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    modifier = Modifier.size(96.dp),
                ) {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = MetrolistIcons.Outlined.Search,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.size(40.dp),
                        )
                    }
                }
                Text(
                    text = text.startTypingToSearch,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        return
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(top = 8.dp, bottom = 24.dp + bottomContentPadding),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        if (searchHistory.isNotEmpty()) {
            item(key = "history_header") {
                RhythmSearchSectionHeader(
                    title = text.recentSearches,
                    actionLabel = text.clear,
                    actionEnabled = !isClearingSearchHistory,
                    onActionClick = { confirmClearHistory = true },
                )
            }
            itemsIndexed(searchHistory, key = { index, q -> "history_${q}_$index" }) { index, query ->
                RhythmHistoryQueryRow(
                    query = query,
                    index = index,
                    count = searchHistory.size,
                    insertDescription = text.useSuggestion,
                    onClick = { onHistoryItemClick(query) },
                    onInsertClick = { onHistoryItemInsert(query) },
                    onLongClick = { historyItemToRemove = query },
                    modifier = Modifier.padding(horizontal = 16.dp),
                )
            }
        }

        if (recentSearchItems.isNotEmpty()) {
            item(key = "recent_header") {
                Spacer(Modifier.height(10.dp))
                RhythmSearchSectionHeader(
                    title = text.recentFromSearches,
                    actionLabel = text.clear,
                    actionEnabled = true,
                    onActionClick = { confirmClearRecent = true },
                )
            }
            if (recentSearchItems.isVideoShelf()) {
                item(key = "recent_videos") {
                    VideoShelf(
                        items = recentSearchItems.take(10),
                        onItemClick = onVideoItemClick,
                        onItemLongClick = onItemLongClick,
                    )
                }
            } else {
                itemsIndexed(
                    items = recentSearchItems,
                    key = { index, item -> "recent_${item.id}_$index" },
                ) { index, item ->
                    RhythmMediaRow(
                        item = item,
                        indexInGroup = index,
                        groupSize = recentSearchItems.size,
                        onClick = { onRecentItemClick(item) },
                        onLongClick = { recentItemToRemove = item },
                        modifier = Modifier.padding(horizontal = 16.dp),
                        trailingContent = {
                            IconButton(
                                onClick = { recentItemToRemove = item },
                                shapes = IconButtonDefaults.shapes(),
                            ) {
                                Icon(
                                    imageVector = MetrolistIcons.Default.Close,
                                    contentDescription = text.removeRecentSearchItemAction,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun RhythmSearchSuggestionsList(
    suggestions: SearchSuggestions?,
    text: SearchContentText,
    onSuggestionClick: (String) -> Unit,
    onSuggestionInsert: (String) -> Unit,
    onItemClick: (YTItem) -> Unit,
    bottomContentPadding: Dp,
) {
    val queries = suggestions?.queries.orEmpty()
    val recommendedItems = suggestions?.recommendedItems.orEmpty().take(6)

    LazyColumn(
        modifier = Modifier.fillMaxSize().focusGroup().focusRestorer(),
        contentPadding = PaddingValues(top = 8.dp, bottom = 24.dp + bottomContentPadding),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        if (queries.isNotEmpty()) {
            item(key = "suggestions_header") {
                RhythmSearchSectionHeader(title = text.suggestions)
            }
            itemsIndexed(queries, key = { index, suggestion -> "sug_${suggestion}_$index" }) { index, suggestion ->
                RhythmHistoryQueryRow(
                    query = suggestion,
                    index = index,
                    count = queries.size,
                    leadingIcon = MetrolistIcons.Outlined.Search,
                    insertDescription = text.useSuggestion,
                    onClick = { onSuggestionClick(suggestion) },
                    onInsertClick = { onSuggestionInsert(suggestion) },
                    onLongClick = null,
                    modifier = Modifier.padding(horizontal = 16.dp),
                )
            }
        }

        if (recommendedItems.isNotEmpty()) {
            item(key = "recommended_header") {
                Spacer(Modifier.height(10.dp))
                RhythmSearchSectionHeader(title = text.recommended)
            }
            itemsIndexed(recommendedItems, key = { index, item -> "rec_${item.id}_$index" }) { index, item ->
                RhythmMediaRow(
                    item = item,
                    indexInGroup = index,
                    groupSize = recommendedItems.size,
                    onClick = { onItemClick(item) },
                    modifier = Modifier.padding(horizontal = 16.dp),
                )
            }
        }
    }
}

@Composable
private fun RhythmSearchResultsList(
    uiState: SearchUiState,
    text: SearchContentText,
    listState: LazyListState,
    currentSongId: String?,
    isPlaying: Boolean,
    bottomContentPadding: Dp,
    onFilterSelected: (SearchFilter?) -> Unit,
    onItemClick: (YTItem) -> Unit,
    onVideoItemClick: (YTItem) -> Unit,
    onItemLongClick: (YTItem) -> Unit,
    onSongSave: (SongItem) -> Unit,
    onLoadMore: () -> Unit,
    onRetryLoadMore: () -> Unit,
    onShuffleClick: (YTItem) -> Unit,
    onMixClick: (YTItem) -> Unit,
    itemContainer: @Composable (YTItem, @Composable () -> Unit) -> Unit,
    onAlbumPlay: ((AlbumItem) -> Unit)?,
) {
    val haptics = rememberMetrolistHaptics()
    val selectedFilter = uiState.selectedFilter
    val isSearching = uiState.isSearching
    val isLoadingMore = uiState.isLoadingMore
    val filteredPage = uiState.filteredResults
    val summaries = uiState.searchSummary?.summaries.orEmpty()
    val filteredItems = filteredPage?.items.orEmpty()
    val showingFiltered = selectedFilter != null && filteredPage != null
    val allEmpty = summaries.all { it.items.isEmpty() }
    val showNoResults =
        uiState.hasSearched && !isSearching && !uiState.searchFailed &&
            if (showingFiltered) {
                filteredItems.isEmpty() && filteredPage.continuation == null
            } else {
                allEmpty
            }

    val resultsFocusRequester = remember(uiState.query) { FocusRequester() }
    val hasVisibleItems by remember(listState) { derivedStateOf { listState.layoutInfo.visibleItemsInfo.isNotEmpty() } }
    RequestTvFocus(resultsFocusRequester, enabled = uiState.hasSearched && !isSearching && hasVisibleItems)

    LaunchedEffect(selectedFilter, filteredPage?.continuation, filteredItems.size, isLoadingMore, uiState.loadMoreFailed) {
        snapshotFlow {
            listState.layoutInfo.totalItemsCount > 0 && !listState.canScrollForward
        }.distinctUntilChanged().collect { atEnd ->
            if (atEnd && showingFiltered && filteredPage.continuation != null && !isLoadingMore && !uiState.loadMoreFailed) {
                onLoadMore()
            }
        }
    }

    val filters =
        remember(Settings.shared.hideVideoSongs, Settings.shared.hidePodcasts) {
            SearchFilter.entries.toList().filterAvailableSearchFilters(
                hideVideoSongs = Settings.shared.hideVideoSongs,
                hidePodcasts = Settings.shared.hidePodcasts,
            )
        }

    LazyColumn(
        state = listState,
        modifier =
            Modifier
                .fillMaxSize()
                .focusRequester(resultsFocusRequester)
                .focusGroup()
                .focusRestorer(),
        contentPadding = PaddingValues(top = 6.dp, bottom = 24.dp + bottomContentPadding),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        item(key = "search_filter_chips") {
            RhythmFilterPillRow(
                options = filters,
                selectedOption = selectedFilter,
                onSelectionChange = onFilterSelected,
                allLabel = text.filterAll,
                label = { filter ->
                    when (filter) {
                        SearchFilter.SONG -> text.filterSongs
                        SearchFilter.ALBUM -> text.filterAlbums
                        SearchFilter.ARTIST -> text.filterArtists
                        SearchFilter.FEATURED_PLAYLIST -> text.filterFeaturedPlaylists
                        SearchFilter.COMMUNITY_PLAYLIST -> text.filterCommunityPlaylists
                        SearchFilter.VIDEO -> text.filterVideos
                        SearchFilter.PODCAST -> text.filterPodcasts
                        SearchFilter.EPISODE -> text.filterEpisodes
                        SearchFilter.PROFILE -> text.filterProfiles
                    }
                },
                modifier = Modifier.padding(vertical = 4.dp),
            )
        }

        if (isSearching) {
            item(key = "search_loading") {
                Box(Modifier.fillMaxWidth().height(200.dp), contentAlignment = Alignment.Center) {
                    ContainedLoadingIndicator()
                }
            }
            return@LazyColumn
        }

        if (uiState.searchFailed) {
            item(key = "search_failed") {
                Column(
                    Modifier.fillMaxWidth().padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    val searchError =
                        if (selectedFilter == null) {
                            uiState.searchSummary?.onlineSearchError
                        } else {
                            uiState.filteredResults?.onlineSearchError
                        }
                    Text(
                        text =
                            searchError?.localizedYouTubeRequestError(Res.string.search_online_failed)
                                ?: stringResource(Res.string.youtube_request_failed),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    TextButton(
                        onClick = { onFilterSelected(selectedFilter) },
                        shapes = ButtonDefaults.shapes(),
                    ) {
                        Text(stringResource(Res.string.retry))
                    }
                }
            }
        }

        if (showNoResults) {
            item(key = "no_results") {
                Box(Modifier.fillMaxWidth().padding(vertical = 48.dp, horizontal = 24.dp), contentAlignment = Alignment.Center) {
                    Text(
                        text = text.noResultsFound,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            return@LazyColumn
        }

        if (showingFiltered) {
            itemsIndexed(
                items = filteredItems,
                key = { index, item -> "filtered_${item::class.simpleName}_${item.id}_$index" },
            ) { index, item ->
                itemContainer(item) {
                    RhythmMediaRow(
                        item = item,
                        isCurrent = item.id == currentSongId && !Settings.shared.uiEnhancements,
                        isPlaying = isPlaying,
                        indexInGroup = index,
                        groupSize = filteredItems.size,
                        onClick = { onItemClick(item) },
                        onLongClick = { onItemLongClick(item) },
                        modifier = Modifier.padding(horizontal = 16.dp),
                        trailingContent = {
                            IconButton(
                                onClick = { onItemLongClick(item) },
                                shapes = IconButtonDefaults.shapes(),
                            ) {
                                Icon(
                                    imageVector = MetrolistIcons.Default.MoreVert,
                                    contentDescription = stringResource(Res.string.more_options),
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        },
                    )
                }
            }

            if (uiState.loadMoreFailed) {
                item(key = "filtered_retry") {
                    Column(
                        Modifier.fillMaxWidth().padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text(stringResource(Res.string.search_load_more_failed))
                        TextButton(onClick = onRetryLoadMore, shapes = ButtonDefaults.shapes()) {
                            Text(stringResource(Res.string.retry))
                        }
                    }
                }
            }

            if (isLoadingMore) {
                item(key = "filtered_loading_more") {
                    Box(Modifier.fillMaxWidth().height(72.dp), contentAlignment = Alignment.Center) {
                        ContainedLoadingIndicator()
                    }
                }
            }
        } else {
            summaries.forEachIndexed { summaryIndex, summary ->
                if (summary.items.isNotEmpty()) {
                    val sectionTitle = rhythmSearchSectionTitle(summary, text)
                    item(key = "section_header_${summaryIndex}_${summary.title}") {
                        Text(
                            text = sectionTitle,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 6.dp),
                        )
                    }

                    if (summary.isTopResult) {
                        val mainItem = summary.items.first()
                        val related = summary.items.drop(1)
                        item(key = "top_result_$summaryIndex") {
                            RhythmTopSearchResultCard(
                                mainItem = mainItem,
                                text = text,
                                onClick = { onItemClick(mainItem) },
                                onLongClick = { onItemLongClick(mainItem) },
                                onPlay = {
                                    when {
                                        mainItem is AlbumItem && onAlbumPlay != null -> onAlbumPlay(mainItem)
                                        else -> onItemClick(mainItem)
                                    }
                                },
                                onShuffle = { onShuffleClick(mainItem) },
                                onMix = { onMixClick(mainItem) },
                                onSave = {
                                    if (mainItem is SongItem) {
                                        onSongSave(mainItem)
                                    } else {
                                        onItemLongClick(mainItem)
                                    }
                                },
                                modifier = Modifier.padding(horizontal = 16.dp),
                            )
                        }
                        if (related.isNotEmpty()) {
                            itemsIndexed(
                                items = related,
                                key = { idx, item -> "top_rel_${summaryIndex}_${item.id}_$idx" },
                            ) { idx, item ->
                                itemContainer(item) {
                                    RhythmMediaRow(
                                        item = item,
                                        isCurrent = item.id == currentSongId && !Settings.shared.uiEnhancements,
                                        isPlaying = isPlaying,
                                        indexInGroup = idx,
                                        groupSize = related.size,
                                        onClick = { onItemClick(item) },
                                        onLongClick = { onItemLongClick(item) },
                                        modifier = Modifier.padding(horizontal = 16.dp),
                                        trailingContent = {
                                            IconButton(
                                                onClick = { onItemLongClick(item) },
                                                shapes = IconButtonDefaults.shapes(),
                                            ) {
                                                Icon(
                                                    imageVector = MetrolistIcons.Default.MoreVert,
                                                    contentDescription = stringResource(Res.string.more_options),
                                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                                )
                                            }
                                        },
                                    )
                                }
                            }
                        }
                    } else if (summary.items.isVideoShelf()) {
                        item(key = "video_shelf_$summaryIndex") {
                            VideoShelf(
                                items = summary.items,
                                onItemClick = onVideoItemClick,
                                onItemLongClick = onItemLongClick,
                            )
                        }
                    } else {
                        itemsIndexed(
                            items = summary.items,
                            key = { idx, item -> "sec_${summaryIndex}_${item.id}_$idx" },
                        ) { idx, item ->
                            itemContainer(item) {
                                RhythmMediaRow(
                                    item = item,
                                    isCurrent = item.id == currentSongId && !Settings.shared.uiEnhancements,
                                    isPlaying = isPlaying,
                                    indexInGroup = idx,
                                    groupSize = summary.items.size,
                                    onClick = {
                                        haptics.perform(HapticEvent.PRESS)
                                        onItemClick(item)
                                    },
                                    onLongClick = { onItemLongClick(item) },
                                    modifier = Modifier.padding(horizontal = 16.dp),
                                    trailingContent = {
                                        IconButton(
                                            onClick = { onItemLongClick(item) },
                                            shapes = IconButtonDefaults.shapes(),
                                        ) {
                                            Icon(
                                                imageVector = MetrolistIcons.Default.MoreVert,
                                                contentDescription = stringResource(Res.string.more_options),
                                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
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
}

@Composable
private fun RhythmTopSearchResultCard(
    mainItem: YTItem,
    text: SearchContentText,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    onPlay: () -> Unit,
    onShuffle: () -> Unit,
    onMix: () -> Unit,
    onSave: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val haptics = rememberMetrolistHaptics()
    val artworkShape =
        rememberRhythmExpressiveShapeFor(
            target =
                if (mainItem is ArtistItem ||
                    mainItem is PodcastItem
                ) {
                    ExpressiveShapeTarget.ARTIST_ART
                } else {
                    ExpressiveShapeTarget.ALBUM_ART
                },
            fallbackShape = RoundedCornerShape(20.dp),
        )
    val subtitle =
        listOfNotNull(
            rhythmItemTypeLabel(mainItem, text),
            rhythmMediaSubtitle(mainItem),
        ).filter(String::isNotBlank).joinToString(" • ")

    Surface(
        shape = RhythmShapes.large,
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        modifier =
            modifier
                .fillMaxWidth()
                .clip(RhythmShapes.large)
                .combinedClickable(
                    onClick = {
                        haptics.perform(HapticEvent.PRESS)
                        CollectionPreviews.record(mainItem)
                        onClick()
                    },
                    onLongClick = {
                        haptics.perform(HapticEvent.LONG_PRESS)
                        onLongClick()
                    },
                ).tvFocusHighlight(RhythmShapes.large),
    ) {
        Box(Modifier.fillMaxWidth()) {
            mainItem.thumbnail?.let { thumb ->
                if (!supportsNativeBlur()) {
                    BlurredArtworkBackground(
                        url = thumb,
                        modifier = Modifier.matchParentSize().graphicsLayer(alpha = 0.25f),
                        blurRadiusPx = with(LocalDensity.current) { 48.dp.toPx() },
                        crossfade = true,
                    )
                } else {
                    AsyncImage(
                        url = thumb,
                        modifier =
                            Modifier
                                .matchParentSize()
                                .artworkBlur(48.dp, MaterialTheme.colorScheme.surfaceContainerHigh)
                                .graphicsLayer(alpha = 0.25f),
                        contentScale = ContentScale.Crop,
                    )
                }
                Box(
                    modifier =
                        Modifier
                            .matchParentSize()
                            .background(MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.65f)),
                )
            }

            Column(
                modifier = Modifier.fillMaxWidth().padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    AsyncImage(
                        url = mainItem.thumbnail,
                        contentDescription = mainItem.title,
                        shape = artworkShape,
                        modifier = Modifier.size(72.dp).clip(artworkShape),
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = mainItem.title,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                        if (subtitle.isNotBlank()) {
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = subtitle,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                    IconButton(
                        onClick = onLongClick,
                        shapes = IconButtonDefaults.shapes(),
                    ) {
                        Icon(
                            imageVector = MetrolistIcons.Default.MoreVert,
                            contentDescription = text.moreOptions,
                        )
                    }
                }

                RhythmGroupedButton(size = RhythmButtonSize.Medium) {
                    if (mainItem is ArtistItem) {
                        RhythmButtonWeighted(
                            onClick = onShuffle,
                            type = RhythmButtonType.Filled,
                            size = RhythmButtonSize.Medium,
                            text = text.shuffle,
                            icon = MetrolistIcons.Rounded.Shuffle,
                            isFirst = true,
                            isLast = false,
                        )
                        RhythmButtonWeighted(
                            onClick = onMix,
                            type = RhythmButtonType.Tonal,
                            size = RhythmButtonSize.Medium,
                            text = text.mix,
                            icon = MetrolistIcons.Outlined.Sensors,
                            isFirst = false,
                            isLast = true,
                        )
                    } else {
                        RhythmButtonWeighted(
                            onClick = onPlay,
                            type = RhythmButtonType.Filled,
                            size = RhythmButtonSize.Medium,
                            text = text.play,
                            icon = MetrolistIcons.Filled.PlayArrow,
                            isFirst = true,
                            isLast = false,
                        )
                        RhythmButtonWeighted(
                            onClick = onSave,
                            type = RhythmButtonType.Tonal,
                            size = RhythmButtonSize.Medium,
                            text = text.save,
                            icon = MetrolistIcons.AutoMirrored.Outlined.PlaylistAdd,
                            isFirst = false,
                            isLast = true,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun RhythmSearchSectionHeader(
    title: String,
    actionLabel: String? = null,
    actionEnabled: Boolean = true,
    onActionClick: (() -> Unit)? = null,
) {
    Row(
        modifier =
            Modifier
                .widthIn(max = ContentMaxWidth)
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.weight(1f),
        )
        if (actionLabel != null && onActionClick != null) {
            TextButton(
                onClick = onActionClick,
                enabled = actionEnabled,
                shapes = ButtonDefaults.shapes(),
            ) {
                Text(actionLabel)
            }
        }
    }
}

@Composable
private fun RhythmHistoryQueryRow(
    query: String,
    index: Int,
    count: Int,
    insertDescription: String,
    onClick: () -> Unit,
    onInsertClick: () -> Unit,
    onLongClick: (() -> Unit)?,
    modifier: Modifier = Modifier,
    leadingIcon: androidx.compose.ui.graphics.vector.ImageVector = MetrolistIcons.Outlined.History,
) {
    val shape = rhythmGroupRowShape(index, count)
    Surface(
        shape = shape,
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        modifier =
            modifier
                .fillMaxWidth()
                .clip(shape)
                .combinedClickable(
                    onClick = onClick,
                    onLongClick = onLongClick,
                ).tvFocusHighlight(shape),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Icon(
                imageVector = leadingIcon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp),
            )
            Text(
                text = query,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            IconButton(
                onClick = onInsertClick,
                shapes = IconButtonDefaults.shapes(),
                modifier = Modifier.size(34.dp),
            ) {
                Icon(
                    imageVector = MetrolistIcons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = insertDescription,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(18.dp).graphicsLayer { rotationZ = 45f },
                )
            }
        }
    }
}

@Composable
private fun RhythmSearchConfirmDialog(
    title: String,
    body: String,
    confirmLabel: String,
    cancelLabel: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = { Text(body) },
        confirmButton = {
            TextButton(onClick = onConfirm, shapes = ButtonDefaults.shapes()) {
                Text(confirmLabel)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, shapes = ButtonDefaults.shapes()) {
                Text(cancelLabel)
            }
        },
    )
}

private fun rhythmSearchSectionTitle(
    summary: SearchSummary,
    text: SearchContentText,
): String =
    when {
        summary.isTopResult -> text.topResults
        summary.title.equals("Songs", ignoreCase = true) -> text.filterSongs
        summary.title.equals("Videos", ignoreCase = true) -> text.filterVideos
        summary.title.equals("Albums", ignoreCase = true) -> text.filterAlbums
        summary.title.equals("Artists", ignoreCase = true) -> text.filterArtists
        summary.title.equals("Playlists", ignoreCase = true) -> text.filterPlaylists
        summary.title.equals("Podcasts", ignoreCase = true) -> text.filterPodcasts
        summary.title.equals("Episodes", ignoreCase = true) -> text.filterEpisodes
        summary.title.equals("Browse", ignoreCase = true) -> text.browse
        summary.title.equals("Verified Artists", ignoreCase = true) -> text.verifiedArtists
        else -> summary.title
    }

private fun rhythmItemTypeLabel(
    item: YTItem,
    text: SearchContentText,
): String =
    when (item) {
        is SongItem -> text.track
        is AlbumItem -> text.album
        is ArtistItem -> text.artist
        is PlaylistItem -> text.playlist
        is PodcastItem -> text.podcast
        is EpisodeItem -> text.episode
        else -> ""
    }
