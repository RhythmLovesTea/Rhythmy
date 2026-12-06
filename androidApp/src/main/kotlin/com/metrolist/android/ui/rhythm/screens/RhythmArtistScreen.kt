@file:OptIn(
    ExperimentalMaterial3Api::class,
    ExperimentalMaterial3ExpressiveApi::class,
)

package com.metrolist.android.ui.rhythm.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.focusGroup
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerDefaults
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.BiasAlignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.metrolist.android.ui.rhythm.components.RhythmButtonSize
import com.metrolist.android.ui.rhythm.components.RhythmButtonType
import com.metrolist.android.ui.rhythm.components.RhythmButtonWeighted
import com.metrolist.android.ui.rhythm.components.RhythmGroupedButton
import com.metrolist.android.ui.rhythm.components.RhythmMediaGridCard
import com.metrolist.android.ui.rhythm.components.RhythmSongRow
import com.metrolist.android.ui.rhythm.theme.ExpressiveShapeTarget
import com.metrolist.android.ui.rhythm.theme.RhythmExpressiveShapeTokens
import com.metrolist.android.ui.rhythm.theme.rememberRhythmExpressiveShapeFor
import com.metrolist.shared.generated.resources.Res
import com.metrolist.shared.generated.resources.about
import com.metrolist.shared.generated.resources.action_like
import com.metrolist.shared.generated.resources.artist_actions
import com.metrolist.shared.generated.resources.artist_latest_release
import com.metrolist.shared.generated.resources.artist_play_all
import com.metrolist.shared.generated.resources.artist_refresh
import com.metrolist.shared.generated.resources.artist_subscriber_count
import com.metrolist.shared.generated.resources.back
import com.metrolist.shared.generated.resources.error_occurred
import com.metrolist.shared.generated.resources.error_unknown
import com.metrolist.shared.generated.resources.loading
import com.metrolist.shared.generated.resources.monthly_audience_short
import com.metrolist.shared.generated.resources.more_options
import com.metrolist.shared.generated.resources.play
import com.metrolist.shared.generated.resources.radio
import com.metrolist.shared.generated.resources.retry
import com.metrolist.shared.generated.resources.see_all
import com.metrolist.shared.generated.resources.show_less
import com.metrolist.shared.generated.resources.show_more
import com.metrolist.shared.generated.resources.shuffle
import com.metrolist.shared.generated.resources.subscribe
import com.metrolist.shared.generated.resources.subscribed
import com.metrolist.shared.generated.resources.top_tracks
import com.metrolist.shared.generated.resources.unblock
import com.metrolist.shared.generated.resources.unlike
import com.metrolist.shared.model.AlbumItem
import com.metrolist.shared.model.ArtistItem
import com.metrolist.shared.model.ArtistPageResult
import com.metrolist.shared.model.SongItem
import com.metrolist.shared.model.YTItem
import com.metrolist.shared.model.isVideoShelf
import com.metrolist.shared.settings.displayTitle
import com.metrolist.shared.ui.LocalIsTv
import com.metrolist.shared.ui.components.BlurredArtworkBackground
import com.metrolist.shared.ui.components.CollectionPreviews
import com.metrolist.shared.ui.components.ExpandableText
import com.metrolist.shared.ui.components.ExplicitBadge
import com.metrolist.shared.ui.components.LocalDownloadedSongIds
import com.metrolist.shared.ui.components.RefreshIndicator
import com.metrolist.shared.ui.components.SectionTitle
import com.metrolist.shared.ui.components.VideoShelf
import com.metrolist.shared.ui.components.images.AsyncImage
import com.metrolist.shared.ui.components.loadingShimmer
import com.metrolist.shared.ui.icons.MetrolistIcons
import com.metrolist.shared.ui.navigation.AdaptiveWidthBreakpoint
import com.metrolist.shared.ui.navigation.AlbumArtworkSource
import com.metrolist.shared.ui.navigation.ContentMaxWidth
import com.metrolist.shared.ui.navigation.navigationPageSource
import com.metrolist.shared.ui.navigation.navigationPopupSource
import com.metrolist.shared.ui.navigation.widthBreakpoint
import com.metrolist.shared.ui.utils.DragScrollableColumn
import com.metrolist.shared.ui.utils.carouselScroll
import com.metrolist.shared.ui.utils.desktopArrowScroll
import com.metrolist.shared.utils.highResolutionArtworkUrl
import com.metrolist.shared.utils.isPullToRefreshSupported
import com.metrolist.shared.utils.monthlyAudienceText
import com.metrolist.shared.utils.parseAudienceCount
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withTimeoutOrNull
import org.jetbrains.compose.resources.stringResource

/**
 * Rhythm-styled artist detail screen with parallax banner art, connected action group,
 * grouped top tracks, media carousels, and an expressive About card.
 */
