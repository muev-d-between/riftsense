package io.github.riftsense.catalog

import android.annotation.SuppressLint
import android.content.res.Configuration
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import io.github.riftsense.core.designsystem.theme.RiftTheme
import java.util.Locale

@SuppressLint("AppBundleLocaleChanges")
@Composable
fun CatalogLocale(
    language: CatalogLanguage,
    fontScale: Float,
    content: @Composable () -> Unit,
) {
    val context = LocalContext.current
    val baseConfiguration = LocalConfiguration.current
    val locale = remember(language) { Locale.forLanguageTag(language.languageTag) }
    val configuration = remember(baseConfiguration, locale) {
        Configuration(baseConfiguration).apply {
            setLocale(locale)
            setLayoutDirection(locale)
        }
    }
    val localizedContext = remember(context, configuration) {
        context.createConfigurationContext(configuration)
    }
    val density = LocalDensity.current
    val overrideDensity = remember(density, fontScale) {
        Density(density.density, fontScale)
    }
    val direction = if (language == CatalogLanguage.Arabic) {
        LayoutDirection.Rtl
    } else {
        LayoutDirection.Ltr
    }

    CompositionLocalProvider(
        LocalContext provides localizedContext,
        LocalConfiguration provides configuration,
        LocalDensity provides overrideDensity,
        LocalLayoutDirection provides direction,
    ) {
        RiftTheme(content)
    }
}
