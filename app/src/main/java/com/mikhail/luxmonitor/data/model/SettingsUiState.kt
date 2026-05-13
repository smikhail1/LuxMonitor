package com.mikhail.luxmonitor.data.model

data class SettingsUiState(
    val serverHost: String = "192.168.88.16",
    val serverPort: String = "8001",
    val pollIntervalMs: String = "800",

    val soundEnabled: Boolean = true,

    val loadWarningKw: String = "5.0",
    val loadCriticalKw: String = "5.5",

    val gridVoltageLow: String = "190",
    val gridVoltageHigh: String = "245"
)