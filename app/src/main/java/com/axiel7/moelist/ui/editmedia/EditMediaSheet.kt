package com.axiel7.moelist.ui.editmedia

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ButtonGroupDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.IconButtonShapes
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheetProperties
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.ToggleButton
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.runtime.State
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.axiel7.moelist.R
import com.axiel7.moelist.data.model.media.BaseMediaNode
import com.axiel7.moelist.data.model.media.BaseMyListStatus
import com.axiel7.moelist.data.model.media.ListStatus
import com.axiel7.moelist.data.model.media.ListStatus.Companion.listStatusValues
import com.axiel7.moelist.data.model.media.MediaType
import com.axiel7.moelist.ui.composables.AppBottomSheet
import com.axiel7.moelist.ui.composables.ConfirmationDialog
import com.axiel7.moelist.ui.composables.GroupLabel
import com.axiel7.moelist.ui.composables.SheetChoiceGroup
import com.axiel7.moelist.ui.composables.SheetGroup
import com.axiel7.moelist.ui.composables.media.MediaPoster
import com.axiel7.moelist.ui.composables.preferences.SettingsSwitch
import com.axiel7.moelist.ui.composables.score.LargeScoreSlider
import com.axiel7.moelist.ui.composables.sheetButtonShapes
import com.axiel7.moelist.ui.composables.sheetToggleColors
import com.axiel7.moelist.ui.editmedia.composables.DeleteMediaEntryDialog
import com.axiel7.moelist.ui.editmedia.composables.EditMediaDatePicker
import com.axiel7.moelist.ui.editmedia.composables.ProgressStepper
import com.axiel7.moelist.ui.editmedia.composables.ProgressUnit
import com.axiel7.moelist.ui.editmedia.composables.SectionCard
import com.axiel7.moelist.ui.icons.Icons
import com.axiel7.moelist.ui.icons.automirrored.rounded.ArrowBack
import com.axiel7.moelist.ui.icons.automirrored.rounded.KeyboardArrowRight
import com.axiel7.moelist.ui.icons.rounded.CalendarToday
import com.axiel7.moelist.ui.icons.rounded.Check
import com.axiel7.moelist.ui.icons.rounded.Close
import com.axiel7.moelist.ui.icons.rounded.Delete
import com.axiel7.moelist.ui.icons.rounded.EventAvailable
import com.axiel7.moelist.ui.icons.rounded.Refresh
import com.axiel7.moelist.ui.icons.rounded.Tune
import com.axiel7.moelist.ui.theme.ButtonHeightMedium
import com.axiel7.moelist.ui.theme.ConnectedGap
import com.axiel7.moelist.ui.theme.ConnectedInnerCorner
import com.axiel7.moelist.ui.theme.IconSizeDefault
import com.axiel7.moelist.ui.theme.IconSizeMedium
import com.axiel7.moelist.ui.theme.MinTouchTarget
import com.axiel7.moelist.ui.theme.MoeListTheme
import com.axiel7.moelist.ui.theme.Motion
import com.axiel7.moelist.ui.theme.ShapeLargeIncreased
import com.axiel7.moelist.ui.theme.ShapeMedium
import com.axiel7.moelist.ui.theme.SheetPadding
import com.axiel7.moelist.ui.theme.Spacing12
import com.axiel7.moelist.ui.theme.Spacing16
import com.axiel7.moelist.ui.theme.Spacing4
import com.axiel7.moelist.ui.theme.Spacing8
import com.axiel7.moelist.ui.theme.MinAutoSizeFontSize
import com.axiel7.moelist.ui.theme.labelAutoSize
import com.axiel7.moelist.utils.DateUtils
import com.axiel7.moelist.utils.DateUtils.toEpochMillis
import com.axiel7.moelist.utils.DateUtils.toLocalized
import kotlinx.coroutines.launch
import kotlin.math.roundToInt
import org.koin.androidx.compose.koinViewModel
import org.koin.core.parameter.parametersOf
import java.time.LocalDate

// Poster in the sheet header
private val HeaderPosterWidth = 64.dp
private val HeaderPosterHeight = 96.dp

/** About the height of the cards, so the sheet barely resizes when the entry arrives. */
private val EntryPlaceholderHeight = 320.dp

