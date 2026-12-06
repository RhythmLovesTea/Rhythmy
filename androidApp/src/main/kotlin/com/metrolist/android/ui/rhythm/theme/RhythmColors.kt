/*
 * Metrolist Project (C) 2026
 * Adapted from Rhythm UI tokens (GPL-3.0)
 */

package com.metrolist.android.ui.rhythm.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color
import com.metrolist.shared.generated.resources.Res
import com.metrolist.shared.generated.resources.rhythm_color_scheme_amber_desc
import com.metrolist.shared.generated.resources.rhythm_color_scheme_amber_title
import com.metrolist.shared.generated.resources.rhythm_color_scheme_aurora_desc
import com.metrolist.shared.generated.resources.rhythm_color_scheme_aurora_title
import com.metrolist.shared.generated.resources.rhythm_color_scheme_cool_desc
import com.metrolist.shared.generated.resources.rhythm_color_scheme_cool_title
import com.metrolist.shared.generated.resources.rhythm_color_scheme_crimson_desc
import com.metrolist.shared.generated.resources.rhythm_color_scheme_crimson_title
import com.metrolist.shared.generated.resources.rhythm_color_scheme_default_desc
import com.metrolist.shared.generated.resources.rhythm_color_scheme_default_title
import com.metrolist.shared.generated.resources.rhythm_color_scheme_emerald_desc
import com.metrolist.shared.generated.resources.rhythm_color_scheme_emerald_title
import com.metrolist.shared.generated.resources.rhythm_color_scheme_forest_desc
import com.metrolist.shared.generated.resources.rhythm_color_scheme_forest_title
import com.metrolist.shared.generated.resources.rhythm_color_scheme_lavender_desc
import com.metrolist.shared.generated.resources.rhythm_color_scheme_lavender_title
import com.metrolist.shared.generated.resources.rhythm_color_scheme_mint_desc
import com.metrolist.shared.generated.resources.rhythm_color_scheme_mint_title
import com.metrolist.shared.generated.resources.rhythm_color_scheme_monochrome_desc
import com.metrolist.shared.generated.resources.rhythm_color_scheme_monochrome_title
import com.metrolist.shared.generated.resources.rhythm_color_scheme_ocean_desc
import com.metrolist.shared.generated.resources.rhythm_color_scheme_ocean_title
import com.metrolist.shared.generated.resources.rhythm_color_scheme_rose_desc
import com.metrolist.shared.generated.resources.rhythm_color_scheme_rose_title
import com.metrolist.shared.generated.resources.rhythm_color_scheme_warm_desc
import com.metrolist.shared.generated.resources.rhythm_color_scheme_warm_title
import com.metrolist.shared.settings.ThemePaletteStyle
import com.metrolist.shared.ui.theme.themeColorScheme
import org.jetbrains.compose.resources.StringResource

// Rhythm Material Design 3 Baseline Tokens - Light Theme
val RhythmPrimaryLight = Color(0xFF6750A4)
val RhythmOnPrimaryLight = Color(0xFFFFFFFF)
val RhythmPrimaryContainerLight = Color(0xFFEADDFF)
val RhythmOnPrimaryContainerLight = Color(0xFF21005D)

val RhythmSecondaryLight = Color(0xFF625B71)
val RhythmOnSecondaryLight = Color(0xFFFFFFFF)
val RhythmSecondaryContainerLight = Color(0xFFE8DEF8)
val RhythmOnSecondaryContainerLight = Color(0xFF1D192B)

val RhythmTertiaryLight = Color(0xFF7D5260)
val RhythmOnTertiaryLight = Color(0xFFFFFFFF)
val RhythmTertiaryContainerLight = Color(0xFFFFD8E4)
val RhythmOnTertiaryContainerLight = Color(0xFF31111D)

val RhythmErrorLight = Color(0xFFB3261E)
val RhythmOnErrorLight = Color(0xFFFFFFFF)
val RhythmErrorContainerLight = Color(0xFFF9DEDC)
val RhythmOnErrorContainerLight = Color(0xFF410E0B)

val RhythmBackgroundLight = Color(0xFFFAF5FF)
val RhythmOnBackgroundLight = Color(0xFF1C1B1F)
val RhythmSurfaceLight = Color(0xFFFAF5FF)
val RhythmOnSurfaceLight = Color(0xFF1C1B1F)
val RhythmSurfaceVariantLight = Color(0xFFE4DCF0)
val RhythmOnSurfaceVariantLight = Color(0xFF49454F)

