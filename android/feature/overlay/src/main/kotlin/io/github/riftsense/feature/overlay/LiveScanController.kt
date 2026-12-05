package io.github.riftsense.feature.overlay

import android.content.Context
import android.content.Intent
import kotlinx.coroutines.flow.MutableStateFlow

object LiveScanController {
    val updates = MutableStateFlow<LiveScanResult?>(null)
    val running = MutableStateFlow(false)

    @Volatile
    var panelOpen: Boolean = false

    fun stopState() {
        running.value = false
        panelOpen = false
        updates.value = null
    }

    fun stop(context: Context) {
        context.startService(
            Intent(context, LiveScanService::class.java)
                .setAction(LiveScanService.ACTION_STOP),
        )
    }
}
