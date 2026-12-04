package io.github.riftsense.feature.overlay

import android.content.Context
import android.content.Intent
import android.provider.Settings
import androidx.core.content.ContextCompat

object OverlayController {
    const val EXTRA_OPEN_SETUP = "io.github.riftsense.OPEN_OVERLAY_SETUP"
    const val EXTRA_START_OVERLAY = "io.github.riftsense.START_OVERLAY"

    fun canDraw(context: Context): Boolean = Settings.canDrawOverlays(context)

    fun start(context: Context): Boolean {
        if (!canDraw(context)) return false
        ContextCompat.startForegroundService(
            context,
            Intent(context, OverlayService::class.java).setAction(OverlayService.ACTION_START),
        )
        return true
    }

    fun stop(context: Context) {
        context.startService(
            Intent(context, OverlayService::class.java).setAction(OverlayService.ACTION_STOP),
        )
    }

    fun isRunning(): Boolean = OverlayService.running
}
