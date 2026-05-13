package com.mikhail.luxmonitor.feature_dashboard.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.mikhail.luxmonitor.domain.model.AlertLevel
import com.mikhail.luxmonitor.feature_dashboard.vm.DashboardViewModel
import com.mikhail.luxmonitor.feature_dashboard.vm.DashboardViewModelFactory

@Composable
fun DashboardScreen() {
    val context = LocalContext.current
    val vm: DashboardViewModel = viewModel(factory = DashboardViewModelFactory(context))
    val state by vm.uiState.collectAsState()

    val flow = state.flow

    val energyFlowState = EnergyFlowCardState(
        statusText = when (state.alertLevel) {
            AlertLevel.CRITICAL -> "Warning"
            AlertLevel.WARNING -> "Warning"
            else -> "Normal"
        },
        statusSubText = flow.statusSubText,

        pvVoltageText = flow.pvPowerText,
        gridVoltageText = flow.gridVoltageText,
        loadPowerText = flow.loadPowerText,
        batteryPercentText = flow.batteryPercentText,
        batteryTempText = flow.batteryTempText,
        upsVoltageText = flow.upsVoltageText,

        pvActive = flow.pvActive,
        gridActive = flow.gridActive,
        loadActive = flow.loadActive,
        batteryChargeActive = flow.batteryChargeActive,
        batteryDischargeActive = flow.batteryDischargeActive,
        upsActive = flow.upsActive,

        showWarning = state.alertLevel == AlertLevel.WARNING || state.alertLevel == AlertLevel.CRITICAL
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .navigationBarsPadding()
            .padding(horizontal = 12.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        DashboardHeader(
            title = state.title.ifBlank { "Головна" },
            subtitle = "Огляд системи в реальному часі"
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OverviewCard(
                modifier = Modifier.weight(1f),
                title = state.topCards.solarTitle,
                value = "${state.topCards.solarToday} кВт·год",
                icon = {
                    Icon(
                        imageVector = Icons.Default.SolarPower,
                        contentDescription = null,
                        tint = Color(0xFF61B96E)
                    )
                }
            )

            OverviewCard(
                modifier = Modifier.weight(1f),
                title = state.topCards.batteryTitle,
                value = "${state.topCards.batteryToday} кВт·год",
                icon = {
                    Icon(
                        imageVector = Icons.Default.BatteryChargingFull,
                        contentDescription = null,
                        tint = Color(0xFF74C56F)
                    )
                }
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OverviewCard(
                modifier = Modifier.weight(1f),
                title = state.topCards.gridTitle,
                value = "${state.topCards.gridToday} кВт·год",
                icon = {
                    Icon(
                        imageVector = Icons.Default.Bolt,
                        contentDescription = null,
                        tint = Color(0xFF78A8FF)
                    )
                }
            )

            OverviewCard(
                modifier = Modifier.weight(1f),
                title = state.topCards.homeTitle,
                value = "${state.topCards.homeToday} кВт·год",
                icon = {
                    Icon(
                        imageVector = Icons.Default.Home,
                        contentDescription = null,
                        tint = Color(0xFF6EBE73)
                    )
                }
            )
        }

        EnergyFlowCardV2(
            state = energyFlowState,
            modifier = Modifier.fillMaxWidth()
        )

        if (state.showAlertCard) {
            AlertCard(
                title = state.alertTitle,
                message = state.alertMessage,
                level = state.alertLevel
            )
        }

        SummaryCard(
            todayText = state.todayEnergyText,
            savingsText = state.savingsDayMoneyText
        )

        Spacer(modifier = Modifier.height(12.dp))
    }
}

@Composable
private fun DashboardHeader(
    title: String,
    subtitle: String
) {
    Card(
        shape = androidx.compose.foundation.shape.RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFF6F7F4)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Text(
                text = title,
                color = Color(0xFF202522),
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = subtitle,
                color = Color(0xFF727A76),
                fontSize = 13.sp
            )
        }
    }
}

@Composable
private fun OverviewCard(
    modifier: Modifier = Modifier,
    title: String,
    value: String,
    icon: @Composable () -> Unit
) {
    Card(
        modifier = modifier,
        shape = androidx.compose.foundation.shape.RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFF6F7F4))
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            icon()
            Text(
                text = title,
                color = Color(0xFF727A76),
                fontSize = 14.sp
            )
            Text(
                text = value,
                color = Color(0xFF1F2421),
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun AlertCard(
    title: String,
    message: String,
    level: AlertLevel
) {
    val bg = when (level) {
        AlertLevel.CRITICAL -> Color(0xFFFFE7E7)
        AlertLevel.WARNING -> Color(0xFFFFF5D9)
        else -> Color(0xFFF6F7F4)
    }

    val fg = when (level) {
        AlertLevel.CRITICAL -> Color(0xFFD62828)
        AlertLevel.WARNING -> Color(0xFFAA7A00)
        else -> Color(0xFF202522)
    }

    Card(
        shape = androidx.compose.foundation.shape.RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = bg),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = title,
                color = fg,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = message,
                color = fg,
                fontSize = 13.sp
            )
        }
    }
}

@Composable
private fun SummaryCard(
    todayText: String,
    savingsText: String
) {
    Card(
        shape = androidx.compose.foundation.shape.RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFF6F7F4)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "Підсумок дня",
                color = Color(0xFF202522),
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = "Сьогодні: $todayText",
                color = Color(0xFF4F5753),
                fontSize = 14.sp
            )
            Text(
                text = "Економія: $savingsText",
                color = Color(0xFF4F5753),
                fontSize = 14.sp
            )
        }
    }
}