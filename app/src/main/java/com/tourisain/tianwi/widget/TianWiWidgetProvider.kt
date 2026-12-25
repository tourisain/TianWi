package com.tourisain.tianwi.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.os.Bundle
import android.view.View
import android.widget.RemoteViews
import com.tourisain.tianwi.MainActivity
import com.tourisain.tianwi.R
import com.tourisain.tianwi.data.WeatherCodes
import com.tourisain.tianwi.data.WeatherRepository
import com.tourisain.tianwi.data.WeatherSnapshot
import com.tourisain.tianwi.data.WeatherStore
import com.tourisain.tianwi.util.displayTemperature
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import kotlin.math.roundToInt
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class TianWiWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        // Paint the cached snapshot immediately, then refresh quietly in the
        // background so the widget is current even when the app is closed.
        WidgetUpdater.updateAll(context)

        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val store = WeatherStore(context)
                val place = store.place
                val fresh = WeatherRepository(
                    connectTimeoutMs = 4_000,
                    readTimeoutMs = 5_000
                ).weather(place)
                if (store.place.sameAs(place)) {
                    store.saveCache(fresh)
                }
            } catch (_: Exception) {
                // Keep the last cached weather on failure.
            } finally {
                WidgetUpdater.updateAll(context)
                pendingResult.finish()
            }
        }
    }

    override fun onAppWidgetOptionsChanged(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetId: Int,
        newOptions: Bundle
    ) {
        WidgetUpdater.updateAll(context)
    }
}

object WidgetUpdater {

    private const val INK = 0xFF111111.toInt()
    private const val SECONDARY = 0xFF6E685E.toInt()
    private const val TERTIARY = 0xFFA29A8D.toInt()
    private val EMPTY: Bitmap = Bitmap.createBitmap(1, 1, Bitmap.Config.ARGB_8888)

    private val hourTimeIds = intArrayOf(
        R.id.widget_hour_1_time,
        R.id.widget_hour_2_time,
        R.id.widget_hour_3_time,
        R.id.widget_hour_4_time
    )
    private val hourIconIds = intArrayOf(
        R.id.widget_hour_1_icon,
        R.id.widget_hour_2_icon,
        R.id.widget_hour_3_icon,
        R.id.widget_hour_4_icon
    )
    private val hourTempIds = intArrayOf(
        R.id.widget_hour_1_temp,
        R.id.widget_hour_2_temp,
        R.id.widget_hour_3_temp,
        R.id.widget_hour_4_temp
    )

    fun updateAll(context: Context) {
        val manager = AppWidgetManager.getInstance(context)
        val ids = manager.getAppWidgetIds(
            ComponentName(context, TianWiWidgetProvider::class.java)
        )
        if (ids.isEmpty()) return

        val store = WeatherStore(context)
        val snapshot = store.loadCached()
        val fahrenheit = store.useFahrenheit
        ids.forEach { id ->
            val options = manager.getAppWidgetOptions(id)
            val minWidth = options.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH)
            val wide = minWidth == 0 || minWidth >= 220
            update(context, manager, id, snapshot, fahrenheit, wide)
        }
    }

    private fun update(
        context: Context,
        manager: AppWidgetManager,
        id: Int,
        snapshot: WeatherSnapshot?,
        fahrenheit: Boolean,
        wide: Boolean
    ) {
        val layout = if (wide) R.layout.widget_tianwi_wide else R.layout.widget_tianwi_small
        val views = RemoteViews(context.packageName, layout)
        views.setOnClickPendingIntent(R.id.widget_root, launchIntent(context))

        if (snapshot == null) {
            views.setTextViewText(R.id.widget_city, "")
            views.setTextViewText(R.id.widget_temp, "—")
            views.setTextViewText(R.id.widget_condition, context.getString(R.string.widget_open_app))
            views.setTextViewText(R.id.widget_highlow, "")
            views.setTextViewText(R.id.widget_updated, "")
            views.setImageViewBitmap(R.id.widget_glyph, EMPTY)
            if (wide) {
                views.setViewVisibility(R.id.widget_hours, View.GONE)
            }
        } else {
            val current = snapshot.current
            views.setTextViewText(R.id.widget_city, snapshot.place.name)
            views.setTextViewText(
                R.id.widget_temp,
                "${current.temperature.displayTemperature(fahrenheit)}°"
            )
            views.setTextViewText(R.id.widget_condition, WeatherCodes.label(current.weatherCode))
            views.setTextViewText(R.id.widget_highlow, highLow(snapshot, fahrenheit))
            views.setTextViewText(R.id.widget_updated, "更新于 ${formatTime(snapshot)}")
            views.setImageViewBitmap(
                R.id.widget_glyph,
                WidgetArt.weather(
                    context,
                    current.weatherCode,
                    current.isDay,
                    dp(context, if (wide) 32 else 28),
                    alpha = 235
                )
            )
            if (wide) {
                views.setViewVisibility(R.id.widget_hours, View.VISIBLE)
                bindHours(context, views, snapshot, fahrenheit)
            }
        }
        manager.updateAppWidget(id, views)
    }

    private fun bindHours(
        context: Context,
        views: RemoteViews,
        snapshot: WeatherSnapshot,
        fahrenheit: Boolean
    ) {
        val hours = snapshot.hours.take(4)
        hours.forEachIndexed { index, hour ->
            views.setTextViewText(
                hourTimeIds[index],
                hour.time.hour.toString().padStart(2, '0')
            )
            views.setTextViewText(
                hourTempIds[index],
                "${hour.temperature.displayTemperature(fahrenheit)}°"
            )
            views.setImageViewBitmap(
                hourIconIds[index],
                WidgetArt.weather(
                    context,
                    hour.weatherCode,
                    hour.isDay,
                    dp(context, 16),
                    alpha = 230
                )
            )
            views.setTextColor(hourTimeIds[index], if (index == 0) INK else TERTIARY)
            views.setTextColor(hourTempIds[index], if (index == 0) INK else SECONDARY)
        }
        for (index in hours.size until 4) {
            views.setTextViewText(hourTimeIds[index], "")
            views.setTextViewText(hourTempIds[index], "")
            views.setImageViewBitmap(hourIconIds[index], EMPTY)
        }
    }

    private fun highLow(snapshot: WeatherSnapshot, fahrenheit: Boolean): String {
        val today = snapshot.today ?: return ""
        val max = today.max.displayTemperature(fahrenheit)
        val min = today.min.displayTemperature(fahrenheit)
        return "最高 $max°  最低 $min°"
    }

    private fun launchIntent(context: Context): PendingIntent {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        return PendingIntent.getActivity(
            context,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    private fun formatTime(snapshot: WeatherSnapshot): String {
        val zone = runCatching { ZoneId.of(snapshot.timezone) }
            .getOrDefault(ZoneId.systemDefault())
        return DateTimeFormatter.ofPattern("HH:mm")
            .format(Instant.ofEpochMilli(snapshot.fetchedAt).atZone(zone))
    }

    private fun dp(context: Context, value: Int): Int =
        (value * context.resources.displayMetrics.density).roundToInt()
}
