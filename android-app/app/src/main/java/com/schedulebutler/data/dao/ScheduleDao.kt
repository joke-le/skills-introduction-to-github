package com.schedulebutler.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.schedulebutler.data.entity.ScheduleEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ScheduleDao {
    @Query("SELECT * FROM schedules WHERE enabled = 1 ORDER BY startTimeMillis ASC")
    fun observeAll(): Flow<List<ScheduleEntity>>

    @Query(
        """
        SELECT * FROM schedules
        WHERE enabled = 1 AND startTimeMillis >= :from AND startTimeMillis < :to
        ORDER BY startTimeMillis ASC
        """
    )
    suspend fun getBetween(from: Long, to: Long): List<ScheduleEntity>

    @Query("SELECT * FROM schedules WHERE id = :id")
    suspend fun getById(id: Long): ScheduleEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: ScheduleEntity): Long

    @Update
    suspend fun update(entity: ScheduleEntity)

    @Delete
    suspend fun delete(entity: ScheduleEntity)

    @Query("SELECT * FROM schedules WHERE enabled = 1")
    suspend fun getAllEnabled(): List<ScheduleEntity>
}
