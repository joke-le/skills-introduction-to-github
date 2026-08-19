package com.schedulebutler.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "schedules")
data class ScheduleEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val note: String = "",
    val startTimeMillis: Long,
    val endTimeMillis: Long,
    val remindBeforeMinutes: Int = 10,
    val repeatType: String = RepeatType.NONE.name,
    val enabled: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
)

enum class RepeatType {
    NONE,
    DAILY,
    WEEKLY
}
