package com.schedulebutler.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.schedulebutler.ScheduleApp
import com.schedulebutler.data.entity.ScheduleEntity
import com.schedulebutler.domain.LlmParser
import com.schedulebutler.domain.ScheduleEngine
import com.schedulebutler.domain.model.LlmParseResult
import com.schedulebutler.domain.model.PlanItem
import com.schedulebutler.service.AlarmScheduler
import com.schedulebutler.util.UserPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.DateFormat
import java.util.Date
import java.util.concurrent.TimeUnit

data class ChatMessage(
    val role: String,
    val content: String
)

data class PendingPlanUi(
    val id: Long,
    val summary: String,
    val items: List<PlanItem>
)

data class MainUiState(
    val messages: List<ChatMessage> = emptyList(),
    val input: String = "",
    val isProcessing: Boolean = false,
    val pendingPlans: List<PendingPlanUi> = emptyList(),
    val schedules: List<ScheduleEntity> = emptyList(),
    val preferences: UserPreferences = UserPreferences(),
    val error: String? = null
)

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val app = application as ScheduleApp
    private val repository = app.repository
    private val preferencesStore = app.preferences
    private val llmParser = LlmParser()
    private val scheduleEngine = ScheduleEngine()
    private val alarmScheduler = AlarmScheduler(application)

    private val _messages = MutableStateFlow<List<ChatMessage>>(
        listOf(ChatMessage("assistant", "你好，我是你的日程管家。你可以直接说：\n• 明天下午3点开会\n• 今天要做：写报告2小时、买菜30分钟"))
    )
    private val _input = MutableStateFlow("")
    private val _isProcessing = MutableStateFlow(false)
    private val _error = MutableStateFlow<String?>(null)

    private val pendingPlansFlow = repository.observePendingPlans()
    private val schedulesFlow = repository.observeSchedules()
    private val preferencesFlow = preferencesStore.preferences

    val uiState: StateFlow<MainUiState> = combine(
        combine(_messages, _input, _isProcessing, _error) { messages, input, processing, error ->
            listOf(messages, input, processing, error)
        },
        combine(pendingPlansFlow, schedulesFlow, preferencesFlow) { pending, schedules, prefs ->
            Triple(pending, schedules, prefs)
        }
    ) { left, right ->
        @Suppress("UNCHECKED_CAST")
        val pendingEntities = right.first as List<com.schedulebutler.data.entity.PendingPlanEntity>
        MainUiState(
            messages = left[0] as List<ChatMessage>,
            input = left[1] as String,
            isProcessing = left[2] as Boolean,
            error = left[3] as String?,
            pendingPlans = pendingEntities.map {
                PendingPlanUi(
                    id = it.id,
                    summary = it.summary,
                    items = PlanItem.listFromJson(it.itemsJson)
                )
            },
            schedules = right.second as List<ScheduleEntity>,
            preferences = right.third as UserPreferences
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), MainUiState())

    fun updateInput(value: String) {
        _input.value = value
    }

    fun clearError() {
        _error.value = null
    }

    fun sendMessage(text: String = _input.value) {
        val content = text.trim()
        if (content.isEmpty() || _isProcessing.value) return

        viewModelScope.launch {
            _isProcessing.value = true
            _messages.update { it + ChatMessage("user", content) }
            _input.value = ""

            try {
                val prefs = uiState.value.preferences
                val summary = buildScheduleSummary()
                when (val result = llmParser.parse(content, prefs.apiKey, prefs.apiBaseUrl, prefs.model, summary)) {
                    is LlmParseResult.CreateSchedules -> handleCreateSchedules(result)
                    is LlmParseResult.PlanTasks -> handlePlanTasks(result, prefs)
                    is LlmParseResult.Chat -> appendAssistant(result.reply)
                    is LlmParseResult.Error -> appendAssistant(result.message)
                }
            } catch (e: Exception) {
                appendAssistant("处理失败：${e.message}")
                _error.value = e.message
            } finally {
                _isProcessing.value = false
            }
        }
    }

    private suspend fun handleCreateSchedules(result: LlmParseResult.CreateSchedules) {
        val items = result.items.mapNotNull { item ->
            val start = scheduleEngine.parsedIsoToMillis(item.startIso) ?: return@mapNotNull null
            val end = start + TimeUnit.MINUTES.toMillis(item.durationMinutes.toLong())
            PlanItem(
                title = item.title,
                startTimeMillis = start,
                endTimeMillis = end,
                durationMinutes = item.durationMinutes
            )
        }
        if (items.isEmpty()) {
            appendAssistant("请补充更明确的时间，例如：明天下午3点开会。")
            return
        }
        val summary = items.joinToString("、") { it.title }
        repository.insertPendingPlan(summary, items)
        val preview = items.joinToString("\n") {
            "• ${formatTime(it.startTimeMillis)}  ${it.title}"
        }
        appendAssistant("${result.reply}\n\n$preview\n\n请到「待确认」页确认。")
    }

    private suspend fun handlePlanTasks(result: LlmParseResult.PlanTasks, prefs: UserPreferences) {
        val existing = repository.getAllEnabledSchedules()
        val plan = scheduleEngine.buildPlan(
            tasks = result.tasks,
            existing = existing,
            preferences = prefs,
            rangeDays = result.rangeDays
        )
        if (plan.isEmpty()) {
            appendAssistant("没有解析到可排程的任务。")
            return
        }
        val summary = result.tasks.joinToString("、") { it.title }
        repository.insertPendingPlan(summary, plan)
        val preview = plan.joinToString("\n") { item ->
            if (item.manual) {
                "⚠️ ${item.title}（${item.durationMinutes}分钟）— 今日无空档，请手动安排"
            } else {
                val start = formatTime(item.startTimeMillis)
                val end = formatTime(item.endTimeMillis)
                "• $start-$end  ${item.title}"
            }
        }
        appendAssistant("${result.reply}\n\n建议计划：\n$preview\n\n请到「待确认」页查看并确认。")
    }

    fun confirmPlan(planId: Long) {
        viewModelScope.launch {
            val plan = repository.getPendingPlan(planId) ?: return@launch
            val items = PlanItem.listFromJson(plan.itemsJson).filter { !it.manual && it.startTimeMillis > 0 }
            if (items.isEmpty()) {
                _error.value = "没有可确认的安排"
                return@launch
            }
            for (item in items) {
                val entity = ScheduleEntity(
                    title = item.title,
                    startTimeMillis = item.startTimeMillis,
                    endTimeMillis = item.endTimeMillis,
                    remindBeforeMinutes = 10
                )
                val id = repository.insertSchedule(entity)
                alarmScheduler.schedule(entity.copy(id = id))
            }
            repository.deletePendingPlan(planId)
            appendAssistant("已确认 ${items.size} 条安排，到点会提醒你。")
        }
    }

    fun deletePlan(planId: Long) {
        viewModelScope.launch {
            repository.deletePendingPlan(planId)
        }
    }

    fun deleteSchedule(schedule: ScheduleEntity) {
        viewModelScope.launch {
            alarmScheduler.cancel(schedule.id)
            repository.deleteSchedule(schedule)
        }
    }

    fun savePreferences(preferences: UserPreferences) {
        viewModelScope.launch {
            preferencesStore.update { preferences }
        }
    }

    private fun appendAssistant(text: String) {
        _messages.update { it + ChatMessage("assistant", text) }
    }

    private suspend fun buildScheduleSummary(): String {
        val now = System.currentTimeMillis()
        val weekLater = now + TimeUnit.DAYS.toMillis(7)
        val items = repository.getSchedulesBetween(now, weekLater)
        if (items.isEmpty()) return "暂无安排"
        return items.joinToString("\n") {
            "${formatTime(it.startTimeMillis)} ${it.title}"
        }
    }

    private fun formatTime(millis: Long): String {
        return DateFormat.getDateTimeInstance(DateFormat.SHORT, DateFormat.SHORT).format(Date(millis))
    }
}
