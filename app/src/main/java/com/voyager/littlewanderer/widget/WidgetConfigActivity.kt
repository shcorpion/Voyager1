package com.voyager.littlewanderer.widget

import android.appwidget.AppWidgetManager
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.voyager.littlewanderer.ui.WidgetConfigScreen
import com.voyager.littlewanderer.ui.theme.VoyagerTheme

/**
 * Настройка виджета: открывается при размещении на экране и повторно — по долгому
 * нажатию на виджет (android:widgetFeatures="reconfigurable").
 */
class WidgetConfigActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val extras = intent?.extras
        val appWidgetId = extras?.getInt(
            AppWidgetManager.EXTRA_APPWIDGET_ID,
            AppWidgetManager.INVALID_APPWIDGET_ID,
        ) ?: AppWidgetManager.INVALID_APPWIDGET_ID
        if (appWidgetId == AppWidgetManager.INVALID_APPWIDGET_ID) {
            finish()
            return
        }

        // Если пользователь закроет экран кнопкой «назад», виджет не добавится.
        setResult(RESULT_CANCELED)

        val isNewWidget = !WidgetPreferences.isConfigured(this, appWidgetId)
        val initialAlpha = WidgetPreferences.backgroundAlpha(this, appWidgetId)

        setContent {
            VoyagerTheme {
                WidgetConfigScreen(
                    isNewWidget = isNewWidget,
                    initialAlpha = initialAlpha,
                    onConfirm = { alpha ->
                        WidgetPreferences.setBackgroundAlpha(this, appWidgetId, alpha)
                        WidgetPreferences.markConfigured(this, appWidgetId)
                        VoyagerWidgetProvider.updateIfPlaced(this, appWidgetId)
                        setResult(
                            RESULT_OK,
                            Intent().putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId),
                        )
                        finish()
                    },
                    onCancel = { finish() },
                )
            }
        }
    }
}
