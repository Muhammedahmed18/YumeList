package com.axiel7.moelist.ui.more.about

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.os.Build
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.graphics.shapes.RoundedPolygon
import com.axiel7.moelist.BuildConfig
import com.axiel7.moelist.R
import com.axiel7.moelist.ui.base.navigation.NavActionManager
import com.axiel7.moelist.ui.composables.HeroCard
import com.axiel7.moelist.ui.composables.LocalSnackbarHostState
import com.axiel7.moelist.ui.composables.ShapedIcon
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
import com.axiel7.moelist.ui.theme.ButtonHeightMedium
import com.axiel7.moelist.ui.theme.ConnectedGap
import com.axiel7.moelist.ui.theme.Spacing24
import com.axiel7.moelist.ui.theme.Spacing16
import com.axiel7.moelist.ui.theme.Spacing8
import com.axiel7.moelist.ui.theme.MoeListTheme
import com.axiel7.moelist.ui.theme.connectedGridShape
import com.axiel7.moelist.utils.ContextExtensions.copyToClipBoard
import com.axiel7.moelist.utils.ContextExtensions.openAction
import com.axiel7.moelist.utils.GITHUB_REPO_URL
import com.axiel7.moelist.utils.MAL_API_DOCS_URL
import com.axiel7.moelist.utils.MOELIST_ORIGINAL_URL
import com.google.android.gms.oss.licenses.v2.OssLicensesMenuActivity
import kotlinx.coroutines.launch

private val LogoSize = 144.dp
private val HighlightIconSize = 56.dp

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
    val iconShape: RoundedPolygon,
    val containerColor: Color,
    val contentColor: Color,
    val iconContainerColor: Color,
    val iconContentColor: Color,
)

/**
 * About:
 *
 * - Hero: logo (dynamic color), name, version label and a one-line description
 * - Support & feedback: check for updates, report a bug (pre-filled with device info) and GitHub
 * - Explore YumeList: four informational tiles in one connected block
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
            iconShape = MaterialShapes.Sunny,
            containerColor = colors.primaryContainer,
            contentColor = colors.onPrimaryContainer,
            iconContainerColor = colors.primary,
            iconContentColor = colors.onPrimary,
        ),
        Highlight(
            title = R.string.highlight_seasonal,
            subtitle = R.string.highlight_seasonal_desc,
            icon = Icons.Rounded.CalendarMonth,
            iconShape = MaterialShapes.Flower,
            containerColor = colors.surfaceContainer,
            contentColor = colors.onSurface,
            iconContainerColor = colors.secondaryContainer,
            iconContentColor = colors.onSecondaryContainer,
        ),
        Highlight(
            title = R.string.highlight_discover,
            subtitle = R.string.highlight_discover_desc,
            icon = Icons.Rounded.EmojiEvents,
            iconShape = MaterialShapes.Cookie9Sided,
            containerColor = colors.surfaceContainer,
            contentColor = colors.onSurface,
            iconContainerColor = colors.secondaryContainer,
            iconContentColor = colors.onSecondaryContainer,
        ),
        Highlight(
            title = R.string.highlight_airing,
            subtitle = R.string.highlight_airing_desc,
            icon = Icons.Rounded.Schedule,
            iconShape = MaterialShapes.Clover4Leaf,
            containerColor = colors.tertiaryContainer,
            contentColor = colors.onTertiaryContainer,
            iconContainerColor = colors.tertiary,
            iconContentColor = colors.onTertiary,
        ),
    )

    SettingsScaffold(
        title = stringResource(R.string.about),
        onBack = navActionManager::goBack,
    ) {
        // ── Hero ──────────────────────────────────────────────
        HeroCard(
            icon = painterResource(R.drawable.ic_yumelist_mark),
            title = stringResource(R.string.app_name),
            iconSize = LogoSize,
        ) {
            // Version only: a plain label, not a button
            Surface(
                shape = CircleShape,
                color = colors.primary,
                contentColor = colors.onPrimary,
            ) {
                Text(
                    text = "v${BuildConfig.VERSION_NAME}",
                    style = MaterialTheme.typography.titleSmallEmphasized,
                    modifier = Modifier.padding(horizontal = Spacing16, vertical = Spacing8),
                )
            }
            Spacer(modifier = Modifier.height(Spacing16))
            Text(
                text = stringResource(R.string.app_description),
                style = MaterialTheme.typography.bodyLarge,
                textAlign = TextAlign.Center,
            )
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
                    iconShape = MaterialShapes.Clover4Leaf.toShape(),
                    opensExternally = true,
                    onClick = { open(newIssueUrl()) },
                )
            }
            item {
                SettingsNavItem(
                    title = stringResource(R.string.github),
                    subtitle = stringResource(R.string.github_summary),
                    icon = painterResource(R.drawable.ic_github),
                    iconShape = MaterialShapes.Cookie4Sided.toShape(),
                    opensExternally = true,
                    onClick = { open(GITHUB_REPO_URL) },
                )
            }
        }

        // ── Explore YumeList ──────────────────────────────────
        SettingsSectionHeader(stringResource(R.string.about_explore))
        Column(verticalArrangement = Arrangement.spacedBy(ConnectedGap)) {
            val rows = highlights.chunked(2)
            rows.forEachIndexed { rowIndex, row ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(IntrinsicSize.Min),
                    horizontalArrangement = Arrangement.spacedBy(ConnectedGap),
                ) {
                    row.forEachIndexed { column, highlight ->
                        AboutHighlightTile(
                            highlight = highlight,
                            shape = connectedGridShape(
                                row = rowIndex,
                                column = column,
                                rows = rows.size,
                                columns = row.size,
                            ),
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
                    iconShape = MaterialShapes.Clover4Leaf.toShape(),
                    opensExternally = true,
                    onClick = { open(MOELIST_ORIGINAL_URL) },
                )
            }
            item {
                SettingsNavItem(
                    title = stringResource(R.string.powered_by_mal),
                    subtitle = stringResource(R.string.powered_by_mal_summary),
                    icon = Icons.Rounded.Api,
                    iconShape = MaterialShapes.Cookie4Sided.toShape(),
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
                    iconShape = MaterialShapes.Sunny.toShape(),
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

/** An informational tile: a large shaped icon, a title and a one-line description. */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun AboutHighlightTile(
    highlight: Highlight,
    shape: Shape,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier,
        shape = shape,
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
            ShapedIcon(
                icon = highlight.icon,
                shape = highlight.iconShape,
                size = HighlightIconSize,
                containerColor = highlight.iconContainerColor,
                contentColor = highlight.iconContentColor,
            )
            Spacer(modifier = Modifier.weight(1f))
            Text(
                text = stringResource(highlight.title),
                style = MaterialTheme.typography.titleMediumEmphasized,
            )
            Text(
                text = stringResource(highlight.subtitle),
                style = MaterialTheme.typography.bodyMedium,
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
