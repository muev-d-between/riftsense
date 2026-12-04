package io.github.riftsense

import android.content.Context
import android.content.Intent
import androidx.core.net.toUri

object GameLauncher {
    const val WILD_RIFT_PACKAGE = "com.riotgames.league.wildrift"
    private val GAME_PACKAGES = listOf(WILD_RIFT_PACKAGE, "com.tencent.lolm")

    fun launch(context: Context) {
        GAME_PACKAGES.forEach { packageName ->
            val launch = context.packageManager.getLaunchIntentForPackage(packageName)
                ?: return@forEach
            val started = runCatching {
                context.startActivity(launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            }.isSuccess
            if (started) return
        }
        openStore(context)
    }

    private fun openStore(context: Context) {
        val store = Intent(
            Intent.ACTION_VIEW,
            "market://details?id=$WILD_RIFT_PACKAGE".toUri(),
        ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        val web = Intent(
            Intent.ACTION_VIEW,
            "https://play.google.com/store/apps/details?id=$WILD_RIFT_PACKAGE".toUri(),
        ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        try {
            context.startActivity(store)
        } catch (_: Exception) {
            context.startActivity(web)
        }
    }
}
