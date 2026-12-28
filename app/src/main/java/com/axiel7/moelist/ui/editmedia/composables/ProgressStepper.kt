package com.axiel7.moelist.ui.editmedia.composables

import androidx.annotation.PluralsRes
import androidx.annotation.StringRes
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.IconButtonShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import com.axiel7.moelist.R
import com.axiel7.moelist.ui.composables.RollingNumberText
import com.axiel7.moelist.ui.icons.Icons
import com.axiel7.moelist.ui.icons.rounded.Add
import com.axiel7.moelist.ui.icons.rounded.Edit
import com.axiel7.moelist.ui.icons.rounded.Remove
import com.axiel7.moelist.ui.theme.IconSizeInline
import com.axiel7.moelist.ui.theme.MinTouchTarget
import com.axiel7.moelist.ui.theme.Spacing4
import com.axiel7.moelist.ui.theme.Spacing8
import com.axiel7.moelist.ui.theme.tabular
import com.axiel7.moelist.ui.userlist.composables.ListProgressBar
import com.axiel7.moelist.utils.NumExtensions.toStringPositiveValueOrUnknown

/** What a progress stepper counts, with the texts that go with it. */
internal enum class ProgressUnit(
    @field:StringRes val titleRes: Int,
    @field:StringRes val addRes: Int,
    @field:StringRes val removeRes: Int,
    @field:StringRes val descriptionRes: Int,
    @field:PluralsRes val countRes: Int,
    /** False for a plain count, which never has a total to show. */
    val hasTotal: Boolean = true,
) {
    EPISODES(
        R.string.episodes, R.string.add_one_episode, R.string.remove_one_episode,
        R.string.progress_episodes_description, R.plurals.num_episodes,
    ),
    CHAPTERS(
        R.string.chapters, R.string.add_one_chapter, R.string.remove_one_chapter,
        R.string.progress_chapters_description, R.plurals.num_chapters,
    ),
    VOLUMES(
        R.string.volumes, R.string.add_one_volume, R.string.remove_one_volume,
        R.string.progress_volumes_description, R.plurals.num_volumes,
    ),
    REWATCHES(
        R.string.times_rewatched, R.string.add_one_rewatch, R.string.remove_one_rewatch,
        R.string.progress_unknown_total_description, R.plurals.num_times, hasTotal = false,
    ),
    REREADS(
        R.string.times_reread, R.string.add_one_reread, R.string.remove_one_reread,
        R.string.progress_unknown_total_description, R.plurals.num_times, hasTotal = false,
    ),
}

/**
 * One counter: name and "current / total" on the left, − and + on the right, and a wavy bar
 * underneath when the total is known. Tapping the number lets it be typed, for long series.
 *
 * @param enabled false while the entry is loading or being saved
 * @param isLocked the count can't be edited at all (an anime that hasn't aired)
 */
