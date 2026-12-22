package com.axiel7.moelist.ui.composables.preferences

import android.os.Build
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.axiel7.moelist.R
import com.axiel7.moelist.data.model.media.TitleLanguage
import com.axiel7.moelist.ui.base.ColorPalette
import com.axiel7.moelist.ui.base.StartTab
import com.axiel7.moelist.ui.base.ThemeStyle
import com.axiel7.moelist.ui.composables.ConnectedChoiceGroup
import com.axiel7.moelist.ui.icons.Icons
import com.axiel7.moelist.ui.icons.automirrored.rounded.MenuBook
import com.axiel7.moelist.ui.icons.filled.Tv
import com.axiel7.moelist.ui.icons.rounded.ArrowDropDown
import com.axiel7.moelist.ui.icons.rounded.AutoAwesome
import com.axiel7.moelist.ui.icons.rounded.Check
import com.axiel7.moelist.ui.icons.rounded.Contrast
import com.axiel7.moelist.ui.icons.rounded.History
import com.axiel7.moelist.ui.icons.rounded.Home
import com.axiel7.moelist.ui.icons.rounded.Tab
import com.axiel7.moelist.ui.theme.ButtonHeightMedium
import com.axiel7.moelist.ui.theme.IconSizeInline
import com.axiel7.moelist.ui.theme.MinTouchTarget
import com.axiel7.moelist.ui.theme.IconSizeMedium
import com.axiel7.moelist.ui.theme.IconSizeSmall
import com.axiel7.moelist.ui.theme.Spacing12
import com.axiel7.moelist.ui.theme.Spacing8
import com.axiel7.moelist.ui.theme.Spacing4
import com.axiel7.moelist.ui.theme.Spacing2
import com.axiel7.moelist.ui.theme.Motion
import com.axiel7.moelist.ui.theme.colorSchemeFor
import com.axiel7.moelist.ui.theme.ShapeLarge

// Colour palette swatch
private val SwatchSize = 48.dp
private val SwatchRingWidth = 3.dp
/** Space between the ring and the swatch colours; grows when selected. */
private val SwatchInset = 2.dp
private val SwatchSelectedInset = 4.dp
private val SwatchBadgeSize = 24.dp
/** Column width of a swatch when they wrap, so the rows line up. */
private val SwatchCellWidth = 72.dp

/** Shown by the title language pickers when there's no title from the user's list. */
internal const val EXAMPLE_TITLE_ROMAJI = "Shingeki no Kyojin"
internal const val EXAMPLE_TITLE_ENGLISH = "Attack on Titan"
internal const val EXAMPLE_TITLE_JAPANESE = "進撃の巨人"

/*
 * Pickers for the Appearance and Navigation settings. The onboarding "Make it yours" step
 * shares the colour picker, icons, labels and choices:
 *
 * - [ThemeModePicker] + [PureBlackOption]: Follow system / Light / Dark as an M3 connected
 *   button group, with a "Pure black" chip under it while the app can be dark.
 * - [ColorPalettePicker]: M3-style palette swatches, Dynamic (wallpaper) first.
 * - [StartTabPicker]: where the app opens, as a connected button group.
 * - [TitleLanguagePicker]: Romaji / English / Japanese as a connected button group, with a
 *   "Shown as" line for the selected one.
 * - [ListStylePicker]: floating status button or tabs on the anime / manga lists, as a
 *   connected button group.
 */

// ── Connected button group ────────────────────────────────────────────────────

/** A [ConnectedChoiceGroup] of labelled options. With [icon], the icon sits above the label. */
@Composable
private fun <T> LabeledChoiceGroup(
    options: List<T>,
    selected: T,
    onSelect: (T) -> Unit,
    labelRes: (T) -> Int,
    modifier: Modifier = Modifier,
    icon: ((T) -> ImageVector)? = null,
) {
    ConnectedChoiceGroup(
        options = options,
        selected = selected,
        onSelect = onSelect,
        modifier = modifier,
        minButtonHeight = if (icon != null) ButtonHeightMedium else MinTouchTarget,
        contentPadding = PaddingValues(horizontal = Spacing4, vertical = Spacing8),
    ) { option ->
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            if (icon != null) {
                Icon(
                    imageVector = icon(option),
                    contentDescription = null,
                    modifier = Modifier.size(IconSizeMedium),
                )
                Spacer(Modifier.height(Spacing2))
            }
            Text(
                text = stringResource(labelRes(option)),
                style = MaterialTheme.typography.labelMedium,
                textAlign = TextAlign.Center,
            )
        }
    }
}

