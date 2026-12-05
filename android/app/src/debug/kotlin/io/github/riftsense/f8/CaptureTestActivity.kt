package io.github.riftsense.f8

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.graphics.BitmapFactory
import android.media.projection.MediaProjectionManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import io.github.riftsense.core.data.RiftData
import io.github.riftsense.core.designsystem.component.RiftButton
import io.github.riftsense.core.designsystem.component.RiftCard
import io.github.riftsense.core.designsystem.component.RiftSectionHeader
import io.github.riftsense.core.designsystem.theme.RiftTheme
import io.github.riftsense.core.model.ChampionCatalog
import io.github.riftsense.feature.overlay.LiveScanAnalyzer
import io.github.riftsense.feature.overlay.parseLiveScan
import kotlinx.coroutines.runBlocking
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

class CaptureTestActivity : ComponentActivity() {
    private var status by mutableStateOf("Ready")
    private var result by mutableStateOf<String?>(null)
    private var frame by mutableStateOf<androidx.compose.ui.graphics.ImageBitmap?>(null)

    private val projectionLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult(),
    ) { result ->
        val data = result.data
        if (result.resultCode != Activity.RESULT_OK || data == null) {
            status = "Capture permission was not granted."
            return@registerForActivityResult
        }
        status = "Capturing when you tap Capture now in the notification (two-minute fallback)."
        ContextCompat.startForegroundService(
            this,
            Intent(this, CaptureTestService::class.java)
                .putExtra(CaptureTestService.EXTRA_RESULT_CODE, result.resultCode)
                .putExtra(CaptureTestService.EXTRA_RESULT_DATA, data),
        )
    }

    private val notificationPermission = registerForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) {}

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (Build.VERSION.SDK_INT >= 33) {
            notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
        setContent {
            RiftTheme {
                CaptureTestScreen(
                    status = status,
                    result = result,
                    frame = frame,
                    onStart = { startCapture() },
                    onRefresh = { refreshResult() },
                    onAnalyze = { analyzeSavedFrame() },
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()
        refreshResult()
    }

    private fun startCapture() {
        val manager = getSystemService(MediaProjectionManager::class.java)
        projectionLauncher.launch(manager.createScreenCaptureIntent())
    }

    private fun analyzeSavedFrame() {
        val frameFile = File(filesDir, "f8-spike/frame.png")
        if (!frameFile.isFile) {
            status = "Capture a frame first."
            return
        }
        status = "Analyzing the saved frame…"
        Thread {
            runCatching {
                val bitmap = BitmapFactory.decodeFile(frameFile.absolutePath)
                    ?: error("Could not decode the saved frame")
                val analysis = runBlocking { LiveScanAnalyzer.analyze(bitmap) }
                val catalog = runBlocking { ChampionCatalog(RiftData.repository().load()) }
                val parsed = parseLiveScan(
                    lines = analysis.lines,
                    champions = catalog.champions,
                    contentWidth = analysis.contentWidth,
                )
                bitmap.recycle()
                val payload = JSONObject()
                    .put("width", analysis.contentWidth)
                    .put("height", analysis.contentHeight)
                    .put("meanLuminance", analysis.meanLuminance)
                    .put("contentWidth", analysis.contentWidth)
                    .put("contentHeight", analysis.contentHeight)
                    .put("scale", analysis.scale)
                    .put("ocrMillis", analysis.ocrMillis)
                    .put("text", analysis.text)
                    .put("allies", JSONArray(parsed.allies.filterNotNull()))
                    .put("enemies", JSONArray(parsed.enemies.filterNotNull()))
                File(filesDir, "f8-spike/result.json").writeText(payload.toString(2))
            }.onFailure {
                status = "Analysis failed: ${it.message}"
            }
            runOnUiThread { refreshResult() }
        }.start()
    }

    private fun refreshResult() {
        val dir = File(filesDir, "f8-spike")
        val frameFile = File(dir, "frame.png")
        val resultFile = File(dir, "result.json")
        val errorFile = File(dir, "error.txt")
        frame = if (frameFile.isFile) {
            BitmapFactory.decodeFile(frameFile.absolutePath)?.asImageBitmap()
        } else {
            null
        }
        result = when {
            resultFile.isFile -> resultFile.readText()
            errorFile.isFile -> errorFile.readText()
            else -> null
        }
        if (result != null) status = "Capture result loaded."
    }
}

@Composable
private fun CaptureTestScreen(
    status: String,
    result: String?,
    frame: androidx.compose.ui.graphics.ImageBitmap?,
    onStart: () -> Unit,
    onRefresh: () -> Unit,
    onAnalyze: () -> Unit,
) {
    val context = LocalContext.current
    Column(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            text = "F8 Capture Test",
            style = MaterialTheme.typography.headlineSmall,
        )
        Text(
            text = "Start capture, switch to Wild Rift champion select, then tap Capture now in the notification. The auto-capture fallback waits two minutes. The result stays on this device.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        RiftCard {
            RiftSectionHeader(title = "Status", supportingText = status)
            RiftButton(
                text = "Start capture",
                onClick = onStart,
                modifier = Modifier.fillMaxWidth(),
            )
            RiftButton(
                text = "Refresh result",
                onClick = onRefresh,
                modifier = Modifier.fillMaxWidth(),
            )
            RiftButton(
                text = "Analyze saved frame",
                onClick = onAnalyze,
                modifier = Modifier.fillMaxWidth(),
            )
            Text(
                text = "Files: ${context.filesDir.absolutePath}/f8-spike",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        if (frame != null) {
            Image(
                bitmap = frame,
                contentDescription = "Captured frame",
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .fillMaxWidth()
                    .size(320.dp),
            )
        }
        if (result != null) {
            RiftCard {
                RiftSectionHeader(title = "Result")
                Text(
                    text = result,
                    style = MaterialTheme.typography.bodySmall,
                )
            }
        }
    }
}
