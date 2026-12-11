package com.axiel7.moelist.ui.details.sections

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import com.axiel7.moelist.R
import com.axiel7.moelist.ui.composables.media.MediaItemVertical
import com.axiel7.moelist.ui.composables.media.MediaItemVerticalPlaceholder
import com.axiel7.moelist.ui.details.MediaDetailsUiState
import com.axiel7.moelist.ui.theme.MinTouchTarget
import com.axiel7.moelist.ui.theme.Spacing12
import com.axiel7.moelist.ui.theme.Spacing8
import com.axiel7.moelist.utils.CHARACTER_URL
import com.axiel7.moelist.utils.ContextExtensions.openLink
import com.axiel7.moelist.ui.theme.Spacing4

/**
 * Characters row (anime only), in a rounded section card. Characters load on demand unless the "load characters"
 * setting is on; tapping a character opens its MAL page.
 */
@Composable
fun DetailsCharacters(
    uiState: MediaDetailsUiState,
    onLoadCharacters: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    Column(modifier = modifier) {
        DetailsSectionTitle(text = stringResource(R.string.characters))
        if (uiState.characters.isNotEmpty() || uiState.isLoadingCharacters) {
            DetailsSectionCard(contentPadding = PaddingValues(vertical = Spacing12)) {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = Spacing12),
                    horizontalArrangement = Arrangement.spacedBy(Spacing12)
                ) {
                    items(
                        // distinctBy: a repeated id would crash a keyed list
                        items = uiState.characters.distinctBy { it.node.id },
                        key = { it.node.id },
                        contentType = { "character" }
                    ) { item ->
                        MediaItemVertical(
                            imageUrl = item.node.mainPicture?.medium,
                            title = item.fullName(),
                            subtitle = {
                                CharacterRolePill(
                                    role = item.role?.localized().orEmpty(),
                                    isMain = item.role?.name.equals("MAIN", ignoreCase = true)
                                )
                            },
                            minLines = 2,
                            onClick = {
                                context.openLink(CHARACTER_URL + item.node.id)
                            }
                        )
                    }
                    if (uiState.isLoadingCharacters && uiState.characters.isEmpty()) {
                        items(4, contentType = { "placeholder" }) {
                            MediaItemVerticalPlaceholder()
                        }
                    }
                }
            }
        } else if (uiState.hasLoadedCharacters) {
            DetailsSectionCard {
                Text(
                    text = stringResource(R.string.no_characters),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        } else {
            FilledTonalButton(
                onClick = onLoadCharacters,
                shapes = ButtonDefaults.shapes(),
                modifier = Modifier
                    .padding(horizontal = DetailsHorizontalPadding)
                    .fillMaxWidth()
                    .heightIn(min = MinTouchTarget),
            ) {
                Text(text = stringResource(R.string.view_characters))
            }
        }
    }
}

@Composable
private fun CharacterRolePill(
    role: String,
    isMain: Boolean,
) {
    if (role.isEmpty()) return
    Surface(
        shape = CircleShape,
        color = if (isMain) MaterialTheme.colorScheme.primaryContainer
        else MaterialTheme.colorScheme.surfaceContainerHighest,
        contentColor = if (isMain) MaterialTheme.colorScheme.onPrimaryContainer
        else MaterialTheme.colorScheme.onSurfaceVariant,
    ) {
        Text(
            text = role,
            style = MaterialTheme.typography.labelSmallEmphasized,
            modifier = Modifier.padding(horizontal = Spacing8, vertical = Spacing4)
        )
    }
}