// ── Theme mode ────────────────────────────────────────────────────────────────

private val ThemeModes = listOf(ThemeStyle.FOLLOW_SYSTEM, ThemeStyle.LIGHT, ThemeStyle.DARK)

/** "Follow system" spelled out here (the setting value itself is still called System). */
internal val ThemeStyle.pickerLabel: Int
    get() = when (this) {
        ThemeStyle.FOLLOW_SYSTEM -> R.string.follow_system
        ThemeStyle.LIGHT -> R.string.theme_light
        ThemeStyle.DARK -> R.string.theme_dark
    }

/** Follow system / Light / Dark: icons above labels, as a connected button group. */
@Composable
fun ThemeModePicker(
    selected: ThemeStyle,
    onSelect: (ThemeStyle) -> Unit,
    modifier: Modifier = Modifier,
) {
    LabeledChoiceGroup(
        options = ThemeModes,
        selected = selected,
        onSelect = onSelect,
        labelRes = { it.pickerLabel },
        icon = { it.icon },
        modifier = modifier,
    )
}

/**
 * "Pure black" as a filter chip under the theme buttons. It only exists while the app can be
 * dark (Dark or Follow system), so it slides away in Light mode instead of sitting greyed out.
 * With Follow system, a short hint says when it applies.
 */
