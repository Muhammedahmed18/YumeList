package com.axiel7.moelist.di

import androidx.glance.appwidget.updateAll
import com.axiel7.moelist.data.repository.AnimeRepository
import com.axiel7.moelist.data.repository.DefaultPreferencesRepository
import com.axiel7.moelist.data.repository.LoginRepository
import com.axiel7.moelist.data.repository.MangaRepository
import com.axiel7.moelist.data.repository.NewsRepository
import com.axiel7.moelist.data.repository.RecommendationRepository
import com.axiel7.moelist.data.repository.SessionCleaner
import com.axiel7.moelist.data.repository.UpdateRepository
import com.axiel7.moelist.data.repository.UserRepository
import com.axiel7.moelist.ui.widget.AiringWidget
import okhttp3.OkHttpClient
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.dsl.singleOf
import org.koin.core.qualifier.named
import org.koin.dsl.module

val repositoryModule = module {
    single {
        DefaultPreferencesRepository(
            dataStore = get(named(DEFAULT_DATA_STORE)),
            accountStore = get(named(ACCOUNT_DATA_STORE)),
        )
    }
    singleOf(::AnimeRepository)
    singleOf(::MangaRepository)
    singleOf(::LoginRepository)
    singleOf(::UserRepository)
    singleOf(::RecommendationRepository)
    singleOf(::UpdateRepository)
    single {
        NewsRepository(
            newsService = get(),
            cacheFile = androidContext().cacheDir.resolve("news.json"),
        )
    }
    single {
        val context = androidContext()
        SessionCleaner(
            defaultPreferencesRepository = get(),
            animeRepository = get(),
            mangaRepository = get(),
            recommendationRepository = get(),
            httpCache = get<OkHttpClient>(named(BASE_CLIENT)).cache,
            refreshWidget = { AiringWidget().updateAll(context) },
        )
    }
}
