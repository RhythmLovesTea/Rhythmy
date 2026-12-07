/*
 * Metrolist Project (C) 2026
 * Adapted from Rhythm Expressive Shapes (GPL-3.0)
 */

@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package com.metrolist.android.ui.rhythm.theme

import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialShapes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Matrix
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.asComposePath
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.graphics.shapes.RoundedPolygon
import androidx.graphics.shapes.toPath
import com.metrolist.shared.generated.resources.Res
import com.metrolist.shared.generated.resources.rhythm_shape_arch
import com.metrolist.shared.generated.resources.rhythm_shape_arrow
import com.metrolist.shared.generated.resources.rhythm_shape_boom
import com.metrolist.shared.generated.resources.rhythm_shape_bun
import com.metrolist.shared.generated.resources.rhythm_shape_burst
import com.metrolist.shared.generated.resources.rhythm_shape_cat_basic
import com.metrolist.shared.generated.resources.rhythm_shape_cat_cookie
import com.metrolist.shared.generated.resources.rhythm_shape_cat_organic
import com.metrolist.shared.generated.resources.rhythm_shape_cat_pixel
import com.metrolist.shared.generated.resources.rhythm_shape_cat_playful
import com.metrolist.shared.generated.resources.rhythm_shape_cat_special
import com.metrolist.shared.generated.resources.rhythm_shape_cat_whimsical
import com.metrolist.shared.generated.resources.rhythm_shape_circle
import com.metrolist.shared.generated.resources.rhythm_shape_clam_shell
import com.metrolist.shared.generated.resources.rhythm_shape_clover_4_leaf
import com.metrolist.shared.generated.resources.rhythm_shape_clover_8_leaf
import com.metrolist.shared.generated.resources.rhythm_shape_cookie_12
import com.metrolist.shared.generated.resources.rhythm_shape_cookie_4
import com.metrolist.shared.generated.resources.rhythm_shape_cookie_6
import com.metrolist.shared.generated.resources.rhythm_shape_cookie_7
import com.metrolist.shared.generated.resources.rhythm_shape_cookie_9
import com.metrolist.shared.generated.resources.rhythm_shape_diamond
import com.metrolist.shared.generated.resources.rhythm_shape_fan
import com.metrolist.shared.generated.resources.rhythm_shape_flower
import com.metrolist.shared.generated.resources.rhythm_shape_gem
import com.metrolist.shared.generated.resources.rhythm_shape_ghostish
import com.metrolist.shared.generated.resources.rhythm_shape_heart
import com.metrolist.shared.generated.resources.rhythm_shape_oval
import com.metrolist.shared.generated.resources.rhythm_shape_pentagon
import com.metrolist.shared.generated.resources.rhythm_shape_pill
import com.metrolist.shared.generated.resources.rhythm_shape_pixel_circle
import com.metrolist.shared.generated.resources.rhythm_shape_pixel_triangle
import com.metrolist.shared.generated.resources.rhythm_shape_preset_custom_desc
import com.metrolist.shared.generated.resources.rhythm_shape_preset_custom_title
import com.metrolist.shared.generated.resources.rhythm_shape_preset_default_desc
import com.metrolist.shared.generated.resources.rhythm_shape_preset_default_title
import com.metrolist.shared.generated.resources.rhythm_shape_preset_friendly_desc
import com.metrolist.shared.generated.resources.rhythm_shape_preset_friendly_title
import com.metrolist.shared.generated.resources.rhythm_shape_preset_geometric_desc
import com.metrolist.shared.generated.resources.rhythm_shape_preset_geometric_title
import com.metrolist.shared.generated.resources.rhythm_shape_preset_modern_desc
import com.metrolist.shared.generated.resources.rhythm_shape_preset_modern_title
import com.metrolist.shared.generated.resources.rhythm_shape_preset_organic_desc
import com.metrolist.shared.generated.resources.rhythm_shape_preset_organic_title
import com.metrolist.shared.generated.resources.rhythm_shape_preset_playful_desc
import com.metrolist.shared.generated.resources.rhythm_shape_preset_playful_title
import com.metrolist.shared.generated.resources.rhythm_shape_preset_retro_desc
import com.metrolist.shared.generated.resources.rhythm_shape_preset_retro_title
import com.metrolist.shared.generated.resources.rhythm_shape_puffy
import com.metrolist.shared.generated.resources.rhythm_shape_puffy_diamond
import com.metrolist.shared.generated.resources.rhythm_shape_semi_circle
import com.metrolist.shared.generated.resources.rhythm_shape_slanted
import com.metrolist.shared.generated.resources.rhythm_shape_soft_boom
import com.metrolist.shared.generated.resources.rhythm_shape_soft_burst
import com.metrolist.shared.generated.resources.rhythm_shape_square
import com.metrolist.shared.generated.resources.rhythm_shape_sunny
import com.metrolist.shared.generated.resources.rhythm_shape_target_album_art_desc
import com.metrolist.shared.generated.resources.rhythm_shape_target_album_art_title
import com.metrolist.shared.generated.resources.rhythm_shape_target_artist_art_desc
import com.metrolist.shared.generated.resources.rhythm_shape_target_artist_art_title
import com.metrolist.shared.generated.resources.rhythm_shape_target_mini_player_desc
import com.metrolist.shared.generated.resources.rhythm_shape_target_mini_player_title
import com.metrolist.shared.generated.resources.rhythm_shape_target_player_art_desc
import com.metrolist.shared.generated.resources.rhythm_shape_target_player_art_title
import com.metrolist.shared.generated.resources.rhythm_shape_target_player_controls_desc
import com.metrolist.shared.generated.resources.rhythm_shape_target_player_controls_title
import com.metrolist.shared.generated.resources.rhythm_shape_target_playlist_art_desc
import com.metrolist.shared.generated.resources.rhythm_shape_target_playlist_art_title
import com.metrolist.shared.generated.resources.rhythm_shape_target_song_art_desc
import com.metrolist.shared.generated.resources.rhythm_shape_target_song_art_title
import com.metrolist.shared.generated.resources.rhythm_shape_triangle
import com.metrolist.shared.generated.resources.rhythm_shape_very_sunny
import com.metrolist.shared.settings.Settings
import org.jetbrains.compose.resources.StringResource

