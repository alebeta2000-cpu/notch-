package com.nothing.phone3.glyph

import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color as AndroidColor
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Shader
import android.net.Uri
import android.os.Bundle
import android.os.SystemClock
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.nothing.phone3.glyph.model.IslandActivityType
import com.nothing.phone3.glyph.model.IslandSettings
import com.nothing.phone3.glyph.model.NavTurnDirection
import com.nothing.phone3.glyph.model.SecondaryActivity
import com.nothing.phone3.glyph.service.IslandNotificationListener
import com.nothing.phone3.glyph.service.NothingIslandOverlayService
import com.nothing.phone3.glyph.ui.theme.NothingColors
import com.nothing.phone3.glyph.ui.theme.NothingPhone3Theme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        IslandNotificationListener.initSettings(this)
        setContent {
            NothingPhone3Theme {
                NothingIslandControlScreen()
            }
        }
    }
}

@Composable
fun NothingIslandControlScreen() {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val state by IslandNotificationListener.islandState.collectAsState()
    val settings = state.settings

    var canDrawOverlay by remember { mutableStateOf(Settings.canDrawOverlays(context)) }
    var serviceRunning by remember { mutableStateOf(NothingIslandOverlayService.isRunning) }
    var copiedAdb by remember { mutableStateOf(false) }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                canDrawOverlay = Settings.canDrawOverlays(context)
                serviceRunning = NothingIslandOverlayService.isRunning
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val update: ((IslandSettings) -> IslandSettings) -> Unit = { transform ->
        IslandNotificationListener.updateSettings(context, transform)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(NothingColors.PureBlack)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp, vertical = 26.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = "Nothing Notch",
                style = MaterialTheme.typography.headlineMedium,
                color = NothingColors.OffWhite
            )
            Text(
                text = "v1.0.6 · Modo 100% táctil · Música, YouTube, Maps/Waze GPS · 100% offline",
                style = MaterialTheme.typography.bodySmall,
                color = NothingColors.MutedGray
            )
        }

        SectionCard(title = "Control rápido") {
            Button(
                onClick = {
                    if (!Settings.canDrawOverlays(context)) {
                        val intent = Intent(
                            Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                            Uri.parse("package:${context.packageName}")
                        )
                        context.startActivity(intent)
                    } else if (serviceRunning) {
                        context.stopService(Intent(context, NothingIslandOverlayService::class.java))
                        serviceRunning = false
                    } else {
                        context.startForegroundService(
                            Intent(context, NothingIslandOverlayService::class.java)
                        )
                        serviceRunning = true
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (serviceRunning) Color(0xFF2B2B34) else NothingColors.NothingRed
                )
            ) {
                Text(
                    when {
                        !canDrawOverlay -> "Conceder permiso de superposición"
                        serviceRunning -> "Detener Nothing Notch"
                        else -> "Iniciar Nothing Notch"
                    }
                )
            }

            Button(
                onClick = {
                    context.startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS))
                },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1F1F26))
            ) {
                Text("Permiso de notificaciones (Spotify, YT, Maps, WA)")
            }

            Text(
                text = "Gestos: 1 toque abre la app · Mantener presionado expande · Deslizar oculta/restaura",
                color = NothingColors.MutedGray,
                fontSize = 11.sp
            )
        }

        SectionCard(title = "¿Te estorba la barra de Wi-Fi y hora?") {
            SettingToggle("Modo 100% táctil (justo debajo de la barra)", settings.touchSafeMode) {
                update { s -> s.copy(touchSafeMode = it) }
            }
            Text(
                text = "Android 14/15 captura los toques dentro de la barra de estado (Wi-Fi/hora). Al activar este modo, la isla baja 4 dp para que puedas tocarla, mantenerla presionada y deslizarla sin bajar la cortina.",
                color = NothingColors.MutedGray,
                fontSize = 11.sp
            )
            Button(
                onClick = {
                    try {
                        context.startActivity(Intent(Settings.ACTION_DISPLAY_SETTINGS))
                    } catch (_: Exception) {
                        context.startActivity(Intent(Settings.ACTION_SETTINGS))
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1F1F26))
            ) {
                Text("Ajustes de pantalla (ocultar iconos de barra)")
            }
            Text(
                text = "Opcional sin root: si quieres ocultar Wi-Fi, 5G, VoLTE, reloj o iconos en Nothing OS por PC (ADB), copia este comando:",
                color = NothingColors.MutedGray,
                fontSize = 11.sp
            )
            val adbCmd = "adb shell settings put secure icon_blacklist wifi,mobile,volte,alarm_clock,bluetooth,volume"
            OutlinedButton(
                onClick = {
                    clipboard.setText(AnnotatedString(adbCmd))
                    copiedAdb = true
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    if (copiedAdb) "Comando ADB copiado" else "Copiar comando ADB para limpiar barra",
                    color = NothingColors.OffWhite,
                    fontSize = 12.sp
                )
            }
        }

        SectionCard(title = "Posición y tamaño") {
            SettingSlider("Ajuste fino vertical (Y)", "${settings.verticalOffsetDp} dp", settings.verticalOffsetDp.toFloat(), -45f..30f) {
                update { s -> s.copy(verticalOffsetDp = it.toInt()) }
            }
            SettingSlider("Posición horizontal (X)", "${settings.horizontalOffsetDp} dp", settings.horizontalOffsetDp.toFloat(), -20f..20f) {
                update { s -> s.copy(horizontalOffsetDp = it.toInt()) }
            }
            SettingSlider("Ancho en reposo", "${settings.idleWidthDp} dp", settings.idleWidthDp.toFloat(), 32f..96f) {
                update { s -> s.copy(idleWidthDp = it.toInt()) }
            }
            SettingSlider("Ancho activo", "${settings.compactWidthDp} dp", settings.compactWidthDp.toFloat(), 116f..194f) {
                update { s -> s.copy(compactWidthDp = it.toInt()) }
            }
            SettingSlider("Altura del notch", "${settings.compactHeightDp} dp", settings.compactHeightDp.toFloat(), 24f..40f) {
                update { s -> s.copy(compactHeightDp = it.toInt()) }
            }
            SettingSlider("Espacio libre para cámara", "${settings.cameraGapDp} dp", settings.cameraGapDp.toFloat(), 20f..48f) {
                update { s -> s.copy(cameraGapDp = it.toInt()) }
            }
            SettingSlider("Redondez al expandir", "${settings.expandedCornerDp} dp", settings.expandedCornerDp.toFloat(), 12f..28f) {
                update { s -> s.copy(expandedCornerDp = it.toInt()) }
            }
            SettingSlider("Duración de alertas", "${settings.autoHideSeconds} s", settings.autoHideSeconds.toFloat(), 3f..12f) {
                update { s -> s.copy(autoHideSeconds = it.toInt()) }
            }
        }

        SectionCard(title = "Funciones inteligentes y estilo") {
            SettingToggle("Multitarea dividida (2 actividades a la vez)", settings.allowSplitIsland) {
                update { s -> s.copy(allowSplitIsland = it) }
            }
            SettingToggle("Gestos táctiles (toque / mantener / deslizar)", settings.allowGestures) {
                update { s -> s.copy(allowGestures = it) }
            }
            SettingToggle("Puntos de privacidad (verde cámara / naranja mic)", settings.allowPrivacyDots) {
                update { s -> s.copy(allowPrivacyDots = it) }
            }
            SettingToggle("Mostrar portadas (Spotify / YouTube)", settings.showCoverArt) {
                update { s -> s.copy(showCoverArt = it) }
            }
            SettingToggle("Animación elástica suave", settings.bouncyAnimation) {
                update { s -> s.copy(bouncyAnimation = it) }
            }
            SettingToggle("Borde sutil alrededor del notch", settings.showBorder) {
                update { s -> s.copy(showBorder = it) }
            }
            SettingToggle("Ocultar contenido en bloqueo", settings.hideContentOnLockScreen) {
                update { s -> s.copy(hideContentOnLockScreen = it) }
            }
        }

        SectionCard(title = "Apps y categorías activas") {
            SettingToggle("Spotify", settings.allowSpotify) { update { s -> s.copy(allowSpotify = it) } }
            SettingToggle("YouTube y YouTube Music", settings.allowYouTube) { update { s -> s.copy(allowYouTube = it) } }
            SettingToggle("Google Maps, Waze, Uber y DiDi", settings.allowNavigation) { update { s -> s.copy(allowNavigation = it) } }
            SettingToggle("Marcadores deportivos en vivo", settings.allowSports) { update { s -> s.copy(allowSports = it) } }
            SettingToggle("Alertas del sistema, pagos y audífonos", settings.allowSystemAlerts) { update { s -> s.copy(allowSystemAlerts = it) } }
            SettingToggle("WhatsApp", settings.allowWhatsApp) { update { s -> s.copy(allowWhatsApp = it) } }
            SettingToggle("Instagram", settings.allowInstagram) { update { s -> s.copy(allowInstagram = it) } }
            SettingToggle("Llamadas", settings.allowCalls) { update { s -> s.copy(allowCalls = it) } }
            SettingToggle("Otras apps (sin sistema)", settings.allowOtherApps) { update { s -> s.copy(allowOtherApps = it) } }
        }

        SectionCard(title = "Probar ahora en tu Nothing Phone (3)") {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = {
                        val art = createSampleCoverBitmap("#1DB954", "#0B2E19", "♪")
                        IslandNotificationListener.updateState {
                            it.copy(
                                activeType = IslandActivityType.SPOTIFY,
                                packageName = "com.spotify.music",
                                appLabel = "Spotify",
                                title = "Midnight Pulse",
                                subtitle = "Nothing Sound",
                                coverArt = art,
                                isPlaying = true,
                                mediaPositionMs = 42_000L,
                                mediaDurationMs = 198_000L,
                                mediaUpdateRealtimeMs = SystemClock.elapsedRealtime(),
                                secondary = if (settings.allowSplitIsland) SecondaryActivity(
                                    type = IslandActivityType.TIMER,
                                    appLabel = "Timer",
                                    title = "Temporizador",
                                    timerRemainingSec = 175
                                ) else null,
                                isSwipedHidden = false,
                                isExpanded = true,
                                eventSeq = it.eventSeq + 1L
                            )
                        }
                    },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF132D1E))
                ) { Text("Spotify + Timer", fontSize = 11.sp) }

                Button(
                    onClick = {
                        val art = createSampleCoverBitmap("#FF0033", "#2A0810", "▶", isWide = true)
                        IslandNotificationListener.updateState {
                            it.copy(
                                activeType = IslandActivityType.YOUTUBE,
                                packageName = "com.google.android.youtube",
                                appLabel = "YouTube",
                                title = "Nothing Phone (3) Review",
                                subtitle = "Canal Tech",
                                coverArt = art,
                                isPlaying = true,
                                mediaPositionMs = 85_000L,
                                mediaDurationMs = 540_000L,
                                mediaUpdateRealtimeMs = SystemClock.elapsedRealtime(),
                                isSwipedHidden = false,
                                isExpanded = true,
                                eventSeq = it.eventSeq + 1L
                            )
                        }
                    },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF3A1219))
                ) { Text("YouTube", fontSize = 11.sp) }
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = {
                        IslandNotificationListener.updateState {
                            it.copy(
                                activeType = IslandActivityType.NAVIGATION,
                                packageName = "com.google.android.apps.maps",
                                appLabel = "Google Maps",
                                title = "Gira a la derecha en Reforma",
                                subtitle = "Av. Paseo de la Reforma",
                                navDirection = NavTurnDirection.RIGHT,
                                navDistance = "250 m",
                                navEta = "12 min",
                                isSwipedHidden = false,
                                isExpanded = true,
                                eventSeq = it.eventSeq + 1L
                            )
                        }
                    },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0E253A))
                ) { Text("Google Maps", fontSize = 11.sp) }

                Button(
                    onClick = {
                        IslandNotificationListener.updateState {
                            it.copy(
                                activeType = IslandActivityType.NAVIGATION,
                                packageName = "com.waze",
                                appLabel = "Waze",
                                title = "Gira a la izquierda · Tráfico",
                                subtitle = "Periférico Sur",
                                navDirection = NavTurnDirection.LEFT,
                                navDistance = "400 m",
                                navEta = "18 min",
                                isSwipedHidden = false,
                                isExpanded = true,
                                eventSeq = it.eventSeq + 1L
                            )
                        }
                    },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF102A36))
                ) { Text("Waze GPS", fontSize = 11.sp) }
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = {
                        IslandNotificationListener.updateState {
                            it.copy(
                                activeType = IslandActivityType.SPORTS,
                                appLabel = "Marcador",
                                title = "Real Madrid vs Barça",
                                scoreHome = "2",
                                scoreAway = "1",
                                scoreDetail = "78' · En vivo",
                                isSwipedHidden = false,
                                isExpanded = true,
                                eventSeq = it.eventSeq + 1L
                            )
                        }
                    },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2B2210))
                ) { Text("Deportes", fontSize = 11.sp) }

                Button(
                    onClick = {
                        IslandNotificationListener.pushSystemAlert(
                            badge = "NFC",
                            title = "Pago aprobado",
                            subtitle = "Terminal NFC · $149.00",
                            type = IslandActivityType.PAYMENT
                        )
                    },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF162338))
                ) { Text("Pago NFC", fontSize = 11.sp) }

                Button(
                    onClick = {
                        IslandNotificationListener.updateState {
                            it.copy(
                                activeType = IslandActivityType.CALL,
                                appLabel = "Llamada",
                                title = "Sofía",
                                callStartRealtimeMs = SystemClock.elapsedRealtime() - 14_000L,
                                isSwipedHidden = false,
                                isExpanded = true,
                                eventSeq = it.eventSeq + 1L
                            )
                        }
                    },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1F1F26))
                ) { Text("Llamada", fontSize = 11.sp) }
            }

            HorizontalDivider(color = NothingColors.BorderHairline, modifier = Modifier.padding(vertical = 2.dp))

            OutlinedButton(
                onClick = { IslandNotificationListener.resetSettings(context) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Restablecer ajustes por defecto", color = NothingColors.MutedGray)
            }
        }
    }
}

