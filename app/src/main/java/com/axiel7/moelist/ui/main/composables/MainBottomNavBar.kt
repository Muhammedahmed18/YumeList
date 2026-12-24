package com.axiel7.moelist.ui.main.composables

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.axiel7.moelist.ui.base.BottomDestination
import com.axiel7.moelist.ui.base.navigation.Navigator
import com.axiel7.moelist.ui.theme.BorderThin
import com.axiel7.moelist.ui.theme.IconSizeDefault
import com.axiel7.moelist.ui.theme.LocalPureBlack
import com.axiel7.moelist.ui.theme.Motion
import com.axiel7.moelist.ui.theme.ShapeFull
import com.axiel7.moelist.ui.theme.Spacing12
import com.axiel7.moelist.ui.theme.Spacing16
import com.axiel7.moelist.ui.theme.Spacing4
import com.axiel7.moelist.ui.theme.Spacing8

private val NavItemHeight = 48.dp
private val NavBarElevation = 6.dp

/**
 * Phone navigation: a floating pill, only as wide as its tabs. The selected tab is a filled
 * pill with its icon and label; the others show their icon.
 *
 * Screens draw underneath it and pad their scrolling content by its height. It keeps its size
 * and only slides down out of view when hidden, so that padding never changes and content
 * doesn't jump.
 */
@Composable
fun MainBottomNavBar(
    navigator: Navigator,
    isVisible: Boolean,
    onItemSelected: (Int) -> Unit,
) {
    val haptic = LocalHapticFeedback.current
    val hidden by animateFloatAsState(
        targetValue = if (isVisible) 0f else 1f,
        animationSpec = Motion.spatial(),
        label = "bottomBarSlide",
    )

    // Not clickable itself, so touches beside the pill reach the screen underneath
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer { translationY = size.height * hidden }
            .navigationBarsPadding()
            .padding(top = Spacing4, bottom = Spacing12)
            // Hidden bar: not focusable / readable by TalkBack
            .then(if (isVisible) Modifier else Modifier.clearAndSetSemantics {}),
        contentAlignment = Alignment.Center,
    ) {
        Surface(
            shape = ShapeFull,
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            shadowElevation = NavBarElevation,
            // A shadow doesn't show on pure black, so outline the pill there
            border = if (LocalPureBlack.current) {
                BorderStroke(BorderThin, MaterialTheme.colorScheme.outlineVariant)
            } else null,
        ) {
            Row(
                modifier = Modifier
                    .padding(Spacing8)
                    .selectableGroup(),
                horizontalArrangement = Arrangement.spacedBy(Spacing4),
            ) {
                BottomDestination.values.forEachIndexed { index, dest ->
                    val isSelected = dest.route == navigator.state.currentTab

                    NavPillItem(
                        destination = dest,
                        selected = isSelected,
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            if (isSelected) {
                                navigator.popToRoot()
                            } else {
                                onItemSelected(index)
                                navigator.navigate(dest.route)
                            }
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun NavPillItem(
    destination: BottomDestination,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val container by animateColorAsState(
        targetValue = if (selected) colors.secondaryContainer else Color.Transparent,
        animationSpec = Motion.effects(),
        label = "navItemContainer",
    )
    val content by animateColorAsState(
        targetValue = if (selected) colors.onSecondaryContainer else colors.onSurfaceVariant,
        animationSpec = Motion.effects(),
        label = "navItemContent",
    )
    val title = stringResource(destination.title)

    Row(
        modifier = Modifier
            .heightIn(min = NavItemHeight)
            .clip(ShapeFull)
            .background(container)
            .selectable(selected = selected, onClick = onClick, role = Role.Tab)
            .padding(horizontal = Spacing16),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            // Outlined when unselected, filled when selected (same for every tab)
            imageVector = if (selected) destination.iconSelected else destination.icon,
            // The label names the selected tab; the others need the name here
            contentDescription = if (selected) null else title,
            tint = content,
            modifier = Modifier.size(IconSizeDefault),
        )
        AnimatedVisibility(
            visible = selected,
            enter = fadeIn(Motion.effects()) + expandHorizontally(Motion.fastSpatial()),
            exit = fadeOut(Motion.fastEffects()) + shrinkHorizontally(Motion.fastSpatial()),
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelLargeEmphasized,
                color = content,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(start = Spacing8),
            )
        }
    }
}
