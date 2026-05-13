package com.mikhail.luxmonitor.feature_dashboard.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

data class LogItem(
    val time: String,
    val message: String
)

@Composable
fun LogsTab() {

    // ВРЕМЕННО — потом заменим на API
    val fakeLogs = listOf(
        LogItem("20:14", "Напряжение сети 261 В. Переход на АКБ"),
        LogItem("20:16", "Сеть восстановлена. Возврат на сеть"),
        LogItem("21:02", "Высокая нагрузка: 5.8 кВт"),
    )

    LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        items(fakeLogs) { log ->
            LogCard(log)
        }
    }
}

@Composable
fun LogCard(log: LogItem) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(text = log.time)
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = log.message)
        }
    }
}