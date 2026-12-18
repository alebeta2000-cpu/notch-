package com.nothing.phone3.glyph.service

import android.app.KeyguardManager
import android.app.Notification
import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager
import android.media.MediaMetadata
import android.media.session.MediaController
import android.media.session.MediaSession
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

/**
 * Escucha Spotify, WhatsApp, Instagram, Llamadas y todas las apps
 * únicamente en memoria volátil (sin guardar datos en disco ni enviar nada a red).
 */
class IslandNotificationListener : NotificationListenerService() {

    companion object {
        private val _islandState = MutableStateFlow(IslandState())
        val islandState: StateFlow<IslandState> = _islandState.asStateFlow()

        private var activeMediaController: MediaController? = null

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

        fun togglePlayPause() {
            val controller = activeMediaController
            if (controller != null) {
                val playing = controller.playbackState?.state == PlaybackState.STATE_PLAYING
                if (playing) {
                    controller.transportControls.pause()
                } else {
                    controller.transportControls.play()
                }
                _islandState.update { it.copy(isPlaying = !playing) }
            } else {
                _islandState.update { it.copy(isPlaying = !it.isPlaying) }
            }
        }

        fun skipNext() {
            activeMediaController?.transportControls?.skipToNext()
        }

        fun skipPrevious() {
            activeMediaController?.transportControls?.skipToPrevious()
        }
    }

    private var sessionManager: MediaSessionManager? = null

    private val sessionsChangedListener =
        MediaSessionManager.OnActiveSessionsChangedListener { controllers ->
            val spotifyOrMedia = controllers?.firstOrNull {
                it.packageName.lowercase().contains("spotify")
            } ?: controllers?.firstOrNull()

            if (spotifyOrMedia != null) {
                bindMediaController(spotifyOrMedia)
            }
        }

    override fun onListenerConnected() {
        super.onListenerConnected()
        try {
            sessionManager = getSystemService(Context.MEDIA_SESSION_SERVICE) as MediaSessionManager
            val component = ComponentName(this, IslandNotificationListener::class.java)
            sessionManager?.addOnActiveSessionsChangedListener(sessionsChangedListener, component)
            val initial = sessionManager?.getActiveSessions(component)
            sessionsChangedListener.onActiveSessionsChanged(initial)
        } catch (_: SecurityException) {
            // Se activará cuando el usuario conceda el permiso en Ajustes
        }
    }

    override fun onListenerDisconnected() {
        try {
            sessionManager?.removeOnActiveSessionsChangedListener(sessionsChangedListener)
        } catch (_: Exception) {
            // Ignorar si ya fue liberado
        }
        super.onListenerDisconnected()
    }

    private fun bindMediaController(controller: MediaController) {
        activeMediaController = controller
        val pkg = controller.packageName.lowercase()
        val isSpotify = pkg.contains("spotify")
        val metadata = controller.metadata
        val playback = controller.playbackState

        val title = metadata?.getString(MediaMetadata.METADATA_KEY_TITLE).orEmpty()
        val artist = metadata?.getString(MediaMetadata.METADATA_KEY_ARTIST).orEmpty()
        val duration = metadata?.getLong(MediaMetadata.METADATA_KEY_DURATION) ?: 0L
        val position = playback?.position ?: 0L
        val playing = playback?.state == PlaybackState.STATE_PLAYING

        if (title.isNotBlank()) {
            _islandState.update { state ->
                state.copy(
                    activeType = if (isSpotify) IslandActivityType.SPOTIFY else IslandActivityType.MUSIC,
                    packageName = controller.packageName,
                    appLabel = if (isSpotify) "Spotify" else resolveAppLabel(controller.packageName),
                    title = title,
                    subtitle = artist.ifBlank { "Spotify" },
                    isPlaying = playing,
                    mediaPositionMs = position,
                    mediaDurationMs = duration
                )
            }
        }
    }

    override fun onNotificationPosted(sbn: StatusBarNotification) {
        if (sbn.packageName == packageName) return

        val current = _islandState.value
        val pkg = sbn.packageName.lowercase()
        val category = sbn.notification.category

        val token = sbn.notification.extras.getParcelable(
            Notification.EXTRA_MEDIA_SESSION,
            MediaSession.Token::class.java
        )
        if (token != null) {
            bindMediaController(MediaController(this, token))
            return
        }

        val activityType = when {
            category == Notification.CATEGORY_CALL -> IslandActivityType.CALL
            pkg.contains("spotify") -> IslandActivityType.SPOTIFY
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

        val appName = if (activityType == IslandActivityType.SPOTIFY) {
            "Spotify"
        } else {
            resolveAppLabel(sbn.packageName)
        }
        val keyguard = getSystemService(Context.KEYGUARD_SERVICE) as KeyguardManager
        val locked = keyguard.isKeyguardLocked

        _islandState.update { state ->
            state.copy(
                activeType = activityType,
                packageName = sbn.packageName,
                appLabel = appName,
                title = rawTitle.ifBlank { appName },
                subtitle = rawText,
                isPlaying = activityType == IslandActivityType.SPOTIFY || activityType == IslandActivityType.MUSIC,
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
