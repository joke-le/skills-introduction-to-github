package com.schedulebutler

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.schedulebutler.ui.MainViewModel
import com.schedulebutler.ui.screens.ChatScreen
import com.schedulebutler.ui.screens.PlansScreen
import com.schedulebutler.ui.screens.ScheduleScreen
import com.schedulebutler.ui.screens.SettingsScreen
import com.schedulebutler.ui.theme.ScheduleButlerTheme
import com.schedulebutler.util.SpeechHelper

class MainActivity : ComponentActivity() {

    private val viewModel: MainViewModel by viewModels()
    private lateinit var speechHelper: SpeechHelper

    private val speechLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val data = result.data
        val matches = data?.getStringArrayListExtra(android.speech.RecognizerIntent.EXTRA_RESULTS)
        val text = matches?.firstOrNull().orEmpty()
        if (text.isNotBlank()) {
            viewModel.updateInput(text)
            viewModel.sendMessage(text)
        }
    }

    private val permissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { /* no-op */ }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        speechHelper = SpeechHelper(this)
        requestRuntimePermissions()

        setContent {
            ScheduleButlerTheme {
                val state by viewModel.uiState.collectAsStateWithLifecycle()
                ScheduleButlerApp(
                    state = state,
                    onInputChange = viewModel::updateInput,
                    onSend = viewModel::sendMessage,
                    onVoiceClick = { startVoiceInput() },
                    onConfirmPlan = viewModel::confirmPlan,
                    onDeletePlan = viewModel::deletePlan,
                    onDeleteSchedule = viewModel::deleteSchedule,
                    onSaveSettings = {
                        viewModel.savePreferences(it)
                        Toast.makeText(this, "设置已保存", Toast.LENGTH_SHORT).show()
                    }
                )
            }
        }
    }

    private fun requestRuntimePermissions() {
        val permissions = mutableListOf(Manifest.permission.RECORD_AUDIO)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            permissions += Manifest.permission.POST_NOTIFICATIONS
        }
        val missing = permissions.filter {
            ContextCompat.checkSelfPermission(this, it) != PackageManager.PERMISSION_GRANTED
        }
        if (missing.isNotEmpty()) {
            permissionLauncher.launch(missing.toTypedArray())
        }
    }

    private fun startVoiceInput() {
        if (!speechHelper.isAvailable()) {
            Toast.makeText(this, "当前设备不支持语音识别", Toast.LENGTH_SHORT).show()
            return
        }
        speechLauncher.launch(speechHelper.createIntent("请说出你的安排"))
    }
}

@Composable
private fun ScheduleButlerApp(
    state: com.schedulebutler.ui.MainUiState,
    onInputChange: (String) -> Unit,
    onSend: () -> Unit,
    onVoiceClick: () -> Unit,
    onConfirmPlan: (Long) -> Unit,
    onDeletePlan: (Long) -> Unit,
    onDeleteSchedule: (com.schedulebutler.data.entity.ScheduleEntity) -> Unit,
    onSaveSettings: (com.schedulebutler.util.UserPreferences) -> Unit
) {
    var tab by remember { mutableIntStateOf(0) }
    val tabs = listOf("对话", "待确认", "日程", "设置")

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = tab == 0,
                    onClick = { tab = 0 },
                    icon = { Icon(Icons.Default.Chat, contentDescription = null) },
                    label = { Text(tabs[0]) }
                )
                NavigationBarItem(
                    selected = tab == 1,
                    onClick = { tab = 1 },
                    icon = { Icon(Icons.Default.CheckCircle, contentDescription = null) },
                    label = { Text(tabs[1]) }
                )
                NavigationBarItem(
                    selected = tab == 2,
                    onClick = { tab = 2 },
                    icon = { Icon(Icons.AutoMirrored.Filled.List, contentDescription = null) },
                    label = { Text(tabs[2]) }
                )
                NavigationBarItem(
                    selected = tab == 3,
                    onClick = { tab = 3 },
                    icon = { Icon(Icons.Default.Settings, contentDescription = null) },
                    label = { Text(tabs[3]) }
                )
            }
        }
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize().padding(padding)) {
            when (tab) {
                0 -> ChatScreen(state, onInputChange, onSend, onVoiceClick)
                1 -> PlansScreen(state, onConfirmPlan, onDeletePlan)
                2 -> ScheduleScreen(state, onDeleteSchedule)
                else -> SettingsScreen(state, onSaveSettings)
            }
        }
    }
}
