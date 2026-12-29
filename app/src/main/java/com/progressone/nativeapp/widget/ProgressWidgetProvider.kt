package com.progressone.nativeapp.widget

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.widget.RemoteViews
import com.progressone.nativeapp.R
import com.progressone.nativeapp.ui.tr

/** Upgraded 4x2 Obsidian Pine dashboard widget with 270° 1% split-arc ring and quick actions. */
class ProgressWidgetProvider : AppWidgetProvider() {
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
        const val EXTRA_ROUTE = WidgetRenderer.EXTRA_ROUTE

        fun refreshAll(context: Context) {
            runCatching { WidgetUpdater.refreshAll(context) }
        }

        internal fun buildViews(context: Context, model: WidgetDataModel): RemoteViews {
            val views = RemoteViews(context.packageName, R.layout.widget_progress)
            val lang = model.language
            val arcBmp = WidgetRenderer.renderScoreArcBitmap(context, model.score, sizeDp = 76)
            views.setImageViewBitmap(R.id.widget_arc, arcBmp)
            views.setTextViewText(R.id.widget_streak, "${model.streak}${tr("d", lang)}")
            views.setTextViewText(
                R.id.widget_stats,
                "${tr("Habits", lang)} ${model.habitsDone}/${model.habitsTotal} · ${tr("Tasks", lang)} ${model.openTasks}",
            )
            views.setTextViewText(R.id.widget_btn_food, tr("Food", lang))
            views.setTextViewText(R.id.widget_btn_gym, tr("Gym", lang))
            views.setTextViewText(R.id.widget_btn_tasks, tr("Tasks", lang))

            views.setOnClickPendingIntent(R.id.widget_root, WidgetRenderer.routeIntent(context, "today", 8101))
            views.setOnClickPendingIntent(R.id.widget_btn_food, WidgetRenderer.routeIntent(context, "food", 8102))
            views.setOnClickPendingIntent(R.id.widget_btn_gym, WidgetRenderer.routeIntent(context, "gym", 8103))
            views.setOnClickPendingIntent(R.id.widget_btn_tasks, WidgetRenderer.routeIntent(context, "tasks", 8104))
            return views
        }
    }
}
