package com.axiel7.moelist.ui.userlist.composables

import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Badge
import androidx.compose.material3.FilledIconButton
import androidx.compose.ui.platform.LocalDensity
import com.axiel7.moelist.ui.icons.rounded.KeyboardArrowDown
import com.axiel7.moelist.ui.theme.ButtonHeightMedium
import com.axiel7.moelist.ui.theme.ConnectedGap
import com.axiel7.moelist.ui.theme.IconSizeMedium
import com.axiel7.moelist.ui.theme.ShapeExtraLarge
import com.axiel7.moelist.ui.theme.ShapeLarge
import com.axiel7.moelist.ui.theme.ShapeLargeIncreased
import com.axiel7.moelist.ui.theme.ShapeMedium
import com.axiel7.moelist.ui.theme.ShapeSmall
import com.axiel7.moelist.ui.theme.Spacing16
import com.axiel7.moelist.ui.theme.connectedRowShape
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.clearText
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.ButtonDefaults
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

/** Font scale above which a picked value may wrap to a second line. */
private const val WRAP_VALUE_FONT_SCALE = 1.3f

/** With the random button too, narrower screens drop the arrows so the values fit. */
private val ArrowMinScreenWidth = 400.dp

// Sort names are longer than formats
private const val FORMAT_WEIGHT = 0.9f
private const val SORT_WEIGHT = 1.1f

/**
 * Format filter and sort as an M3 Expressive *connected button group*, each with a caption over
 * the picked value, then search and the optional random button. The filter is tinted while a
 * format is picked. Each button squishes its corners while pressed.
 *
 * The buttons are as tall as the search field that replaces them, so the list doesn't move.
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
                matches = uiState.filteredMediaList.size,
                onQueryChange = { event?.onSearchQueryChange(it) },
                onClose = { event?.toggleSearch(false) },
                modifier = barModifier,
            )
        }
        return
    }

    val showArrows = !uiState.showRandomButton ||
        (LocalConfiguration.current.screenWidthDp.dp >= ArrowMinScreenWidth &&
            LocalDensity.current.fontScale <= WRAP_VALUE_FONT_SCALE)

    Row(
        modifier = barModifier.height(IntrinsicSize.Min),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(ConnectedGap)
    ) {
        // Leading: format filter with the number of titles, e.g. "TV 24"
        ControlButton(
            caption = stringResource(R.string.format),
            onClick = {
                haptic.performHapticFeedback(HapticFeedbackType.ContextClick)
                event?.toggleFormatSheet(true)
            },
            isFirst = true,
            weight = FORMAT_WEIGHT,
            showArrow = showArrows,
            isActive = uiState.selectedFormat != null,
        ) {
            AnimatedContent(
                targetState = uiState.selectedFormat to (uiState.formatCounts[uiState.selectedFormat] ?: 0),
                transitionSpec = {
                    (slideInVertically(labelSlide) { height -> height } + fadeIn(labelFade)) togetherWith
                        (slideOutVertically(labelSlide) { height -> -height } + fadeOut(labelFade))
                },
                label = "formatLabel"
            ) { (format, count) ->
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(Spacing8),
                ) {
                    ControlValue(
                        text = format?.localized() ?: stringResource(R.string.all),
                        // Shortens before the count does
                        modifier = Modifier.weight(1f, fill = false),
                    )
                    CountBadge(count = count)
                }
            }
        }

        // Trailing: current sort, e.g. "Last updated"
        ControlButton(
            caption = stringResource(R.string.sort_by),
            onClick = {
                haptic.performHapticFeedback(HapticFeedbackType.ContextClick)
                event?.toggleSortDialog(true)
            },
            isFirst = false,
            weight = SORT_WEIGHT,
            showArrow = showArrows,
        ) {
            ControlValue(text = uiState.listSort?.localized().orEmpty())
        }

        // Turns this row into a search field for the titles of this status
        FilledIconButton(
            onClick = {
                haptic.performHapticFeedback(HapticFeedbackType.ContextClick)
                event?.toggleSearch(true)
            },
            shapes = IconButtonDefaults.shapes(
                shape = ShapeLargeIncreased,
                pressedShape = ShapeMedium,
            ),
            modifier = Modifier
                .padding(start = Spacing4)
                .size(ButtonHeightMedium),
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
                shapes = IconButtonDefaults.shapes(
                    shape = ShapeLarge,
                    pressedShape = ShapeMedium,
                ),
                enabled = !uiState.isLoadingRandom,
                modifier = Modifier
                    .padding(start = Spacing4)
                    .size(width = MinTouchTarget, height = ButtonHeightMedium),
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

/** One half of the connected group: [caption] over [value], with an arrow at the end. */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun RowScope.ControlButton(
    caption: String,
    onClick: () -> Unit,
    isFirst: Boolean,
    weight: Float,
    showArrow: Boolean,
    isActive: Boolean = false,
    value: @Composable () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val outer = ShapeExtraLarge.topStart
    val shape = connectedRowShape(isFirst = isFirst, isLast = !isFirst, outer = outer, inner = ShapeSmall.topStart)
    FilledTonalButton(
        onClick = onClick,
        shapes = ButtonDefaults.shapes(shape = shape, pressedShape = ShapeMedium),
        modifier = Modifier
            .weight(weight)
            // Both halves as tall as the taller one, when a value wraps with a large font
            .fillMaxHeight()
            .heightIn(min = ButtonHeightMedium),
        colors = ButtonDefaults.filledTonalButtonColors(
            containerColor = if (isActive) colors.secondaryContainer else colors.surfaceContainerHigh,
            contentColor = if (isActive) colors.onSecondaryContainer else colors.onSurface,
        ),
        contentPadding = PaddingValues(start = Spacing16, end = Spacing8, top = Spacing4, bottom = Spacing4),
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = caption,
                style = MaterialTheme.typography.labelMedium,
                color = if (isActive) colors.onSecondaryContainer else colors.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            value()
        }
        if (showArrow) {
            Icon(
                imageVector = Icons.Rounded.KeyboardArrowDown,
                contentDescription = null,
                modifier = Modifier.size(IconSizeMedium),
            )
        }
    }
}

@Composable
private fun ControlValue(
    text: String,
    modifier: Modifier = Modifier,
) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleSmallEmphasized,
        maxLines = if (LocalDensity.current.fontScale > WRAP_VALUE_FONT_SCALE) 2 else 1,
        overflow = TextOverflow.Ellipsis,
        modifier = modifier,
    )
}

@Composable
private fun CountBadge(count: Int) {
    Badge(
        containerColor = MaterialTheme.colorScheme.primary,
        contentColor = MaterialTheme.colorScheme.onPrimary,
    ) {
        Text(text = count.toString())
    }
}

/** The list filters as you type; the field itself owns the text, so the cursor never jumps. */
@Composable
private fun ListSearchField(
    query: String,
    // Titles that match, shown once something is typed
    matches: Int,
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
            FilledTonalIconButton(
                onClick = onClose,
                shapes = IconButtonDefaults.shapes(),
                modifier = Modifier.padding(start = Spacing4),
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = stringResource(R.string.close_search),
                )
            }
        },
        trailingIcon = if (textFieldState.text.isEmpty()) null else {
            {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    CountBadge(count = matches)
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
            }
        },
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        onKeyboardAction = { keyboardController?.hide() },
        lineLimits = TextFieldLineLimits.SingleLine,
        shape = TextFieldDefaults.roundedShape,
        colors = TextFieldDefaults.colors(
            focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent,
        ),
    )
}
