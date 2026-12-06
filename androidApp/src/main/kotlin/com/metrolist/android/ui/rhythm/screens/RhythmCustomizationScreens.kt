package com.metrolist.android.ui.rhythm.screens

import android.os.Build
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberSliderState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.metrolist.android.LocalMiniPlayerBottomInset
import com.metrolist.android.ui.component.AdaptiveModalBottomSheet
import com.metrolist.android.ui.rhythm.components.M3Thumb
import com.metrolist.android.ui.rhythm.components.ProgressStyle
import com.metrolist.android.ui.rhythm.components.RhythmAnimatedSwitch
import com.metrolist.android.ui.rhythm.components.RhythmButtonSize
import com.metrolist.android.ui.rhythm.components.RhythmCollapsibleHeaderScreen
import com.metrolist.android.ui.rhythm.components.RhythmSettingsGroup
import com.metrolist.android.ui.rhythm.components.RhythmSettingsItem
import com.metrolist.android.ui.rhythm.components.RhythmToggleButtonGroup
import com.metrolist.android.ui.rhythm.components.RhythmToggleOption
import com.metrolist.android.ui.rhythm.components.SettingsBadgePalette
import com.metrolist.android.ui.rhythm.components.SettingsPalettes
import com.metrolist.android.ui.rhythm.components.StyledProgressBar
import com.metrolist.android.ui.rhythm.components.ThumbStyle
import com.metrolist.android.ui.rhythm.components.rhythmGroupRowShape
import com.metrolist.android.ui.rhythm.theme.ExpressiveMaterialShape
import com.metrolist.android.ui.rhythm.theme.ExpressiveShapeTarget
import com.metrolist.android.ui.rhythm.theme.RhythmExpressiveShapeProvider
import com.metrolist.android.ui.rhythm.theme.RhythmShapeCategory
import com.metrolist.android.ui.rhythm.theme.RhythmShapePreset
import com.metrolist.android.ui.rhythm.theme.getRhythmPresetColorSchemeOptions
import com.metrolist.android.ui.rhythm.theme.rememberRhythmExpressiveShape
import com.metrolist.shared.generated.resources.Res
import com.metrolist.shared.generated.resources.home
import com.metrolist.shared.generated.resources.material_you
import com.metrolist.shared.generated.resources.material_you_description
import com.metrolist.shared.generated.resources.rhythm_agsl_fluid_desc
import com.metrolist.shared.generated.resources.rhythm_agsl_fluid_title
import com.metrolist.shared.generated.resources.rhythm_agsl_requires_api33
import com.metrolist.shared.generated.resources.rhythm_ambient_backdrop_desc
import com.metrolist.shared.generated.resources.rhythm_ambient_backdrop_title
import com.metrolist.shared.generated.resources.rhythm_ambient_intensity_title
import com.metrolist.shared.generated.resources.rhythm_ambient_zoom_desc
import com.metrolist.shared.generated.resources.rhythm_ambient_zoom_title
import com.metrolist.shared.generated.resources.rhythm_backdrop_section
import com.metrolist.shared.generated.resources.rhythm_expressive_colors_desc
import com.metrolist.shared.generated.resources.rhythm_expressive_colors_title
import com.metrolist.shared.generated.resources.rhythm_floating_nav_desc
import com.metrolist.shared.generated.resources.rhythm_floating_nav_title
import com.metrolist.shared.generated.resources.rhythm_force_bottom_nav_desc
import com.metrolist.shared.generated.resources.rhythm_force_bottom_nav_title
import com.metrolist.shared.generated.resources.rhythm_geom_font_desc
import com.metrolist.shared.generated.resources.rhythm_geom_font_title
import com.metrolist.shared.generated.resources.rhythm_home_discover_desc
import com.metrolist.shared.generated.resources.rhythm_home_discover_title
import com.metrolist.shared.generated.resources.rhythm_home_greeting_desc
import com.metrolist.shared.generated.resources.rhythm_home_greeting_title
import com.metrolist.shared.generated.resources.rhythm_intensity_medium
import com.metrolist.shared.generated.resources.rhythm_intensity_standard
import com.metrolist.shared.generated.resources.rhythm_intensity_vivid
import com.metrolist.shared.generated.resources.rhythm_mini_cookie_art_desc
import com.metrolist.shared.generated.resources.rhythm_mini_cookie_art_title
import com.metrolist.shared.generated.resources.rhythm_mini_player_style_expressive
import com.metrolist.shared.generated.resources.rhythm_mini_player_style_modern
import com.metrolist.shared.generated.resources.rhythm_mini_player_style_title
import com.metrolist.shared.generated.resources.rhythm_mini_player_style_vintage
import com.metrolist.shared.generated.resources.rhythm_mini_progress_style_title
import com.metrolist.shared.generated.resources.rhythm_mini_shape_motion_desc
import com.metrolist.shared.generated.resources.rhythm_mini_shape_motion_title
import com.metrolist.shared.generated.resources.rhythm_morphing_play_desc
import com.metrolist.shared.generated.resources.rhythm_morphing_play_title
import com.metrolist.shared.generated.resources.rhythm_navigation_section
import com.metrolist.shared.generated.resources.rhythm_player_mode_section
import com.metrolist.shared.generated.resources.rhythm_player_style_classic
import com.metrolist.shared.generated.resources.rhythm_player_style_modern
import com.metrolist.shared.generated.resources.rhythm_player_style_title
import com.metrolist.shared.generated.resources.rhythm_player_style_vintage
import com.metrolist.shared.generated.resources.rhythm_progress_dots
import com.metrolist.shared.generated.resources.rhythm_progress_gradient
import com.metrolist.shared.generated.resources.rhythm_progress_normal
import com.metrolist.shared.generated.resources.rhythm_progress_rounded
import com.metrolist.shared.generated.resources.rhythm_progress_section
import com.metrolist.shared.generated.resources.rhythm_progress_segmented
import com.metrolist.shared.generated.resources.rhythm_progress_style_title
import com.metrolist.shared.generated.resources.rhythm_progress_thick
import com.metrolist.shared.generated.resources.rhythm_progress_thin
import com.metrolist.shared.generated.resources.rhythm_progress_thumb_rotate_desc
import com.metrolist.shared.generated.resources.rhythm_progress_thumb_rotate_title
import com.metrolist.shared.generated.resources.rhythm_progress_thumb_title
import com.metrolist.shared.generated.resources.rhythm_progress_wavy
import com.metrolist.shared.generated.resources.rhythm_settings_player_style_desc
import com.metrolist.shared.generated.resources.rhythm_settings_player_style_title
import com.metrolist.shared.generated.resources.rhythm_settings_shapes_desc
import com.metrolist.shared.generated.resources.rhythm_settings_shapes_title
import com.metrolist.shared.generated.resources.rhythm_settings_theme_home_desc
import com.metrolist.shared.generated.resources.rhythm_settings_theme_home_title
import com.metrolist.shared.generated.resources.rhythm_shape_boom
import com.metrolist.shared.generated.resources.rhythm_shape_burst
import com.metrolist.shared.generated.resources.rhythm_shape_circle
import com.metrolist.shared.generated.resources.rhythm_shape_clam_shell
import com.metrolist.shared.generated.resources.rhythm_shape_clover_4_leaf
import com.metrolist.shared.generated.resources.rhythm_shape_clover_8_leaf
import com.metrolist.shared.generated.resources.rhythm_shape_cookie_12
import com.metrolist.shared.generated.resources.rhythm_shape_cookie_6
import com.metrolist.shared.generated.resources.rhythm_shape_diamond
import com.metrolist.shared.generated.resources.rhythm_shape_flower
import com.metrolist.shared.generated.resources.rhythm_shape_gem
import com.metrolist.shared.generated.resources.rhythm_shape_heart
import com.metrolist.shared.generated.resources.rhythm_shape_pentagon
import com.metrolist.shared.generated.resources.rhythm_shape_pill
import com.metrolist.shared.generated.resources.rhythm_shape_preset_default_title
import com.metrolist.shared.generated.resources.rhythm_shape_puffy
import com.metrolist.shared.generated.resources.rhythm_shape_puffy_diamond
import com.metrolist.shared.generated.resources.rhythm_shape_soft_burst
import com.metrolist.shared.generated.resources.rhythm_shape_square
import com.metrolist.shared.generated.resources.rhythm_shape_sunny
import com.metrolist.shared.generated.resources.rhythm_shape_triangle
import com.metrolist.shared.generated.resources.rhythm_shapes_corner_desc
import com.metrolist.shared.generated.resources.rhythm_shapes_corner_title
import com.metrolist.shared.generated.resources.rhythm_shapes_master_desc
import com.metrolist.shared.generated.resources.rhythm_shapes_master_title
import com.metrolist.shared.generated.resources.rhythm_shapes_picker_title
import com.metrolist.shared.generated.resources.rhythm_shapes_presets_title
import com.metrolist.shared.generated.resources.rhythm_shapes_targets_section
import com.metrolist.shared.generated.resources.rhythm_slim_nav_desc
import com.metrolist.shared.generated.resources.rhythm_slim_nav_title
import com.metrolist.shared.generated.resources.rhythm_theme_intensity_title
import com.metrolist.shared.generated.resources.rhythm_theme_presets_section
import com.metrolist.shared.generated.resources.rhythm_theme_section
import com.metrolist.shared.generated.resources.rhythm_theme_system_default
import com.metrolist.shared.generated.resources.rhythm_theme_system_default_desc
import com.metrolist.shared.generated.resources.rhythm_thumb_none
import com.metrolist.shared.generated.resources.rhythm_typography_section
import com.metrolist.shared.settings.MiniPlayerType
import com.metrolist.shared.settings.PlayerType
import com.metrolist.shared.settings.Settings
import com.metrolist.shared.ui.haptics.rememberMetrolistHaptics
import com.metrolist.shared.ui.icons.MetrolistIcons
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import kotlin.math.roundToInt