/**
 * Grouping categories for the expressive Material 3 shape picker.
 */
enum class RhythmShapeCategory(
    val labelRes: StringResource,
) {
    BASIC(Res.string.rhythm_shape_cat_basic),
    ORGANIC(Res.string.rhythm_shape_cat_organic),
    PLAYFUL(Res.string.rhythm_shape_cat_playful),
    COOKIE(Res.string.rhythm_shape_cat_cookie),
    WHIMSICAL(Res.string.rhythm_shape_cat_whimsical),
    SPECIAL(Res.string.rhythm_shape_cat_special),
    PIXEL(Res.string.rhythm_shape_cat_pixel),
}

/**
 * All 35 Material 3 Expressive polygon shapes available across Rhythm UI surfaces.
 */
enum class ExpressiveMaterialShape(
    val labelRes: StringResource,
    val category: RhythmShapeCategory,
) {
    CIRCLE(Res.string.rhythm_shape_circle, RhythmShapeCategory.BASIC),
    SQUARE(Res.string.rhythm_shape_square, RhythmShapeCategory.BASIC),
    OVAL(Res.string.rhythm_shape_oval, RhythmShapeCategory.BASIC),
    PILL(Res.string.rhythm_shape_pill, RhythmShapeCategory.BASIC),
    DIAMOND(Res.string.rhythm_shape_diamond, RhythmShapeCategory.BASIC),
    TRIANGLE(Res.string.rhythm_shape_triangle, RhythmShapeCategory.BASIC),
    PENTAGON(Res.string.rhythm_shape_pentagon, RhythmShapeCategory.BASIC),

    FLOWER(Res.string.rhythm_shape_flower, RhythmShapeCategory.ORGANIC),
    CLOVER_4_LEAF(Res.string.rhythm_shape_clover_4_leaf, RhythmShapeCategory.ORGANIC),
    CLOVER_8_LEAF(Res.string.rhythm_shape_clover_8_leaf, RhythmShapeCategory.ORGANIC),
    HEART(Res.string.rhythm_shape_heart, RhythmShapeCategory.ORGANIC),

    BOOM(Res.string.rhythm_shape_boom, RhythmShapeCategory.PLAYFUL),
    SOFT_BOOM(Res.string.rhythm_shape_soft_boom, RhythmShapeCategory.PLAYFUL),
    BURST(Res.string.rhythm_shape_burst, RhythmShapeCategory.PLAYFUL),
    SOFT_BURST(Res.string.rhythm_shape_soft_burst, RhythmShapeCategory.PLAYFUL),
    SUNNY(Res.string.rhythm_shape_sunny, RhythmShapeCategory.PLAYFUL),
    VERY_SUNNY(Res.string.rhythm_shape_very_sunny, RhythmShapeCategory.PLAYFUL),

    COOKIE_4(Res.string.rhythm_shape_cookie_4, RhythmShapeCategory.COOKIE),
    COOKIE_6(Res.string.rhythm_shape_cookie_6, RhythmShapeCategory.COOKIE),
    COOKIE_7(Res.string.rhythm_shape_cookie_7, RhythmShapeCategory.COOKIE),
    COOKIE_9(Res.string.rhythm_shape_cookie_9, RhythmShapeCategory.COOKIE),
    COOKIE_12(Res.string.rhythm_shape_cookie_12, RhythmShapeCategory.COOKIE),

    GHOSTISH(Res.string.rhythm_shape_ghostish, RhythmShapeCategory.WHIMSICAL),
    PUFFY(Res.string.rhythm_shape_puffy, RhythmShapeCategory.WHIMSICAL),
    PUFFY_DIAMOND(Res.string.rhythm_shape_puffy_diamond, RhythmShapeCategory.WHIMSICAL),
    BUN(Res.string.rhythm_shape_bun, RhythmShapeCategory.WHIMSICAL),
    FAN(Res.string.rhythm_shape_fan, RhythmShapeCategory.WHIMSICAL),
    ARROW(Res.string.rhythm_shape_arrow, RhythmShapeCategory.WHIMSICAL),

    ARCH(Res.string.rhythm_shape_arch, RhythmShapeCategory.SPECIAL),
    CLAM_SHELL(Res.string.rhythm_shape_clam_shell, RhythmShapeCategory.SPECIAL),
    GEM(Res.string.rhythm_shape_gem, RhythmShapeCategory.SPECIAL),
    SEMI_CIRCLE(Res.string.rhythm_shape_semi_circle, RhythmShapeCategory.SPECIAL),
    SLANTED(Res.string.rhythm_shape_slanted, RhythmShapeCategory.SPECIAL),

    PIXEL_CIRCLE(Res.string.rhythm_shape_pixel_circle, RhythmShapeCategory.PIXEL),
    PIXEL_TRIANGLE(Res.string.rhythm_shape_pixel_triangle, RhythmShapeCategory.PIXEL),
    ;

    fun getRoundedPolygon(): RoundedPolygon =
        when (this) {
            CIRCLE -> MaterialShapes.Circle
            SQUARE -> MaterialShapes.Square
            OVAL -> MaterialShapes.Oval
            PILL -> MaterialShapes.Pill
            DIAMOND -> MaterialShapes.Diamond
            TRIANGLE -> MaterialShapes.Triangle
            PENTAGON -> MaterialShapes.Pentagon
            FLOWER -> MaterialShapes.Flower
            CLOVER_4_LEAF -> MaterialShapes.Clover4Leaf
            CLOVER_8_LEAF -> MaterialShapes.Clover8Leaf
            HEART -> MaterialShapes.Heart
            BOOM -> MaterialShapes.Boom
            SOFT_BOOM -> MaterialShapes.SoftBoom
            BURST -> MaterialShapes.Burst
            SOFT_BURST -> MaterialShapes.SoftBurst
            SUNNY -> MaterialShapes.Sunny
            VERY_SUNNY -> MaterialShapes.VerySunny
            COOKIE_4 -> MaterialShapes.Cookie4Sided
            COOKIE_6 -> MaterialShapes.Cookie6Sided
            COOKIE_7 -> MaterialShapes.Cookie7Sided
            COOKIE_9 -> MaterialShapes.Cookie9Sided
            COOKIE_12 -> MaterialShapes.Cookie12Sided
            GHOSTISH -> MaterialShapes.Ghostish
            PUFFY -> MaterialShapes.Puffy
            PUFFY_DIAMOND -> MaterialShapes.PuffyDiamond
            BUN -> MaterialShapes.Bun
            FAN -> MaterialShapes.Fan
            ARROW -> MaterialShapes.Arrow
            ARCH -> MaterialShapes.Arch
            CLAM_SHELL -> MaterialShapes.ClamShell
            GEM -> MaterialShapes.Gem
            SEMI_CIRCLE -> MaterialShapes.SemiCircle
            SLANTED -> MaterialShapes.Slanted
            PIXEL_CIRCLE -> MaterialShapes.PixelCircle
            PIXEL_TRIANGLE -> MaterialShapes.PixelTriangle
        }
}

