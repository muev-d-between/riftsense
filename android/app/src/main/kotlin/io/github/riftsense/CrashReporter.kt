package io.github.riftsense

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.os.Build
import java.io.File
import java.net.URLEncoder

object CrashReporter {
    private const val FILE_NAME = "last-crash.txt"
    private const val MAX_LENGTH = 24_000

    fun install(context: Context) {
        val appContext = context.applicationContext
        val previous = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { thread, throwable ->
            runCatching {
                val file = File(appContext.filesDir, FILE_NAME)
                file.writeText(format(appContext, throwable))
            }
            previous?.uncaughtException(thread, throwable)
        }
    }

    fun lastCrash(context: Context): String? =
        File(context.filesDir, FILE_NAME).takeIf { it.isFile }?.readText()?.takeIf { it.isNotBlank() }

    fun clear(context: Context) {
        File(context.filesDir, FILE_NAME).delete()
    }

    fun copy(context: Context, text: String) {
        val clipboard = context.getSystemService(ClipboardManager::class.java)
        clipboard.setPrimaryClip(ClipData.newPlainText("RiftSense crash log", text))
    }

    fun issueUrl(context: Context, crash: String? = lastCrash(context)): String {
        val body = buildString {
            appendLine("### What happened?")
            appendLine()
            appendLine("<!-- Describe the steps that led to the crash. -->")
            appendLine()
            appendLine("### Environment")
            appendLine()
            appendLine("- App: ${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})")
            appendLine("- Android: ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})")
            appendLine("- Device: ${Build.MANUFACTURER} ${Build.MODEL}")
            if (crash != null) {
                appendLine()
                appendLine("### Crash log")
                appendLine("```")
                appendLine(crash.take(MAX_LENGTH))
                appendLine("```")
            }
        }
        return "${AppConfig.issuesUrl}/new?title=" +
            URLEncoder.encode("Crash report", "UTF-8") +
            "&body=" + URLEncoder.encode(body, "UTF-8")
    }

    private fun format(context: Context, throwable: Throwable): String = buildString {
        appendLine("RiftSense ${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})")
        appendLine("Android ${Build.VERSION.RELEASE} API ${Build.VERSION.SDK_INT}")
        appendLine("${Build.MANUFACTURER} ${Build.MODEL}")
        appendLine()
        appendLine(throwable.stackTraceToString().take(MAX_LENGTH))
    }
}
