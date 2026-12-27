package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.data.ParentSettings
import com.example.model.LanguageMode
import com.example.ui.components.RoundNavButton
import com.example.ui.theme.KidPalette
import com.example.ui.theme.MeadowGreen
import com.example.ui.theme.MeadowGreenDark
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.SunnyOrange
import com.example.ui.theme.WarmCocoa

@Composable
fun ParentControlScreen(
    unlocked: Boolean,
    pinError: Boolean,
    pinChangeSuccess: Boolean,
    settings: ParentSettings,
    timeRemainingSeconds: Int?,
    onSubmitPin: (String) -> Unit,
    onClearPinError: () -> Unit,
    onChangePin: (String) -> Unit,
    onUpdateSettings: ((ParentSettings) -> ParentSettings) -> Unit,
    onUpdateTimeLimit: (Int) -> Unit,
    onSetVolume: (Float) -> Unit,
    onPreviewVolume: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler(onBack = onBack)

    if (!unlocked) {
        ParentPinGateView(
            pinError = pinError,
            onSubmitPin = onSubmitPin,
            onClearError = onClearPinError,
            onBack = onBack,
            modifier = modifier,
        )
    } else {
        ParentDashboardView(
            settings = settings,
            pinChangeSuccess = pinChangeSuccess,
            timeRemainingSeconds = timeRemainingSeconds,
            onChangePin = onChangePin,
            onUpdateSettings = onUpdateSettings,
            onUpdateTimeLimit = onUpdateTimeLimit,
            onSetVolume = onSetVolume,
            onPreviewVolume = onPreviewVolume,
            onBack = onBack,
            modifier = modifier,
        )
    }
}

