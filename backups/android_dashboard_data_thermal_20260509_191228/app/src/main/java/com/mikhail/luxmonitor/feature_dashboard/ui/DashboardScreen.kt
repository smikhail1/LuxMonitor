package com.mikhail.luxmonitor.feature_dashboard.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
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
        batteryRemainingText = flow.batteryRemainingKwhText,
        batteryTempText = flow.batteryTempText,
        upsVoltageText = flow.upsVoltageText,

        batteryTemperatureText = flow.batteryTemperatureText,
        inverterTemperatureText = flow.inverterTemperatureText,
        heatsink1TemperatureText = flow.heatsink1TemperatureText,
        heatsink2TemperatureText = flow.heatsink2TemperatureText,

        pvActive = flow.pvActive,
        gridActive = flow.gridActive,
        loadActive = flow.loadActive,
        batteryChargeActive = flow.batteryChargeActive,
        batteryDischargeActive = flow.batteryDischargeActive,
        upsActive = flow.upsActive,

        showWarning = state.alertLevel == AlertLevel.WARNING || state.alertLevel == AlertLevel.CRITICAL
    )

    BoxWithConstraints(
        modifier = Modifier.fillMaxWidth()
    ) {
        val compact = maxHeight < 740.dp || maxWidth < 380.dp
        val pagePadding = if (compact) 10.dp else 12.dp
        val itemGap = if (compact) 10.dp else 12.dp

        LazyColumn(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(
                start = pagePadding,
                end = pagePadding,
                top = if (compact) 4.dp else 6.dp,
                bottom = if (compact) 26.dp else 34.dp
            ),
            verticalArrangement = Arrangement.spacedBy(itemGap)
        ) {
            item {
                DashboardHeader(
                    title = state.title.ifBlank { "Головна" },
                    subtitle = "Огляд системи в реальному часі",
                    compact = compact
                )
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(if (compact) 8.dp else 10.dp)
                ) {
                    OverviewCard(
                        modifier = Modifier.weight(1f),
                        title = state.topCards.solarTitle,
                        value = "${state.topCards.solarToday} кВт·год",
                        line1 = "Зараз: ${flow.pvPowerText}",
                        line2 = flow.pv1PowerText,
                        line3 = flow.pv2PowerText,
                        compact = compact,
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
                        line1 = "SOC: ${flow.batteryPercentText}",
                        line2 = "SOH: ${flow.batterySohText}",
                        line3 = flow.batteryPowerDirectionText,
                        compact = compact,
                        icon = {
                            Icon(
                                imageVector = Icons.Default.BatteryChargingFull,
                                contentDescription = null,
                                tint = Color(0xFF74C56F)
                            )
                        }
                    )
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(if (compact) 8.dp else 10.dp)
                ) {
                    OverviewCard(
                        modifier = Modifier.weight(1f),
                        title = state.topCards.gridTitle,
                        value = "${state.topCards.gridToday} кВт·год",
                        line1 = flow.gridFrequencyText,
                        line2 = "Мережа: ${flow.gridPowerText}",
                        line3 = if (flow.hasGrid) "Статус: online" else "Статус: offline",
                        compact = compact,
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
                        line1 = "Зараз: ${flow.loadPowerText}",
                        line2 = "Статус: ${flow.loadStatusText}",
                        line3 = "EPS: ${flow.upsLoadText}",
                        compact = compact,
                        icon = {
                            Icon(
                                imageVector = Icons.Default.Home,
                                contentDescription = null,
                                tint = Color(0xFF6EBE73)
                            )
                        }
                    )
                }
            }

            item {
                EnergyFlowCardV2(
                    state = energyFlowState,
                    compact = compact,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            if (state.showAlertCard) {
                item {
                    AlertCard(
                        title = state.alertTitle,
                        message = state.alertMessage,
                        level = state.alertLevel,
                        compact = compact
                    )
                }
            }

            item {
                SummaryCard(
                    todayText = state.todayEnergyText,
                    savingsText = state.savingsDayMoneyText,
                    compact = compact
                )
            }

            item {
                Spacer(modifier = Modifier.height(4.dp))
            }
        }
    }
}

