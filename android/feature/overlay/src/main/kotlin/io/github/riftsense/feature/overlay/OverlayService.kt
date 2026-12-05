package io.github.riftsense.feature.overlay

import android.annotation.SuppressLint
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.content.pm.ServiceInfo
import android.content.res.Configuration
import android.graphics.PixelFormat
import android.os.Build
import android.os.IBinder
import android.provider.Settings
import android.view.Gravity
import android.view.HapticFeedbackConstants
import android.view.MotionEvent
import android.view.ViewConfiguration
import android.view.WindowManager
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.ComposeView
import androidx.core.app.NotificationCompat
import androidx.core.app.ServiceCompat
import androidx.core.content.edit
import androidx.lifecycle.setViewTreeLifecycleOwner
import androidx.lifecycle.setViewTreeViewModelStoreOwner
import androidx.savedstate.setViewTreeSavedStateRegistryOwner
import io.github.riftsense.core.data.AppSettings
import io.github.riftsense.core.data.RiftData
import io.github.riftsense.core.data.SettingsRepository
import io.github.riftsense.core.data.withAppLanguage
import io.github.riftsense.core.designsystem.theme.RiftTheme
import io.github.riftsense.core.engine.DraftBoard
import io.github.riftsense.core.engine.DraftTarget
import io.github.riftsense.core.model.ChampionCatalog
import io.github.riftsense.core.model.RiftSnapshot
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

class OverlayService : Service() {
    override fun attachBaseContext(newBase: Context) {
        val language = SettingsRepository(newBase).load().language
        super.attachBaseContext(newBase.withAppLanguage(language))
    }

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private lateinit var windowManager: WindowManager
    private var bubbleView: ComposeView? = null
    private var bubbleOwner: OverlayComposeOwner? = null
    private var bubbleParams: WindowManager.LayoutParams? = null
    private var closeView: ComposeView? = null
    private var closeOwner: OverlayComposeOwner? = null
    private var panelView: ComposeView? = null
    private var panelOwner: OverlayComposeOwner? = null
    private var panelParams: WindowManager.LayoutParams? = null
    private var snapshotState by mutableStateOf<RiftSnapshot?>(null)
    private var loadFailed by mutableStateOf(false)
    private var boardState by mutableStateOf(DraftBoard())
    private var appSettings = AppSettings()
    private lateinit var settingsRepository: SettingsRepository
    private val settingsListener = SharedPreferences.OnSharedPreferenceChangeListener { _, _ ->
        applySettings(settingsRepository.load())
    }
    private var catalog: ChampionCatalog? = null
    private var panelOpen = false
    private var closeActive by mutableStateOf(false)
    private var bubbleVisible = true
    private val manualTargets = mutableSetOf<DraftTarget>()
    private var touchDownX = 0f
    private var touchDownY = 0f
    private var touchLastX = 0f
    private var touchLastY = 0f
    private var touchDragging = false

    override fun onCreate() {
        super.onCreate()
        running = true
        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager
        settingsRepository = SettingsRepository(this)
        appSettings = settingsRepository.load()
        settingsRepository.registerListener(settingsListener)
        boardState = DraftBoard(
            myRole = appSettings.mainRole,
            championPool = appSettings.championPool,
        )
        createChannel()
        startForegroundCompat()
        loadData()
        showBubble()
        scope.launch {
            LiveScanController.updates.collect { update ->
                if (update != null) mergeLiveScan(update)
            }
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_STOP -> {
                stopSelf()
                return START_NOT_STICKY
            }

            ACTION_TOGGLE_BUBBLE -> toggleBubble()
            else -> {
                if (!Settings.canDrawOverlays(this)) {
                    stopSelf()
                    return START_NOT_STICKY
                }
                if (bubbleView == null) showBubble()
            }
        }
        return START_STICKY
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        closePanel()
        removeCloseTarget()
        val params = bubbleParams ?: return
        val bounds = screenBounds()
        val safe = OverlayGeometry.clampBubble(
            params.x,
            params.y,
            dp(appSettings.bubbleSizeDp),
            bounds.first,
            bounds.second,
            statusBarHeight(),
            navigationBarHeight(),
            dp(8),
        )
        params.x = safe.x
        params.y = safe.y
        bubbleView?.let { windowManager.updateViewLayout(it, params) }
        savePosition(safe.x, safe.y)
    }

    override fun onDestroy() {
        running = false
        LiveScanController.stop(this)
        if (::settingsRepository.isInitialized) {
            settingsRepository.unregisterListener(settingsListener)
        }
        closePanel()
        removeCloseTarget()
        removeBubble()
        scope.cancel()
        super.onDestroy()
    }

