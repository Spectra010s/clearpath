package com.clearpath.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SmallFloatingActionButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.clearpath.ai.OnDeviceModelAvailability
import com.clearpath.navigation.RoutingProviderMode
import com.clearpath.settings.ClearPathSettings
import com.clearpath.ui.theme.AlertCoral
import com.clearpath.ui.theme.HighContrastSecondaryText
import com.clearpath.ui.theme.HighContrastText
import com.clearpath.ui.theme.ObsidianBorder
import com.clearpath.ui.theme.ObsidianSurface
import com.clearpath.ui.theme.ObsidianSurfaceElevated
import com.clearpath.ui.theme.ReadyEmerald
import com.clearpath.ui.theme.RestrainedCyan
import com.clearpath.ui.theme.WarmAmber
import com.clearpath.voice.GeminiLiveState
import com.clearpath.voice.LiveVoiceCatalog
import com.clearpath.voice.VoicePhase
import com.clearpath.voice.VoiceUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    settings: ClearPathSettings,
    voiceState: VoiceUiState,
    preferOnDevice: Boolean,
    routingMode: RoutingProviderMode,
    onSpeechRateChange: (Float) -> Unit,
    onTestVoice: () -> Unit,
    onContinuousConvoChange: (Boolean) -> Unit,
    onHapticsChange: (Boolean) -> Unit,
    onSceneWatchChange: (Boolean) -> Unit,
    onShowPreviewChange: (Boolean) -> Unit,
    onWakePhraseModeChange: (Boolean) -> Unit = {},
    onAutoListenOnOpenChange: (Boolean) -> Unit = {},
    onPreferOnDeviceChange: (Boolean) -> Unit,
    onDeviceModelState: OnDeviceModelUiState = OnDeviceModelUiState(),
    onRefreshOnDeviceModel: () -> Unit = {},
    onDownloadOnDeviceModel: () -> Unit = {},
    onSelectLiveVoice: (String) -> Unit = {},
    onSelectVoice: (String) -> Unit,
    onRoutingModeChange: (RoutingProviderMode) -> Unit,
    onSaveRoutingConfig: (String, String) -> Unit,
    onRerunOnboarding: () -> Unit = {},
    onPrimaryVoiceTap: () -> Unit = {},
    onEndSession: () -> Unit = {},
    modifier: Modifier = Modifier,
    liveState: GeminiLiveState = GeminiLiveState()
) {
    var orsKeyDraft by remember(settings.orsApiKey) { mutableStateOf(settings.orsApiKey) }
    var customUrlDraft by remember(settings.customRoutingBaseUrl) { mutableStateOf(settings.customRoutingBaseUrl) }
    var advancedRouting by remember { mutableStateOf(false) }

    Box(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            SettingsSection("Voice") {
                SettingsSurface {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        SettingsIcon(Icons.Rounded.GraphicEq)
                        Spacer(Modifier.width(12.dp))
                        Text(
                            text = "Speech speed",
                            style = MaterialTheme.typography.labelLarge,
                            color = HighContrastText,
                            modifier = Modifier.weight(1f).testTag("speech_rate_label")
                        )
                        Text(
                            text = "${"%.1f".format(settings.speechRate)}x",
                            style = MaterialTheme.typography.labelLarge,
                            color = WarmAmber
                        )
                    }
                    Slider(
                        value = settings.speechRate,
                        onValueChange = onSpeechRateChange,
                        valueRange = 0.6f..1.8f,
                        steps = 5,
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp).testTag("speech_rate_slider")
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        TextButton(
                            onClick = { onSpeechRateChange((settings.speechRate - 0.2f).coerceAtLeast(0.6f)) },
                            modifier = Modifier.weight(1f).testTag("slower_button")
                        ) { Text("Slower", color = HighContrastText) }
                        TextButton(
                            onClick = { onSpeechRateChange((settings.speechRate + 0.2f).coerceAtMost(1.8f)) },
                            modifier = Modifier.weight(1f).testTag("faster_button")
                        ) { Text("Faster", color = HighContrastText) }
                        Button(
                            onClick = onTestVoice,
                            colors = ButtonDefaults.buttonColors(containerColor = WarmAmber, contentColor = RestrainedCyan),
                            modifier = Modifier.weight(1f).heightIn(min = 44.dp).testTag("test_voice_button")
                        ) { Text("Test") }
                    }
                    SettingsDivider()
                    SettingsActionRow(
                        icon = Icons.Rounded.RecordVoiceOver,
                        title = "Live voice",
                        subtitle = settings.preferredLiveVoice,
                        testTag = "live_voice_cycle",
                        onClick = {
                            val voices = LiveVoiceCatalog.voices
                            val index = voices.indexOfFirst { it.name.equals(settings.preferredLiveVoice, ignoreCase = true) }
                            onSelectLiveVoice(voices[(index + 1) % voices.size].name)
                        }
                    )
                    if (voiceState.availableVoices.isNotEmpty()) {
                        SettingsDivider()
                        SettingsActionRow(
                            icon = Icons.Rounded.Mic,
                            title = "Offline voice",
                            subtitle = settings.preferredVoiceName.ifBlank { voiceState.availableVoices.first().displayLabel },
                            testTag = "offline_voice_cycle",
                            onClick = {
                                val voices = voiceState.availableVoices
                                val index = voices.indexOfFirst { it.name == settings.preferredVoiceName }
                                onSelectVoice(voices[(index + 1) % voices.size].name)
                            }
                        )
                    }
                }
            }

            SettingsSection("Feedback") {
                SettingsSurface {
                    SettingsToggleRow(
                        Icons.Rounded.Mic, "Keep listening", "After each reply",
                        settings.continuousConversation, onContinuousConvoChange, "continuous_convo_switch"
                    )
                    SettingsDivider()
                    SettingsToggleRow(
                        Icons.Rounded.VolumeUp, "Haptics", "Vibration cues",
                        settings.hapticsEnabled, onHapticsChange, "haptics_switch"
                    )
                    SettingsDivider()
                    SettingsToggleRow(
                        Icons.Rounded.CameraAlt, "Scene watch", "Light-change alerts",
                        settings.sceneWatchEnabled, onSceneWatchChange, "settings_scene_watch_switch"
                    )
                }
            }

            SettingsSection("Camera & Listening") {
                SettingsSurface {
                    SettingsToggleRow(
                        Icons.Rounded.Visibility, "Camera preview", "Show viewfinder",
                        settings.showCameraPreview, onShowPreviewChange, "settings_show_preview_switch"
                    )
                    SettingsDivider()
                    SettingsToggleRow(
                        Icons.Rounded.RecordVoiceOver, "Wake phrase", "Say ClearPath activate",
                        settings.wakePhraseModeEnabled, onWakePhraseModeChange, "wake_phrase_switch"
                    )
                    SettingsDivider()
                    SettingsToggleRow(
                        Icons.Rounded.GraphicEq, "Auto-listen", "Start listening on open",
                        settings.autoListenOnOpen, onAutoListenOnOpenChange, "auto_listen_on_open_switch"
                    )
                    SettingsDivider()
                    SettingsToggleRow(
                        Icons.Rounded.AutoAwesome, "On-device AI", "When supported",
                        preferOnDevice, onPreferOnDeviceChange, "prefer_on_device_switch"
                    )
                    if (preferOnDevice) {
                        SettingsDivider()
                        OnDeviceModelRow(
                            state = onDeviceModelState,
                            onRefresh = onRefreshOnDeviceModel,
                            onDownload = onDownloadOnDeviceModel
                        )
                    }
                }
            }

            SettingsSection("Navigation") {
                SettingsSurface {
                    SettingsActionRow(
                        icon = Icons.Rounded.Public,
                        title = "Routing provider",
                        subtitle = routingMode.label,
                        testTag = "routing_mode_${routingMode.name.lowercase()}",
                        onClick = {
                            val modes = RoutingProviderMode.entries
                            onRoutingModeChange(modes[(modes.indexOf(routingMode) + 1) % modes.size])
                        }
                    )
                    SettingsDivider()
                    SettingsActionRow(
                        icon = Icons.Rounded.KeyboardArrowRight,
                        title = "Advanced routing",
                        subtitle = if (advancedRouting) "Hide" else "API key and server URL",
                        testTag = "advanced_routing_button",
                        onClick = { advancedRouting = !advancedRouting }
                    )
                    if (advancedRouting) {
                        OutlinedTextField(
                            value = orsKeyDraft,
                            onValueChange = { orsKeyDraft = it },
                            label = { Text("OpenRouteService key") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp).testTag("ors_key_input")
                        )
                        OutlinedTextField(
                            value = customUrlDraft,
                            onValueChange = { customUrlDraft = it },
                            label = { Text("Custom OSRM URL") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp).testTag("custom_osrm_input")
                        )
                        Button(
                            onClick = { onSaveRoutingConfig(orsKeyDraft, customUrlDraft) },
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp).heightIn(min = 46.dp)
                                .testTag("save_routing_config_button")
                        ) { Text("Save") }
                    }
                }
            }

            SettingsSection("Setup") {
                SettingsSurface {
                    SettingsActionRow(
                        icon = Icons.Rounded.Replay,
                        title = "Re-run setup",
                        subtitle = null,
                        testTag = "rerun_onboarding_button",
                        onClick = onRerunOnboarding
                    )
                }
            }
        }

        Box(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp)
        ) {
            val active = liveState.isActive || liveState.isConnecting ||
                voiceState.isSessionActive || voiceState.phase == VoicePhase.SPEAKING ||
                voiceState.phase == VoicePhase.LISTENING || voiceState.phase == VoicePhase.PROCESSING
            if (active) {
                SmallFloatingActionButton(
                    onClick = onEndSession,
                    modifier = Modifier
                        .size(56.dp)
                        .align(Alignment.TopCenter)
                        .padding(bottom = 8.dp)
                        .testTag("end_session_button"),
                    containerColor = AlertCoral,
                    contentColor = RestrainedCyan
                ) {
                    Icon(Icons.Rounded.Stop, contentDescription = "End session")
                }
            }
            SmallFloatingActionButton(
                onClick = onPrimaryVoiceTap,
                modifier = Modifier
                    .size(76.dp)
                    .testTag("primary_voice_button"),
                containerColor = if (liveState.isActive) ReadyEmerald else WarmAmber,
                contentColor = RestrainedCyan
            ) {
                Icon(
                    imageVector = if (liveState.isActive) Icons.Rounded.GraphicEq else Icons.Rounded.Mic,
                    contentDescription = "Toggle voice",
                    modifier = Modifier.size(34.dp)
                )
            }
        }
    }
}

