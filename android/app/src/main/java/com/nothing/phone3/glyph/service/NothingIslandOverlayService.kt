package com.nothing.phone3.glyph.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.ServiceInfo
import android.graphics.PixelFormat
import android.hardware.camera2.CameraManager
import android.media.AudioManager
import android.media.AudioRecordingConfiguration
import android.os.BatteryManager
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.os.SystemClock
import android.view.Gravity
import android.view.MotionEvent
import android.view.ViewTreeObserver
import android.view.WindowInsets
import android.view.WindowManager
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AirplanemodeActive
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.BatteryAlert
import androidx.compose.material.icons.filled.BluetoothConnected
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CallEnd
import androidx.compose.material.icons.filled.ChatBubble
import androidx.compose.material.icons.filled.DoNotDisturbOn
import androidx.compose.material.icons.filled.FlashlightOn
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Navigation
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.OndemandVideo
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.RoundaboutLeft
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.filled.SportsSoccer
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Straight
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.TurnLeft
import androidx.compose.material.icons.filled.TurnRight
import androidx.compose.material.icons.filled.UTurnLeft
import androidx.compose.material.icons.filled.VolumeOff
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LifecycleRegistry
import androidx.lifecycle.setViewTreeLifecycleOwner
import androidx.savedstate.SavedStateRegistry
import androidx.savedstate.SavedStateRegistryController
import androidx.savedstate.SavedStateRegistryOwner
import androidx.savedstate.setViewTreeSavedStateRegistryOwner
import com.nothing.phone3.glyph.model.IslandActivityType
import com.nothing.phone3.glyph.model.IslandState
import com.nothing.phone3.glyph.model.NavTurnDirection
import com.nothing.phone3.glyph.model.SecondaryActivity
import com.nothing.phone3.glyph.ui.theme.NothingColors
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlin.math.abs

class NothingIslandOverlayService : Service(), LifecycleOwner, SavedStateRegistryOwner {

    companion object {
        @Volatile
        var isRunning: Boolean = false
            private set
    }

    private lateinit var windowManager: WindowManager
    private var overlayView: ComposeView? = null
    private var overlayParams: WindowManager.LayoutParams? = null
    private var targetCutoutCenterYPx: Int = 0
    private var statusBarHeightPx: Int = 0
    private var hasAutoCalibratedScreenY: Boolean = false
    private var isViewLaidOut: Boolean = false
    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val mainHandler = Handler(Looper.getMainLooper())

    private var cameraManager: CameraManager? = null
    private var audioManager: AudioManager? = null
    private var isSystemReceiverRegistered = false
    private var hasSeenInitialTorch = false
    private var lastTorchState = false
    private var activeCameraIds = mutableSetOf<String>()
    private var hasSeenInitialRinger = false

    private val lifecycleRegistry = LifecycleRegistry(this)
    private val savedStateRegistryController = SavedStateRegistryController.create(this)

    override val lifecycle: Lifecycle get() = lifecycleRegistry
    override val savedStateRegistry: SavedStateRegistry get() = savedStateRegistryController.savedStateRegistry

