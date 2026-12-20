package com.nothing.phone3.glyph.model

import android.app.PendingIntent
import android.graphics.Bitmap

enum class IslandActivityType {
    IDLE,
    WHATSAPP,
    INSTAGRAM,
    SPOTIFY,
    YOUTUBE,
    CALL,
    MUSIC,
    TIMER,
    NAVIGATION,
    SPORTS,
    PAYMENT,
    CONNECTIVITY,
    SYSTEM_ALERT,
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
    val verticalOffsetDp: Int = 0,
    val horizontalOffsetDp: Int = 0,
    val idleWidthDp: Int = 38,
    val compactWidthDp: Int = 156,
    val compactHeightDp: Int = 30,
    val cameraGapDp: Int = 34,
    val expandedCornerDp: Int = 26,
    val autoHideSeconds: Int = 6,
    val showBorder: Boolean = true,
    val showCoverArt: Boolean = true,
    val bouncyAnimation: Boolean = true,
    val allowSpotify: Boolean = true,
    val allowYouTube: Boolean = true,
    val allowWhatsApp: Boolean = true,
    val allowInstagram: Boolean = true,
    val allowCalls: Boolean = true,
    val allowNavigation: Boolean = true,
    val allowSports: Boolean = true,
    val allowSystemAlerts: Boolean = true,
    val allowPrivacyDots: Boolean = true,
    val allowSplitIsland: Boolean = true,
    val allowGestures: Boolean = true,
    val touchSafeMode: Boolean = true,
    val allowOtherApps: Boolean = true,
    val hideContentOnLockScreen: Boolean = true
)

data class IslandState(
    val activeType: IslandActivityType = IslandActivityType.IDLE,
    val isExpanded: Boolean = false,
    val packageName: String = "",
    val appLabel: String = "",
    val title: String = "",
    val subtitle: String = "",
    val coverArt: Bitmap? = null,
    val isPlaying: Boolean = false,
    val mediaPositionMs: Long = 0L,
    val mediaDurationMs: Long = 0L,
    val mediaUpdateRealtimeMs: Long = 0L,
    val hasActiveMedia: Boolean = false,
    // Llamadas
    val callStartRealtimeMs: Long = 0L,
    val callMuted: Boolean = false,
    // Temporizador
    val timerRemainingSec: Int = 0,
    val timerRunning: Boolean = false,
    // Navegación GPS (Google Maps / Waze / Uber / DiDi)
    val navDirection: NavTurnDirection = NavTurnDirection.STRAIGHT,
    val navDistance: String = "",
    val navEta: String = "",
    // Marcadores deportivos
    val scoreHome: String = "",
    val scoreAway: String = "",
    val scoreDetail: String = "",
    // Sistema / conexiones / pagos
    val systemBadge: String = "",
    val batteryLevel: Int = -1,
    // Privacidad (punto verde cámara / punto naranja micrófono)
    val privacyCamActive: Boolean = false,
    val privacyMicActive: Boolean = false,
    // Multitarea dividida y gestos
    val secondary: SecondaryActivity? = null,
    val isSwipedHidden: Boolean = false,
    val swipeHiddenSide: Int = 1, // -1 izquierda, 1 derecha
    val contentIntent: PendingIntent? = null,
    val isDeviceLocked: Boolean = false,
    val eventSeq: Long = 0L,
    val settings: IslandSettings = IslandSettings()
)
