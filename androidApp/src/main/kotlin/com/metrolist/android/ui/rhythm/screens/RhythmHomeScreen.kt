/*
 * Metrolist Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 * Rhythm home layout adapted for Metrolist's YouTube Music feed (GPL-3.0)
 */

@file:OptIn(
    ExperimentalMaterial3Api::class,
    ExperimentalFoundationApi::class,
    ExperimentalMaterial3ExpressiveApi::class,
)

package com.metrolist.android.ui.rhythm.screens

import android.widget.Toast
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.focusGroup
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PageSize
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ContainedLoadingIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SmallFloatingActionButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.carousel.CarouselDefaults
import androidx.compose.material3.carousel.HorizontalMultiBrowseCarousel
import androidx.compose.material3.carousel.HorizontalUncontainedCarousel
import androidx.compose.material3.carousel.rememberCarouselState
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.structuralEqualityPolicy
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.focusRestorer
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import com.metrolist.android.LocalMiniPlayerBottomInset
import com.metrolist.android.LocalStartupPresentation
import com.metrolist.android.playback.LocalPlayerConnection
import com.metrolist.android.ui.component.AdaptiveModalBottomSheet
import com.metrolist.android.ui.component.tabContentTopPadding
import com.metrolist.android.ui.components.ErrorBox
import com.metrolist.android.ui.components.handleItemClick
import com.metrolist.android.ui.rhythm.components.PlayingEqIcon
import com.metrolist.android.ui.rhythm.components.RhythmButtonSize
import com.metrolist.android.ui.rhythm.components.RhythmButtonType
import com.metrolist.android.ui.rhythm.components.RhythmButtonWeighted
import com.metrolist.android.ui.rhythm.components.RhythmGroupedButton
import com.metrolist.android.ui.rhythm.theme.ExpressiveShapeTarget
import com.metrolist.android.ui.rhythm.theme.RhythmExpressiveShapeTokens
import com.metrolist.android.ui.rhythm.theme.RhythmShapes
import com.metrolist.android.ui.rhythm.theme.rememberRhythmExpressiveShapeFor
import com.metrolist.android.ui.screens.HomeItemMenu
import com.metrolist.android.ui.utils.playSong
import com.metrolist.android.viewmodels.HomeViewModel
import com.metrolist.shared.db.MusicDatabase
import com.metrolist.shared.generated.resources.Res
import com.metrolist.shared.generated.resources.artist_play_all
import com.metrolist.shared.generated.resources.error_occurred
import com.metrolist.shared.generated.resources.explicit
import com.metrolist.shared.generated.resources.home_load_failed
import com.metrolist.shared.generated.resources.home_offline_empty
import com.metrolist.shared.generated.resources.more_options
import com.metrolist.shared.generated.resources.no_playable_items
import com.metrolist.shared.generated.resources.pin_to_speed_dial
import com.metrolist.shared.generated.resources.play
import com.metrolist.shared.generated.resources.player_not_ready
import com.metrolist.shared.generated.resources.recognize_music
import com.metrolist.shared.generated.resources.refresh
import com.metrolist.shared.generated.resources.refreshing
import com.metrolist.shared.generated.resources.rhythm_greeting_afternoon
import com.metrolist.shared.generated.resources.rhythm_greeting_evening
import com.metrolist.shared.generated.resources.rhythm_greeting_morning
import com.metrolist.shared.generated.resources.rhythm_greeting_night
import com.metrolist.shared.generated.resources.rhythm_home_discover
import com.metrolist.shared.generated.resources.see_all
import com.metrolist.shared.generated.resources.shuffle
import com.metrolist.shared.generated.resources.try_again
import com.metrolist.shared.generated.resources.unknown
import com.metrolist.shared.generated.resources.unpin_from_speed_dial
import com.metrolist.shared.model.AlbumItem
import com.metrolist.shared.model.ArtistItem
import com.metrolist.shared.model.BrowseItem
import com.metrolist.shared.model.EpisodeItem
import com.metrolist.shared.model.PlaylistItem
import com.metrolist.shared.model.PodcastItem
import com.metrolist.shared.model.SongItem
import com.metrolist.shared.model.YTItem
import com.metrolist.shared.model.canonicalHomeItemId
import com.metrolist.shared.model.isAvailableOffline
import com.metrolist.shared.model.isVideoShelf
import com.metrolist.shared.model.toSongItem
import com.metrolist.shared.settings.LibraryFilterType
import com.metrolist.shared.settings.Settings
import com.metrolist.shared.state.SongMetadataState
import com.metrolist.shared.ui.LocalIsTv
import com.metrolist.shared.ui.components.ChipShelf
import com.metrolist.shared.ui.components.CollectionPreviews
import com.metrolist.shared.ui.components.GenreCard
import com.metrolist.shared.ui.components.HomeLoadingPlaceholder
import com.metrolist.shared.ui.components.PopupVisibility
import com.metrolist.shared.ui.components.RefreshIndicator
import com.metrolist.shared.ui.components.SpeedDialGrid
import com.metrolist.shared.ui.components.UnavailableSongTaps
import com.metrolist.shared.ui.components.VideoShelf
import com.metrolist.shared.ui.components.images.AsyncImage
import com.metrolist.shared.ui.haptics.HapticEvent
import com.metrolist.shared.ui.haptics.rememberMetrolistHaptics
import com.metrolist.shared.ui.icons.MetrolistIcons
import com.metrolist.shared.ui.localizedYouTubeRequestError
import com.metrolist.shared.ui.navigation.AdaptiveWidthBreakpoint
import com.metrolist.shared.ui.navigation.ContentMaxWidth
import com.metrolist.shared.ui.navigation.LocalRootContentActive
import com.metrolist.shared.ui.navigation.prefersHorizontalShelves
import com.metrolist.shared.ui.navigation.widthBreakpoint
import com.metrolist.shared.ui.screens.HomeContentText
import com.metrolist.shared.ui.screens.HomeShelf
import com.metrolist.shared.ui.screens.HomeShelfHeaderAction
import com.metrolist.shared.ui.screens.HomeShelfStyle
import com.metrolist.shared.ui.screens.homeContentText
import com.metrolist.shared.ui.tv.RequestTvFocus
import com.metrolist.shared.ui.tv.tvFocusHighlight
import com.metrolist.shared.ui.wrapped.WrappedHomeCard
import com.metrolist.shared.utils.formatDuration
import com.metrolist.shared.viewmodels.HomePaginationTrigger
import com.metrolist.shared.viewmodels.HomeViewModel.HomeUiState
import com.metrolist.shared.youtube.playback.PlaybackNetworkStateStore
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.map
import org.jetbrains.compose.resources.stringResource
import org.koin.androidx.compose.koinViewModel
import org.koin.compose.koinInject
import java.util.Calendar

private const val DISCOVER_CAROUSEL_MAX_ITEMS = 10
private const val DISCOVER_AUTO_SCROLL_INTERVAL_MS = 5500L

