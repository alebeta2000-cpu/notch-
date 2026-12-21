package com.nothing.phone3.glyph.service

import android.app.ActivityManager
import android.app.KeyguardManager
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.BroadcastReceiver
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.ServiceInfo
import android.content.res.Configuration
import android.graphics.PixelFormat
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import android.media.AudioManager
import android.media.AudioRecordingConfiguration
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.os.BatteryManager
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.os.SystemClock
import android.view.Choreographer
import android.view.Gravity
import android.view.HapticFeedbackConstants
import android.view.MotionEvent
import android.view.ViewTreeObserver
import android.view.WindowInsets
import android.view.WindowManager
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AirplanemodeActive
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BatteryAlert
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.Bluetooth
import androidx.compose.material.icons.filled.BluetoothConnected
import androidx.compose.material.icons.filled.BluetoothDisabled
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CallEnd
import androidx.compose.material.icons.filled.ChatBubble
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material.icons.filled.DoNotDisturbOn
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.FlashlightOff
import androidx.compose.material.icons.filled.FlashlightOn
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Navigation
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.NotificationsOff
import androidx.compose.material.icons.filled.OndemandVideo
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.RoundaboutLeft
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.SportsSoccer
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Straight
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.TurnLeft
import androidx.compose.material.icons.filled.TurnRight
import androidx.compose.material.icons.filled.UTurnLeft
import androidx.compose.material.icons.filled.VolumeOff
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material.icons.filled.WifiTethering
import androidx.compose.material.icons.filled.Work
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.lerp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LifecycleRegistry
import androidx.lifecycle.setViewTreeLifecycleOwner
import androidx.savedstate.SavedStateRegistry
import androidx.savedstate.SavedStateRegistryController
import androidx.savedstate.SavedStateRegistryOwner
import androidx.savedstate.setViewTreeSavedStateRegistryOwner
import com.nothing.phone3.glyph.MainActivity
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
import java.lang.ref.WeakReference
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.abs

class NothingIslandOverlayService : Service(), LifecycleOwner, SavedStateRegistryOwner {

    companion object {
        const val ACTION_SHUTDOWN_ANIM = "com.nothing.phone3.glyph.ACTION_SHUTDOWN_ANIM"
        private const val HIT_PAD_TOP_DP = 6

        @Volatile
        var isRunning: Boolean = false
            private set

        @Volatile
        private var activeInstanceRef: WeakReference<NothingIslandOverlayService>? = null

        fun requestWindowReattach() {
            val svc = activeInstanceRef?.get() ?: return
            svc.mainHandler.post { svc.reattachOverlayWindow() }
        }

        fun setTorchStrengthGlobal(level: Int) {
            val svc = activeInstanceRef?.get() ?: return
            svc.mainHandler.post { svc.setTorchStrength(level) }
        }

        fun toggleTorchGlobal() {
            val svc = activeInstanceRef?.get() ?: return
            svc.mainHandler.post { svc.toggleTorch() }
        }
    }

    private var windowManager: WindowManager? = null
    private var attachedWindowType: Int = WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
    private var overlayView: ComposeView? = null
    private var overlayParams: WindowManager.LayoutParams? = null
    private var targetCutoutCenterYPx: Int = 0
    private var statusBarHeightPx: Int = 0
    private var hasAutoCalibratedScreenY: Boolean = false
    private var isViewLaidOut: Boolean = false
    private var isShuttingDown = false
    private val powerVisible = mutableStateOf(false)
    private val isFullscreenHidden = mutableStateOf(false)
    private var hasSeenStatusBarVisible = false
    private var isLandscapeMode = false
    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val mainHandler = Handler(Looper.getMainLooper())

    private var cameraManager: CameraManager? = null
    private var audioManager: AudioManager? = null
    private var connectivityManager: ConnectivityManager? = null
    private var clipboardManager: ClipboardManager? = null
    private var sensorManager: SensorManager? = null
    private var proximitySensor: Sensor? = null
    private var isProximityRegistered = false
    private var proximityNearAtMs = 0L
    private var lastAirWaveMs = 0L
    private var rearFlashCameraId: String? = null

    private var isSystemReceiverRegistered = false
    private var isNetworkCallbackRegistered = false
    private var hasSeenInitialTorch = false
    private var hasSeenInitialNetwork = false
    private var lastWifiState: Boolean? = null
    private var lastTorchState = false
    private var activeCameraIds = mutableSetOf<String>()
    private var hasSeenInitialRinger = false
    private var lastTapRealtimeMs = 0L

    // FPS real counter (solo activo en Gaming HUD o cuando la isla está abierta)
    private var fpsFrameCount = 0
    private var fpsWindowStartNs = 0L
    private var fpsRunning = false

    private val lifecycleRegistry = LifecycleRegistry(this)
    private val savedStateRegistryController = SavedStateRegistryController.create(this)

    override val lifecycle: Lifecycle get() = lifecycleRegistry
    override val savedStateRegistry: SavedStateRegistry get() = savedStateRegistryController.savedStateRegistry

    private val frameCallback = object : Choreographer.FrameCallback {
        override fun doFrame(frameTimeNanos: Long) {
            if (!fpsRunning) return
            if (fpsWindowStartNs == 0L) fpsWindowStartNs = frameTimeNanos
            fpsFrameCount++
            val elapsedNs = frameTimeNanos - fpsWindowStartNs
            if (elapsedNs >= 1_000_000_000L) {
                val measured = ((fpsFrameCount * 1_000_000_000L) / elapsedNs).toInt().coerceIn(1, 165)
                fpsFrameCount = 0
                fpsWindowStartNs = frameTimeNanos
                IslandNotificationListener.updateState { it.copy(currentFps = measured) }
            }
            Choreographer.getInstance().postFrameCallback(this)
        }
    }

    private val proximityListener = object : SensorEventListener {
        override fun onSensorChanged(event: SensorEvent?) {
            val s = event?.sensor ?: return
            if (!IslandNotificationListener.islandState.value.settings.enableAirWaveGesture) return
            val dist = event.values.firstOrNull() ?: return
            val nearThreshold = minOf(s.maximumRange, 3.0f)
            val now = SystemClock.elapsedRealtime()
            if (dist < nearThreshold) {
                if (proximityNearAtMs == 0L) proximityNearAtMs = now
            } else if (proximityNearAtMs > 0L) {
                val heldMs = now - proximityNearAtMs
                proximityNearAtMs = 0L
                if (heldMs in 45L..750L && (now - lastAirWaveMs) > 900L) {
                    lastAirWaveMs = now
                    val cur = IslandNotificationListener.islandState.value
                    when {
                        IslandNotificationListener.isMediaType(cur.activeType) -> {
                            IslandNotificationListener.togglePlayPause()
                        }
                        cur.activeType == IslandActivityType.TIMER -> {
                            IslandNotificationListener.toggleTimerRunning()
                        }
                        cur.activeType == IslandActivityType.POMODORO -> {
                            IslandNotificationListener.togglePomodoro()
                        }
                        cur.activeType == IslandActivityType.WORKOUT -> {
                            IslandNotificationListener.toggleWorkout()
                        }
                        IslandNotificationListener.isTransientType(cur.activeType) -> {
                            IslandNotificationListener.clearActiveNotification()
                        }
                    }
                }
            }
        }

        override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
    }

