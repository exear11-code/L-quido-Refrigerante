package com.hyperboost.pro.service

import android.annotation.SuppressLint
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.view.Choreographer
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.app.NotificationCompat
import com.hyperboost.pro.R
import com.hyperboost.pro.model.DisplayViewMode
import com.hyperboost.pro.ui.components.MiniVehicleGaugeView
import com.hyperboost.pro.util.ThermalHelper

class FloatingGaugeOverlayService : Service() {

    private lateinit var windowManager: WindowManager
    private var gaugeRootView: View? = null
    private var colorFilterView: View? = null

    private var fpsGauge: MiniVehicleGaugeView? = null
    private var tempGauge: MiniVehicleGaugeView? = null

    private var showFps = true
    private var showTemp = true

    private val handler = Handler(Looper.getMainLooper())
    private var frameCount = 0
    private var lastFpsTimeNs = 0L

    private val frameCallback = object : Choreographer.FrameCallback {
        override fun doFrame(frameTimeNanos: Long) {
            if (lastFpsTimeNs == 0L) {
                lastFpsTimeNs = frameTimeNanos
            }
            frameCount++
            val elapsedNs = frameTimeNanos - lastFpsTimeNs
            if (elapsedNs >= 500_000_000L) {
                val fps = (frameCount * 1_000_000_000.0 / elapsedNs).toFloat()
                fpsGauge?.currentValue = fps
                frameCount = 0
                lastFpsTimeNs = frameTimeNanos
            }
            if (showFps && gaugeRootView != null) {
                Choreographer.getInstance().postFrameCallback(this)
            }
        }
    }

