package com.elgen.rakshak

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import coil.ImageLoader
import coil.ImageLoaderFactory
import com.google.firebase.crashlytics.FirebaseCrashlytics
import com.google.firebase.perf.FirebasePerformance
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject

@HiltAndroidApp
class ElgenApplication : Application(), ImageLoaderFactory {

    // Hilt-provided singleton (NetworkModule.provideImageLoader) — has its own memory + disk
    // cache config. Returning it here makes every coil.compose.AsyncImage call in the app use
    // it automatically instead of falling back to Coil's un-configured default loader.
    @Inject lateinit var imageLoader: ImageLoader

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
        configureObservability()
    }

    override fun newImageLoader(): ImageLoader = imageLoader

    /** Debug builds stay noisy locally but don't pollute Crashlytics/Performance dashboards. */
    private fun configureObservability() {
        FirebaseCrashlytics.getInstance().setCrashlyticsCollectionEnabled(!BuildConfig.DEBUG)
        FirebasePerformance.getInstance().isPerformanceCollectionEnabled = !BuildConfig.DEBUG
    }

    private fun createNotificationChannel() {
        val channel = NotificationChannel(
            NOTIFICATION_CHANNEL_ID,
            "Elgen Rakshak",
            NotificationManager.IMPORTANCE_HIGH,
        ).apply {
            description = "Elgen Rakshak push notifications"
            enableVibration(true)
        }
        getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
    }

    companion object {
        const val NOTIFICATION_CHANNEL_ID = "elgen_default"
    }
}