@Composable
fun RhythmHomeScreen(
    floatingActionsBottomInset: State<Dp>,
    modifier: Modifier = Modifier,
    onNavigateToAlbum: (String) -> Unit = {},
    onNavigateToArtist: (String) -> Unit = {},
    onNavigateToPlaylist: (String, String?) -> Unit = { _, _ -> },
    onNavigateToPodcast: (String) -> Unit = {},
    onNavigateToRecognition: () -> Unit = {},
    onNavigateToWrapped: () -> Unit = {},
    onNavigateToBrowse: (String, String?, String) -> Unit = { _, _, _ -> },
    onNavigateToVideoBrowse: (String, String?, String) -> Unit = onNavigateToBrowse,
    onNavigateToHomeSection: (HomeShelf) -> Unit = {},
    onNavigateToLibrary: (LibraryFilterType?) -> Unit = {},
    scrollToTopEvents: Flow<Long> = emptyFlow(),
    viewModel: HomeViewModel = koinViewModel<HomeViewModel>(),
) {
    val playerNotReadyText = stringResource(Res.string.player_not_ready)
    val noPlayableItemsText = stringResource(Res.string.no_playable_items)
    val shuffleText = stringResource(Res.string.shuffle)
    val rootActive = LocalRootContentActive.current
    val context = LocalContext.current
    val uiState by viewModel.shared.uiState.collectAsStateWithLifecycle()
    val startupPresentation = LocalStartupPresentation.current
    SideEffect { startupPresentation?.homeCacheReady = !uiState.isRestoringCache }
    val playerConnection = LocalPlayerConnection.current
    val currentSong = playerConnection?.currentSong?.collectAsStateWithLifecycle() ?: remember { mutableStateOf(null) }
    val isPlaying = playerConnection?.isPlaying?.collectAsStateWithLifecycle() ?: remember { mutableStateOf(false) }
    val database: MusicDatabase = koinInject()
    val scope = rememberCoroutineScope()
    val haptics = rememberMetrolistHaptics()
    val networkState by PlaybackNetworkStateStore.state.collectAsStateWithLifecycle()
    val cachedSongIds by remember(database) {
        database
            .dao()
            .cachedAudioIds()
            .map { it.toSet() }
            .distinctUntilChanged()
    }.collectAsStateWithLifecycle(initialValue = emptySet())
    val isOffline = !networkState.connected
    val isHomeItemEnabled: (YTItem) -> Boolean = { item ->
        !isOffline || item.isAvailableOffline(cachedSongIds)
    }

    val listState = rememberLazyListState()

    var lastScrollToTopEvent by rememberSaveable { mutableLongStateOf(-1L) }
    LaunchedEffect(scrollToTopEvents) {
        scrollToTopEvents.collect { event ->
            if (event != lastScrollToTopEvent) {
                lastScrollToTopEvent = event
                listState.scrollToItem(0)
            }
        }
    }

    var selectedMenuItem by remember { mutableStateOf<YTItem?>(null) }
    var showSpeedDialSurpriseMenu by remember { mutableStateOf(false) }
    var isRefreshing by remember { mutableStateOf(false) }
    val showTopRefreshIndicator = isRefreshing || uiState.isRefreshing
    val isTv = LocalIsTv.current
    var showFloatingActions by remember { mutableStateOf(true) }
    val fabNestedScrollConnection =
        remember {
            object : NestedScrollConnection {
                override fun onPreScroll(
                    available: Offset,
                    source: NestedScrollSource,
                ): Offset {
                    if (source == NestedScrollSource.UserInput) {
                        when {
                            available.y < -1f -> showFloatingActions = false
                            available.y > 1f -> showFloatingActions = true
                        }
                    }
                    return Offset.Zero
                }
            }
        }

    val miniPlayerInset = LocalMiniPlayerBottomInset.current
    val enablePullToRefresh = !isTv
    val topPadding = tabContentTopPadding()
    val initialTvFocusRequester = remember { FocusRequester() }
    RequestTvFocus(initialTvFocusRequester, enabled = rootActive && !showTopRefreshIndicator)

    fun shuffleHomeContent() {
        if (playerConnection == null) {
            Toast.makeText(context, playerNotReadyText, Toast.LENGTH_SHORT).show()
            return
        }
        val songs = uiState.loadedHomeSongs().filter(isHomeItemEnabled)
        if (songs.isEmpty()) {
            Toast.makeText(context, noPlayableItemsText, Toast.LENGTH_SHORT).show()
            return
        }
        haptics.perform(HapticEvent.CONFIRM)
        playerConnection.shuffleQueue(
            songs,
            queueTitle = shuffleText,
        )
    }

    val sharedText = homeContentText()
    val onHomeItemClick: (YTItem) -> Unit = { item ->
        handleItemClick(
            item = item,
            onNavigateToAlbum = onNavigateToAlbum,
            onNavigateToArtist = onNavigateToArtist,
            onNavigateToPlaylist = onNavigateToPlaylist,
            onNavigateToPodcast = onNavigateToPodcast,
            playerConnection = playerConnection,
            scope = scope,
            onNavigateToBrowse = onNavigateToBrowse,
            startVideo = false,
        )
    }

    val onPlayItemAction: (YTItem) -> Unit = { item ->
        when (item) {
            is AlbumItem -> {
                playerConnection?.playAlbum(item.id, item.title)
            }

            is PlaylistItem -> {
                playerConnection?.playPlaylist(item.id, item.title)
            }

            is SongItem -> {
                playSong(item, playerConnection, scope)
            }

            is EpisodeItem -> {
                playSong(item.toSongItem(), playerConnection, scope)
            }

            else -> {
                onHomeItemClick(item)
            }
        }
    }

    val homeContent: @Composable () -> Unit = {
        val currentSongIdState = remember(currentSong) { derivedStateOf { currentSong.value?.id } }
        RhythmHomeBody(
            uiState = uiState,
            sharedText = sharedText,
            viewModel = viewModel,
            listState = listState,
            topPadding = topPadding,
            miniPlayerInset = miniPlayerInset,
            isOffline = isOffline,
            isTv = isTv,
            rootActive = rootActive,
            showTopRefreshIndicator = showTopRefreshIndicator,
            initialTvFocusRequester = initialTvFocusRequester,
            currentSongId = currentSongIdState,
            isPlaying = isPlaying,
            isHomeItemEnabled = isHomeItemEnabled,
            onRefresh = {
                isRefreshing = true
                viewModel.shared.refresh { isRefreshing = false }
            },
            onItemClick = onHomeItemClick,
            onVideoItemClick = { item ->
                when (item) {
                    is SongItem -> playSong(item, playerConnection, scope)
                    is BrowseItem -> onNavigateToVideoBrowse(item.id, item.params, item.title)
                    else -> Unit
                }
            },
            onSpeedDialItemClick = { item ->
                if (item is SongItem) {
                    playerConnection?.startRadio(item)
                } else {
                    onHomeItemClick(item)
                }
            },
            onItemLongClick = { selectedMenuItem = it },
            onPlayItem = onPlayItemAction,
            onShuffleSongs = { songs -> playerConnection?.shuffleQueue(songs, queueTitle = sharedText.shuffle) },
            onPlaySongs = { songs -> playerConnection?.playQueue(songs, queueTitle = sharedText.quickPicks) },
            onLibraryClick = onNavigateToLibrary,
            onLocalShelfClick = onNavigateToHomeSection,
            onArtistClick = onNavigateToArtist,
            onAlbumClick = onNavigateToAlbum,
            onNavigateToWrapped = onNavigateToWrapped,
            onShowSurpriseMenu = { showSpeedDialSurpriseMenu = true },
            onShowToast = { msg -> Toast.makeText(context, msg, Toast.LENGTH_LONG).show() },
            onLaidOut = { startupPresentation?.homeLaidOut = true },
        )
    }

    Box(
        modifier = modifier.fillMaxSize().nestedScroll(fabNestedScrollConnection),
    ) {
        if (enablePullToRefresh) {
            val pullToRefreshState = rememberPullToRefreshState()
            PullToRefreshBox(
                isRefreshing = isRefreshing,
                onRefresh = {
                    isRefreshing = true
                    viewModel.shared.refresh { isRefreshing = false }
                },
                state = pullToRefreshState,
                indicator = {
                    RefreshIndicator(
                        state = pullToRefreshState,
                        isRefreshing = isRefreshing,
                        modifier =
                            Modifier
                                .align(Alignment.TopCenter)
                                .padding(top = topPadding),
                    )
                },
                modifier = Modifier.fillMaxSize(),
            ) {
                homeContent()
            }
        } else {
            homeContent()
        }

        if (!isTv) {
            AnimatedVisibility(
                visible = showFloatingActions,
                enter = fadeIn() + slideInVertically { it / 2 },
                exit = fadeOut() + slideOutVertically { it / 2 },
                modifier =
                    Modifier
                        .align(Alignment.BottomEnd)
                        .padding(bottom = floatingActionsBottomInset.value),
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    SmallFloatingActionButton(
                        onClick = onNavigateToRecognition,
                        shape = RoundedCornerShape(10.dp),
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    ) {
                        Icon(
                            imageVector = MetrolistIcons.Outlined.AudioCapture,
                            contentDescription = stringResource(Res.string.recognize_music),
                        )
                    }
                    FloatingActionButton(
                        onClick = ::shuffleHomeContent,
                        shape = RoundedCornerShape(16.dp),
                    ) {
                        Icon(
                            imageVector = MetrolistIcons.Rounded.Shuffle,
                            contentDescription = stringResource(Res.string.shuffle),
                        )
                    }
                }
            }
        }
    }

    HomeItemMenu(
        selectedItem = selectedMenuItem,
        onDismiss = { selectedMenuItem = null },
        onNavigateToAlbum = onNavigateToAlbum,
        onNavigateToArtist = onNavigateToArtist,
        onNavigateToPodcast = onNavigateToPodcast,
        onSongMetadataUpdated = viewModel.shared::updateSongMetadata,
        active = rootActive,
    )

    PopupVisibility(visible = rootActive && showSpeedDialSurpriseMenu) {
        RhythmSpeedDialSurpriseMenu(
            isPinned = uiState.speedDialSurprisePinned,
            onDismiss = { showSpeedDialSurpriseMenu = false },
            onSetPinned = viewModel.shared::setSpeedDialSurprisePinned,
        )
    }
}

