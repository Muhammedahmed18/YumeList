package com.axiel7.moelist.ui.onboarding

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.axiel7.moelist.R
import com.axiel7.moelist.data.model.media.TitleLanguage
import com.axiel7.moelist.ui.base.ColorPalette
import com.axiel7.moelist.ui.base.StartTab
import com.axiel7.moelist.ui.base.ThemeStyle
import com.axiel7.moelist.ui.composables.ConnectedChoiceGroup
import com.axiel7.moelist.ui.composables.GroupLabel
import com.axiel7.moelist.ui.composables.LargeActionButton
import com.axiel7.moelist.ui.composables.preferences.ColorPalettePicker
import com.axiel7.moelist.ui.composables.preferences.EXAMPLE_TITLE_ENGLISH
import com.axiel7.moelist.ui.composables.preferences.EXAMPLE_TITLE_JAPANESE
import com.axiel7.moelist.ui.composables.preferences.EXAMPLE_TITLE_ROMAJI
import com.axiel7.moelist.ui.composables.preferences.SettingsChoiceCard
import com.axiel7.moelist.ui.composables.preferences.SettingsSection
import com.axiel7.moelist.ui.composables.preferences.SettingsSwitchItem
import com.axiel7.moelist.ui.composables.preferences.StartTabChoices
import com.axiel7.moelist.ui.composables.preferences.ThemeMiniPreview
import com.axiel7.moelist.ui.composables.preferences.icon
import com.axiel7.moelist.ui.composables.preferences.pickerIcon
import com.axiel7.moelist.ui.composables.preferences.pickerLabel
import com.axiel7.moelist.ui.icons.Icons
import com.axiel7.moelist.ui.icons.rounded.ArrowDropDown
import com.axiel7.moelist.ui.icons.rounded.Check
import com.axiel7.moelist.ui.icons.rounded.Contrast
import com.axiel7.moelist.ui.icons.rounded.PriorityHigh
import com.axiel7.moelist.ui.icons.rounded.Tab
import com.axiel7.moelist.ui.theme.ButtonHeightMedium
import com.axiel7.moelist.ui.theme.CardPadding
import com.axiel7.moelist.ui.theme.IconSizeDefault
import com.axiel7.moelist.ui.theme.IconSizeSmall
import com.axiel7.moelist.ui.theme.MinTouchTarget
import com.axiel7.moelist.ui.theme.MoeListTheme
import com.axiel7.moelist.ui.theme.Motion
import com.axiel7.moelist.ui.theme.ScreenPadding
import com.axiel7.moelist.ui.theme.SectionSpacing
import com.axiel7.moelist.ui.theme.ShapeExtraLarge
import com.axiel7.moelist.ui.theme.Spacing12
import com.axiel7.moelist.ui.theme.Spacing16
import com.axiel7.moelist.ui.theme.Spacing24
import com.axiel7.moelist.ui.theme.Spacing32
import com.axiel7.moelist.ui.theme.Spacing4
import com.axiel7.moelist.ui.theme.Spacing8

// ── Step 3: Make it yours ─────────────────────────────────────────────────────

/** Width from which the four start tabs fit in a single row. */
private val StartTabsSingleRowWidth = 480.dp
/** Width from which the two list styles sit side by side. */
private val ListStylesSideBySideWidth = 320.dp
/** Above this font scale, cards get more width instead of sharing a row. */
private const val DENSE_ROW_MAX_FONT_SCALE = 1.3f

/**
 * Theme, colours, start tab, title language, list style and NSFW, with Back and "Looks good"
 * pinned below. Every choice is saved as soon as it's made, so the screen previews itself.
 */
