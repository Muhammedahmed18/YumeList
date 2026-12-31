package com.axiel7.moelist.ui.ranking

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.ButtonGroupDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ToggleButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import com.axiel7.moelist.R
import com.axiel7.moelist.data.model.media.MediaType
import com.axiel7.moelist.data.model.media.RankingType
import com.axiel7.moelist.data.model.media.RankingType.Companion.rankingAnimeValues
import com.axiel7.moelist.data.model.media.RankingType.Companion.rankingMangaValues
import com.axiel7.moelist.ui.base.navigation.NavActionManager
import com.axiel7.moelist.ui.composables.DefaultScaffoldWithTopAppBar
import com.axiel7.moelist.ui.composables.sheetButtonShapes
import com.axiel7.moelist.ui.composables.sheetToggleColors
import com.axiel7.moelist.ui.ranking.list.MediaRankingListView
import com.axiel7.moelist.ui.theme.ButtonHeightMedium
import com.axiel7.moelist.ui.theme.ScreenPadding
import com.axiel7.moelist.ui.theme.Spacing8

@Composable
fun MediaRankingView(
    mediaType: MediaType,
    isCompactScreen: Boolean,
    navActionManager: NavActionManager,
) {
    val rankingTypes = if (mediaType == MediaType.ANIME) rankingAnimeValues else rankingMangaValues
    var selectedType by rememberSaveable { mutableStateOf(rankingTypes.first()) }
    // Keeps each ranking's scroll position while another one is shown
    val stateHolder = rememberSaveableStateHolder()

    DefaultScaffoldWithTopAppBar(
        title = stringResource(
            if (mediaType == MediaType.ANIME) R.string.anime_ranking
            else R.string.manga_ranking
        ),
        navigateBack = navActionManager::goBack,
        contentWindowInsets = WindowInsets.systemBars
            .only(WindowInsetsSides.Horizontal)
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            RankingTypeSelector(
                types = rankingTypes,
                selected = selectedType,
                onSelect = { selectedType = it },
            )
            Box(modifier = Modifier.weight(1f)) {
                stateHolder.SaveableStateProvider(selectedType.name) {
                    MediaRankingListView(
                        mediaType = mediaType,
                        rankingType = selectedType,
                        isCompactScreen = isCompactScreen,
                        navActionManager = navActionManager,
                    )
                }
            }
        }
    }
}

/**
 * The ranking categories as connected toggle buttons. Each is as wide as its label, so the row
 * scrolls on narrow screens or with large fonts instead of cutting names off.
 */
@Composable
private fun RankingTypeSelector(
    types: Array<RankingType>,
    selected: RankingType,
    onSelect: (RankingType) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = ScreenPadding, vertical = Spacing8)
            .selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(ButtonGroupDefaults.ConnectedSpaceBetween),
    ) {
        types.forEachIndexed { index, type ->
            ToggleButton(
                checked = selected == type,
                onCheckedChange = { onSelect(type) },
                shapes = sheetButtonShapes(index, types.size),
                colors = sheetToggleColors(),
                modifier = Modifier
                    .heightIn(min = ButtonHeightMedium)
                    .semantics { role = Role.RadioButton },
            ) {
                Text(
                    text = stringResource(type.stringRes),
                    style = MaterialTheme.typography.titleSmallEmphasized,
                    maxLines = 1,
                )
            }
        }
    }
}