/**
 * UI slots whose clip shape is configurable via [Settings.shared].
 */
enum class ExpressiveShapeTarget(
    val titleRes: StringResource,
    val descriptionRes: StringResource,
) {
    ALBUM_ART(Res.string.rhythm_shape_target_album_art_title, Res.string.rhythm_shape_target_album_art_desc),
    PLAYER_ART(Res.string.rhythm_shape_target_player_art_title, Res.string.rhythm_shape_target_player_art_desc),
    SONG_ART(Res.string.rhythm_shape_target_song_art_title, Res.string.rhythm_shape_target_song_art_desc),
    PLAYLIST_ART(Res.string.rhythm_shape_target_playlist_art_title, Res.string.rhythm_shape_target_playlist_art_desc),
    ARTIST_ART(Res.string.rhythm_shape_target_artist_art_title, Res.string.rhythm_shape_target_artist_art_desc),
    PLAYER_CONTROLS(
        Res.string.rhythm_shape_target_player_controls_title,
        Res.string.rhythm_shape_target_player_controls_desc,
    ),
    MINI_PLAYER(Res.string.rhythm_shape_target_mini_player_title, Res.string.rhythm_shape_target_mini_player_desc),
}

/**
 * Curated bundles of expressive shapes mapped across [ExpressiveShapeTarget]s.
 */
