package com.axiel7.moelist.ui.details

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.material3.SnackbarResult
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.compose.dropUnlessResumed
import com.axiel7.moelist.R
import com.axiel7.moelist.data.model.anime.AnimeDetails
import com.axiel7.moelist.data.model.media.ListStatus
import com.axiel7.moelist.ui.base.navigation.NavActionManager
import com.axiel7.moelist.ui.composables.LocalSnackbarHostState
import com.axiel7.moelist.ui.composables.SnackbarType
import com.axiel7.moelist.ui.composables.showAppSnackbar
import com.axiel7.moelist.ui.login.SignInSheet
import com.axiel7.moelist.ui.details.composables.MediaDetailsTopAppBar
import com.axiel7.moelist.ui.details.composables.MusicStreamingSheet
import com.axiel7.moelist.ui.details.sections.DetailsBackdrop
import com.axiel7.moelist.ui.details.sections.DetailsCharacters
import com.axiel7.moelist.ui.details.sections.DetailsGenres
import com.axiel7.moelist.ui.details.sections.DetailsHero
import com.axiel7.moelist.ui.details.sections.DetailsInfo
import com.axiel7.moelist.ui.details.sections.DetailsRelated
import com.axiel7.moelist.ui.details.sections.DetailsRecommendations
import com.axiel7.moelist.ui.details.sections.DetailsStatTiles
import com.axiel7.moelist.ui.details.sections.DetailsStatusDistribution
import com.axiel7.moelist.ui.details.sections.DetailsSynopsis
import com.axiel7.moelist.ui.details.sections.DetailsThemes
import com.axiel7.moelist.ui.details.sections.CharactersSheet
import com.axiel7.moelist.ui.details.sections.ThemesSheet
import com.axiel7.moelist.ui.editmedia.EditMediaSheet
import com.axiel7.moelist.ui.theme.Spacing24
import com.axiel7.moelist.ui.theme.MoeListTheme
import com.axiel7.moelist.utils.ContextExtensions.openLink
import kotlinx.coroutines.launch
import com.axiel7.moelist.data.model.media.MediaType
import org.koin.androidx.compose.koinViewModel
import org.koin.core.parameter.parametersOf
import androidx.compose.foundation.layout.BoxWithConstraints
import com.axiel7.moelist.ui.theme.ReadingMaxWidth
import androidx.compose.foundation.layout.padding
import com.axiel7.moelist.ui.composables.ErrorState
import com.axiel7.moelist.ui.composables.rememberHasLanded
import com.axiel7.moelist.ui.composables.rememberLoadErrorState
import com.axiel7.moelist.ui.icons.Icons
import com.axiel7.moelist.ui.icons.outlined.CloudOff

@Composable
fun MediaDetailsView(
    mediaType: MediaType,
    mediaId: Int,
    isLoggedIn: Boolean,
    navActionManager: NavActionManager,
    initialPosterUrl: String? = null,
    initialPosterKey: String? = null,
    initialTitle: String? = null,
    initialSecondaryTitle: String? = null,
) {
    val viewModel: MediaDetailsViewModel = koinViewModel { parametersOf(mediaType, mediaId) }
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    // The details load right away, but are only shown once the page has opened: building all the
    // sections in the middle of the animation would make it stutter
    val hasLanded by rememberHasLanded()
    val openingState = remember { MediaDetailsUiState(mediaType = mediaType) }

    MediaDetailsContent(
        uiState = if (hasLanded) uiState else openingState,
        hasLanded = hasLanded,
        event = viewModel,
        isLoggedIn = isLoggedIn,
        navActionManager = navActionManager,
        initialPosterUrl = initialPosterUrl,
        initialPosterKey = initialPosterKey,
        initialTitle = initialTitle,
        initialSecondaryTitle = initialSecondaryTitle,
    )
}

