package io.github.riftsense

import android.app.Application
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows

@RunWith(RobolectricTestRunner::class)
class GameLauncherTest {
    private val context: Context = ApplicationProvider.getApplicationContext()

    @Test
    fun launchesTheInstalledGameDirectly() {
        val packageManager = context.packageManager
        val shadowPackageManager = Shadows.shadowOf(packageManager)
        val component = ComponentName(
            GameLauncher.WILD_RIFT_PACKAGE,
            "com.tencent.lolm.lgame",
        )
        shadowPackageManager.addActivityIfNotPresent(component)
        shadowPackageManager.addIntentFilterForActivity(
            component,
            IntentFilter(Intent.ACTION_MAIN).apply {
                addCategory(Intent.CATEGORY_LAUNCHER)
            },
        )

        GameLauncher.launch(context)

        val started = Shadows.shadowOf(context as Application).nextStartedActivity
        assertEquals(GameLauncher.WILD_RIFT_PACKAGE, started?.component?.packageName)
    }

    @Test
    fun opensTheStoreWhenTheGameIsNotInstalled() {
        GameLauncher.launch(context)

        val started = Shadows.shadowOf(context as Application).nextStartedActivity
        assertEquals(Intent.ACTION_VIEW, started?.action)
        assertTrue(
            started?.data.toString().orEmpty().let {
                it.startsWith("market://details?id=${GameLauncher.WILD_RIFT_PACKAGE}") ||
                    it.startsWith("https://play.google.com/store/apps/details?id=${GameLauncher.WILD_RIFT_PACKAGE}")
            },
        )
    }
}
