package io.github.riftsense

import android.content.Context
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import io.github.riftsense.core.data.DataRefreshMode
import io.github.riftsense.core.data.SettingsRepository
import java.util.concurrent.TimeUnit

object SyncScheduler {
    private const val DATA_SYNC_WORK = "rift-data-sync"
    private const val STARTUP_SYNC_WORK = "rift-data-sync-on-start"

    fun schedule(context: Context) {
        val mode = SettingsRepository(context).load().refreshMode
        val workManager = WorkManager.getInstance(context)
        if (mode == DataRefreshMode.Manual) {
            workManager.cancelUniqueWork(DATA_SYNC_WORK)
            workManager.cancelUniqueWork(STARTUP_SYNC_WORK)
            return
        }
        val network = if (mode == DataRefreshMode.WifiOnly) {
            NetworkType.UNMETERED
        } else {
            NetworkType.CONNECTED
        }
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(network)
            .build()
        workManager.enqueueUniquePeriodicWork(
            DATA_SYNC_WORK,
            ExistingPeriodicWorkPolicy.UPDATE,
            PeriodicWorkRequestBuilder<DataSyncWorker>(24, TimeUnit.HOURS)
                .setConstraints(constraints)
                .build(),
        )
        workManager.enqueueUniqueWork(
            STARTUP_SYNC_WORK,
            ExistingWorkPolicy.REPLACE,
            OneTimeWorkRequestBuilder<DataSyncWorker>()
                .setConstraints(constraints)
                .build(),
        )
    }

    fun syncNow(context: Context) {
        val workManager = WorkManager.getInstance(context)
        workManager.enqueueUniqueWork(
            STARTUP_SYNC_WORK,
            ExistingWorkPolicy.REPLACE,
            OneTimeWorkRequestBuilder<DataSyncWorker>()
                .setConstraints(
                    Constraints.Builder()
                        .setRequiredNetworkType(NetworkType.CONNECTED)
                        .build(),
                )
                .build(),
        )
    }
}
