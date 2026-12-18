package com.nothing.phone3.glyph.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.graphics.PixelFormat
import android.os.Build
import android.os.IBinder
import android.view.Gravity
import android.view.MotionEvent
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

/**
 * Renderiza el Notch Dinámico centrado sobre la cámara frontal (punch-hole)
 * respetando siempre el espacio de la hora (izquierda) y batería/señal (derecha).
 */
class NothingIslandOverlayService : Service(), LifecycleOwner, SavedStateRegistryOwner {

    private lateinit var windowManager: WindowManager
    private var overlayView: ComposeView? = null
    private val lifecycleRegistry = LifecycleRegistry(this)
    private val savedStateRegistryController = SavedStateRegistryController.create(this)

    override val lifecycle: Lifecycle get() = lifecycleRegistry
    override val savedStateRegistry: SavedStateRegistry get() = savedStateRegistryController.savedStateRegistry

    override fun onCreate() {
        super.onCreate()
        savedStateRegistryController.performRestore(null)
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_CREATE)
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_START)
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_RESUME)

        startForegroundNotification()
        attachOverlay()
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
            .setContentText("Adaptado al punch-hole sin cubrir la barra de estado")
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .build()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            startForeground(
                101,
                notification,
                android.content.pm.ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE
            )
        } else {
            startForeground(101, notification)
        }
    }

    private fun attachOverlay() {
        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager

        val metrics = windowManager.currentWindowMetrics
        val cutout = metrics.windowInsets.displayCutout
        val density = resources.displayMetrics.density
        val screenWidthDp = (metrics.bounds.width() / density).toInt()

        // Reserva segura de 88dp a izquierda (hora) y derecha (señal/batería)
        val safeCompactMaxDp = (screenWidthDp - 176).coerceIn(112, 176)
        val cutoutTopPx = cutout?.boundingRects?.firstOrNull()?.top ?: (8 * density).toInt()

        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or
                WindowManager.LayoutParams.FLAG_WATCH_OUTSIDE_TOUCH,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.CENTER_HORIZONTAL
            y = cutoutTopPx
        }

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

    override fun onDestroy() {
        overlayView?.let { windowManager.removeView(it) }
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
    val compactWidth = if (state.activeType == IslandActivityType.IDLE) {
        44.dp
    } else {
        minOf(state.maxCompactWidthDp, safeCompactMaxDp).dp
    }
    val targetWidth = if (state.isExpanded) 320.dp else compactWidth
    val corner = if (state.isExpanded) 26.dp else 20.dp

    val hideSensitive = state.isDeviceLocked && state.hideContentOnLockScreen
    val accentDot = when (state.activeType) {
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
            .padding(
                horizontal = if (state.isExpanded) 16.dp else 10.dp,
                vertical = if (state.isExpanded) 14.dp else 6.dp
            )
    ) {
        if (!state.isExpanded) {
            Row(
                modifier = Modifier.fillMaxWidth().height(20.dp),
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
                        text = state.appLabel.ifBlank { state.title },
                        color = NothingColors.OffWhite,
                        fontSize = 10.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(start = 6.dp)
                    )
                }
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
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
                    text = if (hideSensitive) "Contenido oculto en pantalla de bloqueo"
                    else state.subtitle.ifBlank { "Sin notificaciones activas" },
                    color = NothingColors.MutedGray,
                    fontSize = 12.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
