package com.axiel7.moelist.ui.composables

import android.content.res.Configuration.UI_MODE_NIGHT_YES
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.graphics.shapes.RoundedPolygon
import com.axiel7.moelist.R
import com.axiel7.moelist.ui.theme.ButtonHeightMedium
import com.axiel7.moelist.ui.theme.MoeListTheme
import com.axiel7.moelist.ui.theme.Spacing12
import com.axiel7.moelist.ui.theme.Spacing8

private val DialogIconSize = 72.dp

/** Font scale above which the two buttons no longer fit side by side. */
private const val STACKED_BUTTONS_FONT_SCALE = 1.3f

/** Window height below which the icon gives its space to the content (phones in landscape). */
private val IconMinWindowHeight = 480.dp

/**
 * The app's dialog: an icon on an M3 Expressive shape, a centred title and [content], and two
 * equally wide buttons. The content scrolls when a large font or landscape leaves too little room.
 *
 * @param icon decorative, the title already says what it's about; null = no icon
 * @param isDestructive draws the icon and the confirm button in the error colours
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun AppDialog(
    title: String,
    confirmLabel: String,
    onConfirm: () -> Unit,
    dismissLabel: String,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    icon: Painter? = null,
    iconShape: RoundedPolygon = MaterialShapes.Cookie9Sided,
    iconContainerColor: Color = MaterialTheme.colorScheme.primaryContainer,
    iconContentColor: Color = MaterialTheme.colorScheme.onPrimaryContainer,
    isDestructive: Boolean = false,
    confirmEnabled: Boolean = true,
    content: @Composable ColumnScope.() -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val hasRoomForIcon = LocalWindowInfo.current.containerDpSize.height >= IconMinWindowHeight

    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = modifier,
        icon = if (icon != null && hasRoomForIcon) {
            {
                ShapedIcon(
                    painter = icon,
                    shape = if (isDestructive) MaterialShapes.SoftBurst else iconShape,
                    size = DialogIconSize,
                    containerColor = if (isDestructive) colors.errorContainer else iconContainerColor,
                    contentColor = if (isDestructive) colors.onErrorContainer else iconContentColor,
                )
            }
        } else null,
        title = {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineMediumEmphasized,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
                content = content,
            )
        },
        // Both buttons go in one slot: the dialog's own row would put them at the end
        confirmButton = {
            DialogButtons(
                confirmLabel = confirmLabel,
                onConfirm = onConfirm,
                confirmEnabled = confirmEnabled,
                dismissLabel = dismissLabel,
                onDismiss = onDismiss,
                isDestructive = isDestructive,
            )
        },
    )
}

/** Dismiss and confirm side by side, or one above the other with large fonts. */
@Composable
private fun DialogButtons(
    confirmLabel: String,
    onConfirm: () -> Unit,
    confirmEnabled: Boolean,
    dismissLabel: String,
    onDismiss: () -> Unit,
    isDestructive: Boolean,
) {
    val colors = MaterialTheme.colorScheme
    val confirm: @Composable (Modifier) -> Unit = { modifier ->
        Button(
            onClick = onConfirm,
            enabled = confirmEnabled,
            shapes = ButtonDefaults.shapes(),
            colors = if (isDestructive) {
                ButtonDefaults.buttonColors(
                    containerColor = colors.error,
                    contentColor = colors.onError,
                )
            } else ButtonDefaults.buttonColors(),
            contentPadding = PaddingValues(horizontal = Spacing12, vertical = Spacing8),
            modifier = modifier.heightIn(min = ButtonHeightMedium),
        ) {
            DialogButtonLabel(confirmLabel)
        }
    }
    val dismiss: @Composable (Modifier) -> Unit = { modifier ->
        FilledTonalButton(
            onClick = onDismiss,
            shapes = ButtonDefaults.shapes(),
            colors = ButtonDefaults.filledTonalButtonColors(
                containerColor = colors.surfaceContainerHighest,
                contentColor = colors.onSurface,
            ),
            contentPadding = PaddingValues(horizontal = Spacing12, vertical = Spacing8),
            modifier = modifier.heightIn(min = ButtonHeightMedium),
        ) {
            DialogButtonLabel(dismissLabel)
        }
    }

    if (LocalDensity.current.fontScale > STACKED_BUTTONS_FONT_SCALE) {
        Column(verticalArrangement = Arrangement.spacedBy(Spacing8)) {
            confirm(Modifier.fillMaxWidth())
            dismiss(Modifier.fillMaxWidth())
        }
    } else {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                // As tall as the tallest, so they stay level when a long label wraps
                .height(IntrinsicSize.Min),
            horizontalArrangement = Arrangement.spacedBy(Spacing8),
        ) {
            dismiss(
                Modifier
                    .weight(1f)
                    .fillMaxHeight()
            )
            confirm(
                Modifier
                    .weight(1f)
                    .fillMaxHeight()
            )
        }
    }
}

@Composable
private fun DialogButtonLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleSmallEmphasized,
        textAlign = TextAlign.Center,
    )
}

/** The usual content of an [AppDialog]: one centred paragraph. */
@Composable
fun AppDialogMessage(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodyLarge,
        textAlign = TextAlign.Center,
    )
}

@Preview(name = "Light")
@Preview(name = "Dark", uiMode = UI_MODE_NIGHT_YES)
@Composable
private fun AppDialogPreview() {
    MoeListTheme {
        AppDialog(
            title = "Update available",
            confirmLabel = "View update",
            onConfirm = {},
            dismissLabel = "Later",
            onDismiss = {},
            icon = painterResource(R.drawable.ic_system_update),
        ) {
            AppDialogMessage("YumeList 3.6.0 is out.")
        }
    }
}
