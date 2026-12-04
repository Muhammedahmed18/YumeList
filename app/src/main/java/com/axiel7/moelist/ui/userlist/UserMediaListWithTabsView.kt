package com.axiel7.moelist.ui.userlist

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.axiel7.moelist.R
import com.axiel7.moelist.data.model.media.ListStatus.Companion.listStatusValues
import com.axiel7.moelist.data.model.media.MediaType
import com.axiel7.moelist.ui.base.TabRowItem
import com.axiel7.moelist.ui.base.navigation.NavActionManager
import com.axiel7.moelist.ui.editmedia.EditMediaSheet
import com.axiel7.moelist.ui.icons.Icons
import com.axiel7.moelist.ui.icons.rounded.Check
import com.axiel7.moelist.ui.userlist.composables.MediaListFormatSheet
import com.axiel7.moelist.ui.userlist.composables.MediaListItemShimmer
import com.axiel7.moelist.ui.userlist.composables.MediaListSortDialog
import com.axiel7.moelist.ui.userlist.composables.StatusTabRow
import com.axiel7.moelist.ui.userlist.composables.UserMediaListControlBar
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.launch
import org.koin.androidx.compose.koinViewModel
import org.koin.core.parameter.parametersOf
import com.axiel7.moelist.ui.theme.IconSizeMedium
import com.axiel7.moelist.ui.theme.Spacing32
import com.axiel7.moelist.ui.theme.Spacing16
import com.axiel7.moelist.ui.theme.Spacing12
import com.axiel7.moelist.ui.theme.Spacing8
import com.axiel7.moelist.ui.theme.Spacing4
import com.axiel7.moelist.ui.theme.ShapeLargeIncreased
import com.axiel7.moelist.data.model.media.ListStatus

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UserMediaListWithTabsView(
    mediaType: MediaType,
    isCompactScreen: Boolean,
    navActionManager: NavActionManager,
    padding: PaddingValues,
    useListTabs: Boolean = true,
    onSortClickTrigger: (() -> Unit) -> Unit = {},
    // Status to open on (e.g. tapping "Completed" on Profile); null = the first one
    initialStatus: ListStatus? = null,
) {
    val scope = rememberCoroutineScope()
    val haptic = LocalHapticFeedback.current
    val density = LocalDensity.current
    val tabRowItems = remember {
        listStatusValues(mediaType)
            .map {
                TabRowItem(value = it, title = it.stringRes)
            }.toTypedArray()
    }

    val pagerState = rememberPagerState(
        initialPage = tabRowItems.indexOfFirst { it.value == initialStatus }.coerceAtLeast(0)
    ) { tabRowItems.size }
    val editSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = false)
    val statusSheetState = rememberModalBottomSheetState()
    var showEditSheet by remember { mutableStateOf(false) }
    var showStatusSheet by remember { mutableStateOf(false) }

    fun hideEditSheet(onComplete: () -> Unit = {}) {
        scope.launch { editSheetState.hide() }.invokeOnCompletion {
            showEditSheet = false
            onComplete()
        }
    }

    val systemBarsPadding = WindowInsets.systemBars.asPaddingValues()

    LaunchedEffect(pagerState) {
        // The first value is the page the screen opens on, not a change
        snapshotFlow { pagerState.settledPage }.drop(1).collect {
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        }
    }

    // Shared ViewModel key to sync triggers with the active Pager page
    val currentListStatus = tabRowItems[pagerState.currentPage].value
    val currentViewModel: UserMediaListViewModel = koinViewModel(
        key = "${mediaType.name}_${currentListStatus.name}",
        parameters = { parametersOf(mediaType, currentListStatus) }
    )
    val currentUiState by currentViewModel.uiState.collectAsStateWithLifecycle()

    // Register the sort click action to be triggered from outside (the top bar)
    LaunchedEffect(currentViewModel) {
        onSortClickTrigger {
            if (currentUiState.listSort != null) {
                currentViewModel.toggleSortDialog(true)
            }
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        // Same page colour as Home (surface), so switching tabs doesn't flash between two whites
        containerColor = MaterialTheme.colorScheme.surface,
        contentWindowInsets = with(density) {
            WindowInsets(bottom = padding.calculateBottomPadding().roundToPx())
        },
        floatingActionButton = {
            if (!useListTabs) {
                ExtendedFloatingActionButton(
                    onClick = { showStatusSheet = true },
                    icon = {
                        Icon(
                            imageVector = currentListStatus.icon,
                            contentDescription = null,
                        )
                    },
                    text = { Text(currentListStatus.localized()) },
                )
            }
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .statusBarsPadding()
                .padding(bottom = innerPadding.calculateBottomPadding())
        ) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                // Matches the page colour above
                color = MaterialTheme.colorScheme.surface,
            ) {
                Column {
                    if (useListTabs) {
                        // M3 Expressive status selector (toggle buttons), synced with the pager
                        StatusTabRow(
                            tabs = tabRowItems,
                            pagerState = pagerState,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = Spacing8, bottom = Spacing4),
                        )
                    }

                    UserMediaListControlBar(
                        uiState = currentUiState,
                        event = currentViewModel
                    )
                }
            }

            if (currentUiState.openSortDialog && currentUiState.listSort != null) {
                MediaListSortDialog(
                    uiState = currentUiState,
                    event = currentViewModel
                )
            }

            if (currentUiState.openFormatSheet) {
                MediaListFormatSheet(
                    uiState = currentUiState,
                    event = currentViewModel
                )
            }

            if (!useListTabs && showStatusSheet) {
                ModalBottomSheet(
                    onDismissRequest = { showStatusSheet = false },
                    sheetState = statusSheetState,
                    // Default sheet shape and colour, like every other sheet in the app
                    dragHandle = { BottomSheetDefaults.DragHandle() },
                ) {
                    Text(
                        text = stringResource(R.string.status),
                        style = MaterialTheme.typography.titleMediumEmphasized,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(horizontal = 28.dp, vertical = Spacing16),
                    )
                    tabRowItems.forEachIndexed { index, item ->
                        val isSelected = pagerState.currentPage == index
                        val rowBg by animateColorAsState(
                            targetValue = if (isSelected)
                                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
                            else
                                Color.Transparent,
                            label = "status_bg_$index",
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = Spacing12, vertical = Spacing4)
                                .clip(ShapeLargeIncreased)
                                .background(rowBg)
                                // Radio semantics: TalkBack reads which status is selected
                                .selectable(
                                    selected = isSelected,
                                    role = Role.RadioButton,
                                ) {
                                    // The haptic comes when the pager settles on the new page
                                    scope.launch { pagerState.animateScrollToPage(index) }
                                    showStatusSheet = false
                                }
                                .padding(horizontal = Spacing16, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(Spacing16),
                        ) {
                            Icon(
                                imageVector = item.value.icon,
                                contentDescription = null,
                                tint = if (isSelected) MaterialTheme.colorScheme.primary
                                       else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(IconSizeMedium),
                            )
                            Text(
                                text = item.value.localized(),
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                                color = if (isSelected) MaterialTheme.colorScheme.primary
                                        else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.weight(1f),
                            )
                            if (isSelected) {
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(IconSizeMedium),
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(Spacing32))
                }
            }

            HorizontalPager(
                state = pagerState,
                modifier = Modifier.fillMaxSize(),
                beyondViewportPageCount = 1,
                key = { tabRowItems[it].value }
            ) { page ->
                val currentPage = pagerState.currentPage
                val listStatus = tabRowItems[page].value
                val viewModel: UserMediaListViewModel = koinViewModel(
                    key = "${mediaType.name}_${listStatus.name}",
                    parameters = { parametersOf(mediaType, listStatus) }
                )
                val uiState by viewModel.uiState.collectAsStateWithLifecycle()

                LaunchedEffect(currentPage) {
                    showEditSheet = false
                }

                if (showEditSheet && uiState.mediaInfo != null && page == currentPage) {
                    EditMediaSheet(
                        sheetState = editSheetState,
                        mediaInfo = uiState.mediaInfo!!,
                        myListStatus = uiState.myListStatus,
                        onEdited = { status, removed ->
                            hideEditSheet {
                                viewModel.onChangeItemMyListStatus(status, removed)
                            }
                        },
                        onDismissed = { hideEditSheet() }
                    )
                }

                LaunchedEffect(uiState.randomId) {
                    uiState.randomId?.let { id ->
                        navActionManager.toMediaDetails(uiState.mediaType, id)
                        viewModel.onRandomIdOpen()
                    }
                }

                when {
                    uiState.isLoadingRandom -> {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(top = Spacing8, bottom = Spacing16),
                            userScrollEnabled = false
                        ) {
                            items(3) {
                                MediaListItemShimmer()
                            }
                        }
                    }
                    // Shows placeholders by itself while the saved sort is being read
                    else -> {
                        UserMediaListView(
                            uiState = uiState,
                            event = viewModel,
                            navActionManager = navActionManager,
                            isCompactScreen = isCompactScreen,
                            contentPadding = PaddingValues(top = Spacing8),
                            onShowEditSheet = { item ->
                                viewModel.onItemSelected(item)
                                showEditSheet = true
                            },
                        )
                    }
                }
            }
        }
    }
}