    private val networkCallback = object : ConnectivityManager.NetworkCallback() {
        override fun onCapabilitiesChanged(network: Network, caps: NetworkCapabilities) {
            val isWifi = caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)
            val isCell = caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR)
            val netLabel = when {
                isWifi -> "Wi-Fi"
                isCell -> "Datos"
                else -> "Red"
            }
            val prev = lastWifiState
            lastWifiState = isWifi
            IslandNotificationListener.updateState {
                it.copy(
                    wifiConnected = isWifi,
                    wifiLabel = if (isWifi) "Wi-Fi" else "",
                    networkTypeLabel = netLabel
                )
            }
            if (!hasSeenInitialNetwork) {
                hasSeenInitialNetwork = true
                return
            }
            if (isWifi && prev == false) {
                IslandNotificationListener.updateState {
                    it.copy(connEventType = "wifi_on", connEventSeq = it.connEventSeq + 1L)
                }
                IslandNotificationListener.pushSystemAlert(
                    badge = "WIFI_ON",
                    title = "Wi-Fi conectado",
                    subtitle = "Red inalámbrica activa",
                    type = IslandActivityType.CONNECTIVITY,
                    durationMs = 2800L
                )
            } else if (!isWifi && prev == true) {
                IslandNotificationListener.updateState {
                    it.copy(connEventType = "wifi_off", connEventSeq = it.connEventSeq + 1L)
                }
                IslandNotificationListener.pushSystemAlert(
                    badge = "WIFI_OFF",
                    title = "Wi-Fi desconectado",
                    subtitle = if (isCell) "Usando datos móviles" else "Sin conexión Wi-Fi",
                    type = IslandActivityType.CONNECTIVITY,
                    durationMs = 2800L
                )
            }
        }

        override fun onLost(network: Network) {
            val hadWifi = lastWifiState == true
            lastWifiState = false
            IslandNotificationListener.updateState {
                it.copy(
                    wifiConnected = false,
                    wifiLabel = "",
                    networkTypeLabel = "Sin red",
                    connEventType = if (hadWifi) "wifi_off" else it.connEventType,
                    connEventSeq = if (hadWifi) it.connEventSeq + 1L else it.connEventSeq
                )
            }
            if (hasSeenInitialNetwork && hadWifi) {
                IslandNotificationListener.pushSystemAlert(
                    badge = "WIFI_OFF",
                    title = "Wi-Fi desconectado",
                    subtitle = "Sin conexión inalámbrica",
                    type = IslandActivityType.CONNECTIVITY,
                    durationMs = 2800L
                )
            }
        }
    }

    private val clipboardListener = ClipboardManager.OnPrimaryClipChangedListener {
        if (!IslandNotificationListener.islandState.value.settings.enableClipboardShelf) return@OnPrimaryClipChangedListener
        try {
            val clip = clipboardManager?.primaryClip
            val itemText = clip?.getItemAt(0)?.coerceToText(this)?.toString().orEmpty().trim()
            if (itemText.isNotEmpty() && itemText.length <= 280) {
                IslandNotificationListener.addClipboardItem(itemText)
            }
        } catch (_: Exception) {
            // Ignorar si el sistema bloquea acceso al portapapeles en segundo plano
        }
    }

    private val systemStateReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            if (intent == null) return
            when (intent.action) {
                Intent.ACTION_BATTERY_CHANGED -> {
                    val level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
                    val scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, 100).coerceAtLeast(1)
                    val pct = if (level >= 0) ((level * 100f) / scale).toInt().coerceIn(0, 100) else -1
                    val status = intent.getIntExtra(BatteryManager.EXTRA_STATUS, -1)
                    val charging = status == BatteryManager.BATTERY_STATUS_CHARGING ||
                        status == BatteryManager.BATTERY_STATUS_FULL
                    val voltageMv = intent.getIntExtra(BatteryManager.EXTRA_VOLTAGE, 0)
                    val tempDeciC = intent.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 0)
                    val watts = if (charging) estimateChargingWatts(voltageMv) else 0
                    IslandNotificationListener.updateState {
                        it.copy(
                            batteryLevel = if (pct >= 0) pct else it.batteryLevel,
                            isCharging = charging,
                            chargingWatts = watts,
                            batteryTempC = tempDeciC / 10f
                        )
                    }
                }
                Intent.ACTION_POWER_CONNECTED -> {
                    val pct = readBatteryPercent()
                    val watts = estimateChargingWatts(0)
                    IslandNotificationListener.pushSystemAlert(
                        badge = "CHARGE",
                        title = if (watts >= 25) "Carga rápida · ${watts}W" else "Cargando batería",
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
                Intent.ACTION_SCREEN_OFF -> {
                    // Al apagar pantalla: contraer la isla suavemente hasta convertirse en un punto mínimo
                    powerVisible.value = false
                    IslandNotificationListener.updateState { it.copy(isExpanded = false, isDeviceLocked = true) }
                }
                Intent.ACTION_SCREEN_ON, Intent.ACTION_USER_PRESENT, Intent.ACTION_USER_UNLOCKED -> {
                    // Verificar estado REAL del Keyguard para que el candado NUNCA se quede pegado
                    if (!isShuttingDown) {
                        val lockedNow = isKeyguardActuallyLocked()
                        val wasLocked = IslandNotificationListener.islandState.value.isDeviceLocked
                        val isRealUnlock = intent.action == Intent.ACTION_USER_PRESENT ||
                            intent.action == Intent.ACTION_USER_UNLOCKED ||
                            (wasLocked && !lockedNow)
                        powerVisible.value = true
                        if (isRealUnlock) {
                            triggerHapticPulse()
                        }
                        IslandNotificationListener.updateState {
                            it.copy(
                                isDeviceLocked = if (intent.action == Intent.ACTION_USER_PRESENT) false else lockedNow,
                                screenWakeSeq = it.screenWakeSeq + 1L,
                                unlockSeq = if (isRealUnlock) it.unlockSeq + 1L else it.unlockSeq
                            )
                        }
                    }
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
                    val isDnd = nm.currentInterruptionFilter != NotificationManager.INTERRUPTION_FILTER_ALL
                    IslandNotificationListener.pushSystemAlert(
                        badge = "DND",
                        title = if (isDnd) "Modo Concentración" else "Concentración apagado",
                        subtitle = if (isDnd) "No molestar activo" else "Alertas normales"
                    )
                }
                "android.bluetooth.device.action.ACL_CONNECTED" -> {
                    IslandNotificationListener.updateState {
                        it.copy(
                            bluetoothConnected = true,
                            connEventType = "bt_on",
                            connEventSeq = it.connEventSeq + 1L
                        )
                    }
                    IslandNotificationListener.pushSystemAlert(
                        badge = "BT_ON",
                        title = "Bluetooth conectado",
                        subtitle = "Dispositivo vinculado",
                        type = IslandActivityType.CONNECTIVITY,
                        durationMs = 3000L
                    )
                }
                "android.bluetooth.device.action.ACL_DISCONNECTED" -> {
                    IslandNotificationListener.updateState {
                        it.copy(
                            bluetoothConnected = false,
                            btBatteryLeft = -1,
                            btBatteryRight = -1,
                            btBatteryCase = -1,
                            connEventType = "bt_off",
                            connEventSeq = it.connEventSeq + 1L
                        )
                    }
                    IslandNotificationListener.pushSystemAlert(
                        badge = "BT_OFF",
                        title = "Bluetooth desconectado",
                        subtitle = "Dispositivo desvinculado",
                        type = IslandActivityType.CONNECTIVITY,
                        durationMs = 2600L
                    )
                }
                "android.bluetooth.device.action.BATTERY_LEVEL_CHANGED" -> {
                    val level = intent.getIntExtra("android.bluetooth.device.extra.BATTERY_LEVEL", -1)
                    if (level in 0..100) {
                        IslandNotificationListener.updateState {
                            it.copy(
                                bluetoothConnected = true,
                                btBatteryLevel = level
                            )
                        }
                        IslandNotificationListener.pushSystemAlert(
                            badge = "EARBUDS",
                            title = "Audífonos conectados",
                            subtitle = "Batería al $level%",
                            type = IslandActivityType.CONNECTIVITY,
                            batteryLevel = level,
                            durationMs = 4200L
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
                IslandNotificationListener.updateState { it.copy(torchActive = enabled) }
                return
            }
            if (enabled != lastTorchState) {
                lastTorchState = enabled
                IslandNotificationListener.updateState { it.copy(torchActive = enabled) }
                IslandNotificationListener.pushSystemAlert(
                    badge = "TORCH",
                    title = if (enabled) "Linterna encendida" else "Linterna apagada",
                    subtitle = if (enabled) "Desliza aquí para ajustar intensidad" else "Flash desactivado",
                    durationMs = if (enabled) 5500L else 2200L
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
        activeInstanceRef = WeakReference(this)
        IslandNotificationListener.initSettings(this)
        savedStateRegistryController.performRestore(null)
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_CREATE)
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_START)
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_RESUME)

        startForegroundNotification()
        isLandscapeMode = resources.configuration.orientation == Configuration.ORIENTATION_LANDSCAPE
        isFullscreenHidden.value = isLandscapeMode
        IslandNotificationListener.updateState { it.copy(isFullscreenHidden = isLandscapeMode) }
        registerLocalMonitors()
        attachOverlay()
        observeOverlayUpdates()
    }

    private fun readBatteryPercent(): Int = try {
        val bm = getSystemService(BatteryManager::class.java)
        bm.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY)
    } catch (_: Exception) {
        -1
    }

    private fun estimateChargingWatts(voltageMvHint: Int): Int = try {
        val bm = getSystemService(BatteryManager::class.java)
        val currentUa = abs(bm.getIntProperty(BatteryManager.BATTERY_PROPERTY_CURRENT_NOW))
        val voltageMv = if (voltageMvHint > 0) voltageMvHint else 4100
        if (currentUa in 100_000..30_000_000) {
            val mw = (currentUa / 1000L) * voltageMv
            ((mw + 500_000L) / 1_000_000L).toInt().coerceIn(5, 150)
        } else 0
    } catch (_: Exception) {
        0
    }

    private fun readRamUsedPercent(): Int = try {
        val am = getSystemService(ActivityManager::class.java)
        val info = ActivityManager.MemoryInfo()
        am.getMemoryInfo(info)
        if (info.totalMem > 0L) {
            (((info.totalMem - info.availMem) * 100L) / info.totalMem).toInt().coerceIn(0, 100)
        } else 0
    } catch (_: Exception) {
        0
    }

    private fun isKeyguardActuallyLocked(): Boolean = try {
        val km = getSystemService(KeyguardManager::class.java)
        km?.isKeyguardLocked == true
    } catch (_: Exception) {
        false
    }

    private fun triggerHapticPulse() {
        try {
            overlayView?.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
        } catch (_: Exception) {
            // Ignorar si el equipo no soporta háptica en overlay
        }
    }

    private fun readTorchMaxLevel(cameraId: String): Int {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            try {
                cameraManager?.getCameraCharacteristics(cameraId)
                    ?.get(CameraCharacteristics.FLASH_INFO_STRENGTH_MAXIMUM_LEVEL)
                    ?.coerceAtLeast(1) ?: 1
            } catch (_: Exception) {
                1
            }
        } else 1
    }

    private fun setTorchStrength(level: Int) {
        val id = rearFlashCameraId ?: return
        val maxLvl = readTorchMaxLevel(id)
        val safeLevel = level.coerceIn(1, maxLvl)
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && maxLvl > 1) {
                cameraManager?.turnOnTorchWithStrengthLevel(id, safeLevel)
            } else {
                cameraManager?.setTorchMode(id, true)
            }
            lastTorchState = true
            IslandNotificationListener.updateState {
                it.copy(torchActive = true, torchLevel = safeLevel, torchMaxLevel = maxLvl)
            }
            IslandNotificationListener.updateSettings(this) {
                it.copy(torchIntensityLevel = safeLevel)
            }
        } catch (_: Exception) {
            // Ignorar si la cámara está ocupada
        }
    }

    private fun toggleTorch() {
        val id = rearFlashCameraId ?: return
        try {
            val next = !lastTorchState
            if (next && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                val maxLvl = readTorchMaxLevel(id)
                val saved = IslandNotificationListener.islandState.value.settings.torchIntensityLevel.coerceIn(1, maxLvl)
                if (maxLvl > 1) {
                    cameraManager?.turnOnTorchWithStrengthLevel(id, saved)
                } else {
                    cameraManager?.setTorchMode(id, true)
                }
            } else {
                cameraManager?.setTorchMode(id, next)
            }
        } catch (_: Exception) {
            // Ignorar si no hay permiso o la cámara está en uso
        }
    }

    private fun toggleDnd() {
        try {
            val nm = getSystemService(NotificationManager::class.java)
            if (nm.isNotificationPolicyAccessGranted) {
                val isDnd = nm.currentInterruptionFilter != NotificationManager.INTERRUPTION_FILTER_ALL
                nm.setInterruptionFilter(
                    if (isDnd) NotificationManager.INTERRUPTION_FILTER_ALL
                    else NotificationManager.INTERRUPTION_FILTER_PRIORITY
                )
            } else {
                IslandNotificationListener.pushSystemAlert(
                    badge = "DND",
                    title = "Activa acceso No Molestar",
                    subtitle = "Pestaña Barra en Nothing Notch"
                )
            }
        } catch (_: Exception) {
            // Ignorar
        }
    }

    private fun setOverlayFocusable(focusable: Boolean) {
        val view = overlayView ?: return
        val params = overlayParams ?: return
        val flag = WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
        val currentlyFocusable = (params.flags and flag) == 0
        if (currentlyFocusable == focusable) return
        params.flags = if (focusable) params.flags and flag.inv() else params.flags or flag
        try {
            windowManager?.updateViewLayout(view, params)
        } catch (_: Exception) {
            // Ignorar
        }
    }

    private fun executeConfiguredAction(action: String) {
        when (action) {
            "torch" -> toggleTorch()
            "dnd" -> toggleDnd()
            "wallet" -> IslandNotificationListener.openWalletOrQr(this)
            "silent" -> try {
                audioManager?.ringerMode = AudioManager.RINGER_MODE_SILENT
            } catch (_: Exception) {
                toggleDnd()
            }
            else -> IslandNotificationListener.updateState { it.copy(isExpanded = !it.isExpanded) }
        }
    }

    private fun registerLocalMonitors() {
        try {
            val filter = IntentFilter().apply {
                addAction(Intent.ACTION_BATTERY_CHANGED)
                addAction(Intent.ACTION_POWER_CONNECTED)
                addAction(Intent.ACTION_BATTERY_LOW)
                addAction(Intent.ACTION_SCREEN_ON)
                addAction(Intent.ACTION_SCREEN_OFF)
                addAction(Intent.ACTION_USER_PRESENT)
                addAction(Intent.ACTION_USER_UNLOCKED)
                addAction(AudioManager.RINGER_MODE_CHANGED_ACTION)
                addAction(Intent.ACTION_AIRPLANE_MODE_CHANGED)
                addAction(NotificationManager.ACTION_INTERRUPTION_FILTER_CHANGED)
                addAction("android.bluetooth.device.action.ACL_CONNECTED")
                addAction("android.bluetooth.device.action.ACL_DISCONNECTED")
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
            // Ignorar
        }

        try {
            connectivityManager = getSystemService(ConnectivityManager::class.java)
            val activeCaps = connectivityManager?.getNetworkCapabilities(connectivityManager?.activeNetwork)
            val initialWifi = activeCaps?.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) == true
            val initialCell = activeCaps?.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) == true
            val initialNetLabel = when {
                initialWifi -> "Wi-Fi"
                initialCell -> "Datos"
                else -> "Sin red"
            }
            IslandNotificationListener.updateState {
                it.copy(
                    wifiConnected = initialWifi,
                    wifiLabel = if (initialWifi) "Wi-Fi" else "",
                    networkTypeLabel = initialNetLabel
                )
            }
            connectivityManager?.registerDefaultNetworkCallback(networkCallback)
            isNetworkCallbackRegistered = true
        } catch (_: Exception) {
            // Ignorar
        }

        try {
            cameraManager = getSystemService(CameraManager::class.java)
            rearFlashCameraId = cameraManager?.cameraIdList?.firstOrNull { id ->
                val chars = cameraManager?.getCameraCharacteristics(id)
                chars?.get(CameraCharacteristics.FLASH_INFO_AVAILABLE) == true &&
                    chars.get(CameraCharacteristics.LENS_FACING) == CameraCharacteristics.LENS_FACING_BACK
            }
            rearFlashCameraId?.let { id ->
                val maxLvl = readTorchMaxLevel(id)
                IslandNotificationListener.updateState {
                    it.copy(
                        torchMaxLevel = maxLvl,
                        torchLevel = it.settings.torchIntensityLevel.coerceIn(1, maxLvl)
                    )
                }
            }
            cameraManager?.registerTorchCallback(torchCallback, mainHandler)
            cameraManager?.registerAvailabilityCallback(cameraAvailabilityCallback, mainHandler)
        } catch (_: Exception) {
            // Ignorar
        }

        try {
            audioManager = getSystemService(AudioManager::class.java)
            audioManager?.registerAudioRecordingCallback(recordingCallback, mainHandler)
        } catch (_: Exception) {
            // Ignorar
        }

        try {
            clipboardManager = getSystemService(ClipboardManager::class.java)
            clipboardManager?.addPrimaryClipChangedListener(clipboardListener)
        } catch (_: Exception) {
            // Ignorar
        }

        try {
            sensorManager = getSystemService(SensorManager::class.java)
            proximitySensor = sensorManager?.getDefaultSensor(Sensor.TYPE_PROXIMITY)
            if (proximitySensor != null && !isProximityRegistered) {
                sensorManager?.registerListener(proximityListener, proximitySensor, SensorManager.SENSOR_DELAY_NORMAL)
                isProximityRegistered = true
            }
        } catch (_: Exception) {
            // Ignorar si el equipo no expone sensor de proximidad
        }

        // Inicializar % de batería, RAM y estado REAL del candado al instante
        IslandNotificationListener.updateState {
            it.copy(
                batteryLevel = readBatteryPercent(),
                ramUsedPct = readRamUsedPercent(),
                isDeviceLocked = isKeyguardActuallyLocked()
            )
        }
    }

    private fun unregisterLocalMonitors() {
        fpsRunning = false
        try { Choreographer.getInstance().removeFrameCallback(frameCallback) } catch (_: Exception) {}
        if (isSystemReceiverRegistered) {
            try { unregisterReceiver(systemStateReceiver) } catch (_: Exception) {}
            isSystemReceiverRegistered = false
        }
        if (isNetworkCallbackRegistered) {
            try { connectivityManager?.unregisterNetworkCallback(networkCallback) } catch (_: Exception) {}
            isNetworkCallbackRegistered = false
        }
        if (isProximityRegistered) {
            try { sensorManager?.unregisterListener(proximityListener) } catch (_: Exception) {}
            isProximityRegistered = false
        }
        try {
            cameraManager?.unregisterTorchCallback(torchCallback)
            cameraManager?.unregisterAvailabilityCallback(cameraAvailabilityCallback)
        } catch (_: Exception) {}
        try { audioManager?.unregisterAudioRecordingCallback(recordingCallback) } catch (_: Exception) {}
        try { clipboardManager?.removePrimaryClipChangedListener(clipboardListener) } catch (_: Exception) {}
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_SHUTDOWN_ANIM) {
            if (!isShuttingDown) {
                isShuttingDown = true
                powerVisible.value = false
                IslandNotificationListener.updateState { it.copy(isExpanded = false) }
                mainHandler.postDelayed({ stopSelf() }, 320L)
            }
            return START_NOT_STICKY
        }
        isShuttingDown = false
        isLandscapeMode = resources.configuration.orientation == Configuration.ORIENTATION_LANDSCAPE
        if (!isLandscapeMode) {
            isFullscreenHidden.value = false
            IslandNotificationListener.updateState { it.copy(isFullscreenHidden = false) }
        }
        powerVisible.value = true
        if (overlayView == null) {
            attachOverlay()
        } else if (isViewLaidOut) {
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
            .setContentTitle("Nothing Notch v1.6.0 activo")
            .setContentText("Animaciones gota iPhone, portadas YouTube, modo cine y Gestor de IA")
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
        val hitPadTopPx = (HIT_PAD_TOP_DP * density).toInt()
        val userOffsetPx = (verticalOffsetDp * density).toInt()
        val desired = if (touchSafeMode) {
            statusBarHeightPx + (2 * density).toInt() - hitPadTopPx + userOffsetPx
        } else {
            // Centrar la cápsula visible directamente sobre el punch-hole de la cámara frontal
            targetCutoutCenterYPx - (pillHeightPx / 2) - hitPadTopPx + userOffsetPx
        }
        val minTopPx = -(hitPadTopPx + (14 * density).toInt())
        return desired.coerceAtLeast(minTopPx)
    }

    private fun reattachOverlayWindow() {
        if (!isRunning) return
        val a11yService = IslandAccessibilityService.instance
        val desiredType = if (a11yService != null) {
            WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY
        } else {
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
        }
        if (overlayView != null && attachedWindowType == desiredType) return

        overlayView?.let { oldView ->
            try { windowManager?.removeViewImmediate(oldView) } catch (_: Exception) {}
        }
        overlayView = null
        overlayParams = null
        hasAutoCalibratedScreenY = false
        isViewLaidOut = false
        attachOverlay()
    }

    private fun attachOverlay(forceAppOverlay: Boolean = false) {
        val a11yService = if (forceAppOverlay) null else IslandAccessibilityService.instance
        val useA11yOverlay = a11yService != null
        val targetWm = (if (useA11yOverlay) {
            a11yService?.getSystemService(WINDOW_SERVICE) as? WindowManager
        } else null) ?: (getSystemService(WINDOW_SERVICE) as WindowManager)
        windowManager = targetWm
        attachedWindowType = if (useA11yOverlay) {
            WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY
        } else {
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
        }
        val viewHostContext: Context = if (useA11yOverlay && a11yService != null) a11yService else this

        val metrics = targetWm.currentWindowMetrics
        val insets = metrics.windowInsets
        val cutout = insets.displayCutout
        val density = resources.displayMetrics.density
        val screenWidthDp = (metrics.bounds.width() / density).toInt()

        val safeCompactMaxDp = (screenWidthDp - 130).coerceIn(146, 224)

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
            attachedWindowType,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or
                WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS or
                WindowManager.LayoutParams.FLAG_WATCH_OUTSIDE_TOUCH or
                WindowManager.LayoutParams.FLAG_HARDWARE_ACCELERATED,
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

        val view = ComposeView(viewHostContext).apply {
            setViewTreeLifecycleOwner(this@NothingIslandOverlayService)
            setViewTreeSavedStateRegistryOwner(this@NothingIslandOverlayService)
            setOnTouchListener { _, event ->
                if (event.action == MotionEvent.ACTION_OUTSIDE) {
                    setOverlayFocusable(false)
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
                val visible by powerVisible
                val fsHidden by isFullscreenHidden
                val hideForVideo = state.settings.hideInFullscreenVideo && fsHidden && state.activeType != IslandActivityType.CALL
                val effectivePowerVisible = visible && !hideForVideo
                val ctx = LocalContext.current
                val materialAccent = if (state.settings.enableMaterialYou && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    dynamicDarkColorScheme(ctx).primary
                } else null

                NothingIslandRoot(
                    state = state,
                    powerVisible = effectivePowerVisible,
                    safeCompactMaxDp = safeCompactMaxDp,
                    materialAccent = materialAccent,
                    onTap = {
                        setOverlayFocusable(false)
                        val nowTap = SystemClock.elapsedRealtime()
                        val isDoubleTap = state.settings.allowGestures && (nowTap - lastTapRealtimeMs) < 280L
                        lastTapRealtimeMs = nowTap

                        if (isDoubleTap && state.activeType == IslandActivityType.IDLE && !state.isExpanded) {
                            executeConfiguredAction(state.settings.doubleTapAction)
                            return@NothingIslandRoot
                        }
                        if (state.isSwipedHidden) {
                            IslandNotificationListener.restoreFromSwipe()
                        } else if (state.isExpanded) {
                            IslandNotificationListener.updateState { it.copy(isExpanded = false) }
                            if (IslandNotificationListener.isTransientType(state.activeType)) {
                                IslandNotificationListener.scheduleAutoHide()
                            }
                        } else {
                            val currentState = IslandNotificationListener.islandState.value
                            val isDirectOpenLiveApp = currentState.settings.shortTapOpensApp &&
                                currentState.activeType in setOf(
                                    IslandActivityType.SPOTIFY,
                                    IslandActivityType.YOUTUBE,
                                    IslandActivityType.MUSIC,
                                    IslandActivityType.NAVIGATION,
                                    IslandActivityType.DELIVERY,
                                    IslandActivityType.CALL,
                                    IslandActivityType.TIMER,
                                    IslandActivityType.WORKOUT,
                                    IslandActivityType.TIKTOK,
                                    IslandActivityType.AI_ASSISTANT,
                                    IslandActivityType.DOWNLOAD,
                                    IslandActivityType.SPORTS,
                                    IslandActivityType.RECORDER
                                )
                            when {
                                currentState.activeType == IslandActivityType.IDLE && currentState.settings.showJellyBounceOnIdleTap -> {
                                    triggerHapticPulse()
                                    IslandNotificationListener.updateState {
                                        it.copy(
                                            jellyBounceSeq = it.jellyBounceSeq + 1L,
                                            isExpanded = true
                                        )
                                    }
                                }
                                isDirectOpenLiveApp -> {
                                    // Toque corto estilo iOS: abre directamente la app activa
                                    triggerHapticPulse()
                                    IslandNotificationListener.openActiveApp(ctx)
                                }
                                else -> {
                                    IslandNotificationListener.updateState { it.copy(isExpanded = true) }
                                }
                            }
                        }
                    },
                    onLongPress = {
                        triggerHapticPulse()
                        if (state.isSwipedHidden) {
                            IslandNotificationListener.restoreFromSwipe()
                        } else {
                            IslandNotificationListener.updateState { it.copy(isExpanded = !it.isExpanded) }
                        }
                    },
                    onSwipe = { direction ->
                        if (!state.settings.allowGestures) return@NothingIslandRoot
                        if (state.isSwipedHidden) {
                            if (direction != state.swipeHiddenSide) {
                                IslandNotificationListener.restoreFromSwipe()
                            }
                            return@NothingIslandRoot
                        }
                        // Si hay 2 tareas activas (isla dividida), deslizar intercambia cuál es la principal
                        if (state.settings.allowSplitIsland && state.secondary != null && !state.isExpanded) {
                            triggerHapticPulse()
                            IslandNotificationListener.swapSecondaryActivity()
                            return@NothingIslandRoot
                        }
                        if (direction < 0 && state.settings.swipeLeftAction != "hide") {
                            executeConfiguredAction(state.settings.swipeLeftAction)
                            return@NothingIslandRoot
                        }
                        if (state.activeType != IslandActivityType.IDLE) {
                            IslandNotificationListener.hideBySwipe(direction)
                        }
                    },
                    onSwapSecondary = { IslandNotificationListener.swapSecondaryActivity() },
                    onSwapSecondaryExpand = {
                        triggerHapticPulse()
                        IslandNotificationListener.swapSecondaryActivity()
                        IslandNotificationListener.updateState { it.copy(isExpanded = true) }
                    },
                    onDismiss = {
                        setOverlayFocusable(false)
                        IslandNotificationListener.clearActiveNotification()
                    },
                    onToggleCallMute = { IslandNotificationListener.toggleCallMute(ctx) },
                    onEndCall = { IslandNotificationListener.endCall() },
                    onToggleTimer = { IslandNotificationListener.toggleTimerRunning() },
                    onOpenApp = { IslandNotificationListener.openActiveApp(ctx) },
                    onOpenPopup = { IslandNotificationListener.openActiveAppInPopup(ctx) },
                    onToggleDnd = { toggleDnd() },
                    onRequestInputFocus = { focused -> setOverlayFocusable(focused) },
                    onSendReply = { text ->
                        setOverlayFocusable(false)
                        IslandNotificationListener.sendQuickReply(ctx, text)
                    }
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
                        windowManager?.updateViewLayout(view, params)
                    } catch (_: IllegalArgumentException) {}
                }
                view.viewTreeObserver.removeOnGlobalLayoutListener(this)
            }
        })

        overlayView = view
        try {
            targetWm.addView(view, params)
        } catch (_: Exception) {
            overlayView = null
            overlayParams = null
            if (useA11yOverlay && !forceAppOverlay) {
                attachOverlay(forceAppOverlay = true)
                return
            }
            return
        }

        // Detectar modo pantalla completa / video inmersivo de forma segura (sin falsos positivos en inicio o Nothing Notch)
        isLandscapeMode = resources.configuration.orientation == Configuration.ORIENTATION_LANDSCAPE
        hasSeenStatusBarVisible = false
        view.setOnApplyWindowInsetsListener { v, winInsets ->
            val fgPkg = IslandAccessibilityService.currentForegroundPackage.lowercase()
            val isSafeUi = isAlwaysVisiblePackage(fgPkg)
            val rot = try { v.display?.rotation } catch (_: Exception) { null }
            val landscapeNow = isLandscapeMode ||
                rot == android.view.Surface.ROTATION_90 ||
                rot == android.view.Surface.ROTATION_270
            val statusVis = winInsets.isVisible(WindowInsets.Type.statusBars())
            val navVis = winInsets.isVisible(WindowInsets.Type.navigationBars())
            if (statusVis) {
                hasSeenStatusBarVisible = true
            }
            val genuinePortraitImmersive = hasSeenStatusBarVisible && !isSafeUi && !statusVis && !navVis
            val hidden = landscapeNow || genuinePortraitImmersive
            if (isFullscreenHidden.value != hidden) {
                isFullscreenHidden.value = hidden
                IslandNotificationListener.updateState {
                    it.copy(
                        isFullscreenHidden = hidden,
                        isExpanded = if (hidden) false else it.isExpanded
                    )
                }
            }
            winInsets
        }

        // Disparar animación de encendido (extensión suave hacia ambos lados)
        mainHandler.post {
            if (!isShuttingDown) {
                powerVisible.value = true
                IslandNotificationListener.updateState { it.copy(screenWakeSeq = it.screenWakeSeq + 1L) }
            }
        }
    }

    private fun isAlwaysVisiblePackage(pkgLower: String): Boolean {
        if (pkgLower.isBlank()) return true
        return pkgLower == packageName.lowercase() ||
            pkgLower == "com.android.settings" ||
            pkgLower == "com.nothing.launcher" ||
            pkgLower == "com.google.android.apps.nexuslauncher" ||
            pkgLower.contains("launcher")
    }

    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        isLandscapeMode = newConfig.orientation == Configuration.ORIENTATION_LANDSCAPE
        val nextHidden = isLandscapeMode
        if (isFullscreenHidden.value != nextHidden) {
            isFullscreenHidden.value = nextHidden
            IslandNotificationListener.updateState {
                it.copy(
                    isFullscreenHidden = nextHidden,
                    isExpanded = if (nextHidden) false else it.isExpanded
                )
            }
        }
        if (isLandscapeMode && IslandNotificationListener.islandState.value.isExpanded) {
            IslandNotificationListener.updateState { it.copy(isExpanded = false) }
        }
    }

    private fun observeOverlayUpdates() {
        serviceScope.launch {
            IslandNotificationListener.islandState
                .map { it.settings }
                .map { s -> listOf(s.verticalOffsetDp, s.horizontalOffsetDp, s.compactHeightDp, if (s.touchSafeMode) 1 else 0) }
                .distinctUntilChanged()
                .collect { values ->
                    updateOverlayPosition(values[0], values[1], values[2], values[3] == 1)
                }
        }

        // Activar FPS + RAM solo cuando el Gaming HUD o el panel expandido esté visible (ahorro total de batería)
        serviceScope.launch {
            IslandNotificationListener.islandState
                .map { it.activeType == IslandActivityType.GAMING || (it.isExpanded && it.settings.enableGamingHud) }
                .distinctUntilChanged()
                .collect { needMetrics ->
                    if (needMetrics && !fpsRunning) {
                        fpsRunning = true
                        fpsFrameCount = 0
                        fpsWindowStartNs = 0L
                        Choreographer.getInstance().postFrameCallback(frameCallback)
                    } else if (!needMetrics && fpsRunning) {
                        fpsRunning = false
                        Choreographer.getInstance().removeFrameCallback(frameCallback)
                    }
                }
        }

        serviceScope.launch {
            var lastWeatherReminderMs = SystemClock.elapsedRealtime()
            while (true) {
                delay(1000L)
                val s = IslandNotificationListener.islandState.value

                // 1. Sincronizar candado REAL cada segundo si está bloqueado (impide candado pegado en Nothing OS)
                if (s.isDeviceLocked) {
                    val lockedNow = isKeyguardActuallyLocked()
                    if (!lockedNow) {
                        triggerHapticPulse()
                        IslandNotificationListener.updateState {
                            it.copy(isDeviceLocked = false, unlockSeq = it.unlockSeq + 1L)
                        }
                    }
                }

                // 2. RAM cada ~3s cuando está expandido o en Gaming
                if ((s.activeType == IslandActivityType.GAMING || s.isExpanded) && (SystemClock.elapsedRealtime() % 3000L) < 1000L) {
                    IslandNotificationListener.updateState { it.copy(ramUsedPct = readRamUsedPercent()) }
                }

                // 3. Recordatorio periódico del clima local (100% offline: reutiliza la última notificación del clima)
                val reminderMin = s.settings.weatherReminderMinutes
                if (reminderMin > 0 && s.settings.allowWeather && s.lastWeatherTemp.isNotBlank()) {
                    val now = SystemClock.elapsedRealtime()
                    if ((now - lastWeatherReminderMs) >= reminderMin * 60_000L) {
                        if (IslandNotificationListener.showWeatherReminder()) {
                            lastWeatherReminderMs = now
                        }
                    }
                }
            }
        }

        // Monitor de orientación horizontal y pantalla completa real usando rootWindowInsets del overlay (evita falsos ocultamientos de currentWindowMetrics en Nothing OS)
        serviceScope.launch {
            while (true) {
                delay(1000L)
                val v = overlayView ?: continue
                val cfgLandscape = resources.configuration.orientation == Configuration.ORIENTATION_LANDSCAPE
                val rot = try { v.display?.rotation } catch (_: Exception) { null }
                val landscapeNow = cfgLandscape ||
                    rot == android.view.Surface.ROTATION_90 ||
                    rot == android.view.Surface.ROTATION_270
                isLandscapeMode = landscapeNow

                val fgPkg = IslandAccessibilityService.currentForegroundPackage.lowercase()
                val isSafeUi = isAlwaysVisiblePackage(fgPkg)
                val rInsets = try { v.rootWindowInsets } catch (_: Exception) { null }
                val statusVis = rInsets?.isVisible(WindowInsets.Type.statusBars())
                val navVis = rInsets?.isVisible(WindowInsets.Type.navigationBars())
                if (statusVis == true) {
                    hasSeenStatusBarVisible = true
                }
                val portraitImmersive = hasSeenStatusBarVisible && !isSafeUi && statusVis == false && navVis == false
                val nextHidden = landscapeNow || portraitImmersive
                if (isFullscreenHidden.value != nextHidden) {
                    isFullscreenHidden.value = nextHidden
                    IslandNotificationListener.updateState {
                        it.copy(
                            isFullscreenHidden = nextHidden,
                            isExpanded = if (nextHidden) false else it.isExpanded
                        )
                    }
                }
            }
        }

        // Watchdog anti-llamada fantasma: solo limpia si NO existe notificación CallStyle viva ni audio activo
        serviceScope.launch {
            var idleChecks = 0
            while (true) {
                delay(1200L)
                val s = IslandNotificationListener.islandState.value
                if (s.activeType == IslandActivityType.CALL) {
                    val elapsed = if (s.callStartRealtimeMs > 0L) SystemClock.elapsedRealtime() - s.callStartRealtimeMs else 0L
                    val mode = try { audioManager?.mode ?: AudioManager.MODE_NORMAL } catch (_: Exception) { AudioManager.MODE_NORMAL }
                    val inAudioCall = mode == AudioManager.MODE_IN_CALL ||
                        mode == AudioManager.MODE_IN_COMMUNICATION ||
                        mode == AudioManager.MODE_RINGTONE
                    val hasLiveNotif = IslandNotificationListener.hasLiveCallNotification(s.packageName)
                    if (!inAudioCall && !hasLiveNotif && elapsed > 5000L) {
                        idleChecks++
                        if (idleChecks >= 2) {
                            idleChecks = 0
                            IslandNotificationListener.clearCallIfActive()
                        }
                    } else {
                        idleChecks = 0
                    }
                } else {
                    idleChecks = 0
                }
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

        if (abs(params.x - desiredXPx) >= 2 || abs(deltaY) >= 2) {
            params.x = desiredXPx
            if (abs(deltaY) >= 2) params.y += deltaY
            try {
                windowManager?.updateViewLayout(view, params)
            } catch (_: IllegalArgumentException) {}
        }
    }

    override fun onDestroy() {
        isRunning = false
        if (activeInstanceRef?.get() === this) {
            activeInstanceRef = null
        }
        unregisterLocalMonitors()
        serviceScope.cancel()
        overlayView?.let {
            try { windowManager?.removeViewImmediate(it) } catch (_: Exception) {}
        }
        overlayView = null
        overlayParams = null
        windowManager = null
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_DESTROY)
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null
}

@Composable
fun NothingIslandRoot(
    state: IslandState,
    powerVisible: Boolean,
    safeCompactMaxDp: Int,
    materialAccent: Color?,
    onTap: () -> Unit,
    onLongPress: () -> Unit,
    onSwipe: (Int) -> Unit,
    onSwapSecondary: () -> Unit,
    onSwapSecondaryExpand: () -> Unit = onSwapSecondary,
    onDismiss: () -> Unit,
    onToggleCallMute: () -> Unit,
    onEndCall: () -> Unit,
    onToggleTimer: () -> Unit,
    onOpenApp: () -> Unit,
    onOpenPopup: () -> Unit,
    onToggleDnd: () -> Unit,
    onRequestInputFocus: (Boolean) -> Unit,
    onSendReply: (String) -> Unit
) {
    val settings = state.settings
    val showSecondaryBubble =
        powerVisible && !state.isExpanded && !state.isSwipedHidden && settings.allowSplitIsland && state.secondary != null
    var dragAccum by remember { mutableFloatStateOf(0f) }

    val enableSwipeGesture = powerVisible && settings.allowGestures && !state.isExpanded && state.activeType != IslandActivityType.IDLE
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        modifier = Modifier
            .padding(top = 6.dp, bottom = 10.dp)
            .then(
                if (enableSwipeGesture) {
                    Modifier.pointerInput(state.isSwipedHidden, state.activeType) {
                        detectHorizontalDragGestures(
                            onDragStart = { dragAccum = 0f },
                            onDragEnd = {
                                if (abs(dragAccum) > 72f) {
                                    onSwipe(if (dragAccum > 0f) 1 else -1)
                                }
                                dragAccum = 0f
                            },
                            onDragCancel = { dragAccum = 0f },
                            onHorizontalDrag = { _, dragAmount -> dragAccum += dragAmount }
                        )
                    }
                } else Modifier
            )
    ) {
        NothingIslandCapsule(
            state = state,
            powerVisible = powerVisible,
            safeCompactMaxDp = if (showSecondaryBubble) (safeCompactMaxDp - 34).coerceAtLeast(116) else safeCompactMaxDp,
            materialAccent = materialAccent,
            onTap = onTap,
            onLongPress = onLongPress,
            onDismiss = onDismiss,
            onToggleCallMute = onToggleCallMute,
            onEndCall = onEndCall,
            onToggleTimer = onToggleTimer,
            onOpenApp = onOpenApp,
            onOpenPopup = onOpenPopup,
            onToggleDnd = onToggleDnd,
            onRequestInputFocus = onRequestInputFocus,
            onSendReply = onSendReply
        )

        if (showSecondaryBubble && state.secondary != null) {
            SecondaryActivityBubble(
                secondary = state.secondary,
                heightDp = settings.compactHeightDp.coerceIn(24, 34),
                showCoverArt = settings.showCoverArt,
                showBorder = settings.showBorder,
                materialAccent = materialAccent,
                onClick = onSwapSecondary,
                onLongClick = onSwapSecondaryExpand
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun SecondaryActivityBubble(
    secondary: SecondaryActivity,
    heightDp: Int,
    showCoverArt: Boolean,
    showBorder: Boolean,
    materialAccent: Color?,
    onClick: () -> Unit,
    onLongClick: () -> Unit = onClick
) {
    val accent = accentColorFor(secondary.type, secondary.navDirection, materialAccent)
    val cover = if (showCoverArt) secondary.coverArt else null

    Box(
        modifier = Modifier
            .size(heightDp.dp)
            .clip(CircleShape)
            .background(Color.Black)
            .border(1.dp, if (showBorder) accent.copy(alpha = 0.65f) else Color.Transparent, CircleShape)
            .combinedClickable(
                onClick = onClick,
                onLongClick = onLongClick
            ),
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
            CompactActivityIcon(secondary.type, secondary.navDirection, "", accent)
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun NothingIslandCapsule(
    state: IslandState,
    powerVisible: Boolean,
    safeCompactMaxDp: Int,
    materialAccent: Color?,
    onTap: () -> Unit,
    onLongPress: () -> Unit,
    onDismiss: () -> Unit,
    onToggleCallMute: () -> Unit,
    onEndCall: () -> Unit,
    onToggleTimer: () -> Unit,
    onOpenApp: () -> Unit,
    onOpenPopup: () -> Unit,
    onToggleDnd: () -> Unit,
    onRequestInputFocus: (Boolean) -> Unit,
    onSendReply: (String) -> Unit
) {
    val settings = state.settings
    val isIdle = state.activeType == IslandActivityType.IDLE || state.isSwipedHidden
    val showDefaultBar = state.activeType == IslandActivityType.IDLE && !state.isSwipedHidden && !state.isExpanded && settings.enableDefaultNotifBar
    val isMedia = IslandNotificationListener.isMediaType(state.activeType)
    val isYouTube = state.activeType == IslandActivityType.YOUTUBE
    val isAI = state.activeType == IslandActivityType.AI_ASSISTANT
    val compactHeightDp = settings.compactHeightDp.coerceIn(24, 40)

    // Animación de encendido/apagado: se extiende ampliamente hacia los lados al encender y se contrae a un punto al apagar
    val powerProgress by animateFloatAsState(
        targetValue = if (powerVisible) 1f else 0f,
        animationSpec = if (powerVisible) {
            spring(dampingRatio = 0.66f, stiffness = 260f)
        } else {
            tween(durationMillis = 240)
        },
        label = "powerProgress"
    )

    // Curva elástica fluida estilo iPhone Dynamic Island (con rebote sutil en gota)
    val springSpecDp = when {
        !settings.bouncyAnimation -> spring<androidx.compose.ui.unit.Dp>(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessMedium
        )
        state.isExpanded -> spring<androidx.compose.ui.unit.Dp>(
            dampingRatio = 0.72f,
            stiffness = 380f
        )
        state.activeType == IslandActivityType.APP_CLOSE -> spring<androidx.compose.ui.unit.Dp>(
            dampingRatio = 0.56f,
            stiffness = 460f
        )
        else -> spring<androidx.compose.ui.unit.Dp>(
            dampingRatio = 0.76f,
            stiffness = 440f
        )
    }

    // Declarar showUnlockFlash ANTES de targetCompactWidth (corrige error de compilación Kotlin)
    var showUnlockFlash by remember { mutableStateOf(false) }

    val safeCameraGapDp = settings.cameraGapDp.coerceIn(26, 52)
    val targetCompactWidth = when {
        state.isSwipedHidden -> 50.dp
        state.activeType == IslandActivityType.APP_CLOSE -> 68.dp
        showDefaultBar -> {
            val extra = (if (settings.defaultBarShowBattery) 36 else 0) +
                (if (settings.defaultBarShowBluetooth && state.bluetoothConnected) 16 else 0) +
                (if (state.hotspotActive) 16 else 0) +
                (if (state.isDeviceLocked || showUnlockFlash) 12 else 0)
            // Ancho calculado con espacio real para la cámara frontal -> la hora NUNCA se oculta detrás del lente
            minOf(114 + safeCameraGapDp + extra, safeCompactMaxDp + 52).dp
        }
        isIdle -> settings.idleWidthDp.coerceIn(32, 96).dp
        state.activeType == IslandActivityType.GAMING -> minOf(210, safeCompactMaxDp + 20).dp
        state.activeType == IslandActivityType.APP_LAUNCH -> minOf(202, safeCompactMaxDp + 22).dp
        state.activeType == IslandActivityType.CONNECTIVITY && state.systemBadge in setOf("EARBUDS", "BT_ON") -> minOf(190, safeCompactMaxDp + 16).dp
        state.activeType == IslandActivityType.POMODORO || state.activeType == IslandActivityType.WORKOUT || state.activeType == IslandActivityType.DOWNLOAD -> minOf(184, safeCompactMaxDp + 14).dp
        else -> minOf(settings.compactWidthDp.coerceIn(116, 204), safeCompactMaxDp).dp
    }
    val desiredWidth = if (state.isExpanded && !state.isSwipedHidden) 334.dp else targetCompactWidth
    val effectiveTargetWidth = lerp(18.dp, desiredWidth, powerProgress.coerceIn(0f, 1.05f))
    val targetCorner = if (state.isExpanded && !state.isSwipedHidden) {
        settings.expandedCornerDp.coerceIn(14, 28).dp
    } else {
        (compactHeightDp / 2f).dp
    }

    val animatedWidth by animateDpAsState(targetValue = effectiveTargetWidth, animationSpec = springSpecDp, label = "islandW")
    val animatedCorner by animateDpAsState(targetValue = targetCorner, animationSpec = springSpecDp, label = "islandR")

    val pulseScaleX = remember { Animatable(1f) }
    val pulseScaleY = remember { Animatable(1f) }
    val dropletOffsetY = remember { Animatable(0f) }
    val swallowProgress = remember { Animatable(0f) }

    // Rebote elástico en eventos nuevos
    LaunchedEffect(state.eventSeq) {
        if (state.eventSeq > 0L && !state.isExpanded && !isIdle && powerVisible) {
            pulseScaleX.snapTo(0.92f)
            pulseScaleY.snapTo(0.92f)
            pulseScaleX.animateTo(1f, spring(dampingRatio = 0.62f, stiffness = 460f))
            pulseScaleY.animateTo(1f, spring(dampingRatio = 0.68f, stiffness = 460f))
        }
    }

    // Efecto rebote tipo gelatina al tocar la isla vacía
    LaunchedEffect(state.jellyBounceSeq) {
        if (state.jellyBounceSeq > 0L && powerVisible) {
            pulseScaleX.snapTo(1.13f)
            pulseScaleY.snapTo(0.87f)
            pulseScaleX.animateTo(1f, spring(dampingRatio = 0.42f, stiffness = 480f))
            pulseScaleY.animateTo(1f, spring(dampingRatio = 0.42f, stiffness = 480f))
        }
    }

    // Efecto Actividad en Vivo (Live Activity tuck-in): la ventana se encoge dentro de la isla
    LaunchedEffect(state.liveActivityTuckSeq) {
        if (state.liveActivityTuckSeq > 0L && powerVisible) {
            pulseScaleX.snapTo(1.18f)
            pulseScaleY.snapTo(1.30f)
            dropletOffsetY.snapTo(8f)
            pulseScaleX.animateTo(0.94f, tween(130))
            pulseScaleY.animateTo(0.90f, tween(130))
            dropletOffsetY.animateTo(-2f, tween(130))
            pulseScaleX.animateTo(1f, spring(dampingRatio = 0.50f, stiffness = 420f))
            pulseScaleY.animateTo(1f, spring(dampingRatio = 0.50f, stiffness = 420f))
            dropletOffsetY.animateTo(0f, spring(dampingRatio = 0.60f, stiffness = 400f))
        }
    }

    // Efecto "se come la app": la isla abre la boca hacia abajo, succiona el icono y traga
    LaunchedEffect(state.dropletSeq) {
        if (state.dropletSeq > 0L && powerVisible && state.liveActivityTuckSeq == 0L) {
            swallowProgress.snapTo(0f)
            pulseScaleX.snapTo(0.86f)
            pulseScaleY.snapTo(1.48f)
            dropletOffsetY.snapTo(12f)
            swallowProgress.animateTo(1f, tween(340))
            pulseScaleX.animateTo(1.24f, tween(110))
            pulseScaleY.animateTo(0.78f, tween(110))
            dropletOffsetY.animateTo(-4f, tween(110))
            pulseScaleX.animateTo(1f, spring(dampingRatio = 0.56f, stiffness = 420f))
            pulseScaleY.animateTo(1f, spring(dampingRatio = 0.56f, stiffness = 420f))
            dropletOffsetY.animateTo(0f, spring(dampingRatio = 0.62f, stiffness = 380f))
        } else if (state.dropletSeq > 0L && powerVisible) {
            swallowProgress.snapTo(0f)
            swallowProgress.animateTo(1f, tween(280))
        }
    }

    // Efecto extensión lateral limpia al encender pantalla
    LaunchedEffect(state.screenWakeSeq) {
        if (state.screenWakeSeq > 0L && powerVisible) {
            pulseScaleX.snapTo(0.65f)
            pulseScaleY.snapTo(0.9f)
            pulseScaleX.animateTo(1f, spring(dampingRatio = 0.64f, stiffness = 280f))
            pulseScaleY.animateTo(1f, spring(dampingRatio = 0.72f, stiffness = 340f))
        }
    }

    // Animación de candado abriéndose al desbloquear -> luego desaparece por completo (NUNCA se queda pegado)
    LaunchedEffect(state.unlockSeq) {
        if (state.unlockSeq > 0L) {
            showUnlockFlash = true
            pulseScaleX.snapTo(0.94f)
            pulseScaleY.snapTo(1.08f)
            pulseScaleX.animateTo(1f, spring(dampingRatio = 0.56f, stiffness = 380f))
            pulseScaleY.animateTo(1f, spring(dampingRatio = 0.56f, stiffness = 380f))
            delay(1050L)
            showUnlockFlash = false
        }
    }

    // Seguridad extra: si el teléfono reporta estar desbloqueado, asegurar que el candado se oculte
    LaunchedEffect(state.isDeviceLocked) {
        if (!state.isDeviceLocked && showUnlockFlash) {
            delay(1050L)
            showUnlockFlash = false
        }
    }

    val isMono = settings.monochromeFocus
    val privacyAlert = settings.allowPrivacyDots && (state.privacyCamActive || state.privacyMicActive)
    // Solo animar pulso iridiscente cuando realmente hay IA, privacidad o actividad reproduciéndose (NO cuando está quieto/pausado)
    val shouldAnimateLed = !isIdle && (isAI || privacyAlert || (isMedia && state.isPlaying) || (settings.enableEdgeLed && !showDefaultBar && !isMedia))
    val infiniteTransition = rememberInfiniteTransition(label = "led")
    val siriShift by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(2400, easing = LinearEasing), RepeatMode.Reverse),
        label = "siri"
    )
    val effectiveShift = if (shouldAnimateLed) siriShift else 0.25f

    val hideSensitive = state.isDeviceLocked && settings.hideContentOnLockScreen
    val accentColor = accentColorFor(state.activeType, state.navDirection, materialAccent, monochrome = isMono)
    val shape = RoundedCornerShape(animatedCorner)
    val coverBitmap = if (settings.showCoverArt || state.activeType == IslandActivityType.APP_LAUNCH || state.activeType == IslandActivityType.APP_CLOSE) state.coverArt else null
    val showPomodoroRing = state.pomodoroRunning || state.activeType == IslandActivityType.POMODORO
    val pomodoroProgress = if (state.pomodoroTotalSec > 0) {
        (state.pomodoroRemainingSec.toFloat() / state.pomodoroTotalSec.toFloat()).coerceIn(0f, 1f)
    } else 0f

    val borderBrush: Brush = when {
        privacyAlert -> SolidColor(NothingColors.NothingRed.copy(alpha = 0.65f + (effectiveShift * 0.30f)))
        isMono -> SolidColor(if (state.isExpanded) Color(0xFF3E3E46) else if (isIdle && !showDefaultBar) Color.Transparent else Color(0xFF2D2D35))
        isAI -> Brush.linearGradient(
            colors = listOf(
                Color(0xFF38BDF8),
                Color(0xFFA855F7),
                Color(0xFFEC4899),
                Color(0xFF22D3EE)
            ),
            start = Offset(effectiveShift * 300f, 0f),
            end = Offset((1f - effectiveShift) * 300f + 120f, 80f)
        )
        !settings.showBorder -> SolidColor(Color.Transparent)
        state.isSwipedHidden -> SolidColor(Color(0xFF2B2B33))
        state.isExpanded -> SolidColor(if (settings.enableEdgeLed) accentColor.copy(alpha = 0.42f) else Color(0xFF2D2D36))
        showDefaultBar -> SolidColor(Color(0xFF2A2A32))
        isIdle -> SolidColor(Color.Transparent)
        isMedia && !state.isPlaying -> SolidColor(Color(0xFF2C2C34))
        settings.enableEdgeLed -> SolidColor(accentColor.copy(alpha = 0.38f + (effectiveShift * 0.30f)))
        else -> SolidColor(accentColor.copy(alpha = 0.25f))
    }

    Box(
        modifier = Modifier
            .graphicsLayer {
                alpha = powerProgress.coerceIn(0f, 1f)
                scaleX = pulseScaleX.value
                scaleY = pulseScaleY.value
                translationY = dropletOffsetY.value
            }
            .width(animatedWidth)
            .widthIn(max = 346.dp)
            .clip(shape)
            .background(Color.Black)
            .border(if (isAI && !isMono) 1.5.dp else 1.dp, borderBrush, shape)
            .combinedClickable(
                enabled = powerVisible && powerProgress > 0.2f,
                onClick = onTap,
                onLongClick = onLongPress
            )
    ) {
        if (powerProgress < 0.08f) return@Box

            val ambientBrush: Brush = if (isMedia && state.isExpanded && !isMono) {
                Brush.verticalGradient(
                    colors = listOf(accentColor.copy(alpha = 0.16f), Color.Transparent)
                )
            } else {
                SolidColor(Color.Transparent)
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(ambientBrush)
                    .then(
                        if (state.isExpanded && !state.isSwipedHidden) {
                            Modifier.padding(horizontal = 14.dp, vertical = 12.dp)
                        } else {
                            Modifier
                                .height(compactHeightDp.dp)
                                .padding(horizontal = if (isIdle && !showDefaultBar) 6.dp else 10.dp)
                        }
                    ),
                contentAlignment = Alignment.Center
            ) {
                val contentKey = when {
                    state.isSwipedHidden -> "hidden"
                    state.isExpanded -> "expanded_${state.activeType}_${state.contextualActionType}"
                    showDefaultBar -> "default_bar_${state.isDeviceLocked}_${showUnlockFlash}_${settings.defaultBarShowBattery}_${settings.defaultBarShowBluetooth}"
                    else -> "compact_${state.activeType}_${state.isPlaying}_${coverBitmap != null}_${state.privacyCamActive}_${state.privacyMicActive}_${state.aiProvider}_${state.appLabel}_${state.systemBadge}"
                }

            AnimatedContent(
                targetState = contentKey,
                transitionSpec = {
                    fadeIn(tween(150, delayMillis = 35)).togetherWith(fadeOut(tween(65)))
                },
                label = "islandContent"
            ) { _ ->
                when {
                    state.isSwipedHidden -> {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(Modifier.size(6.dp).clip(CircleShape).background(accentColor.copy(alpha = 0.85f)))
                        }
                    }

                    showDefaultBar -> {
                        DefaultStatusBarPill(
                            state = state,
                            accentColor = materialAccent ?: NothingColors.NothingRed,
                            cameraGapDp = safeCameraGapDp,
                            showUnlockFlash = showUnlockFlash
                        )
                    }

                    !state.isExpanded && isIdle -> {
                        if (state.isDeviceLocked || showUnlockFlash) {
                            AnimatedPadlockIcon(
                                isLocked = state.isDeviceLocked && !showUnlockFlash,
                                tint = if (showUnlockFlash) Color(0xFF22C55E) else NothingColors.OffWhite,
                                sizeDp = 13
                            )
                        } else if (settings.allowPrivacyDots && (state.privacyCamActive || state.privacyMicActive)) {
                            Box(Modifier.size(6.dp).clip(CircleShape).background(NothingColors.NothingRed))
                        }
                    }

                    !state.isExpanded -> {
                        CompactActiveRow(
                            state = state,
                            isMedia = isMedia,
                            isYouTube = isYouTube,
                            isAI = isAI,
                            accentColor = accentColor,
                            coverBitmap = coverBitmap,
                            cameraGapDp = settings.cameraGapDp.coerceIn(20, 48),
                            showPrivacyDots = settings.allowPrivacyDots,
                            swallowProgress = swallowProgress.value
                        )
                    }

                state.isExpanded && state.activeType == IslandActivityType.IDLE -> {
                    IdleStatusCard(state = state, onDismiss = onTap, onToggleDnd = onToggleDnd)
                }

                else -> {
                    ExpandedIslandContent(
                        state = state,
                        isMedia = isMedia,
                        isYouTube = isYouTube,
                        isAI = isAI,
                        hideSensitive = hideSensitive,
                        accentColor = accentColor,
                        coverBitmap = coverBitmap,
                        onDismiss = onDismiss,
                        onToggleCallMute = onToggleCallMute,
                        onEndCall = onEndCall,
                        onToggleTimer = onToggleTimer,
                        onOpenApp = onOpenApp,
                        onOpenPopup = onOpenPopup,
                        onToggleDnd = onToggleDnd,
                        onRequestInputFocus = onRequestInputFocus,
                        onSendReply = onSendReply
                    )
                }
            }
        }
        }

        // Barra ambiental inferior para Focus Pomodoro o Ejercicio activo
        val showWorkoutBar = !showPomodoroRing && (state.workoutRunning || state.activeType == IslandActivityType.WORKOUT)
        if ((showPomodoroRing || showWorkoutBar) && !state.isSwipedHidden) {
            val barProgress = if (showPomodoroRing) pomodoroProgress else ((state.workoutElapsedSec % 60) / 60f).coerceIn(0.06f, 1f)
            val barColor = when {
                isMono -> NothingColors.OffWhite
                showWorkoutBar -> Color(0xFF22C55E)
                else -> NothingColors.NothingRed
            }
            Box(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .fillMaxWidth()
                    .height(2.dp)
                    .background(Color(0x22FFFFFF))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(barProgress)
                        .height(2.dp)
                        .background(barColor)
                )
            }
        }
    }
}

@Composable
private fun DefaultStatusBarPill(
    state: IslandState,
    accentColor: Color,
    cameraGapDp: Int = 36,
    showUnlockFlash: Boolean = false
) {
    var clockText by remember { mutableStateOf(formatClock()) }
    LaunchedEffect(Unit) {
        while (true) {
            clockText = formatClock()
            delay(15_000L)
        }
    }

    // Diseño de 3 columnas con espacio real para la cámara frontal -> la hora NUNCA se corta ni queda atrás del lente
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (state.isDeviceLocked || showUnlockFlash) {
                    AnimatedPadlockIcon(
                        isLocked = state.isDeviceLocked && !showUnlockFlash,
                        tint = if (showUnlockFlash) Color(0xFF22C55E) else NothingColors.OffWhite,
                        sizeDp = 11
                    )
                } else {
                    Box(Modifier.size(4.5.dp).clip(CircleShape).background(NothingColors.NothingRed))
                }
                Text(
                    text = if (showUnlockFlash) "LISTO" else clockText,
                    color = if (showUnlockFlash) Color(0xFF86EFAC) else NothingColors.OffWhite,
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    fontFamily = FontFamily.Monospace,
                    letterSpacing = 0.2.sp,
                    maxLines = 1,
                    softWrap = false
                )
            }
        }

        // Reserva real de la cámara frontal
        Spacer(modifier = Modifier.width(cameraGapDp.dp))

        Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterEnd) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (state.settings.allowPrivacyDots) {
                    if (state.privacyCamActive) Box(Modifier.size(5.dp).clip(CircleShape).background(Color(0xFF22C55E)))
                    if (state.privacyMicActive) Box(Modifier.size(5.dp).clip(CircleShape).background(Color(0xFFF97316)))
                }
                Icon(
                    imageVector = if (state.wifiConnected) Icons.Default.Wifi else Icons.Default.WifiOff,
                    contentDescription = if (state.wifiConnected) "Wi-Fi activo" else "Sin Wi-Fi",
                    tint = if (state.wifiConnected) NothingColors.OffWhite else NothingColors.MutedGray,
                    modifier = Modifier.size(12.dp)
                )
                if (state.settings.defaultBarShowBluetooth && state.bluetoothConnected) {
                    Icon(Icons.Default.Bluetooth, "Bluetooth", tint = Color(0xFF60A5FA), modifier = Modifier.size(12.dp))
                }
                if (state.hotspotActive) {
                    Icon(Icons.Default.WifiTethering, "Hotspot", tint = Color(0xFF38BDF8), modifier = Modifier.size(12.dp))
                }
                if (state.settings.defaultBarShowBattery) {
                    val batColor = when {
                        state.isCharging -> Color(0xFF22C55E)
                        state.batteryLevel in 0..20 -> accentColor
                        else -> NothingColors.OffWhite
                    }
                    val batText = if (state.batteryLevel >= 0) "${state.batteryLevel}%" else "--%"
                    Text(
                        text = batText,
                        color = batColor,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }
        }
    }
}

