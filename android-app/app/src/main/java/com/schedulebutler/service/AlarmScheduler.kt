package com.schedulebutler.service

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import com.schedulebutler.data.entity.ScheduleEntity
import java.util.concurrent.TimeUnit

class AlarmScheduler(private val context: Context) {

    private val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

    fun schedule(entity: ScheduleEntity) {
        if (!entity.enabled) return
        val triggerAt = entity.startTimeMillis -
            TimeUnit.MINUTES.toMillis(entity.remindBeforeMinutes.toLong())
        if (triggerAt <= System.currentTimeMillis()) return

        val intent = Intent(context, ReminderReceiver::class.java).apply {
            putExtra(ReminderReceiver.EXTRA_SCHEDULE_ID, entity.id)
            putExtra(ReminderReceiver.EXTRA_TITLE, entity.title)
            putExtra(ReminderReceiver.EXTRA_NOTE, entity.note)
            putExtra(ReminderReceiver.EXTRA_START_TIME, entity.startTimeMillis)
        }

        val pendingIntent = PendingIntent.getBroadcast(
            context,
            entity.id.toInt(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        alarmManager.setExactAndAllowWhileIdle(
            AlarmManager.RTC_WAKEUP,
            triggerAt,
            pendingIntent
        )
    }

    fun cancel(scheduleId: Long) {
        val intent = Intent(context, ReminderReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            scheduleId.toInt(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        alarmManager.cancel(pendingIntent)
    }

    fun rescheduleAll(schedules: List<ScheduleEntity>) {
        schedules.forEach { schedule ->
            cancel(schedule.id)
            schedule(schedule)
        }
    }
}
