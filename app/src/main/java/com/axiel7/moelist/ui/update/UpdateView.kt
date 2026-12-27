package com.axiel7.moelist.ui.update

import android.content.ActivityNotFoundException
import android.content.res.Configuration.UI_MODE_NIGHT_YES
import android.text.format.Formatter
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.axiel7.moelist.BuildConfig
import com.axiel7.moelist.R
import com.axiel7.moelist.data.model.AppRelease
import com.axiel7.moelist.ui.base.navigation.NavActionManager
import com.axiel7.moelist.ui.composables.ErrorState
import com.axiel7.moelist.ui.composables.LargeActionButton
import com.axiel7.moelist.ui.composables.LoadingState
import com.axiel7.moelist.ui.composables.LocalSnackbarHostState
import com.axiel7.moelist.ui.composables.SnackbarType
import com.axiel7.moelist.ui.composables.preferences.SettingsScaffold
import com.axiel7.moelist.ui.composables.preferences.SettingsSectionHeader
import com.axiel7.moelist.ui.composables.showAppSnackbar
import com.axiel7.moelist.ui.theme.MoeListTheme
import com.axiel7.moelist.ui.theme.ShapeCardLarge
import com.axiel7.moelist.ui.theme.Spacing12
import com.axiel7.moelist.ui.theme.Spacing16
import com.axiel7.moelist.ui.theme.Spacing20
import com.axiel7.moelist.ui.theme.Spacing4
import com.axiel7.moelist.ui.theme.Spacing48
import com.axiel7.moelist.utils.ContextExtensions.openAction
import com.axiel7.moelist.utils.parseReleaseNotes
import kotlinx.coroutines.launch
import org.koin.androidx.compose.koinViewModel
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

private val CardIconContainerSize = 64.dp
private val CardIconSize = 32.dp

/**
 * App update, opened from the update dialog, the Account sheet and About:
 *
 * - An update is available: a card with its version, date, size and the button to its GitHub
 *   page, then its release notes
 * - Otherwise: "You're up to date", or an error with Retry
 */
@Composable
fun UpdateView(
    navActionManager: NavActionManager,
    viewModel: UpdateViewModel = koinViewModel(),
) {
    val context = LocalContext.current
    val snackbarHostState = LocalSnackbarHostState.current
    val scope = rememberCoroutineScope()
    val noBrowserMessage = stringResource(R.string.about_no_browser)
    val update by viewModel.availableUpdate.collectAsStateWithLifecycle()
    val status by viewModel.status.collectAsStateWithLifecycle()

    SettingsScaffold(
        title = stringResource(R.string.app_update),
        onBack = navActionManager::goBack,
        largeTopBar = false,
    ) {
        val release = update
        when {
            release != null -> {
                UpdateCard(
                    release = release,
                    onDownload = {
                        try {
                            context.openAction(release.pageUrl)
                        } catch (_: ActivityNotFoundException) {
                            scope.launch {
                                snackbarHostState.showAppSnackbar(
                                    noBrowserMessage,
                                    type = SnackbarType.INFO,
                                )
                            }
                        }
                    },
                )
                val notes = remember(release.notes) { parseReleaseNotes(release.notes) }
                if (notes.isNotEmpty()) {
                    SettingsSectionHeader(text = stringResource(R.string.whats_new))
                    ReleaseNotesText(
                        notes = notes,
                        modifier = Modifier.padding(horizontal = Spacing16),
                    )
                }
            }

            status == UpdateCheckStatus.CHECKING -> LoadingState(
                modifier = Modifier.padding(vertical = Spacing48)
            )

            status == UpdateCheckStatus.FAILED -> ErrorState(
                title = stringResource(R.string.update_check_failed),
                message = stringResource(R.string.update_check_failed_desc),
                onAction = viewModel::check,
                compact = true,
            )

            else -> UpToDateCard(onCheckAgain = viewModel::check)
        }
    }
}

