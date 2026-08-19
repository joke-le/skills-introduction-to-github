package com.schedulebutler.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.schedulebutler.data.dao.PendingPlanDao
import com.schedulebutler.data.dao.ScheduleDao
import com.schedulebutler.data.entity.PendingPlanEntity
import com.schedulebutler.data.entity.ScheduleEntity

@Database(
    entities = [ScheduleEntity::class, PendingPlanEntity::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun scheduleDao(): ScheduleDao
    abstract fun pendingPlanDao(): PendingPlanDao

    companion object {
        @Volatile
        private var instance: AppDatabase? = null

        fun get(context: Context): AppDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "schedule_butler.db"
                ).build().also { instance = it }
            }
        }
    }
}
