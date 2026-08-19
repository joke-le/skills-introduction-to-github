package com.schedulebutler.domain

import com.schedulebutler.domain.model.LlmParseResult
import com.schedulebutler.domain.model.ParsedScheduleItem
import com.schedulebutler.domain.model.ParsedTask
import com.schedulebutler.network.DeepSeekClient
import org.json.JSONObject
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter

class LlmParser(
    private val client: DeepSeekClient = DeepSeekClient(),
    private val zoneId: ZoneId = ZoneId.systemDefault()
) {
    private val fallback = RuleParser(zoneId)

    suspend fun parse(
        userInput: String,
        apiKey: String,
        baseUrl: String,
        model: String,
        todaySchedulesSummary: String
    ): LlmParseResult {
        if (apiKey.isBlank()) {
            return fallback.parse(userInput)
        }

        val today = LocalDate.now(zoneId).format(DateTimeFormatter.ISO_LOCAL_DATE)
        val systemPrompt = """
            你是日程助手。当前时区 ${zoneId.id}，今天 $today。
            已有安排摘要：
            $todaySchedulesSummary

            只输出 JSON，不要 markdown，不要解释。格式：
            {
              "intent": "create_schedule" | "plan_tasks" | "chat",
              "reply": "给用户的中文回复",
              "range_days": 1,
              "schedules": [
                {
                  "title": "标题",
                  "start_iso": "2026-08-21T15:00:00+08:00 或 null",
                  "duration_minutes": 60,
                  "remind_before_minutes": 10,
                  "repeat": "none|daily|weekly",
                  "note": ""
                }
              ],
              "tasks": [
                {
                  "title": "任务名",
                  "duration_minutes": 60,
                  "priority": 1,
                  "preferred_period": "morning|afternoon|evening|any"
                }
              ]
            }

            规则：
            - 用户给出明确时间点（如周五下午3点开会）→ intent=create_schedule
            - 用户给出待办清单但没有具体时间点（如今天要做A、B、C）→ intent=plan_tasks
            - 用户说这周/多天的任务总量 → intent=plan_tasks，range_days 设为 7 或合适天数
            - priority: 1最高，3最低
            - 无法处理时用 intent=chat
        """.trimIndent()

        val response = client.chat(apiKey, baseUrl, model, systemPrompt, userInput)
        return response.fold(
            onSuccess = { content -> mapJson(content, fallback.parse(userInput)) },
            onFailure = { fallback.parse(userInput) }
        )
    }

    private fun mapJson(content: String, fallback: LlmParseResult): LlmParseResult {
        return try {
            val json = JSONObject(extractJson(content))
            val intent = json.optString("intent", "chat")
            val reply = json.optString("reply", "好的，我已经理解了。")

            when (intent) {
                "create_schedule" -> {
                    val schedules = json.optJSONArray("schedules") ?: return fallback
                    val items = buildList {
                        for (i in 0 until schedules.length()) {
                            val item = schedules.getJSONObject(i)
                            add(
                                ParsedScheduleItem(
                                    title = item.getString("title"),
                                    startIso = item.optString("start_iso").takeIf { it.isNotBlank() && it != "null" },
                                    durationMinutes = item.optInt("duration_minutes", 60),
                                    remindBeforeMinutes = item.optInt("remind_before_minutes", 10),
                                    repeat = item.optString("repeat", "none"),
                                    note = item.optString("note", "")
                                )
                            )
                        }
                    }
                    if (items.isEmpty()) fallback else LlmParseResult.CreateSchedules(items, reply)
                }

                "plan_tasks" -> {
                    val tasksJson = json.optJSONArray("tasks") ?: return fallback
                    val tasks = buildList {
                        for (i in 0 until tasksJson.length()) {
                            val item = tasksJson.getJSONObject(i)
                            add(
                                ParsedTask(
                                    title = item.getString("title"),
                                    durationMinutes = item.optInt("duration_minutes", 60),
                                    priority = item.optInt("priority", 2),
                                    preferredPeriod = item.optString("preferred_period", "any")
                                )
                            )
                        }
                    }
                    if (tasks.isEmpty()) fallback
                    else LlmParseResult.PlanTasks(
                        tasks = tasks,
                        rangeDays = json.optInt("range_days", 1).coerceIn(1, 14),
                        reply = reply
                    )
                }

                else -> LlmParseResult.Chat(reply)
            }
        } catch (_: Exception) {
            fallback
        }
    }

    private fun extractJson(content: String): String {
        val trimmed = content.trim()
        if (trimmed.startsWith("{")) return trimmed
        val start = trimmed.indexOf('{')
        val end = trimmed.lastIndexOf('}')
        if (start >= 0 && end > start) {
            return trimmed.substring(start, end + 1)
        }
        return trimmed
    }
}
