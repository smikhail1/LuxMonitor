package com.mikhail.luxmonitor.navigation

sealed class LuxDestination(val route: String) {
    data object Dashboard : LuxDestination("dashboard")
    data object Analytics : LuxDestination("analytics")
    data object Tariffs : LuxDestination("tariffs")
    data object Events : LuxDestination("events")
    data object Settings : LuxDestination("settings")
}