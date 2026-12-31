package com.axiel7.moelist.ui.more.settings.navigation

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.toShape
import androidx.compose.ui.Modifier
import com.axiel7.moelist.ui.composables.revealOnEnter
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.axiel7.moelist.R
import com.axiel7.moelist.ui.base.TabletMode
import com.axiel7.moelist.ui.base.navigation.NavActionManager
import com.axiel7.moelist.ui.composables.preferences.ListStylePicker
import com.axiel7.moelist.ui.composables.preferences.SettingsRadioItem
import com.axiel7.moelist.ui.composables.preferences.SettingsScaffold
import com.axiel7.moelist.ui.composables.preferences.SettingsSection
import com.axiel7.moelist.ui.composables.preferences.SettingsSectionHeader
import com.axiel7.moelist.ui.composables.preferences.SettingsSwitchItem
import com.axiel7.moelist.ui.composables.preferences.StartTabPicker
import com.axiel7.moelist.ui.icons.Icons
import com.axiel7.moelist.ui.icons.rounded.Casino
import com.axiel7.moelist.ui.icons.rounded.Devices
import com.axiel7.moelist.ui.icons.rounded.PushPin
import com.axiel7.moelist.ui.icons.rounded.ScreenRotation
import com.axiel7.moelist.ui.icons.rounded.Smartphone
import com.axiel7.moelist.ui.icons.rounded.Tablet
import com.axiel7.moelist.ui.theme.MoeListTheme
import org.koin.androidx.compose.koinViewModel

/*
 * "Lists & navigation": where the app opens, how the navigation bar behaves, how the anime/manga
 * lists behave (random button, status button or tabs) and when the tablet layout is used. The
 * start tab and list style pickers are shared with onboarding (AppearancePickers.kt).
 */

@Composable
fun NavigationSettingsView(navActionManager: NavActionManager) {
    val viewModel: NavigationSettingsViewModel = koinViewModel()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    NavigationSettingsViewContent(
        uiState = uiState,
        event = viewModel,
        navActionManager = navActionManager,
    )
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun NavigationSettingsViewContent(
    uiState: NavigationSettingsUiState,
    event: NavigationSettingsEvent?,
    navActionManager: NavActionManager,
) {
    SettingsScaffold(
        title = stringResource(R.string.lists_and_navigation),
        onBack = navActionManager::goBack,
    ) {
        // Wait for the saved values, so no control shows a default and then jumps
        if (uiState.isLoading) return@SettingsScaffold

        // ── Start on ─────────────────────────────────────────────────────────
        Column(modifier = Modifier.revealOnEnter(0)) {
            SettingsSectionHeader(stringResource(R.string.start_on))
            StartTabPicker(
                selected = uiState.startTab,
                onSelect = { event?.setStartTab(it) },
            )
        }

        // ── Navigation bar ───────────────────────────────────────────────────
        Column(modifier = Modifier.revealOnEnter(1)) {
            SettingsSection(title = stringResource(R.string.navigation_bar)) {
                item {
                    SettingsSwitchItem(
                        title = stringResource(R.string.pinned_navigation_bar),
                        subtitle = stringResource(R.string.pinned_navigation_bar_summary),
                        icon = Icons.Rounded.PushPin,
                        checked = uiState.pinnedNavBar,
                        onCheckedChange = { event?.setPinnedNavBar(it) },
                    )
                }
            }
        }

        // ── Lists ────────────────────────────────────────────────────────────
        Column(modifier = Modifier.revealOnEnter(2)) {
            SettingsSection(title = stringResource(R.string.anime_manga_lists)) {
                item {
                    SettingsSwitchItem(
                        title = stringResource(R.string.random_button_on_list),
                        subtitle = stringResource(R.string.random_button_on_list_summary),
                        icon = Icons.Rounded.Casino,
                        iconShape = MaterialShapes.Cookie4Sided.toShape(),
                        checked = uiState.randomListEntryEnabled,
                        onCheckedChange = { event?.setRandomListEntryEnabled(it) },
                    )
                }
            }
        }

        // ── List status switching ────────────────────────────────────────────
        Column(modifier = Modifier.revealOnEnter(3)) {
            SettingsSectionHeader(stringResource(R.string.list_switch_title))
            ListStylePicker(
                useListTabs = uiState.useListTabs,
                onUseListTabsChange = { event?.setUseListTabs(it) },
            )
        }

        // ── Tablet layout ────────────────────────────────────────────────────
        // Last, since most phone users never need it. Each option says what it does.
        Column(modifier = Modifier.revealOnEnter(4)) {
            SettingsSection(
                title = stringResource(R.string.tablet_layout),
                selectableGroup = true,
            ) {
                TabletMode.entries.forEach { mode ->
                    item {
                        SettingsRadioItem(
                            title = stringResource(mode.stringRes),
                            subtitle = stringResource(mode.summaryRes),
                            icon = mode.icon,
                            selected = uiState.tabletMode == mode,
                            onClick = { event?.setTabletMode(mode) },
                        )
                    }
                }
            }
        }
    }
}

private val TabletMode.icon: ImageVector
    get() = when (this) {
        TabletMode.AUTO -> Icons.Rounded.Devices
        TabletMode.ALWAYS -> Icons.Rounded.Tablet
        TabletMode.LANDSCAPE -> Icons.Rounded.ScreenRotation
        TabletMode.NEVER -> Icons.Rounded.Smartphone
    }

private val TabletMode.summaryRes: Int
    get() = when (this) {
        TabletMode.AUTO -> R.string.tablet_mode_auto_summary
        TabletMode.ALWAYS -> R.string.tablet_mode_always_summary
        TabletMode.LANDSCAPE -> R.string.tablet_mode_landscape_summary
        TabletMode.NEVER -> R.string.tablet_mode_never_summary
    }

// ── Preview ───────────────────────────────────────────────────────────────────

@Preview
@Composable
private fun NavigationSettingsPreview() {
    MoeListTheme {
        NavigationSettingsViewContent(
            uiState = NavigationSettingsUiState(),
            event = null,
            navActionManager = NavActionManager.rememberNavActionManager(),
        )
    }
}
