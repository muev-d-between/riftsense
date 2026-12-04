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
    private val bundledGeneratedAt: () -> String?,
) {
    suspend fun load(): RiftSnapshot = withContext(Dispatchers.IO) {
        val active = store.loadActive()
        selectSnapshot(active, bundledGeneratedAt(), bundledLoader)
    }

    suspend fun sync(): SyncResult = syncClient.sync()

    fun status(snapshot: RiftSnapshot): DataStatus = snapshot.toStatus()
}

internal fun selectSnapshot(
    active: RiftSnapshot?,
    bundledGeneratedAt: String?,
    bundled: () -> RiftSnapshot,
): RiftSnapshot {
    if (active == null) return bundled()
    if (bundledGeneratedAt != null && bundledGeneratedAt > active.generatedAt) {
        return runCatching(bundled).getOrElse { active }
    }
    return active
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
                bundledGeneratedAt = {
                    runCatching {
                        SnapshotStore.loadBundledManifest(appContext, "rift-data").generatedAt
                    }.getOrNull()
                },
            )
        }
    }

    fun repository(): RiftDataRepository = requireNotNull(repository) {
        "RiftData.initialize must be called before use"
    }
}
