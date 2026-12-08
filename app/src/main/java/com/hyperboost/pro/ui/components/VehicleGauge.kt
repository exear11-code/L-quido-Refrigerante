package com.hyperboost.pro.ui.components

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.view.View
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

/**
 * Vista nativa en miniatura con estética de reloj de tablero de vehículo (velocímetro/tacómetro)
 * optimizada para superposición de baja latencia sobre juegos en HyperOS 3 y 4.
 */
class MiniVehicleGaugeView(
    context: Context,
    private val label: String,
    private val unit: String,
    private val minValue: Float,
    private val maxValue: Float,
    private val warningThreshold: Float,
    private val accentColor: Int
) : View(context) {

    var currentValue: Float = minValue
        set(value) {
            field = value.coerceIn(minValue, maxValue)
            invalidate()
        }

    private val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.argb(225, 14, 18, 28)
        style = Paint.Style.FILL
    }
    private val bezelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.argb(230, 55, 65, 85)
        style = Paint.Style.STROKE
        strokeWidth = 4f
    }
    private val arcPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeWidth = 8f
    }
    private val tickPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.argb(200, 210, 220, 235)
        strokeWidth = 2.5f
    }
    private val needlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.rgb(255, 61, 0)
        strokeWidth = 4.5f
        strokeCap = Paint.Cap.ROUND
    }
    private val centerCapPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
        style = Paint.Style.FILL
    }
    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
        textAlign = Paint.Align.CENTER
        typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
    }
    private val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.argb(200, 175, 190, 215)
        textAlign = Paint.Align.CENTER
        typeface = Typeface.DEFAULT_BOLD
    }
    private val arcRect = RectF()

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        val size = (92 * resources.displayMetrics.density).toInt()
        setMeasuredDimension(size, size)
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val w = width.toFloat()
        val h = height.toFloat()
        val cx = w / 2f
        val cy = h / 2f
        val radius = min(w, h) / 2f - 6f

        // Fondo y bisel metálico del reloj
        canvas.drawCircle(cx, cy, radius, bgPaint)
        canvas.drawCircle(cx, cy, radius, bezelPaint)

        // Arco de escala (de 135° a 405°, es decir 270° de recorrido)
        val arcInset = radius * 0.78f
        arcRect.set(cx - arcInset, cy - arcInset, cx + arcInset, cy + arcInset)

        // Arco base gris
        arcPaint.color = Color.argb(90, 140, 155, 180)
        canvas.drawArc(arcRect, 135f, 270f, false, arcPaint)

        // Zona roja / advertencia
        val warnRatio = ((warningThreshold - minValue) / (maxValue - minValue)).coerceIn(0f, 1f)
        val warnStartAngle = 135f + (270f * warnRatio)
        arcPaint.color = Color.argb(180, 255, 61, 0)
        canvas.drawArc(arcRect, warnStartAngle, 405f - warnStartAngle, false, arcPaint)

        // Progreso activo
        val progress = ((currentValue - minValue) / (maxValue - minValue)).coerceIn(0f, 1f)
        arcPaint.color = if (currentValue >= warningThreshold) Color.rgb(255, 61, 0) else accentColor
        canvas.drawArc(arcRect, 135f, 270f * progress, false, arcPaint)

        // Marcas de tacómetro
        for (i in 0..8) {
            val angleDeg = 135.0 + (270.0 / 8.0) * i
            val rad = Math.toRadians(angleDeg)
            val rOuter = radius * 0.86f
            val rInner = radius * 0.70f
            canvas.drawLine(
                cx + (rInner * cos(rad)).toFloat(),
                cy + (rInner * sin(rad)).toFloat(),
                cx + (rOuter * cos(rad)).toFloat(),
                cy + (rOuter * sin(rad)).toFloat(),
                tickPaint
            )
        }

        // Aguja del reloj de vehículo
        val needleAngle = Math.toRadians(135.0 + 270.0 * progress)
        val needleLen = radius * 0.68f
        canvas.drawLine(
            cx,
            cy,
            cx + (needleLen * cos(needleAngle)).toFloat(),
            cy + (needleLen * sin(needleAngle)).toFloat(),
            needlePaint
        )
        canvas.drawCircle(cx, cy, 4.5f, centerCapPaint)

        // Lectura digital y etiqueta
        textPaint.textSize = radius * 0.34f
        canvas.drawText("${currentValue.toInt()}$unit", cx, cy + radius * 0.62f, textPaint)

        labelPaint.textSize = radius * 0.21f
        canvas.drawText(label, cx, cy - radius * 0.22f, labelPaint)
    }
}
