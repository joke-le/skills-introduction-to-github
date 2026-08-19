package com.schedulebutler.domain.model

data class ParsedScheduleItem(
    val title: String,
    val startIso: String?,
    val durationMinutes: Int = 60,
    val remindBeforeMinutes: Int = 10,
    val repeat: String = "none",
    val note: String = ""
)

data class ParsedTask(
    val title: String,
    val durationMinutes: Int,
    val priority: Int = 2,
    val preferredPeriod: String = "any"
)

sealed class LlmParseResult {
    data class CreateSchedules(val items: List<ParsedScheduleItem>, val reply: String) : LlmParseResult()
    data class PlanTasks(
        val tasks: List<ParsedTask>,
        val rangeDays: Int = 1,
        val reply: String
    ) : LlmParseResult()

    data class Chat(val reply: String) : LlmParseResult()
    data class Error(val message: String) : LlmParseResult()
}
