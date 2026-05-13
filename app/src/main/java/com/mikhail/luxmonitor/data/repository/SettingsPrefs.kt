package com.mikhail.luxmonitor.data.repository

import android.content.Context
import com.mikhail.luxmonitor.data.model.SettingsUiState

class SettingsPrefs(context: Context) {

    private val prefs = context.getSharedPreferences("lux_settings", Context.MODE_PRIVATE)

    fun load(): SettingsUiState {
        return SettingsUiState(
            serverHost = prefs.getString("server_host", "192.168.88.16") ?: "192.168.88.16",
            serverPort = prefs.getString("server_port", "8001") ?: "8001",
            pollIntervalMs = prefs.getString("poll_interval_ms", "800") ?: "800",

            soundEnabled = prefs.getBoolean("sound_enabled", true),

            loadWarningKw = prefs.getString("load_warning_kw", "5.0") ?: "5.0",
            loadCriticalKw = prefs.getString("load_critical_kw", "5.5") ?: "5.5",

            gridVoltageLow = prefs.getString("grid_voltage_low", "190") ?: "190",
            gridVoltageHigh = prefs.getString("grid_voltage_high", "245") ?: "245"
        )
    }

    fun save(state: SettingsUiState) {
        prefs.edit()
            .putString("server_host", state.serverHost)
            .putString("server_port", state.serverPort)
            .putString("poll_interval_ms", state.pollIntervalMs)
            .putBoolean("sound_enabled", state.soundEnabled)
            .putString("load_warning_kw", state.loadWarningKw)
            .putString("load_critical_kw", state.loadCriticalKw)
            .putString("grid_voltage_low", state.gridVoltageLow)
            .putString("grid_voltage_high", state.gridVoltageHigh)
            .apply()
    }
}