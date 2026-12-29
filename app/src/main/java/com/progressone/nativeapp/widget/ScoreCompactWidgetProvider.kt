package com.progressone.nativeapp.widget

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.widget.RemoteViews
import com.progressone.nativeapp.R
import com.progressone.nativeapp.ui.tr

/** Minimal 2x2 Obsidian Pine widget featuring the bold 270° 1% split-arc ring and streak pill. */
class ScoreCompactWidgetProvider : AppWidgetProvider() {
    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray,
    ) {
        val model = WidgetRenderer.loadModel(context)
        val views = buildViews(context, model)
        appWidgetIds.forEach { appWidgetManager.updateAppWidget(it, views) }
    }

    companion object {
        internal fun buildViews(context: Context, model: WidgetDataModel): RemoteViews {
            val views = RemoteViews(context.packageName, R.layout.widget_score_compact)
            val lang = model.language
            val arcBmp = WidgetRenderer.renderScoreArcBitmap(
                context = context,
                score = model.score,
                sizeDp = 96,
                caption = tr("TODAY", lang),
            )
            views.setImageViewBitmap(R.id.widget_compact_arc, arcBmp)
            views.setTextViewText(
                R.id.widget_compact_streak,
                "${model.streak}${tr("d", lang)} ${tr("streak", lang)}",
            )
            views.setOnClickPendingIntent(
                R.id.widget_compact_root,
                WidgetRenderer.routeIntent(context, "today", 8201),
            )
            return views
        }
    }
}
