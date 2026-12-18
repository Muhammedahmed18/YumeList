package com.axiel7.moelist.ui.widget

import android.content.Context
import android.content.Intent
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.text.TextStyle as ComposeTextStyle
import androidx.glance.ColorFilter
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.LocalContext
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.action.actionStartActivity
import androidx.glance.appwidget.lazy.LazyColumn
import androidx.glance.appwidget.lazy.items
import androidx.glance.appwidget.provideContent
import androidx.glance.layout.Alignment
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.padding
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextAlign
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.axiel7.moelist.R
import com.axiel7.moelist.data.model.anime.AnimeNode
import com.axiel7.moelist.data.repository.AnimeRepository
import com.axiel7.moelist.data.repository.DefaultPreferencesRepository
import com.axiel7.moelist.ui.main.MainActivity
import com.axiel7.moelist.ui.theme.Spacing8
import com.axiel7.moelist.ui.theme.SystemTypography
import com.axiel7.moelist.ui.theme.AppWidgetColumn
import com.axiel7.moelist.ui.theme.glanceStringResource
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject

class AiringWidget : GlanceAppWidget(), KoinComponent {

    private val defaultPreferencesRepository: DefaultPreferencesRepository by inject()
    private val animeRepository: AnimeRepository by inject()

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val titleLanguage = defaultPreferencesRepository.titleLang.first()
        val initialList = loadAiringList()

        provideContent {
            val scope = rememberCoroutineScope()
            // Held by the content: updating a widget that's still running doesn't run
            // provideGlance again
            var animeList by remember { mutableStateOf(initialList) }
            val refresh: () -> Unit = { scope.launch { animeList = loadAiringList() } }
            GlanceTheme {
                val list = animeList
                if (list.isNullOrEmpty()) {
                    AppWidgetColumn(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            // No list at all means it couldn't be loaded
                            text = glanceStringResource(
                                if (list == null) R.string.network_error
                                else R.string.nothing_today
                            ),
                            modifier = GlanceModifier.padding(bottom = Spacing8),
                            style = glanceTextStyle(
                                role = SystemTypography.bodyMedium,
                                color = GlanceTheme.colors.onSurface,
                                textAlign = TextAlign.Center
                            )
                        )
                        RefreshButton(onClick = refresh)
                    }//: Column
                } else {
                    AppWidgetColumn {
                        LazyColumn {
                            items(list) { item ->
                                Column(
                                    modifier = GlanceModifier
                                        .padding(bottom = Spacing8)
                                        .fillMaxWidth()
                                        .clickable(actionStartActivity(
                                            Intent(
                                                LocalContext.current,
                                                MainActivity::class.java
                                            ).apply {
                                                action = "details"
                                                putExtra("media_id", item.id)
                                                putExtra("media_type", "anime")
                                                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                                addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP)
                                                addCategory(item.id.toString())
                                            }
                                        ))
                                ) {
                                    Text(
                                        text = item.title(titleLanguage),
                                        style = glanceTextStyle(
                                            role = SystemTypography.titleSmall,
                                            color = GlanceTheme.colors.onSurfaceVariant
                                        ),
                                        maxLines = 1
                                    )
                                    Text(
                                        text = item.broadcast?.nextAiringDayFormatted()
                                            ?: glanceStringResource(R.string.unknown),
                                        style = glanceTextStyle(
                                            role = SystemTypography.labelMedium,
                                            color = GlanceTheme.colors.onPrimaryContainer
                                        ),
                                        maxLines = 1
                                    )
                                }
                            }
                            item {
                                RefreshButton(onClick = refresh)
                            }
                        }//: LazyColumn
                    }//: Column
                }
            }
        }
    }

    /** The airing titles the user is watching (empty when signed out), or null on failure. */
    private suspend fun loadAiringList(): List<AnimeNode>? =
        if (defaultPreferencesRepository.accessToken.first().isNullOrEmpty()) emptyList()
        else animeRepository.getAiringAnimeOnList()

    @Composable
    private fun RefreshButton(onClick: () -> Unit) {
        Row(
            modifier = GlanceModifier
                .padding(vertical = Spacing8)
                .fillMaxWidth()
                .clickable(onClick),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Image(
                provider = ImageProvider(R.drawable.replay_20),
                contentDescription = glanceStringResource(R.string.refresh),
                modifier = GlanceModifier.padding(end = Spacing8),
                colorFilter = ColorFilter.tint(GlanceTheme.colors.onSurface)
            )
            Text(
                text = glanceStringResource(R.string.refresh),
                style = glanceTextStyle(
                    role = SystemTypography.labelLarge,
                    color = GlanceTheme.colors.onSurface
                ),
            )
        }
    }
}

/**
 * Glance has no MaterialTheme.typography, so a widget text gets the size and weight of the
 * matching app type role explicitly; otherwise every line falls back to the same default style.
 */
private fun glanceTextStyle(
    role: ComposeTextStyle,
    color: ColorProvider,
    textAlign: TextAlign? = null,
) = TextStyle(
    color = color,
    fontSize = role.fontSize,
    fontWeight = when {
        (role.fontWeight?.weight ?: 400) >= 700 -> FontWeight.Bold
        (role.fontWeight?.weight ?: 400) >= 500 -> FontWeight.Medium
        else -> FontWeight.Normal
    },
    textAlign = textAlign,
)

class AiringWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = AiringWidget()
}