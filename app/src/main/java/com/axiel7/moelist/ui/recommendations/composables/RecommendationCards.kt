package com.axiel7.moelist.ui.recommendations.composables

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenuGroup
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.DropdownMenuPopup
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.axiel7.moelist.R
import com.axiel7.moelist.data.model.media.ListStatus
import com.axiel7.moelist.data.model.media.MediaType
import com.axiel7.moelist.data.model.recommendation.RecommendedMedia
import com.axiel7.moelist.ui.composables.LocalSnackbarHostState
import com.axiel7.moelist.ui.composables.SnackbarType
import com.axiel7.moelist.ui.composables.media.MEDIA_POSTER_MEDIUM_HEIGHT
import com.axiel7.moelist.ui.composables.media.MEDIA_POSTER_MEDIUM_WIDTH
import com.axiel7.moelist.ui.composables.media.MediaItemVertical
import com.axiel7.moelist.ui.composables.media.MediaPoster
import com.axiel7.moelist.ui.composables.media.MediaRowPosterWidth
import com.axiel7.moelist.ui.composables.media.MediaStatusIndicator
import com.axiel7.moelist.ui.composables.media.PosterStatusBadge
import com.axiel7.moelist.ui.composables.score.PosterScoreChip
import com.axiel7.moelist.ui.composables.showAppSnackbar
import com.axiel7.moelist.ui.icons.Icons
import com.axiel7.moelist.ui.icons.automirrored.rounded.PlaylistAdd
import com.axiel7.moelist.ui.icons.rounded.Block
import com.axiel7.moelist.ui.icons.rounded.Close
import com.axiel7.moelist.ui.theme.ContentMaxWidth
import com.axiel7.moelist.ui.theme.IconSizeMedium
import com.axiel7.moelist.ui.theme.MinTouchTarget
import com.axiel7.moelist.ui.theme.ScreenPadding
import com.axiel7.moelist.ui.theme.Spacing12
import com.axiel7.moelist.ui.theme.Spacing8
import com.axiel7.moelist.ui.theme.Spacing4
import com.axiel7.moelist.ui.userlist.composables.ListSegment
import kotlinx.coroutines.launch

private val ListPosterWidth = MEDIA_POSTER_MEDIUM_WIDTH.dp
private val ListPosterHeight = MEDIA_POSTER_MEDIUM_HEIGHT.dp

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
    Text(
        text = stringResource(R.string.because_you_liked, reason),
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.primary,
        maxLines = maxLines,
        overflow = TextOverflow.Ellipsis,
        modifier = modifier,
    )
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
    // Same as MediaItemVertical: null = as wide as the space it's given
    posterWidth: Dp? = MediaRowPosterWidth,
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
            posterWidth = posterWidth,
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
    // Two groups, so "Not interested" isn't tapped by mistake
    val groupCount = if (canAddToPlan) 2 else 1

    DropdownMenuPopup(expanded = expanded, onDismissRequest = onDismiss) {
        if (canAddToPlan) {
            DropdownMenuGroup(
                shapes = MenuDefaults.groupShape(index = 0, count = groupCount),
            ) {
                RecommendationMenuItem(
                    text = stringResource(
                        if (mediaType == MediaType.ANIME) R.string.add_to_plan_to_watch
                        else R.string.add_to_plan_to_read
                    ),
                    icon = Icons.AutoMirrored.Rounded.PlaylistAdd,
                    onClick = {
                        onDismiss()
                        onAddToPlan()
                    },
                )
            }
            Spacer(modifier = Modifier.height(MenuDefaults.GroupSpacing))
        }
        DropdownMenuGroup(
            shapes = MenuDefaults.groupShape(index = groupCount - 1, count = groupCount),
        ) {
            RecommendationMenuItem(
                text = stringResource(R.string.not_interested),
                icon = Icons.Rounded.Block,
                onClick = {
                    onDismiss()
                    onNotInterested()
                },
            )
        }
    }
}

/** The only item of its group. */
@Composable
private fun RecommendationMenuItem(
    text: String,
    icon: ImageVector,
    onClick: () -> Unit,
) {
    DropdownMenuItem(
        text = { Text(text = text) },
        shape = MenuDefaults.itemShape(index = 0, count = 1).shape,
        leadingIcon = {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(MenuDefaults.LeadingIconSize)
            )
        },
        onClick = onClick,
    )
}

