package com.axiel7.moelist.ui.userlist.composables

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.clearText
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ButtonGroupDefaults
import androidx.compose.material3.ButtonShapes
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.axiel7.moelist.R
import com.axiel7.moelist.ui.icons.Icons
import com.axiel7.moelist.ui.icons.automirrored.rounded.ArrowBack
import com.axiel7.moelist.ui.icons.automirrored.rounded.Sort
import com.axiel7.moelist.ui.icons.rounded.ArrowDropDown
import com.axiel7.moelist.ui.icons.rounded.Casino
import com.axiel7.moelist.ui.icons.rounded.Close
import com.axiel7.moelist.ui.icons.rounded.Search
import com.axiel7.moelist.ui.theme.IconSizeDefault
import com.axiel7.moelist.ui.theme.MinTouchTarget
import com.axiel7.moelist.ui.theme.ScreenPadding
import com.axiel7.moelist.ui.theme.Spacing8
import com.axiel7.moelist.ui.theme.Spacing4
import com.axiel7.moelist.ui.theme.Motion
import com.axiel7.moelist.ui.userlist.UserMediaListEvent
import com.axiel7.moelist.ui.userlist.UserMediaListUiState

private val ControlBarMaxWidth = 560.dp
private val SortLabelMaxWidth = 160.dp

