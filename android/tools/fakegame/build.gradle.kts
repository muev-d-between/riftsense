plugins {
    alias(libs.plugins.android.application)
}

val ownerGithub = providers.gradleProperty("OWNER_GITHUB").get()
val repoName = providers.gradleProperty("REPO_NAME").get()
val fakeGameApplicationId = "io.github.${ownerGithub.lowercase().replace(Regex("[^a-z0-9_]"), "_")}.riftsense.fakegame"

android {
    namespace = "io.github.riftsense.tools.fakegame"
    compileSdk {
        version = release(37) { minorApiLevel = 2 }
    }
    buildToolsVersion = "37.0.0"

    defaultConfig {
        applicationId = fakeGameApplicationId
        minSdk = 26
        targetSdk = 37
        versionCode = 1
        versionName = "0.1.0"
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}
