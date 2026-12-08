package com.hyperboost.pro.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AcUnit
import androidx.compose.material.icons.filled.Thermostat
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.hyperboost.pro.ui.theme.HyperCard
import com.hyperboost.pro.ui.theme.HyperCyan
import com.hyperboost.pro.ui.theme.HyperGreen
import com.hyperboost.pro.ui.theme.HyperOrange
import com.hyperboost.pro.util.ThermalHelper
import kotlinx.coroutines.delay

@Composable
fun CoolingScreen() {
    val context = LocalContext.current
    var batteryTemp by remember { mutableFloatStateOf(ThermalHelper.getBatteryTemperatureCelsius(context)) }
    var cpuTemp by remember { mutableStateOf(ThermalHelper.getCpuZoneTemperatureCelsius()) }
    var resultMsg by remember { mutableStateOf("") }

    LaunchedEffect(Unit) {
        while (true) {
            batteryTemp = ThermalHelper.getBatteryTemperatureCelsius(context)
            cpuTemp = ThermalHelper.getCpuZoneTemperatureCelsius()
            delay(2000)
        }
    }

    val thermalColor = when {
        batteryTemp >= 42f -> HyperOrange
        batteryTemp >= 37f -> Color(0xFFFFB300)
        else -> HyperGreen
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text("Enfriamiento del Sistema", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)

        Card(
            colors = CardDefaults.cardColors(containerColor = HyperCard),
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(Icons.Default.Thermostat, contentDescription = null, tint = thermalColor, modifier = Modifier.size(48.dp))
                Text(
                    String.format("%.1f °C", batteryTemp),
                    style = MaterialTheme.typography.displaySmall,
                    fontWeight = FontWeight.Bold,
                    color = thermalColor
                )
                Text(
                    when {
                        batteryTemp >= 42f -> "Estado: Sobrecalentamiento — Se recomienda enfriar"
                        batteryTemp >= 37f -> "Estado: Tibio — Carga moderada"
                        else -> "Estado: Temperatura Óptima"
                    },
                    color = Color.LightGray
                )
                cpuTemp?.let {
                    Spacer(Modifier.height(4.dp))
                    Text(String.format("Sensor Térmico CPU: %.1f °C", it), style = MaterialTheme.typography.bodySmall, color = HyperCyan)
                }
            }
        }

        Button(
            onClick = { resultMsg = ThermalHelper.runCoolingRoutine(context) },
            modifier = Modifier.fillMaxWidth().height(54.dp),
            colors = ButtonDefaults.buttonColors(containerColor = HyperCyan, contentColor = Color.Black)
        ) {
            Icon(Icons.Default.AcUnit, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text("Enfriar Sistema Ahora", fontWeight = FontWeight.Bold)
        }

        if (resultMsg.isNotBlank()) {
            Text(resultMsg, color = HyperGreen, style = MaterialTheme.typography.bodyMedium)
        }
    }
}
