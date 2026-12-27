package com.axiel7.moelist.ui.composables

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarData
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.SnackbarVisuals
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.layout
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.constrainHeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.offset
import com.axiel7.moelist.R
import com.axiel7.moelist.ui.icons.Icons
import com.axiel7.moelist.ui.icons.rounded.Check
import com.axiel7.moelist.ui.icons.rounded.Info
import com.axiel7.moelist.ui.icons.rounded.PriorityHigh
import com.axiel7.moelist.ui.theme.ContentMaxWidth
import com.axiel7.moelist.ui.theme.IconSizeCompact
import com.axiel7.moelist.ui.theme.LocalPureBlack
import com.axiel7.moelist.ui.theme.ScreenPadding
import com.axiel7.moelist.ui.theme.Spacing12
import com.axiel7.moelist.ui.theme.Spacing8
import com.axiel7.moelist.ui.theme.Motion
import com.axiel7.moelist.ui.theme.ShapeLargeIncreased

private val TypeBadgeSize = 28.dp

/*
 * The app's one snackbar.
 *
 * - Three types ([SnackbarType]) with their own icon badge, so an error never shows a check.
 * - Optional action (Undo, Retry...), swipe to dismiss, and an optional highlighted part
 *   ("Updated · *Frieren*") passed as its own field.
 * - Real durations (short for info / success, long for errors and anything with an action),
 *   stretched by Android's accessibility timeout setting.
 * - Shown by [AppSnackbarHost]; screens can lift it above their own bottom controls with
 *   [ProvideSnackbarOffset].
 */

enum class SnackbarType { SUCCESS, ERROR, INFO }

class AppSnackbarVisuals(
    override val message: String,
    val type: SnackbarType,
    /** Shown after the message as " · highlight", in bold accent colour (e.g. a title). */
    val highlight: String? = null,
    override val actionLabel: String? = null,
    override val duration: SnackbarDuration =
        if (actionLabel != null || type == SnackbarType.ERROR) SnackbarDuration.Long
        else SnackbarDuration.Short,
) : SnackbarVisuals {
    override val withDismissAction: Boolean = false
}

/**
 * Shows a snackbar, replacing the one on screen (no queue of stale messages).
 * Suspends until it's dismissed; returns [SnackbarResult.ActionPerformed] if the action was tapped.
 */
suspend fun SnackbarHostState.showAppSnackbar(
    message: String,
    type: SnackbarType = SnackbarType.INFO,
    highlight: String? = null,
    actionLabel: String? = null,
): SnackbarResult {
    currentSnackbarData?.dismiss()
    return showSnackbar(
        AppSnackbarVisuals(
            message = message,
            type = type,
            highlight = highlight,
            actionLabel = actionLabel,
        )
    )
}
// ---------------------------------------------------------------------------------------------
// Offset: lets a screen lift the snackbar above its own bottom controls
// ---------------------------------------------------------------------------------------------

/** Extra bottom space requested by the screens on screen; the newest request wins. */
@Stable
class SnackbarOffsetState {
    private val requests = mutableStateListOf<Pair<Any, Dp>>()

    val bottom: Dp get() = requests.lastOrNull()?.second ?: 0.dp

    internal fun add(owner: Any, offset: Dp) {
        requests.removeAll { it.first === owner }
        requests.add(owner to offset)
    }

    internal fun remove(owner: Any) {
        requests.removeAll { it.first === owner }
    }
}

val LocalSnackbarOffset = staticCompositionLocalOf { SnackbarOffsetState() }

/**
 * While this is in the composition, snackbars sit [bottom] higher (e.g. above a floating
 * toolbar). Removed automatically when the screen leaves; safe during screen transitions.
 */
@Composable
fun ProvideSnackbarOffset(bottom: Dp) {
    val state = LocalSnackbarOffset.current
    DisposableEffect(state, bottom) {
        val owner = Any()
        state.add(owner, bottom)
        onDispose { state.remove(owner) }
    }
}

// ---------------------------------------------------------------------------------------------
// Host
// ---------------------------------------------------------------------------------------------

/**
 * Material's [SnackbarHost] showing [AppSnackbar]. The host handles the timeout (with the
 * accessibility multiplier), the fade and scale, and announcing it to screen readers.
 *
 * @param bottomOffset extra space below the snackbar (see [ProvideSnackbarOffset]); changes to it
 * are animated here
 */
