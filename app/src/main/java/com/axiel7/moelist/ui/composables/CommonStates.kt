package com.axiel7.moelist.ui.composables

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ContainedLoadingIndicator
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.axiel7.moelist.R
import com.axiel7.moelist.ui.icons.Icons
import com.axiel7.moelist.ui.icons.filled.Info
import com.axiel7.moelist.ui.icons.filled.Warning
import com.axiel7.moelist.ui.theme.ButtonHeightMedium
import com.axiel7.moelist.ui.theme.Spacing24
import com.axiel7.moelist.ui.theme.Spacing16
import com.axiel7.moelist.ui.theme.Spacing12
import com.axiel7.moelist.ui.theme.Spacing8
import com.axiel7.moelist.ui.theme.Spacing4
import com.axiel7.moelist.ui.theme.MoeListTheme
import com.axiel7.moelist.ui.theme.Motion

private val LoadingIndicatorSize = 144.dp

// Icon and its tonal container in the full-screen and compact state layouts
private val StateIconContainerSize = 160.dp
/** Both of the above in a short window (phones in landscape). */
private val ShortWindowIconSize = 88.dp
private val ShortWindowMaxHeight = 480.dp
private val StateActionMinWidth = 200.dp
private val CompactStateIconContainerSize = 56.dp
private val CompactStateIconSize = 28.dp

/** [size], or less where a big shape would push the text and the button off screen. */
@Composable
private fun stateIconSize(size: Dp): Dp =
    if (LocalWindowInfo.current.containerDpSize.height < ShortWindowMaxHeight) ShortWindowIconSize
    else size

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun LoadingState(
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            // Merged so the "Loading" text is announced when the state appears
            modifier = Modifier.semantics(mergeDescendants = true) {
                liveRegion = LiveRegionMode.Polite
            },
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // M3 Expressive loading indicator: a morphing shape inside a tonal container
            ContainedLoadingIndicator(
                modifier = Modifier.size(stateIconSize(LoadingIndicatorSize)),
            )

            Spacer(modifier = Modifier.height(Spacing24))

            Text(
                text = stringResource(R.string.loading),
                style = MaterialTheme.typography.headlineSmallEmphasized,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center
            )
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun EmptyState(
    modifier: Modifier = Modifier,
    icon: ImageVector = Icons.Default.Info,
    title: String = stringResource(R.string.no_results),
    description: String? = null,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    compact: Boolean = false,
    // Lets the full layout scroll, so pull to refresh works on it. Only for parents with a
    // bounded height that don't already scroll
    scrollable: Boolean = false,
) {
    StateMessage(
        modifier = modifier,
        icon = StateIcon(
            image = icon,
            // Expressive shape for the icon container: a soft "cookie" for empty states
            shape = MaterialShapes.Cookie9Sided.toShape(),
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            tint = MaterialTheme.colorScheme.onPrimaryContainer,
        ),
        title = title,
        description = description,
        actionLabel = actionLabel,
        onAction = onAction,
        compact = compact,
        scrollable = scrollable,
    )
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun ErrorState(
    modifier: Modifier = Modifier,
    icon: ImageVector = Icons.Default.Warning,
    title: String = stringResource(R.string.something_went_wrong),
    message: String? = null,
    actionLabel: String = stringResource(R.string.retry),
    onAction: () -> Unit,
    compact: Boolean = false,
    scrollable: Boolean = false,
) {
    StateMessage(
        modifier = modifier,
        icon = StateIcon(
            image = icon,
            // Expressive shape for the icon container: a "soft burst" so errors read differently
            shape = MaterialShapes.SoftBurst.toShape(),
            containerColor = MaterialTheme.colorScheme.errorContainer,
            tint = MaterialTheme.colorScheme.onErrorContainer,
        ),
        title = title,
        description = message,
        actionLabel = actionLabel,
        onAction = onAction,
        compact = compact,
        scrollable = scrollable,
    )
}

/** The icon of an empty or error state, in its shaped tonal container. */
private class StateIcon(
    val image: ImageVector,
    val shape: Shape,
    val containerColor: Color,
    val tint: Color,
)

/** Shared by [EmptyState] and [ErrorState]: the entrance animation and the two layouts. */
@Composable
private fun StateMessage(
    modifier: Modifier,
    icon: StateIcon,
    title: String,
    description: String?,
    actionLabel: String?,
    onAction: (() -> Unit)?,
    compact: Boolean,
    scrollable: Boolean,
) {
    val isPreview = LocalInspectionMode.current
    var visible by remember { mutableStateOf(isPreview) }
    LaunchedEffect(Unit) {
        if (!isPreview) visible = true
    }

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(animationSpec = Motion.effects()) + scaleIn(
            initialScale = 0.92f,
            animationSpec = Motion.spatial()
        )
    ) {
        if (compact) {
            CompactStateLayout(modifier, icon, title, description, actionLabel, onAction)
        } else {
            FullStateLayout(
                modifier, icon, title, description, actionLabel, onAction, scrollable
            )
        }
    }
}

@Composable
private fun StateIconContainer(
    icon: StateIcon,
    containerSize: Dp,
    iconSize: Dp,
) {
    Surface(
        modifier = Modifier.size(containerSize),
        shape = icon.shape,
        color = icon.containerColor
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon.image,
                contentDescription = null,
                modifier = Modifier.size(iconSize),
                tint = icon.tint
            )
        }
    }
}

