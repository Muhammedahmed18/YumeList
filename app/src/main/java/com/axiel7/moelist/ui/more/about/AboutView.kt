package com.axiel7.moelist.ui.more.about

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.axiel7.moelist.BuildConfig
import com.axiel7.moelist.R
import com.axiel7.moelist.ui.base.navigation.NavActionManager
import com.axiel7.moelist.ui.composables.LocalSnackbarHostState
import com.axiel7.moelist.ui.composables.SnackbarType
import com.axiel7.moelist.ui.composables.preferences.SettingsNavItem
import com.axiel7.moelist.ui.composables.preferences.SettingsScaffold
import com.axiel7.moelist.ui.composables.preferences.SettingsSection
import com.axiel7.moelist.ui.composables.preferences.SettingsSectionHeader
import com.axiel7.moelist.ui.composables.showAppSnackbar
import com.axiel7.moelist.ui.icons.Icons
import com.axiel7.moelist.ui.icons.automirrored.rounded.PlaylistAdd
import com.axiel7.moelist.ui.icons.rounded.Api
import com.axiel7.moelist.ui.icons.rounded.BugReport
import com.axiel7.moelist.ui.icons.rounded.CalendarMonth
import com.axiel7.moelist.ui.icons.rounded.EmojiEvents
import com.axiel7.moelist.ui.icons.rounded.Favorite
import com.axiel7.moelist.ui.icons.rounded.Gavel
import com.axiel7.moelist.ui.icons.rounded.Group
import com.axiel7.moelist.ui.icons.rounded.Schedule
import com.axiel7.moelist.ui.theme.AlphaTint
import com.axiel7.moelist.ui.theme.ShapeCardLarge
import com.axiel7.moelist.ui.theme.ButtonHeightMedium
import com.axiel7.moelist.ui.theme.IconSizeDefault
import com.axiel7.moelist.ui.theme.Spacing24
import com.axiel7.moelist.ui.theme.Spacing16
import com.axiel7.moelist.ui.theme.Spacing12
import com.axiel7.moelist.ui.theme.Spacing8
import com.axiel7.moelist.ui.theme.Spacing4
import com.axiel7.moelist.ui.theme.MoeListTheme
import com.axiel7.moelist.utils.ContextExtensions.copyToClipBoard
import com.axiel7.moelist.utils.ContextExtensions.openAction
import com.axiel7.moelist.utils.GITHUB_REPO_URL
import com.axiel7.moelist.utils.MAL_API_DOCS_URL
import com.axiel7.moelist.utils.MOELIST_ORIGINAL_URL
import com.google.android.gms.oss.licenses.v2.OssLicensesMenuActivity
import kotlinx.coroutines.launch

// Hero card with the app logo
private val HeroCorner = 36.dp
private val LogoContainerSize = 104.dp
private val LogoSize = 48.dp

/** App version, Android version and device, for bug reports. */
private fun diagnosticsText(): String =
    "YumeList ${BuildConfig.VERSION_NAME} · Android ${Build.VERSION.RELEASE} " +
        "(API ${Build.VERSION.SDK_INT}) · ${Build.MANUFACTURER} ${Build.MODEL}"

/** A new GitHub issue with the diagnostics already filled in under the description. */
private fun newIssueUrl(): String =
    "$GITHUB_REPO_URL/issues/new?body=" + Uri.encode("\n\n---\n${diagnosticsText()}")

/** One feature on the About screen. Purely informational, not clickable. */
private data class Highlight(
    val title: Int,
    val subtitle: Int,
    val icon: ImageVector,
    val containerColor: Color,
    val contentColor: Color,
)

