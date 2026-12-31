package com.axiel7.moelist.ui.update

import android.content.ActivityNotFoundException
import android.content.res.Configuration.UI_MODE_NIGHT_YES
import android.text.format.Formatter
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.axiel7.moelist.BuildConfig
import com.axiel7.moelist.R
import com.axiel7.moelist.data.model.AppRelease
import com.axiel7.moelist.ui.base.navigation.NavActionManager
import com.axiel7.moelist.ui.composables.ErrorState
import com.axiel7.moelist.ui.composables.HeroCard
import com.axiel7.moelist.ui.composables.LargeActionButton
import com.axiel7.moelist.ui.composables.LoadingState
import com.axiel7.moelist.ui.composables.LocalSnackbarHostState
import com.axiel7.moelist.ui.composables.SnackbarType
import com.axiel7.moelist.ui.composables.preferences.SettingsScaffold
import com.axiel7.moelist.ui.composables.preferences.SettingsSectionHeader
import com.axiel7.moelist.ui.composables.showAppSnackbar
import com.axiel7.moelist.ui.theme.ButtonHeightMedium
import com.axiel7.moelist.ui.theme.MoeListTheme
import com.axiel7.moelist.ui.theme.ShapeCardLarge
import com.axiel7.moelist.ui.theme.Spacing12
import com.axiel7.moelist.ui.theme.Spacing20
import com.axiel7.moelist.ui.theme.Spacing24
import com.axiel7.moelist.ui.theme.Spacing48
import com.axiel7.moelist.utils.ContextExtensions.openAction
import com.axiel7.moelist.utils.parseReleaseNotes
import kotlinx.coroutines.launch
import org.koin.androidx.compose.koinViewModel
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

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
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = ShapeCardLarge,
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                        ),
                    ) {
                        ReleaseNotesText(
                            notes = notes,
                            modifier = Modifier.padding(Spacing20),
                        )
                    }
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
    HeroCard(
        icon = painterResource(R.drawable.ic_system_update),
        title = stringResource(R.string.app_version_name, release.version),
    ) {
        HeroLine(text = stringResource(R.string.update_installed_version, BuildConfig.VERSION_NAME))
        HeroLine(text = details)
        Spacer(modifier = Modifier.height(Spacing24))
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
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Center,
        )
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun UpToDateCard(onCheckAgain: () -> Unit) {
    HeroCard(
        icon = painterResource(R.drawable.round_check_24),
        title = stringResource(R.string.update_none),
        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        contentColor = MaterialTheme.colorScheme.onSurface,
        iconContainerColor = MaterialTheme.colorScheme.primaryContainer,
        iconContentColor = MaterialTheme.colorScheme.onPrimaryContainer,
    ) {
        HeroLine(text = stringResource(R.string.update_installed_version, BuildConfig.VERSION_NAME))
        Spacer(modifier = Modifier.height(Spacing24))
        FilledTonalButton(
            onClick = onCheckAgain,
            shapes = ButtonDefaults.shapes(),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = ButtonHeightMedium),
        ) {
            Text(
                text = stringResource(R.string.update_check_again),
                style = ButtonDefaults.textStyleFor(ButtonHeightMedium),
            )
        }
    }
}

@Composable
private fun HeroLine(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodyLarge,
        textAlign = TextAlign.Center,
    )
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
