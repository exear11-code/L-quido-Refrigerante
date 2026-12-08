package com.hyperboost.pro.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.hyperboost.pro.ui.theme.HyperCard
import com.hyperboost.pro.ui.theme.HyperCyan
import com.hyperboost.pro.ui.theme.HyperOrange
import com.hyperboost.pro.util.PowerHelper

@Composable
fun PowerScreen() {
    val context = LocalContext.current
    var feedback by remember { mutableStateOf("") }
    val accessibilityOk = PowerHelper.isAccessibilityEnabled()

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Control de Energía", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        Text(
            "Apagar, Reiniciar o Hibernar tu Poco F7 Ultra (vía Accesibilidad HyperOS sin Root o Root directo).",
            style = MaterialTheme.typography.bodySmall,
            color = Color.LightGray
        )

        if (!accessibilityOk) {
            Card(colors = CardDefaults.cardColors(containerColor = HyperCard)) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text("Servicio de Accesibilidad inactivo", fontWeight = FontWeight.Bold, color = HyperOrange)
                    Text("Actívalo para habilitar Apagar, Reiniciar e Hibernación sin Root.", style = MaterialTheme.typography.bodySmall)
                    Spacer(Modifier.height(8.dp))
                    Button(onClick = { PowerHelper.openAccessibilitySettings(context) }) {
                        Text("Activar en Accesibilidad")
                    }
                }
            }
        }

        Button(
            onClick = { feedback = PowerHelper.triggerPowerOffOrReboot().second },
            modifier = Modifier.fillMaxWidth().height(54.dp),
            colors = ButtonDefaults.buttonColors(containerColor = HyperOrange)
        ) {
            Icon(Icons.Default.PowerSettingsNew, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text("Apagar Móvil", fontWeight = FontWeight.Bold)
        }

        Button(
            onClick = { feedback = PowerHelper.triggerReboot().second },
            modifier = Modifier.fillMaxWidth().height(54.dp),
            colors = ButtonDefaults.buttonColors(containerColor = HyperCyan, contentColor = Color.Black)
        ) {
            Icon(Icons.Default.RestartAlt, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text("Reiniciar Móvil", fontWeight = FontWeight.Bold)
        }

        Button(
            onClick = { feedback = PowerHelper.triggerHibernate(context).second },
            modifier = Modifier.fillMaxWidth().height(54.dp),
            colors = ButtonDefaults.buttonColors(containerColor = HyperCard)
        ) {
            Icon(Icons.Default.Bedtime, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text("Hibernar Móvil", fontWeight = FontWeight.Bold)
        }

        if (feedback.isNotBlank()) {
            Text(feedback, color = HyperCyan, style = MaterialTheme.typography.bodyMedium)
        }
    }
}
