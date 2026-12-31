package com.axiel7.moelist.ui.onboarding

import androidx.compose.foundation.layout.FlowRow
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.graphics.shapes.RoundedPolygon
import com.axiel7.moelist.ui.composables.preferences.SettingsIcon
import com.axiel7.moelist.ui.icons.automirrored.rounded.ArrowBack
import com.axiel7.moelist.ui.icons.automirrored.rounded.ArrowForward
import com.axiel7.moelist.ui.icons.rounded.Check
import com.axiel7.moelist.ui.icons.rounded.CheckCircle
import com.axiel7.moelist.ui.icons.rounded.Refresh
import com.axiel7.moelist.ui.icons.rounded.Schedule
import com.axiel7.moelist.ui.theme.ConnectedGap
import com.axiel7.moelist.ui.theme.ContentMaxWidth
import com.axiel7.moelist.ui.theme.IconContainerSize
import com.axiel7.moelist.ui.theme.IconSizeCompact
import com.axiel7.moelist.ui.theme.MinTouchTarget
import com.axiel7.moelist.ui.theme.ScreenPadding
import com.axiel7.moelist.ui.theme.ShapeExtraLarge
import com.axiel7.moelist.ui.theme.Spacing4
import com.axiel7.moelist.ui.theme.connectedGridShape
import com.axiel7.moelist.ui.theme.labelAutoSize
import com.axiel7.moelist.ui.composables.revealOnEnter
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import android.os.Build
import androidx.compose.foundation.layout.WindowInsets
import com.axiel7.moelist.ui.composables.GroupLabel
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ContainedLoadingIndicator
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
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
import com.axiel7.moelist.ui.icons.rounded.LiveTv
import com.axiel7.moelist.ui.icons.rounded.PlayCircle
import com.axiel7.moelist.ui.icons.rounded.PriorityHigh
import com.axiel7.moelist.ui.login.LoginButton
import com.axiel7.moelist.ui.login.openLoginUrl
import com.axiel7.moelist.ui.main.MainViewModel
import com.axiel7.moelist.ui.main.SessionStatus
import com.axiel7.moelist.ui.theme.ButtonHeightMedium
import com.axiel7.moelist.ui.theme.Spacing24
import com.axiel7.moelist.ui.theme.Spacing20
import com.axiel7.moelist.ui.theme.Spacing16
import com.axiel7.moelist.ui.theme.Spacing12
import com.axiel7.moelist.ui.theme.Spacing8
import com.axiel7.moelist.ui.theme.MoeListTheme
import com.axiel7.moelist.ui.theme.Motion
import com.axiel7.moelist.utils.ContextExtensions.openCustomTab
import kotlinx.coroutines.launch
import org.koin.androidx.compose.koinViewModel
import com.axiel7.moelist.utils.UNKNOWN_CHAR
import com.axiel7.moelist.ui.composables.defaultPlaceholder
import com.axiel7.moelist.ui.composables.LargeActionButton
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.graphics.vector.ImageVector
import java.text.NumberFormat

/*
 * Onboarding: Login → Your stats → Your look → Your preferences → Home.
 *
 * - Login: a slowly scrolling, tilted collage of this season's covers (from MyAnimeList) behind a
 *   rounded panel with "Continue with MyAnimeList" and "Continue as guest".
 * - Your stats: the greeting, what the account holds, and a few fun numbers.
 * - Your look: theme, pure black and colours.
 * - Your preferences: start tab, title language, list style and NSFW.
 *
 * A guest goes Login → Your look → Your preferences → Home. If they log in later, only Your
 * stats is shown, once (see MainActivity / DefaultPreferencesRepository.welcomePending).
 */

