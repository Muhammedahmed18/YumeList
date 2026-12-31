package com.axiel7.moelist.ui.account

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import com.axiel7.moelist.R
import com.axiel7.moelist.ui.base.navigation.NavActionManager
import com.axiel7.moelist.ui.composables.AppBottomSheet
import com.axiel7.moelist.ui.composables.ConfirmationDialog
import com.axiel7.moelist.ui.composables.GroupLabel
import com.axiel7.moelist.ui.composables.SheetGroup
import com.axiel7.moelist.ui.composables.preferences.SettingsNavItem
import com.axiel7.moelist.ui.composables.rememberAppSheetState
import com.axiel7.moelist.ui.composables.sheetRowColors
import com.axiel7.moelist.ui.icons.Icons
import com.axiel7.moelist.ui.icons.automirrored.rounded.KeyboardArrowRight
import com.axiel7.moelist.ui.icons.rounded.Person
import com.axiel7.moelist.ui.login.LoginButton
import com.axiel7.moelist.ui.login.openLoginUrl
import com.axiel7.moelist.ui.main.MainViewModel
import com.axiel7.moelist.ui.theme.Spacing20
import com.axiel7.moelist.utils.ContextExtensions.openCustomTab
import com.axiel7.moelist.utils.MAL_ANNOUNCEMENTS_URL
import com.axiel7.moelist.utils.MAL_NEWS_URL
import kotlinx.coroutines.launch
import org.koin.androidx.compose.koinViewModel
import com.axiel7.moelist.ui.theme.MinTouchTarget
import com.axiel7.moelist.ui.theme.Spacing16
import com.axiel7.moelist.ui.theme.Spacing12
import com.axiel7.moelist.ui.theme.Spacing8
import com.axiel7.moelist.ui.theme.Spacing4
import com.axiel7.moelist.ui.theme.ShapeCardLarge

private val SignedInAvatarSize = 72.dp
private val GuestAvatarSize = 56.dp

/**
 * The Account sheet, opened from the avatar on Home. It replaces the old "More" tab:
 *
 * - Header: "Account" title, and a logout button (asks first) on the right. While an update is
 *   available, a button to the update screen sits before it
 * - Profile card (avatar, name, "View profile") that opens the Profile screen. A guest gets a
 *   sign-in card here instead, and no logout button
 * - Discover: MAL news and announcements
 * - App: Notifications, Settings, About
 *
 * Tapping an item closes the sheet with its own animation first, then navigates, so the new
 * screen doesn't slide in under a sheet that is still on screen.
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun AccountSheet(
    isLoggedIn: Boolean,
    navActionManager: NavActionManager,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val viewModel = koinViewModel<MainViewModel>()
    val username by viewModel.username.collectAsStateWithLifecycle()
    val profilePicture by viewModel.profilePicture.collectAsStateWithLifecycle()
    val availableUpdate by viewModel.availableUpdate.collectAsStateWithLifecycle()

    val sheetState = rememberAppSheetState()
    val scope = rememberCoroutineScope()
    var showLogoutDialog by rememberSaveable { mutableStateOf(false) }
    var isOpeningLogin by remember { mutableStateOf(false) }

    // Slide the sheet away, then do the action
    val closeThen: (() -> Unit) -> Unit = { action ->
        scope.launch { sheetState.hide() }.invokeOnCompletion {
            onDismiss()
            action()
        }
    }

    if (showLogoutDialog) {
        LogoutDialog(
            onConfirm = {
                showLogoutDialog = false
                viewModel.logOut()
                closeThen {}
            },
            onDismiss = { showLogoutDialog = false }
        )
    }

    AppBottomSheet(
        onDismiss = onDismiss,
        sheetState = sheetState,
        title = stringResource(R.string.account),
        action = {
            if (availableUpdate != null) {
                FilledIconButton(
                    onClick = { closeThen { navActionManager.toAppUpdate() } },
                    shapes = IconButtonDefaults.shapes(),
                    modifier = Modifier.size(MinTouchTarget),
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_system_update),
                        contentDescription = stringResource(R.string.update_available),
                    )
                }
                Spacer(modifier = Modifier.width(Spacing8))
            }
            if (isLoggedIn) {
                FilledTonalIconButton(
                    onClick = { showLogoutDialog = true },
                    shapes = IconButtonDefaults.shapes(),
                    modifier = Modifier.size(MinTouchTarget),
                    colors = IconButtonDefaults.filledTonalIconButtonColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer,
                        contentColor = MaterialTheme.colorScheme.onErrorContainer,
                    ),
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_round_power_settings_new_24),
                        contentDescription = stringResource(R.string.logout),
                    )
                }
            }
        },
    ) {
        if (isLoggedIn) {
            ProfileCard(
                username = username,
                pictureUrl = profilePicture,
                onClick = { closeThen { navActionManager.toProfile() } }
            )
        } else {
            GuestCard(
                isLoading = isOpeningLogin,
                onSignIn = {
                    isOpeningLogin = true
                    scope.launch {
                        try {
                            context.openLoginUrl(
                                loginUrl = viewModel.generateLoginUrl(),
                                useExternalBrowser = false
                            )
                        } finally {
                            isOpeningLogin = false
                            onDismiss()
                        }
                    }
                }
            )
        }

        // Discover: external MAL pages
        GroupLabel(text = stringResource(R.string.discover))
        SheetGroup {
            SettingsNavItem(
                title = stringResource(R.string.anime_manga_news),
                subtitle = stringResource(R.string.news_summary),
                icon = painterResource(R.drawable.ic_new_releases),
                iconContainerColor = MaterialTheme.colorScheme.tertiaryContainer,
                iconContentColor = MaterialTheme.colorScheme.onTertiaryContainer,
                colors = sheetRowColors(),
                iconShape = CircleShape,
                inSheet = true,
                index = 0,
                count = 2,
                opensExternally = true,
                onClick = { closeThen { context.openCustomTab(MAL_NEWS_URL) } }
            )
            SettingsNavItem(
                title = stringResource(R.string.mal_announcements),
                subtitle = stringResource(R.string.mal_announcements_summary),
                icon = painterResource(R.drawable.ic_campaign),
                iconContainerColor = MaterialTheme.colorScheme.tertiaryContainer,
                iconContentColor = MaterialTheme.colorScheme.onTertiaryContainer,
                colors = sheetRowColors(),
                iconShape = CircleShape,
                inSheet = true,
                index = 1,
                count = 2,
                opensExternally = true,
                onClick = { closeThen { context.openCustomTab(MAL_ANNOUNCEMENTS_URL) } }
            )
        }

        // More: the items from the old More tab
        GroupLabel(text = stringResource(R.string.more))
        SheetGroup {
            SettingsNavItem(
                title = stringResource(R.string.notifications),
                icon = painterResource(R.drawable.round_notifications_24),
                colors = sheetRowColors(),
                iconShape = CircleShape,
                inSheet = true,
                index = 0,
                count = 3,
                onClick = { closeThen { navActionManager.toNotifications() } }
            )
            SettingsNavItem(
                title = stringResource(R.string.settings),
                icon = painterResource(R.drawable.ic_round_settings_24),
                colors = sheetRowColors(),
                iconShape = CircleShape,
                inSheet = true,
                index = 1,
                count = 3,
                onClick = { closeThen { navActionManager.toSettings() } }
            )
            SettingsNavItem(
                title = stringResource(R.string.about),
                icon = painterResource(R.drawable.ic_info),
                colors = sheetRowColors(),
                iconShape = CircleShape,
                inSheet = true,
                index = 2,
                count = 3,
                onClick = { closeThen { navActionManager.toAbout() } }
            )
        }
    }
}

/** Avatar, name and "View profile": opens the Profile screen. */
@Composable
private fun ProfileCard(
    username: String?,
    pictureUrl: String?,
    onClick: () -> Unit,
) {
    Card(
        onClick = onClick,
        shape = ShapeCardLarge,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(Spacing20),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            AccountAvatar(url = pictureUrl, size = SignedInAvatarSize)
            Spacer(modifier = Modifier.width(Spacing16))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = username ?: stringResource(R.string.title_profile),
                    style = MaterialTheme.typography.headlineSmallEmphasized,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = stringResource(R.string.view_profile),
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                contentDescription = null,
            )
        }
    }
}

