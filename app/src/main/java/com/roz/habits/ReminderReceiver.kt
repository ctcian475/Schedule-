package com.roz.habits

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val channel = NotificationChannel(
            Reminder.CHANNEL, "Daily reminder", NotificationManager.IMPORTANCE_DEFAULT
        )
        nm.createNotificationChannel(channel)

        val open = Intent(context, MainActivity::class.java)
        val pi = PendingIntent.getActivity(
            context, 0, open,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val n = Notification.Builder(context, Reminder.CHANNEL)
            .setSmallIcon(R.drawable.ic_stat)
            .setContentTitle("Schedule")
            .setContentText("Time to tick your habits for today.")
            .setContentIntent(pi)
            .setAutoCancel(true)
            .build()
        nm.notify(1, n)

        Reminder.schedule(context)
    }
}
