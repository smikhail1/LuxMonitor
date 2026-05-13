package com.mikhail.luxmonitor.domain.model

data class TopCardsUiState(
    val solarTitle: String = "Сонячна генерація",
    val solarToday: String = "0.0",
    val solarAll: String = "0.0",

    val batteryTitle: String = "АКБ",
    val batteryToday: String = "0.0",
    val batteryAll: String = "0.0",

    val gridTitle: String = "Подача / мережа",
    val gridToday: String = "0.0",
    val gridAll: String = "0.0",

    val homeTitle: String = "Споживання",
    val homeToday: String = "0.0",
    val homeAll: String = "0.0"
)