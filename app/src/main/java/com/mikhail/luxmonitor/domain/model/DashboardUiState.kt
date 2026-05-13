package com.mikhail.luxmonitor.domain.model

data class DashboardUiState(
    val title: String = "Огляд станції",
    val topCards: TopCardsUiState = TopCardsUiState(),
    val flow: EnergyFlowUiState = EnergyFlowUiState(),
    val todayEnergyText: String = "--",
    val savingsDayMoneyText: String = "--",

    val showAlertCard: Boolean = false,
    val alertTitle: String = "",
    val alertMessage: String = "",
    val alertLevel: AlertLevel = AlertLevel.NONE,
    val alertEventId: Long = 0L
)

enum class AlertLevel {
    NONE,
    WARNING,
    CRITICAL
}