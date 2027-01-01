package com.axiel7.moelist.ui.base.navigation

import androidx.navigation3.runtime.NavKey
import com.axiel7.moelist.data.model.media.ListStatus
import com.axiel7.moelist.data.model.media.MediaType
import kotlinx.serialization.Serializable

sealed interface Route : NavKey {
    sealed interface Tab : Route {
        @Serializable
        data object Home : Tab

        @Serializable
        data object Anime : Tab

        @Serializable
        data object Manga : Tab
    }

    @Serializable
    data class MediaRanking(val mediaType: MediaType) : Route

    @Serializable
    data class MediaDetails(
        val mediaType: MediaType,
        val mediaId: Int,
        // Poster the user tapped, so details can show it instantly and the shared poster
        // transition has something to land on before the details request finishes
        val posterUrl: String? = null,
        // Shared-transition key of the tapped poster (see posterSharedKey), so the details hero
        // flies from exactly that poster. Null = no shared poster transition (e.g. deep links)
        val posterKey: String? = null,
        // Titles of the tapped item. They set the height of the app bar, so without them the
        // poster would jump to another spot when the details arrive
        val title: String? = null,
        val secondaryTitle: String? = null,
    ) : Route

    @Serializable
    data class Recommendations(val mediaType: MediaType) : Route

    @Serializable
    data object Calendar : Route

    @Serializable
    data object SeasonChart : Route

    @Serializable
    data object News : Route

    @Serializable
    data object Profile : Route

    @Serializable
    data class UserList(
        val mediaType: MediaType,
        val status: ListStatus? = null,
    ) : Route

    @Serializable
    data class FullPoster(val pictures: List<String>) : Route

    @Serializable
    data object Settings : Route

    @Serializable
    data object Appearance : Route

    @Serializable
    data object NavigationSettings : Route

    @Serializable
    data object ContentSettings : Route

    @Serializable
    data object Notifications : Route

    @Serializable
    data object About : Route

    @Serializable
    data object Credits : Route

    @Serializable
    data object AppUpdate : Route
}
