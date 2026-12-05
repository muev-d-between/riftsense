package io.github.riftsense.f8

import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.graphics.Bitmap
import android.graphics.PixelFormat
import android.hardware.display.DisplayManager
import android.hardware.display.VirtualDisplay
import android.media.ImageReader
import android.media.projection.MediaProjection
import android.media.projection.MediaProjectionManager
import android.os.Build
import android.os.IBinder
import android.util.DisplayMetrics
import android.view.WindowManager
import androidx.core.app.NotificationCompat
import androidx.core.app.ServiceCompat
import io.github.riftsense.core.data.RiftData
import io.github.riftsense.core.model.ChampionCatalog
import io.github.riftsense.feature.overlay.LiveScanAnalyzer
import io.github.riftsense.feature.overlay.parseLiveScan
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream

class CaptureTestService : Service() {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private val captureNow = CompletableDeferred<Unit>()

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_CAPTURE_NOW) {
            captureNow.complete(Unit)
            return START_STICKY
        }
        val resultCode = intent?.getIntExtra(EXTRA_RESULT_CODE, 0) ?: 0
        val data = intent?.getParcelableExtra<Intent>(EXTRA_RESULT_DATA)
        if (data == null) {
            stopSelf()
            return START_NOT_STICKY
        }
        createChannel()
        ServiceCompat.startForeground(
            this,
            NOTIFICATION_ID,
            notification("Capture test active — switch to champion select and tap Capture now"),
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PROJECTION
            } else {
                0
            },
        )
        scope.launch {
            runCatching { capture(resultCode, data) }
                .onFailure { error ->
                    writeError(error)
                    notify("Capture failed: ${error.message ?: error::class.java.simpleName}")
                }
            ServiceCompat.stopForeground(this@CaptureTestService, ServiceCompat.STOP_FOREGROUND_DETACH)
            stopSelf()
        }
        return START_NOT_STICKY
    }

    override fun onDestroy() {
        scope.cancel()
        super.onDestroy()
    }

    private suspend fun capture(resultCode: Int, data: Intent) = withContext(Dispatchers.Default) {
        val started = System.currentTimeMillis()
        withTimeoutOrNull(CAPTURE_DELAY_MILLIS) { captureNow.await() }
        val manager = getSystemService(MediaProjectionManager::class.java)
        val projection = manager.getMediaProjection(resultCode, data)
            ?: error("MediaProjection was not created")
        val metrics = currentMetrics()
        val width = metrics.widthPixels
        val height = metrics.heightPixels
        val density = metrics.densityDpi
        val reader = ImageReader.newInstance(width, height, PixelFormat.RGBA_8888, 2)
        projection.registerCallback(
            object : MediaProjection.Callback() {
                override fun onStop() {
                    reader.close()
                }
            },
            null,
        )
        val virtualDisplay = projection.createVirtualDisplay(
            "RiftSenseCaptureTest",
            width,
            height,
            density,
            DisplayManager.VIRTUAL_DISPLAY_FLAG_AUTO_MIRROR,
            reader.surface,
            null,
            null,
        ) ?: error("Virtual display was not created")
        try {
            val image = withTimeoutOrNull(8_000) {
                var found: android.media.Image? = null
                while (found == null) {
                    found = reader.acquireLatestImage()
                    if (found == null) delay(100)
                }
                found
            } ?: error("No frame arrived from MediaProjection")
            val bitmap = image.toBitmap()
            image.close()
            val capturedAt = System.currentTimeMillis()
            val frameDir = File(filesDir, "f8-spike").apply { mkdirs() }
            FileOutputStream(File(frameDir, "frame.png")).use { stream ->
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, stream)
            }
            val analysis = LiveScanAnalyzer.analyze(bitmap)
            val catalog = ChampionCatalog(RiftData.repository().load())
            val parsed = parseLiveScan(
                lines = analysis.lines,
                champions = catalog.champions,
                contentWidth = analysis.contentWidth,
            )
            val payload = JSONObject()
                .put("width", width)
                .put("height", height)
                .put("meanLuminance", analysis.meanLuminance)
                .put("contentWidth", analysis.contentWidth)
                .put("contentHeight", analysis.contentHeight)
                .put("scale", analysis.scale)
                .put("captureMillis", capturedAt - started)
                .put("ocrMillis", analysis.ocrMillis)
                .put("text", analysis.text)
                .put("allies", JSONArray(parsed.allies.filterNotNull()))
                .put("enemies", JSONArray(parsed.enemies.filterNotNull()))
            File(frameDir, "result.json").writeText(payload.toString(2))
            bitmap.recycle()
            notify(
                if (analysis.meanLuminance < 3.0) {
                    "Captured a black/secure frame (mean ${"%.1f".format(analysis.meanLuminance)})"
                } else {
                    "Capture complete: ${analysis.text.length} OCR chars"
                },
            )
        } finally {
            virtualDisplay.release()
            reader.close()
            projection.stop()
        }
    }

    private fun currentMetrics(): DisplayMetrics {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            val bounds = getSystemService(WindowManager::class.java).currentWindowMetrics.bounds
            DisplayMetrics().apply {
                widthPixels = bounds.width()
                heightPixels = bounds.height()
                densityDpi = resources.displayMetrics.densityDpi
            }
        } else {
            resources.displayMetrics
        }
    }

    @SuppressLint("UseKtx")
    private fun android.media.Image.toBitmap(): Bitmap {
        val plane = planes[0]
        val pixelStride = plane.pixelStride
        val rowStride = plane.rowStride
        val rowPadding = rowStride - pixelStride * width
        val padded = Bitmap.createBitmap(
            width + rowPadding / pixelStride,
            height,
            Bitmap.Config.ARGB_8888,
        )
        padded.copyPixelsFromBuffer(plane.buffer)
        val cropped = Bitmap.createBitmap(padded, 0, 0, width, height)
        padded.recycle()
        return cropped
    }


    private fun writeError(error: Throwable) {
        val dir = File(filesDir, "f8-spike").apply { mkdirs() }
        File(dir, "error.txt").writeText(error.stackTraceToString())
    }

    private fun createChannel() {
        val manager = getSystemService(NotificationManager::class.java)
        manager.createNotificationChannel(
            NotificationChannel(
                CHANNEL_ID,
                "F8 capture test",
                NotificationManager.IMPORTANCE_LOW,
            ),
        )
    }

    private fun notification(text: String) =
        NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_menu_camera)
            .setContentTitle("RiftSense capture test")
            .setContentText(text)
            .setOngoing(true)
            .setContentIntent(
                PendingIntent.getActivity(
                    this,
                    0,
                    Intent(this, CaptureTestActivity::class.java),
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
                ),
            )
            .addAction(
                0,
                "Capture now",
                PendingIntent.getService(
                    this,
                    3,
                    Intent(this, CaptureTestService::class.java).setAction(ACTION_CAPTURE_NOW),
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
                ),
            )
            .build()

    private fun notify(text: String) {
        getSystemService(NotificationManager::class.java).notify(
            NOTIFICATION_ID,
            NotificationCompat.Builder(this, CHANNEL_ID)
                .setSmallIcon(android.R.drawable.ic_menu_camera)
                .setContentTitle("RiftSense capture test")
                .setContentText(text)
                .setContentIntent(
                    PendingIntent.getActivity(
                        this,
                        0,
                        Intent(this, CaptureTestActivity::class.java),
                        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
                    ),
                )
                .setAutoCancel(true)
                .build(),
        )
    }

    companion object {
        const val ACTION_CAPTURE_NOW = "io.github.riftsense.f8.CAPTURE_NOW"
        const val EXTRA_RESULT_CODE = "result_code"
        const val EXTRA_RESULT_DATA = "result_data"
        private const val CHANNEL_ID = "f8-capture-test"
        private const val NOTIFICATION_ID = 8101
        private const val CAPTURE_DELAY_MILLIS = 120_000L
    }
}
