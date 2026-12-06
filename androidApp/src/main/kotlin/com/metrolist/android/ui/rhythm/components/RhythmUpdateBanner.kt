package com.metrolist.android.ui.rhythm.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularWavyProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearWavyProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ProgressIndicatorDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.metrolist.android.update.AppUpdateManager
import com.metrolist.android.update.AppUpdateState
import com.metrolist.android.update.GitHubRelease
import com.metrolist.android.update.observeNetworkAvailability
import com.metrolist.shared.generated.resources.Res
import com.metrolist.shared.generated.resources.cancel
import com.metrolist.shared.generated.resources.dismiss
import com.metrolist.shared.generated.resources.updates_action
import com.metrolist.shared.generated.resources.updates_available_title
import com.metrolist.shared.generated.resources.updates_banner_ready_to_install
import com.metrolist.shared.generated.resources.updates_banner_tap_to_view
import com.metrolist.shared.generated.resources.updates_downloading_bytes
import com.metrolist.shared.generated.resources.updates_downloading_title
import com.metrolist.shared.generated.resources.updates_install
import com.metrolist.shared.generated.resources.updates_installing_description
import com.metrolist.shared.generated.resources.updates_installing_title
import com.metrolist.shared.generated.resources.updates_waiting_for_network
import com.metrolist.shared.ui.icons.MetrolistIcons
import com.metrolist.shared.ui.utils.rememberFileSizeFormatter
import org.jetbrains.compose.resources.stringResource
import java.text.NumberFormat
import java.util.Locale

@Composable
internal fun rememberUpdateNetworkAvailable(active: Boolean): Boolean {
    val context = LocalContext.current
    val isOnline by
        produceState(initialValue = true, context, active) {
            if (!active) {
                value = true
                return@produceState
            }
            observeNetworkAvailability(context).collect { available ->
                value = available
            }
        }
    return isOnline
}