/**
 * Top-level Rhythm customization destination pages surfaced directly inside Settings.
 */
enum class RhythmCustomizationPage(
    val titleRes: StringResource,
    val descriptionRes: StringResource,
    val icon: ImageVector,
    val palette: SettingsBadgePalette,
) {
    THEME_HOME(
        titleRes = Res.string.rhythm_settings_theme_home_title,
        descriptionRes = Res.string.rhythm_settings_theme_home_desc,
        icon = MetrolistIcons.Outlined.Palette,
        palette = SettingsPalettes.Purple,
    ),
    EXPRESSIVE_SHAPES(
        titleRes = Res.string.rhythm_settings_shapes_title,
        descriptionRes = Res.string.rhythm_settings_shapes_desc,
        icon = MetrolistIcons.Outlined.GridView,
        palette = SettingsPalettes.Coral,
    ),
    PLAYER_STYLE(
        titleRes = Res.string.rhythm_settings_player_style_title,
        descriptionRes = Res.string.rhythm_settings_player_style_desc,
        icon = MetrolistIcons.Outlined.MusicNote,
        palette = SettingsPalettes.SkyBlue,
    ),
}

data class RhythmCustomizationSearchEntry(
    val id: String,
    val page: RhythmCustomizationPage,
    val title: String,
    val description: String,
    val groupTitle: String,
)

