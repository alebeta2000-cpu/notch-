package com.nothing.phone3.glyph.model

import android.app.PendingIntent
import android.graphics.Bitmap

enum class IslandActivityType {
    IDLE,
    WHATSAPP,
    TELEGRAM,
    MESSENGER,
    INSTAGRAM,
    SPOTIFY,
    YOUTUBE,
    TIKTOK,
    CALL,
    MUSIC,
    TIMER,
    RECORDER,
    HOTSPOT,
    NAVIGATION,
    DELIVERY,
    SPORTS,
    AI_ASSISTANT,
    WEATHER,
    GAMING,
    CLIPBOARD,
    QR_WALLET,
    PAYMENT,
    CONNECTIVITY,
    SYSTEM_ALERT,
    APP_LAUNCH,
    POMODORO,
    TELEMETRY,
    PASSWORD_GEN,
    CONTEXTUAL_ACTION,
    WORKOUT,
    APP_CLOSE,
    DOWNLOAD,
    SHORTCUT,
    APP_NOTIFICATION
}

enum class NavTurnDirection {
    STRAIGHT,
    LEFT,
    RIGHT,
    UTURN,
    ROUNDABOUT,
    ARRIVE
}

data class MediaSnapshot(
    val type: IslandActivityType = IslandActivityType.SPOTIFY,
    val packageName: String = "",
    val appLabel: String = "",
    val title: String = "",
    val artist: String = "",
    val coverArt: Bitmap? = null,
    val isPlaying: Boolean = false,
    val positionMs: Long = 0L,
    val durationMs: Long = 0L,
    val lastUpdateRealtimeMs: Long = 0L,
    val contentIntent: PendingIntent? = null
)

data class SecondaryActivity(
    val type: IslandActivityType,
    val packageName: String = "",
    val appLabel: String = "",
    val title: String = "",
    val subtitle: String = "",
    val coverArt: Bitmap? = null,
    val isPlaying: Boolean = false,
    val navDirection: NavTurnDirection = NavTurnDirection.STRAIGHT,
    val navEta: String = "",
    val timerRemainingSec: Int = 0,
    val callStartRealtimeMs: Long = 0L
)

data class IslandSettings(
    // Geometría y posición libre (centro, izquierda, derecha o bajo pantalla)
    val verticalOffsetDp: Int = 0,
    val horizontalOffsetDp: Int = 0,
    val idleWidthDp: Int = 38,
    val compactWidthDp: Int = 158,
    val compactHeightDp: Int = 30,
    val cameraGapDp: Int = 34,
    val expandedCornerDp: Int = 26,
    val autoHideSeconds: Int = 6,
    // Estilo y tema
    val showBorder: Boolean = true,
    val showCoverArt: Boolean = true,
    val bouncyAnimation: Boolean = true,
    val enableEdgeLed: Boolean = true,
    val enableMaterialYou: Boolean = false,
    // Barra principal predeterminada (limpia: hora + Wi-Fi por defecto)
    val enableDefaultNotifBar: Boolean = true,
    val defaultBarShowBattery: Boolean = false,
    val defaultBarShowBluetooth: Boolean = false,
    // Funciones avanzadas exclusivas de Android & Nothing OS
    val enableQuickReply: Boolean = true,
    val enablePopupWindow: Boolean = true,
    val enableClipboardShelf: Boolean = true,
    val enableGamingHud: Boolean = true,
    val showAppLaunchAnim: Boolean = true,
    val monochromeFocus: Boolean = false,
    val enableContextualChips: Boolean = true,
    val enableAirWaveGesture: Boolean = false,
    val doubleTapAction: String = "torch", // "torch", "dnd", "wallet", "expand"
    val swipeLeftAction: String = "hide",  // "hide", "dnd", "silent"
    // Categorías de apps
    val allowSpotify: Boolean = true,
    val allowYouTube: Boolean = true,
    val allowTikTok: Boolean = true,
    val allowWhatsApp: Boolean = true,
    val allowTelegram: Boolean = true,
    val allowMessenger: Boolean = true,
    val allowInstagram: Boolean = true,
    val allowCalls: Boolean = true,
    val allowNavigation: Boolean = true,
    val allowDelivery: Boolean = true,
    val allowWorkout: Boolean = true,
    val allowSports: Boolean = true,
    val allowAI: Boolean = true,
    val allowWeather: Boolean = true,
    val allowSystemAlerts: Boolean = true,
    val allowPrivacyDots: Boolean = true,
    val allowSplitIsland: Boolean = true,
    val allowGestures: Boolean = true,
    val touchSafeMode: Boolean = false,
    val hideInFullscreenVideo: Boolean = true,
    val showQuickToolsInIdle: Boolean = false,
    val preferredAI: String = "auto", // "auto", "gemini", "chatgpt", "claude", "perplexity", "copilot", "deepseek", "grok", "meta"
    val allowOtherApps: Boolean = true,
    val hideContentOnLockScreen: Boolean = false,
    val weatherReminderMinutes: Int = 15, // 0=off, 10, 15, 30, 60
    val showJellyBounceOnIdleTap: Boolean = true,
    val torchIntensityLevel: Int = 1,
    val shortTapOpensApp: Boolean = true
)

