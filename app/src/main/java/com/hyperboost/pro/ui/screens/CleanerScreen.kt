package com.hyperboost.pro.ui.screens

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.Settings
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CleaningServices
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.hyperboost.pro.model.CleanCategory
import com.hyperboost.pro.model.CleanableFileItem
import com.hyperboost.pro.ui.theme.HyperCard
import com.hyperboost.pro.ui.theme.HyperCyan
import com.hyperboost.pro.ui.theme.HyperGreen
import com.hyperboost.pro.ui.theme.HyperOrange
import com.hyperboost.pro.util.CleanerHelper

@Composable
fun CleanerScreen() {
    val context = LocalContext.current
    var selectedCategory by remember { mutableStateOf<CleanCategory?>(null) }
    var items by remember { mutableStateOf<List<CleanableFileItem>>(emptyList()) }
    var statusText by remember { mutableStateOf("Escanea para detectar archivos temporales, pesados y residuales") }

    val hasAllFilesAccess = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
        Environment.isExternalStorageManager()
    } else true

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("Limpieza del Sistema", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(6.dp))
        Text(statusText, style = MaterialTheme.typography.bodySmall, color = HyperCyan)

        if (!hasAllFilesAccess && Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            Spacer(Modifier.height(8.dp))
            Button(
                onClick = {
                    val intent = Intent(Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION).apply {
                        data = Uri.parse("package:${context.packageName}")
                    }
                    context.startActivity(intent)
                },
                colors = ButtonDefaults.buttonColors(containerColor = HyperOrange)
            ) {
                Text("Conceder Acceso a Archivos (Limpieza Profunda)")
            }
        }

        Spacer(Modifier.height(10.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                onClick = {
                    items = CleanerHelper.scanAllCategories(context)
                    val total = items.sumOf { it.sizeBytes }
                    statusText = "Encontrados ${items.size} elementos (${CleanerHelper.formatSize(total)})"
                },
                colors = ButtonDefaults.buttonColors(containerColor = HyperCyan, contentColor = Color.Black)
            ) {
                Icon(Icons.Default.CleaningServices, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text("Escanear Todo")
            }

            Button(
                onClick = {
                    val toDelete = items.filter { it.selected }
                    val (count, freed) = CleanerHelper.deleteItems(toDelete)
                    items = items.filterNot { it.selected }
                    statusText = "Limpieza completada: $count eliminados (${CleanerHelper.formatSize(freed)} liberados)"
                },
                enabled = items.any { it.selected },
                colors = ButtonDefaults.buttonColors(containerColor = HyperGreen, contentColor = Color.Black)
            ) {
                Icon(Icons.Default.DeleteSweep, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text("Limpiar")
            }
        }

        Spacer(Modifier.height(10.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            FilterChip(
                selected = selectedCategory == null,
                onClick = { selectedCategory = null },
                label = { Text("Todos") }
            )
            CleanCategory.entries.forEach { cat ->
                FilterChip(
                    selected = selectedCategory == cat,
                    onClick = { selectedCategory = cat },
                    label = { Text(cat.title.split(" ").first()) }
                )
            }
        }

        Spacer(Modifier.height(8.dp))

        val filtered = if (selectedCategory == null) items else items.filter { it.category == selectedCategory }
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(filtered, key = { it.path }) { item ->
                Card(colors = CardDefaults.cardColors(containerColor = HyperCard)) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = item.selected,
                            onCheckedChange = { checked ->
                                items = items.map { if (it.path == item.path) it.copy(selected = checked) else it }
                            }
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(item.name, fontWeight = FontWeight.SemiBold)
                            Text(
                                "${item.category.title} • ${CleanerHelper.formatSize(item.sizeBytes)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.LightGray
                            )
                        }
                    }
                }
            }
        }
    }
}
