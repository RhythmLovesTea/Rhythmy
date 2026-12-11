@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package com.metrolist.android.ui.screens

import androidx.compose.animation.core.animateFloatAsState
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LinearWavyProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.metrolist.android.LocalMiniPlayerBottomInset
import com.metrolist.android.playback.DownloadFailureCode
import com.metrolist.android.playback.DownloadQueueState
import com.metrolist.android.playback.DownloadRequest
import com.metrolist.android.playback.SongDownloadManager
import com.metrolist.android.playback.isRunnable
import com.metrolist.android.ui.rhythm.components.RhythmButtonSize
import com.metrolist.android.ui.rhythm.components.RhythmButtonType
import com.metrolist.android.ui.rhythm.components.RhythmButtonWeighted
import com.metrolist.android.ui.rhythm.components.RhythmCardGroup
import com.metrolist.android.ui.rhythm.components.RhythmCollapsibleHeaderScreen
import com.metrolist.android.ui.rhythm.components.RhythmDivider
import com.metrolist.android.ui.rhythm.components.RhythmGroupedButton
import com.metrolist.android.ui.rhythm.components.RhythmHeaderAction
import com.metrolist.android.ui.rhythm.theme.ExpressiveMaterialShape
import com.metrolist.android.ui.rhythm.theme.ExpressiveShapeTarget
import com.metrolist.android.ui.rhythm.theme.RhythmExpressiveShapeTokens
import com.metrolist.android.ui.rhythm.theme.rememberRhythmExpressiveShape
import com.metrolist.android.ui.rhythm.theme.rememberRhythmExpressiveShapeFor
import com.metrolist.shared.generated.resources.Res
import com.metrolist.shared.generated.resources.continue_action
import com.metrolist.shared.generated.resources.dismiss
import com.metrolist.shared.generated.resources.download_cancel_all
import com.metrolist.shared.generated.resources.download_cancel_all_confirmation
import com.metrolist.shared.generated.resources.download_error_generic
import com.metrolist.shared.generated.resources.download_error_incomplete
import com.metrolist.shared.generated.resources.download_error_network
import com.metrolist.shared.generated.resources.download_error_storage_access
import com.metrolist.shared.generated.resources.download_error_storage_full
import com.metrolist.shared.generated.resources.download_pause_all
import com.metrolist.shared.generated.resources.download_paused
import com.metrolist.shared.generated.resources.download_queue_pending
import com.metrolist.shared.generated.resources.download_resume_all
import com.metrolist.shared.generated.resources.downloading
import com.metrolist.shared.generated.resources.downloads
import com.metrolist.shared.generated.resources.downloads_empty
import com.metrolist.shared.generated.resources.downloads_empty_hint
import com.metrolist.shared.generated.resources.downloads_failed_banner
import com.metrolist.shared.generated.resources.pause
import com.metrolist.shared.generated.resources.queued
import com.metrolist.shared.generated.resources.remove
import com.metrolist.shared.generated.resources.retry
import com.metrolist.shared.generated.resources.see_all
import com.metrolist.shared.settings.Settings
import com.metrolist.shared.ui.components.PopupVisibility
import com.metrolist.shared.ui.components.images.AsyncImage
import com.metrolist.shared.ui.icons.MetrolistIcons
import com.metrolist.shared.ui.settings.StorageConfirmationDialog
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.koinInject

@Composable
fun DownloadsScreen(onNavigateBack: () -> Unit) {
    val manager: SongDownloadManager = koinInject()
    val requests by manager.requests.collectAsStateWithLifecycle()
    val visible = remember(requests) { requests.pendingDownloads() }
    val bottomInset = LocalMiniPlayerBottomInset.current
    val pauseAllDesc = stringResource(Res.string.download_pause_all)
    val resumeAllDesc = stringResource(Res.string.download_resume_all)
    val cancelAllDesc = stringResource(Res.string.download_cancel_all)
    var showCancelAllDialog by remember { mutableStateOf(false) }

    val headerActions =
        buildList {
            if (visible.any { it.state.isRunnable }) {
                add(
                    RhythmHeaderAction(
                        onClick = manager::pauseAll,
                        icon = MetrolistIcons.Filled.Pause,
                        contentDescription = pauseAllDesc,
                    ),
                )
            }
            if (visible.any { it.state == DownloadQueueState.PAUSED }) {
                add(
                    RhythmHeaderAction(
                        onClick = manager::resumeAll,
                        icon = MetrolistIcons.Filled.PlayArrow,
                        contentDescription = resumeAllDesc,
                    ),
                )
            }
            if (visible.isNotEmpty()) {
                add(
                    RhythmHeaderAction(
                        onClick = { showCancelAllDialog = true },
                        icon = MetrolistIcons.Default.Close,
                        contentDescription = cancelAllDesc,
                    ),
                )
            }
        }

    RhythmCollapsibleHeaderScreen(
        title = stringResource(Res.string.downloads),
        showBackButton = true,
        onBackClick = onNavigateBack,
        headerActions = headerActions,
    ) { contentModifier ->
        if (visible.isEmpty()) {
            DownloadsEmptyState(modifier = contentModifier.padding(bottom = bottomInset))
        } else {
            LazyColumn(
                modifier = contentModifier.fillMaxSize().padding(horizontal = 16.dp),
                contentPadding = PaddingValues(top = 8.dp, bottom = bottomInset + 24.dp),
            ) {
                item(key = "downloads_queue_card") {
                    RhythmCardGroup(
                        shape = RhythmExpressiveShapeTokens.Large,
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                    ) {
                        visible.forEachIndexed { index, request ->
                            DownloadQueueRow(
                                request = request,
                                manager = manager,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                            )
                            if (index < visible.lastIndex) {
                                RhythmDivider()
                            }
                        }
                    }
                }
            }
        }
    }

    PopupVisibility(visible = showCancelAllDialog) {
        StorageConfirmationDialog(
            title = stringResource(Res.string.download_cancel_all),
            message = stringResource(Res.string.download_cancel_all_confirmation),
            confirmLabel = stringResource(Res.string.download_cancel_all),
            onDismiss = { showCancelAllDialog = false },
            onConfirm = {
                showCancelAllDialog = false
                manager.cancelAll()
            },
        )
    }
}

