package io.github.riftsense.core.data

import android.content.Context
import android.content.SharedPreferences
import android.content.res.Configuration
import java.util.Locale

enum class DataRefreshMode {
    Auto,
    WifiOnly,
    Manual,
}

enum class AppLanguage(val tag: String?) {
    System(null),
    English("en"),
    Arabic("ar"),
}

fun Context.withAppLanguage(language: AppLanguage): Context {
    val tag = language.tag ?: return this
    val configuration = Configuration(resources.configuration)
    configuration.setLocale(Locale.forLanguageTag(tag))
    return createConfigurationContext(configuration)
}

data class AppSettings(
    val language: AppLanguage = AppLanguage.System,
    val mainRole: String = "mid",
    val championPool: Set<String> = emptySet(),
    val bubbleSizeDp: Int = 56,
    val bubbleOpacity: Float = 0.8f,
    val refreshMode: DataRefreshMode = DataRefreshMode.Auto,
) {
    fun normalized(): AppSettings = copy(
        mainRole = mainRole.takeIf { it in ROLES } ?: "mid",
        championPool = championPool.filter { it.isNotBlank() }.toSet(),
        bubbleSizeDp = bubbleSizeDp.coerceIn(48, 72),
        bubbleOpacity = bubbleOpacity.coerceIn(0.4f, 1.0f),
    )

    companion object {
        val ROLES = listOf("baron", "jungle", "mid", "dragon", "support")
    }
}

class SettingsRepository(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    fun load(): AppSettings = AppSettings(
        language = runCatching {
            AppLanguage.valueOf(prefs.getString(KEY_LANGUAGE, AppLanguage.System.name).orEmpty())
        }.getOrDefault(AppLanguage.System),
        mainRole = prefs.getString(KEY_ROLE, "mid") ?: "mid",
        championPool = prefs.getStringSet(KEY_POOL, emptySet()).orEmpty(),
        bubbleSizeDp = prefs.getInt(KEY_BUBBLE_SIZE, 56),
        bubbleOpacity = prefs.getFloat(KEY_BUBBLE_OPACITY, 0.8f),
        refreshMode = runCatching {
            DataRefreshMode.valueOf(prefs.getString(KEY_REFRESH, DataRefreshMode.Auto.name).orEmpty())
        }.getOrDefault(DataRefreshMode.Auto),
    ).normalized()

    fun save(settings: AppSettings) {
        val normalized = settings.normalized()
        prefs.edit()
            .putString(KEY_LANGUAGE, normalized.language.name)
            .putString(KEY_ROLE, normalized.mainRole)
            .putStringSet(KEY_POOL, normalized.championPool)
            .putInt(KEY_BUBBLE_SIZE, normalized.bubbleSizeDp)
            .putFloat(KEY_BUBBLE_OPACITY, normalized.bubbleOpacity)
            .putString(KEY_REFRESH, normalized.refreshMode.name)
            .apply()
    }

    fun reset() {
        prefs.edit().clear().apply()
    }

    fun registerListener(listener: SharedPreferences.OnSharedPreferenceChangeListener) {
        prefs.registerOnSharedPreferenceChangeListener(listener)
    }

    fun unregisterListener(listener: SharedPreferences.OnSharedPreferenceChangeListener) {
        prefs.unregisterOnSharedPreferenceChangeListener(listener)
    }

    private companion object {
        const val PREFS = "riftsense_settings"
        const val KEY_LANGUAGE = "language"
        const val KEY_ROLE = "main_role"
        const val KEY_POOL = "champion_pool"
        const val KEY_BUBBLE_SIZE = "bubble_size"
        const val KEY_BUBBLE_OPACITY = "bubble_opacity"
        const val KEY_REFRESH = "refresh_mode"
    }
}
