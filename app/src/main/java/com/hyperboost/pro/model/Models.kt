package com.hyperboost.pro.model

import android.graphics.drawable.Drawable

enum class SystemMode(
    val title: String,
    val subtitle: String,
    val targetBrightness: Int, // 0..255, -1 = no cambiar
    val killBackground: Boolean,
    val enableDnd: Boolean,
    val refreshRateHint: String
) {
    WORK(
        title = "Modo Trabajo",
        subtitle = "Prioriza productividad, Wi-Fi estable y brillo medio-alto",
        targetBrightness = 190,
        killBackground = false,
        enableDnd = false,
        refreshRateHint = "120 Hz Adaptativo"
    ),
    FOCUS(
        title = "Modo Enfoque",
        subtitle = "Silencia distracciones (No Molestar) y limita apps en 2º plano",
        targetBrightness = 150,
        killBackground = true,
        enableDnd = true,
        refreshRateHint = "60-90 Hz"
    ),
    GAME(
        title = "Modo Juego",
        subtitle = "Optimiza RAM, fija 120 FPS y prepara overlay de juego",
        targetBrightness = 210,
        killBackground = true,
        enableDnd = true,
        refreshRateHint = "120 Hz"
    ),
    ULTRA_GAME(
        title = "Modo Ultra Juego",
        subtitle = "Máximo rendimiento CPU/GPU, 144 Hz, brillo alto y marcadores activos",
        targetBrightness = 240,
        killBackground = true,
        enableDnd = true,
        refreshRateHint = "120/144 Hz Máximo"
    ),
    POWER_SAVER(
        title = "Modo Ahorro",
        subtitle = "Reduce brillo, detiene procesos y prioriza autonomía",
        targetBrightness = 75,
        killBackground = true,
        enableDnd = false,
        refreshRateHint = "60 Hz"
    ),
    HIBERNATION(
        title = "Modo Hibernación",
        subtitle = "Cierra procesos en segundo plano y reduce consumo al mínimo",
        targetBrightness = 30,
        killBackground = true,
        enableDnd = true,
        refreshRateHint = "60 Hz Mínimo"
    ),
    SHUTDOWN_PREP(
        title = "Modo Apagado",
        subtitle = "Cierra tareas activas y abre control seguro de apagado",
        targetBrightness = 20,
        killBackground = true,
        enableDnd = true,
        refreshRateHint = "Standby"
    ),
    NORMAL(
        title = "Modo Normal",
        subtitle = "Restaura perfil equilibrado estándar de HyperOS",
        targetBrightness = 140,
        killBackground = false,
        enableDnd = false,
        refreshRateHint = "Automático"
    )
}

enum class DisplayViewMode(
    val title: String,
    val description: String,
    val overlayArgb: Int // 0 = transparente
) {
    NORMAL("Normal", "Calibración nativa de fábrica Poco F7 Ultra", 0x00000000),
    SATURATED("Saturado", "Realce vibrante de contraste y colores vivos", 0x18FF2A6D.toInt()),
    REST("Descanso / Lectura", "Filtro cálido anti-luz azul para descansar la vista", 0x38FFB74D.toInt()),
    VIVID("Vívido HDR", "Tono frío cristalino para multimedia y juegos", 0x1800E5FF.toInt()),
    NIGHT("Nocturno Ultra Tenue", "Atenuación extra para ambientes oscuros", 0x70000000.toInt())
}

enum class RenderBackend(val label: String) {
    AUTO("Automático (HyperOS)"),
    VULKAN("Vulkan (Máx. Eficiencia)"),
    OPENGL("OpenGL ES 3.2"),
    SKIA_GL("SkiaGL / Baja Latencia")
}

enum class GameColorProfile(val label: String, val filterMode: DisplayViewMode) {
    DEFAULT("Estándar", DisplayViewMode.NORMAL),
    SATURATED("Saturado Pro", DisplayViewMode.SATURATED),
    VIVID("Vívido FPS", DisplayViewMode.VIVID),
    EYE_CARE("Descanso Visual", DisplayViewMode.REST)
}

data class GameProfile(
    val packageName: String,
    val appName: String,
    val targetFps: Int = 120,
    val renderBackend: RenderBackend = RenderBackend.VULKAN,
    val brightnessPercent: Int = 85,
    val colorProfile: GameColorProfile = GameColorProfile.SATURATED,
    val showFpsGauge: Boolean = true,
    val showTempGauge: Boolean = true
)

data class InstalledAppItem(
    val packageName: String,
    val appName: String,
    val icon: Drawable? = null,
    val isSystemApp: Boolean = false
)

enum class CleanCategory(val title: String) {
    DEEP("Limpieza Profunda"),
    LARGE("Archivos Pesados (>50 MB)"),
    TEMP("Archivos Temporales"),
    OTHER("Otras Limpiezas (APKs / Vacíos)")
}

data class CleanableFileItem(
    val path: String,
    val name: String,
    val sizeBytes: Long,
    val category: CleanCategory,
    val selected: Boolean = true
)

data class DeviceHyperInfo(
    val model: String,
    val hyperOsVersion: String,
    val isHyperOs4OrNewer: Boolean,
    val androidVersion: String,
    val sdkInt: Int
)
