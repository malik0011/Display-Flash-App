package com.malikstudios.best.display.flash.app.service

import android.content.Context
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Shader
import android.view.View

/**
 * Draws a soft glowing border around the edges (like corner/ring flashlight).
 * Transparent in the center, gradient to flash color at the edges.
 */
class EdgeGlowView(context: Context, private val edgeColor: Int) : View(context) {

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private var edgeWidth = 0f

    private val transparentColor: Int
        get() = edgeColor and 0x00FFFFFF

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        edgeWidth = (w.coerceAtMost(h) * 0.18f).coerceIn(48f, 140f)
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val w = width.toFloat()
        val h = height.toFloat()

        paint.shader = null

        // Left edge: gradient from opaque at left to transparent
        paint.shader = LinearGradient(
            0f, 0f, edgeWidth, 0f,
            edgeColor,
            transparentColor,
            Shader.TileMode.CLAMP
        )
        canvas.drawRect(0f, 0f, edgeWidth, h, paint)

        // Right edge
        paint.shader = LinearGradient(
            w - edgeWidth, 0f, w, 0f,
            transparentColor,
            edgeColor,
            Shader.TileMode.CLAMP
        )
        canvas.drawRect(w - edgeWidth, 0f, w, h, paint)

        // Top edge
        paint.shader = LinearGradient(
            0f, 0f, 0f, edgeWidth,
            edgeColor,
            transparentColor,
            Shader.TileMode.CLAMP
        )
        canvas.drawRect(edgeWidth, 0f, w - edgeWidth, edgeWidth, paint)

        // Bottom edge
        paint.shader = LinearGradient(
            0f, h - edgeWidth, 0f, h,
            transparentColor,
            edgeColor,
            Shader.TileMode.CLAMP
        )
        canvas.drawRect(edgeWidth, h - edgeWidth, w - edgeWidth, h, paint)
    }
}
