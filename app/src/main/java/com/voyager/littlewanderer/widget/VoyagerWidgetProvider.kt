package com.voyager.littlewanderer.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import com.voyager.littlewanderer.MainActivity
import com.voyager.littlewanderer.R
import com.voyager.littlewanderer.telemetry.VoyagerTelemetry
import java.time.Instant
import kotlin.math.roundToInt

class VoyagerWidgetProvider : AppWidgetProvider() {
    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray,
    ) {
        appWidgetIds.forEach { appWidgetId ->
            renderWidget(context, appWidgetManager, appWidgetId)
        }
    }

    override fun onDeleted(context: Context, appWidgetIds: IntArray) {
        appWidgetIds.forEach { appWidgetId ->
            WidgetPreferences.forget(context, appWidgetId)
        }
    }

    companion object {
        /**
         * Перерисовывает конкретный виджет, если он уже стоит на экране. Для только что
         * добавляемого виджета обновление пришлёт система после завершения настройки.
         */
        fun updateIfPlaced(context: Context, appWidgetId: Int) {
            val appWidgetManager = AppWidgetManager.getInstance(context)
            val placedIds = appWidgetManager.getAppWidgetIds(
                ComponentName(context, VoyagerWidgetProvider::class.java),
            )
            if (appWidgetId in placedIds) {
                renderWidget(context, appWidgetManager, appWidgetId)
            }
        }
    }
}

private fun renderWidget(
    context: Context,
    appWidgetManager: AppWidgetManager,
    appWidgetId: Int,
) {
    val snapshot = VoyagerTelemetry.at(Instant.now())
    val distance = context.getString(
        R.string.distance_value,
        snapshot.distanceKm / 1_000_000_000.0,
    )
    val signal = formatSignalDelay(context, snapshot.oneWaySignalSeconds)
    val pendingIntent = PendingIntent.getActivity(
        context,
        0,
        Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        },
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
    )
    val views = RemoteViews(context.packageName, R.layout.widget_voyager).apply {
        setTextViewText(R.id.widget_distance, distance)
        setTextViewText(R.id.widget_signal, signal)
        setFloat(
            R.id.widget_background,
            "setAlpha",
            WidgetPreferences.backgroundAlpha(context, appWidgetId),
        )
        setOnClickPendingIntent(R.id.widget_root, pendingIntent)
        setContentDescription(
            R.id.widget_root,
            context.getString(R.string.widget_accessibility, distance, signal),
        )
    }
    appWidgetManager.updateAppWidget(appWidgetId, views)
}

private fun formatSignalDelay(context: Context, seconds: Double): String {
    val totalMinutes = (seconds / 60.0).roundToInt()
    return context.getString(R.string.signal_value, totalMinutes / 60, totalMinutes % 60)
}
