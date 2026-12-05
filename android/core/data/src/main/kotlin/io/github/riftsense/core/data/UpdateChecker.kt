package io.github.riftsense.core.data

import android.content.Context
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.engine.okhttp.OkHttp
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.parameter
import io.ktor.http.HttpHeaders
import io.ktor.http.isSuccess
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

data class AppUpdate(
    val versionName: String,
    val releaseUrl: String,
    val notes: String,
)

@Serializable
private data class GitHubRelease(
    @SerialName("tag_name") val tagName: String = "",
    @SerialName("html_url") val htmlUrl: String = "",
    val body: String = "",
    val prerelease: Boolean = false,
    val draft: Boolean = false,
)

class UpdateChecker(
    private val client: HttpClient,
    private val releasesUrl: String,
    private val currentVersion: String,
) {
    suspend fun latest(): AppUpdate? {
        val response = runCatching {
            client.get(releasesUrl) {
                parameter("per_page", 10)
                header(HttpHeaders.Accept, "application/vnd.github+json")
                header(HttpHeaders.UserAgent, "RiftSense")
            }
        }.getOrNull() ?: return null
        if (!response.status.isSuccess()) return null
        val releases = runCatching { response.body<List<GitHubRelease>>() }
            .getOrNull()
            ?: return null
        val current = SemVer.parse(currentVersion) ?: return null
        val currentIsPrerelease = current.prerelease != null
        return releases.asSequence()
            .filter { !it.draft && it.tagName.isNotBlank() && it.htmlUrl.isNotBlank() }
            .filter { currentIsPrerelease || !it.prerelease }
            .mapNotNull { release ->
                val version = SemVer.parse(release.tagName) ?: return@mapNotNull null
                if (version <= current) return@mapNotNull null
                version to AppUpdate(
                    versionName = release.tagName.removePrefix("v"),
                    releaseUrl = release.htmlUrl,
                    notes = release.body.trim(),
                )
            }
            .maxByOrNull { it.first }
            ?.second
    }

    companion object {
        fun create(releasesUrl: String, currentVersion: String): UpdateChecker {
            val client = HttpClient(OkHttp) {
                install(ContentNegotiation) {
                    json(Json { ignoreUnknownKeys = true })
                }
            }
            return UpdateChecker(client, releasesUrl, currentVersion)
        }
    }
}

class UpdateStateStore(context: Context) {
    private val prefs = context.applicationContext
        .getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    fun isDue(nowMillis: Long): Boolean {
        val last = prefs.getLong(KEY_LAST_CHECK, 0L)
        return last == 0L ||
            nowMillis < last ||
            nowMillis - last >= INTERVAL_MILLIS
    }

    fun markChecked(nowMillis: Long) {
        prefs.edit().putLong(KEY_LAST_CHECK, nowMillis).apply()
    }

    fun reset() {
        prefs.edit().clear().apply()
    }

    companion object {
        const val INTERVAL_MILLIS = 24L * 60L * 60L * 1000L
        private const val PREFS = "riftsense_updates"
        private const val KEY_LAST_CHECK = "last_check"
    }
}

internal fun compareVersions(first: String, second: String): Int {
    val a = SemVer.parse(first) ?: return first.compareTo(second)
    val b = SemVer.parse(second) ?: return first.compareTo(second)
    return a.compareTo(b)
}

internal data class SemVer(
    val major: Int,
    val minor: Int,
    val patch: Int,
    val prerelease: List<String>?,
) : Comparable<SemVer> {
    override fun compareTo(other: SemVer): Int {
        major.compareTo(other.major).takeIf { it != 0 }?.let { return it }
        minor.compareTo(other.minor).takeIf { it != 0 }?.let { return it }
        patch.compareTo(other.patch).takeIf { it != 0 }?.let { return it }
        if (prerelease == null && other.prerelease == null) return 0
        if (prerelease == null) return 1
        if (other.prerelease == null) return -1
        prerelease.zip(other.prerelease).forEach { (a, b) ->
            val aNumber = a.toIntOrNull()
            val bNumber = b.toIntOrNull()
            when {
                aNumber != null && bNumber != null -> aNumber.compareTo(bNumber)
                    .takeIf { it != 0 }?.let { return it }

                aNumber != null -> return -1
                bNumber != null -> return 1
                else -> a.compareTo(b).takeIf { it != 0 }?.let { return it }
            }
        }
        return prerelease.size.compareTo(other.prerelease.size)
    }

    companion object {
        private val PATTERN = Regex(
            """^v?(\d+)(?:\.(\d+))?(?:\.(\d+))?(?:-([0-9A-Za-z.-]+))?(?:\+.*)?$""",
        )

        fun parse(raw: String): SemVer? {
            val match = PATTERN.matchEntire(raw.trim()) ?: return null
            return SemVer(
                major = match.groupValues[1].toIntOrNull() ?: return null,
                minor = match.groupValues[2].toIntOrNull() ?: 0,
                patch = match.groupValues[3].toIntOrNull() ?: 0,
                prerelease = match.groupValues[4]
                    .takeIf { it.isNotBlank() }
                    ?.split('.'),
            )
        }
    }
}