val RhythmOutlineLight = Color(0xFF79747E)
val RhythmOutlineVariantLight = Color(0xFFCAC4D0)

val RhythmSurfaceContainerLowestLight = Color(0xFFF5EFFE)
val RhythmSurfaceContainerLowLight = Color(0xFFF0E9F9)
val RhythmSurfaceContainerLight = Color(0xFFEAE3F3)
val RhythmSurfaceContainerHighLight = Color(0xFFE4DDED)
val RhythmSurfaceContainerHighestLight = Color(0xFFDED6E7)

val RhythmInverseSurfaceLight = Color(0xFF313033)
val RhythmInverseOnSurfaceLight = Color(0xFFF4EFF4)
val RhythmInversePrimaryLight = Color(0xFFD0BCFF)

// Rhythm Material Design 3 Baseline Tokens - Dark Theme
val RhythmPrimaryDark = Color(0xFFD0BCFF)
val RhythmOnPrimaryDark = Color(0xFF381E72)
val RhythmPrimaryContainerDark = Color(0xFF4F378B)
val RhythmOnPrimaryContainerDark = Color(0xFFEADDFF)

val RhythmSecondaryDark = Color(0xFFCCC2DC)
val RhythmOnSecondaryDark = Color(0xFF332D41)
val RhythmSecondaryContainerDark = Color(0xFF4A4458)
val RhythmOnSecondaryContainerDark = Color(0xFFE8DEF8)

val RhythmTertiaryDark = Color(0xFFEFB8C8)
val RhythmOnTertiaryDark = Color(0xFF492532)
val RhythmTertiaryContainerDark = Color(0xFF633B48)
val RhythmOnTertiaryContainerDark = Color(0xFFFFD8E4)

val RhythmErrorDark = Color(0xFFF2B8B5)
val RhythmOnErrorDark = Color(0xFF601410)
val RhythmErrorContainerDark = Color(0xFF8C1D18)
val RhythmOnErrorContainerDark = Color(0xFFF9DEDC)

val RhythmBackgroundDark = Color(0xFF141218)
val RhythmOnBackgroundDark = Color(0xFFE6E1E5)
val RhythmSurfaceDark = Color(0xFF141218)
val RhythmOnSurfaceDark = Color(0xFFE6E1E5)
val RhythmSurfaceVariantDark = Color(0xFF49454F)
val RhythmOnSurfaceVariantDark = Color(0xFFCAC4D0)

val RhythmOutlineDark = Color(0xFF938F99)
val RhythmOutlineVariantDark = Color(0xFF49454F)

val RhythmSurfaceContainerLowestDark = Color(0xFF0D0B10)
val RhythmSurfaceContainerLowDark = Color(0xFF1A1820)
val RhythmSurfaceContainerDark = Color(0xFF201E25)
val RhythmSurfaceContainerHighDark = Color(0xFF2A282F)
val RhythmSurfaceContainerHighestDark = Color(0xFF35333A)

val RhythmInverseSurfaceDark = Color(0xFFE6E1E5)
val RhythmInverseOnSurfaceDark = Color(0xFF313033)
val RhythmInversePrimaryDark = Color(0xFF6750A4)

// Status colors
val RhythmSuccessLight = Color(0xFF2E7D32)
val RhythmSuccessDark = Color(0xFF66BB6A)
val RhythmWarningLight = Color(0xFFEF6C00)
val RhythmWarningDark = Color(0xFFFFB74D)

// Preset Theme Seeds
val RhythmPresetDefaultSeed = Color(0xFF6750A4)
val RhythmPresetWarmSeed = Color(0xFFFF6B35)
val RhythmPresetCoolSeed = Color(0xFF1E88E5)
val RhythmPresetForestSeed = Color(0xFF2E7D32)
val RhythmPresetRoseSeed = Color(0xFFE91E63)
val RhythmPresetMonochromeSeed = Color(0xFF757575)
val RhythmPresetLavenderSeed = Color(0xFF7C4DFF)
val RhythmPresetOceanSeed = Color(0xFF006064)
val RhythmPresetAuroraSeed = Color(0xFF00C853)
val RhythmPresetAmberSeed = Color(0xFFFF6F00)
val RhythmPresetCrimsonSeed = Color(0xFFB71C1C)
val RhythmPresetEmeraldSeed = Color(0xFF00897B)
val RhythmPresetMintSeed = Color(0xFF0097A7)