@Composable
internal fun rememberUpdatePercentFormatter(): NumberFormat {
    val configuration = LocalConfiguration.current
    return remember(configuration) {
        val locale = configuration.locales.get(0) ?: Locale.getDefault()
        NumberFormat.getPercentInstance(locale)
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun RhythmUpdateBannerOverlay(
    visible: Boolean,
    state: AppUpdateState,
    motionEnabled: Boolean,
    onOpenDetails: () -> Unit,
    onStartDownload: (GitHubRelease) -> Unit,
    onCancelDownload: () -> Unit,
    onInstall: (AppUpdateState.Downloaded) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val effectsSpec = MaterialTheme.motionScheme.fastEffectsSpec<Float>()
    AnimatedVisibility(
        visible = visible,
        modifier = modifier,
        enter =
            if (motionEnabled) {
                fadeIn(effectsSpec) + slideInVertically { -it / 2 }
            } else {
                EnterTransition.None
            },
        exit =
            if (motionEnabled) {
                fadeOut(effectsSpec) + slideOutVertically { -it / 2 }
            } else {
                ExitTransition.None
            },
    ) {
        RhythmUpdateBanner(
            state = state,
            onOpenDetails = onOpenDetails,
            onStartDownload = onStartDownload,
            onCancelDownload = onCancelDownload,
            onInstall = onInstall,
            onDismiss = onDismiss,
        )
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun RhythmUpdateBanner(
    state: AppUpdateState,
    onOpenDetails: () -> Unit,
    onStartDownload: (GitHubRelease) -> Unit,
    onCancelDownload: () -> Unit,
    onInstall: (AppUpdateState.Downloaded) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    if (
        state !is AppUpdateState.Available &&
        state !is AppUpdateState.Downloading &&
        state !is AppUpdateState.Downloaded
    ) {
        return
    }

    val formatFileSize = rememberFileSizeFormatter()
    val percentFormatter = rememberUpdatePercentFormatter()
    val isDownloading = state is AppUpdateState.Downloading
    val isOnline = rememberUpdateNetworkAvailable(active = isDownloading)

    val downloadProgress =
        (state as? AppUpdateState.Downloading)?.let { downloading ->
            if (downloading.totalBytes > 0L && downloading.progress >= 0) {
                downloading.progress.coerceIn(0, 100) / 100f
            } else {
                null
            }
        }
    val animatedDownloadProgress by
        animateFloatAsState(
            targetValue = downloadProgress ?: 0f,
            animationSpec = ProgressIndicatorDefaults.ProgressAnimationSpec,
            label = "rhythm_update_banner_progress",
        )

    Surface(
        onClick = onOpenDetails,
        modifier = modifier.widthIn(max = 520.dp).fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        tonalElevation = 4.dp,
        shadowElevation = 6.dp,
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Box(
                    modifier =
                        Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center,
                ) {
                    if (state is AppUpdateState.Downloading) {
                        if (downloadProgress != null) {
                            CircularWavyProgressIndicator(
                                progress = { animatedDownloadProgress },
                                modifier = Modifier.size(24.dp),
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                            )
                        } else {
                            CircularWavyProgressIndicator(
                                modifier = Modifier.size(24.dp),
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                            )
                        }
                    } else {
                        Icon(
                            imageVector = MetrolistIcons.Filled.NewReleases,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.size(22.dp),
                        )
                    }
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    val title =
                        when (state) {
                            is AppUpdateState.Available -> {
                                stringResource(Res.string.updates_available_title, state.release.version)
                            }

                            is AppUpdateState.Downloading -> {
                                stringResource(Res.string.updates_downloading_title, state.release.version)
                            }

                            is AppUpdateState.Downloaded -> {
                                if (state.installing) {
                                    stringResource(Res.string.updates_installing_title)
                                } else {
                                    stringResource(Res.string.updates_available_title, state.release.version)
                                }
                            }
                        }

                    val subtitle =
                        when (state) {
                            is AppUpdateState.Available -> {
                                stringResource(Res.string.updates_banner_tap_to_view)
                            }

                            is AppUpdateState.Downloading -> {
                                when {
                                    !isOnline -> {
                                        stringResource(Res.string.updates_waiting_for_network)
                                    }

                                    state.totalBytes > 0L && state.progress >= 0 -> {
                                        val bytesText =
                                            stringResource(
                                                Res.string.updates_downloading_bytes,
                                                formatFileSize(state.downloadedBytes),
                                                formatFileSize(state.totalBytes),
                                            )
                                        val percentText =
                                            percentFormatter.format(state.progress.coerceIn(0, 100) / 100.0)
                                        "$bytesText · $percentText"
                                    }

                                    state.downloadedBytes > 0L -> {
                                        formatFileSize(state.downloadedBytes)
                                    }

                                    else -> {
                                        stringResource(Res.string.updates_banner_tap_to_view)
                                    }
                                }
                            }

                            is AppUpdateState.Downloaded -> {
                                if (state.installing) {
                                    stringResource(Res.string.updates_installing_description)
                                } else {
                                    stringResource(Res.string.updates_banner_ready_to_install)
                                }
                            }
                        }

                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                when (state) {
                    is AppUpdateState.Available -> {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            FilledTonalButton(
                                onClick = { onStartDownload(state.release) },
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                                shapes = ButtonDefaults.shapes(),
                            ) {
                                Text(
                                    text = stringResource(Res.string.updates_action),
                                    maxLines = 1,
                                    softWrap = false,
                                )
                            }
                            IconButton(onClick = onDismiss) {
                                Icon(
                                    imageVector = MetrolistIcons.Filled.Close,
                                    contentDescription = stringResource(Res.string.dismiss),
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }

                    is AppUpdateState.Downloading -> {
                        IconButton(onClick = onCancelDownload) {
                            Icon(
                                imageVector = MetrolistIcons.Filled.Close,
                                contentDescription = stringResource(Res.string.cancel),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }

                    is AppUpdateState.Downloaded -> {
                        if (!state.installing && !AppUpdateManager.isBackgroundUpdate(state.release)) {
                            FilledTonalButton(
                                onClick = { onInstall(state) },
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                                shapes = ButtonDefaults.shapes(),
                            ) {
                                Text(
                                    text = stringResource(Res.string.updates_install),
                                    maxLines = 1,
                                    softWrap = false,
                                )
                            }
                        }
                    }
                }
            }

            if (state is AppUpdateState.Downloading) {
                if (downloadProgress != null) {
                    LinearWavyProgressIndicator(
                        progress = { animatedDownloadProgress },
                        modifier = Modifier.fillMaxWidth(),
                    )
                } else {
                    LinearWavyProgressIndicator(modifier = Modifier.fillMaxWidth())
                }
            } else if (state is AppUpdateState.Downloaded && state.installing) {
                LinearWavyProgressIndicator(modifier = Modifier.fillMaxWidth())
            }
        }
    }
}
