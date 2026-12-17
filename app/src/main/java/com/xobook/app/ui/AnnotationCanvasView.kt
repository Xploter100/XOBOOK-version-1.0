package com.xobook.app.ui

import android.content.Context
import android.graphics.*
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.View

class AnnotationCanvasView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : View(context, attrs) {

    data class Stroke(val path: Path, val paint: Paint)
    private val strokes = mutableListOf<Stroke>()
    private var currentPath: Path? = null

    var isDrawingEnabled = false
    var isEraserMode = false
    var isHighlightMode = false
    var strokeColor = Color.BLACK
    var onAnnotationChanged: (() -> Unit)? = null

    init {
        setLayerType(LAYER_TYPE_SOFTWARE, null)
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (!isDrawingEnabled && !isEraserMode && !isHighlightMode) return false

        val x = event.x
        val y = event.y
        when (event.action) {
            MotionEvent.ACTION_DOWN -> {
                val p = Path().apply { moveTo(x, y) }
                currentPath = p
                val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    style = Paint.Style.STROKE
                    strokeJoin = Paint.Join.ROUND
                    strokeCap = Paint.Cap.ROUND
                    when {
                        isEraserMode -> {
                            xfermode = PorterDuffXfermode(PorterDuff.Mode.CLEAR)
                            strokeWidth = 52f
                        }
                        isHighlightMode -> {
                            color = Color.argb(95, 255, 235, 59)
                            strokeWidth = 34f
                        }
                        else -> {
                            color = strokeColor
                            strokeWidth = 6f
                        }
                    }
                }
                strokes.add(Stroke(p, paint))
                invalidate()
            }
            MotionEvent.ACTION_MOVE -> {
                currentPath?.lineTo(x, y)
                invalidate()
            }
            MotionEvent.ACTION_UP -> {
                currentPath = null
                onAnnotationChanged?.invoke()
            }
        }
        return true
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        for (s in strokes) {
            canvas.drawPath(s.path, s.paint)
        }
    }
}
