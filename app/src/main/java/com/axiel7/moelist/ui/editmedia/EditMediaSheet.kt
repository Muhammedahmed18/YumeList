package com.axiel7.moelist.ui.editmedia

import androidx.activity.compose.BackHandler
import androidx.annotation.PluralsRes
import androidx.annotation.StringRes
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.isImeVisible
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ButtonGroupDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.IconButtonShapes
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.ModalBottomSheetProperties
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SheetState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.ToggleButton
import androidx.compose.material3.ToggleButtonShapes
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.axiel7.moelist.R
import com.axiel7.moelist.data.model.media.BaseMediaNode
import com.axiel7.moelist.data.model.media.BaseMyListStatus
import com.axiel7.moelist.data.model.media.ListStatus
import com.axiel7.moelist.data.model.media.ListStatus.Companion.listStatusValues
import com.axiel7.moelist.data.model.media.MediaType
import com.axiel7.moelist.ui.composables.RollingNumberText
import com.axiel7.moelist.ui.composables.media.MediaPoster
import com.axiel7.moelist.ui.composables.score.ScoreSlider
import com.axiel7.moelist.ui.editmedia.composables.DeleteMediaEntryDialog
import com.axiel7.moelist.ui.editmedia.composables.EditMediaDatePicker
import com.axiel7.moelist.ui.icons.Icons
import com.axiel7.moelist.ui.icons.rounded.Add
import com.axiel7.moelist.ui.icons.rounded.CalendarToday
import com.axiel7.moelist.ui.icons.rounded.Check
import com.axiel7.moelist.ui.icons.rounded.Delete
import com.axiel7.moelist.ui.icons.rounded.EventAvailable
import com.axiel7.moelist.ui.icons.rounded.Remove
import com.axiel7.moelist.ui.theme.ButtonHeightLarge
import com.axiel7.moelist.ui.theme.IconSizeMedium
import com.axiel7.moelist.ui.theme.IconSizeSmall
import com.axiel7.moelist.ui.theme.MinTouchTarget
import com.axiel7.moelist.ui.theme.SheetPadding
import com.axiel7.moelist.ui.theme.Spacing16
import com.axiel7.moelist.ui.theme.Spacing12
import com.axiel7.moelist.ui.theme.Spacing10
import com.axiel7.moelist.ui.theme.Spacing8
import com.axiel7.moelist.ui.theme.Spacing6
import com.axiel7.moelist.ui.theme.Spacing4
import com.axiel7.moelist.ui.theme.MoeListTheme
import com.axiel7.moelist.ui.theme.Motion
import com.axiel7.moelist.ui.theme.ShapeExtraLarge
import com.axiel7.moelist.ui.theme.ShapeMedium
import com.axiel7.moelist.ui.userlist.composables.ListProgressBar
import com.axiel7.moelist.utils.DateUtils
import com.axiel7.moelist.utils.DateUtils.toEpochMillis
import com.axiel7.moelist.utils.DateUtils.toLocalized
import com.axiel7.moelist.utils.NumExtensions.toStringPositiveValueOrUnknown
import org.koin.androidx.compose.koinViewModel
import org.koin.core.parameter.parametersOf
import java.time.LocalDate

// Poster in the sheet header
private val HeaderPosterWidth = 64.dp
private val HeaderPosterHeight = 90.dp

/** Loading indicator that replaces the save button's content while saving. */
private val SavingIndicatorSize = 32.dp

/** Width of the selected status button, relative to each of the others. */
private const val SelectedStatusWeight = 2.6f