/** The inside corners of the dates and "More options" group; its outside ones are larger. */
private val ConnectedShape = RoundedCornerShape(ConnectedInnerCorner)

/** Loading indicator that replaces the save button's content while saving. */
private val SavingIndicatorSize = 32.dp

/** Width of the selected status button, relative to each of the others. */
private const val SelectedStatusWeight = 2.6f

/** Narrowest status button that fits its longest one-word name, at the default font size. */
private val StatusNameMinWidth = 62.dp

/**
 * Edit / add a list entry.
 *
 * The sheet owns its state: it opens fully expanded, asks before throwing edits away and can't
 * be closed while a save or delete is running. [onEdited] and [onDismissed] are called once it
 * has finished hiding.
 */
@Composable
fun EditMediaSheet(
    mediaInfo: BaseMediaNode,
    myListStatus: BaseMyListStatus?,
    onEdited: (BaseMyListStatus?, removed: Boolean) -> Unit,
    onDismissed: () -> Unit
) {
    val viewModel: EditMediaViewModel = koinViewModel { parametersOf(mediaInfo.mediaType) }
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var hasStarted by rememberSaveable(mediaInfo.id) { mutableStateOf(false) }

    // The ViewModel is shared by every entry opened on this screen, so start from a clean state
    // each time: an entry that isn't in the list yet (myListStatus == null) used to inherit the
    // previous entry's status, score and dates.
    // Keyed on the title only: saving changes myListStatus (and so does undoing a failed save),
    // which must not reset the open sheet. Nor may recreating the activity (theme, font size or
    // language change), which would drop the edits
    LaunchedEffect(mediaInfo.id) {
        if (!hasStarted || viewModel.uiState.value.mediaInfo?.id != mediaInfo.id) {
            viewModel.startEditing(mediaInfo, myListStatus)
            hasStarted = true
        }
    }
    LaunchedEffect(mediaInfo.id, myListStatus) {
        if (myListStatus != null) viewModel.onEntryAvailable(mediaInfo.id, myListStatus)
    }

    EditMediaSheetContent(
        uiState = uiState,
        event = viewModel,
        onEdited = onEdited,
        onDismissed = onDismissed,
    )
}

