package com.axiel7.moelist.ui.onboarding

import com.axiel7.moelist.ui.composables.revealOnEnter
import com.axiel7.moelist.ui.composables.preferences.ListStylePicker
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.ui.unit.dp
import com.axiel7.moelist.ui.composables.preferences.ThemeCardPicker
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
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
import androidx.compose.ui.tooling.preview.Preview
import com.axiel7.moelist.R
import androidx.compose.foundation.layout.ColumnScope
import com.axiel7.moelist.ui.composables.preferences.StartTabPicker
import com.axiel7.moelist.ui.composables.preferences.TitleLanguagePicker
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
import com.axiel7.moelist.ui.composables.preferences.SettingsSection
import com.axiel7.moelist.ui.composables.preferences.SettingsSwitchItem
import com.axiel7.moelist.ui.icons.Icons
import com.axiel7.moelist.ui.icons.rounded.PriorityHigh
import com.axiel7.moelist.ui.theme.ButtonHeightMedium
import com.axiel7.moelist.ui.theme.MoeListTheme
import com.axiel7.moelist.ui.theme.ScreenPadding
import com.axiel7.moelist.ui.theme.Spacing12
import com.axiel7.moelist.ui.theme.Spacing16
import com.axiel7.moelist.ui.theme.Spacing4
import com.axiel7.moelist.ui.theme.Spacing8

// ── Steps 3 and 4: Your look, Your preferences ────────────────────────────────

// Every choice is saved as soon as it's made, so the screens preview themselves.

/** Free height between the bars from which the theme previews grow. */
private val TallContentHeight = 600.dp
private val TallThemePreviewHeight = 112.dp
private val ShortThemePreviewHeight = 72.dp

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
    ) { tall ->
        Column(modifier = Modifier.revealOnEnter(0)) {
            SectionTitle(stringResource(R.string.theme_section))
            ThemeCardPicker(
                theme = theme,
                pureBlack = pureBlack,
                onThemeChange = onThemeChange,
                onPureBlackChange = onPureBlackChange,
                previewHeight = if (tall) TallThemePreviewHeight else ShortThemePreviewHeight,
            )
        }

        Column(modifier = Modifier.revealOnEnter(1)) {
            SectionTitle(stringResource(R.string.colors_section))
            ColorPalettePicker(
                selected = colorPalette,
                onSelect = onColorPaletteChange,
            )
        }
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
        Column(modifier = Modifier.revealOnEnter(0)) {
            SectionTitle(stringResource(R.string.start_on))
            StartTabPicker(selected = startTab, onSelect = onStartTabChange)
        }

        Column(modifier = Modifier.revealOnEnter(1)) {
            SectionTitle(stringResource(R.string.title_language))
            TitleLanguagePicker(
                selected = titleLanguage,
                onSelect = onTitleLanguageChange,
                // A title from the user's own list when there is one
                romajiSample = titleSample?.romaji ?: EXAMPLE_TITLE_ROMAJI,
                englishSample = titleSample?.english ?: EXAMPLE_TITLE_ENGLISH,
                japaneseSample = titleSample?.japanese ?: EXAMPLE_TITLE_JAPANESE,
            )
        }

        Column(modifier = Modifier.revealOnEnter(2)) {
            SectionTitle(stringResource(R.string.list_switch_title))
            ListStylePicker(
                useListTabs = useListTabs,
                onUseListTabsChange = onUseListTabsChange,
            )
        }

        Column(modifier = Modifier.revealOnEnter(3)) {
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
}

/**
 * The frame both settings steps share: an app bar (with Skip when there is something to skip),
 * the choices spread over the free height, and the step progress with Back and the main button
 * pinned below. Small screens and large fonts scroll.
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun SettingsStep(
    title: String,
    step: Int,
    stepCount: Int,
    primaryText: String,
    onPrimaryClick: () -> Unit,
    onBack: () -> Unit,
    onSkip: (() -> Unit)?,
    // tall = there is room for larger previews
    content: @Composable ColumnScope.(tall: Boolean) -> Unit,
) {
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            CenteredColumn {
                TopAppBar(
                    title = {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.headlineSmallEmphasized,
                            modifier = Modifier.semantics { heading() },
                        )
                    },
                    actions = {
                        if (onSkip != null) {
                            TextButton(onClick = onSkip, shapes = ButtonDefaults.shapes()) {
                                Text(text = stringResource(R.string.skip))
                            }
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.background,
                    ),
                )
            }
        },
        bottomBar = {
            CenteredColumn(
                modifier = Modifier
                    .background(MaterialTheme.colorScheme.background)
                    .navigationBarsPadding()
                    .padding(horizontal = ScreenPadding, vertical = Spacing12),
            ) {
                StepIndicator(step = step, stepCount = stepCount)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    FilledTonalButton(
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
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
        ) {
            val viewportHeight = maxHeight
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState()),
            ) {
                CenteredColumn(
                    modifier = Modifier.padding(horizontal = ScreenPadding),
                    minHeight = viewportHeight,
                    verticalArrangement = Arrangement.SpaceEvenly,
                ) {
                    content(viewportHeight >= TallContentHeight)
                }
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
