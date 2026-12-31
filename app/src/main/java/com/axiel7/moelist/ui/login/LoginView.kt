package com.axiel7.moelist.ui.login

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.axiel7.moelist.R
import com.axiel7.moelist.ui.composables.AppBottomSheet
import com.axiel7.moelist.ui.composables.LargeActionButton
import com.axiel7.moelist.ui.composables.ShapedIcon
import com.axiel7.moelist.ui.composables.preferences.SettingsGroup
import com.axiel7.moelist.ui.composables.preferences.SettingsSwitchItem
import com.axiel7.moelist.ui.icons.Icons
import com.axiel7.moelist.ui.icons.rounded.OpenInBrowser
import com.axiel7.moelist.ui.main.MainViewModel
import com.axiel7.moelist.ui.theme.ButtonHeightMedium
import com.axiel7.moelist.ui.theme.Spacing12
import com.axiel7.moelist.ui.theme.Spacing20
import com.axiel7.moelist.ui.theme.Spacing32
import com.axiel7.moelist.ui.theme.Spacing24
import com.axiel7.moelist.ui.theme.Spacing16
import com.axiel7.moelist.ui.theme.Spacing8
import com.axiel7.moelist.ui.theme.MoeListTheme
import com.axiel7.moelist.utils.ContextExtensions.openCustomTab
import com.axiel7.moelist.utils.ContextExtensions.showToast
import kotlinx.coroutines.launch
import org.koin.androidx.compose.koinViewModel

private val LoginMaxWidth = 480.dp

// Header artwork: an icon or the logo inside a shaped container, smaller in landscape
private val HeaderSize = 184.dp
private val ShortWindowHeaderSize = 112.dp
/** Below this height the header is drawn at its smaller size. */
private val ShortWindowHeight = 480.dp

private val SheetLogoContainerSize = 112.dp
private val SheetLogoSize = 56.dp

/**
 * Shown on the Anime / Manga tabs and the profile while logged out (guest mode).
 *
 * M3 Expressive: a big icon in a scalloped shape and a display title in the middle, and at the
 * bottom, within reach of the thumb, a large login button with the press morph (it shows a loading indicator while the login link is being prepared, so it
 * can't be tapped twice), and "use external browser" as a grouped switch.
 *
 * [title] / [subtitle] / [icon] let each screen say what signing in unlocks there.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun LoginView(
    modifier: Modifier = Modifier,
    title: String = stringResource(R.string.login_welcome),
    subtitle: String = stringResource(R.string.please_login_to_use_this_feature),
    icon: ImageVector? = null,
) {
    val context = LocalContext.current
    val viewModel = koinViewModel<MainViewModel>()
    val scope = rememberCoroutineScope()
    var useExternalBrowser by rememberSaveable { mutableStateOf(false) }
    var isOpening by remember { mutableStateOf(false) }

    Scaffold(
        modifier = modifier.fillMaxSize(),
    ) { padding ->
        BoxWithConstraints(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize(),
            contentAlignment = Alignment.TopCenter
        ) {
            val headerSize = if (maxHeight < ShortWindowHeight) ShortWindowHeaderSize else HeaderSize
            Column(
                modifier = Modifier
                    // Scrolls in landscape / with large fonts instead of cutting off the button
                    .verticalScroll(rememberScrollState())
                    // At least the screen's height, which the two weights below share out
                    .heightIn(min = maxHeight)
                    .widthIn(max = LoginMaxWidth)
                    .fillMaxWidth()
                    .padding(Spacing24),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(modifier = Modifier.weight(1f))

                ShapedIcon(
                    painter = icon?.let { rememberVectorPainter(it) }
                        ?: painterResource(R.drawable.ic_yumelist_logo),
                    shape = MaterialShapes.Cookie9Sided,
                    size = headerSize,
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                )

                Spacer(modifier = Modifier.height(Spacing32))

                Text(
                    text = title,
                    style = MaterialTheme.typography.displaySmallEmphasized,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(Spacing12))

                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(Spacing32))
                Spacer(modifier = Modifier.weight(1f))

                LoginButton(
                    text = stringResource(R.string.continue_with_mal),
                    isLoading = isOpening,
                    onClick = {
                        isOpening = true
                        scope.launch {
                            try {
                                val loginUrl = viewModel.generateLoginUrl()
                                context.openLoginUrl(
                                    loginUrl = loginUrl,
                                    useExternalBrowser = useExternalBrowser
                                )
                            } finally {
                                isOpening = false
                            }
                        }
                    }
                )

                Spacer(modifier = Modifier.height(Spacing16))

                SettingsGroup {
                    SettingsSwitchItem(
                        title = stringResource(R.string.use_external_browser),
                        icon = Icons.Rounded.OpenInBrowser,
                        iconShape = MaterialShapes.Cookie4Sided.toShape(),
                        checked = useExternalBrowser,
                        onCheckedChange = { useExternalBrowser = it },
                        index = 0,
                        count = 1,
                    )
                }
            }
        }
    }//:Scaffold
}

/**
 * "Log in with MyAnimeList" [LargeActionButton], with a loading indicator while [isLoading].
 * Shared with the onboarding login step and the sign-in sheet.
 */
