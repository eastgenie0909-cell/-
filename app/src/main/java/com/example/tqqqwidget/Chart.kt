package com.example.tqqqwidget

import android.graphics.*

object Chart {
    fun draw(values: List<Double>, sma200: Double?, envUpper: Double?): Bitmap {
        val w = 900
        val h = 360
        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        c.drawColor(Color.BLACK)

        if (values.isEmpty()) return bmp

        val min = (values.minOrNull() ?: 0.0) * 0.98
        val max = (values.maxOrNull() ?: 1.0) * 1.02
        val range = (max - min).coerceAtLeast(1e-6)

        fun y(v: Double): Float = (h - 20 - ((v - min) / range) * (h - 40)).toFloat()
        fun x(i: Int): Float = (20 + i * (w - 40) / (values.size - 1)).toFloat()

        val paint = Paint().apply { color = Color.WHITE; strokeWidth = 3f; isAntiAlias = true }
        for (i in 1 until values.size) {
            c.drawLine(x(i-1), y(values[i-1]), x(i), y(values[i]), paint)
        }

        if (sma200 != null) {
            val p = Paint().apply { color = Color.YELLOW; strokeWidth = 3f; isAntiAlias = true }
            c.drawLine(20f, y(sma200), (w-20).toFloat(), y(sma200), p)
        }
        if (envUpper != null) {
            val p = Paint().apply { color = Color.RED; strokeWidth = 3f; isAntiAlias = true }
            c.drawLine(20f, y(envUpper), (w-20).toFloat(), y(envUpper), p)
        }

        return bmp
    }
}