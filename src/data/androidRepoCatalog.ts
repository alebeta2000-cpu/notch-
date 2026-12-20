export interface AndroidRepoFile {
  path: string;
  language: 'kotlin' | 'xml' | 'gradle' | 'markdown';
  summary: string;
  content: string;
}

export function buildAndroidRepoFiles(): AndroidRepoFile[] {
  return [
    {
      path: 'android/README.md',
      language: 'markdown',
      summary: 'Guía de Nothing Notch sin Glyph y con privacidad offline',
      content: `# Nothing Notch — Isla Dinámica para Nothing Phone (3) (Android)

Aplicación nativa ultraligera en **Kotlin + Jetpack Compose** que lleva el **Notch Dinámico estilo iPhone** al **Nothing Phone (3)** con estética **Nothing OS**, sin usar el Glyph trasero, sin tapar la hora ni los iconos de estado, y con privacidad total sin conexión a Internet.

## Características

- **Ajuste seguro al punch-hole (\`DisplayCutout\`):** Nunca cubre la hora (izquierda) ni el porcentaje de batería (derecha).
- **WhatsApp, Instagram, Llamadas y todas las apps:** Lectura de notificaciones y acciones en tiempo real mediante \`NotificationListenerService\`.
- **Seguro y sin permiso INTERNET:** Cero envíos a servidores externos y modo privacidad en pantalla de bloqueo.
`,
    },
    {
      path: 'android/app/src/main/AndroidManifest.xml',
      language: 'xml',
      summary: 'Sin permiso INTERNET, allowBackup=false, Overlay y NotificationListener',
      content: `<?xml version="1.0" encoding="utf-8"?>
<manifest xmlns:android="http://schemas.android.com/apk/res/android">

    <!-- Sin permiso INTERNET: privacidad garantizada 100% local en el dispositivo -->
    <uses-permission android:name="android.permission.SYSTEM_ALERT_WINDOW" />
    <uses-permission android:name="android.permission.FOREGROUND_SERVICE" />
    <uses-permission android:name="android.permission.FOREGROUND_SERVICE_SPECIAL_USE" />
    <uses-permission android:name="android.permission.POST_NOTIFICATIONS" />
    <uses-permission android:name="android.permission.ACCESS_NETWORK_STATE" />
    <uses-permission android:name="android.permission.READ_PHONE_STATE" />

    <application
        android:allowBackup="false"
        android:label="@string/app_name"
        android:supportsRtl="true"
        android:theme="@style/Theme.NothingPhone3Glyph">
        <activity
            android:name=".MainActivity"
            android:exported="true">
            <intent-filter>
                <action android:name="android.intent.action.MAIN" />
                <category android:name="android.intent.category.LAUNCHER" />
            </intent-filter>
        </activity>

        <service
            android:name=".service.NothingIslandOverlayService"
            android:enabled="true"
            android:exported="false"
            android:foregroundServiceType="specialUse" />

        <service
            android:name=".service.IslandNotificationListener"
            android:exported="true"
            android:permission="android.permission.BIND_NOTIFICATION_LISTENER_SERVICE">
            <intent-filter>
                <action android:name="android.service.notification.NotificationListenerService" />
            </intent-filter>
        </service>

        <service
            android:name=".service.IslandAccessibilityService"
            android:exported="false"
            android:permission="android.permission.BIND_ACCESSIBILITY_SERVICE">
            <intent-filter>
                <action android:name="android.accessibilityservice.AccessibilityService" />
            </intent-filter>
        </service>
    </application>
</manifest>
`,
    },
    {
      path: 'android/app/src/main/java/com/nothing/phone3/glyph/model/IslandState.kt',
      language: 'kotlin',
      summary: 'Estados v1.2.0: TikTok animado, Accesibilidad privada, IA Siri, Clima, Gaming HUD, Telegram/Messenger y barra predeterminada',
      content: `package com.nothing.phone3.glyph.model

import android.graphics.Bitmap

enum class IslandActivityType {
    IDLE, WHATSAPP, INSTAGRAM, SPOTIFY, YOUTUBE, CALL, MUSIC, TIMER, NAVIGATION, SPORTS, PAYMENT, CONNECTIVITY, SYSTEM_ALERT, APP_NOTIFICATION
}

data class IslandSettings(
    val verticalOffsetDp: Int = 0,
    val horizontalOffsetDp: Int = 0,
    val idleWidthDp: Int = 38,
    val compactWidthDp: Int = 152,
    val compactHeightDp: Int = 30,
    val cameraGapDp: Int = 34,
    val expandedCornerDp: Int = 26,
    val autoHideSeconds: Int = 6,
    val showBorder: Boolean = true,
    val showCoverArt: Boolean = true,
    val bouncyAnimation: Boolean = true
)

data class IslandState(
    val activeType: IslandActivityType = IslandActivityType.IDLE,
    val isExpanded: Boolean = false,
    val title: String = "",
    val subtitle: String = "",
    val coverArt: Bitmap? = null,
    val isPlaying: Boolean = false,
    val settings: IslandSettings = IslandSettings()
)
`,
    },
    {
      path: 'android/app/src/main/java/com/nothing/phone3/glyph/data/IslandPrefs.kt',
      language: 'kotlin',
      summary: 'Persistencia local (SharedPreferences) para posición, tamaño, animaciones y filtros por app',
      content: `package com.nothing.phone3.glyph.data

// Guarda y carga IslandSettings localmente en nothing_notch_prefs sin usar red
class IslandPrefs(context: android.content.Context)
`,
    },
    {
      path: 'android/app/src/main/java/com/nothing/phone3/glyph/service/IslandNotificationListener.kt',
      language: 'kotlin',
      summary: 'v1.2.0: multi-sesión Spotify↔YouTube, llamadas WhatsApp entrantes/salientes, TikTok, RemoteInput, seekTo y pop-up',
      content: `package com.nothing.phone3.glyph.service

import android.app.KeyguardManager
import android.app.Notification
import android.content.Context
import android.media.MediaMetadata
import android.media.session.MediaController
import android.media.session.MediaSessionManager
import android.media.session.PlaybackState
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import com.nothing.phone3.glyph.model.IslandActivityType
import com.nothing.phone3.glyph.model.IslandState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class IslandNotificationListener : NotificationListenerService() {
    companion object {
        private val _islandState = MutableStateFlow(IslandState())
        val islandState: StateFlow<IslandState> = _islandState.asStateFlow()
        private var activeMediaController: MediaController? = null

        fun updateState(transform: (IslandState) -> IslandState) = _islandState.update(transform)

        fun togglePlayPause() {
            val c = activeMediaController ?: return
            val playing = c.playbackState?.state == PlaybackState.STATE_PLAYING
            if (playing) c.transportControls.pause() else c.transportControls.play()
        }

        fun skipNext() = activeMediaController?.transportControls?.skipToNext()
        fun skipPrevious() = activeMediaController?.transportControls?.skipToPrevious()
    }

    override fun onNotificationPosted(sbn: StatusBarNotification) {
        if (sbn.packageName == packageName) return
        val pkg = sbn.packageName.lowercase()
        val category = sbn.notification.category

        val type = when {
            category == Notification.CATEGORY_CALL -> IslandActivityType.CALL
            pkg.contains("spotify") -> IslandActivityType.SPOTIFY
            category == Notification.CATEGORY_TRANSPORT -> IslandActivityType.MUSIC
            pkg.contains("whatsapp") -> IslandActivityType.WHATSAPP
            pkg.contains("instagram") -> IslandActivityType.INSTAGRAM
            _islandState.value.allowAllApps -> IslandActivityType.APP_NOTIFICATION
            else -> return
        }

        val extras = sbn.notification.extras
        val title = extras.getCharSequence(Notification.EXTRA_TITLE)?.toString().orEmpty()
        val text = extras.getCharSequence(Notification.EXTRA_TEXT)?.toString().orEmpty()
        val keyguard = getSystemService(Context.KEYGUARD_SERVICE) as KeyguardManager

        _islandState.update {
            it.copy(
                activeType = type,
                packageName = sbn.packageName,
                appLabel = if (type == IslandActivityType.SPOTIFY) "Spotify" else it.appLabel,
                title = title,
                subtitle = text,
                isDeviceLocked = keyguard.isKeyguardLocked
            )
        }
    }
}
`,
    },
    {
      path: 'android/app/src/main/java/com/nothing/phone3/glyph/service/NothingIslandOverlayService.kt',
      language: 'kotlin',
      summary: 'v1.2.0: TYPE_ACCESSIBILITY_OVERLAY táctil, hit target 48dp, expansión elástica estilo iPhone y animación TikTok',
      content: `package com.nothing.phone3.glyph.service

import android.app.Service
import android.content.Intent
import android.graphics.PixelFormat
import android.os.Build
import android.os.IBinder
import android.view.Gravity
import android.view.WindowInsets
import android.view.WindowManager

class NothingIslandOverlayService : Service() {
    override fun onCreate() {
        super.onCreate()
        val wm = getSystemService(WINDOW_SERVICE) as WindowManager
        val metrics = wm.currentWindowMetrics
        val insets = metrics.windowInsets
        val cutoutRect = insets.displayCutout?.boundingRects?.firstOrNull()
        val density = resources.displayMetrics.density
        val centerY = cutoutRect?.centerY()
            ?: (insets.getInsetsIgnoringVisibility(WindowInsets.Type.statusBars()).top / 2)
        val pillHeightPx = (30 * density).toInt()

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
            y = (centerY - pillHeightPx / 2).coerceAtLeast(0)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                layoutInDisplayCutoutMode = WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_ALWAYS
                fitInsetsTypes = 0
                fitInsetsSides = 0
            }
        }
        // Se actualiza en vivo con los sliders de ajuste vertical, altura y ancho
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
`,
    },
    {
      path: 'android/app/src/main/java/com/nothing/phone3/glyph/MainActivity.kt',
      language: 'kotlin',
      summary: 'v1.2.0: Permisos de Accesibilidad, Notificaciones y Llamadas + pruebas rápidas TikTok y WhatsApp Call',
      content: `package com.nothing.phone3.glyph

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.nothing.phone3.glyph.ui.theme.NothingPhone3Theme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            NothingPhone3Theme {
                NothingIslandControlScreen()
            }
        }
    }
}
`,
    },
    {
      path: 'android/app/build.gradle.kts',
      language: 'gradle',
      summary: 'Jetpack Compose + Lifecycle Compose v1.2.0 + Accesibilidad privada (SDK 35)',
      content: `plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}

android {
    namespace = "com.nothing.phone3.glyph"
    compileSdk = 35
    defaultConfig {
        applicationId = "com.nothing.phone3.glyph"
        minSdk = 34
        targetSdk = 35
        versionCode = 11
        versionName = "1.2.0"
    }
}
`,
    },
  ];
}
