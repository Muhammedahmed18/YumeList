package com.axiel7.moelist

import android.app.Application
import androidx.compose.foundation.ComposeFoundationFlags
import androidx.compose.foundation.ExperimentalFoundationApi
import coil3.ImageLoader
import coil3.PlatformContext
import coil3.SingletonImageLoader
import coil3.disk.DiskCache
import coil3.disk.directory
import coil3.memory.MemoryCache
import coil3.network.okhttp.OkHttpNetworkFetcherFactory
import coil3.request.crossfade
import com.axiel7.moelist.data.model.media.TitleLanguage
import com.axiel7.moelist.data.repository.SessionCleaner
import com.axiel7.moelist.di.IMAGE_CLIENT
import com.axiel7.moelist.di.dataStoreModule
import com.axiel7.moelist.di.databaseModule
import com.axiel7.moelist.di.networkModule
import com.axiel7.moelist.di.repositoryModule
import com.axiel7.moelist.di.viewModelModule
import com.axiel7.moelist.di.workerModule
import com.axiel7.moelist.worker.NotificationWorkerManager
import okhttp3.OkHttpClient
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.androidx.workmanager.koin.workManagerFactory
import org.koin.androix.startup.KoinStartup
import org.koin.core.annotation.KoinExperimentalAPI
import org.koin.core.component.KoinComponent
import org.koin.core.component.get
import org.koin.core.qualifier.named
import org.koin.dsl.koinConfiguration

@OptIn(KoinExperimentalAPI::class)
class App : Application(), KoinComponent, KoinStartup, SingletonImageLoader.Factory {

    @OptIn(ExperimentalFoundationApi::class)
    override fun onCreate() {
        super.onCreate()
        instance = this
        // Lazy lists and grids size how far ahead they prepare items from the item size.
        // Must be set before the first composition.
        ComposeFoundationFlags.isUsingDynamicDefaultCacheWindowInLists = true
        ComposeFoundationFlags.isUsingDynamicDefaultCacheWindowInGrids = true
        get<SessionCleaner>().start()
        get<NotificationWorkerManager>().restoreMissingNotifications()
    }

    override fun onKoinStartup() = koinConfiguration {
        if (BuildConfig.DEBUG) {
            androidLogger()
        }
        androidContext(this@App)
        workManagerFactory()
        modules(
            networkModule,
            dataStoreModule,
            repositoryModule,
            viewModelModule,
            workerModule,
            databaseModule,
        )
    }

    override fun newImageLoader(context: PlatformContext) =
        ImageLoader.Builder(this)
            // Load pictures through the app's shared OkHttp (same connections and dispatcher
            // as the API calls); the client is only created on the first image request
            .components {
                add(OkHttpNetworkFetcherFactory(callFactory = { get<OkHttpClient>(named(IMAGE_CLIENT)) }))
            }
            .memoryCache {
                MemoryCache.Builder()
                    .maxSizePercent(context, percent = 0.25)
                    .build()
            }
            .diskCache {
                DiskCache.Builder()
                    .directory(cacheDir.resolve("image_cache"))
                    .maxSizePercent(0.15)
                    .build()
            }
            .crossfade(true)
            .build()

    companion object {
        lateinit var instance: App
            private set
        var titleLanguage = TitleLanguage.ROMAJI
    }
}
