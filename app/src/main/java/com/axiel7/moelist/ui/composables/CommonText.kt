package com.axiel7.moelist.ui.composables

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.axiel7.moelist.ui.theme.ScreenPadding
import com.axiel7.moelist.ui.theme.Spacing8

@Composable
fun InfoTitle(text: String) {
    Text(
        text = text,
        modifier = Modifier.padding(horizontal = ScreenPadding, vertical = Spacing8),
        style = MaterialTheme.typography.titleMedium
    )
}
