package com.schedulebutler.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.schedulebutler.data.entity.PendingPlanEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface PendingPlanDao {
    @Query("SELECT * FROM pending_plans ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<PendingPlanEntity>>

    @Query("SELECT * FROM pending_plans WHERE id = :id")
    suspend fun getById(id: Long): PendingPlanEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: PendingPlanEntity): Long

    @Delete
    suspend fun delete(entity: PendingPlanEntity)

    @Query("DELETE FROM pending_plans WHERE id = :id")
    suspend fun deleteById(id: Long)
}
