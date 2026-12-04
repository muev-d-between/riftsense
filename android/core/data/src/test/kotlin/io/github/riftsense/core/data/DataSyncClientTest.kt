package io.github.riftsense.core.data

import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.IOException

class DataSyncClientTest {

    @get:Rule
    val temporaryFolder = TemporaryFolder()

    private val store by lazy {
        SnapshotStore(temporaryFolder.newFolder("data"))
    }

    @Test
    fun downloadsAndInstallsVerifiedSnapshot() = runBlocking {
        val files = TestSnapshot.files()
        val manifest = TestSnapshot.manifestBytes(files)
        val client = client(manifest, files)

        val result = client.sync()

        assertTrue(result is SyncResult.Updated)
        assertEquals(1, (result as SyncResult.Updated).status.championCount)
        assertEquals("7.2d", store.loadActive()?.patch)
    }

    @Test
    fun repeatedSyncIsAlreadyCurrent() = runBlocking {
        val files = TestSnapshot.files()
        val manifest = TestSnapshot.manifestBytes(files)
        val client = client(manifest, files)

        client.sync()
        val second = client.sync()

        assertTrue(second is SyncResult.AlreadyCurrent)
    }

    @Test
    fun corruptedDownloadKeepsPreviousSnapshot() = runBlocking {
        val files = TestSnapshot.files()
        val manifest = TestSnapshot.manifestBytes(files)
        client(manifest, files).sync()

        val nextManifest = TestSnapshot.manifestBytes(
            files = files,
            generatedAt = "2026-12-05T00:00:00Z",
        )
        val corrupted = files.toMutableMap()
        corrupted["champions.json"] = "not-the-champion-file".encodeToByteArray()
        val result = client(nextManifest, corrupted).sync()

        assertTrue(result is SyncResult.KeptPrevious)
        assertEquals(1, store.loadActive()?.champions?.champions?.size)
        assertEquals(
            "2026-12-04T00:00:00Z",
            store.loadActive()?.generatedAt,
        )
    }

    @Test
    fun failedDownloadLeavesNoActiveSnapshot() = runBlocking {
        val files = TestSnapshot.files()
        val manifest = TestSnapshot.manifestBytes(files)
        val engine = MockEngine { request ->
            val path = request.url.encodedPath
            if (path.endsWith("manifest.json")) {
                respond(
                    content = manifest,
                    status = HttpStatusCode.OK,
                    headers = headersOf(HttpHeaders.ContentType, "application/json"),
                )
            } else {
                respond("", HttpStatusCode.InternalServerError)
            }
        }
        val client = DataSyncClient(
            httpClient = HttpClient(engine),
            baseUrl = BASE_URL,
            store = store,
        )

        val result = client.sync()

        assertTrue(result is SyncResult.KeptPrevious)
        assertNull(store.loadActive())
    }

    private fun client(
        manifest: ByteArray,
        files: Map<String, ByteArray>,
    ): DataSyncClient {
        val engine = MockEngine { request ->
            val path = request.url.encodedPath
            val payload = when {
                path.endsWith("/latest/manifest.json") -> manifest
                path.contains("/7.2d/") -> {
                    val relative = path.substringAfter("/7.2d/")
                    files[relative] ?: throw IOException("Missing fixture $relative")
                }

                else -> throw IOException("Unexpected path $path")
            }
            respond(
                content = payload,
                status = HttpStatusCode.OK,
                headers = headersOf(HttpHeaders.ContentType, "application/json"),
            )
        }
        return DataSyncClient(
            httpClient = HttpClient(engine),
            baseUrl = BASE_URL,
            store = store,
        )
    }

    private companion object {
        const val BASE_URL = "https://example.test/v1/"
    }
}