@Composable
fun LoginButton(
    isLoading: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    text: String = stringResource(R.string.login_with_mal),
) {
    LargeActionButton(
        text = text,
        onClick = onClick,
        modifier = modifier,
        isLoading = isLoading,
        leadingIcon = {
            Icon(
                painter = painterResource(R.drawable.ic_open_in_browser),
                contentDescription = null,
            )
        },
    )
}

/**
 * Guest mode: asked when a guest taps something that needs an account (add to list, edit,
 * score...). Says why, and offers to sign in right there instead of failing quietly.
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun SignInSheet(
    onDismiss: () -> Unit,
    title: String = stringResource(R.string.sign_in_sheet_title),
    subtitle: String = stringResource(R.string.sign_in_sheet_desc),
) {
    val context = LocalContext.current
    val viewModel = koinViewModel<MainViewModel>()
    val scope = rememberCoroutineScope()
    var isOpening by remember { mutableStateOf(false) }

    AppBottomSheet(onDismiss = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = Spacing8),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                modifier = Modifier
                    .size(SheetLogoContainerSize)
                    .clip(MaterialShapes.Cookie9Sided.toShape())
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_yumelist_logo),
                    contentDescription = null,
                    modifier = Modifier.size(SheetLogoSize),
                    tint = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
            Text(
                text = title,
                style = MaterialTheme.typography.headlineMediumEmphasized,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = Spacing20, bottom = Spacing8),
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
        }
        Spacer(modifier = Modifier.height(Spacing24))
        LoginButton(
            text = stringResource(R.string.continue_with_mal),
            isLoading = isOpening,
            onClick = {
                isOpening = true
                scope.launch {
                    try {
                        context.openLoginUrl(
                            loginUrl = viewModel.generateLoginUrl(),
                            useExternalBrowser = false
                        )
                    } finally {
                        isOpening = false
                    }
                }
            }
        )
        Spacer(modifier = Modifier.height(Spacing8))
        FilledTonalButton(
            onClick = onDismiss,
            shapes = ButtonDefaults.shapes(),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = ButtonHeightMedium),
        ) {
            Text(
                text = stringResource(R.string.not_now),
                style = ButtonDefaults.textStyleFor(ButtonHeightMedium),
            )
        }
    }
}

fun Context.openLoginUrl(
    loginUrl: String,
    useExternalBrowser: Boolean
) {
    if (useExternalBrowser) {
        Intent(Intent.ACTION_VIEW, Uri.parse(loginUrl)).apply {
            try {
                showToast(getString(R.string.login_browser_warning))
                startActivity(this)
            } catch (e: ActivityNotFoundException) {
                showToast(getString(R.string.no_app_found))
            }
        }
    } else openCustomTab(loginUrl)
}

@Preview(showBackground = true)
@Composable
fun LoginPreview() {
    MoeListTheme {
        LoginView()
    }
}
