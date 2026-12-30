package com.axiel7.moelist.ui.composables

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.ModalBottomSheetProperties
import androidx.compose.material3.SheetState
import androidx.compose.material3.SheetValue
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import com.axiel7.moelist.ui.theme.SheetPadding
import com.axiel7.moelist.ui.theme.Spacing16

/** State of a sheet that is either closed or fully open, with no half-height stop. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun rememberAppSheetState(): SheetState = rememberBottomSheetState(
    initialValue = SheetValue.Hidden,
    enabledValues = remember { setOf(SheetValue.Hidden, SheetValue.Expanded) },
)

/**
 * The app's bottom sheet: every sheet gets the same margins, title and pinned main button.
 *
 * The title scrolls with the content, so landscape and large fonts keep room for the content
 * itself; [bottomBar] stays in view.
 *
 * @param title shown as a [SheetHeader]; null for a sheet that draws its own header
 * @param action optional control beside the title (Reset, Log out...)
 * @param bottomBar optional main action, pinned under the content
 * @param scrollable false when [content] brings its own lazy list. The title is then pinned, and
 * the list needs `Modifier.weight(1f, fill = false)` and its own padding
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppBottomSheet(
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    sheetState: SheetState = rememberAppSheetState(),
    title: String? = null,
    subtitle: String? = null,
    action: (@Composable () -> Unit)? = null,
    bottomBar: (@Composable () -> Unit)? = null,
    scrollable: Boolean = true,
    contentWindowInsets: @Composable () -> WindowInsets = { BottomSheetDefaults.modalWindowInsets },
    properties: ModalBottomSheetProperties = ModalBottomSheetProperties(),
    content: @Composable ColumnScope.() -> Unit,
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        modifier = modifier,
        sheetState = sheetState,
        contentWindowInsets = contentWindowInsets,
        properties = properties,
    ) {
        if (scrollable) {
            Column(
                modifier = Modifier
                    .weight(1f, fill = false)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = SheetPadding)
                    .padding(bottom = if (bottomBar == null) Spacing16 else SheetBarGap),
            ) {
                if (title != null) SheetHeader(title = title, subtitle = subtitle, action = action)
                content()
            }
        } else {
            if (title != null) {
                SheetHeader(
                    title = title,
                    subtitle = subtitle,
                    action = action,
                    modifier = Modifier.padding(horizontal = SheetPadding),
                )
            }
            content()
        }
        if (bottomBar != null) {
            Box(modifier = Modifier.padding(SheetBarPadding)) { bottomBar() }
        }
    }
}

private val SheetBarGap = Spacing16

/** The gap above the bar belongs to the scrolling content, so it's there only at the end. */
private val SheetBarPadding =
    PaddingValues(start = SheetPadding, end = SheetPadding, bottom = Spacing16)