@Composable
private fun ParentPinGateView(
    pinError: Boolean,
    onSubmitPin: (String) -> Unit,
    onClearError: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var entered by remember { mutableStateOf("") }

    fun pressDigit(d: String) {
        if (pinError) onClearError()
        if (entered.length < 4) {
            val next = entered + d
            entered = next
            if (next.length == 4) {
                onSubmitPin(next)
                entered = ""
            }
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(listOf(Color(0xFFEEF2FF), Color(0xFFFFF8EC)))
            ),
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp, vertical = 12.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                RoundNavButton(onClick = onBack, testTag = "pin_back_button")
                Spacer(Modifier.width(12.dp))
                Text("Parent Control", style = MaterialTheme.typography.headlineLarge, color = WarmCocoa)
            }

            Spacer(Modifier.weight(0.6f))

            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(72.dp)
                    .clip(CircleShape)
                    .background(KidPalette.GrapePurple),
            ) {
                Icon(Icons.Rounded.Lock, contentDescription = null, tint = Color.White, modifier = Modifier.size(36.dp))
            }

            Spacer(Modifier.height(14.dp))
            Text(
                text = "Enter 4-Digit Parent PIN",
                style = MaterialTheme.typography.headlineMedium,
                color = WarmCocoa,
                textAlign = TextAlign.Center,
            )
            Text(
                text = "माता-पिता की सेटिंग (Default PIN: 1234)",
                style = MaterialTheme.typography.bodyMedium,
                color = WarmCocoa.copy(alpha = 0.65f),
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 4.dp),
            )

            Spacer(Modifier.height(20.dp))

            // 4 PIN Dots
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                repeat(4) { i ->
                    val filled = i < entered.length
                    Box(
                        modifier = Modifier
                            .size(20.dp)
                            .clip(CircleShape)
                            .background(
                                when {
                                    pinError -> KidPalette.CoralRed
                                    filled -> KidPalette.GrapePurple
                                    else -> Color.White
                                }
                            )
                            .border(2.5.dp, if (pinError) KidPalette.CoralRed else KidPalette.GrapePurple, CircleShape),
                    )
                }
            }

            if (pinError) {
                Text(
                    text = "Wrong PIN! Try again (Default: 1234)",
                    style = MaterialTheme.typography.labelLarge.copy(color = KidPalette.CoralRed),
                    modifier = Modifier.padding(top = 10.dp),
                )
            }

            Spacer(Modifier.height(26.dp))

            val rows = listOf(
                listOf("1", "2", "3"),
                listOf("4", "5", "6"),
                listOf("7", "8", "9"),
                listOf("C", "0", "⌫"),
            )
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                rows.forEach { row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(18.dp)) {
                        row.forEach { key ->
                            Surface(
                                onClick = {
                                    when (key) {
                                        "C" -> { entered = ""; onClearError() }
                                        "⌫" -> if (entered.isNotEmpty()) entered = entered.dropLast(1)
                                        else -> pressDigit(key)
                                    }
                                },
                                shape = CircleShape,
                                color = if (key == "C" || key == "⌫") Color(0xFFFFEDE8) else Color.White,
                                shadowElevation = 4.dp,
                                modifier = Modifier
                                    .size(72.dp)
                                    .testTag("pin_key_$key"),
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    if (key == "⌫") {
                                        Icon(Icons.AutoMirrored.Rounded.Backspace, contentDescription = "Backspace", tint = WarmCocoa)
                                    } else {
                                        Text(
                                            text = key,
                                            style = MaterialTheme.typography.headlineLarge.copy(
                                                fontSize = 24.sp,
                                                color = WarmCocoa,
                                            ),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.weight(1f))
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ParentDashboardView(
    settings: ParentSettings,
    pinChangeSuccess: Boolean,
    timeRemainingSeconds: Int?,
    onChangePin: (String) -> Unit,
    onUpdateSettings: ((ParentSettings) -> ParentSettings) -> Unit,
    onUpdateTimeLimit: (Int) -> Unit,
    onSetVolume: (Float) -> Unit,
    onPreviewVolume: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val osMicGranted = ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) ==
        PackageManager.PERMISSION_GRANTED
    var showChangePinDialog by remember { mutableStateOf(false) }
    var newPinInput by remember { mutableStateOf("") }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFF6F4EE))
            .statusBarsPadding()
            .navigationBarsPadding(),
    ) {
        // Header
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White)
                .padding(horizontal = 16.dp, vertical = 12.dp),
        ) {
            RoundNavButton(onClick = onBack, testTag = "parent_done_button")
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text("Parent Control", style = MaterialTheme.typography.headlineLarge, color = WarmCocoa)
                Text("माता-पिता की सुरक्षा सेटिंग", style = MaterialTheme.typography.bodyMedium, color = WarmCocoa.copy(alpha = 0.65f))
            }
            Surface(
                onClick = { showChangePinDialog = true },
                shape = RoundedCornerShape(18.dp),
                color = KidPalette.SoftPurpleCard,
                modifier = Modifier.height(48.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 12.dp),
                ) {
                    Icon(Icons.Rounded.Key, contentDescription = "Change PIN", tint = KidPalette.GrapePurple, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("PIN", style = MaterialTheme.typography.labelLarge, color = KidPalette.GrapePurple)
                }
            }
        }

        Column(
            verticalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
        ) {
            if (pinChangeSuccess) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = Color(0xFFDCFCE7),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        "PIN updated successfully!",
                        style = MaterialTheme.typography.titleMedium.copy(color = MeadowGreenDark),
                        modifier = Modifier.padding(12.dp),
                    )
                }
            }

            // Voice Repeat & Microphone Card
            SettingsCard(title = "Voice Repeat & Mic • आवाज रिपीट", icon = Icons.Rounded.Mic, tint = KidPalette.BerryPink) {
                ToggleRow(
                    label = "Voice Repeat (ON/OFF)",
                    sub = "Allows child to hear voice in cute cartoon pitch",
                    checked = settings.voiceRepeatEnabled,
                    onCheckedChange = { v -> onUpdateSettings { it.copy(voiceRepeatEnabled = v) } },
                )
                HorizontalDivider(color = Color(0xFFF0E6D8))
                ToggleRow(
                    label = "Allow Microphone Permission",
                    sub = if (osMicGranted) "Android Mic: Granted" else "Android Mic: Ask on tap",
                    checked = settings.micAllowedByParent,
                    onCheckedChange = { v -> onUpdateSettings { it.copy(micAllowedByParent = v) } },
                )
                HorizontalDivider(color = Color(0xFFF0E6D8))
                Text(
                    "Repeat Count (रिपीट की संख्या): ${settings.repeatCount}×",
                    style = MaterialTheme.typography.titleMedium,
                    color = WarmCocoa,
                    modifier = Modifier.padding(top = 8.dp, bottom = 6.dp),
                )
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    listOf(1, 2, 3).forEach { count ->
                        val selected = settings.repeatCount == count
                        Surface(
                            onClick = { onUpdateSettings { it.copy(repeatCount = count) } },
                            shape = RoundedCornerShape(16.dp),
                            color = if (selected) KidPalette.BerryPink else Color(0xFFF6EFE6),
                            modifier = Modifier.weight(1f).height(48.dp).testTag("repeat_count_$count"),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    "$count Time${if (count > 1) "s" else ""}",
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        color = if (selected) Color.White else WarmCocoa,
                                    ),
                                )
                            }
                        }
                    }
                }
            }

            // Volume & Language Card
            SettingsCard(title = "Sound & Language • आवाज और भाषा", icon = Icons.Rounded.VolumeUp, tint = SunnyOrange) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                    Text(
                        "Volume: ${(settings.volume * 100).toInt()}%",
                        style = MaterialTheme.typography.titleMedium,
                        color = WarmCocoa,
                        modifier = Modifier.weight(1f),
                    )
                    TextButton(onClick = onPreviewVolume) { Text("Test Sound") }
                }
                Slider(
                    value = settings.volume,
                    onValueChange = onSetVolume,
                    colors = SliderDefaults.colors(
                        thumbColor = SunnyOrange,
                        activeTrackColor = SunnyOrange,
                    ),
                    modifier = Modifier.fillMaxWidth().testTag("volume_slider"),
                )
                HorizontalDivider(color = Color(0xFFF0E6D8))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(top = 8.dp, bottom = 6.dp),
                ) {
                    Icon(Icons.Rounded.Translate, contentDescription = null, tint = SkyBlue, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Language Mode (भाषा)", style = MaterialTheme.typography.titleMedium, color = WarmCocoa)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    LanguageMode.entries.forEach { mode ->
                        val selected = settings.languageMode == mode
                        Surface(
                            onClick = { onUpdateSettings { it.copy(languageMode = mode) } },
                            shape = RoundedCornerShape(16.dp),
                            color = if (selected) SkyBlue else Color(0xFFF6EFE6),
                            modifier = Modifier.weight(1f).height(48.dp),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    mode.labelEn,
                                    style = MaterialTheme.typography.labelLarge.copy(color = if (selected) Color.White else WarmCocoa),
                                )
                            }
                        }
                    }
                }
            }

            // Play Time Limit Card
            SettingsCard(title = "Play Time Limit • खेलने का समय", icon = Icons.Rounded.Timer, tint = SkyBlue) {
                if (timeRemainingSeconds != null) {
                    val m = timeRemainingSeconds / 60
                    val s = timeRemainingSeconds % 60
                    Text(
                        "Time Remaining: %d:%02d".format(m, s),
                        style = MaterialTheme.typography.titleMedium.copy(color = SkyBlue),
                        modifier = Modifier.padding(bottom = 8.dp),
                    )
                }
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    listOf(0 to "Off", 10 to "10m", 20 to "20m", 30 to "30m", 45 to "45m", 60 to "60m").forEach { (mins, label) ->
                        val selected = settings.playTimeLimitMinutes == mins
                        Surface(
                            onClick = { onUpdateTimeLimit(mins) },
                            shape = RoundedCornerShape(16.dp),
                            color = if (selected) SkyBlue else Color(0xFFF6EFE6),
                            modifier = Modifier.height(48.dp).testTag("time_limit_$mins"),
                        ) {
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 16.dp)) {
                                Text(
                                    label,
                                    style = MaterialTheme.typography.labelLarge.copy(color = if (selected) Color.White else WarmCocoa),
                                )
                            }
                        }
                    }
                }
            }

            // All Game Feature Switches
            SettingsCard(title = "Feature Controls • सभी फीचर ON/OFF", icon = Icons.Rounded.Shield, tint = MeadowGreen) {
                ToggleRow("Touch Reactions (टच रिएक्शन)", "Head, belly, feet funny responses", settings.touchReactionsEnabled) { v -> onUpdateSettings { it.copy(touchReactionsEnabled = v) } }
                ToggleRow("Animal Quiz (जानवर पहचानो)", "Picture name guessing game", settings.quizEnabled) { v -> onUpdateSettings { it.copy(quizEnabled = v) } }
                ToggleRow("Guess the Sound (आवाज पहचानो)", "Sound recognition game", settings.guessSoundEnabled) { v -> onUpdateSettings { it.copy(guessSoundEnabled = v) } }
                ToggleRow("Baby Animal Mode (छोटे जानवर)", "Cute baby voices & sizes", settings.babyModeEnabled) { v -> onUpdateSettings { it.copy(babyModeEnabled = v) } }
                ToggleRow("Animal Dance (डांस मोड)", "Music & dance animations", settings.danceEnabled) { v -> onUpdateSettings { it.copy(danceEnabled = v) } }
                ToggleRow("Talking Parrot (बोलने वाला तोता)", "Voice repeat parrot stage", settings.talkingParrotEnabled) { v -> onUpdateSettings { it.copy(talkingParrotEnabled = v) } }
                ToggleRow("Animal Feeding (खाना खिलाएं)", "Interactive snack feeding", settings.feedingEnabled) { v -> onUpdateSettings { it.copy(feedingEnabled = v) } }
                ToggleRow("Animal Sleep Mode (सोना और खर्राटे)", "Cozy night forest & snore", settings.sleepModeEnabled) { v -> onUpdateSettings { it.copy(sleepModeEnabled = v) } }
                ToggleRow("Animal Friends (सभी दोस्त)", "Group playground scene", settings.friendsEnabled) { v -> onUpdateSettings { it.copy(friendsEnabled = v) } }
                ToggleRow("Insect World (कीड़े की दुनिया)", "Butterfly, Ant & Bee garden", settings.insectWorldEnabled) { v -> onUpdateSettings { it.copy(insectWorldEnabled = v) } }
            }

            // Child Privacy Promise Card
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = Color(0xFFE7F9EE),
                modifier = Modifier.fillMaxWidth().border(1.5.dp, MeadowGreen, RoundedCornerShape(22.dp)),
            ) {
                Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.Top) {
                    Icon(Icons.Rounded.Shield, contentDescription = null, tint = MeadowGreenDark, modifier = Modifier.size(26.dp))
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text("Child Safety & Privacy Promise", style = MaterialTheme.typography.titleMedium, color = MeadowGreenDark)
                        Spacer(Modifier.height(4.dp))
                        Text(
                            "• Zero ads & 100% offline animal sounds.\n• Child voice recordings stay ONLY in temporary device RAM and are never saved to disk or uploaded anywhere.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = WarmCocoa,
                        )
                    }
                }
            }

            // Developer Information Card (Exact details requested by user)
            SettingsCard(title = "Developer Information • निर्माता", icon = Icons.Rounded.Person, tint = KidPalette.GrapePurple) {
                InfoRow(Icons.Rounded.Person, "Developer Name", "Santosh Kumar")
                Spacer(Modifier.height(8.dp))
                InfoRow(Icons.Rounded.Email, "Email", "santosh96086@gmail.com")
                Spacer(Modifier.height(8.dp))
                InfoRow(Icons.Rounded.Phone, "Mobile", "9798968971")
            }

            Spacer(Modifier.height(24.dp))
        }
    }

    if (showChangePinDialog) {
        AlertDialog(
            onDismissRequest = { showChangePinDialog = false },
            title = { Text("Set New 4-Digit PIN") },
            text = {
                OutlinedTextField(
                    value = newPinInput,
                    onValueChange = { if (it.length <= 4 && it.all(Char::isDigit)) newPinInput = it },
                    label = { Text("4 Digits") },
                    singleLine = true,
                )
            },
            confirmButton = {
                Button(
                    enabled = newPinInput.length == 4,
                    onClick = {
                        onChangePin(newPinInput)
                        newPinInput = ""
                        showChangePinDialog = false
                    },
                ) {
                    Text("Save PIN")
                }
            },
            dismissButton = {
                TextButton(onClick = { showChangePinDialog = false }) { Text("Cancel") }
            },
        )
    }
}

