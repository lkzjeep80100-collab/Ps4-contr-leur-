package com.lkzjeep.ds4pad

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.view.MotionEvent
import android.view.View
import kotlin.math.hypot
import kotlin.math.roundToInt

class TouchControllerView(
    context: Context,
    private val onStateChange: (ControllerState) -> Unit
) : View(context) {

    private class Zone(
        val id: String,
        val cx: Float,
        val cy: Float,
        val r: Float,
        val stick: Boolean = false,
        val dpad: Boolean = false
    )

    private val state = ControllerState()
    private var zones = listOf<Zone>()
    private var u = 0f
    private val pointers = HashMap<Int, Zone>()
    private val stickOffsets = HashMap<String, Pair<Float, Float>>()

    private val baseStroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 5f
        color = 0x66FFFFFF
    }
    private val baseFill = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = 0x22FFFFFF
    }
    private val activeFill = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = 0x994FC3F7.toInt()
    }
    private val knobPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = 0x88FFFFFF.toInt()
    }
    private val dpadPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = 0x33FFFFFF
    }
    private val dpadActive = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = 0x994FC3F7.toInt()
    }
    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
        textAlign = Paint.Align.CENTER
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        val fw = w.toFloat()
        val fh = h.toFloat()
        u = fh / 10f
        textPaint.textSize = u * 0.85f
        val fb = fw * 0.85f
        val fby = fh * 0.45f
        val dxc = fw * 0.15f
        val dyc = fh * 0.42f
        zones = listOf(
            Zone("l2", fw * 0.26f, fh * 0.08f, u * 0.7f),
            Zone("r2", fw * 0.74f, fh * 0.08f, u * 0.7f),
            Zone("l1", fw * 0.26f, fh * 0.24f, u * 0.9f),
            Zone("r1", fw * 0.74f, fh * 0.24f, u * 0.9f),
            Zone("dpad", dxc, dyc, u * 1.9f, dpad = true),
            Zone("stick_l", fw * 0.15f, fh * 0.80f, u * 1.5f, stick = true),
            Zone("stick_r", fw * 0.85f, fh * 0.80f, u * 1.5f, stick = true),
            Zone("share", fw * 0.43f, fh * 0.36f, u * 0.6f),
            Zone("options", fw * 0.57f, fh * 0.36f, u * 0.6f),
            Zone("ps", fw * 0.50f, fh * 0.86f, u * 0.7f),
            Zone("square", fb - u * 1.25f, fby, u * 0.8f),
            Zone("triangle", fb, fby - u * 1.25f, u * 0.8f),
            Zone("circle", fb + u * 1.25f, fby, u * 0.8f),
            Zone("cross", fb, fby + u * 1.25f, u * 0.8f)
        )
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN, MotionEvent.ACTION_POINTER_DOWN -> {
                val idx = event.actionIndex
                assignPointer(event.getPointerId(idx), event.getX(idx), event.getY(idx))
            }
            MotionEvent.ACTION_MOVE -> {
                for (i in 0 until event.pointerCount) {
                    val id = event.getPointerId(i)
                    val zone = pointers[id] ?: continue
                    updatePointer(zone, event.getX(i), event.getY(i))
                }
            }
            MotionEvent.ACTION_UP, MotionEvent.ACTION_POINTER_UP -> {
                val id = event.getPointerId(event.actionIndex)
                pointers.remove(id)?.let { releaseZone(it) }
            }
            MotionEvent.ACTION_CANCEL -> {
                pointers.keys.toList().forEach { pid ->
                    pointers.remove(pid)?.let { releaseZone(it) }
                }
            }
        }
        invalidate()
        return true
    }

    private fun assignPointer(id: Int, x: Float, y: Float) {
        if (pointers.containsKey(id)) return
        var best: Zone? = null
        var bestDist = Float.MAX_VALUE
        for (z in zones) {
            val d = hypot((x - z.cx).toDouble(), (y - z.cy).toDouble()).toFloat()
            val maxD = when {
                z.stick -> z.r * 2.6f
                z.dpad -> z.r * 1.25f
                else -> z.r * 1.7f
            }
            if (d < maxD && d < bestDist) {
                best = z
                bestDist = d
            }
        }
        best?.let { z ->
            pointers[id] = z
            if (z.stick) stickOffsets[z.id] = 0f to 0f
            updatePointer(z, x, y)
        }
    }

    private fun updatePointer(z: Zone, x: Float, y: Float) {
        val dx = x - z.cx
        val dy = y - z.cy
        when {
            z.stick -> {
                val maxR = z.r * 1.1f
                val d = hypot(dx.toDouble(), dy.toDouble()).toFloat()
                val scale = if (d > maxR) maxR / d else 1f
                val nx = dx * scale
                val ny = dy * scale
                stickOffsets[z.id] = nx to ny
                var ax = nx / maxR
                var ay = ny / maxR
                if (hypot(ax.toDouble(), ay.toDouble()) < 0.10) {
                    ax = 0f
                    ay = 0f
                }
                val cx8 = (128 + ax * 127).roundToInt().coerceIn(0, 255)
                val cy8 = (128 + ay * 127).roundToInt().coerceIn(0, 255)
                if (z.id == "stick_l") {
                    state.lx = cx8
                    state.ly = cy8
                } else {
                    state.rx = cx8
                    state.ry = cy8
                }
            }
            z.dpad -> state.hat = hatFrom(dx, dy)
            "l2" == z.id -> state.l2 = 255
            "r2" == z.id -> state.r2 = 255
            else -> setButton(z.id, true)
        }
        onStateChange(state)
    }

    private fun releaseZone(z: Zone) {
        when {
            z.stick -> {
                stickOffsets[z.id] = 0f to 0f
                if (z.id == "stick_l") {
                    state.lx = 128
                    state.ly = 128
                } else {
                    state.rx = 128
                    state.ry = 128
                }
            }
            z.dpad -> state.hat = 8
            "l2" == z.id -> state.l2 = 0
            "r2" == z.id -> state.r2 = 0
            else -> setButton(z.id, false)
        }
        onStateChange(state)
    }

    private fun hatFrom(dx: Float, dy: Float): Int {
        if (hypot(dx.toDouble(), dy.toDouble()) < u * 0.6) return 8
        val deg = Math.toDegrees(Math.atan2((-dy).toDouble(), dx.toDouble()))
        return (((deg + 90 + 360) % 360) / 45).toInt().mod(8)
    }

    private fun setButton(id: String, pressed: Boolean) {
        when (id) {
            "square" -> state.square = pressed
            "cross" -> state.cross = pressed
            "circle" -> state.circle = pressed
            "triangle" -> state.triangle = pressed
            "l1" -> state.l1 = pressed
            "r1" -> state.r1 = pressed
            "share" -> state.share = pressed
            "options" -> state.options = pressed
            "l3" -> state.l3 = pressed
            "r3" -> state.r3 = pressed
            "ps" -> state.ps = pressed
        }
    }

    private fun isPressed(id: String): Boolean = when (id) {
        "square" -> state.square
        "cross" -> state.cross
        "circle" -> state.circle
        "triangle" -> state.triangle
        "l1" -> state.l1
        "r1" -> state.r1
        "l2" -> state.l2 > 0
        "r2" -> state.r2 > 0
        "share" -> state.share
        "options" -> state.options
        "ps" -> state.ps
        else -> false
    }

    private fun label(id: String): String = when (id) {
        "square" -> "□"
        "cross" -> "✕"
        "circle" -> "○"
        "triangle" -> "△"
        "l1" -> "L1"
        "r1" -> "R1"
        "l2" -> "L2"
        "r2" -> "R2"
        "share" -> "SHARE"
        "options" -> "OPTIONS"
        "ps" -> "PS"
        else -> ""
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        for (z in zones) {
            when {
                z.stick -> drawStick(canvas, z)
                z.dpad -> drawDpad(canvas, z)
                z.id == "l1" || z.id == "r1" || z.id == "l2" || z.id == "r2" -> drawTrigger(canvas, z)
                else -> drawButton(canvas, z)
            }
        }
    }

    private fun drawStick(canvas: Canvas, z: Zone) {
        canvas.drawCircle(z.cx, z.cy, z.r, baseFill)
        canvas.drawCircle(z.cx, z.cy, z.r, baseStroke)
        val off = stickOffsets[z.id] ?: (0f to 0f)
        canvas.drawCircle(z.cx + off.first, z.cy + off.second, z.r * 0.45f, knobPaint)
    }

    private fun drawDpad(canvas: Canvas, z: Zone) {
        val armLen = z.r
        val half = u * 0.38f
        val hat = state.hat
        val up = hat == 0 || hat == 1 || hat == 7
        val right = hat == 1 || hat == 2 || hat == 3
        val down = hat == 3 || hat == 4 || hat == 5
        val left = hat == 5 || hat == 6 || hat == 7
        canvas.drawRoundRect(
            RectF(z.cx - half, z.cy - armLen, z.cx + half, z.cy - u * 0.1f),
            half, half, if (up) dpadActive else dpadPaint
        )
        canvas.drawRoundRect(
            RectF(z.cx - half, z.cy + u * 0.1f, z.cx + half, z.cy + armLen),
            half, half, if (down) dpadActive else dpadPaint
        )
        canvas.drawRoundRect(
            RectF(z.cx - armLen, z.cy - half, z.cx - u * 0.1f, z.cy + half),
            half, half, if (left) dpadActive else dpadPaint
        )
        canvas.drawRoundRect(
            RectF(z.cx + u * 0.1f, z.cy - half, z.cx + armLen, z.cy + half),
            half, half, if (right) dpadActive else dpadPaint
        )
    }

    private fun drawTrigger(canvas: Canvas, z: Zone) {
        val rect = RectF(z.cx - z.r * 2.0f, z.cy - z.r * 0.9f, z.cx + z.r * 2.0f, z.cy + z.r * 0.9f)
        val pressed = isPressed(z.id)
        canvas.drawRoundRect(rect, z.r * 0.9f, z.r * 0.9f, if (pressed) activeFill else baseFill)
        canvas.drawRoundRect(rect, z.r * 0.9f, z.r * 0.9f, baseStroke)
        canvas.drawText(label(z.id), z.cx, z.cy + textPaint.textSize * 0.35f, textPaint)
    }

    private fun drawButton(canvas: Canvas, z: Zone) {
        val pressed = isPressed(z.id)
        canvas.drawCircle(z.cx, z.cy, z.r * 1.1f, if (pressed) activeFill else baseFill)
        canvas.drawCircle(z.cx, z.cy, z.r * 1.1f, baseStroke)
        canvas.drawText(label(z.id), z.cx, z.cy + textPaint.textSize * 0.35f, textPaint)
    }
}
