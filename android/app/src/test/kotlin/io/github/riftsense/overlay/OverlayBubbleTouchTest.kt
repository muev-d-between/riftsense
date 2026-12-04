package io.github.riftsense.overlay

import android.os.Looper
import android.os.SystemClock
import android.view.MotionEvent
import android.view.View
import androidx.activity.ComponentActivity
import androidx.compose.ui.platform.ComposeView
import androidx.lifecycle.setViewTreeLifecycleOwner
import androidx.lifecycle.setViewTreeViewModelStoreOwner
import androidx.savedstate.setViewTreeSavedStateRegistryOwner
import io.github.riftsense.core.designsystem.theme.RiftTheme
import io.github.riftsense.feature.overlay.OverlayBubble
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w360dp-h800dp-mdpi")
class OverlayBubbleTouchTest {

    @Test
    fun bubbleLeavesTouchesForTheServiceListener() {
        val activity = Robolectric.buildActivity(ComponentActivity::class.java).setup().get()
        var lastAction = -1

        val bubble = ComposeView(activity).apply {
            setViewTreeLifecycleOwner(activity)
            setViewTreeSavedStateRegistryOwner(activity)
            setViewTreeViewModelStoreOwner(activity)
            setContent {
                RiftTheme {
                    OverlayBubble()
                }
            }
            setOnTouchListener { _, event ->
                lastAction = event.actionMasked
                true
            }
        }
        activity.setContentView(bubble)

        val size = 196
        bubble.measure(
            View.MeasureSpec.makeMeasureSpec(size, View.MeasureSpec.EXACTLY),
            View.MeasureSpec.makeMeasureSpec(size, View.MeasureSpec.EXACTLY),
        )
        bubble.layout(0, 0, size, size)
        Shadows.shadowOf(Looper.getMainLooper()).idle()

        val now = SystemClock.uptimeMillis()
        val center = size / 2f
        bubble.dispatchTouchEvent(
            MotionEvent.obtain(now, now, MotionEvent.ACTION_DOWN, center, center, 0),
        )
        bubble.dispatchTouchEvent(
            MotionEvent.obtain(now, now + 20, MotionEvent.ACTION_UP, center, center, 0),
        )

        assertEquals(MotionEvent.ACTION_UP, lastAction)
    }
}
