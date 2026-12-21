package com.nothing.phone3.glyph

import android.Manifest
import android.app.NotificationManager
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color as AndroidColor
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Shader
import android.net.Uri
import android.os.Bundle
import android.os.PowerManager
import android.os.SystemClock
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessibilityNew
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.Bluetooth
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DoNotDisturbOn
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.nothing.phone3.glyph.model.IslandActivityType
import com.nothing.phone3.glyph.model.IslandSettings
import com.nothing.phone3.glyph.model.IslandState
import com.nothing.phone3.glyph.model.NavTurnDirection
import com.nothing.phone3.glyph.model.SecondaryActivity
import com.nothing.phone3.glyph.service.IslandAccessibilityService
import com.nothing.phone3.glyph.service.IslandNotificationListener
import com.nothing.phone3.glyph.service.NothingIslandOverlayService
import com.nothing.phone3.glyph.ui.theme.NothingColors
import com.nothing.phone3.glyph.ui.theme.NothingPhone3Theme
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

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

    var selectedTab by remember { mutableIntStateOf(0) }
    var canDrawOverlay by remember { mutableStateOf(Settings.canDrawOverlays(context)) }
    var notifListenerEnabled by remember {
        mutableStateOf(IslandNotificationListener.isNotificationListenerEnabled(context))
    }
    var a11yEnabled by remember {
        mutableStateOf(IslandAccessibilityService.isEnabled(context))
    }
    var phoneStateGranted by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.READ_PHONE_STATE) == PackageManager.PERMISSION_GRANTED
        )
    }
    val phonePermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        phoneStateGranted = granted
    }
    var batteryUnrestricted by remember {
        mutableStateOf(
            try {
                context.getSystemService(PowerManager::class.java).isIgnoringBatteryOptimizations(context.packageName)
            } catch (_: Exception) {
                false
            }
        )
    }
    var dndAccessGranted by remember {
        mutableStateOf(
            try {
                context.getSystemService(NotificationManager::class.java).isNotificationPolicyAccessGranted
            } catch (_: Exception) {
                false
            }
        )
    }
    var serviceRunning by remember { mutableStateOf(NothingIslandOverlayService.isRunning) }
    var copiedAdb by remember { mutableStateOf(false) }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                canDrawOverlay = Settings.canDrawOverlays(context)
                notifListenerEnabled = IslandNotificationListener.isNotificationListenerEnabled(context)
                a11yEnabled = IslandAccessibilityService.isEnabled(context)
                phoneStateGranted = ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.READ_PHONE_STATE
                ) == PackageManager.PERMISSION_GRANTED
                serviceRunning = NothingIslandOverlayService.isRunning
                batteryUnrestricted = try {
                    context.getSystemService(PowerManager::class.java).isIgnoringBatteryOptimizations(context.packageName)
                } catch (_: Exception) {
                    false
                }
                dndAccessGranted = try {
                    context.getSystemService(NotificationManager::class.java).isNotificationPolicyAccessGranted
                } catch (_: Exception) {
                    false
                }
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
            .padding(horizontal = 16.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Cabecera minimalista Nothing OS
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                NothingNotchBrandMark()
                Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                    Text(
                        text = "Nothing Notch",
                        color = NothingColors.OffWhite,
                        fontSize = 21.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = (-0.5).sp
                    )
                    Text(
                        text = "v1.6.0 · OFFLINE · NOTHING OS",
                        color = NothingColors.MutedGray,
                        fontSize = 10.sp,
                        fontFamily = FontFamily.Monospace,
                        letterSpacing = 0.7.sp
                    )
                }
            }

            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(if (serviceRunning) Color(0xFF0D2818) else Color(0xFF1C1C21))
                    .border(
                        1.dp,
                        if (serviceRunning) Color(0xFF22C55E).copy(alpha = 0.45f) else NothingColors.BorderHairline,
                        CircleShape
                    )
                    .padding(horizontal = 10.dp, vertical = 5.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(if (serviceRunning) Color(0xFF22C55E) else NothingColors.NothingRed)
                    )
                    Text(
                        text = if (serviceRunning) "ACTIVA" else "LISTA",
                        color = if (serviceRunning) Color(0xFF86EFAC) else NothingColors.MutedGray,
                        fontSize = 10.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

        // Selector segmentado de 4 pestañas limpias
        SegmentedTabs(
            tabs = listOf("Inicio", "Barra", "Ajustes", "Apps"),
            selectedIndex = selectedTab,
            onSelect = { selectedTab = it }
        )

        AnimatedContent(
            targetState = selectedTab,
            transitionSpec = { fadeIn(tween(140)).togetherWith(fadeOut(tween(80))) },
            modifier = Modifier.weight(1f),
            label = "mainTab"
        ) { tab ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                when (tab) {
                    0 -> HomeTab(
                        canDrawOverlay = canDrawOverlay,
                        notifListenerEnabled = notifListenerEnabled,
                        a11yEnabled = a11yEnabled,
                        phoneStateGranted = phoneStateGranted,
                        serviceRunning = serviceRunning,
                        settings = settings,
                        onToggleService = {
                            if (!Settings.canDrawOverlays(context)) {
                                context.startActivity(
                                    Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:${context.packageName}"))
                                )
                            } else if (serviceRunning) {
                                // Animación de apagado: se retrae suavemente dentro de la cámara frontal
                                val stopIntent = Intent(context, NothingIslandOverlayService::class.java).apply {
                                    action = NothingIslandOverlayService.ACTION_SHUTDOWN_ANIM
                                }
                                context.startService(stopIntent)
                                serviceRunning = false
                            } else {
                                context.startForegroundService(Intent(context, NothingIslandOverlayService::class.java))
                                serviceRunning = true
                            }
                        },
                        onOpenOverlaySettings = {
                            context.startActivity(
                                Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:${context.packageName}"))
                            )
                        },
                        onOpenNotificationSettings = {
                            context.startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS))
                        },
                        onOpenAccessibilitySettings = {
                            try {
                                context.startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
                            } catch (_: Exception) {
                                context.startActivity(Intent(Settings.ACTION_SETTINGS))
                            }
                        },
                        onRequestPhonePermission = {
                            phonePermissionLauncher.launch(Manifest.permission.READ_PHONE_STATE)
                        },
                        onGoToBarTab = { selectedTab = 1 },
                        onUpdate = update
                    )

                    1 -> DefaultBarTab(
                        state = state,
                        settings = settings,
                        canDrawOverlay = canDrawOverlay,
                        notifListenerEnabled = notifListenerEnabled,
                        a11yEnabled = a11yEnabled,
                        phoneStateGranted = phoneStateGranted,
                        batteryUnrestricted = batteryUnrestricted,
                        dndAccessGranted = dndAccessGranted,
                        copiedAdb = copiedAdb,
                        onUpdate = update,
                        onOpenOverlaySettings = {
                            context.startActivity(
                                Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:${context.packageName}"))
                            )
                        },
                        onOpenNotificationSettings = {
                            context.startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS))
                        },
                        onOpenAccessibilitySettings = {
                            try {
                                context.startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
                            } catch (_: Exception) {
                                context.startActivity(Intent(Settings.ACTION_SETTINGS))
                            }
                        },
                        onRequestPhonePermission = {
                            phonePermissionLauncher.launch(Manifest.permission.READ_PHONE_STATE)
                        },
                        onOpenBatterySettings = {
                            try {
                                context.startActivity(Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS))
                            } catch (_: Exception) {
                                context.startActivity(Intent(Settings.ACTION_SETTINGS))
                            }
                        },
                        onOpenDndSettings = {
                            try {
                                context.startActivity(Intent(Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS))
                            } catch (_: Exception) {
                                context.startActivity(Intent(Settings.ACTION_SETTINGS))
                            }
                        },
                        onOpenDisplaySettings = {
                            try {
                                context.startActivity(Intent(Settings.ACTION_DISPLAY_SETTINGS))
                            } catch (_: Exception) {
                                context.startActivity(Intent(Settings.ACTION_SETTINGS))
                            }
                        },
                        onCopyAdb = {
                            val adbCmd = "adb shell settings put secure icon_blacklist wifi,mobile,volte,alarm_clock,bluetooth,volume,clock,battery"
                            clipboard.setText(AnnotatedString(adbCmd))
                            copiedAdb = true
                        }
                    )

                    2 -> SettingsTab(
                        settings = settings,
                        onUpdate = update,
                        onReset = {
                            IslandNotificationListener.resetSettings(context)
                            copiedAdb = false
                        }
                    )

                    else -> AppsTab(settings = settings, onUpdate = update)
                }
                Spacer(modifier = Modifier.height(10.dp))
            }
        }
    }
}

