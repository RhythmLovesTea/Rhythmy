/*
 * Metrolist Project (C) 2026
 * Adapted from Rhythm UI shape tokens (GPL-3.0)
 */

package com.metrolist.android.ui.rhythm.theme

import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

/**
 * Rhythm's Material 3 Expressive base shape scale.
 */
val RhythmShapes =
    Shapes(
        extraSmall = RoundedCornerShape(8.dp),
        small = RoundedCornerShape(12.dp),
        medium = RoundedCornerShape(16.dp),
        large = RoundedCornerShape(24.dp),
        extraLarge = RoundedCornerShape(32.dp),
    )

/**
 * Expressive squircle and asymmetric sheet tokens matching Rhythm's UI language.
 */
object RhythmExpressiveShapeTokens {
    val Full = CircleShape

    val ExtraLarge = RoundedCornerShape(32.dp)
    val Large = RoundedCornerShape(28.dp)
    val Medium = RoundedCornerShape(20.dp)
    val Small = RoundedCornerShape(14.dp)
    val ExtraSmall = RoundedCornerShape(10.dp)

    val TopSheet =
        RoundedCornerShape(
            topStart = 0.dp,
            topEnd = 0.dp,
            bottomStart = 28.dp,
            bottomEnd = 28.dp,
        )

    val BottomSheet =
        RoundedCornerShape(
            topStart = 28.dp,
            topEnd = 28.dp,
            bottomStart = 0.dp,
            bottomEnd = 0.dp,
        )

    val StartSheet =
        RoundedCornerShape(
            topStart = 0.dp,
            topEnd = 28.dp,
            bottomStart = 0.dp,
            bottomEnd = 28.dp,
        )

    val EndSheet =
        RoundedCornerShape(
            topStart = 28.dp,
            topEnd = 0.dp,
            bottomStart = 28.dp,
            bottomEnd = 0.dp,
        )
}

/**
 * Component-level shape tokens matching Rhythm's players, cards, and navigation chrome.
 */
object RhythmMusicShapes {
    val PlayerCard = RoundedCornerShape(28.dp)
    val PlayerControls = CircleShape
    val MiniPlayer =
        RoundedCornerShape(
            topStart = 24.dp,
            topEnd = 24.dp,
            bottomStart = 0.dp,
            bottomEnd = 0.dp,
        )
    val MiniPlayerFloating = RoundedCornerShape(24.dp)

    val AlbumCover = RoundedCornerShape(16.dp)
    val AlbumCoverLarge = RoundedCornerShape(20.dp)
    val AlbumCoverSmall = RoundedCornerShape(12.dp)

    val PlaylistCard = RoundedCornerShape(20.dp)
    val SongCard = RoundedCornerShape(16.dp)
    val ArtistCard = RoundedCornerShape(24.dp)
    val StatCard = RoundedCornerShape(20.dp)

    val SearchBar = CircleShape
    val TextField = RoundedCornerShape(16.dp)

    val NavBarIndicator = CircleShape
    val NavBarContainer =
        RoundedCornerShape(
            topStart = 28.dp,
            topEnd = 28.dp,
            bottomStart = 0.dp,
            bottomEnd = 0.dp,
        )

    val Chip = CircleShape
    val Badge = RoundedCornerShape(8.dp)
    val Tag = RoundedCornerShape(12.dp)

    val ButtonPill = CircleShape
    val ButtonRounded = RoundedCornerShape(16.dp)
    val IconButton = CircleShape

    val Dialog = RoundedCornerShape(28.dp)
    val BottomSheet =
        RoundedCornerShape(
            topStart = 28.dp,
            topEnd = 28.dp,
            bottomStart = 0.dp,
            bottomEnd = 0.dp,
        )

    val ProgressTrack = CircleShape
    val Slider = CircleShape
}
