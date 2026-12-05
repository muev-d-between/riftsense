package io.github.riftsense

object AppConfig {
    private const val APP_SLUG = "riftsense"

    val ownerGithub: String = BuildConfig.OWNER_GITHUB
    val repoName: String = BuildConfig.REPO_NAME
    val repositoryUrl: String = BuildConfig.REPOSITORY_URL
    val issuesUrl: String = BuildConfig.ISSUES_URL
    val dataBaseUrl: String = BuildConfig.DATA_BASE_URL
    val releasesApiUrl: String = "https://api.github.com/repos/$ownerGithub/$repoName/releases"
    val latestReleaseUrl: String = "$repositoryUrl/releases/latest"
    val packageName: String = BuildConfig.APP_ID

    fun normalizedOwnerFor(owner: String): String =
        owner.lowercase().replace(Regex("[^a-z0-9_]"), "_")

    fun packageNameFor(owner: String): String =
        "io.github.${normalizedOwnerFor(owner)}.$APP_SLUG"

    fun repositoryUrlFor(owner: String, repo: String): String =
        "https://github.com/$owner/$repo"

    fun issuesUrlFor(owner: String, repo: String): String =
        "${repositoryUrlFor(owner, repo)}/issues"

    fun dataBaseUrlFor(owner: String, repo: String): String =
        "https://$owner.github.io/$repo/v1/"
}
