package com.xobook.app.ui

import android.content.Context
import android.graphics.*
import android.util.AttributeSet
import android.view.View
import kotlin.random.Random

/**
 * Replica la estética visual de pantalla Kindle E-Ink:
 * - Fondo gris claro apagado (sin blanco puro agresivo)
 * - Micro-grano / tramado sutil tipo papel
 * - Sombra interna suave en los bordes para profundidad
 */
class EInkGrainView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : View(context, attrs) {

    private var grainBitmap: Bitmap? = null
    private val grainPaint = Paint().apply { alpha = 24 }
    private val tintPaint = Paint().apply {
        color = Color.argb(18, 224, 222, 214) // Tono gris cálido e-ink
    }
    private val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private var grainActive = false
    private var bwActive = false

    fun configure(grainEnabled: Boolean, blackAndWhite: Boolean) {
        grainActive = grainEnabled
        bwActive = blackAndWhite
        visibility = if (grainEnabled || blackAndWhite) VISIBLE else GONE

        if (grainEnabled && grainBitmap == null) {
            val size = 128
            val bmp = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
            for (x in 0 until size) {
                for (y in 0 until size) {
                    // Distribución más suave en tonos medios para simular dithering de papel
                    val v = 100 + Random.nextInt(130)
                    bmp.setPixel(x, y, Color.argb(255, v, v, v))
                }
            }
            grainBitmap = bmp
            grainPaint.shader = BitmapShader(bmp, Shader.TileMode.REPEAT, Shader.TileMode.REPEAT)
        }
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val w = width.toFloat()
        val h = height.toFloat()

        if (bwActive) {
            canvas.drawRect(0f, 0f, w, h, tintPaint)
        }

        if (grainActive && grainBitmap != null) {
            canvas.drawRect(0f, 0f, w, h, grainPaint)
            // Viñeta interna sutil que recuerda al marco hundido del Kindle
            borderPaint.shader = LinearGradient(
                0f, 0f, 24f, 0f,
                Color.argb(30, 0, 0, 0), Color.TRANSPARENT,
                Shader.TileMode.CLAMP
            )
            canvas.drawRect(0f, 0f, 24f, h, borderPaint)

            borderPaint.shader = LinearGradient(
                w, 0f, w - 24f, 0f,
                Color.argb(30, 0, 0, 0), Color.TRANSPARENT,
                Shader.TileMode.CLAMP
            )
            canvas.drawRect(w - 24f, 0f, w, h, borderPaint)
        }
    }
}