@Composable
fun RhythmArtistScreen(
    artist: ArtistItem?,
    artistId: String,
    sections: Map<String, List<YTItem>>,
    isLoading: Boolean,
    errorMessage: String?,
    onRefresh: () -> Unit,
    onItemClick: (String, YTItem) -> Unit,
    onItemLongClick: (YTItem) -> Unit,
    onBackClick: (() -> Unit)?,
    onPlayAllClick: () -> Unit,
    onShuffleClick: () -> Unit,
    onMixClick: () -> Unit,
    modifier: Modifier = Modifier,
    initialArtistName: String? = null,
    currentSongId: String? = null,
    isPlaying: Boolean = false,
    onItemsVisible: ((List<YTItem>) -> Unit)? = null,
    sectionBrowseIds: Map<String, Pair<String?, String?>> = emptyMap(),
    loadableSections: Set<String> = emptySet(),
    sectionContinuation: (@Composable (String) -> Unit)? = null,
    onVideoItemClick: (String, YTItem) -> Unit = onItemClick,
    onAlbumArtworkClick: ((AlbumItem, String) -> Unit)? = null,
    songContainer: @Composable (SongItem, @Composable () -> Unit) -> Unit = { _, content -> content() },
    onSectionClick: ((String, String?, String) -> Unit)? = null,
    onVideoSectionClick: ((String, String?, String) -> Unit)? = onSectionClick,
    onPlayItem: ((YTItem) -> Unit)? = null,
    isSongLiked: ((String) -> Boolean)? = null,
    onLikeSong: ((SongItem) -> Unit)? = null,
    onMenuClick: (() -> Unit)? = null,
    onRefreshClick: (() -> Unit)? = null,
    listState: LazyListState? = null,
    contentPadding: PaddingValues = PaddingValues(0.dp),
    headerWindowInsets: WindowInsets = WindowInsets.statusBars,
    isSubscribed: Boolean = false,
    subscribeSuccessCount: Int = 0,
    showSubscribe: Boolean = false,
    onSubscribeClick: () -> Unit = {},
    onUnblockClick: () -> Unit = {},
    description: String? = artist?.description,
    aboutImageUrl: String? = artist?.banner ?: artist?.thumbnail,
    onAboutClick: (() -> Unit)? = null,
    headerVideoLayer: (@Composable (Modifier) -> Unit)? = null,
    onAppBarVisibleChange: (Boolean) -> Unit = {},
    overlay: @Composable () -> Unit = {},
) {
    val initialArtist =
        remember(artistId, initialArtistName) {
            CollectionPreviews.artist(artistId) ?: ArtistItem(artistId, initialArtistName.orEmpty(), null)
        }
    val state = listState ?: rememberLazyListState()
    Box(modifier.fillMaxSize()) {
        RhythmArtistLayout(
            isLoading = isLoading,
            hasContent = artist != null,
            errorMessage = errorMessage,
            onRefresh = onRefresh,
            onBackClick = onBackClick,
        ) {
            RhythmArtistContent(
                artist = artist ?: initialArtist,
                isPlaceholder = artist == null,
                currentSongId = currentSongId,
                isPlaying = isPlaying,
                onItemsVisible = onItemsVisible,
                sections = sections,
                sectionBrowseIds = sectionBrowseIds,
                loadableSections = loadableSections,
                sectionContinuation = sectionContinuation,
                onItemClick = onItemClick,
                onVideoItemClick = onVideoItemClick,
                onAlbumArtworkClick = onAlbumArtworkClick,
                onItemLongClick = onItemLongClick,
                songContainer = songContainer,
                onSectionClick = onSectionClick,
                onVideoSectionClick = onVideoSectionClick,
                onPlayItem = onPlayItem,
                isSongLiked = isSongLiked,
                onLikeSong = onLikeSong,
                onBackClick = onBackClick,
                onMenuClick = onMenuClick,
                onPlayAllClick = onPlayAllClick,
                onShuffleClick = onShuffleClick,
                onMixClick = onMixClick,
                onRefreshClick = onRefreshClick,
                listState = state,
                contentPadding = contentPadding,
                headerWindowInsets = headerWindowInsets,
                isSubscribed = isSubscribed,
                subscribeSuccessCount = subscribeSuccessCount,
                showSubscribe = showSubscribe,
                onSubscribeClick = onSubscribeClick,
                onUnblockClick = onUnblockClick,
                description = description,
                aboutImageUrl = aboutImageUrl,
                onAboutClick = onAboutClick,
                headerVideoLayer = headerVideoLayer,
                onAppBarVisibleChange = onAppBarVisibleChange,
            )
        }
        overlay()
    }
}

@Composable
private fun RhythmArtistLayout(
    isLoading: Boolean,
    hasContent: Boolean,
    errorMessage: String?,
    onRefresh: () -> Unit,
    onBackClick: (() -> Unit)?,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Column(modifier.fillMaxSize()) {
        if (hasContent && errorMessage != null) {
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .windowInsetsPadding(WindowInsets.statusBars),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(errorMessage, color = MaterialTheme.colorScheme.error, modifier = Modifier.weight(1f))
                TextButton(onClick = onRefresh, enabled = !isLoading, shapes = ButtonDefaults.shapes()) {
                    Text(stringResource(Res.string.retry))
                }
            }
        }
        if (!hasContent && !isLoading && onBackClick != null) {
            Row(Modifier.fillMaxWidth().windowInsetsPadding(WindowInsets.statusBars), verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBackClick, shapes = IconButtonDefaults.shapes()) {
                    Icon(MetrolistIcons.AutoMirrored.Filled.ArrowBack, stringResource(Res.string.back))
                }
            }
        }

        val layoutBody = @Composable {
            when {
                !hasContent && !isLoading -> {
                    Column(
                        Modifier.fillMaxSize().padding(horizontal = 24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterVertically),
                    ) {
                        Text(stringResource(Res.string.error_occurred), color = MaterialTheme.colorScheme.error)
                        Text(errorMessage?.takeIf(String::isNotBlank) ?: stringResource(Res.string.error_unknown))
                        Button(onClick = onRefresh, shapes = ButtonDefaults.shapes()) { Text(stringResource(Res.string.retry)) }
                    }
                }

                else -> {
                    content()
                }
            }
        }

        if (isPullToRefreshSupported) {
            var userRefreshing by remember { mutableStateOf(false) }
            val isLoadingNow by rememberUpdatedState(isLoading && hasContent)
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
                    Box(Modifier.align(Alignment.TopCenter).windowInsetsPadding(WindowInsets.statusBars)) {
                        RefreshIndicator(state = refreshState, isRefreshing = userRefreshing)
                    }
                },
                modifier = Modifier.weight(1f),
            ) {
                layoutBody()
            }
        } else {
            Box(Modifier.weight(1f)) { layoutBody() }
        }
    }
}

