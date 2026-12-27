package com.axiel7.moelist.ui.editmedia.composables

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.axiel7.moelist.ui.theme.ShapeCard
import com.axiel7.moelist.ui.theme.Spacing12
import com.axiel7.moelist.ui.theme.Spacing16

/** A group of related controls in the edit sheet. */
@Composable
internal fun SectionCard(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainer,
        ),
        // ShapeCard (16dp): the 16dp padding keeps inner content concentric with the corner
        shape = ShapeCard
    ) {
        Column(
            modifier = Modifier.padding(Spacing16),
            verticalArrangement = Arrangement.spacedBy(Spacing12),
            content = content,
        )
    }
}
