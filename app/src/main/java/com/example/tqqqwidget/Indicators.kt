package com.example.tqqqwidget

object Indicators {
    fun smaEnv(series: List<Double>, period: Int, envPercent: Float): Pair<Double?, Double?> {
        if (series.size < period) return Pair(null, null)
        val sub = series.takeLast(period)
        val sma = sub.average()
        val envUpper = sma * (1.0 + envPercent)
        return Pair(sma, envUpper)
    }
}