data class IslandState(
    val activeType: IslandActivityType = IslandActivityType.IDLE,
    val isExpanded: Boolean = false,
    val packageName: String = "",
    val appLabel: String = "",
    val title: String = "",
    val subtitle: String = "",
    val coverArt: Bitmap? = null,
    // Multimedia universal
    val isPlaying: Boolean = false,
    val mediaPositionMs: Long = 0L,
    val mediaDurationMs: Long = 0L,
    val mediaUpdateRealtimeMs: Long = 0L,
    val hasActiveMedia: Boolean = false,
    // Respuesta rápida (WhatsApp, Telegram, Messenger)
    val replyRemoteInputKey: String = "",
    val hasQuickReply: Boolean = false,
    // Llamadas
    val callStartRealtimeMs: Long = 0L,
    val callMuted: Boolean = false,
    val callIncoming: Boolean = false,
    val canAnswerCall: Boolean = false,
    // Temporizador / Grabadora
    val timerRemainingSec: Int = 0,
    val timerRunning: Boolean = false,
    // Navegación GPS y Entregas (Google Maps, Waze, Uber, DiDi, Rappi, Amazon, Mercado Libre)
    val navDirection: NavTurnDirection = NavTurnDirection.STRAIGHT,
    val navDistance: String = "",
    val navEta: String = "",
    val deliveryEtaText: String = "",
    val deliveryStage: Int = 0,
    // Modo Ejercicio / Actividad (automático desde apps fitness u offline integrado)
    val workoutMode: String = "Correr",
    val workoutElapsedSec: Int = 0,
    val workoutRunning: Boolean = false,
    val workoutKcal: Int = 0,
    val workoutDistance: String = "",
    val workoutHeartRate: String = "",
    // Marcadores deportivos
    val scoreHome: String = "",
    val scoreAway: String = "",
    val scoreDetail: String = "",
    // IA (ChatGPT, Claude, Gemini) estilo Siri
    val aiProvider: String = "",
    // Clima
    val weatherTemp: String = "",
    val weatherCondition: String = "",
    val weatherCity: String = "",
    val lastWeatherTemp: String = "",
    val lastWeatherCondition: String = "",
    val lastWeatherCity: String = "",
    // Descargas / Quick Share / Atajos
    val transferProgress: Float = -1f,
    val transferIndeterminate: Boolean = false,
    // Linterna y modos de concentración
    val torchActive: Boolean = false,
    val torchMaxLevel: Int = 1,
    val torchLevel: Int = 1,
    val focusModeName: String = "",
    // Hardware y barra de estado en tiempo real
    val systemBadge: String = "",
    val batteryLevel: Int = -1,
    val isCharging: Boolean = false,
    val chargingWatts: Int = 0,
    val batteryTempC: Float = 0f,
    val wifiConnected: Boolean = false,
    val wifiLabel: String = "",
    val bluetoothConnected: Boolean = false,
    val btDeviceName: String = "",
    val btBatteryLevel: Int = -1,
    val btBatteryLeft: Int = -1,
    val btBatteryRight: Int = -1,
    val btBatteryCase: Int = -1,
    val hotspotActive: Boolean = false,
    // Gaming HUD (FPS / Temp / RAM reales)
    val currentFps: Int = 0,
    val ramUsedPct: Int = 0,
    // Portapapeles, Stash y productividad Nothing OS
    val clipboardHistory: List<String> = emptyList(),
    val shelfItems: List<String> = emptyList(),
    val contextualActionType: String = "", // "maps", "track", "otp", "url"
    val contextualPayload: String = "",
    val pomodoroTotalSec: Int = 1500,
    val pomodoroRemainingSec: Int = 1500,
    val pomodoroRunning: Boolean = false,
    val generatedPassword: String = "",
    val networkTypeLabel: String = "Wi-Fi",
    // Privacidad (verde cámara / naranja micrófono / azul GPS)
    val privacyCamActive: Boolean = false,
    val privacyMicActive: Boolean = false,
    val privacyGpsActive: Boolean = false,
    // Multitarea dividida y gestos
    val secondary: SecondaryActivity? = null,
    val isSwipedHidden: Boolean = false,
    val swipeHiddenSide: Int = 1, // -1 izquierda, 1 derecha
    val contentIntent: PendingIntent? = null,
    val isDeviceLocked: Boolean = false,
    val isFullscreenHidden: Boolean = false,
    val quickDrawerOpen: Boolean = false,
    val eventSeq: Long = 0L,
    val dropletSeq: Long = 0L,
    val liveActivityTuckSeq: Long = 0L,
    val jellyBounceSeq: Long = 0L,
    val screenWakeSeq: Long = 0L,
    val unlockSeq: Long = 0L,
    val connEventType: String = "", // "wifi_on", "wifi_off", "bt_on", "bt_off"
    val connEventSeq: Long = 0L,
    val settings: IslandSettings = IslandSettings()
)
