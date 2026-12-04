package io.github.riftsense

import android.content.Context
import android.content.Intent
import androidx.core.net.toUri

object GameLauncher {
    const val WILD_RIFT_PACKAGE = "com.riotgames.league.wildrift"

    fun launch(context: Context) {
        val game = context.packageManager.getLaunchIntentForPackage(WILD_RIFT_PACKAGE)
        if (game != null) {
            context.startActivity(game.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            return
        }
        val store = Intent(
            Intent.ACTION_VIEW,
            "market://details?id=$WILD_RIFT_PACKAGE".toUri(),
        ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        val web = Intent(
            Intent.ACTION_VIEW,
            "https://play.google.com/store/apps/details?id=$WILD_RIFT_PACKAGE".toUri(),
        ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        runCatching { context.startActivity(store) }
            .recoverCatching { context.startActivity(web) }
    }
}