@Composable
fun rememberRhythmCustomizationSearchIndex(): List<RhythmCustomizationSearchEntry> {
    val entries =
        listOf(
            RhythmCustomizationSearchEntry(
                id = "rhythm_color_preset",
                page = RhythmCustomizationPage.THEME_HOME,
                title = stringResource(Res.string.rhythm_theme_presets_section),
                description = stringResource(Res.string.rhythm_theme_system_default_desc),
                groupTitle = stringResource(RhythmCustomizationPage.THEME_HOME.titleRes),
            ),
            RhythmCustomizationSearchEntry(
                id = "rhythm_material_you",
                page = RhythmCustomizationPage.THEME_HOME,
                title = stringResource(Res.string.material_you),
                description = stringResource(Res.string.material_you_description),
                groupTitle = stringResource(RhythmCustomizationPage.THEME_HOME.titleRes),
            ),
            RhythmCustomizationSearchEntry(
                id = "rhythm_expressive_colors",
                page = RhythmCustomizationPage.THEME_HOME,
                title = stringResource(Res.string.rhythm_expressive_colors_title),
                description = stringResource(Res.string.rhythm_expressive_colors_desc),
                groupTitle = stringResource(RhythmCustomizationPage.THEME_HOME.titleRes),
            ),
            RhythmCustomizationSearchEntry(
                id = "rhythm_theme_intensity",
                page = RhythmCustomizationPage.THEME_HOME,
                title = stringResource(Res.string.rhythm_theme_intensity_title),
                description = stringResource(Res.string.rhythm_intensity_vivid),
                groupTitle = stringResource(RhythmCustomizationPage.THEME_HOME.titleRes),
            ),
            RhythmCustomizationSearchEntry(
                id = "rhythm_geom_font",
                page = RhythmCustomizationPage.THEME_HOME,
                title = stringResource(Res.string.rhythm_geom_font_title),
                description = stringResource(Res.string.rhythm_geom_font_desc),
                groupTitle = stringResource(RhythmCustomizationPage.THEME_HOME.titleRes),
            ),
            RhythmCustomizationSearchEntry(
                id = "rhythm_corner_shapes",
                page = RhythmCustomizationPage.THEME_HOME,
                title = stringResource(Res.string.rhythm_shapes_corner_title),
                description = stringResource(Res.string.rhythm_shapes_corner_desc),
                groupTitle = stringResource(RhythmCustomizationPage.THEME_HOME.titleRes),
            ),
            RhythmCustomizationSearchEntry(
                id = "rhythm_floating_nav",
                page = RhythmCustomizationPage.THEME_HOME,
                title = stringResource(Res.string.rhythm_floating_nav_title),
                description = stringResource(Res.string.rhythm_floating_nav_desc),
                groupTitle = stringResource(RhythmCustomizationPage.THEME_HOME.titleRes),
            ),
            RhythmCustomizationSearchEntry(
                id = "rhythm_slim_nav",
                page = RhythmCustomizationPage.THEME_HOME,
                title = stringResource(Res.string.rhythm_slim_nav_title),
                description = stringResource(Res.string.rhythm_slim_nav_desc),
                groupTitle = stringResource(RhythmCustomizationPage.THEME_HOME.titleRes),
            ),
            RhythmCustomizationSearchEntry(
                id = "rhythm_force_bottom_nav",
                page = RhythmCustomizationPage.THEME_HOME,
                title = stringResource(Res.string.rhythm_force_bottom_nav_title),
                description = stringResource(Res.string.rhythm_force_bottom_nav_desc),
                groupTitle = stringResource(RhythmCustomizationPage.THEME_HOME.titleRes),
            ),
            RhythmCustomizationSearchEntry(
                id = "rhythm_home_greeting",
                page = RhythmCustomizationPage.THEME_HOME,
                title = stringResource(Res.string.rhythm_home_greeting_title),
                description = stringResource(Res.string.rhythm_home_greeting_desc),
                groupTitle = stringResource(RhythmCustomizationPage.THEME_HOME.titleRes),
            ),
            RhythmCustomizationSearchEntry(
                id = "rhythm_home_discover",
                page = RhythmCustomizationPage.THEME_HOME,
                title = stringResource(Res.string.rhythm_home_discover_title),
                description = stringResource(Res.string.rhythm_home_discover_desc),
                groupTitle = stringResource(RhythmCustomizationPage.THEME_HOME.titleRes),
            ),
            RhythmCustomizationSearchEntry(
                id = "rhythm_expressive_shapes_master",
                page = RhythmCustomizationPage.EXPRESSIVE_SHAPES,
                title = stringResource(Res.string.rhythm_shapes_master_title),
                description = stringResource(Res.string.rhythm_shapes_master_desc),
                groupTitle = stringResource(RhythmCustomizationPage.EXPRESSIVE_SHAPES.titleRes),
            ),
            RhythmCustomizationSearchEntry(
                id = "rhythm_expressive_shapes_presets",
                page = RhythmCustomizationPage.EXPRESSIVE_SHAPES,
                title = stringResource(Res.string.rhythm_shapes_presets_title),
                description = stringResource(Res.string.rhythm_settings_shapes_desc),
                groupTitle = stringResource(RhythmCustomizationPage.EXPRESSIVE_SHAPES.titleRes),
            ),
            RhythmCustomizationSearchEntry(
                id = "rhythm_player_style",
                page = RhythmCustomizationPage.PLAYER_STYLE,
                title = stringResource(Res.string.rhythm_player_style_title),
                description = stringResource(Res.string.rhythm_settings_player_style_desc),
                groupTitle = stringResource(RhythmCustomizationPage.PLAYER_STYLE.titleRes),
            ),
            RhythmCustomizationSearchEntry(
                id = "rhythm_mini_player_style",
                page = RhythmCustomizationPage.PLAYER_STYLE,
                title = stringResource(Res.string.rhythm_mini_player_style_title),
                description = stringResource(Res.string.rhythm_mini_player_style_expressive),
                groupTitle = stringResource(RhythmCustomizationPage.PLAYER_STYLE.titleRes),
            ),
            RhythmCustomizationSearchEntry(
                id = "rhythm_morphing_play",
                page = RhythmCustomizationPage.PLAYER_STYLE,
                title = stringResource(Res.string.rhythm_morphing_play_title),
                description = stringResource(Res.string.rhythm_morphing_play_desc),
                groupTitle = stringResource(RhythmCustomizationPage.PLAYER_STYLE.titleRes),
            ),
            RhythmCustomizationSearchEntry(
                id = "rhythm_ambient_backdrop",
                page = RhythmCustomizationPage.PLAYER_STYLE,
                title = stringResource(Res.string.rhythm_ambient_backdrop_title),
                description = stringResource(Res.string.rhythm_ambient_backdrop_desc),
                groupTitle = stringResource(RhythmCustomizationPage.PLAYER_STYLE.titleRes),
            ),
            RhythmCustomizationSearchEntry(
                id = "rhythm_agsl_fluid",
                page = RhythmCustomizationPage.PLAYER_STYLE,
                title = stringResource(Res.string.rhythm_agsl_fluid_title),
                description = stringResource(Res.string.rhythm_agsl_fluid_desc),
                groupTitle = stringResource(RhythmCustomizationPage.PLAYER_STYLE.titleRes),
            ),
            RhythmCustomizationSearchEntry(
                id = "rhythm_progress_style",
                page = RhythmCustomizationPage.PLAYER_STYLE,
                title = stringResource(Res.string.rhythm_progress_style_title),
                description = stringResource(Res.string.rhythm_progress_thumb_title),
                groupTitle = stringResource(RhythmCustomizationPage.PLAYER_STYLE.titleRes),
            ),
            RhythmCustomizationSearchEntry(
                id = "rhythm_mini_cookie",
                page = RhythmCustomizationPage.PLAYER_STYLE,
                title = stringResource(Res.string.rhythm_mini_cookie_art_title),
                description = stringResource(Res.string.rhythm_mini_cookie_art_desc),
                groupTitle = stringResource(RhythmCustomizationPage.PLAYER_STYLE.titleRes),
            ),
        )
    return remember(entries) { entries }
}

/**
 * Rhythm Theme, Typography, Navigation and Home personalization screen backed by [Settings.shared].
 */