@Composable
private fun SettingsSection(title: String, content: @Composable ColumnScope.() -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelMedium,
            color = RestrainedCyan,
            modifier = Modifier.padding(start = 4.dp)
        )
        Column(content = content)
    }
}

@Composable
private fun SettingsSurface(content: @Composable ColumnScope.() -> Unit) {
    Surface(
        color = ObsidianSurface,
        border = BorderStroke(1.dp, ObsidianBorder),
        shape = MaterialTheme.shapes.medium
    ) {
        Column(content = content)
    }
}

@Composable
private fun SettingsDivider() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 60.dp)
            .height(1.dp)
            .background(ObsidianBorder.copy(alpha = 0.4f))
    )
}

@Composable
private fun SettingsIcon(icon: ImageVector) {
    Box(
        modifier = Modifier.size(32.dp).background(ObsidianSurfaceElevated, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, contentDescription = null, tint = RestrainedCyan, modifier = Modifier.size(16.dp))
    }
}

@Composable
private fun SettingsToggleRow(
    icon: ImageVector,
    title: String,
    subtitle: String?,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        SettingsIcon(icon)
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.labelLarge, color = HighContrastText)
            if (subtitle != null) {
                Text(
                    subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = HighContrastSecondaryText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.minimumInteractiveComponentSize().testTag(testTag)
        )
    }
}

