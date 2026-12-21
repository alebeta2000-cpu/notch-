package com.nothing.phone3.glyph.service

import android.accessibilityservice.AccessibilityService
import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import android.media.AudioManager
import android.provider.Settings
import android.view.accessibility.AccessibilityEvent
import com.nothing.phone3.glyph.model.IslandActivityType
import java.util.concurrent.ConcurrentHashMap

/**
 * Servicio de accesibilidad 100% privado (canRetrieveWindowContent=false, sin INTERNET):
 * 1. Usa TYPE_ACCESSIBILITY_OVERLAY para cubrir la cámara frontal, responder siempre al toque
 *    y NO desaparecer al abrir Ajustes.
 * 2. Muestra una micro-animación mecánica Nothing OS cada vez que abres cualquier app.
 * 3. Detecta TikTok, apps de IA (ChatGPT, Claude, Gemini, Perplexity, Copilot, Grok, DeepSeek, Meta AI)
 *    y llamadas de WhatsApp/Telegram/Messenger (y las limpia automáticamente al colgar).
 */
class IslandAccessibilityService : AccessibilityService() {

    companion object {
        @Volatile
        var instance: IslandAccessibilityService? = null
            private set

        @Volatile
        var currentForegroundPackage: String = ""
            private set

        @Volatile
        private var lastAppPackage: String = ""

        @Volatile
        private var lastGulpMs: Long = 0L

        private val labelCache = ConcurrentHashMap<String, String>()
        private val iconCache = ConcurrentHashMap<String, Bitmap>()

        private val LAUNCHER_PACKAGES = setOf(
            "com.nothing.launcher",
            "com.google.android.apps.nexuslauncher",
            "com.android.launcher",
            "com.android.launcher3"
        )

        private val IGNORED_LAUNCHER_PACKAGES = setOf(
            "android",
            "com.android.systemui",
            "com.nothing.systemui",
            "com.nothing.launcher",
            "com.google.android.apps.nexuslauncher",
            "com.android.launcher",
            "com.android.launcher3",
            "com.nothing.phone3.glyph",
            "com.google.android.inputmethod.latin",
            "com.android.inputmethod.latin"
        )

        private val TIKTOK_PACKAGES = setOf(
            "com.zhiliaoapp.musically",
            "com.ss.android.ugc.trill",
            "com.zhiliaoapp.musically.go",
            "com.tiktok.lite"
        )

        private val AI_PACKAGES = mapOf(
            "com.openai.chatgpt" to "ChatGPT",
            "com.anthropic.claude" to "Claude",
            "com.google.android.apps.bard" to "Gemini",
            "com.google.android.apps.gemini" to "Gemini",
            "ai.perplexity.app.android" to "Perplexity",
            "com.microsoft.copilot" to "Copilot",
            "ai.x.grok" to "Grok",
            "com.deepseek.chat" to "DeepSeek",
            "com.meta.ai" to "Meta AI"
        )

        private val CALL_PACKAGES = setOf(
            "com.whatsapp",
            "com.whatsapp.w4b",
            "org.telegram.messenger",
            "com.facebook.orca",
            "com.google.android.dialer"
        )

        private val FRIENDLY_APP_NAMES = mapOf(
            "com.facebook.katana" to "Facebook",
            "com.facebook.lite" to "Facebook Lite",
            "com.facebook.orca" to "Messenger",
            "com.whatsapp" to "WhatsApp",
            "com.whatsapp.w4b" to "WA Business",
            "com.instagram.android" to "Instagram",
            "com.instagram.barcelona" to "Threads",
            "org.telegram.messenger" to "Telegram",
            "com.zhiliaoapp.musically" to "TikTok",
            "com.ss.android.ugc.trill" to "TikTok",
            "com.tiktok.lite" to "TikTok Lite",
            "com.google.android.youtube" to "YouTube",
            "com.google.android.apps.youtube.music" to "YT Music",
            "com.spotify.music" to "Spotify",
            "com.twitter.android" to "X",
            "com.snapchat.android" to "Snapchat",
            "com.discord" to "Discord",
            "com.android.chrome" to "Chrome",
            "com.google.android.gm" to "Gmail",
            "com.google.android.apps.maps" to "Maps",
            "com.waze" to "Waze",
            "com.netflix.mediaclient" to "Netflix",
            "com.amazon.mshop.android.shopping" to "Amazon",
            "com.mercadolibre" to "Mercado Libre",
            "com.ubercab" to "Uber",
            "com.ubercab.eats" to "Uber Eats",
            "com.android.settings" to "Ajustes",
            "com.google.android.apps.bard" to "Gemini",
            "com.google.android.apps.gemini" to "Gemini",
            "com.openai.chatgpt" to "ChatGPT",
            "com.anthropic.claude" to "Claude",
            "ai.perplexity.app.android" to "Perplexity",
            "com.microsoft.copilot" to "Copilot",
            "com.deepseek.chat" to "DeepSeek",
            "ai.x.grok" to "Grok",
            "com.meta.ai" to "Meta AI",
            "com.android.vending" to "Play Store",
            "com.google.android.apps.photos" to "Fotos",
            "com.google.android.dialer" to "Teléfono",
            "com.google.android.apps.messaging" to "Mensajes",
            "com.google.android.calendar" to "Calendario",
            "com.google.android.deskclock" to "Reloj"
        )

        private fun resolveAiProvider(pkg: String): String? {
            AI_PACKAGES[pkg]?.let { return it }
            return when {
                pkg.contains("chatgpt") -> "ChatGPT"
                pkg.contains("claude") || pkg.contains("anthropic") -> "Claude"
                pkg.contains("gemini") || pkg.contains("apps.bard") -> "Gemini"
                pkg.contains("perplexity") -> "Perplexity"
                pkg.contains("copilot") -> "Copilot"
                pkg.contains("deepseek") -> "DeepSeek"
                pkg.contains("grok") -> "Grok"
                else -> null
            }
        }

        fun isEnabled(context: Context): Boolean {
            return try {
                val flat = Settings.Secure.getString(
                    context.contentResolver,
                    Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
                ) ?: return false
                val target = ComponentName(context, IslandAccessibilityService::class.java).flattenToString()
                flat.split(':').any { it.equals(target, ignoreCase = true) || it.contains(context.packageName) }
            } catch (_: Exception) {
                false
            }
        }
    }

