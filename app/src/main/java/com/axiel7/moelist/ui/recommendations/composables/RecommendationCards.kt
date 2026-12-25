package com.axiel7.moelist.ui.recommendations.composables

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.DropdownMenuGroup
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.DropdownMenuPopup
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuDefaults
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.axiel7.moelist.R
import com.axiel7.moelist.data.model.media.ListStatus
import com.axiel7.moelist.data.model.media.MediaType
import com.axiel7.moelist.data.model.recommendation.RecommendedMedia
import com.axiel7.moelist.ui.composables.LocalSnackbarHostState
import com.axiel7.moelist.ui.composables.SnackbarType
import com.axiel7.moelist.ui.composables.media.MediaCardRow
import com.axiel7.moelist.ui.composables.media.MediaItemVertical
import com.axiel7.moelist.ui.composables.media.MetaTag
import com.axiel7.moelist.ui.composables.media.PosterStatusBadge
import com.axiel7.moelist.ui.composables.score.MeanScore
import com.axiel7.moelist.ui.composables.showAppSnackbar
import com.axiel7.moelist.ui.icons.Icons
import com.axiel7.moelist.ui.icons.automirrored.rounded.PlaylistAdd
import com.axiel7.moelist.ui.icons.rounded.AutoAwesome
import com.axiel7.moelist.ui.icons.rounded.Block
import com.axiel7.moelist.ui.icons.rounded.Close
import com.axiel7.moelist.ui.theme.Spacing8
import com.axiel7.moelist.ui.theme.Spacing4
import com.axiel7.moelist.ui.theme.Spacing2
import kotlinx.coroutines.launch

private val ReasonIconSize = 12.dp

/** Height of a Home / group row of [RecommendationPosterCard]s (poster, 2-line title, reason). */
const val RECOMMENDATION_ROW_HEIGHT = 256

/**
 * One-time result of a quick action on a recommendation, turned into a snackbar by
 * [RecommendationActionSnackbar].
 */
@Immutable
data class RecommendationActionResult(
    val kind: Kind,
    val item: RecommendedMedia,
    val errorMessage: String? = null,
) {
    enum class Kind {
        /** Added to Plan to Watch / Plan to Read (the snackbar offers Undo) */
        ADDED_TO_PLAN,

        /** Marked "Not interested" (the snackbar offers Undo) */
        HIDDEN,

        /** The action failed: [errorMessage] says why */
        FAILED,
    }
}

/**
 * Shows [result] as a snackbar once, then calls [onShown]. Undo of a hide calls [onUndoHide], and
 * of an add [onUndoAdd].
 */
@Composable
fun RecommendationActionSnackbar(
    result: RecommendationActionResult?,
    onShown: () -> Unit,
    onUndoHide: (RecommendedMedia) -> Unit,
    onUndoAdd: (RecommendedMedia) -> Unit,
) {
    val snackbarHostState = LocalSnackbarHostState.current
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val addedToPtw = stringResource(R.string.added_to_plan_to_watch)
    val addedToPtr = stringResource(R.string.added_to_plan_to_read)
    val hiddenText = stringResource(R.string.recommendation_hidden)
    val undoText = stringResource(R.string.undo)
    val currentOnUndoHide by rememberUpdatedState(onUndoHide)
    val currentOnUndoAdd by rememberUpdatedState(onUndoAdd)

    LaunchedEffect(result) {
        val current = result ?: return@LaunchedEffect
        onShown()
        haptic.performHapticFeedback(
            if (current.kind == RecommendationActionResult.Kind.FAILED) HapticFeedbackType.Reject
            else HapticFeedbackType.Confirm
        )
        // Own scope: clearing the result restarts this effect, which must not cancel the snackbar
        scope.launch {
            val title = current.item.userPreferredTitle()
            when (current.kind) {
                RecommendationActionResult.Kind.ADDED_TO_PLAN -> {
                    val action = snackbarHostState.showAppSnackbar(
                        message = if (current.item.mediaType == MediaType.ANIME) addedToPtw else addedToPtr,
                        type = SnackbarType.SUCCESS,
                        highlight = title,
                        actionLabel = undoText,
                    )
                    if (action == SnackbarResult.ActionPerformed) currentOnUndoAdd(current.item)
                }

                RecommendationActionResult.Kind.HIDDEN -> {
                    val action = snackbarHostState.showAppSnackbar(
                        message = hiddenText,
                        type = SnackbarType.INFO,
                        highlight = title,
                        actionLabel = undoText,
                    )
                    if (action == SnackbarResult.ActionPerformed) currentOnUndoHide(current.item)
                }

                RecommendationActionResult.Kind.FAILED -> snackbarHostState.showAppSnackbar(
                    message = current.errorMessage.orEmpty(),
                    type = SnackbarType.ERROR,
                    highlight = title,
                )
            }
        }
    }
}