@Composable
internal fun ProgressStepper(
    unit: ProgressUnit,
    current: Int,
    total: Int?,
    onChange: (Int) -> Unit,
    enabled: Boolean = true,
    isLocked: Boolean = false,
) {
    val canEdit = enabled && !isLocked
    val haptic = LocalHapticFeedback.current
    val knownTotal = total?.takeIf { it > 0 }
    val title = stringResource(unit.titleRes)
    // One sentence for screen readers instead of the separate rolling digits
    val description = title + ": " + if (knownTotal != null) {
        stringResource(unit.descriptionRes, current, knownTotal)
    } else if (!unit.hasTotal) {
        pluralStringResource(unit.countRes, current, current)
    } else {
        stringResource(
            R.string.progress_unknown_total_description,
            pluralStringResource(unit.countRes, current, current),
        )
    }

    fun change(value: Int) {
        haptic.performHapticFeedback(HapticFeedbackType.SegmentTick)
        onChange(value)
    }

    var showInput by rememberSaveable { mutableStateOf(false) }
    if (showInput && canEdit) {
        ProgressInputDialog(
            initialValue = current,
            total = total,
            onConfirm = { value ->
                showInput = false
                if (value != current) change(value)
            },
            onDismiss = { showInput = false },
        )
    }

    Column(verticalArrangement = Arrangement.spacedBy(Spacing4)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(Spacing8),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(modifier = Modifier.weight(1f)) {
                Column(
                    modifier = Modifier
                        .clip(MaterialTheme.shapes.medium)
                        .clickable(
                            enabled = canEdit,
                            onClickLabel = stringResource(R.string.edit_progress_count),
                            role = Role.Button,
                            onClick = { showInput = true }
                        )
                        .heightIn(min = MinTouchTarget)
                        .padding(horizontal = Spacing4)
                        .clearAndSetSemantics { contentDescription = description }
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(Spacing4)
                    ) {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        // Shows that the number can be typed
                        if (!isLocked) {
                            Icon(
                                imageVector = Icons.Rounded.Edit,
                                contentDescription = null,
                                modifier = Modifier.size(IconSizeInline),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        RollingNumberText(
                            targetValue = current,
                            style = MaterialTheme.typography.titleLargeEmphasized,
                            color = MaterialTheme.colorScheme.primary
                        )
                        if (unit.hasTotal) {
                            Text(
                                text = " / ${total.toStringPositiveValueOrUnknown()}",
                                style = MaterialTheme.typography.labelLarge.tabular(),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                            )
                        }
                    }
                }
            }

            FilledTonalIconButton(
                onClick = { change(current - 1) },
                enabled = canEdit && current > 0,
                shapes = IconButtonShapes(
                    shape = IconButtonDefaults.mediumRoundShape,
                    pressedShape = IconButtonDefaults.mediumPressedShape,
                ),
                modifier = Modifier.size(MinTouchTarget)
            ) {
                Icon(Icons.Rounded.Remove, contentDescription = stringResource(unit.removeRes))
            }

            FilledIconButton(
                onClick = { change(current + 1) },
                enabled = canEdit && (knownTotal == null || current < knownTotal),
                shapes = IconButtonShapes(
                    shape = IconButtonDefaults.mediumRoundShape,
                    pressedShape = IconButtonDefaults.mediumPressedShape,
                ),
                modifier = Modifier.size(MinTouchTarget)
            ) {
                Icon(Icons.Rounded.Add, contentDescription = stringResource(unit.addRes))
            }
        }

        if (knownTotal != null) {
            ListProgressBar(progress = current / knownTotal.toFloat())
        }
    }
}

/**
 * Number entry for the progress stepper. Digits only; the value is kept between 0 and the
 * total (when the total is known). The field opens focused with the current value selected,
 * so typing replaces it straight away.
 */
@Composable
private fun ProgressInputDialog(
    initialValue: Int,
    total: Int?,
    onConfirm: (Int) -> Unit,
    onDismiss: () -> Unit,
) {
    val initialText = initialValue.toString()
    var text by rememberSaveable(stateSaver = TextFieldValue.Saver) {
        mutableStateOf(TextFieldValue(initialText, selection = TextRange(0, initialText.length)))
    }
    val max = total?.takeIf { it > 0 }
    val parsed = text.text.toIntOrNull()
    val isValid = parsed != null && parsed >= 0 && (max == null || parsed <= max)
    val focusRequester = remember { FocusRequester() }

    fun confirm() {
        if (parsed != null && isValid) onConfirm(parsed)
    }

    LaunchedEffect(Unit) { focusRequester.requestFocus() }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = stringResource(R.string.edit_progress_count)) },
        text = {
            OutlinedTextField(
                value = text,
                onValueChange = { new ->
                    // Digits only, at most 5 (no series runs past 99,999)
                    if (new.text.length <= 5 && new.text.all { it.isDigit() }) text = new
                },
                singleLine = true,
                shape = OutlinedTextFieldDefaults.roundedShape,
                isError = !isValid,
                supportingText = if (isValid) null else {
                    {
                        Text(
                            text = if (parsed != null && max != null) {
                                stringResource(R.string.number_range_error, max)
                            } else {
                                stringResource(R.string.number_empty_error)
                            }
                        )
                    }
                },
                suffix = max?.let { { Text(text = "/ $it") } },
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Number,
                    imeAction = ImeAction.Done
                ),
                keyboardActions = KeyboardActions(onDone = { confirm() }),
                modifier = Modifier
                    .fillMaxWidth()
                    .focusRequester(focusRequester)
            )
        },
        confirmButton = {
            TextButton(
                onClick = { confirm() },
                enabled = isValid,
                shapes = ButtonDefaults.shapes(),
            ) {
                Text(text = stringResource(R.string.apply))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, shapes = ButtonDefaults.shapes()) {
                Text(text = stringResource(R.string.cancel))
            }
        },
    )
}