    override fun onServiceConnected() {
        super.onServiceConnected()
        instance = this
        NothingIslandOverlayService.requestWindowReattach()
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event == null || event.eventType != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) return
        val rawPkg = event.packageName?.toString().orEmpty()
        val pkg = rawPkg.lowercase()
        val cls = event.className?.toString()?.lowercase().orEmpty()
        if (pkg.isBlank() || pkg == "android" || pkg.contains("systemui")) return

        val previousPkg = currentForegroundPackage
        currentForegroundPackage = pkg

        val state = IslandNotificationListener.islandState.value
        val previousAi = resolveAiProvider(previousPkg)
        val currentAi = resolveAiProvider(pkg)

        // 0. Limpiar llamada fantasma si salimos de VoIP y ya no hay audio de llamada
        if (state.activeType == IslandActivityType.CALL && pkg !in CALL_PACKAGES) {
            if (!isAudioInCall()) {
                IslandNotificationListener.clearCallFromA11y()
            }
        }
        val isVoipScreen = pkg in CALL_PACKAGES && (
            cls.contains("voip") ||
                cls.contains("callactivity") ||
                cls.contains("calling") ||
                cls.contains("incall")
            )
        if (state.activeType == IslandActivityType.CALL && pkg in CALL_PACKAGES && !isVoipScreen && !isAudioInCall()) {
            val isMainChatScreen = cls.contains("homeactivity") || cls.contains("conversation") || cls.contains("mainactivity")
            if (isMainChatScreen) {
                IslandNotificationListener.clearCallFromA11y()
            }
        }

        // 1. Llamada VoIP real (entrante/saliente)
        if (isVoipScreen && state.settings.allowCalls) {
            val label = when {
                pkg.contains("whatsapp") -> "WhatsApp"
                pkg.contains("telegram") -> "Telegram"
                pkg.contains("orca") -> "Messenger"
                else -> "Llamada"
            }
            if (state.activeType != IslandActivityType.CALL) {
                IslandNotificationListener.showCallFromA11y(
                    pkg = rawPkg,
                    appLabel = label,
                    title = "Llamada $label",
                    subtitle = if (cls.contains("incoming") || cls.contains("ring")) "Entrante..." else "En llamada"
                )
            }
            return
        }

        // 2. App de IA abierta (muestra cuál estás usando)
        if (currentAi != null && state.settings.allowAI) {
            if (state.activeType != IslandActivityType.CALL) {
                IslandNotificationListener.showAIPresence(rawPkg, currentAi)
            }
            return
        } else if (previousAi != null && currentAi == null) {
            IslandNotificationListener.clearAIIfActive()
        }

        // 3. TikTok animado
        if (pkg in TIKTOK_PACKAGES && state.settings.allowTikTok) {
            if (state.activeType != IslandActivityType.CALL) {
                IslandNotificationListener.showTikTokPresence(rawPkg)
            }
            return
        } else if (previousPkg in TIKTOK_PACKAGES && pkg !in TIKTOK_PACKAGES) {
            IslandNotificationListener.clearTikTokIfActive()
        }

