package com.axiel7.moelist.ui.onboarding

import android.os.Build
import androidx.compose.foundation.layout.WindowInsets
import com.axiel7.moelist.ui.composables.GroupLabel
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ContainedLoadingIndicator
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import coil3.request.crossfade
import com.axiel7.moelist.R
import com.axiel7.moelist.ui.icons.Icons
import com.axiel7.moelist.ui.icons.automirrored.rounded.MenuBook
import com.axiel7.moelist.ui.icons.filled.Tv
import com.axiel7.moelist.ui.icons.rounded.Check
import com.axiel7.moelist.ui.icons.rounded.Info
import com.axiel7.moelist.ui.icons.rounded.LiveTv
import com.axiel7.moelist.ui.icons.rounded.PlayCircle
import com.axiel7.moelist.ui.icons.rounded.PriorityHigh
import com.axiel7.moelist.ui.login.LoginButton
import com.axiel7.moelist.ui.login.openLoginUrl
import com.axiel7.moelist.ui.main.MainViewModel
import com.axiel7.moelist.ui.main.SessionStatus
import com.axiel7.moelist.ui.theme.ButtonHeightMedium
import com.axiel7.moelist.ui.theme.IconSizeMedium
import com.axiel7.moelist.ui.theme.IconSizeCompact
import com.axiel7.moelist.ui.theme.Spacing32
import com.axiel7.moelist.ui.theme.Spacing24
import com.axiel7.moelist.ui.theme.Spacing20
import com.axiel7.moelist.ui.theme.Spacing16
import com.axiel7.moelist.ui.theme.Spacing12
import com.axiel7.moelist.ui.theme.Spacing8
import com.axiel7.moelist.ui.theme.Spacing4
import com.axiel7.moelist.ui.theme.MoeListTheme
import com.axiel7.moelist.ui.theme.Motion
import com.axiel7.moelist.utils.ContextExtensions.openCustomTab
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.koin.androidx.compose.koinViewModel
import com.axiel7.moelist.utils.UNKNOWN_CHAR
import com.axiel7.moelist.ui.theme.connectedRowShape
import com.axiel7.moelist.ui.theme.IconTextSpacing
import com.axiel7.moelist.ui.theme.IconSizeDefault
import com.axiel7.moelist.ui.theme.IconContainerSize
import com.axiel7.moelist.ui.theme.ConnectedGap
import com.axiel7.moelist.ui.theme.CardPadding
import com.axiel7.moelist.ui.composables.defaultPlaceholder
import com.axiel7.moelist.ui.composables.LargeActionButton
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.foundation.shape.CornerSize
import java.text.NumberFormat
import com.axiel7.moelist.ui.theme.ShapeCardLarge
import com.axiel7.moelist.ui.theme.ShapeLargeIncreased

/*
 * Onboarding: Login → Your stats → Make it yours → Home.
 *
 * - Login: a slowly scrolling, tilted collage of this season's covers (from MyAnimeList) fading
 *   into the background, with "Continue with MyAnimeList" and "Continue as guest".
 * - Your stats: the account coming over, row by row, then a few fun numbers.
 * - Make it yours: theme, colours, start tab, title language, pure black and list tabs.
 *
 * A guest goes Login → Make it yours → Home. If they log in later, only Your stats is shown,
 * once (see MainActivity / DefaultPreferencesRepository.welcomePending).
 */

private enum class OnboardingStep { LOGIN, STATS, PERSONALIZE }

private const val MAL_SIGN_UP_URL = "https://myanimelist.net/register.php"