@Composable
private fun RhythmHomeBody(
    uiState: HomeUiState,
    sharedText: HomeContentText,
    viewModel: HomeViewModel,
    listState: LazyListState,
    topPadding: Dp,
    miniPlayerInset: Dp,
    isOffline: Boolean,
    isTv: Boolean,
    rootActive: Boolean,
    showTopRefreshIndicator: Boolean,
    initialTvFocusRequester: FocusRequester,
    currentSongId: State<String?>,
    isPlaying: State<Boolean>,
    isHomeItemEnabled: (YTItem) -> Boolean,
    onRefresh: () -> Unit,
    onItemClick: (YTItem) -> Unit,
    onVideoItemClick: (YTItem) -> Unit,
    onSpeedDialItemClick: (YTItem) -> Unit,
    onItemLongClick: (YTItem) -> Unit,
    onPlayItem: (YTItem) -> Unit,
    onShuffleSongs: (List<SongItem>) -> Unit,
    onPlaySongs: (List<SongItem>) -> Unit,
    onLibraryClick: (LibraryFilterType?) -> Unit,
    onLocalShelfClick: (HomeShelf) -> Unit,
    onArtistClick: (String) -> Unit,
    onAlbumClick: (String) -> Unit,
    onNavigateToWrapped: () -> Unit,
    onShowSurpriseMenu: () -> Unit,
    onShowToast: (String) -> Unit,
    onLaidOut: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val activeSongId =
        remember(currentSongId) {
            derivedStateOf { currentSongId.value.takeUnless { Settings.shared.uiEnhancements } }
        }
    val showGreeting = Settings.shared.rhythmHomeShowGreeting
    val showDiscoverCarousel = Settings.shared.rhythmHomeShowDiscoverCarousel
    val paginationScrollConnection =
        rememberRhythmHomePagination(
            uiState = uiState,
            listState = listState,
            onLoadMore = viewModel.shared::loadMoreSections,
        )

    BoxWithConstraints(
        modifier =
            modifier
                .fillMaxSize()
                .onGloballyPositioned { onLaidOut() }
                .focusGroup()
                .focusRestorer(),
        contentAlignment = Alignment.TopCenter,
    ) {
        val containerWidth = maxWidth
        val containerHeight = maxHeight
        val isWide = containerWidth.widthBreakpoint >= AdaptiveWidthBreakpoint.EXPANDED
        val useMultiBrowse = containerWidth.widthBreakpoint >= AdaptiveWidthBreakpoint.MEDIUM
        val horizontalShelves = prefersHorizontalShelves(containerWidth, containerHeight)
        val effectiveShelves = viewModel.shared.shelfCache.build(uiState, sharedText, containerWidth)
        val discoverItems =
            remember(effectiveShelves, uiState.albumCharts, uiState.newReleases, uiState.quickPicks) {
                extractDiscoverItems(effectiveShelves, uiState)
            }
        val showContentHeader =
            !uiState.showLoadingPlaceholder &&
                !(isOffline && uiState.hasNoHomeContent()) &&
                !(!isOffline && uiState.error != null)

        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize().nestedScroll(paginationScrollConnection),
            contentPadding =
                PaddingValues(
                    top = topPadding,
                    bottom = miniPlayerInset + 24.dp,
                ),
            verticalArrangement = Arrangement.spacedBy(if (isWide) 18.dp else 12.dp),
        ) {
            if (isTv) {
                item(key = "tv_refresh") {
                    Button(
                        onClick = onRefresh,
                        enabled = rootActive && !showTopRefreshIndicator,
                        modifier =
                            Modifier
                                .padding(horizontal = 16.dp, vertical = 8.dp)
                                .focusRequester(initialTvFocusRequester)
                                .tvFocusHighlight(),
                        shapes = ButtonDefaults.shapes(),
                    ) {
                        Text(stringResource(if (showTopRefreshIndicator) Res.string.refreshing else Res.string.refresh))
                    }
                }
            }

            when {
                uiState.showLoadingPlaceholder -> {
                    item(key = "home_loading") {
                        HomeLoadingPlaceholder(horizontalShelves = horizontalShelves)
                    }
                }

                isOffline && uiState.hasNoHomeContent() -> {
                    item(key = "home_offline") {
                        Text(
                            text = stringResource(Res.string.home_offline_empty),
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(24.dp),
                        )
                    }
                }

                !isOffline && uiState.error != null -> {
                    item(key = "home_error") {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Text(
                                text = stringResource(Res.string.error_occurred),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                            )
                            ErrorBox(
                                uiState.error?.localizedYouTubeRequestError(Res.string.home_load_failed)
                                    ?: stringResource(Res.string.home_load_failed),
                            )
                            TextButton(
                                onClick = { viewModel.shared.refresh {} },
                                shapes = ButtonDefaults.shapes(),
                            ) {
                                Text(stringResource(Res.string.try_again))
                            }
                        }
                    }
                }

                else -> {
                    if (showContentHeader && showGreeting) {
                        item(key = "rhythm_greeting_header", contentType = "rhythm_greeting") {
                            Box(
                                modifier = Modifier.fillMaxWidth(),
                                contentAlignment = Alignment.TopCenter,
                            ) {
                                RhythmHomeGreetingHeader(
                                    isWide = isWide,
                                    modifier = Modifier.widthIn(max = ContentMaxWidth),
                                )
                            }
                        }
                    }

                    if (uiState.chips.isNotEmpty()) {
                        item(key = "home_chips", contentType = "home_chips") {
                            Box(
                                modifier = Modifier.fillMaxWidth(),
                                contentAlignment = Alignment.TopCenter,
                            ) {
                                ChipShelf(
                                    options = uiState.chips,
                                    selectedOption = uiState.selectedChip,
                                    onSelectionChange = viewModel.shared::toggleChip,
                                    label = { it.title },
                                    contentPadding = PaddingValues(horizontal = if (isWide) 24.dp else 16.dp),
                                    modifier = Modifier.widthIn(max = ContentMaxWidth),
                                )
                            }
                        }
                    }

                    item(key = "wrapped_card", contentType = "wrapped_card") {
                        WrappedHomeCard(
                            onClick = onNavigateToWrapped,
                            onDismissed = onShowToast,
                        )
                    }

                    if (showDiscoverCarousel && discoverItems.isNotEmpty()) {
                        item(key = "rhythm_discover_carousel", contentType = "rhythm_discover") {
                            Box(
                                modifier = Modifier.fillMaxWidth(),
                                contentAlignment = Alignment.TopCenter,
                            ) {
                                RhythmDiscoverHeroCarousel(
                                    items = discoverItems,
                                    availableWidth = containerWidth.coerceAtMost(ContentMaxWidth),
                                    availableHeight = containerHeight,
                                    useMultiBrowse = useMultiBrowse,
                                    isWide = isWide,
                                    rootActive = rootActive,
                                    isItemEnabled = isHomeItemEnabled,
                                    onItemClick = onItemClick,
                                    onPlayItem = onPlayItem,
                                    onItemLongClick = onItemLongClick,
                                    modifier = Modifier.widthIn(max = ContentMaxWidth),
                                )
                            }
                        }
                    }

                    renderRhythmHomeShelves(
                        shelves = effectiveShelves,
                        shuffleLabel = sharedText.shuffle,
                        availableWidth = containerWidth.coerceAtMost(ContentMaxWidth),
                        isWide = isWide,
                        isLandscape = horizontalShelves,
                        currentSongId = activeSongId,
                        isPlaying = isPlaying,
                        isItemEnabled = isHomeItemEnabled,
                        onItemClick = onItemClick,
                        onVideoItemClick = onVideoItemClick,
                        onSpeedDialItemClick = onSpeedDialItemClick,
                        onItemLongClick = onItemLongClick,
                        onPlayItem = onPlayItem,
                        onShuffleSongs = onShuffleSongs,
                        onPlaySongs = onPlaySongs,
                        onLibraryClick = onLibraryClick,
                        onLocalShelfClick = onLocalShelfClick,
                        onArtistClick = onArtistClick,
                        onAlbumClick = onAlbumClick,
                        onShowSurpriseMenu = onShowSurpriseMenu,
                    )

                    if (uiState.isContentLoading || uiState.isLoadingMore) {
                        item(key = "home_content_loading") {
                            Box(
                                modifier = Modifier.fillMaxWidth().padding(16.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                ContainedLoadingIndicator(
                                    modifier =
                                        Modifier.semantics {
                                            contentDescription = sharedText.loading
                                        },
                                )
                            }
                        }
                    }

                    if (!uiState.isLoading && uiState.error == null && uiState.loadMoreError) {
                        item(key = "home_load_more_retry") {
                            Box(
                                modifier = Modifier.fillMaxWidth().padding(16.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                TextButton(
                                    onClick = viewModel.shared::loadMoreSections,
                                    shapes = ButtonDefaults.shapes(),
                                ) {
                                    Text(sharedText.tryAgain)
                                }
                            }
                        }
                    }
                }
            }
        }

        RhythmRevalidationIndicator(
            visible = uiState.isRevalidating,
            modifier = Modifier.align(Alignment.TopCenter).padding(top = topPadding),
        )
    }
}

