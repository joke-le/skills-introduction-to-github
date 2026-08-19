package com.schedulebutler.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.schedulebutler.ui.MainUiState
import com.schedulebutler.ui.PendingPlanUi
import java.text.DateFormat
import java.util.Date

@Composable
fun PlansScreen(
    state: MainUiState,
    onConfirm: (Long) -> Unit,
    onDelete: (Long) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text("待确认", style = MaterialTheme.typography.headlineSmall)
        Text(
            "确认后才会写入日程并到点提醒",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
        )
        Spacer(modifier = Modifier.height(12.dp))

        if (state.pendingPlans.isEmpty()) {
            Text(
                "暂无待确认计划。在「对话」页说出你的安排即可。",
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
            )
            return
        }

        LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            items(state.pendingPlans) { plan ->
                PlanCard(plan, onConfirm, onDelete)
            }
        }
    }
}

@Composable
private fun PlanCard(
    plan: PendingPlanUi,
    onConfirm: (Long) -> Unit,
    onDelete: (Long) -> Unit
) {
    Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp)) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(plan.summary, style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(8.dp))
            plan.items.forEach { item ->
                if (item.manual) {
                    Text("⚠️ ${item.title}（${item.durationMinutes} 分钟）— 无空档，需手动安排")
                } else {
                    Text(
                        "• ${formatTime(item.startTimeMillis)} - ${formatTime(item.endTimeMillis)}  ${item.title}"
                    )
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = { onConfirm(plan.id) }) {
                    Text("确认执行")
                }
                OutlinedButton(onClick = { onDelete(plan.id) }) {
                    Text("丢弃")
                }
            }
        }
    }
}

private fun formatTime(millis: Long): String {
    if (millis <= 0L) return "--:--"
    return DateFormat.getTimeInstance(DateFormat.SHORT).format(Date(millis))
}
