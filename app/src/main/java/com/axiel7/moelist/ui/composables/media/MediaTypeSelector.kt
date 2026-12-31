package com.axiel7.moelist.ui.composables.media

import android.content.res.Configuration.UI_MODE_NIGHT_YES
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.axiel7.moelist.data.model.media.MediaType
import com.axiel7.moelist.ui.composables.SheetChoiceGroup
import com.axiel7.moelist.ui.icons.Icons
import com.axiel7.moelist.ui.icons.automirrored.rounded.MenuBook
import com.axiel7.moelist.ui.icons.rounded.Movie
import com.axiel7.moelist.ui.theme.IconSizeMedium
import com.axiel7.moelist.ui.theme.MoeListTheme
import com.axiel7.moelist.ui.theme.ScreenPadding
import com.axiel7.moelist.ui.theme.Spacing8

private val MediaTypeSelectorMaxWidth = 480.dp

/** Anime / Manga as connected toggle buttons, centred under a top bar or search field. */
@Composable
fun MediaTypeSelector(
    selected: MediaType,
    onSelect: (MediaType) -> Unit,
    modifier: Modifier = Modifier,
) {
    SheetChoiceGroup(
        options = MediaType.entries,
        selected = selected,
        onSelect = onSelect,
        modifier = modifier
            .fillMaxWidth()
            .wrapContentWidth()
            .widthIn(max = MediaTypeSelectorMaxWidth)
            .padding(horizontal = ScreenPadding, vertical = Spacing8),
    ) { mediaType ->
        MediaTypeIcon(mediaType)
        Spacer(modifier = Modifier.width(Spacing8))
        Text(
            text = mediaType.localized(),
            style = MaterialTheme.typography.titleMediumEmphasized,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/** The icon beside "Anime" or "Manga" on a button. Decorative: the label says the same. */
@Composable
fun MediaTypeIcon(mediaType: MediaType) {
    Icon(
        imageVector = if (mediaType == MediaType.ANIME) Icons.Rounded.Movie
        else Icons.AutoMirrored.Rounded.MenuBook,
        contentDescription = null,
        modifier = Modifier.size(IconSizeMedium),
    )
}

@Preview(name = "Light")
@Preview(name = "Dark", uiMode = UI_MODE_NIGHT_YES)
@Composable
private fun MediaTypeSelectorPreview() {
    MoeListTheme {
        Surface {
            MediaTypeSelector(selected = MediaType.ANIME, onSelect = {})
        }
    }
}
