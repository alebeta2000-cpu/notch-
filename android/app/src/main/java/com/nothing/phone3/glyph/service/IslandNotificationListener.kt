package com.nothing.phone3.glyph.service

import android.app.KeyguardManager
import android.app.Notification
import android.content.Context
import android.content.pm.PackageManager
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import com.nothing.phone3.glyph.model.IslandActivityType
import com.nothing.phone3.glyph.model.IslandState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/**
 * Escucha eventos de WhatsApp, Instagram, Llamadas, Música y todas las apps
 * únicamente en memoria volátil (sin guardar historial en disco ni enviar datos fuera).
 */
class IslandNotificationListener : NotificationListenerService() {

    companion object {
        private val _islandState = MutableStateFlow(IslandState())
        val islandState: StateFlow<IslandState> = _islandState.asStateFlow()

        fun updateState(transform: (IslandState) -> IslandState) {
            _islandState.update(transform)
        }

        fun clearActiveNotification() {
            _islandState.update {
                it.copy(
                    activeType = IslandActivityType.IDLE,
                    isExpanded = false,
                    title = "",
                    subtitle = "",
                    appLabel = "",
                    packageName = ""
                )
            }
        }
    }

    override fun onNotificationPosted(sbn: StatusBarNotification) {
        if (sbn.packageName == packageName) return

        val current = _islandState.value
        val pkg = sbn.packageName.lowercase()
        val category = sbn.notification.category

        val activityType = when {
            category == Notification.CATEGORY_CALL -> IslandActivityType.CALL
            category == Notification.CATEGORY_TRANSPORT -> IslandActivityType.MUSIC
            pkg.contains("whatsapp") -> IslandActivityType.WHATSAPP
            pkg.contains("instagram") -> IslandActivityType.INSTAGRAM
            current.allowAllApps -> IslandActivityType.APP_NOTIFICATION
            else -> return
        }

        val extras = sbn.notification.extras
        val rawTitle = extras.getCharSequence(Notification.EXTRA_TITLE)?.toString().orEmpty()
        val rawText = extras.getCharSequence(Notification.EXTRA_TEXT)?.toString().orEmpty()
        if (rawTitle.isBlank() && rawText.isBlank()) return

        val appName = resolveAppLabel(sbn.packageName)
        val keyguard = getSystemService(Context.KEYGUARD_SERVICE) as KeyguardManager
        val locked = keyguard.isKeyguardLocked

        _islandState.update { state ->
            state.copy(
                activeType = activityType,
                packageName = sbn.packageName,
                appLabel = appName,
                title = rawTitle.ifBlank { appName },
                subtitle = rawText,
                isPlaying = activityType == IslandActivityType.MUSIC,
                isDeviceLocked = locked
            )
        }
    }

    override fun onNotificationRemoved(sbn: StatusBarNotification) {
        _islandState.update { state ->
            if (state.packageName == sbn.packageName) {
                state.copy(
                    activeType = IslandActivityType.IDLE,
                    isExpanded = false,
                    title = "",
                    subtitle = ""
                )
            } else {
                state
            }
        }
    }

    private fun resolveAppLabel(pkg: String): String {
        return try {
            val info = packageManager.getApplicationInfo(pkg, PackageManager.ApplicationInfoFlags.of(0))
            packageManager.getApplicationLabel(info).toString()
        } catch (_: Exception) {
            pkg.substringAfterLast('.')
        }
    }
}
