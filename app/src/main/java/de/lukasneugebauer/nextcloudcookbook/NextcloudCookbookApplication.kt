package de.lukasneugebauer.nextcloudcookbook

import android.app.Application
import androidx.hilt.work.HiltWorkerFactory
import androidx.work.Configuration
import coil3.ImageLoader
import coil3.PlatformContext
import coil3.SingletonImageLoader
import coil3.network.okhttp.OkHttpNetworkFetcherFactory
import coil3.util.DebugLogger
import dagger.hilt.android.HiltAndroidApp
import de.lukasneugebauer.nextcloudcookbook.core.util.OkHttpClientProvider
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import okhttp3.OkHttpClient
import timber.log.Timber
import javax.inject.Inject

@HiltAndroidApp
class NextcloudCookbookApplication :
    Application(),
    Configuration.Provider {
    @Inject
    lateinit var clientProvider: OkHttpClientProvider

    @Inject
    lateinit var workerFactory: HiltWorkerFactory

    override val workManagerConfiguration: Configuration
        get() =
            Configuration
                .Builder()
                .setWorkerFactory(workerFactory)
                .build()

    private val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.Main)

    override fun onCreate() {
        super.onCreate()
        initializeTimber()
        initializeImageLoader()
    }

    private fun initializeTimber() {
        if (BuildConfig.DEBUG) {
            Timber.plant(Timber.DebugTree())
        }
    }

    private fun initializeImageLoader() {
        val initialImageLoader = createImageLoader(clientProvider.getCurrentClient())
        SingletonImageLoader.setSafe { initialImageLoader }

        // Watch for client changes and update the ImageLoader
        applicationScope.launch {
            clientProvider.clientFlow.collect { client ->
                val newImageLoader = createImageLoader(client)
                SingletonImageLoader.setSafe { newImageLoader }
            }
        }
    }

    private fun createImageLoader(client: OkHttpClient): ImageLoader =
        ImageLoader
            .Builder(this as PlatformContext)
            .components {
                add(OkHttpNetworkFetcherFactory(client))
            }.apply {
                if (BuildConfig.DEBUG) {
                    logger(DebugLogger())
                }
            }.build()
}