/**
 * Edit / add a list entry.
 *
 * @param bottomPadding kept for API compatibility; the sheet now handles the navigation bar
 * and keyboard insets itself (ModalBottomSheet's window insets), so callers don't need it.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditMediaSheet(
    sheetState: SheetState,
    mediaInfo: BaseMediaNode,
    myListStatus: BaseMyListStatus?,
    @Suppress("UNUSED_PARAMETER") bottomPadding: Dp = 0.dp,
    onEdited: (BaseMyListStatus?, removed: Boolean) -> Unit,
    onDismissed: () -> Unit
) {
    val viewModel: EditMediaViewModel = koinViewModel { parametersOf(mediaInfo.mediaType) }
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    // The ViewModel is shared by every entry opened on this screen, so start from a clean state
    // each time: an entry that isn't in the list yet (myListStatus == null) used to inherit the
    // previous entry's status, score and dates.
    // Keyed on the title only: saving changes myListStatus (and so does undoing a failed save),
    // which must not reset the open sheet
    LaunchedEffect(mediaInfo.id) {
        viewModel.startEditing(mediaInfo, myListStatus)
    }
    LaunchedEffect(mediaInfo.id, myListStatus) {
        if (myListStatus != null) viewModel.onEntryAvailable(mediaInfo.id, myListStatus)
    }

    EditMediaSheetContent(
        uiState = uiState,
        event = viewModel,
        sheetState = sheetState,
        onEdited = onEdited,
        onDismissed = onDismissed,
    )
}

/**
 * M3 Expressive edit sheet. The sheet now sizes to its content (no inner Scaffold forcing it to
 * full height); the cards scroll if the screen is short, and the Delete / Save row stays pinned
 * at the bottom.
 */
@OptIn(
    ExperimentalMaterial3Api::class,
    ExperimentalMaterial3ExpressiveApi::class,
    androidx.compose.foundation.layout.ExperimentalLayoutApi::class
)
@Composable
private fun EditMediaSheetContent(
    uiState: EditMediaUiState,
    event: EditMediaEvent?,
    sheetState: SheetState,
    onEdited: (BaseMyListStatus?, removed: Boolean) -> Unit,
    onDismissed: () -> Unit
) {
    val datePickerState = rememberDatePickerState()
    val isKeyboardVisible = WindowInsets.isImeVisible
    val keyboardController = LocalSoftwareKeyboardController.current

    if (uiState.openStartDatePicker || uiState.openFinishDatePicker) {
        val clearDate: (() -> Unit)? = when {
            uiState.openStartDatePicker && uiState.startDate != null ->
                { { event?.onChangeStartDate(null) } }
            uiState.openFinishDatePicker && uiState.finishDate != null ->
                { { event?.onChangeFinishDate(null) } }
            else -> null
        }
        EditMediaDatePicker(
            datePickerState = datePickerState,
            onDateSelected = {
                if (uiState.openStartDatePicker) {
                    event?.onChangeStartDate(DateUtils.getLocalDateFromMillis(it))
                } else {
                    event?.onChangeFinishDate(DateUtils.getLocalDateFromMillis(it))
                }
            },
            onDismiss = {
                event?.closeDatePickers()
            },
            // Clearing now happens here (the date tiles have no ✕); only offered if a date is set
            onClear = clearDate,
        )
    }

    if (uiState.openDeleteDialog) {
        DeleteMediaEntryDialog(
            mediaTitle = uiState.mediaInfo?.userPreferredTitle(),
            onConfirm = { event?.deleteEntry() },
            onDismiss = { event?.toggleDeleteDialog(false) }
        )
    }

    LaunchedEffect(uiState.updateSuccess) {
        // Asked live: on opening, uiState can still hold the success of the previous title
        if (uiState.updateSuccess == true && event?.consumeSuccess() == true) {
            onEdited(uiState.myListStatus, uiState.removed)
        }
    }

    ModalBottomSheet(
        sheetState = sheetState,
        onDismissRequest = onDismissed,
        // Keep the sheet below the status bar with a *fixed* padding, and give the content only
        // the bottom insets (navigation bar / keyboard).
        // The default top inset is "status bar minus the sheet's current offset", so it grows
        // as the sheet rises. When the content was within a status bar's height of the screen
        // height, the sheet got taller as it rose, its expanded position moved up with it and
        // the opening animation never settled. While a sheet animates, a touch grabs the sheet
        // instead of reaching the content, so every button (status, +/-, slider, Save) stopped
        // responding until the sheet was closed.
        modifier = Modifier.statusBarsPadding(),
        contentWindowInsets = { WindowInsets.safeDrawing.only(WindowInsetsSides.Bottom) },
        properties = ModalBottomSheetProperties(shouldDismissOnBackPress = false),
        shape = BottomSheetDefaults.ExpandedShape,
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        dragHandle = { BottomSheetDefaults.DragHandle() }
    ) {
        BackHandler(enabled = true) {
            if (isKeyboardVisible) keyboardController?.hide()
            else onDismissed()
        }

        // Scrollable cards: take the space they need, scroll only if the screen is too short
        Column(
            modifier = Modifier
                .weight(1f, fill = false)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = SheetPadding),
            verticalArrangement = Arrangement.spacedBy(Spacing8)
        ) {
            SheetHeader(uiState = uiState)
            StatusSection(uiState = uiState, event = event)
            ProgressSection(uiState = uiState, event = event)
            ScoreSection(uiState = uiState, event = event)
            DatesSection(
                uiState = uiState,
                onStartDateClick = {
                    val millis = (uiState.startDate ?: LocalDate.now()).toEpochMillis()
                    datePickerState.selectedDateMillis = millis
                    datePickerState.displayedMonthMillis = millis
                    event?.openStartDatePicker()
                },
                onFinishDateClick = {
                    val millis = (uiState.finishDate ?: LocalDate.now()).toEpochMillis()
                    datePickerState.selectedDateMillis = millis
                    datePickerState.displayedMonthMillis = millis
                    event?.openFinishDatePicker()
                },
            )
        }

        // Inside the sheet: a snackbar would be hidden behind it
        uiState.message?.let { SheetError(message = it) }

        // Pinned action row
        ActionRow(uiState = uiState, event = event)
    }
}

