package com.axiel7.moelist.ui.more.settings.appearance

import androidx.compose.ui.unit.dp
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.style.TextOverflow
import com.axiel7.moelist.ui.composables.revealOnEnter
import com.axiel7.moelist.ui.icons.Icons
import com.axiel7.moelist.ui.icons.filled.Tv
import com.axiel7.moelist.ui.theme.AlphaTint
import com.axiel7.moelist.ui.theme.IconContainerSize
import com.axiel7.moelist.ui.theme.ShapeChip
import com.axiel7.moelist.ui.theme.ShapeExtraLargeIncreased
import com.axiel7.moelist.ui.theme.Spacing12
import com.axiel7.moelist.ui.theme.Spacing4
import androidx.compose.material3.Text
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.clearAndSetSemantics
import com.axiel7.moelist.data.model.media.TitleLanguage
import com.axiel7.moelist.ui.composables.preferences.EXAMPLE_TITLE_ENGLISH
import com.axiel7.moelist.ui.composables.preferences.EXAMPLE_TITLE_JAPANESE
import com.axiel7.moelist.ui.composables.preferences.EXAMPLE_TITLE_ROMAJI
import com.axiel7.moelist.ui.composables.preferences.ThemeCardPicker
import com.axiel7.moelist.ui.theme.CardPadding
import com.axiel7.moelist.ui.theme.ShapePoster
import com.axiel7.moelist.ui.theme.Spacing16
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.axiel7.moelist.R
import com.axiel7.moelist.ui.base.ColorPalette
import com.axiel7.moelist.ui.base.ThemeStyle
import com.axiel7.moelist.ui.base.navigation.NavActionManager
import com.axiel7.moelist.ui.composables.preferences.ColorPalettePicker
import com.axiel7.moelist.ui.composables.preferences.SettingsScaffold
import com.axiel7.moelist.ui.composables.preferences.SettingsSectionHeader
import com.axiel7.moelist.ui.composables.preferences.TitleLanguagePicker
import com.axiel7.moelist.ui.theme.Spacing8
import com.axiel7.moelist.ui.theme.MoeListTheme
import org.koin.androidx.compose.koinViewModel

/*
 * Appearance: everything about how YumeList looks, in grouped M3 sections.
 *
 * - A preview card showing the chosen colours and title language.
 * - Theme: Follow system / Light / Dark, and a pure black switch while the app can be dark.
 * - Colors: Dynamic (wallpaper) or one of the built-in palettes.
 * - Title language.
 *
 * The same pickers are used by the onboarding "Your look" step (AppearancePickers.kt).
 */

private val PreviewPosterWidth = 88.dp
private val PreviewPosterHeight = 132.dp
private val PreviewProgressHeight = 8.dp
private const val PREVIEW_WATCHED = 15
private const val PREVIEW_EPISODES = 25

@Composable
fun AppearanceView(navActionManager: NavActionManager) {
    val viewModel: AppearanceViewModel = koinViewModel()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    AppearanceViewContent(
        uiState = uiState,
        event = viewModel,
        navActionManager = navActionManager,
    )
}

@Composable
private fun AppearanceViewContent(
    uiState: AppearanceUiState,
    event: AppearanceEvent?,
    navActionManager: NavActionManager,
) {
    SettingsScaffold(
        title = stringResource(R.string.appearance),
        onBack = navActionManager::goBack,
    ) {
        // Wait for the saved values, so no control shows a default and then jumps
        if (uiState.isLoading) return@SettingsScaffold

        Column(modifier = Modifier.revealOnEnter(0)) {
            AppearancePreviewCard(
                titleLanguage = uiState.titleLanguage,
                paletteName = stringResource(uiState.colorPalette.stringRes),
            )
        }

        // ── Theme ────────────────────────────────────────────────────────────
        Column(modifier = Modifier.revealOnEnter(1)) {
            SettingsSectionHeader(stringResource(R.string.theme_section))
            ThemeCardPicker(
                theme = uiState.theme,
                pureBlack = uiState.pureBlack,
                onThemeChange = { event?.setTheme(it) },
                onPureBlackChange = { event?.setPureBlack(it) },
            )
        }

        // ── Colors: Dynamic (wallpaper) first, then the built-in palettes ───
        Column(modifier = Modifier.revealOnEnter(2)) {
            SettingsSectionHeader(stringResource(R.string.colors_section))
            ColorPalettePicker(
                selected = uiState.colorPalette,
                onSelect = { event?.setColorPalette(it) },
            )
        }

        // ── Titles ───────────────────────────────────────────────────────────
        Column(modifier = Modifier.revealOnEnter(3)) {
            SettingsSectionHeader(stringResource(R.string.title_language))
            TitleLanguagePicker(
                selected = uiState.titleLanguage,
                onSelect = { event?.setTitleLanguage(it) },
                // The preview card at the top already shows the title
                showSample = false,
            )
        }

        Spacer(Modifier.height(Spacing8))
    }
}

