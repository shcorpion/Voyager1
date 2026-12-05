package com.voyager.littlewanderer.widget

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit

/**
 * Настройки внешнего вида виджета: прозрачность подложки хранится отдельно для каждого
 * экземпляра виджета.
 */
object WidgetPreferences {
    /** Минимальная прозрачность подложки: ниже текст теряет читаемость. */
    const val MIN_BACKGROUND_ALPHA = 0.2f
    const val MAX_BACKGROUND_ALPHA = 1f
    const val DEFAULT_BACKGROUND_ALPHA = 1f

    private const val PREFS_NAME = "voyager_widget"

    fun backgroundAlpha(context: Context, appWidgetId: Int): Float =
        prefs(context)
            .getFloat(key(appWidgetId), DEFAULT_BACKGROUND_ALPHA)
            .coerceIn(MIN_BACKGROUND_ALPHA, MAX_BACKGROUND_ALPHA)

    fun setBackgroundAlpha(context: Context, appWidgetId: Int, alpha: Float) {
        prefs(context).edit {
            putFloat(key(appWidgetId), alpha.coerceIn(MIN_BACKGROUND_ALPHA, MAX_BACKGROUND_ALPHA))
        }
    }

    /** Виджет уже настраивали — значит, экран конфигурации открыт повторно, а не при добавлении. */
    fun isConfigured(context: Context, appWidgetId: Int): Boolean =
        prefs(context).getBoolean(configuredKey(appWidgetId), false)

    fun markConfigured(context: Context, appWidgetId: Int) {
        prefs(context).edit { putBoolean(configuredKey(appWidgetId), true) }
    }

    fun forget(context: Context, appWidgetId: Int) {
        prefs(context).edit {
            remove(key(appWidgetId))
            remove(configuredKey(appWidgetId))
        }
    }

    private fun key(appWidgetId: Int): String = "background_alpha_$appWidgetId"

    private fun configuredKey(appWidgetId: Int): String = "configured_$appWidgetId"

    private fun prefs(context: Context): SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
}