@Composable
private fun RhythmArtistContent(
    artist: ArtistItem,
    isPlaceholder: Boolean,
    currentSongId: String?,
    isPlaying: Boolean,
    onItemsVisible: ((List<YTItem>) -> Unit)?,
    sections: Map<String, List<YTItem>>,
    sectionBrowseIds: Map<String, Pair<String?, String?>>,
    loadableSections: Set<String>,
    sectionContinuation: (@Composable (String) -> Unit)?,
    onItemClick: (String, YTItem) -> Unit,
    onVideoItemClick: (String, YTItem) -> Unit,
    onAlbumArtworkClick: ((AlbumItem, String) -> Unit)?,
    onItemLongClick: (YTItem) -> Unit,
    songContainer: @Composable (SongItem, @Composable () -> Unit) -> Unit,
    onSectionClick: ((String, String?, String) -> Unit)?,
    onVideoSectionClick: ((String, String?, String) -> Unit)?,
    onPlayItem: ((YTItem) -> Unit)?,
    isSongLiked: ((String) -> Boolean)?,
    onLikeSong: ((SongItem) -> Unit)?,
    onBackClick: (() -> Unit)?,
    onMenuClick: (() -> Unit)?,
    onPlayAllClick: () -> Unit,
    onShuffleClick: () -> Unit,
    onMixClick: () -> Unit,
    onRefreshClick: (() -> Unit)?,
    listState: LazyListState,
    contentPadding: PaddingValues,
    headerWindowInsets: WindowInsets,
    isSubscribed: Boolean,
    subscribeSuccessCount: Int,
    showSubscribe: Boolean,
    onSubscribeClick: () -> Unit,
    onUnblockClick: () -> Unit,
    description: String?,
    aboutImageUrl: String?,
    onAboutClick: (() -> Unit)?,
    headerVideoLayer: (@Composable (Modifier) -> Unit)?,
    onAppBarVisibleChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val page = remember(sections, sectionBrowseIds) { ArtistPageResult(sections, sectionBrowseIds) }
    val loadingText = stringResource(Res.string.loading)
    val topTracksSection = remember(page) { page.topTracksSection }
    val videoSections = remember(page) { page.videoSections }
    val librarySection = remember(page) { page.librarySection }
    val isTv = LocalIsTv.current
    val contentFocusRequester = remember { FocusRequester() }
    val contentFocus = if (isTv) Modifier.focusRequester(contentFocusRequester).focusGroup() else Modifier

    BoxWithConstraints(
        modifier = modifier.fillMaxSize().background(MaterialTheme.colorScheme.surface),
        contentAlignment = Alignment.TopCenter,
    ) {
        val widthBreakpoint = maxWidth.widthBreakpoint
        val isWide = widthBreakpoint >= AdaptiveWidthBreakpoint.EXPANDED
        val isMedium = widthBreakpoint == AdaptiveWidthBreakpoint.MEDIUM
        val squareHeader = !isWide && !isMedium
        val headerImageHeight =
            if (squareHeader) {
                minOf(maxWidth, maxHeight * 0.56f)
            } else {
                minOf(maxHeight / 2, if (isWide) 260.dp else 360.dp)
            }
        val titleBottom = remember { mutableFloatStateOf(Float.POSITIVE_INFINITY) }
        val surface = MaterialTheme.colorScheme.surface
        val headerTop = contentPadding.calculateTopPadding()

        RhythmArtistBannerImage(
            imageUrl = if (squareHeader) artist.thumbnail ?: artist.banner else artist.banner ?: artist.thumbnail,
            square = squareHeader,
            headerVideoLayer = headerVideoLayer,
            modifier =
                Modifier
                    .padding(top = headerTop)
                    .fillMaxWidth()
                    .height(headerImageHeight)
                    .clipToBounds()
                    .then(
                        if (isPlaceholder && artist.banner == null && artist.thumbnail == null) {
                            Modifier.loadingShimmer().background(MaterialTheme.colorScheme.surfaceContainerHigh)
                        } else {
                            Modifier
                        },
                    ),
        )

        DragScrollableColumn(
            state = listState,
            modifier =
                Modifier
                    .fillMaxSize()
                    .drawBehind {
                        val coverTop =
                            if (listState.firstVisibleItemIndex == 0) {
                                (headerTop + headerImageHeight).toPx() - listState.firstVisibleItemScrollOffset
                            } else {
                                0f
                            }
                        val top = coverTop.coerceAtLeast(0f)
                        val radius = minOf(28.dp.toPx(), top)
                        drawRoundRect(
                            color = surface,
                            topLeft = Offset(0f, top),
                            size = Size(size.width, size.height - top + radius),
                            cornerRadius = CornerRadius(radius),
                        )
                    }.desktopArrowScroll(listState)
                    .then(contentFocus)
                    .then(
                        if (isPlaceholder) {
                            Modifier.semantics {
                                contentDescription = loadingText
                                liveRegion = LiveRegionMode.Polite
                            }
                        } else {
                            Modifier
                        },
                    ),
            contentPadding = contentPadding,
        ) {
            item(key = "artist_header", contentType = "header") {
                Column {
                    Spacer(Modifier.height(headerImageHeight))
                    Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                        Column(
                            Modifier
                                .widthIn(max = ContentMaxWidth)
                                .fillMaxWidth()
                                .padding(horizontal = if (isWide) 24.dp else 18.dp, vertical = 14.dp),
                        ) {
                            RhythmArtistHeaderDetails(
                                artist = artist,
                                isPlaceholder = isPlaceholder,
                                isWide = isWide,
                                isMedium = isMedium,
                                isSubscribed = isSubscribed,
                                subscribeSuccessCount = subscribeSuccessCount,
                                showSubscribe = showSubscribe,
                                onPlayAllClick = onPlayAllClick,
                                onShuffleClick = onShuffleClick,
                                onMixClick = onMixClick,
                                onSubscribeClick = onSubscribeClick,
                                onUnblockClick = onUnblockClick,
                                onMenuClick = onMenuClick.takeIf { isWide || isMedium },
                                onTitleBottom = { titleBottom.floatValue = it },
                            )
                            val inlineDescription = description.takeIf { onAboutClick == null && !it.isNullOrBlank() }
                            if (inlineDescription != null) {
                                Spacer(Modifier.height(14.dp))
                                ExpandableText(
                                    text = inlineDescription,
                                    collapsedMaxLines = 3,
                                    showMoreText = stringResource(Res.string.show_more),
                                    showLessText = stringResource(Res.string.show_less),
                                )
                            }
                        }
                    }
                }
            }

            if (isPlaceholder) {
                item(key = "artist_loading_sections", contentType = "loading") {
                    RhythmArtistLoadingPlaceholder(isWide = isWide, isMedium = isMedium)
                }
            } else {
                renderRhythmArtistSections(
                    artistId = artist.id,
                    topTracksSection = topTracksSection,
                    videoSections = videoSections,
                    librarySection = librarySection,
                    currentSongId = currentSongId,
                    isPlaying = isPlaying,
                    onItemsVisible = onItemsVisible,
                    sections = sections,
                    sectionBrowseIds = sectionBrowseIds,
                    loadableSections = loadableSections,
                    sectionContinuation = sectionContinuation,
                    onItemClick = onItemClick,
                    onVideoItemClick = onVideoItemClick,
                    onAlbumArtworkClick = onAlbumArtworkClick,
                    onItemLongClick = onItemLongClick,
                    songContainer = songContainer,
                    onSectionClick = onSectionClick,
                    onVideoSectionClick = onVideoSectionClick,
                    onPlayItem = onPlayItem,
                    isSongLiked = isSongLiked,
                    onLikeSong = onLikeSong,
                    isWide = isWide,
                    isMedium = isMedium,
                    aboutBlock =
                        onAboutClick?.let { onClick ->
                            {
                                item(key = "artist_about", contentType = "about") {
                                    RhythmArtistAboutCard(
                                        artist = artist,
                                        description = description,
                                        imageUrl = aboutImageUrl,
                                        isWide = isWide,
                                        descriptionLines = if (isWide || isMedium) 2 else 4,
                                        onClick = onClick,
                                    )
                                }
                            }
                        },
                )
            }

            item(key = "artist_footer_space", contentType = "spacer") {
                Spacer(Modifier.height(24.dp))
            }
        }

        val barMenuClick = onMenuClick.takeIf { !isWide && !isMedium }
        if (onBackClick != null || barMenuClick != null || onRefreshClick != null) {
            val appBarBottom = remember { mutableFloatStateOf(0f) }
            val showAppBar by remember(listState) {
                derivedStateOf { listState.firstVisibleItemIndex > 0 || titleBottom.floatValue <= appBarBottom.floatValue }
            }
            LaunchedEffect(showAppBar) { onAppBarVisibleChange(showAppBar) }
            val progress by animateFloatAsState(
                targetValue = if (showAppBar) 1f else 0f,
                animationSpec = MaterialTheme.motionScheme.fastEffectsSpec(),
                label = "rhythmArtistBarProgress",
            )
            val iconColor = lerp(Color.White, MaterialTheme.colorScheme.onSurface, progress)
            val buttonModifier =
                Modifier
                    .drawBehind { drawCircle(Color.Black, alpha = 0.42f * (1f - progress)) }
                    .focusProperties { if (isTv) down = contentFocusRequester }
            TopAppBar(
                title = {
                    Text(
                        artist.displayTitle,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier =
                            Modifier
                                .graphicsLayer { alpha = progress }
                                .then(if (isPlaceholder) Modifier.clearAndSetSemantics {} else Modifier),
                    )
                },
                navigationIcon = {
                    if (onBackClick != null) {
                        IconButton(onClick = onBackClick, modifier = buttonModifier, shapes = IconButtonDefaults.shapes()) {
                            Icon(MetrolistIcons.AutoMirrored.Filled.ArrowBack, stringResource(Res.string.back), tint = iconColor)
                        }
                    }
                },
                actions = {
                    if (onRefreshClick != null) {
                        IconButton(onClick = onRefreshClick, modifier = buttonModifier, shapes = IconButtonDefaults.shapes()) {
                            Icon(MetrolistIcons.Outlined.Refresh, stringResource(Res.string.artist_refresh), tint = iconColor)
                        }
                    }
                    if (barMenuClick != null) {
                        IconButton(
                            onClick = barMenuClick,
                            modifier = buttonModifier.navigationPopupSource(),
                            shapes = IconButtonDefaults.shapes(),
                        ) {
                            Icon(MetrolistIcons.Default.MoreVert, stringResource(Res.string.artist_actions), tint = iconColor)
                        }
                    }
                },
                modifier =
                    Modifier
                        .onGloballyPositioned { appBarBottom.floatValue = it.boundsInWindow().bottom }
                        .drawBehind { drawRect(surface, alpha = progress) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent),
                windowInsets = headerWindowInsets,
            )
        }
    }
}