@Composable
private fun NothingNotchBrandMark() {
    Box(
        modifier = Modifier
            .size(width = 48.dp, height = 28.dp)
            .clip(CircleShape)
            .background(Color(0xFF0A0A0D))
            .border(1.dp, NothingColors.BorderHairline, CircleShape)
            .padding(horizontal = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Box(Modifier.size(7.dp).clip(CircleShape).background(NothingColors.NothingRed))
            Box(Modifier.size(10.dp).clip(CircleShape).background(Color(0xFF1E1E24)).border(1.dp, Color(0xFF32323B), CircleShape))
            Row(horizontalArrangement = Arrangement.spacedBy(1.5.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.width(2.dp).height(5.dp).clip(CircleShape).background(NothingColors.OffWhite))
                Box(Modifier.width(2.dp).height(9.dp).clip(CircleShape).background(NothingColors.OffWhite))
                Box(Modifier.width(2.dp).height(6.dp).clip(CircleShape).background(NothingColors.OffWhite))
            }
        }
    }
}

@Composable
private fun SegmentedTabs(tabs: List<String>, selectedIndex: Int, onSelect: (Int) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(NothingColors.SurfaceDark)
            .border(1.dp, NothingColors.BorderHairline, RoundedCornerShape(14.dp))
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        tabs.forEachIndexed { index, title ->
            val selected = index == selectedIndex
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (selected) Color(0xFF232329) else Color.Transparent)
                    .clickable { onSelect(index) }
                    .padding(vertical = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = title,
                    color = if (selected) NothingColors.OffWhite else NothingColors.MutedGray,
                    fontSize = 12.sp,
                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium
                )
            }
        }
    }
}