@Composable
private fun SettingsActionRow(
    icon: ImageVector,
    title: String,
    subtitle: String?,
    testTag: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        SettingsIcon(icon)
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.labelLarge, color = HighContrastText)
            if (subtitle != null) {
                Text(
                    subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = HighContrastSecondaryText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        Icon(
            Icons.Rounded.KeyboardArrowRight,
            contentDescription = null,
            tint = HighContrastSecondaryText,
            modifier = Modifier.size(18.dp)
        )
    }
}

@Composable
private fun OnDeviceModelRow(
    state: OnDeviceModelUiState,
    onRefresh: () -> Unit,
    onDownload: () -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            SettingsIcon(Icons.Rounded.AutoAwesome)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    text = "Gemini Nano status",
                    style = MaterialTheme.typography.labelLarge,
                    color = HighContrastText
                )
                Text(
                    text = when {
                        state.isDownloading && state.downloadPercent != null ->
                            "Downloading ${state.downloadPercent} percent"
                        state.isDownloading -> "Downloading"
                        state.isChecking -> "Checking availability"
                        else -> state.message ?: "Checking availability"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = if (state.availability == OnDeviceModelAvailability.AVAILABLE) {
                        ReadyEmerald
                    } else {
                        HighContrastSecondaryText
                    }
                )
            }
        }
        Spacer(Modifier.height(8.dp))
        when (state.availability) {
            OnDeviceModelAvailability.DOWNLOADABLE -> Button(
                onClick = onDownload,
                colors = ButtonDefaults.buttonColors(
                    containerColor = WarmAmber,
                    contentColor = RestrainedCyan
                ),
                modifier = Modifier.fillMaxWidth().heightIn(min = 44.dp)
                    .testTag("download_on_device_model_button")
            ) { Text("Download on Wi-Fi") }

            OnDeviceModelAvailability.DOWNLOADING -> Button(
                onClick = {},
                enabled = false,
                modifier = Modifier.fillMaxWidth().heightIn(min = 44.dp)
                    .testTag("on_device_model_downloading_button")
            ) { Text("Downloading") }

            else -> Button(
                onClick = onRefresh,
                colors = ButtonDefaults.buttonColors(
                    containerColor = ObsidianSurfaceElevated,
                    contentColor = HighContrastText
                ),
                modifier = Modifier.fillMaxWidth().heightIn(min = 44.dp)
                    .testTag("refresh_on_device_model_button")
            ) { Text("Refresh status") }
        }
    }
}