/**
 * Format filter + sort, as an M3 Expressive *connected button group*: two tonal buttons that
 * sit 2dp apart, with fully round outer corners and small inner corners. Each button squishes
 * its corners while pressed.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun UserMediaListControlBar(
    uiState: UserMediaListUiState,
    event: UserMediaListEvent?,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    // AnimatedContent's transitionSpec isn't @Composable, so read the motion specs here
    val labelSlide = Motion.fastSpatial<IntOffset>()
    val labelFade = Motion.fastEffects<Float>()

    val barModifier = modifier
        .fillMaxWidth()
        // On wide screens the controls stay together at the start instead of stretching
        .wrapContentWidth(Alignment.Start)
        .widthIn(max = ControlBarMaxWidth)
        .fillMaxWidth()
        .padding(horizontal = ScreenPadding, vertical = Spacing8)

    if (uiState.isSearchOpen) {
        BackHandler { event?.toggleSearch(false) }
        // Each status keeps its own query, so the field must not carry over between tabs
        key(uiState.listStatus) {
            ListSearchField(
                query = uiState.searchQuery,
                onQueryChange = { event?.onSearchQueryChange(it) },
                onClose = { event?.toggleSearch(false) },
                modifier = barModifier,
            )
        }
        return
    }

    Row(
        modifier = barModifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(ButtonGroupDefaults.ConnectedSpaceBetween)
    ) {
        // Leading: format filter, e.g. "TV (24)"
        FilledTonalButton(
            onClick = {
                haptic.performHapticFeedback(HapticFeedbackType.ContextClick)
                event?.toggleFormatSheet(true)
            },
            shapes = ButtonShapes(
                shape = ButtonGroupDefaults.connectedLeadingButtonShape,
                pressedShape = ButtonGroupDefaults.connectedLeadingButtonPressShape,
            ),
            modifier = Modifier
                .weight(1f)
                .heightIn(min = MinTouchTarget),
            colors = ButtonDefaults.filledTonalButtonColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                contentColor = MaterialTheme.colorScheme.onSurface,
            ),
        ) {
            AnimatedContent(
                targetState = uiState.selectedFormat to (uiState.formatCounts[uiState.selectedFormat] ?: 0),
                transitionSpec = {
                    (slideInVertically(labelSlide) { height -> height } + fadeIn(labelFade)) togetherWith
                        (slideOutVertically(labelSlide) { height -> -height } + fadeOut(labelFade))
                },
                modifier = Modifier.weight(1f, fill = false),
                label = "formatLabel"
            ) { (format, count) ->
                val formatText = format?.localized() ?: stringResource(R.string.all)
                Text(
                    text = "$formatText ($count)",
                    style = MaterialTheme.typography.labelLargeEmphasized,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Icon(
                imageVector = Icons.Rounded.ArrowDropDown,
                contentDescription = null,
                modifier = Modifier.padding(start = Spacing4)
            )
        }

        // Trailing: current sort, e.g. "Last updated"
        FilledTonalButton(
            onClick = {
                haptic.performHapticFeedback(HapticFeedbackType.ContextClick)
                event?.toggleSortDialog(true)
            },
            shapes = ButtonShapes(
                shape = ButtonGroupDefaults.connectedTrailingButtonShape,
                pressedShape = ButtonGroupDefaults.connectedTrailingButtonPressShape,
            ),
            modifier = Modifier.heightIn(min = MinTouchTarget),
            // Same colours as the format button: they read as one connected group
            colors = ButtonDefaults.filledTonalButtonColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                contentColor = MaterialTheme.colorScheme.onSurface,
            ),
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.Sort,
                contentDescription = stringResource(R.string.sort_by),
                modifier = Modifier.size(ButtonDefaults.IconSize)
            )
            Spacer(modifier = Modifier.width(ButtonDefaults.IconSpacing))
            Text(
                text = uiState.listSort?.localized().orEmpty(),
                style = MaterialTheme.typography.labelLargeEmphasized,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                // Long sort names mustn't squeeze the format filter out
                modifier = Modifier.widthIn(max = SortLabelMaxWidth)
            )
        }

        // Turns this row into a search field for the titles of this status
        FilledTonalIconButton(
            onClick = {
                haptic.performHapticFeedback(HapticFeedbackType.ContextClick)
                event?.toggleSearch(true)
            },
            shapes = IconButtonDefaults.shapes(),
            modifier = Modifier
                .padding(start = Spacing8)
                .size(MinTouchTarget),
        ) {
            Icon(
                imageVector = Icons.Rounded.Search,
                contentDescription = stringResource(R.string.search_in_list),
            )
        }

        // Optional (Navigation settings): opens a random title of this status
        if (uiState.showRandomButton) {
            val randomLabel = stringResource(R.string.pick_random)
            FilledTonalIconButton(
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.ContextClick)
                    event?.getRandomIdOfList()
                },
                shapes = IconButtonDefaults.shapes(),
                enabled = !uiState.isLoadingRandom,
                modifier = Modifier
                    .padding(start = Spacing8)
                    .size(MinTouchTarget),
            ) {
                if (uiState.isLoadingRandom) {
                    LoadingIndicator(
                        modifier = Modifier
                            .size(IconSizeDefault)
                            .semantics { contentDescription = randomLabel },
                    )
                } else {
                    Icon(
                        imageVector = Icons.Rounded.Casino,
                        contentDescription = randomLabel,
                    )
                }
            }
        }
    }
}

/** The list filters as you type; the field itself owns the text, so the cursor never jumps. */
@Composable
private fun ListSearchField(
    query: String,
    onQueryChange: (String) -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val textFieldState = rememberTextFieldState(initialText = query)
    val focusRequester = remember { FocusRequester() }
    val keyboardController = LocalSoftwareKeyboardController.current

    LaunchedEffect(textFieldState) {
        // The keyboard opens for a new search, not when coming back to one
        if (textFieldState.text.isEmpty()) focusRequester.requestFocus()
        snapshotFlow { textFieldState.text.toString() }.collect { onQueryChange(it) }
    }

    TextField(
        state = textFieldState,
        modifier = modifier.focusRequester(focusRequester),
        placeholder = { Text(text = stringResource(R.string.search_in_list)) },
        leadingIcon = {
            IconButton(onClick = onClose, shapes = IconButtonDefaults.shapes()) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = stringResource(R.string.close_search),
                )
            }
        },
        trailingIcon = if (textFieldState.text.isEmpty()) null else {
            {
                IconButton(
                    onClick = { textFieldState.clearText() },
                    shapes = IconButtonDefaults.shapes(),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = stringResource(R.string.clear),
                    )
                }
            }
        },
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        onKeyboardAction = { keyboardController?.hide() },
        lineLimits = TextFieldLineLimits.SingleLine,
        shape = CircleShape,
        colors = TextFieldDefaults.colors(
            focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent,
        ),
    )
}