@Composable
private fun IdleStatusCard(
    state: IslandState,
    onDismiss: () -> Unit,
    onToggleDnd: () -> Unit
) {
    val ctx = LocalContext.current
    val clockText = remember { formatClock() }
    val isMono = state.settings.monochromeFocus

    val dateLabel = remember {
        SimpleDateFormat("EEE d MMM", Locale("es", "ES")).format(Date()).uppercase()
    }
    val aiLabel = when (state.settings.preferredAI.lowercase()) {
        "gemini" -> "Gemini"
        "chatgpt" -> "ChatGPT"
        "claude" -> "Claude"
        "perplexity" -> "Perplexity"
        "copilot" -> "Copilot"
        "deepseek" -> "DeepSeek"
        "grok" -> "Grok"
        else -> "IA"
    }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        // Tarjeta limpia estilo Nothing OS: hora grande + fecha + Wi-Fi/batería + icono directo de IA + cerrar (×)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                    Box(Modifier.size(6.dp).clip(CircleShape).background(NothingColors.NothingRed))
                    Text(
                        text = clockText,
                        color = NothingColors.OffWhite,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace,
                        letterSpacing = 1.sp
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = dateLabel,
                        color = NothingColors.MutedGray,
                        fontSize = 9.5.sp,
                        fontFamily = FontFamily.Monospace,
                        letterSpacing = 0.8.sp
                    )
                    Text("·", color = NothingColors.MutedGray.copy(alpha = 0.6f), fontSize = 9.5.sp)
                    Text(
                        text = state.networkTypeLabel.uppercase(),
                        color = NothingColors.MutedGray,
                        fontSize = 9.5.sp,
                        fontFamily = FontFamily.Monospace
                    )
                    if (state.batteryLevel >= 0) {
                        Text("·", color = NothingColors.MutedGray.copy(alpha = 0.6f), fontSize = 9.5.sp)
                        Text(
                            text = "${state.batteryLevel}%",
                            color = if (state.isCharging && !isMono) Color(0xFF22C55E) else NothingColors.OffWhite,
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                // Acceso directo pequeño al gestor de IA elegido por el usuario
                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF16161B))
                        .border(1.dp, if (isMono) Color(0xFF3E3E46) else Color(0x66A855F7), CircleShape)
                        .clickable {
                            onDismiss()
                            IslandNotificationListener.launchPreferredAI(ctx)
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = aiLabel,
                        tint = if (isMono) NothingColors.OffWhite else Color(0xFFD8B4FE),
                        modifier = Modifier.size(15.dp)
                    )
                }

                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF141418))
                        .border(1.dp, Color(0xFF292930), CircleShape)
                        .clickable { onDismiss() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Cerrar",
                        tint = NothingColors.MutedGray,
                        modifier = Modifier.size(15.dp)
                    )
                }
            }
        }

        // Glance innovador y limpio (Nothing × iOS): clima capturado + control de intensidad de linterna si está encendida
        if (state.lastWeatherTemp.isNotBlank()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFF131318))
                    .border(1.dp, Color(0xFF23232B), RoundedCornerShape(12.dp))
                    .padding(horizontal = 10.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                    Icon(Icons.Default.WbSunny, null, tint = Color(0xFFFBBF24), modifier = Modifier.size(14.dp))
                    Text(
                        text = state.lastWeatherCity.ifBlank { "Clima local" },
                        color = NothingColors.OffWhite,
                        fontSize = 11.sp,
                        maxLines = 1
                    )
                }
                Text(
                    text = state.lastWeatherTemp,
                    color = Color(0xFFFBBF24),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace
                )
            }
        }

        if (state.torchActive) {
            TorchIntensitySliderRow(state = state)
        }

        // Opcional (desactivado por defecto para vista limpia de reloj)
        if (state.settings.showQuickToolsInIdle) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                QuickChip("Stash", Modifier.weight(1f)) {
                    IslandNotificationListener.updateState {
                        it.copy(
                            activeType = IslandActivityType.CLIPBOARD,
                            appLabel = "Stash",
                            title = "Bolsillo y portapapeles",
                            isExpanded = true,
                            eventSeq = it.eventSeq + 1L
                        )
                    }
                }
                QuickChip(if (state.pomodoroRunning) "Pausa" else "Focus", Modifier.weight(1f)) {
                    if (state.pomodoroRunning) IslandNotificationListener.togglePomodoro()
                    else IslandNotificationListener.startPomodoro(25)
                }
                QuickChip("Gym", Modifier.weight(1f), active = state.workoutRunning) {
                    if (state.workoutRunning) {
                        IslandNotificationListener.updateState {
                            it.copy(activeType = IslandActivityType.WORKOUT, isExpanded = true, eventSeq = it.eventSeq + 1L)
                        }
                    } else IslandNotificationListener.startWorkout("Correr")
                }
                QuickChip("Stats", Modifier.weight(1f)) {
                    IslandNotificationListener.updateState {
                        it.copy(
                            activeType = IslandActivityType.TELEMETRY,
                            appLabel = "Telemetría",
                            title = "Pocket Telemetry",
                            isExpanded = true,
                            eventSeq = it.eventSeq + 1L
                        )
                    }
                }
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                QuickChip("Clave", Modifier.weight(1f)) {
                    IslandNotificationListener.generateAndCopyPassword(ctx)
                }
                QuickChip(if (isMono) "Color" else "Mono", Modifier.weight(1f), active = isMono) {
                    IslandNotificationListener.updateSettings(ctx) {
                        it.copy(monochromeFocus = !it.monochromeFocus)
                    }
                }
                QuickChip("DND", Modifier.weight(1f), onClick = onToggleDnd)
                QuickChip("Ajustes", Modifier.weight(1f)) {
                    onDismiss()
                    try {
                        ctx.startActivity(Intent(ctx, MainActivity::class.java).apply {
                            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP)
                        })
                    } catch (_: Exception) {}
                }
            }
        }
    }
}

