package com.mikhail.luxmonitor.domain.model

data class EnergyFlowUiState(
    val statusText: String = "Норма",
    val statusSubText: String = "В мережі",

    val pvPowerKw: String = "0.00",
    val pvPowerText: String = "0.00 кВт",
    val pvActive: Boolean = false,

    val batteryPercentText: String = "--%",
    val batteryPowerKw: String = "0.00",
    val batteryVoltageText: String = "--",
    val batteryTempText: String = "--°",
    val batteryDirection: String = "idle",
    val batteryChargeActive: Boolean = false,
    val batteryDischargeActive: Boolean = false,

    val gridPowerKw: String = "0.00",
    val gridVoltageText: String = "--",
    val gridSubtitle: String = "--",
    val gridActive: Boolean = false,
    val hasGrid: Boolean = false,

    val loadPowerKw: String = "0.00",
    val loadPowerText: String = "0.00 кВт",
    val loadActive: Boolean = false,

    val upsPowerKw: String = "0.00",
    val upsVoltageText: String = "--",
    val upsSubtitle: String = "--",
    val upsActive: Boolean = false
)