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
import com.hyperboost.pro.model.*
import com.hyperboost.pro.service.FloatingGaugeOverlayService
import com.hyperboost.pro.ui.theme.HyperCard
import com.hyperboost.pro.ui.theme.HyperCyan
import com.hyperboost.pro.ui.theme.HyperOrange
import com.hyperboost.pro.util.HyperOsHelper

@Composable
fun GameSpaceScreen(prefs: PreferencesManager) {
    val context = LocalContext.current
    var savedGames by remember { mutableStateOf(prefs.getSavedGames()) }
    var showAddDialog by remember { mutableStateOf(false) }
    var editingGame by remember { mutableStateOf<GameProfile?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text("Game Turbo & Relojes", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Text("FPS, Renderizado, Brillo y Marcadores en Overlay", style = MaterialTheme.typography.bodySmall, color = Color.LightGray)
            }
            FloatingActionButton(
                onClick = { showAddDialog = true },
                containerColor = HyperCyan,
                contentColor = Color.Black,
                modifier = Modifier.size(46.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = "Añadir Juego")
            }
        }

        if (!Settings.canDrawOverlays(context)) {
            Spacer(Modifier.height(10.dp))
            Button(
                onClick = { HyperOsHelper.openOverlayPermission(context) },
                colors = ButtonDefaults.buttonColors(containerColor = HyperOrange)
            ) {
                Text("Permitir Sobreponer en Otras Apps (Requerido para Relojes)")
            }
        }

        Spacer(Modifier.height(12.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(
                onClick = {
                    if (Settings.canDrawOverlays(context)) {
                        FloatingGaugeOverlayService.showGauges(context, showFps = true, showTemp = true, maxFps = 144)
                    } else {
                        HyperOsHelper.openOverlayPermission(context)
                    }
                }
            ) {
                Icon(Icons.Default.Speed, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text("Probar Relojes")
            }
            OutlinedButton(onClick = { FloatingGaugeOverlayService.stopAll(context) }) {
                Icon(Icons.Default.Close, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text("Cerrar Overlay")
            }
        }

        Spacer(Modifier.height(12.dp))

        if (savedGames.isEmpty()) {
            Card(
                colors = CardDefaults.cardColors(containerColor = HyperCard),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Default.SportsEsports, contentDescription = null, tint = HyperCyan, modifier = Modifier.size(40.dp))
                    Spacer(Modifier.height(8.dp))
                    Text("No hay juegos añadidos todavía", fontWeight = FontWeight.Bold)
                    Text("Pulsa + para agregar tus juegos y configurar FPS, renderizado, brillo y marcadores tipo vehículo.", style = MaterialTheme.typography.bodySmall, color = Color.LightGray)
                }
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(savedGames, key = { it.packageName }) { game ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = HyperCard),
                        border = BorderStroke(1.dp, Color.DarkGray),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(game.appName, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                                Row {
                                    IconButton(onClick = { editingGame = game }) {
                                        Icon(Icons.Default.Tune, contentDescription = "Configurar", tint = HyperCyan)
                                    }
                                    IconButton(onClick = {
                                        savedGames = savedGames.filterNot { it.packageName == game.packageName }
                                        prefs.saveGames(savedGames)
                                    }) {
                                        Icon(Icons.Default.Delete, contentDescription = "Quitar", tint = HyperOrange)
                                    }
                                }
                            }
                            Text(
                                "${game.targetFps} FPS • ${game.renderBackend.label} • Brillo ${game.brightnessPercent}% • ${game.colorProfile.label}",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.LightGray
                            )
                            Spacer(Modifier.height(8.dp))
                            Button(
                                onClick = {
                                    HyperOsHelper.applySystemMode(context, SystemMode.GAME)
                                    if (Settings.canDrawOverlays(context)) {
                                        FloatingGaugeOverlayService.setDisplayFilter(context, game.colorProfile.filterMode)
                                        if (game.showFpsGauge || game.showTempGauge) {
                                            FloatingGaugeOverlayService.showGauges(
                                                context,
                                                showFps = game.showFpsGauge,
                                                showTemp = game.showTempGauge,
                                                maxFps = game.targetFps
                                            )
                                        }
                                    }
                                    context.packageManager.getLaunchIntentForPackage(game.packageName)?.let {
                                        context.startActivity(it)
                                    }
                                },
                                modifier = Modifier.fillMaxWidth(),
                                colors = ButtonDefaults.buttonColors(containerColor = HyperCyan, contentColor = Color.Black)
                            ) {
                                Icon(Icons.Default.PlayArrow, contentDescription = null)
                                Spacer(Modifier.width(6.dp))
                                Text("Jugar con Optimización y Relojes")
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        val apps = remember { HyperOsHelper.getLaunchableApps(context) }
        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text("Añadir Juego / App") },
            text = {
                LazyColumn(modifier = Modifier.height(320.dp)) {
                    items(apps) { app ->
                        TextButton(
                            onClick = {
                                if (savedGames.none { it.packageName == app.packageName }) {
                                    savedGames = savedGames + GameProfile(app.packageName, app.appName)
                                    prefs.saveGames(savedGames)
                                }
                                showAddDialog = false
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(app.appName, modifier = Modifier.fillMaxWidth())
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showAddDialog = false }) { Text("Cerrar") }
            }
        )
    }

    editingGame?.let { game ->
        var fps by remember { mutableIntStateOf(game.targetFps) }
        var renderer by remember { mutableStateOf(game.renderBackend) }
        var brightness by remember { mutableFloatStateOf(game.brightnessPercent.toFloat()) }
        var colorProfile by remember { mutableStateOf(game.colorProfile) }
        var showFps by remember { mutableStateOf(game.showFpsGauge) }
        var showTemp by remember { mutableStateOf(game.showTempGauge) }

        AlertDialog(
            onDismissRequest = { editingGame = null },
            title = { Text("Configurar ${game.appName}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Objetivo de FPS: $fps FPS", fontWeight = FontWeight.SemiBold)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf(60, 90, 120, 144).forEach { value ->
                            FilterChip(
                                selected = fps == value,
                                onClick = { fps = value },
                                label = { Text("$value") }
                            )
                        }
                    }
                    Text("Renderizado:", fontWeight = FontWeight.SemiBold)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf(RenderBackend.VULKAN, RenderBackend.OPENGL).forEach { rb ->
                            FilterChip(
                                selected = renderer == rb,
                                onClick = { renderer = rb },
                                label = { Text(rb.name) }
                            )
                        }
                    }
                    Text("Brillo en juego: ${brightness.toInt()}%")
                    Slider(value = brightness, onValueChange = { brightness = it }, valueRange = 10f..100f)

                    Text("Colores:", fontWeight = FontWeight.SemiBold)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf(GameColorProfile.SATURATED, GameColorProfile.VIVID, GameColorProfile.EYE_CARE).forEach { cp ->
                            FilterChip(
                                selected = colorProfile == cp,
                                onClick = { colorProfile = cp },
                                label = { Text(cp.label.split(" ").first()) }
                            )
                        }
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = showFps, onCheckedChange = { showFps = it })
                        Text("Reloj de FPS en miniatura")
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = showTemp, onCheckedChange = { showTemp = it })
                        Text("Reloj de Temperatura en miniatura")
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    val updated = game.copy(
                        targetFps = fps,
                        renderBackend = renderer,
                        brightnessPercent = brightness.toInt(),
                        colorProfile = colorProfile,
                        showFpsGauge = showFps,
                        showTempGauge = showTemp
                    )
                    savedGames = savedGames.map { if (it.packageName == game.packageName) updated else it }
                    prefs.saveGames(savedGames)
                    editingGame = null
                }) { Text("Guardar") }
            },
            dismissButton = {
                TextButton(onClick = { editingGame = null }) { Text("Cancelar") }
            }
        )
    }
}