@Composable
private fun UpdateCard(
    release: AppRelease,
    onDownload: () -> Unit,
) {
    val context = LocalContext.current
    val details = remember(release) {
        listOfNotNull(
            release.publishedAt?.toLocalizedDate(),
            Formatter.formatShortFileSize(context, release.apkSize),
        ).joinToString(" · ")
    }
    StatusCard(
        icon = painterResource(R.drawable.ic_system_update),
        title = stringResource(R.string.app_version_name, release.version),
        lines = listOf(
            stringResource(R.string.update_installed_version, BuildConfig.VERSION_NAME),
            details,
        ),
        containerColor = MaterialTheme.colorScheme.primaryContainer,
        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
        iconContainerColor = MaterialTheme.colorScheme.primary,
        iconColor = MaterialTheme.colorScheme.onPrimary,
    ) {
        LargeActionButton(
            text = stringResource(R.string.update_download),
            onClick = onDownload,
            leadingIcon = {
                Icon(painter = painterResource(R.drawable.ic_github), contentDescription = null)
            },
        )
        Spacer(modifier = Modifier.height(Spacing12))
        // The page lists one APK per kind of phone
        Text(
            text = stringResource(R.string.update_which_apk, release.apkName),
            style = MaterialTheme.typography.bodySmall,
        )
    }
}

@Composable
private fun UpToDateCard(onCheckAgain: () -> Unit) {
    StatusCard(
        icon = painterResource(R.drawable.round_check_24),
        title = stringResource(R.string.update_none),
        lines = listOf(stringResource(R.string.update_installed_version, BuildConfig.VERSION_NAME)),
        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        contentColor = MaterialTheme.colorScheme.onSurface,
        iconContainerColor = MaterialTheme.colorScheme.primaryContainer,
        iconColor = MaterialTheme.colorScheme.onPrimaryContainer,
    ) {
        FilledTonalButton(
            onClick = onCheckAgain,
            shapes = ButtonDefaults.shapes(),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(text = stringResource(R.string.update_check_again))
        }
    }
}

/** Icon, title and a few quiet lines, with [action] under them. */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun StatusCard(
    icon: Painter,
    title: String,
    lines: List<String>,
    containerColor: Color,
    contentColor: Color,
    iconContainerColor: Color,
    iconColor: Color,
    action: @Composable () -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = ShapeCardLarge,
        colors = CardDefaults.cardColors(
            containerColor = containerColor,
            contentColor = contentColor,
        ),
    ) {
        Column(modifier = Modifier.padding(Spacing20)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(CardIconContainerSize)
                        .clip(MaterialShapes.Cookie9Sided.toShape())
                        .background(iconContainerColor),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        painter = icon,
                        contentDescription = null,
                        modifier = Modifier.size(CardIconSize),
                        tint = iconColor,
                    )
                }
                Spacer(modifier = Modifier.width(Spacing16))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.headlineSmallEmphasized,
                    )
                    Spacer(modifier = Modifier.height(Spacing4))
                    lines.forEach {
                        Text(text = it, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
            Spacer(modifier = Modifier.height(Spacing20))
            action()
        }
    }
}

/** An ISO date and time as a date in the user's time zone; null if it can't be read. */
private fun String.toLocalizedDate(): String? = runCatching {
    Instant.parse(this)
        .atZone(ZoneId.systemDefault())
        .format(DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM))
}.getOrNull()

@Preview(name = "Light")
@Preview(name = "Dark", uiMode = UI_MODE_NIGHT_YES)
@Composable
private fun UpdateCardPreview() {
    MoeListTheme {
        Surface {
            UpdateCard(
                release = AppRelease(
                    version = "3.6.0",
                    pageUrl = "",
                    notes = "",
                    publishedAt = "2026-12-26T09:00:00Z",
                    apkName = "yumelist-v3.6.0-arm64-v8a-release.apk",
                    apkSize = 5_100_000,
                ),
                onDownload = {},
            )
        }
    }
}