@Composable
private fun DashboardHeader(
    title: String,
    subtitle: String,
    compact: Boolean
) {
    Card(
        shape = RoundedCornerShape(if (compact) 22.dp else 28.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFF6F7F4)),
        modifier = Modifier.fillMaxWidth()
    ) {
        androidx.compose.foundation.layout.Column(
            modifier = Modifier.padding(if (compact) 14.dp else 18.dp)
        ) {
            Text(
                text = title,
                color = Color(0xFF202522),
                fontSize = if (compact) 21.sp else 26.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = subtitle,
                color = Color(0xFF727A76),
                fontSize = if (compact) 12.sp else 13.sp
            )
        }
    }
}

@Composable
private fun OverviewCard(
    modifier: Modifier = Modifier,
    title: String,
    value: String,
    line1: String,
    line2: String,
    line3: String,
    compact: Boolean,
    icon: @Composable () -> Unit
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(if (compact) 20.dp else 24.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFF6F7F4))
    ) {
        androidx.compose.foundation.layout.Column(
            modifier = Modifier.padding(if (compact) 11.dp else 13.dp),
            verticalArrangement = Arrangement.spacedBy(if (compact) 4.dp else 5.dp)
        ) {
            icon()
            Text(
                text = title,
                color = Color(0xFF727A76),
                fontSize = if (compact) 11.sp else 12.sp,
                maxLines = 1
            )
            Text(
                text = value,
                color = Color(0xFF1F2421),
                fontSize = if (compact) 16.sp else 18.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1
            )
            Text(
                text = line1,
                color = Color(0xFF4F5753),
                fontSize = if (compact) 10.sp else 11.sp,
                maxLines = 1
            )
            Text(
                text = line2,
                color = Color(0xFF4F5753),
                fontSize = if (compact) 10.sp else 11.sp,
                maxLines = 1
            )
            Text(
                text = line3,
                color = Color(0xFF4F5753),
                fontSize = if (compact) 10.sp else 11.sp,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun AlertCard(
    title: String,
    message: String,
    level: AlertLevel,
    compact: Boolean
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
        shape = RoundedCornerShape(if (compact) 18.dp else 22.dp),
        colors = CardDefaults.cardColors(containerColor = bg),
        modifier = Modifier.fillMaxWidth()
    ) {
        androidx.compose.foundation.layout.Column(
            modifier = Modifier.padding(if (compact) 13.dp else 16.dp)
        ) {
            Text(
                text = title,
                color = fg,
                fontSize = if (compact) 14.sp else 16.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = message,
                color = fg,
                fontSize = if (compact) 12.sp else 13.sp
            )
        }
    }
}

@Composable
private fun SummaryCard(
    todayText: String,
    savingsText: String,
    compact: Boolean
) {
    Card(
        shape = RoundedCornerShape(if (compact) 20.dp else 24.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFF6F7F4)),
        modifier = Modifier.fillMaxWidth()
    ) {
        androidx.compose.foundation.layout.Column(
            modifier = Modifier.padding(if (compact) 13.dp else 16.dp),
            verticalArrangement = Arrangement.spacedBy(if (compact) 6.dp else 8.dp)
        ) {
            Text(
                text = "Підсумок дня",
                color = Color(0xFF202522),
                fontSize = if (compact) 15.sp else 16.sp,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = "Сьогодні: $todayText",
                color = Color(0xFF4F5753),
                fontSize = if (compact) 12.sp else 14.sp
            )
            Text(
                text = "Економія: $savingsText",
                color = Color(0xFF4F5753),
                fontSize = if (compact) 12.sp else 14.sp
            )
        }
    }
}
