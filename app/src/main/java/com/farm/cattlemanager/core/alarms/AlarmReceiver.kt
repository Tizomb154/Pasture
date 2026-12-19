package com.farm.cattlemanager.core.alarms

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.farm.cattlemanager.R
import com.farm.cattlemanager.core.database.entity.EventType
import com.farm.cattlemanager.core.database.entity.displayName
import com.farm.cattlemanager.MainActivity

class AlarmReceiver : BroadcastReceiver() {

    companion object {
        const val ACTION_ALARM = "com.farm.cattlemanager.ACTION_ALARM"
        const val EXTRA_EVENT_ID = "event_id"
        const val EXTRA_ANIMAL_ID = "animal_id"
        const val EXTRA_EVENT_TYPE = "event_type"
        private const val CHANNEL_ID = "repro_alerts"
        private const val NOTIFICATION_ID_BASE = 20000
    }

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != ACTION_ALARM) return

        val eventId = intent.getStringExtra(EXTRA_EVENT_ID) ?: return
        val animalId = intent.getStringExtra(EXTRA_ANIMAL_ID) ?: return
        val eventTypeName = intent.getStringExtra(EXTRA_EVENT_TYPE) ?: return

        val eventType = EventType.valueOf(eventTypeName)

        createNotificationChannel(context)
        showNotification(context, eventId, animalId, eventType)
    }

    private fun createNotificationChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                context.getString(R.string.alarm_channel_name),
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = context.getString(R.string.alarm_channel_description)
            }
            val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }
    }

    private fun showNotification(
        context: Context,
        eventId: String,
        animalId: String,
        eventType: EventType,
    ) {
        val title = context.getString(R.string.alarm_notification_title, eventType.displayName)
        val content = context.getString(R.string.alarm_notification_content, animalId)

        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            eventId.hashCode() + NOTIFICATION_ID_BASE,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(title)
            .setContentText(content)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.notify(eventId.hashCode() + NOTIFICATION_ID_BASE, notification)
    }
}