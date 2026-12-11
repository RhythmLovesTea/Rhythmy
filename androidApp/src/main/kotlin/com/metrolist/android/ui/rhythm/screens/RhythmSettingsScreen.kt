package com.metrolist.android.ui.rhythm.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextObfuscationMode
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedSecureTextField
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberSliderState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.metrolist.android.ui.component.AdaptiveModalBottomSheet
import com.metrolist.android.ui.rhythm.components.RhythmAnimatedSwitch
import com.metrolist.android.ui.rhythm.components.RhythmCollapsibleHeaderScreen
import com.metrolist.android.ui.rhythm.components.RhythmHeaderAction
import com.metrolist.android.ui.rhythm.components.RhythmSearchPillBar
import com.metrolist.android.ui.rhythm.components.RhythmSettingsGroup
import com.metrolist.android.ui.rhythm.components.RhythmSettingsItem
import com.metrolist.android.ui.rhythm.components.SettingsBadgePalette
import com.metrolist.android.ui.rhythm.components.SettingsPalettes
import com.metrolist.android.ui.rhythm.components.rhythmGroupRowShape
import com.metrolist.shared.generated.resources.Res
import com.metrolist.shared.generated.resources.brand_github
import com.metrolist.shared.generated.resources.brand_instagram
import com.metrolist.shared.generated.resources.cancel
import com.metrolist.shared.generated.resources.clear
import com.metrolist.shared.generated.resources.credits_creator_name
import com.metrolist.shared.generated.resources.credits_creator_section
import com.metrolist.shared.generated.resources.credits_license_name
import com.metrolist.shared.generated.resources.ok
import com.metrolist.shared.generated.resources.open_github_profile
import com.metrolist.shared.generated.resources.refresh
import com.metrolist.shared.generated.resources.rhythm_settings_no_search_results
import com.metrolist.shared.generated.resources.rhythm_settings_search_hint
import com.metrolist.shared.generated.resources.rhythm_settings_section_title
import com.metrolist.shared.generated.resources.settings
import com.metrolist.shared.generated.resources.settings_hide_secret
import com.metrolist.shared.generated.resources.settings_show_secret
import com.metrolist.shared.ui.equalizer.MetroEqScreen
import com.metrolist.shared.ui.icons.MetrolistIcons
import com.metrolist.shared.ui.navigation.AdaptivePaneDefaults
import com.metrolist.shared.ui.navigation.AdaptivePanes
import com.metrolist.shared.ui.navigation.hasRoomForTwoPanes
import com.metrolist.shared.ui.navigation.rememberHingeSplitState
import com.metrolist.shared.ui.settings.LocalSettingsPageBottomPadding
import com.metrolist.shared.ui.settings.LocalSettingsPageHasTopBar
import com.metrolist.shared.ui.settings.SettingsControl
import com.metrolist.shared.ui.settings.SettingsItemRegistration
import com.metrolist.shared.ui.settings.SettingsPageId
import com.metrolist.shared.ui.settings.SettingsPageRegistration
import com.metrolist.shared.ui.settings.SettingsTone
import com.metrolist.shared.ui.settings.SettingsUiRegistry
import com.metrolist.shared.ui.settings.SharedSettingsHost
import com.metrolist.shared.ui.settings.SharedSettingsScreen
import com.metrolist.shared.ui.settings.rememberMetrolistSettingsRegistry
import com.metrolist.shared.utils.containsNormalized
import com.metrolist.shared.utils.normalizeForSearch
import org.jetbrains.compose.resources.stringResource

private sealed interface RhythmSettingsPane {
    data class Customization(
        val page: RhythmCustomizationPage,
    ) : RhythmSettingsPane

    data class MetrolistPage(
        val pageId: SettingsPageId,
        val highlightItemId: String? = null,
    ) : RhythmSettingsPane
}

/**
 * Rhythm-styled adaptive Settings shell backed by Metrolist's [rememberMetrolistSettingsRegistry] and [SharedSettingsHost].
 */