@Composable
private fun QuickChip(
    label: String,
    modifier: Modifier = Modifier,
    active: Boolean = false,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(if (active) NothingColors.OffWhite else Color(0xFF15151A))
            .border(1.dp, if (active) NothingColors.OffWhite else Color(0xFF282830), RoundedCornerShape(10.dp))
            .clickable { onClick() }
            .padding(horizontal = 4.dp, vertical = 7.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            color = if (active) Color.Black else NothingColors.OffWhite,
            fontSize = 10.sp,
            fontWeight = FontWeight.Medium,
            fontFamily = FontFamily.Monospace,
            maxLines = 1,
            softWrap = false
        )
    }
}

@Composable
private fun CompactActiveRow(
    state: IslandState,
    isMedia: Boolean,
    isYouTube: Boolean,
    isAI: Boolean,
    accentColor: Color,
    coverBitmap: android.graphics.Bitmap?,
    cameraGapDp: Int,
    showPrivacyDots: Boolean,
    swallowProgress: Float = 0f
) {
    var timerSec by remember(state.timerRemainingSec, state.timerRunning) { mutableIntStateOf(state.timerRemainingSec) }
    var callNowMs by remember { mutableLongStateOf(SystemClock.elapsedRealtime()) }

    LaunchedEffect(state.activeType, state.timerRunning, state.timerRemainingSec) {
        if ((state.activeType == IslandActivityType.TIMER || state.activeType == IslandActivityType.RECORDER) && state.timerRunning) {
            while (timerSec > 0 || state.activeType == IslandActivityType.RECORDER) {
                delay(1000L)
                timerSec = if (state.activeType == IslandActivityType.RECORDER) timerSec + 1 else (timerSec - 1).coerceAtLeast(0)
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
        Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
            val coverFilter = if (state.settings.monochromeFocus) {
                ColorFilter.colorMatrix(ColorMatrix().apply { setToSaturation(0f) })
            } else null
            when {
                isAI -> SiriOrb(sizeDp = 16)
                state.activeType == IslandActivityType.TIKTOK -> TikTokGlyphIcon(sizeDp = 16)
                state.activeType == IslandActivityType.CONNECTIVITY && state.systemBadge in setOf("EARBUDS", "BT_ON") -> {
                    RotatingEarbuds3D(sizeDp = 22, accentColor = Color(0xFF38BDF8))
                }
                state.activeType == IslandActivityType.CONNECTIVITY && state.systemBadge in setOf("WIFI_ON", "WIFI_OFF", "BT_OFF") -> {
                    AnimatedConnectivityIcon(state.systemBadge)
                }
                state.activeType == IslandActivityType.DOWNLOAD || state.activeType == IslandActivityType.SHORTCUT -> {
                    CircularProgressRing(
                        progress = if (state.transferIndeterminate || state.transferProgress < 0f) -1f else state.transferProgress,
                        color = accentColor,
                        sizeDp = 18
                    )
                }
                state.activeType == IslandActivityType.SYSTEM_ALERT && state.systemBadge in setOf("SILENT", "VIBRATE", "RING") -> {
                    AnimatedBellIcon(badge = state.systemBadge)
                }
                state.activeType == IslandActivityType.APP_CLOSE && coverBitmap != null -> {
                    val s = (1f - swallowProgress * 0.85f).coerceIn(0.15f, 1f)
                    Image(
                        bitmap = coverBitmap.asImageBitmap(),
                        contentDescription = state.appLabel,
                        contentScale = ContentScale.Crop,
                        colorFilter = coverFilter,
                        modifier = Modifier
                            .size(18.dp)
                            .graphicsLayer {
                                scaleX = s
                                scaleY = s
                                translationY = (1f - swallowProgress) * 14f - swallowProgress * 4f
                                translationX = swallowProgress * 10f
                                alpha = (1f - swallowProgress * 0.7f).coerceIn(0f, 1f)
                            }
                            .clip(RoundedCornerShape(5.dp))
                    )
                }
                state.activeType == IslandActivityType.APP_LAUNCH && coverBitmap != null -> Image(
                    bitmap = coverBitmap.asImageBitmap(),
                    contentDescription = state.appLabel,
                    contentScale = ContentScale.Crop,
                    colorFilter = coverFilter,
                    modifier = Modifier
                        .size(20.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .border(0.5.dp, Color(0x33FFFFFF), RoundedCornerShape(6.dp))
                )
                state.activeType == IslandActivityType.APP_LAUNCH -> Box(
                    modifier = Modifier
                        .size(18.dp)
                        .clip(RoundedCornerShape(5.dp))
                        .background(Color(0xFF1E1E26))
                        .border(0.6.dp, Color(0x44FFFFFF), RoundedCornerShape(5.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = state.appLabel.take(1).uppercase().ifBlank { "A" },
                        color = NothingColors.OffWhite,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )
                }
                coverBitmap != null && isMedia -> Image(
                    bitmap = coverBitmap.asImageBitmap(),
                    contentDescription = "Portada",
                    contentScale = ContentScale.Crop,
                    colorFilter = coverFilter,
                    modifier = Modifier
                        .size(width = if (isYouTube) 24.dp else 18.dp, height = 18.dp)
                        .clip(RoundedCornerShape(if (isYouTube) 4.dp else 9.dp))
                        .border(0.5.dp, Color(0x33FFFFFF), RoundedCornerShape(if (isYouTube) 4.dp else 9.dp))
                )
                else -> CompactActivityIcon(state.activeType, state.navDirection, state.systemBadge, accentColor)
            }
        }

        if (state.activeType != IslandActivityType.GAMING && state.activeType != IslandActivityType.APP_LAUNCH && state.activeType != IslandActivityType.APP_CLOSE) {
            Spacer(modifier = Modifier.width(cameraGapDp.dp))
        }

        Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterEnd) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                when {
                    state.activeType == IslandActivityType.APP_CLOSE -> {
                        Box(
                            Modifier
                                .size((8f - swallowProgress * 2f).coerceAtLeast(4f).dp)
                                .clip(CircleShape)
                                .background(NothingColors.NothingRed.copy(alpha = 0.6f + swallowProgress * 0.4f))
                        )
                    }
                    state.activeType == IslandActivityType.DOWNLOAD || state.activeType == IslandActivityType.SHORTCUT -> {
                        val pctText = if (state.transferProgress >= 0f && !state.transferIndeterminate) {
                            "${(state.transferProgress * 100f).toInt()}%"
                        } else {
                            if (state.activeType == IslandActivityType.SHORTCUT) "RUN" else "•••"
                        }
                        Text(pctText, color = accentColor, fontSize = 9.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                    }
                    state.activeType == IslandActivityType.CONNECTIVITY && state.systemBadge == "EARBUDS" -> {
                        val pct = if (state.btBatteryLevel >= 0) "${state.btBatteryLevel}%" else if (state.batteryLevel >= 0) "${state.batteryLevel}%" else "BT"
                        Text(pct, color = Color(0xFF38BDF8), fontSize = 9.5.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                    }
                    state.activeType == IslandActivityType.CONNECTIVITY && state.systemBadge in setOf("WIFI_ON", "WIFI_OFF", "BT_ON", "BT_OFF") -> {
                        val (lbl, col) = when (state.systemBadge) {
                            "WIFI_ON" -> "WI-FI" to Color(0xFF22C55E)
                            "WIFI_OFF" -> "OFF" to Color(0xFFEF4444)
                            "BT_ON" -> "BT ON" to Color(0xFF38BDF8)
                            else -> "BT OFF" to Color(0xFF94A3B8)
                        }
                        Text(lbl, color = col, fontSize = 9.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                    }
                    state.activeType == IslandActivityType.APP_LAUNCH -> {
                        Text(
                            text = state.appLabel.take(10).uppercase().ifBlank { "APP" },
                            color = NothingColors.OffWhite,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace,
                            maxLines = 1
                        )
                    }
                    state.activeType == IslandActivityType.POMODORO -> {
                        Text(
                            text = formatSec(state.pomodoroRemainingSec),
                            color = if (state.settings.monochromeFocus) NothingColors.OffWhite else NothingColors.NothingRed,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                    state.activeType == IslandActivityType.WORKOUT -> {
                        Text(
                            text = formatSec(state.workoutElapsedSec),
                            color = accentColor,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                    state.activeType == IslandActivityType.TELEMETRY -> {
                        Text(
                            text = "${state.batteryLevel}% · ${state.ramUsedPct}%",
                            color = accentColor,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace,
                            maxLines = 1
                        )
                    }
                    state.activeType == IslandActivityType.PASSWORD_GEN -> {
                        Text("CLAVE", color = accentColor, fontSize = 9.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                    }
                    state.activeType == IslandActivityType.TIKTOK -> TikTokWaveBars()
                    isMedia -> {
                        if (state.isPlaying) {
                            MiniEqualizer(color = accentColor, isPlaying = true)
                        } else {
                            Icon(Icons.Default.Pause, "Pausado", tint = NothingColors.MutedGray, modifier = Modifier.size(12.dp))
                        }
                    }
                    isAI -> {
                        val aiShort = state.aiProvider.ifBlank { "IA" }.take(7)
                        Text(aiShort, color = if (state.settings.monochromeFocus) NothingColors.OffWhite else Color(0xFFD8B4FE), fontSize = 9.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace, maxLines = 1)
                        SiriWaveBars()
                    }
                    state.activeType == IslandActivityType.WEATHER -> {
                        Text(state.weatherTemp.ifBlank { "22°" }, color = accentColor, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }
                    state.activeType == IslandActivityType.GAMING -> {
                        Text(
                            "${state.currentFps}FPS · ${state.ramUsedPct}%",
                            color = accentColor,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace,
                            maxLines = 1
                        )
                    }
                    state.activeType == IslandActivityType.CALL -> {
                        if (state.callIncoming) {
                            Text("ENTRANTE", color = accentColor, fontSize = 8.5.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                        } else {
                            val elapsedSec = if (state.callStartRealtimeMs > 0L) ((callNowMs - state.callStartRealtimeMs) / 1000L).coerceAtLeast(0L) else 0L
                            Text(formatSec(elapsedSec.toInt()), color = accentColor, fontSize = 9.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                        }
                    }
                    state.activeType == IslandActivityType.TIMER || state.activeType == IslandActivityType.RECORDER -> {
                        Text(formatSec(timerSec), color = accentColor, fontSize = 9.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                    }
                    state.activeType == IslandActivityType.DELIVERY -> {
                        val shortEta = state.deliveryEtaText.replace("antes de las ", "", ignoreCase = true)
                            .replace("llega hoy ", "", ignoreCase = true)
                            .ifBlank { state.navEta }
                            .ifBlank { state.navDistance }
                            .ifBlank { "ENVÍO" }
                        Text(shortEta.take(7), color = accentColor, fontSize = 9.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace, maxLines = 1)
                    }
                    state.activeType == IslandActivityType.NAVIGATION -> {
                        val shortNav = state.navDistance.ifBlank { state.navEta }.ifBlank { "GPS" }
                        Text(shortNav.take(6), color = accentColor, fontSize = 9.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                    }
                    state.activeType == IslandActivityType.SPORTS -> {
                        val sc = if (state.scoreHome.isNotBlank()) "${state.scoreHome}-${state.scoreAway}" else "GOL"
                        Text(sc, color = accentColor, fontSize = 9.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                    }
                    state.activeType == IslandActivityType.SYSTEM_ALERT && state.chargingWatts > 0 && state.systemBadge == "CHARGE" -> {
                        Text("${state.chargingWatts}W", color = accentColor, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                    }
                    (state.activeType == IslandActivityType.SYSTEM_ALERT || state.activeType == IslandActivityType.CONNECTIVITY) && state.batteryLevel >= 0 -> {
                        Text("${state.batteryLevel}%", color = accentColor, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                    }
                    else -> {
                        val rightLabel = when (state.activeType) {
                            IslandActivityType.WHATSAPP -> "WA"
                            IslandActivityType.TELEGRAM -> "TG"
                            IslandActivityType.MESSENGER -> "MSG"
                            IslandActivityType.INSTAGRAM -> "IG"
                            IslandActivityType.HOTSPOT -> "AP"
                            IslandActivityType.PAYMENT -> "PAY"
                            IslandActivityType.QR_WALLET -> "QR"
                            IslandActivityType.CONNECTIVITY -> "BT"
                            IslandActivityType.SYSTEM_ALERT -> state.systemBadge.take(3).ifBlank { "SYS" }
                            else -> state.appLabel.take(3).uppercase().ifBlank { "•" }
                        }
                        Text(rightLabel, color = accentColor, fontSize = 9.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace, maxLines = 1)
                    }
                }

                if (showPrivacyDots) {
                    if (state.privacyCamActive) {
                        Box(Modifier.size(5.dp).clip(CircleShape).background(Color(0xFF22C55E)))
                    }
                    if (state.privacyMicActive) {
                        Box(Modifier.size(5.dp).clip(CircleShape).background(Color(0xFFF97316)))
                    }
                }
            }
        }
    }
}

@Composable
private fun SiriOrb(sizeDp: Int) {
    val t = rememberInfiniteTransition(label = "siriOrb")
    val phase by t.animateFloat(0f, 1f, infiniteRepeatable(tween(1800, easing = LinearEasing), RepeatMode.Reverse), label = "orbPhase")
    Box(
        modifier = Modifier
            .size(sizeDp.dp)
            .clip(CircleShape)
            .background(
                Brush.sweepGradient(
                    colors = listOf(Color(0xFF38BDF8), Color(0xFFA855F7), Color(0xFFEC4899), Color(0xFF22D3EE), Color(0xFF38BDF8))
                )
            )
            .graphicsLayer {
                val s = 0.88f + (phase * 0.2f)
                scaleX = s
                scaleY = s
                rotationZ = phase * 180f
            }
    )
}

@Composable
private fun SiriWaveBars() {
    val transition = rememberInfiniteTransition(label = "siriWave")
    val b1 by transition.animateFloat(0.3f, 1f, infiniteRepeatable(tween(360), RepeatMode.Reverse), label = "sw1")
    val b2 by transition.animateFloat(1f, 0.25f, infiniteRepeatable(tween(290), RepeatMode.Reverse), label = "sw2")
    val b3 by transition.animateFloat(0.45f, 0.95f, infiniteRepeatable(tween(420), RepeatMode.Reverse), label = "sw3")
    val b4 by transition.animateFloat(0.8f, 0.35f, infiniteRepeatable(tween(330), RepeatMode.Reverse), label = "sw4")

    Row(horizontalArrangement = Arrangement.spacedBy(2.dp), verticalAlignment = Alignment.CenterVertically, modifier = Modifier.height(14.dp)) {
        Box(Modifier.width(2.dp).height((12f * b1).dp).clip(CircleShape).background(Color(0xFF38BDF8)))
        Box(Modifier.width(2.dp).height((13f * b2).dp).clip(CircleShape).background(Color(0xFFA855F7)))
        Box(Modifier.width(2.dp).height((12f * b3).dp).clip(CircleShape).background(Color(0xFFEC4899)))
        Box(Modifier.width(2.dp).height((11f * b4).dp).clip(CircleShape).background(Color(0xFF22D3EE)))
    }
}

@Composable
private fun TikTokGlyphIcon(sizeDp: Int = 16) {
    val t = rememberInfiniteTransition(label = "ttGlyph")
    val beat by t.animateFloat(
        initialValue = 0.92f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(tween(520), RepeatMode.Reverse),
        label = "ttBeat"
    )
    Box(
        modifier = Modifier
            .size(sizeDp.dp)
            .graphicsLayer {
                scaleX = beat
                scaleY = beat
            },
        contentAlignment = Alignment.Center
    ) {
        Icon(
            Icons.Default.MusicNote,
            contentDescription = null,
            tint = Color(0xFF25F4EE),
            modifier = Modifier.size((sizeDp - 1).dp).offset(x = (-1).dp, y = (-0.5).dp)
        )
        Icon(
            Icons.Default.MusicNote,
            contentDescription = null,
            tint = Color(0xFFFE2C55),
            modifier = Modifier.size((sizeDp - 1).dp).offset(x = 1.dp, y = 0.5.dp)
        )
        Icon(
            Icons.Default.MusicNote,
            contentDescription = "TikTok",
            tint = Color.White,
            modifier = Modifier.size((sizeDp - 1).dp)
        )
    }
}

@Composable
private fun TikTokWaveBars() {
    val transition = rememberInfiniteTransition(label = "ttWave")
    val b1 by transition.animateFloat(0.35f, 1f, infiniteRepeatable(tween(340), RepeatMode.Reverse), label = "tb1")
    val b2 by transition.animateFloat(1f, 0.30f, infiniteRepeatable(tween(280), RepeatMode.Reverse), label = "tb2")
    val b3 by transition.animateFloat(0.45f, 0.95f, infiniteRepeatable(tween(390), RepeatMode.Reverse), label = "tb3")

    Row(
        horizontalArrangement = Arrangement.spacedBy(2.dp),
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.height(14.dp)
    ) {
        Box(Modifier.width(2.2.dp).height((12f * b1).dp).clip(CircleShape).background(Color(0xFF25F4EE)))
        Box(Modifier.width(2.2.dp).height((13f * b2).dp).clip(CircleShape).background(Color.White))
        Box(Modifier.width(2.2.dp).height((12f * b3).dp).clip(CircleShape).background(Color(0xFFFE2C55)))
    }
}

private fun accentColorFor(
    type: IslandActivityType,
    navDir: NavTurnDirection = NavTurnDirection.STRAIGHT,
    materialAccent: Color? = null,
    monochrome: Boolean = false
): Color {
    if (monochrome) {
        return when (type) {
            IslandActivityType.CALL,
            IslandActivityType.RECORDER,
            IslandActivityType.POMODORO -> NothingColors.NothingRed
            else -> NothingColors.OffWhite
        }
    }
    return when (type) {
        IslandActivityType.SPOTIFY -> Color(0xFF1DB954)
        IslandActivityType.YOUTUBE -> Color(0xFFFF0033)
        IslandActivityType.TIKTOK -> Color(0xFFFE2C55)
        IslandActivityType.WHATSAPP -> Color(0xFF25D366)
        IslandActivityType.TELEGRAM -> Color(0xFF29A9EB)
        IslandActivityType.MESSENGER -> Color(0xFF0084FF)
        IslandActivityType.CALL -> Color(0xFF16A34A)
        IslandActivityType.RECORDER -> NothingColors.NothingRed
        IslandActivityType.POMODORO -> NothingColors.NothingRed
        IslandActivityType.APP_LAUNCH -> NothingColors.OffWhite
        IslandActivityType.TELEMETRY -> Color(0xFF38BDF8)
        IslandActivityType.PASSWORD_GEN -> Color(0xFFE4E4E7)
        IslandActivityType.CONTEXTUAL_ACTION -> Color(0xFF38BDF8)
        IslandActivityType.HOTSPOT -> Color(0xFF22C55E)
        IslandActivityType.INSTAGRAM -> Color(0xFFE1306C)
        IslandActivityType.NAVIGATION -> if (navDir == NavTurnDirection.ARRIVE) Color(0xFF22C55E) else Color(0xFF38BDF8)
        IslandActivityType.DELIVERY -> Color(0xFFFB923C)
        IslandActivityType.WORKOUT -> Color(0xFF22C55E)
        IslandActivityType.SPORTS -> Color(0xFFF59E0B)
        IslandActivityType.AI_ASSISTANT -> Color(0xFFA855F7)
        IslandActivityType.WEATHER -> Color(0xFFFBBF24)
        IslandActivityType.GAMING -> Color(0xFF22C55E)
        IslandActivityType.CLIPBOARD -> Color(0xFF94A3B8)
        IslandActivityType.QR_WALLET -> Color(0xFF3B82F6)
        IslandActivityType.PAYMENT -> Color(0xFF3B82F6)
        IslandActivityType.CONNECTIVITY -> Color(0xFF60A5FA)
        IslandActivityType.DOWNLOAD -> Color(0xFF38BDF8)
        IslandActivityType.SHORTCUT -> Color(0xFFA78BFA)
        IslandActivityType.SYSTEM_ALERT -> Color(0xFFA78BFA)
        else -> materialAccent ?: NothingColors.NothingRed
    }
}

@Composable
private fun CompactActivityIcon(
    type: IslandActivityType,
    navDirection: NavTurnDirection,
    systemBadge: String,
    accentColor: Color
) {
    when (type) {
        IslandActivityType.INSTAGRAM -> Box(Modifier.size(9.dp).clip(CircleShape).background(accentColor))
        IslandActivityType.TIKTOK -> TikTokGlyphIcon(sizeDp = 14)
        IslandActivityType.APP_LAUNCH -> Icon(Icons.Default.OpenInNew, "Abrir app", tint = accentColor, modifier = Modifier.size(13.dp))
        IslandActivityType.POMODORO -> Icon(Icons.Default.Timer, "Focus", tint = accentColor, modifier = Modifier.size(13.dp))
        IslandActivityType.WORKOUT -> Icon(Icons.Default.FitnessCenter, "Ejercicio", tint = accentColor, modifier = Modifier.size(13.dp))
        IslandActivityType.TELEMETRY -> Icon(Icons.Default.Speed, "Telemetría", tint = accentColor, modifier = Modifier.size(13.dp))
        IslandActivityType.PASSWORD_GEN -> Icon(Icons.Default.Lock, "Clave", tint = accentColor, modifier = Modifier.size(13.dp))
        IslandActivityType.YOUTUBE -> Icon(Icons.Default.OndemandVideo, "YouTube", tint = accentColor, modifier = Modifier.size(14.dp))
        IslandActivityType.SPOTIFY, IslandActivityType.MUSIC -> Icon(Icons.Default.MusicNote, "Música", tint = accentColor, modifier = Modifier.size(14.dp))
        IslandActivityType.WHATSAPP, IslandActivityType.TELEGRAM, IslandActivityType.MESSENGER -> Icon(Icons.Default.ChatBubble, "Mensaje", tint = accentColor, modifier = Modifier.size(13.dp))
        IslandActivityType.CALL -> Icon(Icons.Default.Call, "Llamada", tint = accentColor, modifier = Modifier.size(13.dp))
        IslandActivityType.RECORDER -> Icon(Icons.Default.Mic, "Grabadora", tint = accentColor, modifier = Modifier.size(13.dp))
        IslandActivityType.HOTSPOT -> Icon(Icons.Default.WifiTethering, "Hotspot", tint = Color(0xFF38BDF8), modifier = Modifier.size(13.dp))
        IslandActivityType.TIMER -> Icon(Icons.Default.Timer, "Temporizador", tint = accentColor, modifier = Modifier.size(13.dp))
        IslandActivityType.DOWNLOAD -> Icon(Icons.Default.Download, "Descarga", tint = accentColor, modifier = Modifier.size(14.dp))
        IslandActivityType.SHORTCUT -> Icon(Icons.Default.AutoAwesome, "Atajo", tint = accentColor, modifier = Modifier.size(13.dp))
        IslandActivityType.SPORTS -> Icon(Icons.Default.SportsSoccer, "Deportes", tint = accentColor, modifier = Modifier.size(13.dp))
        IslandActivityType.AI_ASSISTANT -> Icon(Icons.Default.AutoAwesome, "IA", tint = accentColor, modifier = Modifier.size(14.dp))
        IslandActivityType.WEATHER -> Icon(Icons.Default.WbSunny, "Clima", tint = accentColor, modifier = Modifier.size(14.dp))
        IslandActivityType.DELIVERY -> Icon(Icons.Default.LocalShipping, "Pedido", tint = accentColor, modifier = Modifier.size(13.dp))
        IslandActivityType.GAMING -> Icon(Icons.Default.Speed, "Gaming", tint = accentColor, modifier = Modifier.size(14.dp))
        IslandActivityType.CLIPBOARD -> Icon(Icons.Default.ContentPaste, "Stash", tint = accentColor, modifier = Modifier.size(13.dp))
        IslandActivityType.QR_WALLET -> Icon(Icons.Default.QrCode2, "QR", tint = accentColor, modifier = Modifier.size(13.dp))
        IslandActivityType.PAYMENT -> Icon(Icons.Default.Payments, "Pago", tint = accentColor, modifier = Modifier.size(13.dp))
        IslandActivityType.CONNECTIVITY -> when (systemBadge) {
            "EARBUDS" -> Icon(Icons.Default.Headphones, "Audífonos", tint = Color(0xFF38BDF8), modifier = Modifier.size(14.dp))
            "WIFI_ON", "WIFI_OFF", "BT_ON", "BT_OFF" -> AnimatedConnectivityIcon(systemBadge)
            else -> Icon(Icons.Default.BluetoothConnected, "Conexión", tint = accentColor, modifier = Modifier.size(13.dp))
        }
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
                "CHARGE" -> Icons.Default.Bolt
                "LOW" -> Icons.Default.BatteryAlert
                "SILENT" -> Icons.Default.NotificationsOff
                "VIBRATE" -> Icons.Default.VolumeOff
                "RING" -> Icons.Default.NotificationsActive
                "AIRPLANE" -> Icons.Default.AirplanemodeActive
                "TORCH" -> Icons.Default.FlashlightOn
                "WORK" -> Icons.Default.Work
                "SLEEP" -> Icons.Default.Bedtime
                "DND" -> Icons.Default.DoNotDisturbOn
                "WIFI" -> Icons.Default.Wifi
                else -> Icons.Default.Notifications
            }
            val sysTint = when (systemBadge) {
                "SILENT" -> Color(0xFFEF4444)
                "CHARGE" -> Color(0xFF22C55E)
                "LOW" -> Color(0xFFF59E0B)
                "TORCH" -> Color(0xFFFDE047)
                "WORK" -> Color(0xFF38BDF8)
                "SLEEP" -> Color(0xFF818CF8)
                else -> accentColor
            }
            Icon(sysIcon, "Sistema", tint = sysTint, modifier = Modifier.size(14.dp))
        }
        else -> Icon(Icons.Default.Notifications, "Notificación", tint = accentColor, modifier = Modifier.size(13.dp))
    }
}

@Composable
private fun MiniEqualizer(color: Color, isPlaying: Boolean) {
    if (!isPlaying) {
        Row(horizontalArrangement = Arrangement.spacedBy(2.dp), verticalAlignment = Alignment.CenterVertically) {
            repeat(3) { Box(Modifier.width(2.5.dp).height(4.dp).clip(CircleShape).background(color.copy(alpha = 0.55f))) }
        }
        return
    }
    val transition = rememberInfiniteTransition(label = "eq")
    val bar1 by transition.animateFloat(0.35f, 1f, infiniteRepeatable(tween(420), RepeatMode.Reverse), label = "b1")
    val bar2 by transition.animateFloat(0.95f, 0.3f, infiniteRepeatable(tween(340), RepeatMode.Reverse), label = "b2")
    val bar3 by transition.animateFloat(0.45f, 0.9f, infiniteRepeatable(tween(500), RepeatMode.Reverse), label = "b3")

    Row(horizontalArrangement = Arrangement.spacedBy(2.dp), verticalAlignment = Alignment.CenterVertically, modifier = Modifier.height(14.dp)) {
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
                    else -> lineTo(size.width * 0.45f, size.height * 0.16f)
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
    isAI: Boolean,
    hideSensitive: Boolean,
    accentColor: Color,
    coverBitmap: android.graphics.Bitmap?,
    onDismiss: () -> Unit,
    onToggleCallMute: () -> Unit,
    onEndCall: () -> Unit,
    onToggleTimer: () -> Unit,
    onOpenApp: () -> Unit,
    onOpenPopup: () -> Unit,
    onToggleDnd: () -> Unit,
    onRequestInputFocus: (Boolean) -> Unit,
    onSendReply: (String) -> Unit
) {
    val ctx = LocalContext.current
    var nowMs by remember { mutableLongStateOf(SystemClock.elapsedRealtime()) }
    var liveTimerSec by remember(state.timerRemainingSec, state.timerRunning) { mutableIntStateOf(state.timerRemainingSec) }
    var replyDraft by remember(state.title) { mutableStateOf("") }
    var showReplyBox by remember(state.title) { mutableStateOf(false) }

    LaunchedEffect(state.isPlaying, state.mediaUpdateRealtimeMs, state.title, state.activeType) {
        nowMs = SystemClock.elapsedRealtime()
        if ((state.isPlaying && isMedia && state.mediaUpdateRealtimeMs > 0L) || state.activeType == IslandActivityType.CALL) {
            while (true) {
                delay(1000L)
                nowMs = SystemClock.elapsedRealtime()
            }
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

    // Congelar estrictamente la barra de tiempo cuando el reproductor está en pausa
    val livePosMs = if (isMedia && state.isPlaying && state.mediaUpdateRealtimeMs > 0L) {
        state.mediaPositionMs + (nowMs - state.mediaUpdateRealtimeMs).coerceAtLeast(0L)
    } else {
        state.mediaPositionMs
    }
    val clampedPosMs = if (state.mediaDurationMs > 0L) livePosMs.coerceIn(0L, state.mediaDurationMs) else livePosMs.coerceAtLeast(0L)
    val isChat = state.activeType == IslandActivityType.WHATSAPP ||
        state.activeType == IslandActivityType.TELEGRAM ||
        state.activeType == IslandActivityType.MESSENGER ||
        state.activeType == IslandActivityType.INSTAGRAM

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            when {
                isAI -> SiriOrb(sizeDp = 42)
                state.activeType == IslandActivityType.CONNECTIVITY && state.systemBadge in setOf("EARBUDS", "BT_ON") -> {
                    Box(
                        modifier = Modifier.size(48.dp).clip(RoundedCornerShape(14.dp)).background(Color(0xFF0E1622)).border(1.dp, Color(0x4438BDF8), RoundedCornerShape(14.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        RotatingEarbuds3D(sizeDp = 42, accentColor = Color(0xFF38BDF8))
                    }
                }
                state.activeType == IslandActivityType.DOWNLOAD || state.activeType == IslandActivityType.SHORTCUT -> {
                    CircularProgressRing(
                        progress = if (state.transferIndeterminate || state.transferProgress < 0f) -1f else state.transferProgress,
                        color = accentColor,
                        sizeDp = 40
                    )
                }
                state.activeType == IslandActivityType.TIKTOK -> Box(
                    modifier = Modifier.size(40.dp).clip(CircleShape).background(Color(0xFF15121B)).border(1.dp, Color(0x44FE2C55), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    TikTokGlyphIcon(sizeDp = 24)
                }
                state.activeType == IslandActivityType.NAVIGATION || state.activeType == IslandActivityType.DELIVERY -> {
                    MiniGpsRoutePreview(state.navDirection, accentColor)
                }
                isMedia || coverBitmap != null -> {
                    val thumbW = if (isYouTube) 76.dp else 56.dp
                    val thumbH = if (isYouTube) 48.dp else 56.dp
                    Box(
                        modifier = Modifier
                            .size(width = thumbW, height = thumbH)
                            .clip(RoundedCornerShape(12.dp))
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(accentColor.copy(alpha = 0.28f), Color(0xFF141419))
                                )
                            )
                            .border(1.dp, accentColor.copy(alpha = 0.45f), RoundedCornerShape(12.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        if (coverBitmap != null) {
                            val coverFilter = if (state.settings.monochromeFocus) {
                                ColorFilter.colorMatrix(ColorMatrix().apply { setToSaturation(0f) })
                            } else null
                            Image(
                                bitmap = coverBitmap.asImageBitmap(),
                                contentDescription = "Portada",
                                contentScale = ContentScale.Crop,
                                colorFilter = coverFilter,
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            Box(
                                modifier = Modifier
                                    .size(30.dp)
                                    .clip(CircleShape)
                                    .background(accentColor.copy(alpha = 0.22f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (isYouTube) Icons.Default.PlayArrow else Icons.Default.MusicNote,
                                    contentDescription = null,
                                    tint = accentColor,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
                else -> Box(
                    modifier = Modifier.size(38.dp).clip(CircleShape).background(accentColor.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center
                ) {
                    CompactActivityIcon(state.activeType, state.navDirection, state.systemBadge, accentColor)
                }
            }

            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = state.appLabel.ifBlank { "Nothing Notch" },
                        color = accentColor,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace,
                        maxLines = 1
                    )
                    if (isMedia) MiniEqualizer(color = accentColor, isPlaying = state.isPlaying)
                }
                Text(
                    text = state.title.ifBlank { "Nothing Notch" },
                    color = NothingColors.OffWhite,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.5.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = when {
                        hideSensitive && !isMedia && state.activeType != IslandActivityType.NAVIGATION -> "Contenido oculto en bloqueo"
                        state.activeType == IslandActivityType.WEATHER -> "${state.weatherTemp} · ${state.weatherCondition.ifBlank { state.subtitle }}"
                        state.activeType == IslandActivityType.DELIVERY ->
                            listOf(state.deliveryEtaText.ifBlank { state.navEta }, state.subtitle).filter { it.isNotBlank() }.joinToString(" · ").ifBlank { "Seguimiento de pedido" }
                        state.activeType == IslandActivityType.NAVIGATION ->
                            listOf(state.navDistance, state.navEta).filter { it.isNotBlank() }.joinToString(" · ").ifBlank { state.subtitle }
                        state.activeType == IslandActivityType.CALL ->
                            if (state.callIncoming) "Llamada entrante" else "En llamada · ${formatSec((((nowMs - state.callStartRealtimeMs).coerceAtLeast(0L)) / 1000L).toInt())}"
                        state.activeType == IslandActivityType.TIMER -> "Restante · ${formatSec(liveTimerSec)}"
                        state.activeType == IslandActivityType.POMODORO -> "Restante · ${formatSec(state.pomodoroRemainingSec)}"
                        state.activeType == IslandActivityType.WORKOUT ->
                            if (state.workoutRunning) "En curso · ${formatSec(state.workoutElapsedSec)}" else "Pausado · ${formatSec(state.workoutElapsedSec)}"
                        state.activeType == IslandActivityType.TIKTOK -> state.subtitle.ifBlank { "TikTok · Viendo videos" }
                        state.activeType == IslandActivityType.SPORTS -> state.scoreDetail.ifBlank { state.subtitle }
                        state.activeType == IslandActivityType.PASSWORD_GEN -> "Guardada en tu portapapeles (offline)"
                        else -> state.subtitle.ifBlank { "Toca o mantén presionado" }
                    },
                    color = NothingColors.MutedGray,
                    fontSize = 11.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Box(
                    modifier = Modifier
                        .size(26.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF1A1A22))
                        .border(1.dp, Color(0xFF2D2D36), CircleShape)
                        .clickable { onDismiss() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Close, "Cerrar", tint = NothingColors.MutedGray, modifier = Modifier.size(13.dp))
                }
                when {
                    state.activeType == IslandActivityType.TIKTOK -> TikTokWaveBars()
                    isAI -> SiriWaveBars()
                    state.activeType == IslandActivityType.WEATHER && state.weatherTemp.isNotBlank() ->
                        Text(state.weatherTemp, color = accentColor, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    state.activeType == IslandActivityType.SPORTS && state.scoreHome.isNotBlank() ->
                        Text("${state.scoreHome} - ${state.scoreAway}", color = accentColor, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        // Controles contextuales específicos de cada función
        when {
            isMedia -> {
                val maxDur = state.mediaDurationMs.coerceAtLeast(1L)
                var draggingProgress by remember { mutableFloatStateOf(-1f) }
                val progress = if (draggingProgress >= 0f) draggingProgress
                else (clampedPosMs.toFloat() / maxDur.toFloat()).coerceIn(0f, 1f)
                val isScrubbing = draggingProgress >= 0f
                val displayPosMs = if (isScrubbing && state.mediaDurationMs > 0L) (draggingProgress * state.mediaDurationMs).toLong() else clampedPosMs

                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Box(modifier = Modifier.fillMaxWidth().height(20.dp), contentAlignment = Alignment.Center) {
                        // Barra fluida estilo Dynamic Island / iOS con relleno brillante y punto circular
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(if (isScrubbing) 6.dp else 4.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF262630))
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(progress.coerceIn(0f, 1f))
                                    .height(if (isScrubbing) 6.dp else 4.dp)
                                    .clip(CircleShape)
                                    .background(
                                        Brush.horizontalGradient(
                                            colors = listOf(accentColor.copy(alpha = 0.85f), accentColor)
                                        )
                                    )
                            )
                        }
                        Slider(
                            value = progress,
                            onValueChange = { draggingProgress = it },
                            onValueChangeFinished = {
                                if (draggingProgress >= 0f && state.mediaDurationMs > 0L) {
                                    IslandNotificationListener.seekMediaTo((draggingProgress * state.mediaDurationMs).toLong())
                                }
                                draggingProgress = -1f
                            },
                            colors = SliderDefaults.colors(
                                thumbColor = Color.White,
                                activeTrackColor = Color.Transparent,
                                inactiveTrackColor = Color.Transparent
                            ),
                            modifier = Modifier.fillMaxWidth().height(20.dp)
                        )
                    }
                    if (state.mediaDurationMs > 0L) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(formatTimeMs(displayPosMs), color = NothingColors.OffWhite.copy(alpha = 0.8f), fontSize = 10.sp, fontFamily = FontFamily.Monospace)
                            Text("-${formatTimeMs((state.mediaDurationMs - displayPosMs).coerceAtLeast(0L))}", color = NothingColors.MutedGray, fontSize = 10.sp, fontFamily = FontFamily.Monospace)
                        }
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF17171D))
                            .clickable { IslandNotificationListener.skipPrevious() },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.SkipPrevious, "Anterior", tint = NothingColors.OffWhite, modifier = Modifier.size(20.dp))
                    }
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(CircleShape)
                            .background(accentColor.copy(alpha = 0.22f))
                            .border(1.dp, accentColor.copy(alpha = 0.6f), CircleShape)
                            .clickable { IslandNotificationListener.togglePlayPause() },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (state.isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                            contentDescription = "Play/Pausa",
                            tint = Color.White,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF17171D))
                            .clickable { IslandNotificationListener.skipNext() },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.SkipNext, "Siguiente", tint = NothingColors.OffWhite, modifier = Modifier.size(20.dp))
                    }
                    if (state.settings.enablePopupWindow) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF17171D))
                                .border(1.dp, Color(0xFF282832), CircleShape)
                                .clickable { onOpenPopup() },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.OpenInNew, "Ventana flotante", tint = NothingColors.MutedGray, modifier = Modifier.size(15.dp))
                        }
                    }
                }
            }

            isChat -> {
                if (showReplyBox && state.settings.enableQuickReply) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFF1A1A20))
                            .border(1.dp, accentColor.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        BasicTextField(
                            value = replyDraft,
                            onValueChange = { replyDraft = it },
                            textStyle = TextStyle(color = NothingColors.OffWhite, fontSize = 12.sp),
                            cursorBrush = SolidColor(accentColor),
                            singleLine = true,
                            modifier = Modifier.weight(1f),
                            decorationBox = { inner ->
                                if (replyDraft.isEmpty()) Text("Responder...", color = NothingColors.MutedGray, fontSize = 12.sp)
                                inner()
                            }
                        )
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(CircleShape)
                                .background(accentColor)
                                .clickable {
                                    if (replyDraft.isNotBlank()) {
                                        onSendReply(replyDraft)
                                        replyDraft = ""
                                        showReplyBox = false
                                    }
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Send, "Enviar", tint = Color.Black, modifier = Modifier.size(14.dp))
                        }
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        if (state.settings.enableContextualChips && state.contextualActionType.isNotBlank() && state.contextualPayload.isNotBlank()) {
                            val chipText = when (state.contextualActionType) {
                                "otp" -> "Copiar código ${state.contextualPayload}"
                                "track" -> "Copiar guía ${state.contextualPayload.take(12)}"
                                "maps" -> "Abrir en Maps"
                                "url" -> "Abrir enlace"
                                else -> "Acción rápida"
                            }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(Color(0xFF1A1A22))
                                    .border(1.dp, accentColor.copy(alpha = 0.55f), RoundedCornerShape(10.dp))
                                    .clickable { IslandNotificationListener.executeContextualAction(ctx) }
                                    .padding(horizontal = 10.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(Icons.Default.AutoAwesome, null, tint = accentColor, modifier = Modifier.size(13.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(chipText, color = NothingColors.OffWhite, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            if (state.settings.enableQuickReply) {
                                QuickChip("Responder", Modifier.weight(1f)) {
                                    showReplyBox = true
                                    onRequestInputFocus(true)
                                }
                            }
                            if (state.settings.enablePopupWindow) {
                                QuickChip("Pop-up", Modifier.weight(1f), onClick = onOpenPopup)
                            }
                            QuickChip("Abrir", Modifier.weight(1f), onClick = onOpenApp)
                        }
                    }
                }
            }

            state.activeType == IslandActivityType.POMODORO -> {
                val pct = if (state.pomodoroTotalSec > 0) (state.pomodoroRemainingSec.toFloat() / state.pomodoroTotalSec.toFloat()).coerceIn(0f, 1f) else 0f
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    val segs = 20
                    val lit = (pct * segs).toInt()
                    repeat(segs) { i ->
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(4.dp)
                                .clip(RoundedCornerShape(1.dp))
                                .background(if (i < lit) accentColor else Color(0xFF23232A))
                        )
                    }
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    QuickChip(if (state.pomodoroRunning) "Pausar" else "Reanudar", Modifier.weight(1f)) {
                        IslandNotificationListener.togglePomodoro()
                    }
                    QuickChip("15m", Modifier.width(50.dp)) {
                        IslandNotificationListener.startPomodoro(15)
                    }
                    QuickChip("25m", Modifier.width(50.dp)) {
                        IslandNotificationListener.startPomodoro(25)
                    }
                    QuickChip("Detener", Modifier.weight(1f)) {
                        IslandNotificationListener.stopPomodoro()
                    }
                }
            }

            state.activeType == IslandActivityType.WORKOUT -> {
                val modes = listOf("Correr", "Gym", "Ciclismo", "Caminar")
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    modes.forEach { m ->
                        QuickChip(
                            label = m,
                            modifier = Modifier.weight(1f),
                            active = state.workoutMode.equals(m, ignoreCase = true)
                        ) {
                            IslandNotificationListener.startWorkout(m)
                        }
                    }
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    MetricTile("TIEMPO", formatSec(state.workoutElapsedSec), accentColor, Modifier.weight(1f))
                    MetricTile("KCAL", "${state.workoutKcal}", Color(0xFFFB923C), Modifier.weight(1f))
                    val thirdLabel = if (state.workoutHeartRate.isNotBlank()) "BPM" else "DIST"
                    val thirdValue = state.workoutHeartRate.ifBlank { state.workoutDistance.ifBlank { "Offline" } }
                    MetricTile(thirdLabel, thirdValue, NothingColors.OffWhite, Modifier.weight(1f))
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    QuickChip(if (state.workoutRunning) "Pausar" else "Reanudar", Modifier.weight(1f), active = !state.workoutRunning) {
                        IslandNotificationListener.toggleWorkout()
                    }
                    QuickChip("Finalizar", Modifier.weight(1f)) {
                        IslandNotificationListener.stopWorkout()
                    }
                }
            }

            state.activeType == IslandActivityType.TELEMETRY -> {
                val estMin = if (state.batteryLevel >= 0) state.batteryLevel * 5 else 0
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    MetricTile("RED", state.networkTypeLabel.ifBlank { "Offline" }, accentColor, Modifier.weight(1f))
                    MetricTile("BAT", if (state.batteryLevel >= 0) "${state.batteryLevel}%" else "--", if (state.isCharging) Color(0xFF22C55E) else NothingColors.OffWhite, Modifier.weight(1f))
                    MetricTile("RAM", "${state.ramUsedPct}%", Color(0xFF38BDF8), Modifier.weight(1f))
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    MetricTile("TEMP", "${"%.1f".format(state.batteryTempC)}°C", Color(0xFFF59E0B), Modifier.weight(1f))
                    MetricTile("CARGA", if (state.isCharging && state.chargingWatts > 0) "${state.chargingWatts}W" else "Est. ${estMin}m", NothingColors.OffWhite, Modifier.weight(1f))
                    MetricTile("FPS", "${state.currentFps}", Color(0xFF22C55E), Modifier.weight(1f))
                }
            }

            state.activeType == IslandActivityType.PASSWORD_GEN -> {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(0xFF141418))
                        .border(1.dp, Color(0xFF2B2B34), RoundedCornerShape(10.dp))
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = state.generatedPassword.ifBlank { "Sin clave" },
                        color = NothingColors.OffWhite,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace,
                        letterSpacing = 0.8.sp,
                        maxLines = 1
                    )
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    QuickChip("Copiar", Modifier.weight(1f)) {
                        if (state.generatedPassword.isNotBlank()) {
                            IslandNotificationListener.copyTextToClipboard(ctx, state.generatedPassword)
                        }
                    }
                    QuickChip("Generar otra", Modifier.weight(1f)) {
                        IslandNotificationListener.generateAndCopyPassword(ctx)
                    }
                }
            }

            state.activeType == IslandActivityType.SYSTEM_ALERT && state.systemBadge == "TORCH" -> {
                TorchIntensitySliderRow(state = state)
            }

            state.activeType == IslandActivityType.CONNECTIVITY && (state.btBatteryLeft >= 0 || state.btBatteryRight >= 0 || state.btBatteryCase >= 0 || state.btBatteryLevel >= 0) -> {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (state.btBatteryLeft >= 0) MetricTile("IZQ (L)", "${state.btBatteryLeft}%", accentColor, Modifier.weight(1f))
                    if (state.btBatteryRight >= 0) MetricTile("DER (R)", "${state.btBatteryRight}%", accentColor, Modifier.weight(1f))
                    if (state.btBatteryCase >= 0) MetricTile("ESTUCHE", "${state.btBatteryCase}%", Color(0xFF22C55E), Modifier.weight(1f))
                    if (state.btBatteryLeft < 0 && state.btBatteryRight < 0 && state.btBatteryCase < 0 && state.btBatteryLevel >= 0) {
                        MetricTile("BATERÍA", "${state.btBatteryLevel}%", Color(0xFF38BDF8), Modifier.weight(1f))
                        MetricTile("AUDIO", "CONECTADO", Color(0xFF22C55E), Modifier.weight(1f))
                    }
                }
            }

            state.activeType == IslandActivityType.GAMING -> {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    MetricTile("FPS", "${state.currentFps}", Color(0xFF22C55E), Modifier.weight(1f))
                    MetricTile("TEMP", "${"%.1f".format(state.batteryTempC)}°C", Color(0xFFF59E0B), Modifier.weight(1f))
                    MetricTile("RAM", "${state.ramUsedPct}%", Color(0xFF38BDF8), Modifier.weight(1f))
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    QuickChip("DND", Modifier.weight(1f), onClick = onToggleDnd)
                    QuickChip("Ocultar", Modifier.weight(1f), onClick = onDismiss)
                }
            }

            state.activeType == IslandActivityType.CLIPBOARD -> {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (state.shelfItems.isNotEmpty()) {
                        Text("STASH GUARDADO", color = NothingColors.MutedGray, fontSize = 9.sp, fontFamily = FontFamily.Monospace, letterSpacing = 0.8.sp)
                        state.shelfItems.take(3).forEachIndexed { idx, item ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(Color(0xFF1A1A22))
                                    .clickable {
                                        IslandNotificationListener.copyTextToClipboard(ctx, item)
                                        onDismiss()
                                    }
                                    .padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(Icons.Default.ContentCopy, null, tint = accentColor, modifier = Modifier.size(12.dp))
                                Text(item, color = NothingColors.OffWhite, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                                Icon(
                                    Icons.Default.Close,
                                    null,
                                    tint = NothingColors.MutedGray,
                                    modifier = Modifier.size(13.dp).clickable { IslandNotificationListener.removeFromShelf(idx) }
                                )
                            }
                        }
                    }

                    if (state.clipboardHistory.isEmpty() && state.shelfItems.isEmpty()) {
                        Text("Copia texto o enlaces y aparecerán aquí para guardarlos en Stash.", color = NothingColors.MutedGray, fontSize = 11.sp)
                    } else if (state.clipboardHistory.isNotEmpty()) {
                        Text("RECIENTES", color = NothingColors.MutedGray, fontSize = 9.sp, fontFamily = FontFamily.Monospace, letterSpacing = 0.8.sp)
                        state.clipboardHistory.take(3).forEach { clip ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(Color(0xFF141418))
                                    .clickable {
                                        IslandNotificationListener.copyTextToClipboard(ctx, clip)
                                        onDismiss()
                                    }
                                    .padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(Icons.Default.ContentPaste, null, tint = NothingColors.MutedGray, modifier = Modifier.size(12.dp))
                                Text(clip, color = NothingColors.OffWhite, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                            }
                        }
                    }

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        val lastClip = state.clipboardHistory.firstOrNull().orEmpty()
                        if (lastClip.isNotBlank()) {
                            QuickChip("Guardar último", Modifier.weight(1f)) {
                                IslandNotificationListener.pinToShelf(lastClip)
                            }
                        }
                        if (state.shelfItems.isNotEmpty() || state.clipboardHistory.isNotEmpty()) {
                            QuickChip("Limpiar", Modifier.weight(1f)) {
                                IslandNotificationListener.clearStash()
                                IslandNotificationListener.clearClipboardHistory()
                            }
                        }
                    }
                }
            }

            state.activeType == IslandActivityType.QR_WALLET -> {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(accentColor.copy(alpha = 0.16f))
                        .clickable { IslandNotificationListener.openWalletOrQr(ctx) }
                        .padding(vertical = 9.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.QrCode2, null, tint = accentColor, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Abrir Wallet / Tarjeta QR", color = NothingColors.OffWhite, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                }
            }

            state.activeType == IslandActivityType.CALL -> {
                if (state.callIncoming && state.canAnswerCall) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .background(NothingColors.NothingRed)
                                .clickable { onEndCall() }
                                .padding(vertical = 9.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.CallEnd, null, tint = Color.White, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Rechazar", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        }
                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color(0xFF16A34A))
                                .clickable { IslandNotificationListener.answerCall() }
                                .padding(vertical = 9.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.Call, null, tint = Color.White, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Contestar", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                } else {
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

            state.activeType == IslandActivityType.DELIVERY -> {
                val stages = listOf("Ped", "Env", "Rep", "Ent")
                val activeStage = state.deliveryStage.coerceIn(0, 3)
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    stages.forEachIndexed { idx, label ->
                        Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(4.dp)
                                    .clip(RoundedCornerShape(2.dp))
                                    .background(if (idx <= activeStage) accentColor else Color(0xFF26262E))
                            )
                            Text(
                                text = label,
                                color = if (idx <= activeStage) NothingColors.OffWhite else NothingColors.MutedGray,
                                fontSize = 9.sp,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                    }
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(accentColor.copy(alpha = 0.16f))
                            .clickable { onOpenApp() }
                            .padding(vertical = 8.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.LocalShipping, null, tint = accentColor, modifier = Modifier.size(15.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Abrir ${state.appLabel.ifBlank { "pedido" }}", color = accentColor, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    }
                    if (state.settings.enablePopupWindow) {
                        QuickChip("Pop-up", Modifier.width(68.dp), onClick = onOpenPopup)
                    }
                }
            }

            state.activeType == IslandActivityType.NAVIGATION -> {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier
                            .weight(1f)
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
                    if (state.settings.enablePopupWindow) {
                        QuickChip("Pop-up", Modifier.width(68.dp), onClick = onOpenPopup)
                    }
                }
            }

            state.activeType == IslandActivityType.TIKTOK -> {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    QuickChip("Abrir TikTok", Modifier.weight(1f), onClick = onOpenApp)
                    if (state.settings.enablePopupWindow) {
                        QuickChip("Pop-up", Modifier.width(72.dp), onClick = onOpenPopup)
                    }
                }
            }
        }
    }
}

@Composable
private fun MetricTile(label: String, value: String, color: Color, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(Color(0xFF19191F))
            .padding(vertical = 7.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(value, color = color, fontSize = 13.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
        Text(label, color = NothingColors.MutedGray, fontSize = 9.sp, fontFamily = FontFamily.Monospace)
    }
}

@Composable
private fun AnimatedPadlockIcon(
    isLocked: Boolean,
    tint: Color,
    sizeDp: Int = 13
) {
    val openProgress by animateFloatAsState(
        targetValue = if (isLocked) 0f else 1f,
        animationSpec = spring(dampingRatio = 0.52f, stiffness = 360f),
        label = "padlockOpen"
    )
    Box(
        modifier = Modifier.size((sizeDp + 4).dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(sizeDp.dp)) {
            val w = size.width
            val h = size.height
            val stroke = (w * 0.145f).coerceAtLeast(1.4f)
            val bodyTop = h * 0.44f
            val bodyHeight = h * 0.48f
            val bodyLeft = w * 0.16f
            val bodyWidth = w * 0.68f

            if (openProgress > 0.08f) {
                drawCircle(
                    color = tint.copy(alpha = 0.24f * openProgress),
                    radius = w * (0.45f + openProgress * 0.2f),
                    center = Offset(w * 0.5f, h * 0.52f)
                )
            }

            // Arco del candado: se levanta y gira al desbloquearse
            val shackleLeft = w * 0.29f
            val shackleRight = w * 0.71f
            val shackleLift = h * 0.13f * openProgress
            val shackleBottom = bodyTop + stroke * 0.25f - shackleLift
            val shackleTop = h * 0.10f - shackleLift
            val arcRadius = (shackleRight - shackleLeft) * 0.5f

            rotate(
                degrees = 32f * openProgress,
                pivot = Offset(shackleRight, bodyTop)
            ) {
                val shacklePath = Path().apply {
                    moveTo(shackleLeft, shackleBottom)
                    lineTo(shackleLeft, shackleTop + arcRadius)
                    cubicTo(
                        shackleLeft, shackleTop - arcRadius * 0.25f,
                        shackleRight, shackleTop - arcRadius * 0.25f,
                        shackleRight, shackleTop + arcRadius
                    )
                    lineTo(shackleRight, shackleBottom + shackleLift * 0.35f)
                }
                drawPath(
                    path = shacklePath,
                    color = tint,
                    style = Stroke(width = stroke, cap = StrokeCap.Round)
                )
            }

            // Cuerpo del candado
            drawRoundRect(
                color = tint,
                topLeft = Offset(bodyLeft, bodyTop),
                size = Size(bodyWidth, bodyHeight),
                cornerRadius = CornerRadius(w * 0.16f, w * 0.16f)
            )

            // Ojo de cerradura
            val holeCenter = Offset(w * 0.5f, bodyTop + bodyHeight * 0.43f)
            drawCircle(
                color = Color(0xFF0A0A0D),
                radius = (w * 0.085f).coerceAtLeast(1.1f),
                center = holeCenter
            )
            drawLine(
                color = Color(0xFF0A0A0D),
                start = holeCenter,
                end = Offset(w * 0.5f, bodyTop + bodyHeight * 0.72f),
                strokeWidth = (w * 0.075f).coerceAtLeast(1f),
                cap = StrokeCap.Round
            )
        }
    }
}

@Composable
private fun AnimatedConnectivityIcon(badge: String) {
    val isPositive = badge == "WIFI_ON" || badge == "BT_ON"
    val color = when (badge) {
        "WIFI_ON" -> Color(0xFF22C55E)
        "WIFI_OFF" -> Color(0xFFEF4444)
        "BT_ON" -> Color(0xFF38BDF8)
        "BT_OFF" -> Color(0xFF94A3B8)
        else -> NothingColors.OffWhite
    }
    val icon = when (badge) {
        "WIFI_ON" -> Icons.Default.Wifi
        "WIFI_OFF" -> Icons.Default.WifiOff
        "BT_ON" -> Icons.Default.BluetoothConnected
        "BT_OFF" -> Icons.Default.BluetoothDisabled
        else -> Icons.Default.Wifi
    }

    val pulse = remember { Animatable(0f) }
    val shake = remember { Animatable(0f) }

    LaunchedEffect(badge) {
        if (isPositive) {
            pulse.snapTo(0f)
            pulse.animateTo(1f, tween(durationMillis = 720))
        } else {
            shake.snapTo(0f)
            shake.animateTo(4f, tween(55))
            shake.animateTo(-4f, tween(60))
            shake.animateTo(2.5f, tween(55))
            shake.animateTo(-1.5f, tween(50))
            shake.animateTo(0f, tween(55))
        }
    }

    val scale = if (isPositive) {
        1f + 0.18f * (1f - abs(pulse.value * 2f - 1f))
    } else {
        1f
    }

    Box(
        modifier = Modifier.size(19.dp),
        contentAlignment = Alignment.Center
    ) {
        if (isPositive && pulse.value in 0.01f..0.99f) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val alpha = (1f - pulse.value).coerceIn(0f, 1f)
                drawCircle(
                    color = color.copy(alpha = alpha * 0.55f),
                    radius = size.minDimension * (0.28f + 0.42f * pulse.value),
                    style = Stroke(width = 1.6f)
                )
            }
        }
        Icon(
            imageVector = icon,
            contentDescription = badge,
            tint = color,
            modifier = Modifier
                .size(14.dp)
                .graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                    translationX = shake.value
                }
        )
    }
}

