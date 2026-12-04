package io.github.riftsense

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import io.github.riftsense.core.data.RiftData
import io.github.riftsense.core.data.toStatus
import io.github.riftsense.core.designsystem.theme.RiftTheme
import io.github.riftsense.core.model.DataStatus

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
        )
        setContent {
            var dataStatus by remember { mutableStateOf<DataStatus?>(null) }
            LaunchedEffect(Unit) {
                dataStatus = runCatching {
                    RiftData.repository().load().toStatus()
                }.getOrNull()
            }
            RiftTheme {
                RiftSenseApp(dataStatus = dataStatus)
            }
        }
    }
}
