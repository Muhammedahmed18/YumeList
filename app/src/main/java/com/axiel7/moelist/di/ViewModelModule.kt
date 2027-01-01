package com.axiel7.moelist.di

import com.axiel7.moelist.ui.calendar.CalendarViewModel
import com.axiel7.moelist.ui.details.MediaDetailsViewModel
import com.axiel7.moelist.ui.editmedia.EditMediaViewModel
import com.axiel7.moelist.ui.home.HomeViewModel
import com.axiel7.moelist.ui.main.MainViewModel
import com.axiel7.moelist.ui.more.notifications.NotificationsViewModel
import com.axiel7.moelist.ui.more.settings.appearance.AppearanceViewModel
import com.axiel7.moelist.ui.more.settings.content.ContentSettingsViewModel
import com.axiel7.moelist.ui.more.settings.navigation.NavigationSettingsViewModel
import com.axiel7.moelist.ui.news.NewsViewModel
import com.axiel7.moelist.ui.onboarding.OnboardingViewModel
import com.axiel7.moelist.ui.profile.ProfileViewModel
import com.axiel7.moelist.ui.ranking.MediaRankingViewModel
import com.axiel7.moelist.ui.recommendations.RecommendationsViewModel
import com.axiel7.moelist.ui.search.SearchViewModel
import com.axiel7.moelist.ui.season.SeasonChartViewModel
import com.axiel7.moelist.ui.userlist.UserMediaListViewModel
import com.axiel7.moelist.ui.update.UpdateViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.core.qualifier.named
import org.koin.dsl.module

val viewModelModule = module {
    viewModelOf(::AppearanceViewModel)
    viewModelOf(::ContentSettingsViewModel)
    viewModelOf(::NavigationSettingsViewModel)
    viewModelOf(::CalendarViewModel)
    viewModel { params ->
        MediaDetailsViewModel(
            mediaType = params.get(),
            mediaId = params.get(),
            animeRepository = get(),
            mangaRepository = get(),
            notificationWorkerManager = get(),
            defaultPreferencesRepository = get()
        )
    }
    viewModel { params ->
        EditMediaViewModel(
            mediaType = params.get(),
            animeRepository = get(),
            mangaRepository = get()
        )
    }
    viewModelOf(::HomeViewModel)
    viewModelOf(::MainViewModel)
    viewModelOf(::NewsViewModel)
    viewModelOf(::OnboardingViewModel)
    viewModel {
        NotificationsViewModel(
            dataStore = get(named(NOTIFICATIONS_DATA_STORE)),
            notificationWorkerManager = get()
        )
    }
    viewModelOf(::ProfileViewModel)
    viewModel { params ->
        MediaRankingViewModel(
            rankingType = params.get(),
            mediaType = params.get(),
            defaultPreferencesRepository = get(),
            animeRepository = get(),
            mangaRepository = get()
        )
    }
    viewModel { params ->
        RecommendationsViewModel(
            mediaType = params.get(),
            recommendationRepository = get(),
            defaultPreferencesRepository = get(),
        )
    }
    viewModelOf(::SearchViewModel)
    viewModelOf(::SeasonChartViewModel)
    viewModelOf(::UpdateViewModel)
    viewModel { params ->
        UserMediaListViewModel(
            mediaType = params.get(),
            initialListStatus = params.getOrNull(),
            animeRepository = get(),
            mangaRepository = get(),
            defaultPreferencesRepository = get()
        )
    }
}
