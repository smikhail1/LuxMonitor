package com.mikhail.luxmonitor.domain.model

data class EnergyFlowUiState(
    val statusText: String = "Норма",
    val statusSubText: String = "В мережі",

    val pvPowerKw: String = "0.00",
    val pvPowerText: String = "0.00 кВт",
    val pv1PowerText: String = "PV1: 0 Вт",
    val pv2PowerText: String = "PV2: 0 Вт",
    val pvActive: Boolean = false,

    val batteryPercentText: String = "--%",
    val batterySohText: String = "--%",
    val batteryRemainingKwhText: String = "-- кВт·год",
    val batteryPowerKw: String = "0.00",
    val batteryPowerText: String = "0.00 кВт",
    val batteryPowerDirectionText: String = "Очікування",
    val batteryVoltageText: String = "--",
    val batteryTempText: String = "--°",
    val batteryDirection: String = "idle",
    val batteryChargeActive: Boolean = false,
    val batteryDischargeActive: Boolean = false,

    val gridPowerKw: String = "0.00",
    val gridPowerText: String = "0.00 кВт",
    val gridVoltageText: String = "--",
    val gridFrequencyText: String = "--",
    val gridSubtitle: String = "--",
    val gridActive: Boolean = false,
    val hasGrid: Boolean = false,

    val loadPowerKw: String = "0.00",
    val loadPowerText: String = "0.00 кВт",
    val loadStatusText: String = "Normal",
    val loadActive: Boolean = false,

    val upsPowerKw: String = "0.00",
    val upsLoadText: String = "0 Вт",
    val upsVoltageText: String = "--",
    val upsSubtitle: String = "--",
    val upsActive: Boolean = false,

    val batteryTemperatureText: String = "--°",
    val inverterTemperatureText: String = "--°",
    val heatsink1TemperatureText: String = "--°",
    val heatsink2TemperatureText: String = "--°"
)