@Composable
fun OnboardingView(
    viewModel: MainViewModel,
    onFinished: () -> Unit,
    onContinueAsGuest: () -> Unit,
    // A guest who just logged in: they already made their choices, so only the stats are shown
    statsOnly: Boolean = false,
) {
    val onboardingViewModel: OnboardingViewModel = koinViewModel()
    val sessionStatus by viewModel.sessionStatus.collectAsState()
    val isLoggedIn = sessionStatus == SessionStatus.LOGGED_IN
    val isLoggingIn = sessionStatus == SessionStatus.LOADING

    // Null until the session is known, so a logged-in user never sees the login screen flash
    var stepName by rememberSaveable { mutableStateOf<String?>(null) }
    val step = stepName?.let { OnboardingStep.valueOf(it) }
    var isOpeningLogin by remember { mutableStateOf(false) }
    // True when "Make it yours" was opened with "Continue as guest" (no stats step before it)
    var asGuest by rememberSaveable { mutableStateOf(false) }

    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    LaunchedEffect(sessionStatus) {
        if (stepName == null && sessionStatus != SessionStatus.LOADING) {
            stepName = if (isLoggedIn) OnboardingStep.STATS.name else OnboardingStep.LOGIN.name
        }
        // Logged in from the login screen (the redirect came back): on to the stats
        if (isLoggedIn && step == OnboardingStep.LOGIN) {
            asGuest = false
            stepName = OnboardingStep.STATS.name
        }
    }

    // Back from "Make it yours" returns to where it was opened from: the login screen for a
    // guest, the stats otherwise. Back on the stats does nothing (the account is already
    // connected), and on the login screen it leaves the app as usual.
    val personalizeBack: () -> Unit = {
        stepName = if (asGuest) OnboardingStep.LOGIN.name else OnboardingStep.STATS.name
    }
    BackHandler(enabled = step == OnboardingStep.PERSONALIZE, onBack = personalizeBack)

    if (step == null) {
        OnboardingLoading()
        return
    }

    val slideSpec = Motion.spatial<IntOffset>()
    val fadeSpec = Motion.effects<Float>()

    AnimatedContent(
        targetState = step,
        transitionSpec = {
            // M3 shared axis: a short slide (a third of the width) plus a crossfade
            val direction = if (targetState.ordinal > initialState.ordinal) 1 else -1
            (slideInHorizontally(slideSpec) { it * direction / 3 } + fadeIn(fadeSpec)) togetherWith
                (slideOutHorizontally(slideSpec) { -it * direction / 3 } + fadeOut(fadeSpec))
        },
        label = "onboardingStep",
    ) { current ->
        when (current) {
            OnboardingStep.LOGIN -> {
                val covers by onboardingViewModel.covers.collectAsStateWithLifecycle()
                LoginStep(
                    covers = covers,
                    isLoading = isOpeningLogin || isLoggingIn,
                    onLoginClick = {
                        isOpeningLogin = true
                        scope.launch {
                            try {
                                val url = viewModel.generateLoginUrl()
                                context.openLoginUrl(url, false)
                            } finally {
                                isOpeningLogin = false
                            }
                        }
                    },
                    // Guests pick their look first, then go to Home
                    onGuestClick = {
                        asGuest = true
                        stepName = OnboardingStep.PERSONALIZE.name
                    },
                    onCreateAccountClick = { context.openCustomTab(MAL_SIGN_UP_URL) },
                )
            }

            OnboardingStep.STATS -> {
                val importState by onboardingViewModel.importState.collectAsStateWithLifecycle()
                val username by viewModel.username.collectAsStateWithLifecycle()
                val profilePicture by viewModel.profilePicture.collectAsStateWithLifecycle()
                LaunchedEffect(Unit) { onboardingViewModel.startImport() }
                StatsStep(
                    username = username,
                    profilePicture = profilePicture,
                    importState = importState,
                    onContinue = {
                        if (statsOnly) {
                            onFinished()
                        } else {
                            stepName = OnboardingStep.PERSONALIZE.name
                        }
                    },
                )
            }

            OnboardingStep.PERSONALIZE -> {
                val theme by onboardingViewModel.theme.collectAsStateWithLifecycle()
                val pureBlack by onboardingViewModel.pureBlack.collectAsStateWithLifecycle()
                val colorPalette by onboardingViewModel.colorPalette.collectAsStateWithLifecycle()
                val startTab by onboardingViewModel.startTab.collectAsStateWithLifecycle()
                val titleLanguage by onboardingViewModel.titleLanguage.collectAsStateWithLifecycle()
                val titleSample by onboardingViewModel.titleSample.collectAsStateWithLifecycle()
                val useListTabs by onboardingViewModel.useListTabs.collectAsStateWithLifecycle()
                val nsfw by onboardingViewModel.nsfw.collectAsStateWithLifecycle()
                PersonalizeStep(
                    theme = theme,
                    pureBlack = pureBlack,
                    colorPalette = colorPalette,
                    startTab = startTab,
                    titleLanguage = titleLanguage,
                    titleSample = titleSample,
                    useListTabs = useListTabs,
                    nsfw = nsfw,
                    onThemeChange = { onboardingViewModel.setTheme(it) },
                    onPureBlackChange = { onboardingViewModel.setPureBlack(it) },
                    onColorPaletteChange = { onboardingViewModel.setColorPalette(it) },
                    onStartTabChange = { onboardingViewModel.setStartTab(it) },
                    onTitleLanguageChange = { onboardingViewModel.setTitleLanguage(it) },
                    onUseListTabsChange = { onboardingViewModel.setUseListTabs(it) },
                    onNsfwChange = { onboardingViewModel.setNsfw(it) },
                    onBack = personalizeBack,
                    onDone = if (asGuest && !isLoggedIn) onContinueAsGuest else onFinished,
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun OnboardingLoading() {
    val loadingLabel = stringResource(R.string.loading)
    Box(
        modifier = Modifier
            .fillMaxSize()
            .semantics(mergeDescendants = true) {
                contentDescription = loadingLabel
                liveRegion = LiveRegionMode.Polite
            },
        contentAlignment = Alignment.Center,
    ) {
        ContainedLoadingIndicator(modifier = Modifier.size(96.dp))
    }
}

// ── Shared bits ───────────────────────────────────────────────────────────────

/**
 * Fades and lifts the element in with an expressive spring, [index] steps after the screen
 * appears. Done in the draw phase, so the layout never shifts while things appear.
 */
@Composable
private fun Modifier.revealOnEnter(index: Int): Modifier {
    // Previews don't run the animation: show everything there
    val isPreview = LocalInspectionMode.current
    val progress = remember { Animatable(if (isPreview) 1f else 0f) }
    val spec = Motion.spatial<Float>()
    LaunchedEffect(Unit) {
        delay(120L + index * 90L)
        progress.animateTo(1f, spec)
    }
    return graphicsLayer {
        alpha = progress.value.coerceIn(0f, 1f)
        translationY = (1f - progress.value) * 24.dp.toPx()
    }
}

/** Centred, width-capped column for tablets and landscape. */
@Composable
internal fun CenteredColumn(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    Box(modifier = modifier.fillMaxWidth(), contentAlignment = Alignment.TopCenter) {
        Column(
            modifier = Modifier
                .widthIn(max = 560.dp)
                .fillMaxWidth(),
            content = content,
        )
    }
}

// ── Step 1: Login ─────────────────────────────────────────────────────────────

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun LoginStep(
    covers: List<String>,
    isLoading: Boolean,
    onLoginClick: () -> Unit,
    onGuestClick: () -> Unit,
    onCreateAccountClick: () -> Unit,
) {
    val background = MaterialTheme.colorScheme.background

    Box(modifier = Modifier.fillMaxSize().background(background)) {
        CoverCollage(
            covers = covers,
            modifier = Modifier.fillMaxSize(),
        )

        // Fade the art into the background: light at the top (so the logo reads), then fully
        // solid before the headline, so nothing moves behind the text and buttons
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0f to background.copy(alpha = 0.55f),
                        0.15f to background.copy(alpha = 0.05f),
                        0.32f to background.copy(alpha = 0.2f),
                        0.45f to background.copy(alpha = 0.85f),
                        0.52f to background,
                        1f to background,
                    )
                )
        )

        // Logo
        Row(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .statusBarsPadding()
                .padding(top = Spacing20)
                .revealOnEnter(0),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            // The logo is a white mark made for the launcher icon, so it needs its own background
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(MaterialShapes.Cookie9Sided.toShape())
                    .background(MaterialTheme.colorScheme.primary),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_yumelist_logo),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.fillMaxSize(),
                )
            }
            Spacer(Modifier.width(Spacing12))
            Text(
                text = stringResource(R.string.app_name),
                style = MaterialTheme.typography.headlineSmallEmphasized,
                color = MaterialTheme.colorScheme.onBackground,
            )
        }

        // Headline, buttons and the sign-up link
        CenteredColumn(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(horizontal = Spacing24, vertical = Spacing20),
        ) {
            Text(
                text = stringResource(R.string.onboarding_headline),
                style = MaterialTheme.typography.displaySmallEmphasized,
                color = MaterialTheme.colorScheme.onBackground,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .revealOnEnter(1),
            )
            Spacer(Modifier.height(Spacing12))
            Text(
                text = stringResource(R.string.onboarding_subtitle),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .revealOnEnter(2),
            )
            Spacer(Modifier.height(Spacing32))

            LoginButton(
                isLoading = isLoading,
                onClick = onLoginClick,
                text = stringResource(R.string.continue_with_mal),
                modifier = Modifier.revealOnEnter(3),
            )
            Spacer(Modifier.height(Spacing12))
            OutlinedButton(
                // Stays styled normally while loading (a disabled button turns grey and
                // see-through); taps are just ignored until the login page opens
                onClick = { if (!isLoading) onGuestClick() },
                shapes = ButtonDefaults.shapes(),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = ButtonHeightMedium)
                    .revealOnEnter(4),
                contentPadding = ButtonDefaults.contentPaddingFor(ButtonHeightMedium),
            ) {
                Text(
                    text = stringResource(R.string.continue_as_guest),
                    style = ButtonDefaults.textStyleFor(ButtonHeightMedium),
                )
            }
            Spacer(Modifier.height(Spacing12))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .revealOnEnter(5),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.new_to_mal),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                TextButton(onClick = onCreateAccountClick, shapes = ButtonDefaults.shapes()) {
                    Text(
                        text = stringResource(R.string.create_free_account),
                        style = MaterialTheme.typography.labelLargeEmphasized,
                    )
                }
            }
        }
    }
}