enum class RhythmShapePreset(
    val titleRes: StringResource,
    val descriptionRes: StringResource,
) {
    DEFAULT(Res.string.rhythm_shape_preset_default_title, Res.string.rhythm_shape_preset_default_desc),
    FRIENDLY(Res.string.rhythm_shape_preset_friendly_title, Res.string.rhythm_shape_preset_friendly_desc),
    MODERN(Res.string.rhythm_shape_preset_modern_title, Res.string.rhythm_shape_preset_modern_desc),
    PLAYFUL(Res.string.rhythm_shape_preset_playful_title, Res.string.rhythm_shape_preset_playful_desc),
    ORGANIC(Res.string.rhythm_shape_preset_organic_title, Res.string.rhythm_shape_preset_organic_desc),
    GEOMETRIC(Res.string.rhythm_shape_preset_geometric_title, Res.string.rhythm_shape_preset_geometric_desc),
    RETRO(Res.string.rhythm_shape_preset_retro_title, Res.string.rhythm_shape_preset_retro_desc),
    CUSTOM(Res.string.rhythm_shape_preset_custom_title, Res.string.rhythm_shape_preset_custom_desc),
}

object RhythmExpressiveShapePresets {
    val Default: Map<ExpressiveShapeTarget, ExpressiveMaterialShape> =
        mapOf(
            ExpressiveShapeTarget.ALBUM_ART to ExpressiveMaterialShape.GHOSTISH,
            ExpressiveShapeTarget.PLAYER_ART to ExpressiveMaterialShape.BUN,
            ExpressiveShapeTarget.SONG_ART to ExpressiveMaterialShape.CLOVER_8_LEAF,
            ExpressiveShapeTarget.PLAYLIST_ART to ExpressiveMaterialShape.CLOVER_4_LEAF,
            ExpressiveShapeTarget.ARTIST_ART to ExpressiveMaterialShape.PIXEL_CIRCLE,
            ExpressiveShapeTarget.PLAYER_CONTROLS to ExpressiveMaterialShape.SUNNY,
            ExpressiveShapeTarget.MINI_PLAYER to ExpressiveMaterialShape.COOKIE_4,
        )

