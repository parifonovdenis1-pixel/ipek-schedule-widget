package ru.ipek.schedulewidget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.view.View
import android.widget.RemoteViews
import androidx.work.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*
import java.util.concurrent.TimeUnit

class ScheduleWidgetProvider : AppWidgetProvider() {
    companion object {
        const val ACTION_REFRESH = "ru.ipek.schedulewidget.ACTION_REFRESH"
        fun updateAllWidgets(context: Context) {
            val manager = AppWidgetManager.getInstance(context)
            val ids = manager.getAppWidgetIds(ComponentName(context, ScheduleWidgetProvider::class.java))
            if (ids.isEmpty()) return
            CoroutineScope(Dispatchers.IO).launch {
                val views = RemoteViews(context.packageName, R.layout.widget_schedule)
                val refreshIntent = Intent(context, ScheduleWidgetProvider::class.java).apply { action = ACTION_REFRESH }
                val pendingIntent = PendingIntent.getBroadcast(context, 0, refreshIntent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
                views.setOnClickPendingIntent(R.id.btn_refresh, pendingIntent)
                val rows = listOf(
                    listOf(R.id.row_1, R.id.num_1, R.id.time_1, R.id.subj_1, R.id.det_1),
                    listOf(R.id.row_2, R.id.num_2, R.id.time_2, R.id.subj_2, R.id.det_2),
                    listOf(R.id.row_3, R.id.num_3, R.id.time_3, R.id.subj_3, R.id.det_3),
                    listOf(R.id.row_4, R.id.num_4, R.id.time_4, R.id.subj_4, R.id.det_4),
                    listOf(R.id.row_5, R.id.num_5, R.id.time_5, R.id.subj_5, R.id.det_5)
                )
                try {
                    val schedule = ScheduleParser.fetchSchedule("В-24-1")
                    val nowTime = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
                    views.setTextViewText(R.id.tv_date_subtitle, "${schedule.dateTitle} · обн. $nowTime")
                    if (schedule.lessons.isEmpty()) {
                        views.setViewVisibility(R.id.lessons_container, View.GONE)
                        views.setViewVisibility(R.id.tv_empty_state, View.VISIBLE)
                        views.setTextViewText(R.id.tv_empty_state, "На сегодня пар нет 🎉")
                    } else {
                        views.setViewVisibility(R.id.tv_empty_state, View.GONE)
                        views.setViewVisibility(R.id.lessons_container, View.VISIBLE)
                        for (i in rows.indices) {
                            val r = rows[i]
                            if (i < schedule.lessons.size) {
                                val item = schedule.lessons[i]
                                views.setViewVisibility(r[0], View.VISIBLE)
                                views.setTextViewText(r[1], item.number)
                                views.setTextViewText(r[2], item.time)
                                views.setTextViewText(r[3], item.subject)
                                views.setTextViewText(r[4], item.details)
                                views.setInt(r[0], "setBackgroundResource", if (item.isCurrent) R.drawable.bg_lesson_active else R.drawable.bg_lesson_card)
                            } else views.setViewVisibility(r[0], View.GONE)
                        }
                    }
                } catch (e: Exception) {
                    views.setTextViewText(R.id.tv_date_subtitle, "Нет сети · ошибка загрузки")
                }
                for (id in ids) manager.updateAppWidget(id, views)
            }
        }
    }
    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        updateAllWidgets(context)
        val request = PeriodicWorkRequestBuilder<UpdateWorker>(1, TimeUnit.HOURS).build()
        WorkManager.getInstance(context).enqueueUniquePeriodicWork("ipek_widget_sync", ExistingPeriodicWorkPolicy.KEEP, request)
    }
    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        if (intent.action == ACTION_REFRESH) updateAllWidgets(context)
    }
}
class UpdateWorker(context: Context, params: WorkerParameters) : Worker(context, params) {
    override fun doWork(): Result { ScheduleWidgetProvider.updateAllWidgets(applicationContext); return Result.success() }
}
