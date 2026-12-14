package dev.oneuiproject.oneui.sample

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.widget.RemoteViews
import dev.oneuiproject.oneui.widgets.OneUiWidgetBlurHelper

class OneUiSampleWidgetProvider : AppWidgetProvider() {
    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray,
    ) {
        for (appWidgetId in appWidgetIds) {
            val views = RemoteViews(context.packageName, R.layout.widget_oneui_sample)
            OneUiWidgetBlurHelper.applyWallpaperBlurOrFallback(views, context)
            appWidgetManager.updateAppWidget(appWidgetId, views)
        }
    }
}