@Composable
private fun HomeTab(
    canDrawOverlay: Boolean,
    notifListenerEnabled: Boolean,
    a11yEnabled: Boolean,
    phoneStateGranted: Boolean,
    serviceRunning: Boolean,
    settings: IslandSettings,
    onToggleService: () -> Unit,
    onOpenOverlaySettings: () -> Unit,
    onOpenNotificationSettings: () -> Unit,
    onOpenAccessibilitySettings: () -> Unit,
    onRequestPhonePermission: () -> Unit,
    onGoToBarTab: () -> Unit,
    onUpdate: ((IslandSettings) -> IslandSettings) -> Unit
) {
    val homeCtx = LocalContext.current
    val homeInstalledAIs = remember { IslandNotificationListener.getInstalledAIKeys(homeCtx) }
    val aiDisplayNames = remember {
        mapOf(
            "gemini" to "Gemini",
            "chatgpt" to "ChatGPT",
            "claude" to "Claude",
            "perplexity" to "Perplexity",
            "copilot" to "Copilot",
            "deepseek" to "DeepSeek",
            "grok" to "Grok",
            "meta" to "Meta AI"
        )
    }

    SectionCard(title = "Isla dinámica") {
        Text(
            text = when {
                !canDrawOverlay -> "Concede el permiso de superposición para mostrar la isla sobre tus apps."
                !notifListenerEnabled -> "Activa el acceso a notificaciones para convertirla en tu barra principal."
                !a11yEnabled -> "Activa Accesibilidad para que la isla NO desaparezca en Ajustes, cubra la cámara, detecte IA/TikTok y cuelgue llamadas WA."
                serviceRunning -> "Activa · Cubre la cámara frontal, IA en vivo, barra limpia (hora + Wi-Fi) y animación fluida."
                else -> "Todo listo. Presiona iniciar para ver cómo se despliega Nothing Notch desde tu cámara."
            },
            color = NothingColors.MutedGray,
            fontSize = 12.sp,
            lineHeight = 17.sp
        )

        Button(
            onClick = onToggleService,
            modifier = Modifier.fillMaxWidth().height(48.dp),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = if (serviceRunning) Color(0xFF25252D) else NothingColors.NothingRed,
                contentColor = Color.White
            )
        ) {
            Text(
                text = when {
                    !canDrawOverlay -> "Conceder superposición"
                    serviceRunning -> "Detener Nothing Notch"
                    else -> "Iniciar Nothing Notch"
                },
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold
            )
        }

        OutlinedButton(
            onClick = onGoToBarTab,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text("Configurar como barra predeterminada →", color = NothingColors.OffWhite, fontSize = 12.sp)
        }
    }

    SectionCard(title = "IA rápida en la isla") {
        val detectedLabel = if (homeInstalledAIs.isNotEmpty()) {
            "Detectadas: " + homeInstalledAIs.mapNotNull { aiDisplayNames[it] }.joinToString(", ")
        } else {
            "Ninguna detectada aún. Revisa que Gemini, ChatGPT o Claude estén instaladas."
        }
        Text(
            text = detectedLabel,
            color = if (homeInstalledAIs.isNotEmpty()) Color(0xFF86EFAC) else Color(0xFFFBBF24),
            fontSize = 11.sp
        )
        ActionSelectorRow(
            title = "Asistente al tocar el icono de IA",
            options = listOf(
                "auto" to "Auto",
                "gemini" to "Gemini",
                "chatgpt" to "ChatGPT",
                "claude" to "Claude"
            ),
            selected = settings.preferredAI,
            onSelect = { onUpdate { s -> s.copy(preferredAI = it) } }
        )
        OutlinedButton(
            onClick = { IslandNotificationListener.launchPreferredAI(homeCtx) },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(10.dp)
        ) {
            Text(
                text = "Abrir ${aiDisplayNames[settings.preferredAI] ?: "IA automática"}",
                color = NothingColors.OffWhite,
                fontSize = 12.sp
            )
        }
    }

    SectionCard(title = "Permisos esenciales") {
        PermissionRow(Icons.Default.AccessibilityNew, "Accesibilidad (toque + TikTok + llamadas WA)", if (a11yEnabled) "Activo · Toques encima de barra" else "Recomendado · Activar en Ajustes", a11yEnabled, onOpenAccessibilitySettings)
        HorizontalDivider(color = NothingColors.BorderHairline)
        PermissionRow(Icons.Default.Notifications, "Recibir notificaciones", if (notifListenerEnabled) "Predeterminado activo" else "Pendiente", notifListenerEnabled, onOpenNotificationSettings)
        HorizontalDivider(color = NothingColors.BorderHairline)
        PermissionRow(Icons.Default.Call, "Permiso de llamadas", if (phoneStateGranted) "Activo" else "Activar para llamadas entrantes/salientes", phoneStateGranted, onRequestPhonePermission)
        HorizontalDivider(color = NothingColors.BorderHairline)
        PermissionRow(Icons.Default.Layers, "Superposición sobre apps", if (canDrawOverlay) "Activo" else "Pendiente", canDrawOverlay, onOpenOverlaySettings)
    }

    SectionCard(title = "Probar funciones nuevas") {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            QuickTestButton("IA · ChatGPT/Gemini", Color(0xFF221336), Color(0xFFA855F7), Modifier.weight(1f)) {
                IslandNotificationListener.updateState {
                    it.copy(
                        activeType = IslandActivityType.AI_ASSISTANT,
                        packageName = "com.openai.chatgpt",
                        appLabel = "Gemini · IA",
                        title = "Escuchando...",
                        subtitle = "¿En qué te ayudo hoy?",
                        aiProvider = "Gemini",
                        isSwipedHidden = false,
                        isExpanded = false,
                        eventSeq = it.eventSeq + 1L
                    )
                }
            }
            QuickTestButton("Clima · 23°", Color(0xFF2D220D), Color(0xFFFBBF24), Modifier.weight(1f)) {
                IslandNotificationListener.updateState {
                    it.copy(
                        activeType = IslandActivityType.WEATHER,
                        appLabel = "Clima",
                        title = "Ciudad de México",
                        subtitle = "Soleado · Máx 26° / Mín 13°",
                        weatherTemp = "23°",
                        weatherCondition = "Soleado · Máx 26°",
                        isSwipedHidden = false,
                        isExpanded = true,
                        eventSeq = it.eventSeq + 1L
                    )
                }
            }
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            QuickTestButton("WhatsApp + Resp.", Color(0xFF0E2B1B), Color(0xFF25D366), Modifier.weight(1f)) {
                IslandNotificationListener.updateState {
                    it.copy(
                        activeType = IslandActivityType.WHATSAPP,
                        packageName = "com.whatsapp",
                        appLabel = "WhatsApp",
                        title = "Sofía",
                        subtitle = "¿Nos vemos a las 7?",
                        isSwipedHidden = false,
                        isExpanded = true,
                        eventSeq = it.eventSeq + 1L
                    )
                }
            }
            QuickTestButton("Spotify Scrubber", Color(0xFF132D1E), Color(0xFF1DB954), Modifier.weight(1f)) {
                val art = createSampleCoverBitmap("#1DB954", "#0B2E19", "♪")
                IslandNotificationListener.updateState {
                    it.copy(
                        activeType = IslandActivityType.SPOTIFY,
                        packageName = "com.spotify.music",
                        appLabel = "Spotify",
                        title = "Midnight Pulse",
                        subtitle = "Nothing Sound · FLAC",
                        coverArt = art,
                        isPlaying = true,
                        mediaPositionMs = 58_000L,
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
            }
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            QuickTestButton("Gaming HUD", Color(0xFF0F261A), Color(0xFF22C55E), Modifier.weight(1f)) {
                IslandNotificationListener.updateState {
                    it.copy(
                        activeType = IslandActivityType.GAMING,
                        appLabel = "Monitor Gaming",
                        title = "Rendimiento en vivo",
                        isSwipedHidden = false,
                        isExpanded = true,
                        eventSeq = it.eventSeq + 1L
                    )
                }
            }
            QuickTestButton("Audífonos L/R", Color(0xFF12233B), Color(0xFF60A5FA), Modifier.weight(1f)) {
                IslandNotificationListener.updateState {
                    it.copy(
                        activeType = IslandActivityType.CONNECTIVITY,
                        appLabel = "Bluetooth",
                        title = "Audífonos conectados",
                        subtitle = "Batería individual y estuche",
                        btBatteryLeft = 92,
                        btBatteryRight = 88,
                        btBatteryCase = 64,
                        isSwipedHidden = false,
                        isExpanded = true,
                        eventSeq = it.eventSeq + 1L
                    )
                }
            }
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            QuickTestButton("Maps GPS", Color(0xFF0E253A), Color(0xFF38BDF8), Modifier.weight(1f)) {
                IslandNotificationListener.updateState {
                    it.copy(
                        activeType = IslandActivityType.NAVIGATION,
                        packageName = "com.google.android.apps.maps",
                        appLabel = "Google Maps",
                        title = "Gira a la derecha en Reforma",
                        navDirection = NavTurnDirection.RIGHT,
                        navDistance = "250 m",
                        navEta = "12 min",
                        isSwipedHidden = false,
                        isExpanded = true,
                        eventSeq = it.eventSeq + 1L
                    )
                }
            }
            QuickTestButton("Carga 67W", Color(0xFF142B1E), Color(0xFF4ADE80), Modifier.weight(1f)) {
                IslandNotificationListener.updateState {
                    it.copy(
                        activeType = IslandActivityType.SYSTEM_ALERT,
                        systemBadge = "CHARGE",
                        appLabel = "Carga rápida",
                        title = "Carga turbo · 67W",
                        subtitle = "74% · Aprox. 14 min al 100%",
                        isCharging = true,
                        chargingWatts = 67,
                        batteryLevel = 74,
                        isSwipedHidden = false,
                        isExpanded = false,
                        eventSeq = it.eventSeq + 1L
                    )
                }
                IslandNotificationListener.scheduleAutoHide()
            }
            QuickTestButton("Telegram", Color(0xFF0F2636), Color(0xFF29A9EB), Modifier.weight(1f)) {
                IslandNotificationListener.updateState {
                    it.copy(
                        activeType = IslandActivityType.TELEGRAM,
                        packageName = "org.telegram.messenger",
                        appLabel = "Telegram",
                        title = "Canal Android",
                        subtitle = "Nueva actualización lista",
                        isSwipedHidden = false,
                        isExpanded = true,
                        eventSeq = it.eventSeq + 1L
                    )
                }
            }
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            QuickTestButton("TikTok animado", Color(0xFF1A1020), Color(0xFFFE2C55), Modifier.weight(1f)) {
                IslandNotificationListener.updateState {
                    it.copy(
                        activeType = IslandActivityType.TIKTOK,
                        packageName = "com.zhiliaoapp.musically",
                        appLabel = "TikTok",
                        title = "Para ti",
                        subtitle = "Viendo videos en TikTok",
                        isSwipedHidden = false,
                        isExpanded = false,
                        eventSeq = it.eventSeq + 1L
                    )
                }
            }
            QuickTestButton("Llamada WA", Color(0xFF0E2B1B), Color(0xFF16A34A), Modifier.weight(1f)) {
                IslandNotificationListener.updateState {
                    it.copy(
                        activeType = IslandActivityType.CALL,
                        packageName = "com.whatsapp",
                        appLabel = "WhatsApp",
                        title = "Armando",
                        subtitle = "Llamada entrante",
                        callIncoming = true,
                        canAnswerCall = true,
                        callStartRealtimeMs = SystemClock.elapsedRealtime(),
                        isSwipedHidden = false,
                        isExpanded = true,
                        eventSeq = it.eventSeq + 1L
                    )
                }
            }
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            QuickTestButton("Amazon ETA", Color(0xFF281D0D), Color(0xFFFB923C), Modifier.weight(1f)) {
                IslandNotificationListener.updateState {
                    it.copy(
                        activeType = IslandActivityType.DELIVERY,
                        packageName = "com.amazon.mShop.android.shopping",
                        appLabel = "Amazon",
                        title = "Tu paquete llega hoy",
                        subtitle = "Antes de las 20:00 · En reparto",
                        deliveryEtaText = "Hoy 20:00",
                        deliveryStage = 2,
                        navEta = "Hoy 20:00",
                        isSwipedHidden = false,
                        isExpanded = true,
                        eventSeq = it.eventSeq + 1L
                    )
                }
            }
            QuickTestButton("Mercado Libre", Color(0xFF272208), Color(0xFFFACC15), Modifier.weight(1f)) {
                IslandNotificationListener.updateState {
                    it.copy(
                        activeType = IslandActivityType.DELIVERY,
                        packageName = "com.mercadolibre",
                        appLabel = "Mercado Libre",
                        title = "Envío en camino",
                        subtitle = "Llega entre 15:00 y 18:00",
                        deliveryEtaText = "15:00-18:00",
                        deliveryStage = 1,
                        navEta = "15:00-18:00",
                        isSwipedHidden = false,
                        isExpanded = true,
                        eventSeq = it.eventSeq + 1L
                    )
                }
            }
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            QuickTestButton("Ejercicio", Color(0xFF0E291A), Color(0xFF22C55E), Modifier.weight(1f)) {
                IslandNotificationListener.startWorkout("Correr")
            }
            QuickTestButton("Focus 25m", Color(0xFF281214), NothingColors.NothingRed, Modifier.weight(1f)) {
                IslandNotificationListener.startPomodoro(25)
            }
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            QuickTestButton("Audífonos 3D", Color(0xFF0E1B2A), Color(0xFF38BDF8), Modifier.weight(1f)) {
                IslandNotificationListener.updateState {
                    it.copy(
                        activeType = IslandActivityType.CONNECTIVITY,
                        appLabel = "Conexión",
                        title = "Ear (3) conectados",
                        subtitle = "Batería al 86%",
                        systemBadge = "EARBUDS",
                        btBatteryLevel = 86,
                        btBatteryLeft = 86,
                        btBatteryRight = 84,
                        btBatteryCase = 92,
                        bluetoothConnected = true,
                        isSwipedHidden = false,
                        isExpanded = true,
                        eventSeq = it.eventSeq + 1L
                    )
                }
            }
            QuickTestButton("Descarga 64%", Color(0xFF0D202A), Color(0xFF38BDF8), Modifier.weight(1f)) {
                IslandNotificationListener.updateState {
                    it.copy(
                        activeType = IslandActivityType.DOWNLOAD,
                        appLabel = "Quick Share",
                        title = "Recibiendo archivo...",
                        subtitle = "video_4k.mp4 · 64%",
                        transferProgress = 0.64f,
                        transferIndeterminate = false,
                        isSwipedHidden = false,
                        isExpanded = false,
                        eventSeq = it.eventSeq + 1L
                    )
                }
            }
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            QuickTestButton("Modo silencio", Color(0xFF2B1114), Color(0xFFEF4444), Modifier.weight(1f)) {
                IslandNotificationListener.pushSystemAlert(
                    badge = "SILENT",
                    title = "Modo silencio",
                    subtitle = "Sonidos silenciados",
                    durationMs = 3000L
                )
            }
            QuickTestButton("Atajo activo", Color(0xFF1E1430), Color(0xFFA78BFA), Modifier.weight(1f)) {
                IslandNotificationListener.updateState {
                    it.copy(
                        activeType = IslandActivityType.SHORTCUT,
                        appLabel = "Atajo",
                        title = "Ejecutando rutina...",
                        subtitle = "Modo trabajo activado",
                        transferProgress = -1f,
                        transferIndeterminate = true,
                        isSwipedHidden = false,
                        isExpanded = false,
                        eventSeq = it.eventSeq + 1L
                    )
                }
            }
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            QuickTestButton("Abrir app", Color(0xFF1A1A20), NothingColors.OffWhite, Modifier.weight(1f)) {
                IslandNotificationListener.showAppLaunchAnimation("com.spotify.music", "Spotify")
            }
            QuickTestButton("Telemetría", Color(0xFF0E2233), Color(0xFF38BDF8), Modifier.weight(1f)) {
                IslandNotificationListener.updateState {
                    it.copy(
                        activeType = IslandActivityType.TELEMETRY,
                        appLabel = "Telemetría",
                        title = "Pocket Telemetry",
                        isSwipedHidden = false,
                        isExpanded = true,
                        eventSeq = it.eventSeq + 1L
                    )
                }
            }
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            QuickTestButton("Clave offline", Color(0xFF1C1C22), Color(0xFFE4E4E7), Modifier.weight(1f)) {
                IslandNotificationListener.generateAndCopyPassword(homeCtx)
            }
        }
    }
}

