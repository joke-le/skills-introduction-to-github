package com.schedulebutler.data.repository

import com.schedulebutler.data.dao.PendingPlanDao
import com.schedulebutler.data.dao.ScheduleDao
import com.schedulebutler.data.entity.PendingPlanEntity
import com.schedulebutler.data.entity.ScheduleEntity
import com.schedulebutler.domain.model.PlanItem
import kotlinx.coroutines.flow.Flow

class ScheduleRepository(
    private val scheduleDao: ScheduleDao,
    private val pendingPlanDao: PendingPlanDao
) {
    fun observeSchedules(): Flow<List<ScheduleEntity>> = scheduleDao.observeAll()

    fun observePendingPlans(): Flow<List<PendingPlanEntity>> = pendingPlanDao.observeAll()

    suspend fun getSchedulesBetween(from: Long, to: Long): List<ScheduleEntity> =
        scheduleDao.getBetween(from, to)

    suspend fun getAllEnabledSchedules(): List<ScheduleEntity> = scheduleDao.getAllEnabled()

    suspend fun insertSchedule(entity: ScheduleEntity): Long = scheduleDao.insert(entity)

    suspend fun updateSchedule(entity: ScheduleEntity) = scheduleDao.update(entity)

    suspend fun deleteSchedule(entity: ScheduleEntity) = scheduleDao.delete(entity)

    suspend fun getSchedule(id: Long): ScheduleEntity? = scheduleDao.getById(id)

    suspend fun insertPendingPlan(summary: String, items: List<PlanItem>): Long {
        return pendingPlanDao.insert(
            PendingPlanEntity(
                summary = summary,
                itemsJson = PlanItem.listToJson(items)
            )
        )
    }

    suspend fun getPendingPlan(id: Long): PendingPlanEntity? = pendingPlanDao.getById(id)

    suspend fun deletePendingPlan(id: Long) = pendingPlanDao.deleteById(id)
}