@Composable
private fun RhythmArtistBannerImage(
    imageUrl: String?,
    square: Boolean,
    headerVideoLayer: (@Composable (Modifier) -> Unit)?,
    modifier: Modifier = Modifier,
) {
    val resolvedImageUrl = remember(imageUrl) { imageUrl?.let(::highResolutionArtworkUrl) }
    var currentUrl by remember { mutableStateOf(resolvedImageUrl) }
    var previousUrl by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(resolvedImageUrl) {
        if (resolvedImageUrl != currentUrl) {
            previousUrl = currentUrl
            currentUrl = resolvedImageUrl
        }
    }

    val imageAlignment = if (square) Alignment.Center else BiasAlignment(0f, -0.65f)
    val surface = MaterialTheme.colorScheme.surface
    Box(modifier) {
        BlurredArtworkBackground(
            url = currentUrl,
            modifier = Modifier.fillMaxSize(),
            blurRadiusPx = with(LocalDensity.current) { 48.dp.toPx() },
            verticalBias = -0.65f,
        )
        Box(
            modifier =
                Modifier
                    .align(Alignment.Center)
                    .widthIn(max = ContentMaxWidth)
                    .fillMaxHeight()
                    .then(if (square) Modifier else Modifier.bannerEdgeFadeMask()),
        ) {
            AsyncImage(
                url = currentUrl,
                previewUrl = previousUrl,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop,
                alignment = imageAlignment,
            )
        }
        headerVideoLayer?.invoke(Modifier.matchParentSize())
        if (!square) {
            Box(
                Modifier
                    .fillMaxSize()
                    .background(
                        Brush.horizontalGradient(
                            0f to Color.Black.copy(alpha = 0.6f),
                            0.15f to Color.Transparent,
                            0.85f to Color.Transparent,
                            1f to Color.Black.copy(alpha = 0.6f),
                        ),
                    ),
            )
        }
        Box(
            Modifier
                .fillMaxSize()
                .background(
                    if (square) {
                        Brush.verticalGradient(
                            0f to Color.Black.copy(alpha = 0.25f),
                            0.18f to Color.Transparent,
                            0.74f to Color.Transparent,
                            0.9f to surface.copy(alpha = 0.72f),
                            1f to surface,
                        )
                    } else {
                        Brush.verticalGradient(
                            0f to Color.Black.copy(alpha = 0.25f),
                            0.3f to Color.Transparent,
                            0.62f to surface.copy(alpha = 0.5f),
                            0.85f to surface.copy(alpha = 0.88f),
                            1f to surface,
                        )
                    },
                ),
        )
    }
}

