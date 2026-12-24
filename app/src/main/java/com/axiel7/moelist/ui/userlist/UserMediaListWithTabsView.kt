package com.axiel7.moelist.ui.userlist

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.axiel7.moelist.data.model.media.ListStatus
import com.axiel7.moelist.data.model.media.ListStatus.Companion.listStatusValues
import com.axiel7.moelist.data.model.media.MediaType
import com.axiel7.moelist.ui.base.TabRowItem
import com.axiel7.moelist.ui.base.navigation.NavActionManager
import com.axiel7.moelist.ui.composables.ProvideSnackbarOffset
import com.axiel7.moelist.ui.editmedia.EditMediaSheet
import com.axiel7.moelist.ui.theme.Spacing4
import com.axiel7.moelist.ui.theme.Spacing8
import com.axiel7.moelist.ui.userlist.composables.MediaListFormatSheet
import com.axiel7.moelist.ui.userlist.composables.MediaListSortDialog
import com.axiel7.moelist.ui.userlist.composables.StatusPickerSheet
import com.axiel7.moelist.ui.userlist.composables.StatusTabRow
import com.axiel7.moelist.ui.userlist.composables.UserMediaListControlBar
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.launch
import org.koin.androidx.compose.koinViewModel
import org.koin.core.parameter.parametersOf

/** Height of the extended floating button plus its margin. */
private val FabClearance = 72.dp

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
    var showEditSheet by rememberSaveable { mutableStateOf(false) }
    var showStatusSheet by remember { mutableStateOf(false) }

    // The sheet belongs to one tab: close it when the tab changes. Recreating the activity is
    // not a change
    var editSheetPage by rememberSaveable { mutableIntStateOf(pagerState.currentPage) }
    LaunchedEffect(pagerState) {
        snapshotFlow { pagerState.currentPage }.collect { page ->
            if (page != editSheetPage) {
                showEditSheet = false
                editSheetPage = page
            }
        }
    }

    // The floating status button covers the list's bottom end: keep the last row and the
    // snackbars clear of it
    val fabClearance = if (useListTabs) 0.dp else FabClearance
    ProvideSnackbarOffset(bottom = fabClearance)
    // The list scrolls under the floating navigation bar, so its end has to clear that too
    val listContentPadding = PaddingValues(
        top = Spacing8,
        bottom = fabClearance + padding.calculateBottomPadding(),
    )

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
    ) { _ ->
        // No bottom padding here: listContentPadding has it
        Column(
            modifier = Modifier.statusBarsPadding()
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
                StatusPickerSheet(
                    statuses = tabRowItems.map { it.value },
                    selected = currentListStatus,
                    onSelect = { status ->
                        val page = tabRowItems.indexOfFirst { it.value == status }
                        scope.launch { pagerState.animateScrollToPage(page) }
                    },
                    onDismiss = { showStatusSheet = false },
                )
            }

            HorizontalPager(
                state = pagerState,
                modifier = Modifier.fillMaxSize(),
                key = { tabRowItems[it].value }
            ) { page ->
                val currentPage = pagerState.currentPage
                val listStatus = tabRowItems[page].value
                val viewModel: UserMediaListViewModel = koinViewModel(
                    key = "${mediaType.name}_${listStatus.name}",
                    parameters = { parametersOf(mediaType, listStatus) }
                )
                val uiState by viewModel.uiState.collectAsStateWithLifecycle()

                if (showEditSheet && uiState.mediaInfo != null && page == currentPage) {
                    EditMediaSheet(
                        mediaInfo = uiState.mediaInfo!!,
                        myListStatus = uiState.myListStatus,
                        onEdited = { status, removed ->
                            showEditSheet = false
                            viewModel.onChangeItemMyListStatus(status, removed)
                        },
                        onDismissed = { showEditSheet = false }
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
                        LoadingPlaceholder(
                            isCompactScreen = isCompactScreen,
                            contentPadding = listContentPadding,
                            // Fills the page, so a short tablet grid isn't centred in the pager
                            modifier = Modifier.fillMaxSize(),
                        )
                    }
                    // Shows placeholders by itself while the saved sort is being read
                    else -> {
                        UserMediaListView(
                            uiState = uiState,
                            event = viewModel,
                            navActionManager = navActionManager,
                            isCompactScreen = isCompactScreen,
                            contentPadding = listContentPadding,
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
