package com.mikhail.luxmonitor.data.repository

import android.content.Context
import com.mikhail.luxmonitor.data.model.TariffUiState

class TariffPrefs(context: Context) {

    private val prefs = context.getSharedPreferences("lux_tariffs", Context.MODE_PRIVATE)

    fun load(): TariffUiState {
        return TariffUiState(
            tariffUahPerKwh = prefs.getString("tariff_uah_per_kwh", "4.32") ?: "4.32",
            usdRate = prefs.getString("usd_rate", "41.20") ?: "41.20",
            autoUsdRate = prefs.getBoolean("auto_usd_rate", false)
        )
    }

    fun save(state: TariffUiState) {
        prefs.edit()
            .putString("tariff_uah_per_kwh", state.tariffUahPerKwh)
            .putString("usd_rate", state.usdRate)
            .putBoolean("auto_usd_rate", state.autoUsdRate)
            .apply()
    }

    fun getTariffUahPerKwh(): Double {
        return prefs.getString("tariff_uah_per_kwh", "4.32")
            ?.replace(",", ".")
            ?.toDoubleOrNull()
            ?: 4.32
    }

    fun getUsdRate(): Double {
        return prefs.getString("usd_rate", "41.20")
            ?.replace(",", ".")
            ?.toDoubleOrNull()
            ?: 41.20
    }
}