/**
 * Metrolist Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

package com.metrolist.android.ui.theme

import android.content.Context
import android.graphics.Typeface
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import com.metrolist.android.R
import com.metrolist.android.utils.AppFontManager
import com.metrolist.android.utils.QuickFontManager
import com.metrolist.shared.settings.FontOption
import com.metrolist.shared.settings.Settings
import com.metrolist.shared.ui.theme.MetrolistTypography
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

const val RHYTHM_GEOM_FONT_ID = "rhythm_geom"

private val geomFontFamily: FontFamily by lazy {
    FontFamily(Font(R.font.geom))
}

@Composable
fun getAppTypography(): Typography {
    val context = LocalContext.current
    val appFont = Settings.shared.appFont
    val customFontFile = Settings.shared.androidCustomFontFile
    val activeFontId = Settings.shared.androidActiveFontId
    val rhythmUseGeomFont = Settings.shared.rhythmUseGeomFont
    val rhythmFontFamily = Settings.shared.rhythmFontFamily
    val initialFont =
        resolveInitialFontFamily(
            appFont = appFont,
            customFontFile = customFontFile,
            activeFontId = activeFontId,
            rhythmUseGeomFont = rhythmUseGeomFont,
            rhythmFontFamily = rhythmFontFamily,
        )
    val font by produceState(
        initialValue = initialFont,
        appFont,
        customFontFile,
        activeFontId,
        rhythmUseGeomFont,
        rhythmFontFamily,
    ) {
        value =
            withContext(Dispatchers.IO) {
                resolveFontFamily(
                    context = context,
                    appFont = appFont,
                    customFontFile = customFontFile,
                    activeFontId = activeFontId,
                    rhythmUseGeomFont = rhythmUseGeomFont,
                    rhythmFontFamily = rhythmFontFamily,
                )
            }
    }
    val typography = MetrolistTypography()

    return Typography(
        fontFamily = font,
        displayLarge = typography.displayLarge.copy(fontFamily = font),
        displayMedium = typography.displayMedium.copy(fontFamily = font),
        displaySmall = typography.displaySmall.copy(fontFamily = font),
        headlineLarge = typography.headlineLarge.copy(fontFamily = font),
        headlineMedium = typography.headlineMedium.copy(fontFamily = font),
        headlineSmall = typography.headlineSmall.copy(fontFamily = font),
        titleLarge = typography.titleLarge.copy(fontFamily = font),
        titleMedium = typography.titleMedium.copy(fontFamily = font),
        titleSmall = typography.titleSmall.copy(fontFamily = font),
        bodyLarge = typography.bodyLarge.copy(fontFamily = font),
        bodyMedium = typography.bodyMedium.copy(fontFamily = font),
        bodySmall = typography.bodySmall.copy(fontFamily = font),
        labelLarge = typography.labelLarge.copy(fontFamily = font),
        labelMedium = typography.labelMedium.copy(fontFamily = font),
        labelSmall = typography.labelSmall.copy(fontFamily = font),
    )
}

private fun resolveInitialFontFamily(
    appFont: FontOption,
    customFontFile: String,
    activeFontId: String,
    rhythmUseGeomFont: Boolean,
    rhythmFontFamily: String,
): FontFamily =
    when {
        activeFontId == RHYTHM_GEOM_FONT_ID -> {
            geomFontFamily
        }

        activeFontId.isEmpty() && appFont == FontOption.SYSTEM && customFontFile.isBlank() -> {
            resolveRhythmFontFamily(rhythmUseGeomFont, rhythmFontFamily)
        }

        else -> {
            FontFamily.Default
        }
    }

private fun resolveFontFamily(
    context: Context,
    appFont: FontOption,
    customFontFile: String,
    activeFontId: String,
    rhythmUseGeomFont: Boolean,
    rhythmFontFamily: String,
): FontFamily {
    when (activeFontId) {
        QuickFontManager.SYSTEM_ID -> {
            return FontFamily.Default
        }

        QuickFontManager.CUSTOM_ID -> {
            return AppFontManager.loadFontFamily(context, customFontFile)
        }

        RHYTHM_GEOM_FONT_ID -> {
            return geomFontFamily
        }

        else -> {
            if (QuickFontManager.isSupportedId(activeFontId)) {
                return QuickFontManager.loadFontFamily(context, activeFontId)
            }
        }
    }

    if (activeFontId.isNotEmpty()) return FontFamily.Default

    if (appFont == FontOption.GOOGLE_SANS) {
        return QuickFontManager.loadFontFamily(context, QuickFontManager.GOOGLE_SANS_ID)
    }

    if (customFontFile.isNotBlank()) {
        val customFont = AppFontManager.loadFontFamily(context, customFontFile)
        if (customFont != FontFamily.Default) return customFont
    }

    return resolveRhythmFontFamily(rhythmUseGeomFont, rhythmFontFamily)
}

fun resolveRhythmFontFamily(
    useGeomFont: Boolean = Settings.shared.rhythmUseGeomFont,
    fontName: String = Settings.shared.rhythmFontFamily,
): FontFamily {
    if (!useGeomFont && fontName == "Geom") return FontFamily.Default
    return when (fontName) {
        "Slate", "Classic" -> {
            FontFamily.Serif
        }

        "JetBrains", "Typewriter" -> {
            FontFamily.Monospace
        }

        "Inter", "Modern" -> {
            FontFamily.SansSerif
        }

        "Quicksand", "Playful", "Casual" -> {
            val roundedTypeface =
                runCatching { Typeface.create("sans-serif-rounded", Typeface.NORMAL) }.getOrNull()
                    ?: runCatching { Typeface.create("casual", Typeface.NORMAL) }.getOrNull()
                    ?: Typeface.SANS_SERIF
            FontFamily(roundedTypeface)
        }

        "System" -> {
            FontFamily.Default
        }

        "Geom", "Default" -> {
            if (useGeomFont) geomFontFamily else FontFamily.Default
        }

        else -> {
            if (useGeomFont) geomFontFamily else FontFamily.Default
        }
    }
}