/**
 * Full-width row for the Recommendations screen: poster with the score, title, reason, format
 * and how many MAL users recommended it, over a labelled Plan to Watch button and a dismiss
 * button. Rows form one connected group.
 *
 * @param index position in the group, for the connected corners
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun RecommendationListItem(
    item: RecommendedMedia,
    posterKey: String,
    status: ListStatus?,
    hideScore: Boolean,
    index: Int,
    count: Int,
    onClick: () -> Unit,
    onAddToPlan: () -> Unit,
    onNotInterested: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val mean = item.mean
    val details = listOfNotNull(
        item.mediaFormat?.localized(),
        if (item.numRecommendations > 0) {
            pluralStringResource(
                R.plurals.num_recommended_by,
                item.numRecommendations,
                item.numRecommendations
            )
        } else null,
    ).joinToString(" · ")

    ListSegment(
        index = index,
        count = count,
        horizontalPadding = ScreenPadding,
        onClick = onClick,
        // Full width on phones; capped and centred on tablets / foldables
        modifier = modifier
            .fillMaxWidth()
            .wrapContentWidth(Alignment.CenterHorizontally)
            .widthIn(max = ContentMaxWidth),
        leadingContent = {
            Box {
                MediaPoster(
                    url = item.picture,
                    sharedKey = posterKey,
                    modifier = Modifier.size(width = ListPosterWidth, height = ListPosterHeight)
                )
                if (!hideScore && mean != null && mean > 0f) {
                    PosterScoreChip(
                        score = mean,
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(Spacing8)
                    )
                }
                if (status != null) {
                    PosterStatusBadge(
                        status = status,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(Spacing8)
                    )
                }
            }
        },
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                // At least as tall as the poster, so the buttons sit at its bottom
                .heightIn(min = ListPosterHeight),
        ) {
            Text(
                text = item.userPreferredTitle(),
                style = MaterialTheme.typography.titleLargeEmphasized,
                color = MaterialTheme.colorScheme.onSurface,
                overflow = TextOverflow.Ellipsis,
                maxLines = 2
            )
            item.reasonPreferredTitle()?.let {
                RecommendationReason(reason = it, modifier = Modifier.padding(top = Spacing4))
            }
            if (details.isNotEmpty()) {
                Text(
                    text = details,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    overflow = TextOverflow.Ellipsis,
                    maxLines = 2,
                    modifier = Modifier.padding(top = Spacing4),
                )
            }

            Spacer(modifier = Modifier.weight(1f))

            Row(
                modifier = Modifier.padding(top = Spacing8),
                horizontalArrangement = Arrangement.spacedBy(Spacing8),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (status == null) {
                    AddToPlanButton(
                        mediaType = item.mediaType,
                        onClick = onAddToPlan,
                        modifier = Modifier.weight(1f),
                    )
                } else {
                    MediaStatusIndicator(status = status, modifier = Modifier.weight(1f))
                }
                FilledIconButton(
                    onClick = onNotInterested,
                    shapes = IconButtonDefaults.shapes(),
                    colors = IconButtonDefaults.filledIconButtonColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                        contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    ),
                    modifier = Modifier.size(MinTouchTarget),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = stringResource(R.string.not_interested),
                    )
                }
            }
        }
    }
}

/** "Plan to Watch" / "Plan to Read" as a button. Screen readers hear the whole action. */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun AddToPlanButton(
    mediaType: MediaType,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val isAnime = mediaType == MediaType.ANIME
    val description = stringResource(
        if (isAnime) R.string.add_to_plan_to_watch else R.string.add_to_plan_to_read
    )
    FilledTonalButton(
        onClick = onClick,
        shapes = ButtonDefaults.shapes(),
        contentPadding = PaddingValues(horizontal = Spacing12, vertical = Spacing4),
        modifier = modifier.heightIn(min = MinTouchTarget),
    ) {
        Icon(
            imageVector = Icons.AutoMirrored.Rounded.PlaylistAdd,
            contentDescription = null,
            modifier = Modifier.size(IconSizeMedium),
        )
        Spacer(modifier = Modifier.width(Spacing8))
        Text(
            text = stringResource(if (isAnime) R.string.ptw else R.string.ptr),
            // Wraps with large fonts rather than being cut off
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.clearAndSetSemantics { contentDescription = description },
        )
    }
}