    val Friendly: Map<ExpressiveShapeTarget, ExpressiveMaterialShape> =
        mapOf(
            ExpressiveShapeTarget.ALBUM_ART to ExpressiveMaterialShape.CLOVER_8_LEAF,
            ExpressiveShapeTarget.PLAYER_ART to ExpressiveMaterialShape.SOFT_BURST,
            ExpressiveShapeTarget.SONG_ART to ExpressiveMaterialShape.COOKIE_6,
            ExpressiveShapeTarget.PLAYLIST_ART to ExpressiveMaterialShape.CLOVER_8_LEAF,
            ExpressiveShapeTarget.ARTIST_ART to ExpressiveMaterialShape.CIRCLE,
            ExpressiveShapeTarget.PLAYER_CONTROLS to ExpressiveMaterialShape.HEART,
            ExpressiveShapeTarget.MINI_PLAYER to ExpressiveMaterialShape.OVAL,
        )

    val Modern: Map<ExpressiveShapeTarget, ExpressiveMaterialShape> =
        mapOf(
            ExpressiveShapeTarget.ALBUM_ART to ExpressiveMaterialShape.SLANTED,
            ExpressiveShapeTarget.PLAYER_ART to ExpressiveMaterialShape.GEM,
            ExpressiveShapeTarget.SONG_ART to ExpressiveMaterialShape.COOKIE_7,
            ExpressiveShapeTarget.PLAYLIST_ART to ExpressiveMaterialShape.PENTAGON,
            ExpressiveShapeTarget.ARTIST_ART to ExpressiveMaterialShape.CIRCLE,
            ExpressiveShapeTarget.PLAYER_CONTROLS to ExpressiveMaterialShape.DIAMOND,
            ExpressiveShapeTarget.MINI_PLAYER to ExpressiveMaterialShape.SLANTED,
        )

    val Playful: Map<ExpressiveShapeTarget, ExpressiveMaterialShape> =
        mapOf(
            ExpressiveShapeTarget.ALBUM_ART to ExpressiveMaterialShape.FLOWER,
            ExpressiveShapeTarget.PLAYER_ART to ExpressiveMaterialShape.SOFT_BURST,
            ExpressiveShapeTarget.SONG_ART to ExpressiveMaterialShape.COOKIE_6,
            ExpressiveShapeTarget.PLAYLIST_ART to ExpressiveMaterialShape.CLOVER_8_LEAF,
            ExpressiveShapeTarget.ARTIST_ART to ExpressiveMaterialShape.PUFFY,
            ExpressiveShapeTarget.PLAYER_CONTROLS to ExpressiveMaterialShape.SUNNY,
            ExpressiveShapeTarget.MINI_PLAYER to ExpressiveMaterialShape.COOKIE_9,
        )

