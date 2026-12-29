package com.progressone.nativeapp.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import com.progressone.nativeapp.MainActivity
import com.progressone.nativeapp.data.HomeProgressEngine
import com.progressone.nativeapp.data.LocalStore
import com.progressone.nativeapp.data.Metrics
import com.progressone.nativeapp.data.TaskHistory
import com.progressone.nativeapp.data.enabledModuleIds
import com.progressone.nativeapp.ui.AppLocalization
import com.progressone.nativeapp.ui.AppSnapshot
import com.progressone.nativeapp.ui.tr
import java.time.LocalDate

data class WidgetRhythmItem(
    val id: String,
    val kind: String, // "habit" or "task"
    val label: String,
    val done: Boolean,
    val isCounter: Boolean = false,
    val badge: String = "",
    val overdue: Boolean = false,
)

data class WidgetDataModel(
    val score: Int = 0,
    val streak: Int = 0,
    val habitsDone: Int = 0,
    val habitsTotal: Int = 0,
    val openTasks: Int = 0,
    val language: String = "en",
    val rhythmItems: List<WidgetRhythmItem> = emptyList(),
)

/** Pure JVM data builder shared across all 3 Progress 1% home screen widgets. */
object WidgetSnapshotBuilder {
    const val MAX_RHYTHM_ITEMS = 4

    fun build(
        snapshot: AppSnapshot,
        enabledModules: Set<String>,
        sleepTargetHours: Double,
        today: LocalDate,
        lang: String,
    ): WidgetDataModel {
        val todayIso = today.toString()
        val activeGoals = snapshot.trackers.filterNot { it.optBoolean("archived") }
        val (habitsDone, habitsTotal) = Metrics.daySummary(activeGoals, snapshot.logs, todayIso)
        val openTasks = snapshot.tasks.count {
            !it.optBoolean("done") &&
                (TaskHistory.dueDate(it)?.toString() == todayIso || TaskHistory.isOverdue(it, todayIso))
        }
        val progress = HomeProgressEngine.calculate(
            snapshot = snapshot,
            enabledModules = enabledModules,
            socialScore = null,
            date = todayIso,
            today = today,
            sleepTargetHours = sleepTargetHours.coerceIn(4.0, 12.0),
            lookbackDays = 90,
        )

        val dueHabits = activeGoals
            .filter { Metrics.due(it, todayIso) }
            .sortedBy { Metrics.completion(it, snapshot.logs, todayIso) }
            .mapNotNull { habit ->
                val id = habit.optString("id")
                if (id.isBlank()) return@mapNotNull null
                val done = Metrics.completion(habit, snapshot.logs, todayIso)
                val type = habit.optString("type", "habit")
                val isCounter = type in listOf("counter", "duration", "target")
                val badge = if (isCounter) {
                    val cur = snapshot.logs.firstOrNull { it.ownerId == id && it.date == todayIso }?.value ?: 0.0
                    val tgt = habit.optDouble("target", 1.0).coerceAtLeast(1.0)
                    val curStr = if (cur % 1.0 == 0.0) cur.toInt().toString() else "%.1f".format(cur)
                    val tgtStr = if (tgt % 1.0 == 0.0) tgt.toInt().toString() else "%.1f".format(tgt)
                    "$curStr/$tgtStr"
                } else ""
                WidgetRhythmItem(
                    id = id,
                    kind = "habit",
                    label = tr(habit.optString("name"), lang),
                    done = done,
                    isCounter = isCounter,
                    badge = badge,
                )
            }

        val dueTasks = snapshot.tasks
            .filter { task ->
                val overdue = TaskHistory.isOverdue(task, todayIso)
                val dueToday = TaskHistory.dueDate(task)?.toString() == todayIso
                overdue || dueToday
            }
            .sortedWith(
                compareBy<org.json.JSONObject> { it.optBoolean("done") }
                    .thenByDescending { TaskHistory.isOverdue(it, todayIso) }
            )
            .mapNotNull { task ->
                val id = task.optString("id")
                if (id.isBlank()) return@mapNotNull null
                val done = task.optBoolean("done")
                val overdue = !done && TaskHistory.isOverdue(task, todayIso)
                WidgetRhythmItem(
                    id = id,
                    kind = "task",
                    label = task.optString("name"),
                    done = done,
                    badge = if (overdue) tr("OVERDUE", lang) else "",
                    overdue = overdue,
                )
            }

        val items = (dueHabits.take(3) + dueTasks).take(MAX_RHYTHM_ITEMS)
        val filled = if (items.size < MAX_RHYTHM_ITEMS) {
            (dueHabits + dueTasks).distinctBy { "${it.kind}:${it.id}" }.take(MAX_RHYTHM_ITEMS)
        } else items

        return WidgetDataModel(
            score = progress.dailyBreakdown.score,
            streak = progress.streak,
            habitsDone = habitsDone,
            habitsTotal = habitsTotal,
            openTasks = openTasks,
            language = lang,
            rhythmItems = filled,
        )
    }
}

/** Shared Obsidian Pine Canvas renderer and multi-provider refresh coordinator. */
object WidgetRenderer {
    const val EXTRA_ROUTE = "extra_route"