@Composable
private fun DefaultBarTab(
    state: IslandState,
    settings: IslandSettings,
    canDrawOverlay: Boolean,
    notifListenerEnabled: Boolean,
    a11yEnabled: Boolean,
    phoneStateGranted: Boolean,
    batteryUnrestricted: Boolean,
    dndAccessGranted: Boolean,
    copiedAdb: Boolean,
    onUpdate: ((IslandSettings) -> IslandSettings) -> Unit,
    onOpenOverlaySettings: () -> Unit,
    onOpenNotificationSettings: () -> Unit,
    onOpenAccessibilitySettings: () -> Unit,
    onRequestPhonePermission: () -> Unit,
    onOpenBatterySettings: () -> Unit,
    onOpenDndSettings: () -> Unit,
    onOpenDisplaySettings: () -> Unit,
    onCopyAdb: () -> Unit
) {
    val clockText = remember { SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date()) }

    SectionCard(title = "Barra principal predeterminada") {
        // Vista previa de la barra predeterminada en reposo
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(Color(0xFF0A0A0D))
                .border(1.dp, NothingColors.BorderHairline, RoundedCornerShape(14.dp))
                .padding(vertical = 16.dp),
            contentAlignment = Alignment.Center
        ) {
            Row(
                modifier = Modifier
                    .width(if (settings.defaultBarShowBattery || settings.defaultBarShowBluetooth) 196.dp else 140.dp)
                    .height(30.dp)
                    .clip(CircleShape)
                    .background(Color.Black)
                    .border(1.dp, Color(0xFF2C2C34), CircleShape)
                    .padding(horizontal = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(5.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(4.5.dp).clip(CircleShape).background(NothingColors.NothingRed))
                    Text(clockText, color = NothingColors.OffWhite, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, fontFamily = FontFamily.Monospace)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(5.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Wifi, null, tint = if (state.wifiConnected) NothingColors.OffWhite else NothingColors.MutedGray, modifier = Modifier.size(12.dp))
                    if (settings.defaultBarShowBluetooth) {
                        Icon(Icons.Default.Bluetooth, null, tint = if (state.bluetoothConnected) Color(0xFF60A5FA) else NothingColors.MutedGray, modifier = Modifier.size(12.dp))
                    }
                    if (settings.defaultBarShowBattery) {
                        Text(
                            text = if (state.batteryLevel >= 0) "${state.batteryLevel}%" else "86%",
                            color = if (state.isCharging) Color(0xFF22C55E) else NothingColors.OffWhite,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }
            }
        }

        SettingToggle("Isla limpia en reposo (hora + Wi-Fi)", settings.enableDefaultNotifBar) {
            onUpdate { s -> s.copy(enableDefaultNotifBar = it) }
        }
        SettingToggle("Mostrar batería (%) en reposo", settings.defaultBarShowBattery) {
            onUpdate { s -> s.copy(defaultBarShowBattery = it) }
        }
        SettingToggle("Mostrar Bluetooth en reposo", settings.defaultBarShowBluetooth) {
            onUpdate { s -> s.copy(defaultBarShowBluetooth = it) }
        }
        Text(
            text = "Cuando no hay ninguna app activa, muestra solo la hora y el estado de Wi-Fi con estilo minimalista Nothing OS.",
            color = NothingColors.MutedGray,
            fontSize = 11.sp
        )
    }

    SectionCard(title = "Convertir en receptor predeterminado") {
        PermissionRow(Icons.Default.AccessibilityNew, "1. Accesibilidad (toque sobre barra + TikTok + WA)", if (a11yEnabled) "Activo" else "Activar en Ajustes", a11yEnabled, onOpenAccessibilitySettings)
        HorizontalDivider(color = NothingColors.BorderHairline)
        PermissionRow(Icons.Default.Notifications, "2. Recibir todas las notificaciones", if (notifListenerEnabled) "Activo" else "Activar en Ajustes", notifListenerEnabled, onOpenNotificationSettings)
        HorizontalDivider(color = NothingColors.BorderHairline)
        PermissionRow(Icons.Default.Call, "3. Permiso de llamadas", if (phoneStateGranted) "Activo" else "Activar", phoneStateGranted, onRequestPhonePermission)
        HorizontalDivider(color = NothingColors.BorderHairline)
        PermissionRow(Icons.Default.Layers, "4. Mostrar siempre encima", if (canDrawOverlay) "Activo" else "Activar en Ajustes", canDrawOverlay, onOpenOverlaySettings)
        HorizontalDivider(color = NothingColors.BorderHairline)
        PermissionRow(Icons.Default.BatteryChargingFull, "5. Sin restricción de batería", if (batteryUnrestricted) "Activo" else "Recomendado", batteryUnrestricted, onOpenBatterySettings)
        HorizontalDivider(color = NothingColors.BorderHairline)
        PermissionRow(Icons.Default.DoNotDisturbOn, "6. Control No Molestar (gestos)", if (dndAccessGranted) "Activo" else "Opcional", dndAccessGranted, onOpenDndSettings)

        Spacer(modifier = Modifier.height(2.dp))
        val barCtx = LocalContext.current
        Button(
            onClick = {
                try {
                    barCtx.startActivity(Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
                        putExtra(Settings.EXTRA_APP_PACKAGE, "com.whatsapp")
                    })
                } catch (_: Exception) {
                    onOpenNotificationSettings()
                }
            },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0E2B1B))
        ) {
            Text("Notificaciones de WhatsApp (evitar duplicados)", color = Color(0xFF86EFAC), fontSize = 11.sp)
        }
        OutlinedButton(
            onClick = {
                try {
                    barCtx.startActivity(Intent(Settings.ACTION_MANAGE_DEFAULT_APPS_SETTINGS))
                } catch (_: Exception) {
                    onOpenDisplaySettings()
                }
            },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text("Apps predeterminadas (teléfono y avisos)", color = NothingColors.OffWhite, fontSize = 11.sp)
        }
        Text(
            text = "Nota Android: no permite reemplazar el motor interno de llamadas de WhatsApp, pero activando Accesibilidad + Notificaciones + Llamadas Nothing Notch gestiona la vista principal. Además, Accesibilidad evita que desaparezca en Ajustes.",
            color = NothingColors.MutedGray,
            fontSize = 10.sp,
            lineHeight = 14.sp
        )
        Button(
            onClick = onOpenDisplaySettings,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1F1F26))
        ) {
            Text("Paso 1: Ocultar iconos en Pantalla (Nothing OS)", fontSize = 11.sp)
        }
        OutlinedButton(
            onClick = onCopyAdb,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp)
        ) {
            Icon(Icons.Default.ContentCopy, null, tint = NothingColors.OffWhite, modifier = Modifier.size(14.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(if (copiedAdb) "Comando ADB copiado" else "Paso 2: Copiar comando ADB (sin root)", color = NothingColors.OffWhite, fontSize = 11.sp)
        }
        val restoreClipboard = LocalClipboardManager.current
        OutlinedButton(
            onClick = {
                restoreClipboard.setText(AnnotatedString("adb shell settings delete secure icon_blacklist"))
            },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text("Copiar comando para restaurar barra original", color = NothingColors.MutedGray, fontSize = 11.sp)
        }
        Text(
            text = "Tip: conecta tu Phone (3) por USB con Depuración USB y ejecuta el Paso 2 en tu PC para ocultar reloj, Wi-Fi, señal y batería detrás de la isla.",
            color = NothingColors.MutedGray,
            fontSize = 10.sp,
            lineHeight = 14.sp
        )
    }

    SectionCard(title = "Portapapeles reciente (últimos 5)") {
        if (state.clipboardHistory.isEmpty()) {
            Text(
                text = "Cuando copies texto o enlaces aparecerán aquí y en la isla para pegarlos rápido.",
                color = NothingColors.MutedGray,
                fontSize = 11.sp
            )
        } else {
            state.clipboardHistory.forEach { item ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(0xFF1B1B22))
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(item, color = NothingColors.OffWhite, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                }
            }
            OutlinedButton(
                onClick = { IslandNotificationListener.clearClipboardHistory() },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text("Limpiar historial", color = NothingColors.MutedGray, fontSize = 11.sp)
            }
        }
    }
}