    private val systemStateReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            if (intent == null) return
            when (intent.action) {
                Intent.ACTION_POWER_CONNECTED -> {
                    val pct = readBatteryPercent()
                    IslandNotificationListener.pushSystemAlert(
                        badge = "CHARGE",
                        title = "Cargando batería",
                        subtitle = if (pct >= 0) "$pct% · Carga conectada" else "Carga conectada",
                        batteryLevel = pct
                    )
                }
                Intent.ACTION_BATTERY_LOW -> {
                    val pct = readBatteryPercent()
                    IslandNotificationListener.pushSystemAlert(
                        badge = "LOW",
                        title = "Batería baja",
                        subtitle = if (pct >= 0) "Te queda $pct%" else "Conecta el cargador",
                        batteryLevel = pct
                    )
                }
                AudioManager.RINGER_MODE_CHANGED_ACTION -> {
                    if (!hasSeenInitialRinger) {
                        hasSeenInitialRinger = true
                        return
                    }
                    when (intent.getIntExtra(AudioManager.EXTRA_RINGER_MODE, AudioManager.RINGER_MODE_NORMAL)) {
                        AudioManager.RINGER_MODE_SILENT -> IslandNotificationListener.pushSystemAlert(
                            badge = "SILENT",
                            title = "Modo silencio",
                            subtitle = "Sonidos silenciados"
                        )
                        AudioManager.RINGER_MODE_VIBRATE -> IslandNotificationListener.pushSystemAlert(
                            badge = "VIBRATE",
                            title = "Solo vibración",
                            subtitle = "Notificaciones con vibración"
                        )
                        AudioManager.RINGER_MODE_NORMAL -> IslandNotificationListener.pushSystemAlert(
                            badge = "RING",
                            title = "Sonido activo",
                            subtitle = "Tono y alertas activas"
                        )
                    }
                }
                Intent.ACTION_AIRPLANE_MODE_CHANGED -> {
                    val on = intent.getBooleanExtra("state", false)
                    IslandNotificationListener.pushSystemAlert(
                        badge = "AIRPLANE",
                        title = if (on) "Modo avión activado" else "Modo avión desactivado",
                        subtitle = if (on) "Conexiones pausadas" else "Red restaurada"
                    )
                }
                NotificationManager.ACTION_INTERRUPTION_FILTER_CHANGED -> {
                    val nm = getSystemService(NotificationManager::class.java)
                    val filter = nm.currentInterruptionFilter
                    val isDnd = filter != NotificationManager.INTERRUPTION_FILTER_ALL
                    IslandNotificationListener.pushSystemAlert(
                        badge = "DND",
                        title = if (isDnd) "Modo Concentración" else "Concentración apagado",
                        subtitle = if (isDnd) "No molestar activo" else "Alertas normales"
                    )
                }
                "android.bluetooth.device.action.BATTERY_LEVEL_CHANGED" -> {
                    val level = intent.getIntExtra("android.bluetooth.device.extra.BATTERY_LEVEL", -1)
                    if (level in 0..100) {
                        IslandNotificationListener.pushSystemAlert(
                            badge = "BT",
                            title = "Audífonos conectados",
                            subtitle = "Batería al $level%",
                            type = IslandActivityType.CONNECTIVITY,
                            batteryLevel = level
                        )
                    }
                }
            }
        }
    }

    private val torchCallback = object : CameraManager.TorchCallback() {
        override fun onTorchModeChanged(cameraId: String, enabled: Boolean) {
            if (!hasSeenInitialTorch) {
                hasSeenInitialTorch = true
                lastTorchState = enabled
                return
            }
            if (enabled != lastTorchState) {
                lastTorchState = enabled
                IslandNotificationListener.pushSystemAlert(
                    badge = "TORCH",
                    title = if (enabled) "Linterna encendida" else "Linterna apagada",
                    subtitle = if (enabled) "Toca o desliza para ocultar" else "Flash desactivado"
                )
            }
        }
    }

    private val cameraAvailabilityCallback = object : CameraManager.AvailabilityCallback() {
        override fun onCameraUnavailable(cameraId: String) {
            activeCameraIds.add(cameraId)
            IslandNotificationListener.setPrivacyState(camActive = activeCameraIds.isNotEmpty())
        }

        override fun onCameraAvailable(cameraId: String) {
            activeCameraIds.remove(cameraId)
            IslandNotificationListener.setPrivacyState(camActive = activeCameraIds.isNotEmpty())
        }
    }

    private val recordingCallback = object : AudioManager.AudioRecordingCallback() {
        override fun onRecordingConfigChanged(configs: MutableList<AudioRecordingConfiguration>?) {
            IslandNotificationListener.setPrivacyState(micActive = !configs.isNullOrEmpty())
        }
    }

    override fun onCreate() {
        super.onCreate()
        isRunning = true
        IslandNotificationListener.initSettings(this)
        savedStateRegistryController.performRestore(null)
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_CREATE)
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_START)
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_RESUME)

        startForegroundNotification()
        registerLocalMonitors()
        attachOverlay()
        observePositionUpdates()
    }

    private fun readBatteryPercent(): Int {
        val bm = getSystemService(BatteryManager::class.java)
        return try {
            bm.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY)
        } catch (_: Exception) {
            -1
        }
    }

    private fun registerLocalMonitors() {
        try {
            val filter = IntentFilter().apply {
                addAction(Intent.ACTION_POWER_CONNECTED)
                addAction(Intent.ACTION_BATTERY_LOW)
                addAction(AudioManager.RINGER_MODE_CHANGED_ACTION)
                addAction(Intent.ACTION_AIRPLANE_MODE_CHANGED)
                addAction(NotificationManager.ACTION_INTERRUPTION_FILTER_CHANGED)
                addAction("android.bluetooth.device.action.BATTERY_LEVEL_CHANGED")
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                registerReceiver(systemStateReceiver, filter, RECEIVER_NOT_EXPORTED)
            } else {
                @Suppress("DEPRECATION")
                registerReceiver(systemStateReceiver, filter)
            }
            isSystemReceiverRegistered = true
        } catch (_: Exception) {
            // Ignorar si algún filtro no es permitido por ROM
        }

        try {
            cameraManager = getSystemService(CameraManager::class.java)
            cameraManager?.registerTorchCallback(torchCallback, mainHandler)
            cameraManager?.registerAvailabilityCallback(cameraAvailabilityCallback, mainHandler)
        } catch (_: Exception) {
            // Ignorar si el dispositivo no permite observar cámara
        }

        try {
            audioManager = getSystemService(AudioManager::class.java)
            audioManager?.registerAudioRecordingCallback(recordingCallback, mainHandler)
        } catch (_: Exception) {
            // Ignorar
        }
    }

    private fun unregisterLocalMonitors() {
        if (isSystemReceiverRegistered) {
            try {
                unregisterReceiver(systemStateReceiver)
            } catch (_: Exception) {
                // Ignorar
            }
            isSystemReceiverRegistered = false
        }
        try {
            cameraManager?.unregisterTorchCallback(torchCallback)
            cameraManager?.unregisterAvailabilityCallback(cameraAvailabilityCallback)
        } catch (_: Exception) {
            // Ignorar
        }
        try {
            audioManager?.unregisterAudioRecordingCallback(recordingCallback)
        } catch (_: Exception) {
            // Ignorar
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (isViewLaidOut) {
            val s = IslandNotificationListener.islandState.value.settings
            updateOverlayPosition(s.verticalOffsetDp, s.horizontalOffsetDp, s.compactHeightDp, s.touchSafeMode)
        }
        return START_STICKY
    }

    private fun startForegroundNotification() {
        val channelId = "nothing_notch_overlay"
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                "Nothing Notch",
                NotificationManager.IMPORTANCE_MIN
            )
            getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
        }
        val notification = Notification.Builder(this, channelId)
            .setContentTitle("Nothing Notch activo")
            .setContentText("Spotify, YouTube, Maps, Waze, alertas y multitarea")
            .setSmallIcon(android.R.drawable.ic_media_play)
            .build()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            startForeground(101, notification, ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE)
        } else {
            startForeground(101, notification)
        }
    }

    private fun computeDesiredScreenTopPx(
        verticalOffsetDp: Int,
        compactHeightDp: Int,
        touchSafeMode: Boolean
    ): Int {
        val density = resources.displayMetrics.density
        val pillHeightPx = (compactHeightDp * density).toInt()
        val userOffsetPx = (verticalOffsetDp * density).toInt()
        return if (touchSafeMode) {
            // Justo debajo de la franja de barra de estado para que 100% de los toques lleguen a la isla
            statusBarHeightPx + (4 * density).toInt() + userOffsetPx
        } else {
            targetCutoutCenterYPx - (pillHeightPx / 2) + userOffsetPx
        }
    }

    private fun attachOverlay() {
        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager

        val metrics = windowManager.currentWindowMetrics
        val insets = metrics.windowInsets
        val cutout = insets.displayCutout
        val density = resources.displayMetrics.density
        val screenWidthDp = (metrics.bounds.width() / density).toInt()

        val safeCompactMaxDp = (screenWidthDp - 176).coerceIn(116, 198)

        val cutoutRect = cutout?.boundingRects?.firstOrNull()
        val statusBarHeight = insets.getInsetsIgnoringVisibility(WindowInsets.Type.statusBars()).top
        statusBarHeightPx = when {
            statusBarHeight > 0 -> statusBarHeight
            cutoutRect != null && cutoutRect.bottom > 0 -> cutoutRect.bottom + (4 * density).toInt()
            else -> (36 * density).toInt()
        }
        targetCutoutCenterYPx = when {
            cutoutRect != null && cutoutRect.height() > 0 -> cutoutRect.centerY()
            statusBarHeight > 0 -> statusBarHeight / 2
            else -> (20 * density).toInt()
        }

        val initialSettings = IslandNotificationListener.islandState.value.settings

        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or
                WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS or
                WindowManager.LayoutParams.FLAG_WATCH_OUTSIDE_TOUCH,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.CENTER_HORIZONTAL
            x = (initialSettings.horizontalOffsetDp * density).toInt()
            y = computeDesiredScreenTopPx(
                initialSettings.verticalOffsetDp,
                initialSettings.compactHeightDp,
                initialSettings.touchSafeMode
            )

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                layoutInDisplayCutoutMode = WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_ALWAYS
                fitInsetsTypes = 0
                fitInsetsSides = 0
            }
        }
        overlayParams = params

        val view = ComposeView(this).apply {
            setViewTreeLifecycleOwner(this@NothingIslandOverlayService)
            setViewTreeSavedStateRegistryOwner(this@NothingIslandOverlayService)
            setOnTouchListener { _, event ->
                if (event.action == MotionEvent.ACTION_OUTSIDE) {
                    val cur = IslandNotificationListener.islandState.value
                    if (cur.isExpanded) {
                        IslandNotificationListener.updateState { it.copy(isExpanded = false) }
                        if (IslandNotificationListener.isTransientType(cur.activeType)) {
                            IslandNotificationListener.scheduleAutoHide()
                        }
                    }
                }
                false
            }
            setContent {
                val state by IslandNotificationListener.islandState.collectAsState()
                val ctx = LocalContext.current
                NothingIslandRoot(
                    state = state,
                    safeCompactMaxDp = safeCompactMaxDp,
                    onTap = {
                        if (state.isSwipedHidden) {
                            IslandNotificationListener.restoreFromSwipe()
                        } else if (state.isExpanded) {
                            IslandNotificationListener.updateState { it.copy(isExpanded = false) }
                            if (IslandNotificationListener.isTransientType(state.activeType)) {
                                IslandNotificationListener.scheduleAutoHide()
                            }
                        } else if (state.activeType == IslandActivityType.IDLE) {
                            // No hacer nada en reposo
                        } else if (state.settings.allowGestures) {
                            // Un toque abre la app; si es prueba o no hay intent, expande los controles automáticamente
                            val opened = IslandNotificationListener.openActiveApp(ctx)
                            if (!opened) {
                                IslandNotificationListener.updateState { it.copy(isExpanded = true) }
                            }
                        } else {
                            IslandNotificationListener.updateState { it.copy(isExpanded = true) }
                        }
                    },
                    onLongPress = {
                        if (state.isSwipedHidden) {
                            IslandNotificationListener.restoreFromSwipe()
                        } else if (state.activeType != IslandActivityType.IDLE) {
                            IslandNotificationListener.updateState { it.copy(isExpanded = !it.isExpanded) }
                        }
                    },
                    onSwipe = { direction ->
                        if (!state.settings.allowGestures) return@NothingIslandRoot
                        if (state.isSwipedHidden) {
                            if (direction != state.swipeHiddenSide) {
                                IslandNotificationListener.restoreFromSwipe()
                            }
                        } else if (state.activeType != IslandActivityType.IDLE) {
                            IslandNotificationListener.hideBySwipe(direction)
                        }
                    },
                    onSwapSecondary = { IslandNotificationListener.swapSecondaryActivity() },
                    onDismiss = { IslandNotificationListener.clearActiveNotification() },
                    onToggleCallMute = { IslandNotificationListener.toggleCallMute(ctx) },
                    onEndCall = { IslandNotificationListener.endCall() },
                    onToggleTimer = { IslandNotificationListener.toggleTimerRunning() },
                    onOpenApp = { IslandNotificationListener.openActiveApp(ctx) }
                )
            }
        }

        view.viewTreeObserver.addOnGlobalLayoutListener(object : ViewTreeObserver.OnGlobalLayoutListener {
            override fun onGlobalLayout() {
                if (hasAutoCalibratedScreenY || view.height <= 0) return
                val state = IslandNotificationListener.islandState.value
                if (state.isExpanded) return

                val loc = IntArray(2)
                view.getLocationOnScreen(loc)
                val desiredTopPx = computeDesiredScreenTopPx(
                    state.settings.verticalOffsetDp,
                    state.settings.compactHeightDp,
                    state.settings.touchSafeMode
                )
                val delta = desiredTopPx - loc[1]

                hasAutoCalibratedScreenY = true
                isViewLaidOut = true
                if (abs(delta) >= 2) {
                    params.y += delta
                    try {
                        windowManager.updateViewLayout(view, params)
                    } catch (_: IllegalArgumentException) {
                        // Ignorar
                    }
                }
                view.viewTreeObserver.removeOnGlobalLayoutListener(this)
            }
        })

        overlayView = view
        windowManager.addView(view, params)
    }

    private fun observePositionUpdates() {
        serviceScope.launch {
            IslandNotificationListener.islandState
                .map { it.settings }
                .map { s -> listOf(s.verticalOffsetDp, s.horizontalOffsetDp, s.compactHeightDp, if (s.touchSafeMode) 1 else 0) }
                .distinctUntilChanged()
                .collect { values ->
                    updateOverlayPosition(values[0], values[1], values[2], values[3] == 1)
                }
        }
    }

    private fun updateOverlayPosition(
        verticalOffsetDp: Int,
        horizontalOffsetDp: Int,
        compactHeightDp: Int,
        touchSafeMode: Boolean
    ) {
        if (!isViewLaidOut) return
        val view = overlayView ?: return
        val params = overlayParams ?: return
        if (view.height <= 0) return

        val density = resources.displayMetrics.density
        val desiredXPx = (horizontalOffsetDp * density).toInt()
        val loc = IntArray(2)
        view.getLocationOnScreen(loc)
        val desiredTopPx = computeDesiredScreenTopPx(verticalOffsetDp, compactHeightDp, touchSafeMode)
        val deltaY = desiredTopPx - loc[1]

        if (params.x != desiredXPx || abs(deltaY) >= 1) {
            params.x = desiredXPx
            if (abs(deltaY) >= 1) params.y += deltaY
            try {
                windowManager.updateViewLayout(view, params)
            } catch (_: IllegalArgumentException) {
                // Ignorar
            }
        }
    }

    override fun onDestroy() {
        isRunning = false
        unregisterLocalMonitors()
        serviceScope.cancel()
        overlayView?.let {
            try {
                windowManager.removeView(it)
            } catch (_: Exception) {
                // Ignorar
            }
        }
        overlayView = null
        overlayParams = null
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_DESTROY)
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun NothingIslandRoot(
    state: IslandState,
    safeCompactMaxDp: Int,
    onTap: () -> Unit,
    onLongPress: () -> Unit,
    onSwipe: (Int) -> Unit,
    onSwapSecondary: () -> Unit,
    onDismiss: () -> Unit,
    onToggleCallMute: () -> Unit,
    onEndCall: () -> Unit,
    onToggleTimer: () -> Unit,
    onOpenApp: () -> Unit
) {
    val settings = state.settings
    val showSecondaryBubble =
        !state.isExpanded && !state.isSwipedHidden && settings.allowSplitIsland && state.secondary != null

    var dragAccum by remember { mutableFloatStateOf(0f) }

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        modifier = Modifier.pointerInput(state.isSwipedHidden, state.activeType, settings.allowGestures) {
            if (!settings.allowGestures) return@pointerInput
            detectHorizontalDragGestures(
                onDragStart = { dragAccum = 0f },
                onDragEnd = {
                    if (abs(dragAccum) > 48f) {
                        onSwipe(if (dragAccum > 0f) 1 else -1)
                    }
                    dragAccum = 0f
                },
                onDragCancel = { dragAccum = 0f },
                onHorizontalDrag = { _, dragAmount ->
                    dragAccum += dragAmount
                }
            )
        }
    ) {
        NothingIslandCapsule(
            state = state,
            safeCompactMaxDp = if (showSecondaryBubble) (safeCompactMaxDp - 34).coerceAtLeast(108) else safeCompactMaxDp,
            onTap = onTap,
            onLongPress = onLongPress,
            onDismiss = onDismiss,
            onToggleCallMute = onToggleCallMute,
            onEndCall = onEndCall,
            onToggleTimer = onToggleTimer,
            onOpenApp = onOpenApp
        )

        if (showSecondaryBubble && state.secondary != null) {
            SecondaryActivityBubble(
                secondary = state.secondary,
                heightDp = settings.compactHeightDp.coerceIn(24, 34),
                showCoverArt = settings.showCoverArt,
                showBorder = settings.showBorder,
                onClick = onSwapSecondary
            )
        }
    }
}