@Composable
private fun SectionCard(title: String, content: @Composable () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(NothingColors.SurfaceDark)
            .border(1.dp, NothingColors.BorderHairline, RoundedCornerShape(16.dp))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(title, color = NothingColors.OffWhite, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
        content()
    }
}

@Composable
private fun SettingSlider(
    label: String,
    valueText: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    onChange: (Float) -> Unit
) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(label, color = NothingColors.OffWhite, fontSize = 13.sp)
            Text(valueText, color = NothingColors.MutedGray, fontSize = 12.sp)
        }
        Slider(
            value = value,
            onValueChange = onChange,
            valueRange = range,
            colors = SliderDefaults.colors(
                thumbColor = NothingColors.NothingRed,
                activeTrackColor = NothingColors.NothingRed
            )
        )
    }
}

@Composable
private fun SettingToggle(label: String, checked: Boolean, onToggle: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, color = NothingColors.OffWhite, fontSize = 13.sp, modifier = Modifier.weight(1f))
        Switch(
            checked = checked,
            onCheckedChange = onToggle,
            colors = SwitchDefaults.colors(checkedTrackColor = NothingColors.NothingRed)
        )
    }
}

private fun createSampleCoverBitmap(
    startHex: String,
    endHex: String,
    label: String,
    isWide: Boolean = false
): Bitmap {
    val width = if (isWide) 128 else 96
    val height = if (isWide) 84 else 96
    val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)
    val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        shader = LinearGradient(
            0f, 0f, width.toFloat(), height.toFloat(),
            AndroidColor.parseColor(startHex),
            AndroidColor.parseColor(endHex),
            Shader.TileMode.CLAMP
        )
    }
    canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), bgPaint)
    val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = AndroidColor.WHITE
        textAlign = Paint.Align.CENTER
        textSize = 38f
        isFakeBoldText = true
    }
    val y = (height / 2f) - ((textPaint.descent() + textPaint.ascent()) / 2f)
    canvas.drawText(label, width / 2f, y, textPaint)
    return bitmap
}
