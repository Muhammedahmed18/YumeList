package com.axiel7.moelist.ui.composables.preferences

import androidx.compose.foundation.layout.heightIn
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.toShape
import com.axiel7.moelist.ui.composables.DefaultTopAppBar
import com.axiel7.moelist.ui.composables.largeSegmentedShapes
import com.axiel7.moelist.ui.theme.ConnectedLargeInnerCorner
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItemColors
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedListItem
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.axiel7.moelist.ui.composables.GroupLabel
import com.axiel7.moelist.ui.icons.Icons
import com.axiel7.moelist.ui.icons.automirrored.rounded.KeyboardArrowRight
import com.axiel7.moelist.ui.icons.rounded.Check
import com.axiel7.moelist.ui.icons.rounded.Close
import com.axiel7.moelist.ui.theme.ConnectedLargeOuterCorner
import com.axiel7.moelist.ui.theme.IconContainerSize
import com.axiel7.moelist.ui.theme.IconSizeEmphasized
import com.axiel7.moelist.ui.theme.IconSizeMedium
import com.axiel7.moelist.ui.theme.SectionSpacing
import com.axiel7.moelist.ui.theme.ScreenPadding
import com.axiel7.moelist.ui.theme.Spacing24
import com.axiel7.moelist.ui.theme.Spacing8
import com.axiel7.moelist.ui.theme.Motion
import androidx.compose.foundation.layout.RowScope
import com.axiel7.moelist.ui.icons.automirrored.rounded.OpenInNew
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentWidth
import com.axiel7.moelist.ui.theme.ReadingMaxWidth
import com.axiel7.moelist.ui.theme.ShapeMedium

/** Corner of a choice card on the ends of its row, and all round when selected. */
private val ChoiceCardCorner = 28.dp

/*
 * Shared M3 Expressive building blocks for the More, Settings and About screens.
 *
 * - [SettingsScaffold]: large title that collapses on scroll + a scrolling column.
 * - [SettingsSection] + [SettingsNavItem] / [SettingsSwitchItem] / [SettingsRadioItem]: grouped
 *   (segmented) list items. Items in a section share one rounded block (24dp outer corners, 8dp
 *   inner, 2dp gaps) and their corners morph while pressed. The section works out each item's
 *   position itself, so items can be added, removed or hidden without renumbering anything.
 * - [SettingsGroup]: the plain column behind a section, for callers that still pass `index` and
 *   `count` by hand.
 * - [SettingsChoiceCard]: a selectable visual card (theme and list style pickers); selection
 *   fills it and rounds its corners with an expressive spring.
 */

/** Container colour of grouped items: one step above the page so the groups read as blocks. */
@Composable
fun settingsItemColors(
    containerColor: Color = MaterialTheme.colorScheme.surfaceContainer,
): ListItemColors {
    val colors = MaterialTheme.colorScheme
    // A switch row reports "selected" while on; keep the same container so only the switch
    // shows the state (a whole page of tinted rows would be noisy)
    return ListItemDefaults.segmentedColors(
        containerColor = containerColor,
        supportingContentColor = colors.onSurfaceVariant,
        trailingContentColor = colors.onSurfaceVariant,
        selectedContainerColor = containerColor,
        selectedContentColor = colors.onSurface,
        selectedSupportingContentColor = colors.onSurfaceVariant,
        selectedTrailingContentColor = colors.onSurfaceVariant,
    )
}

/**
 * Scaffold for settings-style screens: the large [DefaultTopAppBar] that collapses into a small
 * one as you scroll, over a scrolling column with 16dp side margins.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScaffold(
    title: String,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    actions: @Composable RowScope.() -> Unit = {},
    content: @Composable ColumnScope.() -> Unit,
) {
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()

    Scaffold(
        modifier = modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            DefaultTopAppBar(
                title = title,
                subtitle = subtitle,
                navigateBack = onBack,
                actions = actions,
                scrollBehavior = scrollBehavior,
            )
        },
        containerColor = MaterialTheme.colorScheme.surface,
        // The column handles the bottom inset itself so content can scroll under the nav bar
        contentWindowInsets = WindowInsets.systemBars.only(WindowInsetsSides.Horizontal),
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                // Large screens: centred, at most ReadingMaxWidth wide (the scroll area stays full width)
                .wrapContentWidth(Alignment.CenterHorizontally)
                .widthIn(max = ReadingMaxWidth)
                .fillMaxWidth()
                .padding(horizontal = ScreenPadding)
                .padding(top = Spacing8, bottom = Spacing24)
                .windowInsetsPadding(WindowInsets.navigationBars.only(WindowInsetsSides.Bottom)),
            content = content,
        )
    }
}

/** Section title above a group, in the emphasized label style. */
@Composable
fun SettingsSectionHeader(
    text: String,
    modifier: Modifier = Modifier,
) {
    GroupLabel(
        text = text,
        modifier = modifier,
        contentPadding = PaddingValues(
            start = ScreenPadding,
            end = ScreenPadding,
            top = SectionSpacing,
            bottom = Spacing8,
        ),
    )
}

