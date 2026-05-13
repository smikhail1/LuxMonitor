package com.mikhail.luxmonitor.feature_settings.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Router
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mikhail.luxmonitor.data.model.SettingsUiState
import com.mikhail.luxmonitor.data.repository.SettingsPrefs

@Composable
fun SettingsScreen() {
    val context = LocalContext.current
    val prefs = remember { SettingsPrefs(context) }

    var state by remember { mutableStateOf(SettingsUiState()) }
    var savedMessage by remember { mutableStateOf("Значення ще не збережені") }

    LaunchedEffect(Unit) {
        state = prefs.load()
        savedMessage = "Завантажено з памʼяті"
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        HeaderCard()

        ServerCard(
            state = state,
            onHostChange = { state = state.copy(serverHost = it) },
            onPortChange = { state = state.copy(serverPort = it) },
            onPollChange = { state = state.copy(pollIntervalMs = it) }
        )

        AlertsCard(
            state = state,
            onSoundChange = { state = state.copy(soundEnabled = it) },
            onWarnChange = { state = state.copy(loadWarningKw = it) },
            onCriticalChange = { state = state.copy(loadCriticalKw = it) },
            onLowVoltageChange = { state = state.copy(gridVoltageLow = it) },
            onHighVoltageChange = { state = state.copy(gridVoltageHigh = it) }
        )

        SaveCard(
            message = savedMessage,
            onSave = {
                prefs.save(state)
                savedMessage = "Налаштування збережено"
            }
        )
    }
}

@Composable
private fun HeaderCard() {
    Card(
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFF6F7F4)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconBubble {
                Icon(
                    imageVector = Icons.Default.Settings,
                    contentDescription = null,
                    tint = Color(0xFF5CB971)
                )
            }
            Spacer(modifier = Modifier.padding(6.dp))
            Column {
                Text(
                    text = "Налаштування",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF202522)
                )
                Text(
                    text = "Сервер, інтервал, звук і пороги",
                    fontSize = 13.sp,
                    color = Color(0xFF727A76)
                )
            }
        }
    }
}

@Composable
private fun ServerCard(
    state: SettingsUiState,
    onHostChange: (String) -> Unit,
    onPortChange: (String) -> Unit,
    onPollChange: (String) -> Unit
) {
    Card(
        shape = RoundedCornerShape(26.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            SectionTitle("Сервер", Icons.Default.Router)

            OutlinedTextField(
                value = state.serverHost,
                onValueChange = onHostChange,
                label = { Text("IP адреса сервера") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp)
            )

            OutlinedTextField(
                value = state.serverPort,
                onValueChange = onPortChange,
                label = { Text("Порт") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp)
            )

            OutlinedTextField(
                value = state.pollIntervalMs,
                onValueChange = onPollChange,
                label = { Text("Інтервал оновлення, мс") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp)
            )
        }
    }
}

@Composable
private fun AlertsCard(
    state: SettingsUiState,
    onSoundChange: (Boolean) -> Unit,
    onWarnChange: (String) -> Unit,
    onCriticalChange: (String) -> Unit,
    onLowVoltageChange: (String) -> Unit,
    onHighVoltageChange: (String) -> Unit
) {
    Card(
        shape = RoundedCornerShape(26.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            SectionTitle("Попередження", Icons.Default.Notifications)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Звук повідомлень",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color(0xFF202522)
                    )
                    Text(
                        text = "Увімкнути / вимкнути звук",
                        fontSize = 12.sp,
                        color = Color(0xFF78807C)
                    )
                }
                Switch(
                    checked = state.soundEnabled,
                    onCheckedChange = onSoundChange
                )
            }

            OutlinedTextField(
                value = state.loadWarningKw,
                onValueChange = onWarnChange,
                label = { Text("Попередження по навантаженню, кВт") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp)
            )

            OutlinedTextField(
                value = state.loadCriticalKw,
                onValueChange = onCriticalChange,
                label = { Text("Критичне навантаження, кВт") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp)
            )

            OutlinedTextField(
                value = state.gridVoltageLow,
                onValueChange = onLowVoltageChange,
                label = { Text("Нижній поріг напруги, В") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp)
            )

            OutlinedTextField(
                value = state.gridVoltageHigh,
                onValueChange = onHighVoltageChange,
                label = { Text("Верхній поріг напруги, В") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp)
            )
        }
    }
}

@Composable
private fun SaveCard(
    message: String,
    onSave: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(26.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFF6F7F4)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = message,
                color = Color(0xFF4A5B54),
                fontSize = 14.sp
            )

            Button(
                onClick = onSave,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF53B96A)
                )
            ) {
                Icon(
                    imageVector = Icons.Default.Save,
                    contentDescription = null
                )
                Spacer(modifier = Modifier.padding(4.dp))
                Text("Зберегти")
            }
        }
    }
}

@Composable
private fun SectionTitle(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        IconBubble {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = Color(0xFF5CB971)
            )
        }
        Spacer(modifier = Modifier.padding(6.dp))
        Text(
            text = title,
            fontSize = 18.sp,
            fontWeight = FontWeight.SemiBold,
            color = Color(0xFF202522)
        )
    }
}

@Composable
private fun IconBubble(
    content: @Composable () -> Unit
) {
    Box(
        modifier = Modifier
            .size(36.dp)
            .background(
                color = Color(0xFFEFF5EF),
                shape = CircleShape
            ),
        contentAlignment = Alignment.Center
    ) {
        content()
    }
}