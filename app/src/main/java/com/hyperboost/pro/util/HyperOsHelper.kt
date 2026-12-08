package com.hyperboost.pro.util

import android.annotation.SuppressLint
import android.app.ActivityManager
import android.app.ActivityOptions
import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.graphics.Rect
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.widget.Toast
import com.hyperboost.pro.model.DeviceHyperInfo
import com.hyperboost.pro.model.InstalledAppItem
import com.hyperboost.pro.model.SystemMode

object HyperOsHelper {

    @SuppressLint("PrivateApi")
    fun getSystemProperty(key: String): String {
        return try {
            val sp = Class.forName("android.os.SystemProperties")
            val get = sp.getMethod("get", String::class.java, String::class.java)
            get.invoke(null, key, "") as? String ?: ""
        } catch (_: Exception) {
            ""
        }
    }

    fun getDeviceInfo(): DeviceHyperInfo {
        val hyperName = getSystemProperty("ro.mi.os.version.name")
            .ifBlank { getSystemProperty("ro.miui.ui.version.name") }
            .ifBlank { "HyperOS Compatible" }

        val versionNum = hyperName.filter { it.isDigit() }.toIntOrNull() ?: 3
        val isHyper4 = versionNum >= 4 || Build.VERSION.SDK_INT >= 36

        return DeviceHyperInfo(
            model = "${Build.MANUFACTURER} ${Build.MODEL}",
            hyperOsVersion = hyperName,
            isHyperOs4OrNewer = isHyper4,
            androidVersion = "Android ${Build.VERSION.RELEASE}",
            sdkInt = Build.VERSION.SDK_INT
        )
    }

    fun applySystemMode(context: Context, mode: SystemMode): String {
        val notes = mutableListOf<String>()

        // 1. Brillo (si WRITE_SETTINGS está concedido)
        if (Settings.System.canWrite(context) && mode.targetBrightness >= 0) {
            runCatching {
                Settings.System.putInt(
                    context.contentResolver,
                    Settings.System.SCREEN_BRIGHTNESS_MODE,
                    Settings.System.SCREEN_BRIGHTNESS_MODE_MANUAL
                )
                Settings.System.putInt(
                    context.contentResolver,
                    Settings.System.SCREEN_BRIGHTNESS,
                    mode.targetBrightness.coerceIn(10, 255)
                )
                notes.add("Brillo ajustado")
            }
        }

        // 2. No Molestar
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if (nm.isNotificationPolicyAccessGranted) {
            runCatching {
                val filter = if (mode.enableDnd) {
                    NotificationManager.INTERRUPTION_FILTER_PRIORITY
                } else {
                    NotificationManager.INTERRUPTION_FILTER_ALL
                }
                nm.setInterruptionFilter(filter)
                notes.add(if (mode.enableDnd) "No Molestar activado" else "Notificaciones normales")
            }
        }

        // 3. Cierre de procesos en segundo plano
        if (mode.killBackground) {
            val killed = killBackgroundApps(context)
            notes.add("$killed procesos optimizados")
        }

        return if (notes.isEmpty()) {
            "${mode.title} activado (concede permisos de Sistema/DND para control total)"
        } else {
            "${mode.title}: ${notes.joinToString(" • ")}"
        }
    }

    @SuppressLint("MissingPermission")
    fun killBackgroundApps(context: Context): Int {
        val am = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        val pm = context.packageManager
        val installed = pm.getInstalledApplications(PackageManager.GET_META_DATA)
        var count = 0
        for (app in installed) {
            if (app.packageName != context.packageName && (app.flags and ApplicationInfo.FLAG_SYSTEM) == 0) {
                runCatching {
                    am.killBackgroundProcesses(app.packageName)
                    count++
                }
            }
        }
        return count
    }

    fun getLaunchableApps(context: Context): List<InstalledAppItem> {
        val pm = context.packageManager
        val intent = Intent(Intent.ACTION_MAIN, null).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
        }
        val resolveInfos = pm.queryIntentActivities(intent, 0)
        return resolveInfos.mapNotNull { ri ->
            val pkg = ri.activityInfo?.packageName ?: return@mapNotNull null
            if (pkg == context.packageName) return@mapNotNull null
            val isSys = (ri.activityInfo.applicationInfo.flags and ApplicationInfo.FLAG_SYSTEM) != 0
            InstalledAppItem(
                packageName = pkg,
                appName = ri.loadLabel(pm).toString(),
                icon = runCatching { ri.loadIcon(pm) }.getOrNull(),
                isSystemApp = isSys
            )
        }.distinctBy { it.packageName }.sortedBy { it.appName.lowercase() }
    }

    /**
     * Lanza cualquier app en Ventana Flotante (Freeform) compatible con HyperOS 3 y HyperOS 4.
     */
    fun launchInFloatingWindow(context: Context, packageName: String) {
        val launchIntent = context.packageManager.getLaunchIntentForPackage(packageName)
        if (launchIntent == null) {
            Toast.makeText(context, "No se pudo abrir la aplicación", Toast.LENGTH_SHORT).show()
            return
        }

        launchIntent.addFlags(
            Intent.FLAG_ACTIVITY_NEW_TASK or
                Intent.FLAG_ACTIVITY_MULTIPLE_TASK or
                Intent.FLAG_ACTIVITY_LAUNCH_ADJACENT
        )

        // Flags de compatibilidad HyperOS / MIUI Freeform
        launchIntent.putExtra("miui.window.mode", 5)

        val metrics = context.resources.displayMetrics
        val width = (metrics.widthPixels * 0.78f).toInt()
        val height = (metrics.heightPixels * 0.56f).toInt()
        val left = (metrics.widthPixels - width) / 2
        val top = (metrics.heightPixels - height) / 2

        val options = ActivityOptions.makeBasic().apply {
            setLaunchBounds(Rect(left, top, left + width, top + height))
            // WindowingMode = 5 corresponde a WINDOWING_MODE_FREEFORM en AOSP / HyperOS
            runCatching {
                val method = ActivityOptions::class.java.getMethod("setLaunchWindowingMode", Int::class.javaPrimitiveType)
                method.invoke(this, 5)
            }
        }

        try {
            context.startActivity(launchIntent, options.toBundle())
        } catch (e: Exception) {
            // Fallback seguro en HyperOS 4 si restringe freeform sin modo desarrollador
            context.startActivity(launchIntent)
            Toast.makeText(
                context,
                "Abierta normalmente. Activa 'Ventanas de forma libre' en Opciones de Desarrollador para forzar flotante.",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    fun openDisplaySettings(context: Context) {
        val intent = Intent(Settings.ACTION_DISPLAY_SETTINGS).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    }

    fun openWriteSettingsPermission(context: Context) {
        val intent = Intent(Settings.ACTION_MANAGE_WRITE_SETTINGS).apply {
            data = Uri.parse("package:${context.packageName}")
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    }

    fun openOverlayPermission(context: Context) {
        val intent = Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION).apply {
            data = Uri.parse("package:${context.packageName}")
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    }

    fun openDndPermission(context: Context) {
        val intent = Intent(Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    }
}
