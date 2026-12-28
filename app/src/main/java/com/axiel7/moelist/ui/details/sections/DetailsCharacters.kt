package com.axiel7.moelist.ui.details.sections

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.axiel7.moelist.R
import com.axiel7.moelist.data.model.media.Character
import com.axiel7.moelist.ui.composables.SheetHeader
import com.axiel7.moelist.ui.composables.SkeletonBox
import com.axiel7.moelist.ui.composables.media.MediaPoster
import com.axiel7.moelist.ui.theme.MinTouchTarget
import com.axiel7.moelist.ui.theme.ShapeExtraSmall
import com.axiel7.moelist.ui.theme.ShapeMedium
import com.axiel7.moelist.ui.theme.ShapePoster
import com.axiel7.moelist.ui.theme.Spacing16
import com.axiel7.moelist.ui.theme.Spacing4
import com.axiel7.moelist.ui.theme.Spacing8
import com.axiel7.moelist.utils.CHARACTER_URL
import com.axiel7.moelist.utils.ContextExtensions.openLink
import com.axiel7.moelist.utils.PEOPLE_URL

// Photos of a cast row (MAL's character and people pictures are about 2:3)
private val CastPhotoWidth = 48.dp
private val CastPhotoHeight = 72.dp

/** Characters shown on the details screen; the rest are in the sheet. */
private const val CAST_PREVIEW_COUNT = 5

/**
 * Characters (anime only) in a rounded section card, each with its voice actor. Characters load
 * on demand unless the "load characters" setting is on. Only the first few are listed here.
 *
 * @param onShowAll opens the sheet with every character. It lives at the screen level, so it isn't
 * dismissed when this section scrolls out of the list
 */
@Composable
fun DetailsCharacters(
    characters: List<Character>,
    isLoading: Boolean,
    hasLoaded: Boolean,
    onLoadCharacters: () -> Unit,
    onShowAll: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier) {
        DetailsSectionTitle(text = stringResource(R.string.characters))
        if (characters.isNotEmpty() || isLoading) {
            DetailsSectionCard(contentPadding = PaddingValues(Spacing8)) {
                if (characters.isEmpty()) {
                    repeat(CAST_PREVIEW_COUNT) { CastRowPlaceholder() }
                } else {
                    characters.take(CAST_PREVIEW_COUNT).forEach { CastRow(character = it) }
                    if (characters.size > CAST_PREVIEW_COUNT) {
                        FilledTonalButton(
                            onClick = onShowAll,
                            shapes = ButtonDefaults.shapes(),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(Spacing8)
                                .heightIn(min = MinTouchTarget),
                        ) {
                            Text(text = stringResource(R.string.see_all))
                        }
                    }
                }
            }
        } else if (hasLoaded) {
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

/** Bottom sheet listing every loaded character with its voice actor. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CharactersSheet(
    characters: List<Character>,
    onDismiss: () -> Unit,
) {
    // Owned here (not hoisted), so every open starts from Hidden
    val sheetState = rememberBottomSheetState(
        initialValue = SheetValue.Hidden,
        enabledValues = remember { setOf(SheetValue.Hidden, SheetValue.Expanded) },
    )

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
    ) {
        SheetHeader(
            title = stringResource(R.string.characters),
            contentPadding = PaddingValues(start = Spacing16, end = Spacing16, bottom = Spacing8),
            style = MaterialTheme.typography.titleMediumEmphasized,
        )
        // Weighted so a long list scrolls under the header instead of overflowing the sheet
        LazyColumn(
            modifier = Modifier.weight(1f, fill = false),
            contentPadding = PaddingValues(start = Spacing8, end = Spacing8, bottom = Spacing16),
        ) {
            items(
                items = characters,
                key = { it.node.id },
                contentType = { "character" }
            ) { character ->
                CastRow(character = character)
            }
        }
    }
}

/**
 * The character on the left and its voice actor on the right. Each half opens its own MAL page.
 * Without a voice actor the right half stays empty, so the rows line up.
 */
@Composable
private fun CastRow(
    character: Character,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val voiceActor = remember(character) { character.mainVoiceActor() }

    Row(
        modifier = modifier
            .fillMaxWidth()
            // Both halves as tall as the taller one, so the whole row can be tapped
            .height(IntrinsicSize.Min),
    ) {
        CastMember(
            name = character.fullName(),
            photoUrl = character.node.mainPicture?.medium,
            photoAtEnd = false,
            onClick = { context.openLink(CHARACTER_URL + character.node.id) },
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight(),
        ) {
            CharacterRolePill(
                role = character.role?.localized().orEmpty(),
                isMain = character.role == Character.Role.MAIN
            )
        }
        if (voiceActor != null) {
            CastMember(
                name = voiceActor.node.fullName(),
                photoUrl = voiceActor.node.mainPicture?.medium,
                photoAtEnd = true,
                onClick = { context.openLink(PEOPLE_URL + voiceActor.node.id) },
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
            ) {
                if (!voiceActor.language.isNullOrBlank()) {
                    Text(
                        text = voiceActor.language,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.End,
                    )
                }
            }
        } else {
            Box(modifier = Modifier.weight(1f))
        }
    }
}

/** One half of a [CastRow]: a photo beside the name, with [supporting] under the name. */
@Composable
private fun CastMember(
    name: String,
    photoUrl: String?,
    photoAtEnd: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    supporting: @Composable () -> Unit,
) {
    @Composable
    fun Photo() {
        MediaPoster(
            url = photoUrl,
            shape = ShapeMedium,
            modifier = Modifier.size(width = CastPhotoWidth, height = CastPhotoHeight)
        )
    }

    Row(
        modifier = modifier
            .clip(ShapePoster)
            .clickable(onClick = onClick)
            .padding(Spacing8),
        horizontalArrangement = Arrangement.spacedBy(Spacing8),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (!photoAtEnd) Photo()
        Column(
            modifier = Modifier.weight(1f),
            horizontalAlignment = if (photoAtEnd) Alignment.End else Alignment.Start,
            verticalArrangement = Arrangement.spacedBy(Spacing4),
        ) {
            Text(
                text = name,
                style = MaterialTheme.typography.labelLargeEmphasized,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = if (photoAtEnd) TextAlign.End else TextAlign.Start,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            supporting()
        }
        if (photoAtEnd) Photo()
    }
}

/** Loading skeleton with the same layout as [CastRow]. */
@Composable
private fun CastRowPlaceholder() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(Spacing8),
        horizontalArrangement = Arrangement.spacedBy(Spacing8),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        SkeletonBox(
            modifier = Modifier.size(width = CastPhotoWidth, height = CastPhotoHeight),
            shape = ShapeMedium,
        )
        Row(
            modifier = Modifier.weight(1f),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            repeat(2) {
                SkeletonBox(
                    modifier = Modifier.size(width = 72.dp, height = 12.dp),
                    shape = ShapeExtraSmall,
                )
            }
        }
        SkeletonBox(
            modifier = Modifier.size(width = CastPhotoWidth, height = CastPhotoHeight),
            shape = ShapeMedium,
        )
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
