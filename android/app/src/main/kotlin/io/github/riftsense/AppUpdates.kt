package io.github.riftsense

import io.github.riftsense.core.data.UpdateChecker

object AppUpdates {
    val checker by lazy {
        UpdateChecker.create(
            releasesUrl = AppConfig.releasesApiUrl,
            currentVersion = BuildConfig.VERSION_NAME,
        )
    }
}