/** Guest: what an account gives, and the sign-in button. */
@Composable
private fun GuestCard(
    isLoading: Boolean,
    onSignIn: () -> Unit,
) {
    Card(
        shape = ShapeCardLarge,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(Spacing20),
            verticalArrangement = Arrangement.spacedBy(Spacing4)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                AccountAvatar(url = null, size = GuestAvatarSize)
                Spacer(modifier = Modifier.width(Spacing12))
                Text(
                    text = stringResource(R.string.guest_profile_title),
                    style = MaterialTheme.typography.titleLargeEmphasized,
                )
            }
            Text(
                text = stringResource(R.string.guest_profile_desc),
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(top = Spacing8)
            )
            Spacer(modifier = Modifier.height(Spacing12))
            LoginButton(
                isLoading = isLoading,
                onClick = onSignIn,
            )
        }
    }
}

/** Same scalloped shape as the Profile avatar. */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun AccountAvatar(url: String?, size: Dp) {
    Box(
        modifier = Modifier
            .size(size)
            .clip(MaterialShapes.Cookie12Sided.toShape())
            .background(MaterialTheme.colorScheme.primary),
        contentAlignment = Alignment.Center
    ) {
        if (url.isNullOrEmpty()) {
            Icon(
                imageVector = Icons.Rounded.Person,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.size(size / 2),
            )
        } else {
            AsyncImage(
                model = url,
                contentDescription = null,
                placeholder = painterResource(R.drawable.ic_round_account_circle_24),
                error = painterResource(R.drawable.ic_round_account_circle_24),
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
        }
    }
}

@Composable
private fun LogoutDialog(
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    ConfirmationDialog(
        icon = painterResource(R.drawable.ic_round_power_settings_new_24),
        title = stringResource(R.string.logout_title),
        message = stringResource(R.string.logout_summary),
        confirmLabel = stringResource(R.string.logout),
        onConfirm = onConfirm,
        onDismiss = onDismiss,
    )
}
