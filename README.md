# HyperBoost Pro (Poco F7 Ultra — HyperOS 3 & HyperOS 4)

Proyecto completo en **Kotlin + Jetpack Compose + Material 3** diseñado para el **Poco F7 Ultra** con soporte para **HyperOS 3** y compatibilidad preparada para **HyperOS 4** (Android 15/16+).

## Funcionalidades incluidas
1. **Opciones de Optimización (8 modos)**: Modo Trabajo, Modo Enfoque, Modo Juego, Modo Ultra Juego, Modo Ahorro, Modo Hibernación, Modo Apagado y Modo Normal.
2. **Game Space / Game Turbo Exclusivo**:
   - Añadir/quitar juegos instalados.
   - Configuración por juego de **FPS** (60 / 90 / 120 / 144), **Renderizado** (Vulkan / OpenGL), **Brillo** y **Colores**.
   - **Marcadores en miniatura tipo reloj de vehículo** (`MiniVehicleGaugeView`): velocímetro/tacómetro analógico con aguja dinámica para **FPS** y **Temperatura**, arrastrables sobre cualquier juego (`SYSTEM_ALERT_WINDOW`) y con botón **`✕`** individual para cerrarlos si molestan la vista.
3. **Limpieza del Sistema**: Limpieza profunda, archivos pesados (>50 MB), archivos temporales y otras limpiezas (APKs y carpetas vacías).
4. **Enfriamiento del Sistema**: Monitoreo térmico en vivo y rutina de enfriamiento cerrando procesos en segundo plano.
5. **Control de Energía**: Apagar, Reiniciar e Hibernar el móvil mediante `PowerAccessibilityService` (sin root) o ejecución directa si el equipo tiene Root.
6. **Ventanas Flotantes y Modos de Vista**: Lanzador de apps en modo ventana libre/flotante (`WINDOWING_MODE_FREEFORM` + flags HyperOS) y filtros de vista en pantalla (**Saturado**, **Descanso**, **Vívido**, **Nocturno**, **Normal**).

## Cómo generar la APK
1. Descomprime `HyperBoostPro-Android-Project.zip`.
2. Abre la carpeta `HyperBoostPro` en **Android Studio** (Ladybug / Meerkat o superior).
3. Sincroniza Gradle y ejecuta **Build > Build Bundle(s) / APK(s) > Build APK(s)**.
4. Instala la APK en tu Poco F7 Ultra y concede los permisos solicitados (Sobreponer en otras apps, Modificar ajustes del sistema, Acceso a archivos y Accesibilidad para el menú de energía).
