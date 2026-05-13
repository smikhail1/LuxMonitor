package com.mikhail.luxmonitor.feature_dashboard.ui


import androidx.compose.foundation.layout.*
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun NotificationSettingsTab() {

    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {

        NotificationToggle(
            title = "Сеть и питание",
            description = "Отключение сети, переход на АКБ, возврат на сеть"
        )

        NotificationToggle(
            title = "Аккумулятор",
            description = "Разряд, заряд, низкий уровень заряда"
        )

        NotificationToggle(
            title = "Нагрузка",
            description = "Высокая и критическая нагрузка"
        )

        NotificationToggle(
            title = "Температура",
            description = "Перегрев системы"
        )

        NotificationToggle(
            title = "Ошибки инвертора",
            description = "Системные ошибки и предупреждения"
        )

        NotificationToggle(
            title = "Система",
            description = "Связь, ошибки сервера"
        )
    }
}

@Composable
fun NotificationToggle(title: String, description: String) {

    var enabled by remember { mutableStateOf(true) }

    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(title)
            Switch(checked = enabled, onCheckedChange = { enabled = it })
        }

        Text(
            text = description,
            modifier = Modifier.padding(start = 4.dp),
        )
    }
}