    private const val COLOR_TRACK = 0xFF206055.toInt()
    private const val COLOR_ACTIVE = 0xFF92F8D5.toInt()
    private const val COLOR_HIGHLIGHT = 0xFFE3FFF7.toInt()
    private const val COLOR_TEXT = 0xFFF1F5F3.toInt()
    private const val COLOR_MUTED = 0xFF8FA39C.toInt()

    fun loadModel(context: Context): WidgetDataModel {
        var model = WidgetDataModel()
        runCatching {
            LocalStore(context.applicationContext).use { store ->
                val lang = AppLocalization.resolveLanguage(store.setting("app_language", "system"))
                val snapshot = AppSnapshot.load(store)
                val enabled = store.enabledModuleIds()
                val sleepTarget = (store.setting("sleep_target_hours", "8").toDoubleOrNull() ?: 8.0)
                    .coerceIn(4.0, 12.0)
                model = WidgetSnapshotBuilder.build(
                    snapshot = snapshot,
                    enabledModules = enabled,
                    sleepTargetHours = sleepTarget,
                    today = LocalDate.now(),
                    lang = lang,
                )
            }
        }
        return model
    }

    fun renderScoreArcBitmap(
        context: Context,
        score: Int,
        sizeDp: Int,
        caption: String = "",
    ): Bitmap {
        val density = context.resources.displayMetrics.density.coerceAtLeast(1f)
        val sizePx = (sizeDp * density).toInt().coerceAtLeast(64)
        val bmp = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        val stroke = (sizePx * 0.09f).coerceAtLeast(6f)
        val inset = stroke / 2f + 2f
        val rect = RectF(inset, inset, sizePx - inset, sizePx - inset)

        val arcPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = stroke
            strokeCap = Paint.Cap.ROUND
            color = COLOR_TRACK
        }
        val startAngle = 135f
        val totalSweep = 270f
        canvas.drawArc(rect, startAngle, totalSweep, false, arcPaint)

        val progress = (score.coerceIn(0, 100)) / 100f
        if (progress > 0f) {
            val activeSweep = (totalSweep * progress).coerceIn(0f, totalSweep)
            val tipSweep = if (progress > 0.02f) 14f.coerceAtMost(activeSweep) else 0f
            val mainSweep = (activeSweep - tipSweep).coerceAtLeast(0f)
            if (mainSweep > 0f) {
                arcPaint.color = COLOR_ACTIVE
                canvas.drawArc(rect, startAngle, mainSweep, false, arcPaint)
            }
            if (tipSweep > 0f) {
                arcPaint.color = COLOR_HIGHLIGHT
                canvas.drawArc(rect, startAngle + mainSweep, tipSweep, false, arcPaint)
            }
        }

        val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_TEXT
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create("sans-serif", Typeface.BOLD)
            textSize = if (caption.isNotBlank()) sizePx * 0.27f else sizePx * 0.29f
        }
        val fm = textPaint.fontMetrics
        val baselineOffset = if (caption.isNotBlank()) -sizePx * 0.04f else 0f
        val textY = sizePx / 2f - (fm.ascent + fm.descent) / 2f + baselineOffset
        canvas.drawText("${score.coerceIn(0, 100)}%", sizePx / 2f, textY, textPaint)

        if (caption.isNotBlank()) {
            val capPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = COLOR_MUTED
                textAlign = Paint.Align.CENTER
                typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
                textSize = sizePx * 0.115f
                letterSpacing = 0.08f
            }
            canvas.drawText(caption.uppercase(), sizePx / 2f, textY + sizePx * 0.17f, capPaint)
        }
        return bmp
    }

    fun routeIntent(context: Context, route: String, requestCode: Int): PendingIntent =
        PendingIntent.getActivity(
            context,
            requestCode,
            Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
                putExtra(EXTRA_ROUTE, route)
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
}

/** Refreshes every placed Progress 1% widget provider in one safe pass. */
object WidgetUpdater {
    fun refreshAll(context: Context) {
        val appContext = context.applicationContext
        val manager = AppWidgetManager.getInstance(appContext)
        val dashIds = manager.getAppWidgetIds(ComponentName(appContext, ProgressWidgetProvider::class.java))
        val compactIds = manager.getAppWidgetIds(ComponentName(appContext, ScoreCompactWidgetProvider::class.java))
        val rhythmIds = manager.getAppWidgetIds(ComponentName(appContext, RhythmWidgetProvider::class.java))
        if (dashIds.isEmpty() && compactIds.isEmpty() && rhythmIds.isEmpty()) return

        val model = WidgetRenderer.loadModel(appContext)
        if (dashIds.isNotEmpty()) {
            val views = ProgressWidgetProvider.buildViews(appContext, model)
            dashIds.forEach { manager.updateAppWidget(it, views) }
        }
        if (compactIds.isNotEmpty()) {
            val views = ScoreCompactWidgetProvider.buildViews(appContext, model)
            compactIds.forEach { manager.updateAppWidget(it, views) }
        }
        if (rhythmIds.isNotEmpty()) {
            val views = RhythmWidgetProvider.buildViews(appContext, model)
            rhythmIds.forEach { manager.updateAppWidget(it, views) }
        }
    }
}
