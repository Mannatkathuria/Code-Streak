package com.codetracker.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.codetracker.data.models.UserSettings
import com.codetracker.ui.theme.*
import com.codetracker.ui.viewmodel.MainViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    viewModel: MainViewModel,
    onBack: () -> Unit
) {
    val settings by viewModel.settings.collectAsState()
    val focusManager = LocalFocusManager.current

    var cfHandle by remember(settings.codeforcesHandle) { mutableStateOf(settings.codeforcesHandle) }
    var lcUsername by remember(settings.leetcodeUsername) { mutableStateOf(settings.leetcodeUsername) }
    var notificationsEnabled by remember(settings.notificationsEnabled) { mutableStateOf(settings.notificationsEnabled) }
    var notifyStart by remember(settings.notifyHourStart) { mutableStateOf(settings.notifyHourStart.toFloat()) }
    var notifyEnd by remember(settings.notifyHourEnd) { mutableStateOf(settings.notifyHourEnd.toFloat()) }

    fun saveAndRefresh() {
        viewModel.saveSettings(UserSettings(
            codeforcesHandle = cfHandle.trim(),
            leetcodeUsername = lcUsername.trim(),
            notificationsEnabled = notificationsEnabled,
            notifyHourStart = notifyStart.toInt(),
            notifyHourEnd = notifyEnd.toInt()
        ))
        viewModel.refreshStats()
        focusManager.clearFocus()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text("SETTINGS", style = MaterialTheme.typography.titleLarge,
                        color = TextPrimary, letterSpacing = 3.sp, fontWeight = FontWeight.Black)
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, "Back", tint = TextSecondary)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Background)
            )
        },
        containerColor = Background,
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { saveAndRefresh(); onBack() },
                containerColor = NeonCyan,
                contentColor = Background,
                icon = { Icon(Icons.Default.Check, "Save") },
                text = { Text("SAVE & REFRESH", fontWeight = FontWeight.Bold, letterSpacing = 1.sp) }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            SettingSection(title = "PROFILES", accentColor = NeonCyan) {
                StyledTextField(
                    value = cfHandle,
                    onValueChange = { cfHandle = it },
                    label = "Codeforces Handle",
                    placeholder = "e.g. tourist",
                    leadingIcon = { Text("⚡", fontSize = 18.sp) },
                    accentColor = CodeforcesBlue
                )
                Spacer(Modifier.height(12.dp))
                StyledTextField(
                    value = lcUsername,
                    onValueChange = { lcUsername = it },
                    label = "LeetCode Username",
                    placeholder = "e.g. neetcode",
                    leadingIcon = { Text("🧩", fontSize = 18.sp) },
                    accentColor = LeetCodeOrange,
                    imeAction = ImeAction.Done,
                    onDone = { focusManager.clearFocus() }
                )
            }

            SettingSection(title = "NOTIFICATIONS", accentColor = NeonPurple) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Hourly Reminders", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                        Text("Notify until challenge is done", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    }
                    Switch(
                        checked = notificationsEnabled,
                        onCheckedChange = { notificationsEnabled = it },
                        colors = SwitchDefaults.colors(checkedThumbColor = Background, checkedTrackColor = NeonCyan)
                    )
                }

                if (notificationsEnabled) {
                    Spacer(Modifier.height(16.dp))
                    TimeRangeSlider("Notify From", notifyStart, { notifyStart = it }, 6f..23f, NeonPurple)
                    Spacer(Modifier.height(12.dp))
                    TimeRangeSlider("Notify Until", notifyEnd, { notifyEnd = it }, 6f..23f, NeonPink)
                    Spacer(Modifier.height(8.dp))
                    Box(
                        Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp))
                            .background(NeonPurple.copy(alpha = 0.1f)).padding(12.dp)
                    ) {
                        Text(
                            "You'll receive hourly reminders from ${notifyStart.toInt()}:00 to ${notifyEnd.toInt()}:00 until you complete today's challenge.",
                            style = MaterialTheme.typography.bodySmall, color = TextSecondary
                        )
                    }
                }
            }

            SettingSection(title = "HOME SCREEN WIDGETS", accentColor = NeonGreen) {
                WidgetInstructionCard("🔥", "Streak Widget (2×2)",
                    "Shows live streaks for both platforms. Long-press home → Widgets → Code Tracker → Streak Widget")
                Spacer(Modifier.height(8.dp))
                WidgetInstructionCard("📊", "Stats Widget (4×2)",
                    "Shows today's completion + total solved. Long-press home → Widgets → Code Tracker → Stats Widget")
            }

            Spacer(Modifier.height(80.dp))
        }
    }
}

@Composable
fun SettingSection(title: String, accentColor: Color, content: @Composable ColumnScope.() -> Unit) {
    Column {
        Text(title, style = MaterialTheme.typography.labelLarge, color = accentColor, letterSpacing = 2.sp)
        Spacer(Modifier.height(12.dp))
        Box(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(Surface1)
                .border(1.dp, accentColor.copy(alpha = 0.25f), RoundedCornerShape(20.dp)).padding(20.dp)
        ) {
            Column(content = content)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StyledTextField(
    value: String, onValueChange: (String) -> Unit, label: String, placeholder: String,
    leadingIcon: @Composable () -> Unit, accentColor: Color,
    imeAction: ImeAction = ImeAction.Next, onDone: (() -> Unit)? = null
) {
    OutlinedTextField(
        value = value, onValueChange = onValueChange,
        label = { Text(label, color = accentColor) },
        placeholder = { Text(placeholder, color = TextMuted) },
        leadingIcon = leadingIcon,
        modifier = Modifier.fillMaxWidth(),
        keyboardOptions = KeyboardOptions(imeAction = imeAction),
        keyboardActions = KeyboardActions(onDone = { onDone?.invoke() }),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = accentColor, unfocusedBorderColor = Border,
            focusedTextColor = TextPrimary, unfocusedTextColor = TextPrimary,
            cursorColor = accentColor, focusedContainerColor = Surface2, unfocusedContainerColor = Surface2
        ),
        shape = RoundedCornerShape(12.dp), singleLine = true
    )
}

@Composable
fun TimeRangeSlider(label: String, value: Float, onValueChange: (Float) -> Unit,
                    range: ClosedFloatingPointRange<Float>, color: Color) {
    Column {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
            Text("${value.toInt()}:00", style = MaterialTheme.typography.bodyMedium, color = color, fontWeight = FontWeight.Bold)
        }
        Slider(value = value, onValueChange = onValueChange, valueRange = range,
            steps = ((range.endInclusive - range.start).toInt() - 1),
            colors = SliderDefaults.colors(thumbColor = color, activeTrackColor = color, inactiveTrackColor = Surface3))
    }
}

@Composable
fun WidgetInstructionCard(emoji: String, title: String, description: String) {
    Row(
        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp))
            .background(Surface2).padding(14.dp), verticalAlignment = Alignment.Top
    ) {
        Text(emoji, fontSize = 24.sp)
        Spacer(Modifier.width(12.dp))
        Column {
            Text(title, style = MaterialTheme.typography.titleMedium, color = TextPrimary, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(4.dp))
            Text(description, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
        }
    }
}
