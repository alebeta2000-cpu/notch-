package com.nothing.phone3.glyph.service

import android.accessibilityservice.AccessibilityService
import android.content.ComponentName
import android.content.Context
import android.os.SystemClock
import android.provider.Settings
import android.view.accessibility.AccessibilityEvent
import com.nothing.phone3.glyph.model.IslandActivityType

/**
 * Servicio de accesibilidad 100% privado (canRetrieveWindowContent=false, sin INTERNET):
 * 1. Permite usar TYPE_ACCESSIBILITY_OVERLAY para que los toques en la isla funcionen
 *    siempre incluso sobre la barra de estado y pantalla de bloqueo en Android 14/15.
 * 2. Detecta cuando abres TikTok para mostrar su animación y cuando marcas una llamada
 *    en WhatsApp (VoipActivity) aunque aún no haya notificación del sistema.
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

        private val CALL_PACKAGES = setOf(
            "com.whatsapp",
            "com.whatsapp.w4b",
            "org.telegram.messenger",
            "com.facebook.orca",
            "com.google.android.dialer"
        )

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
        // Si el overlay ya está corriendo, cambiarlo a TYPE_ACCESSIBILITY_OVERLAY para que siempre sea táctil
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

        // 1. Detección instantánea de TikTok al abrir la app
        if (pkg in TIKTOK_PACKAGES && state.settings.allowTikTok) {
            if (state.activeType != IslandActivityType.CALL) {
                IslandNotificationListener.showTikTokPresence(event.packageName.toString())
            }
            return
        }

        // Si salimos de TikTok hacia otra app, restaurar música activa o reposo
        if (previousPkg in TIKTOK_PACKAGES && pkg !in TIKTOK_PACKAGES) {
            IslandNotificationListener.clearTikTokIfActive()
        }

        // 2. Detección instantánea de llamada saliente/entrante de WhatsApp o Telegram
        val isVoipScreen = pkg in CALL_PACKAGES && (
            cls.contains("voip") ||
                cls.contains("callactivity") ||
                cls.contains("calling") ||
                cls.contains("incall")
            )
        if (isVoipScreen && state.settings.allowCalls) {
            val label = when {
                pkg.contains("whatsapp") -> "WhatsApp"
                pkg.contains("telegram") -> "Telegram"
                pkg.contains("orca") -> "Messenger"
                else -> "Llamada"
            }
            if (state.activeType != IslandActivityType.CALL) {
                IslandNotificationListener.updateState {
                    it.copy(
                        activeType = IslandActivityType.CALL,
                        packageName = event.packageName.toString(),
                        appLabel = label,
                        title = "Llamada $label",
                        subtitle = "En llamada",
                        callStartRealtimeMs = SystemClock.elapsedRealtime(),
                        isSwipedHidden = false,
                        eventSeq = it.eventSeq + 1L
                    )
                }
            }
        }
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