@Composable
private fun SettingsTab(
    settings: IslandSettings,
    onUpdate: ((IslandSettings) -> IslandSettings) -> Unit,
    onReset: () -> Unit
) {
    SectionCard(title = "Vista previa y posición libre") {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(78.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(Color(0xFF0A0A0D))
                .border(1.dp, NothingColors.BorderHairline, RoundedCornerShape(14.dp)),
            contentAlignment = Alignment.TopCenter
        ) {
            Row(
                modifier = Modifier
                    .padding(top = if (settings.touchSafeMode) 18.dp else 8.dp)
                    .width(settings.compactWidthDp.coerceIn(116, 198).dp)
                    .height(settings.compactHeightDp.coerceIn(24, 40).dp)
                    .clip(CircleShape)
                    .background(Color.Black)
                    .border(
                        1.dp,
                        if (settings.showBorder) NothingColors.NothingRed.copy(alpha = 0.55f) else Color.Transparent,
                        CircleShape
                    )
                    .padding(horizontal = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Box(Modifier.size(11.dp).clip(CircleShape).background(Color(0xFF25D366)))
                Spacer(Modifier.width(settings.cameraGapDp.coerceIn(20, 48).dp / 2))
                Text("WA", color = Color(0xFF25D366), fontSize = 9.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
            }
            Text(
                text = if (settings.touchSafeMode) "Debajo de la barra · 100% táctil" else "Centrado sobre cámara",
                color = NothingColors.MutedGray,
                fontSize = 10.sp,
                fontFamily = FontFamily.Monospace,
                modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 8.dp)
            )
        }

        SettingToggle("Bajar debajo de la barra (apagado = cubre cámara)", settings.touchSafeMode) { onUpdate { s -> s.copy(touchSafeMode = it) } }
        SettingSlider("Coordenada vertical (Y)", "${settings.verticalOffsetDp} dp", settings.verticalOffsetDp.toFloat(), -45f..30f) { onUpdate { s -> s.copy(verticalOffsetDp = it.toInt()) } }
        SettingSlider("Coordenada horizontal (X)", "${settings.horizontalOffsetDp} dp", settings.horizontalOffsetDp.toFloat(), -80f..80f) { onUpdate { s -> s.copy(horizontalOffsetDp = it.toInt()) } }
        SettingSlider("Ancho activo", "${settings.compactWidthDp} dp", settings.compactWidthDp.toFloat(), 116f..198f) { onUpdate { s -> s.copy(compactWidthDp = it.toInt()) } }
        SettingSlider("Grosor / altura", "${settings.compactHeightDp} dp", settings.compactHeightDp.toFloat(), 24f..40f) { onUpdate { s -> s.copy(compactHeightDp = it.toInt()) } }
        SettingSlider("Espacio para cámara", "${settings.cameraGapDp} dp", settings.cameraGapDp.toFloat(), 20f..48f) { onUpdate { s -> s.copy(cameraGapDp = it.toInt()) } }
        SettingSlider("Radio de esquinas", "${settings.expandedCornerDp} dp", settings.expandedCornerDp.toFloat(), 12f..28f) { onUpdate { s -> s.copy(expandedCornerDp = it.toInt()) } }
    }

    SectionCard(title = "Estética, LED y Android Pro") {
        SettingToggle("Ocultar en películas / videos (vertical u horizontal)", settings.hideInFullscreenVideo) { onUpdate { s -> s.copy(hideInFullscreenVideo = it) } }
        SettingToggle("Mostrar accesos rápidos al abrir la hora", settings.showQuickToolsInIdle) { onUpdate { s -> s.copy(showQuickToolsInIdle = it) } }
        SettingToggle("Animación gota iPhone al abrir/cerrar apps", settings.showAppLaunchAnim) { onUpdate { s -> s.copy(showAppLaunchAnim = it) } }
        SettingToggle("Borde LED de notificación (color por app)", settings.enableEdgeLed) { onUpdate { s -> s.copy(enableEdgeLed = it) } }
        SettingToggle("Modo Monochrome Focus (sin distracciones)", settings.monochromeFocus) { onUpdate { s -> s.copy(monochromeFocus = it) } }
        SettingToggle("Chips contextuales (Maps / OTP / guías / enlaces)", settings.enableContextualChips) { onUpdate { s -> s.copy(enableContextualChips = it) } }
        SettingToggle("Air Wave (sensor proximidad: pausa/silencio)", settings.enableAirWaveGesture) { onUpdate { s -> s.copy(enableAirWaveGesture = it) } }
        SettingToggle("Temas dinámicos Material You", settings.enableMaterialYou) { onUpdate { s -> s.copy(enableMaterialYou = it) } }
        SettingToggle("Animación fluida estilo iPhone", settings.bouncyAnimation) { onUpdate { s -> s.copy(bouncyAnimation = it) } }
        SettingToggle("Mostrar portadas (Spotify / YouTube / FLAC)", settings.showCoverArt) { onUpdate { s -> s.copy(showCoverArt = it) } }
        SettingToggle("Respuesta rápida escrita en chats", settings.enableQuickReply) { onUpdate { s -> s.copy(enableQuickReply = it) } }
        SettingToggle("Abrir apps en ventana flotante (Pop-up)", settings.enablePopupWindow) { onUpdate { s -> s.copy(enablePopupWindow = it) } }
        SettingToggle("Bandeja Stash y portapapeles", settings.enableClipboardShelf) { onUpdate { s -> s.copy(enableClipboardShelf = it) } }
        SettingToggle("Monitor Gaming (FPS / Temp / RAM)", settings.enableGamingHud) { onUpdate { s -> s.copy(enableGamingHud = it) } }
        SettingToggle("Multitarea dividida (2 actividades)", settings.allowSplitIsland) { onUpdate { s -> s.copy(allowSplitIsland = it) } }
        SettingToggle("Puntos de privacidad (alerta roja cámara/mic)", settings.allowPrivacyDots) { onUpdate { s -> s.copy(allowPrivacyDots = it) } }
    }

    SectionCard(title = "Gestos personalizados") {
        ActionSelectorRow(
            title = "Doble toque",
            options = listOf("torch" to "Linterna", "dnd" to "No Molestar", "wallet" to "Wallet", "expand" to "Expandir"),
            selected = settings.doubleTapAction,
            onSelect = { onUpdate { s -> s.copy(doubleTapAction = it) } }
        )
        ActionSelectorRow(
            title = "Deslizar izq.",
            options = listOf("hide" to "Ocultar", "dnd" to "No Molestar", "silent" to "Silencio"),
            selected = settings.swipeLeftAction,
            onSelect = { onUpdate { s -> s.copy(swipeLeftAction = it) } }
        )
    }

    OutlinedButton(onClick = onReset, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp)) {
        Icon(Icons.Default.RestartAlt, null, tint = NothingColors.MutedGray, modifier = Modifier.size(16.dp))
        Spacer(modifier = Modifier.width(6.dp))
        Text("Restablecer ajustes", color = NothingColors.MutedGray, fontSize = 13.sp)
    }
}

