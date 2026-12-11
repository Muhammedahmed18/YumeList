package com.axiel7.moelist.ui.composables

import android.content.res.Configuration.UI_MODE_NIGHT_YES
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import com.axiel7.moelist.R
import com.axiel7.moelist.ui.theme.MoeListTheme

/**
 * Asks before a destructive action: an error-colored icon, a filled error-colored button that
 * names the action (not a neutral "OK") and a plain cancel button.
 *
 * @param icon decorative, the title and button already say what happens
 * @param confirmLabel the action's name, such as "Delete" or "Logout"
 * @param textAlign alignment of the title and message; null keeps the dialog's default
 */
@Composable
fun ConfirmationDialog(
    icon: Painter,
    title: String,
    message: String,
    confirmLabel: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    textAlign: TextAlign? = null,
    titleMaxLines: Int = Int.MAX_VALUE,
    confirmEnabled: Boolean = true,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(
                painter = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.error
            )
        },
        title = {
            Text(
                text = title,
                textAlign = textAlign,
                maxLines = titleMaxLines,
            )
        },
        text = {
            Text(
                text = message,
                textAlign = textAlign,
            )
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                enabled = confirmEnabled,
                shapes = ButtonDefaults.shapes(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.error,
                    contentColor = MaterialTheme.colorScheme.onError
                )
            ) {
                Text(text = confirmLabel)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, shapes = ButtonDefaults.shapes()) {
                Text(text = stringResource(R.string.cancel))
            }
        },
    )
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