@Composable
fun RhythmThemeHomeSettingsScreen(
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
    isEmbedded: Boolean = false,
    bottomContentPadding: Dp = LocalMiniPlayerBottomInset.current,
    onSettingsChanged: () -> Unit = {},
) {
    val isDark = isSystemInDarkTheme()
    val currentPreset = Settings.shared.rhythmColorPreset
    val currentIntensity = Settings.shared.rhythmThemeIntensity
    val presetOptions =
        remember(isDark, currentIntensity) {
            getRhythmPresetColorSchemeOptions(darkTheme = isDark, themeIntensity = currentIntensity)
        }
    val haptics = rememberMetrolistHaptics()

    RhythmCollapsibleHeaderScreen(
        title = stringResource(RhythmCustomizationPage.THEME_HOME.titleRes),
        modifier = modifier,
        showBackButton = !isEmbedded,
        onBackClick = onBackClick,
    ) { contentModifier ->
        LazyColumn(
            modifier = contentModifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = bottomContentPadding + 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item(key = "preset_strip") {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = stringResource(Res.string.rhythm_theme_presets_section),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        item(key = "preset_system") {
                            ColorPresetSwatchCard(
                                title = stringResource(Res.string.rhythm_theme_system_default),
                                description = stringResource(Res.string.rhythm_theme_system_default_desc),
                                primaryColor = MaterialTheme.colorScheme.primary,
                                secondaryColor = MaterialTheme.colorScheme.secondary,
                                tertiaryColor = MaterialTheme.colorScheme.tertiary,
                                selected = currentPreset.isBlank(),
                                onClick = {
                                    haptics.toggle(true)
                                    Settings.shared.rhythmColorPreset = ""
                                    onSettingsChanged()
                                },
                            )
                        }
                        items(presetOptions, key = { it.name }) { option ->
                            ColorPresetSwatchCard(
                                title = stringResource(option.titleRes),
                                description = stringResource(option.descriptionRes),
                                primaryColor = option.primaryColor,
                                secondaryColor = option.secondaryColor,
                                tertiaryColor = option.tertiaryColor,
                                selected = currentPreset.equals(option.name, ignoreCase = true),
                                onClick = {
                                    haptics.toggle(true)
                                    Settings.shared.rhythmColorPreset = option.name
                                    onSettingsChanged()
                                },
                            )
                        }
                    }
                }
            }

            item(key = "intensity_selector") {
                val intensityKeys = listOf("STANDARD", "MEDIUM", "VIVID")
                val selectedIdx = intensityKeys.indexOfFirst { it.equals(currentIntensity, ignoreCase = true) }.coerceAtLeast(0)
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Text(
                            text = stringResource(Res.string.rhythm_theme_intensity_title),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Medium,
                        )
                        RhythmToggleButtonGroup(
                            options =
                                listOf(
                                    RhythmToggleOption(text = stringResource(Res.string.rhythm_intensity_standard)),
                                    RhythmToggleOption(text = stringResource(Res.string.rhythm_intensity_medium)),
                                    RhythmToggleOption(text = stringResource(Res.string.rhythm_intensity_vivid)),
                                ),
                            selectedIndices = setOf(selectedIdx),
                            onToggle = { index ->
                                Settings.shared.rhythmThemeIntensity = intensityKeys[index]
                                onSettingsChanged()
                            },
                            size = RhythmButtonSize.Medium,
                        )
                    }
                }
            }

            item(key = "theme_toggles") {
                val materialYou = Settings.shared.materialYouEnabled
                val expressiveColors = Settings.shared.rhythmExpressiveColors
                RhythmSettingsGroup(
                    title = stringResource(Res.string.rhythm_theme_section),
                    palette = SettingsPalettes.Purple,
                    items =
                        listOf(
                            RhythmSettingsItem(
                                icon = MetrolistIcons.Outlined.Palette,
                                title = { Text(stringResource(Res.string.material_you)) },
                                description = { Text(stringResource(Res.string.material_you_description)) },
                                trailingContent = {
                                    RhythmAnimatedSwitch(
                                        checked = materialYou,
                                        onCheckedChange = {
                                            Settings.shared.materialYouEnabled = it
                                            onSettingsChanged()
                                        },
                                    )
                                },
                                onClick = {
                                    Settings.shared.materialYouEnabled = !materialYou
                                    onSettingsChanged()
                                },
                            ),
                            RhythmSettingsItem(
                                icon = MetrolistIcons.Outlined.AutoAwesome,
                                title = { Text(stringResource(Res.string.rhythm_expressive_colors_title)) },
                                description = { Text(stringResource(Res.string.rhythm_expressive_colors_desc)) },
                                trailingContent = {
                                    RhythmAnimatedSwitch(
                                        checked = expressiveColors,
                                        onCheckedChange = {
                                            Settings.shared.rhythmExpressiveColors = it
                                            onSettingsChanged()
                                        },
                                    )
                                },
                                onClick = {
                                    Settings.shared.rhythmExpressiveColors = !expressiveColors
                                    onSettingsChanged()
                                },
                            ),
                        ),
                )
            }

            item(key = "typography_shapes") {
                val useGeomFont = Settings.shared.rhythmUseGeomFont
                val useRhythmShapes = Settings.shared.rhythmUseRhythmShapes
                RhythmSettingsGroup(
                    title = stringResource(Res.string.rhythm_typography_section),
                    palette = SettingsPalettes.Coral,
                    items =
                        listOf(
                            RhythmSettingsItem(
                                icon = MetrolistIcons.Outlined.Tune,
                                title = { Text(stringResource(Res.string.rhythm_geom_font_title)) },
                                description = { Text(stringResource(Res.string.rhythm_geom_font_desc)) },
                                trailingContent = {
                                    RhythmAnimatedSwitch(
                                        checked = useGeomFont,
                                        onCheckedChange = { enabled ->
                                            Settings.shared.rhythmUseGeomFont = enabled
                                            Settings.shared.rhythmFontFamily = if (enabled) "Geom" else "System"
                                            onSettingsChanged()
                                        },
                                    )
                                },
                                onClick = {
                                    val next = !useGeomFont
                                    Settings.shared.rhythmUseGeomFont = next
                                    Settings.shared.rhythmFontFamily = if (next) "Geom" else "System"
                                    onSettingsChanged()
                                },
                            ),
                            RhythmSettingsItem(
                                icon = MetrolistIcons.Outlined.GridView,
                                title = { Text(stringResource(Res.string.rhythm_shapes_corner_title)) },
                                description = { Text(stringResource(Res.string.rhythm_shapes_corner_desc)) },
                                trailingContent = {
                                    RhythmAnimatedSwitch(
                                        checked = useRhythmShapes,
                                        onCheckedChange = {
                                            Settings.shared.rhythmUseRhythmShapes = it
                                            onSettingsChanged()
                                        },
                                    )
                                },
                                onClick = {
                                    Settings.shared.rhythmUseRhythmShapes = !useRhythmShapes
                                    onSettingsChanged()
                                },
                            ),
                        ),
                )
            }

            item(key = "navigation_group") {
                val floatingNav = Settings.shared.floatingNavBar
                val slimNav = Settings.shared.slimNavBar
                val forceBottom = Settings.shared.forceBottomNavBar
                RhythmSettingsGroup(
                    title = stringResource(Res.string.rhythm_navigation_section),
                    palette = SettingsPalettes.Teal,
                    items =
                        listOf(
                            RhythmSettingsItem(
                                icon = MetrolistIcons.Outlined.PhoneAndroid,
                                title = { Text(stringResource(Res.string.rhythm_floating_nav_title)) },
                                description = { Text(stringResource(Res.string.rhythm_floating_nav_desc)) },
                                trailingContent = {
                                    RhythmAnimatedSwitch(
                                        checked = floatingNav,
                                        onCheckedChange = {
                                            Settings.shared.floatingNavBar = it
                                            onSettingsChanged()
                                        },
                                    )
                                },
                                onClick = {
                                    Settings.shared.floatingNavBar = !floatingNav
                                    onSettingsChanged()
                                },
                            ),
                            RhythmSettingsItem(
                                icon = MetrolistIcons.Outlined.DragHandle,
                                title = { Text(stringResource(Res.string.rhythm_slim_nav_title)) },
                                description = { Text(stringResource(Res.string.rhythm_slim_nav_desc)) },
                                trailingContent = {
                                    RhythmAnimatedSwitch(
                                        checked = slimNav,
                                        onCheckedChange = {
                                            Settings.shared.slimNavBar = it
                                            onSettingsChanged()
                                        },
                                    )
                                },
                                onClick = {
                                    Settings.shared.slimNavBar = !slimNav
                                    onSettingsChanged()
                                },
                            ),
                            RhythmSettingsItem(
                                icon = MetrolistIcons.Outlined.PhoneIphone,
                                title = { Text(stringResource(Res.string.rhythm_force_bottom_nav_title)) },
                                description = { Text(stringResource(Res.string.rhythm_force_bottom_nav_desc)) },
                                trailingContent = {
                                    RhythmAnimatedSwitch(
                                        checked = forceBottom,
                                        onCheckedChange = {
                                            Settings.shared.forceBottomNavBar = it
                                            onSettingsChanged()
                                        },
                                    )
                                },
                                onClick = {
                                    Settings.shared.forceBottomNavBar = !forceBottom
                                    onSettingsChanged()
                                },
                            ),
                        ),
                )
            }

            item(key = "home_group") {
                val showGreeting = Settings.shared.rhythmHomeShowGreeting
                val showDiscover = Settings.shared.rhythmHomeShowDiscoverCarousel
                RhythmSettingsGroup(
                    title = stringResource(Res.string.home),
                    palette = SettingsPalettes.Amber,
                    items =
                        listOf(
                            RhythmSettingsItem(
                                icon = MetrolistIcons.Outlined.Home,
                                title = { Text(stringResource(Res.string.rhythm_home_greeting_title)) },
                                description = { Text(stringResource(Res.string.rhythm_home_greeting_desc)) },
                                trailingContent = {
                                    RhythmAnimatedSwitch(
                                        checked = showGreeting,
                                        onCheckedChange = {
                                            Settings.shared.rhythmHomeShowGreeting = it
                                            onSettingsChanged()
                                        },
                                    )
                                },
                                onClick = {
                                    Settings.shared.rhythmHomeShowGreeting = !showGreeting
                                    onSettingsChanged()
                                },
                            ),
                            RhythmSettingsItem(
                                icon = MetrolistIcons.Outlined.Album,
                                title = { Text(stringResource(Res.string.rhythm_home_discover_title)) },
                                description = { Text(stringResource(Res.string.rhythm_home_discover_desc)) },
                                trailingContent = {
                                    RhythmAnimatedSwitch(
                                        checked = showDiscover,
                                        onCheckedChange = {
                                            Settings.shared.rhythmHomeShowDiscoverCarousel = it
                                            onSettingsChanged()
                                        },
                                    )
                                },
                                onClick = {
                                    Settings.shared.rhythmHomeShowDiscoverCarousel = !showDiscover
                                    onSettingsChanged()
                                },
                            ),
                        ),
                )
            }
        }
    }
}