@Composable
private fun FullStateLayout(
    modifier: Modifier,
    icon: StateIcon,
    title: String,
    description: String?,
    actionLabel: String?,
    onAction: (() -> Unit)?,
    scrollable: Boolean,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            // fillMaxSize's minimum height still reaches the weighted spacers, so the
            // content stays centred and only scrolls when it doesn't fit
            .then(if (scrollable) Modifier.verticalScroll(rememberScrollState()) else Modifier)
            .padding(Spacing24),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.weight(1f))

        val iconSize = stateIconSize(StateIconContainerSize)
        StateIconContainer(icon, containerSize = iconSize, iconSize = iconSize / 2)

        Spacer(modifier = Modifier.height(Spacing24))

        Text(
            text = title,
            style = MaterialTheme.typography.headlineMediumEmphasized,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center
        )

        if (description != null) {
            Spacer(modifier = Modifier.height(Spacing12))
            Text(
                text = description,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }

        if (actionLabel != null && onAction != null) {
            Spacer(modifier = Modifier.height(Spacing24))
            Button(
                onClick = onAction,
                shapes = ButtonDefaults.shapes(),
                contentPadding = ButtonDefaults.contentPaddingFor(ButtonHeightMedium),
                modifier = Modifier
                    .widthIn(min = StateActionMinWidth)
                    .heightIn(min = ButtonHeightMedium),
            ) {
                Text(
                    text = actionLabel,
                    style = ButtonDefaults.textStyleFor(ButtonHeightMedium),
                    textAlign = TextAlign.Center,
                )
            }
        }

        Spacer(modifier = Modifier.weight(2f))
    }
}

@Composable
private fun CompactStateLayout(
    modifier: Modifier,
    icon: StateIcon,
    title: String,
    description: String?,
    actionLabel: String?,
    onAction: (() -> Unit)?,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = Spacing16, vertical = Spacing12),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        StateIconContainer(icon, CompactStateIconContainerSize, CompactStateIconSize)

        Spacer(modifier = Modifier.height(Spacing12))

        Text(
            text = title,
            style = MaterialTheme.typography.titleSmallEmphasized,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center
        )

        if (description != null) {
            Spacer(modifier = Modifier.height(Spacing4))
            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                maxLines = 2
            )
        }

        if (actionLabel != null && onAction != null) {
            Spacer(modifier = Modifier.height(Spacing8))
            TextButton(onClick = onAction, shapes = ButtonDefaults.shapes()) {
                Text(text = actionLabel)
            }
        }
    }
}

/**
 * Returns `true` when the given (already-localized) message matches the
 * session-expired string. Call sites can swap the retry action for a
 * "Sign in again" CTA based on this.
 */
@Composable
fun isSessionExpiredMessage(message: String?): Boolean {
    if (message == null) return false
    return message == stringResource(R.string.session_expired)
}

@Preview(showBackground = true)
@Composable
fun LoadingStatePreview() {
    MoeListTheme {
        LoadingState()
    }
}

@Preview(showBackground = true)
@Composable
fun EmptyStatePreview() {
    MoeListTheme {
        EmptyState(
            title = "No results",
            description = "Try adjusting your filters or searching for something else.",
            actionLabel = "Clear filters",
            onAction = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
fun ErrorStatePreview() {
    MoeListTheme {
        ErrorState(
            message = "Network error. Please check your internet connection.",
            onAction = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
fun ErrorStateCompactPreview() {
    MoeListTheme {
        Box(modifier = Modifier.height(180.dp)) {
            ErrorState(
                message = "Can't reach MyAnimeList",
                onAction = {},
                compact = true
            )
        }
    }
}
