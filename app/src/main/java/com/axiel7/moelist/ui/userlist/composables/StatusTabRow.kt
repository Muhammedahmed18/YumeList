package com.axiel7.moelist.ui.userlist.composables

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.ButtonGroupDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ToggleButton
import androidx.compose.material3.ToggleButtonDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.axiel7.moelist.data.model.media.ListStatus
import com.axiel7.moelist.ui.base.TabRowItem
import com.axiel7.moelist.ui.theme.ConnectedGap
import com.axiel7.moelist.ui.theme.IconSizeEmphasized
import com.axiel7.moelist.ui.theme.IconTextSpacing
import com.axiel7.moelist.ui.theme.MinTouchTarget
import com.axiel7.moelist.ui.theme.Motion
import com.axiel7.moelist.ui.theme.ScreenPadding
import com.axiel7.moelist.ui.theme.Spacing12
import kotlinx.coroutines.launch

/** Widest a closed tab gets; it shrinks to [MinTouchTarget] when the open one needs the room. */
private val ClosedTabMaxWidth = 54.dp

/** What the icon of a tab takes up beside its name. */
private val TabIconWidth = IconSizeEmphasized + IconTextSpacing

/**
 * Status selector for the user list (Watching, Completed, On hold...): one M3 Expressive connected
 * button group with every status in view, synced with the list's [pagerState].
 *
 * - The open status is filled, fully round and shows its name; the others show their icon, and
 *   their name to screen readers. Wide screens have room for every name.
 * - Swiping the pager opens the matching tab.
 * - Where even the open tab doesn't fit (large fonts, long translations) the row scrolls.
 * - The haptic tick on page change stays where it was (UserMediaListWithTabsView).
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun StatusTabRow(
    tabs: Array<TabRowItem<ListStatus>>,
    pagerState: PagerState,
    modifier: Modifier = Modifier,
) {
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current
    val labelStyle = MaterialTheme.typography.titleSmallEmphasized
    val measurer = rememberTextMeasurer()
    val labels = tabs.map { it.value.localized() }
    // Width each tab needs to show its name on one line (+1dp: text widths are rounded)
    val openWidths = remember(labels, labelStyle, density) {
        labels.map { label ->
            with(density) { measurer.measure(label, labelStyle).size.width.toDp() } +
                TabIconWidth + Spacing12 * 2 + 1.dp
        }
    }
    val openTabRequester = remember { BringIntoViewRequester() }
    LaunchedEffect(pagerState.currentPage) { openTabRequester.bringIntoView() }

    BoxWithConstraints(modifier = modifier) {
        val available = maxWidth - ScreenPadding * 2 - ConnectedGap * (tabs.size - 1)
        val showEveryName = openWidths.fold(0.dp, Dp::plus) <= available
        val openIndex = pagerState.currentPage.coerceIn(tabs.indices)
        // Small phones: a long name goes without its icon, to keep every status in view
        val openHasIcon = showEveryName ||
            openWidths[openIndex] <= available - MinTouchTarget * (tabs.size - 1)
        val openWidth = openWidths[openIndex] - if (openHasIcon) 0.dp else TabIconWidth
        val closedWidth = ((available - openWidth) / (tabs.size - 1))
            .coerceIn(MinTouchTarget, ClosedTabMaxWidth)

        Row(
            modifier = Modifier
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = ScreenPadding)
                // A single-choice group for screen readers
                .selectableGroup(),
            horizontalArrangement = Arrangement.spacedBy(ConnectedGap),
        ) {
            tabs.forEachIndexed { index, tab ->
                val selected = index == openIndex
                val showName = selected || showEveryName
                val width by animateDpAsState(
                    targetValue = when {
                        showEveryName -> openWidths[index]
                        selected -> maxOf(
                            available - closedWidth * (tabs.size - 1),
                            openWidth
                        )
                        else -> closedWidth
                    },
                    animationSpec = Motion.fastSpatial(),
                    label = "statusTabWidth",
                )
                ToggleButton(
                    checked = selected,
                    modifier = Modifier
                        .then(
                            if (selected) Modifier.bringIntoViewRequester(openTabRequester)
                            else Modifier
                        )
                        .width(width)
                        .heightIn(min = MinTouchTarget)
                        .semantics { role = Role.RadioButton },
                    onCheckedChange = {
                        // Tapping the selected status again does nothing
                        if (!selected) {
                            scope.launch { pagerState.animateScrollToPage(index) }
                        }
                    },
                    shapes = when (index) {
                        0 -> ButtonGroupDefaults.connectedLeadingButtonShapes()
                        tabs.lastIndex -> ButtonGroupDefaults.connectedTrailingButtonShapes()
                        else -> ButtonGroupDefaults.connectedMiddleButtonShapes()
                    },
                    colors = ToggleButtonDefaults.colors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                    ),
                    contentPadding = PaddingValues(horizontal = Spacing12),
                ) {
                    if (!selected || openHasIcon) {
                        Icon(
                            imageVector = tab.value.icon,
                            contentDescription = if (showName) null else labels[index],
                            modifier = Modifier.size(IconSizeEmphasized),
                        )
                        if (showName) Spacer(modifier = Modifier.width(IconTextSpacing))
                    }
                    if (showName) {
                        Text(
                            text = labels[index],
                            style = labelStyle,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }
    }
}
