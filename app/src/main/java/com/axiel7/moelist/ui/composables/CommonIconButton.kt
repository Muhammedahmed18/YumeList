package com.axiel7.moelist.ui.composables

import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.Modifier
import com.axiel7.moelist.ui.theme.AlphaOverArtwork
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.dropUnlessResumed
import com.axiel7.moelist.R
import androidx.compose.material3.IconButtonDefaults

@Composable
fun BackIconButton(
    onClick: () -> Unit
) {
    IconButton(
        onClick = dropUnlessResumed { onClick() },
        shapes = IconButtonDefaults.shapes(),
    ) {
        Icon(painter = painterResource(R.drawable.ic_arrow_back), contentDescription = stringResource(R.string.back))
    }
}

/** Back on a round tonal button, for screens with a large title. */
@Composable
fun TonalBackButton(
    onClick: () -> Unit
) {
    TonalBarButton(onClick = dropUnlessResumed { onClick() }) {
        Icon(painter = painterResource(R.drawable.ic_arrow_back), contentDescription = stringResource(R.string.back))
    }
}

/**
 * Icon button of a top app bar on a round, slightly see-through tonal container, so the icon stays
 * readable over any artwork.
 */
@Composable
fun TonalBarButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    FilledTonalIconButton(
        onClick = onClick,
        shapes = IconButtonDefaults.shapes(),
        modifier = modifier,
        colors = IconButtonDefaults.filledTonalIconButtonColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = AlphaOverArtwork),
            contentColor = MaterialTheme.colorScheme.onSurface,
        ),
        content = content,
    )
}

@Composable
fun ViewInBrowserButton(
    onClick: () -> Unit
) {
    IconButton(
        onClick = dropUnlessResumed { onClick() },
        shapes = IconButtonDefaults.shapes(),
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_open_in_browser),
            contentDescription = stringResource(R.string.view_on_mal)
        )
    }
}