package com.axiel7.moelist.ui.composables

import android.content.res.Configuration.UI_MODE_NIGHT_YES
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import com.axiel7.moelist.ui.theme.MoeListTheme
import com.axiel7.moelist.ui.theme.ScreenPadding
import com.axiel7.moelist.ui.theme.SectionSpacing
import com.axiel7.moelist.ui.theme.Spacing12
import com.axiel7.moelist.ui.theme.Spacing16
import com.axiel7.moelist.ui.theme.Spacing8

/**
 * Title above a section of content.
 *
 * @param contentPadding space around the header; screens differ in their side margins
 * @param action optional control at the end of the row, such as "See all". The title takes the
 * remaining width, so a long title never pushes the action off screen
 */
@Composable
fun SectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(
        start = ScreenPadding,
        end = ScreenPadding,
        top = SectionSpacing,
        bottom = Spacing12,
    ),
    maxLines: Int = Int.MAX_VALUE,
    action: (@Composable () -> Unit)? = null,
) {
    @Composable
    fun Title(titleModifier: Modifier) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMediumEmphasized,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = maxLines,
            overflow = TextOverflow.Ellipsis,
            modifier = titleModifier.semantics { heading() },
        )
    }

    if (action == null) {
        Title(modifier.padding(contentPadding))
    } else {
        Row(
            modifier = modifier
                .fillMaxWidth()
                .padding(contentPadding),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Title(Modifier.weight(1f))
            action()
        }
    }
}

/** Small primary-colored label above a group of options or settings. */
@Composable
fun GroupLabel(
    text: String,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(
        start = Spacing8,
        top = Spacing16,
        bottom = Spacing8,
    ),
) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelLargeEmphasized,
        color = MaterialTheme.colorScheme.primary,
        modifier = modifier
            .padding(contentPadding)
            .semantics { heading() },
    )
}

@Preview(name = "Light")
@Preview(name = "Dark", uiMode = UI_MODE_NIGHT_YES)
@Composable
private fun SectionHeaderPreview() {
    MoeListTheme {
        Surface {
            Column {
                SectionHeader(title = "Recommendations")
                SectionHeader(
                    title = "This season",
                    action = { TextButton(onClick = {}) { Text(text = "See all") } },
                )
                GroupLabel(text = "Sort by")
            }
        }
    }
}
