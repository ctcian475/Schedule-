package com.roz.habits

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.RemoteViews

class WaterWidget : AppWidgetProvider() {

    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) {
        for (id in ids) {
            update(context, manager, id)
        }
    }

    override fun onAppWidgetOptionsChanged(
        context: Context,
        manager: AppWidgetManager,
        id: Int,
        newOptions: Bundle
    ) {
        update(context, manager, id)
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

        private const val COMPACT = 0
        private const val WIDE = 1
        private const val TALL = 2

        private fun clamp(v: Int, lo: Int, hi: Int): Int = maxOf(lo, minOf(hi, v))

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

            val opts = manager.getAppWidgetOptions(id)
            val wDp = opts.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, 250)
            val hDp = opts.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT, 110)
            val density = context.resources.displayMetrics.density

            val mode = if (hDp < 90) COMPACT else if (wDp >= 200 && hDp < 170) WIDE else TALL

            val layout: Int
            val dropDp: Int
            if (mode == COMPACT) {
                layout = R.layout.widget_water_compact
                dropDp = clamp(hDp - 16, 32, 56)
            } else if (mode == WIDE) {
                layout = R.layout.widget_water_wide
                dropDp = clamp(hDp - 24, 64, 130)
            } else {
                layout = R.layout.widget_water_tall
                val extra = if (hDp >= 150) 36 else 0
                dropDp = clamp(hDp - 84 - extra, 28, maxOf(28, minOf(wDp - 24, 140)))
            }

            val v = RemoteViews(context.packageName, layout)
            v.setImageViewBitmap(R.id.wtank, WaterArt.drop((dropDp * density).toInt(), pct))
            v.setTextViewText(R.id.wtotal, "$total ml")
            v.setTextViewText(R.id.wsub, if (pct >= 100) "Goal reached" else "of $goal ml")
            if (mode == TALL) {
                val show = if (hDp >= 150) View.VISIBLE else View.GONE
                v.setViewVisibility(R.id.wtitle, show)
                v.setViewVisibility(R.id.wsub, show)
            }
            v.setOnClickPendingIntent(R.id.wadd150, addIntent(context, 150))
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