    private fun applySettings(updated: AppSettings) {
        appSettings = updated
        boardState = boardState.copy(
            myRole = updated.mainRole,
            championPool = updated.championPool,
        )
        val view = bubbleView ?: return
        val params = bubbleParams ?: return
        val size = dp(updated.bubbleSizeDp)
        if (params.width == size && params.height == size) {
            params.alpha = updated.bubbleOpacity
            windowManager.updateViewLayout(view, params)
            return
        }
        val bounds = screenBounds()
        val safe = OverlayGeometry.clampBubble(
            params.x,
            params.y,
            size,
            bounds.first,
            bounds.second,
            statusBarHeight(),
            navigationBarHeight(),
            dp(8),
        )
        params.width = size
        params.height = size
        params.x = safe.x
        params.y = safe.y
        params.alpha = updated.bubbleOpacity
        windowManager.updateViewLayout(view, params)
        savePosition(safe.x, safe.y)
    }

    private fun mergeLiveScan(update: LiveScanResult) {
        val merged = mergeLiveScan(boardState, update, manualTargets)
        if (merged != boardState) boardState = merged
    }

    private fun recordManualChanges(updated: DraftBoard) {
        boardState.allies.forEachIndexed { index, slot ->
            if (updated.allies.getOrNull(index)?.championId != slot.championId) {
                manualTargets += DraftTarget.Ally(index)
            }
        }
        boardState.enemies.forEachIndexed { index, slot ->
            if (updated.enemies.getOrNull(index)?.championId != slot.championId) {
                manualTargets += DraftTarget.Enemy(index)
            }
        }
    }

    private fun loadData() {
        scope.launch {
            runCatching { RiftData.repository().load() }
                .onSuccess {
                    snapshotState = it
                    catalog = ChampionCatalog(it)
                }
                .onFailure { loadFailed = true }
        }
    }

    @SuppressLint("ClickableViewAccessibility")
    private fun showBubble() {
        if (bubbleView != null) {
            bubbleVisible = true
            return
        }
        val owner = OverlayComposeOwner()
        val view = ComposeView(this).apply {
            attachOwner(owner)
            setContent {
                RiftTheme {
                    OverlayBubble()
                }
            }
            setOnTouchListener { _, event -> handleBubbleTouch(event) }
        }
        val bounds = screenBounds()
        val size = dp(appSettings.bubbleSizeDp)
        val params = WindowManager.LayoutParams(
            size,
            size,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
            PixelFormat.TRANSLUCENT,
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            val savedX = prefs().getInt(PREF_X, bounds.first - size)
            val savedY = prefs().getInt(PREF_Y, bounds.second / 3)
            val safe = OverlayGeometry.clampBubble(
                savedX,
                savedY,
                size,
                bounds.first,
                bounds.second,
                statusBarHeight(),
                navigationBarHeight(),
                dp(8),
            )
            x = safe.x
            y = safe.y
            alpha = appSettings.bubbleOpacity
        }
        windowManager.addView(view, params)
        bubbleView = view
        bubbleOwner = owner
        bubbleParams = params
        bubbleVisible = true
        owner.resume()
    }

    private fun handleBubbleTouch(event: MotionEvent): Boolean {
        val slop = ViewConfiguration.get(this).scaledTouchSlop
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                touchDownX = event.rawX
                touchDownY = event.rawY
                touchLastX = event.rawX
                touchLastY = event.rawY
                touchDragging = false
            }

            MotionEvent.ACTION_MOVE -> {
                val dx = event.rawX - touchLastX
                val dy = event.rawY - touchLastY
                touchLastX = event.rawX
                touchLastY = event.rawY
                if (!touchDragging) {
                    val totalX = event.rawX - touchDownX
                    val totalY = event.rawY - touchDownY
                    if (totalX * totalX + totalY * totalY > slop * slop) {
                        touchDragging = true
                        bubbleParams?.alpha = 1f
                        bubbleView?.let { windowManager.updateViewLayout(it, bubbleParams) }
                        showCloseTarget()
                        bubbleView?.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                    }
                }
                if (touchDragging) moveBubble(dx, dy)
            }

            MotionEvent.ACTION_UP -> {
                if (touchDragging) {
                    finishBubbleDrag()
                } else {
                    bubbleView?.performClick()
                    togglePanel()
                }
                touchDragging = false
            }

