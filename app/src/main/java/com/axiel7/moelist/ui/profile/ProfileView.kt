package com.axiel7.moelist.ui.profile

import android.content.Context
import android.content.Intent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Badge
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenuGroup
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.DropdownMenuPopup
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import com.axiel7.moelist.R
import com.axiel7.moelist.data.model.media.ListStatus
import com.axiel7.moelist.data.model.media.MediaType
import com.axiel7.moelist.ui.base.navigation.NavActionManager
import com.axiel7.moelist.ui.composables.LocalSnackbarHostState
import com.axiel7.moelist.ui.composables.SheetChoiceGroup
import com.axiel7.moelist.ui.composables.SnackbarType
import com.axiel7.moelist.ui.composables.TonalBackButton
import com.axiel7.moelist.ui.composables.TonalBarButton
import com.axiel7.moelist.ui.composables.YumeListPullToRefreshBox
import com.axiel7.moelist.ui.composables.defaultPlaceholder
import com.axiel7.moelist.ui.composables.showAppSnackbar
import com.axiel7.moelist.ui.icons.Icons
import com.axiel7.moelist.ui.icons.automirrored.rounded.MenuBook
import com.axiel7.moelist.ui.icons.automirrored.rounded.OpenInNew
import com.axiel7.moelist.ui.icons.rounded.CalendarToday
import com.axiel7.moelist.ui.icons.rounded.MoreVert
import com.axiel7.moelist.ui.icons.rounded.Movie
import com.axiel7.moelist.ui.icons.rounded.Share
import com.axiel7.moelist.data.model.UserStats
import com.axiel7.moelist.data.model.anime.UserAnimeStatistics
import com.axiel7.moelist.ui.composables.revealOnEnter
import com.axiel7.moelist.ui.profile.composables.ProfileMetric
import com.axiel7.moelist.ui.profile.composables.ProfileStats
import com.axiel7.moelist.ui.theme.IconSizeMedium
import com.axiel7.moelist.ui.theme.ShapeChip
import com.axiel7.moelist.ui.theme.Spacing12
import java.text.NumberFormat
import java.util.Locale
import com.axiel7.moelist.ui.theme.IconSizeCompact
import com.axiel7.moelist.ui.theme.ContentMaxWidth
import com.axiel7.moelist.ui.theme.ScreenPadding
import com.axiel7.moelist.ui.theme.Spacing32
import com.axiel7.moelist.ui.theme.Spacing24
import com.axiel7.moelist.ui.theme.Spacing16
import com.axiel7.moelist.ui.theme.Spacing8
import com.axiel7.moelist.ui.theme.Motion
import com.axiel7.moelist.ui.theme.MoeListTheme
import com.axiel7.moelist.ui.theme.TwoPaneMaxWidth
import com.axiel7.moelist.ui.theme.WidthBreakpointMedium
import com.axiel7.moelist.utils.ContextExtensions.openLink
import com.axiel7.moelist.utils.DateUtils.parseDateAndLocalize
import com.axiel7.moelist.utils.MAL_PROFILE_URL
import kotlinx.coroutines.launch
import org.koin.androidx.compose.koinViewModel
import java.time.format.DateTimeFormatter

@Composable
fun ProfileView(
    navActionManager: NavActionManager
) {
    val viewModel: ProfileViewModel = koinViewModel()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    ProfileViewContent(
        uiState = uiState,
        event = viewModel,
        navActionManager = navActionManager
    )
}

/** Landscape / wide and short screens: identity on the left, tabs and statistics on the right. */
private val TwoPaneMinWidth = 560.dp

/** How far the page has to scroll before the name moves into the top bar. */
private val TitleRevealOffset = 190.dp

private val AvatarSize = 128.dp