/**
 * M3 Expressive edit sheet. The sheet now sizes to its content (no inner Scaffold forcing it to
 * full height); the cards scroll if the screen is short, and the Delete / Save row stays pinned
 * at the bottom.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun EditMediaSheetContent(
    uiState: EditMediaUiState,
    event: EditMediaEvent?,
    onEdited: (BaseMyListStatus?, removed: Boolean) -> Unit,
    onDismissed: () -> Unit
) {
    val datePickerState = rememberDatePickerState()
    val scope = rememberCoroutineScope()

    val currentState by rememberUpdatedState(uiState)
    var showDiscardDialog by rememberSaveable { mutableStateOf(false) }
    // Set once closing is decided (saved, deleted or discarded), so nothing holds it back
    var allowHide by remember { mutableStateOf(false) }

    // The extra fields take the place of the main ones, so the sheet doesn't grow
    var showOptions by rememberSaveable(uiState.mediaInfo?.id) { mutableStateOf(false) }
    // Height of the main fields, kept while the extra ones show
    var mainFieldsHeight by remember { mutableIntStateOf(0) }

    // One instance: a new lambda would make rememberBottomSheetState build a new state
    val confirmSheetValue: (SheetValue) -> Boolean = remember {
        { value ->
            when {
                value != SheetValue.Hidden || allowHide -> true
                currentState.isSaving -> false
                currentState.hasUnsavedChanges -> {
                    showDiscardDialog = true
                    false
                }

                else -> true
            }
        }
    }
    val sheetState = rememberBottomSheetState(
        initialValue = SheetValue.Hidden,
        // No half-height state: it would leave the Delete / Save row off screen
        enabledValues = setOf(SheetValue.Hidden, SheetValue.Expanded),
        confirmValueChange = confirmSheetValue,
    )

    // Back has to be intercepted only while there's something to lose. Otherwise the sheet
    // handles it itself, with its predictive back animation
    val holdsBack = uiState.isSaving || uiState.hasUnsavedChanges || showOptions

    fun close(then: () -> Unit) {
        allowHide = true
        scope.launch { sheetState.hide() }.invokeOnCompletion { then() }
    }

    LaunchedEffect(uiState.updateSuccess) {
        // Asked live: on opening, uiState can still hold the success of the previous title
        if (uiState.updateSuccess == true && event?.consumeSuccess() == true) {
            val status = uiState.myListStatus
            val removed = uiState.removed
            close { onEdited(status, removed) }
        }
    }

    AppBottomSheet(
        onDismiss = onDismissed,
        sheetState = sheetState,
        // Its two pages scroll on their own
        scrollable = false,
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
        properties = ModalBottomSheetProperties(shouldDismissOnBackPress = !holdsBack),
    ) {
        BackHandler(enabled = holdsBack) {
            when {
                uiState.isSaving -> {}
                showOptions -> showOptions = false
                else -> showDiscardDialog = true
            }
        }

        // Scrollable cards: take the space they need, scroll only if the screen is too short
        if (showOptions && !uiState.isEntryUnknown) Column(
            modifier = Modifier
                .weight(1f, fill = false)
                .verticalScroll(rememberScrollState())
                .heightIn(min = with(LocalDensity.current) { mainFieldsHeight.toDp() })
                .padding(horizontal = SheetPadding),
            verticalArrangement = Arrangement.spacedBy(Spacing8)
        ) {
            OptionsHeader(onBack = { showOptions = false })
            NotesSection(uiState = uiState, event = event)
            PrioritySection(uiState = uiState, event = event)
            RepeatSection(uiState = uiState, event = event)
        } else Column(
            modifier = Modifier
                .weight(1f, fill = false)
                .verticalScroll(rememberScrollState())
                // After the scroll: the full height of the fields, not just what's visible
                .onSizeChanged { mainFieldsHeight = it.height }
                .padding(horizontal = SheetPadding),
            verticalArrangement = Arrangement.spacedBy(Spacing8)
        ) {
            SheetHeader(uiState = uiState)
            // Without the entry the cards would look like a title that isn't on the list
            if (uiState.isEntryUnknown) {
                EntryPlaceholder(isLoading = uiState.isLoading)
            } else {
                StatusSection(uiState = uiState, event = event)
                ProgressSection(uiState = uiState, event = event)
                ScoreSection(uiState = uiState, event = event)
                // One group: the dates on top, "More options" under them
                SheetGroup {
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
                    MoreOptionsRow(
                        onClick = { showOptions = true },
                        enabled = uiState.isEditable,
                    )
                }
            }
        }

        // Inside the sheet: a snackbar would be hidden behind it
        uiState.message?.let { SheetError(message = it) }

        // Pinned action row
        ActionRow(uiState = uiState, event = event)
    }

    // Dialogs come after the sheet, so they stay on top of it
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
            onDismiss = { event?.toggleDeleteDialog(false) },
            confirmEnabled = !uiState.isLoading,
        )
    }

    if (showDiscardDialog) {
        ConfirmationDialog(
            icon = rememberVectorPainter(Icons.Rounded.Close),
            title = stringResource(R.string.discard_changes_title),
            message = stringResource(R.string.discard_changes_message),
            confirmLabel = stringResource(R.string.discard),
            onConfirm = {
                showDiscardDialog = false
                close(onDismissed)
            },
            onDismiss = { showDiscardDialog = false },
            dismissLabel = stringResource(R.string.keep_editing),
        )
    }
}

// ---------------------------------------------------------------------------------------------
// Error
// ---------------------------------------------------------------------------------------------

/** Why the last save or delete didn't work. Stays until the next attempt. */
@Composable
private fun SheetError(message: String) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = SheetPadding, top = Spacing12, end = SheetPadding)
            // Read out by screen readers when it appears
            .semantics { liveRegion = LiveRegionMode.Polite },
        shape = ShapeMedium,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.errorContainer,
            contentColor = MaterialTheme.colorScheme.onErrorContainer,
        ),
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.padding(horizontal = Spacing16, vertical = Spacing12),
        )
    }
}

// ---------------------------------------------------------------------------------------------
// Loading the entry
// ---------------------------------------------------------------------------------------------

