package com.schedulebutler.domain

import com.schedulebutler.data.entity.ScheduleEntity
import com.schedulebutler.domain.model.ParsedTask
import com.schedulebutler.domain.model.PlanItem
import com.schedulebutler.util.UserPreferences
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId
import java.util.concurrent.TimeUnit

class ScheduleEngine(private val zoneId: ZoneId = ZoneId.systemDefault()) {

    data class BusyBlock(val start: Long, val end: Long)

    fun buildPlan(
        tasks: List<ParsedTask>,
        existing: List<ScheduleEntity>,
        preferences: UserPreferences,
        rangeDays: Int = 1,
        startDate: LocalDate = LocalDate.now(zoneId)
    ): List<PlanItem> {
        if (tasks.isEmpty()) return emptyList()

        val sortedTasks = tasks.sortedWith(
            compareByDescending<ParsedTask> { it.priority }
                .thenByDescending { it.durationMinutes }
        )

        val busyBlocks = mutableListOf<BusyBlock>()
        existing.forEach { schedule ->
            busyBlocks += BusyBlock(schedule.startTimeMillis, schedule.endTimeMillis)
        }

        val result = mutableListOf<PlanItem>()
        val unplaced = mutableListOf<ParsedTask>()

        for (dayOffset in 0 until rangeDays.coerceAtLeast(1)) {
            val date = startDate.plusDays(dayOffset.toLong())
            val dayStart = date.atTime(preferences.wakeHour, 0).atZone(zoneId).toInstant().toEpochMilli()
            val dayEnd = date.atTime(preferences.sleepHour, 0).atZone(zoneId).toInstant().toEpochMilli()
            val lunchStart = date.atTime(preferences.lunchStartHour, 0).atZone(zoneId).toInstant().toEpochMilli()
            val lunchEnd = date.atTime(preferences.lunchEndHour, 0).atZone(zoneId).toInstant().toEpochMilli()

            val dayBusy = busyBlocks.filter { it.start < dayEnd && it.end > dayStart }.toMutableList()
            dayBusy += BusyBlock(lunchStart, lunchEnd)

            val tasksForDay = if (dayOffset == 0) {
                sortedTasks.filter { task -> result.none { placed -> placed.title == task.title } }
            } else {
                unplaced.toList()
            }

            for (task in tasksForDay) {
                val slot = findSlot(
                    busy = dayBusy,
                    durationMinutes = task.durationMinutes,
                    dayStart = dayStart,
                    dayEnd = dayEnd,
                    preferredPeriod = task.preferredPeriod,
                    preferences = preferences,
                    date = date
                )
                if (slot != null) {
                    val item = PlanItem(
                        title = task.title,
                        startTimeMillis = slot.first,
                        endTimeMillis = slot.second,
                        durationMinutes = task.durationMinutes
                    )
                    result += item
                    dayBusy += BusyBlock(slot.first, slot.second)
                    unplaced.removeAll { it.title == task.title }
                } else if (dayOffset == 0) {
                    if (unplaced.none { it.title == task.title }) {
                        unplaced += task
                    }
                }
            }

            if (unplaced.isEmpty()) break
        }

        for (task in unplaced) {
            result += PlanItem(
                title = task.title,
                startTimeMillis = 0,
                endTimeMillis = 0,
                durationMinutes = task.durationMinutes,
                manual = true
            )
        }

        return result.sortedBy { if (it.manual) Long.MAX_VALUE else it.startTimeMillis }
    }

    private fun findSlot(
        busy: List<BusyBlock>,
        durationMinutes: Int,
        dayStart: Long,
        dayEnd: Long,
        preferredPeriod: String,
        preferences: UserPreferences,
        date: LocalDate
    ): Pair<Long, Long>? {
        val durationMillis = TimeUnit.MINUTES.toMillis(durationMinutes.toLong())
        val merged = busy.sortedBy { it.start }.fold(mutableListOf<BusyBlock>()) { acc, block ->
            if (acc.isEmpty()) {
                acc += block
            } else {
                val last = acc.last()
                if (block.start <= last.end) {
                    acc[acc.lastIndex] = BusyBlock(last.start, maxOf(last.end, block.end))
                } else {
                    acc += block
                }
            }
            acc
        }

        val candidates = mutableListOf<Pair<Long, Long>>()
        var cursor = dayStart
        for (block in merged) {
            if (block.start - cursor >= durationMillis) {
                candidates += cursor to (cursor + durationMillis)
            }
            cursor = maxOf(cursor, block.end)
        }
        if (dayEnd - cursor >= durationMillis) {
            candidates += cursor to (cursor + durationMillis)
        }

        if (candidates.isEmpty()) return null

        val preferred = candidates.filter { (start, _) ->
            matchesPreferredPeriod(start, preferredPeriod, preferences, date)
        }

        return (preferred.ifEmpty { candidates }).firstOrNull()
    }

    private fun matchesPreferredPeriod(
        startMillis: Long,
        preferredPeriod: String,
        preferences: UserPreferences,
        date: LocalDate
    ): Boolean {
        val hour = Instant.ofEpochMilli(startMillis).atZone(zoneId).hour
        return when (preferredPeriod.lowercase()) {
            "morning" -> hour in preferences.wakeHour until 12
            "afternoon" -> hour in 12 until 18
            "evening" -> hour in 18 until preferences.sleepHour
            else -> true
        }
    }

    fun parsedIsoToMillis(iso: String?): Long? {
        if (iso.isNullOrBlank()) return null
        return try {
            Instant.parse(iso).toEpochMilli()
        } catch (_: Exception) {
            try {
                LocalDateTime.parse(iso).atZone(zoneId).toInstant().toEpochMilli()
            } catch (_: Exception) {
                null
            }
        }
    }
}
