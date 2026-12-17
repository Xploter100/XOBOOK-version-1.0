package com.xobook.app.ui

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.util.AttributeSet
import android.view.View
import kotlin.math.sin

/**
 * Muestra círculos semi-transparentes en los laterales que se mueven
 * suavemente de izquierda-derecha y luego arriba-abajo para evitar mareos.
 */
class AntiMotionSicknessView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : View(context, attrs) {

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.argb(120, 95, 95, 95)
        style = Paint.Style.FILL
    }

    private var phase = 0f
    private var active = false

    fun setEnabledMode(enabled: Boolean) {
        active = enabled
        visibility = if (enabled) VISIBLE else GONE
        if (enabled) invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        if (!active) return

        val radius = 13f
        val margin = 24f
        val cycle = (phase % 200f)

        val dx = if (cycle < 100f) sin(cycle * 0.0628f) * 10f else 0f
        val dy = if (cycle >= 100f) sin((cycle - 100f) * 0.0628f) * 10f else 0f

        val positionsY = listOf(height * 0.25f, height * 0.50f, height * 0.75f)
        for (y in positionsY) {
            canvas.drawCircle(margin + dx, y + dy, radius, paint)
            canvas.drawCircle(width - margin + dx, y + dy, radius, paint)
        }

        phase += 1.2f
        postInvalidateDelayed(32) // ~30 fps ligero para ahorrar batería y RAM
    }
}
