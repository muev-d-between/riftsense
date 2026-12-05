plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.roborazzi)
}

val ownerGithub = providers.gradleProperty("OWNER_GITHUB").get()
val repoName = providers.gradleProperty("REPO_NAME").get()
val normalizedOwner = ownerGithub.lowercase().replace(Regex("[^a-z0-9_]"), "_")
val publicApplicationId = "io.github.$normalizedOwner.riftsense"
val repositoryUrl = "https://github.com/$ownerGithub/$repoName"
val issuesUrl = "$repositoryUrl/issues"
val dataBaseUrl = "https://$ownerGithub.github.io/$repoName/v1/"
val appVersionName = providers.gradleProperty("VERSION_NAME").orNull ?: "1.0.0"
val appVersionCode = providers.gradleProperty("VERSION_CODE").orNull?.toIntOrNull() ?: 1
val releaseKeystorePath = providers.environmentVariable("RIFTSENSE_KEYSTORE_FILE").orNull
val releaseStorePassword = providers.environmentVariable("RIFTSENSE_STORE_PASSWORD").orNull
val releaseKeyAlias = providers.environmentVariable("RIFTSENSE_KEY_ALIAS").orNull
val releaseKeyPassword = providers.environmentVariable("RIFTSENSE_KEY_PASSWORD").orNull
val hasReleaseSigning = listOf(
    releaseKeystorePath,
    releaseStorePassword,
    releaseKeyAlias,
    releaseKeyPassword,
).all { !it.isNullOrBlank() }

fun buildConfigString(value: String): String =
    "\"${value.replace("\\", "\\\\").replace("\"", "\\\"")}\""

android {
    namespace = "io.github.riftsense"
    compileSdk {
        version = release(37) { minorApiLevel = 2 }
    }
    buildToolsVersion = "37.0.0"

    signingConfigs {
        if (hasReleaseSigning) {
            create("release") {
                storeFile = file(releaseKeystorePath!!)
                storePassword = releaseStorePassword
                keyAlias = releaseKeyAlias
                keyPassword = releaseKeyPassword
            }
        }
    }

    defaultConfig {
        applicationId = publicApplicationId
        minSdk = 26
        targetSdk = 37
        versionCode = appVersionCode
        versionName = appVersionName

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"

        buildConfigField("String", "OWNER_GITHUB", buildConfigString(ownerGithub))
        buildConfigField("String", "REPO_NAME", buildConfigString(repoName))
        buildConfigField("String", "APP_ID", buildConfigString(publicApplicationId))
        buildConfigField("String", "REPOSITORY_URL", buildConfigString(repositoryUrl))
        buildConfigField("String", "ISSUES_URL", buildConfigString(issuesUrl))
        buildConfigField("String", "DATA_BASE_URL", buildConfigString(dataBaseUrl))
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro",
            )
            signingConfig = signingConfigs.findByName("release")
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    testOptions {
        unitTests {
            isIncludeAndroidResources = true
            all {
                it.systemProperties["robolectric.pixelCopyRenderMode"] = "hardware"
            }
        }
    }
}

roborazzi {
    outputDir.set(file("src/test/screenshots"))
}

dependencies {
    implementation(project(":core:model"))
    implementation(project(":core:engine"))
    implementation(project(":core:data"))
    implementation(project(":core:designsystem"))
    implementation(project(":feature:champions"))
    implementation(project(":feature:draft"))
    implementation(project(":feature:overlay"))

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.work.runtime.ktx)

    debugImplementation(libs.androidx.compose.ui.tooling)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
    debugImplementation(libs.mlkit.text.recognition)

    testImplementation(platform(libs.androidx.compose.bom))
    testImplementation(libs.androidx.compose.ui.test.junit4)
    testImplementation(libs.androidx.test.core)
    testImplementation(libs.kotlinx.serialization.json)
    testImplementation(libs.junit)
    testImplementation(libs.robolectric)
    testImplementation(libs.roborazzi)
    testImplementation(libs.roborazzi.compose)
    testImplementation(libs.roborazzi.junit.rule)
}
