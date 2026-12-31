package com.axiel7.moelist.ui.composables

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.axiel7.moelist.R
import com.axiel7.moelist.ui.composables.media.MediaItemRowPlaceholder

/** Key of the [NextPageFooter] item in a paged list. */
const val NEXT_PAGE_KEY = "next_page"

/**
 * Last item of a paged list while there are more pages. It stays in the list whether the page is
 * loading or has failed: changing the item count would make OnBottomReached ask again by itself.
 */
@Composable
fun NextPageFooter(
    isLoading: Boolean,
    onRetry: () -> Unit,
    // In a grid the rows are separate cards, so the loading one is too
    isStandalone: Boolean = false,
) {
    if (isLoading) {
        // The last row of the connected group
        if (isStandalone) MediaItemRowPlaceholder()
        else MediaItemRowPlaceholder(index = 1, count = 2)
    } else {
        Box(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            TextButton(onClick = onRetry, shapes = ButtonDefaults.shapes()) {
                Text(text = stringResource(R.string.retry))
            }
        }
    }
}
