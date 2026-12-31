package com.axiel7.moelist.ui.details.composables

import com.axiel7.moelist.ui.composables.TonalBarButton
import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.material3.Icon
import androidx.compose.material3.LargeFlexibleTopAppBar
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import com.axiel7.moelist.ui.composables.defaultPlaceholder
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.input.pointer.pointerInput
import androidx.core.content.ContextCompat
import com.axiel7.moelist.App
import com.axiel7.moelist.R
import com.axiel7.moelist.data.model.anime.AnimeDetails
import com.axiel7.moelist.data.model.media.MediaStatus
import com.axiel7.moelist.data.model.media.TitleLanguage
import com.axiel7.moelist.ui.composables.LocalSnackbarHostState
import com.axiel7.moelist.ui.composables.SnackbarType
import com.axiel7.moelist.ui.composables.showAppSnackbar
import com.axiel7.moelist.ui.details.MediaDetailsEvent
import com.axiel7.moelist.ui.details.MediaDetailsUiState
import com.axiel7.moelist.ui.icons.Icons
import com.axiel7.moelist.ui.icons.automirrored.rounded.ArrowBack
import com.axiel7.moelist.ui.icons.automirrored.rounded.OpenInNew
import com.axiel7.moelist.ui.icons.rounded.Add
import com.axiel7.moelist.ui.icons.rounded.Edit
import com.axiel7.moelist.ui.icons.rounded.Notifications
import com.axiel7.moelist.ui.icons.rounded.NotificationsOff
import com.axiel7.moelist.ui.icons.rounded.Share
import com.axiel7.moelist.ui.theme.Motion
import com.axiel7.moelist.utils.ContextExtensions.copyToClipBoard
import com.axiel7.moelist.utils.ContextExtensions.openNotificationSettings
import com.axiel7.moelist.utils.DateUtils.parseDate
import kotlinx.coroutines.launch
import java.time.LocalTime
import androidx.compose.material3.DropdownMenuGroup
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.DropdownMenuPopup
import androidx.compose.material3.MenuDefaults
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.foundation.layout.Box
import com.axiel7.moelist.ui.icons.rounded.MoreVert

/**
 * The expanded bar is the icon row, a headlineLargeEmphasized title of one or two lines, the
 * one-line alternative title (the bar's subtitle, titleMedium) and some bottom padding. The text
 * heights come from the theme's line heights and scale with the user's font size.
 */
private val ExpandedIconRowHeight = 64.dp
private val ExpandedBottomPadding = 16.dp
private const val MAX_TITLE_LINES = 2

// Title skeleton while loading
private val TitlePlaceholderWidth = 240.dp
private val TitlePlaceholderHeight = 32.dp

