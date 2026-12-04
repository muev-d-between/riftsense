package io.github.riftsense

import android.app.Application
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import io.github.riftsense.core.data.RiftData
import java.util.concurrent.TimeUnit

class RiftSenseApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        RiftData.initialize(this, AppConfig.dataBaseUrl)
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()
        try {
            val workManager = WorkManager.getInstance(this)
            workManager.enqueueUniquePeriodicWork(
                DATA_SYNC_WORK,
                ExistingPeriodicWorkPolicy.KEEP,
                PeriodicWorkRequestBuilder<DataSyncWorker>(24, TimeUnit.HOURS)
                    .setConstraints(constraints)
                    .build(),
            )
            workManager.enqueueUniqueWork(
                STARTUP_SYNC_WORK,
                ExistingWorkPolicy.KEEP,
                OneTimeWorkRequestBuilder<DataSyncWorker>()
                    .setConstraints(constraints)
                    .build(),
            )
        } catch (_: Exception) {
            // WorkManager is unavailable in some unit-test environments.
        }
    }

    private companion object {
        const val DATA_SYNC_WORK = "rift-data-sync"
        const val STARTUP_SYNC_WORK = "rift-data-sync-on-start"
    }
}