@Composable
private fun SecondaryActivityBubble(
    secondary: SecondaryActivity,
    heightDp: Int,
    showCoverArt: Boolean,
    showBorder: Boolean,
    onClick: () -> Unit
) {
    val accent = accentColorFor(secondary.type, secondary.navDirection)
    val cover = if (showCoverArt) secondary.coverArt else null

    Box(
        modifier = Modifier
            .size(heightDp.dp)
            .clip(CircleShape)
            .background(Color.Black)
            .border(1.dp, if (showBorder) accent.copy(alpha = 0.55f) else Color.Transparent, CircleShape)
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        if (cover != null && IslandNotificationListener.isMediaType(secondary.type)) {
            Image(
                bitmap = cover.asImageBitmap(),
                contentDescription = secondary.appLabel,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            CompactActivityIcon(
                type = secondary.type,
                navDirection = secondary.navDirection,
                systemBadge = "",
                accentColor = accent
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun NothingIslandCapsule(
    state: IslandState,
    safeCompactMaxDp: Int,
    onTap: () -> Unit,
    onLongPress: () -> Unit,
    onDismiss: () -> Unit,
    onToggleCallMute: () -> Unit,
    onEndCall: () -> Unit,
    onToggleTimer: () -> Unit,
    onOpenApp: () -> Unit
) {
    val settings = state.settings
    val isIdle = state.activeType == IslandActivityType.IDLE || state.isSwipedHidden
    val isMedia = IslandNotificationListener.isMediaType(state.activeType)
    val isYouTube = state.activeType == IslandActivityType.YOUTUBE
    val compactHeightDp = settings.compactHeightDp.coerceIn(24, 40)

    val springSpecDp = if (settings.bouncyAnimation) {
        spring<androidx.compose.ui.unit.Dp>(
            dampingRatio = Spring.DampingRatioLowBouncy,
            stiffness = Spring.StiffnessMediumLow
        )
    } else {
        spring<androidx.compose.ui.unit.Dp>(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessMedium
        )
    }

    val targetCompactWidth = when {
        state.isSwipedHidden -> 50.dp
        isIdle -> settings.idleWidthDp.coerceIn(32, 96).dp
        else -> minOf(settings.compactWidthDp.coerceIn(116, 194), safeCompactMaxDp).dp
    }
    val targetWidth = if (state.isExpanded && !state.isSwipedHidden) 328.dp else targetCompactWidth
    val targetCorner = if (state.isExpanded && !state.isSwipedHidden) {
        settings.expandedCornerDp.coerceIn(12, 28).dp
    } else {
        (compactHeightDp / 2f).dp
    }

    val animatedWidth by animateDpAsState(targetValue = targetWidth, animationSpec = springSpecDp, label = "islandW")
    val animatedCorner by animateDpAsState(targetValue = targetCorner, animationSpec = springSpecDp, label = "islandR")

    val pulseScale = remember { Animatable(1f) }
    LaunchedEffect(state.eventSeq) {
        if (state.eventSeq > 0L && !state.isExpanded && !isIdle) {
            pulseScale.snapTo(0.95f)
            pulseScale.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMedium
                )
            )
        }
    }

    val hideSensitive = state.isDeviceLocked && settings.hideContentOnLockScreen
    val accentColor = accentColorFor(state.activeType, state.navDirection)

    val borderColor = when {
        !settings.showBorder -> Color.Transparent
        state.isSwipedHidden -> Color(0xFF2B2B33)
        state.isExpanded -> NothingColors.BorderHairline
        isIdle -> Color.Transparent
        else -> accentColor.copy(alpha = 0.28f)
    }

    val shape = RoundedCornerShape(animatedCorner)
    val coverBitmap = if (settings.showCoverArt) state.coverArt else null

    Box(
        modifier = Modifier
            .graphicsLayer {
                scaleX = pulseScale.value
                scaleY = pulseScale.value
            }
            .width(animatedWidth)
            .widthIn(max = 342.dp)
            .clip(shape)
            .background(Color.Black)
            .border(1.dp, borderColor, shape)
            .combinedClickable(
                onClick = onTap,
                onLongClick = onLongPress
            )
            .animateContentSize(
                animationSpec = if (settings.bouncyAnimation) {
                    spring(dampingRatio = Spring.DampingRatioLowBouncy, stiffness = Spring.StiffnessMediumLow)
                } else {
                    spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = Spring.StiffnessMedium)
                }
            )
            .then(
                if (state.isExpanded && !state.isSwipedHidden) {
                    Modifier.padding(horizontal = 16.dp, vertical = 14.dp)
                } else {
                    Modifier
                        .height(compactHeightDp.dp)
                        .padding(horizontal = if (isIdle) 6.dp else 8.dp)
                }
            ),
        contentAlignment = Alignment.Center
    ) {
        val contentKey = when {
            state.isSwipedHidden -> "hidden"
            state.isExpanded -> "expanded_${state.activeType}_${state.title}"
            else -> "compact_${state.activeType}_${state.isPlaying}_${coverBitmap != null}_${state.privacyCamActive}_${state.privacyMicActive}"
        }

        AnimatedContent(
            targetState = contentKey,
            transitionSpec = {
                (fadeIn(tween(180)) + scaleIn(initialScale = 0.94f, animationSpec = tween(180)))
                    .togetherWith(fadeOut(tween(110)) + scaleOut(targetScale = 0.96f, animationSpec = tween(110)))
            },
            label = "islandContent"
        ) { _ ->
            when {
                state.isSwipedHidden -> {
                    // Indicador discreto para recuperar la actividad deslizando al lado contrario o tocando
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(accentColor.copy(alpha = 0.85f))
                        )
                    }
                }

                !state.isExpanded && isIdle -> {
                    // En reposo: solo mostrar puntos de privacidad (verde cámara / naranja micrófono) si están activos
                    if (settings.allowPrivacyDots && (state.privacyCamActive || state.privacyMicActive)) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (state.privacyCamActive) {
                                Box(Modifier.size(6.dp).clip(CircleShape).background(Color(0xFF22C55E)))
                            }
                            if (state.privacyMicActive) {
                                Box(Modifier.size(6.dp).clip(CircleShape).background(Color(0xFFF97316)))
                            }
                        }
                    }
                }

                !state.isExpanded -> {
                    CompactActiveRow(
                        state = state,
                        isMedia = isMedia,
                        isYouTube = isYouTube,
                        accentColor = accentColor,
                        coverBitmap = coverBitmap,
                        cameraGapDp = settings.cameraGapDp.coerceIn(20, 48),
                        showPrivacyDots = settings.allowPrivacyDots
                    )
                }

                else -> {
                    ExpandedIslandContent(
                        state = state,
                        isMedia = isMedia,
                        isYouTube = isYouTube,
                        hideSensitive = hideSensitive,
                        accentColor = accentColor,
                        coverBitmap = coverBitmap,
                        onDismiss = onDismiss,
                        onToggleCallMute = onToggleCallMute,
                        onEndCall = onEndCall,
                        onToggleTimer = onToggleTimer,
                        onOpenApp = onOpenApp
                    )
                }
            }
        }
    }
}

