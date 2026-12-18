package com.axiel7.moelist.ui.details.composables

import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.SegmentedListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.axiel7.moelist.R
import com.axiel7.moelist.data.model.base.Localizable
import com.axiel7.moelist.ui.composables.SheetHeader
import com.axiel7.moelist.ui.theme.Spacing24
import com.axiel7.moelist.ui.theme.Spacing16
import com.axiel7.moelist.ui.theme.MoeListTheme
import com.axiel7.moelist.utils.ContextExtensions.openAction
import com.axiel7.moelist.utils.StringExtensions.buildQueryFromThemeText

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
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberBottomSheetState(
            initialValue = SheetValue.Hidden,
            enabledValues = remember { setOf(SheetValue.Hidden, SheetValue.Expanded) },
        ),
    ) {
        Column(
            modifier = Modifier
                .verticalScroll(rememberScrollState())
                .padding(bottom = Spacing24)
        ) {
            SheetHeader(
                title = stringResource(R.string.music_themes),
                contentPadding = PaddingValues(horizontal = Spacing24, vertical = Spacing16),
                style = MaterialTheme.typography.titleLargeEmphasized,
            )
            
            // Grouped rows with a small gap, like the other pickers (no dividers)
            Column(
                modifier = Modifier.padding(horizontal = Spacing16),
                verticalArrangement = Arrangement.spacedBy(ListItemDefaults.SegmentedGap),
            ) {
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
                        colors = ListItemDefaults.segmentedColors(
                            containerColor = MaterialTheme.colorScheme.surfaceContainer,
                        ),
                        leadingContent = {
                            Icon(
                                painter = painterResource(service.icon),
                                // The name is right next to it
                                contentDescription = null,
                                modifier = Modifier.size(ServiceIconSize),
                                tint = Color.Unspecified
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
