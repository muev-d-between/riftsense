package io.github.riftsense.core.data

import io.github.riftsense.core.model.DataManifest
import io.github.riftsense.core.model.DataStatus
import io.github.riftsense.core.model.RiftSnapshot
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.statement.bodyAsText
import kotlinx.coroutines.CancellationException
import kotlinx.serialization.json.Json

sealed interface SyncResult {
    data class Updated(val status: DataStatus) : SyncResult
    data class AlreadyCurrent(val status: DataStatus) : SyncResult
    data class KeptPrevious(val reason: String) : SyncResult
}

class DataSyncClient(
    private val httpClient: HttpClient,
    baseUrl: String,
    private val store: SnapshotStore,
    private val json: Json = SnapshotJson,
) {
    private val base = baseUrl.trimEnd('/')

    suspend fun sync(): SyncResult {
        return try {
            val manifestText = httpClient.get("$base/latest/manifest.json").bodyAsText()
            val manifestBytes = manifestText.encodeToByteArray()
            val manifest = SnapshotCodec.decodeManifest(manifestBytes, json)
            require(manifest.schemaVersion == SnapshotCodec.SCHEMA_VERSION) {
                "Unsupported schema version ${manifest.schemaVersion}"
            }

            val current = store.loadActive()
            if (current != null &&
                current.patch == manifest.patch &&
                current.generatedAt == manifest.generatedAt
            ) {
                return SyncResult.AlreadyCurrent(current.toStatus())
            }

            val files = manifest.files.associate { entry ->
                val bytes = httpClient
                    .get("$base/${manifest.patch}/${entry.path}")
                    .body<ByteArray>()
                entry.path to bytes
            }
            val snapshot = store.install(manifestBytes, files)
            SyncResult.Updated(snapshot.toStatus())
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (failure: Throwable) {
            SyncResult.KeptPrevious(
                reason = failure.message ?: failure::class.java.simpleName,
            )
        }
    }
}

fun RiftSnapshot.toStatus(): DataStatus = DataStatus(
    patch = patch,
    championCount = champions.champions.size,
    generatedAt = generatedAt,
)
