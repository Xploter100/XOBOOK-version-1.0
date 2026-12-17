package com.xobook.app.utils

import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.Paint
import android.view.View

enum class ColorBlindMode { NONE, PROTANOPIA, DEUTERANOPIA, TRITANOPIA, MONOCHROME }

object ColorBlindFilterHelper {
    fun applyFilter(view: View, mode: ColorBlindMode, intensityPercent: Int) {
        if (mode == ColorBlindMode.NONE || intensityPercent <= 0) {
            view.setLayerType(View.LAYER_TYPE_NONE, null)
            return
        }

        val t = (intensityPercent.coerceIn(1, 100)) / 100f
        val target = when (mode) {
            ColorBlindMode.PROTANOPIA -> floatArrayOf(
                0.567f, 0.433f, 0f, 0f, 0f,
                0.558f, 0.442f, 0f, 0f, 0f,
                0f, 0.242f, 0.758f, 0f, 0f,
                0f, 0f, 0f, 1f, 0f
            )
            ColorBlindMode.DEUTERANOPIA -> floatArrayOf(
                0.625f, 0.375f, 0f, 0f, 0f,
                0.700f, 0.300f, 0f, 0f, 0f,
                0f, 0.300f, 0.700f, 0f, 0f,
                0f, 0f, 0f, 1f, 0f
            )
            ColorBlindMode.TRITANOPIA -> floatArrayOf(
                0.950f, 0.050f, 0f, 0f, 0f,
                0f, 0.433f, 0.567f, 0f, 0f,
                0f, 0.475f, 0.525f, 0f, 0f,
                0f, 0f, 0f, 1f, 0f
            )
            ColorBlindMode.MONOCHROME -> floatArrayOf(
                0.299f, 0.587f, 0.114f, 0f, 0f,
                0.299f, 0.587f, 0.114f, 0f, 0f,
                0.299f, 0.587f, 0.114f, 0f, 0f,
                0f, 0f, 0f, 1f, 0f
            )
            else -> return
        }

        val identity = floatArrayOf(
            1f, 0f, 0f, 0f, 0f,
            0f, 1f, 0f, 0f, 0f,
            0f, 0f, 1f, 0f, 0f,
            0f, 0f, 0f, 1f, 0f
        )

        val blended = FloatArray(20) { i ->
            identity[i] * (1f - t) + target[i] * t
        }

        val paint = Paint().apply {
            colorFilter = ColorMatrixColorFilter(ColorMatrix(blended))
        }
        view.setLayerType(View.LAYER_TYPE_HARDWARE, paint)
    }
}
