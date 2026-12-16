package com.roz.habits

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PorterDuff
import android.graphics.PorterDuffXfermode
import android.graphics.Shader
import android.graphics.Typeface

object WaterArt {

    private fun dropPath(l: Float, t: Float, r: Float, b: Float): Path {
        val w = r - l
        val h = b - t
        val cx = (l + r) / 2f
        val p = Path()
        p.moveTo(cx, t)
        p.cubicTo(cx + 0.12f * w, t + 0.22f * h, r, t + 0.48f * h, r, t + 0.68f * h)
        p.cubicTo(r, t + 0.88f * h, cx + 0.28f * w, b, cx, b)
        p.cubicTo(cx - 0.28f * w, b, l, t + 0.88f * h, l, t + 0.68f * h)
        p.cubicTo(l, t + 0.48f * h, cx - 0.12f * w, t + 0.22f * h, cx, t)
        p.close()
        return p
    }

    private fun wave(c: Canvas, s: Float, y: Float, amp: Float, phase: Double, paint: Paint) {
        val p = Path()
        p.moveTo(0f, s)
        p.lineTo(0f, y)
        var x = 0f
        while (x <= s) {
            val dy = Math.sin(x.toDouble() / s.toDouble() * 2.0 * Math.PI * 1.5 + phase) * amp.toDouble()
            p.lineTo(x, y + dy.toFloat())
            x += 2f
        }
        p.lineTo(s, s)
        p.close()
        c.drawPath(p, paint)
    }

    fun drop(sizePx: Int, pct: Int): Bitmap {
        val size = if (sizePx < 24) 24 else sizePx
        val s = size.toFloat()
        val out = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val c = Canvas(out)
        val pad = s * 0.07f
        val top = pad * 0.6f
        val bottom = s - pad
        val path = dropPath(pad, top, s - pad, bottom)

        val fill = Paint(Paint.ANTI_ALIAS_FLAG)
        fill.style = Paint.Style.FILL
        fill.color = Color.argb(40, 255, 255, 255)
        c.drawPath(path, fill)

        val p = pct.coerceIn(0, 100)
        if (p > 0) {
            val layer = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
            val lc = Canvas(layer)
            val level = bottom - (bottom - top) * (p / 100f)

            val back = Paint(Paint.ANTI_ALIAS_FLAG)
            back.color = Color.argb(110, 140, 215, 255)
            wave(lc, s, level - s * 0.015f, s * 0.03f, 1.0, back)

            val front = Paint(Paint.ANTI_ALIAS_FLAG)
            front.shader = LinearGradient(
                0f, level, 0f, s,
                Color.parseColor("#6FD0FF"), Color.parseColor("#1D6FD6"),
                Shader.TileMode.CLAMP
            )
            wave(lc, s, level, s * 0.025f, 3.2, front)

            val mask = Paint(Paint.ANTI_ALIAS_FLAG)
            mask.style = Paint.Style.FILL
            mask.xfermode = PorterDuffXfermode(PorterDuff.Mode.DST_IN)
            lc.drawPath(path, mask)
            c.drawBitmap(layer, 0f, 0f, null)
        }

        val stroke = Paint(Paint.ANTI_ALIAS_FLAG)
        stroke.style = Paint.Style.STROKE
        stroke.strokeWidth = s * 0.035f
        stroke.color = Color.argb(210, 220, 240, 255)
        c.drawPath(path, stroke)

        val tp = Paint(Paint.ANTI_ALIAS_FLAG)
        tp.color = Color.WHITE
        tp.textAlign = Paint.Align.CENTER
        tp.typeface = Typeface.DEFAULT_BOLD
        tp.textSize = s * 0.24f
        tp.setShadowLayer(s * 0.02f, 0f, s * 0.01f, Color.argb(170, 0, 20, 60))
        c.drawText("$p%", s / 2f, s * 0.64f + tp.textSize * 0.35f, tp)
        return out
    }
}