    val Organic: Map<ExpressiveShapeTarget, ExpressiveMaterialShape> =
        mapOf(
            ExpressiveShapeTarget.ALBUM_ART to ExpressiveMaterialShape.CLOVER_4_LEAF,
            ExpressiveShapeTarget.PLAYER_ART to ExpressiveMaterialShape.FLOWER,
            ExpressiveShapeTarget.SONG_ART to ExpressiveMaterialShape.CLOVER_8_LEAF,
            ExpressiveShapeTarget.PLAYLIST_ART to ExpressiveMaterialShape.BUN,
            ExpressiveShapeTarget.ARTIST_ART to ExpressiveMaterialShape.CIRCLE,
            ExpressiveShapeTarget.PLAYER_CONTROLS to ExpressiveMaterialShape.CLOVER_4_LEAF,
            ExpressiveShapeTarget.MINI_PLAYER to ExpressiveMaterialShape.COOKIE_4,
        )

    val Geometric: Map<ExpressiveShapeTarget, ExpressiveMaterialShape> =
        mapOf(
            ExpressiveShapeTarget.ALBUM_ART to ExpressiveMaterialShape.SQUARE,
            ExpressiveShapeTarget.PLAYER_ART to ExpressiveMaterialShape.DIAMOND,
            ExpressiveShapeTarget.SONG_ART to ExpressiveMaterialShape.SQUARE,
            ExpressiveShapeTarget.PLAYLIST_ART to ExpressiveMaterialShape.PENTAGON,
            ExpressiveShapeTarget.ARTIST_ART to ExpressiveMaterialShape.CIRCLE,
            ExpressiveShapeTarget.PLAYER_CONTROLS to ExpressiveMaterialShape.DIAMOND,
            ExpressiveShapeTarget.MINI_PLAYER to ExpressiveMaterialShape.SQUARE,
        )

    val Retro: Map<ExpressiveShapeTarget, ExpressiveMaterialShape> =
        mapOf(
            ExpressiveShapeTarget.ALBUM_ART to ExpressiveMaterialShape.PIXEL_CIRCLE,
            ExpressiveShapeTarget.PLAYER_ART to ExpressiveMaterialShape.PIXEL_CIRCLE,
            ExpressiveShapeTarget.SONG_ART to ExpressiveMaterialShape.SQUARE,
            ExpressiveShapeTarget.PLAYLIST_ART to ExpressiveMaterialShape.PIXEL_TRIANGLE,
            ExpressiveShapeTarget.ARTIST_ART to ExpressiveMaterialShape.PIXEL_CIRCLE,
            ExpressiveShapeTarget.PLAYER_CONTROLS to ExpressiveMaterialShape.PIXEL_CIRCLE,
            ExpressiveShapeTarget.MINI_PLAYER to ExpressiveMaterialShape.SQUARE,
        )

    fun mapForPreset(preset: RhythmShapePreset): Map<ExpressiveShapeTarget, ExpressiveMaterialShape>? =
        when (preset) {
            RhythmShapePreset.DEFAULT -> Default
            RhythmShapePreset.FRIENDLY -> Friendly
            RhythmShapePreset.MODERN -> Modern
            RhythmShapePreset.PLAYFUL -> Playful
            RhythmShapePreset.ORGANIC -> Organic
            RhythmShapePreset.GEOMETRIC -> Geometric
            RhythmShapePreset.RETRO -> Retro
            RhythmShapePreset.CUSTOM -> null
        }
}

private data class CachedOutline(
    val size: Size,
    val outline: Outline,
)

/**
 * Converts a [RoundedPolygon] into a non-uniformly fitted Compose [Shape].
 * Allocates a fresh [Path] per cached size so Material's internal polygon path is never mutated across layers.
 */
