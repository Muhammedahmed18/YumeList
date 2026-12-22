package com.axiel7.moelist.ui.onboarding

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import com.axiel7.moelist.R
import androidx.compose.foundation.layout.ColumnScope
import com.axiel7.moelist.ui.composables.preferences.StartTabPicker
import com.axiel7.moelist.ui.composables.preferences.TitleLanguagePicker
import com.axiel7.moelist.ui.composables.preferences.ListStylePicker
import com.axiel7.moelist.data.model.media.TitleLanguage
import com.axiel7.moelist.ui.base.ColorPalette
import com.axiel7.moelist.ui.base.StartTab
import com.axiel7.moelist.ui.base.ThemeStyle
import com.axiel7.moelist.ui.composables.GroupLabel
import com.axiel7.moelist.ui.composables.LargeActionButton
import com.axiel7.moelist.ui.composables.preferences.ColorPalettePicker
import com.axiel7.moelist.ui.composables.preferences.EXAMPLE_TITLE_ENGLISH
import com.axiel7.moelist.ui.composables.preferences.EXAMPLE_TITLE_JAPANESE
import com.axiel7.moelist.ui.composables.preferences.EXAMPLE_TITLE_ROMAJI
import com.axiel7.moelist.ui.composables.preferences.SettingsChoiceCard
import com.axiel7.moelist.ui.composables.preferences.SettingsSection
import com.axiel7.moelist.ui.composables.preferences.SettingsSwitchItem
import com.axiel7.moelist.ui.composables.preferences.ThemeMiniPreview
import com.axiel7.moelist.ui.composables.preferences.pickerLabel
import com.axiel7.moelist.ui.icons.Icons
import com.axiel7.moelist.ui.icons.rounded.Contrast
import com.axiel7.moelist.ui.icons.rounded.PriorityHigh
import com.axiel7.moelist.ui.theme.ButtonHeightMedium
import com.axiel7.moelist.ui.theme.MoeListTheme
import com.axiel7.moelist.ui.theme.Motion
import com.axiel7.moelist.ui.theme.ScreenPadding
import com.axiel7.moelist.ui.theme.Spacing12
import com.axiel7.moelist.ui.theme.Spacing16
import com.axiel7.moelist.ui.theme.Spacing32
import com.axiel7.moelist.ui.theme.Spacing4
import com.axiel7.moelist.ui.theme.Spacing8

// ── Steps 3 and 4: Your look, Your preferences ────────────────────────────────

// Every choice is saved as soon as it's made, so the screens preview themselves.

/** Theme, pure black and colours. Skip finishes onboarding with the current choices. */
@Composable
internal fun LookStep(
    theme: ThemeStyle,
    pureBlack: Boolean,
    colorPalette: ColorPalette,
    step: Int,
    stepCount: Int,
    onThemeChange: (ThemeStyle) -> Unit,
    onPureBlackChange: (Boolean) -> Unit,
    onColorPaletteChange: (ColorPalette) -> Unit,
    onBack: () -> Unit,
    onNext: () -> Unit,
    onSkip: () -> Unit,
) {
    SettingsStep(
        title = stringResource(R.string.onboarding_your_look),
        step = step,
        stepCount = stepCount,
        primaryText = stringResource(R.string.onboarding_next),
        onPrimaryClick = onNext,
        onBack = onBack,
        onSkip = onSkip,
    ) {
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
    }
}