@Composable
fun PureBlackOption(
    theme: ThemeStyle,
    pureBlack: Boolean,
    onPureBlackChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    AnimatedVisibility(
        visible = theme != ThemeStyle.LIGHT,
        modifier = modifier,
        enter = fadeIn(Motion.effects()) + expandVertically(Motion.spatial()),
        exit = fadeOut(Motion.effects()) + shrinkVertically(Motion.spatial()),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = Spacing8),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            FilterChip(
                selected = pureBlack,
                onClick = { onPureBlackChange(!pureBlack) },
                label = { Text(text = stringResource(R.string.pure_black_chip)) },
                leadingIcon = {
                    Icon(
                        imageVector = if (pureBlack) Icons.Rounded.Check else Icons.Rounded.Contrast,
                        contentDescription = null,
                        modifier = Modifier.size(FilterChipDefaults.IconSize),
                    )
                },
                // Changes shape when pressed and selected. This overload defaults to tonal
                // colors, so the previous ones are passed to keep the chip's look
                shapes = FilterChipDefaults.shapes(),
                colors = FilterChipDefaults.filterChipColors(),
            )
            // Says who it's for (AMOLED / OLED) and, with Follow system, when it applies
            if (theme != ThemeStyle.LIGHT) {
                Spacer(Modifier.width(Spacing12))
                Text(
                    text = stringResource(
                        if (theme == ThemeStyle.FOLLOW_SYSTEM) R.string.pure_black_system_hint
                        else R.string.pure_black_amoled_hint
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

// ── Colour palette ────────────────────────────────────────────────────────────

/**
 * One swatch per palette, like Android's own "Wallpaper & style" picker: Dynamic (wallpaper
 * colours) first, then Yume Blue and the built-in palettes. Each swatch shows the palette's
 * real primary / secondary / tertiary colours in the current light or dark mode.
 * Below Android 12 there are no wallpaper colours, so Dynamic isn't offered there.
 *
 * @param wrap false = one row that scrolls sideways; true = wraps onto more rows, so every
 * palette is visible at once
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ColorPalettePicker(
    selected: ColorPalette,
    onSelect: (ColorPalette) -> Unit,
    modifier: Modifier = Modifier,
    wrap: Boolean = false,
) {
    val context = LocalContext.current
    val isDark = MaterialTheme.colorScheme.surface.luminance() < 0.5f
    val dynamicAvailable = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
    val palettes = remember(dynamicAvailable) {
        if (dynamicAvailable) ColorPalette.entries.toList()
        else ColorPalette.entries.filter { it != ColorPalette.DYNAMIC }
    }
    // Below Android 12 a saved "Dynamic" shows as Yume Blue, which is what the app uses then
    val current = if (!dynamicAvailable && selected == ColorPalette.DYNAMIC) ColorPalette.YUME
    else selected

    val swatches: @Composable (Modifier) -> Unit = { swatchModifier ->
        palettes.forEach { palette ->
            val scheme = remember(palette, isDark) { colorSchemeFor(palette, isDark, context) }
            PaletteSwatch(
                name = stringResource(palette.stringRes),
                primary = scheme.primary,
                secondary = scheme.secondary,
                tertiary = scheme.tertiary,
                isDynamic = palette == ColorPalette.DYNAMIC,
                selected = current == palette,
                onClick = { onSelect(palette) },
                modifier = swatchModifier,
            )
        }
    }

    if (wrap) {
        FlowRow(
            modifier = modifier
                .fillMaxWidth()
                .selectableGroup(),
            horizontalArrangement = Arrangement.spacedBy(Spacing4, Alignment.CenterHorizontally),
            verticalArrangement = Arrangement.spacedBy(Spacing8),
        ) {
            swatches(Modifier.widthIn(min = SwatchCellWidth))
        }
    } else {
        Row(
            modifier = modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .selectableGroup(),
            horizontalArrangement = Arrangement.spacedBy(Spacing4),
        ) {
            swatches(Modifier)
        }
    }
}

/**
 * A round swatch split M3-style: primary on the top half, secondary bottom-left, tertiary
 * bottom-right. Selected: a ring springs out around it and a check pops in the middle.
 */
@Composable
private fun PaletteSwatch(
    name: String,
    primary: Color,
    secondary: Color,
    tertiary: Color,
    isDynamic: Boolean,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    val ringWidth by animateDpAsState(
        targetValue = if (selected) SwatchRingWidth else 0.dp,
        animationSpec = Motion.fastSpatial(),
        label = "swatchRing",
    )
    val ringColor by animateColorAsState(
        targetValue = if (selected) colors.primary else Color.Transparent,
        animationSpec = Motion.fastEffects(),
        label = "swatchRingColor",
    )
    val inset by animateDpAsState(
        targetValue = if (selected) SwatchSelectedInset else SwatchInset,
        animationSpec = Motion.fastSpatial(),
        label = "swatchInset",
    )

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .clip(ShapeLarge)
            .selectable(selected = selected, onClick = onClick, role = Role.RadioButton)
            .padding(horizontal = Spacing4, vertical = Spacing4),
    ) {
        Box(
            modifier = Modifier
                .size(SwatchSize)
                .border(ringWidth, ringColor, CircleShape)
                .padding(inset),
            contentAlignment = Alignment.Center,
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val arcSize = Size(size.width, size.height)
                // Top half: primary
                drawArc(primary, startAngle = 180f, sweepAngle = 180f, useCenter = true, size = arcSize)
                // Bottom right: tertiary · bottom left: secondary
                drawArc(tertiary, startAngle = 0f, sweepAngle = 90f, useCenter = true, size = arcSize)
                drawArc(secondary, startAngle = 90f, sweepAngle = 90f, useCenter = true, size = arcSize)
            }
            when {
                selected -> SwatchBadge {
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = null,
                        tint = colors.onSurface,
                        modifier = Modifier.size(IconSizeSmall),
                    )
                }
                isDynamic -> SwatchBadge {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = colors.onSurface,
                        modifier = Modifier.size(IconSizeInline),
                    )
                }
            }
        }
        Text(
            text = name,
            style = if (selected) MaterialTheme.typography.labelSmallEmphasized
            else MaterialTheme.typography.labelSmall,
            color = if (selected) colors.onSurface else colors.onSurfaceVariant,
            maxLines = 1,
            modifier = Modifier.padding(top = Spacing2),
        )
    }
}

/** The small round chip in the middle of a swatch (check when selected, sparkle for Dynamic). */
@Composable
private fun SwatchBadge(content: @Composable () -> Unit) {
    Box(
        modifier = Modifier
            .size(SwatchBadgeSize)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.9f)),
        contentAlignment = Alignment.Center,
    ) {
        content()
    }
}

