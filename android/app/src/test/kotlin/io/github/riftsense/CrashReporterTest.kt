package io.github.riftsense

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.File

@RunWith(RobolectricTestRunner::class)
class CrashReporterTest {
    private val context: Context = ApplicationProvider.getApplicationContext()

    @Test
    fun lastCrashReadsOnlyRecordedText() {
        val file = File(context.filesDir, "last-crash.txt")
        file.writeText("java.lang.IllegalStateException: boom")
        assertTrue(CrashReporter.lastCrash(context)!!.contains("boom"))

        CrashReporter.clear(context)
        assertNull(CrashReporter.lastCrash(context))
    }

    @Test
    fun issueUrlPrefillsBodyWithVersionAndCrashLog() {
        CrashReporter.clear(context)
        val crash = "java.lang.IllegalStateException: boom\n\tat io.github.riftsense.Main"
        val url = CrashReporter.issueUrl(context, crash)
        assertTrue(url.startsWith(AppConfig.issuesUrl + "/new?title=Crash+report"))
        assertTrue(url.contains("%23%23%23+Crash+log"))
        assertTrue(url.contains(BuildConfig.VERSION_NAME))
        assertTrue(url.contains("boom"))
    }

    @Test
    fun issueUrlStillWorksWithoutStoredCrash() {
        CrashReporter.clear(context)
        val url = CrashReporter.issueUrl(context)
        assertTrue(url.contains("%23%23%23+Environment"))
        assertTrue(!url.contains("%23%23%23+Crash+log"))
    }
}
