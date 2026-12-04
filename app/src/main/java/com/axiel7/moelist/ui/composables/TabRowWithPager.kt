package com.axiel7.moelist.ui.composables

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PrimaryScrollableTabRow
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.SecondaryScrollableTabRow
import androidx.compose.material3.SecondaryTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabIndicatorScope
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.lerp
import androidx.compose.ui.zIndex
import kotlin.math.absoluteValue
import com.axiel7.moelist.R
import com.axiel7.moelist.ui.base.TabRowItem
import com.axiel7.moelist.ui.theme.BorderThin
import com.axiel7.moelist.ui.theme.MoeListTheme
import kotlinx.coroutines.launch

private val TabIndicatorHeight = 3.dp
private val TabIndicatorCorner = 3.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun <T> TabRowWithPager(
    tabs: Array<TabRowItem<T>>,
    modifier: Modifier = Modifier,
    initialPage: Int = 0,
    beyondBoundsPageCount: Int = 0,
    isTabScrollable: Boolean = false,
    isPrimaryTab: Boolean = true,
    containerColor: Color = Color.Unspecified,
    pagerState: PagerState? = null,
    showPager: Boolean = true,
    pageContent: @Composable (page: Int, currentPage: Int) -> Unit,
) {
    val defaultPagerState = rememberPagerState(initialPage = initialPage) { tabs.size }
    val state = pagerState ?: defaultPagerState
    val scope = rememberCoroutineScope()

    val divider = @Composable {
        HorizontalDivider(
            thickness = BorderThin,
            color = MaterialTheme.colorScheme.outlineVariant
        )
    }

    Column(modifier = modifier) {
        val actualContainerColor = if (containerColor != Color.Unspecified) containerColor
        else MaterialTheme.colorScheme.surface

        val tabsLayout = @Composable {
            tabs.forEachIndexed { index, item ->
                val selected = state.currentPage == index
                Tab(
                    modifier = Modifier.zIndex(2f),
                    selected = selected,
                    onClick = { scope.launch { state.animateScrollToPage(index) } },
                    text = if (item.title != null) {
                        {
                            Text(
                                text = stringResource(item.title),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
                            )
                        }
                    } else null,
                    icon = if (item.icon != null) {
                        {
                            Icon(
                                imageVector = item.icon,
                                contentDescription = item.value.toString()
                            )
                        }
                    } else null,
                    selectedContentColor = MaterialTheme.colorScheme.primary,
                    unselectedContentColor = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        val indicatorColor = MaterialTheme.colorScheme.primary
        val indicator: @Composable TabIndicatorScope.() -> Unit = {
            Box(
                Modifier
                    .tabIndicatorLayout { measurable, constraints, tabPositions ->
                        val pageCount = tabPositions.size
                        val currentPage = state.currentPage.coerceIn(0, pageCount - 1)
                        val fraction = state.currentPageOffsetFraction
                        val targetPage = when {
                            fraction > 0f -> (currentPage + 1).coerceAtMost(pageCount - 1)
                            fraction < 0f -> (currentPage - 1).coerceAtLeast(0)
                            else -> currentPage
                        }
                        val progress = fraction.absoluteValue.coerceIn(0f, 1f)
                        val fromTab = tabPositions[currentPage]
                        val toTab = tabPositions[targetPage]

                        val tabLeft = lerp(fromTab.left, toTab.left, progress)
                        val tabWidth = lerp(fromTab.width, toTab.width, progress)

                        val horizontalInsetPx = 16.dp.roundToPx()
                        val indicatorWidthPx = (tabWidth.roundToPx() - horizontalInsetPx * 2)
                            .coerceAtLeast(0)

                        val placeable = measurable.measure(
                            constraints.copy(
                                minWidth = indicatorWidthPx,
                                maxWidth = indicatorWidthPx
                            )
                        )
                        layout(tabWidth.roundToPx(), constraints.maxHeight) {
                            placeable.place(
                                x = tabLeft.roundToPx() + horizontalInsetPx,
                                y = constraints.maxHeight - placeable.height
                            )
                        }
                    }
                    .height(TabIndicatorHeight)
                    .background(
                        color = indicatorColor,
                        shape = RoundedCornerShape(topStart = TabIndicatorCorner, topEnd = TabIndicatorCorner)
                    )
            )
        }

        if (isTabScrollable) {
            if (isPrimaryTab) {
                PrimaryScrollableTabRow(
                    selectedTabIndex = state.currentPage,
                    edgePadding = 0.dp,
                    containerColor = actualContainerColor,
                    divider = divider,
                    indicator = indicator,
                    tabs = tabsLayout
                )
            } else {
                SecondaryScrollableTabRow(
                    selectedTabIndex = state.currentPage,
                    edgePadding = 0.dp,
                    containerColor = actualContainerColor,
                    divider = divider,
                    indicator = indicator,
                    tabs = tabsLayout
                )
            }
        } else {
            if (isPrimaryTab) {
                PrimaryTabRow(
                    selectedTabIndex = state.currentPage,
                    containerColor = actualContainerColor,
                    indicator = indicator,
                    divider = divider,
                    tabs = tabsLayout
                )
            } else {
                SecondaryTabRow(
                    selectedTabIndex = state.currentPage,
                    containerColor = actualContainerColor,
                    indicator = indicator,
                    divider = divider,
                    tabs = tabsLayout
                )
            }
        }

        if (showPager) {
            HorizontalPager(
                state = state,
                modifier = Modifier.weight(1f),
                beyondViewportPageCount = if (beyondBoundsPageCount < 0) 0 else beyondBoundsPageCount,
                key = { tabs[it].value!! }
            ) { page ->
                if (
                    page !in ((state.currentPage - (beyondBoundsPageCount + 1))
                            ..(state.currentPage + (beyondBoundsPageCount + 1)))
                ) {
                    return@HorizontalPager
                }
                pageContent(page, state.currentPage)
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun TabRowWithPagerPreview() {
    MoeListTheme {
        Surface {
            val tabs = arrayOf(
                TabRowItem(value = "Watching", title = R.string.watching),
                TabRowItem(value = "Plan to Watch", title = R.string.ptw),
                TabRowItem(value = "Completed", title = R.string.completed)
            )
            TabRowWithPager(
                tabs = tabs,
                modifier = Modifier.fillMaxSize()
            ) { page, _ ->
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = "Content for ${tabs[page].value}")
                }
            }
        }
    }
}
