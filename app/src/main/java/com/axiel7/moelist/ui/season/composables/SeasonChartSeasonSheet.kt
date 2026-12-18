package com.axiel7.moelist.ui.season.composables

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ButtonGroupDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.ToggleButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.axiel7.moelist.R
import com.axiel7.moelist.data.model.anime.Season
import com.axiel7.moelist.data.model.anime.StartSeason
import com.axiel7.moelist.ui.composables.connectedButtonShapes
import com.axiel7.moelist.ui.composables.GroupLabel
import com.axiel7.moelist.ui.composables.LargeActionButton
import com.axiel7.moelist.ui.composables.SheetHeader
import com.axiel7.moelist.ui.icons.Icons
import com.axiel7.moelist.ui.icons.automirrored.rounded.ArrowForward
import com.axiel7.moelist.ui.icons.rounded.Today
import com.axiel7.moelist.ui.season.SeasonChartUiState
import com.axiel7.moelist.utils.SeasonCalendar
import com.axiel7.moelist.ui.theme.IconSizeMedium
import com.axiel7.moelist.ui.theme.Spacing24
import com.axiel7.moelist.ui.theme.Spacing16
import com.axiel7.moelist.ui.theme.Spacing8
import com.axiel7.moelist.ui.theme.Spacing4

private val SeasonButtonMinHeight = 64.dp

/**
 * "Jump to season": opened from the season name on the floating toolbar.
 *
 * - The four seasons as a connected button group, a scrolling row of years, and a "Current"
 *   shortcut in the header (loads the current season straight away).
 * - The button at the bottom names the target ("Go to Fall 2015") and loads it. It's only
 *   enabled when the picked season differs from the one on screen.
 *
 * @param current the season currently shown
 * @param onSelect called with the season to load; the caller closes the sheet
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SeasonChartSeasonSheet(
    current: StartSeason,
    onSelect: (StartSeason) -> Unit,
    onDismiss: () -> Unit,
    sheetState: SheetState,
) {
    var draftSeason by rememberSaveable { mutableStateOf(current.season) }
    var draftYear by rememberSaveable { mutableStateOf(current.year) }
    val draft = StartSeason(year = draftYear, season = draftSeason)
    val isShowingCurrent = current == SeasonCalendar.currentStartSeason

    val years = SeasonChartUiState.years
    val yearListState = rememberLazyListState()
    // Open with the picked year roughly in the middle of the row
    LaunchedEffect(Unit) {
        val index = years.indexOf(current.year)
        if (index != -1) yearListState.scrollToItem((index - 2).coerceAtLeast(0))
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                // Landscape and large fonts: the action button must stay reachable
                .verticalScroll(rememberScrollState())
                .padding(horizontal = Spacing16)
                .padding(bottom = Spacing16)
        ) {
            SheetHeader(
                title = stringResource(R.string.season),
                action = if (!isShowingCurrent) {
                    {
                        TextButton(
                            onClick = { onSelect(SeasonCalendar.currentStartSeason) },
                            shapes = ButtonDefaults.shapes(),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Today,
                                contentDescription = null,
                                modifier = Modifier.size(ButtonDefaults.IconSize)
                            )
                            Spacer(Modifier.width(ButtonDefaults.IconSpacing))
                            Text(text = stringResource(R.string.current_season))
                        }
                    }
                } else null,
            )

            // ── Season ───────────────────────────────────────────────────────
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .selectableGroup(),
                horizontalArrangement = Arrangement.spacedBy(ButtonGroupDefaults.ConnectedSpaceBetween)
            ) {
                val seasons = Season.entries
                seasons.forEachIndexed { index, season ->
                    ToggleButton(
                        checked = draftSeason == season,
                        onCheckedChange = { draftSeason = season },
                        shapes = connectedButtonShapes(index, seasons.size),
                        contentPadding = PaddingValues(horizontal = Spacing4, vertical = Spacing8),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = SeasonButtonMinHeight)
                            // A one-of-several choice: TalkBack reads "radio button"
                            .semantics { role = Role.RadioButton }
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                painter = painterResource(season.icon),
                                contentDescription = null,
                                modifier = Modifier.size(IconSizeMedium)
                            )
                            Spacer(Modifier.height(Spacing4))
                            Text(
                                text = season.localized(),
                                style = MaterialTheme.typography.labelMedium,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }
                }
            }

            // ── Year ─────────────────────────────────────────────────────────
            GroupLabel(stringResource(R.string.year))

            LazyRow(
                state = yearListState,
                horizontalArrangement = Arrangement.spacedBy(Spacing8),
                modifier = Modifier
                    .fillMaxWidth()
                    .selectableGroup()
            ) {
                items(years, key = { it }) { year ->
                    ToggleButton(
                        checked = draftYear == year,
                        onCheckedChange = { draftYear = year },
                        modifier = Modifier.semantics { role = Role.RadioButton },
                        // Default shapes: a round pill that squishes on press
                    ) {
                        Text(text = year.toString())
                    }
                }
            }

            Spacer(Modifier.height(Spacing24))

            LargeActionButton(
                text = draft.seasonYearText(),
                onClick = { onSelect(draft) },
                enabled = draft != current,
                trailingIcon = {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = null,
                    )
                },
            )
        }
    }
}