@Composable
fun RhythmSettingsScreen(
    host: SharedSettingsHost,
    modifier: Modifier = Modifier,
) {
    var settingsRevision by remember { mutableIntStateOf(0) }
    val effectiveHost =
        remember(host) {
            host.copy(availablePages = host.availablePages + SettingsPageId.EQUALIZER)
        }
    val registry = rememberMetrolistSettingsRegistry(effectiveHost, settingsRevision)
    val customSearchIndex = rememberRhythmCustomizationSearchIndex()
    var searchQuery by rememberSaveable { mutableStateOf("") }

    var backStack by remember(host.initialPage) {
        mutableStateOf<List<RhythmSettingsPane>>(
            listOfNotNull(host.initialPage?.let { RhythmSettingsPane.MetrolistPage(it) }),
        )
    }

    val navigateToMetrolistPage: (SettingsPageId, String?) -> Unit = { pageId, highlightId ->
        if (pageId in effectiveHost.externalPages) {
            effectiveHost.onOpenPage(pageId)
        } else {
            val pane = RhythmSettingsPane.MetrolistPage(pageId, highlightId)
            backStack = backStack + pane
            effectiveHost.onPageChanged(pageId)
        }
    }

    val navigateToCustomization: (RhythmCustomizationPage) -> Unit = { page ->
        val pane = RhythmSettingsPane.Customization(page)
        backStack = backStack + pane
        effectiveHost.onPageChanged(null)
    }

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val hingeSplit = rememberHingeSplitState()
        val isTwoPane = !effectiveHost.singlePane && (hasRoomForTwoPanes(maxWidth, maxHeight) || hingeSplit.splitsPanes)

        val defaultDetailPane =
            remember {
                RhythmSettingsPane.Customization(RhythmCustomizationPage.THEME_HOME)
            }
        val activeDetailPane = backStack.lastOrNull() ?: if (isTwoPane) defaultDetailPane else null

        val popBack: () -> Unit = {
            if (isTwoPane) {
                if (backStack.size > 1) {
                    val remaining = backStack.dropLast(1)
                    backStack = remaining
                    val topRegistry = (remaining.lastOrNull() as? RhythmSettingsPane.MetrolistPage)?.pageId
                    effectiveHost.onPageChanged(topRegistry)
                } else {
                    backStack = emptyList()
                    effectiveHost.onClose()
                }
            } else {
                if (backStack.isNotEmpty()) {
                    val remaining = backStack.dropLast(1)
                    backStack = remaining
                    val topRegistry = (remaining.lastOrNull() as? RhythmSettingsPane.MetrolistPage)?.pageId
                    effectiveHost.onPageChanged(topRegistry)
                } else {
                    effectiveHost.onClose()
                }
            }
        }

        val handleBackEnabled = if (isTwoPane) backStack.size > 1 else backStack.isNotEmpty()
        BackHandler(enabled = handleBackEnabled, onBack = popBack)

        Surface(
            modifier = Modifier.fillMaxSize().then(hingeSplit.modifier),
            color = MaterialTheme.colorScheme.background,
        ) {
            if (isTwoPane) {
                AdaptivePanes(
                    firstPane = {
                        SettingsRootPane(
                            title = effectiveHost.title ?: stringResource(Res.string.settings),
                            registry = registry,
                            host = effectiveHost,
                            customSearchIndex = customSearchIndex,
                            searchQuery = searchQuery,
                            onSearchQueryChange = { searchQuery = it },
                            activePane = activeDetailPane,
                            showBackButton = true,
                            onBackClick = effectiveHost.onClose,
                            onOpenCustomization = { page ->
                                backStack = listOf(RhythmSettingsPane.Customization(page))
                                effectiveHost.onPageChanged(null)
                            },
                            onOpenPage = { pageId, highlightId ->
                                if (pageId in effectiveHost.externalPages) {
                                    effectiveHost.onOpenPage(pageId)
                                } else {
                                    backStack = listOf(RhythmSettingsPane.MetrolistPage(pageId, highlightId))
                                    effectiveHost.onPageChanged(pageId)
                                }
                            },
                            bottomContentPadding = effectiveHost.bottomContentPadding,
                        )
                    },
                    secondPane = {
                        activeDetailPane?.let { pane ->
                            SettingsDetailPane(
                                pane = pane,
                                registry = registry,
                                host = effectiveHost,
                                isEmbedded = true,
                                onBackClick = popBack,
                                onNavigate = { dest -> navigateToMetrolistPage(dest, null) },
                                onSettingsChanged = { settingsRevision++ },
                            )
                        }
                    },
                    modifier = Modifier.fillMaxSize(),
                    firstPaneWidth = AdaptivePaneDefaults.FixedPaneWidth,
                )
            } else {
                AnimatedContent(
                    targetState = activeDetailPane,
                    transitionSpec = {
                        val openingDetail = targetState != null && initialState == null
                        if (openingDetail) {
                            (slideInHorizontally { it / 5 } + fadeIn()).togetherWith(fadeOut())
                        } else {
                            fadeIn().togetherWith(slideOutHorizontally { it / 5 } + fadeOut())
                        }
                    },
                    label = "rhythmSettingsPane",
                ) { pane ->
                    if (pane == null) {
                        SettingsRootPane(
                            title = effectiveHost.title ?: stringResource(Res.string.settings),
                            registry = registry,
                            host = effectiveHost,
                            customSearchIndex = customSearchIndex,
                            searchQuery = searchQuery,
                            onSearchQueryChange = { searchQuery = it },
                            activePane = null,
                            showBackButton = true,
                            onBackClick = effectiveHost.onClose,
                            onOpenCustomization = navigateToCustomization,
                            onOpenPage = navigateToMetrolistPage,
                            bottomContentPadding = effectiveHost.bottomContentPadding,
                        )
                    } else {
                        SettingsDetailPane(
                            pane = pane,
                            registry = registry,
                            host = effectiveHost,
                            isEmbedded = false,
                            onBackClick = popBack,
                            onNavigate = { dest -> navigateToMetrolistPage(dest, null) },
                            onSettingsChanged = { settingsRevision++ },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsRootPane(
    title: String,
    registry: SettingsUiRegistry,
    host: SharedSettingsHost,
    customSearchIndex: List<RhythmCustomizationSearchEntry>,
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    activePane: RhythmSettingsPane?,
    showBackButton: Boolean,
    onBackClick: () -> Unit,
    onOpenCustomization: (RhythmCustomizationPage) -> Unit,
    onOpenPage: (SettingsPageId, String?) -> Unit,
    bottomContentPadding: Dp,
) {
    val trimmedQuery = searchQuery.trim().normalizeForSearch()
    val matchingCustom =
        remember(trimmedQuery, customSearchIndex) {
            if (trimmedQuery.isBlank()) {
                emptyList()
            } else {
                customSearchIndex.filter { entry ->
                    entry.title.containsNormalized(trimmedQuery) ||
                        entry.description.containsNormalized(trimmedQuery) ||
                        entry.groupTitle.containsNormalized(trimmedQuery)
                }
            }
        }
    val aboutSearchTerms =
        listOf(
            stringResource(Res.string.credits_creator_section),
            stringResource(Res.string.credits_creator_name),
            stringResource(Res.string.brand_instagram),
            stringResource(Res.string.brand_github),
            stringResource(Res.string.open_github_profile),
            stringResource(Res.string.credits_license_name),
        )
    val matchingRegistryItems =
        remember(trimmedQuery, registry, aboutSearchTerms) {
            if (trimmedQuery.isBlank()) {
                emptyList()
            } else {
                buildList {
                    registry.pages.forEach { page ->
                        val terms = if (page.id == SettingsPageId.ABOUT) aboutSearchTerms else page.searchTerms
                        val pageMatch =
                            page.title.containsNormalized(trimmedQuery) ||
                                page.subtitle?.containsNormalized(trimmedQuery) == true ||
                                terms.any { it.containsNormalized(trimmedQuery) }
                        if (pageMatch) {
                            add(Triple(page, null as SettingsItemRegistration?, page.subtitle ?: page.title))
                        }
                        page.groups.forEach { group ->
                            group.items.forEach { item ->
                                val itemMatch =
                                    item.title.containsNormalized(trimmedQuery) ||
                                        item.description?.containsNormalized(trimmedQuery) == true ||
                                        group.title.containsNormalized(trimmedQuery)
                                if (itemMatch) {
                                    add(Triple(page, item, "${page.title} • ${group.title}"))
                                }
                            }
                        }
                    }
                }.distinctBy { (page, item, _) -> "${page.id}_${item?.id.orEmpty()}" }
            }
        }

    RhythmCollapsibleHeaderScreen(
        title = title,
        showBackButton = showBackButton,
        onBackClick = onBackClick,
        headerContent = {
            RhythmSearchPillBar(
                query = searchQuery,
                onQueryChange = onSearchQueryChange,
                placeholder = stringResource(Res.string.rhythm_settings_search_hint),
                trailingActionIcon = if (searchQuery.isNotEmpty()) MetrolistIcons.Filled.Clear else null,
                trailingActionDescription = if (searchQuery.isNotEmpty()) stringResource(Res.string.clear) else null,
                onTrailingActionClick = { onSearchQueryChange("") },
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
            )
        },
    ) { contentModifier ->
        LazyColumn(
            modifier = contentModifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = bottomContentPadding + 24.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            if (trimmedQuery.isNotBlank()) {
                if (matchingCustom.isEmpty() && matchingRegistryItems.isEmpty()) {
                    item(key = "no_search_results") {
                        Card(
                            modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
                            shape = RoundedCornerShape(24.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                        ) {
                            Column(
                                modifier = Modifier.fillMaxWidth().padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Icon(
                                    imageVector = MetrolistIcons.Outlined.Search,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(32.dp),
                                )
                                Text(
                                    text = stringResource(Res.string.rhythm_settings_no_search_results),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold,
                                )
                            }
                        }
                    }
                } else {
                    if (matchingCustom.isNotEmpty()) {
                        item(key = "search_rhythm") {
                            RhythmSettingsGroup(
                                title = stringResource(Res.string.rhythm_settings_section_title),
                                palette = SettingsPalettes.Purple,
                                items =
                                    matchingCustom.map { hit ->
                                        RhythmSettingsItem(
                                            icon = hit.page.icon,
                                            palette = hit.page.palette,
                                            title = { Text(hit.title) },
                                            description = { Text(hit.description, maxLines = 2, overflow = TextOverflow.Ellipsis) },
                                            trailingContent = {
                                                Icon(MetrolistIcons.Filled.ChevronRight, contentDescription = null)
                                            },
                                            onClick = { onOpenCustomization(hit.page) },
                                        )
                                    },
                            )
                        }
                    }
                    if (matchingRegistryItems.isNotEmpty()) {
                        item(key = "search_metrolist") {
                            RhythmSettingsGroup(
                                items =
                                    matchingRegistryItems.map { (page, item, contextLabel) ->
                                        val palette = toneToPalette(page.tone)
                                        RhythmSettingsItem(
                                            icon = page.icon,
                                            palette = palette,
                                            title = { Text(item?.title ?: page.title) },
                                            description = {
                                                Text(
                                                    item?.description ?: contextLabel,
                                                    maxLines = 2,
                                                    overflow = TextOverflow.Ellipsis,
                                                )
                                            },
                                            trailingContent = {
                                                Icon(MetrolistIcons.Filled.ChevronRight, contentDescription = null)
                                            },
                                            onClick = { onOpenPage(page.id, item?.id) },
                                        )
                                    },
                            )
                        }
                    }
                }
            } else {
                item(key = "rhythm_customization_group") {
                    RhythmSettingsGroup(
                        title = stringResource(Res.string.rhythm_settings_section_title),
                        palette = SettingsPalettes.Purple,
                        items =
                            RhythmCustomizationPage.entries.map { customPage ->
                                val isHighlighted =
                                    activePane is RhythmSettingsPane.Customization && activePane.page == customPage
                                RhythmSettingsItem(
                                    icon = customPage.icon,
                                    palette = customPage.palette,
                                    isHighlighted = isHighlighted,
                                    title = { Text(stringResource(customPage.titleRes)) },
                                    description = {
                                        Text(
                                            stringResource(customPage.descriptionRes),
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    },
                                    trailingContent = {
                                        Icon(MetrolistIcons.Filled.ChevronRight, contentDescription = null)
                                    },
                                    onClick = { onOpenCustomization(customPage) },
                                )
                            },
                    )
                }

                registry.rootGroups.forEachIndexed { groupIdx, rootGroup ->
                    val groupPages = rootGroup.pages.mapNotNull { registry[it] }
                    if (groupPages.isNotEmpty()) {
                        item(key = "root_group_$groupIdx") {
                            RhythmSettingsGroup(
                                title = rootGroup.title,
                                items =
                                    groupPages.map { page ->
                                        val customIconSlot = host.customPageIcons[page.id]
                                        val palette = toneToPalette(page.tone)
                                        val subtitle = page.subtitle
                                        val isHighlighted =
                                            activePane is RhythmSettingsPane.MetrolistPage && activePane.pageId == page.id
                                        RhythmSettingsItem(
                                            icon = if (customIconSlot == null) page.icon else null,
                                            palette = palette,
                                            isHighlighted = isHighlighted,
                                            leadingContent =
                                                if (customIconSlot != null) {
                                                    @Composable {
                                                        Box(
                                                            modifier =
                                                                Modifier
                                                                    .size(40.dp)
                                                                    .clip(RoundedCornerShape(14.dp))
                                                                    .background(palette.container),
                                                            contentAlignment = Alignment.Center,
                                                        ) {
                                                            customIconSlot(palette.tint)
                                                        }
                                                    }
                                                } else {
                                                    null
                                                },
                                            title = { Text(page.title) },
                                            description =
                                                if (subtitle != null) {
                                                    @Composable {
                                                        Text(
                                                            text = subtitle,
                                                            maxLines = 2,
                                                            overflow = TextOverflow.Ellipsis,
                                                        )
                                                    }
                                                } else {
                                                    null
                                                },
                                            trailingContent = {
                                                Icon(MetrolistIcons.Filled.ChevronRight, contentDescription = null)
                                            },
                                            onClick = { onOpenPage(page.id, null) },
                                        )
                                    },
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsDetailPane(
    pane: RhythmSettingsPane,
    registry: SettingsUiRegistry,
    host: SharedSettingsHost,
    isEmbedded: Boolean,
    onBackClick: () -> Unit,
    onNavigate: (SettingsPageId) -> Unit,
    onSettingsChanged: () -> Unit,
) {
    when (pane) {
        is RhythmSettingsPane.Customization -> {
            when (pane.page) {
                RhythmCustomizationPage.THEME_HOME -> {
                    RhythmThemeHomeSettingsScreen(
                        onBackClick = onBackClick,
                        isEmbedded = isEmbedded,
                        bottomContentPadding = host.bottomContentPadding,
                        onSettingsChanged = onSettingsChanged,
                    )
                }

                RhythmCustomizationPage.EXPRESSIVE_SHAPES -> {
                    RhythmExpressiveShapesSettingsScreen(
                        onBackClick = onBackClick,
                        isEmbedded = isEmbedded,
                        bottomContentPadding = host.bottomContentPadding,
                        onSettingsChanged = onSettingsChanged,
                    )
                }

                RhythmCustomizationPage.PLAYER_STYLE -> {
                    RhythmPlayerStyleSettingsScreen(
                        onBackClick = onBackClick,
                        isEmbedded = isEmbedded,
                        bottomContentPadding = host.bottomContentPadding,
                        onSettingsChanged = onSettingsChanged,
                    )
                }
            }
        }

        is RhythmSettingsPane.MetrolistPage -> {
            when (pane.pageId) {
                SettingsPageId.EQUALIZER -> {
                    RhythmCollapsibleHeaderScreen(
                        title = registry[SettingsPageId.EQUALIZER]?.title ?: "",
                        showBackButton = !isEmbedded,
                        onBackClick = onBackClick,
                    ) { contentModifier ->
                        Box(contentModifier.fillMaxSize().padding(bottom = host.bottomContentPadding)) {
                            MetroEqScreen(
                                rememberProfilePicker = host.rememberMetroEqProfilePicker,
                                isAudioProcessingAvailable = host.isAudioProcessingAvailable,
                            )
                        }
                    }
                }

                SettingsPageId.LYRICS_AI_SETUP -> {
                    SharedSettingsScreen(
                        host =
                            host.copy(
                                initialPage = SettingsPageId.LYRICS_AI_SETUP,
                                singlePane = true,
                                onClose = onBackClick,
                            ),
                        modifier = Modifier.fillMaxSize(),
                    )
                }

                else -> {
                    val page = registry[pane.pageId]
                    if (page == null || page.custom) {
                        val customTitle = page?.title.orEmpty()
                        val actions =
                            if (pane.pageId in host.refreshablePages) {
                                listOf(
                                    RhythmHeaderAction(
                                        icon = MetrolistIcons.Outlined.Refresh,
                                        contentDescription = stringResource(Res.string.refresh),
                                        onClick = { host.onPageRefresh(pane.pageId) },
                                    ),
                                )
                            } else {
                                emptyList()
                            }
                        RhythmCollapsibleHeaderScreen(
                            title = customTitle,
                            showBackButton = !isEmbedded,
                            onBackClick = onBackClick,
                            headerActions = actions,
                        ) { contentModifier ->
                            Box(contentModifier.fillMaxSize()) {
                                CompositionLocalProvider(
                                    LocalSettingsPageBottomPadding provides host.bottomContentPadding,
                                    LocalSettingsPageHasTopBar provides true,
                                ) {
                                    host.pageContent(pane.pageId, onBackClick, onNavigate)
                                }
                            }
                        }
                    } else {
                        MetrolistRegistryPageContent(
                            page = page,
                            host = host,
                            highlightItemId = pane.highlightItemId,
                            isEmbedded = isEmbedded,
                            onBackClick = onBackClick,
                            onNavigate = onNavigate,
                            onSettingsChanged = onSettingsChanged,
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun MetrolistRegistryPageContent(
    page: SettingsPageRegistration,
    host: SharedSettingsHost,
    highlightItemId: String?,
    isEmbedded: Boolean,
    onBackClick: () -> Unit,
    onNavigate: (SettingsPageId) -> Unit,
    onSettingsChanged: () -> Unit,
) {
    var choiceItem by remember { mutableStateOf<SettingsItemRegistration?>(null) }
    var sliderItem by remember { mutableStateOf<SettingsItemRegistration?>(null) }
    var textItem by remember { mutableStateOf<SettingsItemRegistration?>(null) }
    var confirmItem by remember { mutableStateOf<SettingsItemRegistration?>(null) }

    val actions =
        if (page.id in host.refreshablePages) {
            listOf(
                RhythmHeaderAction(
                    icon = MetrolistIcons.Outlined.Refresh,
                    contentDescription = stringResource(Res.string.refresh),
                    onClick = { host.onPageRefresh(page.id) },
                ),
            )
        } else {
            emptyList()
        }

    RhythmCollapsibleHeaderScreen(
        title = page.title,
        showBackButton = !isEmbedded,
        onBackClick = onBackClick,
        headerActions = actions,
    ) { contentModifier ->
        BoxWithConstraints(contentModifier.fillMaxSize()) {
            val previewHeight = minOf(300.dp, maxHeight * 0.4f)
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = host.bottomContentPadding + 24.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                if (page.id == SettingsPageId.LYRICS) {
                    item(key = "lyrics_preview") {
                        host.lyricsPreview(Modifier.fillMaxWidth().padding(bottom = 4.dp).height(previewHeight))
                    }
                }

                page.groups.forEach { group ->
                    item(key = "group_${group.id}") {
                        val groupPalette = toneToPalette(page.tone)
                        val customOnly = group.items.all { it.control == SettingsControl.CUSTOM }
                        if (customOnly) {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                if (group.title.isNotBlank()) {
                                    Text(
                                        text = group.title,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.padding(top = 12.dp, bottom = 4.dp),
                                    )
                                }
                                group.items.forEach { regItem ->
                                    Card(
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(24.dp),
                                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                                        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                                    ) {
                                        Box(Modifier.fillMaxWidth().padding(14.dp)) {
                                            regItem.customContent?.invoke(onSettingsChanged)
                                        }
                                    }
                                }
                                group.footer?.let { footerText ->
                                    Text(
                                        text = footerText,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(horizontal = 4.dp),
                                    )
                                }
                            }
                        } else {
                            val mappedItems =
                                group.items.map { regItem ->
                                    val itemEnabled = group.enabled && regItem.enabled
                                    val isHighlighted = regItem.id == highlightItemId
                                    when (regItem.control) {
                                        SettingsControl.SWITCH,
                                        SettingsControl.MAIN_SWITCH,
                                        -> {
                                            val isChecked = regItem.checked == true
                                            RhythmSettingsItem(
                                                enabled = itemEnabled,
                                                palette = groupPalette,
                                                isHighlighted = isHighlighted,
                                                title = { Text(regItem.title) },
                                                description = buildItemDescription(regItem),
                                                trailingContent = {
                                                    RhythmAnimatedSwitch(
                                                        checked = isChecked,
                                                        enabled = itemEnabled,
                                                        onCheckedChange = { checked ->
                                                            regItem.onCheckedChange?.invoke(checked)
                                                            onSettingsChanged()
                                                        },
                                                    )
                                                },
                                                onClick = {
                                                    regItem.onCheckedChange?.invoke(!isChecked)
                                                    onSettingsChanged()
                                                },
                                            )
                                        }

                                        SettingsControl.CHOICE -> {
                                            RhythmSettingsItem(
                                                enabled = itemEnabled,
                                                palette = groupPalette,
                                                isHighlighted = isHighlighted,
                                                title = { Text(regItem.title) },
                                                description = buildItemDescription(regItem, fallbackLabel = regItem.valueLabel),
                                                trailingContent = {
                                                    Icon(MetrolistIcons.Filled.ChevronRight, contentDescription = null)
                                                },
                                                onClick = { choiceItem = regItem },
                                            )
                                        }

                                        SettingsControl.SLIDER -> {
                                            RhythmSettingsItem(
                                                enabled = itemEnabled,
                                                palette = groupPalette,
                                                isHighlighted = isHighlighted,
                                                title = { Text(regItem.title) },
                                                description = buildItemDescription(regItem, fallbackLabel = regItem.valueLabel),
                                                trailingContent = {
                                                    regItem.valueLabel?.let { valueText ->
                                                        Text(
                                                            text = valueText,
                                                            style = MaterialTheme.typography.labelLarge,
                                                            color = MaterialTheme.colorScheme.primary,
                                                        )
                                                    }
                                                },
                                                onClick = { sliderItem = regItem },
                                            )
                                        }

                                        SettingsControl.TEXT -> {
                                            RhythmSettingsItem(
                                                enabled = itemEnabled,
                                                palette = groupPalette,
                                                isHighlighted = isHighlighted,
                                                title = { Text(regItem.title) },
                                                description = buildItemDescription(regItem, fallbackLabel = regItem.valueLabel),
                                                trailingContent = {
                                                    Icon(MetrolistIcons.Outlined.Edit, contentDescription = null)
                                                },
                                                onClick = { textItem = regItem },
                                            )
                                        }

                                        SettingsControl.NAVIGATION -> {
                                            RhythmSettingsItem(
                                                enabled = itemEnabled,
                                                palette = groupPalette,
                                                isHighlighted = isHighlighted,
                                                title = { Text(regItem.title) },
                                                description = buildItemDescription(regItem, fallbackLabel = regItem.valueLabel),
                                                trailingContent = {
                                                    Icon(MetrolistIcons.Filled.ChevronRight, contentDescription = null)
                                                },
                                                onClick = {
                                                    val destination = regItem.destination
                                                    if (destination != null) {
                                                        onNavigate(destination)
                                                    } else {
                                                        regItem.onClick?.invoke()
                                                    }
                                                },
                                            )
                                        }

                                        SettingsControl.ACTION -> {
                                            RhythmSettingsItem(
                                                enabled = itemEnabled,
                                                palette = groupPalette,
                                                isHighlighted = isHighlighted,
                                                title = { Text(regItem.title) },
                                                description = buildItemDescription(regItem, fallbackLabel = regItem.valueLabel),
                                                trailingContent =
                                                    regItem.valueLabel?.let { labelText ->
                                                        {
                                                            Text(
                                                                text = labelText,
                                                                style = MaterialTheme.typography.labelMedium,
                                                                color = MaterialTheme.colorScheme.primary,
                                                            )
                                                        }
                                                    },
                                                onClick = {
                                                    if (regItem.confirmationMessage != null) {
                                                        confirmItem = regItem
                                                    } else {
                                                        regItem.onClick?.invoke()
                                                        onSettingsChanged()
                                                    }
                                                },
                                            )
                                        }

                                        SettingsControl.CUSTOM -> {
                                            RhythmSettingsItem(
                                                enabled = itemEnabled,
                                                palette = groupPalette,
                                                isHighlighted = isHighlighted,
                                                title = {
                                                    if (regItem.customContent != null) {
                                                        regItem.customContent!!.invoke(onSettingsChanged)
                                                    } else {
                                                        Text(regItem.title)
                                                    }
                                                },
                                            )
                                        }
                                    }
                                }

                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                RhythmSettingsGroup(
                                    title = group.title.takeIf { it.isNotBlank() },
                                    palette = groupPalette,
                                    items = mappedItems,
                                )
                                group.footer?.let { footerText ->
                                    Text(
                                        text = footerText,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(horizontal = 4.dp),
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    choiceItem?.let { item ->
        AdaptiveModalBottomSheet(onDismissRequest = { choiceItem = null }) {
            Column(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                        .padding(bottom = 24.dp)
                        .navigationBarsPadding(),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                )
                LazyColumn(
                    modifier = Modifier.fillMaxWidth().heightIn(max = 440.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    val choices = item.choices
                    items(choices.size, key = { choices[it].id }) { index ->
                        val choice = choices[index]
                        val selected = choice.id == item.selectedChoiceId
                        Surface(
                            modifier =
                                Modifier
                                    .fillMaxWidth()
                                    .clip(rhythmGroupRowShape(index, choices.size))
                                    .clickable {
                                        item.onChoiceSelected?.invoke(choice.id)
                                        onSettingsChanged()
                                        choiceItem = null
                                    },
                            color =
                                if (selected) {
                                    MaterialTheme.colorScheme.primaryContainer
                                } else {
                                    MaterialTheme.colorScheme.surfaceContainerHigh
                                },
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                choice.preview?.invoke()
                                Text(
                                    text = choice.label,
                                    style = MaterialTheme.typography.bodyLarge,
                                    modifier = Modifier.weight(1f),
                                )
                                if (selected) {
                                    Icon(
                                        imageVector = MetrolistIcons.Filled.Check,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    sliderItem?.let { item ->
        val range = item.sliderRange ?: 0f..1f
        var sliderValue by remember(item.id) {
            mutableFloatStateOf((item.sliderValue ?: range.start).coerceIn(range.start, range.endInclusive))
        }
        AlertDialog(
            onDismissRequest = { sliderItem = null },
            title = { Text(item.title) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    item.sliderPreview?.invoke(sliderValue)
                    val formattedValue = item.sliderValueFormatter?.invoke(sliderValue)
                    if (formattedValue != null) {
                        Text(
                            text = formattedValue,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                    val dialogSliderState =
                        rememberSliderState(
                            value = sliderValue.coerceIn(range),
                            trackRange = range,
                            steps = item.sliderSteps,
                        )
                    dialogSliderState.shouldAutoSnap = false
                    dialogSliderState.value = sliderValue.coerceIn(range)
                    Slider(
                        state = dialogSliderState,
                        onValueChange = {
                            dialogSliderState.value = it
                            sliderValue = it
                        },
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        item.onSliderChanged?.invoke(sliderValue)
                        onSettingsChanged()
                        sliderItem = null
                    },
                ) {
                    Text(stringResource(Res.string.ok))
                }
            },
            dismissButton = {
                TextButton(onClick = { sliderItem = null }) {
                    Text(stringResource(Res.string.cancel))
                }
            },
        )
    }

    textItem?.let { item ->
        val textFieldState = rememberTextFieldState(item.textValue.orEmpty())
        var secretVisible by remember(item.id) { mutableStateOf(false) }
        AlertDialog(
            onDismissRequest = { textItem = null },
            title = { Text(item.title) },
            text = {
                if (item.secret) {
                    OutlinedSecureTextField(
                        state = textFieldState,
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = item.textPlaceholder?.let { placeholder -> ({ Text(placeholder) }) },
                        textObfuscationMode =
                            if (secretVisible) TextObfuscationMode.Visible else TextObfuscationMode.Hidden,
                        trailingIcon = {
                            IconButton(
                                onClick = { secretVisible = !secretVisible },
                                shapes = IconButtonDefaults.shapes(),
                            ) {
                                Icon(
                                    imageVector =
                                        if (secretVisible) {
                                            MetrolistIcons.Filled.VisibilityOff
                                        } else {
                                            MetrolistIcons.Filled.Visibility
                                        },
                                    contentDescription =
                                        stringResource(
                                            if (secretVisible) {
                                                Res.string.settings_hide_secret
                                            } else {
                                                Res.string.settings_show_secret
                                            },
                                        ),
                                )
                            }
                        },
                    )
                } else {
                    OutlinedTextField(
                        state = textFieldState,
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = item.textPlaceholder?.let { placeholder -> ({ Text(placeholder) }) },
                        lineLimits =
                            if (item.multiline) {
                                TextFieldLineLimits.MultiLine(maxHeightInLines = 5)
                            } else {
                                TextFieldLineLimits.SingleLine
                            },
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        item.onTextChanged?.invoke(textFieldState.text.toString())
                        onSettingsChanged()
                        textItem = null
                    },
                ) {
                    Text(stringResource(Res.string.ok))
                }
            },
            dismissButton = {
                TextButton(onClick = { textItem = null }) {
                    Text(stringResource(Res.string.cancel))
                }
            },
        )
    }

    confirmItem?.let { item ->
        AlertDialog(
            onDismissRequest = { confirmItem = null },
            title = { Text(item.title) },
            text = { Text(item.confirmationMessage.orEmpty()) },
            confirmButton = {
                TextButton(
                    onClick = {
                        item.onClick?.invoke()
                        onSettingsChanged()
                        confirmItem = null
                    },
                ) {
                    Text(stringResource(Res.string.ok))
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmItem = null }) {
                    Text(stringResource(Res.string.cancel))
                }
            },
        )
    }
}

private fun buildItemDescription(
    item: SettingsItemRegistration,
    fallbackLabel: String? = null,
): (@Composable () -> Unit)? {
    val annotated = item.annotatedDescription
    val plain = item.description ?: fallbackLabel
    return when {
        annotated != null -> ({ Text(text = annotated) })
        !plain.isNullOrBlank() -> ({ Text(text = plain) })
        else -> null
    }
}

private fun toneToPalette(tone: SettingsTone): SettingsBadgePalette =
    when (tone) {
        SettingsTone.BLUE -> SettingsPalettes.SkyBlue
        SettingsTone.CYAN -> SettingsPalettes.Cyan
        SettingsTone.GREEN -> SettingsPalettes.Emerald
        SettingsTone.GOLD -> SettingsPalettes.Amber
        SettingsTone.ORANGE -> SettingsPalettes.Orange
        SettingsTone.PURPLE -> SettingsPalettes.Purple
        SettingsTone.ROSE -> SettingsPalettes.Rose
        SettingsTone.NEUTRAL -> SettingsPalettes.Slate
    }