/**
 * Media details: a blurred poster backdrop behind an M3 Expressive large flexible top app bar,
 * then a lazy list of sections (see the `sections` package). Sections far down the screen are
 * only composed when scrolled into view.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MediaDetailsContent(
    uiState: MediaDetailsUiState,
    event: MediaDetailsEvent?,
    isLoggedIn: Boolean,
    navActionManager: NavActionManager,
    hasLanded: Boolean = true,
    // Poster from the screen we came from: shown right away (and used as the landing spot of
    // the shared poster transition) until the full details have loaded
    initialPosterUrl: String? = null,
    // Shared-transition key of that poster, so the hero flies from exactly the poster tapped
    initialPosterKey: String? = null,
    initialTitle: String? = null,
    initialSecondaryTitle: String? = null,
) {
    val context = LocalContext.current
    val snackbarHostState = LocalSnackbarHostState.current
    val scope = rememberCoroutineScope()

    val listState = rememberLazyListState()
    val topAppBarScrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()

    // Edit sheet
    var showSheet by rememberSaveable { mutableStateOf(false) }

    // Theme sheets (kept here, not in the section, so they survive the section scrolling away)
    var showThemesSheet by remember { mutableStateOf(false) }
    var themesSheetTitle by remember { mutableStateOf("") }
    var themesSheetItems by remember { mutableStateOf<List<String>>(emptyList()) }

    // Every character with its voice actor
    var showCharactersSheet by remember { mutableStateOf(false) }

    // Music streaming (per-song)
    var showMusicSheet by remember { mutableStateOf(false) }
    var selectedSong by remember { mutableStateOf<String?>(null) }

    // Guest mode: anything that needs an account asks to sign in with a sheet
    var showSignInSheet by remember { mutableStateOf(false) }
    fun requireLogin(action: () -> Unit) {
        if (isLoggedIn) action()
        else showSignInSheet = true
    }
    if (showSignInSheet) {
        SignInSheet(onDismiss = { showSignInSheet = false })
    }

    // Remembered, so the hero can skip when an unrelated part of the state changes
    val openEditSheet: () -> Unit = remember(isLoggedIn) { { requireLogin { showSheet = true } } }
    val selectStatus: (ListStatus) -> Unit = remember(isLoggedIn, event) {
        { status -> requireLogin { event?.setListStatus(status) } }
    }
    val malUrl: () -> String? = {
        uiState.mediaDetails?.let { details ->
            val type = if (uiState.isAnime) "anime" else "manga"
            "https://myanimelist.net/$type/${details.id}"
        }
    }

    if (showSheet && uiState.mediaInfo != null) {
        EditMediaSheet(
            mediaInfo = uiState.mediaInfo!!,
            myListStatus = uiState.myListStatus,
            onEdited = { status, removed ->
                showSheet = false
                event?.onChangedMyListStatus(status, removed)
            },
            onDismissed = { showSheet = false }
        )
    }

    if (showThemesSheet) {
        ThemesSheet(
            title = themesSheetTitle,
            themes = themesSheetItems,
            onThemeClick = { song ->
                selectedSong = song
                showThemesSheet = false
                showMusicSheet = true
            },
            onDismiss = { showThemesSheet = false }
        )
    }

    if (showCharactersSheet) {
        CharactersSheet(
            characters = uiState.characters,
            onDismiss = { showCharactersSheet = false }
        )
    }

    if (showMusicSheet && selectedSong != null) {
        MusicStreamingSheet(
            songTitle = selectedSong.orEmpty(),
            onDismiss = {
                showMusicSheet = false
                selectedSong = null
            }
        )
    }

    // Full-screen error while there's nothing to show, a snackbar once the details are there
    var loadError by rememberLoadErrorState(
        message = uiState.message,
        hasContent = uiState.mediaDetails != null,
        onMessageConsumed = { event?.onMessageDisplayed() },
    )

    // Feedback for a quick status change from the split button
    val haptic = LocalHapticFeedback.current
    val addedToText = stringResource(R.string.added_to_status)
    val movedToText = stringResource(R.string.moved_to_status)
    val backToText = stringResource(R.string.back_to_status)
    val removedText = stringResource(R.string.removed_from_list)
    val statusFailedText = stringResource(R.string.status_update_failed)
    val undoText = stringResource(R.string.undo)
    val retryText = stringResource(R.string.retry)
    // Status names, resolved here because they're needed outside composition
    val statusNames = ListStatus.entries.associateWith { stringResource(it.stringRes) }
    LaunchedEffect(uiState.statusResult) {
        val result = uiState.statusResult ?: return@LaunchedEffect
        val title = uiState.mediaDetails?.userPreferredTitle()
        val statusName = result.status?.let { statusNames[it] }.orEmpty()
        event?.onStatusResultShown()
        haptic.performHapticFeedback(
            if (result.kind == StatusChangeResult.Kind.FAILED) HapticFeedbackType.Reject
            else HapticFeedbackType.Confirm
        )
        // Separate scope: clearing the result restarts this effect, which must not cancel the
        // snackbar that's showing
        scope.launch {
            when (result.kind) {
                StatusChangeResult.Kind.ADDED,
                StatusChangeResult.Kind.CHANGED -> {
                    val action = snackbarHostState.showAppSnackbar(
                        message = (if (result.kind == StatusChangeResult.Kind.ADDED) addedToText
                        else movedToText).format(statusName),
                        type = SnackbarType.SUCCESS,
                        highlight = title,
                        actionLabel = undoText,
                    )
                    if (action == SnackbarResult.ActionPerformed) {
                        event?.undoStatusChange(result.previous)
                    }
                }

                StatusChangeResult.Kind.RESTORED -> snackbarHostState.showAppSnackbar(
                    message = backToText.format(statusName),
                    type = SnackbarType.INFO,
                    highlight = title,
                )

                StatusChangeResult.Kind.REMOVED -> snackbarHostState.showAppSnackbar(
                    message = removedText,
                    type = SnackbarType.INFO,
                    highlight = title,
                )

                StatusChangeResult.Kind.FAILED -> {
                    val action = snackbarHostState.showAppSnackbar(
                        message = statusFailedText,
                        type = SnackbarType.ERROR,
                        highlight = result.errorMessage,
                        // An Undo that failed isn't retried as a normal change
                        actionLabel = if (!result.fromUndo && result.status != null) retryText
                        else null,
                    )
                    if (action == SnackbarResult.ActionPerformed) {
                        result.status?.let { event?.setListStatus(it) }
                    }
                }
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surface)
    ) {
        // Behind the (transparent while expanded) top app bar and the hero
        DetailsBackdrop(
            // The tapped poster stays: swapping it for another size would load and blur it again
            imageUrl = initialPosterUrl ?: uiState.mediaDetails?.mainPicture?.medium,
            listState = listState,
            isReady = hasLanded,
        )

        Scaffold(
            modifier = Modifier.nestedScroll(topAppBarScrollBehavior.nestedScrollConnection),
            containerColor = Color.Transparent,
            topBar = {
                MediaDetailsTopAppBar(
                    uiState = uiState,
                    event = event,
                    initialTitle = initialTitle,
                    initialSecondaryTitle = initialSecondaryTitle,
                    navigateBack = dropUnlessResumed { navActionManager.goBack() },
                    scrollBehavior = topAppBarScrollBehavior,
                    onOpenClick = { malUrl()?.let { context.openLink(it) } },
                    onShareClick = { malUrl()?.let { context.shareText(it) } },
                    onEditClick = openEditSheet,
                )
            },
        ) { padding ->
            if (loadError != null && uiState.mediaDetails == null) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                ) {
                    ErrorState(
                        icon = Icons.Outlined.CloudOff,
                        message = loadError,
                        onAction = {
                            loadError = null
                            event?.retry()
                        }
                    )
                }
                return@Scaffold
            }

            // synopsisAndBackground() is @Composable, so it must be read here and not inside
            // the LazyColumn builder (which isn't a composable scope)
            val hasSynopsis = uiState.isLoading ||
                !uiState.mediaDetails?.synopsisAndBackground().isNullOrEmpty()

            // Large screens: the content column stops at ReadingMaxWidth and is centred, via side
            // padding (not a narrower list), so the whole width still scrolls
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val sidePadding = maxOf((maxWidth - ReadingMaxWidth) / 2, 0.dp)
                // Both getters build a new list on every read, which would stop the section
                // from skipping
                val recommendations = remember(
                    uiState.recommendations,
                    uiState.relatedAnime,
                    uiState.relatedManga,
                    uiState.mediaDetails,
                ) { uiState.visibleRecommendations }
                val openings = remember(uiState.mediaDetails) {
                    (uiState.mediaDetails as? AnimeDetails)?.openingThemes?.map { it.text }.orEmpty()
                }
                val endings = remember(uiState.mediaDetails) {
                    (uiState.mediaDetails as? AnimeDetails)?.endingThemes?.map { it.text }.orEmpty()
                }
                val listPadding = remember(padding, sidePadding) {
                    DetailsListPadding(scaffold = padding, side = sidePadding)
                }
                LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = listPadding,
                ) {
                    item(key = "hero", contentType = "hero") {
                        val picturesUrls = uiState.picturesUrls
                        DetailsHero(
                            details = uiState.mediaDetails,
                            isAnime = uiState.isAnime,
                            creators = if (uiState.isAnime) uiState.studiosJoined
                            else uiState.authorsJoined,
                            isLoading = uiState.isLoading,
                            isUpdatingStatus = uiState.isUpdatingStatus,
                            pendingStatus = uiState.pendingStatus,
                            initialPosterUrl = initialPosterUrl,
                            initialPosterKey = initialPosterKey,
                            onPosterClick = {
                                if (picturesUrls.isNotEmpty())
                                    navActionManager.toFullPoster(picturesUrls)
                            },
                            onEditClick = openEditSheet,
                            onStatusSelected = selectStatus,
                        )
                    }

                    item(key = "stats", contentType = "stats") {
                        DetailsStatTiles(
                            details = uiState.mediaDetails,
                            hideScore = uiState.hideScore,
                            isLoading = uiState.isLoading,
                        )
                    }

                    val genres = uiState.mediaDetails?.genres.orEmpty()
                    if (uiState.isLoading || genres.isNotEmpty()) {
                        item(key = "genres", contentType = "genres") {
                            DetailsGenres(genres = genres, isLoading = uiState.isLoading)
                        }
                    }

                    if (hasSynopsis) {
                        item(key = "synopsis", contentType = "synopsis") {
                            DetailsSynopsis(
                                details = uiState.mediaDetails,
                                isLoading = uiState.isLoading,
                            )
                        }
                    }

                    item(key = "info", contentType = "info") {
                        DetailsInfo(
                            details = uiState.mediaDetails,
                            isAnime = uiState.isAnime,
                            serialization = uiState.serializationJoined,
                            isLoading = uiState.isLoading,
                        )
                    }

                    // Franchise timeline (sequels / prequels)
                    if (uiState.coreRelatedMedia.isNotEmpty()) {
                        item(key = "related", contentType = "related") {
                            DetailsRelated(
                                mediaId = uiState.mediaDetails?.id,
                                relatedAnime = uiState.relatedAnime,
                                relatedManga = uiState.relatedManga,
                                navActionManager = navActionManager,
                                showOthers = false,
                            )
                        }
                    }

                    if (uiState.isAnime && uiState.mediaDetails != null) {
                        item(key = "characters", contentType = "characters") {
                            DetailsCharacters(
                                characters = uiState.characters,
                                isLoading = uiState.isLoadingCharacters,
                                hasLoaded = uiState.hasLoadedCharacters,
                                onLoadCharacters = { event?.getCharacters() },
                                onShowAll = { showCharactersSheet = true }
                            )
                        }
                    }

                    // Related anime / manga (side stories, spin-offs, adaptations...)
                    if (uiState.categorizedRelatedMedia.isNotEmpty()) {
                        item(key = "relatedOthers", contentType = "relatedOthers") {
                            DetailsRelated(
                                mediaId = uiState.mediaDetails?.id,
                                relatedAnime = uiState.relatedAnime,
                                relatedManga = uiState.relatedManga,
                                navActionManager = navActionManager,
                                showTimeline = false,
                            )
                        }
                    }

                    if (recommendations.isNotEmpty()) {
                        item(key = "recommendations", contentType = "recommendations") {
                            DetailsRecommendations(
                                mediaId = uiState.mediaDetails?.id,
                                picks = recommendations,
                                hideScore = uiState.hideScore,
                                navActionManager = navActionManager,
                            )
                        }
                    }

                    if (openings.isNotEmpty() || endings.isNotEmpty()) {
                        item(key = "themes", contentType = "themes") {
                            DetailsThemes(
                                openings = openings,
                                endings = endings,
                                onOpenThemes = { title, songs ->
                                    themesSheetTitle = title
                                    themesSheetItems = songs
                                    showThemesSheet = true
                                }
                            )
                        }
                    }

                    item(key = "distribution", contentType = "distribution") {
                        DetailsStatusDistribution(
                            stats = uiState.statusDistribution,
                            isLoading = uiState.isLoadingStatusDistribution,
                        )
                    }
                }
            }//:BoxWithConstraints
        }
    }
}

/**
 * Padding of the details list. The top follows the collapsing app bar, so it changes on every
 * frame of a scroll: the list asks for it while measuring, which keeps the page from recomposing.
 */
private class DetailsListPadding(
    private val scaffold: PaddingValues,
    private val side: Dp,
) : PaddingValues {
    override fun calculateLeftPadding(layoutDirection: LayoutDirection) = side
    override fun calculateTopPadding() = scaffold.calculateTopPadding()
    override fun calculateRightPadding(layoutDirection: LayoutDirection) = side
    override fun calculateBottomPadding() = scaffold.calculateBottomPadding() + Spacing24
}

/** Fires a system share sheet for the given text. */
private fun android.content.Context.shareText(text: String) {
    val intent = android.content.Intent(android.content.Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(android.content.Intent.EXTRA_TEXT, text)
    }
    startActivity(android.content.Intent.createChooser(intent, null))
}

@Preview
@Composable
fun MediaDetailsPreview() {
    MoeListTheme {
        Surface {
            MediaDetailsContent(
                uiState = MediaDetailsUiState(),
                event = null,
                isLoggedIn = false,
                navActionManager = NavActionManager.rememberNavActionManager()
            )
        }
    }
}
