package com.axiel7.moelist.ui.composables.preferences

import com.axiel7.moelist.ui.theme.ShapeExtraSmall
import com.axiel7.moelist.ui.theme.ShapeSmall
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.axiel7.moelist.ui.base.ThemeStyle
import com.axiel7.moelist.ui.theme.BorderThin
import com.axiel7.moelist.ui.theme.ShapeLargeIncreased
import com.axiel7.moelist.ui.theme.Spacing4

/*
 * Previews shared by the settings and the onboarding steps, so their pickers look the same:
 * the theme modes and the two list styles.
 */

// Fixed sample colours for the mini screens, so each card shows what that mode looks like
// whatever theme is active right now
private val PreviewLightBackground = Color(0xFFFDF7FF)
private val PreviewLightContent = Color(0xFF1D1B20)
private val PreviewDarkBackground = Color(0xFF211F26)
private val PreviewDarkContent = Color(0xFFE6E0E9)

/**
 * A tiny screen in the given mode, accented with [accent] (usually the current primary).
 * "System" shows light and dark side by side; with [pureBlack] the dark side is true black.
 */
@Composable
fun ThemeMiniPreview(
    themeStyle: ThemeStyle,
    accent: Color,
    modifier: Modifier = Modifier,
    height: Dp = 72.dp,
    pureBlack: Boolean = false,
) {
    val darkBackground = if (pureBlack) Color.Black else PreviewDarkBackground
    // Concentric with the selected choice card around it (28dp corner, 8dp inset)
    val shape = ShapeLargeIncreased
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(shape)
            .border(BorderThin, MaterialTheme.colorScheme.outlineVariant, shape),
    ) {
        when (themeStyle) {
            ThemeStyle.FOLLOW_SYSTEM -> {
                MiniScreen(PreviewLightBackground, PreviewLightContent, accent, Modifier.weight(1f))
                MiniScreen(darkBackground, PreviewDarkContent, accent, Modifier.weight(1f))
            }
            ThemeStyle.LIGHT ->
                MiniScreen(PreviewLightBackground, PreviewLightContent, accent, Modifier.weight(1f))
            ThemeStyle.DARK ->
                MiniScreen(darkBackground, PreviewDarkContent, accent, Modifier.weight(1f))
        }
    }
}

@Composable
private fun MiniScreen(
    background: Color,
    content: Color,
    accent: Color,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxHeight()
            .background(background)
            .padding(8.dp),
        verticalArrangement = Arrangement.spacedBy(Spacing4),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(0.7f)
                .height(8.dp)
                .clip(CircleShape)
                .background(accent)
        )
        Box(
            modifier = Modifier
                .fillMaxWidth(0.9f)
                .height(4.dp)
                .clip(CircleShape)
                .background(content.copy(alpha = 0.25f))
        )
        Box(
            modifier = Modifier
                .fillMaxWidth(0.6f)
                .height(4.dp)
                .clip(CircleShape)
                .background(content.copy(alpha = 0.25f))
        )
        Spacer(Modifier.weight(1f))
        Box(
            modifier = Modifier
                .size(12.dp)
                .clip(CircleShape)
                .background(accent)
                .align(Alignment.End)
        )
    }
}

/**
 * A tiny anime / manga list: with tabs along the top ([tabs]) or a floating status button.
 * Drawn in the current theme.
 */
@Composable
fun ListStyleMiniPreview(
    tabs: Boolean,
    selected: Boolean,
    modifier: Modifier = Modifier,
    height: Dp = 84.dp,
) {
    val colors = MaterialTheme.colorScheme
    val line = colors.onSurfaceVariant.copy(alpha = 0.3f)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(ShapeLargeIncreased)
            .background(if (selected) colors.surface else colors.surfaceContainerHighest)
            .padding(12.dp),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            if (tabs) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    repeat(3) { index ->
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(10.dp)
                                .clip(CircleShape)
                                .background(if (index == 0) colors.primary else line)
                        )
                    }
                }
            }
            repeat(if (tabs) 2 else 3) { index ->
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .size(width = 14.dp, height = 16.dp)
                            .clip(ShapeExtraSmall)
                            .background(line)
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(if (index == 1) 0.5f else 0.7f)
                            .height(6.dp)
                            .clip(CircleShape)
                            .background(line)
                    )
                }
            }
        }
        if (!tabs) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .size(width = 40.dp, height = 20.dp)
                    .clip(ShapeSmall)
                    .background(colors.primary)
            )
        }
    }
}