@Composable
private fun RotatingEarbuds3D(sizeDp: Int = 40, accentColor: Color = Color(0xFF38BDF8)) {
    val transition = rememberInfiniteTransition(label = "earbuds3d")
    val spin by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(3400, easing = LinearEasing), RepeatMode.Restart),
        label = "earbudSpin"
    )
    val rad = Math.toRadians(spin.toDouble())
    val depth = kotlin.math.cos(rad).toFloat()
    val shift = kotlin.math.sin(rad).toFloat()

    Canvas(modifier = Modifier.size(sizeDp.dp)) {
        val w = size.width
        val h = size.height
        val cx = w * 0.5f
        val cy = h * 0.44f
        val budScaleX = 0.55f + 0.45f * abs(depth)

        // Anillo orbital sutil estilo Nothing OS
        drawCircle(
            color = accentColor.copy(alpha = 0.22f),
            radius = w * 0.42f,
            center = Offset(cx, h * 0.5f),
            style = Stroke(width = 1.1f)
        )

        fun drawBud(xOffset: Float, alpha: Float, scaleMul: Float) {
            val bx = cx + xOffset
            val headW = w * 0.24f * budScaleX * scaleMul
            val headH = h * 0.22f * scaleMul
            // Cabeza del audífono
            drawRoundRect(
                color = Color.White.copy(alpha = alpha),
                topLeft = Offset(bx - headW * 0.5f, cy - headH * 0.5f),
                size = Size(headW.coerceAtLeast(2f), headH),
                cornerRadius = CornerRadius(headH * 0.5f, headH * 0.5f)
            )
            // Tallo del audífono
            val stemW = (w * 0.085f * budScaleX * scaleMul).coerceAtLeast(1.6f)
            drawRoundRect(
                color = Color(0xFFE5E7EB).copy(alpha = alpha * 0.92f),
                topLeft = Offset(bx - stemW * 0.5f, cy + headH * 0.15f),
                size = Size(stemW, h * 0.34f * scaleMul),
                cornerRadius = CornerRadius(stemW * 0.5f, stemW * 0.5f)
            )
            // LED / rejilla acústica minimalista
            drawCircle(
                color = accentColor.copy(alpha = alpha),
                radius = (w * 0.04f * scaleMul).coerceAtLeast(1f),
                center = Offset(bx, cy)
            )
        }

        val leftX = -shift * (w * 0.19f) - w * 0.07f
        val rightX = shift * (w * 0.19f) + w * 0.07f
        if (depth >= 0f) {
            drawBud(leftX, 0.58f, 0.86f)
            drawBud(rightX, 0.98f, 1.0f)
        } else {
            drawBud(rightX, 0.58f, 0.86f)
            drawBud(leftX, 0.98f, 1.0f)
        }
    }
}

