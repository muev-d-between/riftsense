package io.github.riftsense

import android.content.Context
import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import io.github.riftsense.core.data.RiftData
import io.github.riftsense.core.data.SettingsRepository
import io.github.riftsense.core.data.withAppLanguage
import io.github.riftsense.core.designsystem.theme.RiftTheme
import io.github.riftsense.core.model.RiftSnapshot

class MainActivity : ComponentActivity() {
    override fun attachBaseContext(newBase: Context) {
        val language = SettingsRepository(newBase).load().language
        super.attachBaseContext(newBase.withAppLanguage(language))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
        )
        setContent {
            var attempt by remember { mutableIntStateOf(0) }
            var snapshot by remember { mutableStateOf<RiftSnapshot?>(null) }
            var loadError by remember { mutableStateOf<String?>(null) }

            LaunchedEffect(attempt) {
                loadError = null
                snapshot = null
                runCatching { RiftData.repository().load() }
                    .onSuccess { snapshot = it }
                    .onFailure { loadError = it.message ?: it::class.java.simpleName }
            }

            RiftTheme {
                RiftRoot(
                    snapshot = snapshot,
                    loadError = loadError,
                    onRetry = { attempt += 1 },
                    initialSetup = intent.getBooleanExtra(
                        io.github.riftsense.feature.overlay.OverlayController.EXTRA_OPEN_SETUP,
                        false,
                    ),
                    initialStartOverlay = intent.getBooleanExtra(
                        io.github.riftsense.feature.overlay.OverlayController.EXTRA_START_OVERLAY,
                        false,
                    ),
                )
            }
        }
    }
}
