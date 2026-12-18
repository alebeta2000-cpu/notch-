package com.nothing.phone3.glyph

import android.content.Intent
import android.net.Uri
import android.os.Bundle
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.nothing.phone3.glyph.model.IslandActivityType
import com.nothing.phone3.glyph.service.IslandNotificationListener
import com.nothing.phone3.glyph.service.NothingIslandOverlayService
import com.nothing.phone3.glyph.ui.theme.NothingColors
import com.nothing.phone3.glyph.ui.theme.NothingPhone3Theme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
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
    var maxCompactWidth by remember { mutableFloatStateOf(148f) }
    var allowAllApps by remember { mutableStateOf(true) }
    var hideOnLockScreen by remember { mutableStateOf(true) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(NothingColors.PureBlack)
            .padding(horizontal = 20.dp, vertical = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Nothing Notch",
            style = MaterialTheme.typography.headlineMedium,
            color = NothingColors.OffWhite
        )
        Text(
            text = "Notch estilo iPhone para Nothing Phone (3) · Sin Glyph · 100% offline",
            style = MaterialTheme.typography.bodyMedium,
            color = NothingColors.MutedGray
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(NothingColors.SurfaceDark)
                .border(1.dp, NothingColors.BorderHairline, RoundedCornerShape(16.dp))
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Button(
                onClick = {
                    if (!Settings.canDrawOverlays(context)) {
                        val intent = Intent(
                            Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                            Uri.parse("package:${context.packageName}")
                        )
                        context.startActivity(intent)
                    } else {
                        context.startForegroundService(
                            Intent(context, NothingIslandOverlayService::class.java)
                        )
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = NothingColors.NothingRed)
            ) {
                Text(
                    if (Settings.canDrawOverlays(context)) "Iniciar Nothing Notch"
                    else "Conceder permiso de superposición"
                )
            }

            Button(
                onClick = {
                    context.startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS))
                },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1F1F26))
            ) {
                Text("Permitir WhatsApp, Instagram y Llamadas")
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(NothingColors.SurfaceDark)
                .border(1.dp, NothingColors.BorderHairline, RoundedCornerShape(16.dp))
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Ancho máximo sin tapar hora ni batería: ${maxCompactWidth.toInt()} dp",
                color = NothingColors.OffWhite,
                style = MaterialTheme.typography.bodyMedium
            )
            Slider(
                value = maxCompactWidth,
                onValueChange = { next ->
                    maxCompactWidth = next
                    IslandNotificationListener.updateState {
                        it.copy(maxCompactWidthDp = next.toInt())
                    }
                },
                valueRange = 104f..172f,
                colors = SliderDefaults.colors(
                    thumbColor = NothingColors.NothingRed,
                    activeTrackColor = NothingColors.NothingRed
                )
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Todas las apps (WhatsApp, IG, etc.)", color = NothingColors.OffWhite)
                Switch(
                    checked = allowAllApps,
                    onCheckedChange = { next ->
                        allowAllApps = next
                        IslandNotificationListener.updateState { it.copy(allowAllApps = next) }
                    },
                    colors = SwitchDefaults.colors(checkedTrackColor = NothingColors.NothingRed)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Ocultar contenido al bloquear pantalla", color = NothingColors.OffWhite)
                Switch(
                    checked = hideOnLockScreen,
                    onCheckedChange = { next ->
                        hideOnLockScreen = next
                        IslandNotificationListener.updateState {
                            it.copy(hideContentOnLockScreen = next)
                        }
                    },
                    colors = SwitchDefaults.colors(checkedTrackColor = NothingColors.NothingRed)
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = {
                    IslandNotificationListener.updateState {
                        it.copy(
                            activeType = IslandActivityType.SPOTIFY,
                            appLabel = "Spotify",
                            title = "Midnight Pulse",
                            subtitle = "Nothing Sound · Spotify",
                            isPlaying = true,
                            isExpanded = true
                        )
                    }
                },
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1F1F26))
            ) {
                Text("Spotify")
            }
            Button(
                onClick = {
                    IslandNotificationListener.updateState {
                        it.copy(
                            activeType = IslandActivityType.WHATSAPP,
                            appLabel = "WhatsApp",
                            title = "WhatsApp · Álex",
                            subtitle = "¿Nos vemos a las 6?",
                            isExpanded = true
                        )
                    }
                },
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1F1F26))
            ) {
                Text("WhatsApp")
            }
            Button(
                onClick = {
                    IslandNotificationListener.updateState {
                        it.copy(
                            activeType = IslandActivityType.INSTAGRAM,
                            appLabel = "Instagram",
                            title = "Instagram · @design",
                            subtitle = "Te envió un reel",
                            isExpanded = true
                        )
                    }
                },
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1F1F26))
            ) {
                Text("IG")
            }
        }
    }
}