@Composable
private fun ActionSelectorRow(
    title: String,
    options: List<Pair<String, String>>,
    selected: String,
    onSelect: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(title, color = NothingColors.OffWhite, fontSize = 12.sp, fontWeight = FontWeight.Medium)
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            options.forEach { (key, label) ->
                val active = selected == key
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (active) NothingColors.NothingRed else Color(0xFF1F1F26))
                        .clickable { onSelect(key) }
                        .padding(vertical = 7.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(label, color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Medium, maxLines = 1)
                }
            }
        }
    }
}

@Composable
private fun AppsTab(settings: IslandSettings, onUpdate: ((IslandSettings) -> IslandSettings) -> Unit) {
    SectionCard(title = "Mensajes y llamadas") {
        SettingToggle("WhatsApp (respuesta rápida)", settings.allowWhatsApp) { onUpdate { s -> s.copy(allowWhatsApp = it) } }
        SettingToggle("Telegram (respuesta rápida)", settings.allowTelegram) { onUpdate { s -> s.copy(allowTelegram = it) } }
        SettingToggle("Messenger", settings.allowMessenger) { onUpdate { s -> s.copy(allowMessenger = it) } }
        SettingToggle("Instagram", settings.allowInstagram) { onUpdate { s -> s.copy(allowInstagram = it) } }
        SettingToggle("Llamadas", settings.allowCalls) { onUpdate { s -> s.copy(allowCalls = it) } }
        SettingToggle("Otras apps (sin sistema)", settings.allowOtherApps) { onUpdate { s -> s.copy(allowOtherApps = it) } }
    }

    SectionCard(title = "Gestor de Inteligencia Artificial") {
        val aiCtx = LocalContext.current
        val installedAIs = remember { IslandNotificationListener.getInstalledAIKeys(aiCtx) }
        val aiLabels = remember {
            mapOf(
                "gemini" to "Gemini",
                "chatgpt" to "ChatGPT",
                "claude" to "Claude",
                "perplexity" to "Perplexity",
                "copilot" to "Copilot",
                "deepseek" to "DeepSeek",
                "grok" to "Grok",
                "meta" to "Meta AI"
            )
        }
        Text(
            text = "Elige qué app de IA se abre al tocar el botón de IA en la isla:",
            color = NothingColors.MutedGray,
            fontSize = 11.sp
        )
        Text(
            text = if (installedAIs.isNotEmpty()) {
                "● Detectadas: " + installedAIs.mapNotNull { aiLabels[it] }.joinToString(", ")
            } else {
                "○ Ninguna detectada en este dispositivo"
            },
            color = if (installedAIs.isNotEmpty()) Color(0xFF86EFAC) else Color(0xFFFBBF24),
            fontSize = 11.sp
        )
        ActionSelectorRow(
            title = "IA predeterminada",
            options = listOf(
                "auto" to "Auto",
                "gemini" to "Gemini",
                "chatgpt" to "ChatGPT",
                "claude" to "Claude"
            ),
            selected = settings.preferredAI,
            onSelect = { onUpdate { s -> s.copy(preferredAI = it) } }
        )
        ActionSelectorRow(
            title = "Más asistentes",
            options = listOf(
                "perplexity" to "Perplexity",
                "copilot" to "Copilot",
                "deepseek" to "DeepSeek",
                "grok" to "Grok"
            ),
            selected = settings.preferredAI,
            onSelect = { onUpdate { s -> s.copy(preferredAI = it) } }
        )
        ActionSelectorRow(
            title = "Otros",
            options = listOf(
                "meta" to "Meta AI"
            ),
            selected = settings.preferredAI,
            onSelect = { onUpdate { s -> s.copy(preferredAI = it) } }
        )
        OutlinedButton(
            onClick = { IslandNotificationListener.launchPreferredAI(aiCtx) },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(10.dp)
        ) {
            Text(
                text = "Probar ${aiLabels[settings.preferredAI] ?: "IA automática"}",
                color = NothingColors.OffWhite,
                fontSize = 12.sp
            )
        }
        SettingToggle("Mostrar animación cuando usas una IA", settings.allowAI) { onUpdate { s -> s.copy(allowAI = it) } }
        SettingToggle("Clima y pronóstico", settings.allowWeather) { onUpdate { s -> s.copy(allowWeather = it) } }
    }

    SectionCard(title = "Multimedia y movilidad") {
        SettingToggle("Spotify y reproductores FLAC/podcasts", settings.allowSpotify) { onUpdate { s -> s.copy(allowSpotify = it) } }
        SettingToggle("YouTube y YouTube Music", settings.allowYouTube) { onUpdate { s -> s.copy(allowYouTube = it) } }
        SettingToggle("TikTok (animación al abrir)", settings.allowTikTok) { onUpdate { s -> s.copy(allowTikTok = it) } }
        SettingToggle("Google Maps y Waze", settings.allowNavigation) { onUpdate { s -> s.copy(allowNavigation = it) } }
        SettingToggle("Amazon, Mercado Libre, Uber, DiDi y Rappi", settings.allowDelivery) { onUpdate { s -> s.copy(allowDelivery = it) } }
        SettingToggle("Ejercicio y actividad (Strava / Fit / offline)", settings.allowWorkout) { onUpdate { s -> s.copy(allowWorkout = it) } }
        SettingToggle("Marcadores deportivos", settings.allowSports) { onUpdate { s -> s.copy(allowSports = it) } }
    }

    SectionCard(title = "Sistema y bloqueo") {
        SettingToggle("Alertas: Wi-Fi, BT, Audífonos 3D, carga, linterna", settings.allowSystemAlerts) { onUpdate { s -> s.copy(allowSystemAlerts = it) } }
        SettingToggle("Toque corto abre la app (mantener expande)", settings.shortTapOpensApp) { onUpdate { s -> s.copy(shortTapOpensApp = it) } }
        SettingToggle("Efecto gelatina al tocar la isla vacía", settings.showJellyBounceOnIdleTap) { onUpdate { s -> s.copy(showJellyBounceOnIdleTap = it) } }
        SettingToggle("Ocultar contenido en pantalla de bloqueo", settings.hideContentOnLockScreen) { onUpdate { s -> s.copy(hideContentOnLockScreen = it) } }
        ActionSelectorRow(
            title = "Recordatorio de clima local (offline)",
            options = listOf(
                "0" to "Off",
                "10" to "10m",
                "15" to "15m",
                "30" to "30m",
                "60" to "60m"
            ),
            selected = settings.weatherReminderMinutes.toString(),
            onSelect = { onUpdate { s -> s.copy(weatherReminderMinutes = it.toIntOrNull() ?: 15) } }
        )
        Text(
            text = "Recomendado: 15m o 30m para no saturar la isla. Usa la última notificación de clima recibida (100% offline, sin permiso INTERNET).",
            color = NothingColors.MutedGray,
            fontSize = 10.sp
        )
    }
}

