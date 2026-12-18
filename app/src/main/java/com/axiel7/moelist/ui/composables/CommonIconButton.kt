package com.axiel7.moelist.ui.composables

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