/** A block of segmented items, with the M3 Expressive 2dp gap between them. */
@Composable
fun SettingsGroup(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(ListItemDefaults.SegmentedGap),
        content = content,
    )
}

/** Where an item sits inside its section; decides which corners are rounded. */
@Immutable
data class SettingsItemPosition(val index: Int, val count: Int)

/**
 * Position of the current item, provided by [SettingsSection]. Outside a section an item is a
 * standalone block (index 0 of 1), so every corner is rounded.
 */
val LocalSettingsItemPosition = compositionLocalOf { SettingsItemPosition(index = 0, count = 1) }

/** Collects the items of a [SettingsSection]. Skip an item by not calling [item] for it. */
class SettingsSectionScope internal constructor() {
    internal val items = mutableListOf<@Composable () -> Unit>()

    fun item(content: @Composable () -> Unit) {
        items += content
    }
}

/**
 * An optional section header over a group of items. Each item gets its index and the item
 * count automatically, so the rounded corners stay right when items are conditional:
 *
 * ```
 * SettingsSection(title = "Filters") {
 *     item { SettingsSwitchItem(...) }
 *     if (supported) item { SettingsSwitchItem(...) }
 * }
 * ```
 *
 * Set [selectableGroup] when the items are radio choices, so TalkBack reads them as one group.
 * Nothing is drawn (not even the header) when the section has no items.
 */
@Composable
fun SettingsSection(
    modifier: Modifier = Modifier,
    title: String? = null,
    selectableGroup: Boolean = false,
    content: SettingsSectionScope.() -> Unit,
) {
    val items = SettingsSectionScope().apply(content).items
    if (items.isEmpty()) return

    if (title != null) {
        SettingsSectionHeader(text = title)
    }
    SettingsGroup(
        modifier = if (selectableGroup) modifier.selectableGroup() else modifier,
    ) {
        items.forEachIndexed { index, item ->
            CompositionLocalProvider(
                LocalSettingsItemPosition provides SettingsItemPosition(index, items.size)
            ) {
                item()
            }
        }
    }
}

/** Leading icon of a settings item, on a tonal [shape]. */
@Composable
fun SettingsIcon(
    painter: Painter,
    modifier: Modifier = Modifier,
    containerColor: Color = MaterialTheme.colorScheme.primaryContainer,
    contentColor: Color = MaterialTheme.colorScheme.onPrimaryContainer,
    shape: Shape = SettingsIconShape,
) {
    Box(
        modifier = modifier
            .size(IconContainerSize)
            .clip(shape)
            .background(containerColor),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            painter = painter,
            contentDescription = null,
            tint = contentColor,
            modifier = Modifier.size(IconSizeEmphasized),
        )
    }
}

private val SettingsIconShape = ShapeMedium

/** Height and icon size of the rows on the settings pages. */
private val SettingsRowMinHeight = 80.dp
private val SettingsRowIconSize = 44.dp

