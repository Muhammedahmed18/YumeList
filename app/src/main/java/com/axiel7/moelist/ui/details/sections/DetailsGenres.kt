package com.axiel7.moelist.ui.details.sections

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.axiel7.moelist.R
import com.axiel7.moelist.data.model.media.Genre
import com.axiel7.moelist.ui.composables.defaultPlaceholder
import com.axiel7.moelist.ui.theme.Spacing8

private const val GENRE_PLACEHOLDERS = 3
private val GenrePlaceholderWidth = 80.dp
private val GenrePlaceholderHeight = 32.dp

/**
 * Genres as non-interactive, fully rounded pills that wrap onto as many lines as needed, so
 * every genre is visible without scrolling.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DetailsGenres(
    genres: List<Genre>,
    modifier: Modifier = Modifier,
    isLoading: Boolean = false,
) {
    Column(modifier = modifier) {
        DetailsSectionTitle(text = stringResource(R.string.genres))
        FlowRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = DetailsHorizontalPadding),
            horizontalArrangement = Arrangement.spacedBy(Spacing8),
            verticalArrangement = Arrangement.spacedBy(Spacing8),
        ) {
            if (isLoading) {
                repeat(GENRE_PLACEHOLDERS) {
                    Spacer(
                        modifier = Modifier
                            .size(width = GenrePlaceholderWidth, height = GenrePlaceholderHeight)
                            .clip(CircleShape)
                            .defaultPlaceholder(visible = true)
                    )
                }
            }
            genres.forEach { genre ->
                DetailsPill(
                    text = genre.localized(),
                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                )
            }
        }
    }
}
