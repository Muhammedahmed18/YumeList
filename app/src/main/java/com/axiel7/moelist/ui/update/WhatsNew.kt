package com.axiel7.moelist.ui.update

import androidx.annotation.StringRes
import androidx.compose.ui.graphics.vector.ImageVector
import com.axiel7.moelist.R
import com.axiel7.moelist.ui.icons.Icons
import com.axiel7.moelist.ui.icons.rounded.Home
import com.axiel7.moelist.ui.icons.rounded.NewReleases
import com.axiel7.moelist.ui.icons.rounded.RestartAlt
import com.axiel7.moelist.ui.icons.rounded.Search
import com.axiel7.moelist.utils.ReleaseNote

/** One change in the What's new sheet. */
class WhatsNewHighlight(
    val icon: ImageVector,
    @param:StringRes val title: Int,
    @param:StringRes val description: Int,
)

/** What the What's new sheet shows: [highlights], or GitHub's [notes] if there are none. */
class WhatsNew(
    val version: String,
    val highlights: List<WhatsNewHighlight>,
    val notes: List<ReleaseNote>,
)

/*
 * UPDATE THESE TWO FOR EVERY RELEASE.
 *
 * The version must match `name` in version.properties. If it doesn't, the sheet shows the GitHub
 * release notes instead when the app has them saved, and otherwise doesn't open.
 */
const val WHATS_NEW_VERSION = "3.6.0"

fun whatsNewHighlights() = listOf(
    WhatsNewHighlight(
        icon = Icons.Rounded.NewReleases,
        title = R.string.whats_new_updates,
        description = R.string.whats_new_updates_desc,
    ),
    WhatsNewHighlight(
        icon = Icons.Rounded.Home,
        title = R.string.whats_new_nav_bar,
        description = R.string.whats_new_nav_bar_desc,
    ),
    WhatsNewHighlight(
        icon = Icons.Rounded.RestartAlt,
        title = R.string.whats_new_undo,
        description = R.string.whats_new_undo_desc,
    ),
    WhatsNewHighlight(
        icon = Icons.Rounded.Search,
        title = R.string.whats_new_zoom,
        description = R.string.whats_new_zoom_desc,
    ),
)
