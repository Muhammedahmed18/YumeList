package com.axiel7.moelist.ui.main.composables

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ShortNavigationBar
import androidx.compose.material3.ShortNavigationBarDefaults
import androidx.compose.material3.ShortNavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.style.TextOverflow
import com.axiel7.moelist.ui.base.BottomDestination
import com.axiel7.moelist.ui.base.navigation.Navigator
import com.axiel7.moelist.ui.theme.LocalPureBlack
import com.axiel7.moelist.ui.theme.Motion

/**
 * Phone navigation: the Material 3 Expressive [ShortNavigationBar], with an icon and a label on
 * every tab. Same destinations and behaviour as [MainNavigationRail].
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

    ShortNavigationBar(
        modifier = Modifier
            .graphicsLayer { translationY = size.height * hidden }
            // Hidden bar: not focusable / readable by TalkBack
            .then(if (isVisible) Modifier else Modifier.clearAndSetSemantics {}),
        // Fully black in the pure black theme, like the page behind it
        containerColor = if (LocalPureBlack.current) MaterialTheme.colorScheme.surface
        else ShortNavigationBarDefaults.containerColor,
    ) {
        BottomDestination.values.forEachIndexed { index, dest ->
            val isSelected = dest.route == navigator.state.currentTab

            ShortNavigationBarItem(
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
                icon = {
                    Icon(
                        // Outlined when unselected, filled when selected (same for every tab)
                        imageVector = if (isSelected) dest.iconSelected else dest.icon,
                        contentDescription = null,
                    )
                },
                label = {
                    Text(
                        text = stringResource(dest.title),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                },
            )
        }
    }
}