// ── Start tab ─────────────────────────────────────────────────────────────────

/** The tabs the app can open on (More isn't offered). */
val StartTabChoices = listOf(StartTab.LAST_USED, StartTab.HOME, StartTab.ANIME, StartTab.MANGA)

val StartTab.pickerIcon: ImageVector
    get() = when (this) {
        StartTab.LAST_USED -> Icons.Rounded.History
        StartTab.HOME -> Icons.Rounded.Home
        StartTab.ANIME -> Icons.Filled.Tv
        StartTab.MANGA -> Icons.AutoMirrored.Rounded.MenuBook
    }

/** Last used / Home / Anime / Manga: icons above labels, as a connected button group. */
@Composable
fun StartTabPicker(
    selected: StartTab,
    onSelect: (StartTab) -> Unit,
    modifier: Modifier = Modifier,
) {
    LabeledChoiceGroup(
        options = StartTabChoices,
        selected = selected,
        onSelect = onSelect,
        labelRes = { it.stringRes },
        icon = { it.pickerIcon },
        modifier = modifier,
    )
}

// ── Title language ────────────────────────────────────────────────────────────

/**
 * Romaji / English / Japanese as a connected button group, with one line under it showing a
 * title the way the selected language writes it. Pass a title from the user's own list when
 * there is one; otherwise a well-known example is used.
 */
@Composable
fun TitleLanguagePicker(
    selected: TitleLanguage,
    onSelect: (TitleLanguage) -> Unit,
    modifier: Modifier = Modifier,
    romajiSample: String = EXAMPLE_TITLE_ROMAJI,
    englishSample: String = EXAMPLE_TITLE_ENGLISH,
    japaneseSample: String = EXAMPLE_TITLE_JAPANESE,
    showSample: Boolean = true,
) {
    Column(modifier = modifier.fillMaxWidth()) {
        LabeledChoiceGroup(
            options = TitleLanguage.entries.toList(),
            selected = selected,
            onSelect = onSelect,
            labelRes = { it.stringRes },
        )
        if (showSample) {
            val sample = when (selected) {
                TitleLanguage.ROMAJI -> romajiSample
                TitleLanguage.ENGLISH -> englishSample
                TitleLanguage.JAPANESE -> japaneseSample
            }
            // Read here: AnimatedContent's transitionSpec isn't @Composable
            val fade = Motion.fastEffects<Float>()
            AnimatedContent(
                targetState = sample,
                transitionSpec = { fadeIn(fade) togetherWith fadeOut(fade) },
                label = "titleSample",
            ) { text ->
                Text(
                    text = stringResource(R.string.title_shown_as, text),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = Spacing8, top = Spacing8),
                )
            }
        }
    }
}

// ── List style ────────────────────────────────────────────────────────────────

/**
 * How the anime / manga lists switch status: a floating button that opens a menu
 * ([useListTabs] off) or tabs along the top (on). A connected button group like the others,
 * with one line under it explaining the selected option ([showDescription]).
 */
@Composable
fun ListStylePicker(
    useListTabs: Boolean,
    onUseListTabsChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    showDescription: Boolean = true,
) {
    Column(modifier = modifier.fillMaxWidth()) {
        LabeledChoiceGroup(
            options = listOf(false, true),
            selected = useListTabs,
            onSelect = onUseListTabsChange,
            labelRes = { tabs -> if (tabs) R.string.list_style_tabs else R.string.list_style_fab },
            icon = { tabs -> if (tabs) Icons.Rounded.Tab else Icons.Rounded.ArrowDropDown },
        )
        if (showDescription) {
            // Read here: AnimatedContent's transitionSpec isn't @Composable
            val fade = Motion.fastEffects<Float>()
            AnimatedContent(
                targetState = useListTabs,
                transitionSpec = { fadeIn(fade) togetherWith fadeOut(fade) },
                label = "listStyleHint",
            ) { tabs ->
                Text(
                    text = stringResource(
                        if (tabs) R.string.list_style_tabs_desc else R.string.list_style_fab_desc
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = Spacing8, top = Spacing8),
                )
            }
        }
    }
}