@Composable
internal fun PersonalizeStep(
    theme: ThemeStyle,
    pureBlack: Boolean,
    colorPalette: ColorPalette,
    startTab: StartTab,
    titleLanguage: TitleLanguage,
    titleSample: TitleSample?,
    useListTabs: Boolean,
    nsfw: Boolean,
    onThemeChange: (ThemeStyle) -> Unit,
    onPureBlackChange: (Boolean) -> Unit,
    onColorPaletteChange: (ColorPalette) -> Unit,
    onStartTabChange: (StartTab) -> Unit,
    onTitleLanguageChange: (TitleLanguage) -> Unit,
    onUseListTabsChange: (Boolean) -> Unit,
    onNsfwChange: (Boolean) -> Unit,
    onBack: () -> Unit,
    onDone: () -> Unit,
) {
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = { PersonalizeActions(onBack = onBack, onDone = onDone) },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState()),
        ) {
            CenteredColumn(modifier = Modifier.padding(horizontal = ScreenPadding)) {
                PersonalizeHeader()

                SectionTitle(stringResource(R.string.theme_section))
                ThemeSection(
                    theme = theme,
                    pureBlack = pureBlack,
                    onThemeChange = onThemeChange,
                    onPureBlackChange = onPureBlackChange,
                )

                SectionTitle(stringResource(R.string.colors_section))
                ColorPalettePicker(
                    selected = colorPalette,
                    onSelect = onColorPaletteChange,
                    wrap = true,
                )

                SectionTitle(stringResource(R.string.start_on))
                StartTabSection(selected = startTab, onSelect = onStartTabChange)

                SectionTitle(stringResource(R.string.title_language))
                TitleLanguageSection(
                    selected = titleLanguage,
                    onSelect = onTitleLanguageChange,
                    sample = titleSample,
                )

                SectionTitle(stringResource(R.string.list_switch_title))
                ListStyleSection(
                    useListTabs = useListTabs,
                    onUseListTabsChange = onUseListTabsChange,
                )

                SectionTitle(stringResource(R.string.content))
                SettingsSection {
                    item {
                        SettingsSwitchItem(
                            title = stringResource(R.string.show_nsfw),
                            subtitle = stringResource(R.string.nsfw_onboarding_summary),
                            icon = Icons.Rounded.PriorityHigh,
                            checked = nsfw,
                            onCheckedChange = onNsfwChange,
                        )
                    }
                }
                Spacer(Modifier.height(Spacing16))
            }
        }
    }
}

