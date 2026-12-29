package com.progressone.nativeapp.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.view.View
import android.widget.RemoteViews
import com.progressone.nativeapp.R
import com.progressone.nativeapp.data.LocalStore
import com.progressone.nativeapp.data.TaskActions
import com.progressone.nativeapp.data.TrackActions
import com.progressone.nativeapp.ui.tr
import java.time.LocalDate

/** Interactive 4x2 Today's Rhythm widget supporting 1-tap habit and task completion. */
class RhythmWidgetProvider : AppWidgetProvider() {
    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray,
    ) {
        val model = WidgetRenderer.loadModel(context)
        val views = buildViews(context, model)
        appWidgetIds.forEach { appWidgetManager.updateAppWidget(it, views) }
    }

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == ACTION_TOGGLE_ITEM) {
            val kind = intent.getStringExtra(EXTRA_ITEM_KIND).orEmpty()
            val itemId = intent.getStringExtra(EXTRA_ITEM_ID).orEmpty()
            if (kind.isNotBlank() && itemId.isNotBlank()) {
                val pending = goAsync()
                val appContext = context.applicationContext
                Thread({
                    try {
                        LocalStore(appContext).use { store ->
                            val todayIso = LocalDate.now().toString()
                            if (kind == "habit") {
                                val goal = store.find("tracker", itemId)
                                if (goal != null) {
                                    TrackActions.quickToggleOrStep(store, goal, todayIso, which = "plus")
                                }
                            } else if (kind == "task") {
                                val task = store.find("task", itemId)
                                if (task != null) {
                                    val done = task.optBoolean("done")
                                    TaskActions.toggleDone(store, task, !done, todayIso)
                                }
                            }
                        }
                        WidgetUpdater.refreshAll(appContext)
                    } catch (_: Exception) {
                        // Never crash home screen receiver on malformed widget intents.
                    } finally {
                        pending.finish()
                    }
                }, "progress1-rhythm-widget").start()
                return
            }
        }
        super.onReceive(context, intent)
    }

    companion object {
        const val ACTION_TOGGLE_ITEM = "com.progressone.nativeapp.widget.ACTION_TOGGLE_ITEM"
        const val EXTRA_ITEM_KIND = "extra_item_kind"
        const val EXTRA_ITEM_ID = "extra_item_id"

        private const val COLOR_TEXT = 0xFFF1F5F3.toInt()
        private const val COLOR_MUTED = 0xFF8FA39C.toInt()
        private const val COLOR_MINT = 0xFF3DD69E.toInt()
        private const val COLOR_ICE = 0xFF92F8D5.toInt()
        private const val COLOR_WARN = 0xFFE0A446.toInt()

        private val rowIds = intArrayOf(
            R.id.widget_rhythm_row_0,
            R.id.widget_rhythm_row_1,
            R.id.widget_rhythm_row_2,
            R.id.widget_rhythm_row_3,
        )
        private val iconIds = intArrayOf(
            R.id.widget_rhythm_icon_0,
            R.id.widget_rhythm_icon_1,
            R.id.widget_rhythm_icon_2,
            R.id.widget_rhythm_icon_3,
        )
        private val labelIds = intArrayOf(
            R.id.widget_rhythm_label_0,
            R.id.widget_rhythm_label_1,
            R.id.widget_rhythm_label_2,
            R.id.widget_rhythm_label_3,
        )
        private val badgeIds = intArrayOf(
            R.id.widget_rhythm_badge_0,
            R.id.widget_rhythm_badge_1,
            R.id.widget_rhythm_badge_2,
            R.id.widget_rhythm_badge_3,
        )

        internal fun buildViews(context: Context, model: WidgetDataModel): RemoteViews {
            val views = RemoteViews(context.packageName, R.layout.widget_rhythm)
            val lang = model.language
            views.setTextViewText(R.id.widget_rhythm_title, tr("TODAY'S RHYTHM", lang))
            views.setTextViewText(R.id.widget_rhythm_score, "${model.score}%")
            views.setOnClickPendingIntent(
                R.id.widget_rhythm_header,
                WidgetRenderer.routeIntent(context, "today", 8301),
            )
            views.setOnClickPendingIntent(
                R.id.widget_rhythm_empty,
                WidgetRenderer.routeIntent(context, "today", 8302),
            )

            if (model.rhythmItems.isEmpty()) {
                views.setViewVisibility(R.id.widget_rhythm_empty, View.VISIBLE)
                views.setTextViewText(R.id.widget_rhythm_empty, tr("Open app to add habits", lang))
                rowIds.forEach { views.setViewVisibility(it, View.GONE) }
                return views
            }

            views.setViewVisibility(R.id.widget_rhythm_empty, View.GONE)
            for (i in rowIds.indices) {
                val item = model.rhythmItems.getOrNull(i)
                if (item == null) {
                    views.setViewVisibility(rowIds[i], View.GONE)
                    continue
                }
                views.setViewVisibility(rowIds[i], View.VISIBLE)
                val symbol = when {
                    item.done -> "✓"
                    item.isCounter -> "+"
                    else -> "○"
                }
                views.setTextViewText(iconIds[i], symbol)
                views.setTextColor(
                    iconIds[i],
                    when {
                        item.done -> COLOR_MINT
                        item.overdue -> COLOR_WARN
                        else -> COLOR_ICE
                    },
                )
                views.setTextViewText(labelIds[i], item.label)
                views.setTextColor(labelIds[i], if (item.done) COLOR_MUTED else COLOR_TEXT)

                if (item.badge.isNotBlank()) {
                    views.setViewVisibility(badgeIds[i], View.VISIBLE)
                    views.setTextViewText(badgeIds[i], item.badge)
                    views.setTextColor(badgeIds[i], if (item.overdue) COLOR_WARN else if (item.done) COLOR_MINT else COLOR_MUTED)
                } else {
                    views.setViewVisibility(badgeIds[i], View.GONE)
                }

                val toggleIntent = Intent(context, RhythmWidgetProvider::class.java).apply {
                    action = ACTION_TOGGLE_ITEM
                    putExtra(EXTRA_ITEM_KIND, item.kind)
                    putExtra(EXTRA_ITEM_ID, item.id)
                }
                val pi = PendingIntent.getBroadcast(
                    context,
                    8400 + i,
                    toggleIntent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
                )
                views.setOnClickPendingIntent(rowIds[i], pi)
            }
            return views
        }
    }
}