/**
 * Stands in for the cards while the entry is fetched. If that fails it stays empty: the error
 * and the Retry button are right below.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun EntryPlaceholder(isLoading: Boolean) {
    val description = stringResource(R.string.loading)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(EntryPlaceholderHeight),
        contentAlignment = Alignment.Center,
    ) {
        if (isLoading) {
            LoadingIndicator(
                modifier = Modifier.semantics { contentDescription = description }
            )
        }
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
                style = MaterialTheme.typography.headlineSmallEmphasized,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.semantics { heading() },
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
// Status
// ---------------------------------------------------------------------------------------------

/**
 * Status as an M3 Expressive **connected button group**, 2dp apart. Every button shows its icon
 * over its name. Where the names don't fit (small screens, large fonts) only the selected button
 * has one: it widens and shows it next to the icon.
 */
@Composable
private fun StatusSection(
    uiState: EditMediaUiState,
    event: EditMediaEvent?,
) {
    val haptic = LocalHapticFeedback.current
    val statusValues = remember(uiState.mediaType) { listStatusValues(uiState.mediaType) }

    BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
        val gaps = ButtonGroupDefaults.ConnectedSpaceBetween * (statusValues.size - 1)
        val density = LocalDensity.current
        val showAllNames = (maxWidth - gaps) / statusValues.size >=
                StatusNameMinWidth * density.fontScale
        val nameStyle = MaterialTheme.typography.labelSmall
        // Room for two lines, so a one-line name doesn't make its button shorter
        val namedButtonHeight = IconSizeDefault + Spacing4 + Spacing8 * 2 +
                with(density) { nameStyle.lineHeight.toDp() } * 2

        // On narrow screens the selected button widens less, so the others stay tappable
        val selectedWeight = ((maxWidth - gaps) / MinTouchTarget - (statusValues.size - 1))
            .coerceIn(1f, SelectedStatusWeight)

        val widthWeights = statusValues.map { status ->
            animateFloatAsState(
                targetValue = if (uiState.status == status && !showAllNames) selectedWeight else 1f,
                animationSpec = Motion.fastSpatial(),
                label = "statusWeight"
            )
        }

        WeightedRow(
            weights = widthWeights,
            spacing = ButtonGroupDefaults.ConnectedSpaceBetween,
            modifier = Modifier
                .fillMaxWidth()
                .selectableGroup(),
        ) {
            statusValues.forEachIndexed { index, status ->
                val isSelected = uiState.status == status
                ToggleButton(
                    checked = isSelected,
                    onCheckedChange = {
                        if (!isSelected) {
                            haptic.performHapticFeedback(HapticFeedbackType.SegmentTick)
                            event?.onChangeStatus(status)
                        }
                    },
                    // An unaired anime can't be completed (kept enabled if it already is)
                    enabled = uiState.isEditable &&
                            (isSelected || status != ListStatus.COMPLETED || !uiState.isNotYetAired),
                    shapes = sheetButtonShapes(index, statusValues.size),
                    colors = sheetToggleColors(),
                    // The 1dp keeps a name that just fits off the button's edges: it wraps instead
                    contentPadding = if (showAllNames)
                        PaddingValues(horizontal = 1.dp, vertical = Spacing8)
                    else PaddingValues(horizontal = Spacing4),
                    modifier = Modifier
                        .heightIn(min = if (showAllNames) namedButtonHeight else ButtonHeightMedium)
                        // A one-of-several choice: TalkBack reads "radio button"
                        .semantics { role = Role.RadioButton }
                ) {
                    if (showAllNames) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(Spacing4),
                        ) {
                            Icon(
                                imageVector = status.icon,
                                contentDescription = null,
                                modifier = Modifier.size(IconSizeDefault),
                            )
                            Text(
                                text = status.localized(),
                                style = nameStyle,
                                textAlign = TextAlign.Center,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    } else {
                        Icon(
                            imageVector = status.icon,
                            // The selected button's text already names it
                            contentDescription = if (isSelected) null else status.localized(),
                            modifier = Modifier.size(IconSizeMedium),
                        )
                        if (isSelected) {
                            Spacer(Modifier.size(Spacing8))
                            val style = MaterialTheme.typography.labelLargeEmphasized
                            Text(
                                text = status.localized(),
                                style = style,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                                // Shrinks a little for long names rather than cutting them off
                                autoSize = TextAutoSize.StepBased(
                                    minFontSize = MinAutoSizeFontSize,
                                    maxFontSize = style.fontSize
                                ),
                                modifier = Modifier.weight(1f, fill = false),
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * A row that shares its width by animated [weights]. Unlike `Modifier.weight`, they are read
 * while measuring, so the animation re-lays out the children without recomposing them.
 */
@Composable
private fun WeightedRow(
    weights: List<State<Float>>,
    spacing: Dp,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Layout(content = content, modifier = modifier) { measurables, constraints ->
        val gap = spacing.roundToPx()
        val available = (constraints.maxWidth - gap * (measurables.size - 1)).coerceAtLeast(0)
        // The spring can overshoot; a weight must stay positive
        val values = weights.map { it.value.coerceAtLeast(0.5f) }
        val total = values.sum()
        var weightSoFar = 0f
        var widthSoFar = 0
        val placeables = measurables.mapIndexed { index, measurable ->
            weightSoFar += values[index]
            // Rounded from the running total, so the widths always add up to the row
            val width = (available * weightSoFar / total).roundToInt() - widthSoFar
            widthSoFar += width
            measurable.measure(constraints.copy(minWidth = width, maxWidth = width))
        }
        layout(constraints.maxWidth, placeables.maxOfOrNull { it.height } ?: 0) {
            var x = 0
            placeables.forEach {
                it.placeRelative(x, 0)
                x += it.width + gap
            }
        }
    }
}

// ---------------------------------------------------------------------------------------------
// Progress
// ---------------------------------------------------------------------------------------------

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
            enabled = uiState.isEditable,
            isLocked = uiState.isNotYetAired,
        )
        if (isManga) {
            ProgressStepper(
                unit = ProgressUnit.VOLUMES,
                current = uiState.volumeProgress ?: 0,
                total = uiState.mediaInfo?.totalVolumes(),
                onChange = { event?.onChangeVolumeProgress(it) },
                enabled = uiState.isEditable,
            )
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
        LargeScoreSlider(
            title = stringResource(R.string.edit_rating),
            score = uiState.score,
            onValueChange = { event?.onChangeScore(it) },
            enabled = uiState.isEditable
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
    // Two tiles side by side. Each names itself, so there's no heading above them.
    // Clearing a date is done from the date picker ("Clear").
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min),
        horizontalArrangement = Arrangement.spacedBy(ConnectedGap)
    ) {
        DateTile(
            label = stringResource(R.string.start_date),
            date = uiState.startDate,
            icon = Icons.Rounded.CalendarToday,
            shape = ConnectedShape.copy(topStart = ShapeLargeIncreased.topStart),
            onClick = onStartDateClick,
            enabled = uiState.isEditable,
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
        )
        DateTile(
            label = stringResource(R.string.end_date),
            date = uiState.finishDate,
            icon = Icons.Rounded.EventAvailable,
            shape = ConnectedShape.copy(topEnd = ShapeLargeIncreased.topEnd),
            onClick = onFinishDateClick,
            enabled = uiState.isEditable,
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
        )
    }
}

/**
 * A date tile: an icon, then the label over the date in the phone's own format
 * ("Apr 23, 2025" in US English, "23 Apr 2025" in UK English). The text shrinks a little if a
 * language's format is long, so it's never cut off. Filled when a date is set.
 */
@Composable
private fun DateTile(
    label: String,
    date: LocalDate?,
    icon: ImageVector,
    shape: Shape,
    onClick: () -> Unit,
    enabled: Boolean,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    val dateText = date?.toLocalized()?.ifEmpty { null }
    val isSet = dateText != null
    val notSet = stringResource(R.string.not_set)

    Card(
        onClick = onClick,
        enabled = enabled,
        // Said in words: the dash alone means nothing to a screen reader
        modifier = modifier.semantics { if (!isSet) stateDescription = notSet },
        shape = shape,
        colors = CardDefaults.cardColors(
            containerColor = if (isSet) colors.secondaryContainer else colors.surfaceContainerHigh,
            contentColor = if (isSet) colors.onSecondaryContainer else colors.onSurfaceVariant,
        ),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = Spacing16, vertical = Spacing12),
            horizontalArrangement = Arrangement.spacedBy(Spacing12),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(imageVector = icon, contentDescription = null)
            Column {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = dateText ?: "—",
                    style = MaterialTheme.typography.titleSmallEmphasized,
                    maxLines = 1,
                    softWrap = false,
                    modifier = if (isSet) Modifier else Modifier.clearAndSetSemantics {},
                    autoSize = labelAutoSize(MaterialTheme.typography.titleSmallEmphasized)
                )
            }
        }
    }
}

// ---------------------------------------------------------------------------------------------
// More options
// ---------------------------------------------------------------------------------------------

/** Opens the extra fields, in place of the main ones. */
@Composable
private fun MoreOptionsRow(
    onClick: () -> Unit,
    enabled: Boolean,
) {
    val colors = MaterialTheme.colorScheme

    Card(
        onClick = onClick,
        enabled = enabled,
        modifier = Modifier.fillMaxWidth(),
        shape = ConnectedShape.copy(
            bottomStart = ShapeLargeIncreased.bottomStart,
            bottomEnd = ShapeLargeIncreased.bottomEnd,
        ),
        colors = CardDefaults.cardColors(
            containerColor = colors.surfaceContainerHigh,
            contentColor = colors.onSurface,
        ),
    ) {
        Row(
            modifier = Modifier
                .heightIn(min = MinTouchTarget)
                .padding(horizontal = Spacing16, vertical = Spacing8),
            horizontalArrangement = Arrangement.spacedBy(Spacing12),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = Icons.Rounded.Tune,
                contentDescription = null,
                tint = colors.onSurfaceVariant,
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.more_options),
                    style = MaterialTheme.typography.labelLarge,
                )
                Text(
                    text = stringResource(R.string.more_options_summary),
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant,
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                contentDescription = null,
                tint = colors.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun OptionsHeader(onBack: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(Spacing8),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        FilledTonalIconButton(
            onClick = onBack,
            shapes = IconButtonDefaults.shapes(),
            modifier = Modifier.size(MinTouchTarget),
            colors = IconButtonDefaults.filledTonalIconButtonColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                contentColor = MaterialTheme.colorScheme.onSurface,
            ),
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                contentDescription = stringResource(R.string.back),
            )
        }
        Text(
            text = stringResource(R.string.more_options),
            style = MaterialTheme.typography.headlineSmallEmphasized,
            modifier = Modifier.semantics { heading() },
        )
    }
}

@Composable
private fun NotesSection(
    uiState: EditMediaUiState,
    event: EditMediaEvent?,
) {
    // Held here while typing: state that comes back through the ViewModel can lag behind the
    // keyboard and move the cursor
    var text by remember(uiState.mediaInfo?.id) { mutableStateOf(uiState.comments.orEmpty()) }

    val container = MaterialTheme.colorScheme.surfaceContainerHigh
    TextField(
        value = text,
        onValueChange = {
            text = it
            event?.onChangeComments(it)
        },
        modifier = Modifier.fillMaxWidth(),
        enabled = uiState.isEditable,
        label = { Text(text = stringResource(R.string.notes)) },
        placeholder = { Text(text = stringResource(R.string.notes_placeholder)) },
        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
        minLines = 3,
        maxLines = 5,
        shape = ShapeLargeIncreased,
        colors = TextFieldDefaults.colors(
            focusedContainerColor = container,
            unfocusedContainerColor = container,
            disabledContainerColor = container,
            // A filled block like the cards below it, so no line along the bottom
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent,
            disabledIndicatorColor = Color.Transparent,
        ),
    )
}

/** Names of MAL's priorities, which are 0, 1 and 2. */
private val PriorityNames =
    listOf(R.string.priority_low, R.string.priority_medium, R.string.priority_high)

@Composable
private fun PrioritySection(
    uiState: EditMediaUiState,
    event: EditMediaEvent?,
) {
    Column {
        GroupLabel(
            text = stringResource(R.string.priority),
            contentPadding = PaddingValues(start = Spacing8, top = Spacing8, bottom = Spacing8),
        )
        SheetChoiceGroup(
            options = PriorityNames.indices.toList(),
            selected = uiState.priority,
            onSelect = { event?.onChangePriority(it) },
            enabled = uiState.isEditable,
        ) { priority ->
            Text(
                text = stringResource(PriorityNames[priority]),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

/**
 * How often the title was watched or read again. The switch is for a completed title being
 * repeated right now; it also shows if it's already on, so it can always be turned off.
 */
@Composable
private fun RepeatSection(
    uiState: EditMediaUiState,
    event: EditMediaEvent?,
) {
    val isManga = uiState.mediaType == MediaType.MANGA

    SectionCard {
        if (uiState.status == ListStatus.COMPLETED || uiState.isRepeating) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(MaterialTheme.shapes.medium)
                    .toggleable(
                        value = uiState.isRepeating,
                        enabled = uiState.isEditable,
                        role = Role.Switch,
                        onValueChange = { event?.onChangeIsRepeating(it) },
                    )
                    .heightIn(min = MinTouchTarget)
                    .padding(horizontal = Spacing4),
                horizontalArrangement = Arrangement.spacedBy(Spacing12),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(
                        if (isManga) R.string.rereading else R.string.rewatching
                    ),
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier.weight(1f),
                )
                // Display only: the row toggles it
                SettingsSwitch(checked = uiState.isRepeating, enabled = uiState.isEditable)
            }
        }
        ProgressStepper(
            unit = if (isManga) ProgressUnit.REREADS else ProgressUnit.REWATCHES,
            current = uiState.repeatCount ?: 0,
            total = null,
            onChange = { event?.onChangeRepeatCount(it) },
            enabled = uiState.isEditable,
        )
    }
}

// ---------------------------------------------------------------------------------------------
// Actions
// ---------------------------------------------------------------------------------------------

/**
 * Pinned Delete / Save row. Delete opens the confirmation dialog; Save shows the Expressive
 * loading indicator while the update runs, and turns into Retry if the entry couldn't be
 * fetched. Both buttons morph on press.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun ActionRow(
    uiState: EditMediaUiState,
    event: EditMediaEvent?,
) {
    val isLoadFailed = uiState.isEntryUnknown && !uiState.isLoading
    val busyDescription = stringResource(
        if (uiState.isSaving) R.string.saving else R.string.loading
    )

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
                enabled = !uiState.isLoading,
                shapes = IconButtonShapes(
                    shape = IconButtonDefaults.mediumSquareShape,
                    pressedShape = IconButtonDefaults.mediumPressedShape,
                ),
                modifier = Modifier.size(ButtonHeightMedium),
                colors = IconButtonDefaults.filledTonalIconButtonColors(
                    containerColor = MaterialTheme.colorScheme.errorContainer,
                    contentColor = MaterialTheme.colorScheme.onErrorContainer
                )
            ) {
                Icon(Icons.Rounded.Delete, contentDescription = stringResource(R.string.delete))
            }
        }

        Button(
            // Stays enabled while busy, so the indicator keeps its colors; taps do nothing then
            onClick = {
                when {
                    uiState.isLoading -> {}
                    isLoadFailed -> event?.retryLoadEntry()
                    else -> event?.updateListItem()
                }
            },
            shapes = ButtonDefaults.shapes(),
            modifier = Modifier
                .weight(1f)
                // Grows with large text
                .heightIn(min = ButtonHeightMedium),
        ) {
            if (uiState.isLoading) {
                LoadingIndicator(
                    modifier = Modifier
                        .size(SavingIndicatorSize)
                        .semantics { contentDescription = busyDescription },
                    color = MaterialTheme.colorScheme.onPrimary
                )
            } else {
                Icon(
                    imageVector = if (isLoadFailed) Icons.Rounded.Refresh else Icons.Rounded.Check,
                    contentDescription = null,
                    modifier = Modifier.size(IconSizeMedium)
                )
                Spacer(Modifier.size(ButtonDefaults.IconSpacing))
                Text(
                    text = stringResource(
                        when {
                            isLoadFailed -> R.string.retry
                            uiState.isNewEntry -> R.string.add
                            else -> R.string.apply
                        }
                    ),
                    style = ButtonDefaults.textStyleFor(ButtonHeightMedium),
                )
            }
        }
    }
}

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
                onEdited = { _, _ -> },
                onDismissed = {},
            )
        }
    }
}