// ---------------------------------------------------------------------------------------------
// Error
// ---------------------------------------------------------------------------------------------

/** Why the last save or delete didn't work. Stays until the next attempt. */
@Composable
private fun SheetError(message: String) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = SheetPadding, top = Spacing12, end = SheetPadding)
            // Read out by screen readers when it appears
            .semantics { liveRegion = LiveRegionMode.Polite },
        shape = ShapeMedium,
        color = MaterialTheme.colorScheme.errorContainer,
        contentColor = MaterialTheme.colorScheme.onErrorContainer,
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.padding(horizontal = Spacing16, vertical = Spacing12),
        )
    }
}

// ---------------------------------------------------------------------------------------------
// Header
// ---------------------------------------------------------------------------------------------

@Composable
private fun SheetHeader(uiState: EditMediaUiState) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = Spacing4),
        horizontalArrangement = Arrangement.spacedBy(Spacing16),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // MediaPoster clips itself (ShapePoster)
        MediaPoster(
            url = uiState.mediaInfo?.mainPicture?.medium,
            modifier = Modifier.size(width = HeaderPosterWidth, height = HeaderPosterHeight)
        )

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(Spacing4)
        ) {
            Text(
                text = uiState.mediaInfo?.userPreferredTitle()
                    ?: stringResource(R.string.edit_entry),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            // Quiet metadata line, as on the list rows
            uiState.mediaInfo?.mediaFormat?.let { format ->
                Text(
                    text = format.localized(),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

// ---------------------------------------------------------------------------------------------
// Section card
// ---------------------------------------------------------------------------------------------

@Composable
private fun SectionCard(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surfaceContainer,
        shape = ShapeExtraLarge
    ) {
        Column(
            modifier = Modifier.padding(Spacing16),
            verticalArrangement = Arrangement.spacedBy(Spacing12),
            content = content,
        )
    }
}

/** Shapes for button [index] of [count] in a connected button group. */
@Composable
private fun connectedShapes(index: Int, count: Int): ToggleButtonShapes = when {
    count == 1 -> ToggleButtonShapes(
        shape = CircleShape,
        pressedShape = ButtonGroupDefaults.connectedMiddleButtonPressShape,
        checkedShape = CircleShape,
    )
    index == 0 -> ButtonGroupDefaults.connectedLeadingButtonShapes()
    index == count - 1 -> ButtonGroupDefaults.connectedTrailingButtonShapes()
    else -> ButtonGroupDefaults.connectedMiddleButtonShapes()
}

// ---------------------------------------------------------------------------------------------
// Status
// ---------------------------------------------------------------------------------------------

/**
 * Status as an M3 Expressive **connected button group**, 2dp apart. The selected button turns
 * primary, widens and shows the status name next to its icon; the others are icon-only.
 */
@Composable
private fun StatusSection(
    uiState: EditMediaUiState,
    event: EditMediaEvent?,
) {
    val haptic = LocalHapticFeedback.current
    val statusValues = remember(uiState.mediaType) { listStatusValues(uiState.mediaType) }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(ButtonGroupDefaults.ConnectedSpaceBetween)
    ) {
        statusValues.forEachIndexed { index, status ->
            val isSelected = uiState.status == status
            val widthWeight by animateFloatAsState(
                targetValue = if (isSelected) SelectedStatusWeight else 1f,
                animationSpec = Motion.fastSpatial(),
                label = "statusWeight"
            )
            ToggleButton(
                checked = isSelected,
                onCheckedChange = {
                    if (!isSelected) {
                        haptic.performHapticFeedback(HapticFeedbackType.SegmentTick)
                        event?.onChangeStatus(status)
                    }
                },
                shapes = connectedShapes(index, statusValues.size),
                contentPadding = PaddingValues(horizontal = Spacing4),
                modifier = Modifier
                    // The spring can overshoot; a weight must stay positive
                    .weight(widthWeight.coerceAtLeast(0.5f))
                    .heightIn(min = ButtonHeightLarge)
            ) {
                Icon(
                    imageVector = status.icon,
                    // The selected button's text already names it
                    contentDescription = if (isSelected) null else status.localized(),
                    modifier = Modifier.size(IconSizeMedium),
                )
                if (isSelected) {
                    Spacer(Modifier.size(Spacing6))
                    val style = MaterialTheme.typography.labelLargeEmphasized
                    Text(
                        text = status.localized(),
                        style = style,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        // Shrinks a little for long names rather than cutting them off
                        autoSize = TextAutoSize.StepBased(
                            minFontSize = 10.sp,
                            maxFontSize = style.fontSize
                        ),
                        modifier = Modifier.weight(1f, fill = false),
                    )
                }
            }
        }
    }
}

// ---------------------------------------------------------------------------------------------
// Progress
// ---------------------------------------------------------------------------------------------

/** What a progress stepper counts, with the texts that go with it. */
private enum class ProgressUnit(
    @field:StringRes val titleRes: Int,
    @field:StringRes val addRes: Int,
    @field:StringRes val removeRes: Int,
    @field:StringRes val descriptionRes: Int,
    @field:PluralsRes val countRes: Int,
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
}

/** Episode progress, or chapter and volume progress together for manga. */
@Composable
private fun ProgressSection(
    uiState: EditMediaUiState,
    event: EditMediaEvent?,
) {
    val isManga = uiState.mediaType == MediaType.MANGA

    SectionCard {
        ProgressStepper(
            unit = if (isManga) ProgressUnit.CHAPTERS else ProgressUnit.EPISODES,
            current = uiState.progress ?: 0,
            total = uiState.mediaInfo?.totalDuration(),
            onChange = { event?.onChangeProgress(it) },
        )
        if (isManga) {
            ProgressStepper(
                unit = ProgressUnit.VOLUMES,
                current = uiState.volumeProgress ?: 0,
                total = uiState.mediaInfo?.totalVolumes(),
                onChange = { event?.onChangeVolumeProgress(it) },
            )
        }
    }
}

/**
 * One counter: name and "current / total" on the left, − and + on the right, and a wavy bar
 * underneath when the total is known. Tapping the number lets it be typed, for long series.
 */
@Composable
private fun ProgressStepper(
    unit: ProgressUnit,
    current: Int,
    total: Int?,
    onChange: (Int) -> Unit,
) {
    val haptic = LocalHapticFeedback.current
    val knownTotal = total?.takeIf { it > 0 }
    // One sentence for screen readers instead of the separate rolling digits
    val description = stringResource(unit.titleRes) + ": " + if (knownTotal != null) {
        stringResource(unit.descriptionRes, current, knownTotal)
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

    var showInput by remember { mutableStateOf(false) }
    if (showInput) {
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
                            onClickLabel = stringResource(R.string.edit_progress_count),
                            role = Role.Button,
                            onClick = { showInput = true }
                        )
                        .heightIn(min = MinTouchTarget)
                        .padding(horizontal = Spacing4)
                        .clearAndSetSemantics { contentDescription = description }
                ) {
                    Text(
                        text = stringResource(unit.titleRes),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        RollingNumberText(
                            targetValue = current,
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = " / ${total.toStringPositiveValueOrUnknown()}",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                        )
                    }
                }
            }

            FilledTonalIconButton(
                onClick = { change(current - 1) },
                enabled = current > 0,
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
                enabled = knownTotal == null || current < knownTotal,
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

// ---------------------------------------------------------------------------------------------
// Score
// ---------------------------------------------------------------------------------------------

@Composable
private fun ScoreSection(
    uiState: EditMediaUiState,
    event: EditMediaEvent?,
) {
    SectionCard {
        Text(
            text = stringResource(R.string.edit_rating),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        ScoreSlider(
            score = uiState.score,
            onValueChange = { event?.onChangeScore(it) },
            modifier = Modifier.fillMaxWidth()
        )
    }
}

// ---------------------------------------------------------------------------------------------
// Dates
// ---------------------------------------------------------------------------------------------

@Composable
private fun DatesSection(
    uiState: EditMediaUiState,
    onStartDateClick: () -> Unit,
    onFinishDateClick: () -> Unit,
) {
    // Two tiles side by side. Each names itself, so there's no card or heading around them.
    // Clearing a date is done from the date picker ("Clear").
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min),
        horizontalArrangement = Arrangement.spacedBy(Spacing8)
    ) {
        DateTile(
            label = stringResource(R.string.start_date),
            date = uiState.startDate,
            icon = Icons.Rounded.CalendarToday,
            onClick = onStartDateClick,
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
        )
        DateTile(
            label = stringResource(R.string.end_date),
            date = uiState.finishDate,
            icon = Icons.Rounded.EventAvailable,
            onClick = onFinishDateClick,
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
        )
    }
}

/**
 * A date tile: icon + label on top, the date underneath in the phone's own format
 * ("Apr 23, 2025" in US English, "23 Apr 2025" in UK English). The text shrinks a little if a
 * language's format is long, so it's never cut off. Filled when a date is set.
 */
@Composable
private fun DateTile(
    label: String,
    date: LocalDate?,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    val dateText = date?.toLocalized()?.ifEmpty { null }
    val isSet = dateText != null

    Surface(
        onClick = onClick,
        modifier = modifier,
        shape = MaterialTheme.shapes.large,
        color = if (isSet) colors.primaryContainer else colors.surfaceContainerHigh,
        contentColor = if (isSet) colors.onPrimaryContainer else colors.onSurfaceVariant,
    ) {
        Column(
            modifier = Modifier.padding(horizontal = Spacing12, vertical = Spacing10),
            verticalArrangement = Arrangement.spacedBy(Spacing4)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(Spacing6)
            ) {
                Icon(imageVector = icon, contentDescription = null, modifier = Modifier.size(IconSizeSmall))
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Text(
                text = dateText ?: "—",
                style = MaterialTheme.typography.titleSmallEmphasized,
                color = if (isSet) colors.onPrimaryContainer else colors.onSurfaceVariant,
                maxLines = 1,
                softWrap = false,
                autoSize = TextAutoSize.StepBased(
                    minFontSize = 11.sp,
                    maxFontSize = MaterialTheme.typography.titleSmallEmphasized.fontSize
                )
            )
        }
    }
}

// ---------------------------------------------------------------------------------------------
// Actions
// ---------------------------------------------------------------------------------------------

/**
 * Pinned Delete / Save row. Delete opens the confirmation dialog; Save shows the Expressive
 * loading indicator while the update runs. Both buttons morph on press.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun ActionRow(
    uiState: EditMediaUiState,
    event: EditMediaEvent?,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = SheetPadding, vertical = Spacing16),
        horizontalArrangement = Arrangement.spacedBy(Spacing12),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (!uiState.isNewEntry) {
            FilledTonalIconButton(
                onClick = { event?.toggleDeleteDialog(true) },
                shapes = IconButtonShapes(
                    shape = IconButtonDefaults.mediumSquareShape,
                    pressedShape = IconButtonDefaults.mediumPressedShape,
                ),
                modifier = Modifier.size(ButtonHeightLarge),
                colors = IconButtonDefaults.filledTonalIconButtonColors(
                    containerColor = MaterialTheme.colorScheme.errorContainer,
                    contentColor = MaterialTheme.colorScheme.onErrorContainer
                )
            ) {
                Icon(Icons.Rounded.Delete, contentDescription = stringResource(R.string.delete))
            }
        }

        Button(
            onClick = { if (!uiState.isLoading) event?.updateListItem() },
            // Off when the entry couldn't be fetched. While it loads, the indicator stays visible
            enabled = uiState.isLoading || !uiState.isEntryUnknown,
            shapes = ButtonDefaults.shapes(),
            modifier = Modifier
                .weight(1f)
                .height(ButtonHeightLarge),
        ) {
            if (uiState.isLoading) {
                LoadingIndicator(
                    modifier = Modifier.size(SavingIndicatorSize),
                    color = MaterialTheme.colorScheme.onPrimary
                )
            } else {
                Icon(
                    imageVector = Icons.Rounded.Check,
                    contentDescription = null,
                    modifier = Modifier.size(IconSizeMedium)
                )
                Spacer(Modifier.size(ButtonDefaults.IconSpacing))
                Text(
                    text = stringResource(
                        if (uiState.isNewEntry && !uiState.isEntryUnknown) R.string.add
                        else R.string.apply
                    ),
                    style = MaterialTheme.typography.titleMediumEmphasized,
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Preview
@Composable
fun EditMediaSheetPreview() {
    MoeListTheme {
        Surface {
            EditMediaSheetContent(
                uiState = EditMediaUiState(
                    mediaType = MediaType.ANIME,
                    status = ListStatus.WATCHING,
                    progress = 12
                ),
                event = null,
                sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = false),
                onEdited = { _, _ -> },
                onDismissed = {},
            )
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
    var text by remember {
        mutableStateOf(TextFieldValue(initialText, selection = TextRange(0, initialText.length)))
    }
    val max = total?.takeIf { it > 0 }
    val parsed = text.text.toIntOrNull()
    val isValid = parsed != null && parsed >= 0 && (max == null || parsed <= max)
    val focusRequester = remember { FocusRequester() }

    fun confirm() {
        if (isValid) onConfirm(parsed!!)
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
                isError = text.text.isNotEmpty() && !isValid,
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
            TextButton(onClick = { confirm() }, enabled = isValid) {
                Text(text = stringResource(R.string.apply))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(text = stringResource(R.string.cancel))
            }
        },
    )
}
