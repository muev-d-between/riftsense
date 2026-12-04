package io.github.riftsense.tools.fakegame

import android.app.Activity
import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.os.Bundle
import android.view.Choreographer
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import kotlin.math.cos
import kotlin.math.sin

class FakeGameActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        window.decorView.systemUiVisibility = (
            View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY or
                View.SYSTEM_UI_FLAG_FULLSCREEN or
                View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or
                View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN or
                View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION or
                View.SYSTEM_UI_FLAG_LAYOUT_STABLE
            )
        setContentView(FakeGameView(this))
    }
}

private class FakeGameView(context: Context) : View(context), Choreographer.FrameCallback {
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
        textSize = 34f
    }
    private val dimPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.argb(180, 255, 255, 255)
        textSize = 24f
    }
    private val accentPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.rgb(46, 196, 182)
        style = Paint.Style.FILL
    }
    private var started = 0L
    private var lastFrame = 0L
    private var frames = 0
    private var fps = 0f
    private val touches = IntArray(4)

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        started = System.nanoTime()
        Choreographer.getInstance().postFrameCallback(this)
    }

    override fun onDetachedFromWindow() {
        Choreographer.getInstance().removeFrameCallback(this)
        super.onDetachedFromWindow()
    }

    override fun doFrame(frameTimeNanos: Long) {
        if (lastFrame != 0L) {
            frames++
            val elapsed = frameTimeNanos - lastFrame
            if (elapsed >= 500_000_000L) {
                fps = frames * 1_000_000_000f / elapsed
                frames = 0
                lastFrame = frameTimeNanos
            }
        } else {
            lastFrame = frameTimeNanos
        }
        invalidate()
        Choreographer.getInstance().postFrameCallback(this)
    }

    override fun onDraw(canvas: Canvas) {
        canvas.drawColor(Color.BLACK)
        val seconds = (System.nanoTime() - started) / 1_000_000_000.0
        val radius = minOf(width, height) * 0.08f
        val cx = width / 2f + cos(seconds * 1.8).toFloat() * width * 0.25f
        val cy = height / 2f + sin(seconds * 1.3).toFloat() * height * 0.25f
        canvas.drawCircle(cx, cy, radius, accentPaint)
        canvas.drawCircle(
            width / 2f + cos(seconds * 2.6).toFloat() * width * 0.18f,
            height / 2f + sin(seconds * 2.1).toFloat() * height * 0.18f,
            radius * 0.55f,
            paint,
        )
        canvas.drawText("FAKE GAME / OVERLAY TEST", 28f, height * 0.12f, paint)
        canvas.drawText("FPS: ${"%.1f".format(fps)}", 28f, height * 0.12f + 40f, dimPaint)
        drawTouch(canvas, touches[0], 24f, 24f, "TL")
        drawTouch(canvas, touches[1], width - 160f, 24f, "TR")
        drawTouch(canvas, touches[2], 24f, height - 54f, "BL")
        drawTouch(canvas, touches[3], width - 160f, height - 54f, "BR")
    }

    private fun drawTouch(canvas: Canvas, count: Int, x: Float, y: Float, label: String) {
        canvas.drawText("$label $count", x, y, dimPaint)
    }

    override fun performClick(): Boolean {
        super.performClick()
        return true
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (event.actionMasked == MotionEvent.ACTION_UP) {
            performClick()
        }
        if (event.actionMasked == MotionEvent.ACTION_DOWN) {
            val index = when {
                event.x < width / 2f && event.y < height / 2f -> 0
                event.x >= width / 2f && event.y < height / 2f -> 1
                event.x < width / 2f -> 2
                else -> 3
            }
            touches[index]++
            invalidate()
        }
        return true
    }
}