        // 4. Efecto "se come la app" al ir a Recientes (para eliminarla) o deslizar hacia arriba al inicio
        val isRecentsScreen = cls.contains("recents") || cls.contains("overview") || cls.contains("quickstep")
        val returnedHome = (pkg in LAUNCHER_PACKAGES || pkg.contains("launcher")) &&
            previousPkg.isNotBlank() &&
            previousPkg != pkg &&
            previousPkg !in IGNORED_LAUNCHER_PACKAGES &&
            !previousPkg.contains("launcher") &&
            !previousPkg.contains("inputmethod")
        val nowMs = android.os.SystemClock.elapsedRealtime()
        if ((returnedHome || (isRecentsScreen && lastAppPackage.isNotBlank())) && (nowMs - lastGulpMs) > 850L) {
            val targetClosedPkg = if (returnedHome) previousPkg else lastAppPackage
            lastGulpMs = nowMs
            lastAppPackage = ""
            val prevLabel = resolveLabel(targetClosedPkg)
            val prevIcon = resolveAppIcon(targetClosedPkg)
            IslandNotificationListener.triggerAppCloseDroplet(prevLabel, prevIcon)
            return
        }

        // 5. Micro-animación con el icono real al abrir cualquier app (Facebook, WhatsApp, etc.)
        if (pkg !in IGNORED_LAUNCHER_PACKAGES && !pkg.contains("launcher") && !pkg.contains("inputmethod")) {
            lastAppPackage = rawPkg
        }
        if (state.settings.showAppLaunchAnim &&
            pkg != previousPkg &&
            pkg !in IGNORED_LAUNCHER_PACKAGES &&
            !pkg.contains("launcher") &&
            !pkg.contains("inputmethod") &&
            state.activeType != IslandActivityType.CALL &&
            state.activeType != IslandActivityType.NAVIGATION &&
            state.activeType != IslandActivityType.POMODORO &&
            state.activeType != IslandActivityType.WORKOUT
        ) {
            val appName = resolveLabel(rawPkg)
            if (appName.isNotBlank()) {
                val appIcon = resolveAppIcon(rawPkg)
                IslandNotificationListener.showAppLaunchAnimation(rawPkg, appName, appIcon)
            }
        }
    }

    private fun resolveLabel(pkg: String): String {
        val key = pkg.lowercase()
        FRIENDLY_APP_NAMES[key]?.let { return it }
        labelCache[key]?.let { return it }
        val resolved = try {
            val info = packageManager.getApplicationInfo(pkg, PackageManager.ApplicationInfoFlags.of(0))
            val label = packageManager.getApplicationLabel(info).toString().trim()
            if (label.isNotBlank() && !label.equals("katana", ignoreCase = true) && !label.equals(pkg, ignoreCase = true)) {
                label
            } else {
                ""
            }
        } catch (_: Exception) {
            ""
        }
        if (resolved.isNotBlank()) {
            labelCache[key] = resolved
            return resolved
        }
        return when {
            key.contains("facebook.katana") -> "Facebook"
            key.contains("facebook.orca") -> "Messenger"
            key.contains("whatsapp") -> "WhatsApp"
            key.contains("instagram") -> "Instagram"
            key.contains("musically") || key.contains("trill") -> "TikTok"
            else -> pkg.substringAfterLast('.').replaceFirstChar { it.uppercase() }
        }
    }

    private fun resolveAppIcon(pkg: String): Bitmap? {
        val key = pkg.lowercase()
        iconCache[key]?.let { return it }
        return try {
            val drawable: Drawable = packageManager.getApplicationIcon(pkg)
            val size = 96
            val bmp = if (drawable is BitmapDrawable && drawable.bitmap != null && drawable.bitmap.width > 0 && drawable.bitmap.height > 0) {
                Bitmap.createScaledBitmap(drawable.bitmap, size, size, true)
            } else {
                val out = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
                val canvas = Canvas(out)
                drawable.setBounds(0, 0, canvas.width, canvas.height)
                drawable.draw(canvas)
                out
            }
            iconCache[key] = bmp
            bmp
        } catch (_: Exception) {
            null
        }
    }

    private fun isAudioInCall(): Boolean = try {
        val am = getSystemService(AudioManager::class.java)
        am.mode == AudioManager.MODE_IN_CALL ||
            am.mode == AudioManager.MODE_IN_COMMUNICATION ||
            am.mode == AudioManager.MODE_RINGTONE
    } catch (_: Exception) {
        false
    }

    override fun onInterrupt() {
        // Sin uso: no leemos contenido de la pantalla
    }

    override fun onDestroy() {
        instance = null
        NothingIslandOverlayService.requestWindowReattach()
        super.onDestroy()
    }
}