fun RoundedPolygon.toRhythmComposeShape(): Shape {
    val sourcePath = toPath().asComposePath()
    return object : Shape {
        @Volatile
        private var cached: CachedOutline? = null

        override fun createOutline(
            size: Size,
            layoutDirection: LayoutDirection,
            density: Density,
        ): Outline {
            cached?.takeIf { it.size == size }?.let { return it.outline }
            val path = Path().apply { addPath(sourcePath) }
            val bounds = path.getBounds()
            if (size.width > 0f && size.height > 0f && bounds.width > 0f && bounds.height > 0f) {
                val scaleX = size.width / bounds.width
                val scaleY = size.height / bounds.height
                val scaledWidth = bounds.width * scaleX
                val scaledHeight = bounds.height * scaleY
                path.translate(Offset(-bounds.left, -bounds.top))
                path.transform(Matrix().apply { scale(scaleX, scaleY) })
                path.translate(Offset((size.width - scaledWidth) / 2f, (size.height - scaledHeight) / 2f))
                path.getBounds()
            }
            val outline = Outline.Generic(path)
            cached = CachedOutline(size, outline)
            return outline
        }
    }
}

private val shapesById = ExpressiveMaterialShape.entries.associateBy(ExpressiveMaterialShape::name)

fun getRhythmPolygonById(shapeId: String): RoundedPolygon? = shapesById[shapeId]?.getRoundedPolygon()

private fun defaultRhythmShapeForTarget(target: ExpressiveShapeTarget): Shape =
    when (target) {
        ExpressiveShapeTarget.ALBUM_ART -> RoundedCornerShape(28.dp)
        ExpressiveShapeTarget.PLAYER_ART -> RoundedCornerShape(28.dp)
        ExpressiveShapeTarget.SONG_ART -> RoundedCornerShape(16.dp)
        ExpressiveShapeTarget.PLAYLIST_ART -> RoundedCornerShape(20.dp)
        ExpressiveShapeTarget.ARTIST_ART -> CircleShape
        ExpressiveShapeTarget.PLAYER_CONTROLS -> MaterialShapes.Sunny.toRhythmComposeShape()
        ExpressiveShapeTarget.MINI_PLAYER -> RoundedCornerShape(16.dp)
    }

/**
 * Returns `true` when [shape] produces a custom [Outline.Generic] path rather than a
 * convex [RoundedCornerShape] or [RectangleShape].
 */
fun isNonConvexRhythmOutline(shape: Shape): Boolean = shape !is RoundedCornerShape && shape !== RectangleShape

/**
 * Clamps [elevation] to `0.dp` for non-convex expressive polygon shapes because Android HWUI's
 * `SkShadowTessellator::computeConcaveShadow` can stall RenderThread on multi-lobe cubic paths.
 */
fun safeRhythmShadowElevation(
    shape: Shape,
    elevation: Dp,
): Dp = if (isNonConvexRhythmOutline(shape)) 0.dp else elevation

/**
 * Applies [Modifier.shadow] only when [safeRhythmShadowElevation] is positive so custom polygon
 * outlines do not trigger concave HWUI shadow tessellation.
 */
fun Modifier.safeRhythmShadow(
    elevation: Dp,
    shape: Shape,
    clip: Boolean = elevation > 0.dp,
): Modifier {
    val safeElevation = safeRhythmShadowElevation(shape, elevation)
    return if (safeElevation > 0.dp) {
        shadow(elevation = safeElevation, shape = shape, clip = clip)
    } else {
        this
    }
}

@Composable
fun rememberRhythmExpressiveShape(shape: ExpressiveMaterialShape): Shape =
    remember(shape) {
        shape.getRoundedPolygon().toRhythmComposeShape()
    }

