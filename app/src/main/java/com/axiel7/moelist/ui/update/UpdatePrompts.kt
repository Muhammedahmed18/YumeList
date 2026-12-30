package com.axiel7.moelist.ui.update

import androidx.compose.foundation.layout.size
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedListItem
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleStartEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.axiel7.moelist.R
import com.axiel7.moelist.ui.composables.AppBottomSheet
import com.axiel7.moelist.ui.composables.LargeActionButton
import com.axiel7.moelist.ui.composables.SheetGroup
import com.axiel7.moelist.ui.composables.preferences.SettingsIcon
import com.axiel7.moelist.ui.composables.rememberAppSheetState
import com.axiel7.moelist.ui.composables.sheetRowColors
import com.axiel7.moelist.ui.main.MainViewModel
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
    val sheetState = rememberAppSheetState()
    val scope = rememberCoroutineScope()

    AppBottomSheet(
        onDismiss = onDismiss,
        sheetState = sheetState,
        title = stringResource(R.string.whats_new),
        subtitle = stringResource(R.string.app_version_name, whatsNew.version),
        bottomBar = {
            LargeActionButton(
                text = stringResource(R.string.whats_new_done),
                onClick = {
                    scope.launch { sheetState.hide() }.invokeOnCompletion { onDismiss() }
                },
            )
        },
    ) {
        if (whatsNew.highlights.isEmpty()) {
            ReleaseNotesText(notes = whatsNew.notes)
        } else {
            SheetGroup {
                whatsNew.highlights.forEachIndexed { index, highlight ->
                    HighlightRow(
                        highlight = highlight,
                        index = index,
                        count = whatsNew.highlights.size,
                    )
                }
            }
        }
    }
}

private val HighlightIconSize = 48.dp

/** Shapes behind the highlight icons, in turn. */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
private val HighlightShapes = listOf(
    MaterialShapes.Cookie9Sided,
    MaterialShapes.Cookie4Sided,
    MaterialShapes.Clover4Leaf,
    MaterialShapes.Sunny,
)

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun HighlightRow(
    highlight: WhatsNewHighlight,
    index: Int,
    count: Int,
) {
    SegmentedListItem(
        shapes = ListItemDefaults.segmentedShapes(index = index, count = count),
        colors = sheetRowColors(),
        verticalAlignment = Alignment.CenterVertically,
        leadingContent = {
            SettingsIcon(
                painter = rememberVectorPainter(highlight.icon),
                shape = HighlightShapes[index % HighlightShapes.size].toShape(),
                modifier = Modifier.size(HighlightIconSize),
            )
        },
        supportingContent = { Text(text = stringResource(highlight.description)) },
    ) {
        Text(
            text = stringResource(highlight.title),
            style = MaterialTheme.typography.titleMediumEmphasized,
        )
    }
}