/**
 * Profile, from the top:
 *
 * - Identity: a large avatar over the name, then location, birthday and joined date as pills
 * - Anime / Manga tabs (tap or swipe the statistics), each showing its total
 * - Statistics: one big number and three smaller ones, distribution bar and one row per status. A row opens that list.
 *
 * On wide screens the identity sits beside the rest. Pull to refresh works everywhere.
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun ProfileViewContent(
    uiState: ProfileUiState,
    event: ProfileEvent?,
    navActionManager: NavActionManager
) {
    val context = LocalContext.current
    val snackbarHostState = LocalSnackbarHostState.current
    val scrollState = rememberScrollState()
    val topAppBarScrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()
    val pagerState = rememberPagerState(pageCount = { 2 })
    var showOverflowMenu by remember { mutableStateOf(false) }
    val revealPx = with(LocalDensity.current) { TitleRevealOffset.toPx() }
    val showTitle by remember { derivedStateOf { scrollState.value > revealPx } }

    LaunchedEffect(uiState.message) {
        if (uiState.message != null) {
            snackbarHostState.showAppSnackbar(uiState.message, type = SnackbarType.ERROR)
            event?.onMessageDisplayed()
        }
    }

    val userName = uiState.user?.name
    val profileUrl = userName?.let { MAL_PROFILE_URL + it }
    val animeCounts = remember(uiState.animeStats) {
        uiState.animeStats.associate { it.type to it.value.toInt() }
    }
    val mangaCounts = remember(uiState.mangaStats) {
        uiState.mangaStats.associate { it.type to it.value.toInt() }
    }

    Scaffold(
        modifier = Modifier.nestedScroll(topAppBarScrollBehavior.nestedScrollConnection),
        topBar = {
            TopAppBar(
                // The name is on screen below; it only moves up here once it has scrolled away
                title = {
                    AnimatedVisibility(
                        visible = showTitle && userName != null,
                        enter = fadeIn(Motion.fastEffects()),
                        exit = fadeOut(Motion.fastEffects()),
                    ) {
                        Text(
                            text = userName.orEmpty(),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                },
                navigationIcon = { TonalBackButton(onClick = navActionManager::goBack) },
                // Settings and Log out are in the Account sheet (avatar on Home)
                actions = {
                    Box {
                        TonalBarButton(
                            onClick = { showOverflowMenu = true },
                            enabled = profileUrl != null,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.MoreVert,
                                contentDescription = stringResource(R.string.more_options)
                            )
                        }
                        DropdownMenuPopup(
                            expanded = showOverflowMenu,
                            onDismissRequest = { showOverflowMenu = false },
                        ) {
                            DropdownMenuGroup(
                                shapes = MenuDefaults.groupShape(index = 0, count = 1),
                            ) {
                                DropdownMenuItem(
                                    text = { Text(text = stringResource(R.string.view_profile_mal)) },
                                    shape = MenuDefaults.itemShape(index = 0, count = 2).shape,
                                    leadingIcon = {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                                            contentDescription = null,
                                            modifier = Modifier.size(MenuDefaults.LeadingIconSize)
                                        )
                                    },
                                    onClick = {
                                        showOverflowMenu = false
                                        profileUrl?.let { context.openLink(it) }
                                    },
                                )
                                DropdownMenuItem(
                                    text = { Text(text = stringResource(R.string.share)) },
                                    shape = MenuDefaults.itemShape(index = 1, count = 2).shape,
                                    leadingIcon = {
                                        Icon(
                                            imageVector = Icons.Rounded.Share,
                                            contentDescription = null,
                                            modifier = Modifier.size(MenuDefaults.LeadingIconSize)
                                        )
                                    },
                                    onClick = {
                                        showOverflowMenu = false
                                        profileUrl?.let { context.shareText(it) }
                                    },
                                )
                            }
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    scrolledContainerColor = MaterialTheme.colorScheme.surfaceContainer
                ),
                scrollBehavior = topAppBarScrollBehavior,
            )
        }
    ) { padding ->
        YumeListPullToRefreshBox(
            isRefreshing = uiState.isRefreshing,
            onRefresh = { event?.refresh() },
            modifier = Modifier
                .fillMaxSize()
                .padding(top = padding.calculateTopPadding()),
        ) {
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val bottomPadding = padding.calculateBottomPadding()
                val viewportHeight = maxHeight
                val twoPane = maxWidth > maxHeight && maxWidth >= TwoPaneMinWidth
                val horizontalPadding = if (maxWidth >= WidthBreakpointMedium) Spacing32 else ScreenPadding

                val identity: @Composable (Modifier) -> Unit = { modifier ->
                    ProfileIdentity(
                        uiState = uiState,
                        onAvatarClick = {
                            uiState.profilePictureUrl?.let {
                                navActionManager.toFullPoster(listOf(it))
                            }
                        },
                        modifier = modifier.revealOnEnter(0),
                    )
                }
                val stats: @Composable (Modifier) -> Unit = { modifier ->
                    ProfileStatsPager(
                        pagerState = pagerState,
                        animeCounts = animeCounts,
                        mangaCounts = mangaCounts,
                        uiState = uiState,
                        onRetry = { mediaType ->
                            if (mediaType == MediaType.ANIME) event?.refresh()
                            else event?.refreshMangaStats()
                        },
                        onStatusClick = { mediaType, status ->
                            navActionManager.toUserList(mediaType, status)
                        },
                        modifier = modifier.revealOnEnter(1),
                    )
                }

                // At least the screen's height, so the whole area stays draggable for pull to
                // refresh
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(scrollState)
                        .heightIn(min = viewportHeight)
                        .padding(horizontal = horizontalPadding)
                        .padding(top = Spacing8, bottom = bottomPadding + Spacing16),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    if (twoPane) {
                        Row(
                            // Capped on very large windows so the two panes don't drift apart
                            modifier = Modifier
                                .widthIn(max = TwoPaneMaxWidth)
                                .fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(Spacing24),
                        ) {
                            identity(Modifier.weight(0.45f))
                            stats(Modifier.weight(0.55f))
                        }
                    } else {
                        Column(
                            modifier = Modifier
                                .widthIn(max = ContentMaxWidth)
                                .fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(Spacing24),
                        ) {
                            identity(Modifier.fillMaxWidth())
                            stats(Modifier.fillMaxWidth())
                        }
                    }
                }
            }
        }
    }
}

/** Large avatar over the name and the location / birthday / joined pills, all centred. */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun ProfileIdentity(
    uiState: ProfileUiState,
    onAvatarClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val isLoadingUser = uiState.user == null && uiState.isLoading

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(Spacing12),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        ProfileAvatar(
            url = uiState.profilePictureUrl,
            size = AvatarSize,
            onAvatarClick = onAvatarClick,
        )
        if (isLoadingUser) {
            Box(
                modifier = Modifier
                    .size(width = 184.dp, height = 40.dp)
                    .defaultPlaceholder(visible = true)
            )
        } else {
            Text(
                text = uiState.user?.name.orEmpty(),
                style = MaterialTheme.typography.headlineLargeEmphasized,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(
                Spacing8,
                Alignment.CenterHorizontally,
            ),
            verticalArrangement = Arrangement.spacedBy(Spacing8),
        ) {
            if (isLoadingUser) {
                repeat(3) {
                    Box(
                        modifier = Modifier
                            .size(width = 120.dp, height = 36.dp)
                            .defaultPlaceholder(visible = true)
                    )
                }
            } else {
                ProfileInfoPills(uiState = uiState)
            }
        }
    }
}