/** Start tab, title language, list style and NSFW. */
@Composable
internal fun PreferencesStep(
    startTab: StartTab,
    titleLanguage: TitleLanguage,
    titleSample: TitleSample?,
    useListTabs: Boolean,
    nsfw: Boolean,
    step: Int,
    stepCount: Int,
    onStartTabChange: (StartTab) -> Unit,
    onTitleLanguageChange: (TitleLanguage) -> Unit,
    onUseListTabsChange: (Boolean) -> Unit,
    onNsfwChange: (Boolean) -> Unit,
    onBack: () -> Unit,
    onDone: () -> Unit,
) {
    SettingsStep(
        title = stringResource(R.string.onboarding_your_preferences),
        step = step,
        stepCount = stepCount,
        primaryText = stringResource(R.string.onboarding_looks_good),
        onPrimaryClick = onDone,
        onBack = onBack,
        onSkip = null,
    ) {
        SectionTitle(stringResource(R.string.start_on))
        StartTabPicker(selected = startTab, onSelect = onStartTabChange)

        SectionTitle(stringResource(R.string.title_language))
        TitleLanguagePicker(
            selected = titleLanguage,
            onSelect = onTitleLanguageChange,
            // A title from the user's own list when there is one
            romajiSample = titleSample?.romaji ?: EXAMPLE_TITLE_ROMAJI,
            englishSample = titleSample?.english ?: EXAMPLE_TITLE_ENGLISH,
            japaneseSample = titleSample?.japanese ?: EXAMPLE_TITLE_JAPANESE,
        )

        SectionTitle(stringResource(R.string.list_switch_title))
        ListStylePicker(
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
    }
}

/**
 * The frame both settings steps share: title (with Skip when there is something to skip), the
 * choices, and the step number with Back and the main button pinned below. Fits a normal phone;
 * small screens and large fonts scroll.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun SettingsStep(
    title: String,
    step: Int,
    stepCount: Int,
    primaryText: String,
    onPrimaryClick: () -> Unit,
    onBack: () -> Unit,
    onSkip: (() -> Unit)?,
    content: @Composable ColumnScope.() -> Unit,
) {
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            CenteredColumn(
                modifier = Modifier
                    .background(MaterialTheme.colorScheme.background)
                    .navigationBarsPadding()
                    .padding(horizontal = ScreenPadding, vertical = Spacing12),
            ) {
                StepIndicator(step = step, stepCount = stepCount)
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
                        text = primaryText,
                        onClick = onPrimaryClick,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState()),
        ) {
            CenteredColumn(modifier = Modifier.padding(horizontal = ScreenPadding)) {
                Row(
                    modifier = Modifier.padding(start = Spacing4, top = Spacing12),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.headlineSmallEmphasized,
                        color = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier
                            .weight(1f)
                            .semantics { heading() },
                    )
                    if (onSkip != null) {
                        TextButton(onClick = onSkip, shapes = ButtonDefaults.shapes()) {
                            Text(text = stringResource(R.string.skip))
                        }
                    }
                }
                content()
                Spacer(Modifier.height(Spacing8))
            }
        }
    }
}

@Composable
private fun SectionTitle(text: String) {
    GroupLabel(
        text = text,
        contentPadding = PaddingValues(start = Spacing4, top = Spacing16, bottom = Spacing8),
    )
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

// ── Shared bits ───────────────────────────────────────────────────────────────

/** Equal-height choice cards side by side. */
@Composable
private fun ChoiceRow(content: @Composable RowScope.() -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Max)
            .selectableGroup(),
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

// ── Previews ──────────────────────────────────────────────────────────────────

@Composable
private fun LookStepSample(theme: ThemeStyle, darkTheme: Boolean, pureBlack: Boolean = false) {
    MoeListTheme(darkTheme = darkTheme, useBlackColors = pureBlack) {
        LookStep(
            theme = theme,
            pureBlack = pureBlack,
            colorPalette = ColorPalette.YUME,
            step = 2,
            stepCount = 3,
            onThemeChange = {},
            onPureBlackChange = {},
            onColorPaletteChange = {},
            onBack = {},
            onNext = {},
            onSkip = {},
        )
    }
}

@Composable
private fun PreferencesStepSample(darkTheme: Boolean) {
    MoeListTheme(darkTheme = darkTheme) {
        PreferencesStep(
            startTab = StartTab.LAST_USED,
            titleLanguage = TitleLanguage.ENGLISH,
            titleSample = null,
            useListTabs = false,
            nsfw = false,
            step = 3,
            stepCount = 3,
            onStartTabChange = {},
            onTitleLanguageChange = {},
            onUseListTabsChange = {},
            onNsfwChange = {},
            onBack = {},
            onDone = {},
        )
    }
}

@Preview(name = "Look, light", showSystemUi = true)
@Composable
private fun LookStepLightPreview() {
    LookStepSample(theme = ThemeStyle.LIGHT, darkTheme = false)
}

@Preview(name = "Look, pure black", showSystemUi = true)
@Composable
private fun LookStepPureBlackPreview() {
    LookStepSample(theme = ThemeStyle.DARK, darkTheme = true, pureBlack = true)
}

@Preview(name = "Preferences", showSystemUi = true)
@Composable
private fun PreferencesStepPreview() {
    PreferencesStepSample(darkTheme = true)
}

@Preview(name = "Preferences, small, large font", device = "spec:width=320dp,height=640dp", fontScale = 1.5f)
@Composable
private fun PreferencesStepSmallPreview() {
    PreferencesStepSample(darkTheme = false)
}
