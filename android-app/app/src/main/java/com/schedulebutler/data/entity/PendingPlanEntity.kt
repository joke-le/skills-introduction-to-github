package com.schedulebutler.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "pending_plans")
data class PendingPlanEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val summary: String,
    val itemsJson: String,
    val createdAt: Long = System.currentTimeMillis()
)