    private val tempRunnable = object : Runnable {
        override fun run() {
            if (showTemp && gaugeRootView != null) {
                val temp = ThermalHelper.getBatteryTemperatureCelsius(this@FloatingGaugeOverlayService)
                tempGauge?.currentValue = temp
                handler.postDelayed(this, 2000L)
            }
        }
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        windowManager = getSystemService(Context.WINDOW_SERVICE) as WindowManager
        startForegroundCompat()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_STOP_ALL -> {
                removeGaugeOverlay()
                removeFilterOverlay()
                stopSelf()
                return START_NOT_STICKY
            }
            ACTION_SET_FILTER -> {
                val modeName = intent.getStringExtra(EXTRA_DISPLAY_MODE) ?: DisplayViewMode.NORMAL.name
                val mode = runCatching { DisplayViewMode.valueOf(modeName) }.getOrDefault(DisplayViewMode.NORMAL)
                updateColorFilter(mode)
            }
            ACTION_SHOW_GAUGES -> {
                showFps = intent.getBooleanExtra(EXTRA_SHOW_FPS, true)
                showTemp = intent.getBooleanExtra(EXTRA_SHOW_TEMP, true)
                val maxFps = intent.getIntExtra(EXTRA_MAX_FPS, 120).toFloat()
                if (!showFps && !showTemp) {
                    removeGaugeOverlay()
                } else {
                    showGaugeOverlay(maxFps)
                }
            }
        }
        return START_STICKY
    }

    @SuppressLint("ClickableViewAccessibility")
    private fun showGaugeOverlay(maxFps: Float) {
        removeGaugeOverlay()
        val density = resources.displayMetrics.density

        val container = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding((6 * density).toInt(), (6 * density).toInt(), (6 * density).toInt(), (6 * density).toInt())
            background = GradientDrawable().apply {
                setColor(Color.argb(175, 10, 14, 22))
                cornerRadius = 18 * density
                setStroke((1 * density).toInt(), Color.argb(140, 0, 229, 255))
            }
        }

        if (showFps) {
            fpsGauge = MiniVehicleGaugeView(
                context = this,
                label = "FPS",
                unit = "",
                minValue = 0f,
                maxValue = maxFps.coerceAtLeast(60f),
                warningThreshold = maxFps * 0.95f,
                accentColor = Color.rgb(0, 229, 255)
            )
            container.addView(wrapWithCloseButton(fpsGauge!!) {
                showFps = false
                fpsGauge = null
                if (!showTemp) removeGaugeOverlay() else showGaugeOverlay(maxFps)
            })
        }

        if (showTemp) {
            tempGauge = MiniVehicleGaugeView(
                context = this,
                label = "TEMP",
                unit = "°",
                minValue = 20f,
                maxValue = 60f,
                warningThreshold = 43f,
                accentColor = Color.rgb(118, 255, 3)
            )
            container.addView(wrapWithCloseButton(tempGauge!!) {
                showTemp = false
                tempGauge = null
                if (!showFps) removeGaugeOverlay() else showGaugeOverlay(maxFps)
            })
        }

        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = 24
            y = 140
        }

        // Arrastre táctil suave sobre cualquier juego o app
        container.setOnTouchListener(object : View.OnTouchListener {
            private var initialX = 0
            private var initialY = 0
            private var initialTouchX = 0f
            private var initialTouchY = 0f

            override fun onTouch(v: View?, event: MotionEvent): Boolean {
                when (event.action) {
                    MotionEvent.ACTION_DOWN -> {
                        initialX = params.x
                        initialY = params.y
                        initialTouchX = event.rawX
                        initialTouchY = event.rawY
                        return true
                    }
                    MotionEvent.ACTION_MOVE -> {
                        params.x = initialX + (event.rawX - initialTouchX).toInt()
                        params.y = initialY + (event.rawY - initialTouchY).toInt()
                        runCatching { windowManager.updateViewLayout(container, params) }
                        return true
                    }
                }
                return false
            }
        })

        gaugeRootView = container
        windowManager.addView(container, params)

        if (showFps) {
            lastFpsTimeNs = 0L
            frameCount = 0
            Choreographer.getInstance().postFrameCallback(frameCallback)
        }
        if (showTemp) {
            handler.post(tempRunnable)
        }
    }

    private fun wrapWithCloseButton(gaugeView: View, onClose: () -> Unit): View {
        val density = resources.displayMetrics.density
        val frame = FrameLayout(this)
        frame.addView(gaugeView)

        val closeBtn = TextView(this).apply {
            text = "✕"
            textSize = 10f
            setTextColor(Color.WHITE)
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
            background = GradientDrawable().apply {
                shape = GradientDrawable.OVAL
                setColor(Color.argb(220, 220, 38, 38))
            }
            val size = (20 * density).toInt()
            layoutParams = FrameLayout.LayoutParams(size, size).apply {
                gravity = Gravity.TOP or Gravity.END
            }
            setOnClickListener { onClose() }
        }
        frame.addView(closeBtn)
        return frame
    }

    private fun updateColorFilter(mode: DisplayViewMode) {
        removeFilterOverlay()
        if (mode == DisplayViewMode.NORMAL || mode.overlayArgb == 0) return

        val filter = View(this).apply {
            setBackgroundColor(mode.overlayArgb)
        }
        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE or
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        )
        colorFilterView = filter
        windowManager.addView(filter, params)
    }

    private fun removeGaugeOverlay() {
        Choreographer.getInstance().removeFrameCallback(frameCallback)
        handler.removeCallbacks(tempRunnable)
        gaugeRootView?.let { runCatching { windowManager.removeView(it) } }
        gaugeRootView = null
    }

    private fun removeFilterOverlay() {
        colorFilterView?.let { runCatching { windowManager.removeView(it) } }
        colorFilterView = null
    }

    override fun onDestroy() {
        removeGaugeOverlay()
        removeFilterOverlay()
        super.onDestroy()
    }

    private fun startForegroundCompat() {
        val channelId = "hyperboost_overlay"
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val nm = getSystemService(NotificationManager::class.java)
            nm.createNotificationChannel(
                NotificationChannel(channelId, "HyperBoost Overlay", NotificationManager.IMPORTANCE_LOW)
            )
        }
        val notification: Notification = NotificationCompat.Builder(this, channelId)
            .setContentTitle("HyperBoost Pro Activo")
            .setContentText("Marcadores de juego y modo de vista listos")
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .build()
        startForeground(101, notification)
    }

    companion object {
        const val ACTION_SHOW_GAUGES = "com.hyperboost.pro.SHOW_GAUGES"
        const val ACTION_SET_FILTER = "com.hyperboost.pro.SET_FILTER"
        const val ACTION_STOP_ALL = "com.hyperboost.pro.STOP_ALL"

        const val EXTRA_SHOW_FPS = "extra_show_fps"
        const val EXTRA_SHOW_TEMP = "extra_show_temp"
        const val EXTRA_MAX_FPS = "extra_max_fps"
        const val EXTRA_DISPLAY_MODE = "extra_display_mode"

        fun showGauges(context: Context, showFps: Boolean, showTemp: Boolean, maxFps: Int) {
            val intent = Intent(context, FloatingGaugeOverlayService::class.java).apply {
                action = ACTION_SHOW_GAUGES
                putExtra(EXTRA_SHOW_FPS, showFps)
                putExtra(EXTRA_SHOW_TEMP, showTemp)
                putExtra(EXTRA_MAX_FPS, maxFps)
            }
            context.startForegroundService(intent)
        }

        fun setDisplayFilter(context: Context, mode: DisplayViewMode) {
            val intent = Intent(context, FloatingGaugeOverlayService::class.java).apply {
                action = ACTION_SET_FILTER
                putExtra(EXTRA_DISPLAY_MODE, mode.name)
            }
            context.startForegroundService(intent)
        }

        fun stopAll(context: Context) {
            val intent = Intent(context, FloatingGaugeOverlayService::class.java).apply {
                action = ACTION_STOP_ALL
            }
            context.startService(intent)
        }
    }
}