/** Location, birthday and joined date, one pill each. Empty ones are left out. */
@Composable
private fun ProfileInfoPills(uiState: ProfileUiState) {
    uiState.user?.location?.takeIf { it.isNotBlank() }?.let {
        ProfileInfoPill(
            icon = painterResource(R.drawable.ic_round_location_on_24),
            label = stringResource(R.string.profile_location),
            value = it,
        )
    }
    uiState.user?.birthday?.parseDateAndLocalize()?.takeIf { it.isNotBlank() }?.let {
        ProfileInfoPill(
            icon = painterResource(R.drawable.ic_round_cake_24),
            label = stringResource(R.string.profile_birthday),
            value = it,
        )
    }
    uiState.user?.joinedAt?.parseDateAndLocalize(
        inputFormat = DateTimeFormatter.ISO_DATE_TIME
    )?.takeIf { it.isNotBlank() }?.let {
        val label = stringResource(R.string.profile_joined)
        ProfileInfoPill(
            icon = rememberVectorPainter(Icons.Rounded.CalendarToday),
            label = null,
            // A calendar alone doesn't say what the date is
            value = "$label · $it",
        )
    }
}

/** [label] is only read out: the icon stands for it on screen. */
@Composable
private fun ProfileInfoPill(
    icon: Painter,
    label: String?,
    value: String,
) {
    Surface(
        shape = ShapeChip,
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
    ) {
        Row(
            modifier = Modifier
                .semantics(mergeDescendants = true) {}
                .padding(horizontal = Spacing12, vertical = Spacing8),
            horizontalArrangement = Arrangement.spacedBy(Spacing8),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                painter = icon,
                contentDescription = label,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(IconSizeCompact),
            )
            Text(
                text = value,
                style = MaterialTheme.typography.labelLarge,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

/**
 * Avatar in an M3 Expressive scalloped shape (12-sided cookie). Tap opens the full picture.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun ProfileAvatar(
    url: String?,
    size: Dp,
    onAvatarClick: () -> Unit
) {
    val shape = MaterialShapes.Cookie12Sided.toShape()
    Box(
        modifier = Modifier
            .size(size)
            .clip(shape)
            .background(MaterialTheme.colorScheme.surfaceContainerHighest)
            .clickable(
                enabled = !url.isNullOrEmpty(),
                onClickLabel = stringResource(R.string.view_profile_picture),
                role = Role.Button,
                onClick = onAvatarClick
            ),
        contentAlignment = Alignment.Center
    ) {
        if (url.isNullOrEmpty()) {
            Image(
                painter = painterResource(R.drawable.ic_round_account_circle_24),
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
        } else {
            AsyncImage(
                model = url,
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
        }
    }
}

/**
 * Anime / Manga tabs over the statistics. These are a pager: tap a tab or swipe to switch.
 */
@Composable
private fun ProfileStatsPager(
    pagerState: PagerState,
    animeCounts: Map<ListStatus, Int>,
    mangaCounts: Map<ListStatus, Int>,
    uiState: ProfileUiState,
    onRetry: (MediaType) -> Unit,
    onStatusClick: (MediaType, ListStatus) -> Unit,
    modifier: Modifier = Modifier,
) {
    val scope = rememberCoroutineScope()
    val animeTotal = if (uiState.isLoading || uiState.isProfileError) null
    else animeCounts.values.sum()
    val mangaTotal = if (uiState.isLoadingManga || uiState.isMangaError) null
    else mangaCounts.values.sum()

    Column(modifier = modifier) {
        StatsTypeButtonGroup(
            selectedIndex = pagerState.targetPage,
            totals = listOf(animeTotal, mangaTotal),
            onSelected = { index -> scope.launch { pagerState.animateScrollToPage(index) } }
        )
        Spacer(modifier = Modifier.height(Spacing16))
        HorizontalPager(
            state = pagerState,
            pageSpacing = Spacing16,
            verticalAlignment = Alignment.Top,
            modifier = Modifier.fillMaxWidth()
        ) { page ->
            val isAnime = page == 0
            val mediaType = if (isAnime) MediaType.ANIME else MediaType.MANGA
            ProfileStats(
                mediaType = mediaType,
                counts = if (isAnime) animeCounts else mangaCounts,
                metrics = if (isAnime) animeMetrics(uiState.user?.animeStatistics)
                else mangaMetrics(uiState.mangaSummary),
                isLoading = if (isAnime) uiState.isLoading else uiState.isLoadingManga,
                isError = if (isAnime) uiState.isProfileError else uiState.isMangaError,
                onRetry = { onRetry(mediaType) },
                onStatusClick = { status -> onStatusClick(mediaType, status) },
            )
        }
    }
}

private const val NoValue = "—"

// The first number of each list is the big one
private fun animeMetrics(stats: UserAnimeStatistics?) = listOf(
    ProfileMetric(R.string.days, formatNumber(stats?.numDays)),
    ProfileMetric(R.string.episodes, formatNumber(stats?.numEpisodes)),
    ProfileMetric(R.string.mean_score, formatScore(stats?.meanScore)),
    ProfileMetric(
        R.string.finish_rate,
        formatFinishRate(stats?.numItemsCompleted, stats?.numItemsDropped),
    ),
)

private fun mangaMetrics(stats: UserStats.MangaStats?) = listOf(
    ProfileMetric(R.string.chapters, formatNumber(stats?.chaptersRead)),
    ProfileMetric(R.string.volumes, formatNumber(stats?.volumesRead)),
    ProfileMetric(R.string.mean_score, formatScore(stats?.meanScore)),
    ProfileMetric(R.string.finish_rate, formatFinishRate(stats?.completed, stats?.dropped)),
)

/** Share of completed titles among those completed or dropped. */
private fun formatFinishRate(completed: Int?, dropped: Int?): String {
    if (completed == null) return NoValue
    val ended = completed + (dropped ?: 0)
    return if (ended == 0) NoValue
    else NumberFormat.getPercentInstance().format(completed.toDouble() / ended)
}

/** A mean of 0 means nothing has been scored yet. */
private fun formatScore(score: Float?): String =
    if (score == null || score == 0f) NoValue
    else String.format(Locale.getDefault(), "%.2f", score)

private fun formatNumber(number: Number?): String =
    if (number == null) NoValue
    else NumberFormat.getNumberInstance().apply { maximumFractionDigits = 1 }.format(number)

/** Anime / Manga as two connected toggle buttons, each with its total once loaded. */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun StatsTypeButtonGroup(
    selectedIndex: Int,
    totals: List<Int?>,
    onSelected: (Int) -> Unit,
) {
    val options = listOf(
        stringResource(R.string.anime) to Icons.Rounded.Movie,
        stringResource(R.string.manga) to Icons.AutoMirrored.Rounded.MenuBook,
    )
    SheetChoiceGroup(
        options = options.indices.toList(),
        selected = selectedIndex,
        onSelect = onSelected,
    ) { index ->
        val (label, icon) = options[index]
        Icon(
            imageVector = icon,
            contentDescription = null,
            modifier = Modifier.size(IconSizeMedium)
        )
        Spacer(modifier = Modifier.size(Spacing8))
        Text(
            text = label,
            style = MaterialTheme.typography.titleMediumEmphasized,
            maxLines = 1,
        )
        totals[index]?.let { total ->
            Spacer(modifier = Modifier.size(Spacing8))
            val isSelected = index == selectedIndex
            Badge(
                containerColor = if (isSelected) MaterialTheme.colorScheme.onPrimary
                else MaterialTheme.colorScheme.secondaryContainer,
                contentColor = if (isSelected) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.onSecondaryContainer,
            ) {
                Text(text = total.toString())
            }
        }
    }
}

/** Fires a system share sheet for the given text. */
private fun Context.shareText(text: String) {
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, text)
    }
    startActivity(Intent.createChooser(intent, null))
}

@Preview
@Composable
fun ProfilePreview() {
    MoeListTheme {
        Surface {
            ProfileViewContent(
                uiState = ProfileUiState(),
                event = null,
                navActionManager = NavActionManager.rememberNavActionManager()
            )
        }
    }
}