private enum class OnboardingStep { LOGIN, STATS, LOOK, PREFERENCES }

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
    // True when the settings steps were opened with "Continue as guest" (no stats step before it)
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

    // Back goes one step back: from "Your look" to the login screen for a guest, or the stats
    // otherwise. Back on the stats does nothing (the account is already connected), and on the
    // login screen it leaves the app as usual.
    val back: () -> Unit = {
        stepName = when {
            step == OnboardingStep.PREFERENCES -> OnboardingStep.LOOK.name
            asGuest -> OnboardingStep.LOGIN.name
            else -> OnboardingStep.STATS.name
        }
    }
    BackHandler(
        enabled = step == OnboardingStep.LOOK || step == OnboardingStep.PREFERENCES,
        onBack = back,
    )
    // Guests have no stats step
    val stepCount = if (asGuest) 2 else 3
    val finish = if (asGuest && !isLoggedIn) onContinueAsGuest else onFinished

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
                    onLoginClick = { useExternalBrowser ->
                        isOpeningLogin = true
                        scope.launch {
                            try {
                                val url = viewModel.generateLoginUrl()
                                context.openLoginUrl(url, useExternalBrowser)
                            } finally {
                                isOpeningLogin = false
                            }
                        }
                    },
                    // Guests pick their look first, then go to Home
                    onGuestClick = {
                        asGuest = true
                        stepName = OnboardingStep.LOOK.name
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
                    stepCount = if (statsOnly) null else 3,
                    onRetry = { onboardingViewModel.retryImport() },
                    onContinue = {
                        if (statsOnly) {
                            onFinished()
                        } else {
                            stepName = OnboardingStep.LOOK.name
                        }
                    },
                )
            }

            OnboardingStep.LOOK -> {
                val theme by onboardingViewModel.theme.collectAsStateWithLifecycle()
                val pureBlack by onboardingViewModel.pureBlack.collectAsStateWithLifecycle()
                val colorPalette by onboardingViewModel.colorPalette.collectAsStateWithLifecycle()
                LookStep(
                    theme = theme,
                    pureBlack = pureBlack,
                    colorPalette = colorPalette,
                    step = stepCount - 1,
                    stepCount = stepCount,
                    onThemeChange = { onboardingViewModel.setTheme(it) },
                    onPureBlackChange = { onboardingViewModel.setPureBlack(it) },
                    onColorPaletteChange = { onboardingViewModel.setColorPalette(it) },
                    onBack = back,
                    onNext = { stepName = OnboardingStep.PREFERENCES.name },
                    onSkip = finish,
                )
            }

            OnboardingStep.PREFERENCES -> {
                val startTab by onboardingViewModel.startTab.collectAsStateWithLifecycle()
                val titleLanguage by onboardingViewModel.titleLanguage.collectAsStateWithLifecycle()
                val titleSample by onboardingViewModel.titleSample.collectAsStateWithLifecycle()
                val useListTabs by onboardingViewModel.useListTabs.collectAsStateWithLifecycle()
                val nsfw by onboardingViewModel.nsfw.collectAsStateWithLifecycle()
                PreferencesStep(
                    startTab = startTab,
                    titleLanguage = titleLanguage,
                    titleSample = titleSample,
                    useListTabs = useListTabs,
                    nsfw = nsfw,
                    step = stepCount,
                    stepCount = stepCount,
                    onStartTabChange = { onboardingViewModel.setStartTab(it) },
                    onTitleLanguageChange = { onboardingViewModel.setTitleLanguage(it) },
                    onUseListTabsChange = { onboardingViewModel.setUseListTabs(it) },
                    onNsfwChange = { onboardingViewModel.setNsfw(it) },
                    onBack = back,
                    onDone = finish,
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

/** Centred, width-capped column for tablets and landscape. */
@Composable
internal fun CenteredColumn(
    modifier: Modifier = Modifier,
    minHeight: Dp = 0.dp,
    verticalArrangement: Arrangement.Vertical = Arrangement.Top,
    content: @Composable ColumnScope.() -> Unit,
) {
    Box(modifier = modifier.fillMaxWidth(), contentAlignment = Alignment.TopCenter) {
        Column(
            modifier = Modifier
                .widthIn(max = 560.dp)
                .fillMaxWidth()
                .heightIn(min = minHeight),
            verticalArrangement = verticalArrangement,
            content = content,
        )
    }
}

/** How far along onboarding is, as a bar and in words. TalkBack reads "Step 1 of 3". */
@Composable
private fun StepIndicator(step: Int, stepCount: Int) {
    val label = stringResource(R.string.onboarding_step, step, stepCount)
    val target = step.toFloat() / stepCount
    // Starts where the previous step ended, so the bar visibly advances
    val progress = remember {
        Animatable((step - 1).toFloat() / stepCount)
    }
    val spec = Motion.slowEffects<Float>()
    LaunchedEffect(target) { progress.animateTo(target, spec) }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = Spacing12)
            .clearAndSetSemantics { contentDescription = label },
        horizontalArrangement = Arrangement.spacedBy(Spacing12),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        LinearProgressIndicator(
            progress = { progress.value },
            modifier = Modifier
                .weight(1f)
                .height(ProgressBarHeight),
            trackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

/**
 * The bar pinned to the bottom of every step after the login: the progress, an optional Back
 * button and the main button.
 *
 * @param step current step, or null to leave the progress out
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun OnboardingBottomBar(
    step: Int?,
    stepCount: Int,
    primaryText: String,
    onPrimaryClick: () -> Unit,
    onBack: (() -> Unit)? = null,
    // The last step ends with a check instead of an arrow
    isLastStep: Boolean = false,
) {
    CenteredColumn(
        modifier = Modifier
            .background(MaterialTheme.colorScheme.background)
            .navigationBarsPadding()
            .padding(horizontal = ScreenPadding, vertical = Spacing12),
    ) {
        if (step != null) StepIndicator(step = step, stepCount = stepCount)
        Row(
            horizontalArrangement = Arrangement.spacedBy(Spacing8),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (onBack != null) {
                FilledTonalIconButton(
                    onClick = onBack,
                    shapes = IconButtonDefaults.shapes(),
                    modifier = Modifier.size(ButtonHeightMedium),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = stringResource(R.string.back),
                    )
                }
            }
            LargeActionButton(
                text = primaryText,
                onClick = onPrimaryClick,
                modifier = Modifier.weight(1f),
                trailingIcon = {
                    Icon(
                        imageVector = if (isLastStep) Icons.Rounded.Check
                        else Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = null,
                    )
                },
            )
        }
    }
}

// ── Step 1: Login ─────────────────────────────────────────────────────────────

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun LoginStep(
    covers: List<String>,
    isLoading: Boolean,
    onLoginClick: (useExternalBrowser: Boolean) -> Unit,
    onGuestClick: () -> Unit,
    onCreateAccountClick: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme

    BoxWithConstraints(modifier = Modifier.fillMaxSize().background(colors.background)) {
        val short = maxHeight < LoginShortHeight
        val logoSize = if (short) LoginLogoSizeShort else LoginLogoSize
        CoverCollage(
            covers = covers,
            modifier = Modifier.fillMaxSize(),
        )
        // Keeps the status bar readable over the covers
        TopScrim()

        // The panel, only as wide as its content on tablets and in landscape, so the covers show
        // beside it. Never runs under the status bar; it scrolls when it doesn't fit.
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .statusBarsPadding()
                .padding(top = Spacing12)
                .widthIn(max = ContentMaxWidth)
                .fillMaxWidth(),
        ) {
            Surface(
                modifier = Modifier
                    .padding(top = logoSize / 2)
                    .fillMaxWidth(),
                shape = LoginPanelShape,
                color = colors.surfaceContainerLow,
            ) {
                Column(
                    modifier = Modifier
                        .navigationBarsPadding()
                        // Outside the scroll, so the text never passes behind the logo
                        .padding(top = logoSize / 2 + Spacing8)
                        .verticalScroll(rememberScrollState())
                        .padding(
                            start = Spacing24, end = Spacing24, top = Spacing4, bottom = Spacing12,
                        ),
                ) {
                    LoginPanelContent(
                        short = short,
                        isLoading = isLoading,
                        onLoginClick = onLoginClick,
                        onGuestClick = onGuestClick,
                        onCreateAccountClick = onCreateAccountClick,
                    )
                }
            }
            // The logo is a white mark made for the launcher icon, so it needs its own background
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .revealOnEnter(0)
                    .size(logoSize)
                    .clip(MaterialShapes.Cookie9Sided.toShape())
                    .background(colors.primary),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_yumelist_logo),
                    contentDescription = null,
                    tint = colors.onPrimary,
                    modifier = Modifier.fillMaxSize(),
                )
            }
        }
    }
}

/** Fades the page colour in at the top, behind the status bar. */
@Composable
private fun BoxScope.TopScrim() {
    val background = MaterialTheme.colorScheme.background
    Box(
        modifier = Modifier
            .align(Alignment.TopCenter)
            .fillMaxWidth()
            .height(TopScrimHeight)
            .background(
                Brush.verticalGradient(listOf(background.copy(alpha = 0.7f), Color.Transparent))
            )
    )
}

/** App name, headline, buttons and the sign-up link. */
@Composable
private fun ColumnScope.LoginPanelContent(
    short: Boolean,
    isLoading: Boolean,
    onLoginClick: (useExternalBrowser: Boolean) -> Unit,
    onGuestClick: () -> Unit,
    onCreateAccountClick: () -> Unit,
) {
    Text(
        text = stringResource(R.string.app_name),
        style = MaterialTheme.typography.titleMediumEmphasized,
        color = MaterialTheme.colorScheme.primary,
        textAlign = TextAlign.Center,
        modifier = Modifier
            .fillMaxWidth()
            .revealOnEnter(0),
    )
    Spacer(Modifier.height(Spacing8))
    Text(
        text = stringResource(R.string.onboarding_headline),
        style = if (short) MaterialTheme.typography.headlineMediumEmphasized
        else MaterialTheme.typography.displaySmallEmphasized,
        color = MaterialTheme.colorScheme.onSurface,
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
    Spacer(Modifier.height(if (short) Spacing16 else Spacing24))

    LoginButton(
        isLoading = isLoading,
        onClick = { onLoginClick(false) },
        text = stringResource(R.string.continue_with_mal),
        modifier = Modifier.revealOnEnter(3),
    )
    Spacer(Modifier.height(Spacing8))
    FilledTonalButton(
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
    TextButton(
        onClick = { if (!isLoading) onLoginClick(true) },
        shapes = ButtonDefaults.shapes(),
        modifier = Modifier
            .align(Alignment.CenterHorizontally)
            .revealOnEnter(5),
    ) {
        Text(
            text = stringResource(R.string.onboarding_use_browser),
            textAlign = TextAlign.Center,
        )
    }
    // Wraps, so with large fonts the link moves to its own line
    FlowRow(
        modifier = Modifier
            .fillMaxWidth()
            .revealOnEnter(5),
        horizontalArrangement = Arrangement.Center,
        itemVerticalAlignment = Alignment.CenterVertically,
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
    val gap = Spacing12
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
            .clip(ShapeExtraLarge)
            .background(placeholder),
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

/** Above this font scale the account and stat tiles get a full row each. */
private const val ACCOUNT_TWO_COLUMNS_MAX_FONT_SCALE = 1.3f
private val StatsBannerHeight = 176.dp
private val StatsBannerShape = RoundedCornerShape(bottomStart = 48.dp, bottomEnd = 48.dp)
/** How far down the banner the avatar starts; the rest of it hangs below the banner. */
private val AvatarTop = 104.dp
private val AvatarSize = 128.dp
/** The same for windows shorter than [StatsShortHeight]. */
private val StatsBannerHeightShort = 88.dp
private val AvatarTopShort = 32.dp
private val AvatarSizeShort = 88.dp
private val StatsShortHeight = 480.dp
/** Gap in the page colour between the avatar and the banner. */
private val AvatarRing = 6.dp
private val DaysIconSize = 72.dp
private val ProgressBarHeight = 8.dp
private val ImportProgressWidth = 120.dp
/** Screens shorter than this get a smaller login headline and logo. */
private val LoginShortHeight = 700.dp
private val LoginLogoSize = 104.dp
private val LoginLogoSizeShort = 72.dp
private val LoginPanelShape = RoundedCornerShape(topStart = 48.dp, topEnd = 48.dp)
private val TopScrimHeight = 96.dp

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
 * The greeting under a blurred cover, what the account holds and the anime stats, with Continue
 * pinned below. Everything fits a normal phone; small screens and large fonts scroll.
 */
@Composable
private fun StatsStep(
    username: String?,
    profilePicture: String?,
    importState: ImportState,
    stepCount: Int?,
    onRetry: () -> Unit,
    onContinue: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme

    Scaffold(
        containerColor = colors.background,
        // The header draws behind the status bar; the bottom bar handles its own inset
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            OnboardingBottomBar(
                step = if (stepCount != null) 1 else null,
                stepCount = stepCount ?: 1,
                // Not held back by a slow connection: the tiles show the progress, and the
                // import goes on during the next steps
                primaryText = stringResource(R.string.onboarding_continue),
                onPrimaryClick = onContinue,
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState()),
        ) {
            StatsHeader(
                heroImage = importState.heroImage,
                username = username,
                profilePicture = profilePicture,
            )

            CenteredColumn(modifier = Modifier.padding(horizontal = ScreenPadding)) {
                Spacer(Modifier.height(Spacing8))
                ImportSection(
                    state = importState,
                    onRetry = onRetry,
                    modifier = Modifier.revealOnEnter(3),
                )
                StatsGrid(
                    stats = importState.stats,
                    isLoading = importState.animeList.status == ImportRowStatus.WAITING ||
                            importState.animeList.status == ImportRowStatus.LOADING,
                    modifier = Modifier.revealOnEnter(4),
                )
                Spacer(Modifier.height(Spacing12))
            }
        }
    }
}

/**
 * A rounded banner with the cover of an airing show from the user's list, blurred (a plain tint
 * if there's none), the avatar on its lower edge, then "Okaeri," and the full username.
 */
@Composable
private fun StatsHeader(
    heroImage: String?,
    username: String?,
    profilePicture: String?,
) {
    val colors = MaterialTheme.colorScheme
    // Landscape phones get a lower banner, so the account shows without scrolling far
    val short = LocalWindowInfo.current.containerDpSize.height < StatsShortHeight
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(if (short) StatsBannerHeightShort else StatsBannerHeight)
                    .clip(StatsBannerShape)
                    .background(colors.primaryContainer),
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
                            .fillMaxSize()
                            // Blur needs Android 12+; older versions get the dimmed picture
                            .blur(28.dp)
                            .graphicsLayer {
                                alpha = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) 0.75f
                                else 0.45f
                            },
                    )
                }
                // Keeps the status bar readable over the cover
                TopScrim()
            }
            ProfileAvatar(
                picture = profilePicture,
                size = if (short) AvatarSizeShort else AvatarSize,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = if (short) AvatarTopShort else AvatarTop)
                    .revealOnEnter(0),
            )
        }
        CenteredColumn(modifier = Modifier.padding(horizontal = Spacing24)) {
            Spacer(Modifier.height(Spacing4))
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .revealOnEnter(1)
                    // Read as one greeting
                    .semantics(mergeDescendants = true) { heading() },
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = stringResource(R.string.onboarding_okaeri),
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.primary,
                )
                // Shrinks when it has to, so the name is always shown in full on one line
                Text(
                    // The name can arrive a moment after the token
                    text = username?.takeIf { it.isNotBlank() }
                        ?: stringResource(R.string.onboarding_welcome_back),
                    style = MaterialTheme.typography.displaySmallEmphasized,
                    color = colors.onBackground,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    softWrap = false,
                    autoSize = labelAutoSize(MaterialTheme.typography.displaySmallEmphasized),
                )
            }
        }
    }
}

