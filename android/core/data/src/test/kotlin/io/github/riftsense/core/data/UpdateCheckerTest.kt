package io.github.riftsense.core.data

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class UpdateCheckerTest {
    private val context: Context = ApplicationProvider.getApplicationContext()

    @Test
    fun comparesSemanticVersions() {
        assertTrue(compareVersions("v1.0.0", "0.9.9") > 0)
        assertEquals(0, compareVersions("v1.0.0", "1.0"))
        assertTrue(compareVersions("1.0.0", "1.0.0-beta.2") > 0)
        assertTrue(compareVersions("1.0.0-beta.2", "1.0.0-beta.1") > 0)
        assertTrue(compareVersions("1.0.0-beta.10", "1.0.0-beta.2") > 0)
    }

    @Test
    fun returnsNewerStableRelease() = runBlocking {
        val checker = checker(
            current = "1.0.0",
            json = releaseJson(
                release("v1.1.0", prerelease = false),
                release("v1.0.0", prerelease = false),
            ),
        )
        val update = checker.latest()
        assertEquals("1.1.0", update?.versionName)
        assertEquals("https://github.com/o/r/releases/tag/v1.1.0", update?.releaseUrl)
        assertEquals("Notes for 1.1.0", update?.notes)
    }

    @Test
    fun stableBuildDoesNotOfferPrerelease() = runBlocking {
        val checker = checker(
            current = "1.0.0",
            json = releaseJson(release("v1.1.0-beta.1", prerelease = true)),
        )
        assertNull(checker.latest())
    }

    @Test
    fun prereleaseBuildCanMoveToNextPrerelease() = runBlocking {
        val checker = checker(
            current = "1.1.0-beta.1",
            json = releaseJson(release("v1.1.0-beta.2", prerelease = true)),
        )
        assertEquals("1.1.0-beta.2", checker.latest()?.versionName)
    }

    @Test
    fun draftAndOlderReleasesAreIgnored() = runBlocking {
        val checker = checker(
            current = "1.0.0",
            json = releaseJson(
                release("v2.0.0-draft", prerelease = false, draft = true),
                release("v0.9.0", prerelease = false),
            ),
        )
        assertNull(checker.latest())
    }

    @Test
    fun failedResponseReturnsNull() = runBlocking {
        val engine = MockEngine {
            respond("", HttpStatusCode.InternalServerError)
        }
        assertNull(checker(engine, current = "1.0.0").latest())
    }

    @Test
    fun stateStoreChecksAtMostOncePerDay() {
        val store = UpdateStateStore(context)
        val start = 1_000_000L
        assertTrue(store.isDue(start))
        store.markChecked(start)
        assertFalse(store.isDue(start + UpdateStateStore.INTERVAL_MILLIS - 1))
        assertTrue(store.isDue(start + UpdateStateStore.INTERVAL_MILLIS))
        assertTrue(store.isDue(start - 1))
        store.reset()
        assertTrue(store.isDue(start))
    }

    private fun checker(current: String, json: String): UpdateChecker {
        val engine = MockEngine {
            respond(
                content = json,
                status = HttpStatusCode.OK,
                headers = headersOf(HttpHeaders.ContentType, "application/json"),
            )
        }
        return checker(engine, current)
    }

    private fun checker(engine: MockEngine, current: String): UpdateChecker {
        val client = HttpClient(engine) {
            install(ContentNegotiation) {
                json(Json { ignoreUnknownKeys = true })
            }
        }
        return UpdateChecker(
            client = client,
            releasesUrl = "https://api.github.com/repos/o/r/releases",
            currentVersion = current,
        )
    }

    private fun releaseJson(vararg releases: String): String =
        releases.joinToString(prefix = "[", postfix = "]", separator = ",")

    private fun release(
        tag: String,
        prerelease: Boolean,
        draft: Boolean = false,
    ): String = """
        {
          "tag_name": "$tag",
          "html_url": "https://github.com/o/r/releases/tag/$tag",
          "body": "Notes for ${tag.removePrefix("v")}",
          "prerelease": $prerelease,
          "draft": $draft
        }
    """.trimIndent()
}
