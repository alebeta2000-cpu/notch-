package com.nothing.phone3.glyph.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.content.pm.ServiceInfo
import android.graphics.PixelFormat
import android.os.Build
import android.os.IBinder
import android.view.Gravity
import android.view.MotionEvent
import android.view.WindowInsets
import android.view.WindowManager
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LifecycleRegistry
import androidx.lifecycle.setViewTreeLifecycleOwner
import androidx.savedstate.SavedStateRegistry
import androidx.savedstate.SavedStateRegistryController
import androidx.savedstate.SavedStateRegistryOwner
import androidx.savedstate.setViewTreeSavedStateRegistryOwner
import com.nothing.phone3.glyph.model.IslandActivityType
import com.nothing.phone3.glyph.model.IslandState
import com.nothing.phone3.glyph.ui.theme.NothingColors
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

class NothingIslandOverlayService : Service(), LifecycleOwner, SavedStateRegistryOwner {

    companion object {
        @Volatile
        var isRunning: Boolean = false
            private set
    }

    private lateinit var windowManager: WindowManager
    private var overlayView: ComposeView? = null
    private var overlayParams: WindowManager.LayoutParams? = null
    private var baseCutoutCenterYPx: Int = 0
    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private val lifecycleRegistry = LifecycleRegistry(this)
    private val savedStateRegistryController = SavedStateRegistryController.create(this)

    override val lifecycle: Lifecycle get() = lifecycleRegistry
    override val savedStateRegistry: SavedStateRegistry get() = savedStateRegistryController.savedStateRegistry

    override fun onCreate() {
        super.onCreate()
        isRunning = true
        savedStateRegistryController.performRestore(null)
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_CREATE)
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_START)
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_RESUME)

        startForegroundNotification()
        attachOverlay()
        observePositionUpdates()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        updateOverlayY(
            verticalOffsetDp = IslandNotificationListener.islandState.value.verticalOffsetDp,
            compactHeightDp = IslandNotificationListener.islandState.value.compactHeightDp
        )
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
            .setContentTitle("Nothing Notch activo")
            .setContentText("Spotify, WhatsApp, Instagram y llamadas en tu notch")
            .setSmallIcon(android.R.drawable.ic_media_play)
            .build()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            startForeground(101, notification, ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE)
        } else {
            startForeground(101, notification)
        }
    }

    private fun computeYForCamera(verticalOffsetDp: Int, compactHeightDp: Int): Int {
        val density = resources.displayMetrics.density
        val pillHeightPx = (compactHeightDp * density).toInt()
        val userOffsetPx = (verticalOffsetDp * density).toInt()
        val centeredOnCutout = baseCutoutCenterYPx - (pillHeightPx / 2)
        return (centeredOnCutout + userOffsetPx).coerceAtLeast((-12 * density).toInt())
    }

    private fun attachOverlay() {
        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager

        val metrics = windowManager.currentWindowMetrics
        val insets = metrics.windowInsets
        val cutout = insets.displayCutout
        val density = resources.displayMetrics.density
        val screenWidthDp = (metrics.bounds.width() / density).toInt()

        // Reserva segura para no tapar hora (izq) ni batería/señal (der)
        val safeCompactMaxDp = (screenWidthDp - 176).coerceIn(112, 176)

        // Calcula el centro vertical exacto de la cámara frontal (DisplayCutout)
        val cutoutRect = cutout?.boundingRects?.firstOrNull()
        val statusBarHeight = insets.getInsetsIgnoringVisibility(WindowInsets.Type.statusBars()).top
        baseCutoutCenterYPx = when {
            cutoutRect != null && cutoutRect.height() > 0 -> cutoutRect.centerY()
            statusBarHeight > 0 -> statusBarHeight / 2
            else -> (20 * density).toInt()
        }

        val initialState = IslandNotificationListener.islandState.value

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
            x = 0
            y = computeYForCamera(initialState.verticalOffsetDp, initialState.compactHeightDp)

            // CLAVE en Android 11–15: permite dibujar dentro de la barra de estado y sobre el punch-hole
            layoutInDisplayCutoutMode = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_ALWAYS
            } else {
                WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
            }

            // Evita que Android empuje el notch hacia abajo fuera de la barra de notificaciones
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                fitInsetsTypes = 0
                fitInsetsSides = 0
            }
        }
        overlayParams = params

        val view = ComposeView(this).apply {
            setViewTreeLifecycleOwner(this@NothingIslandOverlayService)
            setViewTreeSavedStateRegistryOwner(this@NothingIslandOverlayService)
            setOnTouchListener { _, event ->
                if (event.action == MotionEvent.ACTION_OUTSIDE) {
                    IslandNotificationListener.updateState { it.copy(isExpanded = false) }
                }
                false
            }
            setContent {
                val state by IslandNotificationListener.islandState.collectAsState()
                NothingIslandCapsule(
                    state = state,
                    safeCompactMaxDp = safeCompactMaxDp,
                    onToggleExpand = {
                        IslandNotificationListener.updateState { it.copy(isExpanded = !it.isExpanded) }
                    },
                    onDismiss = { IslandNotificationListener.clearActiveNotification() }
                )
            }
        }
        overlayView = view
        windowManager.addView(view, params)
    }

    private fun observePositionUpdates() {
        serviceScope.launch {
            IslandNotificationListener.islandState
                .map { it.verticalOffsetDp to it.compactHeightDp }
                .distinctUntilChanged()
                .collect { (offsetDp, heightDp) ->
                    updateOverlayY(offsetDp, heightDp)
                }
        }
    }

    private fun updateOverlayY(verticalOffsetDp: Int, compactHeightDp: Int) {
        val view = overlayView ?: return
        val params = overlayParams ?: return
        params.y = computeYForCamera(verticalOffsetDp, compactHeightDp)
        try {
            windowManager.updateViewLayout(view, params)
        } catch (_: IllegalArgumentException) {
            // Vista aún no adjunta o ya removida
        }
    }

    override fun onDestroy() {
        isRunning = false
        serviceScope.cancel()
        overlayView?.let {
            try {
                windowManager.removeView(it)
            } catch (_: Exception) {
                // Ignorar si ya fue removida
            }
        }
        overlayView = null
        overlayParams = null
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_DESTROY)
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null
}

