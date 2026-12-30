package com.axiel7.moelist.ui.details.composables

import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.SegmentedListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.axiel7.moelist.R
import com.axiel7.moelist.data.model.base.Localizable
import com.axiel7.moelist.ui.composables.AppBottomSheet
import com.axiel7.moelist.ui.composables.SheetGroup
import com.axiel7.moelist.ui.composables.sheetRowColors
import com.axiel7.moelist.ui.icons.Icons
import com.axiel7.moelist.ui.icons.automirrored.rounded.OpenInNew
import com.axiel7.moelist.ui.theme.IconSizeMedium
import com.axiel7.moelist.ui.theme.MoeListTheme
import com.axiel7.moelist.utils.ContextExtensions.openAction
import com.axiel7.moelist.utils.StringExtensions.buildQueryFromThemeText
import com.axiel7.moelist.utils.StringExtensions.splitThemeText

private val ServiceIconSize = 32.dp

private enum class MusicStreaming(
    val searchUrl: String,
) : Localizable {
    YouTube("https://www.youtube.com/results?search_query="),
    Spotify("https://open.spotify.com/search/"),
    AppleMusic("https://music.apple.com/search?term="),
    YouTubeMusic("https://music.youtube.com/search?q="),
    Deezer("https://www.deezer.com/search/"),
    ;

    @Composable
    override fun localized() = when (this) {
        YouTube -> "YouTube"
        Spotify -> "Spotify"
        AppleMusic -> "Apple Music"
        YouTubeMusic -> "YouTube Music"
        Deezer -> "Deezer"
    }

    val icon: Int
        @DrawableRes
        get() = when (this) {
            YouTube -> R.drawable.youtube
            Spotify -> R.drawable.spotify
            AppleMusic -> R.drawable.apple_music
            YouTubeMusic -> R.drawable.youtube_music
            Deezer -> R.drawable.deezer
        }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MusicStreamingSheet(
    songTitle: String,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val songName = remember(songTitle) { songTitle.splitThemeText().first }

    AppBottomSheet(
        onDismiss = onDismiss,
        title = stringResource(R.string.music_themes),
        subtitle = songName,
    ) {
        SheetGroup {
            MusicStreaming.entries.forEachIndexed { index, service ->
                SegmentedListItem(
                    onClick = {
                        context.openAction(
                            service.searchUrl + songTitle.buildQueryFromThemeText()
                        )
                        onDismiss()
                    },
                    shapes = ListItemDefaults.segmentedShapes(
                        index = index,
                        count = MusicStreaming.entries.size,
                    ),
                    colors = sheetRowColors(),
                    leadingContent = {
                        Icon(
                            painter = painterResource(service.icon),
                            // The name is right next to it
                            contentDescription = null,
                            modifier = Modifier.size(ServiceIconSize),
                            tint = Color.Unspecified
                        )
                    },
                    trailingContent = {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                            contentDescription = null,
                            modifier = Modifier.size(IconSizeMedium),
                        )
                    },
                ) {
                    Text(
                        text = service.localized(),
                        style = MaterialTheme.typography.bodyLargeEmphasized
                    )
                }
            }
        }
    }
}

@Preview
@Composable
private fun MusicStreamingSheetPreview() {
    MoeListTheme {
        MusicStreamingSheet(
            songTitle = "",
            onDismiss = {}
        )
    }
}
