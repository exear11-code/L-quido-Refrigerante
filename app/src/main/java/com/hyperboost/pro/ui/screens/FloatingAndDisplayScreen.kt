package com.hyperboost.pro.ui.screens

import android.provider.Settings
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.PictureInPictureAlt
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.hyperboost.pro.data.PreferencesManager
import com.hyperboost.pro.model.DisplayViewMode
import com.hyperboost.pro.service.FloatingGaugeOverlayService
import com.hyperboost.pro.ui.theme.HyperCard
import com.hyperboost.pro.ui.theme.HyperCyan
import com.hyperboost.pro.util.HyperOsHelper

@Composable
fun FloatingAndDisplayScreen(prefs: PreferencesManager) {
    val context = LocalContext.current
    var activeDisplayMode by remember { mutableStateOf(prefs.getDisplayViewMode()) }
    var search by remember { mutableStateOf("") }
    val allApps = remember { HyperOsHelper.getLaunchableApps(context) }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        contentPadding = PaddingValues(vertical = 16.dp)
    ) {
        item {
            Text("Modo de Vista de Pantalla", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(4.dp))
            Text("Saturado, Descanso (anti-luz azul), Vívido, Nocturno y Normal", style = MaterialTheme.typography.bodySmall, color = Color.LightGray)
        }

        items(DisplayViewMode.entries) { mode ->
            val selected = mode == activeDisplayMode
            Card(
                onClick = {
                    activeDisplayMode = mode
                    prefs.setDisplayViewMode(mode)
                    if (Settings.canDrawOverlays(context)) {
                        FloatingGaugeOverlayService.setDisplayFilter(context, mode)
                    } else {
                        HyperOsHelper.openOverlayPermission(context)
                    }
                },
                colors = CardDefaults.cardColors(containerColor = if (selected) HyperCyan.copy(alpha = 0.18f) else HyperCard),
                border = BorderStroke(1.dp, if (selected) HyperCyan else Color.DarkGray)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Visibility, contentDescription = null, tint = if (selected) HyperCyan else Color.White)
                    Spacer(Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(mode.title, fontWeight = FontWeight.Bold)
                        Text(mode.description, style = MaterialTheme.typography.bodySmall, color = Color.LightGray)
                    }
                }
            }
        }

        item {
            OutlinedButton(onClick = { HyperOsHelper.openDisplaySettings(context) }) {
                Icon(Icons.Default.OpenInNew, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text("Abrir Esquema de Color Nativo HyperOS")
            }
        }

        item {
            Spacer(Modifier.height(10.dp))
            Text("Abrir Apps en Pantalla Flotante", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(6.dp))
            OutlinedTextField(
                value = search,
                onValueChange = { search = it },
                label = { Text("Buscar aplicación...") },
                modifier = Modifier.fillMaxWidth()
            )
        }

        val filteredApps = allApps.filter { it.appName.contains(search, ignoreCase = true) }
        items(filteredApps, key = { it.packageName }) { app ->
            Card(
                onClick = { HyperOsHelper.launchInFloatingWindow(context, app.packageName) },
                colors = CardDefaults.cardColors(containerColor = HyperCard)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.PictureInPictureAlt, contentDescription = null, tint = HyperCyan)
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(app.appName, fontWeight = FontWeight.SemiBold)
                        Text(app.packageName, style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                    }
                    Text("Flotante", color = HyperCyan, style = MaterialTheme.typography.labelMedium)
                }
            }
        }
    }
}
