package com.axiel7.moelist.ui.composables

import android.os.Build
import android.view.RoundedCorner
import android.view.View
import androidx.annotation.RequiresApi
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.EaseInOut
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.GraphicsLayerScope
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.lerp
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.NavEntryDecorator
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.scene.NavigationBackHandler
import androidx.navigation3.scene.Scene
import androidx.navigation3.scene.SinglePaneSceneStrategy
import androidx.navigation3.scene.rememberNavigationEventState
import androidx.navigation3.scene.rememberSceneState
import androidx.navigation3.ui.NavDisplay
import androidx.navigationevent.DirectNavigationEventInput
import androidx.navigationevent.NavigationEvent
import androidx.navigationevent.NavigationEventDispatcher
import androidx.navigationevent.NavigationEventDispatcherOwner
import androidx.navigationevent.NavigationEventHandler
import androidx.navigationevent.NavigationEventInfo
import androidx.navigationevent.compose.LocalNavigationEventDispatcherOwner
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sign

/*
 * Predictive back between screens, like Android's own back-to-home: the page shrinks and follows
 * the finger over the previous one, then sinks and fades away when the gesture completes.
 *
 * NavDisplay can only play a transition along with the swipe, and how long the rest of it takes
 * depends on how far the swipe got. So it only keeps the two pages on screen here (see [hold]):
 * [PredictiveBackState] takes the system's back events first and decides what NavDisplay hears,
 * and the decorator from [rememberPredictiveBackDecorator] draws the motion.
 *
 * Only for swipes from an edge. The back arrow and the back button keep the card motion of
 * NavMotion.kt.
 */

private const val PageScale = 0.85f
private val EdgeGap = 8.dp
private val GestureEasing = CubicBezierEasing(0.1f, 0.1f, 0f, 1f)

private const val ScrimAlphaLight = 0.2f
private const val ScrimAlphaDark = 0.8f

private const val CommitMillis = 250
private const val FadeStartMillis = 25f
private const val FadeEndMillis = 125f
private const val ScrimFadeMillis = 233f
private val CommitDrop = 115.dp

/** Cancelling from a full swipe takes this long, and less from a shorter one. */
private const val CancelMillis = 1000

/** Where the swiped page is. Read while drawing only, except in gesture callbacks. */
private class PagePose(val pageKey: Any, val behindKey: Any) {
    /** Gesture progress, before easing. */
    var progress by mutableFloatStateOf(0f)

    /** -1 = towards the left side, 1 = towards the right side. */
    var side by mutableFloatStateOf(0f)

    /** Part of the free space above (-1) or below (1) the page that it has moved into. */
    var vertical by mutableFloatStateOf(0f)

    /** The display's corner radius, in pixels. */
    var cornerRadius = 0f

    /** Milliseconds since the gesture completed. */
    val commitTime = Animatable(0f)
}

@Stable
class PredictiveBackState internal constructor(private val scope: CoroutineScope) {

    /** The page under the finger, or going back to full size after a cancelled swipe. */
    private var active by mutableStateOf<PagePose?>(null)

    /** Pages on their way out. Each stays here until NavDisplay has removed it. */
    private val leaving = mutableStateListOf<PagePose>()

    private var settleJob: Job? = null

    // What the current swipe started from, so taking over from a running animation doesn't jump
    private var startTouchY = 0f
    private var startProgress = 0f
    private var startSide = 0f
    private var startVertical = 0f
    private var isSwiping = false

    /** The page on top after a swipe, completed or not, until anything else changes the screen. */
    private var landedOn: Any? = null

    /** NavDisplay believes a gesture is in progress, which keeps the previous page on screen. */
    private var isHolding = false
    private val displayInput = DirectNavigationEventInput()
    internal val displayDispatcherOwner = object : NavigationEventDispatcherOwner {
        override val navigationEventDispatcher =
            NavigationEventDispatcher().also { it.addInput(displayInput) }
    }