@Composable
private fun CompactActiveRow(
    state: IslandState,
    isMedia: Boolean,
    isYouTube: Boolean,
    accentColor: Color,
    coverBitmap: android.graphics.Bitmap?,
    cameraGapDp: Int,
    showPrivacyDots: Boolean
) {
    var timerSec by remember(state.timerRemainingSec, state.timerRunning) {
        mutableIntStateOf(state.timerRemainingSec)
    }
    var callNowMs by remember { mutableLongStateOf(SystemClock.elapsedRealtime()) }

    LaunchedEffect(state.activeType, state.timerRunning, state.timerRemainingSec) {
        if (state.activeType == IslandActivityType.TIMER && state.timerRunning && timerSec > 0) {
            while (timerSec > 0) {
                delay(1000L)
                timerSec = (timerSec - 1).coerceAtLeast(0)
            }
        }
    }
    LaunchedEffect(state.activeType, state.callStartRealtimeMs) {
        if (state.activeType == IslandActivityType.CALL) {
            while (true) {
                callNowMs = SystemClock.elapsedRealtime()
                delay(1000L)
            }
        }
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier.weight(1f),
            contentAlignment = Alignment.CenterStart
        ) {
            if (coverBitmap != null && isMedia) {
                Image(
                    bitmap = coverBitmap.asImageBitmap(),
                    contentDescription = "Portada",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(width = if (isYouTube) 22.dp else 18.dp, height = 18.dp)
                        .clip(RoundedCornerShape(if (isYouTube) 4.dp else 9.dp))
                        .border(0.5.dp, Color(0x33FFFFFF), RoundedCornerShape(if (isYouTube) 4.dp else 9.dp))
                )
            } else {
                CompactActivityIcon(state.activeType, state.navDirection, state.systemBadge, accentColor)
            }
        }

        Spacer(modifier = Modifier.width(cameraGapDp.dp))

        Box(
            modifier = Modifier.weight(1f),
            contentAlignment = Alignment.CenterEnd
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                when {
                    isMedia -> MiniEqualizer(color = accentColor, isPlaying = state.isPlaying)
                    state.activeType == IslandActivityType.CALL -> {
                        val elapsedSec = if (state.callStartRealtimeMs > 0L) {
                            ((callNowMs - state.callStartRealtimeMs) / 1000L).coerceAtLeast(0L)
                        } else 0L
                        Text(formatSec(elapsedSec.toInt()), color = accentColor, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                    }
                    state.activeType == IslandActivityType.TIMER -> {
                        Text(formatSec(timerSec), color = accentColor, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                    }
                    state.activeType == IslandActivityType.NAVIGATION -> {
                        val shortNav = state.navDistance.ifBlank { state.navEta }.ifBlank { "GPS" }
                        Text(shortNav.take(6), color = accentColor, fontSize = 9.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                    }
                    state.activeType == IslandActivityType.SPORTS -> {
                        val sc = if (state.scoreHome.isNotBlank()) "${state.scoreHome}-${state.scoreAway}" else "GOL"
                        Text(sc, color = accentColor, fontSize = 9.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                    }
                    state.activeType == IslandActivityType.SYSTEM_ALERT && state.batteryLevel >= 0 -> {
                        Text("${state.batteryLevel}%", color = accentColor, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                    }
                    state.activeType == IslandActivityType.CONNECTIVITY && state.batteryLevel >= 0 -> {
                        Text("${state.batteryLevel}%", color = accentColor, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                    }
                    else -> {
                        val rightLabel = when (state.activeType) {
                            IslandActivityType.WHATSAPP -> "WA"
                            IslandActivityType.INSTAGRAM -> "IG"
                            IslandActivityType.PAYMENT -> "PAY"
                            IslandActivityType.CONNECTIVITY -> "BT"
                            IslandActivityType.SYSTEM_ALERT -> state.systemBadge.take(3).ifBlank { "SYS" }
                            else -> state.appLabel.take(3).uppercase().ifBlank { "•" }
                        }
                        Text(rightLabel, color = accentColor, fontSize = 9.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                    }
                }

                if (showPrivacyDots) {
                    if (state.privacyCamActive) {
                        Box(Modifier.size(5.dp).clip(CircleShape).background(Color(0xFF22C55E)))
                    } else if (state.privacyMicActive) {
                        Box(Modifier.size(5.dp).clip(CircleShape).background(Color(0xFFF97316)))
                    }
                }
            }
        }
    }
}

private fun accentColorFor(type: IslandActivityType, navDir: NavTurnDirection = NavTurnDirection.STRAIGHT): Color =
    when (type) {
        IslandActivityType.SPOTIFY -> Color(0xFF1DB954)
        IslandActivityType.YOUTUBE -> Color(0xFFFF0033)
        IslandActivityType.WHATSAPP -> Color(0xFF25D366)
        IslandActivityType.CALL -> Color(0xFF16A34A)
        IslandActivityType.INSTAGRAM -> Color(0xFFE1306C)
        IslandActivityType.NAVIGATION -> if (navDir == NavTurnDirection.ARRIVE) Color(0xFF22C55E) else Color(0xFF38BDF8)
        IslandActivityType.SPORTS -> Color(0xFFF59E0B)
        IslandActivityType.PAYMENT -> Color(0xFF3B82F6)
        IslandActivityType.CONNECTIVITY -> Color(0xFF60A5FA)
        IslandActivityType.SYSTEM_ALERT -> Color(0xFFA78BFA)
        else -> NothingColors.NothingRed
    }

@Composable
private fun CompactActivityIcon(
    type: IslandActivityType,
    navDirection: NavTurnDirection,
    systemBadge: String,
    accentColor: Color
) {
    when (type) {
        IslandActivityType.INSTAGRAM -> Box(
            modifier = Modifier.size(9.dp).clip(CircleShape).background(accentColor)
        )
        IslandActivityType.YOUTUBE -> Icon(Icons.Default.OndemandVideo, "YouTube", tint = accentColor, modifier = Modifier.size(14.dp))
        IslandActivityType.SPOTIFY, IslandActivityType.MUSIC -> Icon(Icons.Default.MusicNote, "Música", tint = accentColor, modifier = Modifier.size(14.dp))
        IslandActivityType.WHATSAPP -> Icon(Icons.Default.ChatBubble, "WhatsApp", tint = accentColor, modifier = Modifier.size(13.dp))
        IslandActivityType.CALL -> Icon(Icons.Default.Call, "Llamada", tint = accentColor, modifier = Modifier.size(13.dp))
        IslandActivityType.TIMER -> Icon(Icons.Default.Timer, "Temporizador", tint = accentColor, modifier = Modifier.size(13.dp))
        IslandActivityType.SPORTS -> Icon(Icons.Default.SportsSoccer, "Deportes", tint = accentColor, modifier = Modifier.size(13.dp))
        IslandActivityType.PAYMENT -> Icon(Icons.Default.Payments, "Pago", tint = accentColor, modifier = Modifier.size(13.dp))
        IslandActivityType.CONNECTIVITY -> Icon(Icons.Default.BluetoothConnected, "Conexión", tint = accentColor, modifier = Modifier.size(13.dp))
        IslandActivityType.NAVIGATION -> {
            val navIcon = when (navDirection) {
                NavTurnDirection.LEFT -> Icons.Default.TurnLeft
                NavTurnDirection.RIGHT -> Icons.Default.TurnRight
                NavTurnDirection.UTURN -> Icons.Default.UTurnLeft
                NavTurnDirection.ROUNDABOUT -> Icons.Default.RoundaboutLeft
                NavTurnDirection.ARRIVE -> Icons.Default.LocationOn
                NavTurnDirection.STRAIGHT -> Icons.Default.Straight
            }
            Icon(navIcon, "GPS", tint = accentColor, modifier = Modifier.size(15.dp))
        }
        IslandActivityType.SYSTEM_ALERT -> {
            val sysIcon = when (systemBadge) {
                "CHARGE" -> Icons.Default.BatteryChargingFull
                "LOW" -> Icons.Default.BatteryAlert
                "SILENT", "VIBRATE" -> Icons.Default.VolumeOff
                "RING" -> Icons.Default.VolumeUp
                "AIRPLANE" -> Icons.Default.AirplanemodeActive
                "TORCH" -> Icons.Default.FlashlightOn
                "DND" -> Icons.Default.DoNotDisturbOn
                else -> Icons.Default.Notifications
            }
            Icon(sysIcon, "Sistema", tint = accentColor, modifier = Modifier.size(13.dp))
        }
        else -> Icon(Icons.Default.Notifications, "Notificación", tint = accentColor, modifier = Modifier.size(13.dp))
    }
}

@Composable
private fun MiniEqualizer(color: Color, isPlaying: Boolean) {
    if (!isPlaying) {
        Row(horizontalArrangement = Arrangement.spacedBy(2.dp), verticalAlignment = Alignment.CenterVertically) {
            repeat(3) {
                Box(Modifier.width(2.5.dp).height(4.dp).clip(CircleShape).background(color.copy(alpha = 0.55f)))
            }
        }
        return
    }
    val transition = rememberInfiniteTransition(label = "eq")
    val bar1 by transition.animateFloat(0.35f, 1f, infiniteRepeatable(tween(420), RepeatMode.Reverse), label = "b1")
    val bar2 by transition.animateFloat(0.95f, 0.3f, infiniteRepeatable(tween(340), RepeatMode.Reverse), label = "b2")
    val bar3 by transition.animateFloat(0.45f, 0.9f, infiniteRepeatable(tween(500), RepeatMode.Reverse), label = "b3")

    Row(
        horizontalArrangement = Arrangement.spacedBy(2.dp),
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.height(14.dp)
    ) {
        Box(Modifier.width(2.5.dp).height((12f * bar1).dp).clip(CircleShape).background(color))
        Box(Modifier.width(2.5.dp).height((12f * bar2).dp).clip(CircleShape).background(color))
        Box(Modifier.width(2.5.dp).height((12f * bar3).dp).clip(CircleShape).background(color))
    }
}

@Composable
private fun MiniGpsRoutePreview(direction: NavTurnDirection, accentColor: Color) {
    Box(
        modifier = Modifier
            .size(width = 62.dp, height = 46.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(Color(0xFF0E1726))
            .border(0.5.dp, accentColor.copy(alpha = 0.45f), RoundedCornerShape(10.dp)),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val gridColor = Color(0x2238BDF8)
            drawLine(gridColor, Offset(0f, size.height * 0.5f), Offset(size.width, size.height * 0.5f), strokeWidth = 1f)
            drawLine(gridColor, Offset(size.width * 0.45f, 0f), Offset(size.width * 0.45f, size.height), strokeWidth = 1f)

            val path = Path().apply {
                moveTo(size.width * 0.45f, size.height * 0.85f)
                when (direction) {
                    NavTurnDirection.RIGHT -> {
                        lineTo(size.width * 0.45f, size.height * 0.42f)
                        lineTo(size.width * 0.82f, size.height * 0.42f)
                    }
                    NavTurnDirection.LEFT -> {
                        lineTo(size.width * 0.45f, size.height * 0.42f)
                        lineTo(size.width * 0.14f, size.height * 0.42f)
                    }
                    NavTurnDirection.UTURN -> {
                        lineTo(size.width * 0.45f, size.height * 0.30f)
                        lineTo(size.width * 0.25f, size.height * 0.30f)
                        lineTo(size.width * 0.25f, size.height * 0.65f)
                    }
                    else -> {
                        lineTo(size.width * 0.45f, size.height * 0.16f)
                    }
                }
            }
            drawPath(path, color = accentColor, style = Stroke(width = 5f, cap = StrokeCap.Round))
            drawCircle(color = Color.White, radius = 4f, center = Offset(size.width * 0.45f, size.height * 0.85f))
        }
    }
}

@Composable
private fun ExpandedIslandContent(
    state: IslandState,
    isMedia: Boolean,
    isYouTube: Boolean,
    hideSensitive: Boolean,
    accentColor: Color,
    coverBitmap: android.graphics.Bitmap?,
    onDismiss: () -> Unit,
    onToggleCallMute: () -> Unit,
    onEndCall: () -> Unit,
    onToggleTimer: () -> Unit,
    onOpenApp: () -> Unit
) {
    var nowMs by remember { mutableLongStateOf(SystemClock.elapsedRealtime()) }
    var liveTimerSec by remember(state.timerRemainingSec, state.timerRunning) {
        mutableIntStateOf(state.timerRemainingSec)
    }

    LaunchedEffect(state.isPlaying, state.mediaUpdateRealtimeMs, state.title, state.activeType) {
        nowMs = SystemClock.elapsedRealtime()
        while ((state.isPlaying && isMedia) || state.activeType == IslandActivityType.CALL) {
            delay(1000L)
            nowMs = SystemClock.elapsedRealtime()
        }
    }

    LaunchedEffect(state.activeType, state.timerRunning, state.timerRemainingSec) {
        if (state.activeType == IslandActivityType.TIMER && state.timerRunning && liveTimerSec > 0) {
            while (liveTimerSec > 0) {
                delay(1000L)
                liveTimerSec = (liveTimerSec - 1).coerceAtLeast(0)
            }
        }
    }

    val livePosMs = if (isMedia && state.isPlaying && state.mediaUpdateRealtimeMs > 0L) {
        state.mediaPositionMs + (nowMs - state.mediaUpdateRealtimeMs).coerceAtLeast(0L)
    } else state.mediaPositionMs
    val clampedPosMs = if (state.mediaDurationMs > 0L) livePosMs.coerceIn(0L, state.mediaDurationMs) else livePosMs.coerceAtLeast(0L)

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            when {
                state.activeType == IslandActivityType.NAVIGATION -> {
                    MiniGpsRoutePreview(state.navDirection, accentColor)
                }
                isMedia || coverBitmap != null -> {
                    val thumbW = if (isYouTube) 60.dp else 46.dp
                    val thumbH = if (isYouTube) 40.dp else 46.dp
                    Box(
                        modifier = Modifier
                            .size(width = thumbW, height = thumbH)
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color(0xFF1A1A20))
                            .border(0.5.dp, Color(0x33FFFFFF), RoundedCornerShape(10.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        if (coverBitmap != null) {
                            Image(
                                bitmap = coverBitmap.asImageBitmap(),
                                contentDescription = "Portada",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            CompactActivityIcon(state.activeType, state.navDirection, state.systemBadge, accentColor)
                        }
                    }
                }
                else -> {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(accentColor.copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center
                    ) {
                        CompactActivityIcon(state.activeType, state.navDirection, state.systemBadge, accentColor)
                    }
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = state.appLabel.ifBlank { "Nothing Notch" },
                        color = accentColor,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1
                    )
                    if (state.settings.allowPrivacyDots && state.privacyCamActive) {
                        Box(Modifier.size(6.dp).clip(CircleShape).background(Color(0xFF22C55E)))
                    }
                    if (state.settings.allowPrivacyDots && state.privacyMicActive) {
                        Box(Modifier.size(6.dp).clip(CircleShape).background(Color(0xFFF97316)))
                    }
                }
                Text(
                    text = state.title.ifBlank { "Nothing Notch" },
                    color = NothingColors.OffWhite,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = when {
                        hideSensitive && !isMedia && state.activeType != IslandActivityType.NAVIGATION -> "Contenido oculto en bloqueo"
                        state.activeType == IslandActivityType.NAVIGATION -> listOf(state.navDistance, state.navEta).filter { it.isNotBlank() }.joinToString(" · ").ifBlank { state.subtitle }
                        state.activeType == IslandActivityType.CALL -> "En llamada · ${formatSec((((nowMs - state.callStartRealtimeMs).coerceAtLeast(0L)) / 1000L).toInt())}"
                        state.activeType == IslandActivityType.TIMER -> "Restante · ${formatSec(liveTimerSec)}"
                        state.activeType == IslandActivityType.SPORTS -> state.scoreDetail.ifBlank { state.subtitle }
                        else -> state.subtitle.ifBlank { "Mantén presionado o toca para abrir" }
                    },
                    color = NothingColors.MutedGray,
                    fontSize = 11.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                when {
                    isMedia -> MiniEqualizer(color = accentColor, isPlaying = state.isPlaying)
                    state.activeType == IslandActivityType.SPORTS && state.scoreHome.isNotBlank() -> {
                        Text(
                            text = "${state.scoreHome} - ${state.scoreAway}",
                            color = accentColor,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                Text(
                    text = "Cerrar",
                    color = NothingColors.MutedGray,
                    fontSize = 11.sp,
                    modifier = Modifier.clickable { onDismiss() }
                )
            }
        }

        // Controles contextuales según la actividad activa
        when {
            isMedia -> {
                val progress = if (state.mediaDurationMs > 0L) (clampedPosMs.toFloat() / state.mediaDurationMs.toFloat()).coerceIn(0f, 1f) else 0.35f
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    LinearProgressIndicator(
                        progress = { progress },
                        color = accentColor,
                        trackColor = Color(0xFF26262B),
                        modifier = Modifier.fillMaxWidth().height(3.dp).clip(CircleShape)
                    )
                    if (state.mediaDurationMs > 0L) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(formatTimeMs(clampedPosMs), color = NothingColors.MutedGray, fontSize = 10.sp)
                            Text(formatTimeMs(state.mediaDurationMs), color = NothingColors.MutedGray, fontSize = 10.sp)
                        }
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = { IslandNotificationListener.skipPrevious() }, modifier = Modifier.size(36.dp)) {
                        Icon(Icons.Default.SkipPrevious, "Anterior", tint = NothingColors.OffWhite)
                    }
                    Spacer(Modifier.width(12.dp))
                    IconButton(
                        onClick = { IslandNotificationListener.togglePlayPause() },
                        modifier = Modifier.size(40.dp).clip(CircleShape).background(accentColor.copy(alpha = 0.16f))
                    ) {
                        Icon(if (state.isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow, "Reproducir o pausar", tint = accentColor)
                    }
                    Spacer(Modifier.width(12.dp))
                    IconButton(onClick = { IslandNotificationListener.skipNext() }, modifier = Modifier.size(36.dp)) {
                        Icon(Icons.Default.SkipNext, "Siguiente", tint = NothingColors.OffWhite)
                    }
                }
            }

            state.activeType == IslandActivityType.CALL -> {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (state.callMuted) Color(0xFF3F3F46) else Color(0xFF1F1F26))
                            .clickable { onToggleCallMute() }
                            .padding(vertical = 8.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(if (state.callMuted) Icons.Default.MicOff else Icons.Default.Mic, null, tint = NothingColors.OffWhite, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(if (state.callMuted) "Silenciado" else "Silenciar", color = NothingColors.OffWhite, fontSize = 12.sp)
                    }
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(NothingColors.NothingRed)
                            .clickable { onEndCall() }
                            .padding(vertical = 8.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.CallEnd, null, tint = Color.White, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Colgar", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }

            state.activeType == IslandActivityType.TIMER -> {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(accentColor.copy(alpha = 0.2f))
                            .clickable { onToggleTimer() }
                            .padding(vertical = 8.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(if (state.timerRunning) Icons.Default.Pause else Icons.Default.PlayArrow, null, tint = accentColor, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(if (state.timerRunning) "Pausar" else "Reanudar", color = NothingColors.OffWhite, fontSize = 12.sp)
                    }
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFF1F1F26))
                            .clickable { onDismiss() }
                            .padding(vertical = 8.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Stop, null, tint = NothingColors.OffWhite, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Detener", color = NothingColors.OffWhite, fontSize = 12.sp)
                    }
                }
            }

            state.activeType == IslandActivityType.NAVIGATION -> {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(accentColor.copy(alpha = 0.16f))
                        .clickable { onOpenApp() }
                        .padding(vertical = 8.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Navigation, null, tint = accentColor, modifier = Modifier.size(15.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Abrir ${state.appLabel.ifBlank { "mapa" }}", color = accentColor, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

private fun formatTimeMs(ms: Long): String {
    val totalSec = (ms / 1000L).coerceAtLeast(0L)
    return "%d:%02d".format(totalSec / 60L, totalSec % 60L)
}

private fun formatSec(totalSec: Int): String {
    val safe = totalSec.coerceAtLeast(0)
    return "%02d:%02d".format(safe / 60, safe % 60)
}