@Composable
fun NothingIslandCapsule(
    state: IslandState,
    safeCompactMaxDp: Int,
    onToggleExpand: () -> Unit,
    onDismiss: () -> Unit
) {
    val compactHeight = state.compactHeightDp.coerceIn(24, 38).dp
    val compactWidth = if (state.activeType == IslandActivityType.IDLE) {
        68.dp
    } else {
        minOf(state.maxCompactWidthDp, safeCompactMaxDp).dp
    }
    val targetWidth = if (state.isExpanded) 320.dp else compactWidth
    val corner = if (state.isExpanded) 26.dp else (compactHeight / 2)

    val hideSensitive = state.isDeviceLocked && state.hideContentOnLockScreen
    val isMedia = state.activeType == IslandActivityType.SPOTIFY || state.activeType == IslandActivityType.MUSIC
    val accentDot = when (state.activeType) {
        IslandActivityType.SPOTIFY -> Color(0xFF1DB954)
        IslandActivityType.WHATSAPP -> Color(0xFF25D366)
        IslandActivityType.CALL -> Color(0xFF16A34A)
        IslandActivityType.INSTAGRAM -> Color(0xFFE1306C)
        else -> NothingColors.NothingRed
    }

    Box(
        modifier = Modifier
            .width(targetWidth)
            .widthIn(max = 340.dp)
            .clip(RoundedCornerShape(corner))
            .background(Color.Black)
            .border(1.dp, NothingColors.BorderHairline, RoundedCornerShape(corner))
            .clickable { onToggleExpand() }
            .animateContentSize(
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioNoBouncy,
                    stiffness = Spring.StiffnessMedium
                )
            )
            .then(
                if (state.isExpanded) {
                    Modifier.padding(horizontal = 16.dp, vertical = 14.dp)
                } else {
                    Modifier
                        .height(compactHeight)
                        .padding(horizontal = 10.dp)
                }
            ),
        contentAlignment = Alignment.Center
    ) {
        if (!state.isExpanded) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (state.activeType != IslandActivityType.IDLE) {
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(accentDot)
                    )
                    Text(
                        text = if (state.activeType == IslandActivityType.SPOTIFY) {
                            state.title.ifBlank { "Spotify" }
                        } else {
                            state.appLabel.ifBlank { state.title }
                        },
                        color = NothingColors.OffWhite,
                        fontSize = 10.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(start = 6.dp)
                    )
                }
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(accentDot)
                        )
                        Text(
                            text = state.title.ifBlank { "Nothing Notch" },
                            color = NothingColors.OffWhite,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Text(
                        text = "Cerrar",
                        color = NothingColors.MutedGray,
                        fontSize = 11.sp,
                        modifier = Modifier.clickable { onDismiss() }
                    )
                }
                Text(
                    text = if (hideSensitive && !isMedia) "Contenido oculto en pantalla de bloqueo"
                    else state.subtitle.ifBlank { "Sin notificaciones activas" },
                    color = NothingColors.MutedGray,
                    fontSize = 12.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                if (isMedia) {
                    val progress = if (state.mediaDurationMs > 0L) {
                        (state.mediaPositionMs.toFloat() / state.mediaDurationMs.toFloat()).coerceIn(0f, 1f)
                    } else 0.35f

                    LinearProgressIndicator(
                        progress = { progress },
                        color = accentDot,
                        trackColor = Color(0xFF26262B),
                        modifier = Modifier.fillMaxWidth().height(3.dp).clip(CircleShape)
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = { IslandNotificationListener.skipPrevious() }) {
                            Icon(Icons.Default.SkipPrevious, contentDescription = "Anterior", tint = NothingColors.OffWhite)
                        }
                        IconButton(onClick = { IslandNotificationListener.togglePlayPause() }) {
                            Icon(
                                imageVector = if (state.isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                                contentDescription = "Reproducir o pausar",
                                tint = accentDot
                            )
                        }
                        IconButton(onClick = { IslandNotificationListener.skipNext() }) {
                            Icon(Icons.Default.SkipNext, contentDescription = "Siguiente", tint = NothingColors.OffWhite)
                        }
                    }
                }
            }
        }
    }
}
