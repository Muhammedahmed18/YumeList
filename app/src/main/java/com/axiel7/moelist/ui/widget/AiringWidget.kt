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
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.ImageProvider
import androidx.glance.LocalContext
import androidx.glance.LocalSize
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.action.actionStartActivity
import androidx.glance.appwidget.components.CircleIconButton
import androidx.glance.appwidget.components.Scaffold
import androidx.glance.appwidget.components.TitleBar
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.lazy.LazyColumn
import androidx.glance.appwidget.lazy.items
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.padding
import androidx.glance.layout.width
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
import com.axiel7.moelist.ui.theme.Spacing12
import com.axiel7.moelist.ui.theme.Spacing16
import com.axiel7.moelist.ui.theme.Spacing4
import com.axiel7.moelist.ui.theme.Spacing8
import com.axiel7.moelist.ui.theme.SystemTypography
import com.axiel7.moelist.ui.theme.glanceStringResource
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject

private val WidgetMinHeight = 80.dp
/** From this width the time fits beside the title; narrower widgets put it under it. */
private val WideRowMinWidth = 250.dp

/**
 * Today's and the next airing titles of the user's list, soonest first: a title bar with a refresh
 * button over one rounded row per title. A row opens the title's details.
 */
class AiringWidget : GlanceAppWidget(), KoinComponent {

    override val sizeMode = SizeMode.Responsive(
        setOf(
            DpSize(150.dp, WidgetMinHeight),
            DpSize(WideRowMinWidth, WidgetMinHeight),
        )
    )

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
                Scaffold(
                    titleBar = { WidgetTitleBar(onRefresh = refresh) },
                    backgroundColor = GlanceTheme.colors.widgetBackground,
                    horizontalPadding = Spacing12,
                ) {
                    val list = animeList
                    if (list.isNullOrEmpty()) {
                        // No list at all means it couldn't be loaded
                        WidgetMessage(
                            text = glanceStringResource(
                                if (list == null) R.string.network_error
                                else R.string.nothing_today
                            )
                        )
                    } else {
                        LazyColumn {
                            items(list) { item ->
                                // The gap below the row isn't part of it
                                Column(modifier = GlanceModifier.padding(bottom = Spacing4)) {
                                    AiringRow(
                                        title = item.title(titleLanguage),
                                        time = item.broadcast?.nextAiringDayFormatted()
                                            ?: glanceStringResource(R.string.unknown),
                                        modifier = GlanceModifier.clickable(
                                            actionStartActivity(
                                                detailsIntent(LocalContext.current, item.id)
                                            )
                                        ),
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    /** The airing titles the user is watching (empty when signed out), or null on failure. */
    private suspend fun loadAiringList(): List<AnimeNode>? =
        if (defaultPreferencesRepository.accessToken.first().isNullOrEmpty()) emptyList()
        else animeRepository.getAiringAnimeOnList()
}

private fun detailsIntent(context: Context, animeId: Int) =
    Intent(context, MainActivity::class.java).apply {
        action = "details"
        putExtra("media_id", animeId)
        putExtra("media_type", "anime")
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP)
        addCategory(animeId.toString())
    }

@Composable
private fun WidgetTitleBar(onRefresh: () -> Unit) {
    TitleBar(
        startIcon = ImageProvider(R.drawable.ic_yumelist_mark),
        title = glanceStringResource(R.string.airing),
        actions = {
            CircleIconButton(
                imageProvider = ImageProvider(R.drawable.replay_20),
                contentDescription = glanceStringResource(R.string.refresh),
                onClick = onRefresh,
                backgroundColor = GlanceTheme.colors.secondaryContainer,
                contentColor = GlanceTheme.colors.onSecondaryContainer,
            )
            Spacer(modifier = GlanceModifier.width(Spacing12))
        },
    )
}

/** Title with the time in a pill beside it, or as plain text under it in a narrow widget. */
@Composable
private fun AiringRow(
    title: String,
    time: String,
    modifier: GlanceModifier = GlanceModifier,
) {
    val rowModifier = modifier
        .fillMaxWidth()
        .background(GlanceTheme.colors.secondaryContainer)
        .cornerRadius(RowCorner)
        .padding(horizontal = Spacing16, vertical = Spacing12)

    if (LocalSize.current.width >= WideRowMinWidth) {
        Row(modifier = rowModifier, verticalAlignment = Alignment.CenterVertically) {
            AiringTitle(title = title, modifier = GlanceModifier.defaultWeight())
            Spacer(modifier = GlanceModifier.width(Spacing12))
            AiringTime(time = time)
        }
    } else {
        Column(modifier = rowModifier) {
            AiringTitle(title = title)
            // Without the pill, or there would be no room for the hour
            Text(
                text = time,
                style = glanceTextStyle(
                    role = SystemTypography.labelMedium,
                    color = GlanceTheme.colors.primary,
                ),
                maxLines = 1,
            )
        }
    }
}

private val RowCorner = 16.dp
private val TimeCorner = 12.dp

@Composable
private fun AiringTitle(title: String, modifier: GlanceModifier = GlanceModifier) {
    Text(
        text = title,
        modifier = modifier,
        style = glanceTextStyle(
            role = SystemTypography.titleMedium,
            color = GlanceTheme.colors.onSecondaryContainer,
        ),
        maxLines = 1,
    )
}

@Composable
private fun AiringTime(time: String) {
    Text(
        text = time,
        modifier = GlanceModifier
            .background(GlanceTheme.colors.primary)
            .cornerRadius(TimeCorner)
            .padding(horizontal = Spacing8, vertical = Spacing4),
        style = glanceTextStyle(
            role = SystemTypography.labelMedium,
            color = GlanceTheme.colors.onPrimary,
        ),
        maxLines = 1,
    )
}

@Composable
private fun WidgetMessage(text: String) {
    Box(
        modifier = GlanceModifier.fillMaxSize().padding(Spacing16),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            style = glanceTextStyle(
                role = SystemTypography.bodyMedium,
                color = GlanceTheme.colors.onSurface,
                textAlign = TextAlign.Center,
            ),
        )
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