package io.github.riftsense

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AppConfigTest {

    @Test
    fun appConfigMatchesBuildConfigIdentity() {
        assertEquals(BuildConfig.OWNER_GITHUB, AppConfig.ownerGithub)
        assertEquals(BuildConfig.REPO_NAME, AppConfig.repoName)
        assertEquals(BuildConfig.APP_ID, AppConfig.packageName)
        assertEquals(BuildConfig.REPOSITORY_URL, AppConfig.repositoryUrl)
        assertEquals(BuildConfig.ISSUES_URL, AppConfig.issuesUrl)
        assertEquals(BuildConfig.DATA_BASE_URL, AppConfig.dataBaseUrl)
    }

    @Test
    fun urlsAreDerivedFromConfiguredIdentity() {
        assertEquals(
            "https://github.com/${AppConfig.ownerGithub}/${AppConfig.repoName}",
            AppConfig.repositoryUrl,
        )
        assertEquals(
            "${AppConfig.repositoryUrl}/issues",
            AppConfig.issuesUrl,
        )
        assertEquals(
            "https://${AppConfig.ownerGithub}.github.io/${AppConfig.repoName}/v1/",
            AppConfig.dataBaseUrl,
        )
        assertEquals(
            "https://api.github.com/repos/${AppConfig.ownerGithub}/${AppConfig.repoName}/releases",
            AppConfig.releasesApiUrl,
        )
        assertEquals(
            "${AppConfig.repositoryUrl}/releases/latest",
            AppConfig.latestReleaseUrl,
        )
    }

    @Test
    fun versionIsReleaseReady() {
        assertEquals("1.0.0", BuildConfig.VERSION_NAME)
        assertTrue(BuildConfig.VERSION_CODE >= 1)
    }

    @Test
    fun identityHelpersNormalizeOwnerAndBuildUrls() {
        assertEquals("foo_bar", AppConfig.normalizedOwnerFor("Foo-Bar"))
        assertEquals("io.github.foo_bar.riftsense", AppConfig.packageNameFor("Foo-Bar"))
        assertEquals(
            "https://github.com/Foo-Bar/riftsense",
            AppConfig.repositoryUrlFor("Foo-Bar", "riftsense"),
        )
        assertEquals(
            "https://Foo-Bar.github.io/riftsense/v1/",
            AppConfig.dataBaseUrlFor("Foo-Bar", "riftsense"),
        )
    }
}