@Composable
private fun DownloadsEmptyState(modifier: Modifier = Modifier) {
    var appeared by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { appeared = true }
    val scale by animateFloatAsState(
        targetValue = if (appeared) 1f else 0.85f,
        animationSpec = MaterialTheme.motionScheme.defaultSpatialSpec<Float>(),
        label = "downloadsEmptyScale",
    )
    val contentAlpha by animateFloatAsState(
        targetValue = if (appeared) 1f else 0f,
        animationSpec = MaterialTheme.motionScheme.defaultEffectsSpec<Float>(),
        label = "downloadsEmptyAlpha",
    )
    val badgeShape = rememberRhythmExpressiveShape(ExpressiveMaterialShape.COOKIE_9)

    Box(
        modifier =
            modifier
                .fillMaxSize()
                .graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                    alpha = contentAlpha
                },
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 32.dp),
        ) {
            Surface(
                color = MaterialTheme.colorScheme.secondaryContainer,
                shape = badgeShape,
                modifier = Modifier.size(112.dp),
            ) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Icon(
                        MetrolistIcons.Outlined.Download,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.size(48.dp),
                    )
                }
            }
            Spacer(Modifier.height(24.dp))
            Text(
                text = stringResource(Res.string.downloads_empty),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = stringResource(Res.string.downloads_empty_hint),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.widthIn(max = 320.dp),
            )
        }
    }
}