@Composable
private fun ColorPresetSwatchCard(
    title: String,
    description: String,
    primaryColor: Color,
    secondaryColor: Color,
    tertiaryColor: Color,
    selected: Boolean,
    onClick: () -> Unit,
) {
    Surface(
        modifier =
            Modifier
                .width(156.dp)
                .clip(RoundedCornerShape(22.dp))
                .clickable(onClick = onClick),
        shape = RoundedCornerShape(22.dp),
        color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainer,
        border = if (selected) BorderStroke(2.dp, MaterialTheme.colorScheme.primary) else null,
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy((-6).dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(Modifier.size(22.dp).clip(CircleShape).background(primaryColor))
                Box(Modifier.size(22.dp).clip(CircleShape).background(secondaryColor))
                Box(Modifier.size(22.dp).clip(CircleShape).background(tertiaryColor))
            }
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                color =
                    if (selected) {
                        MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
            )
        }
    }
}

/**
 * Configures expressive polygon clipping across the 7 UI shape targets and 8 curated bundles.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RhythmExpressiveShapesSettingsScreen(
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
    isEmbedded: Boolean = false,
    bottomContentPadding: Dp = LocalMiniPlayerBottomInset.current,
    onSettingsChanged: () -> Unit = {},
) {
    var showPresetSheet by remember { mutableStateOf(false) }
    var editingTarget by remember { mutableStateOf<ExpressiveShapeTarget?>(null) }

    val enabled = Settings.shared.rhythmExpressiveShapesEnabled
    val currentPreset =
        remember(Settings.shared.rhythmExpressiveShapePreset) {
            RhythmShapePreset.entries.firstOrNull {
                it.name.equals(Settings.shared.rhythmExpressiveShapePreset, ignoreCase = true)
            } ?: RhythmShapePreset.DEFAULT
        }

    RhythmCollapsibleHeaderScreen(
        title = stringResource(RhythmCustomizationPage.EXPRESSIVE_SHAPES.titleRes),
        modifier = modifier,
        showBackButton = !isEmbedded,
        onBackClick = onBackClick,
    ) { contentModifier ->
        LazyColumn(
            modifier = contentModifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = bottomContentPadding + 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item(key = "shapes_master") {
                RhythmSettingsGroup(
                    palette = SettingsPalettes.Coral,
                    items =
                        listOf(
                            RhythmSettingsItem(
                                icon = MetrolistIcons.Outlined.AutoAwesome,
                                title = { Text(stringResource(Res.string.rhythm_shapes_master_title)) },
                                description = { Text(stringResource(Res.string.rhythm_shapes_master_desc)) },
                                trailingContent = {
                                    RhythmAnimatedSwitch(
                                        checked = enabled,
                                        onCheckedChange = {
                                            Settings.shared.rhythmExpressiveShapesEnabled = it
                                            onSettingsChanged()
                                        },
                                    )
                                },
                                onClick = {
                                    Settings.shared.rhythmExpressiveShapesEnabled = !enabled
                                    onSettingsChanged()
                                },
                            ),
                            RhythmSettingsItem(
                                icon = MetrolistIcons.Outlined.GridView,
                                enabled = enabled,
                                title = { Text(stringResource(Res.string.rhythm_shapes_presets_title)) },
                                description = {
                                    Text(
                                        "${stringResource(currentPreset.titleRes)} — ${stringResource(currentPreset.descriptionRes)}",
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                },
                                trailingContent = {
                                    Icon(MetrolistIcons.Filled.ChevronRight, contentDescription = null)
                                },
                                onClick = { showPresetSheet = true },
                            ),
                        ),
                )
            }

            item(key = "shapes_targets") {
                val targetItems =
                    ExpressiveShapeTarget.entries.map { target ->
                        val shapeId = currentShapeIdForTarget(target)
                        val resolvedShape =
                            ExpressiveMaterialShape.entries.firstOrNull { it.name == shapeId }
                                ?: ExpressiveMaterialShape.CIRCLE
                        val polygonShape = rememberRhythmExpressiveShape(resolvedShape)

                        RhythmSettingsItem(
                            enabled = enabled,
                            leadingContent = {
                                Box(
                                    modifier =
                                        Modifier
                                            .size(40.dp)
                                            .clip(polygonShape)
                                            .background(MaterialTheme.colorScheme.primaryContainer),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Box(
                                        modifier =
                                            Modifier
                                                .size(18.dp)
                                                .clip(polygonShape)
                                                .background(MaterialTheme.colorScheme.primary),
                                    )
                                }
                            },
                            title = { Text(stringResource(target.titleRes)) },
                            description = {
                                Text(
                                    "${stringResource(resolvedShape.labelRes)} • ${stringResource(target.descriptionRes)}",
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            },
                            trailingContent = {
                                Icon(MetrolistIcons.Filled.ChevronRight, contentDescription = null)
                            },
                            onClick = { editingTarget = target },
                        )
                    }

                RhythmSettingsGroup(
                    title = stringResource(Res.string.rhythm_shapes_targets_section),
                    palette = SettingsPalettes.Purple,
                    items = targetItems,
                )
            }
        }
    }

    if (showPresetSheet) {
        AdaptiveModalBottomSheet(onDismissRequest = { showPresetSheet = false }) {
            Column(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                        .padding(bottom = 24.dp)
                        .navigationBarsPadding(),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = stringResource(Res.string.rhythm_shapes_presets_title),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 6.dp),
                )
                LazyColumn(
                    modifier = Modifier.fillMaxWidth().heightIn(max = 420.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    val selectablePresets = RhythmShapePreset.entries.filter { it != RhythmShapePreset.CUSTOM }
                    items(selectablePresets.size, key = { selectablePresets[it].name }) { index ->
                        val preset = selectablePresets[index]
                        val isSelected = currentPreset == preset
                        Surface(
                            modifier =
                                Modifier
                                    .fillMaxWidth()
                                    .clip(rhythmGroupRowShape(index, selectablePresets.size))
                                    .clickable {
                                        RhythmExpressiveShapeProvider.applyPreset(preset)
                                        onSettingsChanged()
                                        showPresetSheet = false
                                    },
                            color =
                                if (isSelected) {
                                    MaterialTheme.colorScheme.primaryContainer
                                } else {
                                    MaterialTheme.colorScheme.surfaceContainerHigh
                                },
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                Column(Modifier.weight(1f)) {
                                    Text(
                                        text = stringResource(preset.titleRes),
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.SemiBold,
                                    )
                                    Text(
                                        text = stringResource(preset.descriptionRes),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                                if (isSelected) {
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

    editingTarget?.let { target ->
        val selectedId = currentShapeIdForTarget(target)
        val groupedShapes = remember { ExpressiveMaterialShape.entries.groupBy { it.category } }
        val targetTitle = stringResource(target.titleRes)

        AdaptiveModalBottomSheet(onDismissRequest = { editingTarget = null }) {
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
                    text = stringResource(Res.string.rhythm_shapes_picker_title, targetTitle),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                )
                LazyColumn(
                    modifier = Modifier.fillMaxWidth().heightIn(max = 480.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    RhythmShapeCategory.entries.forEach { category ->
                        val shapesInCategory = groupedShapes[category].orEmpty()
                        if (shapesInCategory.isNotEmpty()) {
                            item(key = "cat_${category.name}") {
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text(
                                        text = stringResource(category.labelRes),
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.primary,
                                    )
                                    val chunked = shapesInCategory.chunked(3)
                                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        chunked.forEach { rowShapes ->
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            ) {
                                                rowShapes.forEach { shape ->
                                                    ShapeChoiceGridTile(
                                                        shape = shape,
                                                        selected = shape.name == selectedId,
                                                        modifier = Modifier.weight(1f),
                                                        onClick = {
                                                            setShapeIdForTarget(target, shape.name)
                                                            Settings.shared.rhythmExpressiveShapePreset = RhythmShapePreset.CUSTOM.name
                                                            onSettingsChanged()
                                                            editingTarget = null
                                                        },
                                                    )
                                                }
                                                repeat(3 - rowShapes.size) {
                                                    Spacer(Modifier.weight(1f))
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
        }
    }
}

@Composable
private fun ShapeChoiceGridTile(
    shape: ExpressiveMaterialShape,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val composeShape = rememberRhythmExpressiveShape(shape)
    Surface(
        modifier = modifier.clip(RoundedCornerShape(18.dp)).clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerHigh,
        border = if (selected) BorderStroke(2.dp, MaterialTheme.colorScheme.primary) else null,
    ) {
        Column(
            modifier = Modifier.padding(vertical = 12.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Box(
                modifier =
                    Modifier
                        .size(40.dp)
                        .clip(composeShape)
                        .background(if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary),
            )
            Text(
                text = stringResource(shape.labelRes),
                style = MaterialTheme.typography.labelSmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

private fun currentShapeIdForTarget(target: ExpressiveShapeTarget): String =
    when (target) {
        ExpressiveShapeTarget.ALBUM_ART -> Settings.shared.rhythmExpressiveShapeAlbumArt
        ExpressiveShapeTarget.PLAYER_ART -> Settings.shared.rhythmExpressiveShapePlayerArt
        ExpressiveShapeTarget.SONG_ART -> Settings.shared.rhythmExpressiveShapeSongArt
        ExpressiveShapeTarget.PLAYLIST_ART -> Settings.shared.rhythmExpressiveShapePlaylistArt
        ExpressiveShapeTarget.ARTIST_ART -> Settings.shared.rhythmExpressiveShapeArtistArt
        ExpressiveShapeTarget.PLAYER_CONTROLS -> Settings.shared.rhythmExpressiveShapePlayerControls
        ExpressiveShapeTarget.MINI_PLAYER -> Settings.shared.rhythmExpressiveShapeMiniPlayer
    }

private fun setShapeIdForTarget(
    target: ExpressiveShapeTarget,
    shapeId: String,
) {
    when (target) {
        ExpressiveShapeTarget.ALBUM_ART -> Settings.shared.rhythmExpressiveShapeAlbumArt = shapeId
        ExpressiveShapeTarget.PLAYER_ART -> Settings.shared.rhythmExpressiveShapePlayerArt = shapeId
        ExpressiveShapeTarget.SONG_ART -> Settings.shared.rhythmExpressiveShapeSongArt = shapeId
        ExpressiveShapeTarget.PLAYLIST_ART -> Settings.shared.rhythmExpressiveShapePlaylistArt = shapeId
        ExpressiveShapeTarget.ARTIST_ART -> Settings.shared.rhythmExpressiveShapeArtistArt = shapeId
        ExpressiveShapeTarget.PLAYER_CONTROLS -> Settings.shared.rhythmExpressiveShapePlayerControls = shapeId
        ExpressiveShapeTarget.MINI_PLAYER -> Settings.shared.rhythmExpressiveShapeMiniPlayer = shapeId
    }
}

private enum class ProgressTarget { PLAYER_PROGRESS, MINI_PROGRESS, THUMB_STYLE }

/**
 * Configures Player, Mini-player, Ambient backdrop, AGSL fluid shader, and seek-bar progress/thumb styles.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RhythmPlayerStyleSettingsScreen(
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
    isEmbedded: Boolean = false,
    bottomContentPadding: Dp = LocalMiniPlayerBottomInset.current,
    onSettingsChanged: () -> Unit = {},
) {
    var activePicker by remember { mutableStateOf<ProgressTarget?>(null) }

    val playerType = Settings.shared.playerType
    val miniPlayerType = Settings.shared.miniPlayerType
    val morphingPlay = Settings.shared.rhythmMorphingPlayButton
    val cookieArtwork = Settings.shared.expressiveMiniPlayerCookieArtwork
    val shapeMotion = Settings.shared.expressiveMiniPlayerShapeMotion

    val ambientBackdrop = Settings.shared.rhythmAmbientBackdropEnabled
    val ambientIntensity = Settings.shared.rhythmAmbientBackdropIntensity
    val ambientZoom = Settings.shared.rhythmAmbientInfiniteZoom
    val agslFluid = Settings.shared.rhythmAgslFluidBackdropEnabled
    val agslSupported = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU

    val progressStyle = ProgressStyle.fromStorage(Settings.shared.rhythmProgressStyle)
    val thumbStyle = ThumbStyle.fromStorage(Settings.shared.rhythmProgressThumbStyle)
    val rotateThumb = Settings.shared.rhythmProgressThumbRotate
    val miniProgressStyle = ProgressStyle.fromStorage(Settings.shared.rhythmMiniPlayerProgressStyle)

    RhythmCollapsibleHeaderScreen(
        title = stringResource(RhythmCustomizationPage.PLAYER_STYLE.titleRes),
        modifier = modifier,
        showBackButton = !isEmbedded,
        onBackClick = onBackClick,
    ) { contentModifier ->
        LazyColumn(
            modifier = contentModifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = bottomContentPadding + 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item(key = "player_mode_selectors") {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = stringResource(Res.string.rhythm_player_mode_section),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Text(
                                text = stringResource(Res.string.rhythm_player_style_title),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Medium,
                            )
                            val playerTypes = listOf(PlayerType.MODERN, PlayerType.VINTAGE, PlayerType.CLASSIC)
                            RhythmToggleButtonGroup(
                                options =
                                    listOf(
                                        RhythmToggleOption(text = stringResource(Res.string.rhythm_player_style_modern)),
                                        RhythmToggleOption(text = stringResource(Res.string.rhythm_player_style_vintage)),
                                        RhythmToggleOption(text = stringResource(Res.string.rhythm_player_style_classic)),
                                    ),
                                selectedIndices = setOf(playerTypes.indexOf(playerType).coerceAtLeast(0)),
                                onToggle = { index ->
                                    Settings.shared.playerType = playerTypes[index]
                                    onSettingsChanged()
                                },
                            )

                            Text(
                                text = stringResource(Res.string.rhythm_mini_player_style_title),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Medium,
                            )
                            val miniTypes = listOf(MiniPlayerType.EXPRESSIVE, MiniPlayerType.MODERN, MiniPlayerType.VINTAGE)
                            RhythmToggleButtonGroup(
                                options =
                                    listOf(
                                        RhythmToggleOption(text = stringResource(Res.string.rhythm_mini_player_style_expressive)),
                                        RhythmToggleOption(text = stringResource(Res.string.rhythm_mini_player_style_modern)),
                                        RhythmToggleOption(text = stringResource(Res.string.rhythm_mini_player_style_vintage)),
                                    ),
                                selectedIndices = setOf(miniTypes.indexOf(miniPlayerType).coerceAtLeast(0)),
                                onToggle = { index ->
                                    Settings.shared.miniPlayerType = miniTypes[index]
                                    onSettingsChanged()
                                },
                            )
                        }
                    }

                    RhythmSettingsGroup(
                        palette = SettingsPalettes.SkyBlue,
                        items =
                            listOf(
                                RhythmSettingsItem(
                                    icon = MetrolistIcons.Outlined.PlayArrow,
                                    title = { Text(stringResource(Res.string.rhythm_morphing_play_title)) },
                                    description = { Text(stringResource(Res.string.rhythm_morphing_play_desc)) },
                                    trailingContent = {
                                        RhythmAnimatedSwitch(
                                            checked = morphingPlay,
                                            onCheckedChange = {
                                                Settings.shared.rhythmMorphingPlayButton = it
                                                onSettingsChanged()
                                            },
                                        )
                                    },
                                    onClick = {
                                        Settings.shared.rhythmMorphingPlayButton = !morphingPlay
                                        onSettingsChanged()
                                    },
                                ),
                                RhythmSettingsItem(
                                    icon = MetrolistIcons.Outlined.Album,
                                    title = { Text(stringResource(Res.string.rhythm_mini_cookie_art_title)) },
                                    description = { Text(stringResource(Res.string.rhythm_mini_cookie_art_desc)) },
                                    trailingContent = {
                                        RhythmAnimatedSwitch(
                                            checked = cookieArtwork,
                                            onCheckedChange = {
                                                Settings.shared.expressiveMiniPlayerCookieArtwork = it
                                                onSettingsChanged()
                                            },
                                        )
                                    },
                                    onClick = {
                                        Settings.shared.expressiveMiniPlayerCookieArtwork = !cookieArtwork
                                        onSettingsChanged()
                                    },
                                ),
                                RhythmSettingsItem(
                                    icon = MetrolistIcons.Outlined.AutoAwesome,
                                    title = { Text(stringResource(Res.string.rhythm_mini_shape_motion_title)) },
                                    description = { Text(stringResource(Res.string.rhythm_mini_shape_motion_desc)) },
                                    trailingContent = {
                                        RhythmAnimatedSwitch(
                                            checked = shapeMotion,
                                            onCheckedChange = {
                                                Settings.shared.expressiveMiniPlayerShapeMotion = it
                                                onSettingsChanged()
                                            },
                                        )
                                    },
                                    onClick = {
                                        Settings.shared.expressiveMiniPlayerShapeMotion = !shapeMotion
                                        onSettingsChanged()
                                    },
                                ),
                            ),
                    )
                }
            }

            item(key = "backdrop_group") {
                RhythmSettingsGroup(
                    title = stringResource(Res.string.rhythm_backdrop_section),
                    palette = SettingsPalettes.Indigo,
                    items =
                        listOf(
                            RhythmSettingsItem(
                                icon = MetrolistIcons.Outlined.Image,
                                title = { Text(stringResource(Res.string.rhythm_ambient_backdrop_title)) },
                                description = { Text(stringResource(Res.string.rhythm_ambient_backdrop_desc)) },
                                trailingContent = {
                                    RhythmAnimatedSwitch(
                                        checked = ambientBackdrop,
                                        onCheckedChange = {
                                            Settings.shared.rhythmAmbientBackdropEnabled = it
                                            onSettingsChanged()
                                        },
                                    )
                                },
                                onClick = {
                                    Settings.shared.rhythmAmbientBackdropEnabled = !ambientBackdrop
                                    onSettingsChanged()
                                },
                            ),
                            RhythmSettingsItem(
                                icon = MetrolistIcons.Outlined.Tune,
                                enabled = ambientBackdrop,
                                title = {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Text(stringResource(Res.string.rhythm_ambient_intensity_title))
                                        Text(
                                            text = "${(ambientIntensity * 100f).roundToInt()}%",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = MaterialTheme.colorScheme.primary,
                                        )
                                    }
                                },
                                description = {
                                    val intensityState =
                                        rememberSliderState(
                                            value = ambientIntensity.coerceIn(0.2f, 1.0f),
                                            trackRange = 0.2f..1.0f,
                                        )
                                    intensityState.shouldAutoSnap = false
                                    intensityState.value = ambientIntensity.coerceIn(0.2f, 1.0f)
                                    Slider(
                                        state = intensityState,
                                        onValueChange = {
                                            intensityState.value = it
                                            Settings.shared.rhythmAmbientBackdropIntensity = it
                                            onSettingsChanged()
                                        },
                                        enabled = ambientBackdrop,
                                    )
                                },
                            ),
                            RhythmSettingsItem(
                                icon = MetrolistIcons.Outlined.AutoAwesome,
                                enabled = ambientBackdrop,
                                title = { Text(stringResource(Res.string.rhythm_ambient_zoom_title)) },
                                description = { Text(stringResource(Res.string.rhythm_ambient_zoom_desc)) },
                                trailingContent = {
                                    RhythmAnimatedSwitch(
                                        checked = ambientZoom,
                                        enabled = ambientBackdrop,
                                        onCheckedChange = {
                                            Settings.shared.rhythmAmbientInfiniteZoom = it
                                            onSettingsChanged()
                                        },
                                    )
                                },
                                onClick = {
                                    Settings.shared.rhythmAmbientInfiniteZoom = !ambientZoom
                                    onSettingsChanged()
                                },
                            ),
                            RhythmSettingsItem(
                                icon = MetrolistIcons.Outlined.Palette,
                                enabled = agslSupported,
                                title = { Text(stringResource(Res.string.rhythm_agsl_fluid_title)) },
                                description = {
                                    Text(
                                        stringResource(
                                            if (agslSupported) {
                                                Res.string.rhythm_agsl_fluid_desc
                                            } else {
                                                Res.string.rhythm_agsl_requires_api33
                                            },
                                        ),
                                    )
                                },
                                trailingContent = {
                                    RhythmAnimatedSwitch(
                                        checked = agslFluid && agslSupported,
                                        enabled = agslSupported,
                                        onCheckedChange = {
                                            Settings.shared.rhythmAgslFluidBackdropEnabled = it
                                            onSettingsChanged()
                                        },
                                    )
                                },
                                onClick =
                                    if (agslSupported) {
                                        {
                                            Settings.shared.rhythmAgslFluidBackdropEnabled = !agslFluid
                                            onSettingsChanged()
                                        }
                                    } else {
                                        null
                                    },
                            ),
                        ),
                )
            }

            item(key = "progress_group") {
                RhythmSettingsGroup(
                    title = stringResource(Res.string.rhythm_progress_section),
                    palette = SettingsPalettes.Emerald,
                    items =
                        listOf(
                            RhythmSettingsItem(
                                icon = MetrolistIcons.Outlined.SsidChart,
                                title = { Text(stringResource(Res.string.rhythm_progress_style_title)) },
                                description = { Text(stringResource(progressStyleLabelRes(progressStyle))) },
                                trailingContent = {
                                    Icon(MetrolistIcons.Filled.ChevronRight, contentDescription = null)
                                },
                                onClick = { activePicker = ProgressTarget.PLAYER_PROGRESS },
                            ),
                            RhythmSettingsItem(
                                icon = MetrolistIcons.Outlined.Sensors,
                                title = { Text(stringResource(Res.string.rhythm_progress_thumb_title)) },
                                description = { Text(stringResource(thumbStyleLabelRes(thumbStyle))) },
                                trailingContent = {
                                    Icon(MetrolistIcons.Filled.ChevronRight, contentDescription = null)
                                },
                                onClick = { activePicker = ProgressTarget.THUMB_STYLE },
                            ),
                            RhythmSettingsItem(
                                icon = MetrolistIcons.Outlined.Refresh,
                                enabled = thumbStyle != ThumbStyle.NONE,
                                title = { Text(stringResource(Res.string.rhythm_progress_thumb_rotate_title)) },
                                description = { Text(stringResource(Res.string.rhythm_progress_thumb_rotate_desc)) },
                                trailingContent = {
                                    RhythmAnimatedSwitch(
                                        checked = rotateThumb,
                                        enabled = thumbStyle != ThumbStyle.NONE,
                                        onCheckedChange = {
                                            Settings.shared.rhythmProgressThumbRotate = it
                                            onSettingsChanged()
                                        },
                                    )
                                },
                                onClick = {
                                    Settings.shared.rhythmProgressThumbRotate = !rotateThumb
                                    onSettingsChanged()
                                },
                            ),
                            RhythmSettingsItem(
                                icon = MetrolistIcons.Outlined.BarChart4Bars,
                                title = { Text(stringResource(Res.string.rhythm_mini_progress_style_title)) },
                                description = { Text(stringResource(progressStyleLabelRes(miniProgressStyle))) },
                                trailingContent = {
                                    Icon(MetrolistIcons.Filled.ChevronRight, contentDescription = null)
                                },
                                onClick = { activePicker = ProgressTarget.MINI_PROGRESS },
                            ),
                        ),
                )
            }
        }
    }

    activePicker?.let { target ->
        AdaptiveModalBottomSheet(onDismissRequest = { activePicker = null }) {
            Column(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                        .padding(bottom = 24.dp)
                        .navigationBarsPadding(),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                val titleRes =
                    when (target) {
                        ProgressTarget.PLAYER_PROGRESS -> Res.string.rhythm_progress_style_title
                        ProgressTarget.MINI_PROGRESS -> Res.string.rhythm_mini_progress_style_title
                        ProgressTarget.THUMB_STYLE -> Res.string.rhythm_progress_thumb_title
                    }
                Text(
                    text = stringResource(titleRes),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                )

                LazyColumn(
                    modifier = Modifier.fillMaxWidth().heightIn(max = 460.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    if (target == ProgressTarget.THUMB_STYLE) {
                        val thumbOptions = ThumbStyle.entries
                        items(thumbOptions.size, key = { thumbOptions[it].name }) { index ->
                            val option = thumbOptions[index]
                            val isSelected = option == thumbStyle
                            Surface(
                                modifier =
                                    Modifier
                                        .fillMaxWidth()
                                        .clip(rhythmGroupRowShape(index, thumbOptions.size))
                                        .clickable {
                                            Settings.shared.rhythmProgressThumbStyle = option.name
                                            onSettingsChanged()
                                            activePicker = null
                                        },
                                color =
                                    if (isSelected) {
                                        MaterialTheme.colorScheme.primaryContainer
                                    } else {
                                        MaterialTheme.colorScheme.surfaceContainerHigh
                                    },
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                                ) {
                                    Box(Modifier.size(28.dp), contentAlignment = Alignment.Center) {
                                        M3Thumb(
                                            style = option,
                                            color = MaterialTheme.colorScheme.primary,
                                            size = 18.dp,
                                            isPlaying = false,
                                        )
                                    }
                                    Text(
                                        text = stringResource(thumbStyleLabelRes(option)),
                                        style = MaterialTheme.typography.bodyLarge,
                                        modifier = Modifier.weight(1f),
                                    )
                                    if (isSelected) {
                                        Icon(
                                            MetrolistIcons.Filled.Check,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary,
                                        )
                                    }
                                }
                            }
                        }
                    } else {
                        val currentStyle = if (target == ProgressTarget.PLAYER_PROGRESS) progressStyle else miniProgressStyle
                        val styles = ProgressStyle.entries
                        items(styles.size, key = { styles[it].name }) { index ->
                            val style = styles[index]
                            val isSelected = style == currentStyle
                            Surface(
                                modifier =
                                    Modifier
                                        .fillMaxWidth()
                                        .clip(rhythmGroupRowShape(index, styles.size))
                                        .clickable {
                                            if (target == ProgressTarget.PLAYER_PROGRESS) {
                                                Settings.shared.rhythmProgressStyle = style.name
                                            } else {
                                                Settings.shared.rhythmMiniPlayerProgressStyle = style.name
                                            }
                                            onSettingsChanged()
                                            activePicker = null
                                        },
                                color =
                                    if (isSelected) {
                                        MaterialTheme.colorScheme.primaryContainer
                                    } else {
                                        MaterialTheme.colorScheme.surfaceContainerHigh
                                    },
                            ) {
                                Column(
                                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Text(
                                            text = stringResource(progressStyleLabelRes(style)),
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Medium,
                                            modifier = Modifier.weight(1f),
                                        )
                                        if (isSelected) {
                                            Icon(
                                                imageVector = MetrolistIcons.Filled.Check,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.primary,
                                            )
                                        }
                                    }
                                    StyledProgressBar(
                                        valueProvider = { 0.62f },
                                        style = style,
                                        modifier = Modifier.fillMaxWidth(),
                                        isPlaying = false,
                                        animated = false,
                                        showThumb = target == ProgressTarget.PLAYER_PROGRESS && thumbStyle != ThumbStyle.NONE,
                                        thumbStyle = thumbStyle,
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

private fun progressStyleLabelRes(style: ProgressStyle): StringResource =
    when (style) {
        ProgressStyle.NORMAL -> Res.string.rhythm_progress_normal
        ProgressStyle.WAVY -> Res.string.rhythm_progress_wavy
        ProgressStyle.ROUNDED -> Res.string.rhythm_progress_rounded
        ProgressStyle.THIN -> Res.string.rhythm_progress_thin
        ProgressStyle.THICK -> Res.string.rhythm_progress_thick
        ProgressStyle.GRADIENT -> Res.string.rhythm_progress_gradient
        ProgressStyle.SEGMENTED -> Res.string.rhythm_progress_segmented
        ProgressStyle.DOTS -> Res.string.rhythm_progress_dots
    }

private fun thumbStyleLabelRes(style: ThumbStyle): StringResource =
    when (style) {
        ThumbStyle.NONE -> Res.string.rhythm_thumb_none
        ThumbStyle.DEFAULT -> Res.string.rhythm_shape_preset_default_title
        ThumbStyle.CIRCLE -> Res.string.rhythm_shape_circle
        ThumbStyle.SQUARE -> Res.string.rhythm_shape_square
        ThumbStyle.PILL -> Res.string.rhythm_shape_pill
        ThumbStyle.DIAMOND -> Res.string.rhythm_shape_diamond
        ThumbStyle.FLOWER -> Res.string.rhythm_shape_flower
        ThumbStyle.HEART -> Res.string.rhythm_shape_heart
        ThumbStyle.COOKIE -> Res.string.rhythm_shape_cookie_6
        ThumbStyle.PUFFY -> Res.string.rhythm_shape_puffy
        ThumbStyle.CLOVER -> Res.string.rhythm_shape_clover_4_leaf
        ThumbStyle.CLOVER_8 -> Res.string.rhythm_shape_clover_8_leaf
        ThumbStyle.BURST -> Res.string.rhythm_shape_burst
        ThumbStyle.SOFT_BURST -> Res.string.rhythm_shape_soft_burst
        ThumbStyle.SUNNY -> Res.string.rhythm_shape_sunny
        ThumbStyle.BOOM -> Res.string.rhythm_shape_boom
        ThumbStyle.PUFFY_DIAMOND -> Res.string.rhythm_shape_puffy_diamond
        ThumbStyle.GEM -> Res.string.rhythm_shape_gem
        ThumbStyle.TRIANGLE -> Res.string.rhythm_shape_triangle
        ThumbStyle.PENTAGON -> Res.string.rhythm_shape_pentagon
        ThumbStyle.COOKIE_12 -> Res.string.rhythm_shape_cookie_12
        ThumbStyle.CLAM_SHELL -> Res.string.rhythm_shape_clam_shell
    }
