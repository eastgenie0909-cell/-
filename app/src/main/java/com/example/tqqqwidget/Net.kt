package com.example.tqqqwidget

import okhttp3.OkHttpClient
import okhttp3.Request

object Net {
    private val client = OkHttpClient()

    fun fetch(url: String): String {
        val req = Request.Builder().url(url).build()
        client.newCall(req).execute().use { resp ->
            if (!resp.isSuccessful) throw RuntimeException("HTTP " + resp.code)
            return resp.body?.string() ?: throw RuntimeException("Empty body")
        }
    }
}