@Composable
fun AppSnackbarHost(
    hostState: SnackbarHostState,
    modifier: Modifier = Modifier,
    bottomOffset: Dp = 0.dp,
) {
    // Effects spec, not spatial: a lift shouldn't overshoot
    val lift by animateDpAsState(
        targetValue = bottomOffset,
        animationSpec = Motion.fastEffects(),
        label = "snackbarLift"
    )

    SnackbarHost(
        hostState = hostState,
        modifier = modifier
            .bottomSpace { lift }
            .fillMaxWidth(),
    ) { data ->
        SwipeableSnackbar(data)
    }
}

/** Bottom padding that is read during layout, so animating it doesn't recompose anything. */
private fun Modifier.bottomSpace(space: () -> Dp) = layout { measurable, constraints ->
    val spacePx = space().roundToPx().coerceAtLeast(0)
    val placeable = measurable.measure(constraints.offset(vertical = -spacePx))
    layout(placeable.width, constraints.constrainHeight(placeable.height + spacePx)) {
        placeable.place(0, 0)
    }
}

@Composable
private fun SwipeableSnackbar(data: SnackbarData) {
    val swipeState = rememberSwipeToDismissBoxState()
    SwipeToDismissBox(
        state = swipeState,
        backgroundContent = {},
        onDismiss = { data.dismiss() },
    ) {
        AppSnackbar(data = data)
    }
}

// ---------------------------------------------------------------------------------------------
// Snackbar
// ---------------------------------------------------------------------------------------------

/**
 * M3 [Snackbar]: inverse surface (dark tonal on AMOLED, so it isn't a bright slab),
 * type badge, message with optional highlight, optional action. Rounded 20dp corners still look
 * right when the text wraps.
 */
@Composable
fun AppSnackbar(
    data: SnackbarData,
    modifier: Modifier = Modifier,
) {
    val visuals = data.visuals as? AppSnackbarVisuals
    val type = visuals?.type ?: SnackbarType.INFO
    val colors = MaterialTheme.colorScheme
    val isAmoled = LocalPureBlack.current
    val errorLabel = stringResource(R.string.snackbar_type_error)

    val container = if (isAmoled) colors.surfaceContainerHighest else colors.inverseSurface
    val content = if (isAmoled) colors.onSurface else colors.inverseOnSurface
    val accent = if (isAmoled) colors.primary else colors.inversePrimary

    val (badgeContainer, badgeContent, badgeIcon) = when (type) {
        SnackbarType.SUCCESS -> Triple(colors.primaryContainer, colors.onPrimaryContainer, Icons.Rounded.Check)
        SnackbarType.ERROR -> Triple(colors.errorContainer, colors.onErrorContainer, Icons.Rounded.PriorityHigh)
        SnackbarType.INFO -> Triple(colors.secondaryContainer, colors.onSecondaryContainer, Icons.Rounded.Info)
    }

    val text = buildAnnotatedString {
        append(data.visuals.message)
        val highlight = visuals?.highlight
        if (!highlight.isNullOrBlank()) {
            append(" · ")
            withStyle(SpanStyle(color = accent, fontWeight = FontWeight.Bold)) {
                append(highlight)
            }
        }
    }

    Snackbar(
        modifier = modifier
            .fillMaxWidth()
            // Centred, and without a minimum width: M3's row would give that to the action too
            .wrapContentWidth()
            .padding(horizontal = ScreenPadding, vertical = Spacing8)
            .widthIn(max = ContentMaxWidth)
            .semantics {
                // The badge icon/colour alone say "error"; spell it out for screen readers
                if (type == SnackbarType.ERROR) stateDescription = errorLabel
            },
        action = data.visuals.actionLabel?.let { label ->
            {
                TextButton(
                    onClick = { data.performAction() },
                    shapes = ButtonDefaults.shapes(),
                    colors = ButtonDefaults.textButtonColors(contentColor = accent),
                ) {
                    Text(text = label)
                }
            }
        },
        shape = ShapeLargeIncreased,
        containerColor = container,
        contentColor = content,
        actionContentColor = accent,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Spacing12)
        ) {
            TypeBadge(icon = badgeIcon, container = badgeContainer, content = badgeContent)
            Text(
                text = text,
                style = MaterialTheme.typography.bodyMediumEmphasized,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun TypeBadge(icon: ImageVector, container: Color, content: Color) {
    Box(
        modifier = Modifier
            .size(TypeBadgeSize)
            .clip(CircleShape)
            .background(container),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = content,
            modifier = Modifier.size(IconSizeCompact)
        )
    }
}
