package com.mikhail.luxmonitor.feature_dashboard.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CurrencyExchange
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material.icons.filled.SolarPower
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.mikhail.luxmonitor.domain.model.AnalyticsBar
import com.mikhail.luxmonitor.domain.model.AnalyticsPeriod
import com.mikhail.luxmonitor.feature_dashboard.vm.AnalyticsViewModel
import com.mikhail.luxmonitor.feature_dashboard.vm.AnalyticsViewModelFactory

@Composable
fun AnalyticsScreen() {
    val context = LocalContext.current
    val analyticsViewModel: AnalyticsViewModel = viewModel(
        factory = AnalyticsViewModelFactory(context)
    )
    val state by analyticsViewModel.uiState.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .navigationBarsPadding()
            .padding(horizontal = 12.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        AnalyticsHeader()

        FxInfoCard(
            rate = state.fxRateText,
            rateDate = state.fxDateText,
            missingDays = state.fxMissingDaysText
        )

        AnalyticsPeriodSelector(
            selected = state.selectedPeriod,
            onSelect = analyticsViewModel::onPeriodSelected
        )

        AnalyticsChartCard(
            bars = state.chartBars,
            title = "Енергетичний профіль"
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            AnalyticsMetricCard(
                modifier = Modifier.weight(1f),
                title = "Генерація",
                value = "${state.totalGenerationKwh} кВт·год",
                iconTint = Color(0xFF61B96E),
                icon = {
                    Icon(
                        imageVector = Icons.Default.SolarPower,
                        contentDescription = null,
                        tint = Color(0xFF61B96E)
                    )
                }
            )

            AnalyticsMetricCard(
                modifier = Modifier.weight(1f),
                title = "Споживання",
                value = "${state.totalConsumptionKwh} кВт·год",
                iconTint = Color(0xFF5A96F0),
                icon = {
                    Icon(
                        imageVector = Icons.Default.Bolt,
                        contentDescription = null,
                        tint = Color(0xFF5A96F0)
                    )
                }
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            AnalyticsMetricCard(
                modifier = Modifier.weight(1f),
                title = "АКБ цикл",
                value = "${state.totalBatteryKwh} кВт·год",
                iconTint = Color(0xFFE39A54),
                icon = {
                    Icon(
                        imageVector = Icons.Default.BatteryChargingFull,
                        contentDescription = null,
                        tint = Color(0xFFE39A54)
                    )
                }
            )

            AnalyticsMetricCard(
                modifier = Modifier.weight(1f),
                title = "Економія ₴",
                value = "${state.totalSavingsUah} грн",
                iconTint = Color(0xFF67C48D),
                icon = {
                    Icon(
                        imageVector = Icons.Default.Savings,
                        contentDescription = null,
                        tint = Color(0xFF67C48D)
                    )
                }
            )
        }

        AnalyticsMetricCard(
            modifier = Modifier.fillMaxWidth(),
            title = "Економія $",
            value = "${state.totalSavingsUsd} USD",
            iconTint = Color(0xFF55A37B),
            icon = {
                Icon(
                    imageVector = Icons.Default.CurrencyExchange,
                    contentDescription = null,
                    tint = Color(0xFF55A37B)
                )
            }
        )

        Spacer(modifier = Modifier.height(18.dp))
    }
}

@Composable
private fun AnalyticsHeader() {
    Card(
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFF6F7F4)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .background(Color(0xFFEFF5EF), CircleShape)
                    .padding(10.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.BarChart,
                    contentDescription = null,
                    tint = Color(0xFF61B96E)
                )
            }

            Spacer(modifier = Modifier.width(10.dp))

            Column {
                Text(
                    text = "Аналітика",
                    color = Color(0xFF202522),
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Періоди, графіки та підсумки енергії",
                    color = Color(0xFF727A76),
                    fontSize = 13.sp
                )
            }
        }
    }
}

