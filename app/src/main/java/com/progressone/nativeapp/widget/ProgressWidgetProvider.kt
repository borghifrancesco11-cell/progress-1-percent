package com.progressone.nativeapp.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import com.progressone.nativeapp.MainActivity
import com.progressone.nativeapp.R
import com.progressone.nativeapp.data.HomeProgressEngine
import com.progressone.nativeapp.data.LocalStore
import com.progressone.nativeapp.data.TaskHistory
import com.progressone.nativeapp.data.enabledModuleIds
import com.progressone.nativeapp.ui.AppLocalization
import com.progressone.nativeapp.ui.AppSnapshot
import com.progressone.nativeapp.ui.tr
import java.time.LocalDate

/** Native OLED Home screen widget showing daily score, streak, open tasks, and quick actions. */
class ProgressWidgetProvider : AppWidgetProvider() {
    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        val views = buildViews(context)
        appWidgetIds.forEach { appWidgetManager.updateAppWidget(it, views) }
    }

    companion object {
        const val EXTRA_ROUTE = "extra_route"

        fun refreshAll(context: Context) {
            runCatching {
                val appContext = context.applicationContext
                val manager = AppWidgetManager.getInstance(appContext)
                val ids = manager.getAppWidgetIds(ComponentName(appContext, ProgressWidgetProvider::class.java))
                if (ids.isEmpty()) return
                val views = buildViews(appContext)
                ids.forEach { manager.updateAppWidget(it, views) }
            }
        }

        private fun buildViews(context: Context): RemoteViews {
            val views = RemoteViews(context.packageName, R.layout.widget_progress)
            var scoreText = "-- / 100"
            var streak = 0
            var openTasks = 0
            var lang = "en"
            runCatching {
                LocalStore(context.applicationContext).use { store ->
                    lang = AppLocalization.resolveLanguage(store.setting("app_language", "system"))
                    val snapshot = AppSnapshot.load(store)
                    val today = LocalDate.now()
                    val todayIso = today.toString()
                    val enabled = store.enabledModuleIds()
                    val sleepTarget = (store.setting("sleep_target_hours", "8").toDoubleOrNull() ?: 8.0)
                        .coerceIn(4.0, 12.0)
                    val progress = HomeProgressEngine.calculate(
                        snapshot = snapshot,
                        enabledModules = enabled,
                        socialScore = null,
                        date = todayIso,
                        today = today,
                        sleepTargetHours = sleepTarget,
                        lookbackDays = 90
                    )
                    scoreText = "${progress.dailyBreakdown.score} / 100"
                    streak = progress.streak
                    openTasks = snapshot.tasks.count {
                        !it.optBoolean("done") && TaskHistory.dueDate(it)?.toString() == todayIso
                    }
                }
            }
            views.setTextViewText(R.id.widget_score, scoreText)
            views.setTextViewText(
                R.id.widget_stats,
                "${tr("Streak", lang)} $streak · ${tr("Tasks", lang)} $openTasks"
            )
            views.setTextViewText(R.id.widget_btn_food, tr("Food", lang))
            views.setTextViewText(R.id.widget_btn_gym, tr("Gym", lang))
            views.setTextViewText(R.id.widget_btn_tasks, tr("Tasks", lang))

            views.setOnClickPendingIntent(R.id.widget_root, routeIntent(context, "today", 8101))
            views.setOnClickPendingIntent(R.id.widget_btn_food, routeIntent(context, "food", 8102))
            views.setOnClickPendingIntent(R.id.widget_btn_gym, routeIntent(context, "gym", 8103))
            views.setOnClickPendingIntent(R.id.widget_btn_tasks, routeIntent(context, "tasks", 8104))
            return views
        }

        private fun routeIntent(context: Context, route: String, requestCode: Int): PendingIntent =
            PendingIntent.getActivity(
                context,
                requestCode,
                Intent(context, MainActivity::class.java).apply {
                    flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
                    putExtra(EXTRA_ROUTE, route)
                },
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
    }
}
