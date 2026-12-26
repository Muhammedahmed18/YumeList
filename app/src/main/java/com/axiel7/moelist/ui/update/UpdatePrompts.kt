package com.axiel7.moelist.ui.update

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.LifecycleStartEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.axiel7.moelist.R
import com.axiel7.moelist.ui.composables.LargeActionButton
import com.axiel7.moelist.ui.composables.SheetHeader
import com.axiel7.moelist.ui.composables.preferences.SettingsIcon
import com.axiel7.moelist.ui.main.MainViewModel
import com.axiel7.moelist.ui.theme.SheetPadding
import com.axiel7.moelist.ui.theme.Spacing16
import com.axiel7.moelist.ui.theme.Spacing2
import com.axiel7.moelist.ui.theme.Spacing20
import kotlinx.coroutines.launch

/**
 * Looks for an update each time the app comes to the front (at most once a day), and shows:
 *
 * - the What's new sheet, on the first launch after an update
 * - the update dialog, once for each new version
 *
 * Both wait for [canShow], and for any other dialog or sheet to close.
 */
@Composable
fun UpdatePrompts(
    viewModel: MainViewModel,
    canShow: Boolean,
    onViewUpdate: () -> Unit,
) {
    LifecycleStartEffect(viewModel) {
        viewModel.checkForUpdate()
        onStopOrDispose {}
    }

    val whatsNew by viewModel.whatsNew.collectAsStateWithLifecycle()
    val update by viewModel.updateToAnnounce.collectAsStateWithLifecycle()
    var showWhatsNew by rememberSaveable { mutableStateOf(false) }
    // The version in the dialog that is open
    var announcing by rememberSaveable { mutableStateOf<String?>(null) }

    // A dialog or sheet is a window of its own, so this one has no focus while another is open.
    // That includes the two below, so their state is only ever set here, not cleared
    val isReady = canShow && LocalWindowInfo.current.isWindowFocused
    LaunchedEffect(isReady, whatsNew, update) {
        if (!isReady) return@LaunchedEffect
        if (whatsNew != null) showWhatsNew = true
        else announcing = update?.version
    }

    whatsNew?.takeIf { showWhatsNew }?.let {
        WhatsNewSheet(
            whatsNew = it,
            onDismiss = {
                showWhatsNew = false
                viewModel.onWhatsNewSeen()
            },
        )
    }
    update?.version?.takeIf { it == announcing }?.let { version ->
        UpdateDialog(
            version = version,
            onViewUpdate = {
                viewModel.onUpdateAnnounced(version)
                onViewUpdate()
            },
            onDismiss = { viewModel.onUpdateAnnounced(version) },
        )
    }
}

@Composable
private fun UpdateDialog(
    version: String,
    onViewUpdate: () -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(painter = painterResource(R.drawable.ic_system_update), contentDescription = null)
        },
        title = { Text(text = stringResource(R.string.update_available)) },
        text = { Text(text = stringResource(R.string.update_available_desc, version)) },
        confirmButton = {
            Button(onClick = onViewUpdate, shapes = ButtonDefaults.shapes()) {
                Text(text = stringResource(R.string.update_view))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, shapes = ButtonDefaults.shapes()) {
                Text(text = stringResource(R.string.update_later))
            }
        },
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun WhatsNewSheet(
    whatsNew: WhatsNew,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberBottomSheetState(
        initialValue = SheetValue.Hidden,
        enabledValues = remember { setOf(SheetValue.Hidden, SheetValue.Expanded) },
    )
    val scope = rememberCoroutineScope()

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = SheetPadding, end = SheetPadding, bottom = Spacing16),
        ) {
            SheetHeader(
                title = stringResource(R.string.whats_new),
                subtitle = stringResource(R.string.app_version_name, whatsNew.version),
                style = MaterialTheme.typography.headlineSmallEmphasized,
            )
            // Only the changes scroll, so the button always stays in view
            Column(
                modifier = Modifier
                    .weight(1f, fill = false)
                    .verticalScroll(rememberScrollState())
                    .padding(vertical = Spacing16),
                verticalArrangement = Arrangement.spacedBy(Spacing20),
            ) {
                if (whatsNew.highlights.isEmpty()) {
                    ReleaseNotesText(notes = whatsNew.notes)
                } else {
                    whatsNew.highlights.forEach { HighlightRow(it) }
                }
            }
            LargeActionButton(
                text = stringResource(R.string.whats_new_done),
                onClick = {
                    scope.launch { sheetState.hide() }.invokeOnCompletion { onDismiss() }
                },
            )
        }
    }
}

@Composable
private fun HighlightRow(highlight: WhatsNewHighlight) {
    Row(horizontalArrangement = Arrangement.spacedBy(Spacing16)) {
        SettingsIcon(painter = rememberVectorPainter(highlight.icon))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = stringResource(highlight.title),
                style = MaterialTheme.typography.titleMediumEmphasized,
            )
            Text(
                text = stringResource(highlight.description),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = Spacing2),
            )
        }
    }
}
