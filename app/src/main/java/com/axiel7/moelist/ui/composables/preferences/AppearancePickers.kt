package com.axiel7.moelist.ui.composables.preferences

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.shape.CornerSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.ToggleButtonDefaults
import androidx.compose.material3.ToggleButtonShapes
import androidx.compose.ui.geometry.Offset
import androidx.graphics.shapes.Morph
import com.axiel7.moelist.ui.composables.MorphShape
import com.axiel7.moelist.ui.theme.ConnectedGap
import com.axiel7.moelist.ui.theme.ConnectedLargeInnerCorner
import com.axiel7.moelist.ui.theme.ConnectedLargeOuterCorner
import com.axiel7.moelist.ui.theme.IconSizeCompact
import com.axiel7.moelist.ui.theme.IconSizeDefault
import com.axiel7.moelist.ui.theme.ShapeMedium
import com.axiel7.moelist.ui.theme.connectedRowShape
import com.axiel7.moelist.ui.theme.labelAutoSize
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import com.axiel7.moelist.ui.theme.ShapeCardLarge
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
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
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
import com.axiel7.moelist.ui.icons.rounded.AutoAwesome
import com.axiel7.moelist.ui.icons.rounded.Check
import com.axiel7.moelist.ui.icons.rounded.Contrast
import com.axiel7.moelist.ui.icons.rounded.History
import com.axiel7.moelist.ui.icons.rounded.Home
import com.axiel7.moelist.ui.theme.ButtonHeightMedium
import com.axiel7.moelist.ui.theme.IconSizeInline
import com.axiel7.moelist.ui.theme.IconSizeSmall
import com.axiel7.moelist.ui.theme.Spacing12
import com.axiel7.moelist.ui.theme.Spacing8
import com.axiel7.moelist.ui.theme.Spacing4
import com.axiel7.moelist.ui.theme.Motion
import com.axiel7.moelist.ui.theme.colorSchemeFor
import com.axiel7.moelist.ui.theme.ShapeLarge

// Colour palette swatch
private val SwatchSize = 60.dp
private val SwatchRingWidth = 3.dp
/** Space between the ring and the swatch colours, or around an unselected swatch. */
private val SwatchInset = 2.dp
private val SwatchSelectedInset = 3.dp
private val SwatchBadgeSize = 26.dp
private val ThemePreviewHeight = 96.dp
private val StartTabButtonHeight = 72.dp
/** Above this font scale there are fewer, wider columns, so the words still fit. */
private const val LARGE_FONT_SCALE = 1.3f

/** Shown by the title language pickers when there's no title from the user's list. */
internal const val EXAMPLE_TITLE_ROMAJI = "Shingeki no Kyojin"
internal const val EXAMPLE_TITLE_ENGLISH = "Attack on Titan"
internal const val EXAMPLE_TITLE_JAPANESE = "進撃の巨人"

/*
 * Pickers shared by the Appearance and Navigation settings and the onboarding steps:
 *
 * - [ThemeCardPicker]: Follow system / Light / Dark as preview cards, with a "Pure black"
 *   switch under them while the app can be dark.
 * - [ColorPalettePicker]: M3-style palette swatches in a grid, Dynamic (wallpaper) first.
 * - [StartTabPicker]: where the app opens, as a connected button group.
 * - [TitleLanguagePicker]: Romaji / English / Japanese as a connected button group, with a
 *   "Shown as" line for the selected one.
 * - [ListStylePicker]: floating status button or tabs on the anime / manga lists, as preview
 *   cards.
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
        minButtonHeight = if (icon != null) StartTabButtonHeight else ButtonHeightMedium,
        contentPadding = PaddingValues(horizontal = Spacing4, vertical = Spacing8),
        colors = ToggleButtonDefaults.colors(
            containerColor = MaterialTheme.colorScheme.surfaceContainer,
        ),
        // Fixed corners: these buttons are tall, and a fully round one would turn into a circle
        shapes = { index, count ->
            ToggleButtonShapes(
                shape = connectedRowShape(
                    isFirst = index == 0,
                    isLast = index == count - 1,
                    outer = CornerSize(ConnectedLargeOuterCorner),
                    inner = CornerSize(ConnectedLargeInnerCorner),
                ),
                pressedShape = ShapeMedium,
                checkedShape = RoundedCornerShape(ConnectedLargeOuterCorner),
            )
        },
    ) { option ->
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            if (icon != null) {
                Icon(
                    imageVector = icon(option),
                    contentDescription = null,
                    modifier = Modifier.size(IconSizeDefault),
                )
                Spacer(Modifier.height(Spacing4))
            }
            Text(
                text = stringResource(labelRes(option)),
                style = MaterialTheme.typography.labelLarge,
                textAlign = TextAlign.Center,
                maxLines = 1,
                softWrap = false,
                autoSize = labelAutoSize(MaterialTheme.typography.labelLarge),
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

/**
 * One card per theme mode with a miniature of it, then the separate Pure black switch, which
 * only exists while the app can be dark.
 */