/**
 * A clickable grouped item: optional tonal icon, title, optional subtitle and, by default, a
 * chevron. Pass [trailingContent] to show something else at the end (a status badge...).
 *
 * @param inSheet true in a bottom sheet, whose rows are smaller than the ones on a page
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun SettingsNavItem(
    title: String,
    index: Int = LocalSettingsItemPosition.current.index,
    count: Int = LocalSettingsItemPosition.current.count,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    icon: Painter? = null,
    iconContainerColor: Color = MaterialTheme.colorScheme.primaryContainer,
    iconContentColor: Color = MaterialTheme.colorScheme.onPrimaryContainer,
    iconShape: Shape = MaterialShapes.Cookie9Sided.toShape(),
    titleColor: Color = Color.Unspecified,
    showChevron: Boolean = true,
    // true when the row leaves the app (browser, store...): shows "open in new" instead of the chevron
    opensExternally: Boolean = false,
    enabled: Boolean = true,
    colors: ListItemColors = settingsItemColors(),
    inSheet: Boolean = false,
    trailingContent: (@Composable () -> Unit)? = null,
) {
    val trailing: (@Composable () -> Unit)? = trailingContent
        ?: if (showChevron) {
            {
                Icon(
                    imageVector = if (opensExternally) Icons.AutoMirrored.Rounded.OpenInNew
                    else Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                    contentDescription = null,
                    modifier = if (opensExternally) Modifier.size(IconSizeMedium) else Modifier,
                )
            }
        } else {
            null
        }

    SegmentedListItem(
        onClick = onClick,
        shapes = if (inSheet) ListItemDefaults.segmentedShapes(index = index, count = count)
        else largeSegmentedShapes(index = index, count = count),
        modifier = if (inSheet) modifier else modifier.heightIn(min = SettingsRowMinHeight),
        enabled = enabled,
        verticalAlignment = if (inSheet) ListItemDefaults.verticalAlignment()
        else Alignment.CenterVertically,
        colors = colors,
        leadingContent = icon?.let {
            {
                SettingsIcon(
                    painter = it,
                    containerColor = iconContainerColor,
                    contentColor = iconContentColor,
                    shape = iconShape,
                    modifier = if (inSheet) Modifier else Modifier.size(SettingsRowIconSize),
                )
            }
        },
        supportingContent = subtitle?.let { { Text(text = it) } },
        trailingContent = trailing,
    ) {
        Text(
            text = title,
            color = titleColor,
            style = if (inSheet) LocalTextStyle.current
            else MaterialTheme.typography.titleMediumEmphasized,
        )
    }
}

/** [SettingsNavItem] with an [ImageVector] icon. */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun SettingsNavItem(
    title: String,
    index: Int = LocalSettingsItemPosition.current.index,
    count: Int = LocalSettingsItemPosition.current.count,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    iconShape: Shape = MaterialShapes.Cookie9Sided.toShape(),
    showChevron: Boolean = true,
    opensExternally: Boolean = false,
    trailingContent: (@Composable () -> Unit)? = null,
) {
    SettingsNavItem(
        title = title,
        index = index,
        count = count,
        onClick = onClick,
        modifier = modifier,
        subtitle = subtitle,
        icon = rememberVectorPainter(icon),
        iconShape = iconShape,
        showChevron = showChevron,
        opensExternally = opensExternally,
        trailingContent = trailingContent,
    )
}

