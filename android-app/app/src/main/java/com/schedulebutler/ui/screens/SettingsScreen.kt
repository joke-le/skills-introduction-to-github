package com.schedulebutler.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.schedulebutler.ui.MainUiState
import com.schedulebutler.util.UserPreferences

@Composable
fun SettingsScreen(
    state: MainUiState,
    onSave: (UserPreferences) -> Unit
) {
    var prefs by remember(state.preferences) { mutableStateOf(state.preferences) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("设置", style = MaterialTheme.typography.headlineSmall)
        Text(
            "联网仅用于理解你说的话。日程数据保存在本机。",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
        )

        OutlinedTextField(
            value = prefs.apiKey,
            onValueChange = { prefs = prefs.copy(apiKey = it) },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("DeepSeek API Key") },
            visualTransformation = PasswordVisualTransformation(),
            singleLine = true
        )
        OutlinedTextField(
            value = prefs.apiBaseUrl,
            onValueChange = { prefs = prefs.copy(apiBaseUrl = it) },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("API 地址") },
            singleLine = true
        )
        OutlinedTextField(
            value = prefs.model,
            onValueChange = { prefs = prefs.copy(model = it) },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("模型名称") },
            singleLine = true
        )

        Text("作息偏好", style = MaterialTheme.typography.titleMedium)
        NumberField("起床（时）", prefs.wakeHour) { prefs = prefs.copy(wakeHour = it) }
        NumberField("睡觉（时）", prefs.sleepHour) { prefs = prefs.copy(sleepHour = it) }
        NumberField("午休开始（时）", prefs.lunchStartHour) { prefs = prefs.copy(lunchStartHour = it) }
        NumberField("午休结束（时）", prefs.lunchEndHour) { prefs = prefs.copy(lunchEndHour = it) }

        Spacer(modifier = Modifier.height(8.dp))
        Button(onClick = { onSave(prefs) }, modifier = Modifier.fillMaxWidth()) {
            Text("保存设置")
        }

        Text(
            "没有 API Key 时，会使用简单离线规则解析常见句式。",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
        )
    }
}

@Composable
private fun NumberField(label: String, value: Int, onChange: (Int) -> Unit) {
    OutlinedTextField(
        value = value.toString(),
        onValueChange = { text -> text.toIntOrNull()?.let(onChange) },
        modifier = Modifier.fillMaxWidth(),
        label = { Text(label) },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        singleLine = true
    )
}
