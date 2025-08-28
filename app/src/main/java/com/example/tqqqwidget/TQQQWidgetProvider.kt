package com.example.tqqqwidget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.*
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.widget.RemoteViews
import kotlinx.coroutines.*
import java.text.SimpleDateFormat
import java.util.*

class TQQQWidgetProvider : AppWidgetProvider() {

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        if (intent.action == AppWidgetManager.ACTION_APPWIDGET_UPDATE) {
            val ids = AppWidgetManager.getInstance(context).getAppWidgetIds(ComponentName(context, TQQQWidgetProvider::class.java))
            onUpdate(context, AppWidgetManager.getInstance(context), ids)
        }
    }

    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        for (appWidgetId in appWidgetIds) {
            updateAppWidget(context, appWidgetManager, appWidgetId)
        }
    }

    private fun updateAppWidget(context: Context, appWidgetManager: AppWidgetManager, appWidgetId: Int) {
        val views = RemoteViews(context.packageName, R.layout.widget_tqqq)

        // Tap to refresh
        val intent = Intent(context, TQQQWidgetProvider::class.java).apply {
            action = AppWidgetManager.ACTION_APPWIDGET_UPDATE
        }
        val pending = PendingIntent.getBroadcast(context, 0, intent, PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)
        views.setOnClickPendingIntent(R.id.chart, pending)
        views.setOnClickPendingIntent(R.id.title, pending)

        // If no internet, just show existing texts
        if (!hasInternet(context)) {
            appWidgetManager.updateAppWidget(appWidgetId, views)
            return
        }

        // Fetch & draw asynchronously
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val repoOwner = BuildConfig.GITHUB_OWNER
                val repoName = BuildConfig.GITHUB_REPO
                val rawUrl = "https://raw.githubusercontent.com/$repoOwner/$repoName/refs/heads/main/data/tqqq.csv"
                val result = Net.fetch(rawUrl)
                val parsed = PriceParser.parseCsv(result)
                val lastClose = parsed.lastOrNull()?.close ?: 0.0
                val (sma200, envUpper) = Indicators.smaEnv(parsed.map { it.close }, 200, BuildConfig.ENV_PERCENT)

                val chart = Chart.draw(parsed.takeLast(120).map { it.close }, sma200, envUpper)

                val dateStr = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.KOREA).format(Date())

                withContext(Dispatchers.Main) {
                    views.setTextViewText(R.id.priceText, "TQQQ: " + String.format(Locale.US, "%.2f", lastClose))
                    views.setTextViewText(R.id.maText, "200 MA: " + (if (sma200 != null) String.format(Locale.US, "%.2f", sma200) else "--"))
                    views.setTextViewText(R.id.envText, "ENV 상단: " + (if (envUpper != null) String.format(Locale.US, "%.2f", envUpper) else "--"))
                    views.setTextViewText(R.id.updatedText, "업데이트: $dateStr")
                    views.setImageViewBitmap(R.id.chart, chart)
                    appWidgetManager.updateAppWidget(appWidgetId, views)
                }
            } catch (e: Exception) {
                // ignore but update timestamp
                withContext(Dispatchers.Main) {
                    val dateStr = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.KOREA).format(Date())
                    views.setTextViewText(R.id.updatedText, "업데이트 실패: $dateStr")
                    appWidgetManager.updateAppWidget(appWidgetId, views)
                }
            }
        }
    }

    private fun hasInternet(context: Context): Boolean {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val nw = cm.activeNetwork ?: return false
        val caps = cm.getNetworkCapabilities(nw) ?: return false
        return caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
    }
}