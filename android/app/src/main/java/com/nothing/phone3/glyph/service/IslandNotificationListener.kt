package com.nothing.phone3.glyph.service

import android.app.ActivityOptions
import android.app.KeyguardManager
import android.app.Notification
import android.app.PendingIntent
import android.app.Person
import android.app.RemoteInput
import android.content.ClipData
import android.content.ClipboardManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Rect
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import android.graphics.drawable.Icon
import android.media.AudioManager
import android.media.MediaMetadata
import android.media.session.MediaController
import android.media.session.MediaSession
import android.media.session.MediaSessionManager
import android.media.session.PlaybackState
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.provider.Settings
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import com.nothing.phone3.glyph.data.IslandPrefs
import com.nothing.phone3.glyph.model.IslandActivityType
import com.nothing.phone3.glyph.model.IslandSettings
import com.nothing.phone3.glyph.model.IslandState
import com.nothing.phone3.glyph.model.MediaSnapshot
import com.nothing.phone3.glyph.model.NavTurnDirection
import com.nothing.phone3.glyph.model.SecondaryActivity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.security.SecureRandom
import java.util.concurrent.ConcurrentHashMap

/**
 * Núcleo de Nothing Notch v1.0.8 (100% offline, sin INTERNET ni Glyph):
 * - Cero trabas: decodificación asíncrona de portadas/avatares y caché de nombres de app.
 * - WhatsApp y todas las apps primero: soporte completo para MessagingStyle, BigText y TextLines.
 * - Spotify, YouTube y YouTube Music con portada, ecualizador y progreso real (MediaController.Callback).
 * - Google Maps, Waze, Uber, DiDi y entregas con indicaciones giro a giro, distancia y ETA.
 * - Marcadores deportivos, pagos/NFC, conectividad/auriculares y alertas del sistema.
 * - Multitarea dividida (cápsula principal + burbuja circular secundaria intercambiable).
 */
class IslandNotificationListener : NotificationListenerService() {