@Composable
private fun PersonalizeHeader() {
    Column(modifier = Modifier.padding(start = Spacing4, end = Spacing4, top = Spacing24)) {
        Text(
            text = stringResource(R.string.onboarding_make_it_yours),
            style = MaterialTheme.typography.headlineMediumEmphasized,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.semantics { heading() },
        )
        Spacer(Modifier.height(Spacing4))
        Text(
            text = stringResource(R.string.onboarding_make_it_yours_desc),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun SectionTitle(text: String) {
    GroupLabel(
        text = text,
        contentPadding = PaddingValues(start = Spacing4, top = SectionSpacing, bottom = Spacing8),
    )
}

/** Back, and the wide primary action beside it, above the navigation bar. */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun PersonalizeActions(
    onBack: () -> Unit,
    onDone: () -> Unit,
) {
    CenteredColumn(
        modifier = Modifier
            .background(MaterialTheme.colorScheme.background)
            .navigationBarsPadding()
            .padding(horizontal = ScreenPadding, vertical = Spacing12),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            TextButton(
                onClick = onBack,
                shapes = ButtonDefaults.shapes(),
                modifier = Modifier.heightIn(min = ButtonHeightMedium),
                contentPadding = ButtonDefaults.contentPaddingFor(ButtonHeightMedium),
            ) {
                Text(
                    text = stringResource(R.string.back),
                    style = ButtonDefaults.textStyleFor(ButtonHeightMedium),
                )
            }
            Spacer(Modifier.width(Spacing12))
            LargeActionButton(
                text = stringResource(R.string.onboarding_looks_good),
                onClick = onDone,
                modifier = Modifier.weight(1f),
                trailingIcon = {
                    Icon(imageVector = Icons.Rounded.Check, contentDescription = null)
                },
            )
        }
    }
}

// ── Theme ─────────────────────────────────────────────────────────────────────

private val ThemeChoices = listOf(ThemeStyle.FOLLOW_SYSTEM, ThemeStyle.LIGHT, ThemeStyle.DARK)

/**
 * One card per theme mode with a miniature of it, then the separate Pure black switch, which
 * only exists while the app can be dark.
 */
@Composable
private fun ThemeSection(
    theme: ThemeStyle,
    pureBlack: Boolean,
    onThemeChange: (ThemeStyle) -> Unit,
    onPureBlackChange: (Boolean) -> Unit,
) {
    Column {
        ChoiceRow {
            ThemeChoices.forEach { mode ->
                SettingsChoiceCard(
                    selected = theme == mode,
                    onClick = { onThemeChange(mode) },
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            // The top space keeps the selection check clear of the miniature
                            .padding(start = Spacing8, end = Spacing8, top = Spacing32, bottom = Spacing12),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        ThemeMiniPreview(
                            themeStyle = mode,
                            accent = MaterialTheme.colorScheme.primary,
                            pureBlack = pureBlack,
                        )
                        Spacer(Modifier.height(Spacing8))
                        Icon(
                            imageVector = mode.icon,
                            contentDescription = null,
                            modifier = Modifier.size(IconSizeDefault),
                        )
                        Spacer(Modifier.height(Spacing4))
                        ChoiceLabel(stringResource(mode.pickerLabel), selected = theme == mode)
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

// ── Start tab ─────────────────────────────────────────────────────────────────

/** Where the app opens: two by two, or in one row when there's room. */
@Composable
private fun StartTabSection(
    selected: StartTab,
    onSelect: (StartTab) -> Unit,
) {
    BoxWithConstraints {
        val perRow = if (fitsDenseRow(maxWidth, StartTabsSingleRowWidth)) StartTabChoices.size else 2
        Column(
            modifier = Modifier.selectableGroup(),
            verticalArrangement = Arrangement.spacedBy(Spacing8),
        ) {
            StartTabChoices.chunked(perRow).forEach { tabs ->
                ChoiceRow(isSelectableGroup = false) {
                    tabs.forEach { tab ->
                        SettingsChoiceCard(
                            selected = selected == tab,
                            onClick = { onSelect(tab) },
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight(),
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = Spacing8, vertical = Spacing16),
                                horizontalAlignment = Alignment.CenterHorizontally,
                            ) {
                                Icon(
                                    imageVector = tab.pickerIcon,
                                    contentDescription = null,
                                    modifier = Modifier.size(IconSizeDefault),
                                )
                                Spacer(Modifier.height(Spacing8))
                                ChoiceLabel(stringResource(tab.stringRes), selected = selected == tab)
                            }
                        }
                    }
                }
            }
        }
    }
}

// ── Title language ────────────────────────────────────────────────────────────

/**
 * One panel: a title written the selected way, with the language buttons right under it. Uses a
 * title from the user's own list when there is one, otherwise a well-known example.
 */
@Composable
private fun TitleLanguageSection(
    selected: TitleLanguage,
    onSelect: (TitleLanguage) -> Unit,
    sample: TitleSample?,
) {
    val title = when (selected) {
        TitleLanguage.ROMAJI -> sample?.romaji ?: EXAMPLE_TITLE_ROMAJI
        TitleLanguage.ENGLISH -> sample?.english ?: EXAMPLE_TITLE_ENGLISH
        TitleLanguage.JAPANESE -> sample?.japanese ?: EXAMPLE_TITLE_JAPANESE
    }
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = ShapeExtraLarge,
        // A step above the unselected buttons, so they stay visible on it
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
    ) {
        Column(modifier = Modifier.padding(CardPadding)) {
            // Read here: AnimatedContent's transitionSpec isn't @Composable
            val fade = Motion.fastEffects<Float>()
            AnimatedContent(
                targetState = title,
                transitionSpec = { fadeIn(fade) togetherWith fadeOut(fade) },
                label = "titleSample",
            ) { text ->
                Text(
                    text = stringResource(R.string.title_shown_as, text),
                    style = MaterialTheme.typography.titleMediumEmphasized,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = Spacing8),
                )
            }
            Spacer(Modifier.height(Spacing8))
            ConnectedChoiceGroup(
                options = TitleLanguage.entries.toList(),
                selected = selected,
                onSelect = onSelect,
                minButtonHeight = MinTouchTarget,
                contentPadding = PaddingValues(horizontal = Spacing4, vertical = Spacing8),
            ) { language ->
                Text(
                    text = stringResource(language.stringRes),
                    style = MaterialTheme.typography.labelLarge,
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}

// ── List style ────────────────────────────────────────────────────────────────

/** Floating button or tabs, each explained on its own card. */
@Composable
private fun ListStyleSection(
    useListTabs: Boolean,
    onUseListTabsChange: (Boolean) -> Unit,
) {
    BoxWithConstraints {
        val sideBySide = fitsDenseRow(maxWidth, ListStylesSideBySideWidth)
        val card: @Composable (Boolean, Modifier) -> Unit = { tabs, modifier ->
            ListStyleCard(
                icon = if (tabs) Icons.Rounded.Tab else Icons.Rounded.ArrowDropDown,
                title = stringResource(
                    if (tabs) R.string.list_style_tabs else R.string.list_style_fab
                ),
                description = stringResource(
                    if (tabs) R.string.list_style_tabs_desc else R.string.list_style_fab_desc
                ),
                selected = useListTabs == tabs,
                onClick = { onUseListTabsChange(tabs) },
                modifier = modifier,
            )
        }
        if (sideBySide) {
            ChoiceRow {
                val modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                card(false, modifier)
                card(true, modifier)
            }
        } else {
            Column(
                modifier = Modifier.selectableGroup(),
                verticalArrangement = Arrangement.spacedBy(Spacing8),
            ) {
                card(false, Modifier.fillMaxWidth())
                card(true, Modifier.fillMaxWidth())
            }
        }
    }
}

@Composable
private fun ListStyleCard(
    icon: ImageVector,
    title: String,
    description: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    SettingsChoiceCard(selected = selected, onClick = onClick, modifier = modifier) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(CardPadding),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(IconSizeDefault),
            )
            Spacer(Modifier.height(Spacing8))
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmallEmphasized,
                // Clear of the selection check on narrow cards
                modifier = Modifier.padding(end = IconSizeSmall),
            )
            Spacer(Modifier.height(Spacing4))
            Text(text = description, style = MaterialTheme.typography.bodySmall)
        }
    }
}

// ── Shared bits ───────────────────────────────────────────────────────────────

/** Equal-height choice cards side by side. */
@Composable
private fun ChoiceRow(
    isSelectableGroup: Boolean = true,
    content: @Composable RowScope.() -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Max)
            .then(if (isSelectableGroup) Modifier.selectableGroup() else Modifier),
        horizontalArrangement = Arrangement.spacedBy(Spacing8),
        content = content,
    )
}

@Composable
private fun ChoiceLabel(text: String, selected: Boolean) {
    Text(
        text = text,
        style = if (selected) MaterialTheme.typography.labelLargeEmphasized
        else MaterialTheme.typography.labelLarge,
        textAlign = TextAlign.Center,
    )
}

@Composable
private fun fitsDenseRow(width: Dp, minWidth: Dp) =
    width >= minWidth && LocalDensity.current.fontScale <= DENSE_ROW_MAX_FONT_SCALE

// ── Previews ──────────────────────────────────────────────────────────────────

@Composable
private fun PersonalizeStepSample(
    theme: ThemeStyle,
    darkTheme: Boolean,
    pureBlack: Boolean = false,
) {
    MoeListTheme(darkTheme = darkTheme, useBlackColors = pureBlack) {
        PersonalizeStep(
            theme = theme,
            pureBlack = pureBlack,
            colorPalette = ColorPalette.YUME,
            startTab = StartTab.LAST_USED,
            titleLanguage = TitleLanguage.ENGLISH,
            titleSample = null,
            useListTabs = false,
            nsfw = false,
            onThemeChange = {},
            onPureBlackChange = {},
            onColorPaletteChange = {},
            onStartTabChange = {},
            onTitleLanguageChange = {},
            onUseListTabsChange = {},
            onNsfwChange = {},
            onBack = {},
            onDone = {},
        )
    }
}

@Preview(name = "Light", showSystemUi = true)
@Composable
private fun PersonalizeStepLightPreview() {
    PersonalizeStepSample(theme = ThemeStyle.LIGHT, darkTheme = false)
}

@Preview(name = "Dark, tall", device = "spec:width=411dp,height=1200dp")
@Composable
private fun PersonalizeStepDarkPreview() {
    PersonalizeStepSample(theme = ThemeStyle.FOLLOW_SYSTEM, darkTheme = true)
}

@Preview(name = "Pure black", showSystemUi = true)
@Composable
private fun PersonalizeStepPureBlackPreview() {
    PersonalizeStepSample(theme = ThemeStyle.DARK, darkTheme = true, pureBlack = true)
}

@Preview(name = "Small screen, large font", device = "spec:width=320dp,height=640dp", fontScale = 1.5f)
@Composable
private fun PersonalizeStepSmallPreview() {
    PersonalizeStepSample(theme = ThemeStyle.DARK, darkTheme = true)
}

@Preview(name = "Tablet", device = "spec:width=1280dp,height=800dp,dpi=240")
@Composable
private fun PersonalizeStepTabletPreview() {
    PersonalizeStepSample(theme = ThemeStyle.LIGHT, darkTheme = false)
}