/** A sample list entry, so colour and title language changes can be seen right here. */
@Composable
private fun AppearancePreviewCard(
    titleLanguage: TitleLanguage,
    paletteName: String,
) {
    val colors = MaterialTheme.colorScheme
    val title = when (titleLanguage) {
        TitleLanguage.ROMAJI -> EXAMPLE_TITLE_ROMAJI
        TitleLanguage.ENGLISH -> EXAMPLE_TITLE_ENGLISH
        TitleLanguage.JAPANESE -> EXAMPLE_TITLE_JAPANESE
    }
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = ShapeExtraLargeIncreased,
        colors = CardDefaults.cardColors(
            containerColor = colors.primaryContainer,
            contentColor = colors.onPrimaryContainer,
        ),
    ) {
        Row(
            modifier = Modifier.padding(CardPadding),
            horizontalArrangement = Arrangement.spacedBy(Spacing16),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            PreviewPoster()
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(Spacing12),
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLargeEmphasized,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Surface(
                    shape = ShapeChip,
                    color = colors.primary,
                    contentColor = colors.onPrimary,
                ) {
                    Text(
                        text = paletteName,
                        style = MaterialTheme.typography.labelLargeEmphasized,
                        modifier = Modifier.padding(horizontal = Spacing12, vertical = Spacing4),
                    )
                }
                PreviewProgress()
            }
        }
    }
}

/** Poster artwork drawn from the palette, so it changes along with the chosen colours. */
@Composable
private fun PreviewPoster() {
    val colors = MaterialTheme.colorScheme
    Box(
        modifier = Modifier
            .size(width = PreviewPosterWidth, height = PreviewPosterHeight)
            .clip(ShapePoster)
            .background(Brush.linearGradient(listOf(colors.primary, colors.tertiary))),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = Icons.Filled.Tv,
            contentDescription = null,
            tint = colors.onPrimary,
            modifier = Modifier.size(IconContainerSize),
        )
    }
}

/** Decorative episode progress: not a real list entry, so TalkBack skips it. */
@Composable
private fun PreviewProgress() {
    val colors = MaterialTheme.colorScheme
    Column(
        modifier = Modifier.clearAndSetSemantics {},
        verticalArrangement = Arrangement.spacedBy(Spacing8),
    ) {
        Row {
            Text(
                text = "$PREVIEW_WATCHED",
                style = MaterialTheme.typography.titleLargeEmphasized,
                modifier = Modifier.alignByBaseline(),
            )
            Text(
                text = " / $PREVIEW_EPISODES",
                style = MaterialTheme.typography.titleSmall,
                modifier = Modifier.alignByBaseline(),
            )
        }
        LinearProgressIndicator(
            progress = { PREVIEW_WATCHED.toFloat() / PREVIEW_EPISODES },
            modifier = Modifier
                .fillMaxWidth()
                .height(PreviewProgressHeight),
            trackColor = colors.onPrimaryContainer.copy(alpha = AlphaTint),
            drawStopIndicator = {},
        )
    }
}

// ── Preview ───────────────────────────────────────────────────────────────────

@Preview(showSystemUi = true)
@Composable
private fun AppearancePreview() {
    MoeListTheme {
        AppearanceViewContent(
            uiState = AppearanceUiState(theme = ThemeStyle.DARK, colorPalette = ColorPalette.SAKURA),
            event = null,
            navActionManager = NavActionManager.rememberNavActionManager(),
        )
    }
}
