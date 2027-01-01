package com.axiel7.moelist.ui.base.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import com.axiel7.moelist.data.model.media.ListStatus
import com.axiel7.moelist.data.model.media.MediaType

@Immutable
class NavActionManager(
    private val navigator: Navigator
) {
    fun goBack() {
        navigator.goBack()
    }

    fun toMediaRanking(mediaType: MediaType) {
        navigator.navigate(Route.MediaRanking(mediaType))
    }

    /**
     * @param posterUrl the poster image the user tapped (optional). Passing it enables the
     * shared poster transition and shows the poster on the details screen immediately.
     * @param posterKey shared-transition key of the tapped poster (see posterSharedKey).
     * Without it the details screen opens with no shared poster transition.
     */
    fun toMediaDetails(
        mediaType: MediaType,
        id: Int,
        posterUrl: String? = null,
        posterKey: String? = null,
        title: String? = null,
        secondaryTitle: String? = null,
    ) {
        navigator.navigate(
            Route.MediaDetails(
                mediaType = mediaType,
                mediaId = id,
                posterUrl = posterUrl,
                posterKey = posterKey,
                title = title,
                secondaryTitle = secondaryTitle,
            )
        )
    }

    fun toRecommendations(mediaType: MediaType = MediaType.ANIME) {
        navigator.navigate(Route.Recommendations(mediaType))
    }

    fun toCalendar() {
        navigator.navigate(Route.Calendar)
    }

    fun toSeasonChart() {
        navigator.navigate(Route.SeasonChart)
    }

    fun toNews() {
        navigator.navigate(Route.News)
    }

    fun toUserList(mediaType: MediaType, status: ListStatus? = null) {
        navigator.navigate(Route.UserList(mediaType, status))
    }

    fun toFullPoster(pictures: List<String>) {
        navigator.navigate(Route.FullPoster(pictures))
    }

    fun toSettings() {
        navigator.navigate(Route.Settings)
    }

    fun toAppearance() {
        navigator.navigate(Route.Appearance)
    }

    fun toNavigationSettings() {
        navigator.navigate(Route.NavigationSettings)
    }

    fun toContentSettings() {
        navigator.navigate(Route.ContentSettings)
    }

    fun toNotifications() {
        navigator.navigate(Route.Notifications)
    }

    fun toAbout() {
        navigator.navigate(Route.About)
    }

    fun toCredits() {
        navigator.navigate(Route.Credits)
    }

    fun toAppUpdate() {
        navigator.navigate(Route.AppUpdate)
    }

    fun toProfile() {
        navigator.navigate(Route.Profile)
    }

    fun toLogin() {
        navigator.navigate(Route.Profile)
    }

    companion object {
        /** A manager with its own back stacks, for previews. The app creates its in MainActivity. */
        @Composable
        fun rememberNavActionManager(): NavActionManager {
            val navigationState = rememberNavigationState()
            return remember(navigationState) { NavActionManager(Navigator(navigationState)) }
        }
    }
}