@Composable
private fun RhythmHomeGreetingHeader(
    isWide: Boolean,
    modifier: Modifier = Modifier,
) {
    val hour = remember { Calendar.getInstance().get(Calendar.HOUR_OF_DAY) }
    val greeting =
        when (hour) {
            in 5..11 -> stringResource(Res.string.rhythm_greeting_morning)
            in 12..16 -> stringResource(Res.string.rhythm_greeting_afternoon)
            in 17..21 -> stringResource(Res.string.rhythm_greeting_evening)
            else -> stringResource(Res.string.rhythm_greeting_night)
        }
    Column(
        modifier =
            modifier
                .fillMaxWidth()
                .padding(horizontal = if (isWide) 24.dp else 16.dp)
                .padding(top = 4.dp),
    ) {
        Text(
            text = greeting,
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun RhythmDiscoverHeroCarousel(
    items: List<YTItem>,
    availableWidth: Dp,
    availableHeight: Dp,
    useMultiBrowse: Boolean,
    isWide: Boolean,
    rootActive: Boolean,
    isItemEnabled: (YTItem) -> Boolean,
    onItemClick: (YTItem) -> Unit,
    onPlayItem: (YTItem) -> Unit,
    onItemLongClick: (YTItem) -> Unit,
    modifier: Modifier = Modifier,
) {
    if (items.isEmpty()) return
    val horizontalPadding = if (isWide) 24.dp else 16.dp
    val carouselKey = remember(items) { items.joinToString("|") { it.id } }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Text(
            text = stringResource(Res.string.rhythm_home_discover),
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = horizontalPadding),
        )

        key(carouselKey) {
            val carouselState = rememberCarouselState { items.size }
            val lifecycleOwner = LocalLifecycleOwner.current
            LaunchedEffect(items.size, rootActive, lifecycleOwner) {
                if (items.size <= 1 || !rootActive) return@LaunchedEffect
                lifecycleOwner.lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
                    while (true) {
                        delay(DISCOVER_AUTO_SCROLL_INTERVAL_MS)
                        if (!carouselState.isScrollInProgress) {
                            val nextIndex = (carouselState.currentItem + 1) % items.size
                            carouselState.animateScrollToItem(nextIndex)
                        }
                    }
                }
            }

            if (useMultiBrowse) {
                val flingBehavior = CarouselDefaults.multiBrowseFlingBehavior(state = carouselState)
                HorizontalMultiBrowseCarousel(
                    state = carouselState,
                    preferredItemWidth = 320.dp,
                    itemSpacing = 12.dp,
                    flingBehavior = flingBehavior,
                    contentPadding = PaddingValues(horizontal = horizontalPadding),
                    modifier = Modifier.fillMaxWidth().height(256.dp),
                ) { index ->
                    val item = items[index]
                    RhythmDiscoverHeroCard(
                        item = item,
                        enabled = !item.isUnavailable && isItemEnabled(item),
                        fullBleedPhone = false,
                        onItemClick = onItemClick,
                        onPlayItem = onPlayItem,
                        onItemLongClick = onItemLongClick,
                        modifier = Modifier.fillMaxSize().maskClip(MaterialTheme.shapes.extraLarge),
                    )
                }
            } else {
                val heroHeight =
                    if (availableHeight < 600.dp) {
                        250.dp
                    } else {
                        (availableWidth * 0.85f).coerceIn(250.dp, 340.dp)
                    }
                val flingBehavior = CarouselDefaults.singleAdvanceFlingBehavior(state = carouselState)
                HorizontalUncontainedCarousel(
                    state = carouselState,
                    itemWidth = availableWidth,
                    itemSpacing = 0.dp,
                    contentPadding = PaddingValues(0.dp),
                    flingBehavior = flingBehavior,
                    modifier = Modifier.fillMaxWidth().height(heroHeight),
                ) { index ->
                    val item = items[index]
                    RhythmDiscoverHeroCard(
                        item = item,
                        enabled = !item.isUnavailable && isItemEnabled(item),
                        fullBleedPhone = true,
                        onItemClick = onItemClick,
                        onPlayItem = onPlayItem,
                        onItemLongClick = onItemLongClick,
                        modifier = Modifier.fillMaxSize().clip(RectangleShape),
                    )
                }
            }
        }
    }
}

