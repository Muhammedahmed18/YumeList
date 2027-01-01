package com.axiel7.moelist.ui.news

import android.text.format.DateUtils
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.compose.dropUnlessResumed
import com.axiel7.moelist.R
import com.axiel7.moelist.data.model.news.NewsStory
import com.axiel7.moelist.ui.base.navigation.NavActionManager
import com.axiel7.moelist.ui.composables.DefaultScaffoldWithTopAppBar
import com.axiel7.moelist.ui.composables.ErrorState
import com.axiel7.moelist.ui.composables.LoadingState
import com.axiel7.moelist.ui.composables.YumeListPullToRefreshBox
import com.axiel7.moelist.ui.composables.media.MediaPoster
import com.axiel7.moelist.ui.composables.rememberLoadErrorState
import com.axiel7.moelist.ui.icons.Icons
import com.axiel7.moelist.ui.icons.outlined.CloudOff
import com.axiel7.moelist.ui.theme.ButtonHeightMedium
import com.axiel7.moelist.ui.theme.MoeListTheme
import com.axiel7.moelist.ui.theme.ReadingMaxWidth
import com.axiel7.moelist.ui.theme.ScreenPadding
import com.axiel7.moelist.ui.theme.Spacing16
import com.axiel7.moelist.ui.theme.Spacing4
import com.axiel7.moelist.ui.theme.Spacing8
import com.axiel7.moelist.ui.userlist.composables.ListSegment
import com.axiel7.moelist.utils.ContextExtensions.openCustomTab
import com.axiel7.moelist.utils.MAL_NEWS_URL
import org.koin.androidx.compose.koinViewModel

private val StoryImageSize = 96.dp

@Composable
fun NewsView(
    navActionManager: NavActionManager
) {
    val viewModel: NewsViewModel = koinViewModel()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    NewsContent(
        uiState = uiState,
        event = viewModel,
        navActionManager = navActionManager,
    )
}

/**
 * MAL's latest news. The feed only has the start of each article, so a story opens in the in-app
 * browser tab.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun NewsContent(
    uiState: NewsUiState,
    event: NewsEvent?,
    navActionManager: NavActionManager,
) {
    val context = LocalContext.current
    val stories = uiState.stories
    // Full-screen error stays until Retry (snackbar only when stories are already showing)
    val loadError = rememberLoadErrorState(
        message = uiState.message,
        hasContent = stories.isNotEmpty(),
        onMessageConsumed = { event?.onMessageDisplayed() },
        onRetry = { event?.refresh() },
    )

    DefaultScaffoldWithTopAppBar(
        title = stringResource(R.string.anime_manga_news),
        navigateBack = dropUnlessResumed { navActionManager.goBack() },
        contentWindowInsets = WindowInsets.systemBars
            .only(WindowInsetsSides.Horizontal)
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            when {
                stories.isNotEmpty() -> YumeListPullToRefreshBox(
                    isRefreshing = uiState.isLoading,
                    onRefresh = { event?.refresh() },
                    modifier = Modifier.fillMaxSize(),
                ) {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(
                            top = Spacing8,
                            bottom = WindowInsets.navigationBars.asPaddingValues()
                                .calculateBottomPadding() + Spacing16
                        ),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        itemsIndexed(
                            items = stories,
                            key = { _, story -> story.link },
                            contentType = { _, _ -> "story" }
                        ) { index, story ->
                            NewsStoryRow(
                                story = story,
                                index = index,
                                count = stories.size,
                                onClick = dropUnlessResumed { context.openCustomTab(story.link) },
                                modifier = Modifier.widthIn(max = ReadingMaxWidth),
                            )
                        }
                        item(key = "more", contentType = "more") {
                            FilledTonalButton(
                                onClick = dropUnlessResumed { context.openCustomTab(MAL_NEWS_URL) },
                                shapes = ButtonDefaults.shapes(),
                                modifier = Modifier
                                    .padding(start = ScreenPadding, top = Spacing16, end = ScreenPadding)
                                    .heightIn(min = ButtonHeightMedium),
                            ) {
                                Text(
                                    text = stringResource(R.string.more_news_on_mal),
                                    textAlign = TextAlign.Center,
                                )
                            }
                        }
                    }
                }
                loadError.value != null -> ErrorState(
                    icon = Icons.Outlined.CloudOff,
                    scrollable = true,
                    message = loadError.value,
                    onAction = {
                        loadError.value = null
                        event?.refresh()
                    }
                )
                else -> LoadingState()
            }
        }
    }
}

@Composable
private fun NewsStoryRow(
    story: NewsStory,
    index: Int,
    count: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    ListSegment(
        index = index,
        count = count,
        modifier = modifier,
        horizontalPadding = ScreenPadding,
        onClick = onClick,
        leadingContent = {
            MediaPoster(
                url = story.imageUrl,
                modifier = Modifier.size(StoryImageSize),
            )
        },
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = story.title,
                style = MaterialTheme.typography.titleMediumEmphasized,
                color = MaterialTheme.colorScheme.onSurface,
                overflow = TextOverflow.Ellipsis,
                maxLines = 3,
            )
            if (story.excerpt.isNotEmpty()) {
                Text(
                    text = story.excerpt,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    overflow = TextOverflow.Ellipsis,
                    maxLines = 2,
                    modifier = Modifier.padding(top = Spacing4),
                )
            }
            story.publishedAt?.let { time ->
                // "2 hours ago", or the date after a week, in the phone's language and time zone
                val published = remember(story) {
                    DateUtils.getRelativeTimeSpanString(
                        time,
                        System.currentTimeMillis(),
                        DateUtils.MINUTE_IN_MILLIS,
                    ).toString()
                }
                Text(
                    text = published,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = Spacing8),
                )
            }
        }
    }
}

@Preview
@Composable
private fun NewsPreview() {
    MoeListTheme {
        Surface {
            NewsContent(
                uiState = NewsUiState(
                    stories = List(3) {
                        NewsStory(
                            title = "A news story with a title that takes two lines",
                            excerpt = "The start of the article, cut off where the feed ends it...",
                            link = "https://myanimelist.net/news/$it",
                            publishedAt = System.currentTimeMillis(),
                        )
                    }
                ),
                event = null,
                navActionManager = NavActionManager.rememberNavActionManager()
            )
        }
    }
}