/**
 * Tilted columns of cover art drifting slowly and endlessly, alternate columns in opposite
 * directions. With no covers yet (loading / offline) the cards are soft tonal blocks, so the
 * screen never looks empty. Decorative, so TalkBack skips it.
 */
@Composable
private fun CoverCollage(
    covers: List<String>,
    modifier: Modifier = Modifier,
) {
    val columns = 3
    val cardsPerColumn = 6
    val cardHeight = 208.dp
    val gap = Spacing16
    val cycle = (cardHeight + gap) * cardsPerColumn
    val cyclePx = with(LocalDensity.current) { cycle.toPx() }

    val transition = rememberInfiniteTransition(label = "collage")
    val drift by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 48_000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "collageDrift",
    )

    val placeholderColors = listOf(
        MaterialTheme.colorScheme.primaryContainer,
        MaterialTheme.colorScheme.tertiaryContainer,
        MaterialTheme.colorScheme.secondaryContainer,
    )

    BoxWithConstraints(
        modifier = modifier.clearAndSetSemantics {},
        contentAlignment = Alignment.Center,
    ) {
        // Wider than the screen and tilted, so the cards run off every edge
        Row(
            modifier = Modifier
                // requiredWidth, not width: width() is capped at the screen, so the tilted
                // columns stopped short and the corners showed the background
                .requiredWidth(maxWidth * 1.45f)
                .fillMaxHeight()
                .graphicsLayer { rotationZ = -11f },
            horizontalArrangement = Arrangement.spacedBy(gap),
        ) {
            repeat(columns) { column ->
                val columnCovers = remember(covers, column) {
                    if (covers.isEmpty()) emptyList()
                    else List(cardsPerColumn) { i -> covers[(column + i * columns) % covers.size] }
                }
                val goingUp = column % 2 == 0
                Column(
                    modifier = Modifier
                        .weight(1f)
                        // Taller than the screen: two copies of the column, for a seamless loop
                        .wrapContentHeight(align = Alignment.Top, unbounded = true)
                        .graphicsLayer {
                            val progress = if (goingUp) drift else 1f - drift
                            // Offset the columns a little so the rows don't line up
                            translationY = -progress * cyclePx - column * cyclePx / 7f
                        },
                    verticalArrangement = Arrangement.spacedBy(gap),
                ) {
                    repeat(2) {
                        repeat(cardsPerColumn) { index ->
                            CollageCard(
                                url = columnCovers.getOrNull(index),
                                placeholder = placeholderColors[(index + column) % placeholderColors.size],
                                height = cardHeight,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CollageCard(
    url: String?,
    placeholder: Color,
    height: Dp,
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(height)
            .clip(ShapeLargeIncreased)
            .background(placeholder.copy(alpha = 0.6f)),
    ) {
        if (url != null) {
            AsyncImage(
                model = ImageRequest.Builder(LocalContext.current)
                    .data(url)
                    .crossfade(true)
                    .build(),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        }
    }
}

// ── Step 2: Your stats ────────────────────────────────────────────────────────

/** Content height from which the stats step opens up its header and gaps. */
private val StatsRoomyHeight = 720.dp
private val StatsHeaderHeight = 168.dp
private val StatsHeaderHeightRoomy = 232.dp
/** Width from which the four stat tiles fit in a single row. */
private val StatsSingleRowWidth = 480.dp
private const val STATS_SINGLE_ROW_MAX_FONT_SCALE = 1.3f
private val AvatarSize = 80.dp
private val AvatarRing = 3.dp

/** How the import as a whole stands, read from the rows. */
private enum class ImportOutcome { IMPORTING, COMPLETE, PARTIAL, FAILED }

private val ImportState.rows get() = listOf(animeList, mangaList, watching, airing)

private val ImportState.outcome: ImportOutcome
    get() = when {
        !isFinished -> ImportOutcome.IMPORTING
        rows.all { it.status == ImportRowStatus.DONE } -> ImportOutcome.COMPLETE
        rows.any { it.status == ImportRowStatus.DONE } -> ImportOutcome.PARTIAL
        else -> ImportOutcome.FAILED
    }

/**
 * A short blurred header with the avatar and name, the import card and the anime stats, with
 * Continue pinned below. Tall screens get a roomier layout; small screens and large fonts scroll.
 */
@Composable
private fun StatsStep(
    username: String?,
    profilePicture: String?,
    importState: ImportState,
    onContinue: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val finished = importState.isFinished

    Scaffold(
        containerColor = colors.background,
        // The header draws behind the status bar; the bottom bar handles its own inset
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            CenteredColumn(
                modifier = Modifier
                    .background(colors.background)
                    .navigationBarsPadding()
                    .padding(horizontal = Spacing24, vertical = Spacing12),
            ) {
                LargeActionButton(
                    text = stringResource(
                        if (finished) R.string.onboarding_continue else R.string.onboarding_syncing
                    ),
                    onClick = onContinue,
                    enabled = finished,
                )
            }
        },
    ) { padding ->
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
        ) {
            val roomy = maxHeight >= StatsRoomyHeight
            val sectionGap = if (roomy) Spacing20 else Spacing12

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState()),
            ) {
                StatsHeader(
                    heroImage = importState.heroImage,
                    username = username,
                    profilePicture = profilePicture,
                    minHeight = if (roomy) StatsHeaderHeightRoomy else StatsHeaderHeight,
                )

                CenteredColumn(modifier = Modifier.padding(horizontal = Spacing24)) {
                    Spacer(Modifier.height(sectionGap))
                    Text(
                        text = stringResource(
                            when (importState.outcome) {
                                ImportOutcome.IMPORTING -> R.string.onboarding_import_desc
                                ImportOutcome.COMPLETE -> R.string.onboarding_import_done_desc
                                ImportOutcome.PARTIAL -> R.string.onboarding_import_partial_desc
                                ImportOutcome.FAILED -> R.string.onboarding_import_failed_desc
                            }
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.onSurfaceVariant,
                        modifier = Modifier.revealOnEnter(2),
                    )
                    Spacer(Modifier.height(Spacing12))
                    ImportCard(
                        state = importState,
                        rowPadding = if (roomy) Spacing8 else Spacing4,
                        modifier = Modifier.revealOnEnter(3),
                    )
                    Spacer(Modifier.height(if (roomy) Spacing8 else Spacing4))
                    StatsGrid(
                        stats = importState.stats,
                        isLoading = importState.animeList.status == ImportRowStatus.WAITING ||
                                importState.animeList.status == ImportRowStatus.LOADING,
                        modifier = Modifier.revealOnEnter(4),
                    )
                    Spacer(Modifier.height(sectionGap))
                    BackgroundRefreshNote(modifier = Modifier.revealOnEnter(5))
                    Spacer(Modifier.height(Spacing12))
                }
            }
        }
    }
}

/**
 * The cover of an airing show from the user's list, blurred, fading into the background (a plain
 * tint if there's none), with the avatar and "Okaeri, name" sitting on its lower edge. Grows past
 * [minHeight] when large fonts need it.
 */
@Composable
private fun StatsHeader(
    heroImage: String?,
    username: String?,
    profilePicture: String?,
    minHeight: Dp,
) {
    val colors = MaterialTheme.colorScheme
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = minHeight)
            .background(colors.primaryContainer),
        contentAlignment = Alignment.BottomCenter,
    ) {
        if (heroImage != null) {
            AsyncImage(
                model = ImageRequest.Builder(LocalContext.current)
                    .data(heroImage)
                    .crossfade(true)
                    .build(),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .matchParentSize()
                    // Blur needs Android 12+; older versions get the dimmed picture
                    .blur(28.dp)
                    .graphicsLayer {
                        alpha = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) 0.9f else 0.55f
                    },
            )
        }
        Box(
            modifier = Modifier
                .matchParentSize()
                .background(
                    Brush.verticalGradient(
                        0f to colors.background.copy(alpha = 0.15f),
                        0.5f to colors.background.copy(alpha = 0.45f),
                        1f to colors.background,
                    )
                )
        )
        CenteredColumn(
            modifier = Modifier
                .statusBarsPadding()
                .padding(start = Spacing24, end = Spacing24, top = Spacing16),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                ProfileAvatar(
                    picture = profilePicture,
                    modifier = Modifier.revealOnEnter(0),
                )
                Spacer(Modifier.width(Spacing16))
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .revealOnEnter(1)
                        // Read as one greeting
                        .semantics(mergeDescendants = true) { heading() },
                ) {
                    Text(
                        text = stringResource(R.string.onboarding_okaeri),
                        style = MaterialTheme.typography.titleMediumEmphasized,
                        color = colors.primary,
                    )
                    Text(
                        // The name can arrive a moment after the token
                        text = username?.takeIf { it.isNotBlank() }
                            ?: stringResource(R.string.onboarding_welcome_back),
                        style = MaterialTheme.typography.headlineSmallEmphasized,
                        color = colors.onBackground,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

/** Avatar in a 12-sided cookie with a thin primary ring. */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun ProfileAvatar(
    picture: String?,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    val shape = MaterialShapes.Cookie12Sided.toShape()

    Box(
        modifier = modifier
            .size(AvatarSize)
            .clip(shape)
            .background(colors.primary)
            .padding(AvatarRing)
            .clip(shape)
            .background(colors.primaryContainer),
    ) {
        AsyncImage(
            model = ImageRequest.Builder(LocalContext.current)
                .data(picture)
                .crossfade(true)
                .build(),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            placeholder = painterResource(R.drawable.ic_round_person_24),
            error = painterResource(R.drawable.ic_round_person_24),
            modifier = Modifier.fillMaxSize(),
        )
    }
}

/** The import's outcome, one progress segment per row, and a row for each part of the account. */
@Composable
private fun ImportCard(
    state: ImportState,
    rowPadding: Dp,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    val outcome = state.outcome
    val rows = state.rows

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = ShapeCardLarge,
        color = colors.surfaceContainer,
    ) {
        Column(modifier = Modifier.padding(CardPadding)) {
            Text(
                text = stringResource(
                    when (outcome) {
                        ImportOutcome.IMPORTING -> R.string.onboarding_import_title
                        ImportOutcome.COMPLETE -> R.string.onboarding_import_done_title
                        ImportOutcome.PARTIAL -> R.string.onboarding_import_partial_title
                        ImportOutcome.FAILED -> R.string.onboarding_import_failed_title
                    }
                ),
                style = MaterialTheme.typography.titleMediumEmphasized,
                color = if (outcome == ImportOutcome.FAILED) colors.error else colors.onSurface,
                modifier = Modifier.semantics {
                    heading()
                    liveRegion = LiveRegionMode.Polite
                },
            )
            Text(
                text = stringResource(
                    R.string.onboarding_import_ready,
                    rows.count { it.status == ImportRowStatus.DONE },
                    rows.size,
                ),
                style = MaterialTheme.typography.bodySmall,
                color = colors.onSurfaceVariant,
            )
            Spacer(Modifier.height(Spacing12))
            ImportProgressBar(rows = rows)
            Spacer(Modifier.height(Spacing8))
            ImportRowItem(
                icon = Icons.Filled.Tv,
                label = stringResource(R.string.onboarding_import_anime),
                row = state.animeList,
                valueText = { pluralStringResource(R.plurals.import_entries, it, it) },
                verticalPadding = rowPadding,
            )
            ImportRowItem(
                icon = Icons.AutoMirrored.Rounded.MenuBook,
                label = stringResource(R.string.onboarding_import_manga),
                row = state.mangaList,
                valueText = { pluralStringResource(R.plurals.import_entries, it, it) },
                verticalPadding = rowPadding,
            )
            ImportRowItem(
                icon = Icons.Rounded.PlayCircle,
                label = stringResource(R.string.onboarding_import_watching),
                row = state.watching,
                valueText = { pluralStringResource(R.plurals.import_shows, it, it) },
                verticalPadding = rowPadding,
            )
            ImportRowItem(
                icon = Icons.Rounded.LiveTv,
                label = stringResource(R.string.onboarding_import_airing),
                row = state.airing,
                valueText = { pluralStringResource(R.plurals.import_shows, it, it) },
                verticalPadding = rowPadding,
            )
        }
    }
}

/**
 * One connected segment per row, coloured by that row's real status, so a failed part never reads
 * as progress. Decorative for TalkBack: the count and the rows say the same in words.
 */
@Composable
private fun ImportProgressBar(rows: List<ImportRow>) {
    val colors = MaterialTheme.colorScheme
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clearAndSetSemantics {},
        horizontalArrangement = Arrangement.spacedBy(ConnectedGap),
    ) {
        rows.forEachIndexed { index, row ->
            val color by animateColorAsState(
                targetValue = when (row.status) {
                    ImportRowStatus.DONE -> colors.primary
                    ImportRowStatus.FAILED -> colors.error
                    ImportRowStatus.LOADING -> colors.primaryContainer
                    ImportRowStatus.WAITING -> colors.surfaceContainerHighest
                },
                animationSpec = Motion.effects(),
                label = "importSegment",
            )
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(Spacing8)
                    .clip(
                        connectedRowShape(
                            isFirst = index == 0,
                            isLast = index == rows.lastIndex,
                            outer = CornerSize(50),
                        )
                    )
                    .background(color),
            )
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun ImportRowItem(
    icon: ImageVector,
    label: String,
    row: ImportRow,
    valueText: @Composable (Int) -> String,
    verticalPadding: Dp,
) {
    val colors = MaterialTheme.colorScheme
    val failed = row.status == ImportRowStatus.FAILED
    val iconContainer by animateColorAsState(
        targetValue = when (row.status) {
            ImportRowStatus.DONE -> colors.primaryContainer
            ImportRowStatus.FAILED -> colors.errorContainer
            else -> colors.surfaceContainerHighest
        },
        animationSpec = Motion.effects(),
        label = "importIconContainer",
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = verticalPadding)
            // Read as one item by TalkBack: "Anime list, 784 entries, Imported"
            .semantics(mergeDescendants = true) {},
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(IconContainerSize)
                .clip(CircleShape)
                .background(iconContainer),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = when (row.status) {
                    ImportRowStatus.DONE -> colors.onPrimaryContainer
                    ImportRowStatus.FAILED -> colors.onErrorContainer
                    else -> colors.onSurfaceVariant
                },
                modifier = Modifier.size(IconSizeMedium),
            )
        }
        Spacer(Modifier.width(Spacing12))
        // Label above its value, so neither gets squeezed by large fonts or long translations
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyLarge,
                color = colors.onSurface,
            )
            Text(
                text = when (row.status) {
                    ImportRowStatus.WAITING -> stringResource(R.string.onboarding_import_waiting)
                    ImportRowStatus.LOADING -> stringResource(R.string.onboarding_import_loading)
                    ImportRowStatus.DONE -> valueText(row.value)
                    ImportRowStatus.FAILED -> stringResource(R.string.onboarding_import_row_failed)
                },
                style = MaterialTheme.typography.bodyMedium,
                color = if (failed) colors.error else colors.onSurfaceVariant,
            )
        }
        Spacer(Modifier.width(Spacing8))
        Box(modifier = Modifier.size(IconSizeDefault), contentAlignment = Alignment.Center) {
            when (row.status) {
                ImportRowStatus.LOADING -> LoadingIndicator(
                    modifier = Modifier
                        .size(IconSizeDefault)
                        .clearAndSetSemantics {},
                )
                ImportRowStatus.DONE -> Icon(
                    imageVector = Icons.Rounded.Check,
                    contentDescription = stringResource(R.string.onboarding_import_row_done),
                    tint = colors.primary,
                )
                ImportRowStatus.FAILED -> Icon(
                    imageVector = Icons.Rounded.PriorityHigh,
                    // The row's text already says it failed
                    contentDescription = null,
                    tint = colors.error,
                )
                ImportRowStatus.WAITING -> Unit
            }
        }
    }
}

