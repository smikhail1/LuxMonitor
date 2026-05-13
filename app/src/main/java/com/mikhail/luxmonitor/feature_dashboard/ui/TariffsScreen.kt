package com.mikhail.luxmonitor.feature_dashboard.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mikhail.luxmonitor.data.model.TariffUiState
import com.mikhail.luxmonitor.data.repository.InverterRepositoryImpl
import com.mikhail.luxmonitor.data.repository.TariffPrefs
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.time.LocalDate

@Composable
fun TariffsScreen() {
    val context = LocalContext.current
    val prefs = remember { TariffPrefs(context) }
    val repository = remember { InverterRepositoryImpl(context) }

    var state by remember { mutableStateOf(TariffUiState()) }
    var selectedDay by remember { mutableStateOf(LocalDate.now().toString()) }
    var serverMessage by remember { mutableStateOf("Ще не синхронізовано з сервером") }

    LaunchedEffect(Unit) {
        state = prefs.load()
        val current = repository.getTariff(selectedDay)
        if (current != null) {
            state = state.copy(tariffUahPerKwh = current.toString())
            serverMessage = "Тариф завантажено з сервера"
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Card(
            shape = androidx.compose.foundation.shape.RoundedCornerShape(28.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFF6F7F4)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Text(
                    text = "Тарифи",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF202522)
                )
                Text(
                    text = "Тариф по даті та ручний / авто курс",
                    fontSize = 13.sp,
                    color = Color(0xFF727A76)
                )
            }
        }

        Card(
            shape = androidx.compose.foundation.shape.RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = selectedDay,
                    onValueChange = { selectedDay = it },
                    label = { Text("Дата тарифу (YYYY-MM-DD)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = state.tariffUahPerKwh,
                    onValueChange = { state = state.copy(tariffUahPerKwh = it) },
                    label = { Text("Тариф, грн/кВт·год") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = state.usdRate,
                    onValueChange = { state = state.copy(usdRate = it) },
                    label = { Text("Ручний курс USD") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                androidx.compose.foundation.layout.Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Авто-курс USD",
                        fontSize = 15.sp,
                        color = Color(0xFF202522)
                    )
                    Switch(
                        checked = state.autoUsdRate,
                        onCheckedChange = { state = state.copy(autoUsdRate = it) }
                    )
                }

                Text(
                    text = serverMessage,
                    fontSize = 13.sp,
                    color = Color(0xFF66706B)
                )

                Button(
                    onClick = {
                        prefs.save(state)

                        val tariff = state.tariffUahPerKwh.replace(",", ".").toDoubleOrNull() ?: 0.0
                        CoroutineScope(Dispatchers.IO).launch {
                            val ok = repository.setTariff(selectedDay, tariff)
                            serverMessage = if (ok) {
                                "Тариф збережено на сервері"
                            } else {
                                "Не вдалося зберегти тариф на сервері"
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF53B96A))
                ) {
                    Text("Зберегти тариф")
                }
            }
        }
    }
}