@Composable
private fun FxInfoCard(
    rate: String,
    rateDate: String,
    missingDays: String
) {
    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFF6F7F4)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(
                text = "Курс USD / UAH",
                color = Color(0xFF202522),
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "НБУ: $rate",
                color = Color(0xFF1F2421),
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "Дата курсу: $rateDate",
                color = Color(0xFF727A76),
                fontSize = 12.sp
            )

            Text(
                text = "Пропущено днів курсу: $missingDays",
                color = Color(0xFF727A76),
                fontSize = 12.sp
            )
        }
    }
}

@Composable
private fun AnalyticsPeriodSelector(
    selected: AnalyticsPeriod,
    onSelect: (AnalyticsPeriod) -> Unit
) {
    val items = listOf(
        AnalyticsPeriod.DAY to "День",
        AnalyticsPeriod.MONTH to "Місяць",
        AnalyticsPeriod.YEAR to "Рік",
        AnalyticsPeriod.LIFETIME to "Термін"
    )

    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFF2F3EF)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items.forEach { (period, label) ->
                val isSelected = selected == period

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .background(
                            color = if (isSelected) Color.White else Color.Transparent,
                            shape = RoundedCornerShape(14.dp)
                        )
                        .clickable { onSelect(period) }
                        .padding(vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = label,
                        color = if (isSelected) Color(0xFF202522) else Color(0xFF8A928D),
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                    )
                }
            }
        }
    }
}

@Composable
private fun AnalyticsChartCard(
    bars: List<AnalyticsBar>,
    title: String
) {
    Card(
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = title,
                color = Color(0xFF202522),
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold
            )

            Spacer(modifier = Modifier.height(14.dp))

            if (bars.isEmpty()) {
                Text(
                    text = "Дані ще накопичуються",
                    color = Color(0xFF7A817D),
                    fontSize = 13.sp
                )
            } else {
                ChartArea(bars = bars)
            }
        }
    }
}

@Composable
private fun ChartArea(
    bars: List<AnalyticsBar>
) {
    Column {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(180.dp)
        ) {
            val chartHeight = size.height
            val chartWidth = size.width
            val maxValue = (bars.maxOfOrNull { it.value } ?: 1f).coerceAtLeast(1f)
            val count = bars.size.coerceAtLeast(1)
            val barSpacing = 10f
            val totalSpacing = barSpacing * (count - 1)
            val barWidth = ((chartWidth - totalSpacing) / count).coerceAtLeast(10f)

            drawLine(
                color = Color(0xFFE5E8E4),
                start = Offset(0f, chartHeight),
                end = Offset(chartWidth, chartHeight),
                strokeWidth = 3f
            )

            bars.forEachIndexed { index, bar ->
                val left = index * (barWidth + barSpacing)
                val ratio = bar.value / maxValue
                val barHeight = chartHeight * ratio * 0.9f

                drawRoundRect(
                    color = if (index % 2 == 0) Color(0xFF61B96E) else Color(0xFF5A96F0),
                    topLeft = Offset(left, chartHeight - barHeight),
                    size = Size(barWidth, barHeight),
                    cornerRadius = CornerRadius(18f, 18f)
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            bars.forEach { bar ->
                Text(
                    text = bar.label,
                    fontSize = 11.sp,
                    color = Color(0xFF7A817D),
                    modifier = Modifier.widthIn(min = 20.dp)
                )
            }
        }
    }
}

@Composable
private fun AnalyticsMetricCard(
    modifier: Modifier = Modifier,
    title: String,
    value: String,
    iconTint: Color,
    icon: @Composable () -> Unit
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFF6F7F4))
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .background(iconTint.copy(alpha = 0.12f), CircleShape)
                    .padding(10.dp)
            ) {
                icon()
            }

            Text(
                text = title,
                color = Color(0xFF7A817D),
                fontSize = 12.sp
            )

            Text(
                text = value,
                color = Color(0xFF1F2421),
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}