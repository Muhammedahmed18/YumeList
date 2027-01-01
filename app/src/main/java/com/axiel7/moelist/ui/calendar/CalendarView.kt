package com.axiel7.moelist.ui.calendar

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.ButtonGroupDefaults
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ToggleButton
import androidx.compose.material3.ToggleButtonDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.compose.dropUnlessResumed
import com.axiel7.moelist.R
import com.axiel7.moelist.data.model.media.MediaType
import com.axiel7.moelist.data.model.media.WeekDay
import com.axiel7.moelist.ui.base.navigation.NavActionManager
import com.axiel7.moelist.ui.composables.EmptyState
import com.axiel7.moelist.ui.composables.ErrorState
import com.axiel7.moelist.ui.composables.YumeListPullToRefreshBox
import com.axiel7.moelist.ui.composables.DefaultScaffoldWithTopAppBar
import com.axiel7.moelist.ui.composables.PosterSection
import com.axiel7.moelist.ui.composables.media.AiringTimePill
import com.axiel7.moelist.ui.composables.media.MEDIA_POSTER_SMALL_WIDTH
import com.axiel7.moelist.ui.composables.media.MediaItemVertical
import com.axiel7.moelist.ui.composables.media.MediaItemVerticalPlaceholder
import com.axiel7.moelist.ui.composables.posterSharedKey
import com.axiel7.moelist.ui.composables.rememberLoadErrorState
import com.axiel7.moelist.ui.composables.sheetButtonShapes
import com.axiel7.moelist.ui.composables.sheetToggleColors
import com.axiel7.moelist.ui.icons.Icons
import com.axiel7.moelist.ui.icons.outlined.CloudOff
import com.axiel7.moelist.ui.icons.outlined.EventBusy
import com.axiel7.moelist.ui.theme.ScreenPadding
import com.axiel7.moelist.ui.theme.Spacing12
import com.axiel7.moelist.ui.theme.Spacing16
import com.axiel7.moelist.ui.theme.Spacing4
import com.axiel7.moelist.ui.theme.Spacing8
import com.axiel7.moelist.ui.theme.Spacing2
import com.axiel7.moelist.ui.theme.MoeListTheme
import com.axiel7.moelist.utils.SeasonCalendar
import java.time.DayOfWeek
import java.time.format.TextStyle
import java.util.Locale
import kotlinx.coroutines.launch
import org.koin.androidx.compose.koinViewModel

@Composable
fun CalendarView(
    navActionManager: NavActionManager
) {
    val viewModel: CalendarViewModel = koinViewModel()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    CalendarContent(
        uiState = uiState,
        event = viewModel,
        navActionManager = navActionManager,
    )
}

@Composable
private fun CalendarContent(
    uiState: CalendarUiState,
    event: CalendarEvent?,
    navActionManager: NavActionManager,
) {
    // Full-screen error stays until Retry (snackbar only when content is already showing)
    val loadError = rememberLoadErrorState(
        message = uiState.message,
        hasContent = uiState.hasContent,
        onMessageConsumed = { event?.onMessageDisplayed() },
        onRetry = { event?.refresh() },
    )

    DefaultScaffoldWithTopAppBar(
        title = stringResource(R.string.calendar),
        navigateBack = dropUnlessResumed { navActionManager.goBack() },
        contentWindowInsets = WindowInsets.systemBars
            .only(WindowInsetsSides.Horizontal)
    ) { padding ->
        val today = SeasonCalendar.currentWeekday
        val pagerState = rememberPagerState(initialPage = today.ordinal) { WeekDay.entries.size }
        val scope = rememberCoroutineScope()

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            CalendarDaySelector(
                selectedIndex = pagerState.currentPage,
                today = today,
                onSelect = { index -> scope.launch { pagerState.animateScrollToPage(index) } },
            )
            if (loadError.value != null && !uiState.hasContent) {
                ErrorState(
                    icon = Icons.Outlined.CloudOff,
                    scrollable = true,
                    message = loadError.value,
                    onAction = {
                        loadError.value = null
                        event?.refresh()
                    }
                )
            } else YumeListPullToRefreshBox(
                isRefreshing = uiState.isLoading && uiState.hasContent,
                onRefresh = { event?.refresh() },
                modifier = Modifier.fillMaxSize(),
            ) {
                // Swiping between days still works; the selector follows the pager
                HorizontalPager(
                    state = pagerState,
                    modifier = Modifier.fillMaxSize(),
                    key = { it }
                ) { page ->
                    val weekday = page + 1
                    val weekAnime = uiState.weekAnime(weekday)
                    // distinctBy: a repeated id would crash a keyed grid
                    val anime = remember(weekAnime) { weekAnime.distinctBy { it.node.id } }
                    if (anime.isEmpty() && !uiState.isLoading) {
                        EmptyState(
                            icon = Icons.Outlined.EventBusy,
                            title = stringResource(R.string.calendar_empty_title),
                            description = stringResource(R.string.calendar_empty_desc),
                            // So pull to refresh works on an empty day too
                            scrollable = true,
                        )
                    } else LazyVerticalGrid(
                        columns = GridCells.Adaptive(
                            minSize = if (LocalDensity.current.fontScale > WIDE_POSTERS_FONT_SCALE) WidePosterWidth
                            else MEDIA_POSTER_SMALL_WIDTH.dp
                        ),
                        modifier = Modifier.fillMaxHeight(),
                        contentPadding = PaddingValues(
                            start = ScreenPadding,
                            top = Spacing8,
                            end = ScreenPadding,
                            bottom = WindowInsets.navigationBars.asPaddingValues()
                                .calculateBottomPadding() + Spacing16
                        ),
                        verticalArrangement = Arrangement.spacedBy(Spacing16),
                        horizontalArrangement = Arrangement.spacedBy(Spacing12)
                    ) {
                        items(
                            items = anime,
                            key = { it.node.id },
                            contentType = { "media" }
                        ) { item ->
                            val posterKey = posterSharedKey(PosterSection.CALENDAR, MediaType.ANIME, item.node.id)
                            val airTime = remember(item.node.broadcast) {
                                item.node.broadcast?.localStartTime()
                            }
                            MediaItemVertical(
                                imageUrl = item.node.mainPicture?.large,
                                posterKey = posterKey,
                                title = item.node.userPreferredTitle(),
                                status = item.node.myListStatus?.status,
                                // Fills its column
                                posterWidth = null,
                                posterOverlay = {
                                    AiringTimePill(
                                        time = airTime ?: stringResource(R.string.time_unknown),
                                        modifier = Modifier
                                            .align(Alignment.BottomStart)
                                            .padding(Spacing8)
                                    )
                                },
                                minLines = 2,
                                onClick = dropUnlessResumed {
                                    navActionManager.toMediaDetails(
                                        MediaType.ANIME,
                                        item.node.id,
                                        posterUrl = item.node.mainPicture?.large,
                                        posterKey = posterKey,
                                        title = item.node.userPreferredTitle(),
                                        secondaryTitle = item.node.secondaryTitle(),
                                    )
                                }
                            )
                        }
                        // A refresh keeps the titles and has its own indicator
                        if (uiState.isLoading && !uiState.hasContent) {
                            items(10) {
                                MediaItemVerticalPlaceholder(posterWidth = null)
                            }
                        }
                    }
                }//:HorizontalPager
            }//:PullToRefresh
        }//:Column
    }//:Scaffold
}

