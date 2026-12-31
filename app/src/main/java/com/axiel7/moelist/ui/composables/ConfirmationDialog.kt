package com.axiel7.moelist.ui.composables

import android.content.res.Configuration.UI_MODE_NIGHT_YES
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.axiel7.moelist.R
import com.axiel7.moelist.ui.theme.MoeListTheme

/**
 * Asks before a destructive action: an error-colored icon, a filled error-colored button that
 * names the action (not a neutral "OK") and a plain cancel button.
 *
 * @param icon decorative, the title and button already say what happens
 * @param confirmLabel the action's name, such as "Delete" or "Logout"
 * @param dismissLabel the cancel button's text; name what the user keeps doing if "Cancel" is vague
 */
@Composable
fun ConfirmationDialog(
    icon: Painter,
    title: String,
    message: String,
    confirmLabel: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    dismissLabel: String = stringResource(R.string.cancel),
    confirmEnabled: Boolean = true,
) {
    AppDialog(
        title = title,
        confirmLabel = confirmLabel,
        onConfirm = onConfirm,
        dismissLabel = dismissLabel,
        onDismiss = onDismiss,
        icon = icon,
        isDestructive = true,
        confirmEnabled = confirmEnabled,
    ) {
        AppDialogMessage(message)
    }
}

@Preview(name = "Light")
@Preview(name = "Dark", uiMode = UI_MODE_NIGHT_YES)
@Composable
private fun ConfirmationDialogPreview() {
    MoeListTheme {
        ConfirmationDialog(
            icon = painterResource(R.drawable.delete_outline_24),
            title = "Delete",
            message = "This can't be undone.",
            confirmLabel = "Delete",
            onConfirm = {},
            onDismiss = {},
        )
    }
}
