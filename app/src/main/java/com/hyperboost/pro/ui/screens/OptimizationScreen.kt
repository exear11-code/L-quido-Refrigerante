package com.hyperboost.pro.ui.screens

import android.provider.Settings
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.hyperboost.pro.data.PreferencesManager
import com.hyperboost.pro.model.SystemMode
import com.hyperboost.pro.service.FloatingGaugeOverlayService
import com.hyperboost.pro.ui.theme.HyperCard
import com.hyperboost.pro.ui.theme.HyperCyan
import com.hyperboost.pro.ui.theme.HyperGreen
import com.hyperboost.pro.util.HyperOsHelper

@Composable
fun OptimizationScreen(prefs: PreferencesManager) {
    val context = LocalContext.current
    val deviceInfo = remember { HyperOsHelper.getDeviceInfo() }
    var activeMode by remember { mutableStateOf(prefs.getActiveMode()) }
    var statusMessage by remember { mutableStateOf("Listo para optimizar Poco F7 Ultra") }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(vertical = 16.dp)
    ) {
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = HyperCard),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, HyperCyan.copy(alpha = 0.4f))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Memory, contentDescription = null, tint = HyperCyan)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            deviceInfo.model,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "Sistema: ${deviceInfo.hyperOsVersion} (${deviceInfo.androidVersion})",
                        style = MaterialTheme.typography.bodyMedium,
                        color = HyperGreen
                    )
                    Text(
                        if (deviceInfo.isHyperOs4OrNewer)
                            "Motor adaptado para HyperOS 4+"
                        else
                            "Compatible con HyperOS 3 y preparado para actualización a HyperOS 4",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.LightGray
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(statusMessage, style = MaterialTheme.typography.labelMedium, color = HyperCyan)

                    if (!Settings.System.canWrite(context)) {
                        Spacer(Modifier.height(8.dp))
                        OutlinedButton(
                            onClick = { HyperOsHelper.openWriteSettingsPermission(context) }
                        ) {
                            Text("Conceder permiso de Brillo / Sistema")
                        }
                    }
                }
            }
        }

        item {
            Text(
                "Modos de Optimización del Sistema",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
        }

        items(SystemMode.entries) { mode ->
            val selected = mode == activeMode
            Card(
                onClick = {
                    activeMode = mode
                    prefs.setActiveMode(mode)
                    statusMessage = HyperOsHelper.applySystemMode(context, mode)
                    if (mode == SystemMode.ULTRA_GAME && Settings.canDrawOverlays(context)) {
                        FloatingGaugeOverlayService.showGauges(context, showFps = true, showTemp = true, maxFps = 144)
                    }
                },
                colors = CardDefaults.cardColors(
                    containerColor = if (selected) HyperCyan.copy(alpha = 0.16f) else HyperCard
                ),
                border = BorderStroke(1.dp, if (selected) HyperCyan else Color.DarkGray),
                shape = RoundedCornerShape(14.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = when (mode) {
                            SystemMode.WORK -> Icons.Default.Work
                            SystemMode.FOCUS -> Icons.Default.DoNotDisturbOn
                            SystemMode.GAME -> Icons.Default.SportsEsports
                            SystemMode.ULTRA_GAME -> Icons.Default.RocketLaunch
                            SystemMode.POWER_SAVER -> Icons.Default.BatterySaver
                            SystemMode.HIBERNATION -> Icons.Default.Bedtime
                            SystemMode.SHUTDOWN_PREP -> Icons.Default.PowerSettingsNew
                            SystemMode.NORMAL -> Icons.Default.Tune
                        },
                        contentDescription = null,
                        tint = if (selected) HyperCyan else Color.White
                    )
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(mode.title, fontWeight = FontWeight.Bold)
                        Text(mode.subtitle, style = MaterialTheme.typography.bodySmall, color = Color.LightGray)
                        Text("Refresco objetivo: ${mode.refreshRateHint}", style = MaterialTheme.typography.labelSmall, color = HyperGreen)
                    }
                    if (selected) {
                        Icon(Icons.Default.CheckCircle, contentDescription = null, tint = HyperCyan)
                    }
                }
            }
        }
    }
}
