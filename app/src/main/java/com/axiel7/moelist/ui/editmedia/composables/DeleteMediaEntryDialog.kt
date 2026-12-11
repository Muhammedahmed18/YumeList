package com.axiel7.moelist.ui.editmedia.composables

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import com.axiel7.moelist.R
import com.axiel7.moelist.ui.composables.ConfirmationDialog
import com.axiel7.moelist.ui.icons.Icons
import com.axiel7.moelist.ui.icons.rounded.Delete

/**
 * Confirmation before removing an entry from the list. The entry's title is shown so it's
 * clear what will be removed.
 *
 * @param mediaTitle shown above the confirmation text when known
 */
@Composable
fun DeleteMediaEntryDialog(
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    mediaTitle: String? = null,
    confirmEnabled: Boolean = true,
) {
    ConfirmationDialog(
        icon = rememberVectorPainter(Icons.Rounded.Delete),
        title = mediaTitle ?: stringResource(R.string.delete),
        message = stringResource(R.string.delete_confirmation),
        confirmLabel = stringResource(R.string.delete),
        onConfirm = onConfirm,
        onDismiss = onDismiss,
        textAlign = TextAlign.Center,
        titleMaxLines = 2,
        confirmEnabled = confirmEnabled,
    )
}
