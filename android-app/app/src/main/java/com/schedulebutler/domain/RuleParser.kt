package com.schedulebutler.domain

import com.schedulebutler.domain.model.LlmParseResult
import com.schedulebutler.domain.model.ParsedScheduleItem
import com.schedulebutler.domain.model.ParsedTask
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.regex.Pattern

class RuleParser(private val zoneId: ZoneId = ZoneId.systemDefault()) {

    private val durationPattern = Pattern.compile("(\\d+)\\s*(小时|h|分钟|min|分)")
    private val timePattern = Pattern.compile("(\\d{1,2})[:：点](\\d{0,2})")

    fun parse(input: String): LlmParseResult {
        val text = input.trim()
        if (text.isEmpty()) return LlmParseResult.Chat("请告诉我你要做什么。")

        if (containsPlanHint(text)) {
            val tasks = parseTasksFromList(text)
            if (tasks.isNotEmpty()) {
                return LlmParseResult.PlanTasks(
                    tasks = tasks,
                    rangeDays = if (text.contains("这周") || text.contains("本周")) 7 else 1,
                    reply = "我已解析 ${tasks.size} 个任务，正在为你排程…"
                )
            }
        }

        val schedule = parseDirectSchedule(text)
        if (schedule != null) {
            return LlmParseResult.CreateSchedules(
                items = listOf(schedule),
                reply = "好的，请确认这条安排。"
            )
        }

        return LlmParseResult.Chat(
            "我暂时没完全理解。你可以说：\n" +
                "• 明天下午3点开会\n" +
                "• 今天要做：写报告2小时、买菜30分钟"
        )
    }

    private fun containsPlanHint(text: String): Boolean {
        return text.contains("今天要做") ||
            text.contains("待办") ||
            text.contains("帮我安排") ||
            text.contains("、") ||
            text.contains(",")
    }

    private fun parseTasksFromList(text: String): List<ParsedTask> {
        val body = text
            .replace("今天要做", "")
            .replace("帮我安排", "")
            .replace("今天", "")
            .trim('：', ':', '，', ',', '。', ' ')
        val parts = body.split("、", ",", "；", ";")
            .map { it.trim() }
            .filter { it.isNotEmpty() }

        return parts.mapNotNull { part ->
            val duration = extractDuration(part) ?: 60
            val title = part
                .replace(durationPattern.toRegex(), "")
                .replace(Regex("\\d+\\s*(小时|h|分钟|min|分)"), "")
                .trim('，', ',', '。', ' ', '约')
            if (title.isBlank()) null else ParsedTask(title = title, durationMinutes = duration)
        }
    }

    private fun parseDirectSchedule(text: String): ParsedScheduleItem? {
        val title = text
            .replace(Regex("明天|后天|大后天|今天|每周|提前\\d+分钟"), "")
            .replace(timePattern.toRegex(), "")
            .replace(durationPattern.toRegex(), "")
            .trim('，', ',', '。', ' ')
            .ifBlank { "日程" }

        val date = when {
            text.contains("后天") -> LocalDate.now(zoneId).plusDays(2)
            text.contains("明天") -> LocalDate.now(zoneId).plusDays(1)
            text.contains("今天") -> LocalDate.now(zoneId)
            else -> LocalDate.now(zoneId).plusDays(1)
        }

        val time = extractTime(text) ?: LocalTime.of(9, 0)
        val start = LocalDateTime.of(date, time).atZone(zoneId).toInstant().toString()
        val duration = extractDuration(text) ?: 60
        val remind = Regex("提前(\\d+)分钟").find(text)?.groupValues?.get(1)?.toIntOrNull() ?: 10
        val repeat = when {
            text.contains("每周") || text.contains("每天") -> if (text.contains("每周")) "weekly" else "daily"
            else -> "none"
        }

        return ParsedScheduleItem(
            title = title,
            startIso = start,
            durationMinutes = duration,
            remindBeforeMinutes = remind,
            repeat = repeat
        )
    }

    private fun extractDuration(text: String): Int? {
        val matcher = durationPattern.matcher(text)
        if (!matcher.find()) return null
        val value = matcher.group(1)?.toIntOrNull() ?: return null
        val unit = matcher.group(2)
        return if (unit == "小时" || unit == "h") value * 60 else value
    }

    private fun extractTime(text: String): LocalTime? {
        val matcher = timePattern.matcher(text)
        if (!matcher.find()) {
            if (text.contains("下午")) return LocalTime.of(15, 0)
            if (text.contains("上午") || text.contains("早上")) return LocalTime.of(9, 0)
            if (text.contains("晚上")) return LocalTime.of(20, 0)
            return null
        }
        var hour = matcher.group(1)?.toIntOrNull() ?: return null
        val minute = matcher.group(2)?.toIntOrNull() ?: 0
        if (text.contains("下午") || text.contains("晚上")) {
            if (hour in 1..11) hour += 12
        }
        return LocalTime.of(hour.coerceIn(0, 23), minute.coerceIn(0, 59))
    }
}