    internal var pageKey: Any? = null
    internal var previousPageKey: Any? = null
    internal var onBack: () -> Unit = {}
    internal var height = 0
    internal var displayCornerRadius: () -> Float = { 0f }

    internal val handler = object : NavigationEventHandler<NavigationEventInfo>(
        initialInfo = NavigationEventInfo.None,
        isBackEnabled = false,
    ) {
        override fun onBackStarted(event: NavigationEvent) = start(event)
        override fun onBackProgressed(event: NavigationEvent) = progress(event)
        override fun onBackCancelled() = cancel()
        override fun onBackCompleted() = complete()
    }

    private fun start(event: NavigationEvent) {
        val page = pageKey
        val behind = previousPageKey
        if (event.swipeEdge == NavigationEvent.EDGE_NONE || page == null || behind == null ||
            page == behind
        ) {
            // The back button, held down: NavDisplay's own transition follows it
            settleJob?.cancel()
            stopHolding()
            active = null
            landedOn = null
            displayInput.backStarted(event)
            return
        }
        settleJob?.cancel()
        // Opened again while it was still leaving: it's a normal page now
        leaving.removeAll { it.pageKey == behind }

        val side = if (event.swipeEdge == NavigationEvent.EDGE_RIGHT) -1f else 1f
        val current = active?.takeIf { it.pageKey == page && it.behindKey == behind }
        startTouchY = event.touchY
        startProgress = current?.progress ?: 0f
        startSide = if (startProgress > 0f) current?.side ?: side else side
        startVertical = current?.vertical ?: 0f
        isSwiping = true
        if (current == null) {
            active = PagePose(page, behind).also { it.cornerRadius = displayCornerRadius() }
        }
        follow(event)

        if (!isHolding) {
            isHolding = true
            // Always at 0, so that the whole transition is left when the gesture completes
            displayInput.backStarted(NavigationEvent(swipeEdge = event.swipeEdge))
        }
    }

    private fun progress(event: NavigationEvent) {
        if (isSwiping) follow(event)
        else if (active == null) displayInput.backProgressed(event)
    }

    private fun follow(event: NavigationEvent) {
        val pose = active ?: return
        val swipe = event.progress.coerceIn(0f, 1f)
        val side = if (event.swipeEdge == NavigationEvent.EDGE_RIGHT) -1f else 1f
        val deltaY = event.touchY - startTouchY
        val half = height / 2f
        val ratio = if (half > 0f) min(half, abs(deltaY)) / half else 0f
        val vertical = (1f - (1f - ratio).pow(2)) * sign(deltaY)

        pose.progress = lerp(startProgress, 1f, swipe)
        pose.side = lerp(startSide, side, swipe)
        pose.vertical = (startVertical * (1f - swipe) + vertical).coerceIn(-1f, 1f)
    }

    private fun cancel() {
        if (isSwiping) {
            settle(active ?: return)
        } else if (active == null) {
            displayInput.backCancelled()
        }
    }

    /** Back to full size. The previous page stays behind until that's done. */
    private fun settle(pose: PagePose) {
        isSwiping = false
        settleJob?.cancel()
        settleJob = scope.launch {
            val from = pose.progress
            Animatable(from).animateTo(0f, tween((from * CancelMillis).roundToInt())) {
                pose.progress = value
            }
            active = null
            if (isHolding) landedOn = pose.pageKey
            stopHolding()
        }
    }

    private fun complete() {
        // Also when the back button is pressed while a cancelled page is still shrunk
        val pose = active?.takeIf { isHolding }
        if (pose == null) {
            displayInput.backCompleted()
        } else {
            settleJob?.cancel()
            isSwiping = false
            active = null
            leaving += pose
            scope.launch {
                pose.commitTime.animateTo(
                    targetValue = CommitMillis.toFloat(),
                    animationSpec = tween(CommitMillis, easing = LinearEasing),
                )
            }
            stopHolding()
        }
        onBack()
        landedOn = pose?.behindKey
    }

