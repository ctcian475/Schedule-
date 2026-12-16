package com.roz.habits

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews

class WaterWidget : AppWidgetProvider() {

    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) {
        for (id in ids) {
            update(context, manager, id)
        }
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        if (intent.action == ACTION_ADD) {
            val ml = intent.getIntExtra("ml", 0)
            if (ml > 0) {
                WaterStore.add(context, ml)
                refresh(context)
            }
        }
    }

    companion object {
        const val ACTION_ADD = "com.roz.habits.WATER_ADD"

        private fun addIntent(context: Context, ml: Int): PendingIntent {
            val i = Intent(context, WaterWidget::class.java)
            i.action = ACTION_ADD
            i.putExtra("ml", ml)
            return PendingIntent.getBroadcast(
                context, ml, i,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
        }

        fun update(context: Context, manager: AppWidgetManager, id: Int) {
            val snap = WaterStore.snapshot(context)
            val total = snap.first
            val goal = snap.second
            val pct = if (goal > 0) minOf(100, total * 100 / goal) else 0

            val v = RemoteViews(context.packageName, R.layout.widget_water)
            v.setTextViewText(R.id.wtotal, "$total / $goal ml")
            v.setProgressBar(R.id.wbar, 100, pct, false)
            v.setOnClickPendingIntent(R.id.wadd250, addIntent(context, 250))
            v.setOnClickPendingIntent(R.id.wadd500, addIntent(context, 500))
            val open = PendingIntent.getActivity(
                context, 0, Intent(context, MainActivity::class.java),
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            v.setOnClickPendingIntent(R.id.wroot, open)
            manager.updateAppWidget(id, v)
        }

        fun refresh(context: Context) {
            val manager = AppWidgetManager.getInstance(context)
            val ids = manager.getAppWidgetIds(ComponentName(context, WaterWidget::class.java))
            for (id in ids) {
                update(context, manager, id)
            }
        }
    }
}