@Composable
internal fun DownloadQueuePanel(
    manager: SongDownloadManager,
    onSeeAll: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val requests by manager.requests.collectAsStateWithLifecycle()
    val pending = remember(requests) { requests.pendingDownloads() }
    if (pending.isEmpty()) return
    val failedCount = pending.count { it.state == DownloadQueueState.FAILED }
    val waitingCount = pending.size - failedCount

    RhythmCardGroup(
        modifier = modifier,
        shape = RhythmExpressiveShapeTokens.Large,
        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
    ) {
        Column(Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    if (waitingCount > 0) {
                        Text(
                            pluralStringResource(Res.plurals.download_queue_pending, waitingCount, waitingCount),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                    if (failedCount > 0) {
                        Text(
                            pluralStringResource(Res.plurals.downloads_failed_banner, failedCount, failedCount),
                            style = if (waitingCount > 0) MaterialTheme.typography.bodySmall else MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.error,
                            fontWeight = FontWeight.Medium,
                        )
                    }
                }
                TextButton(onClick = onSeeAll, shapes = ButtonDefaults.shapes()) {
                    Text(stringResource(Res.string.see_all))
                }
            }

            pending.take(PANEL_ROWS).forEach { request ->
                DownloadQueueRow(request, manager, modifier = Modifier.padding(vertical = 4.dp))
            }

            Spacer(Modifier.height(4.dp))

            val hasFailed = failedCount > 0
            val canPauseAll = pending.any { it.state.isRunnable }
            val canResumeAll = pending.any { it.state == DownloadQueueState.PAUSED }
            if (hasFailed || canPauseAll || canResumeAll) {
                RhythmGroupedButton(
                    modifier = Modifier.padding(top = 4.dp),
                    size = RhythmButtonSize.Small,
                    isFillMaxWidth = false,
                ) {
                    if (hasFailed) {
                        RhythmButtonWeighted(
                            onClick = manager::dismissFailed,
                            type = RhythmButtonType.Tonal,
                            size = RhythmButtonSize.Small,
                            text = stringResource(Res.string.dismiss),
                            useWeight = false,
                        )
                        RhythmButtonWeighted(
                            onClick = manager::retryFailed,
                            type = RhythmButtonType.Filled,
                            size = RhythmButtonSize.Small,
                            text = stringResource(Res.string.retry),
                            useWeight = false,
                        )
                    }
                    when {
                        canPauseAll -> {
                            RhythmButtonWeighted(
                                onClick = manager::pauseAll,
                                type = RhythmButtonType.Tonal,
                                size = RhythmButtonSize.Small,
                                text = stringResource(Res.string.download_pause_all),
                                useWeight = false,
                            )
                        }

                        canResumeAll -> {
                            RhythmButtonWeighted(
                                onClick = manager::resumeAll,
                                type = RhythmButtonType.Tonal,
                                size = RhythmButtonSize.Small,
                                text = stringResource(Res.string.download_resume_all),
                                useWeight = false,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DownloadQueueRow(
    request: DownloadRequest,
    manager: SongDownloadManager,
    modifier: Modifier = Modifier,
) {
    val songId = request.song.id
    val artworkShape =
        rememberRhythmExpressiveShapeFor(
            target = ExpressiveShapeTarget.SONG_ART,
            fallbackShape = RoundedCornerShape(12.dp),
        )
    Row(
        modifier = modifier.fillMaxWidth().padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        AsyncImage(
            url = request.song.thumbnail,
            contentDescription = request.song.title,
            shape = artworkShape,
            modifier = Modifier.size(48.dp).clip(artworkShape),
        )

        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(
                request.song.title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                maxLines = if (Settings.shared.multilineSongTitles) 2 else 1,
                overflow = TextOverflow.Ellipsis,
            )
            val progress = request.totalBytes?.takeIf { it > 0 }?.let { (request.downloadedBytes.toFloat() / it).coerceIn(0f, 1f) }
            val status =
                when (request.state) {
                    DownloadQueueState.RUNNING -> {
                        stringResource(Res.string.downloading)
                    }

                    DownloadQueueState.QUEUED -> {
                        stringResource(Res.string.queued)
                    }

                    DownloadQueueState.PAUSED -> {
                        stringResource(Res.string.download_paused)
                    }

                    else -> {
                        stringResource(
                            when (request.lastError) {
                                DownloadFailureCode.STORAGE_FULL.name -> Res.string.download_error_storage_full
                                DownloadFailureCode.STORAGE_ACCESS.name -> Res.string.download_error_storage_access
                                DownloadFailureCode.NETWORK.name -> Res.string.download_error_network
                                DownloadFailureCode.INCOMPLETE.name -> Res.string.download_error_incomplete
                                else -> Res.string.download_error_generic
                            },
                        )
                    }
                }
            Text(
                status,
                style = MaterialTheme.typography.bodySmall,
                color =
                    if (request.state == DownloadQueueState.FAILED) {
                        MaterialTheme.colorScheme.error
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (request.state == DownloadQueueState.RUNNING) {
                if (progress == null) {
                    LinearWavyProgressIndicator(Modifier.fillMaxWidth())
                } else {
                    LinearWavyProgressIndicator(progress = { progress }, modifier = Modifier.fillMaxWidth())
                }
            }
        }

        when (request.state) {
            DownloadQueueState.RUNNING, DownloadQueueState.QUEUED -> {
                FilledTonalIconButton(
                    onClick = { manager.pause(songId) },
                    modifier = Modifier.size(36.dp),
                    shapes = IconButtonDefaults.shapes(),
                ) {
                    Icon(MetrolistIcons.Filled.Pause, stringResource(Res.string.pause), modifier = Modifier.size(18.dp))
                }
            }

            DownloadQueueState.PAUSED -> {
                FilledTonalIconButton(
                    onClick = { manager.resume(songId) },
                    modifier = Modifier.size(36.dp),
                    shapes = IconButtonDefaults.shapes(),
                ) {
                    Icon(MetrolistIcons.Filled.PlayArrow, stringResource(Res.string.continue_action), modifier = Modifier.size(18.dp))
                }
            }

            else -> {
                FilledTonalIconButton(
                    onClick = { manager.retryFailed(songId) },
                    modifier = Modifier.size(36.dp),
                    shapes = IconButtonDefaults.shapes(),
                ) {
                    Icon(MetrolistIcons.Filled.Refresh, stringResource(Res.string.retry), modifier = Modifier.size(18.dp))
                }
            }
        }

        FilledTonalIconButton(
            onClick = { manager.cancel(request.song) },
            modifier = Modifier.size(36.dp),
            shapes = IconButtonDefaults.shapes(),
        ) {
            Icon(MetrolistIcons.Default.Close, stringResource(Res.string.remove), modifier = Modifier.size(18.dp))
        }
    }
}

private const val PANEL_ROWS = 3

private fun List<DownloadRequest>.pendingDownloads(): List<DownloadRequest> =
    filter { it.state != DownloadQueueState.CANCELLED && it.state != DownloadQueueState.COMPLETED }
        .sortedWith(compareBy({ it.state != DownloadQueueState.RUNNING }, { it.state.ordinal }, { it.enqueuedAt }))