@Composable
private fun CircularProgressRing(
    progress: Float, // -1f = indeterminado
    color: Color,
    sizeDp: Int = 18
) {
    val transition = rememberInfiniteTransition(label = "ringSpin")
    val spinAngle by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(1100, easing = LinearEasing), RepeatMode.Restart),
        label = "ringAngle"
    )
    Canvas(modifier = Modifier.size(sizeDp.dp)) {
        val stroke = (size.minDimension * 0.14f).coerceAtLeast(2f)
        drawCircle(
            color = color.copy(alpha = 0.22f),
            style = Stroke(width = stroke)
        )
        if (progress < 0f) {
            drawArc(
                color = color,
                startAngle = spinAngle,
                sweepAngle = 110f,
                useCenter = false,
                style = Stroke(width = stroke, cap = StrokeCap.Round)
            )
        } else {
            drawArc(
                color = color,
                startAngle = -90f,
                sweepAngle = 360f * progress.coerceIn(0.04f, 1f),
                useCenter = false,
                style = Stroke(width = stroke, cap = StrokeCap.Round)
            )
        }
    }
}

@Composable
private fun AnimatedBellIcon(badge: String) {
    val shake = remember { Animatable(0f) }
    val color = when (badge) {
        "SILENT" -> Color(0xFFEF4444)
        "VIBRATE" -> Color(0xFFF59E0B)
        else -> Color(0xFF22C55E)
    }
    val icon = when (badge) {
        "SILENT" -> Icons.Default.NotificationsOff
        "VIBRATE" -> Icons.Default.VolumeOff
        else -> Icons.Default.NotificationsActive
    }
    LaunchedEffect(badge) {
        shake.snapTo(0f)
        shake.animateTo(-18f, tween(70))
        shake.animateTo(16f, tween(80))
        shake.animateTo(-10f, tween(70))
        shake.animateTo(6f, tween(60))
        shake.animateTo(0f, tween(70))
    }
    Icon(
        imageVector = icon,
        contentDescription = badge,
        tint = color,
        modifier = Modifier
            .size(14.dp)
            .graphicsLayer { rotationZ = shake.value }
    )
}

