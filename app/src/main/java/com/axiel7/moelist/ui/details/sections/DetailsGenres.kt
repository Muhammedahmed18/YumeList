package com.axiel7.moelist.ui.details.sections

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.axiel7.moelist.R
import com.axiel7.moelist.data.model.media.Genre
import com.axiel7.moelist.ui.theme.Spacing12
import com.axiel7.moelist.ui.theme.Spacing8
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.axiel7.moelist.ui.composables.defaultPlaceholder

private const val GENRE_PLACEHOLDERS = 3
private val GenrePlaceholderWidth = 80.dp
private val GenrePlaceholderHeight = 30.dp

/**
 * Genres as non-interactive, fully rounded pills in a horizontally scrolling row, inside a
 * rounded section card (the pills scroll under the card's rounded edge).
 */
@Composable
fun DetailsGenres(
    genres: List<Genre>,
    modifier: Modifier = Modifier,
    isLoading: Boolean = false,
) {
    Column(modifier = modifier) {
        DetailsSectionTitle(text = stringResource(R.string.genres))
        DetailsSectionCard(contentPadding = PaddingValues(vertical = Spacing12)) {
            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = Spacing12),
                horizontalArrangement = Arrangement.spacedBy(Spacing8)
            ) {
                if (isLoading) {
                    items(GENRE_PLACEHOLDERS) {
                        Spacer(
                            modifier = Modifier
                                .size(width = GenrePlaceholderWidth, height = GenrePlaceholderHeight)
                                .clip(CircleShape)
                                .defaultPlaceholder(visible = true)
                        )
                    }
                }
                items(genres) { genre ->
                    DetailsPill(
                        text = genre.localized(),
                        containerColor = MaterialTheme.colorScheme.secondaryContainer,
                        contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                    )
                }
            }
        }
    }
}