/**
 * Days watched, episodes, mean score and completed, two by two, or in one row when there's room.
 * The space is there from the start, so nothing jumps when the numbers arrive.
 */
@Composable
private fun StatsGrid(
    stats: QuickStats?,
    isLoading: Boolean,
    modifier: Modifier = Modifier,
) {
    val number = remember { NumberFormat.getIntegerInstance() }
    val locale = java.util.Locale.getDefault()
    val tiles = listOf(
        stringResource(R.string.days) to
                stats?.let { String.format(locale, "%.1f", it.daysWatched) },
        stringResource(R.string.episodes) to
                stats?.let { number.format(it.episodes) },
        stringResource(R.string.mean_score) to
                stats?.takeIf { it.meanScore > 0f }
                    ?.let { String.format(locale, "%.2f", it.meanScore) },
        stringResource(R.string.completed) to
                stats?.let { number.format(it.completed) },
    )

    Column(modifier = modifier.fillMaxWidth()) {
        GroupLabel(text = stringResource(R.string.onboarding_anime_stats))
        BoxWithConstraints {
            val singleRow = maxWidth >= StatsSingleRowWidth &&
                    LocalDensity.current.fontScale <= STATS_SINGLE_ROW_MAX_FONT_SCALE
            Column(verticalArrangement = Arrangement.spacedBy(Spacing8)) {
                tiles.chunked(if (singleRow) tiles.size else 2).forEach { rowTiles ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(IntrinsicSize.Max),
                        horizontalArrangement = Arrangement.spacedBy(Spacing8),
                    ) {
                        rowTiles.forEach { (label, value) ->
                            StatTile(
                                value = value,
                                label = label,
                                isLoading = isLoading,
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight(),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StatTile(
    value: String?,
    label: String,
    isLoading: Boolean,
    modifier: Modifier = Modifier,
) {
    val shown = value ?: UNKNOWN_CHAR
    val spoken = if (isLoading) stringResource(R.string.loading) else shown
    Surface(
        modifier = modifier.clearAndSetSemantics { contentDescription = "$label, $spoken" },
        shape = ShapeLargeIncreased,
        color = MaterialTheme.colorScheme.surfaceContainer,
    ) {
        Column(
            modifier = Modifier.padding(horizontal = Spacing8, vertical = Spacing12),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Text(
                text = shown,
                style = MaterialTheme.typography.headlineSmallEmphasized,
                color = MaterialTheme.colorScheme.primary,
                maxLines = 1,
                modifier = Modifier.defaultPlaceholder(visible = isLoading),
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun BackgroundRefreshNote(modifier: Modifier = Modifier) {
    val color = MaterialTheme.colorScheme.onSurfaceVariant
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = Icons.Rounded.Info,
            contentDescription = null,
            tint = color,
            modifier = Modifier.size(IconSizeCompact),
        )
        Spacer(Modifier.width(IconTextSpacing))
        Text(
            text = stringResource(R.string.onboarding_background_refresh),
            style = MaterialTheme.typography.bodySmall,
            color = color,
        )
    }
}

// ── Previews ──────────────────────────────────────────────────────────────────

@Preview(showSystemUi = true)
@Composable
private fun LoginStepPreview() {
    MoeListTheme(darkTheme = true) {
        LoginStep(
            covers = emptyList(),
            isLoading = false,
            onLoginClick = {},
            onGuestClick = {},
            onCreateAccountClick = {},
        )
    }
}

@Composable
private fun StatsStepSample(
    importState: ImportState,
    darkTheme: Boolean,
    pureBlack: Boolean = false,
) {
    MoeListTheme(darkTheme = darkTheme, useBlackColors = pureBlack) {
        StatsStep(
            username = "ahmed02050",
            profilePicture = null,
            importState = importState,
            onContinue = {},
        )
    }
}

private val PreviewStats =
    QuickStats(daysWatched = 128.4f, episodes = 6812, meanScore = 7.8f, completed = 412)

@Preview(name = "Importing", showSystemUi = true)
@Composable
private fun StatsStepImportingPreview() {
    StatsStepSample(
        importState = ImportState(
            animeList = ImportRow(ImportRowStatus.DONE, 784),
            mangaList = ImportRow(ImportRowStatus.LOADING),
            watching = ImportRow(ImportRowStatus.DONE, 14),
            airing = ImportRow(ImportRowStatus.LOADING),
            stats = PreviewStats,
        ),
        darkTheme = true,
    )
}

@Preview(name = "Complete, light", showSystemUi = true)
@Preview(name = "Complete, tablet", device = "spec:width=1280dp,height=800dp,dpi=240")
@Composable
private fun StatsStepCompletePreview() {
    StatsStepSample(
        importState = ImportState(
            animeList = ImportRow(ImportRowStatus.DONE, 784),
            mangaList = ImportRow(ImportRowStatus.DONE, 96),
            watching = ImportRow(ImportRowStatus.DONE, 14),
            airing = ImportRow(ImportRowStatus.DONE, 9),
            stats = PreviewStats,
            isFinished = true,
        ),
        darkTheme = false,
    )
}

@Preview(name = "Partial, pure black", showSystemUi = true)
@Composable
private fun StatsStepPartialPreview() {
    StatsStepSample(
        importState = ImportState(
            animeList = ImportRow(ImportRowStatus.DONE, 784),
            mangaList = ImportRow(ImportRowStatus.FAILED),
            watching = ImportRow(ImportRowStatus.DONE, 14),
            airing = ImportRow(ImportRowStatus.FAILED),
            stats = PreviewStats,
            isFinished = true,
        ),
        darkTheme = true,
        pureBlack = true,
    )
}

@Preview(name = "Failed, small screen, large font", device = "spec:width=320dp,height=640dp", fontScale = 1.5f)
@Composable
private fun StatsStepFailedPreview() {
    StatsStepSample(
        importState = ImportState(
            animeList = ImportRow(ImportRowStatus.FAILED),
            mangaList = ImportRow(ImportRowStatus.FAILED),
            watching = ImportRow(ImportRowStatus.FAILED),
            airing = ImportRow(ImportRowStatus.FAILED),
            isFinished = true,
        ),
        darkTheme = true,
    )
}
