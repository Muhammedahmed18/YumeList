package com.axiel7.moelist.ui.details.sections

import com.axiel7.moelist.ui.theme.connectedGridShape
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.CornerSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.axiel7.moelist.R
import com.axiel7.moelist.data.model.media.Character
import com.axiel7.moelist.ui.composables.AppBottomSheet
import com.axiel7.moelist.ui.composables.SkeletonBox
import com.axiel7.moelist.ui.composables.media.MediaPoster
import com.axiel7.moelist.ui.theme.ConnectedGap
import com.axiel7.moelist.ui.theme.ConnectedInnerCorner
import com.axiel7.moelist.ui.theme.ButtonHeightMedium
import com.axiel7.moelist.ui.theme.ShapeExtraSmall
import com.axiel7.moelist.ui.theme.ShapeLargeIncreased
import com.axiel7.moelist.ui.theme.ShapeMedium
import com.axiel7.moelist.ui.theme.SheetPadding
import com.axiel7.moelist.ui.theme.Spacing16
import com.axiel7.moelist.ui.theme.Spacing4
import com.axiel7.moelist.ui.theme.Spacing8
import com.axiel7.moelist.ui.theme.labelAutoSize
import com.axiel7.moelist.utils.CHARACTER_URL
import com.axiel7.moelist.utils.ContextExtensions.openLink
import com.axiel7.moelist.utils.PEOPLE_URL

// Photos of a cast row (MAL's character and people pictures are about 2:3)
private val CastPhotoWidth = 48.dp
private val CastPhotoHeight = 72.dp

/** Characters shown on the details screen; the rest are in the sheet. */
private const val CAST_PREVIEW_COUNT = 5

/**
 * Characters (anime only) beside their voice actors, each on a tile of its own. Characters load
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
            Column(
                modifier = Modifier.padding(horizontal = DetailsHorizontalPadding),
                verticalArrangement = Arrangement.spacedBy(ConnectedGap),
            ) {
                if (characters.isEmpty()) {
                    repeat(CAST_PREVIEW_COUNT) {
                        CastRowPlaceholder(
                            shape = connectedGridShape(it, column = 0, CAST_PREVIEW_COUNT, columns = 1)
                        )
                    }
                } else {
                    val shown = characters.take(CAST_PREVIEW_COUNT)
                    shown.forEachIndexed { index, character ->
                        CastRow(
                            character = character,
                            gap = ConnectedGap,
                            tileColor = MaterialTheme.colorScheme.surfaceContainerLow,
                            startShape = connectedGridShape(index, column = 0, shown.size, columns = 2),
                            endShape = connectedGridShape(index, column = 1, shown.size, columns = 2),
                            rolePill = false,
                        )
                    }
                    if (characters.size > CAST_PREVIEW_COUNT) {
                        FilledTonalButton(
                            onClick = onShowAll,
                            shapes = ButtonDefaults.shapes(),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = Spacing8)
                                .heightIn(min = ButtonHeightMedium),
                        ) {
                            Text(
                                text = stringResource(R.string.see_all),
                                style = MaterialTheme.typography.titleMediumEmphasized,
                            )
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
                    .heightIn(min = ButtonHeightMedium),
            ) {
                Text(
                    text = stringResource(R.string.view_characters),
                    style = MaterialTheme.typography.titleMediumEmphasized,
                )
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
    AppBottomSheet(
        onDismiss = onDismiss,
        title = stringResource(R.string.characters),
        scrollable = false,
    ) {
        // Weighted so a long list scrolls under the header instead of overflowing the sheet
        LazyColumn(
            modifier = Modifier.weight(1f, fill = false),
            contentPadding = PaddingValues(start = SheetPadding, end = SheetPadding, bottom = Spacing16),
            verticalArrangement = Arrangement.spacedBy(ConnectedGap),
        ) {
            itemsIndexed(
                items = characters,
                key = { _, character -> character.node.id },
                contentType = { _, _ -> "character" }
            ) { index, character ->
                CastTiles(
                    character = character,
                    isFirst = index == 0,
                    isLast = index == characters.lastIndex,
                )
            }
        }
    }
}

/** A [CastRow] as two tiles of a grid, as each half opens a page of its own. */
@Composable
private fun CastTiles(
    character: Character,
    isFirst: Boolean,
    isLast: Boolean,
) {
    val outer = ShapeLargeIncreased.topStart
    val inner = CornerSize(ConnectedInnerCorner)
    CastRow(
        character = character,
        gap = ConnectedGap,
        tileColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        startShape = RoundedCornerShape(
            topStart = if (isFirst) outer else inner,
            topEnd = inner,
            bottomEnd = inner,
            bottomStart = if (isLast) outer else inner,
        ),
        endShape = RoundedCornerShape(
            topStart = inner,
            topEnd = if (isFirst) outer else inner,
            bottomEnd = if (isLast) outer else inner,
            bottomStart = inner,
        ),
    )
}

/**
 * The character on the left and its voice actor on the right. Each half opens its own MAL page.
 * Without a voice actor the right half stays empty, so the rows line up.
 */
@Composable
private fun CastRow(
    character: Character,
    modifier: Modifier = Modifier,
    gap: Dp,
    tileColor: Color,
    startShape: Shape,
    endShape: Shape,
    // The role in a pill, or as plain text
    rolePill: Boolean = true,
) {
    val context = LocalContext.current
    val voiceActor = remember(character) { character.mainVoiceActor() }

    Row(
        modifier = modifier
            .fillMaxWidth()
            // Both halves as tall as the taller one, so the whole row can be tapped
            .height(IntrinsicSize.Min),
        horizontalArrangement = Arrangement.spacedBy(gap),
    ) {
        CastMember(
            name = character.fullName(),
            photoUrl = character.node.mainPicture?.medium,
            photoAtEnd = false,
            shape = startShape,
            color = tileColor,
            onClick = { context.openLink(CHARACTER_URL + character.node.id) },
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight(),
        ) {
            val role = character.role?.localized().orEmpty()
            val isMain = character.role == Character.Role.MAIN
            if (rolePill) CharacterRolePill(role = role, isMain = isMain)
            else if (role.isNotEmpty()) Text(
                text = role,
                style = MaterialTheme.typography.labelMedium,
                color = if (isMain) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                softWrap = false,
                autoSize = labelAutoSize(MaterialTheme.typography.labelMedium),
            )
        }
        if (voiceActor != null) {
            CastMember(
                name = voiceActor.node.fullName(),
                photoUrl = voiceActor.node.mainPicture?.medium,
                photoAtEnd = true,
                shape = endShape,
                color = tileColor,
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
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .background(tileColor, endShape)
            )
        }
    }
}

/** One half of a [CastRow]: a photo beside the name, with [supporting] under the name. */
@Composable
private fun CastMember(
    name: String,
    photoUrl: String?,
    photoAtEnd: Boolean,
    shape: Shape,
    color: Color,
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
            .clip(shape)
            .background(color)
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
private fun CastRowPlaceholder(shape: Shape) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surfaceContainerLow, shape)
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
            maxLines = 1,
            softWrap = false,
            autoSize = labelAutoSize(MaterialTheme.typography.labelSmallEmphasized),
            modifier = Modifier.padding(horizontal = Spacing8, vertical = Spacing4)
        )
    }
}