            MotionEvent.ACTION_CANCEL -> {
                if (touchDragging) finishBubbleDrag()
                touchDragging = false
            }
        }
        return true
    }

    private fun moveBubble(dx: Float, dy: Float) {
        val view = bubbleView ?: return
        val params = bubbleParams ?: return
        val bounds = screenBounds()
        val size = dp(appSettings.bubbleSizeDp)
        params.x = (params.x + dx.roundToInt()).coerceIn(
            0,
            (bounds.first - size - dp(8)).coerceAtLeast(0),
        )
        params.y = (params.y + dy.roundToInt()).coerceIn(
            statusBarHeight(),
            (bounds.second - navigationBarHeight() - size).coerceAtLeast(statusBarHeight()),
        )
        windowManager.updateViewLayout(view, params)
        closeActive = isOverCloseTarget(params, size, bounds)
    }

    private fun finishBubbleDrag() {
        val params = bubbleParams ?: return
        val bounds = screenBounds()
        val size = dp(appSettings.bubbleSizeDp)
        val overClose = closeActive
        removeCloseTarget()
        if (overClose) {
            stopSelf()
            return
        }
        val snapped = OverlayGeometry.snapBubble(params.x, params.y, size, bounds.first, dp(8))
        params.x = snapped.x
        params.y = snapped.y
        params.alpha = appSettings.bubbleOpacity
        bubbleView?.let {
            windowManager.updateViewLayout(it, params)
            it.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
        }
        savePosition(snapped.x, snapped.y)
    }

    private fun showCloseTarget() {
        if (closeView != null) return
        val owner = OverlayComposeOwner()
        val size = dp(80)
        val view = ComposeView(this).apply {
            attachOwner(owner)
            setContent {
                RiftTheme {
                    OverlayCloseTarget(active = closeActive)
                }
            }
        }
        val bounds = screenBounds()
        val params = WindowManager.LayoutParams(
            size,
            size,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE,
            PixelFormat.TRANSLUCENT,
        ).apply {
            gravity = Gravity.BOTTOM or Gravity.CENTER_HORIZONTAL
            y = navigationBarHeight() + dp(16)
        }
        windowManager.addView(view, params)
        closeView = view
        closeOwner = owner
        owner.resume()
    }

    private fun removeCloseTarget() {
        closeView?.let { runCatching { windowManager.removeView(it) } }
        closeOwner?.destroy()
        closeView = null
        closeOwner = null
        closeActive = false
    }

    private fun isOverCloseTarget(
        bubble: WindowManager.LayoutParams,
        bubbleSize: Int,
        bounds: Pair<Int, Int>,
    ): Boolean {
        val targetCenterX = bounds.first / 2
        val targetCenterY = bounds.second - navigationBarHeight() - dp(16) - dp(40)
        return OverlayGeometry.isOverCloseTarget(
            bubble.x + bubbleSize / 2,
            bubble.y + bubbleSize / 2,
            targetCenterX,
            targetCenterY,
            dp(56),
        )
    }

    private fun togglePanel() {
        if (panelOpen) closePanel() else showPanel()
    }

    @SuppressLint("ClickableViewAccessibility")
    private fun showPanel() {
        if (panelOpen) return
        val owner = OverlayComposeOwner()
        val bounds = screenBounds()
        val panelWidth = maxOf(
            dp(360),
            minOf((bounds.first * 0.45f).roundToInt(), dp(420)),
        ).coerceAtMost(bounds.first)
        val panelHeight = minOf((bounds.second * 0.9f).roundToInt(), dp(560))
        val view = ComposeView(this).apply {
            attachOwner(owner)
            setContent {
                RiftTheme {
                    OverlayPanel(
                        snapshot = snapshotState,
                        catalog = catalog,
                        board = boardState,
                        onBoardChange = { updated ->
                            recordManualChanges(updated)
                            boardState = updated
                        },
                        onClose = { closePanel() },
                        onNewGame = {
                            manualTargets.clear()
                            LiveScanController.updates.value = null
                            boardState = DraftBoard()
                        },
                        onFocusChange = { focusable -> setPanelFocusable(focusable) },
                        liveScanRunning = LiveScanController.running.collectAsState().value,
                        onLiveScanToggle = {
                            if (LiveScanController.running.value) {
                                LiveScanController.stop(this@OverlayService)
                            } else {
                                runCatching {
                                    startActivity(
                                        Intent(this@OverlayService, LiveScanPermissionActivity::class.java)
                                            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
                                    )
                                }
                            }
                        },
                    )
                }
            }
        }
        val bubble = bubbleParams
        val originX = bubble?.x ?: (bounds.first - panelWidth)
        val originY = bubble?.y ?: 0
        val position = OverlayGeometry.panelPosition(
            originX,
            originY,
            panelWidth,
            panelHeight,
            bounds.first,
            bounds.second,
        )
        val params = WindowManager.LayoutParams(
            panelWidth,
            panelHeight,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_WATCH_OUTSIDE_TOUCH,
            PixelFormat.TRANSLUCENT,
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = position.first
            y = position.second
        }
        view.setOnTouchListener { _, event ->
            if (event.action == MotionEvent.ACTION_OUTSIDE) {
                closePanel()
                true
            } else {
                false
            }
        }
        windowManager.addView(view, params)
        panelView = view
        panelOwner = owner
        panelParams = params
        panelOpen = true
        LiveScanController.panelOpen = true
        owner.resume()
    }

    private fun closePanel() {
        panelView?.let { runCatching { windowManager.removeView(it) } }
        panelOwner?.destroy()
        panelView = null
        panelOwner = null
        panelParams = null
        panelOpen = false
        LiveScanController.panelOpen = false
    }

    private fun setPanelFocusable(focusable: Boolean) {
        val view = panelView ?: return
        val params = panelParams ?: return
        params.flags = if (focusable) {
            params.flags and WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE.inv()
        } else {
            params.flags or WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
        }
        windowManager.updateViewLayout(view, params)
    }

    private fun toggleBubble() {
        if (bubbleVisible) {
            closePanel()
            removeBubble()
            bubbleVisible = false
        } else {
            showBubble()
        }
    }

    private fun removeBubble() {
        bubbleView?.let { runCatching { windowManager.removeView(it) } }
        bubbleOwner?.destroy()
        bubbleView = null
        bubbleOwner = null
        bubbleParams = null
    }

    private fun ComposeView.attachOwner(owner: OverlayComposeOwner) {
        setViewTreeLifecycleOwner(owner)
        setViewTreeSavedStateRegistryOwner(owner)
        setViewTreeViewModelStoreOwner(owner)
    }

    private fun screenBounds(): Pair<Int, Int> {
        val metrics = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            windowManager.currentWindowMetrics.bounds
        } else {
            val display = resources.displayMetrics
            android.graphics.Rect(0, 0, display.widthPixels, display.heightPixels)
        }
        return metrics.width() to metrics.height()
    }

    private fun statusBarHeight(): Int = systemDimension("status_bar_height", 24)

    private fun navigationBarHeight(): Int = systemDimension("navigation_bar_height", 48)

    @SuppressLint("DiscouragedApi")
    private fun systemDimension(name: String, fallbackDp: Int): Int {
        val id = resources.getIdentifier(name, "dimen", "android")
        return if (id > 0) resources.getDimensionPixelSize(id) else dp(fallbackDp)
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).roundToInt()

    private fun prefs() = getSharedPreferences(PREFS, MODE_PRIVATE)

    private fun savePosition(x: Int, y: Int) {
        prefs().edit {
            putInt(PREF_X, x)
            putInt(PREF_Y, y)
        }
    }

    private fun createChannel() {
        val manager = getSystemService(NotificationManager::class.java)
        manager.createNotificationChannel(
            NotificationChannel(
                CHANNEL_ID,
                getString(R.string.overlay_channel_name),
                NotificationManager.IMPORTANCE_LOW,
            ).apply {
                description = getString(R.string.overlay_channel_description)
            },
        )
    }

    private fun startForegroundCompat() {
        val type = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE
        } else {
            0
        }
        ServiceCompat.startForeground(this, NOTIFICATION_ID, buildNotification(), type)
    }

    private fun buildNotification(): Notification {
        val open = PendingIntent.getActivity(
            this,
            0,
            packageManager.getLaunchIntentForPackage(packageName),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )
        val stop = PendingIntent.getService(
            this,
            1,
            Intent(this, OverlayService::class.java).setAction(ACTION_STOP),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )
        val toggle = PendingIntent.getService(
            this,
            2,
            Intent(this, OverlayService::class.java).setAction(ACTION_TOGGLE_BUBBLE),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(io.github.riftsense.core.designsystem.R.drawable.ic_rift_bolt)
            .setContentTitle(getString(R.string.overlay_notification_title))
            .setContentText(getString(R.string.overlay_notification_text))
            .setOngoing(true)
            .setContentIntent(open)
            .addAction(0, getString(R.string.overlay_hide_bubble), toggle)
            .addAction(0, getString(R.string.overlay_stop), stop)
            .build()
    }

    companion object {
        const val ACTION_START = "io.github.riftsense.overlay.START"
        const val ACTION_STOP = "io.github.riftsense.overlay.STOP"
        const val ACTION_TOGGLE_BUBBLE = "io.github.riftsense.overlay.TOGGLE_BUBBLE"
        private const val CHANNEL_ID = "riftsense_overlay"
        private const val NOTIFICATION_ID = 7301
        private const val PREFS = "riftsense_overlay"
        private const val PREF_X = "bubble_x"
        private const val PREF_Y = "bubble_y"

        @Volatile
        var running: Boolean = false
            private set
    }
}
