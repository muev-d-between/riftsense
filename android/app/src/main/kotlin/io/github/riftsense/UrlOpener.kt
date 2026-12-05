package io.github.riftsense

import android.content.Context
import android.content.Intent
import androidx.core.net.toUri

object UrlOpener {
    fun open(context: Context, url: String) {
        try {
            context.startActivity(
                Intent(Intent.ACTION_VIEW, url.toUri())
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
            )
        } catch (_: Exception) {
            // No browser or handler is available.
        }
    }
}