/** "Because you liked …" line under a recommendation. */
@Composable
fun RecommendationReason(
    reason: String,
    modifier: Modifier = Modifier,
    maxLines: Int = 2,
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(Spacing4),
        verticalAlignment = Alignment.Top,
    ) {
        Icon(
            imageVector = Icons.Rounded.AutoAwesome,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier
                .padding(top = Spacing2)
                .size(ReasonIconSize),
        )
        Text(
            text = stringResource(R.string.because_you_liked, reason),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.primary,
            maxLines = maxLines,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

/**
 * Poster card for horizontal rows (Home's For You, the "Because you liked" rows).
 * Long press opens Add to Plan / Not interested.
 *
 * @param showReason show the "Because you liked …" line (off inside a group, whose header
 * already says it)
 */
@Composable
fun RecommendationPosterCard(
    item: RecommendedMedia,
    posterKey: String,
    status: ListStatus?,
    hideScore: Boolean,
    showReason: Boolean,
    onClick: () -> Unit,
    onAddToPlan: () -> Unit,
    onNotInterested: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var menuOpen by remember { mutableStateOf(false) }
    val haptic = LocalHapticFeedback.current
    val reason = if (showReason) item.reasonPreferredTitle() else null

    Box(modifier = modifier) {
        MediaItemVertical(
            title = item.userPreferredTitle(),
            imageUrl = item.picture,
            posterKey = posterKey,
            status = status,
            score = item.mean.takeUnless { hideScore },
            subtitle = if (reason != null) {
                { RecommendationReason(reason = reason) }
            } else null,
            minLines = 2,
            onClick = onClick,
            onLongClick = {
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                menuOpen = true
            },
            onLongClickLabel = stringResource(R.string.more_options),
        )
        RecommendationMenu(
            expanded = menuOpen,
            onDismiss = { menuOpen = false },
            mediaType = item.mediaType,
            canAddToPlan = status == null,
            onAddToPlan = onAddToPlan,
            onNotInterested = onNotInterested,
        )
    }
}

/** Long-press menu of a recommendation. */
@Composable
private fun RecommendationMenu(
    expanded: Boolean,
    onDismiss: () -> Unit,
    mediaType: MediaType,
    canAddToPlan: Boolean,
    onAddToPlan: () -> Unit,
    onNotInterested: () -> Unit,
) {
    val itemCount = if (canAddToPlan) 2 else 1

    DropdownMenuPopup(expanded = expanded, onDismissRequest = onDismiss) {
        DropdownMenuGroup(
            shapes = MenuDefaults.groupShape(index = 0, count = 1),
        ) {
            if (canAddToPlan) {
                DropdownMenuItem(
                    text = {
                        Text(
                            text = stringResource(
                                if (mediaType == MediaType.ANIME) R.string.add_to_plan_to_watch
                                else R.string.add_to_plan_to_read
                            )
                        )
                    },
                    shape = MenuDefaults.itemShape(index = 0, count = itemCount).shape,
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.PlaylistAdd,
                            contentDescription = null,
                            modifier = Modifier.size(MenuDefaults.LeadingIconSize)
                        )
                    },
                    onClick = {
                        onDismiss()
                        onAddToPlan()
                    },
                )
            }
            DropdownMenuItem(
                text = { Text(text = stringResource(R.string.not_interested)) },
                shape = MenuDefaults.itemShape(index = itemCount - 1, count = itemCount).shape,
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Rounded.Block,
                        contentDescription = null,
                        modifier = Modifier.size(MenuDefaults.LeadingIconSize)
                    )
                },
                onClick = {
                    onDismiss()
                    onNotInterested()
                },
            )
        }
    }
}

/**
 * Full-width card for the Recommendations screen: poster, title, reason, format and how many
 * MAL users recommended it, with Add to Plan and Not interested buttons.
 */
@Composable
fun RecommendationListItem(
    item: RecommendedMedia,
    posterKey: String,
    status: ListStatus?,
    hideScore: Boolean,
    onClick: () -> Unit,
    onAddToPlan: () -> Unit,
    onNotInterested: () -> Unit,
    modifier: Modifier = Modifier,
) {
    MediaCardRow(
        imageUrl = item.picture,
        onClick = onClick,
        modifier = modifier,
        posterKey = posterKey,
        contentSpacing = Spacing8,
        posterOverlay = {
            if (status != null) {
                PosterStatusBadge(
                    status = status,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(Spacing8)
                )
            }
        },
        trailing = {
            IconButton(onClick = onNotInterested, shapes = IconButtonDefaults.shapes()) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = stringResource(R.string.not_interested),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            if (status == null) {
                IconButton(onClick = onAddToPlan, shapes = IconButtonDefaults.shapes()) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.PlaylistAdd,
                        contentDescription = stringResource(
                            if (item.mediaType == MediaType.ANIME) R.string.add_to_plan_to_watch
                            else R.string.add_to_plan_to_read
                        ),
                        tint = MaterialTheme.colorScheme.primary,
                    )
                }
            }
        },
    ) {
        Text(
            text = item.userPreferredTitle(),
            style = MaterialTheme.typography.titleMediumEmphasized,
            color = MaterialTheme.colorScheme.onSurface,
            overflow = TextOverflow.Ellipsis,
            maxLines = 2
        )
        item.reasonPreferredTitle()?.let { RecommendationReason(reason = it) }
        Row(
            horizontalArrangement = Arrangement.spacedBy(Spacing8),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            item.mediaFormat?.let { MetaTag(text = it.localized()) }
            val mean = item.mean
            if (!hideScore && mean != null && mean > 0f) {
                MeanScore(score = mean.toString())
            }
            if (item.numRecommendations > 0) {
                MetaTag(
                    text = pluralStringResource(
                        R.plurals.num_recommended_by,
                        item.numRecommendations,
                        item.numRecommendations
                    )
                )
            }
        }
    }
}
