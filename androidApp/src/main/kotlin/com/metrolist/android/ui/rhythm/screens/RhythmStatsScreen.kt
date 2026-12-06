package com.metrolist.android.ui.rhythm.screens

import android.text.format.DateFormat
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDefaults
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DateRangePicker
import androidx.compose.material3.DateRangePickerDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberDateRangePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.metrolist.android.ui.rhythm.components.RhythmButtonSize
import com.metrolist.android.ui.rhythm.components.RhythmButtonType
import com.metrolist.android.ui.rhythm.components.RhythmButtonWeighted
import com.metrolist.android.ui.rhythm.components.RhythmCardGroup
import com.metrolist.android.ui.rhythm.components.RhythmCollapsibleHeaderScreen
import com.metrolist.android.ui.rhythm.components.RhythmFilterPillRow
import com.metrolist.android.ui.rhythm.components.RhythmGroupedButton
import com.metrolist.android.ui.rhythm.components.RhythmHeaderAction
import com.metrolist.android.ui.rhythm.components.RhythmPillChip
import com.metrolist.android.ui.rhythm.components.rhythmGroupRowShape
import com.metrolist.android.ui.rhythm.theme.ExpressiveShapeTarget
import com.metrolist.android.ui.rhythm.theme.rememberRhythmExpressiveShapeFor
import com.metrolist.shared.constants.currentGridThumbnailHeight
import com.metrolist.shared.generated.resources.Res
import com.metrolist.shared.generated.resources.albums
import com.metrolist.shared.generated.resources.apply
import com.metrolist.shared.generated.resources.artists
import com.metrolist.shared.generated.resources.cancel
import com.metrolist.shared.generated.resources.close
import com.metrolist.shared.generated.resources.n_album
import com.metrolist.shared.generated.resources.n_artist
import com.metrolist.shared.generated.resources.n_month
import com.metrolist.shared.generated.resources.n_track
import com.metrolist.shared.generated.resources.n_week
import com.metrolist.shared.generated.resources.n_year
import com.metrolist.shared.generated.resources.play
import com.metrolist.shared.generated.resources.refresh
import com.metrolist.shared.generated.resources.see_all
import com.metrolist.shared.generated.resources.shuffle
import com.metrolist.shared.generated.resources.statistics
import com.metrolist.shared.generated.resources.statistics_activity
import com.metrolist.shared.generated.resources.statistics_calendar_hint
import com.metrolist.shared.generated.resources.statistics_calendar_mode
import com.metrolist.shared.generated.resources.statistics_calendar_month
import com.metrolist.shared.generated.resources.statistics_calendar_year
import com.metrolist.shared.generated.resources.statistics_chart_less
import com.metrolist.shared.generated.resources.statistics_chart_listens
import com.metrolist.shared.generated.resources.statistics_chart_more
import com.metrolist.shared.generated.resources.statistics_choose_dates
import com.metrolist.shared.generated.resources.statistics_continuous_mode
import com.metrolist.shared.generated.resources.statistics_custom_dates
import com.metrolist.shared.generated.resources.statistics_date_range
import com.metrolist.shared.generated.resources.statistics_duration_hours_minutes
import com.metrolist.shared.generated.resources.statistics_duration_minutes
import com.metrolist.shared.generated.resources.statistics_friday_week
import com.metrolist.shared.generated.resources.statistics_lifetime
import com.metrolist.shared.generated.resources.statistics_listening_habits
import com.metrolist.shared.generated.resources.statistics_monday_week
import com.metrolist.shared.generated.resources.statistics_no_data
import com.metrolist.shared.generated.resources.statistics_overview
import com.metrolist.shared.generated.resources.statistics_period_summary
import com.metrolist.shared.generated.resources.statistics_period_summary_no_time
import com.metrolist.shared.generated.resources.statistics_plays
import com.metrolist.shared.generated.resources.statistics_plays_label
import com.metrolist.shared.generated.resources.statistics_share_failed
import com.metrolist.shared.generated.resources.statistics_time
import com.metrolist.shared.generated.resources.wrapped
import com.metrolist.shared.generated.resources.wrapped_short
import com.metrolist.shared.ui.components.images.AsyncImage
import com.metrolist.shared.ui.icons.MetrolistIcons
import com.metrolist.shared.ui.screens.StatisticsDetail
import com.metrolist.shared.ui.screens.StatisticsItem
import com.metrolist.shared.ui.screens.StatisticsPeriod
import com.metrolist.shared.ui.screens.StatisticsUiState
import com.metrolist.shared.ui.statistics.StatisticsDateRange
import com.metrolist.shared.ui.statistics.StatisticsPeriodMode
import com.metrolist.shared.ui.statistics.calendarRange
import kotlinx.coroutines.launch
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.atStartOfDayIn
import kotlinx.datetime.minus
import kotlinx.datetime.plus
import kotlinx.datetime.toJavaLocalDate
import kotlinx.datetime.toLocalDateTime
import kotlinx.datetime.todayIn
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource
import java.text.NumberFormat
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.util.Locale
import kotlin.math.ceil
import kotlin.time.Clock
import kotlin.time.Instant

/**
 * Rhythm-styled Listening Statistics screen matching Metrolist's full state/period/date-range/export contract.
 */
