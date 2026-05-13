package com.mikhail.luxmonitor.domain.model

data class AnalyticsUiState(
    val selectedPeriod: AnalyticsPeriod = AnalyticsPeriod.DAY,
    val chartBars: List<AnalyticsBar> = emptyList(),

    val totalGenerationKwh: String = "0.0",
    val totalConsumptionKwh: String = "0.0",
    val totalBatteryKwh: String = "0.0",

    val totalSavingsUah: String = "0.00",
    val totalSavingsUsd: String = "0.00",

    val fxRateText: String = "--",
    val fxDateText: String = "--",
    val fxMissingDaysText: String = "0"
)

enum class AnalyticsPeriod {
    DAY, MONTH, YEAR, LIFETIME
}

data class AnalyticsBar(
    val label: String,
    val value: Float
)