/**
 * M3 Expressive large flexible top app bar for the details screen. Expanded, it shows the title
 * (up to two lines, auto-shrinking) and the alternative title over the blurred backdrop;
 * scrolling collapses it into a solid one-line bar, and an Edit shortcut appears.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun MediaDetailsTopAppBar(
    uiState: MediaDetailsUiState,
    event: MediaDetailsEvent?,
    scrollBehavior: TopAppBarScrollBehavior,
    navigateBack: () -> Unit,
    onOpenClick: () -> Unit,
    onShareClick: () -> Unit,
    onEditClick: () -> Unit,
) {
    val context = LocalContext.current
    val isPreview = LocalInspectionMode.current
    val snackbarHostState = LocalSnackbarHostState.current
    val scope = rememberCoroutineScope()
    val savedForNotification = when (uiState.mediaDetails?.status) {
        MediaStatus.AIRING -> uiState.notification
        MediaStatus.NOT_AIRED -> uiState.startNotification
        else -> null
    }

    val notificationDisabledMessage = stringResource(R.string.notification_disabled)
    val enableNotificationLabel = stringResource(R.string.enable_notification)
    val disableNotificationLabel = stringResource(R.string.disable_notification)
    val airingNotificationEnabledMessage = stringResource(R.string.airing_notification_enabled)
    val startAiringNotificationEnabledMessage = stringResource(R.string.start_airing_notification_enabled)
    val invalidStartDateMessage = stringResource(R.string.invalid_start_date)
    val invalidBroadcastMessage = stringResource(R.string.invalid_broadcast)

    val notificationPermissionMessage = stringResource(R.string.notification_permission_needed)
    val settingsLabel = stringResource(R.string.settings)

    fun onClickNotification(permissionGranted: Boolean) {
        val enable = savedForNotification == null
        if (enable && !permissionGranted) {
            // Android stops asking after a second "Don't allow", so offer its settings page
            scope.launch {
                val action = snackbarHostState.showAppSnackbar(
                    message = notificationPermissionMessage,
                    type = SnackbarType.INFO,
                    actionLabel = settingsLabel,
                )
                if (action == SnackbarResult.ActionPerformed) context.openNotificationSettings()
            }
            return
        }
        (uiState.mediaDetails as? AnimeDetails)?.let { details ->
            if (enable) {
                if (details.status != MediaStatus.NOT_AIRED
                    && details.broadcast?.dayOfTheWeek != null
                    && details.broadcast.startTime != null
                ) {
                    event?.scheduleAiringAnimeNotification(
                        title = details.title.orEmpty(),
                        animeId = details.id,
                        weekDay = details.broadcast.dayOfTheWeek,
                        jpHour = LocalTime.parse(details.broadcast.startTime)
                    )
                    scope.launch { snackbarHostState.showAppSnackbar(airingNotificationEnabledMessage, type = SnackbarType.SUCCESS) }
                } else if (details.status == MediaStatus.NOT_AIRED && details.startDate != null) {
                    val startDate = details.startDate.parseDate()
                    if (startDate != null) {
                        event?.scheduleAnimeStartNotification(
                            title = details.title.orEmpty(),
                            animeId = details.id,
                            startDate = startDate
                        )
                        scope.launch { snackbarHostState.showAppSnackbar(startAiringNotificationEnabledMessage, type = SnackbarType.SUCCESS) }
                    } else {
                        scope.launch { snackbarHostState.showAppSnackbar(invalidStartDateMessage, type = SnackbarType.ERROR) }
                    }
                } else {
                    if (details.broadcast?.dayOfTheWeek == null
                        || details.broadcast.startTime == null
                    ) {
                        scope.launch { snackbarHostState.showAppSnackbar(invalidBroadcastMessage, type = SnackbarType.ERROR) }
                    } else if (details.startDate == null) {
                        scope.launch { snackbarHostState.showAppSnackbar(invalidStartDateMessage, type = SnackbarType.ERROR) }
                    }
                }
            } else {
                event?.removeAiringAnimeNotification(animeId = details.id)
                scope.launch { snackbarHostState.showAppSnackbar(notificationDisabledMessage, type = SnackbarType.INFO) }
            }
        }
    }

    // Android 13+ asks for the notification permission (standard AndroidX launcher, replaces
    // Accompanist). Older versions, and previews, don't need it.
    val notificationPermissionLauncher =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !isPreview) {
            rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
                onClickNotification(granted)
            }
        } else null

    val details = uiState.mediaDetails
    val title = details?.userPreferredTitle().orEmpty()
    // Hidden when it would only repeat the title (e.g. English titles with no English name)
    val altTitle = (if (App.titleLanguage == TitleLanguage.ENGLISH) details?.title
    else details?.alternativeTitles?.en)
        ?.takeUnless { it == title }
    // Only true once the bar has (almost) collapsed; derivedStateOf so scrolling doesn't
    // recompose the bar on every frame
    var showOverflowMenu by remember { mutableStateOf(false) }
    val isCollapsed by remember(scrollBehavior) {
        derivedStateOf { scrollBehavior.state.collapsedFraction > 0.85f }
    }

    // Two lines are reserved until the title has been laid out. Asked again for another title
    // or screen width
    val screenWidth = LocalConfiguration.current.screenWidthDp
    var titleLines by remember(title, screenWidth) { mutableIntStateOf(MAX_TITLE_LINES) }

    val hasSubtitle = !altTitle.isNullOrBlank()
    val typography = MaterialTheme.typography
    // A title that doesn't fit in two large lines gets the smaller style, so less of it is cut
    var useSmallTitle by remember(title, screenWidth) { mutableStateOf(false) }
    val expandedTitleStyle = if (useSmallTitle) typography.headlineSmallEmphasized
    else typography.headlineLargeEmphasized
    val expandedHeight = with(LocalDensity.current) {
        val titleHeight = expandedTitleStyle.lineHeight.toDp() * titleLines
        val subtitleHeight = if (hasSubtitle) typography.titleMedium.lineHeight.toDp() else 0.dp
        ExpandedIconRowHeight + titleHeight + subtitleHeight + ExpandedBottomPadding
    }

    LargeFlexibleTopAppBar(
        title = {
            // The same lambda is used for the large (expanded) and small (collapsed) rows.
            // The expanded row allows 2 lines, the collapsed row stays on one line.
            // (the bar gives the expanded row displaySmall and the collapsed row titleLarge)
            val isExpandedRow = LocalTextStyle.current.fontSize >= typography.headlineSmall.fontSize
            if (uiState.isLoading && title.isEmpty()) {
                Spacer(
                    modifier = Modifier
                        .size(width = TitlePlaceholderWidth, height = TitlePlaceholderHeight)
                        .defaultPlaceholder(visible = true)
                )
            } else Text(
                text = title,
                maxLines = if (isExpandedRow) MAX_TITLE_LINES else 1,
                overflow = TextOverflow.Ellipsis,
                // A short title gives its second line back, so there's no gap above it
                onTextLayout = {
                    if (isExpandedRow) {
                        if (!it.hasVisualOverflow) titleLines = it.lineCount
                        else useSmallTitle = true
                    }
                },
                style = if (isExpandedRow) expandedTitleStyle
                else LocalTextStyle.current,
                // Long-press copies the title (was on the hero title before). A plain tap does
                // nothing, so no ripple: pointerInput instead of combinedClickable
                modifier = Modifier.pointerInput(title) {
                    detectTapGestures(
                        onLongPress = { if (title.isNotEmpty()) context.copyToClipBoard(title) }
                    )
                }
            )
        },
        subtitle = if (!altTitle.isNullOrBlank()) {
            {
                Text(
                    text = altTitle,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        } else null,
        expandedHeight = expandedHeight,
        navigationIcon = {
            TonalBarButton(onClick = navigateBack) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = stringResource(R.string.back)
                )
            }
        },
        actions = {
            // Edit shortcut once the hero (and its status button) has scrolled away
            AnimatedVisibility(
                visible = details != null && isCollapsed,
                enter = fadeIn(Motion.fastEffects()) + scaleIn(Motion.fastSpatial()),
                exit = fadeOut(Motion.fastEffects()) + scaleOut(Motion.fastSpatial()),
            ) {
                TonalBarButton(onClick = onEditClick) {
                    Icon(
                        imageVector = if (uiState.isNewEntry) Icons.Rounded.Add else Icons.Rounded.Edit,
                        contentDescription = if (uiState.isNewEntry) stringResource(R.string.add)
                        else stringResource(R.string.edit)
                    )
                }
            }
            if (details?.status == MediaStatus.AIRING
                || details?.status == MediaStatus.NOT_AIRED
            ) {
                TonalBarButton(
                    onClick = {
                        val launcher = notificationPermissionLauncher
                        // Turning a reminder off needs no permission
                        if (launcher == null || savedForNotification != null ||
                            ContextCompat.checkSelfPermission(
                                context,
                                Manifest.permission.POST_NOTIFICATIONS
                            ) == PackageManager.PERMISSION_GRANTED
                        ) {
                            onClickNotification(true)
                        } else {
                            launcher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        }
                    },
                ) {
                    Icon(
                        imageVector = if (savedForNotification != null) Icons.Rounded.Notifications
                        else Icons.Rounded.NotificationsOff,
                        contentDescription = if (savedForNotification != null) disableNotificationLabel
                        else enableNotificationLabel
                    )
                }
            }
            // At most 3 icons in the bar (M3): View on MAL and Share live in the overflow menu.
            // Both need the loaded details
            if (details != null) Box {
                TonalBarButton(onClick = { showOverflowMenu = true }) {
                    Icon(
                        imageVector = Icons.Rounded.MoreVert,
                        contentDescription = stringResource(R.string.more_options)
                    )
                }
                // Same M3 Expressive menu as the status button
                DropdownMenuPopup(
                    expanded = showOverflowMenu,
                    onDismissRequest = { showOverflowMenu = false },
                ) {
                    DropdownMenuGroup(
                        shapes = MenuDefaults.groupShape(index = 0, count = 1),
                    ) {
                        DropdownMenuItem(
                            text = { Text(text = stringResource(R.string.view_on_mal)) },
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
                                onOpenClick()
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
                                onShareClick()
                            },
                        )
                    }
                }
            }
        },
        // Transparent while expanded so the blurred backdrop shows through; solid once collapsed
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = Color.Transparent,
            scrolledContainerColor = MaterialTheme.colorScheme.surfaceContainer,
            titleContentColor = MaterialTheme.colorScheme.onSurface,
            subtitleContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
            navigationIconContentColor = MaterialTheme.colorScheme.onSurface,
            actionIconContentColor = MaterialTheme.colorScheme.onSurfaceVariant
        ),
        scrollBehavior = scrollBehavior
    )
}