/**
 * A grouped item that only shows information (a credit without a link...). Same colours and
 * grouped corners as [SettingsNavItem], but not clickable: no ripple, no chevron.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun SettingsInfoItem(
    title: String,
    index: Int = LocalSettingsItemPosition.current.index,
    count: Int = LocalSettingsItemPosition.current.count,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    icon: ImageVector? = null,
    iconShape: Shape = MaterialShapes.Cookie9Sided.toShape(),
) {
    SegmentedListItem(
        shapes = largeSegmentedShapes(index = index, count = count),
        modifier = modifier.heightIn(min = SettingsRowMinHeight),
        verticalAlignment = Alignment.CenterVertically,
        leadingContent = icon?.let {
            {
                SettingsIcon(
                    painter = rememberVectorPainter(it),
                    shape = iconShape,
                    modifier = Modifier.size(SettingsRowIconSize),
                )
            }
        },
        supportingContent = subtitle?.let { { Text(text = it) } },
        colors = settingsItemColors(),
    ) {
        Text(text = title, style = MaterialTheme.typography.titleMediumEmphasized)
    }
}

/**
 * A grouped item with a switch. The whole row toggles (with switch semantics), and the switch
 * thumb shows a check when on and a cross when off.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun SettingsSwitchItem(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    index: Int = LocalSettingsItemPosition.current.index,
    count: Int = LocalSettingsItemPosition.current.count,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    icon: ImageVector? = null,
    iconShape: Shape = MaterialShapes.Cookie9Sided.toShape(),
    enabled: Boolean = true,
) {
    SegmentedListItem(
        checked = checked,
        onCheckedChange = onCheckedChange,
        shapes = largeSegmentedShapes(index = index, count = count),
        modifier = modifier.heightIn(min = SettingsRowMinHeight),
        enabled = enabled,
        verticalAlignment = Alignment.CenterVertically,
        colors = settingsItemColors(),
        leadingContent = icon?.let {
            {
                // The icon brightens when the setting is on
                val container by animateColorAsState(
                    targetValue = if (checked) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.surfaceContainerHighest,
                    animationSpec = Motion.effects(),
                    label = "settingsIconContainer",
                )
                val content by animateColorAsState(
                    targetValue = if (checked) MaterialTheme.colorScheme.onPrimary
                    else MaterialTheme.colorScheme.onSurfaceVariant,
                    animationSpec = Motion.effects(),
                    label = "settingsIconContent",
                )
                SettingsIcon(
                    painter = rememberVectorPainter(it),
                    containerColor = container,
                    contentColor = content,
                    shape = iconShape,
                    modifier = Modifier.size(SettingsRowIconSize),
                )
            }
        },
        supportingContent = subtitle?.let { { Text(text = it) } },
        trailingContent = {
            // onCheckedChange = null: the row handles the toggle, so TalkBack reads one switch
            SettingsSwitch(checked = checked, enabled = enabled)
        },
    ) {
        Text(text = title, style = MaterialTheme.typography.titleMediumEmphasized)
    }
}

/**
 * A grouped item for picking one option out of several (use it inside a [SettingsSection] with
 * `selectableGroup = true`). The whole row selects and TalkBack reads it as a radio button.
 * There is no separate control: the selected row is tinted, changes shape and fills its icon.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun SettingsRadioItem(
    title: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    icon: ImageVector? = null,
    iconShape: Shape = MaterialShapes.Cookie9Sided.toShape(),
    enabled: Boolean = true,
    index: Int = LocalSettingsItemPosition.current.index,
    count: Int = LocalSettingsItemPosition.current.count,
) {
    val colors = MaterialTheme.colorScheme

    SegmentedListItem(
        selected = selected,
        onClick = onClick,
        shapes = largeSegmentedShapes(index = index, count = count)
            .copy(selectedShape = RoundedCornerShape(ConnectedLargeOuterCorner)),
        modifier = modifier
            .heightIn(min = SettingsRowMinHeight)
            .semantics { role = Role.RadioButton },
        enabled = enabled,
        verticalAlignment = Alignment.CenterVertically,
        colors = ListItemDefaults.segmentedColors(
            containerColor = colors.surfaceContainer,
            supportingContentColor = colors.onSurfaceVariant,
            selectedContainerColor = colors.secondaryContainer,
            selectedContentColor = colors.onSecondaryContainer,
            selectedSupportingContentColor = colors.onSecondaryContainer,
        ),
        leadingContent = icon?.let {
            {
                val container by animateColorAsState(
                    targetValue = if (selected) colors.primary
                    else colors.surfaceContainerHighest,
                    animationSpec = Motion.effects(),
                    label = "settingsRadioIconContainer",
                )
                val content by animateColorAsState(
                    targetValue = if (selected) colors.onPrimary
                    else colors.onSurfaceVariant,
                    animationSpec = Motion.effects(),
                    label = "settingsRadioIconContent",
                )
                SettingsIcon(
                    painter = rememberVectorPainter(it),
                    containerColor = container,
                    contentColor = content,
                    shape = iconShape,
                    modifier = Modifier.size(SettingsRowIconSize),
                )
            }
        },
        supportingContent = subtitle?.let { { Text(text = it) } },
    ) {
        Text(text = title, style = MaterialTheme.typography.titleMediumEmphasized)
    }
}

/** M3 switch with a check / cross icon in the thumb. Display only (the row toggles it). */
@Composable
fun SettingsSwitch(
    checked: Boolean,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    onCheckedChange: ((Boolean) -> Unit)? = null,
) {
    Switch(
        checked = checked,
        onCheckedChange = onCheckedChange,
        modifier = modifier,
        enabled = enabled,
        thumbContent = {
            Icon(
                imageVector = if (checked) Icons.Rounded.Check else Icons.Rounded.Close,
                contentDescription = null,
                modifier = Modifier.size(SwitchDefaults.IconSize),
            )
        },
    )
}

/**
 * A selectable visual card for pickers (theme, list style), joined to its neighbours in a row.
 *
 * Unselected: `surfaceContainer`, with large corners only on the ends of the row. Selected:
 * `primaryContainer`, and all corners spring open. Radio-button semantics are set, so TalkBack
 * reads "radio button, selected". Put a row of cards in a `selectableGroup()`, 2dp apart.
 *
 * @param index position of the card in its row, which decides its corners
 * @param count number of cards in the row
 */
@Composable
fun SettingsChoiceCard(
    selected: Boolean,
    onClick: () -> Unit,
    index: Int,
    count: Int,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val startCorner by animateDpAsState(
        targetValue = if (selected || index == 0) ChoiceCardCorner else ConnectedLargeInnerCorner,
        animationSpec = Motion.fastSpatial(),
        label = "choiceStartCorner",
    )
    val endCorner by animateDpAsState(
        targetValue = if (selected || index == count - 1) ChoiceCardCorner
        else ConnectedLargeInnerCorner,
        animationSpec = Motion.fastSpatial(),
        label = "choiceEndCorner",
    )
    val container by animateColorAsState(
        targetValue = if (selected) colors.primaryContainer else colors.surfaceContainer,
        animationSpec = Motion.effects(),
        label = "choiceContainer",
    )

    Surface(
        selected = selected,
        onClick = onClick,
        // A one-of-several choice: TalkBack reads "radio button, selected"
        modifier = modifier.semantics { role = Role.RadioButton },
        shape = RoundedCornerShape(
            topStart = startCorner,
            topEnd = endCorner,
            bottomEnd = endCorner,
            bottomStart = startCorner,
        ),
        color = container,
        contentColor = if (selected) colors.onPrimaryContainer else colors.onSurface,
    ) {
        Box { content() }
    }
}