@Composable
fun ThemeCardPicker(
    theme: ThemeStyle,
    pureBlack: Boolean,
    onThemeChange: (ThemeStyle) -> Unit,
    onPureBlackChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    previewHeight: Dp = ThemePreviewHeight,
) {
    Column(modifier = modifier) {
        ChoiceRow {
            ThemeModes.forEachIndexed { index, mode ->
                SettingsChoiceCard(
                    selected = theme == mode,
                    onClick = { onThemeChange(mode) },
                    index = index,
                    count = ThemeModes.size,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = Spacing8, end = Spacing8, top = Spacing8, bottom = Spacing12),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            ThemeMiniPreview(
                                themeStyle = mode,
                                accent = MaterialTheme.colorScheme.primary,
                                height = previewHeight,
                                pureBlack = pureBlack,
                            )
                            if (theme == mode) PickedBadge()
                        }
                        Spacer(Modifier.height(Spacing8))
                        Text(
                            text = stringResource(mode.pickerLabel),
                            style = if (theme == mode) MaterialTheme.typography.labelLargeEmphasized
                            else MaterialTheme.typography.labelLarge,
                            textAlign = TextAlign.Center,
                        )
                    }
                }
            }
        }

        AnimatedVisibility(
            visible = theme != ThemeStyle.LIGHT,
            enter = fadeIn(Motion.effects()) + expandVertically(Motion.spatial()),
            exit = fadeOut(Motion.effects()) + shrinkVertically(Motion.spatial()),
        ) {
            SettingsSection(modifier = Modifier.padding(top = Spacing8)) {
                item {
                    SettingsSwitchItem(
                        title = stringResource(R.string.pure_black_chip),
                        subtitle = stringResource(
                            if (theme == ThemeStyle.FOLLOW_SYSTEM) R.string.pure_black_system_hint
                            else R.string.pure_black_amoled_hint
                        ),
                        icon = Icons.Rounded.Contrast,
                        checked = pureBlack,
                        onCheckedChange = onPureBlackChange,
                    )
                }
            }
        }
    }
}

/** Equal-height choice cards side by side, joined into one group. */
@Composable
private fun ChoiceRow(
    modifier: Modifier = Modifier,
    content: @Composable RowScope.() -> Unit,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Max)
            .selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(ConnectedGap),
        content = content,
    )
}

// ── Colour palette ────────────────────────────────────────────────────────────

/**
 * One swatch per palette, like Android's own "Wallpaper & style" picker: Dynamic (wallpaper
 * colours) first, then Yume Blue and the built-in palettes. Each swatch shows the palette's
 * real primary / secondary / tertiary colours in the current light or dark mode.
 * Below Android 12 there are no wallpaper colours, so Dynamic isn't offered there.
 */
@Composable
fun ColorPalettePicker(
    selected: ColorPalette,
    onSelect: (ColorPalette) -> Unit,
    modifier: Modifier = Modifier,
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
    // Fewer, wider columns for large fonts, so the names still fit
    val columns = if (LocalDensity.current.fontScale > LARGE_FONT_SCALE) 3 else 4

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = ShapeCardLarge,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainer,
        ),
    ) {
        Column(
            modifier = Modifier
                .padding(Spacing8)
                .selectableGroup(),
            verticalArrangement = Arrangement.spacedBy(Spacing8),
        ) {
            palettes.chunked(columns).forEach { rowPalettes ->
                Row(modifier = Modifier.fillMaxWidth()) {
                    rowPalettes.forEach { palette ->
                        val scheme = remember(palette, isDark) {
                            colorSchemeFor(palette, isDark, context)
                        }
                        PaletteSwatch(
                            name = stringResource(palette.stringRes),
                            primary = scheme.primary,
                            secondary = scheme.secondary,
                            tertiary = scheme.tertiary,
                            isDynamic = palette == ColorPalette.DYNAMIC,
                            selected = current == palette,
                            onClick = { onSelect(palette) },
                            modifier = Modifier.weight(1f),
                        )
                    }
                    // Keeps a short last row aligned with the columns above
                    repeat(columns - rowPalettes.size) { Spacer(Modifier.weight(1f)) }
                }
            }
        }
    }
}

