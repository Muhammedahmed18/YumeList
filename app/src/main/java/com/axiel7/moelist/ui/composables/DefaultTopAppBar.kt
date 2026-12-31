package com.axiel7.moelist.ui.composables

import androidx.compose.foundation.layout.RowScope
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MediumFlexibleTopAppBar
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import com.axiel7.moelist.ui.theme.MoeListTheme

/**
 * Top app bar of every screen below the main tabs: a tonal back button over a large title, which
 * collapses into a small bar as the content scrolls (with an `exitUntilCollapsed` behaviour).
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun DefaultTopAppBar(
    title: String,
    navigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    scrollBehavior: TopAppBarScrollBehavior? = null,
    actions: @Composable RowScope.() -> Unit = {},
) {
    MediumFlexibleTopAppBar(
        title = {
            // The same lambda draws the large (expanded) and the small (collapsed) title
            val typography = MaterialTheme.typography
            val isExpandedTitle =
                LocalTextStyle.current.fontSize >= typography.headlineSmall.fontSize
            Text(
                text = title,
                style = if (isExpandedTitle) typography.headlineLargeEmphasized
                else LocalTextStyle.current,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        },
        modifier = modifier,
        subtitle = subtitle?.let { { Text(text = it) } },
        navigationIcon = { TonalBackButton(onClick = navigateBack) },
        actions = actions,
        scrollBehavior = scrollBehavior,
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.surface,
            scrolledContainerColor = MaterialTheme.colorScheme.surfaceContainer,
        ),
    )
}

@Preview
@Composable
fun DefaultTopAppBarPreview() {
    MoeListTheme {
        DefaultTopAppBar(
            title = "MoeList",
            navigateBack = {}
        )
    }
}
