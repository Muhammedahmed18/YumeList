package com.axiel7.moelist.ui.editmedia.composables

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DatePickerState
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.axiel7.moelist.R
import com.axiel7.moelist.ui.theme.MinTouchTarget
import com.axiel7.moelist.ui.theme.ShapeExtraLargeIncreased
import com.axiel7.moelist.ui.theme.Spacing4
import com.axiel7.moelist.ui.theme.Spacing8

/**
 * Date picker dialog for the edit sheet.
 *
 * @param onClear when set (the date already has a value), a "Clear" button is shown next to
 * Cancel. It replaces the small ✕ that used to sit inside the date chip.
 */
@Composable
fun EditMediaDatePicker(
    datePickerState: DatePickerState,
    onDateSelected: (Long) -> Unit,
    onDismiss: () -> Unit,
    onClear: (() -> Unit)? = null,
) {
    val dateConfirmEnabled by remember {
        derivedStateOf { datePickerState.selectedDateMillis != null }
    }

    DatePickerDialog(
        onDismissRequest = onDismiss,
        shape = ShapeExtraLargeIncreased,
        confirmButton = {
            Button(
                onClick = {
                    datePickerState.selectedDateMillis?.let(onDateSelected)
                },
                enabled = dateConfirmEnabled,
                shapes = ButtonDefaults.shapes(),
                modifier = Modifier
                    .padding(end = Spacing8, bottom = Spacing8)
                    .heightIn(min = MinTouchTarget),
            ) {
                Text(text = stringResource(R.string.ok))
            }
        },
        dismissButton = {
            // Wraps when a large font leaves too little width
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(Spacing4),
                modifier = Modifier.padding(bottom = Spacing8),
            ) {
                if (onClear != null) {
                    TextButton(
                        onClick = onClear,
                        shapes = ButtonDefaults.shapes(),
                        colors = ButtonDefaults.textButtonColors(
                            contentColor = MaterialTheme.colorScheme.error
                        ),
                        modifier = Modifier.heightIn(min = MinTouchTarget),
                    ) {
                        Text(text = stringResource(R.string.clear))
                    }
                }
                FilledTonalButton(
                    onClick = onDismiss,
                    shapes = ButtonDefaults.shapes(),
                    modifier = Modifier.heightIn(min = MinTouchTarget),
                ) {
                    Text(text = stringResource(R.string.cancel))
                }
            }
        }
    ) {
        DatePicker(
            state = datePickerState,
            // The whole month doesn't fit in landscape
            modifier = Modifier.verticalScroll(rememberScrollState()),
        )
    }
}
