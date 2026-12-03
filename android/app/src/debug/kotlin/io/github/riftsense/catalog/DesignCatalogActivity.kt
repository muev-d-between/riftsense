package io.github.riftsense.catalog

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue

class DesignCatalogActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
        )
        setContent {
            var section by remember { mutableStateOf(CatalogSection.Foundations) }
            var language by remember { mutableStateOf(CatalogLanguage.English) }
            var fontScale by remember { mutableFloatStateOf(1f) }

            DesignCatalogScreen(
                section = section,
                language = language,
                fontScale = fontScale,
                controls = {
                    DesignCatalogControls(
                        section = section,
                        language = language,
                        fontScale = fontScale,
                        onSectionChange = { section = it },
                        onLanguageChange = { language = it },
                        onFontScaleChange = { fontScale = it },
                    )
                },
            )
        }
    }
}