val RhythmLightColorScheme: ColorScheme =
    lightColorScheme(
        primary = RhythmPrimaryLight,
        onPrimary = RhythmOnPrimaryLight,
        primaryContainer = RhythmPrimaryContainerLight,
        onPrimaryContainer = RhythmOnPrimaryContainerLight,
        secondary = RhythmSecondaryLight,
        onSecondary = RhythmOnSecondaryLight,
        secondaryContainer = RhythmSecondaryContainerLight,
        onSecondaryContainer = RhythmOnSecondaryContainerLight,
        tertiary = RhythmTertiaryLight,
        onTertiary = RhythmOnTertiaryLight,
        tertiaryContainer = RhythmTertiaryContainerLight,
        onTertiaryContainer = RhythmOnTertiaryContainerLight,
        error = RhythmErrorLight,
        onError = RhythmOnErrorLight,
        errorContainer = RhythmErrorContainerLight,
        onErrorContainer = RhythmOnErrorContainerLight,
        background = RhythmBackgroundLight,
        onBackground = RhythmOnBackgroundLight,
        surface = RhythmSurfaceLight,
        onSurface = RhythmOnSurfaceLight,
        surfaceVariant = RhythmSurfaceVariantLight,
        onSurfaceVariant = RhythmOnSurfaceVariantLight,
        outline = RhythmOutlineLight,
        outlineVariant = RhythmOutlineVariantLight,
        surfaceContainerLowest = RhythmSurfaceContainerLowestLight,
        surfaceContainerLow = RhythmSurfaceContainerLowLight,
        surfaceContainer = RhythmSurfaceContainerLight,
        surfaceContainerHigh = RhythmSurfaceContainerHighLight,
        surfaceContainerHighest = RhythmSurfaceContainerHighestLight,
        inverseSurface = RhythmInverseSurfaceLight,
        inverseOnSurface = RhythmInverseOnSurfaceLight,
        inversePrimary = RhythmInversePrimaryLight,
    )

val RhythmDarkColorScheme: ColorScheme =
    darkColorScheme(
        primary = RhythmPrimaryDark,
        onPrimary = RhythmOnPrimaryDark,
        primaryContainer = RhythmPrimaryContainerDark,
        onPrimaryContainer = RhythmOnPrimaryContainerDark,
        secondary = RhythmSecondaryDark,
        onSecondary = RhythmOnSecondaryDark,
        secondaryContainer = RhythmSecondaryContainerDark,
        onSecondaryContainer = RhythmOnSecondaryContainerDark,
        tertiary = RhythmTertiaryDark,
        onTertiary = RhythmOnTertiaryDark,
        tertiaryContainer = RhythmTertiaryContainerDark,
        onTertiaryContainer = RhythmOnTertiaryContainerDark,
        error = RhythmErrorDark,
        onError = RhythmOnErrorDark,
        errorContainer = RhythmErrorContainerDark,
        onErrorContainer = RhythmOnErrorContainerDark,
        background = RhythmBackgroundDark,
        onBackground = RhythmOnBackgroundDark,
        surface = RhythmSurfaceDark,
        onSurface = RhythmOnSurfaceDark,
        surfaceVariant = RhythmSurfaceVariantDark,
        onSurfaceVariant = RhythmOnSurfaceVariantDark,
        outline = RhythmOutlineDark,
        outlineVariant = RhythmOutlineVariantDark,
        surfaceContainerLowest = RhythmSurfaceContainerLowestDark,
        surfaceContainerLow = RhythmSurfaceContainerLowDark,
        surfaceContainer = RhythmSurfaceContainerDark,
        surfaceContainerHigh = RhythmSurfaceContainerHighDark,
        surfaceContainerHighest = RhythmSurfaceContainerHighestDark,
        inverseSurface = RhythmInverseSurfaceDark,
        inverseOnSurface = RhythmInverseOnSurfaceDark,
        inversePrimary = RhythmInversePrimaryDark,
    )

/**
 * Metadata and palette configuration for a Rhythm color scheme preset.
 */
data class RhythmThemePresetDefinition(
    val name: String,
    val titleRes: StringResource,
    val descriptionRes: StringResource,
    val seedColor: Color,
    val paletteStyle: ThemePaletteStyle = ThemePaletteStyle.VIBRANT,
)

/**
 * UI-ready summary of a generated Rhythm color scheme preset for pickers and previews.
 */