/**
 * About:
 *
 * - Hero: logo (dynamic color), name, version label and a one-line description
 * - Support & feedback: check for updates, report a bug (pre-filled with device info) and GitHub
 * - Explore YumeList: four informational tiles, one tonal color each
 * - Credits & legal: MoeList, the MAL API, the people behind the app, open-source licenses
 * - Copy debug info button and a one-line footer
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun AboutView(
    navActionManager: NavActionManager,
) {
    val context = LocalContext.current
    val snackbarHostState = LocalSnackbarHostState.current
    val scope = rememberCoroutineScope()
    val colors = MaterialTheme.colorScheme
    val noBrowserMessage = stringResource(R.string.about_no_browser)

    // Opens a link, and says so instead of failing silently when there is no browser
    val open: (String) -> Unit = { url ->
        try {
            context.openAction(url)
        } catch (_: ActivityNotFoundException) {
            scope.launch {
                snackbarHostState.showAppSnackbar(noBrowserMessage, type = SnackbarType.INFO)
            }
        }
    }

    val highlights = listOf(
        Highlight(
            title = R.string.highlight_track,
            subtitle = R.string.highlight_track_desc,
            icon = Icons.AutoMirrored.Rounded.PlaylistAdd,
            containerColor = colors.primaryContainer,
            contentColor = colors.onPrimaryContainer,
        ),
        Highlight(
            title = R.string.highlight_seasonal,
            subtitle = R.string.highlight_seasonal_desc,
            icon = Icons.Rounded.CalendarMonth,
            containerColor = colors.secondaryContainer,
            contentColor = colors.onSecondaryContainer,
        ),
        Highlight(
            title = R.string.highlight_discover,
            subtitle = R.string.highlight_discover_desc,
            icon = Icons.Rounded.EmojiEvents,
            containerColor = colors.tertiaryContainer,
            contentColor = colors.onTertiaryContainer,
        ),
        Highlight(
            title = R.string.highlight_airing,
            subtitle = R.string.highlight_airing_desc,
            icon = Icons.Rounded.Schedule,
            containerColor = colors.surfaceContainerHigh,
            contentColor = colors.onSurface,
        ),
    )

    SettingsScaffold(
        title = stringResource(R.string.about),
        onBack = navActionManager::goBack,
        // The hero shows the name large, so the top bar stays small
        largeTopBar = false,
    ) {
        // ── Hero ──────────────────────────────────────────────
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = Spacing4, bottom = Spacing8),
            shape = RoundedCornerShape(HeroCorner),
            colors = CardDefaults.cardColors(containerColor = colors.surfaceContainerHigh),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(Spacing24),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                // Logo in an M3 Expressive scalloped shape, following the dynamic color scheme
                Box(
                    modifier = Modifier
                        .size(LogoContainerSize)
                        .clip(MaterialShapes.Cookie9Sided.toShape())
                        .background(colors.primaryContainer),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_yumelist_mark),
                        contentDescription = null,
                        modifier = Modifier.size(LogoSize),
                        tint = colors.onPrimaryContainer,
                    )
                }
                Spacer(modifier = Modifier.height(Spacing16))
                Text(
                    text = stringResource(R.string.app_name),
                    style = MaterialTheme.typography.headlineMediumEmphasized,
                    color = colors.onSurface,
                )
                Spacer(modifier = Modifier.height(Spacing12))
                // Version only: a plain label, not a button
                Surface(
                    shape = CircleShape,
                    color = colors.secondaryContainer,
                    contentColor = colors.onSecondaryContainer,
                ) {
                    Text(
                        text = "v${BuildConfig.VERSION_NAME}",
                        style = MaterialTheme.typography.labelLargeEmphasized,
                        modifier = Modifier.padding(horizontal = Spacing16, vertical = Spacing8),
                    )
                }
                Spacer(modifier = Modifier.height(Spacing16))
                Text(
                    text = stringResource(R.string.app_description),
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
            }
        }

        // ── Support & feedback ────────────────────────────────
        SettingsSection(title = stringResource(R.string.about_support)) {
            item {
                SettingsNavItem(
                    title = stringResource(R.string.update_check),
                    subtitle = stringResource(R.string.update_check_summary),
                    icon = painterResource(R.drawable.ic_system_update),
                    onClick = { navActionManager.toAppUpdate() },
                )
            }
            item {
                SettingsNavItem(
                    title = stringResource(R.string.report_bug),
                    subtitle = stringResource(R.string.report_bug_summary),
                    icon = Icons.Rounded.BugReport,
                    opensExternally = true,
                    onClick = { open(newIssueUrl()) },
                )
            }
            item {
                SettingsNavItem(
                    title = stringResource(R.string.github),
                    subtitle = stringResource(R.string.github_summary),
                    icon = painterResource(R.drawable.ic_github),
                    opensExternally = true,
                    onClick = { open(GITHUB_REPO_URL) },
                )
            }
        }

        // ── Explore YumeList ──────────────────────────────────
        SettingsSectionHeader(stringResource(R.string.about_explore))
        Column(verticalArrangement = Arrangement.spacedBy(Spacing12)) {
            highlights.chunked(2).forEach { pair ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(IntrinsicSize.Min),
                    horizontalArrangement = Arrangement.spacedBy(Spacing12),
                ) {
                    pair.forEach { highlight ->
                        AboutHighlightTile(
                            highlight = highlight,
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight(),
                        )
                    }
                }
            }
        }

        // ── Credits & legal ───────────────────────────────────
        SettingsSection(title = stringResource(R.string.about_credits_legal)) {
            item {
                SettingsNavItem(
                    title = stringResource(R.string.built_on_moelist),
                    subtitle = stringResource(R.string.built_on_moelist_summary),
                    icon = Icons.Rounded.Favorite,
                    opensExternally = true,
                    onClick = { open(MOELIST_ORIGINAL_URL) },
                )
            }
            item {
                SettingsNavItem(
                    title = stringResource(R.string.powered_by_mal),
                    subtitle = stringResource(R.string.powered_by_mal_summary),
                    icon = Icons.Rounded.Api,
                    opensExternally = true,
                    onClick = { open(MAL_API_DOCS_URL) },
                )
            }
            item {
                SettingsNavItem(
                    title = stringResource(R.string.about_people),
                    subtitle = stringResource(R.string.about_people_summary),
                    icon = Icons.Rounded.Group,
                    onClick = { navActionManager.toCredits() },
                )
            }
            item {
                SettingsNavItem(
                    title = stringResource(R.string.open_source_licenses),
                    subtitle = stringResource(R.string.open_source_licenses_summary),
                    icon = Icons.Rounded.Gavel,
                    onClick = {
                        context.startActivity(Intent(context, OssLicensesMenuActivity::class.java))
                    },
                )
            }
        }

        // ── Copy debug info ───────────────────────────────────
        Spacer(modifier = Modifier.height(Spacing8))
        FilledTonalButton(
            onClick = { context.copyToClipBoard(diagnosticsText()) },
            shapes = ButtonDefaults.shapes(),
            modifier = Modifier
                .fillMaxWidth()
                // A minimum, so large fonts aren't clipped
                .heightIn(min = ButtonHeightMedium),
            contentPadding = ButtonDefaults.contentPaddingFor(ButtonHeightMedium),
        ) {
            Text(
                text = stringResource(R.string.about_copy_debug_info),
                style = ButtonDefaults.textStyleFor(ButtonHeightMedium),
            )
        }

        // ── Footer ────────────────────────────────────────────
        Spacer(modifier = Modifier.height(Spacing16))
        Text(
            text = "${stringResource(R.string.about_made_with)} ♥ " +
                "${stringResource(R.string.about_by_author)} · ${stringResource(R.string.copyright)}",
            style = MaterialTheme.typography.bodySmall,
            color = colors.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = Spacing24),
        )
    }
}

/** An informational tile: tonal container, icon badge, title and a one-line description. */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun AboutHighlightTile(
    highlight: Highlight,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier,
        shape = ShapeCardLarge,
        colors = CardDefaults.cardColors(
            containerColor = highlight.containerColor,
            contentColor = highlight.contentColor,
        ),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(Spacing16),
            verticalArrangement = Arrangement.spacedBy(Spacing8),
        ) {
            Box(
                modifier = Modifier
                    .size(AboutIconContainerSize)
                    .background(highlight.contentColor.copy(alpha = AlphaTint), CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = highlight.icon,
                    contentDescription = null,
                    modifier = Modifier.size(IconSizeDefault),
                )
            }
            Spacer(modifier = Modifier.weight(1f))
            Text(
                text = stringResource(highlight.title),
                style = MaterialTheme.typography.titleSmallEmphasized,
            )
            Text(
                text = stringResource(highlight.subtitle),
                style = MaterialTheme.typography.bodySmall,
                color = highlight.contentColor.copy(alpha = 0.8f),
            )
        }
    }
}

@Preview
@Composable
fun AboutPreview() {
    MoeListTheme {
        Surface {
            AboutView(navActionManager = NavActionManager.rememberNavActionManager())
        }
    }
}