@Composable
private fun RhythmDiscoverHeroCard(
    item: YTItem,
    enabled: Boolean,
    fullBleedPhone: Boolean,
    onItemClick: (YTItem) -> Unit,
    onPlayItem: (YTItem) -> Unit,
    onItemLongClick: (YTItem) -> Unit,
    modifier: Modifier = Modifier,
) {
    val haptics = rememberMetrolistHaptics()
    val displayedSong = (item as? SongItem)?.let { SongMetadataState.displayed(it) }
    val title = displayedSong?.title ?: item.title
    val subtitle = rhythmItemSubtitle(item, displayedSong)
    val canDirectPlay = item is AlbumItem || item is PlaylistItem || item is SongItem || item is EpisodeItem
    val albumYear = (item as? AlbumItem)?.year?.takeIf(String::isNotBlank)
    val gradientStops =
        if (fullBleedPhone) {
            listOf(
                MaterialTheme.colorScheme.background,
                MaterialTheme.colorScheme.background.copy(alpha = 0.5f),
                Color.Transparent,
                Color.Transparent,
                MaterialTheme.colorScheme.background.copy(alpha = 0.65f),
                MaterialTheme.colorScheme.background.copy(alpha = 0.94f),
                MaterialTheme.colorScheme.background,
            )
        } else {
            listOf(
                Color.Transparent,
                Color.Transparent,
                MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.72f),
                MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.94f),
            )
        }

    Box(
        modifier =
            modifier
                .alpha(if (enabled) 1f else 0.45f)
                .combinedClickable(
                    enabled = enabled || !item.isUnavailable,
                    onClick = {
                        if (enabled) {
                            haptics.perform(HapticEvent.PRESS)
                            CollectionPreviews.record(item)
                            onItemClick(item)
                        } else if (item.isUnavailable) {
                            UnavailableSongTaps.tapped()
                        }
                    },
                    onLongClick = {
                        haptics.perform(HapticEvent.LONG_PRESS)
                        onItemLongClick(item)
                    },
                    onLongClickLabel = stringResource(Res.string.more_options),
                ),
    ) {
        AsyncImage(
            url = item.thumbnail,
            contentDescription = title,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
        )

        Box(
            modifier =
                Modifier
                    .fillMaxSize()
                    .background(Brush.verticalGradient(colors = gradientStops)),
        )

        Column(
            modifier =
                Modifier
                    .align(Alignment.BottomStart)
                    .fillMaxWidth()
                    .padding(horizontal = if (fullBleedPhone) 20.dp else 18.dp, vertical = 18.dp),
        ) {
            Text(
                text = title,
                style =
                    if (fullBleedPhone) {
                        MaterialTheme.typography.headlineMedium
                    } else {
                        MaterialTheme.typography.titleLarge
                    },
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            subtitle?.let { text ->
                Spacer(Modifier.height(4.dp))
                Text(
                    text = text,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Spacer(Modifier.height(14.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (canDirectPlay && enabled) {
                    Button(
                        onClick = {
                            haptics.perform(HapticEvent.CONFIRM)
                            onPlayItem(item)
                        },
                        shape = RoundedCornerShape(percent = 50),
                        colors =
                            ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primaryContainer,
                                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                            ),
                        contentPadding = PaddingValues(horizontal = 24.dp, vertical = 12.dp),
                        modifier = Modifier.height(44.dp),
                    ) {
                        Icon(
                            imageVector = MetrolistIcons.Filled.PlayArrow,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = stringResource(Res.string.play),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                } else {
                    Spacer(Modifier.width(8.dp))
                }
                albumYear?.let { year ->
                    Text(
                        text = year,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Black,
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.35f),
                    )
                }
            }
        }
    }
}

private fun LazyListScope.renderRhythmHomeShelves(
    shelves: List<HomeShelf>,
    shuffleLabel: String,
    availableWidth: Dp,
    isWide: Boolean,
    isLandscape: Boolean,
    currentSongId: State<String?>,
    isPlaying: State<Boolean>,
    isItemEnabled: (YTItem) -> Boolean,
    onItemClick: (YTItem) -> Unit,
    onVideoItemClick: (YTItem) -> Unit,
    onSpeedDialItemClick: (YTItem) -> Unit,
    onItemLongClick: (YTItem) -> Unit,
    onPlayItem: (YTItem) -> Unit,
    onShuffleSongs: (List<SongItem>) -> Unit,
    onPlaySongs: (List<SongItem>) -> Unit,
    onLibraryClick: (LibraryFilterType?) -> Unit,
    onLocalShelfClick: (HomeShelf) -> Unit,
    onArtistClick: (String) -> Unit,
    onAlbumClick: (String) -> Unit,
    onShowSurpriseMenu: () -> Unit,
) {
    shelves.forEach { shelf ->
        shelf.chipTitle?.let { title ->
            item(key = "${shelf.key}_chip_header", contentType = "home_chip_header") {
                Box(
                    modifier =
                        Modifier.fillMaxWidth().animateItem(
                            fadeInSpec = MaterialTheme.motionScheme.defaultEffectsSpec(),
                            placementSpec = MaterialTheme.motionScheme.defaultSpatialSpec(),
                            fadeOutSpec = MaterialTheme.motionScheme.fastEffectsSpec(),
                        ),
                    contentAlignment = Alignment.TopCenter,
                ) {
                    Column(
                        modifier =
                            Modifier
                                .widthIn(max = ContentMaxWidth)
                                .fillMaxWidth()
                                .padding(horizontal = if (isWide) 24.dp else 16.dp)
                                .padding(top = 12.dp, bottom = 4.dp),
                    ) {
                        HorizontalDivider()
                        Spacer(Modifier.height(14.dp))
                        Text(
                            text = title,
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                }
            }
        }

        if (shelf.style == HomeShelfStyle.SONG_LIST && !shelf.items.isVideoShelf()) {
            item(key = shelf.key, contentType = "rhythm_list_header") {
                Box(
                    modifier =
                        Modifier.fillMaxWidth().animateItem(
                            fadeInSpec = MaterialTheme.motionScheme.defaultEffectsSpec(),
                            placementSpec = MaterialTheme.motionScheme.defaultSpatialSpec(),
                            fadeOutSpec = MaterialTheme.motionScheme.fastEffectsSpec(),
                        ),
                    contentAlignment = Alignment.TopCenter,
                ) {
                    Box(Modifier.widthIn(max = ContentMaxWidth).fillMaxWidth()) {
                        RhythmShelfHeader(
                            shelf = shelf,
                            shuffleLabel = shuffleLabel,
                            isWide = isWide,
                            isItemEnabled = isHomeItemEnabledFilter(isItemEnabled),
                            onItemClick = onItemClick,
                            onShuffleSongs = onShuffleSongs,
                            onPlaySongs = onPlaySongs,
                            onLibraryClick = onLibraryClick,
                            onLocalShelfClick = onLocalShelfClick,
                        )
                    }
                }
            }
            itemsIndexed(
                items = shelf.items,
                key = { _, item -> "${shelf.key}_${canonicalHomeItemId(item)}" },
                contentType = { _, _ -> HomeShelfStyle.SONG_LIST },
            ) { index, item ->
                Box(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .animateItem(
                                fadeInSpec = MaterialTheme.motionScheme.defaultEffectsSpec(),
                                placementSpec = MaterialTheme.motionScheme.defaultSpatialSpec(),
                                fadeOutSpec = MaterialTheme.motionScheme.fastEffectsSpec(),
                            ).padding(bottom = if (index == shelf.items.lastIndex) 12.dp else 0.dp),
                    contentAlignment = Alignment.TopCenter,
                ) {
                    Box(
                        modifier =
                            Modifier
                                .widthIn(max = ContentMaxWidth)
                                .fillMaxWidth()
                                .padding(horizontal = if (isWide) 24.dp else 16.dp),
                    ) {
                        RhythmHomeSongCard(
                            item = item,
                            currentSongId = currentSongId,
                            isPlaying = isPlaying,
                            isItemEnabled = isItemEnabled,
                            onItemClick = onItemClick,
                            onItemLongClick = onItemLongClick,
                        )
                    }
                }
            }
            return@forEach
        }

        item(key = shelf.key, contentType = shelf.style) {
            Box(
                modifier =
                    Modifier
                        .animateItem(
                            fadeInSpec = MaterialTheme.motionScheme.defaultEffectsSpec(),
                            placementSpec = MaterialTheme.motionScheme.defaultSpatialSpec(),
                            fadeOutSpec = MaterialTheme.motionScheme.fastEffectsSpec(),
                        ).fillMaxWidth()
                        .padding(bottom = if (isWide) 12.dp else 6.dp),
                contentAlignment = Alignment.TopCenter,
            ) {
                Box(Modifier.widthIn(max = ContentMaxWidth).fillMaxWidth()) {
                    RhythmShelfTransition(shelf = shelf) { currentShelf ->
                        RhythmShelfBlock(
                            shelf = currentShelf,
                            shuffleLabel = shuffleLabel,
                            availableWidth = availableWidth,
                            isWide = isWide,
                            isLandscape = isLandscape,
                            currentSongId = currentSongId,
                            isPlaying = isPlaying,
                            isItemEnabled = isItemEnabled,
                            onItemClick = onItemClick,
                            onVideoItemClick = onVideoItemClick,
                            onSpeedDialItemClick = onSpeedDialItemClick,
                            onItemLongClick = onItemLongClick,
                            onPlayItem = onPlayItem,
                            onShuffleSongs = onShuffleSongs,
                            onPlaySongs = onPlaySongs,
                            onLibraryClick = onLibraryClick,
                            onLocalShelfClick = onLocalShelfClick,
                            onArtistClick = onArtistClick,
                            onAlbumClick = onAlbumClick,
                            onShowSurpriseMenu = onShowSurpriseMenu,
                        )
                    }
                }
            }
        }
    }
}

private fun isHomeItemEnabledFilter(predicate: (YTItem) -> Boolean): (YTItem) -> Boolean = predicate

@Composable
private fun RhythmShelfBlock(
    shelf: HomeShelf,
    shuffleLabel: String,
    availableWidth: Dp,
    isWide: Boolean,
    isLandscape: Boolean,
    currentSongId: State<String?>,
    isPlaying: State<Boolean>,
    isItemEnabled: (YTItem) -> Boolean,
    onItemClick: (YTItem) -> Unit,
    onVideoItemClick: (YTItem) -> Unit,
    onSpeedDialItemClick: (YTItem) -> Unit,
    onItemLongClick: (YTItem) -> Unit,
    onPlayItem: (YTItem) -> Unit,
    onShuffleSongs: (List<SongItem>) -> Unit,
    onPlaySongs: (List<SongItem>) -> Unit,
    onLibraryClick: (LibraryFilterType?) -> Unit,
    onLocalShelfClick: (HomeShelf) -> Unit,
    onArtistClick: (String) -> Unit,
    onAlbumClick: (String) -> Unit,
    onShowSurpriseMenu: () -> Unit,
) {
    val isVideoShelf = shelf.style != HomeShelfStyle.SPEED_DIAL && !shelf.compactRows && shelf.items.isVideoShelf()
    Column(modifier = Modifier.fillMaxWidth()) {
        RhythmShelfHeader(
            shelf = shelf,
            shuffleLabel = shuffleLabel,
            isWide = isWide,
            isItemEnabled = isItemEnabled,
            onItemClick = if (isVideoShelf) onVideoItemClick else onItemClick,
            onShuffleSongs = onShuffleSongs,
            onPlaySongs = onPlaySongs,
            onLibraryClick = onLibraryClick,
            onLocalShelfClick = onLocalShelfClick,
        )

        if (isVideoShelf) {
            VideoShelf(
                items = shelf.items,
                onItemClick = onVideoItemClick,
                onItemLongClick = onItemLongClick,
                isWide = isWide,
                contentPadding = PaddingValues(horizontal = if (isWide) 24.dp else 16.dp),
                currentSongId = currentSongId,
                isPlaying = isPlaying,
                isItemEnabled = isItemEnabled,
                onArtistClick = onArtistClick,
                onAlbumClick = onAlbumClick,
                showDurationBadge = shelf.items.any { it is EpisodeItem },
            )
            return
        }

        when (shelf.style) {
            HomeShelfStyle.CAROUSEL,
            HomeShelfStyle.ALBUM_CAROUSEL,
            HomeShelfStyle.SIMILAR_TO,
            -> {
                RhythmHomeCardCarousel(
                    shelf = shelf,
                    isWide = isWide,
                    currentSongId = currentSongId,
                    isPlaying = isPlaying,
                    isItemEnabled = isItemEnabled,
                    onItemClick = onItemClick,
                    onPlayItem = onPlayItem,
                    onItemLongClick = onItemLongClick,
                )
            }

            HomeShelfStyle.SONG_GRID -> {
                val rows = shelf.rows ?: 2
                val useCards = rows == 2 && !shelf.compactRows
                if (useCards && shelf.items.any { it is AlbumItem || it is PlaylistItem || it is ArtistItem }) {
                    RhythmHomeCardCarousel(
                        shelf = shelf,
                        isWide = isWide,
                        currentSongId = currentSongId,
                        isPlaying = isPlaying,
                        isItemEnabled = isItemEnabled,
                        onItemClick = onItemClick,
                        onPlayItem = onPlayItem,
                        onItemLongClick = onItemLongClick,
                    )
                } else {
                    RhythmHomeSongGrid(
                        shelf = shelf,
                        availableWidth = availableWidth,
                        isWide = isWide,
                        isLandscape = isLandscape,
                        currentSongId = currentSongId,
                        isPlaying = isPlaying,
                        isItemEnabled = isItemEnabled,
                        onItemClick = onItemClick,
                        onItemLongClick = onItemLongClick,
                    )
                }
            }

            HomeShelfStyle.SPEED_DIAL -> {
                val horizontalPadding = if (isWide) 24.dp else 16.dp
                val gridState = rememberLazyGridState()
                SpeedDialGrid(
                    items = shelf.items,
                    pinnedIds = shelf.speedDialPinnedIds ?: emptyList(),
                    surprisePinned = shelf.speedDialSurprisePinned ?: false,
                    onItemClick = onSpeedDialItemClick,
                    onShowSpeedDialMenu = onItemLongClick,
                    onShowSpeedDialSecondaryMenu = onItemLongClick,
                    onShowSurpriseMenu = onShowSurpriseMenu,
                    onShowSurpriseSecondaryMenu = onShowSurpriseMenu,
                    currentSongId = currentSongId,
                    isPlaying = isPlaying,
                    isItemEnabled = isItemEnabled,
                    isLandscape = isLandscape,
                    surpriseAtEndOfFirstPage = true,
                    modifier = if (isLandscape) Modifier else Modifier.padding(horizontal = horizontalPadding),
                    contentPadding = if (isLandscape) PaddingValues(horizontal = horizontalPadding) else PaddingValues(0.dp),
                    landscapeMaxItemSize = if (isWide) 170.dp else 136.dp,
                    gridState = gridState,
                )
            }

            HomeShelfStyle.MOOD_AND_GENRES -> {
                RhythmHomeMoodsShelf(
                    shelf = shelf,
                    isWide = isWide,
                    isItemEnabled = isItemEnabled,
                    onItemClick = onItemClick,
                )
            }

            HomeShelfStyle.SONG_LIST -> {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = if (isWide) 24.dp else 16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    shelf.items.forEach { item ->
                        RhythmHomeSongCard(
                            item = item,
                            currentSongId = currentSongId,
                            isPlaying = isPlaying,
                            isItemEnabled = isItemEnabled,
                            onItemClick = onItemClick,
                            onItemLongClick = onItemLongClick,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun RhythmShelfHeader(
    shelf: HomeShelf,
    shuffleLabel: String,
    isWide: Boolean,
    isItemEnabled: (YTItem) -> Boolean,
    onItemClick: (YTItem) -> Unit,
    onShuffleSongs: (List<SongItem>) -> Unit,
    onPlaySongs: (List<SongItem>) -> Unit,
    onLibraryClick: (LibraryFilterType?) -> Unit,
    onLocalShelfClick: (HomeShelf) -> Unit,
    modifier: Modifier = Modifier,
) {
    val horizontalPadding = if (isWide) 24.dp else 16.dp
    val songs = remember(shelf.items) { shelf.items.filterIsInstance<SongItem>() }.filter(isItemEnabled)
    val isLibraryAlbums =
        shelf.headerAction == HomeShelfHeaderAction.LIBRARY && shelf.browseId?.startsWith("FEmusic_library") == true
    val navigationAction =
        if (shelf.items.isNotEmpty() || shelf.headerAction == HomeShelfHeaderAction.BROWSE || isLibraryAlbums) {
            when (shelf.resolveHeaderNavigationAction()) {
                HomeShelfHeaderAction.BROWSE -> {
                    shelf.browseId?.takeIf(String::isNotBlank)?.let { id ->
                        { onItemClick(BrowseItem(id, shelf.title, params = shelf.params)) }
                    }
                }

                HomeShelfHeaderAction.LIBRARY -> {
                    { onLibraryClick(LibraryFilterType.ALBUMS.takeIf { isLibraryAlbums }) }
                }

                HomeShelfHeaderAction.LOCAL -> {
                    { onLocalShelfClick(shelf) }
                }

                else -> {
                    null
                }
            }
        } else {
            null
        }
    val playAllClick: (() -> Unit)? =
        if (shelf.headerAction == HomeShelfHeaderAction.PLAY_ALL && songs.isNotEmpty()) {
            { onPlaySongs(songs) }
        } else {
            null
        }
    val shuffleClick: (() -> Unit)? =
        if (shelf.headerAction == HomeShelfHeaderAction.SHUFFLE && songs.isNotEmpty()) {
            { onShuffleSongs(songs) }
        } else {
            null
        }
    val avatarShape = rememberRhythmExpressiveShapeFor(ExpressiveShapeTarget.ARTIST_ART, CircleShape)

    Row(
        modifier =
            modifier
                .fillMaxWidth()
                .then(
                    if (navigationAction != null) {
                        Modifier.clickable(role = Role.Button, onClick = navigationAction)
                    } else {
                        Modifier
                    },
                ).padding(horizontal = horizontalPadding, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        shelf.thumbnail?.takeIf(String::isNotBlank)?.let { avatarUrl ->
            AsyncImage(
                url = avatarUrl,
                contentDescription = shelf.headerTitle ?: shelf.title,
                shape = avatarShape,
                modifier = Modifier.size(36.dp).clip(avatarShape),
            )
        }

        Column(modifier = Modifier.weight(1f)) {
            shelf.label?.takeIf(String::isNotBlank)?.let { label ->
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Text(
                text = shelf.headerTitle ?: shelf.title,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }

        when {
            playAllClick != null -> {
                RhythmGroupedButton(
                    size = RhythmButtonSize.Small,
                    isFillMaxWidth = false,
                ) {
                    RhythmButtonWeighted(
                        onClick = playAllClick,
                        type = RhythmButtonType.Tonal,
                        size = RhythmButtonSize.Small,
                        text = stringResource(Res.string.artist_play_all),
                        icon = MetrolistIcons.Filled.PlayArrow,
                        useWeight = false,
                    )
                }
            }

            shuffleClick != null -> {
                RhythmGroupedButton(
                    size = RhythmButtonSize.Small,
                    isFillMaxWidth = false,
                ) {
                    RhythmButtonWeighted(
                        onClick = shuffleClick,
                        type = RhythmButtonType.Tonal,
                        size = RhythmButtonSize.Small,
                        text = shuffleLabel,
                        icon = MetrolistIcons.Rounded.Shuffle,
                        useWeight = false,
                    )
                }
            }

            navigationAction != null -> {
                Surface(
                    onClick = navigationAction,
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    contentColor = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.size(32.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = MetrolistIcons.Outlined.ChevronRight,
                            contentDescription = stringResource(Res.string.see_all),
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun RhythmHomeCardCarousel(
    shelf: HomeShelf,
    isWide: Boolean,
    currentSongId: State<String?>,
    isPlaying: State<Boolean>,
    isItemEnabled: (YTItem) -> Boolean,
    onItemClick: (YTItem) -> Unit,
    onPlayItem: (YTItem) -> Unit,
    onItemLongClick: (YTItem) -> Unit,
    modifier: Modifier = Modifier,
) {
    val rowState = rememberLazyListState()
    val horizontalPadding = if (isWide) 24.dp else 16.dp
    val cardWidth = if (isWide) 172.dp else 152.dp

    LazyRow(
        state = rowState,
        flingBehavior = rememberSnapFlingBehavior(lazyListState = rowState),
        contentPadding = PaddingValues(horizontal = horizontalPadding),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        modifier = modifier.fillMaxWidth(),
    ) {
        itemsIndexed(
            items = shelf.items,
            key = { index, item -> "${shelf.key}_${canonicalHomeItemId(item)}_$index" },
        ) { _, item ->
            RhythmHomeMediaCard(
                item = item,
                cardWidth = cardWidth,
                currentSongId = currentSongId,
                isPlaying = isPlaying,
                isItemEnabled = isItemEnabled,
                onItemClick = onItemClick,
                onPlayItem = onPlayItem,
                onItemLongClick = onItemLongClick,
            )
        }
    }
}

@Composable
private fun RhythmHomeMediaCard(
    item: YTItem,
    cardWidth: Dp,
    currentSongId: State<String?>,
    isPlaying: State<Boolean>,
    isItemEnabled: (YTItem) -> Boolean,
    onItemClick: (YTItem) -> Unit,
    onPlayItem: (YTItem) -> Unit,
    onItemLongClick: (YTItem) -> Unit,
    modifier: Modifier = Modifier,
) {
    val haptics = rememberMetrolistHaptics()
    val enabled = !item.isUnavailable && isItemEnabled(item)
    val isCurrent by remember(item.id, currentSongId) {
        derivedStateOf(structuralEqualityPolicy()) { currentSongId.value == item.id }
    }
    val playing by remember(isCurrent, isPlaying) {
        derivedStateOf(structuralEqualityPolicy()) { isCurrent && isPlaying.value }
    }
    val displayedSong = (item as? SongItem)?.let { SongMetadataState.displayed(it) }
    val title = displayedSong?.title ?: item.title
    val subtitle = rhythmItemSubtitle(item, displayedSong)
    val canDirectPlay = item is AlbumItem || item is PlaylistItem || item is SongItem || item is EpisodeItem

    val targetShape =
        when (item) {
            is ArtistItem, is PodcastItem -> ExpressiveShapeTarget.ARTIST_ART
            is PlaylistItem -> ExpressiveShapeTarget.PLAYLIST_ART
            is SongItem, is EpisodeItem -> ExpressiveShapeTarget.SONG_ART
            else -> ExpressiveShapeTarget.ALBUM_ART
        }
    val fallbackShape =
        if (item is ArtistItem) CircleShape else RoundedCornerShape(18.dp)
    val artworkShape = rememberRhythmExpressiveShapeFor(target = targetShape, fallbackShape = fallbackShape)

    val scale by animateFloatAsState(
        targetValue = if (isCurrent) 1.01f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
        label = "rhythmMediaCardScale",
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
                .width(cardWidth)
                .graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                }.alpha(if (enabled) 1f else 0.38f)
                .clip(RhythmShapes.large)
                .combinedClickable(
                    enabled = enabled || item.isUnavailable,
                    onClick = {
                        if (enabled) {
                            haptics.perform(HapticEvent.PRESS)
                            CollectionPreviews.record(item)
                            onItemClick(item)
                        } else if (item.isUnavailable) {
                            UnavailableSongTaps.tapped()
                        }
                    },
                    onLongClick = {
                        haptics.perform(HapticEvent.LONG_PRESS)
                        onItemLongClick(item)
                    },
                    onLongClickLabel = stringResource(Res.string.more_options),
                ),
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(10.dp)) {
            Box(
                modifier = Modifier.fillMaxWidth().aspectRatio(1f),
                contentAlignment = Alignment.Center,
            ) {
                AsyncImage(
                    url = item.thumbnail,
                    contentDescription = title,
                    shape = artworkShape,
                    modifier = Modifier.fillMaxSize().clip(artworkShape),
                )

                if (canDirectPlay && enabled) {
                    Surface(
                        onClick = {
                            haptics.perform(HapticEvent.CONFIRM)
                            onPlayItem(item)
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
                                    isPlaying = playing,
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

            subtitle?.let { text ->
                Spacer(Modifier.height(2.dp))
                Text(
                    text = text,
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
private fun RhythmHomeSongGrid(
    shelf: HomeShelf,
    availableWidth: Dp,
    isWide: Boolean,
    isLandscape: Boolean,
    currentSongId: State<String?>,
    isPlaying: State<Boolean>,
    isItemEnabled: (YTItem) -> Boolean,
    onItemClick: (YTItem) -> Unit,
    onItemLongClick: (YTItem) -> Unit,
    modifier: Modifier = Modifier,
) {
    val rows = (shelf.rows ?: if (isLandscape) 2 else 4).coerceAtLeast(1)
    val pageCount = (shelf.items.size + rows - 1) / rows
    if (pageCount == 0) return

    val horizontalPadding = if (isWide) 24.dp else 16.dp
    val pageWidth = (availableWidth - horizontalPadding * 2 - 20.dp).coerceIn(260.dp, 380.dp)
    val pagerState = rememberPagerState { pageCount }

    HorizontalPager(
        state = pagerState,
        pageSize = PageSize.Fixed(pageWidth),
        pageSpacing = 12.dp,
        contentPadding = PaddingValues(horizontal = horizontalPadding),
        verticalAlignment = Alignment.Top,
        key = { page -> "${shelf.key}_page_$page" },
        modifier = modifier.fillMaxWidth().clipToBounds(),
    ) { page ->
        val startIndex = page * rows
        val endIndex = minOf(startIndex + rows, shelf.items.size)
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            for (index in startIndex until endIndex) {
                RhythmHomeSongCard(
                    item = shelf.items[index],
                    currentSongId = currentSongId,
                    isPlaying = isPlaying,
                    isItemEnabled = isItemEnabled,
                    onItemClick = onItemClick,
                    onItemLongClick = onItemLongClick,
                )
            }
        }
    }
}

@Composable
private fun RhythmHomeSongCard(
    item: YTItem,
    currentSongId: State<String?>,
    isPlaying: State<Boolean>,
    isItemEnabled: (YTItem) -> Boolean,
    onItemClick: (YTItem) -> Unit,
    onItemLongClick: (YTItem) -> Unit,
    modifier: Modifier = Modifier,
) {
    val haptics = rememberMetrolistHaptics()
    val enabled = !item.isUnavailable && isItemEnabled(item)
    val isCurrent by remember(item.id, currentSongId) {
        derivedStateOf(structuralEqualityPolicy()) { currentSongId.value == item.id }
    }
    val playing by remember(isCurrent, isPlaying) {
        derivedStateOf(structuralEqualityPolicy()) { isCurrent && isPlaying.value }
    }
    val displayedSong = (item as? SongItem)?.let { SongMetadataState.displayed(it) }
    val title = displayedSong?.title ?: item.title
    val unknownText = stringResource(Res.string.unknown)
    val subtitle = rhythmItemSubtitle(item, displayedSong) ?: unknownText
    val durationText =
        when (item) {
            is SongItem -> item.duration?.takeIf { it > 0 }?.let { formatDuration(it * 1000) }
            is EpisodeItem -> item.durationText ?: item.duration?.takeIf { it > 0 }?.let { formatDuration(it * 1000) }
            else -> null
        }
    val isExplicit = (item as? SongItem)?.isExplicit == true || (item as? AlbumItem)?.isExplicit == true
    val artworkShape =
        rememberRhythmExpressiveShapeFor(
            target = ExpressiveShapeTarget.SONG_ART,
            fallbackShape = RoundedCornerShape(14.dp),
        )

    Surface(
        shape = RhythmExpressiveShapeTokens.Medium,
        color =
            if (isCurrent) {
                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
            } else {
                MaterialTheme.colorScheme.surfaceContainerHigh
            },
        modifier =
            modifier
                .fillMaxWidth()
                .alpha(if (enabled) 1f else 0.38f)
                .clip(RhythmExpressiveShapeTokens.Medium)
                .combinedClickable(
                    enabled = enabled || item.isUnavailable,
                    onClick = {
                        if (enabled) {
                            haptics.perform(HapticEvent.PRESS)
                            CollectionPreviews.record(item)
                            onItemClick(item)
                        } else if (item.isUnavailable) {
                            UnavailableSongTaps.tapped()
                        }
                    },
                    onLongClick = {
                        haptics.perform(HapticEvent.LONG_PRESS)
                        onItemLongClick(item)
                    },
                    onLongClickLabel = stringResource(Res.string.more_options),
                ),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(modifier = Modifier.size(54.dp), contentAlignment = Alignment.Center) {
                AsyncImage(
                    url = item.thumbnail,
                    contentDescription = title,
                    shape = artworkShape,
                    modifier = Modifier.fillMaxSize().clip(artworkShape),
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.SemiBold,
                    color = if (isCurrent) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                    maxLines = if (Settings.shared.multilineSongTitles) 2 else 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    if (isExplicit) {
                        Text(
                            text = stringResource(Res.string.explicit),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                        )
                    }
                    Text(
                        text = listOfNotNull(subtitle, durationText).joinToString(" • "),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            if (isCurrent) {
                PlayingEqIcon(
                    isPlaying = playing,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp),
                )
            }

            IconButton(
                onClick = {
                    haptics.perform(HapticEvent.PRESS)
                    onItemLongClick(item)
                },
                modifier = Modifier.size(36.dp),
            ) {
                Icon(
                    imageVector = MetrolistIcons.Outlined.MoreVert,
                    contentDescription = stringResource(Res.string.more_options),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp),
                )
            }
        }
    }
}

@Composable
private fun RhythmHomeMoodsShelf(
    shelf: HomeShelf,
    isWide: Boolean,
    isItemEnabled: (YTItem) -> Boolean,
    onItemClick: (YTItem) -> Unit,
    modifier: Modifier = Modifier,
) {
    val rows = 4
    val count = shelf.items.size
    val pageCount = (count + rows - 1) / rows
    if (pageCount == 0) return
    val cardWidth = if (isWide) 240.dp else 185.dp
    val horizontalPadding = if (isWide) 24.dp else 16.dp
    val pagerState = rememberPagerState { pageCount }

    HorizontalPager(
        state = pagerState,
        pageSize = PageSize.Fixed(cardWidth),
        pageSpacing = 6.dp,
        contentPadding = PaddingValues(horizontal = horizontalPadding),
        verticalAlignment = Alignment.Top,
        key = { page -> "${shelf.key}_mood_page_$page" },
        modifier = modifier.fillMaxWidth().clipToBounds(),
    ) { page ->
        val startIndex = page * rows
        val endIndex = minOf(startIndex + rows, count)
        Column(
            modifier = Modifier.width(cardWidth),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            for (index in startIndex until endIndex) {
                val item = shelf.items[index]
                GenreCard(
                    title = item.title,
                    onClick = { if (isItemEnabled(item)) onItemClick(item) },
                    shape =
                        RoundedCornerShape(
                            topStart = if (index == 0) 14.dp else 6.dp,
                            topEnd = if (index == (count - 1) / 4 * 4) 14.dp else 6.dp,
                            bottomStart = if (index == minOf(3, count - 1)) 14.dp else 6.dp,
                            bottomEnd = if (index == count - 1) 14.dp else 6.dp,
                        ),
                    modifier = Modifier.width(cardWidth),
                )
            }
        }
    }
}

@Composable
private fun RhythmShelfTransition(
    shelf: HomeShelf,
    content: @Composable (HomeShelf) -> Unit,
) {
    val spatial = MaterialTheme.motionScheme.defaultSpatialSpec<Float>()
    val sizeSpec = MaterialTheme.motionScheme.defaultSpatialSpec<IntSize>()
    val effects = MaterialTheme.motionScheme.defaultEffectsSpec<Float>()
    val fastEffects = MaterialTheme.motionScheme.fastEffectsSpec<Float>()
    AnimatedContent(
        targetState = shelf,
        contentKey = { current -> current.items.map(YTItem::id) },
        transitionSpec = {
            (fadeIn(effects) + scaleIn(spatial, initialScale = 0.96f))
                .togetherWith(fadeOut(fastEffects))
                .using(SizeTransform(clip = false) { _, _ -> sizeSpec })
        },
        label = "rhythmHomeShelf",
    ) { current ->
        content(current)
    }
}

@Composable
private fun RhythmRevalidationIndicator(
    visible: Boolean,
    modifier: Modifier = Modifier,
) {
    val refreshing = stringResource(Res.string.refreshing)
    val effects = MaterialTheme.motionScheme.defaultEffectsSpec<Float>()
    val spatial = MaterialTheme.motionScheme.fastSpatialSpec<IntSize>()
    AnimatedVisibility(
        visible = visible,
        modifier = modifier,
        enter = fadeIn(effects) + expandVertically(spatial, expandFrom = Alignment.Top),
        exit = fadeOut(effects) + shrinkVertically(spatial, shrinkTowards = Alignment.Top),
    ) {
        ContainedLoadingIndicator(
            modifier =
                Modifier
                    .padding(8.dp)
                    .semantics {
                        contentDescription = refreshing
                        liveRegion = LiveRegionMode.Polite
                    },
        )
    }
}

@Composable
private fun RhythmSpeedDialSurpriseMenu(
    isPinned: Boolean,
    onDismiss: () -> Unit,
    onSetPinned: (Boolean) -> Unit,
) {
    AdaptiveModalBottomSheet(onDismissRequest = onDismiss) {
        Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp)) {
            Text(
                text = stringResource(Res.string.shuffle),
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            )
            ListItem(
                leadingContent = {
                    Icon(
                        if (isPinned) MetrolistIcons.Outlined.KeepOff else MetrolistIcons.Filled.PushPin,
                        contentDescription = null,
                    )
                },
                modifier =
                    Modifier.clickable {
                        onSetPinned(!isPinned)
                        onDismiss()
                    },
            ) {
                Text(stringResource(if (isPinned) Res.string.unpin_from_speed_dial else Res.string.pin_to_speed_dial))
            }
        }
    }
}

@Composable
private fun rememberRhythmHomePagination(
    uiState: HomeUiState,
    listState: LazyListState,
    onLoadMore: () -> Unit,
): NestedScrollConnection {
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    val currentState by rememberUpdatedState(uiState)
    val loadMore by rememberUpdatedState(onLoadMore)
    var scrollRevision by remember(listState) { mutableLongStateOf(0L) }
    val connection =
        remember(listState) {
            object : NestedScrollConnection {
                override fun onPreScroll(
                    available: Offset,
                    source: NestedScrollSource,
                ): Offset {
                    if (available.y < 0f) scrollRevision++
                    return Offset.Zero
                }
            }
        }

    LaunchedEffect(lifecycle, listState, uiState.selectedChip, uiState.isRefreshing) {
        lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
            val trigger = HomePaginationTrigger()
            snapshotFlow {
                val layout = listState.layoutInfo
                val nearEnd =
                    layout.visibleItemsInfo
                        .lastOrNull()
                        ?.index
                        ?.let { it >= layout.totalItemsCount - 3 } == true
                Triple(currentState, nearEnd, scrollRevision)
            }.collect { (state, nearEnd, revision) ->
                if (trigger.shouldLoad(state, nearEnd, revision)) loadMore()
            }
        }
    }
    return connection
}

private fun HomeShelf.resolveHeaderNavigationAction(): HomeShelfHeaderAction =
    if (items.isNotEmpty() && style != HomeShelfStyle.MOOD_AND_GENRES) {
        HomeShelfHeaderAction.LOCAL
    } else {
        headerAction
    }

private fun extractDiscoverItems(
    shelves: List<HomeShelf>,
    uiState: HomeUiState,
): List<YTItem> {
    val seenIds = HashSet<String>()
    val primary = mutableListOf<YTItem>()
    val secondary = mutableListOf<YTItem>()

    fun record(item: YTItem) {
        if (item.thumbnail.isNullOrBlank()) return
        if (item is BrowseItem) return
        if ((item as? PlaylistItem)?.isLocal == true) return
        if ((item as? SongItem)?.isLocal == true) return
        if (!seenIds.add(item.id)) return
        when (item) {
            is AlbumItem, is PlaylistItem -> primary.add(item)
            else -> secondary.add(item)
        }
    }

    shelves
        .asSequence()
        .filter { shelf ->
            shelf.style != HomeShelfStyle.MOOD_AND_GENRES &&
                shelf.browseId?.startsWith("FEmusic_library") != true &&
                shelf.headerAction != HomeShelfHeaderAction.LIBRARY
        }.flatMap { it.items.asSequence() }
        .forEach(::record)

    if (primary.size < 3) {
        uiState.albumCharts.forEach(::record)
        uiState.newReleases.forEach(::record)
        uiState.quickPicks.forEach(::record)
    }

    return (primary + secondary).take(DISCOVER_CAROUSEL_MAX_ITEMS)
}

private fun rhythmItemSubtitle(
    item: YTItem,
    displayedSong: SongItem?,
): String? =
    when (item) {
        is SongItem -> {
            val song = displayedSong ?: item
            song.artists
                .joinToString(", ") { it.name }
                .takeIf(String::isNotBlank)
                ?: song.album?.name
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
            ).distinct().joinToString(" • ").takeIf(String::isNotBlank)
        }

        is BrowseItem -> {
            null
        }
    }
