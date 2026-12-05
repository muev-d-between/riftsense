package io.github.riftsense.feature.overlay

import android.app.Activity
import android.media.projection.MediaProjectionManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat

class LiveScanPermissionActivity : ComponentActivity() {
    private val launcher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult(),
    ) { result ->
        val data = result.data
        if (result.resultCode == Activity.RESULT_OK && data != null) {
            ContextCompat.startForegroundService(
                this,
                android.content.Intent(this, LiveScanService::class.java)
                    .setAction(LiveScanService.ACTION_START)
                    .putExtra(LiveScanService.EXTRA_RESULT_CODE, result.resultCode)
                    .putExtra(LiveScanService.EXTRA_RESULT_DATA, data),
            )
        }
        finish()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val manager = getSystemService(MediaProjectionManager::class.java)
        launcher.launch(manager.createScreenCaptureIntent())
    }
}
