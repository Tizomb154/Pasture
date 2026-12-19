package com.farm.cattlemanager.core.alarms

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.farm.cattlemanager.core.database.entity.EventEntity
import java.util.concurrent.TimeUnit

class AlarmScheduler(
    private val context: Context,
    private val alarmManager: AlarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager,
) {

    private val notificationIdOffset = 10000

    fun scheduleEvent(event: EventEntity) {
        val triggerAtMillis = event.scheduledAt
        val now = System.currentTimeMillis()

        if (triggerAtMillis <= now) {
            return
        }

        val intent = createAlarmIntent(event)
        val pendingIntent = createPendingIntent(event, intent)

        cancelPendingIntent(event)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            alarmManager.setExactAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                triggerAtMillis,
                pendingIntent
            )
        } else {
            alarmManager.setExact(
                AlarmManager.RTC_WAKEUP,
                triggerAtMillis,
                pendingIntent
            )
        }
    }

    fun cancelEvent(event: EventEntity) {
        cancelPendingIntent(event)
    }

    private fun createAlarmIntent(event: EventEntity): Intent {
        return Intent(context, AlarmReceiver::class.java).apply {
            action = AlarmReceiver.ACTION_ALARM
            putExtra(AlarmReceiver.EXTRA_EVENT_ID, event.id)
            putExtra(AlarmReceiver.EXTRA_ANIMAL_ID, event.animalId)
            putExtra(AlarmReceiver.EXTRA_EVENT_TYPE, event.type.name)
        }
    }

    private fun createPendingIntent(event: EventEntity, intent: Intent): PendingIntent {
        val requestCode = event.id.hashCode() + notificationIdOffset
        val flags = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        } else {
            PendingIntent.FLAG_UPDATE_CURRENT
        }
        return PendingIntent.getBroadcast(context, requestCode, intent, flags)
    }

    private fun cancelPendingIntent(event: EventEntity) {
        val intent = createAlarmIntent(event)
        val requestCode = event.id.hashCode() + notificationIdOffset
        val flags = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        } else {
            PendingIntent.FLAG_UPDATE_CURRENT
        }
        val pendingIntent = PendingIntent.getBroadcast(context, requestCode, intent, flags)
        alarmManager.cancel(pendingIntent)
        pendingIntent.cancel()
    }

    // Test helpers
    internal fun createAlarmIntentForTest(event: EventEntity): Intent = createAlarmIntent(event)

    internal fun createPendingIntentForTest(event: EventEntity, intent: Intent): PendingIntent = createPendingIntent(event, intent)
}