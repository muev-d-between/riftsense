package io.github.riftsense.feature.overlay

import android.annotation.SuppressLint

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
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
import android.os.PowerManager
import android.util.DisplayMetrics
import android.view.WindowManager
import androidx.core.app.NotificationCompat
import androidx.core.app.ServiceCompat
import io.github.riftsense.core.data.RiftData
import io.github.riftsense.core.model.ChampionCatalog
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

class LiveScanService : Service() {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private var scanJob: Job? = null
    private var projection: MediaProjection? = null
    private var virtualDisplay: VirtualDisplay? = null
    private var reader: ImageReader? = null

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_STOP -> {
                stopScan()
                ServiceCompat.stopForeground(this, ServiceCompat.STOP_FOREGROUND_REMOVE)
                stopSelf()
                return START_NOT_STICKY
            }

            ACTION_START -> {
                val resultCode = intent.getIntExtra(EXTRA_RESULT_CODE, 0)
                val data = intent.getParcelableExtra<Intent>(EXTRA_RESULT_DATA)
                if (data == null) {
                    stopSelf()
                    return START_NOT_STICKY
                }
                createChannel()
                ServiceCompat.startForeground(
                    this,
                    NOTIFICATION_ID,
                    notification("Live scan is starting…"),
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                        ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PROJECTION
                    } else {
                        0
                    },
                )
                startScan(resultCode, data)
            }
        }
        return START_NOT_STICKY
    }

    override fun onDestroy() {
        stopScan()
        scope.cancel()
        super.onDestroy()
    }

    private fun startScan(resultCode: Int, data: Intent) {
        stopScan()
        LiveScanController.running.value = true
        scanJob = scope.launch {
            runCatching { scanFrames(resultCode, data) }
                .onFailure {
                    notify("Live scan stopped: ${it.message ?: it::class.java.simpleName}")
                }
            LiveScanController.stopState()
            ServiceCompat.stopForeground(this@LiveScanService, ServiceCompat.STOP_FOREGROUND_DETACH)
            stopSelf()
        }
    }

    private fun stopScan() {
        LiveScanController.stopState()
        scanJob?.cancel()
        scanJob = null
        runCatching { virtualDisplay?.release() }
        virtualDisplay = null
        runCatching { reader?.close() }
        reader = null
        runCatching { projection?.stop() }
        projection = null
    }

    private suspend fun scanFrames(resultCode: Int, data: Intent) = withContext(Dispatchers.Default) {
        val manager = getSystemService(MediaProjectionManager::class.java)
        val mediaProjection = manager.getMediaProjection(resultCode, data)
            ?: error("MediaProjection was not created")
        projection = mediaProjection
        val metrics = currentMetrics()
        val width = metrics.widthPixels
        val height = metrics.heightPixels
        val imageReader = ImageReader.newInstance(width, height, PixelFormat.RGBA_8888, 2)
        reader = imageReader
        mediaProjection.registerCallback(
            object : MediaProjection.Callback() {
                override fun onStop() {
                    LiveScanController.stopState()
                    imageReader.close()
                }
            },
            null,
        )
        val display = mediaProjection.createVirtualDisplay(
            "RiftSenseLiveScan",
            width,
            height,
            metrics.densityDpi,
            DisplayManager.VIRTUAL_DISPLAY_FLAG_AUTO_MIRROR,
            imageReader.surface,
            null,
            null,
        ) ?: error("Virtual display was not created")
        virtualDisplay = display
        val catalog = ChampionCatalog(RiftData.repository().load())
        val power = getSystemService(PowerManager::class.java)
        try {
            while (isActive && LiveScanController.running.value) {
                if (!power.isInteractive || LiveScanController.panelOpen) {
                    delay(500)
                    continue
                }
                val image = withTimeoutOrNull(2_000) {
                    var next: android.media.Image? = null
                    while (next == null) {
                        next = imageReader.acquireLatestImage()
                        if (next == null) delay(100)
                    }
                    next
                }
                if (image == null) {
                    delay(500)
                    continue
                }
                val frame = image.toBitmap()
                image.close()
                val analysis = LiveScanAnalyzer.analyze(frame)
                frame.recycle()
                val accepted = LiveScanGate.isChampionSelect(analysis.text)
                if (accepted) {
                    val result = parseLiveScan(
                        lines = analysis.lines,
                        champions = catalog.champions,
                        contentWidth = analysis.contentWidth,
                    )
                    if (!result.isEmpty) {
                        LiveScanController.updates.value = result
                    }
                    debugSnapshot(analysis, accepted, result)
                } else {
                    debugSnapshot(analysis, accepted, null)
                }
                delay(900)
            }
        } finally {
            display.release()
            imageReader.close()
            mediaProjection.stop()
        }
    }

    private fun debugSnapshot(
        analysis: ScanAnalysis,
        accepted: Boolean,
        result: LiveScanResult?,
    ) {
        if (applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE == 0) return
        val payload = JSONObject()
            .put("accepted", accepted)
            .put("text", analysis.text)
            .put("ocrMillis", analysis.ocrMillis)
            .put("contentWidth", analysis.contentWidth)
            .put("allies", JSONArray(result?.allies?.filterNotNull().orEmpty()))
            .put("enemies", JSONArray(result?.enemies?.filterNotNull().orEmpty()))
        val directory = File(filesDir, "live-scan-debug").apply { mkdirs() }
        File(directory, "last-scan.json").writeText(payload.toString(2))
    }

    private fun currentMetrics(): DisplayMetrics =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            val bounds = getSystemService(WindowManager::class.java).currentWindowMetrics.bounds
            DisplayMetrics().apply {
                widthPixels = bounds.width()
                heightPixels = bounds.height()
                densityDpi = resources.displayMetrics.densityDpi
            }
        } else {
            resources.displayMetrics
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

    private fun createChannel() {
        getSystemService(NotificationManager::class.java).createNotificationChannel(
            NotificationChannel(
                CHANNEL_ID,
                "Live draft scan",
                NotificationManager.IMPORTANCE_LOW,
            ),
        )
    }

    private fun notification(text: String): android.app.Notification {
        val launch = packageManager.getLaunchIntentForPackage(packageName)
        val content = launch?.let {
            PendingIntent.getActivity(
                this,
                0,
                it,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
            )
        }
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_menu_camera)
            .setContentTitle("RiftSense live scan")
            .setContentText(text)
            .setOngoing(true)
            .setContentIntent(content)
            .addAction(
                0,
                "Stop",
                PendingIntent.getService(
                    this,
                    1,
                    Intent(this, LiveScanService::class.java).setAction(ACTION_STOP),
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
                ),
            )
            .build()
    }

    private fun notify(text: String) {
        getSystemService(NotificationManager::class.java).notify(
            NOTIFICATION_ID,
            NotificationCompat.Builder(this, CHANNEL_ID)
                .setSmallIcon(android.R.drawable.ic_menu_camera)
                .setContentTitle("RiftSense live scan")
                .setContentText(text)
                .setAutoCancel(true)
                .build(),
        )
    }

    companion object {
        const val ACTION_START = "io.github.riftsense.overlay.LIVE_SCAN_START"
        const val ACTION_STOP = "io.github.riftsense.overlay.LIVE_SCAN_STOP"
        const val EXTRA_RESULT_CODE = "live_scan_result_code"
        const val EXTRA_RESULT_DATA = "live_scan_result_data"
        private const val CHANNEL_ID = "riftsense-live-scan"
        private const val NOTIFICATION_ID = 7302
    }
}
