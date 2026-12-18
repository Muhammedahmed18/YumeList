package com.axiel7.moelist.ui.more.notifications

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.compose.dropUnlessResumed
import com.axiel7.moelist.R
import com.axiel7.moelist.data.model.media.MediaType
import com.axiel7.moelist.ui.base.navigation.NavActionManager
import com.axiel7.moelist.ui.composables.ConfirmationDialog
import com.axiel7.moelist.ui.composables.EmptyState
import com.axiel7.moelist.ui.composables.preferences.SettingsNavItem
import com.axiel7.moelist.ui.composables.preferences.SettingsScaffold
import com.axiel7.moelist.ui.composables.preferences.SettingsSection
import com.axiel7.moelist.ui.icons.Icons
import com.axiel7.moelist.ui.icons.rounded.NotificationsOff
import com.axiel7.moelist.ui.theme.Spacing48
import com.axiel7.moelist.ui.theme.MoeListTheme
import com.axiel7.moelist.worker.SavedReminder
import org.koin.androidx.compose.koinViewModel

@Composable
fun NotificationsView(
    navActionManager: NavActionManager
) {
    val viewModel: NotificationsViewModel = koinViewModel()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    NotificationsViewContent(
        uiState = uiState,
        event = viewModel,
        navActionManager = navActionManager,
    )
}

/**
 * Scheduled airing notifications, in the same grouped style as Settings.
 * "Delete all" is a top-bar action (only while there is something to delete) and asks first,
 * because it can't be undone.
 */
@Composable
private fun NotificationsViewContent(
    uiState: NotificationsUiState,
    event: NotificationsEvent?,
    navActionManager: NavActionManager,
) {
    val keys = uiState.notifications?.asMap()?.keys?.toList().orEmpty()
    var showDeleteAllDialog by rememberSaveable { mutableStateOf(false) }

    if (showDeleteAllDialog) {
        DeleteAllNotificationsDialog(
            onConfirm = {
                showDeleteAllDialog = false
                event?.removeAllNotifications()
            },
            onDismiss = { showDeleteAllDialog = false },
        )
    }

    SettingsScaffold(
        title = stringResource(R.string.notifications),
        onBack = navActionManager::goBack,
        actions = {
            if (keys.isNotEmpty()) {
                IconButton(onClick = { showDeleteAllDialog = true }, shapes = IconButtonDefaults.shapes(),) {
                    Icon(
                        painter = painterResource(R.drawable.round_delete_sweep_24),
                        contentDescription = stringResource(R.string.delete_all)
                    )
                }
            }
        },
    ) {
        if (keys.isEmpty()) {
            EmptyState(
                icon = Icons.Rounded.NotificationsOff,
                title = stringResource(R.string.empty_notifications_title),
                description = stringResource(R.string.empty_notifications_desc),
                actionLabel = stringResource(R.string.calendar),
                onAction = dropUnlessResumed { navActionManager.toCalendar() },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = Spacing48),
            )
        } else {
            SettingsSection {
                keys.forEach { key ->
                    val animeId = SavedReminder.animeIdOf(key.name)
                    item {
                        SettingsNavItem(
                            title = (uiState.notifications?.get(key) as? String).orEmpty(),
                            onClick = dropUnlessResumed {
                                animeId?.let { id ->
                                    navActionManager.toMediaDetails(
                                        mediaType = MediaType.ANIME,
                                        id = id
                                    )
                                }
                            },
                            trailingContent = {
                                IconButton(
                                    onClick = {
                                        animeId?.let { event?.removeNotification(it) }
                                    },
                                    shapes = IconButtonDefaults.shapes(),
                                ) {
                                    Icon(
                                        painter = painterResource(R.drawable.delete_outline_24),
                                        contentDescription = stringResource(R.string.delete)
                                    )
                                }
                            },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DeleteAllNotificationsDialog(
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    ConfirmationDialog(
        icon = painterResource(R.drawable.round_delete_sweep_24),
        title = stringResource(R.string.delete_all_notifications_title),
        message = stringResource(R.string.delete_all_notifications_desc),
        confirmLabel = stringResource(R.string.delete_all),
        onConfirm = onConfirm,
        onDismiss = onDismiss,
    )
}

@Preview
@Composable
fun NotificationsPreview() {
    MoeListTheme {
        Surface {
            NotificationsViewContent(
                uiState = NotificationsUiState(),
                event = null,
                navActionManager = NavActionManager.rememberNavActionManager()
            )
        }
    }
}