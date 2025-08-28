package com.example.tqqqwidget

data class Bar(val date: String, val open: Double, val high: Double, val low: Double, val close: Double, val volume: Double)

object PriceParser {
    // Expect CSV with columns: Date,Open,High,Low,Close,Adj Close,Volume
    fun parseCsv(csv: String): List<Bar> {
        val lines = csv.trim().split('\n')
        val out = ArrayList<Bar>()
        for (i in 1 until lines.size) {
            val c = lines[i].split(',')
            if (c.size < 6) continue
            try {
                out.add(Bar(c[0], c[1].toDouble(), c[2].toDouble(), c[3].toDouble(), c[4].toDouble(), c.getOrNull(6)?.toDoubleOrNull() ?: 0.0))
            } catch (_: Exception) {}
        }
        return out
    }
}