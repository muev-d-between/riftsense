package io.github.riftsense.core.data

import android.content.Context
import io.github.riftsense.core.model.DataStatus
import io.github.riftsense.core.model.RiftSnapshot
import io.ktor.client.HttpClient
import io.ktor.client.engine.okhttp.OkHttp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

class RiftDataRepository(
    private val store: SnapshotStore,
    private val syncClient: DataSyncClient,
    private val bundledLoader: () -> RiftSnapshot,
) {
    suspend fun load(): RiftSnapshot = withContext(Dispatchers.IO) {
        store.loadActive() ?: bundledLoader()
    }

    suspend fun sync(): SyncResult = syncClient.sync()

    fun status(snapshot: RiftSnapshot): DataStatus = snapshot.toStatus()
}

object RiftData {
    @Volatile
    private var repository: RiftDataRepository? = null

    fun initialize(context: Context, dataBaseUrl: String) {
        if (repository != null) return
        synchronized(this) {
            if (repository != null) return
            val appContext = context.applicationContext
            val store = SnapshotStore(File(appContext.filesDir, "rift-data"))
            val httpClient = HttpClient(OkHttp)
            repository = RiftDataRepository(
                store = store,
                syncClient = DataSyncClient(
                    httpClient = httpClient,
                    baseUrl = dataBaseUrl,
                    store = store,
                ),
                bundledLoader = { SnapshotStore.loadBundled(appContext, "rift-data") },
            )
        }
    }

    fun repository(): RiftDataRepository = requireNotNull(repository) {
        "RiftData.initialize must be called before use"
    }
}
