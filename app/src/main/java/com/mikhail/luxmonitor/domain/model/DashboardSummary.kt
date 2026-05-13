package com.mikhail.luxmonitor.domain.model

data class DashboardSummary(
    val solarTodayKwh: String = "0.0",
    val solarAllKwh: String = "0.0",

    val batteryChargeTodayKwh: String = "0.0",
    val batteryDischargeAllKwh: String = "0.0",

    val exportTodayKwh: String = "0.0",
    val exportAllKwh: String = "0.0",

    val consumptionTodayKwh: String = "0.0",
    val consumptionAllKwh: String = "0.0"
)