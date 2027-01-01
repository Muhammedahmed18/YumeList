package com.axiel7.moelist.ui.composables

import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import com.axiel7.moelist.ui.composables.media.MEDIA_POSTER_BIG_WIDTH
import kotlin.math.abs

import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.animation.BoundsTransform
import androidx.compose.animation.EnterExitState
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Shape
import com.axiel7.moelist.data.model.media.MediaType
import com.axiel7.moelist.ui.theme.Motion
import com.axiel7.moelist.ui.theme.ShapePoster

/**
 * Shared element ("hero") transitions between screens.
 *
 * [MainNavigation] wraps the NavDisplay in a `SharedTransitionLayout` and provides
 * [LocalSharedTransitionScope]; each destination that takes part provides its
 * [LocalNavAnimatedVisibilityScope] via [ProvideNavAnimatedScope]. Anything outside that
 * setup (previews, dialogs, the widget) simply gets no transition.
 */
@OptIn(ExperimentalSharedTransitionApi::class)
val LocalSharedTransitionScope = compositionLocalOf<SharedTransitionScope?> { null }

val LocalNavAnimatedVisibilityScope = compositionLocalOf<AnimatedVisibilityScope?> { null }

/**
 * Where a poster lives. Part of the shared key, so the same anime shown in two places at once
 * (e.g. Home's "Today" row and "This season" row, or a details screen and the related row of
 * the next details screen) never produces two posters with the same key.
 */
object PosterSection {
    const val HOME_TODAY = "home_today"
    const val HOME_SEASON = "home_season"
    const val USER_LIST = "user_list"
    const val SEARCH = "search"
    const val RANKING = "ranking"
    const val SEASON_CHART = "season_chart"
    const val CALENDAR = "calendar"
    const val HOME_FOR_YOU = "home_for_you"

    /** Related / franchise rows on the details screen of [mediaId]. */
    fun details(mediaId: Int?) = "details_$mediaId"

    /** Recommendations row on the details screen of [mediaId]. */
    fun detailsRecommendations(mediaId: Int?) = "details_recs_$mediaId"

    /**
     * A part of the Recommendations screen ([part]: "top", "more", a group's seed id...). The
     * same title can be in several parts at once, so each part gets its own section.
     */
    fun recommendations(part: String) = "recommendations_$part"
}

/**
 * Shared-transition key for a poster: section + media type + id.
 *
 * Matching by media (not by image URL) keeps the transition working when the two screens show
 * different image sizes (the Home airing row uses MAL's `medium` image, details uses `large`).
 * The source screen passes the same key to [com.axiel7.moelist.ui.base.navigation.NavActionManager.toMediaDetails],
 * so the details hero uses exactly the key of the poster that was tapped.
 */
fun posterSharedKey(section: String, mediaType: MediaType, mediaId: Int): String =
    "poster:$section:${mediaType.name}:$mediaId"

/**
 * Turns a poster into a shared element: the poster with the same [key] on the source screen and
 * on the details screen fly between each other. A null key (or no navigation scope, e.g. in a
 * preview) means the poster just renders normally.
 *
 * Must be placed *before* the poster's clip (see [com.axiel7.moelist.ui.composables.media.MediaPoster]):
 * during the flight only what's inside this modifier is drawn in the overlay, so a clip placed
 * outside it would be left behind and the poster would fly with square corners.
 */
@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun Modifier.sharedPoster(
    key: String?,
    shape: Shape = ShapePoster,
    // false = this poster only flies in (details hero). Once it has landed it stays part of the
    // page for good: on back it slides away with the page, and a cancelled back swipe can't make it
    // match the list poster again (no flash / jump).
    flyOnExit: Boolean = true,
): Modifier {
    if (key == null) return this
    val sharedScope = LocalSharedTransitionScope.current ?: return this
    val animatedScope = LocalNavAnimatedVisibilityScope.current ?: return this
    val landed = remember { LandedFlag() }
    if (!flyOnExit) {
        val t = animatedScope.transition
        // A back swipe during the flight also lands it, or the poster wouldn't move with its page
        val isSwipedBack = t.targetState == EnterExitState.PostExit &&
            LocalNavMotion.current?.kind == NavMotionKind.Gesture
        if (isSwipedBack ||
            (t.currentState == EnterExitState.Visible && t.targetState == EnterExitState.Visible)
        ) {
            landed.value = true
        }
        if (landed.value) return this
    }
    // Opening details (landing on the hero poster) keeps the expressive bounce. Going back uses a
    // non-overshooting spec, so it lands without a wobble.
    val openSpec = Motion.spatial<Rect>()
    val backSpec = Motion.effects<Rect>()
    val heroWidthPx = with(LocalDensity.current) { MEDIA_POSTER_BIG_WIDTH.dp.toPx() }

    return with(sharedScope) {
        this@sharedPoster.sharedElement(
            sharedContentState = rememberSharedContentState(key = key),
            animatedVisibilityScope = animatedScope,
            boundsTransform = BoundsTransform { _, target ->
                if (abs(target.width - heroWidthPx) < 1f) openSpec else backSpec
            },
            // Same shape as the poster itself, so nothing outside the poster (a list's edge,
            // the top bar) cuts it off while it's flying in the overlay
            clipInOverlayDuringTransition = OverlayClip(shape),
        )
    }
}

/** Plain holder (not state): flipping it must not trigger a recomposition by itself. */
private class LandedFlag {
    var value = false
}