data class RhythmColorSchemeOption(
    val name: String,
    val titleRes: StringResource,
    val descriptionRes: StringResource,
    val primaryColor: Color,
    val secondaryColor: Color,
    val tertiaryColor: Color,
)

val RhythmPresetThemes: List<RhythmThemePresetDefinition> =
    listOf(
        RhythmThemePresetDefinition(
            name = "Default",
            titleRes = Res.string.rhythm_color_scheme_default_title,
            descriptionRes = Res.string.rhythm_color_scheme_default_desc,
            seedColor = RhythmPresetDefaultSeed,
            paletteStyle = ThemePaletteStyle.TONAL_SPOT,
        ),
        RhythmThemePresetDefinition(
            name = "Warm",
            titleRes = Res.string.rhythm_color_scheme_warm_title,
            descriptionRes = Res.string.rhythm_color_scheme_warm_desc,
            seedColor = RhythmPresetWarmSeed,
            paletteStyle = ThemePaletteStyle.VIBRANT,
        ),
        RhythmThemePresetDefinition(
            name = "Cool",
            titleRes = Res.string.rhythm_color_scheme_cool_title,
            descriptionRes = Res.string.rhythm_color_scheme_cool_desc,
            seedColor = RhythmPresetCoolSeed,
            paletteStyle = ThemePaletteStyle.VIBRANT,
        ),
        RhythmThemePresetDefinition(
            name = "Forest",
            titleRes = Res.string.rhythm_color_scheme_forest_title,
            descriptionRes = Res.string.rhythm_color_scheme_forest_desc,
            seedColor = RhythmPresetForestSeed,
            paletteStyle = ThemePaletteStyle.TONAL_SPOT,
        ),
        RhythmThemePresetDefinition(
            name = "Rose",
            titleRes = Res.string.rhythm_color_scheme_rose_title,
            descriptionRes = Res.string.rhythm_color_scheme_rose_desc,
            seedColor = RhythmPresetRoseSeed,
            paletteStyle = ThemePaletteStyle.VIBRANT,
        ),
        RhythmThemePresetDefinition(
            name = "Monochrome",
            titleRes = Res.string.rhythm_color_scheme_monochrome_title,
            descriptionRes = Res.string.rhythm_color_scheme_monochrome_desc,
            seedColor = RhythmPresetMonochromeSeed,
            paletteStyle = ThemePaletteStyle.MONOCHROME,
        ),
        RhythmThemePresetDefinition(
            name = "Lavender",
            titleRes = Res.string.rhythm_color_scheme_lavender_title,
            descriptionRes = Res.string.rhythm_color_scheme_lavender_desc,
            seedColor = RhythmPresetLavenderSeed,
            paletteStyle = ThemePaletteStyle.EXPRESSIVE,
        ),
        RhythmThemePresetDefinition(
            name = "Ocean",
            titleRes = Res.string.rhythm_color_scheme_ocean_title,
            descriptionRes = Res.string.rhythm_color_scheme_ocean_desc,
            seedColor = RhythmPresetOceanSeed,
            paletteStyle = ThemePaletteStyle.VIBRANT,
        ),
        RhythmThemePresetDefinition(
            name = "Aurora",
            titleRes = Res.string.rhythm_color_scheme_aurora_title,
            descriptionRes = Res.string.rhythm_color_scheme_aurora_desc,
            seedColor = RhythmPresetAuroraSeed,
            paletteStyle = ThemePaletteStyle.VIBRANT,
        ),
        RhythmThemePresetDefinition(
            name = "Amber",
            titleRes = Res.string.rhythm_color_scheme_amber_title,
            descriptionRes = Res.string.rhythm_color_scheme_amber_desc,
            seedColor = RhythmPresetAmberSeed,
            paletteStyle = ThemePaletteStyle.VIBRANT,
        ),
        RhythmThemePresetDefinition(
            name = "Crimson",
            titleRes = Res.string.rhythm_color_scheme_crimson_title,
            descriptionRes = Res.string.rhythm_color_scheme_crimson_desc,
            seedColor = RhythmPresetCrimsonSeed,
            paletteStyle = ThemePaletteStyle.VIBRANT,
        ),
        RhythmThemePresetDefinition(
            name = "Emerald",
            titleRes = Res.string.rhythm_color_scheme_emerald_title,
            descriptionRes = Res.string.rhythm_color_scheme_emerald_desc,
            seedColor = RhythmPresetEmeraldSeed,
            paletteStyle = ThemePaletteStyle.VIBRANT,
        ),
        RhythmThemePresetDefinition(
            name = "Mint",
            titleRes = Res.string.rhythm_color_scheme_mint_title,
            descriptionRes = Res.string.rhythm_color_scheme_mint_desc,
            seedColor = RhythmPresetMintSeed,
            paletteStyle = ThemePaletteStyle.EXPRESSIVE,
        ),
    )