/**
 * A round swatch split M3-style: primary on the top half, secondary bottom-left, tertiary
 * bottom-right. Selected: the circle morphs into a cookie with a ring around it, and a check
 * pops in the middle.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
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
    val morph = remember { Morph(MaterialShapes.Circle, MaterialShapes.Cookie9Sided) }
    val morphProgress by animateFloatAsState(
        targetValue = if (selected) 1f else 0f,
        animationSpec = Motion.fastSpatial(),
        label = "swatchMorph",
    )
    // Springs overshoot; keep the morph and the paddings in range
    val shape = MorphShape(morph, morphProgress.coerceIn(0f, 1f))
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
                .background(ringColor, shape)
                .padding(ringWidth.coerceAtLeast(0.dp))
                // The card's own colour, so the ring has a gap inside it
                .background(colors.surfaceContainer, shape)
                .padding(inset.coerceAtLeast(0.dp))
                .clip(shape),
            contentAlignment = Alignment.Center,
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val half = Size(size.width / 2, size.height / 2)
                drawRect(primary, size = Size(size.width, half.height))
                drawRect(secondary, topLeft = Offset(0f, half.height), size = half)
                drawRect(tertiary, topLeft = Offset(half.width, half.height), size = half)
            }
            when {
                selected -> PickedBadge()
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
            style = if (selected) MaterialTheme.typography.labelMediumEmphasized
            else MaterialTheme.typography.labelMedium,
            color = if (selected) colors.onSurface else colors.onSurfaceVariant,
            maxLines = 2,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = Spacing4),
        )
    }
}

/** Check in the middle of the picked swatch or theme preview. */
@Composable
private fun PickedBadge() {
    SwatchBadge {
        Icon(
            imageVector = Icons.Rounded.Check,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.size(IconSizeSmall),
        )
    }
}

/** The small round chip in the middle of a swatch (check when picked, sparkle for Dynamic). */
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
                    style = MaterialTheme.typography.bodyMedium,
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
 * ([useListTabs] off) or tabs along the top (on). Two cards with a small picture of each, side
 * by side, or one above the other with large fonts.
 */
@Composable
fun ListStylePicker(
    useListTabs: Boolean,
    onUseListTabsChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    if (LocalDensity.current.fontScale <= LARGE_FONT_SCALE) {
        ChoiceRow(modifier = modifier) {
            listOf(false, true).forEachIndexed { index, tabs ->
                ListStyleCard(
                    tabs = tabs,
                    selected = useListTabs == tabs,
                    onClick = { onUseListTabsChange(tabs) },
                    index = index,
                    count = 2,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                )
            }
        }
    } else {
        Column(
            modifier = modifier.selectableGroup(),
            verticalArrangement = Arrangement.spacedBy(Spacing8),
        ) {
            listOf(false, true).forEach { tabs ->
                ListStyleCard(
                    tabs = tabs,
                    selected = useListTabs == tabs,
                    onClick = { onUseListTabsChange(tabs) },
                    index = 0,
                    count = 1,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

@Composable
private fun ListStyleCard(
    tabs: Boolean,
    selected: Boolean,
    onClick: () -> Unit,
    index: Int,
    count: Int,
    modifier: Modifier = Modifier,
) {
    SettingsChoiceCard(
        selected = selected,
        onClick = onClick,
        index = index,
        count = count,
        modifier = modifier,
    ) {
        Column(modifier = Modifier.padding(Spacing8)) {
            ListStyleMiniPreview(tabs = tabs, selected = selected)
            Column(
                modifier = Modifier.padding(
                    start = Spacing8, end = Spacing8, top = Spacing8, bottom = Spacing4,
                ),
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(Spacing4),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (selected) {
                        Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = null,
                            modifier = Modifier.size(IconSizeCompact),
                        )
                    }
                    Text(
                        text = stringResource(
                            if (tabs) R.string.list_style_tabs else R.string.list_style_fab
                        ),
                        style = if (selected) MaterialTheme.typography.titleSmallEmphasized
                        else MaterialTheme.typography.titleSmall,
                    )
                }
                Text(
                    text = stringResource(
                        if (tabs) R.string.list_style_tabs_desc else R.string.list_style_fab_desc
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = if (selected) LocalContentColor.current
                    else MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}
