package com.mikhail.luxmonitor.feature_dashboard.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.SolarPower
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mikhail.luxmonitor.domain.model.TopCardsUiState

@Composable
fun DashboardTopCards(
    state: TopCardsUiState
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            TopCardItem(
                modifier = Modifier.weight(1f),
                title = state.solarTitle,
                todayValue = state.solarToday,
                allValue = state.solarAll,
                titleColor = Color(0xFF5DAEDB),
                icon = {
                    Icon(
                        imageVector = Icons.Default.SolarPower,
                        contentDescription = null,
                        tint = Color(0xFF61B96E)
                    )
                }
            )

            TopCardItem(
                modifier = Modifier.weight(1f),
                title = state.batteryTitle,
                todayValue = state.batteryToday,
                allValue = state.batteryAll,
                titleColor = Color(0xFFE38AA0),
                icon = {
                    Icon(
                        imageVector = Icons.Default.BatteryChargingFull,
                        contentDescription = null,
                        tint = Color(0xFF61B96E)
                    )
                }
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            TopCardItem(
                modifier = Modifier.weight(1f),
                title = state.gridTitle,
                todayValue = state.gridToday,
                allValue = state.gridAll,
                titleColor = Color(0xFFE5A06B),
                icon = {
                    Icon(
                        imageVector = Icons.Default.Bolt,
                        contentDescription = null,
                        tint = Color(0xFF61B96E)
                    )
                }
            )

            TopCardItem(
                modifier = Modifier.weight(1f),
                title = state.homeTitle,
                todayValue = state.homeToday,
                allValue = state.homeAll,
                titleColor = Color(0xFF67C48D),
                icon = {
                    Icon(
                        imageVector = Icons.Default.Home,
                        contentDescription = null,
                        tint = Color(0xFF61B96E)
                    )
                }
            )
        }
    }
}

@Composable
private fun TopCardItem(
    modifier: Modifier = Modifier,
    title: String,
    todayValue: String,
    allValue: String,
    titleColor: Color,
    icon: @Composable () -> Unit
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column {
            Card(
                colors = CardDefaults.cardColors(containerColor = titleColor),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = title,
                    color = Color.White,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = "$todayValue kWh",
                        fontWeight = FontWeight.Bold,
                        fontSize = 17.sp,
                        color = Color(0xFF222725)
                    )
                    Text(
                        text = "Сьогодні",
                        fontSize = 11.sp,
                        color = Color(0xFF7A817D)
                    )

                    Text(
                        text = "$allValue kWh",
                        fontWeight = FontWeight.Bold,
                        fontSize = 17.sp,
                        color = Color(0xFF222725),
                        modifier = Modifier.padding(top = 8.dp)
                    )
                    Text(
                        text = "Всього",
                        fontSize = 11.sp,
                        color = Color(0xFF7A817D)
                    )
                }

                icon()
            }
        }
    }
}