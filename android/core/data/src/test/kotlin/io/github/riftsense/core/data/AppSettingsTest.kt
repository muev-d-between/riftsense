package io.github.riftsense.core.data

import android.content.Context
import android.content.SharedPreferences
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows

@RunWith(RobolectricTestRunner::class)
class AppSettingsTest {
    private val context: Context = ApplicationProvider.getApplicationContext()

    @Test
    fun invalidValuesAreNormalized() {
        val settings = AppSettings(
            mainRole = "unknown",
            championPool = setOf("ahri", " ", "yasuo"),
            bubbleSizeDp = 200,
            bubbleOpacity = 0.1f,
        ).normalized()
        assertEquals("mid", settings.mainRole)
        assertEquals(setOf("ahri", "yasuo"), settings.championPool)
        assertEquals(72, settings.bubbleSizeDp)
        assertEquals(0.4f, settings.bubbleOpacity, 0.0001f)
    }

    @Test
    fun repositoryRoundTripsAndResets() {
        val repository = SettingsRepository(context)
        val settings = AppSettings(
            language = AppLanguage.Arabic,
            mainRole = "support",
            championPool = setOf("thresh", "lulu"),
            bubbleSizeDp = 64,
            bubbleOpacity = 0.7f,
            refreshMode = DataRefreshMode.WifiOnly,
        )
        repository.save(settings)
        assertEquals(settings, repository.load())
        repository.reset()
        assertEquals(AppSettings(), repository.load())
    }

    @Test
    fun repositoryNotifiesSettingsListeners() {
        val repository = SettingsRepository(context)
        var changes = 0
        val listener = SharedPreferences.OnSharedPreferenceChangeListener { _, _ -> changes += 1 }
        repository.registerListener(listener)
        repository.save(AppSettings(mainRole = "support"))
        Shadows.shadowOf(Looper.getMainLooper()).idle()
        repository.unregisterListener(listener)
        assertTrue(changes > 0)
    }

    @Test
    fun refreshModeDefaultsToAuto() {
        assertTrue(SettingsRepository(context).load().refreshMode == DataRefreshMode.Auto)
    }
}