/** Avatar in a 12-sided cookie, cut out of the banner by a ring in the page colour. */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun ProfileAvatar(
    picture: String?,
    size: Dp,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    val shape = MaterialShapes.Cookie12Sided.toShape()

    Box(
        modifier = modifier
            .size(size)
            .clip(shape)
            .background(colors.background)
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

/** One of the four parts of the account. */
private class ImportItem(
    val icon: ImageVector,
    val label: String,
    val row: ImportRow,
    val plural: Int,
    /** Shape behind the icon. */
    val shape: RoundedPolygon,
)

/** How loading went, and the four parts of the account two by two in one group. */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun ImportSection(
    state: ImportState,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    val outcome = state.outcome
    val items = listOf(
        ImportItem(
            Icons.Filled.Tv, stringResource(R.string.onboarding_import_anime),
            state.animeList, R.plurals.import_entries, MaterialShapes.Cookie9Sided,
        ),
        ImportItem(
            Icons.AutoMirrored.Rounded.MenuBook, stringResource(R.string.onboarding_import_manga),
            state.mangaList, R.plurals.import_entries, MaterialShapes.Clover4Leaf,
        ),
        ImportItem(
            Icons.Rounded.PlayCircle, stringResource(R.string.onboarding_import_watching),
            state.watching, R.plurals.import_shows, MaterialShapes.Sunny,
        ),
        ImportItem(
            Icons.Rounded.LiveTv, stringResource(R.string.onboarding_import_airing),
            state.airing, R.plurals.import_shows, MaterialShapes.Cookie4Sided,
        ),
    )
    val columns =
        if (LocalDensity.current.fontScale <= ACCOUNT_TWO_COLUMNS_MAX_FONT_SCALE) 2 else 1

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                // Room for Retry from the start, so nothing moves when it appears
                .heightIn(min = MinTouchTarget + Spacing4)
                .padding(start = Spacing8, bottom = Spacing4),
            horizontalArrangement = Arrangement.spacedBy(Spacing8),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(
                    when (outcome) {
                        ImportOutcome.IMPORTING -> R.string.onboarding_import_title
                        ImportOutcome.COMPLETE -> R.string.onboarding_import_done_title
                        ImportOutcome.PARTIAL -> R.string.onboarding_import_partial_title
                        ImportOutcome.FAILED -> R.string.onboarding_import_failed_title
                    }
                ),
                style = MaterialTheme.typography.labelLargeEmphasized,
                color = when (outcome) {
                    ImportOutcome.PARTIAL, ImportOutcome.FAILED -> colors.error
                    else -> colors.primary
                },
                modifier = Modifier
                    .weight(1f)
                    .semantics {
                        heading()
                        liveRegion = LiveRegionMode.Polite
                    },
            )
            when (outcome) {
                ImportOutcome.IMPORTING -> ImportProgressBar(rows = state.rows)
                ImportOutcome.COMPLETE -> Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = null,
                    tint = colors.primary,
                )
                ImportOutcome.PARTIAL, ImportOutcome.FAILED -> FilledTonalButton(
                    onClick = onRetry,
                    shapes = ButtonDefaults.shapes(),
                    contentPadding = ButtonDefaults.contentPaddingFor(
                        buttonHeight = ButtonDefaults.MinHeight,
                        hasStartIcon = true,
                    ),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = null,
                        modifier = Modifier.size(IconSizeCompact),
                    )
                    Spacer(Modifier.width(Spacing8))
                    Text(text = stringResource(R.string.retry))
                }
            }
        }
        val itemRows = items.chunked(columns)
        Column(verticalArrangement = Arrangement.spacedBy(ConnectedGap)) {
            itemRows.forEachIndexed { rowIndex, rowItems ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(IntrinsicSize.Max),
                    horizontalArrangement = Arrangement.spacedBy(ConnectedGap),
                ) {
                    rowItems.forEachIndexed { columnIndex, item ->
                        ImportTile(
                            item = item,
                            shape = connectedGridShape(
                                rowIndex, columnIndex, itemRows.size, columns,
                            ),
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

/**
 * How many of the four parts have loaded. Decorative for TalkBack: the title and the tiles say
 * the same in words.
 */
@Composable
private fun ImportProgressBar(rows: List<ImportRow>) {
    val colors = MaterialTheme.colorScheme
    val done = rows.count { it.status == ImportRowStatus.DONE }
    val progress by animateFloatAsState(
        targetValue = done.toFloat() / rows.size,
        animationSpec = Motion.slowEffects(),
        label = "importProgress",
    )
    LinearProgressIndicator(
        progress = { progress },
        color = if (rows.any { it.status == ImportRowStatus.FAILED }) colors.error
        else colors.primary,
        trackColor = colors.surfaceContainerHighest,
        modifier = Modifier
            .width(ImportProgressWidth)
            .height(ProgressBarHeight)
            .clearAndSetSemantics {},
    )
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun ImportTile(
    item: ImportItem,
    shape: Shape,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    val status = item.row.status
    val failed = status == ImportRowStatus.FAILED
    val spoken = when (status) {
        ImportRowStatus.WAITING -> stringResource(R.string.onboarding_import_waiting)
        ImportRowStatus.LOADING -> stringResource(R.string.onboarding_import_loading)
        ImportRowStatus.DONE -> pluralStringResource(item.plural, item.row.value, item.row.value)
        ImportRowStatus.FAILED -> stringResource(R.string.onboarding_import_row_failed)
    }
    val description = "${item.label}, $spoken"

    Card(
        // Read as one item by TalkBack: "Anime list, 784 entries"
        modifier = modifier.clearAndSetSemantics { contentDescription = description },
        shape = shape,
        colors = CardDefaults.cardColors(
            containerColor = if (failed) colors.errorContainer else colors.surfaceContainer,
            contentColor = if (failed) colors.onErrorContainer else colors.onSurface,
        ),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = Spacing8, vertical = Spacing12),
            horizontalArrangement = Arrangement.spacedBy(Spacing8),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (status == ImportRowStatus.LOADING) {
                ContainedLoadingIndicator(modifier = Modifier.size(IconContainerSize))
            } else {
                SettingsIcon(
                    painter = rememberVectorPainter(
                        if (failed) Icons.Rounded.PriorityHigh else item.icon
                    ),
                    containerColor = if (failed) colors.error else colors.secondaryContainer,
                    contentColor = if (failed) colors.onError else colors.onSecondaryContainer,
                    shape = item.shape.toShape(),
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (status == ImportRowStatus.DONE) {
                        NumberFormat.getIntegerInstance().format(item.row.value)
                    } else UNKNOWN_CHAR,
                    style = MaterialTheme.typography.titleLargeEmphasized,
                )
                Text(
                    text = item.label,
                    style = MaterialTheme.typography.labelMedium,
                    color = if (failed) colors.onErrorContainer else colors.onSurfaceVariant,
                )
            }
        }
    }
}

/**
 * Days watched as the headline number, then episodes, mean score and completed in one row (one
 * per row with very large fonts). The space is there from the start, so nothing jumps when the
 * numbers arrive.
 */
@Composable
private fun StatsGrid(
    stats: QuickStats?,
    isLoading: Boolean,
    modifier: Modifier = Modifier,
) {
    val number = remember { NumberFormat.getIntegerInstance() }
    val locale = java.util.Locale.getDefault()
    val largeFont = LocalDensity.current.fontScale > ACCOUNT_TWO_COLUMNS_MAX_FONT_SCALE
    val tiles = listOf(
        stringResource(R.string.episodes) to
                stats?.let { number.format(it.episodes) },
        stringResource(R.string.mean_score) to
                stats?.takeIf { it.meanScore > 0f }
                    ?.let { String.format(locale, "%.2f", it.meanScore) },
        stringResource(R.string.completed) to
                stats?.let { number.format(it.completed) },
    )
    val tileRows = tiles.chunked(if (largeFont) 1 else tiles.size)

    Column(modifier = modifier.fillMaxWidth()) {
        GroupLabel(text = stringResource(R.string.onboarding_anime_stats))
        Column(verticalArrangement = Arrangement.spacedBy(ConnectedGap)) {
            DaysTile(
                value = stats?.let { String.format(locale, "%.1f", it.daysWatched) },
                isLoading = isLoading,
                largeFont = largeFont,
                // The days tile is the first row of the group
                shape = connectedGridShape(0, 0, tileRows.size + 1, 1),
            )
            tileRows.forEachIndexed { rowIndex, rowTiles ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(IntrinsicSize.Max),
                    horizontalArrangement = Arrangement.spacedBy(ConnectedGap),
                ) {
                    rowTiles.forEachIndexed { columnIndex, (label, value) ->
                        StatTile(
                            value = value,
                            label = label,
                            isLoading = isLoading,
                            shape = connectedGridShape(
                                rowIndex + 1, columnIndex, tileRows.size + 1, rowTiles.size,
                            ),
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

/** Days watched, large, on the accent colour. */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun DaysTile(
    value: String?,
    isLoading: Boolean,
    largeFont: Boolean,
    shape: Shape,
) {
    val colors = MaterialTheme.colorScheme
    val label = stringResource(R.string.days)
    val shown = value ?: UNKNOWN_CHAR
    val spoken = if (isLoading) stringResource(R.string.loading) else shown
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clearAndSetSemantics { contentDescription = "$label, $spoken" },
        shape = shape,
        colors = CardDefaults.cardColors(
            containerColor = colors.primaryContainer,
            contentColor = colors.onPrimaryContainer,
        ),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = Spacing20, vertical = Spacing8),
            horizontalArrangement = Arrangement.spacedBy(Spacing12),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = shown,
                    style = if (largeFont) MaterialTheme.typography.headlineLargeEmphasized
                    else MaterialTheme.typography.displayMediumEmphasized,
                    maxLines = 1,
                    modifier = Modifier.defaultPlaceholder(visible = isLoading),
                )
                Text(text = label, style = MaterialTheme.typography.titleSmall)
            }
            Box(
                modifier = Modifier
                    .size(DaysIconSize)
                    .clip(MaterialShapes.SoftBurst.toShape())
                    .background(colors.primary),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.Schedule,
                    contentDescription = null,
                    tint = colors.onPrimary,
                    modifier = Modifier.size(DaysIconSize / 2),
                )
            }
        }
    }
}

@Composable
private fun StatTile(
    value: String?,
    label: String,
    isLoading: Boolean,
    shape: Shape,
    modifier: Modifier = Modifier,
) {
    val shown = value ?: UNKNOWN_CHAR
    val spoken = if (isLoading) stringResource(R.string.loading) else shown
    Card(
        modifier = modifier.clearAndSetSemantics { contentDescription = "$label, $spoken" },
        shape = shape,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainer,
        ),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = Spacing8, vertical = Spacing12),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Text(
                text = shown,
                style = MaterialTheme.typography.titleLargeEmphasized,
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
            stepCount = 3,
            onRetry = {},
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
