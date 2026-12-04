package io.github.riftsense

import android.app.Application
import io.github.riftsense.core.data.RiftData

class RiftSenseApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        RiftData.initialize(this, AppConfig.dataBaseUrl)
        CrashReporter.install(this)
        runCatching { SyncScheduler.schedule(this) }
            .onFailure {
                // WorkManager is unavailable in some unit-test environments.
            }
    }
}