@Composable
private fun SettingsCard(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    tint: Color,
    content: @Composable () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = Color.White,
        shadowElevation = 3.dp,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(bottom = 10.dp)) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.size(34.dp).clip(RoundedCornerShape(10.dp)).background(tint.copy(alpha = 0.16f)),
                ) {
                    Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(20.dp))
                }
                Spacer(Modifier.width(10.dp))
                Text(title, style = MaterialTheme.typography.titleLarge, color = WarmCocoa)
            }
            content()
        }
    }
}

@Composable
private fun ToggleRow(
    label: String,
    sub: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(vertical = 8.dp),
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(label, style = MaterialTheme.typography.titleMedium, color = WarmCocoa)
            Text(sub, style = MaterialTheme.typography.bodyMedium, color = WarmCocoa.copy(alpha = 0.65f))
        }
        Spacer(Modifier.width(8.dp))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = MeadowGreen),
        )
    }
}

@Composable
private fun InfoRow(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, value: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, contentDescription = null, tint = KidPalette.GrapePurple, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(10.dp))
        Column {
            Text(label, style = MaterialTheme.typography.labelMedium, color = WarmCocoa.copy(alpha = 0.65f))
            Text(value, style = MaterialTheme.typography.titleMedium, color = WarmCocoa)
        }
    }
}
