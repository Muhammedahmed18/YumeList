package com.axiel7.moelist.ui.userlist.composables

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.axiel7.moelist.ui.composables.media.MEDIA_POSTER_SMALL_HEIGHT
import com.axiel7.moelist.ui.composables.media.MEDIA_POSTER_SMALL_WIDTH
import com.axiel7.moelist.ui.composables.skeleton
import com.axiel7.moelist.ui.theme.BorderThin
import com.axiel7.moelist.ui.theme.Spacing12
import com.axiel7.moelist.ui.theme.Spacing8
import com.axiel7.moelist.ui.theme.Spacing6
import com.axiel7.moelist.ui.theme.Spacing4
import com.axiel7.moelist.ui.theme.Spacing2
import com.axiel7.moelist.ui.theme.ShapeLarge
import com.axiel7.moelist.ui.theme.ShapeExtraSmall

/**
 * Pulsing loading skeleton. Was a `composed {}` shimmer that rebuilt a gradient brush and
 * recomposed every frame for every placeholder; now delegates to the lightweight [skeleton]
 * modifier node, which only re-draws.
 */
@Composable
fun Modifier.shimmerEffect(): Modifier = skeleton()

@Composable
fun MediaListItemShimmer() {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = Spacing12, vertical = Spacing4),
        shape = ShapeLarge,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        border = BorderStroke(BorderThin, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(
            modifier = Modifier
                .padding(Spacing8)
                .height(MEDIA_POSTER_SMALL_HEIGHT.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Poster Shimmer
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .width(MEDIA_POSTER_SMALL_WIDTH.dp)
                    .clip(ShapeLarge)
                    .shimmerEffect()
            )

            Column(
                modifier = Modifier
                    .fillMaxHeight()
                    .padding(start = Spacing12, end = Spacing4),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    // Title Shimmer
                    Box(
                        modifier = Modifier
                            .padding(top = Spacing4)
                            .fillMaxWidth(0.7f)
                            .height(20.dp)
                            .clip(ShapeExtraSmall)
                            .shimmerEffect()
                    )
                    // Format Shimmer
                    Box(
                        modifier = Modifier
                            .padding(top = Spacing8)
                            .fillMaxWidth(0.3f)
                            .height(14.dp)
                            .clip(ShapeExtraSmall)
                            .shimmerEffect()
                    )
                }

                Column {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = Spacing6),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        // Progress Shimmer
                        Box(
                            modifier = Modifier
                                .width(60.dp)
                                .height(24.dp)
                                .clip(ShapeExtraSmall)
                                .shimmerEffect()
                        )

                        // Plus Button Shimmer
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .shimmerEffect()
                        )
                    }

                    // Progress Bar Shimmer
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .padding(bottom = Spacing2)
                            .clip(CircleShape)
                            .shimmerEffect()
                    )
                }
            }
        }
    }
}