/**
 * M3 Expressive day selector: the seven days as a connected button group (one row, no
 * scrolling). The selected day is filled and morphs into a pill; today keeps a tonal
 * container and a dot, so it stands out even when another day is selected.
 */
@Composable
private fun CalendarDaySelector(
    selectedIndex: Int,
    today: WeekDay,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val days = WeekDay.entries
    val todayLabel = stringResource(R.string.today)
    val locale = Locale.getDefault()

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = ScreenPadding, vertical = Spacing8)
            .selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(ButtonGroupDefaults.ConnectedSpaceBetween)
    ) {
        days.forEachIndexed { index, day ->
            val isToday = day == today
            val fullName = stringResource(day.stringRes)
            // Short localized name ("Mon", "lun."), WeekDay follows DayOfWeek order (Monday first)
            val shortName = remember(day, locale) {
                DayOfWeek.of(day.ordinal + 1).getDisplayName(TextStyle.SHORT, locale)
            }
            ToggleButton(
                checked = selectedIndex == index,
                onCheckedChange = { onSelect(index) },
                shapes = sheetButtonShapes(index, days.size),
                colors = if (isToday) {
                    ToggleButtonDefaults.colors(
                        containerColor = MaterialTheme.colorScheme.secondaryContainer,
                        contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                    )
                } else sheetToggleColors(),
                contentPadding = PaddingValues(horizontal = Spacing2),
                modifier = Modifier
                    .weight(1f)
                    .height(DaySelectorHeight)
                    .semantics {
                        role = Role.RadioButton
                        contentDescription = if (isToday) "$fullName, $todayLabel" else fullName
                    }
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = shortName,
                        style = MaterialTheme.typography.titleSmallEmphasized,
                        maxLines = 1,
                        softWrap = false,
                        // All seven days fit in one row: a large font gets smaller, not cut off
                        autoSize = TextAutoSize.StepBased(
                            minFontSize = DayMinFontSize,
                            maxFontSize = MaterialTheme.typography.titleSmall.fontSize,
                        ),
                    )
                    if (isToday) {
                        Box(
                            modifier = Modifier
                                .padding(top = Spacing4)
                                .size(TodayDotSize)
                                .background(LocalContentColor.current, CircleShape)
                        )
                    }
                }
            }
        }
    }
}

private val DaySelectorHeight = 64.dp
private val DayMinFontSize = 6.sp

/** Font scale above which the posters are wider, so that the time on them fits. */
private const val WIDE_POSTERS_FONT_SCALE = 1.3f
private val WidePosterWidth = 150.dp

/** Dot under today's day in the selector. */
private val TodayDotSize = 6.dp

@Preview
@Composable
fun CalendarPreview() {
    MoeListTheme {
        Surface {
            CalendarContent(
                uiState = CalendarUiState(),
                event = null,
                navActionManager = NavActionManager.rememberNavActionManager()
            )
        }
    }
}