@Composable
fun RhythmStatsScreen(
    state: StatisticsUiState,
    onPeriodSelected: (StatisticsPeriod) -> Unit,
    onModeSelected: (StatisticsPeriodMode) -> Unit,
    onDateRangeSelected: (StatisticsDateRange) -> Unit,
    onPlayAll: (shuffle: Boolean) -> Unit,
    onRefresh: (() -> Unit)?,
    exportLabel: String,
    onExport: suspend (ImageBitmap) -> Boolean,
    modifier: Modifier = Modifier,
    onItemClick: (StatisticsItem) -> Unit = {},
    onPlayItem: ((StatisticsItem) -> Unit)? = null,
    onItemMenu: ((StatisticsItem) -> Unit)? = null,
    onOpenDetail: ((StatisticsDetail) -> Unit)? = null,
    onNavigateBack: (() -> Unit)? = null,
    bottomContentPadding: Dp = 0.dp,
    onArtistVisible: (suspend (StatisticsItem) -> Unit)? = null,
    artistLookupGeneration: Int = 0,
    onOpenWrapped: (() -> Unit)? = null,
) {
    var detail by remember { mutableStateOf<StatisticsDetail?>(null) }
    val openDetail: (StatisticsDetail) -> Unit = onOpenDetail ?: { detail = it }
    var shareSnapshot by remember { mutableStateOf<StatisticsUiState?>(null) }
    var showDatePicker by remember { mutableStateOf(false) }

    BackHandler(enabled = detail != null) { detail = null }

    shareSnapshot?.let { snapshot ->
        RhythmStatisticsShareDialog(
            state = snapshot,
            exportLabel = exportLabel,
            onExport = onExport,
            onDismiss = { shareSnapshot = null },
        )
    }

    if (showDatePicker) {
        RhythmDateRangePickerDialog(
            selected = state.dateRange,
            onSelected = onDateRangeSelected,
            onDismiss = { showDatePicker = false },
        )
    }

    AnimatedContent(
        targetState = detail,
        modifier = modifier.fillMaxSize(),
        transitionSpec = {
            if (targetState != null) {
                (slideInHorizontally { it / 5 } + fadeIn()).togetherWith(fadeOut())
            } else {
                fadeIn().togetherWith(slideOutHorizontally { it / 5 } + fadeOut())
            }
        },
        label = "rhythmStatsDetail",
    ) { selectedDetail ->
        if (selectedDetail != null) {
            val detailItems =
                when (selectedDetail) {
                    StatisticsDetail.TRACKS -> state.tracks
                    StatisticsDetail.ALBUMS -> state.albums
                    StatisticsDetail.ARTISTS -> state.artists
                }
            val detailCount =
                when (selectedDetail) {
                    StatisticsDetail.TRACKS -> state.tracks.size
                    StatisticsDetail.ALBUMS -> state.albumCount
                    StatisticsDetail.ARTISTS -> state.artistCount
                }
            RhythmStatsDetailScreen(
                detail = selectedDetail,
                items = detailItems,
                onNavigateBack = { detail = null },
                onPlayAll = onPlayAll,
                onItemClick = onItemClick,
                onPlayItem = onPlayItem,
                onItemMenu = onItemMenu,
                count = detailCount,
                isLoading = state.isLoading,
                errorMessage = state.errorMessage,
                contentPadding = PaddingValues(bottom = bottomContentPadding),
                onArtistVisible = onArtistVisible,
                artistLookupGeneration = artistLookupGeneration,
            )
        } else {
            val canExport = state.hasLoaded && !state.isLoading && state.errorMessage == null && state.totalPlays > 0
            val actions =
                buildList {
                    if (onOpenWrapped != null) {
                        add(
                            RhythmHeaderAction(
                                icon = MetrolistIcons.Outlined.AutoAwesome,
                                text = stringResource(Res.string.wrapped_short),
                                contentDescription = stringResource(Res.string.wrapped),
                                onClick = onOpenWrapped,
                            ),
                        )
                    }
                    if (canExport) {
                        add(
                            RhythmHeaderAction(
                                icon = MetrolistIcons.Outlined.Share,
                                contentDescription = exportLabel,
                                onClick = { shareSnapshot = state },
                            ),
                        )
                    }
                    if (onRefresh != null) {
                        add(
                            RhythmHeaderAction(
                                icon = MetrolistIcons.Outlined.Refresh,
                                contentDescription = stringResource(Res.string.refresh),
                                onClick = onRefresh,
                            ),
                        )
                    }
                }

            RhythmCollapsibleHeaderScreen(
                title = stringResource(Res.string.statistics),
                showBackButton = onNavigateBack != null,
                onBackClick = { onNavigateBack?.invoke() },
                headerActions = actions,
            ) { contentModifier ->
                val listAlpha by animateFloatAsState(
                    targetValue = if (state.isLoading && state.hasLoaded) 0.7f else 1f,
                    label = "statsAlpha",
                )

                LazyColumn(
                    modifier = contentModifier.fillMaxSize().graphicsLayer { alpha = listAlpha },
                    contentPadding = PaddingValues(top = 6.dp, bottom = bottomContentPadding + 24.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    if (state.isLoading) {
                        item(key = "loading_indicator") {
                            LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                        }
                    }

                    state.errorMessage?.let { error ->
                        item(key = "error_banner") {
                            Surface(
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                                shape = RoundedCornerShape(20.dp),
                                color = MaterialTheme.colorScheme.errorContainer,
                            ) {
                                Text(
                                    text = error,
                                    color = MaterialTheme.colorScheme.onErrorContainer,
                                    style = MaterialTheme.typography.bodyMedium,
                                    modifier = Modifier.padding(16.dp),
                                )
                            }
                        }
                    }

                    item(key = "hero_summary") {
                        RhythmCardGroup(
                            modifier = Modifier.padding(horizontal = 16.dp),
                            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                        ) {
                            Column(
                                modifier = Modifier.fillMaxWidth().padding(18.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                Text(
                                    text = statsPeriodLabel(state),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.primary,
                                )
                                Text(
                                    text = statsSummarySentence(state),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold,
                                )
                                Button(
                                    onClick = { onPlayAll(true) },
                                    enabled = !state.isLoading && state.errorMessage == null && state.tracks.isNotEmpty(),
                                    modifier = Modifier.fillMaxWidth().height(48.dp),
                                    shape = RoundedCornerShape(24.dp),
                                ) {
                                    Icon(MetrolistIcons.Rounded.Shuffle, contentDescription = null)
                                    Spacer(Modifier.width(8.dp))
                                    Text(stringResource(Res.string.shuffle), style = MaterialTheme.typography.titleSmall)
                                }
                            }
                        }
                    }

                    item(key = "period_filters") {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            RhythmFilterPillRow(
                                options = StatisticsPeriod.entries,
                                selectedOption = if (state.dateRange == null) state.period else null,
                                onSelectionChange = { picked -> picked?.let(onPeriodSelected) },
                                label = { period -> statsPeriodShortLabel(period) },
                            )
                            Row(
                                modifier =
                                    Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState())
                                        .padding(horizontal = 16.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                StatisticsPeriodMode.entries.forEach { mode ->
                                    val modeLabel =
                                        stringResource(
                                            when (mode) {
                                                StatisticsPeriodMode.CONTINUOUS -> Res.string.statistics_continuous_mode
                                                StatisticsPeriodMode.CALENDAR -> Res.string.statistics_calendar_mode
                                            },
                                        )
                                    RhythmPillChip(
                                        label = modeLabel,
                                        selected = state.dateRange == null && state.mode == mode,
                                        onClick = { onModeSelected(mode) },
                                    )
                                }
                                val customLabel =
                                    state.dateRange?.let { formatDateRange(it) }
                                        ?: stringResource(Res.string.statistics_choose_dates)
                                RhythmPillChip(
                                    label = customLabel,
                                    selected = state.dateRange != null,
                                    onClick = { showDatePicker = true },
                                    leadingIcon = MetrolistIcons.Outlined.History,
                                )
                            }
                        }
                    }

                    item(key = "overview_grid") {
                        StatsOverviewGrid(
                            state = state,
                            modifier = Modifier.padding(horizontal = 16.dp),
                        )
                    }

                    item(key = "carousel_tracks") {
                        RhythmStatsCarouselSection(
                            title = pluralStringResource(Res.plurals.n_track, state.tracks.size, state.tracks.size),
                            items = state.tracks,
                            shape = rememberRhythmExpressiveShapeFor(ExpressiveShapeTarget.SONG_ART),
                            onItemClick = onItemClick,
                            onItemMenu = onItemMenu,
                            onOpenDetail = { openDetail(StatisticsDetail.TRACKS) },
                        )
                    }

                    item(key = "carousel_albums") {
                        RhythmStatsCarouselSection(
                            title = pluralStringResource(Res.plurals.n_album, state.albumCount, state.albumCount),
                            items = state.albums,
                            shape = rememberRhythmExpressiveShapeFor(ExpressiveShapeTarget.ALBUM_ART),
                            onItemClick = onItemClick,
                            onItemMenu = onItemMenu,
                            onOpenDetail = { openDetail(StatisticsDetail.ALBUMS) },
                        )
                    }

                    item(key = "carousel_artists") {
                        RhythmStatsCarouselSection(
                            title = pluralStringResource(Res.plurals.n_artist, state.artistCount, state.artistCount),
                            items = state.artists,
                            shape = rememberRhythmExpressiveShapeFor(ExpressiveShapeTarget.ARTIST_ART),
                            onItemClick = onItemClick,
                            onItemMenu = onItemMenu,
                            onOpenDetail = { openDetail(StatisticsDetail.ARTISTS) },
                            onItemVisible = onArtistVisible,
                            artistLookupGeneration = artistLookupGeneration,
                        )
                    }

                    item(key = "activity_heatmap") {
                        val activeRange =
                            state.dateRange
                                ?: if (state.mode == StatisticsPeriodMode.CALENDAR) state.period.calendarRange() else null
                        RhythmActivityHeatmapCard(
                            dailyStats = state.dailyStats,
                            period = state.period,
                            dateRange = activeRange,
                            modifier = Modifier.padding(horizontal = 16.dp),
                        )
                    }

                    item(key = "hourly_chart") {
                        RhythmHourlyActivityCard(
                            hourlyStats = state.hourlyStats,
                            modifier = Modifier.padding(horizontal = 16.dp),
                        )
                    }
                }
            }
        }
    }
}

/**
 * Detail track/album/artist leaderboard list with Play All, Shuffle, segmented Rhythm cards, and item menus.
 */
@Composable
fun RhythmStatsDetailScreen(
    detail: StatisticsDetail,
    items: List<StatisticsItem>,
    onNavigateBack: () -> Unit,
    onPlayAll: (shuffle: Boolean) -> Unit,
    modifier: Modifier = Modifier,
    onItemClick: ((StatisticsItem) -> Unit)? = null,
    onPlayItem: ((StatisticsItem) -> Unit)? = null,
    onItemMenu: ((StatisticsItem) -> Unit)? = null,
    count: Int = items.size,
    isLoading: Boolean = false,
    errorMessage: String? = null,
    contentPadding: PaddingValues = PaddingValues(0.dp),
    onArtistVisible: (suspend (StatisticsItem) -> Unit)? = null,
    artistLookupGeneration: Int = 0,
) {
    val haptics = LocalHapticFeedback.current
    val title =
        when (detail) {
            StatisticsDetail.TRACKS -> pluralStringResource(Res.plurals.n_track, count, count)
            StatisticsDetail.ALBUMS -> pluralStringResource(Res.plurals.n_album, count, count)
            StatisticsDetail.ARTISTS -> pluralStringResource(Res.plurals.n_artist, count, count)
        }
    val itemShape =
        when (detail) {
            StatisticsDetail.TRACKS -> rememberRhythmExpressiveShapeFor(ExpressiveShapeTarget.SONG_ART)
            StatisticsDetail.ALBUMS -> rememberRhythmExpressiveShapeFor(ExpressiveShapeTarget.ALBUM_ART)
            StatisticsDetail.ARTISTS -> rememberRhythmExpressiveShapeFor(ExpressiveShapeTarget.ARTIST_ART)
        }

    RhythmCollapsibleHeaderScreen(
        title = title,
        modifier = modifier.fillMaxSize(),
        showBackButton = true,
        onBackClick = onNavigateBack,
    ) { contentModifier ->
        LazyColumn(
            modifier = contentModifier.fillMaxSize(),
            contentPadding =
                PaddingValues(
                    start = 16.dp,
                    end = 16.dp,
                    top = 8.dp,
                    bottom = contentPadding.calculateBottomPadding() + 24.dp,
                ),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            item(key = "detail_actions") {
                Column(
                    modifier = Modifier.padding(bottom = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    RhythmGroupedButton(
                        size = RhythmButtonSize.Medium,
                        isFillMaxWidth = true,
                    ) {
                        RhythmButtonWeighted(
                            onClick = { onPlayAll(false) },
                            type = RhythmButtonType.Filled,
                            size = RhythmButtonSize.Medium,
                            text = stringResource(Res.string.play),
                            icon = MetrolistIcons.Rounded.PlayArrow,
                            enabled = !isLoading && errorMessage == null && items.isNotEmpty(),
                            isFirst = true,
                            isLast = false,
                        )
                        RhythmButtonWeighted(
                            onClick = { onPlayAll(true) },
                            type = RhythmButtonType.Tonal,
                            size = RhythmButtonSize.Medium,
                            text = stringResource(Res.string.shuffle),
                            icon = MetrolistIcons.Rounded.Shuffle,
                            enabled = !isLoading && errorMessage == null && items.isNotEmpty(),
                            isFirst = false,
                            isLast = true,
                        )
                    }
                    HorizontalDivider()
                }
            }

            if (isLoading) {
                item(key = "detail_loading") {
                    LinearProgressIndicator(modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp))
                }
            }

            errorMessage?.let { error ->
                item(key = "detail_error") {
                    Text(
                        text = error,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(vertical = 8.dp),
                    )
                }
            }

            if (items.isEmpty() && !isLoading && errorMessage == null) {
                item(key = "detail_empty") {
                    Text(
                        text = stringResource(Res.string.statistics_no_data),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(vertical = 12.dp),
                    )
                }
            }

            itemsIndexed(items, key = { _, item -> item.id }) { index, item ->
                if (item.circularArtwork) {
                    LaunchedEffect(item.id, artistLookupGeneration) {
                        onArtistVisible?.invoke(item)
                    }
                }
                val rowShape = rhythmGroupRowShape(index, items.size)
                Surface(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .clip(rowShape)
                            .combinedClickable(
                                enabled = !isLoading && item.isClickable,
                                role = Role.Button,
                                onClick = { (onItemClick ?: onPlayItem)?.invoke(item) },
                                onLongClick =
                                    onItemMenu?.let { menuAction ->
                                        {
                                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                            menuAction(item)
                                        }
                                    },
                            ),
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    shape = rowShape,
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Box(Modifier.size(52.dp).clip(itemShape)) {
                            AsyncImage(item.thumbnailUrl, Modifier.fillMaxSize())
                        }
                        Column(Modifier.weight(1f)) {
                            Text(
                                text = item.rankedTitle,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = item.subtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        if (onItemMenu != null) {
                            IconButton(onClick = { onItemMenu(item) }) {
                                Icon(MetrolistIcons.Outlined.MoreVert, contentDescription = null)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StatsOverviewGrid(
    state: StatisticsUiState,
    modifier: Modifier = Modifier,
) {
    val numberFormat = remember { NumberFormat.getIntegerInstance(Locale.getDefault()) }
    RhythmCardGroup(
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.surfaceContainer,
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = stringResource(Res.string.statistics_overview),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.semantics { heading() },
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                MetricTile(
                    label = stringResource(Res.string.statistics_plays_label),
                    value = numberFormat.format(state.totalPlays),
                    modifier = Modifier.weight(1f),
                )
                MetricTile(
                    label = stringResource(Res.string.statistics_time),
                    value = if (state.totalTimeMs > 0L) formatStatsDuration(state.totalTimeMs) else "—",
                    modifier = Modifier.weight(1f),
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                MetricTile(
                    label = stringResource(Res.string.albums),
                    value = numberFormat.format(state.albumCount),
                    modifier = Modifier.weight(1f),
                )
                MetricTile(
                    label = stringResource(Res.string.artists),
                    value = numberFormat.format(state.artistCount),
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun MetricTile(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = value,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Black,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun RhythmStatsCarouselSection(
    title: String,
    items: List<StatisticsItem>,
    shape: Shape,
    onItemClick: (StatisticsItem) -> Unit,
    onItemMenu: ((StatisticsItem) -> Unit)?,
    onOpenDetail: () -> Unit,
    onItemVisible: (suspend (StatisticsItem) -> Unit)? = null,
    artistLookupGeneration: Int = 0,
) {
    val cardWidth = currentGridThumbnailHeight()
    val haptics = LocalHapticFeedback.current

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.weight(1f).semantics { heading() },
            )
            FilledIconButton(
                onClick = onOpenDetail,
                shapes = IconButtonDefaults.shapes(),
            ) {
                Icon(
                    imageVector = MetrolistIcons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = stringResource(Res.string.see_all),
                )
            }
        }

        if (items.isEmpty()) {
            Text(
                text = stringResource(Res.string.statistics_no_data),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 16.dp),
            )
        } else {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                itemsIndexed(items, key = { _, item -> item.id }) { _, item ->
                    if (item.circularArtwork) {
                        LaunchedEffect(item.id, artistLookupGeneration) {
                            onItemVisible?.invoke(item)
                        }
                    }
                    Surface(
                        modifier =
                            Modifier
                                .width(cardWidth)
                                .clip(RoundedCornerShape(22.dp))
                                .combinedClickable(
                                    enabled = item.isClickable,
                                    role = Role.Button,
                                    onClick = { onItemClick(item) },
                                    onLongClick =
                                        onItemMenu?.let { menuAction ->
                                            {
                                                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                                menuAction(item)
                                            }
                                        },
                                ),
                        shape = RoundedCornerShape(22.dp),
                        color = MaterialTheme.colorScheme.surfaceContainer,
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Box(
                                modifier =
                                    Modifier
                                        .fillMaxWidth()
                                        .aspectRatio(1f)
                                        .clip(shape),
                            ) {
                                AsyncImage(item.thumbnailUrl, Modifier.fillMaxSize())
                            }
                            Text(
                                text = item.rankedTitle,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = item.subtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RhythmActivityHeatmapCard(
    dailyStats: Map<String, Int>,
    period: StatisticsPeriod,
    dateRange: StatisticsDateRange?,
    modifier: Modifier = Modifier,
) {
    val today = dateRange?.end ?: Clock.System.todayIn(TimeZone.currentSystemDefault())
    val firstDate =
        remember(today, dailyStats, period, dateRange) {
            dateRange?.start
                ?: when (period) {
                    StatisticsPeriod.WEEK -> {
                        today.minus(6, DateTimeUnit.DAY)
                    }

                    StatisticsPeriod.MONTH -> {
                        today.minus(29, DateTimeUnit.DAY)
                    }

                    StatisticsPeriod.THREE_MONTHS -> {
                        today.minus(89, DateTimeUnit.DAY)
                    }

                    StatisticsPeriod.SIX_MONTHS -> {
                        today.minus(179, DateTimeUnit.DAY)
                    }

                    StatisticsPeriod.YEAR -> {
                        today.minus(364, DateTimeUnit.DAY)
                    }

                    StatisticsPeriod.ALL -> {
                        dailyStats.entries
                            .asSequence()
                            .filter { it.value > 0 }
                            .mapNotNull { runCatching { LocalDate.parse(it.key) }.getOrNull() }
                            .minOrNull()
                            ?: today.minus(179, DateTimeUnit.DAY)
                    }
                }
        }

    val days =
        remember(firstDate, today, dailyStats) {
            buildList {
                var current = firstDate
                var guard = 0
                while (current <= today && guard < 3660) {
                    val count = dailyStats[current.toString()] ?: 0
                    add(current to count)
                    current = current.plus(1, DateTimeUnit.DAY)
                    guard++
                }
            }
        }
    val maxCount = remember(days) { (days.maxOfOrNull { it.second } ?: 0).coerceAtLeast(1) }
    var selectedIndex by remember(days) { mutableIntStateOf((days.lastIndex).coerceAtLeast(0)) }

    RhythmCardGroup(
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.surfaceContainer,
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(Res.string.statistics_activity),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.semantics { heading() },
                )
                days.getOrNull(selectedIndex)?.let { (date, count) ->
                    Text(
                        text = "${formatShortDate(date)}: $count ${stringResource(Res.string.statistics_chart_listens)}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
            }

            if (days.isEmpty()) {
                Text(
                    text = stringResource(Res.string.statistics_no_data),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            } else {
                val emptyCellColor = MaterialTheme.colorScheme.surfaceContainerHighest
                val primaryColor = MaterialTheme.colorScheme.primary
                val weeks = ceil(days.size / 7.0).toInt().coerceAtLeast(1)
                val scrollState = rememberScrollState(initial = Int.MAX_VALUE)

                LaunchedEffect(days.size) {
                    scrollState.scrollTo(scrollState.maxValue)
                }

                Box(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .horizontalScroll(scrollState),
                ) {
                    val cellSize = 14.dp
                    val gap = 4.dp
                    val totalWidth = (cellSize * weeks) + (gap * (weeks - 1).coerceAtLeast(0))
                    val totalHeight = (cellSize * 7) + (gap * 6)
                    Row(
                        modifier = Modifier.width(totalWidth).height(totalHeight),
                        horizontalArrangement = Arrangement.spacedBy(gap),
                    ) {
                        for (weekIdx in 0 until weeks) {
                            Column(verticalArrangement = Arrangement.spacedBy(gap)) {
                                for (dayIdx in 0 until 7) {
                                    val flatIndex = weekIdx * 7 + dayIdx
                                    val entry = days.getOrNull(flatIndex)
                                    if (entry != null) {
                                        val level = entry.second.toFloat() / maxCount.toFloat()
                                        val fill =
                                            when {
                                                entry.second == 0 -> emptyCellColor
                                                level < 0.25f -> primaryColor.copy(alpha = 0.28f)
                                                level < 0.5f -> primaryColor.copy(alpha = 0.50f)
                                                level < 0.75f -> primaryColor.copy(alpha = 0.75f)
                                                else -> primaryColor
                                            }
                                        val isSelected = flatIndex == selectedIndex
                                        Box(
                                            modifier =
                                                Modifier
                                                    .size(cellSize)
                                                    .clip(RoundedCornerShape(4.dp))
                                                    .background(fill)
                                                    .then(
                                                        if (isSelected) {
                                                            Modifier.background(Color.Transparent)
                                                        } else {
                                                            Modifier
                                                        },
                                                    ).clickable { selectedIndex = flatIndex },
                                        )
                                    } else {
                                        Spacer(Modifier.size(cellSize))
                                    }
                                }
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = stringResource(Res.string.statistics_chart_less),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.width(6.dp))
                    listOf(0f, 0.28f, 0.5f, 0.75f, 1f).forEach { alphaLevel ->
                        Box(
                            modifier =
                                Modifier
                                    .padding(horizontal = 2.dp)
                                    .size(10.dp)
                                    .clip(RoundedCornerShape(3.dp))
                                    .background(
                                        if (alphaLevel == 0f) {
                                            emptyCellColor
                                        } else {
                                            primaryColor.copy(alpha = alphaLevel)
                                        },
                                    ),
                        )
                    }
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = stringResource(Res.string.statistics_chart_more),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

@Composable
private fun RhythmHourlyActivityCard(
    hourlyStats: Map<Int, Int>,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val is24Hour = remember(context) { DateFormat.is24HourFormat(context) }
    val peakHour = remember(hourlyStats) { hourlyStats.maxByOrNull { it.value }?.key ?: 12 }
    var selectedHour by remember(hourlyStats) { mutableIntStateOf(peakHour) }
    val maxHourCount = remember(hourlyStats) { (hourlyStats.values.maxOrNull() ?: 0).coerceAtLeast(1) }

    RhythmCardGroup(
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.surfaceContainer,
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(Res.string.statistics_listening_habits),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.semantics { heading() },
                )
                val countForSelected = hourlyStats[selectedHour] ?: 0
                Text(
                    text = "${formatHourLabel(
                        selectedHour,
                        is24Hour,
                    )}: $countForSelected ${stringResource(Res.string.statistics_chart_listens)}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                )
            }

            if (hourlyStats.values.all { it == 0 }) {
                Text(
                    text = stringResource(Res.string.statistics_no_data),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            } else {
                val barColor = MaterialTheme.colorScheme.primary
                val mutedBarColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)
                val trackColor = MaterialTheme.colorScheme.surfaceContainerHighest

                BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                    val slotWidth = maxWidth / 24f
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Canvas(modifier = Modifier.fillMaxWidth().height(110.dp)) {
                            val totalW = size.width
                            val totalH = size.height
                            val step = totalW / 24f
                            val barW = (step * 0.68f).coerceAtLeast(4f)
                            val radius = barW / 2f

                            for (hour in 0 until 24) {
                                val count = hourlyStats[hour] ?: 0
                                val fraction = (count.toFloat() / maxHourCount.toFloat()).coerceIn(0f, 1f)
                                val left = hour * step + (step - barW) / 2f

                                drawRoundRect(
                                    color = trackColor,
                                    topLeft = Offset(left, 0f),
                                    size = Size(barW, totalH),
                                    cornerRadius = CornerRadius(radius, radius),
                                )
                                if (count > 0) {
                                    val barH = (totalH * fraction).coerceAtLeast(barW)
                                    drawRoundRect(
                                        color = if (hour == selectedHour) barColor else mutedBarColor,
                                        topLeft = Offset(left, totalH - barH),
                                        size = Size(barW, barH),
                                        cornerRadius = CornerRadius(radius, radius),
                                    )
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            for (hour in 0 until 24) {
                                Box(
                                    modifier =
                                        Modifier
                                            .width(slotWidth)
                                            .height(22.dp)
                                            .clickable(
                                                interactionSource = remember { MutableInteractionSource() },
                                                indication = null,
                                            ) { selectedHour = hour },
                                    contentAlignment = Alignment.Center,
                                ) {
                                    if (hour % 6 == 0) {
                                        Text(
                                            text = hour.toString(),
                                            style = MaterialTheme.typography.labelSmall,
                                            color =
                                                if (hour == selectedHour) {
                                                    MaterialTheme.colorScheme.primary
                                                } else {
                                                    MaterialTheme.colorScheme.onSurfaceVariant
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
    }
}

@Composable
private fun RhythmStatisticsShareDialog(
    state: StatisticsUiState,
    exportLabel: String,
    onExport: suspend (ImageBitmap) -> Boolean,
    onDismiss: () -> Unit,
) {
    val scope = rememberCoroutineScope()
    val graphicsLayer = rememberGraphicsLayer()
    var exporting by remember { mutableStateOf(false) }
    var exportFailed by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(exportLabel) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Surface(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .drawWithContent {
                                graphicsLayer.record {
                                    this@drawWithContent.drawContent()
                                }
                                drawLayer(graphicsLayer)
                            },
                    shape = RoundedCornerShape(24.dp),
                    color = MaterialTheme.colorScheme.primaryContainer,
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            text = statsPeriodLabel(state),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary,
                        )
                        Text(
                            text = pluralStringResource(Res.plurals.statistics_plays, state.totalPlays, state.totalPlays),
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Black,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                        )
                        if (state.totalTimeMs > 0L) {
                            Text(
                                text = formatStatsDuration(state.totalTimeMs),
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                            )
                        }
                        state.tracks.firstOrNull()?.let { topTrack ->
                            HorizontalDivider(color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.2f))
                            Text(
                                text = topTrack.rankedTitle,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        state.artists.firstOrNull()?.let { topArtist ->
                            Text(
                                text = topArtist.rankedTitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
                if (exportFailed) {
                    Text(
                        text = stringResource(Res.string.statistics_share_failed),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                enabled = !exporting,
                onClick = {
                    scope.launch {
                        exporting = true
                        exportFailed = false
                        val succeeded = runCatching { onExport(graphicsLayer.toImageBitmap()) }.getOrDefault(false)
                        exporting = false
                        if (succeeded) {
                            onDismiss()
                        } else {
                            exportFailed = true
                        }
                    }
                },
            ) {
                Text(exportLabel)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(Res.string.close))
            }
        },
    )
}

private enum class CalendarQuickPreset {
    MONDAY_WEEK,
    FRIDAY_WEEK,
    MONTH,
    YEAR,
    ;

    fun rangeContaining(date: LocalDate): StatisticsDateRange =
        when (this) {
            MONDAY_WEEK -> {
                val start = date.minus((date.dayOfWeek.ordinal - DayOfWeek.MONDAY.ordinal + 7) % 7, DateTimeUnit.DAY)
                StatisticsDateRange(start, start.plus(6, DateTimeUnit.DAY))
            }

            FRIDAY_WEEK -> {
                val start = date.minus((date.dayOfWeek.ordinal - DayOfWeek.FRIDAY.ordinal + 7) % 7, DateTimeUnit.DAY)
                StatisticsDateRange(start, start.plus(6, DateTimeUnit.DAY))
            }

            MONTH -> {
                val start = LocalDate(date.year, date.month, 1)
                val end = start.plus(1, DateTimeUnit.MONTH).minus(1, DateTimeUnit.DAY)
                StatisticsDateRange(start, end)
            }

            YEAR -> {
                StatisticsDateRange(LocalDate(date.year, 1, 1), LocalDate(date.year, 12, 31))
            }
        }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun RhythmDateRangePickerDialog(
    selected: StatisticsDateRange?,
    onSelected: (StatisticsDateRange) -> Unit,
    onDismiss: () -> Unit,
) {
    var quickPreset by remember { mutableStateOf<CalendarQuickPreset?>(null) }
    val today = Clock.System.todayIn(TimeZone.currentSystemDefault())
    val start = selected?.start ?: today
    val end = selected?.end ?: today
    val years = minOf(DatePickerDefaults.YearRange.first, start.year)..maxOf(DatePickerDefaults.YearRange.last, end.year)

    val rangeState =
        rememberDateRangePickerState(
            initialSelectedStartDateMillis = start.atStartOfDayIn(TimeZone.UTC).toEpochMilliseconds(),
            initialSelectedEndDateMillis = end.atStartOfDayIn(TimeZone.UTC).toEpochMilliseconds(),
            yearRange = years,
        )
    val dayState =
        rememberDatePickerState(
            initialSelectedDateMillis = start.atStartOfDayIn(TimeZone.UTC).toEpochMilliseconds(),
            yearRange = years,
        )

    val currentSelection =
        if (quickPreset == null) {
            val first = rangeState.selectedStartDateMillis?.utcPickerDate()
            val last = rangeState.selectedEndDateMillis?.utcPickerDate()
            if (first != null && last != null && first <= last) StatisticsDateRange(first, last) else null
        } else {
            dayState.selectedDateMillis?.utcPickerDate()?.let { quickPreset?.rangeContaining(it) }
        }

    DatePickerDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(
                enabled = currentSelection != null,
                onClick = {
                    currentSelection?.let(onSelected)
                    onDismiss()
                },
            ) {
                Text(stringResource(Res.string.apply))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(Res.string.cancel))
            }
        },
    ) {
        Column(Modifier.verticalScroll(rememberScrollState())) {
            RhythmFilterPillRow(
                options = CalendarQuickPreset.entries,
                selectedOption = quickPreset,
                onSelectionChange = { quickPreset = it },
                allLabel = stringResource(Res.string.statistics_custom_dates),
                label = { preset ->
                    stringResource(
                        when (preset) {
                            CalendarQuickPreset.MONDAY_WEEK -> Res.string.statistics_monday_week
                            CalendarQuickPreset.FRIDAY_WEEK -> Res.string.statistics_friday_week
                            CalendarQuickPreset.MONTH -> Res.string.statistics_calendar_month
                            CalendarQuickPreset.YEAR -> Res.string.statistics_calendar_year
                        },
                    )
                },
            )
            if (quickPreset == null) {
                val dateFormatter = remember { DatePickerDefaults.dateFormatter() }
                DateRangePicker(
                    state = rangeState,
                    modifier = Modifier.height(380.dp),
                    dateFormatter = dateFormatter,
                    title = {
                        DateRangePickerDefaults.DateRangePickerTitle(
                            displayMode = rangeState.displayMode,
                            modifier = Modifier.padding(start = 24.dp, end = 12.dp),
                        )
                    },
                    headline = {
                        ProvideTextStyle(MaterialTheme.typography.titleMedium) {
                            DateRangePickerDefaults.DateRangePickerHeadline(
                                selectedStartDateMillis = rangeState.selectedStartDateMillis,
                                selectedEndDateMillis = rangeState.selectedEndDateMillis,
                                displayMode = rangeState.displayMode,
                                dateFormatter = dateFormatter,
                                modifier = Modifier.padding(start = 24.dp, end = 12.dp, bottom = 12.dp),
                            )
                        }
                    },
                )
            } else {
                Text(
                    text = stringResource(Res.string.statistics_calendar_hint),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 6.dp),
                )
                DatePicker(state = dayState)
            }
            currentSelection?.let { pickedRange ->
                Text(
                    text = formatDateRange(pickedRange),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp),
                )
            }
        }
    }
}

private fun Long.utcPickerDate(): LocalDate = Instant.fromEpochMilliseconds(this).toLocalDateTime(TimeZone.UTC).date

private fun formatShortDate(date: LocalDate): String =
    DateTimeFormatter
        .ofLocalizedDate(FormatStyle.MEDIUM)
        .withLocale(Locale.getDefault())
        .format(date.toJavaLocalDate())

@Composable
private fun formatDateRange(range: StatisticsDateRange): String =
    stringResource(
        Res.string.statistics_date_range,
        formatShortDate(range.start),
        formatShortDate(range.end),
    )

@Composable
private fun statsPeriodShortLabel(period: StatisticsPeriod): String =
    when (period) {
        StatisticsPeriod.WEEK -> pluralStringResource(Res.plurals.n_week, 1, 1)
        StatisticsPeriod.MONTH -> pluralStringResource(Res.plurals.n_month, 1, 1)
        StatisticsPeriod.THREE_MONTHS -> pluralStringResource(Res.plurals.n_month, 3, 3)
        StatisticsPeriod.SIX_MONTHS -> pluralStringResource(Res.plurals.n_month, 6, 6)
        StatisticsPeriod.YEAR -> pluralStringResource(Res.plurals.n_year, 1, 1)
        StatisticsPeriod.ALL -> stringResource(Res.string.statistics_lifetime)
    }

@Composable
private fun statsPeriodLabel(state: StatisticsUiState): String {
    val activeRange = state.dateRange ?: if (state.mode == StatisticsPeriodMode.CALENDAR) state.period.calendarRange() else null
    return activeRange?.let { formatDateRange(it) } ?: statsPeriodShortLabel(state.period)
}

@Composable
private fun formatStatsDuration(milliseconds: Long): String {
    val hours = milliseconds / 3_600_000
    val minutes = (milliseconds % 3_600_000) / 60_000
    return if (hours > 0) {
        stringResource(Res.string.statistics_duration_hours_minutes, hours, minutes)
    } else {
        stringResource(Res.string.statistics_duration_minutes, minutes)
    }
}

@Composable
private fun statsSummarySentence(state: StatisticsUiState): String {
    val period = statsPeriodLabel(state)
    val plays = pluralStringResource(Res.plurals.statistics_plays, state.totalPlays, state.totalPlays)
    return if (state.totalTimeMs > 0L) {
        stringResource(Res.string.statistics_period_summary, period, plays, formatStatsDuration(state.totalTimeMs))
    } else {
        stringResource(Res.string.statistics_period_summary_no_time, period, plays)
    }
}

private fun formatHourLabel(
    hour: Int,
    is24Hour: Boolean,
): String {
    val pattern = if (is24Hour) "HH:00" else "h a"
    return LocalTime.of(hour.coerceIn(0, 23), 0).format(DateTimeFormatter.ofPattern(pattern, Locale.getDefault()))
}
