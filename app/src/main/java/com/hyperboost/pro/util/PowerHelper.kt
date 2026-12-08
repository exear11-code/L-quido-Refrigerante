package com.hyperboost.pro.util

import android.content.Context
import android.content.Intent
import android.provider.Settings
import com.hyperboost.pro.service.PowerAccessibilityService

object PowerHelper {

    fun isAccessibilityEnabled(): Boolean = PowerAccessibilityService.instance != null

    fun openAccessibilitySettings(context: Context) {
        val intent = Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    }

    fun triggerPowerOffOrReboot(): Pair<Boolean, String> {
        // Intento 1: Root si el dispositivo tiene acceso su
        val rootWorked = runRootCommand("reboot -p")
        if (rootWorked) return true to "Apagando dispositivo..."

        // Intento 2: Menú nativo de HyperOS vía Accesibilidad (sin root)
        val service = PowerAccessibilityService.instance
        if (service != null && service.showPowerDialog()) {
            return true to "Menú de apagado/reinicio de HyperOS abierto."
        }
        return false to "Activa el Servicio de Accesibilidad 'HyperBoost Control de Energía' para abrir el menú sin Root."
    }

    fun triggerReboot(): Pair<Boolean, String> {
        val rootWorked = runRootCommand("reboot")
        if (rootWorked) return true to "Reiniciando dispositivo..."

        val service = PowerAccessibilityService.instance
        if (service != null && service.showPowerDialog()) {
            return true to "Menú de reinicio de HyperOS abierto."
        }
        return false to "Activa el Servicio de Accesibilidad 'HyperBoost Control de Energía'."
    }

    fun triggerHibernate(context: Context): Pair<Boolean, String> {
        HyperOsHelper.killBackgroundApps(context)
        val service = PowerAccessibilityService.instance
        if (service != null && service.lockAndHibernateScreen()) {
            return true to "Procesos cerrados y dispositivo hibernado/bloqueado."
        }
        return false to "Procesos cerrados. Activa Accesibilidad para bloquear pantalla automáticamente."
    }

    private fun runRootCommand(cmd: String): Boolean {
        return try {
            val process = Runtime.getRuntime().exec(arrayOf("su", "-c", cmd))
            process.waitFor() == 0
        } catch (_: Exception) {
            false
        }
    }
}