private val rhythmPresetThemesMap = RhythmPresetThemes.associateBy(RhythmThemePresetDefinition::name)

/**
 * Resolves (contrastLevel, chromaMultiplier) matching Rhythm's intensity tiers.
 */
fun resolveRhythmIntensity(themeIntensity: String): Pair<Double, Double> =
    when (themeIntensity.uppercase()) {
        "VIVID" -> 0.22 to 1.25
        "MEDIUM" -> 0.12 to 1.12
        else -> 0.0 to 1.0
    }

/**
 * Parses a `"custom_<hex>"` preset identifier and builds its scheme through Metrolist's multiplatform color generator.
 */
fun parseRhythmCustomColorScheme(
    schemeName: String,
    darkTheme: Boolean,
    themeIntensity: String = "STANDARD",
    systemContrast: Double = 0.0,
): ColorScheme? {
    if (!schemeName.startsWith("custom_")) return null
    val hexPart =
        schemeName
            .split("_")
            .getOrNull(1)
            ?.takeIf { it.isNotBlank() }
            ?: return null
    val rgb = hexPart.take(6).toLongOrNull(16) ?: return null
    val seedColor = Color(0xFF000000L or rgb)
    val (intensityContrast, _) = resolveRhythmIntensity(themeIntensity)
    return themeColorScheme(
        seedColor = seedColor,
        isDark = darkTheme,
        paletteStyle = ThemePaletteStyle.TONAL_SPOT,
        contrastLevel = maxOf(systemContrast, intensityContrast),
    )
}

/**
 * Resolves a named Rhythm preset (or custom hex seed) into a Material 3 [ColorScheme].
 */
fun resolveRhythmColorScheme(
    schemeName: String,
    darkTheme: Boolean,
    themeIntensity: String = "STANDARD",
    systemContrast: Double = 0.0,
): ColorScheme {
    parseRhythmCustomColorScheme(schemeName, darkTheme, themeIntensity, systemContrast)?.let { return it }

    val preset = rhythmPresetThemesMap[schemeName]
    val (intensityContrast, _) = resolveRhythmIntensity(themeIntensity)
    val effectiveContrast = maxOf(systemContrast, intensityContrast)

    if (preset == null || (preset.name == "Default" && effectiveContrast <= 0.0)) {
        return if (darkTheme) RhythmDarkColorScheme else RhythmLightColorScheme
    }

    return themeColorScheme(
        seedColor = preset.seedColor,
        isDark = darkTheme,
        paletteStyle = preset.paletteStyle,
        contrastLevel = effectiveContrast,
    )
}

/**
 * Builds the full list of previewable preset options for Rhythm theme pickers.
 */
fun getRhythmPresetColorSchemeOptions(
    darkTheme: Boolean = false,
    themeIntensity: String = "STANDARD",
): List<RhythmColorSchemeOption> =
    RhythmPresetThemes.map { preset ->
        val scheme = resolveRhythmColorScheme(preset.name, darkTheme, themeIntensity)
        RhythmColorSchemeOption(
            name = preset.name,
            titleRes = preset.titleRes,
            descriptionRes = preset.descriptionRes,
            primaryColor = scheme.primary,
            secondaryColor = scheme.secondary,
            tertiaryColor = scheme.tertiary,
        )
    }

/**
 * Applies Rhythm's Expressive Color Set surface hierarchy before optional pure-black overrides.
 */
fun applyRhythmExpressiveColors(
    baseScheme: ColorScheme,
    darkTheme: Boolean,
): ColorScheme =
    if (darkTheme) {
        baseScheme.copy(
            background = baseScheme.surfaceContainerLowest,
            surface = baseScheme.surfaceContainerLowest,
        )
    } else {
        baseScheme.copy(
            background = baseScheme.surfaceContainerLow,
            surface = baseScheme.surfaceContainerLow,
            surfaceContainerLowest = Color.White,
            surfaceContainer = Color.White,
        )
    }