private fun Modifier.bannerEdgeFadeMask(): Modifier =
    graphicsLayer(compositingStrategy = CompositingStrategy.Offscreen)
        .drawWithCache {
            val edgeMask =
                Brush.horizontalGradient(
                    0f to Color.Black,
                    0.12f to Color.Transparent,
                    0.88f to Color.Transparent,
                    1f to Color.Black,
                )
            onDrawWithContent {
                drawContent()
                drawRect(brush = edgeMask, blendMode = BlendMode.DstOut)
            }
        }

@Composable
private fun RhythmArtistHeaderDetails(
    artist: ArtistItem,
    isPlaceholder: Boolean,
    isWide: Boolean,
    isMedium: Boolean,
    isSubscribed: Boolean,
    subscribeSuccessCount: Int,
    showSubscribe: Boolean,
    onPlayAllClick: () -> Unit,
    onShuffleClick: () -> Unit,
    onMixClick: () -> Unit,
    onSubscribeClick: () -> Unit,
    onUnblockClick: () -> Unit,
    onMenuClick: (() -> Unit)?,
    onTitleBottom: (Float) -> Unit,
) {
    val subscribePulse = remember { Animatable(1f) }
    LaunchedEffect(subscribeSuccessCount) {
        if (subscribeSuccessCount > 0) {
            subscribePulse.snapTo(1.06f)
            subscribePulse.animateTo(
                targetValue = 1f,
                animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
            )
        }
    }

    Column {
        val titleStyle =
            MaterialTheme.typography.headlineLargeEmphasized.copy(
                fontSize =
                    when {
                        isWide -> 42.sp
                        isMedium -> 34.sp
                        else -> 28.sp
                    },
                fontWeight = FontWeight.Bold,
            )
        val titleModifier = Modifier.onGloballyPositioned { onTitleBottom(it.boundsInWindow().bottom) }
        if (isPlaceholder && artist.title.isBlank()) {
            RhythmArtistPlaceholderText(titleStyle, titleModifier.loadingShimmer(), 0.6f)
        } else {
            Text(
                text = artist.displayTitle,
                modifier = titleModifier.then(if (isPlaceholder) Modifier.clearAndSetSemantics {} else Modifier),
                style = titleStyle,
                color = MaterialTheme.colorScheme.onSurface,
            )
        }

        if (isPlaceholder) {
            Spacer(Modifier.height(6.dp))
            Column(Modifier.loadingShimmer().clearAndSetSemantics {}) {
                RhythmArtistPlaceholderText(MaterialTheme.typography.bodyMedium, fraction = 0.4f)
                RhythmArtistPlaceholderText(MaterialTheme.typography.bodyMedium, fraction = 0.55f)
            }
        } else {
            val subscriberText =
                parseAudienceCount(artist.subscribers)?.withLabel { stringResource(Res.string.artist_subscriber_count, it) }
            val monthlyAudience =
                artist.monthlyListeners?.let { monthlyAudienceText(it, stringResource(Res.string.monthly_audience_short)) }
            val audienceSummary = listOfNotNull(subscriberText, monthlyAudience).joinToString(" • ")
            if (audienceSummary.isNotBlank()) {
                Spacer(Modifier.height(4.dp))
                Text(
                    text = audienceSummary,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        Spacer(Modifier.height(16.dp))

        if (isPlaceholder) {
            Row(
                modifier = Modifier.fillMaxWidth().loadingShimmer().clearAndSetSemantics {},
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                if (showSubscribe) {
                    RhythmArtistPlaceholderBlock(Modifier.weight(1f).height(44.dp), CircleShape)
                }
                RhythmArtistPlaceholderBlock(Modifier.weight(1.2f).height(44.dp), CircleShape)
                RhythmArtistPlaceholderBlock(Modifier.size(44.dp), CircleShape)
                RhythmArtistPlaceholderBlock(Modifier.size(44.dp), CircleShape)
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    RhythmGroupedButton(
                        modifier = Modifier.weight(1f),
                        size = RhythmButtonSize.Medium,
                        isFillMaxWidth = true,
                    ) {
                        RhythmButtonWeighted(
                            onClick = onPlayAllClick,
                            text = stringResource(Res.string.artist_play_all),
                            icon = MetrolistIcons.Default.PlayArrow,
                            type = RhythmButtonType.Filled,
                            weight = 1.2f,
                        )
                        RhythmButtonWeighted(
                            onClick = onShuffleClick,
                            text = null,
                            contentDescription = stringResource(Res.string.shuffle),
                            icon = MetrolistIcons.Rounded.Shuffle,
                            type = RhythmButtonType.Tonal,
                            weight = 0.55f,
                        )
                        RhythmButtonWeighted(
                            onClick = onMixClick,
                            text = null,
                            contentDescription = stringResource(Res.string.radio),
                            icon = MetrolistIcons.Outlined.Sensors,
                            type = RhythmButtonType.Tonal,
                            weight = 0.55f,
                        )
                    }

                    if (onMenuClick != null) {
                        FilledTonalIconButton(
                            onClick = onMenuClick,
                            shapes = IconButtonDefaults.shapes(),
                            modifier = Modifier.size(46.dp).navigationPopupSource(),
                        ) {
                            Icon(
                                MetrolistIcons.Default.MoreVert,
                                contentDescription = stringResource(Res.string.artist_actions),
                                modifier = Modifier.size(22.dp),
                            )
                        }
                    }
                }

                if (showSubscribe || artist.isBlocked) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        if (showSubscribe) {
                            val containerColor by animateColorAsState(
                                targetValue =
                                    if (isSubscribed) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        MaterialTheme.colorScheme.secondaryContainer
                                    },
                                label = "rhythmSubscribeContainer",
                            )
                            val contentColor by animateColorAsState(
                                targetValue =
                                    if (isSubscribed) {
                                        MaterialTheme.colorScheme.onPrimary
                                    } else {
                                        MaterialTheme.colorScheme.onSecondaryContainer
                                    },
                                label = "rhythmSubscribeContent",
                            )
                            Button(
                                onClick = onSubscribeClick,
                                shapes = ButtonDefaults.shapes(),
                                colors =
                                    ButtonDefaults.buttonColors(
                                        containerColor = containerColor,
                                        contentColor = contentColor,
                                    ),
                                modifier =
                                    Modifier
                                        .weight(1f)
                                        .graphicsLayer {
                                            scaleX = subscribePulse.value
                                            scaleY = subscribePulse.value
                                        },
                            ) {
                                Icon(
                                    imageVector = if (isSubscribed) MetrolistIcons.Default.Check else MetrolistIcons.Filled.Add,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = stringResource(if (isSubscribed) Res.string.subscribed else Res.string.subscribe),
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                        if (artist.isBlocked) {
                            FilledTonalButton(
                                onClick = onUnblockClick,
                                shapes = ButtonDefaults.shapes(),
                                modifier = Modifier.weight(1f),
                            ) {
                                Text(stringResource(Res.string.unblock), maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun LazyListScope.renderRhythmArtistSections(
    artistId: String,
    topTracksSection: String?,
    videoSections: Set<String>,
    librarySection: String?,
    currentSongId: String?,
    isPlaying: Boolean,
    onItemsVisible: ((List<YTItem>) -> Unit)?,
    sections: Map<String, List<YTItem>>,
    sectionBrowseIds: Map<String, Pair<String?, String?>>,
    loadableSections: Set<String>,
    sectionContinuation: (@Composable (String) -> Unit)?,
    onItemClick: (String, YTItem) -> Unit,
    onVideoItemClick: (String, YTItem) -> Unit,
    onAlbumArtworkClick: ((AlbumItem, String) -> Unit)?,
    onItemLongClick: (YTItem) -> Unit,
    songContainer: @Composable (SongItem, @Composable () -> Unit) -> Unit,
    onSectionClick: ((String, String?, String) -> Unit)?,
    onVideoSectionClick: ((String, String?, String) -> Unit)?,
    onPlayItem: ((YTItem) -> Unit)?,
    isSongLiked: ((String) -> Boolean)?,
    onLikeSong: ((SongItem) -> Unit)?,
    isWide: Boolean,
    isMedium: Boolean,
    aboutBlock: (LazyListScope.() -> Unit)?,
) {
    sections.forEach { (title, items) ->
        if (title == librarySection) aboutBlock?.invoke(this)
        if (items.isNotEmpty() && title != "header") {
            val browseTarget = sectionBrowseIds[title]
            val browseId = browseTarget?.first
            val isVideo = title in videoSections
            val onBrowse = if (items.isVideoShelf(allowUntypedSongs = isVideo)) onVideoSectionClick else onSectionClick
            item(key = "artist_section_$title", contentType = "artist_section") {
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Column(modifier = Modifier.widthIn(max = ContentMaxWidth).fillMaxWidth().padding(top = 16.dp)) {
                        val sectionTitle =
                            when (title) {
                                "latest_release" -> stringResource(Res.string.artist_latest_release)
                                topTracksSection -> stringResource(Res.string.top_tracks)
                                else -> title
                            }
                        SectionTitle(
                            title = sectionTitle,
                            modifier = Modifier.padding(horizontal = if (isWide) 24.dp else 16.dp),
                            seeAllLabel = stringResource(Res.string.see_all),
                            showSeeAllLabel = false,
                            onClick =
                                if (browseId != null && onBrowse != null) {
                                    { onBrowse(browseId, browseTarget.second, sectionTitle) }
                                } else {
                                    null
                                },
                            isWide = isWide || isMedium,
                        )
                        Spacer(Modifier.height(10.dp))
                        RhythmArtistSectionContent(
                            sectionKey = "$artistId:$title",
                            items = items,
                            currentSongId = currentSongId,
                            isPlaying = isPlaying,
                            isLatestRelease = title == "latest_release",
                            songRows = if (title == topTracksSection) 5 else 4,
                            isTopTracks = title == topTracksSection,
                            isVideo = isVideo,
                            onItemsVisible = onItemsVisible,
                            continuationContent =
                                if (title in loadableSections && sectionContinuation != null) {
                                    { sectionContinuation(title) }
                                } else {
                                    null
                                },
                            onItemClick = { onItemClick(title, it) },
                            onVideoItemClick = { onVideoItemClick(title, it) },
                            onAlbumArtworkClick = onAlbumArtworkClick,
                            onItemLongClick = onItemLongClick,
                            songContainer = songContainer,
                            onPlayItem = onPlayItem,
                            isSongLiked = isSongLiked,
                            onLikeSong = onLikeSong,
                            isWide = isWide,
                            isMedium = isMedium,
                        )
                    }
                }
            }
        }
    }
    if (librarySection == null) aboutBlock?.invoke(this)
}

@Composable
private fun RhythmArtistSectionContent(
    sectionKey: String,
    items: List<YTItem>,
    currentSongId: String?,
    isPlaying: Boolean,
    isLatestRelease: Boolean,
    songRows: Int,
    isTopTracks: Boolean,
    isVideo: Boolean,
    onItemsVisible: ((List<YTItem>) -> Unit)?,
    continuationContent: (@Composable () -> Unit)?,
    onItemClick: (YTItem) -> Unit,
    onVideoItemClick: (YTItem) -> Unit,
    onAlbumArtworkClick: ((AlbumItem, String) -> Unit)?,
    onItemLongClick: (YTItem) -> Unit,
    songContainer: @Composable (SongItem, @Composable () -> Unit) -> Unit,
    onPlayItem: ((YTItem) -> Unit)?,
    isSongLiked: ((String) -> Boolean)?,
    onLikeSong: ((SongItem) -> Unit)?,
    isWide: Boolean,
    isMedium: Boolean,
) {
    val isSpacious = isWide || isMedium
    val horizontalPadding = if (isWide) 24.dp else 16.dp
    val downloadedSongIds = LocalDownloadedSongIds.current
    val release = (items.singleOrNull() as? AlbumItem)?.takeIf { isLatestRelease }
    val isVideoShelf = remember(items, isVideo) { items.isVideoShelf(allowUntypedSongs = isVideo) }
    val isSongShelf = remember(items) { items.all { it is SongItem } }

    when {
        release != null -> {
            val imageSize = if (isSpacious) 156.dp else 124.dp
            val token = "artist:$sectionKey:0"
            val artworkShape = rememberRhythmExpressiveShapeFor(ExpressiveShapeTarget.ALBUM_ART, RoundedCornerShape(18.dp))
            val artworkSource =
                AlbumArtworkSource(release, token) {
                    onAlbumArtworkClick?.invoke(release, token) ?: onItemClick(release)
                }
            Surface(
                shape = RhythmExpressiveShapeTokens.ExtraLarge,
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .padding(horizontal = horizontalPadding)
                        .clip(RhythmExpressiveShapeTokens.ExtraLarge)
                        .navigationPageSource(token)
                        .combinedClickable(
                            onClick = { artworkSource.select() },
                            onLongClick = { onItemLongClick(release) },
                            onLongClickLabel = stringResource(Res.string.more_options),
                        ),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    AsyncImage(
                        url = release.thumbnail.orEmpty(),
                        modifier = artworkSource.modifier(18.dp).size(imageSize).clip(artworkShape),
                        contentScale = ContentScale.Crop,
                    )
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(
                            text = release.title,
                            style = if (isSpacious) MaterialTheme.typography.titleLarge else MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            if (release.isExplicit) ExplicitBadge()
                            listOfNotNull(release.type, release.year).joinToString(" • ").takeIf(String::isNotBlank)?.let {
                                Text(
                                    text = it,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                        if (onPlayItem != null) {
                            Spacer(Modifier.height(2.dp))
                            Button(
                                onClick = { onPlayItem(release) },
                                shapes = ButtonDefaults.shapes(),
                            ) {
                                Icon(MetrolistIcons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(stringResource(Res.string.play))
                            }
                        }
                    }
                }
            }
        }

        isVideoShelf -> {
            VideoShelf(
                items = items,
                onItemClick = onVideoItemClick,
                onItemLongClick = onItemLongClick,
                isWide = isSpacious,
                contentPadding = PaddingValues(horizontal = horizontalPadding),
                currentSongId = rememberUpdatedState(currentSongId),
                isPlaying = rememberUpdatedState(isPlaying),
                onItemsVisible = onItemsVisible,
                continuationContent = continuationContent,
            )
        }

        isSongShelf -> {
            val songs = items.filterIsInstance<SongItem>()
            if (isTopTracks) {
                val topSongs = remember(songs) { songs.take(5) }
                LaunchedEffect(topSongs) { onItemsVisible?.invoke(topSongs) }
                Column(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = horizontalPadding),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    topSongs.forEachIndexed { index, song ->
                        key(song.id, index) {
                            RhythmArtistSongRow(
                                song = song,
                                index = index,
                                groupSize = topSongs.size,
                                isCurrent = song.id == currentSongId,
                                isPlaying = isPlaying && song.id == currentSongId,
                                isDownloaded = song.id in downloadedSongIds,
                                isLiked = isSongLiked?.invoke(song.id) == true,
                                onClick = { onItemClick(song) },
                                onLongClick = { onItemLongClick(song) },
                                onLikeClick = onLikeSong?.let { like -> { like(song) } },
                                songContainer = songContainer,
                            )
                        }
                    }
                }
            } else {
                val pages = remember(songs, songRows) { songs.chunked(songRows) }
                val pagerState = rememberPagerState { pages.size + if (continuationContent != null) 1 else 0 }
                val flingBehavior = PagerDefaults.flingBehavior(pagerState)
                HorizontalPager(
                    state = pagerState,
                    modifier = Modifier.fillMaxWidth().carouselScroll(pagerState, flingBehavior),
                    contentPadding = PaddingValues(horizontal = horizontalPadding),
                    pageSpacing = if (isWide) 16.dp else 10.dp,
                    flingBehavior = flingBehavior,
                    verticalAlignment = Alignment.Top,
                ) { pageIndex ->
                    if (pageIndex == pages.size) {
                        Box(
                            modifier = Modifier.fillMaxWidth().height(72.dp * songRows),
                            contentAlignment = Alignment.Center,
                        ) {
                            continuationContent?.invoke()
                        }
                    } else {
                        val pageSongs = pages[pageIndex]
                        LaunchedEffect(pageSongs) { onItemsVisible?.invoke(pageSongs) }
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            pageSongs.forEachIndexed { idx, song ->
                                key(song.id, idx) {
                                    RhythmArtistSongRow(
                                        song = song,
                                        index = idx,
                                        groupSize = pageSongs.size,
                                        isCurrent = song.id == currentSongId,
                                        isPlaying = isPlaying && song.id == currentSongId,
                                        isDownloaded = song.id in downloadedSongIds,
                                        isLiked = isSongLiked?.invoke(song.id) == true,
                                        onClick = { onItemClick(song) },
                                        onLongClick = { onItemLongClick(song) },
                                        onLikeClick = onLikeSong?.let { like -> { like(song) } },
                                        songContainer = songContainer,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        else -> {
            val cardWidth = if (isSpacious) 164.dp else 150.dp
            LazyRow(
                contentPadding = PaddingValues(horizontal = horizontalPadding),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                itemsIndexed(
                    items = items,
                    key = { idx, item -> "artist_card_${sectionKey}_${item.id}_$idx" },
                ) { index, item ->
                    if (item is SongItem) {
                        LaunchedEffect(item.id, item.duration) { onItemsVisible?.invoke(listOf(item)) }
                    }
                    val token = "artist:$sectionKey:$index"
                    RhythmMediaGridCard(
                        item = item,
                        isCurrent = item is SongItem && item.id == currentSongId,
                        isPlaying = isPlaying && item is SongItem && item.id == currentSongId,
                        onClick = {
                            if (item is AlbumItem && onAlbumArtworkClick != null) {
                                onAlbumArtworkClick(item, token)
                            } else {
                                onItemClick(item)
                            }
                        },
                        onLongClick = { onItemLongClick(item) },
                        modifier = Modifier.width(cardWidth).navigationPageSource(token),
                    )
                }
                if (continuationContent != null) {
                    item(key = "artist_carousel_continuation_$sectionKey") {
                        Box(Modifier.size(width = 120.dp, height = cardWidth), contentAlignment = Alignment.Center) {
                            continuationContent()
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RhythmArtistSongRow(
    song: SongItem,
    index: Int,
    groupSize: Int,
    isCurrent: Boolean,
    isPlaying: Boolean,
    isDownloaded: Boolean,
    isLiked: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    onLikeClick: (() -> Unit)?,
    songContainer: @Composable (SongItem, @Composable () -> Unit) -> Unit,
) {
    songContainer(song) {
        RhythmSongRow(
            song = song,
            isCurrent = isCurrent,
            isPlaying = isPlaying,
            showArtwork = true,
            isDownloaded = isDownloaded,
            indexInGroup = index,
            groupSize = groupSize,
            onClick = onClick,
            onLongClick = onLongClick,
            trailingContent = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    onLikeClick?.let { toggleLike ->
                        IconButton(onClick = toggleLike, shapes = IconButtonDefaults.shapes()) {
                            Icon(
                                imageVector = if (isLiked) MetrolistIcons.Filled.Favorite else MetrolistIcons.Outlined.FavoriteBorder,
                                contentDescription = stringResource(if (isLiked) Res.string.unlike else Res.string.action_like),
                                tint =
                                    if (isLiked) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    },
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }
                    IconButton(
                        onClick = onLongClick,
                        shapes = IconButtonDefaults.shapes(),
                        modifier = Modifier.navigationPopupSource(),
                    ) {
                        Icon(
                            imageVector = MetrolistIcons.Default.MoreVert,
                            contentDescription = stringResource(Res.string.artist_actions),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
            },
        )
    }
}

@Composable
private fun RhythmArtistAboutCard(
    artist: ArtistItem,
    description: String?,
    imageUrl: String?,
    isWide: Boolean,
    descriptionLines: Int,
    onClick: () -> Unit,
) {
    val horizontalPadding = if (isWide) 24.dp else 16.dp
    Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        Column(modifier = Modifier.widthIn(max = ContentMaxWidth).fillMaxWidth().padding(top = 18.dp)) {
            SectionTitle(
                title = stringResource(Res.string.about),
                modifier = Modifier.padding(horizontal = horizontalPadding),
                isWide = isWide,
            )
            Spacer(Modifier.height(10.dp))
            val shape = RhythmExpressiveShapeTokens.ExtraLarge
            val surface = MaterialTheme.colorScheme.surfaceContainerHigh
            Surface(
                onClick = onClick,
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .padding(horizontal = horizontalPadding)
                        .navigationPageSource(),
                shape = shape,
                color = surface,
            ) {
                Box(contentAlignment = Alignment.BottomStart) {
                    if (!imageUrl.isNullOrBlank()) {
                        AsyncImage(
                            url = highResolutionArtworkUrl(imageUrl),
                            contentDescription = artist.displayTitle,
                            contentScale = ContentScale.Crop,
                            alignment = BiasAlignment(0f, -0.4f),
                            modifier = Modifier.fillMaxWidth().height(340.dp),
                        )
                        Box(
                            Modifier
                                .matchParentSize()
                                .background(
                                    Brush.verticalGradient(
                                        0f to Color.Transparent,
                                        0.45f to surface.copy(alpha = 0.4f),
                                        0.8f to surface.copy(alpha = 0.88f),
                                        1f to surface,
                                    ),
                                ),
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 22.dp),
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalAlignment = Alignment.Bottom,
                    ) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = artist.displayTitle,
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            description?.takeIf(String::isNotBlank)?.let { bio ->
                                Text(
                                    text = bio,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = descriptionLines,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                        Icon(
                            imageVector = MetrolistIcons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(26.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun RhythmArtistPlaceholderBlock(
    modifier: Modifier,
    shape: Shape = RoundedCornerShape(8.dp),
) {
    Spacer(modifier.clip(shape).background(MaterialTheme.colorScheme.surfaceContainerHigh))
}

@Composable
private fun RhythmArtistPlaceholderText(
    style: TextStyle,
    modifier: Modifier = Modifier,
    fraction: Float = 0.7f,
) {
    val color = MaterialTheme.colorScheme.surfaceContainerHigh
    Text(
        text = "",
        style = style,
        modifier =
            modifier.fillMaxWidth().clearAndSetSemantics {}.drawBehind {
                drawRoundRect(
                    color = color,
                    topLeft = Offset(if (layoutDirection == LayoutDirection.Rtl) size.width * (1f - fraction) else 0f, size.height * 0.2f),
                    size = Size(size.width * fraction, size.height * 0.6f),
                    cornerRadius = CornerRadius(6.dp.toPx()),
                )
            },
    )
}

@Composable
private fun RhythmArtistLoadingPlaceholder(
    isWide: Boolean,
    isMedium: Boolean,
) {
    val isSpacious = isWide || isMedium
    val horizontalPadding = if (isWide) 24.dp else 16.dp
    val imageSize = if (isSpacious) 156.dp else 124.dp
    Box(Modifier.fillMaxWidth().clearAndSetSemantics {}, contentAlignment = Alignment.TopCenter) {
        Column(
            Modifier
                .widthIn(max = ContentMaxWidth)
                .fillMaxWidth()
                .loadingShimmer()
                .padding(top = 16.dp),
        ) {
            SectionTitle(
                title = stringResource(Res.string.artist_latest_release),
                modifier = Modifier.padding(horizontal = horizontalPadding),
                isWide = isSpacious,
            )
            Spacer(Modifier.height(10.dp))
            Surface(
                modifier = Modifier.fillMaxWidth().padding(horizontal = horizontalPadding),
                shape = RhythmExpressiveShapeTokens.ExtraLarge,
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
            ) {
                Row(Modifier.padding(14.dp), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    RhythmArtistPlaceholderBlock(Modifier.size(imageSize), RoundedCornerShape(18.dp))
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        RhythmArtistPlaceholderText(MaterialTheme.typography.titleLarge, fraction = 0.8f)
                        RhythmArtistPlaceholderText(MaterialTheme.typography.bodyMedium, fraction = 0.5f)
                    }
                }
            }
            Spacer(Modifier.height(20.dp))
            SectionTitle(
                title = stringResource(Res.string.top_tracks),
                modifier = Modifier.padding(horizontal = horizontalPadding),
                isWide = isSpacious,
            )
            Spacer(Modifier.height(10.dp))
            Column(
                modifier = Modifier.padding(horizontal = horizontalPadding),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                repeat(4) { index ->
                    Surface(
                        shape =
                            if (index == 0) {
                                RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp, bottomStart = 6.dp, bottomEnd = 6.dp)
                            } else if (index == 3) {
                                RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp, bottomStart = 20.dp, bottomEnd = 20.dp)
                            } else {
                                RoundedCornerShape(6.dp)
                            },
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        modifier = Modifier.fillMaxWidth().height(64.dp),
                    ) {}
                }
            }
        }
    }
}
