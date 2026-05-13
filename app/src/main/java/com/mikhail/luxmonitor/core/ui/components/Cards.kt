package com.mikhail.luxmonitor.core.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun HeroCard(
    title: String,
    subtitle: String,
    gridText: String,
    loadText: String,
    batteryText: String
) {
    Card(
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF16241F)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Text(
                text = title,
                color = Color.White,
                fontSize = 30.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.size(8.dp))

            Text(
                text = subtitle,
                color = Color(0xFFAAC2B7),
                fontSize = 14.sp
            )

            Spacer(modifier = Modifier.size(18.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                StatPill("Сеть", gridText, Color(0xFF9CF286))
                StatPill("Нагрузка", loadText, Color(0xFFFFD26A))
                StatPill("АКБ", batteryText, Color(0xFF81E6D9))
            }
        }
    }
}

@Composable
fun StatPill(title: String, value: String, accent: Color) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1C2E27))
    ) {
        Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
            Text(
                text = title,
                color = Color(0xFF9AAFA5),
                fontSize = 12.sp
            )
            Spacer(modifier = Modifier.size(4.dp))
            Text(
                text = value,
                color = accent,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp
            )
        }
    }
}

@Composable
fun EnergyFlowCard(
    solarPower: String,
    solarVoltage: String,
    batteryPower: String,
    batterySoc: String,
    gridPower: String,
    gridVoltage: String,
    homeLoad: String
) {
    Card(
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFF6F8F5)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Text(
                text = "Поток энергии",
                color = Color(0xFF16211C),
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp
            )

            Spacer(modifier = Modifier.size(18.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                FlowInfo("Панели", solarPower, solarVoltage, Color(0xFF63C66D))
                FlowInfo("АКБ", batteryPower, batterySoc, Color(0xFF5CBF86))
                FlowInfo("Сеть", gridPower, gridVoltage, Color(0xFF66A6FF))
            }

            Spacer(modifier = Modifier.size(14.dp))

            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFEEF3EC))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Потребление дома",
                        color = Color(0xFF5B655F),
                        fontSize = 13.sp
                    )
                    Spacer(modifier = Modifier.size(6.dp))
                    Text(
                        text = homeLoad,
                        color = Color(0xFF13211A),
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
fun FlowInfo(title: String, value: String, sub: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .size(14.dp)
                .clip(CircleShape)
                .background(color)
        )
        Spacer(modifier = Modifier.size(8.dp))
        Text(
            text = title,
            color = Color(0xFF4D5A53),
            fontSize = 13.sp
        )
        Spacer(modifier = Modifier.size(4.dp))
        Text(
            text = value,
            color = Color(0xFF14221B),
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp
        )
        Text(
            text = sub,
            color = Color(0xFF6C7A73),
            fontSize = 12.sp
        )
    }
}

@Composable
fun SummaryCardsRow(
    todayEnergy: String,
    todayMoney: String,
    savingsEnergy: String,
    savingsMoney: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        SmallInfoCard(
            modifier = Modifier.weight(1f),
            title = "Сегодня",
            value = todayEnergy,
            subtitle = todayMoney
        )
        SmallInfoCard(
            modifier = Modifier.weight(1f),
            title = "Экономия",
            value = savingsEnergy,
            subtitle = savingsMoney
        )
    }
}

@Composable
fun SmallInfoCard(
    modifier: Modifier = Modifier,
    title: String,
    value: String,
    subtitle: String
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF16241F))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = title,
                color = Color(0xFF9CB0A7),
                fontSize = 13.sp
            )
            Spacer(modifier = Modifier.size(8.dp))
            Text(
                text = value,
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 22.sp
            )
            Spacer(modifier = Modifier.size(6.dp))
            Text(
                text = subtitle,
                color = Color(0xFF7DE394),
                fontSize = 13.sp
            )
        }
    }
}

@Composable
fun WarningCard(text: String) {
    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF2B1717)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Text(
                text = "Уведомления нагрузки",
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp
            )
            Spacer(modifier = Modifier.size(10.dp))
            Text(
                text = text,
                color = Color(0xFFFFB8B8),
                fontSize = 14.sp
            )
        }
    }
}