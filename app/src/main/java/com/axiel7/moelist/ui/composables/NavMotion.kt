package com.axiel7.moelist.ui.composables

import androidx.activity.BackEventCompat
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.EnterExitState
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.IntOffset
import androidx.navigation.NavBackStackEntry
import com.axiel7.moelist.ui.theme.ElevationPage
import com.axiel7.moelist.ui.theme.ShapeLarge

/**
 * Stacked-card navigation motion: the new page slides in over the previous one, which stays in
 * place while shrinking and fading. Back plays the same in reverse.
 *
 * These are timed tweens, not theme springs: screen transitions need a fixed length, and a
 * predictive back swipe has to map onto it. Anything else animating with the navigation
 * transition must not run longer than [GestureDurationMillis], or the swipe no longer covers the
 * whole motion.
 */
private const val CardDurationMillis = 400
private const val GestureDurationMillis = 300

/** The page underneath, while another one is on top of it. */
private const val CoveredScale = 0.9f
private const val CoveredAlpha = 0.6f

private val CardEasing = CubicBezierEasing(0.2f, 0f, 0f, 1f)

private fun <T> cardSpec(): FiniteAnimationSpec<T> = tween(CardDurationMillis, easing = CardEasing)

private fun <T> gestureSpec(): FiniteAnimationSpec<T> =
    tween(GestureDurationMillis, easing = LinearEasing)

/** Forward: the new page comes in from the end side. */
fun AnimatedContentTransitionScope<NavBackStackEntry>.cardPushEnter(): EnterTransition =
    slideIntoContainer(
        towards = AnimatedContentTransitionScope.SlideDirection.Start,
        animationSpec = cardSpec(),
    )

/** Forward: the covered page stays where it is. */
fun cardPushExit(): ExitTransition =
    scaleOut(animationSpec = cardSpec(), targetScale = CoveredScale) +
        fadeOut(animationSpec = cardSpec(), targetAlpha = CoveredAlpha)

/** Back: the uncovered page grows back. */
fun cardPopEnter(): EnterTransition =
    scaleIn(animationSpec = cardSpec(), initialScale = CoveredScale) +
        fadeIn(animationSpec = cardSpec(), initialAlpha = CoveredAlpha)

/** Back: the top page leaves towards the end side. */
fun AnimatedContentTransitionScope<NavBackStackEntry>.cardPopExit(): ExitTransition =
    slideOutOfContainer(
        towards = AnimatedContentTransitionScope.SlideDirection.End,
        animationSpec = cardSpec(),
    )

/** Predictive back: [cardPopEnter], scrubbed by the swipe. */
fun cardGesturePopEnter(): EnterTransition =
    scaleIn(animationSpec = gestureSpec(), initialScale = CoveredScale) +
        fadeIn(animationSpec = gestureSpec(), initialAlpha = CoveredAlpha)

/**
 * Predictive back: the top page moves the way the finger does, so away from the edge the swipe
 * started on (physical left / right, whatever the layout direction).
 */
fun cardGesturePopExit(swipeEdge: Int): ExitTransition =
    slideOutHorizontally(animationSpec = gestureSpec<IntOffset>()) { width ->
        if (swipeEdge == BackEventCompat.EDGE_RIGHT) -width else width
    }

/** Which navigation motion is running, set by the NavHost transitions in MainNavigation. */
enum class NavMotionKind { Push, Pop, Fade }

/**
 * A plain field, not snapshot state, on purpose: it's written from inside the NavHost transition
 * lambdas (during composition). As state, that write invalidated every destination that had
 * already read it and forced an extra recomposition on the first frame of every navigation.
 * It's always written before the destinations evaluate their transition targets in that same
 * pass, so they still read the right value.
 */
class NavMotionState {
    var kind: NavMotionKind = NavMotionKind.Push
}

val LocalNavMotion = compositionLocalOf<NavMotionState?> { null }

/**
 * Wraps a navigation destination:
 * - makes its animation scope available to shared elements inside it;
 * - gives it an opaque background, so the page underneath never shows through;
 * - rounds its corners and gives it a soft edge shadow, only while it's the moving top page.
 */
@Composable
fun AnimatedVisibilityScope.ProvideNavAnimatedScope(content: @Composable () -> Unit) {
    val motion = LocalNavMotion.current
    CompositionLocalProvider(LocalNavAnimatedVisibilityScope provides this) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                // Always the same layer; only its values change. They're read in the layer
                // block, so a navigation doesn't recompose the page.
                .graphicsLayer {
                    // The top page is the one arriving on push and the one leaving on back.
                    // Crossfades have none.
                    val isMovingTopPage = transition.currentState != transition.targetState &&
                        when (motion?.kind) {
                            NavMotionKind.Push -> transition.targetState == EnterExitState.Visible
                            NavMotionKind.Pop -> transition.targetState == EnterExitState.PostExit
                            else -> false
                        }
                    shape = if (isMovingTopPage) ShapeLarge else RectangleShape
                    clip = isMovingTopPage
                    shadowElevation = if (isMovingTopPage) ElevationPage.toPx() else 0f
                }
                .background(MaterialTheme.colorScheme.background)
        ) {
            content()
        }
    }
}
