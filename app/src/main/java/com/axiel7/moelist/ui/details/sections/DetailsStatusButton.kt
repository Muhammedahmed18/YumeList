package com.axiel7.moelist.ui.details.sections

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenuGroup
import androidx.compose.material3.DropdownMenuPopup
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuDefaults
import androidx.compose.material3.SelectableDropdownMenuItem
import androidx.compose.material3.SplitButtonDefaults
import androidx.compose.material3.SplitButtonLayout
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.axiel7.moelist.R
import com.axiel7.moelist.data.model.media.ListStatus
import com.axiel7.moelist.ui.icons.Icons
import com.axiel7.moelist.ui.icons.rounded.Add
import com.axiel7.moelist.ui.icons.rounded.KeyboardArrowDown
import com.axiel7.moelist.ui.theme.ButtonHeightMedium
import com.axiel7.moelist.ui.theme.Motion

/** Height of the status button (M3 Expressive "Medium"). */
private val StatusButtonHeight: Dp = ButtonHeightMedium

/**
 * The user's list status as an M3 Expressive **split button**.
 *
 * - Leading button: shows the current status (or "Add") and opens the full edit sheet.
 * - Trailing button: opens a menu to change the status in one tap; its arrow flips while open.
 *   The current status is highlighted in the menu.
 * - Both halves squish their inner corners while pressed (Expressive pressed shape).
 * - Filled when the entry isn't in the list yet (primary action "Add"), tonal once it is.
 *
 * @param currentStatus null when the entry isn't in the user's list
 * @param statuses the statuses for this media type, in menu order
 * @param isUpdating a status change (or its undo) is being saved: the button shows
 *   [pendingStatus] with a loading indicator and can't be used until it's done
 * @param pendingStatus the status being saved (null = being removed from the list)
 * @param isNotYetAired an anime with no episodes out yet: it can't be set to completed
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun DetailsStatusButton(
    currentStatus: ListStatus?,
    statuses: Array<ListStatus>,
    onEditClick: () -> Unit,
    onStatusSelected: (ListStatus) -> Unit,
    modifier: Modifier = Modifier,
    isUpdating: Boolean = false,
    pendingStatus: ListStatus? = null,
    // false = only as wide as its label (inside the progress card)
    fillWidth: Boolean = true,
    isNotYetAired: Boolean = false,
) {
    val widthModifier = if (fillWidth) Modifier.fillMaxWidth() else Modifier
    var menuOpen by remember { mutableStateOf(false) }
    // While saving, show the status being saved so the change is visible straight away
    val shownStatus = if (isUpdating) pendingStatus else currentStatus
    val colors = if (shownStatus == null) ButtonDefaults.buttonColors()
    else ButtonDefaults.filledTonalButtonColors()
    val changeStatusLabel = stringResource(R.string.change_status)
    val menuStateLabel = stringResource(
        if (menuOpen) R.string.state_expanded else R.string.state_collapsed
    )

    Box(modifier = modifier) {
        SplitButtonLayout(
            modifier = widthModifier,
            leadingButton = {
                SplitButtonDefaults.LeadingButton(
                    // Taps are ignored while saving (kept enabled so the new status isn't greyed out)
                    onClick = { if (!isUpdating) onEditClick() },
                    modifier = widthModifier.heightIn(min = StatusButtonHeight),
                    shapes = SplitButtonDefaults.leadingButtonShapesFor(StatusButtonHeight),
                    colors = colors,
                    contentPadding = SplitButtonDefaults.leadingButtonContentPaddingFor(StatusButtonHeight),
                ) {
                    if (isUpdating) {
                        LoadingIndicator(
                            modifier = Modifier.size(
                                SplitButtonDefaults.leadingButtonIconSizeFor(StatusButtonHeight) + 6.dp
                            ),
                            color = LocalContentColor.current,
                        )
                    } else {
                        Icon(
                            imageVector = shownStatus?.icon ?: Icons.Rounded.Add,
                            contentDescription = null,
                            modifier = Modifier.size(SplitButtonDefaults.leadingButtonIconSizeFor(StatusButtonHeight))
                        )
                    }
                    Spacer(modifier = Modifier.size(ButtonDefaults.IconSpacing))
                    Text(
                        text = shownStatus?.localized() ?: stringResource(R.string.add),
                        style = MaterialTheme.typography.titleMediumEmphasized,
                        // Wraps where a large font doesn't fit on one line
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            },
            trailingButton = {
                SplitButtonDefaults.TrailingButton(
                    checked = menuOpen,
                    onCheckedChange = { if (!isUpdating) menuOpen = it },
                    modifier = Modifier
                        .heightIn(min = StatusButtonHeight)
                        .semantics {
                            contentDescription = changeStatusLabel
                            stateDescription = menuStateLabel
                        },
                    shapes = SplitButtonDefaults.trailingButtonShapesFor(StatusButtonHeight),
                    colors = colors,
                    contentPadding = SplitButtonDefaults.trailingButtonContentPaddingFor(StatusButtonHeight),
                ) {
                    val rotation by animateFloatAsState(
                        targetValue = if (menuOpen) 180f else 0f,
                        animationSpec = Motion.fastSpatial(),
                        label = "statusMenuArrow"
                    )
                    Icon(
                        imageVector = Icons.Rounded.KeyboardArrowDown,
                        contentDescription = null,
                        modifier = Modifier
                            .size(SplitButtonDefaults.trailingButtonIconSizeFor(StatusButtonHeight))
                            .graphicsLayer { rotationZ = rotation }
                    )
                }
            },
        )

        // M3 Expressive menu: rounded group with selectable rows. The current status is
        // highlighted (tinted, rounded background, bold text) instead of showing a tick.
        DropdownMenuPopup(
            expanded = menuOpen && !isUpdating,
            onDismissRequest = { menuOpen = false },
        ) {
            DropdownMenuGroup(
                shapes = MenuDefaults.groupShape(index = 0, count = 1),
            ) {
                statuses.forEachIndexed { index, status ->
                    val selected = status == currentStatus
                    SelectableDropdownMenuItem(
                        selected = selected,
                        onClick = {
                            menuOpen = false
                            if (!selected) onStatusSelected(status)
                        },
                        text = {
                            Text(
                                text = status.localized(),
                                style = if (selected) MaterialTheme.typography.bodyLargeEmphasized
                                else MaterialTheme.typography.bodyLarge
                            )
                        },
                        shapes = MenuDefaults.itemShape(index = index, count = statuses.size),
                        enabled = selected || status != ListStatus.COMPLETED || !isNotYetAired,
                        leadingIcon = {
                            Icon(
                                imageVector = status.icon,
                                contentDescription = null,
                                modifier = Modifier.size(MenuDefaults.LeadingIconSize)
                            )
                        },
                        // Same icon when selected: the highlight already marks it
                        selectedLeadingIcon = {
                            Icon(
                                imageVector = status.icon,
                                contentDescription = null,
                                modifier = Modifier.size(MenuDefaults.LeadingIconSize)
                            )
                        },
                        colors = MenuDefaults.selectableItemColors(
                            selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                            selectedTextColor = MaterialTheme.colorScheme.onSecondaryContainer,
                            selectedLeadingIconColor = MaterialTheme.colorScheme.primary,
                        ),
                    )
                }
            }
        }
    }
}