    companion object {
        private val _islandState = MutableStateFlow(IslandState())
        val islandState: StateFlow<IslandState> = _islandState.asStateFlow()

        private val mainHandler = Handler(Looper.getMainLooper())
        private val listenerScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
        private val bgScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
        private val appLabelCache = ConcurrentHashMap<String, String>()

        @Volatile
        private var listenerInstance: IslandNotificationListener? = null
        private var prefsInitialized = false
        private var autoHideJob: Job? = null
        private var pomodoroJob: Job? = null
        private var workoutJob: Job? = null

        private var activeMediaController: MediaController? = null
        private var activeMediaSnapshot: MediaSnapshot? = null
        private var mediaDismissedKey: String = ""

        private var callEndPendingIntent: PendingIntent? = null
        private var callAnswerPendingIntent: PendingIntent? = null
        @Volatile
        private var activeCallFromA11y: Boolean = false
        @Volatile
        private var activeCallKey: String = ""
        private var timerActionPendingIntent: PendingIntent? = null
        private var timerContentIntent: PendingIntent? = null
        private var navContentIntent: PendingIntent? = null
        private var quickReplyAction: Notification.Action? = null
        private var quickReplyRemoteInput: RemoteInput? = null

        private var lastNotifKey: String = ""
        private var lastNotifTimeMs: Long = 0L
        private var lastMediaEmitTimeMs: Long = 0L
        private var lastMediaEmitKey: String = ""
        private var cachedCoverKey: String = ""
        private var cachedCoverBitmap: Bitmap? = null

        private val DISTANCE_REGEX = Regex("""\b\d+(?:[.,]\d+)?\s?(?:m|km|ft|mi)\b""", RegexOption.IGNORE_CASE)
        private val ETA_REGEX = Regex("""\b(?:\d{1,2}\s?(?:min|h|hr)|(?:[01]?\d|2[0-3]):[0-5]\d)\b""", RegexOption.IGNORE_CASE)
        private val TIMER_REGEX = Regex("""\b(?:(\d{1,2}):)?(\d{1,2}):(\d{2})\b""")
        private val SCORE_REGEX = Regex("""\b(\d{1,2})\s*[-–:]\s*(\d{1,2})\b""")
        private val TEMP_REGEX = Regex("""(-?\d{1,2})\s*°\s*[CF]?""")
        private val BT_LEFT_REGEX = Regex("""(?:L|Izq\.?|Left)\s*:?\s*(\d{1,3})\s*%""", RegexOption.IGNORE_CASE)
        private val BT_RIGHT_REGEX = Regex("""(?:R|Der\.?|Right)\s*:?\s*(\d{1,3})\s*%""", RegexOption.IGNORE_CASE)
        private val BT_CASE_REGEX = Regex("""(?:Case|Estuche|Caja)\s*:?\s*(\d{1,3})\s*%""", RegexOption.IGNORE_CASE)
        private val TRACKING_REGEX = Regex("""\b(?:1Z[0-9A-Z]{16}|[A-Z]{2}\d{9}[A-Z]{2}|\d{12,20})\b""")
        private val OTP_REGEX = Regex("""(?:c[oó]digo|code|otp|clave|pin|token|verificaci[oó]n)\D{0,14}(\d{4,8})\b""", RegexOption.IGNORE_CASE)
        private val URL_REGEX = Regex("""https?://[^\s<>"]+""", RegexOption.IGNORE_CASE)
        private val ADDRESS_REGEX = Regex("""\b(?:av\.?|avenida|calle|blvd\.?|boulevard|col\.?|colonia)\s+[A-Za-zÁÉÍÓÚáéíóúñÑ0-9 ,.#-]{6,48}""", RegexOption.IGNORE_CASE)
        private val DELIVERY_ETA_REGEX = Regex("""(?:llega(?:r[aá])?(?:\s+hoy|\s+ma[ñn]ana)?\s*(?:antes\s+de\s+las\s+)?\d{1,2}:\d{2}(?:\s*[-–]\s*\d{1,2}:\d{2})?|hoy\s+(?:de\s+)?\d{1,2}:\d{2}(?:\s*[-–]\s*\d{1,2}:\d{2})?|ma[ñn]ana\s+\d{1,2}:\d{2}|entre\s+\d{1,2}:\d{2}\s+y\s+\d{1,2}:\d{2}|\d{1,2}:\d{2}\s*[-–]\s*\d{1,2}:\d{2})""", RegexOption.IGNORE_CASE)
        private val WORKOUT_DIST_REGEX = Regex("""\b\d+(?:[.,]\d+)?\s?(?:km|m|mi)\b""", RegexOption.IGNORE_CASE)
        private val WORKOUT_KCAL_REGEX = Regex("""\b(\d{1,4})\s?(?:kcal|cal)\b""", RegexOption.IGNORE_CASE)
        private val WORKOUT_HR_REGEX = Regex("""\b(\d{2,3})\s?(?:bpm|lpm)\b""", RegexOption.IGNORE_CASE)
        private val PASSWORD_CHARS = "ABCDEFGHJKLMNPQRSTUVWXYZabcdefghijkmnopqrstuvwxyz23456789!@#$%&*-_"
        private val secureRandom = SecureRandom()

        private val BLOCKED_PACKAGES = setOf(
            "android",
            "com.android.systemui",
            "com.nothing.systemui",
            "com.google.android.gms",
            "com.android.settings",
            "com.android.vending",
            "com.android.providers.downloads",
            "com.android.inputmethod.latin",
            "com.google.android.inputmethod.latin",
            "com.google.android.googlequicksearchbox"
        )

        private val BLOCKED_TITLES = setOf(
            "sistema android",
            "android system",
            "nothing notch",
            "nothing notch activo"
        )

        private val NAV_PACKAGES = setOf(
            "com.google.android.apps.maps",
            "com.waze",
            "com.cabify.rider"
        )

        private val DELIVERY_PACKAGES = setOf(
            "com.ubercab",
            "com.ubercab.eats",
            "com.didiglobal.passenger",
            "com.didiglobal.food",
            "com.grability.rappi",
            "com.mercadolibre",
            "com.amazon.mShop.android.shopping",
            "com.amazon.flex.rabbit"
        )

        private val WORKOUT_KEYWORDS = setOf(
            "strava", "nike.plusgps", "adidas.running", "runtastic", "garmin",
            "fitbit", "huawei.health", "xiaomi.wearable", "mi.health",
            "shealth", "google.android.apps.fitness", "polar", "coros", "peloton"
        )

        private val AI_KEYWORDS = setOf(
            "openai.chatgpt", "anthropic.claude", "google.android.apps.bard",
            "perplexity", "microsoft.copilot", "gemini", "deepseek", "x.grok"
        )

        private val WEATHER_KEYWORDS = setOf(
            "weather", "clima", "accuweather", "weatherchannel", "breezy"
        )

        private val SPORTS_KEYWORDS = setOf(
            "sofascore", "flashscore", "onefootball", "espn", "fotmob", "laliga", "nba", "fifa"
        )

        private val PAYMENT_KEYWORDS = setOf(
            "wallet", "nfcpay", "gpay", "pay", "bbva", "santander", "banorte", "nu.", "mercadopago", "biometric"
        )

        private val CONNECTIVITY_KEYWORDS = setOf(
            "bluetooth", "nearby", "quickshare", "airdrop", "cast", "earbuds", "nothing.smartcenter"
        )

        fun isNotificationListenerEnabled(context: Context): Boolean {
            return try {
                val flat = Settings.Secure.getString(
                    context.contentResolver,
                    "enabled_notification_listeners"
                ) ?: return false
                val target = ComponentName(context, IslandNotificationListener::class.java).flattenToString()
                flat.split(':').any { it.equals(target, ignoreCase = true) || it.contains(context.packageName) }
            } catch (_: Exception) {
                false
            }
        }

        fun initSettings(context: Context) {
            if (prefsInitialized) return
            val loaded = IslandPrefs(context).load()
            prefsInitialized = true
            _islandState.update { it.copy(settings = loaded) }
        }

        fun updateSettings(context: Context, transform: (IslandSettings) -> IslandSettings) {
            val prefs = IslandPrefs(context)
            val next = transform(_islandState.value.settings)
            prefs.save(next)
            prefsInitialized = true
            _islandState.update { state ->
                val activeAllowed = isTypeAllowed(state.activeType, next)
                val sec = if (next.allowSplitIsland) state.secondary else null
                if (!activeAllowed && state.activeType != IslandActivityType.IDLE) {
                    val media = activeMediaSnapshot
                    if (media != null && isTypeAllowed(media.type, next) && media.isPlaying) {
                        applyMediaToState(state.copy(settings = next, secondary = sec), media, bumpSeq = false)
                    } else {
                        state.copy(
                            settings = next,
                            secondary = sec,
                            activeType = IslandActivityType.IDLE,
                            isExpanded = false,
                            title = "",
                            subtitle = "",
                            coverArt = null,
                            hasActiveMedia = media != null && isTypeAllowed(media.type, next)
                        )
                    }
                } else {
                    state.copy(settings = next, secondary = sec)
                }
            }
        }

        fun resetSettings(context: Context): IslandSettings {
            val defaults = IslandPrefs(context).reset()
            prefsInitialized = true
            _islandState.update { it.copy(settings = defaults) }
            return defaults
        }

        fun updateState(transform: (IslandState) -> IslandState) {
            _islandState.update(transform)
        }

        fun setPrivacyState(camActive: Boolean? = null, micActive: Boolean? = null) {
            _islandState.update { state ->
                val nextCam = camActive ?: state.privacyCamActive
                val nextMic = micActive ?: state.privacyMicActive
                if (nextCam == state.privacyCamActive && nextMic == state.privacyMicActive) {
                    state
                } else {
                    state.copy(privacyCamActive = nextCam, privacyMicActive = nextMic)
                }
            }
        }

        fun pushSystemAlert(
            badge: String,
            title: String,
            subtitle: String,
            type: IslandActivityType = IslandActivityType.SYSTEM_ALERT,
            batteryLevel: Int = -1,
            durationMs: Long = 4500L
        ) {
            val current = _islandState.value
            if (!current.settings.allowSystemAlerts) return
            if (current.activeType == IslandActivityType.CALL) return

            val maybeSecondary = if (current.settings.allowSplitIsland && isLiveBackgroundType(current.activeType)) {
                toSecondary(current)
            } else current.secondary

            _islandState.update { state ->
                state.copy(
                    activeType = type,
                    appLabel = when (type) {
                        IslandActivityType.PAYMENT -> "Pago y seguridad"
                        IslandActivityType.CONNECTIVITY -> "Conexión"
                        else -> "Sistema"
                    },
                    title = title,
                    subtitle = subtitle,
                    systemBadge = badge,
                    batteryLevel = if (batteryLevel >= 0) batteryLevel else state.batteryLevel,
                    coverArt = null,
                    secondary = maybeSecondary,
                    isSwipedHidden = false,
                    eventSeq = state.eventSeq + 1L
                )
            }
            scheduleAutoHide(durationMs.coerceAtLeast(0L))
        }

        fun hideBySwipe(side: Int) {
            _islandState.update {
                if (it.activeType == IslandActivityType.IDLE) it
                else it.copy(isExpanded = false, isSwipedHidden = true, swipeHiddenSide = if (side < 0) -1 else 1)
            }
        }

        fun restoreFromSwipe() {
            _islandState.update { it.copy(isSwipedHidden = false) }
        }

        fun showTikTokPresence(pkg: String) {
            val current = _islandState.value
            if (!current.settings.allowTikTok) return
            if (current.activeType == IslandActivityType.CALL || current.activeType == IslandActivityType.NAVIGATION) return
            val sec = if (current.settings.allowSplitIsland && isLiveBackgroundType(current.activeType) && current.activeType != IslandActivityType.TIKTOK) {
                toSecondary(current)
            } else current.secondary
            _islandState.update {
                it.copy(
                    activeType = IslandActivityType.TIKTOK,
                    packageName = pkg,
                    appLabel = "TikTok",
                    title = "TikTok",
                    subtitle = "Viendo videos ahora",
                    secondary = sec,
                    isSwipedHidden = false,
                    eventSeq = it.eventSeq + 1L
                )
            }
        }

        fun clearTikTokIfActive() {
            if (_islandState.value.activeType == IslandActivityType.TIKTOK) {
                restoreMediaOrIdle()
            }
        }

        fun showAIPresence(pkg: String, providerName: String) {
            val current = _islandState.value
            if (!current.settings.allowAI) return
            if (current.activeType == IslandActivityType.CALL || current.activeType == IslandActivityType.NAVIGATION) return
            if (current.activeType == IslandActivityType.AI_ASSISTANT && current.aiProvider == providerName) return
            val sec = if (current.settings.allowSplitIsland && isLiveBackgroundType(current.activeType) && current.activeType != IslandActivityType.AI_ASSISTANT) {
                toSecondary(current)
            } else current.secondary
            _islandState.update {
                it.copy(
                    activeType = IslandActivityType.AI_ASSISTANT,
                    packageName = pkg,
                    appLabel = "$providerName · IA",
                    title = providerName,
                    subtitle = "Usando $providerName",
                    aiProvider = providerName,
                    coverArt = null,
                    secondary = sec,
                    isSwipedHidden = false,
                    eventSeq = it.eventSeq + 1L
                )
            }
        }

        fun clearAIIfActive() {
            if (_islandState.value.activeType == IslandActivityType.AI_ASSISTANT) {
                restoreMediaOrIdle()
            }
        }

        fun showCallFromA11y(pkg: String, appLabel: String, title: String, subtitle: String) {
            val current = _islandState.value
            if (!current.settings.allowCalls) return
            activeCallFromA11y = true
            val sec = if (current.settings.allowSplitIsland && isLiveBackgroundType(current.activeType) && current.activeType != IslandActivityType.CALL) {
                toSecondary(current)
            } else current.secondary
            _islandState.update {
                it.copy(
                    activeType = IslandActivityType.CALL,
                    packageName = pkg,
                    appLabel = appLabel,
                    title = title,
                    subtitle = subtitle,
                    callStartRealtimeMs = if (it.activeType == IslandActivityType.CALL && it.callStartRealtimeMs > 0L) it.callStartRealtimeMs else SystemClock.elapsedRealtime(),
                    callMuted = false,
                    secondary = sec,
                    isSwipedHidden = false,
                    eventSeq = it.eventSeq + 1L
                )
            }
        }

        fun clearCallFromA11y() {
            if (_islandState.value.activeType == IslandActivityType.CALL && (activeCallFromA11y || callEndPendingIntent == null)) {
                clearCallIfActive()
            }
        }

        fun hasLiveCallNotification(pkg: String = ""): Boolean {
            val service = listenerInstance ?: return false
            return try {
                val active = service.activeNotifications ?: return false
                active.any { sbn ->
                    if (pkg.isNotBlank() && !sbn.packageName.equals(pkg, ignoreCase = true)) {
                        return@any false
                    }
                    val n = sbn.notification ?: return@any false
                    val template = n.extras?.getString(Notification.EXTRA_TEMPLATE).orEmpty()
                    val isKeyMatch = activeCallKey.isNotBlank() && sbn.key == activeCallKey
                    isKeyMatch ||
                        n.category == Notification.CATEGORY_CALL ||
                        template.contains("CallStyle", ignoreCase = true)
                }
            } catch (_: Exception) {
                false
            }
        }

        fun answerCall() {
            val answerIntent = callAnswerPendingIntent
            callAnswerPendingIntent = null
            if (answerIntent != null) {
                try {
                    answerIntent.send()
                } catch (_: Exception) {
                    // Ignorar si ya expiró
                }
            }
            _islandState.update {
                if (it.activeType == IslandActivityType.CALL) {
                    it.copy(
                        callIncoming = false,
                        canAnswerCall = false,
                        callStartRealtimeMs = SystemClock.elapsedRealtime()
                    )
                } else {
                    it
                }
            }
        }

        fun clearCallIfActive() {
            callEndPendingIntent = null
            callAnswerPendingIntent = null
            activeCallFromA11y = false
            activeCallKey = ""
            if (_islandState.value.activeType == IslandActivityType.CALL) {
                _islandState.update {
                    it.copy(
                        callStartRealtimeMs = 0L,
                        callMuted = false,
                        callIncoming = false,
                        canAnswerCall = false
                    )
                }
                restoreMediaOrIdle()
            }
        }

        fun showAppLaunchAnimation(pkg: String, appLabel: String, appIcon: Bitmap? = null) {
            val current = _islandState.value
            if (!current.settings.showAppLaunchAnim) return
            if (current.activeType == IslandActivityType.CALL ||
                current.activeType == IslandActivityType.NAVIGATION ||
                current.activeType == IslandActivityType.TIMER ||
                current.activeType == IslandActivityType.RECORDER ||
                current.activeType == IslandActivityType.POMODORO ||
                current.activeType == IslandActivityType.WORKOUT ||
                isTransientType(current.activeType) ||
                current.isExpanded
            ) {
                return
            }
            val sec = if (current.settings.allowSplitIsland && isMediaType(current.activeType) && current.isPlaying) {
                toSecondary(current)
            } else {
                current.secondary
            }
            _islandState.update {
                it.copy(
                    activeType = IslandActivityType.APP_LAUNCH,
                    packageName = pkg,
                    appLabel = appLabel,
                    title = appLabel,
                    subtitle = "Abriendo",
                    coverArt = appIcon,
                    secondary = sec,
                    isSwipedHidden = false,
                    eventSeq = it.eventSeq + 1L
                )
            }
            scheduleAutoHide(1800L)
        }

        fun triggerAppCloseDroplet(appLabel: String = "", appIcon: Bitmap? = null) {
            val current = _islandState.value
            if (!current.settings.showAppLaunchAnim) return
            val keepCurrent = current.activeType == IslandActivityType.CALL ||
                current.activeType == IslandActivityType.NAVIGATION ||
                current.activeType == IslandActivityType.TIMER ||
                current.activeType == IslandActivityType.RECORDER ||
                current.activeType == IslandActivityType.POMODORO ||
                current.activeType == IslandActivityType.WORKOUT ||
                current.activeType == IslandActivityType.DOWNLOAD ||
                (isMediaType(current.activeType) && current.isPlaying) ||
                current.isExpanded

            if (keepCurrent) {
                // Actividad en vivo: la ventana se encoge fluidamente dentro de la isla sin borrar la tarea activa
                _islandState.update {
                    it.copy(
                        dropletSeq = it.dropletSeq + 1L,
                        liveActivityTuckSeq = it.liveActivityTuckSeq + 1L
                    )
                }
                return
            }

            _islandState.update {
                it.copy(
                    activeType = IslandActivityType.APP_CLOSE,
                    appLabel = appLabel.ifBlank { "Inicio" },
                    title = appLabel.ifBlank { "Cerrando" },
                    subtitle = "",
                    coverArt = appIcon,
                    isSwipedHidden = false,
                    dropletSeq = it.dropletSeq + 1L,
                    eventSeq = it.eventSeq + 1L
                )
            }
            scheduleAutoHide(920L)
        }

        fun showWeatherReminder(): Boolean {
            val current = _islandState.value
            if (!current.settings.allowWeather) return false
            if (current.activeType != IslandActivityType.IDLE || current.isExpanded || current.isDeviceLocked) return false
            if (current.lastWeatherTemp.isBlank()) return false
            _islandState.update {
                it.copy(
                    activeType = IslandActivityType.WEATHER,
                    appLabel = "Clima",
                    title = it.lastWeatherCity.ifBlank { "Pronóstico actual" },
                    subtitle = it.lastWeatherCondition.ifBlank { "Actualizado desde tu app de clima" },
                    weatherTemp = it.lastWeatherTemp,
                    weatherCondition = it.lastWeatherCondition,
                    weatherCity = it.lastWeatherCity,
                    isSwipedHidden = false,
                    eventSeq = it.eventSeq + 1L
                )
            }
            scheduleAutoHide(5000L)
            return true
        }

        fun startPomodoro(minutes: Int = 25) {
            val total = (minutes.coerceIn(1, 120)) * 60
            pomodoroJob?.cancel()
            val current = _islandState.value
            val sec = if (current.settings.allowSplitIsland && isLiveBackgroundType(current.activeType) && current.activeType != IslandActivityType.POMODORO) {
                toSecondary(current)
            } else current.secondary
            _islandState.update {
                it.copy(
                    activeType = IslandActivityType.POMODORO,
                    appLabel = "Focus",
                    title = "Focus ${minutes}m",
                    subtitle = "Modo concentración Nothing OS",
                    pomodoroTotalSec = total,
                    pomodoroRemainingSec = total,
                    pomodoroRunning = true,
                    isExpanded = false,
                    isSwipedHidden = false,
                    secondary = sec,
                    eventSeq = it.eventSeq + 1L
                )
            }
            launchPomodoroTicker()
        }

        fun togglePomodoro() {
            val current = _islandState.value
            if (current.pomodoroRemainingSec <= 0) {
                startPomodoro(25)
                return
            }
            val nextRunning = !current.pomodoroRunning
            _islandState.update {
                it.copy(
                    activeType = IslandActivityType.POMODORO,
                    pomodoroRunning = nextRunning,
                    isSwipedHidden = false
                )
            }
            if (nextRunning) {
                launchPomodoroTicker()
            } else {
                pomodoroJob?.cancel()
            }
        }

        fun stopPomodoro() {
            pomodoroJob?.cancel()
            pomodoroJob = null
            _islandState.update {
                it.copy(
                    pomodoroRunning = false,
                    pomodoroRemainingSec = it.pomodoroTotalSec
                )
            }
            if (_islandState.value.activeType == IslandActivityType.POMODORO) {
                restoreMediaOrIdle()
            }
        }

        private fun launchPomodoroTicker() {
            pomodoroJob?.cancel()
            pomodoroJob = listenerScope.launch {
                while (true) {
                    delay(1000L)
                    val cur = _islandState.value
                    if (!cur.pomodoroRunning) break
                    val next = (cur.pomodoroRemainingSec - 1).coerceAtLeast(0)
                    if (next == 0) {
                        _islandState.update {
                            it.copy(
                                activeType = IslandActivityType.SYSTEM_ALERT,
                                appLabel = "Focus",
                                title = "Sesión Focus completada",
                                subtitle = "Tómate un descanso breve",
                                systemBadge = "LISTO",
                                pomodoroRemainingSec = it.pomodoroTotalSec,
                                pomodoroRunning = false,
                                isSwipedHidden = false,
                                eventSeq = it.eventSeq + 1L
                            )
                        }
                        scheduleAutoHide(5000L)
                        break
                    } else {
                        _islandState.update { it.copy(pomodoroRemainingSec = next) }
                    }
                }
            }
        }

        private fun kcalPerMinute(mode: String): Float = when (mode.lowercase()) {
            "correr" -> 10.5f
            "bici", "ciclismo" -> 8.0f
            "gym", "pesas" -> 6.5f
            else -> 4.5f
        }

        fun startWorkout(mode: String = "Correr") {
            workoutJob?.cancel()
            val cleanMode = mode.ifBlank { "Correr" }
            val current = _islandState.value
            val sec = if (
                current.settings.allowSplitIsland &&
                isLiveBackgroundType(current.activeType) &&
                current.activeType != IslandActivityType.WORKOUT
            ) {
                toSecondary(current)
            } else {
                current.secondary
            }
            _islandState.update {
                it.copy(
                    activeType = IslandActivityType.WORKOUT,
                    appLabel = "Actividad",
                    title = cleanMode,
                    subtitle = "Sesión en curso",
                    workoutMode = cleanMode,
                    workoutElapsedSec = 0,
                    workoutRunning = true,
                    workoutKcal = 0,
                    workoutDistance = if (cleanMode.equals("Gym", ignoreCase = true)) "" else "0.00 km",
                    workoutHeartRate = "",
                    coverArt = null,
                    isExpanded = false,
                    isSwipedHidden = false,
                    secondary = sec,
                    eventSeq = it.eventSeq + 1L
                )
            }
            launchWorkoutTicker()
        }

        fun toggleWorkout() {
            val current = _islandState.value
            val nextRunning = !current.workoutRunning
            _islandState.update {
                it.copy(
                    activeType = IslandActivityType.WORKOUT,
                    workoutRunning = nextRunning,
                    subtitle = if (nextRunning) "Sesión en curso" else "En pausa",
                    isSwipedHidden = false
                )
            }
            if (nextRunning) {
                launchWorkoutTicker()
            } else {
                workoutJob?.cancel()
            }
        }

        fun stopWorkout() {
            workoutJob?.cancel()
            workoutJob = null
            val finishedSec = _islandState.value.workoutElapsedSec
            val finishedKcal = _islandState.value.workoutKcal
            val finishedMode = _islandState.value.workoutMode
            _islandState.update {
                it.copy(
                    workoutRunning = false,
                    workoutElapsedSec = 0,
                    workoutKcal = 0,
                    workoutDistance = "",
                    workoutHeartRate = ""
                )
            }
            if (_islandState.value.activeType == IslandActivityType.WORKOUT) {
                if (finishedSec >= 5) {
                    val mins = (finishedSec / 60).coerceAtLeast(1)
                    pushSystemAlert(
                        badge = "FIT",
                        title = "$finishedMode finalizado",
                        subtitle = "${mins}m · $finishedKcal kcal",
                        durationMs = 3800L
                    )
                } else {
                    restoreMediaOrIdle()
                }
            }
        }

        private fun launchWorkoutTicker() {
            workoutJob?.cancel()
            workoutJob = listenerScope.launch {
                while (true) {
                    delay(1000L)
                    val cur = _islandState.value
                    if (!cur.workoutRunning) break
                    val nextSec = cur.workoutElapsedSec + 1
                    val rate = kcalPerMinute(cur.workoutMode)
                    val kcal = ((nextSec / 60f) * rate).toInt()
                    val dist = when (cur.workoutMode.lowercase()) {
                        "correr" -> String.format(java.util.Locale.US, "%.2f km", nextSec * 0.0026f)
                        "bici", "ciclismo" -> String.format(java.util.Locale.US, "%.2f km", nextSec * 0.0052f)
                        "caminar" -> String.format(java.util.Locale.US, "%.2f km", nextSec * 0.0013f)
                        else -> cur.workoutDistance
                    }
                    _islandState.update {
                        it.copy(
                            workoutElapsedSec = nextSec,
                            workoutKcal = kcal,
                            workoutDistance = dist
                        )
                    }
                }
            }
        }

        fun generateAndCopyPassword(context: Context): String {
            val pwd = buildString(16) {
                repeat(16) {
                    append(PASSWORD_CHARS[secureRandom.nextInt(PASSWORD_CHARS.length)])
                }
            }
            copyTextToClipboard(context, pwd)
            _islandState.update {
                it.copy(
                    activeType = IslandActivityType.PASSWORD_GEN,
                    appLabel = "Clave offline",
                    title = "Clave generada y copiada",
                    subtitle = pwd,
                    generatedPassword = pwd,
                    isExpanded = true,
                    isSwipedHidden = false,
                    eventSeq = it.eventSeq + 1L
                )
            }
            return pwd
        }

        private fun aiPackageCandidates(): Map<String, List<String>> = linkedMapOf(
            "gemini" to listOf("com.google.android.apps.bard", "com.google.android.apps.gemini"),
            "chatgpt" to listOf("com.openai.chatgpt"),
            "claude" to listOf("com.anthropic.claude"),
            "perplexity" to listOf("ai.perplexity.app.android"),
            "copilot" to listOf("com.microsoft.copilot"),
            "deepseek" to listOf("com.deepseek.chat"),
            "grok" to listOf("ai.x.grok"),
            "meta" to listOf("com.meta.ai")
        )

        fun getInstalledAIKeys(context: Context): Set<String> {
            val pm = context.packageManager
            val found = mutableSetOf<String>()
            aiPackageCandidates().forEach { (key, pkgs) ->
                if (pkgs.any { pkg ->
                        try {
                            pm.getLaunchIntentForPackage(pkg) != null
                        } catch (_: Exception) {
                            false
                        }
                    }
                ) {
                    found.add(key)
                }
            }
            return found
        }

        fun launchPreferredAI(context: Context): Boolean {
            val map = aiPackageCandidates()
            val pref = _islandState.value.settings.preferredAI.lowercase()
            val ordered = buildList {
                if (pref != "auto") {
                    map[pref]?.forEach { add(it) }
                }
                map.values.flatten().forEach { if (it !in this) add(it) }
            }
            for (pkg in ordered) {
                val launch = try {
                    context.packageManager.getLaunchIntentForPackage(pkg)
                } catch (_: Exception) {
                    null
                }
                if (launch != null) {
                    launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    try {
                        context.startActivity(launch)
                        return true
                    } catch (_: Exception) {
                        // Probar siguiente IA instalada
                    }
                }
            }
            pushSystemAlert(
                title = "Sin app de IA instalada",
                subtitle = "Instala Gemini, ChatGPT o Claude",
                badge = "IA",
                durationMs = 2600L
            )
            return false
        }

        fun clearStash() {
            _islandState.update { it.copy(shelfItems = emptyList()) }
        }

        fun executeContextualAction(context: Context): Boolean {
            val state = _islandState.value
            val type = state.contextualActionType
            val payload = state.contextualPayload.trim()
            if (type.isBlank() || payload.isBlank()) return false
            return when (type) {
                "maps" -> {
                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse("geo:0,0?q=${Uri.encode(payload)}")).apply {
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    }
                    try {
                        context.startActivity(intent)
                        true
                    } catch (_: Exception) {
                        copyTextToClipboard(context, payload)
                        true
                    }
                }
                "url" -> {
                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(payload)).apply {
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    }
                    try {
                        context.startActivity(intent)
                        true
                    } catch (_: Exception) {
                        copyTextToClipboard(context, payload)
                        true
                    }
                }
                else -> {
                    copyTextToClipboard(context, payload)
                    pushSystemAlert(
                        title = if (type == "otp") "Código copiado" else "Guía copiada",
                        subtitle = payload,
                        badge = if (type == "otp") "OTP" else "ENVÍO",
                        durationMs = 2200L
                    )
                    true
                }
            }
        }

        private fun detectContextualData(text: String): Pair<String, String> {
            val clean = text.trim()
            if (clean.isBlank()) return "" to ""
            OTP_REGEX.find(clean)?.groupValues?.getOrNull(1)?.let { code ->
                return "otp" to code
            }
            URL_REGEX.find(clean)?.value?.let { url ->
                return "url" to url.trimEnd('.', ',', ')', ';')
            }
            TRACKING_REGEX.find(clean)?.value?.let { track ->
                return "track" to track
            }
            ADDRESS_REGEX.find(clean)?.value?.let { addr ->
                return "maps" to addr.trim()
            }
            return "" to ""
        }

        fun swapSecondaryActivity() {
            _islandState.update { state ->
                val sec = state.secondary ?: return@update state
                val previousPrimary = if (isLiveBackgroundType(state.activeType)) {
                    toSecondary(state)
                } else null

                if (isMediaType(sec.type) && activeMediaSnapshot != null) {
                    val media = activeMediaSnapshot!!
                    applyMediaToState(
                        state.copy(
                            secondary = previousPrimary,
                            isExpanded = false,
                            isSwipedHidden = false
                        ),
                        media,
                        bumpSeq = true
                    )
                } else {
                    state.copy(
                        activeType = sec.type,
                        packageName = sec.packageName,
                        appLabel = sec.appLabel,
                        title = sec.title,
                        subtitle = sec.subtitle,
                        coverArt = sec.coverArt,
                        isPlaying = sec.isPlaying,
                        navDirection = sec.navDirection,
                        navEta = sec.navEta,
                        timerRemainingSec = sec.timerRemainingSec,
                        timerRunning = sec.type == IslandActivityType.TIMER && sec.timerRemainingSec > 0,
                        callStartRealtimeMs = sec.callStartRealtimeMs,
                        contentIntent = when (sec.type) {
                            IslandActivityType.NAVIGATION -> navContentIntent
                            IslandActivityType.TIMER -> timerContentIntent
                            else -> state.contentIntent
                        },
                        secondary = previousPrimary,
                        isExpanded = false,
                        isSwipedHidden = false,
                        eventSeq = state.eventSeq + 1L
                    )
                }
            }
        }

        fun openActiveAppInPopup(context: Context): Boolean {
            val state = _islandState.value
            if (state.packageName.isNotBlank()) {
                val launch = context.packageManager.getLaunchIntentForPackage(state.packageName)
                if (launch != null) {
                    val dm = context.resources.displayMetrics
                    val left = (dm.widthPixels * 0.08f).toInt()
                    val top = (dm.heightPixels * 0.14f).toInt()
                    val right = (dm.widthPixels * 0.92f).toInt()
                    val bottom = (dm.heightPixels * 0.62f).toInt()
                    val opts = ActivityOptions.makeBasic()
                    try {
                        opts.setLaunchBounds(Rect(left, top, right, bottom))
                        launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_MULTIPLE_TASK)
                        context.startActivity(launch, opts.toBundle())
                        return true
                    } catch (_: Exception) {
                        // Fallback a apertura normal si el ROM restringe ventanas freeform
                    }
                }
            }
            return openActiveApp(context)
        }

        fun openWalletOrQr(context: Context): Boolean {
            val walletPackages = listOf(
                "com.google.android.apps.walletnfcrel",
                "com.google.android.apps.nbu.paisa.user",
                "com.mercadopago.wallet"
            )
            for (pkg in walletPackages) {
                val launch = context.packageManager.getLaunchIntentForPackage(pkg)
                if (launch != null) {
                    launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    try {
                        context.startActivity(launch)
                        return true
                    } catch (_: Exception) {
                        // Probar siguiente
                    }
                }
            }
            _islandState.update {
                it.copy(
                    activeType = IslandActivityType.QR_WALLET,
                    appLabel = "Wallet / QR",
                    title = "Pago rápido / Tarjeta QR",
                    subtitle = "Abre tu app de pagos o transporte",
                    isExpanded = true,
                    isSwipedHidden = false,
                    eventSeq = it.eventSeq + 1L
                )
            }
            return false
        }

        fun sendQuickReply(context: Context, replyText: String): Boolean {
            val clean = replyText.trim()
            if (clean.isEmpty()) return false
            val action = quickReplyAction
            val input = quickReplyRemoteInput
            if (action != null && input != null) {
                return try {
                    val fillIntent = Intent()
                    val bundle = Bundle().apply {
                        putCharSequence(input.resultKey, clean)
                    }
                    RemoteInput.addResultsToIntent(arrayOf(input), fillIntent, bundle)
                    action.actionIntent.send(context, 0, fillIntent)
                    _islandState.update {
                        it.copy(
                            subtitle = "Tú: $clean",
                            hasQuickReply = false,
                            isExpanded = false
                        )
                    }
                    scheduleAutoHide(2400L)
                    true
                } catch (_: Exception) {
                    false
                }
            }
            // Vista previa de prueba cuando no hay PendingIntent real
            _islandState.update {
                it.copy(
                    subtitle = "Tú: $clean",
                    isExpanded = false
                )
            }
            scheduleAutoHide(2400L)
            return true
        }

        fun addClipboardItem(text: String) {
            val clean = text.trim()
            if (clean.isEmpty()) return
            _islandState.update { state ->
                val updated = (listOf(clean) + state.clipboardHistory.filterNot { it == clean }).take(5)
                state.copy(clipboardHistory = updated)
            }
        }

        fun pinToShelf(text: String) {
            val clean = text.trim()
            if (clean.isEmpty()) return
            _islandState.update { state ->
                val updated = (listOf(clean) + state.shelfItems.filterNot { it == clean }).take(6)
                state.copy(shelfItems = updated)
            }
        }

        fun removeFromShelf(index: Int) {
            _islandState.update { state ->
                if (index !in state.shelfItems.indices) state
                else state.copy(shelfItems = state.shelfItems.filterIndexed { i, _ -> i != index })
            }
        }

        fun clearClipboardHistory() {
            _islandState.update { it.copy(clipboardHistory = emptyList()) }
        }

        fun copyTextToClipboard(context: Context, text: String) {
            try {
                val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                cm.setPrimaryClip(ClipData.newPlainText("Nothing Notch", text))
            } catch (_: Exception) {
                // Ignorar
            }
        }

        fun seekMediaTo(positionMs: Long) {
            val clamped = positionMs.coerceAtLeast(0L)
            try {
                activeMediaController?.transportControls?.seekTo(clamped)
            } catch (_: Exception) {
                // Ignorar
            }
            val now = SystemClock.elapsedRealtime()
            activeMediaSnapshot = activeMediaSnapshot?.copy(
                positionMs = clamped,
                lastUpdateRealtimeMs = now
            )
            _islandState.update {
                it.copy(
                    mediaPositionMs = clamped,
                    mediaUpdateRealtimeMs = now
                )
            }
        }

        fun openActiveApp(context: Context): Boolean {
            val state = _islandState.value
            val intent = state.contentIntent
            if (intent != null) {
                try {
                    intent.send()
                    return true
                } catch (_: PendingIntent.CanceledException) {
                    // Fallback al launcher del paquete
                }
            }
            if (state.packageName.isNotBlank()) {
                val launch = context.packageManager.getLaunchIntentForPackage(state.packageName)
                if (launch != null) {
                    launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    try {
                        context.startActivity(launch)
                        return true
                    } catch (_: Exception) {
                        // Ignorar si no se puede abrir
                    }
                }
            }
            return false
        }

        fun toggleCallMute(context: Context) {
            val nextMute = !_islandState.value.callMuted
            try {
                val audio = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
                audio.isMicrophoneMute = nextMute
            } catch (_: Exception) {
                // Ignorar si el sistema restringe el cambio
            }
            _islandState.update { it.copy(callMuted = nextMute) }
        }

        fun endCall() {
            val endIntent = callEndPendingIntent
            callEndPendingIntent = null
            callAnswerPendingIntent = null
            activeCallFromA11y = false
            activeCallKey = ""
            if (endIntent != null) {
                try {
                    endIntent.send()
                } catch (_: Exception) {
                    // Ignorar
                }
            }
            _islandState.update {
                it.copy(
                    callStartRealtimeMs = 0L,
                    callMuted = false,
                    callIncoming = false,
                    canAnswerCall = false
                )
            }
            clearActiveNotification()
        }

        fun toggleTimerRunning() {
            val pi = timerActionPendingIntent
            if (pi != null) {
                try {
                    pi.send()
                } catch (_: Exception) {
                    // Ignorar
                }
            }
            _islandState.update { it.copy(timerRunning = !it.timerRunning) }
        }

        fun clearActiveNotification() {
            autoHideJob?.cancel()
            val current = _islandState.value
            val isCurrentMedia = isMediaType(current.activeType)
            if (isCurrentMedia) {
                mediaDismissedKey = "${current.packageName}|${current.title}"
            }

            // Si hay actividad secundaria activa, promoverla a principal
            val sec = current.secondary
            if (sec != null) {
                _islandState.update { it.copy(secondary = null) }
                if (isMediaType(sec.type) && activeMediaSnapshot != null) {
                    _islandState.update { state ->
                        applyMediaToState(
                            state.copy(isExpanded = false, isSwipedHidden = false, secondary = null),
                            activeMediaSnapshot!!,
                            bumpSeq = false
                        )
                    }
                    return
                }
                _islandState.update { state ->
                    state.copy(
                        activeType = sec.type,
                        packageName = sec.packageName,
                        appLabel = sec.appLabel,
                        title = sec.title,
                        subtitle = sec.subtitle,
                        coverArt = sec.coverArt,
                        isPlaying = sec.isPlaying,
                        navDirection = sec.navDirection,
                        navEta = sec.navEta,
                        timerRemainingSec = sec.timerRemainingSec,
                        timerRunning = sec.type == IslandActivityType.TIMER && sec.timerRemainingSec > 0,
                        callStartRealtimeMs = sec.callStartRealtimeMs,
                        secondary = null,
                        isExpanded = false,
                        isSwipedHidden = false
                    )
                }
                return
            }

            val media = activeMediaSnapshot
            if (!isCurrentMedia && media != null && isTypeAllowed(media.type, current.settings)) {
                val mediaKey = "${media.packageName}|${media.title}"
                if (mediaDismissedKey != mediaKey) {
                    _islandState.update { state ->
                        applyMediaToState(state.copy(isExpanded = false, isSwipedHidden = false), media, bumpSeq = false)
                    }
                    return
                }
            }

            _islandState.update {
                it.copy(
                    activeType = IslandActivityType.IDLE,
                    isExpanded = false,
                    isSwipedHidden = false,
                    title = "",
                    subtitle = "",
                    appLabel = "",
                    packageName = "",
                    coverArt = null,
                    isPlaying = false,
                    mediaPositionMs = 0L,
                    mediaDurationMs = 0L,
                    navDistance = "",
                    navEta = "",
                    scoreHome = "",
                    scoreAway = "",
                    scoreDetail = "",
                    systemBadge = "",
                    contentIntent = null,
                    hasActiveMedia = activeMediaSnapshot != null
                )
            }
        }

        fun scheduleAutoHide(delayMs: Long? = null) {
            autoHideJob?.cancel()
            val waitMs = delayMs ?: (_islandState.value.settings.autoHideSeconds.coerceIn(3, 12) * 1000L)
            autoHideJob = listenerScope.launch {
                delay(waitMs)
                val current = _islandState.value
                if (isTransientType(current.activeType) && !current.isExpanded) {
                    restoreMediaOrIdle()
                }
            }
        }

        private fun restoreMediaOrIdle() {
            val state = _islandState.value
            val sec = state.secondary
            if (sec != null) {
                _islandState.update { cur ->
                    if (isMediaType(sec.type) && activeMediaSnapshot != null) {
                        applyMediaToState(cur.copy(isExpanded = false, secondary = null), activeMediaSnapshot!!, bumpSeq = false)
                    } else {
                        cur.copy(
                            activeType = sec.type,
                            packageName = sec.packageName,
                            appLabel = sec.appLabel,
                            title = sec.title,
                            subtitle = sec.subtitle,
                            coverArt = sec.coverArt,
                            isPlaying = sec.isPlaying,
                            navDirection = sec.navDirection,
                            navEta = sec.navEta,
                            timerRemainingSec = sec.timerRemainingSec,
                            callStartRealtimeMs = sec.callStartRealtimeMs,
                            secondary = null,
                            isExpanded = false
                        )
                    }
                }
                return
            }

            val media = activeMediaSnapshot
            if (media != null && isTypeAllowed(media.type, state.settings) && media.isPlaying) {
                val mediaKey = "${media.packageName}|${media.title}"
                if (mediaDismissedKey != mediaKey) {
                    _islandState.update {
                        applyMediaToState(it.copy(isExpanded = false), media, bumpSeq = false)
                    }
                    return
                }
            }
            _islandState.update {
                it.copy(
                    activeType = IslandActivityType.IDLE,
                    isExpanded = false,
                    title = "",
                    subtitle = "",
                    appLabel = "",
                    packageName = "",
                    coverArt = null,
                    isPlaying = false,
                    mediaPositionMs = 0L,
                    mediaDurationMs = 0L,
                    systemBadge = "",
                    hasActiveMedia = media != null && isTypeAllowed(media.type, it.settings)
                )
            }
        }

        fun togglePlayPause() {
            val controller = activeMediaController
            val now = SystemClock.elapsedRealtime()
            if (controller != null) {
                val currentlyPlaying = controller.playbackState?.state == PlaybackState.STATE_PLAYING
                try {
                    if (currentlyPlaying) {
                        controller.transportControls.pause()
                    } else {
                        controller.transportControls.play()
                    }
                } catch (_: Exception) {
                    // Ignorar si expiró
                }
                val nextPlaying = !currentlyPlaying
                _islandState.update {
                    val elapsed = if (it.isPlaying && it.mediaUpdateRealtimeMs > 0L) {
                        (now - it.mediaUpdateRealtimeMs).coerceAtLeast(0L)
                    } else 0L
                    val frozenPos = (it.mediaPositionMs + elapsed).let { p ->
                        if (it.mediaDurationMs > 0L) p.coerceIn(0L, it.mediaDurationMs) else p.coerceAtLeast(0L)
                    }
                    activeMediaSnapshot = activeMediaSnapshot?.copy(
                        isPlaying = nextPlaying,
                        positionMs = frozenPos,
                        lastUpdateRealtimeMs = if (nextPlaying) now else 0L
                    )
                    it.copy(
                        isPlaying = nextPlaying,
                        mediaPositionMs = frozenPos,
                        mediaUpdateRealtimeMs = if (nextPlaying) now else 0L
                    )
                }
            } else {
                _islandState.update {
                    val nextPlaying = !it.isPlaying
                    val elapsed = if (it.isPlaying && it.mediaUpdateRealtimeMs > 0L) {
                        (now - it.mediaUpdateRealtimeMs).coerceAtLeast(0L)
                    } else 0L
                    val frozenPos = (it.mediaPositionMs + elapsed).let { p ->
                        if (it.mediaDurationMs > 0L) p.coerceIn(0L, it.mediaDurationMs) else p.coerceAtLeast(0L)
                    }
                    it.copy(
                        isPlaying = nextPlaying,
                        mediaPositionMs = frozenPos,
                        mediaUpdateRealtimeMs = if (nextPlaying) now else 0L
                    )
                }
            }
        }

        fun skipNext() {
            try {
                activeMediaController?.transportControls?.skipToNext()
            } catch (_: Exception) {
                // Ignorar
            }
        }

        fun skipPrevious() {
            try {
                activeMediaController?.transportControls?.skipToPrevious()
            } catch (_: Exception) {
                // Ignorar
            }
        }

        fun isMediaType(type: IslandActivityType): Boolean =
            type == IslandActivityType.SPOTIFY ||
                type == IslandActivityType.YOUTUBE ||
                type == IslandActivityType.MUSIC

        fun isLiveBackgroundType(type: IslandActivityType): Boolean =
            isMediaType(type) ||
                type == IslandActivityType.TIKTOK ||
                type == IslandActivityType.NAVIGATION ||
                type == IslandActivityType.DELIVERY ||
                type == IslandActivityType.WORKOUT ||
                type == IslandActivityType.TIMER ||
                type == IslandActivityType.POMODORO ||
                type == IslandActivityType.RECORDER ||
                type == IslandActivityType.HOTSPOT ||
                type == IslandActivityType.CALL ||
                type == IslandActivityType.SPORTS ||
                type == IslandActivityType.AI_ASSISTANT ||
                type == IslandActivityType.GAMING ||
                type == IslandActivityType.DOWNLOAD

        fun isTransientType(type: IslandActivityType): Boolean =
            type == IslandActivityType.WHATSAPP ||
                type == IslandActivityType.TELEGRAM ||
                type == IslandActivityType.MESSENGER ||
                type == IslandActivityType.INSTAGRAM ||
                type == IslandActivityType.WEATHER ||
                type == IslandActivityType.PAYMENT ||
                type == IslandActivityType.CONNECTIVITY ||
                type == IslandActivityType.SYSTEM_ALERT ||
                type == IslandActivityType.APP_LAUNCH ||
                type == IslandActivityType.APP_CLOSE ||
                type == IslandActivityType.CONTEXTUAL_ACTION ||
                type == IslandActivityType.PASSWORD_GEN ||
                type == IslandActivityType.SHORTCUT ||
                type == IslandActivityType.APP_NOTIFICATION

        private fun toSecondary(state: IslandState): SecondaryActivity = SecondaryActivity(
            type = state.activeType,
            packageName = state.packageName,
            appLabel = state.appLabel,
            title = state.title,
            subtitle = state.subtitle,
            coverArt = state.coverArt,
            isPlaying = state.isPlaying,
            navDirection = state.navDirection,
            navEta = state.navEta,
            timerRemainingSec = state.timerRemainingSec,
            callStartRealtimeMs = state.callStartRealtimeMs
        )

        private fun isTypeAllowed(type: IslandActivityType, settings: IslandSettings): Boolean =
            when (type) {
                IslandActivityType.IDLE,
                IslandActivityType.CLIPBOARD,
                IslandActivityType.QR_WALLET,
                IslandActivityType.GAMING,
                IslandActivityType.APP_LAUNCH,
                IslandActivityType.APP_CLOSE,
                IslandActivityType.POMODORO,
                IslandActivityType.TELEMETRY,
                IslandActivityType.PASSWORD_GEN,
                IslandActivityType.CONTEXTUAL_ACTION,
                IslandActivityType.DOWNLOAD,
                IslandActivityType.SHORTCUT -> true
                IslandActivityType.SPOTIFY -> settings.allowSpotify
                IslandActivityType.YOUTUBE -> settings.allowYouTube
                IslandActivityType.TIKTOK -> settings.allowTikTok
                IslandActivityType.MUSIC -> settings.allowSpotify || settings.allowYouTube
                IslandActivityType.WHATSAPP -> settings.allowWhatsApp
                IslandActivityType.TELEGRAM -> settings.allowTelegram
                IslandActivityType.MESSENGER -> settings.allowMessenger
                IslandActivityType.INSTAGRAM -> settings.allowInstagram
                IslandActivityType.CALL -> settings.allowCalls
                IslandActivityType.TIMER,
                IslandActivityType.RECORDER,
                IslandActivityType.HOTSPOT -> true
                IslandActivityType.NAVIGATION -> settings.allowNavigation
                IslandActivityType.DELIVERY -> settings.allowDelivery
                IslandActivityType.WORKOUT -> settings.allowWorkout
                IslandActivityType.SPORTS -> settings.allowSports
                IslandActivityType.AI_ASSISTANT -> settings.allowAI
                IslandActivityType.WEATHER -> settings.allowWeather
                IslandActivityType.PAYMENT,
                IslandActivityType.CONNECTIVITY,
                IslandActivityType.SYSTEM_ALERT -> settings.allowSystemAlerts
                IslandActivityType.APP_NOTIFICATION -> settings.allowOtherApps
            }

        private fun applyMediaToState(
            state: IslandState,
            media: MediaSnapshot,
            bumpSeq: Boolean
        ): IslandState = state.copy(
            activeType = media.type,
            packageName = media.packageName,
            appLabel = media.appLabel,
            title = media.title,
            subtitle = media.artist,
            coverArt = media.coverArt,
            isPlaying = media.isPlaying,
            mediaPositionMs = media.positionMs,
            mediaDurationMs = media.durationMs,
            mediaUpdateRealtimeMs = media.lastUpdateRealtimeMs,
            contentIntent = media.contentIntent,
            hasActiveMedia = true,
            eventSeq = if (bumpSeq) state.eventSeq + 1L else state.eventSeq
        )

        private fun scaleBitmap(src: Bitmap, maxSize: Int = 128): Bitmap {
            val w = src.width
            val h = src.height
            if (w <= maxSize && h <= maxSize && w > 0 && h > 0) return src
            if (w <= 0 || h <= 0) return src
            val ratio = minOf(maxSize.toFloat() / w.toFloat(), maxSize.toFloat() / h.toFloat())
            val targetW = (w * ratio).toInt().coerceAtLeast(1)
            val targetH = (h * ratio).toInt().coerceAtLeast(1)
            return try {
                Bitmap.createScaledBitmap(src, targetW, targetH, true)
            } catch (_: Exception) {
                src
            }
        }
    }

    private var sessionManager: MediaSessionManager? = null
    // Vigilar TODAS las sesiones activas simultáneamente para cambiar al instante entre Spotify y YouTube
    private val trackedControllers = mutableMapOf<MediaSession.Token, Pair<MediaController, MediaController.Callback>>()

    private fun createControllerCallback(controller: MediaController): MediaController.Callback =
        object : MediaController.Callback() {
            override fun onMetadataChanged(metadata: MediaMetadata?) {
                handleControllerEvent(controller)
            }

            override fun onPlaybackStateChanged(state: PlaybackState?) {
                handleControllerEvent(controller)
            }

            override fun onSessionDestroyed() {
                trackedControllers.remove(controller.sessionToken)
                val destroyedPkg = controller.packageName
                if (activeMediaSnapshot?.packageName == destroyedPkg) {
                    activeMediaSnapshot = null
                }
                val fallback = pickPreferredController(trackedControllers.values.map { it.first })
                if (fallback != null) {
                    activeMediaController = fallback
                    publishFromController(fallback, fallbackArt = null, contentIntent = null, force = true)
                } else {
                    activeMediaController = null
                    val current = _islandState.value
                    if (current.packageName == destroyedPkg && isMediaType(current.activeType)) {
                        clearActiveNotification()
                    } else if (current.secondary?.packageName == destroyedPkg) {
                        _islandState.update { it.copy(secondary = null, hasActiveMedia = false) }
                    }
                }
            }
        }

    private fun handleControllerEvent(controller: MediaController) {
        val state = controller.playbackState?.state
        val isNowPlaying = state == PlaybackState.STATE_PLAYING
        if (isNowPlaying) {
            // Quien empieza a reproducir gana prioridad INMEDIATA (YouTube reemplaza a Spotify sin cerrarlo)
            if (activeMediaController?.sessionToken != controller.sessionToken) {
                mediaDismissedKey = ""
            }
            activeMediaController = controller
            publishFromController(controller, fallbackArt = null, contentIntent = null, force = true)
            return
        }

        // Si se pausó el reproductor activo, buscar si otro (ej. YouTube o Spotify) SÍ está reproduciendo
        val anotherPlaying = trackedControllers.values
            .map { it.first }
            .firstOrNull {
                it.sessionToken != controller.sessionToken &&
                    it.playbackState?.state == PlaybackState.STATE_PLAYING &&
                    isTypeAllowed(classifyMediaPackage(it.packageName), _islandState.value.settings)
            }
        if (anotherPlaying != null) {
            activeMediaController = anotherPlaying
            mediaDismissedKey = ""
            publishFromController(anotherPlaying, fallbackArt = null, contentIntent = null, force = true)
        } else if (activeMediaController?.sessionToken == controller.sessionToken) {
            publishFromController(controller, fallbackArt = null, contentIntent = null, force = false)
        }
    }

    private fun syncTrackedControllers(controllers: List<MediaController>?) {
        val list = controllers.orEmpty()
        val liveTokens = list.map { it.sessionToken }.toSet()

        // Desregistrar sesiones ya cerradas
        val toRemove = trackedControllers.keys.filter { it !in liveTokens }
        toRemove.forEach { token ->
            trackedControllers.remove(token)?.let { (ctrl, cb) ->
                try {
                    ctrl.unregisterCallback(cb)
                } catch (_: Exception) {}
            }
        }

        // Registrar cada sesión nueva (Spotify, YouTube, YouTube Music, reproductores FLAC, etc.)
        list.forEach { ctrl ->
            if (ctrl.sessionToken !in trackedControllers) {
                val cb = createControllerCallback(ctrl)
                try {
                    ctrl.registerCallback(cb, mainHandler)
                    trackedControllers[ctrl.sessionToken] = ctrl to cb
                } catch (_: Exception) {}
            }
        }
    }

    private val sessionsChangedListener =
        MediaSessionManager.OnActiveSessionsChangedListener { controllers ->
            syncTrackedControllers(controllers)
            val selected = pickPreferredController(controllers)
            if (selected != null) {
                bindMediaController(selected, fallbackArt = null, contentIntent = null)
            } else if (activeMediaController != null) {
                activeMediaController = null
                activeMediaSnapshot = null
                val current = _islandState.value
                if (isMediaType(current.activeType)) {
                    clearActiveNotification()
                } else {
                    val sec = current.secondary
                    if (sec != null && isMediaType(sec.type)) {
                        _islandState.update { it.copy(secondary = null, hasActiveMedia = false) }
                    }
                }
            }
        }

    override fun onCreate() {
        super.onCreate()
        initSettings(this)
    }

    override fun onListenerConnected() {
        super.onListenerConnected()
        listenerInstance = this
        initSettings(this)
        try {
            sessionManager = getSystemService(Context.MEDIA_SESSION_SERVICE) as MediaSessionManager
            val component = ComponentName(this, IslandNotificationListener::class.java)
            sessionManager?.addOnActiveSessionsChangedListener(
                sessionsChangedListener,
                component,
                mainHandler
            )
            val initial = sessionManager?.getActiveSessions(component)
            sessionsChangedListener.onActiveSessionsChanged(initial)
        } catch (_: SecurityException) {
            // Se activará cuando el usuario conceda el permiso en Ajustes
        }
        // Detectar llamadas o pedidos activos publicados antes de conectar el servicio
        try {
            activeNotifications?.forEach { sbn ->
                val n = sbn.notification ?: return@forEach
                val pkgLower = sbn.packageName.lowercase()
                val template = n.extras?.getString(Notification.EXTRA_TEMPLATE).orEmpty()
                val isOngoingCall = n.category == Notification.CATEGORY_CALL || template.contains("CallStyle", ignoreCase = true)
                if (isOngoingCall || pkgLower in DELIVERY_PACKAGES) {
                    onNotificationPosted(sbn)
                }
            }
        } catch (_: Exception) {
            // Ignorar si el sistema aún no expone notificaciones activas
        }
    }

    override fun onListenerDisconnected() {
        listenerInstance = null
        detachAllMediaCallbacks()
        try {
            sessionManager?.removeOnActiveSessionsChangedListener(sessionsChangedListener)
        } catch (_: Exception) {}
        super.onListenerDisconnected()
    }

    override fun onDestroy() {
        listenerInstance = null
        detachAllMediaCallbacks()
        try {
            sessionManager?.removeOnActiveSessionsChangedListener(sessionsChangedListener)
        } catch (_: Exception) {}
        super.onDestroy()
    }

    private fun pickPreferredController(controllers: List<MediaController>?): MediaController? {
        if (controllers.isNullOrEmpty()) return null
        val settings = _islandState.value.settings
        val allowed = controllers.filter { ctrl ->
            val type = classifyMediaPackage(ctrl.packageName)
            isTypeAllowed(type, settings)
        }
        if (allowed.isEmpty()) return null

        // PRIORIDAD 1: quien esté REALMENTE reproduciendo (STATE_PLAYING)
        val playing = allowed.filter { it.playbackState?.state == PlaybackState.STATE_PLAYING }
        if (playing.isNotEmpty()) {
            // Si el activo sigue reproduciendo, respetarlo; si no, preferir YouTube/Spotify/otro
            val activeStillPlaying = playing.firstOrNull { it.sessionToken == activeMediaController?.sessionToken }
            if (activeStillPlaying != null) return activeStillPlaying
            return playing.firstOrNull { isYouTubePackage(it.packageName) }
                ?: playing.firstOrNull { isSpotifyPackage(it.packageName) }
                ?: playing.firstOrNull()
        }

        // PRIORIDAD 2: sesión en buffer o lista
        return allowed.firstOrNull { it.sessionToken == activeMediaController?.sessionToken }
            ?: allowed.firstOrNull { isYouTubePackage(it.packageName) }
            ?: allowed.firstOrNull { isSpotifyPackage(it.packageName) }
            ?: allowed.firstOrNull()
    }

    private fun isYouTubePackage(pkg: String): Boolean {
        val lower = pkg.lowercase()
        return lower == "com.google.android.youtube" ||
            lower == "com.google.android.apps.youtube.music" ||
            lower.contains("youtube") ||
            lower.contains("revanced")
    }

    private fun isSpotifyPackage(pkg: String): Boolean = pkg.lowercase().contains("spotify")

    private fun isTikTokPackage(pkg: String): Boolean {
        val lower = pkg.lowercase()
        return lower == "com.zhiliaoapp.musically" ||
            lower == "com.ss.android.ugc.trill" ||
            lower.contains("tiktok")
    }

    private fun classifyMediaPackage(pkg: String): IslandActivityType = when {
        isTikTokPackage(pkg) -> IslandActivityType.TIKTOK
        isYouTubePackage(pkg) -> IslandActivityType.YOUTUBE
        isSpotifyPackage(pkg) -> IslandActivityType.SPOTIFY
        else -> IslandActivityType.MUSIC
    }

    private fun detachAllMediaCallbacks() {
        trackedControllers.values.forEach { (ctrl, cb) ->
            try {
                ctrl.unregisterCallback(cb)
            } catch (_: Exception) {}
        }
        trackedControllers.clear()
        activeMediaController = null
    }

    private fun bindMediaController(
        controller: MediaController,
        fallbackArt: Bitmap?,
        contentIntent: PendingIntent?
    ) {
        if (controller.sessionToken !in trackedControllers) {
            val cb = createControllerCallback(controller)
            try {
                controller.registerCallback(cb, mainHandler)
                trackedControllers[controller.sessionToken] = controller to cb
            } catch (_: Exception) {}
        }

        val currentActive = activeMediaController
        val newIsPlaying = controller.playbackState?.state == PlaybackState.STATE_PLAYING
        val oldIsPlaying = currentActive?.playbackState?.state == PlaybackState.STATE_PLAYING

        // Solo reemplazar al controlador activo si el nuevo está reproduciendo O el viejo NO está reproduciendo
        val shouldSwitch = currentActive == null ||
            currentActive.sessionToken == controller.sessionToken ||
            newIsPlaying ||
            !oldIsPlaying

        if (shouldSwitch) {
            if (currentActive?.sessionToken != controller.sessionToken) {
                mediaDismissedKey = ""
            }
            activeMediaController = controller
            publishFromController(controller, fallbackArt = fallbackArt, contentIntent = contentIntent, force = fallbackArt != null || newIsPlaying)
        }
    }

    private fun publishFromController(
        controller: MediaController,
        fallbackArt: Bitmap?,
        contentIntent: PendingIntent?,
        force: Boolean
    ) {
        val pkg = controller.packageName
        val type = classifyMediaPackage(pkg)
        val settings = _islandState.value.settings
        if (!isTypeAllowed(type, settings)) return

        val metadata = controller.metadata
        val playback = controller.playbackState
        val title = (
            metadata?.getString(MediaMetadata.METADATA_KEY_TITLE)
                ?: metadata?.getString(MediaMetadata.METADATA_KEY_DISPLAY_TITLE)
            ).orEmpty().trim()
        val artist = (
            metadata?.getString(MediaMetadata.METADATA_KEY_ARTIST)
                ?: metadata?.getString(MediaMetadata.METADATA_KEY_DISPLAY_SUBTITLE)
                ?: metadata?.getString(MediaMetadata.METADATA_KEY_ALBUM_ARTIST)
            ).orEmpty().trim()
        val duration = metadata?.getLong(MediaMetadata.METADATA_KEY_DURATION) ?: 0L
        val position = playback?.position ?: 0L
        val playing = playback?.state == PlaybackState.STATE_PLAYING

        if (title.isBlank()) return

        val trackKey = "$pkg|$title|$artist"
        val resolvedRawArt = resolveMediaBitmap(metadata, trackKey, fallbackArt)
        val coverArt = resolvedRawArt ?: if (activeMediaSnapshot?.packageName == pkg && activeMediaSnapshot?.title == title) {
            activeMediaSnapshot?.coverArt
        } else null

        val appLabel = when (type) {
            IslandActivityType.YOUTUBE -> if (pkg.lowercase().contains("music")) "YouTube Music" else "YouTube"
            IslandActivityType.SPOTIFY -> "Spotify"
            else -> resolveAppLabel(pkg)
        }
        val subtitle = artist.ifBlank { appLabel }

        val now = SystemClock.elapsedRealtime()
        val emitKey = "$trackKey|$playing|${coverArt != null}"
        if (!force && emitKey == lastMediaEmitKey && (now - lastMediaEmitTimeMs) < 300L) {
            return
        }
        val isNewTrack = (activeMediaSnapshot?.packageName != pkg) || (activeMediaSnapshot?.title != title)
        if (isNewTrack || playing) {
            if (isNewTrack && mediaDismissedKey != "$pkg|$title") {
                mediaDismissedKey = ""
            } else if (playing && activeMediaSnapshot?.isPlaying == false) {
                mediaDismissedKey = ""
            }
        }

        val safePos = position.coerceAtLeast(0L).let { p ->
            if (duration > 0L) p.coerceAtMost(duration) else p
        }
        val snapshot = MediaSnapshot(
            type = type,
            packageName = pkg,
            appLabel = appLabel,
            title = title,
            artist = subtitle,
            coverArt = coverArt,
            isPlaying = playing,
            positionMs = safePos,
            durationMs = duration.coerceAtLeast(0L),
            lastUpdateRealtimeMs = if (playing) {
                val reported = playback?.lastPositionUpdateTime ?: 0L
                if (reported in 1L..now) reported else now
            } else 0L,
            contentIntent = contentIntent ?: activeMediaSnapshot?.contentIntent
        )
        activeMediaSnapshot = snapshot
        lastMediaEmitKey = emitKey
        lastMediaEmitTimeMs = now

        val current = _islandState.value
        val hasPriorityLive = current.activeType == IslandActivityType.CALL ||
            current.activeType == IslandActivityType.NAVIGATION ||
            current.activeType == IslandActivityType.TIMER ||
            current.activeType == IslandActivityType.SPORTS
        val hasTransient = isTransientType(current.activeType)

        if (mediaDismissedKey == "$pkg|$title" && !playing) {
            _islandState.update { it.copy(hasActiveMedia = true) }
            return
        }

        // Si ya hay Google Maps/Waze/Llamada/Timer activo, colocar Spotify/YouTube en burbuja secundaria dividida
        if (hasPriorityLive || hasTransient) {
            val sec = if (settings.allowSplitIsland && playing) {
                SecondaryActivity(
                    type = type,
                    packageName = pkg,
                    appLabel = appLabel,
                    title = title,
                    subtitle = subtitle,
                    coverArt = coverArt,
                    isPlaying = true
                )
            } else current.secondary
            _islandState.update { it.copy(hasActiveMedia = true, secondary = sec) }
            return
        }

        if (playing) {
            autoHideJob?.cancel()
            _islandState.update { state ->
                applyMediaToState(state, snapshot, bumpSeq = isNewTrack)
            }
        } else if (isMediaType(current.activeType)) {
            _islandState.update { state ->
                applyMediaToState(state, snapshot.copy(isPlaying = false), bumpSeq = false)
            }
            scheduleAutoHide(5000L)
        } else {
            _islandState.update { it.copy(hasActiveMedia = true) }
        }

        // Respaldo para YouTube / Spotify si el metadata aún no trajo portada: leer desde notificaciones activas
        if (coverArt == null) {
            bgScope.launch {
                val fallbackFromNotif = try {
                    activeNotifications
                        ?.firstOrNull { it.packageName == pkg }
                        ?.notification
                        ?.let { extractNotificationLargeIcon(it) }
                } catch (_: Exception) {
                    null
                } ?: return@launch
                val snap = activeMediaSnapshot
                if (snap != null && snap.packageName == pkg && snap.title == title && snap.coverArt == null) {
                    val patched = snap.copy(coverArt = fallbackFromNotif)
                    activeMediaSnapshot = patched
                    _islandState.update { st ->
                        if (st.packageName == pkg && st.title == title && isMediaType(st.activeType)) {
                            st.copy(coverArt = fallbackFromNotif)
                        } else if (st.secondary?.packageName == pkg && st.secondary.title == title) {
                            st.copy(secondary = st.secondary.copy(coverArt = fallbackFromNotif))
                        } else {
                            st
                        }
                    }
                }
            }
        }
    }

    private fun resolveMediaBitmap(
        metadata: MediaMetadata?,
        trackKey: String,
        fallbackArt: Bitmap?
    ): Bitmap? {
        val rawBitmap = metadata?.getBitmap(MediaMetadata.METADATA_KEY_ALBUM_ART)
            ?: metadata?.getBitmap(MediaMetadata.METADATA_KEY_ART)
            ?: metadata?.getBitmap(MediaMetadata.METADATA_KEY_DISPLAY_ICON)
            ?: fallbackArt

        if (rawBitmap != null) {
            val scaled = scaleBitmap(rawBitmap, 128)
            cachedCoverKey = trackKey
            cachedCoverBitmap = scaled
            return scaled
        }

        val uriString = metadata?.getString(MediaMetadata.METADATA_KEY_ALBUM_ART_URI)
            ?: metadata?.getString(MediaMetadata.METADATA_KEY_ART_URI)
            ?: metadata?.getString(MediaMetadata.METADATA_KEY_DISPLAY_ICON_URI)

        if (!uriString.isNullOrBlank() && uriString.startsWith("content://") && cachedCoverKey != trackKey) {
            // Decodificar URI de portada en segundo plano para evitar micro-tirones al cambiar de canción/video
            bgScope.launch {
                val decoded = loadLocalUriBitmap(uriString)
                if (decoded != null) {
                    cachedCoverKey = trackKey
                    cachedCoverBitmap = decoded
                    val snap = activeMediaSnapshot
                    if (snap != null && "${snap.packageName}|${snap.title}|${snap.artist}" == trackKey) {
                        val patched = snap.copy(coverArt = decoded)
                        activeMediaSnapshot = patched
                        _islandState.update { state ->
                            if (state.packageName == patched.packageName && state.title == patched.title) {
                                state.copy(coverArt = decoded)
                            } else if (state.secondary?.packageName == patched.packageName && state.secondary.title == patched.title) {
                                state.copy(secondary = state.secondary.copy(coverArt = decoded))
                            } else {
                                state
                            }
                        }
                    }
                }
            }
        }

        if (cachedCoverKey == trackKey && cachedCoverBitmap != null) {
            return cachedCoverBitmap
        }
        return null
    }

    private fun loadLocalUriBitmap(uriString: String): Bitmap? = try {
        val uri = Uri.parse(uriString)
        contentResolver.openInputStream(uri)?.use { stream ->
            val raw = BitmapFactory.decodeStream(stream)
            raw?.let { scaleBitmap(it, 128) }
        }
    } catch (_: Exception) {
        null
    }

    private fun extractNotificationLargeIcon(notification: Notification): Bitmap? {
        return try {
            val extras = notification.extras
            val picture = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                extras?.getParcelable(Notification.EXTRA_PICTURE, Bitmap::class.java)
            } else {
                @Suppress("DEPRECATION")
                extras?.getParcelable(Notification.EXTRA_PICTURE) as? Bitmap
            }
            if (picture != null && !picture.isRecycled) {
                return scaleBitmap(picture, 160)
            }
            val largeBigObj: android.os.Parcelable? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                extras?.getParcelable(Notification.EXTRA_LARGE_ICON_BIG, android.os.Parcelable::class.java)
            } else {
                @Suppress("DEPRECATION")
                extras?.getParcelable(Notification.EXTRA_LARGE_ICON_BIG) as? android.os.Parcelable
            }
            when (largeBigObj) {
                is Bitmap -> if (!largeBigObj.isRecycled) return scaleBitmap(largeBigObj, 160)
                is Icon -> largeBigObj.loadDrawable(this)?.let { return drawableToBitmap(it) }
            }
            val icon: Icon? = notification.getLargeIcon()
            val drawable: Drawable? = icon?.loadDrawable(this)
            drawable?.let { drawableToBitmap(it) }
        } catch (_: Exception) {
            null
        }
    }

    private fun drawableToBitmap(drawable: Drawable): Bitmap? {
        if (drawable is BitmapDrawable && drawable.bitmap != null) {
            return scaleBitmap(drawable.bitmap, 128)
        }
        val width = (drawable.intrinsicWidth.takeIf { it > 0 } ?: 96).coerceAtMost(128)
        val height = (drawable.intrinsicHeight.takeIf { it > 0 } ?: 96).coerceAtMost(128)
        return try {
            val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(bitmap)
            drawable.setBounds(0, 0, canvas.width, canvas.height)
            drawable.draw(canvas)
            bitmap
        } catch (_: Exception) {
            null
        }
    }

    private fun detectNavDirection(text: String): NavTurnDirection {
        val lower = text.lowercase()
        return when {
            lower.contains("rotonda") || lower.contains("glorieta") || lower.contains("roundabout") -> NavTurnDirection.ROUNDABOUT
            lower.contains("vuelta en u") || lower.contains("retorno") || lower.contains("u-turn") -> NavTurnDirection.UTURN
            lower.contains("izquierda") || lower.contains("left") -> NavTurnDirection.LEFT
            lower.contains("derecha") || lower.contains("right") -> NavTurnDirection.RIGHT
            lower.contains("llegaste") || lower.contains("destino") || lower.contains("arrived") -> NavTurnDirection.ARRIVE
            else -> NavTurnDirection.STRAIGHT
        }
    }

    private fun parseTimerSeconds(text: String): Int {
        val match = TIMER_REGEX.find(text) ?: return 0
        val hours = match.groupValues[1].toIntOrNull() ?: 0
        val minutes = match.groupValues[2].toIntOrNull() ?: 0
        val seconds = match.groupValues[3].toIntOrNull() ?: 0
        return (hours * 3600) + (minutes * 60) + seconds
    }

    override fun onNotificationPosted(sbn: StatusBarNotification) {
        if (sbn.packageName == packageName) return
        initSettings(this)

        val notification = sbn.notification
        val flags = notification.flags
        val category = notification.category
        val pkg = sbn.packageName.lowercase()
        val settings = _islandState.value.settings

        // 1. Sesiones multimedia reales (Spotify, YouTube, YouTube Music)
        val token = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            notification.extras.getParcelable(
                Notification.EXTRA_MEDIA_SESSION,
                MediaSession.Token::class.java
            )
        } else {
            @Suppress("DEPRECATION")
            notification.extras.getParcelable(Notification.EXTRA_MEDIA_SESSION)
        }
        if (token != null) {
            val controller = MediaController(this, token)
            bindMediaController(
                controller,
                fallbackArt = null,
                contentIntent = notification.contentIntent
            )
            // Cargar portada/miniatura de notificación (prioritario en YouTube si cambia el video)
            val isYtPkg = isYouTubePackage(sbn.packageName)
            bgScope.launch {
                val notifArt = extractNotificationLargeIcon(notification) ?: return@launch
                val snap = activeMediaSnapshot
                if (snap != null && snap.packageName == sbn.packageName && (snap.coverArt == null || isYtPkg)) {
                    val patched = snap.copy(coverArt = notifArt)
                    activeMediaSnapshot = patched
                    _islandState.update { state ->
                        if (state.packageName == patched.packageName && isMediaType(state.activeType)) {
                            state.copy(coverArt = notifArt)
                        } else if (state.secondary?.packageName == patched.packageName) {
                            state.copy(secondary = state.secondary.copy(coverArt = notifArt))
                        } else {
                            state
                        }
                    }
                }
            }
            return
        }

        val extras = notification.extras
        var rawTitle = extras.getCharSequence(Notification.EXTRA_TITLE)?.toString().orEmpty().trim()
        var rawText = extras.getCharSequence(Notification.EXTRA_TEXT)?.toString().orEmpty().trim()
        val rawSub = extras.getCharSequence(Notification.EXTRA_SUB_TEXT)?.toString().orEmpty().trim()

        // Fallback para WhatsApp / Telegram / Instagram / Gmail (MessagingStyle, BigText y TextLines)
        if (rawText.isBlank()) {
            val bigText = extras.getCharSequence(Notification.EXTRA_BIG_TEXT)?.toString().orEmpty().trim()
            if (bigText.isNotBlank()) {
                rawText = bigText
            } else {
                val lines = extras.getCharSequenceArray(Notification.EXTRA_TEXT_LINES)
                val lastLine = lines?.lastOrNull()?.toString().orEmpty().trim()
                if (lastLine.isNotBlank()) {
                    rawText = lastLine
                }
            }
        }
        if (rawTitle.isBlank() || rawText.isBlank()) {
            val msgBundles = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                extras.getParcelableArray(Notification.EXTRA_MESSAGES, Bundle::class.java)
            } else {
                @Suppress("DEPRECATION")
                extras.getParcelableArray(Notification.EXTRA_MESSAGES)
            }
            val latest = msgBundles?.lastOrNull() as? Bundle
            if (latest != null) {
                if (rawTitle.isBlank()) {
                    rawTitle = latest.getCharSequence("sender")?.toString().orEmpty().trim()
                }
                if (rawText.isBlank()) {
                    rawText = latest.getCharSequence("text")?.toString().orEmpty().trim()
                }
            }
        }

        // Extraer nombre de contacto de CallStyle (Android 12+)
        if (rawTitle.isBlank() && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val callPerson = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                extras.getParcelable(Notification.EXTRA_CALL_PERSON, Person::class.java)
            } else {
                @Suppress("DEPRECATION")
                extras.getParcelable(Notification.EXTRA_CALL_PERSON) as? Person
            }
            val personName = callPerson?.name?.toString()?.trim().orEmpty()
            if (personName.isNotBlank()) rawTitle = personName
        }

        val combined = "$rawTitle $rawText $rawSub".trim()
        val lowerCombined = combined.lowercase()
        val templateName = extras.getString(Notification.EXTRA_TEMPLATE).orEmpty()
        val isMessagingOrDialerPkg = pkg.contains("whatsapp") ||
            pkg.contains("telegram") ||
            pkg.contains("facebook.orca") ||
            pkg.contains("dialer") ||
            pkg.contains("incallui") ||
            pkg.contains("telecom")
        val hasIncomingCallKeyword = lowerCombined.contains("entrante") ||
            lowerCombined.contains("incoming") ||
            lowerCombined.contains("ringing") ||
            lowerCombined.contains("te llama") ||
            lowerCombined.contains("llamada de voz entrante") ||
            lowerCombined.contains("videollamada entrante")
        val hasCallKeyword = hasIncomingCallKeyword ||
            lowerCombined.contains("llamada") ||
            lowerCombined.contains("videollamada") ||
            lowerCombined.contains("llamando") ||
            lowerCombined.contains("marcando") ||
            lowerCombined.contains("en curso") ||
            lowerCombined.contains("ongoing call") ||
            lowerCombined.contains("voice call") ||
            lowerCombined.contains("video call") ||
            lowerCombined.contains("calling")

        val hasCallStyleIntent = extras.containsKey("android.answerIntent") ||
            extras.containsKey("android.declineIntent") ||
            extras.containsKey("android.hangUpIntent")

        val isCall = category == Notification.CATEGORY_CALL ||
            templateName.contains("CallStyle", ignoreCase = true) ||
            hasCallStyleIntent ||
            (isMessagingOrDialerPkg && (notification.fullScreenIntent != null || hasCallKeyword))

        val isAmazonPkg = pkg.contains("amazon.mshop") || pkg.contains("amazon.flex")
        val isMercadoLibrePkg = pkg.contains("mercadolibre")
        val hasDeliveryKeyword = lowerCombined.contains("repartidor") ||
            lowerCombined.contains("en camino") ||
            lowerCombined.contains("llega hoy") ||
            lowerCombined.contains("llega mañana") ||
            lowerCombined.contains("llega manana") ||
            lowerCombined.contains("out for delivery") ||
            lowerCombined.contains("entregado") ||
            lowerCombined.contains("tu paquete") ||
            lowerCombined.contains("tu pedido") ||
            lowerCombined.contains("paradas de ti")

        val isNavigation = category == Notification.CATEGORY_NAVIGATION || pkg in NAV_PACKAGES
        val isDelivery = pkg in DELIVERY_PACKAGES || ((isAmazonPkg || isMercadoLibrePkg) && hasDeliveryKeyword) || hasDeliveryKeyword
        val isWorkout = category == "workout" ||
            WORKOUT_KEYWORDS.any { pkg.contains(it) } ||
            ((lowerCombined.contains("entrenamiento") || lowerCombined.contains("carrera en curso")) && WORKOUT_DIST_REGEX.containsMatchIn(combined))
        val isTikTok = isTikTokPackage(pkg)
        val isSpotify = isSpotifyPackage(pkg)
        val isYouTube = isYouTubePackage(pkg)
        val isMedia = category == Notification.CATEGORY_TRANSPORT
        val isAlarmOrTimer = category == Notification.CATEGORY_ALARM || category == "stopwatch" || pkg.contains("clock") || pkg.contains("deskclock")
        val isRecorder = pkg.contains("recorder") || pkg.contains("voicerecorder") || lowerCombined.contains("grabando audio")
        val isHotspot = lowerCombined.contains("hotspot") || lowerCombined.contains("punto de acceso") || lowerCombined.contains("zona wi-fi")
        val isAI = AI_KEYWORDS.any { pkg.contains(it) }
        val isWeather = WEATHER_KEYWORDS.any { pkg.contains(it) }
        val isSports = SPORTS_KEYWORDS.any { pkg.contains(it) } ||
            (SCORE_REGEX.containsMatchIn(combined) && (lowerCombined.contains("vs") || lowerCombined.contains("min") || lowerCombined.contains("gol")))
        val extraProg = extras.getInt(Notification.EXTRA_PROGRESS, -1)
        val extraProgMax = extras.getInt(Notification.EXTRA_PROGRESS_MAX, -1)
        val extraProgIndet = extras.getBoolean(Notification.EXTRA_PROGRESS_INDETERMINATE, false)
        val hasRealProgress = (extraProgMax > 0 && extraProg >= 0) || extraProgIndet
        val isDownloadOrTransfer = !isMedia && !isCall && !isNavigation && !isAlarmOrTimer && (
            (hasRealProgress && (
                lowerCombined.contains("descarg") ||
                    lowerCombined.contains("download") ||
                    lowerCombined.contains("enviando") ||
                    lowerCombined.contains("recibiendo") ||
                    lowerCombined.contains("sending") ||
                    lowerCombined.contains("receiving") ||
                    lowerCombined.contains("quick share") ||
                    lowerCombined.contains("compartiendo") ||
                    pkg.contains("download") ||
                    pkg.contains("nearby") ||
                    pkg.contains("quickshare") ||
                    pkg.contains("chrome")
                )) ||
                pkg.contains("providers.downloads") ||
                pkg.contains("quickshare")
            )
        val isShortcutOrAuto = !isDownloadOrTransfer && !isCall && (
            pkg.contains("tasker") ||
                pkg.contains("macrodroid") ||
                pkg.contains("automate") ||
                pkg.contains("shortcut") ||
                lowerCombined.contains("atajo") ||
                lowerCombined.contains("rutina") ||
                lowerCombined.contains("automatizaci")
            )

        val isPayment = PAYMENT_KEYWORDS.any { pkg.contains(it) || lowerCombined.contains(it) }
        val isConnectivity = CONNECTIVITY_KEYWORDS.any { pkg.contains(it) }

        // No filtrar resúmenes si es una llamada entrante real (WhatsApp en algunos OEM marca flags inusuales)
        if ((flags and Notification.FLAG_GROUP_SUMMARY) != 0 && !isCall) return
        if (!isCall && !isNavigation && !isDelivery && !isWorkout && !isTikTok && !isSpotify && !isYouTube && !isMedia && !isAlarmOrTimer && !isRecorder && !isHotspot && !isAI && !isSports && !isPayment && !isDownloadOrTransfer && !isShortcutOrAuto) {
            if (pkg in BLOCKED_PACKAGES) return
            if ((flags and Notification.FLAG_ONGOING_EVENT) != 0) return
            if ((flags and Notification.FLAG_FOREGROUND_SERVICE) != 0) return
        }

        val activityType = when {
            isCall -> IslandActivityType.CALL
            isNavigation -> IslandActivityType.NAVIGATION
            isDelivery -> IslandActivityType.DELIVERY
            isWorkout -> IslandActivityType.WORKOUT
            isTikTok -> IslandActivityType.TIKTOK
            isYouTube -> IslandActivityType.YOUTUBE
            isSpotify -> IslandActivityType.SPOTIFY
            isMedia -> IslandActivityType.MUSIC
            isRecorder -> IslandActivityType.RECORDER
            isHotspot -> IslandActivityType.HOTSPOT
            isAlarmOrTimer -> IslandActivityType.TIMER
            isDownloadOrTransfer -> IslandActivityType.DOWNLOAD
            isShortcutOrAuto -> IslandActivityType.SHORTCUT
            isAI -> IslandActivityType.AI_ASSISTANT
            isWeather -> IslandActivityType.WEATHER
            isSports -> IslandActivityType.SPORTS
            isPayment -> IslandActivityType.PAYMENT
            isConnectivity -> IslandActivityType.CONNECTIVITY
            pkg.contains("whatsapp") -> IslandActivityType.WHATSAPP
            pkg.contains("telegram") -> IslandActivityType.TELEGRAM
            pkg.contains("facebook.orca") -> IslandActivityType.MESSENGER
            pkg.contains("instagram") -> IslandActivityType.INSTAGRAM
            settings.allowOtherApps -> IslandActivityType.APP_NOTIFICATION
            else -> return
        }

        if (!isTypeAllowed(activityType, settings)) return
        if (rawTitle.isBlank() && rawText.isBlank() && rawSub.isBlank() && !isCall) return
        if (rawTitle.lowercase() in BLOCKED_TITLES && !isCall) return

        val aiProviderName = when {
            pkg.contains("openai") || pkg.contains("chatgpt") -> "ChatGPT"
            pkg.contains("claude") || pkg.contains("anthropic") -> "Claude"
            pkg.contains("bard") || pkg.contains("gemini") -> "Gemini"
            pkg.contains("perplexity") -> "Perplexity"
            pkg.contains("copilot") -> "Copilot"
            pkg.contains("deepseek") -> "DeepSeek"
            pkg.contains("grok") -> "Grok"
            pkg.contains("meta.ai") -> "Meta AI"
            else -> "IA"
        }

        val appName = when (activityType) {
            IslandActivityType.NAVIGATION -> when {
                pkg.contains("waze") -> "Waze"
                pkg.contains("maps") -> "Google Maps"
                else -> resolveAppLabel(sbn.packageName)
            }
            IslandActivityType.DELIVERY -> when {
                pkg.contains("ubercab.eats") -> "Uber Eats"
                pkg.contains("uber") -> "Uber"
                pkg.contains("didi") -> "DiDi"
                pkg.contains("rappi") -> "Rappi"
                isMercadoLibrePkg -> "Mercado Libre"
                isAmazonPkg -> "Amazon"
                else -> resolveAppLabel(sbn.packageName)
            }
            IslandActivityType.WORKOUT -> resolveAppLabel(sbn.packageName)
            IslandActivityType.YOUTUBE -> if (pkg.contains("music")) "YouTube Music" else "YouTube"
            IslandActivityType.SPOTIFY -> "Spotify"
            IslandActivityType.WHATSAPP -> "WhatsApp"
            IslandActivityType.TELEGRAM -> "Telegram"
            IslandActivityType.MESSENGER -> "Messenger"
            IslandActivityType.INSTAGRAM -> "Instagram"
            IslandActivityType.TIKTOK -> "TikTok"
            IslandActivityType.DOWNLOAD -> if (pkg.contains("nearby") || pkg.contains("quickshare") || lowerCombined.contains("quick share")) "Quick Share" else "Descarga"
            IslandActivityType.SHORTCUT -> "Atajo"
            IslandActivityType.AI_ASSISTANT -> aiProviderName
            IslandActivityType.WEATHER -> "Clima"
            IslandActivityType.RECORDER -> "Grabadora"
            IslandActivityType.HOTSPOT -> "Hotspot Wi-Fi"
            IslandActivityType.PAYMENT -> "Pago y seguridad"
            IslandActivityType.CONNECTIVITY -> "Conexión"
            else -> resolveAppLabel(sbn.packageName)
        }
        if (appName.lowercase() in BLOCKED_TITLES) return

        val now = SystemClock.elapsedRealtime()
        val dedupKey = "$pkg|$rawTitle|$rawText"
        if (!isCall && !isNavigation && !isAlarmOrTimer && !isWorkout && dedupKey == lastNotifKey && (now - lastNotifTimeMs) < 900L) {
            return
        }
        lastNotifKey = dedupKey
        lastNotifTimeMs = now

        val keyguard = getSystemService(Context.KEYGUARD_SERVICE) as KeyguardManager
        val locked = keyguard.isKeyguardLocked

        // Guardar acción de respuesta rápida real (RemoteInput) para WhatsApp, Telegram, Messenger e Instagram
        var foundReplyAction: Notification.Action? = null
        var foundRemoteInput: RemoteInput? = null
        if (activityType == IslandActivityType.WHATSAPP ||
            activityType == IslandActivityType.TELEGRAM ||
            activityType == IslandActivityType.MESSENGER ||
            activityType == IslandActivityType.INSTAGRAM
        ) {
            notification.actions?.forEach { action ->
                val ri = action.remoteInputs?.firstOrNull()
                if (ri != null && foundReplyAction == null) {
                    foundReplyAction = action
                    foundRemoteInput = ri
                }
            }
        }
        quickReplyAction = foundReplyAction
        quickReplyRemoteInput = foundRemoteInput

        // Guardar acciones reales de llamada (CallStyle extras + action buttons)
        var detectedIncomingCall = false
        if (isCall) {
            val extraAnswer = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                extras.getParcelable("android.answerIntent", PendingIntent::class.java)
            } else {
                @Suppress("DEPRECATION")
                extras.getParcelable("android.answerIntent") as? PendingIntent
            }
            val extraDecline = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                extras.getParcelable("android.declineIntent", PendingIntent::class.java)
            } else {
                @Suppress("DEPRECATION")
                extras.getParcelable("android.declineIntent") as? PendingIntent
            }
            val extraHangUp = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                extras.getParcelable("android.hangUpIntent", PendingIntent::class.java)
            } else {
                @Suppress("DEPRECATION")
                extras.getParcelable("android.hangUpIntent") as? PendingIntent
            }

            val actionAnswer = notification.actions?.firstOrNull { action ->
                val t = action.title?.toString()?.lowercase().orEmpty()
                t.contains("responder") || t.contains("contestar") || t.contains("aceptar") || t.contains("answer") || t.contains("accept")
            }?.actionIntent

            val actionEnd = notification.actions?.firstOrNull { action ->
                val t = action.title?.toString()?.lowercase().orEmpty()
                t.contains("colgar") || t.contains("rechazar") || t.contains("finalizar") || t.contains("end") || t.contains("hang") || t.contains("decline") || t.contains("reject")
            }?.actionIntent

            callAnswerPendingIntent = extraAnswer ?: actionAnswer
            callEndPendingIntent = extraDecline ?: extraHangUp ?: actionEnd
            detectedIncomingCall = callAnswerPendingIntent != null ||
                hasIncomingCallKeyword ||
                (notification.fullScreenIntent != null && !lowerCombined.contains("en curso"))
        }
        if (isAlarmOrTimer) {
            timerContentIntent = notification.contentIntent
            timerActionPendingIntent = notification.actions?.firstOrNull { action ->
                val t = action.title?.toString()?.lowercase().orEmpty()
                t.contains("pausa") || t.contains("pause") || t.contains("detener") || t.contains("stop") || t.contains("reanudar")
            }?.actionIntent
        }
        if (isNavigation || isDelivery) {
            navContentIntent = notification.contentIntent
        }

        // Extraer ETA y etapa (0..3) para Amazon / Mercado Libre / Uber / DiDi / Rappi
        val parsedDeliveryEta = if (isDelivery) {
            DELIVERY_ETA_REGEX.find(combined)?.value?.trim().orEmpty()
                .ifBlank { ETA_REGEX.find(combined)?.value?.trim().orEmpty() }
        } else ""
        val parsedDeliveryStage = if (isDelivery) {
            when {
                lowerCombined.contains("entregado") || lowerCombined.contains("delivered") -> 3
                lowerCombined.contains("repartidor") || lowerCombined.contains("en camino") ||
                    lowerCombined.contains("parada") || lowerCombined.contains("out for delivery") ||
                    lowerCombined.contains("por llegar") -> 2
                lowerCombined.contains("enviado") || lowerCombined.contains("despachado") ||
                    lowerCombined.contains("shipped") || lowerCombined.contains("en ruta") -> 1
                else -> 0
            }
        } else 0

        // Extraer métricas de ejercicio si provienen de app fitness
        val parsedWorkoutDist = if (isWorkout) WORKOUT_DIST_REGEX.find(combined)?.value.orEmpty() else ""
        val parsedWorkoutKcal = if (isWorkout) WORKOUT_KCAL_REGEX.find(combined)?.groupValues?.getOrNull(1)?.toIntOrNull() ?: 0 else 0
        val parsedWorkoutHr = if (isWorkout) WORKOUT_HR_REGEX.find(combined)?.value.orEmpty() else ""

        // Extraer batería L / R / Estuche para audífonos Bluetooth si la notificación lo reporta
        val btLeft = BT_LEFT_REGEX.find(combined)?.groupValues?.getOrNull(1)?.toIntOrNull() ?: -1
        val btRight = BT_RIGHT_REGEX.find(combined)?.groupValues?.getOrNull(1)?.toIntOrNull() ?: -1
        val btCase = BT_CASE_REGEX.find(combined)?.groupValues?.getOrNull(1)?.toIntOrNull() ?: -1
        val parsedTemp = if (isWeather) TEMP_REGEX.find(combined)?.value.orEmpty() else ""

        val current = _islandState.value
        if (current.activeType == IslandActivityType.CALL && !isCall) {
            if (settings.allowSplitIsland && isLiveBackgroundType(activityType)) {
                _islandState.update {
                    it.copy(
                        secondary = SecondaryActivity(
                            type = activityType,
                            packageName = sbn.packageName,
                            appLabel = appName,
                            title = rawTitle.ifBlank { appName },
                            subtitle = rawText,
                            coverArt = null,
                            navDirection = detectNavDirection(combined),
                            navEta = parsedDeliveryEta.ifBlank { ETA_REGEX.find(combined)?.value.orEmpty() },
                            timerRemainingSec = parseTimerSeconds(combined)
                        )
                    )
                }
            }
            return
        }

        val nextSecondary = if (
            settings.allowSplitIsland &&
            isLiveBackgroundType(current.activeType) &&
            current.activeType != activityType
        ) {
            toSecondary(current)
        } else {
            current.secondary?.takeIf { it.type != activityType }
        }

        val navDir = if (isNavigation || isDelivery) detectNavDirection(combined) else NavTurnDirection.STRAIGHT
        val navDist = if (isNavigation || isDelivery) DISTANCE_REGEX.find(combined)?.value.orEmpty() else ""
        val navEta = if (isNavigation || isDelivery) parsedDeliveryEta.ifBlank { ETA_REGEX.find(combined)?.value.orEmpty() } else ""
        val timerSec = if (isAlarmOrTimer) parseTimerSeconds(combined) else 0
        val scoreMatch = if (isSports) SCORE_REGEX.find(combined) else null

        if (isCall) {
            activeCallFromA11y = false
            activeCallKey = sbn.key.orEmpty()
        }

        val contextualPair = if (settings.enableContextualChips && !isCall && !isMediaType(activityType)) {
            detectContextualData("$rawTitle $rawText $rawSub")
        } else {
            "" to ""
        }

        val resolvedTitle = rawTitle.ifBlank { appName }
        _islandState.update { state ->
            state.copy(
                activeType = activityType,
                packageName = sbn.packageName,
                appLabel = appName,
                title = resolvedTitle,
                subtitle = rawText.ifBlank { rawSub.ifBlank { if (isCall && detectedIncomingCall) "Llamada entrante" else "" } },
                coverArt = if ((isMediaType(activityType) || isNavigation) && state.title == resolvedTitle) state.coverArt else null,
                isPlaying = isMediaType(activityType),
                hasQuickReply = foundReplyAction != null,
                replyRemoteInputKey = foundRemoteInput?.resultKey.orEmpty(),
                callStartRealtimeMs = if (isCall) {
                    if (state.activeType == IslandActivityType.CALL && state.callStartRealtimeMs > 0L) state.callStartRealtimeMs else now
                } else state.callStartRealtimeMs,
                callIncoming = isCall && detectedIncomingCall,
                canAnswerCall = isCall && callAnswerPendingIntent != null,
                isExpanded = if (isCall && detectedIncomingCall) true else state.isExpanded,
                timerRemainingSec = if (isAlarmOrTimer && timerSec > 0) timerSec else state.timerRemainingSec,
                timerRunning = isAlarmOrTimer || isRecorder,
                navDirection = navDir,
                navDistance = navDist,
                navEta = navEta,
                deliveryEtaText = if (isDelivery) parsedDeliveryEta.ifBlank { navEta } else state.deliveryEtaText,
                deliveryStage = if (isDelivery) parsedDeliveryStage else state.deliveryStage,
                workoutMode = if (isWorkout) resolvedTitle else state.workoutMode,
                workoutRunning = if (isWorkout) true else state.workoutRunning,
                workoutDistance = if (isWorkout && parsedWorkoutDist.isNotBlank()) parsedWorkoutDist else state.workoutDistance,
                workoutKcal = if (isWorkout && parsedWorkoutKcal > 0) parsedWorkoutKcal else state.workoutKcal,
                workoutHeartRate = if (isWorkout && parsedWorkoutHr.isNotBlank()) parsedWorkoutHr else state.workoutHeartRate,
                scoreHome = scoreMatch?.groupValues?.getOrNull(1).orEmpty(),
                scoreAway = scoreMatch?.groupValues?.getOrNull(2).orEmpty(),
                scoreDetail = if (isSports) rawSub.ifBlank { rawText } else "",
                aiProvider = if (isAI) aiProviderName else state.aiProvider,
                weatherTemp = if (isWeather && parsedTemp.isNotBlank()) parsedTemp else state.weatherTemp,
                weatherCondition = if (isWeather) rawText.ifBlank { rawSub } else state.weatherCondition,
                weatherCity = if (isWeather) rawTitle else state.weatherCity,
                lastWeatherTemp = if (isWeather && parsedTemp.isNotBlank()) parsedTemp else state.lastWeatherTemp,
                lastWeatherCondition = if (isWeather && (rawText.isNotBlank() || rawSub.isNotBlank())) rawText.ifBlank { rawSub } else state.lastWeatherCondition,
                lastWeatherCity = if (isWeather && rawTitle.isNotBlank()) rawTitle else state.lastWeatherCity,
                transferProgress = if (isDownloadOrTransfer || isShortcutOrAuto) {
                    if (extraProgMax > 0 && extraProg >= 0) (extraProg.toFloat() / extraProgMax.toFloat()).coerceIn(0f, 1f) else -1f
                } else state.transferProgress,
                transferIndeterminate = (isDownloadOrTransfer || isShortcutOrAuto) && (extraProgIndet || extraProgMax <= 0),
                btBatteryLeft = if (btLeft >= 0) btLeft else state.btBatteryLeft,
                btBatteryRight = if (btRight >= 0) btRight else state.btBatteryRight,
                btBatteryCase = if (btCase >= 0) btCase else state.btBatteryCase,
                hotspotActive = isHotspot || state.hotspotActive,
                contextualActionType = contextualPair.first,
                contextualPayload = contextualPair.second,
                secondary = nextSecondary,
                contentIntent = notification.contentIntent,
                isSwipedHidden = false,
                isDeviceLocked = locked,
                eventSeq = state.eventSeq + 1L
            )
        }

        // Decodificar avatar/portada en segundo plano para mostrar la notificación al instante sin trabas
        val targetPkg = sbn.packageName
        bgScope.launch {
            val art = extractNotificationLargeIcon(notification) ?: return@launch
            _islandState.update { state ->
                if (state.packageName == targetPkg && state.title == resolvedTitle && state.coverArt == null) {
                    state.copy(coverArt = art)
                } else if (state.secondary?.packageName == targetPkg && state.secondary.title == resolvedTitle && state.secondary.coverArt == null) {
                    state.copy(secondary = state.secondary.copy(coverArt = art))
                } else {
                    state
                }
            }
        }

        if (isTransientType(activityType)) {
            scheduleAutoHide(settings.autoHideSeconds.coerceIn(3, 12) * 1000L)
        } else {
            autoHideJob?.cancel()
        }
    }

    override fun onNotificationRemoved(sbn: StatusBarNotification) {
        val current = _islandState.value
        val sbnKey = sbn.key.orEmpty()
        if (current.activeType == IslandActivityType.CALL) {
            val template = sbn.notification?.extras?.getString(Notification.EXTRA_TEMPLATE).orEmpty()
            val isExactCallRemoved = (activeCallKey.isNotBlank() && sbnKey == activeCallKey) ||
                sbn.notification?.category == Notification.CATEGORY_CALL ||
                template.contains("CallStyle", ignoreCase = true)
            if (isExactCallRemoved && !hasLiveCallNotification(current.packageName)) {
                autoHideJob?.cancel()
                clearCallIfActive()
                return
            }
            // No borrar llamada activa por culpa de un mensaje normal retirado del mismo paquete (ej. WhatsApp)
            if (current.packageName == sbn.packageName) return
        }
        val activeTitle = sbn.notification?.extras?.getCharSequence(Notification.EXTRA_TITLE)?.toString()?.trim().orEmpty()
        val matchesCurrent = current.packageName == sbn.packageName &&
            !isMediaType(current.activeType) &&
            (activeTitle.isBlank() || activeTitle == current.title || !isTransientType(current.activeType))
        if (matchesCurrent) {
            autoHideJob?.cancel()
            restoreMediaOrIdle()
        } else if (current.secondary?.packageName == sbn.packageName) {
            _islandState.update { it.copy(secondary = null) }
        }
    }

    private fun resolveAppLabel(pkg: String): String {
        val key = pkg.lowercase()
        when {
            key == "com.facebook.katana" -> return "Facebook"
            key == "com.facebook.lite" -> return "Facebook Lite"
            key == "com.facebook.orca" -> return "Messenger"
            key == "com.whatsapp" -> return "WhatsApp"
            key == "com.whatsapp.w4b" -> return "WA Business"
            key == "com.instagram.android" -> return "Instagram"
            key == "com.zhiliaoapp.musically" || key == "com.ss.android.ugc.trill" -> return "TikTok"
            key == "com.google.android.youtube" -> return "YouTube"
            key == "com.spotify.music" -> return "Spotify"
            key == "org.telegram.messenger" -> return "Telegram"
        }
        return appLabelCache.getOrPut(key) {
            try {
                val info = packageManager.getApplicationInfo(pkg, PackageManager.ApplicationInfoFlags.of(0))
                val label = packageManager.getApplicationLabel(info).toString().trim()
                if (label.isNotBlank() && !label.equals("katana", ignoreCase = true)) label else "App"
            } catch (_: Exception) {
                pkg.substringAfterLast('.').replaceFirstChar { it.uppercase() }
            }
        }
    }
}
