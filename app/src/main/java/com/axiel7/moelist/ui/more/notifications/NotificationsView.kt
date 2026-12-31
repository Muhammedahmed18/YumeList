package com.axiel7.moelist.ui.more.notifications

import android.text.format.DateUtils
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.Text
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.material3.toShape
import androidx.compose.runtime.key
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.axiel7.moelist.ui.composables.LocalSnackbarHostState
import com.axiel7.moelist.ui.composables.SnackbarType
import com.axiel7.moelist.ui.composables.largeSegmentedShapes
import com.axiel7.moelist.ui.composables.preferences.LocalSettingsItemPosition
import com.axiel7.moelist.ui.composables.showAppSnackbar
import com.axiel7.moelist.ui.icons.rounded.Notifications
import com.axiel7.moelist.ui.theme.IconSizeMedium
import com.axiel7.moelist.ui.theme.Spacing16
import com.axiel7.moelist.ui.theme.Spacing24
import com.axiel7.moelist.ui.composables.revealOnEnter
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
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
import com.axiel7.moelist.ui.theme.Spacing8
import com.axiel7.moelist.worker.SavedReminder
import kotlinx.coroutines.launch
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
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun NotificationsViewContent(
    uiState: NotificationsUiState,
    event: NotificationsEvent?,
    navActionManager: NavActionManager,
) {
    val keys = uiState.notifications?.asMap()?.keys?.toList().orEmpty()
    val snackbarHostState = LocalSnackbarHostState.current
    val scope = rememberCoroutineScope()
    val deletedText = stringResource(R.string.reminder_deleted)
    val undoText = stringResource(R.string.undo)
    fun deleteReminder(animeId: Int) {
        // Deleting covers every reminder of the anime, so Undo brings all of them back
        val deleted = keys
            .mapNotNull { SavedReminder.of(it.name, uiState.notifications?.get(it) as? String) }
            .filter { it.animeId == animeId }
        event?.removeNotification(animeId)
        scope.launch {
            val action = snackbarHostState.showAppSnackbar(
                message = deletedText,
                type = SnackbarType.INFO,
                highlight = deleted.firstOrNull()?.title,
                actionLabel = undoText,
            )
            if (action == SnackbarResult.ActionPerformed) event?.undoRemoveNotification(deleted)
        }
    }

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
                FilledTonalButton(
                    onClick = { showDeleteAllDialog = true },
                    shapes = ButtonDefaults.shapes(),
                    contentPadding = PaddingValues(horizontal = Spacing16),
                    modifier = Modifier.padding(end = Spacing8),
                ) {
                    Icon(
                        painter = painterResource(R.drawable.round_delete_sweep_24),
                        contentDescription = null,
                        modifier = Modifier.size(IconSizeMedium),
                    )
                    Spacer(modifier = Modifier.width(Spacing8))
                    Text(text = stringResource(R.string.delete_all), maxLines = 1)
                }
            }
        },
    ) {
        // Wait for the saved reminders, so "no notifications" doesn't flash first
        if (uiState.notifications == null) {
            val loadingLabel = stringResource(R.string.loading)
            LoadingIndicator(
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .padding(top = Spacing48)
                    .semantics { contentDescription = loadingLabel },
            )
        } else if (keys.isEmpty()) {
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
            SettingsSection(modifier = Modifier.revealOnEnter(0)) {
                keys.forEach { key ->
                    val animeId = SavedReminder.animeIdOf(key.name)
                    item {
                        // Keyed, so a swiped-away state never carries over to the next reminder
                        key(key.name) {
                            ReminderItem(
                                title = (uiState.notifications[key] as? String).orEmpty(),
                                subtitle = uiState.nextTimes[key.name]?.let {
                                    stringResource(R.string.next_reminder, it.toReminderTime())
                                },
                                canDelete = animeId != null,
                                onClick = dropUnlessResumed {
                                    animeId?.let { id ->
                                        navActionManager.toMediaDetails(
                                            mediaType = MediaType.ANIME,
                                            id = id
                                        )
                                    }
                                },
                                onDelete = { animeId?.let { deleteReminder(it) } },
                            )
                        }
                    }
                }
            }
        }
    }
}

/** Shapes behind the bells, in turn. */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
private val ReminderShapes = listOf(
    MaterialShapes.Cookie9Sided,
    MaterialShapes.Clover4Leaf,
    MaterialShapes.Sunny,
    MaterialShapes.Cookie4Sided,
)

/** A scheduled reminder: swipe it towards the start, or use its button, to delete it. */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun ReminderItem(
    title: String,
    // When it goes off next, if that's known
    subtitle: String?,
    canDelete: Boolean,
    onClick: () -> Unit,
    onDelete: () -> Unit,
) {
    val position = LocalSettingsItemPosition.current
    val shape = largeSegmentedShapes(position.index, position.count).shape

    SwipeToDismissBox(
        state = rememberSwipeToDismissBoxState(),
        enableDismissFromStartToEnd = false,
        gesturesEnabled = canDelete,
        onDismiss = { onDelete() },
        backgroundContent = {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(shape)
                    .background(MaterialTheme.colorScheme.errorContainer)
                    .padding(end = Spacing24),
                contentAlignment = Alignment.CenterEnd,
            ) {
                // Decorative: the row's delete button says what this does
                Icon(
                    painter = painterResource(R.drawable.delete_outline_24),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onErrorContainer,
                )
            }
        },
    ) {
        SettingsNavItem(
            title = title,
            subtitle = subtitle,
            icon = Icons.Rounded.Notifications,
            iconShape = ReminderShapes[position.index % ReminderShapes.size].toShape(),
            onClick = onClick,
            trailingContent = {
                FilledTonalIconButton(
                    onClick = onDelete,
                    shapes = IconButtonDefaults.shapes(),
                    colors = IconButtonDefaults.filledTonalIconButtonColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                        contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    ),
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

/** Weekday, date and time, in the phone's language and 12/24-hour setting. */
@Composable
private fun Long.toReminderTime(): String = DateUtils.formatDateTime(
    LocalContext.current,
    this,
    DateUtils.FORMAT_SHOW_WEEKDAY or DateUtils.FORMAT_SHOW_DATE or
            DateUtils.FORMAT_SHOW_TIME or DateUtils.FORMAT_ABBREV_ALL,
)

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