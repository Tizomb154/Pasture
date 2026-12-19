package com.farm.cattlemanager.core.alarms

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.farm.cattlemanager.core.database.FarmDatabase
import com.farm.cattlemanager.core.database.dao.EventDao
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class BootReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED) return

        CoroutineScope(Dispatchers.IO).launch {
            val database = FarmDatabase.getInstance(context)
            val eventDao = database.eventDao()
            val scheduler = AlarmScheduler(context)

            val now = System.currentTimeMillis()
            val pendingEvents = eventDao.getAllPendingForReschedule(now)

            for (event in pendingEvents) {
                if (event.scheduledAt > now && event.completedAt == null) {
                    scheduler.scheduleEvent(event)
                }
            }
        }
    }
}