    private fun stopHolding() {
        if (!isHolding) return
        isHolding = false
        displayInput.backCancelled()
    }

    /**
     * To be called before anything but a back gesture changes the screen: it ends the gesture for
     * NavDisplay, and the page finishes growing back on its own.
     */
    fun onNavigate() {
        landedOn = null
        if (!isHolding) return
        if (isSwiping) active?.let(::settle)
        stopHolding()
    }

    /** True if it's a swipe that brings [page] back, so no other transition may play. */
    internal fun isLandingOn(page: Any): Boolean = landedOn == page

    internal fun onPageShown(page: Any) {
        leaving.removeAll { it.pageKey == page }
    }

    internal fun onPageRemoved(page: Any) {
        leaving.removeAll { it.pageKey == page }
        if (active?.pageKey == page) active = null
    }

    /** Draws the page [page] where its gesture has it. Pages without one aren't touched. */
    internal fun GraphicsLayerScope.place(page: Any) {
        val pose = active?.takeIf { it.pageKey == page }
            ?: leaving.lastOrNull { it.pageKey == page }
            ?: return
        val eased = GestureEasing.transform(pose.progress)
        val scale = lerp(1f, PageScale, eased)
        val gap = EdgeGap.toPx()
        val freeX = max(0f, size.width * (1f - PageScale) / 2f - gap)
        val freeY = max(0f, size.height * (1f - scale) / 2f - gap)
        val time = pose.commitTime.value
        val drop = 1f - (1f - time / CommitMillis).pow(3.4f)

        scaleX = scale
        scaleY = scale
        translationX = pose.side * eased * freeX
        translationY = pose.vertical * freeY + CommitDrop.toPx() * drop
        alpha = 1f - ((time - FadeStartMillis) / (FadeEndMillis - FadeStartMillis)).coerceIn(0f, 1f)
        // Divided by the scale, because the layer shrinks its corners too
        shape = RoundedCornerShape(pose.cornerRadius * eased / scale)
        clip = true
        compositingStrategy = CompositingStrategy.Offscreen
    }

    /** How dark [page] is as the one behind the gesture: 1 while swiping, then fading to 0. */
    internal fun scrimFraction(page: Any): Float {
        if (active?.behindKey == page) return 1f
        val pose = leaving.lastOrNull { it.behindKey == page } ?: return 0f
        return 1f - EaseInOut.transform((pose.commitTime.value / ScrimFadeMillis).coerceIn(0f, 1f))
    }
}

@Composable
fun rememberPredictiveBackState(): PredictiveBackState {
    val scope = rememberCoroutineScope()
    return remember { PredictiveBackState(scope) }
}

/** Draws the gesture on every page: the page's own movement, and the scrim while it's behind. */
@Composable
fun <T : Any> rememberPredictiveBackDecorator(state: PredictiveBackState): NavEntryDecorator<T> =
    remember(state) {
        NavEntryDecorator { entry ->
            val page = entry.contentKey
            val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
            val scrimAlpha = if (isDark) ScrimAlphaDark else ScrimAlphaLight
            DisposableEffect(page) {
                onDispose { state.onPageRemoved(page) }
            }
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer { with(state) { place(page) } }
                    .drawWithContent {
                        drawContent()
                        val scrim = state.scrimFraction(page)
                        if (scrim > 0f) drawRect(Color.Black, alpha = scrimAlpha * scrim)
                    },
            ) {
                entry.Content()
            }
        }
    }

/**
 * Keeps both pages for as long as the completed gesture needs to animate. The fade can't be seen,
 * but one without any change would end at once.
 */
private fun hold(): ContentTransform =
    EnterTransition.None togetherWith fadeOut(tween(CommitMillis), targetAlpha = 0.99f)