@Composable
private fun TorchIntensitySliderRow(state: IslandState) {
    val maxLvl = state.torchMaxLevel.coerceAtLeast(1)
    var sliderValue by remember(state.torchLevel, maxLvl) {
        mutableFloatStateOf(state.torchLevel.coerceIn(1, maxLvl).toFloat())
    }
    val normalized = if (maxLvl > 1) ((sliderValue - 1f) / (maxLvl - 1f)).coerceIn(0f, 1f) else if (state.torchActive) 1f else 0f

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(Color(0xFF141419))
            .border(1.dp, Color(0x33FDE047), RoundedCornerShape(14.dp))
            .padding(horizontal = 12.dp, vertical = 9.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Icon(
                    imageVector = if (state.torchActive) Icons.Default.FlashlightOn else Icons.Default.FlashlightOff,
                    contentDescription = "Linterna",
                    tint = Color(0xFFFDE047),
                    modifier = Modifier.size(15.dp)
                )
                Text(
                    text = if (maxLvl > 1) "Intensidad de linterna" else "Linterna activa",
                    color = NothingColors.OffWhite,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium
                )
            }
            Text(
                text = if (maxLvl > 1) "${(normalized * 100).toInt()}%" else "ON",
                color = Color(0xFFFDE047),
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace
            )
        }
        if (maxLvl > 1) {
            Slider(
                value = sliderValue,
                onValueChange = { next ->
                    sliderValue = next
                    NothingIslandOverlayService.setTorchStrengthGlobal(next.toInt())
                },
                valueRange = 1f..maxLvl.toFloat(),
                steps = (maxLvl - 2).coerceAtLeast(0),
                colors = SliderDefaults.colors(
                    thumbColor = Color(0xFFFDE047),
                    activeTrackColor = Color(0xFFFDE047),
                    inactiveTrackColor = Color(0xFF2B2B34)
                ),
                modifier = Modifier.fillMaxWidth().height(20.dp)
            )
        } else {
            QuickChip("Apagar linterna", Modifier.fillMaxWidth()) {
                NothingIslandOverlayService.toggleTorchGlobal()
            }
        }
    }
}

private fun formatClock(): String = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())

private fun formatTimeMs(ms: Long): String {
    val totalSec = (ms / 1000L).coerceAtLeast(0L)
    return "%d:%02d".format(totalSec / 60L, totalSec % 60L)
}

private fun formatSec(totalSec: Int): String {
    val safe = totalSec.coerceAtLeast(0)
    return "%02d:%02d".format(safe / 60, safe % 60)
}
