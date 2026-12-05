package io.github.riftsense.feature.overlay

import android.annotation.SuppressLint

import android.graphics.Bitmap
import android.graphics.Rect
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

data class ScanAnalysis(
    val lines: List<ScanLine>,
    val contentWidth: Int,
    val contentHeight: Int,
    val scale: Float,
    val meanLuminance: Double,
    val ocrMillis: Long,
) {
    val text: String get() = lines.joinToString("\n") { it.text }
}

object LiveScanAnalyzer {
    private const val DARK_THRESHOLD = 12
    private const val MIN_CONTENT_WIDTH = 1200

    @SuppressLint("UseKtx")
    suspend fun analyze(bitmap: Bitmap): ScanAnalysis {
        val bounds = contentBounds(bitmap)
        val cropped = Bitmap.createBitmap(
            bitmap,
            bounds.left,
            bounds.top,
            bounds.width(),
            bounds.height(),
        )
        val scale = (MIN_CONTENT_WIDTH.toFloat() / cropped.width).coerceIn(1f, 3f)
        val scaled = Bitmap.createScaledBitmap(
            cropped,
            (cropped.width * scale).toInt().coerceAtLeast(1),
            (cropped.height * scale).toInt().coerceAtLeast(1),
            true,
        )
        if (cropped !== scaled) cropped.recycle()
        val recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
        val started = System.currentTimeMillis()
        val text = try {
            val result = suspendCancellableCoroutine { continuation ->
                recognizer.process(InputImage.fromBitmap(scaled, 0))
                    .addOnSuccessListener { continuation.resume(it) }
                    .addOnFailureListener { continuation.resumeWithException(it) }
            }
            result
        } finally {
            recognizer.close()
            scaled.recycle()
        }
        val lines = text.textBlocks
            .flatMap { it.lines }
            .mapNotNull { line ->
                val box = line.boundingBox ?: return@mapNotNull null
                ScanLine(
                    text = line.text,
                    left = box.left,
                    top = box.top,
                    right = box.right,
                    bottom = box.bottom,
                )
            }
        return ScanAnalysis(
            lines = lines,
            contentWidth = (bounds.width() * scale).toInt(),
            contentHeight = (bounds.height() * scale).toInt(),
            scale = scale,
            meanLuminance = meanLuminance(bitmap),
            ocrMillis = System.currentTimeMillis() - started,
        )
    }

    @SuppressLint("UseKtx")
    fun meanLuminance(bitmap: Bitmap): Double {
        val sample = Bitmap.createScaledBitmap(bitmap, 64, 64, true)
        var total = 0.0
        var count = 0
        for (y in 0 until sample.height step 2) {
            for (x in 0 until sample.width step 2) {
                val color = sample.getPixel(x, y)
                total += ((color shr 16 and 0xFF) + (color shr 8 and 0xFF) + (color and 0xFF)) / 3.0
                count++
            }
        }
        sample.recycle()
        return if (count == 0) 0.0 else total / count
    }

    @SuppressLint("UseKtx")
    fun contentBounds(bitmap: Bitmap): Rect {
        val step = 4
        var left = bitmap.width
        var top = bitmap.height
        var right = 0
        var bottom = 0
        for (y in 0 until bitmap.height step step) {
            for (x in 0 until bitmap.width step step) {
                val color = bitmap.getPixel(x, y)
                val luminance = (
                    (color shr 16 and 0xFF) +
                        (color shr 8 and 0xFF) +
                        (color and 0xFF)
                    ) / 3
                if (luminance > DARK_THRESHOLD) {
                    if (x < left) left = x
                    if (y < top) top = y
                    if (x > right) right = x
                    if (y > bottom) bottom = y
                }
            }
        }
        if (right <= left || bottom <= top) {
            return Rect(0, 0, bitmap.width, bitmap.height)
        }
        val margin = 8
        return Rect(
            (left - margin).coerceAtLeast(0),
            (top - margin).coerceAtLeast(0),
            (right + margin).coerceAtMost(bitmap.width),
            (bottom + margin).coerceAtMost(bitmap.height),
        )
    }
}
