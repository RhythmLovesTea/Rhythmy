/**
 * Metrolist Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

package com.metrolist.android.ui.screens

import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.ui.unit.Dp
import com.metrolist.android.ui.rhythm.screens.RhythmHomeScreen
import com.metrolist.android.viewmodels.HomeViewModel
import com.metrolist.shared.settings.LibraryFilterType
import com.metrolist.shared.ui.screens.HomeShelf
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import org.koin.androidx.compose.koinViewModel

@Composable
fun HomeScreen(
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
    floatingActionsBottomInset: State<Dp>,
    scrollToTopEvents: Flow<Long> = emptyFlow(),
    viewModel: HomeViewModel = koinViewModel<HomeViewModel>(),
) {
    RhythmHomeScreen(
        floatingActionsBottomInset = floatingActionsBottomInset,
        onNavigateToAlbum = onNavigateToAlbum,
        onNavigateToArtist = onNavigateToArtist,
        onNavigateToPlaylist = onNavigateToPlaylist,
        onNavigateToPodcast = onNavigateToPodcast,
        onNavigateToRecognition = onNavigateToRecognition,
        onNavigateToWrapped = onNavigateToWrapped,
        onNavigateToBrowse = onNavigateToBrowse,
        onNavigateToVideoBrowse = onNavigateToVideoBrowse,
        onNavigateToHomeSection = onNavigateToHomeSection,
        onNavigateToLibrary = onNavigateToLibrary,
        scrollToTopEvents = scrollToTopEvents,
        viewModel = viewModel,
    )
}