@Composable
fun rememberRhythmExpressiveShape(
    shapeId: String,
    fallbackShape: Shape = CircleShape,
): Shape =
    remember(shapeId, fallbackShape) {
        getRhythmPolygonById(shapeId)?.toRhythmComposeShape() ?: fallbackShape
    }

/**
 * Returns the configured Rhythm expressive [Shape] for [target], backed by [Settings.shared].
 */
@Composable
fun rememberRhythmExpressiveShapeFor(
    target: ExpressiveShapeTarget,
    fallbackShape: Shape? = null,
): Shape {
    val enabled = Settings.shared.rhythmExpressiveShapesEnabled
    val shapeId =
        when (target) {
            ExpressiveShapeTarget.ALBUM_ART -> Settings.shared.rhythmExpressiveShapeAlbumArt
            ExpressiveShapeTarget.PLAYER_ART -> Settings.shared.rhythmExpressiveShapePlayerArt
            ExpressiveShapeTarget.SONG_ART -> Settings.shared.rhythmExpressiveShapeSongArt
            ExpressiveShapeTarget.PLAYLIST_ART -> Settings.shared.rhythmExpressiveShapePlaylistArt
            ExpressiveShapeTarget.ARTIST_ART -> Settings.shared.rhythmExpressiveShapeArtistArt
            ExpressiveShapeTarget.PLAYER_CONTROLS -> Settings.shared.rhythmExpressiveShapePlayerControls
            ExpressiveShapeTarget.MINI_PLAYER -> Settings.shared.rhythmExpressiveShapeMiniPlayer
        }

    return remember(enabled, shapeId, target, fallbackShape) {
        if (!enabled) {
            fallbackShape ?: defaultRhythmShapeForTarget(target)
        } else {
            getRhythmPolygonById(shapeId)?.toRhythmComposeShape()
                ?: fallbackShape
                ?: defaultRhythmShapeForTarget(target)
        }
    }
}

object RhythmExpressiveShapeProvider {
    fun getShape(roundedPolygon: RoundedPolygon): Shape = roundedPolygon.toRhythmComposeShape()

    fun getPolygonById(shapeId: String): RoundedPolygon? = getRhythmPolygonById(shapeId)

    fun getShapeById(
        shapeId: String,
        fallback: Shape = CircleShape,
    ): Shape = getRhythmPolygonById(shapeId)?.toRhythmComposeShape() ?: fallback

    fun isValidShapeId(shapeId: String): Boolean = shapeId in shapesById

    fun getAllShapeIds(): List<String> = ExpressiveMaterialShape.entries.map(ExpressiveMaterialShape::name)

    fun applyPreset(preset: RhythmShapePreset) {
        Settings.shared.rhythmExpressiveShapePreset = preset.name
        val mappings = RhythmExpressiveShapePresets.mapForPreset(preset) ?: return
        mappings[ExpressiveShapeTarget.ALBUM_ART]?.let { Settings.shared.rhythmExpressiveShapeAlbumArt = it.name }
        mappings[ExpressiveShapeTarget.PLAYER_ART]?.let { Settings.shared.rhythmExpressiveShapePlayerArt = it.name }
        mappings[ExpressiveShapeTarget.SONG_ART]?.let { Settings.shared.rhythmExpressiveShapeSongArt = it.name }
        mappings[ExpressiveShapeTarget.PLAYLIST_ART]?.let { Settings.shared.rhythmExpressiveShapePlaylistArt = it.name }
        mappings[ExpressiveShapeTarget.ARTIST_ART]?.let { Settings.shared.rhythmExpressiveShapeArtistArt = it.name }
        mappings[ExpressiveShapeTarget.PLAYER_CONTROLS]?.let {
            Settings.shared.rhythmExpressiveShapePlayerControls = it.name
        }
        mappings[ExpressiveShapeTarget.MINI_PLAYER]?.let { Settings.shared.rhythmExpressiveShapeMiniPlayer = it.name }
    }
}