/**
 * A [NavDisplay] whose back swipes are animated by [state]. [entries] must be decorated with
 * [rememberPredictiveBackDecorator].
 *
 * @param onGesture called when a back swipe takes the place of the given transitions.
 * @param buttonPopTransitionSpec for the back button being held down (Android 16 and later).
 */
@Composable
fun PredictiveBackNavDisplay(
    state: PredictiveBackState,
    entries: List<NavEntry<NavKey>>,
    onBack: () -> Unit,
    onGesture: () -> Unit,
    transitionSpec: AnimatedContentTransitionScope<Scene<NavKey>>.() -> ContentTransform,
    popTransitionSpec: AnimatedContentTransitionScope<Scene<NavKey>>.() -> ContentTransform,
    buttonPopTransitionSpec: AnimatedContentTransitionScope<Scene<NavKey>>.() -> ContentTransform,
    modifier: Modifier = Modifier,
) {
    val currentOnBack by rememberUpdatedState(onBack)
    val sceneState = rememberSceneState(
        entries = entries,
        sceneStrategies = remember { listOf(SinglePaneSceneStrategy()) },
        onBack = onBack,
    )
    val pageKey = entries.last().contentKey
    val previousPageKey = entries.getOrNull(entries.lastIndex - 1)?.contentKey

    val view = LocalView.current
    SideEffect {
        state.displayCornerRadius = view::displayCornerRadius
        state.pageKey = pageKey
        state.previousPageKey = previousPageKey
        state.onBack = { currentOnBack() }
        state.handler.isBackEnabled = previousPageKey != null
    }
    DisposableEffect(pageKey) {
        state.onPageShown(pageKey)
        onDispose {}
    }

    // Registered before the pages are composed, so their own back handling (search, sheets,
    // selection) comes first
    val dispatcher = checkNotNull(LocalNavigationEventDispatcherOwner.current)
        .navigationEventDispatcher
    DisposableEffect(state, dispatcher) {
        dispatcher.addHandler(state.handler)
        onDispose { state.handler.remove() }
    }

    val displayEventState = rememberNavigationEventState(sceneState)
    CompositionLocalProvider(
        LocalNavigationEventDispatcherOwner provides state.displayDispatcherOwner,
    ) {
        NavigationBackHandler(sceneState, displayEventState, onBackCompleted = {})
    }

    // After a swipe NavDisplay asks for one of its normal transitions, when the swipe was too fast
    // for it to see or when it was cancelled. Neither may play.
    fun orGesture(
        spec: AnimatedContentTransitionScope<Scene<NavKey>>.() -> ContentTransform,
    ): AnimatedContentTransitionScope<Scene<NavKey>>.() -> ContentTransform = {
        if (state.isLandingOn(targetState.entries.last().contentKey)) {
            onGesture()
            hold()
        } else {
            spec()
        }
    }

    NavDisplay(
        sceneState = sceneState,
        navigationEventState = displayEventState,
        modifier = modifier.onSizeChanged { state.height = it.height },
        transitionSpec = orGesture(transitionSpec),
        popTransitionSpec = orGesture(popTransitionSpec),
        predictivePopTransitionSpec = { swipeEdge ->
            if (swipeEdge == NavigationEvent.EDGE_NONE) {
                buttonPopTransitionSpec()
            } else {
                onGesture()
                hold()
            }
        },
    )
}

/** The screen's corner radius in pixels; 0 before Android 12, or if the corners are square. */
private fun View.displayCornerRadius(): Float =
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) largestRoundedCorner() else 0f

@RequiresApi(Build.VERSION_CODES.S)
private fun View.largestRoundedCorner(): Float {
    val insets = rootWindowInsets ?: return 0f
    return listOf(
        RoundedCorner.POSITION_TOP_LEFT,
        RoundedCorner.POSITION_TOP_RIGHT,
        RoundedCorner.POSITION_BOTTOM_RIGHT,
        RoundedCorner.POSITION_BOTTOM_LEFT,
    ).maxOf { insets.getRoundedCorner(it)?.radius ?: 0 }.toFloat()
}
