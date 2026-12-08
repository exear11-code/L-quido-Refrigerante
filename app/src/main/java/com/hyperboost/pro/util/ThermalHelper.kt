package com.hyperboost.pro.util

import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import java.io.File

object ThermalHelper {

    fun getBatteryTemperatureCelsius(context: Context): Float {
        val intent = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        val tempTenths = intent?.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 320) ?: 320
        return tempTenths / 10f
    }

    fun getCpuZoneTemperatureCelsius(): Float? {
        for (i in 0..10) {
            val file = File("/sys/class/thermal/thermal_zone$i/temp")
            if (file.exists() && file.canRead()) {
                val raw = runCatching { file.readText().trim().toFloatOrNull() }.getOrNull()
                if (raw != null && raw > 1000f) {
                    return raw / 1000f
                } else if (raw != null && raw in 15f..110f) {
                    return raw
                }
            }
        }
        return null
    }

    fun runCoolingRoutine(context: Context): String {
        val killed = HyperOsHelper.killBackgroundApps(context)
        System.gc()
        return "Enfriamiento ejecutado: $killed procesos cerrados en 2º plano y memoria liberada."
    }
}