@Composable
private fun PermissionRow(icon: ImageVector, title: String, subtitle: String, granted: Boolean, onClick: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).clickable { onClick() }.padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier.size(32.dp).clip(CircleShape).background(if (granted) Color(0xFF0E291A) else Color(0xFF28191A)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, null, tint = if (granted) Color(0xFF22C55E) else NothingColors.NothingRed, modifier = Modifier.size(16.dp))
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(title, color = NothingColors.OffWhite, fontSize = 12.sp, fontWeight = FontWeight.Medium)
            Text(subtitle, color = NothingColors.MutedGray, fontSize = 10.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        Icon(if (granted) Icons.Default.CheckCircle else Icons.Default.Warning, null, tint = if (granted) Color(0xFF22C55E) else Color(0xFFF59E0B), modifier = Modifier.size(17.dp))
        Icon(Icons.Default.ChevronRight, null, tint = NothingColors.MutedGray, modifier = Modifier.size(17.dp))
    }
}

@Composable
private fun QuickTestButton(label: String, containerColor: Color, accentDot: Color, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(containerColor)
            .border(1.dp, accentDot.copy(alpha = 0.28f), RoundedCornerShape(12.dp))
            .clickable { onClick() }
            .padding(horizontal = 8.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Box(Modifier.size(6.dp).clip(CircleShape).background(accentDot))
        Spacer(Modifier.width(5.dp))
        Text(label, color = NothingColors.OffWhite, fontSize = 10.sp, fontWeight = FontWeight.Medium, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
private fun SectionCard(title: String, content: @Composable () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(NothingColors.SurfaceDark)
            .border(1.dp, NothingColors.BorderHairline, RoundedCornerShape(18.dp))
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(title.uppercase(), color = NothingColors.MutedGray, fontSize = 10.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.SemiBold, letterSpacing = 0.8.sp)
        content()
    }
}

@Composable
private fun SettingSlider(label: String, valueText: String, value: Float, range: ClosedFloatingPointRange<Float>, onChange: (Float) -> Unit) {
    Column {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text(label, color = NothingColors.OffWhite, fontSize = 12.sp)
            Text(valueText, color = NothingColors.OffWhite, fontSize = 11.sp, fontFamily = FontFamily.Monospace)
        }
        Slider(
            value = value,
            onValueChange = onChange,
            valueRange = range,
            colors = SliderDefaults.colors(
                thumbColor = NothingColors.NothingRed,
                activeTrackColor = NothingColors.NothingRed,
                inactiveTrackColor = Color(0xFF282830)
            )
        )
    }
}

@Composable
private fun SettingToggle(label: String, checked: Boolean, onToggle: (Boolean) -> Unit) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Text(label, color = NothingColors.OffWhite, fontSize = 12.sp, modifier = Modifier.weight(1f).padding(end = 8.dp))
        Switch(
            checked = checked,
            onCheckedChange = onToggle,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = NothingColors.NothingRed,
                uncheckedThumbColor = NothingColors.MutedGray,
                uncheckedTrackColor = Color(0xFF222229)
            )
        )
    }
}

private fun createSampleCoverBitmap(startHex: String, endHex: String, label: String, isWide: Boolean = false): Bitmap {
    val width = if (isWide) 128 else 96
    val height = if (isWide) 84 else 96
    val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)
    val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        shader = LinearGradient(0f, 0f, width.toFloat(), height.toFloat(), AndroidColor.parseColor(startHex), AndroidColor.parseColor(endHex), Shader.TileMode.CLAMP)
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
