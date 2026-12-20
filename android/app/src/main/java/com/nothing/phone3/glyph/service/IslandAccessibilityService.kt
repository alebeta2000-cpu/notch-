package com.nothing.phone3.glyph.service

import android.accessibilityservice.AccessibilityService
import android.content.ComponentName
import android.content.Context
import android.media.AudioManager
import android.os.SystemClock
import android.provider.Settings
import android.view.accessibility.AccessibilityEvent
import com.nothing.phone3.glyph.model.IslandActivityType

/**
 * Servicio de accesibilidad 100% privado (canRetrieveWindowContent=false, sin INTERNET):
 * 1. Usa TYPE_ACCESSIBILITY_OVERLAY para que la isla funcione encima de la barra de estado,
 *    cubra la cámara frontal y NO desaparezca al abrir Ajustes.
 * 2. Detecta TikTok y qué app de IA estás usando (ChatGPT, Claude, Gemini, Perplexity,
 *    Copilot, Grok, DeepSeek, Meta AI) y los limpia automáticamente al salir.
 * 3. Detecta llamadas de WhatsApp/Telegram/Messenger y las LIMPIA al colgar para evitar
 *    que se quede trabado el estado de llamada.
 */
class IslandAccessibilityService : AccessibilityService() {

    companion object {
        @Volatile
        var instance: IslandAccessibilityService? = null
            private set

        @Volatile
        var currentForegroundPackage: String = ""
            private set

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
        val pkg = event.packageName?.toString()?.lowercase().orEmpty()
        val cls = event.className?.toString()?.lowercase().orEmpty()
        if (pkg.isBlank() || pkg == "android" || pkg.contains("systemui")) return

        val previousPkg = currentForegroundPackage
        currentForegroundPackage = pkg

        val state = IslandNotificationListener.islandState.value
        val previousAi = resolveAiProvider(previousPkg)
        val currentAi = resolveAiProvider(pkg)

        // 0. Si salimos de una app de llamada (ej. WhatsApp VoipActivity) y ya no hay audio de llamada, limpiar al instante
        if (state.activeType == IslandActivityType.CALL && pkg !in CALL_PACKAGES) {
            if (!isAudioInCall()) {
                IslandNotificationListener.clearCallFromA11y()
            }
        }

        // Si seguimos dentro de WhatsApp pero volvimos al Home/Chat (ya NO es VoipActivity) y no hay audio de llamada -> colgada!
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

        // 1. Detección instantánea de llamada saliente/entrante real en pantalla VoIP
        if (isVoipScreen && state.settings.allowCalls) {
            val label = when {
                pkg.contains("whatsapp") -> "WhatsApp"
                pkg.contains("telegram") -> "Telegram"
                pkg.contains("orca") -> "Messenger"
                else -> "Llamada"
            }
            if (state.activeType != IslandActivityType.CALL) {
                IslandNotificationListener.showCallFromA11y(
                    pkg = event.packageName.toString(),
                    appLabel = label,
                    title = "Llamada $label",
                    subtitle = if (cls.contains("incoming") || cls.contains("ring")) "Entrante..." else "En llamada"
                )
            }
            return
        }

        // 2. Detección instantánea de IA abierta (ChatGPT, Claude, Gemini, Perplexity, Copilot, Grok, DeepSeek)
        if (currentAi != null && state.settings.allowAI) {
            if (state.activeType != IslandActivityType.CALL) {
                IslandNotificationListener.showAIPresence(event.packageName.toString(), currentAi)
            }
            return
        } else if (previousAi != null && currentAi == null) {
            IslandNotificationListener.clearAIIfActive()
        }

        // 3. Detección instantánea de TikTok al abrir la app
        if (pkg in TIKTOK_PACKAGES && state.settings.allowTikTok) {
            if (state.activeType != IslandActivityType.CALL) {
                IslandNotificationListener.showTikTokPresence(event.packageName.toString())
            }
            return
        } else if (previousPkg in TIKTOK_PACKAGES && pkg !in TIKTOK_PACKAGES) {
            IslandNotificationListener.clearTikTokIfActive()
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
