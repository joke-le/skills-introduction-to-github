package com.schedulebutler

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.os.Build
import com.schedulebutler.data.AppDatabase
import com.schedulebutler.data.repository.ScheduleRepository
import com.schedulebutler.util.PreferencesStore

class ScheduleApp : Application() {

    lateinit var repository: ScheduleRepository
        private set

    lateinit var preferences: PreferencesStore
        private set

    override fun onCreate() {
        super.onCreate()
        preferences = PreferencesStore(this)
        val db = AppDatabase.get(this)
        repository = ScheduleRepository(
            scheduleDao = db.scheduleDao(),
            pendingPlanDao = db.pendingPlanDao()
        )
        createNotificationChannel()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val channel = NotificationChannel(
            REMINDER_CHANNEL_ID,
            "日程提醒",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "到点提醒通知"
            enableVibration(true)
        }
        val manager = getSystemService(NotificationManager::class.java)
        manager.createNotificationChannel(channel)
    }

    companion object {
        const val REMINDER_CHANNEL_ID = "schedule_reminders"
    }
}
