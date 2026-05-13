package com.mikhail.luxmonitor.domain.mapper

import com.mikhail.luxmonitor.data.model.InverterStatus
import com.mikhail.luxmonitor.domain.model.DashboardSummary
import com.mikhail.luxmonitor.domain.model.EnergyFlowUiState
import com.mikhail.luxmonitor.domain.model.TopCardsUiState
import java.util.Locale

object DashboardMapper {

    fun mapTopCards(status: InverterStatus): TopCardsUiState {
        val hold = status.holdRegisters

        val solarToday = sumTenths(hold["28"], hold["29"])
        val solarAll = sum32Tenths(hold["40"], hold["41"], hold["42"], hold["43"])

        val batteryChargeToday = tenthKwh(hold["32"])
        val batteryDischargeAll = sum32Tenths(hold["48"], hold["49"], hold["50"], hold["51"])

        val exportToday = tenthKwh(hold["36"])
        val exportAll = sum32Tenths(hold["56"], hold["57"], 0, 0)

        val consumptionToday = tenthKwh(hold["37"])
        val consumptionAll = sum32Tenths(hold["58"], hold["59"], 0, 0)

        return TopCardsUiState(
            solarToday = solarToday,
            solarAll = solarAll,
            batteryToday = batteryChargeToday,
            batteryAll = batteryDischargeAll,
            gridToday = exportToday,
            gridAll = exportAll,
            homeToday = consumptionToday,
            homeAll = consumptionAll
        )
    }

    fun mapFlow(status: InverterStatus): EnergyFlowUiState {
        val n = status.normalized

        val pvW = (n?.pv1PowerW ?: 0) + (n?.pv2PowerW ?: 0)
        val gridW = n?.gridPowerW ?: 0
        val loadW = n?.homeLoadW ?: 0
        val upsW = n?.epsLoadW ?: 0
        val batteryW = n?.batteryPowerW ?: 0
        val batteryDirection = n?.batteryDirection ?: "idle"
        val hasGrid = n?.hasGrid == true

        val statusText = when {
            !status.connected -> "Офлайн"
            !status.error.isNullOrBlank() -> "Помилка"
            else -> "Норма"
        }

        val statusSubText = when {
            !status.connected -> "Немає звʼязку"
            !status.error.isNullOrBlank() -> status.error
            else -> when (n?.mode) {
                "grid_charge_battery" -> "Мережа + заряд АКБ"
                "grid" -> "В мережі"
                "battery_eps" -> "Робота від АКБ / EPS"
                else -> "Локальний моніторинг"
            }
        }

        val gridVoltageText = formatVoltage(n?.gridVoltageV)
        val gridFreqText = formatHz(n?.gridFrequencyHz)
        val gridSubtitle = "$gridVoltageText • $gridFreqText"

        val batteryVoltageText = formatVoltage(n?.batteryVoltageV)
        val batteryTempText = n?.batteryTempC?.let { "$it°" } ?: "--°"

        val upsVoltageText = formatVoltage(n?.epsVoltageV)
        val upsFreqText = formatHz(n?.epsFrequencyHz)
        val upsSubtitle = "$upsVoltageText • $upsFreqText"

        return EnergyFlowUiState(
            statusText = statusText,
            statusSubText = statusSubText,

            pvPowerKw = formatKwRaw(pvW),
            pvPowerText = formatKwLabel(pvW),
            pvActive = pvW > 0,

            batteryPercentText = n?.batterySocPercent?.let { "$it%" } ?: "--%",
            batteryPowerKw = formatKwRaw(batteryW),
            batteryVoltageText = batteryVoltageText,
            batteryTempText = batteryTempText,
            batteryDirection = batteryDirection,
            batteryChargeActive = batteryDirection == "charge" && batteryW > 0,
            batteryDischargeActive = batteryDirection == "discharge" && batteryW > 0,

            gridPowerKw = formatKwRaw(gridW),
            gridVoltageText = gridVoltageText,
            gridSubtitle = gridSubtitle,
            gridActive = hasGrid && gridW > 0,
            hasGrid = hasGrid,

            loadPowerKw = formatKwRaw(loadW),
            loadPowerText = formatKwLabel(loadW),
            loadActive = loadW > 0,

            upsPowerKw = formatKwRaw(upsW),
            upsVoltageText = upsVoltageText,
            upsSubtitle = upsSubtitle,
            upsActive = upsW > 0 || !hasGrid
        )
    }

    fun mapSummary(status: InverterStatus): DashboardSummary {
        val hold = status.holdRegisters

        return DashboardSummary(
            solarTodayKwh = sumTenths(hold["28"], hold["29"]),
            solarAllKwh = sum32Tenths(hold["40"], hold["41"], hold["42"], hold["43"]),

            batteryChargeTodayKwh = tenthKwh(hold["32"]),
            batteryDischargeAllKwh = sum32Tenths(hold["48"], hold["49"], hold["50"], hold["51"]),

            exportTodayKwh = tenthKwh(hold["36"]),
            exportAllKwh = sum32Tenths(hold["56"], hold["57"], 0, 0),

            consumptionTodayKwh = tenthKwh(hold["37"]),
            consumptionAllKwh = sum32Tenths(hold["58"], hold["59"], 0, 0)
        )
    }

    private fun formatVoltage(value: Double?): String {
        if (value == null) return "--"
        return String.format(Locale.US, "%.1f В", value)
    }

    private fun formatHz(value: Double?): String {
        if (value == null) return "--"
        return String.format(Locale.US, "%.2f Гц", value)
    }

    private fun formatKwRaw(valueW: Int?): String {
        val safe = valueW ?: 0
        return String.format(Locale.US, "%.2f", safe / 1000.0)
    }

    private fun formatKwLabel(valueW: Int?): String {
        val safe = valueW ?: 0
        return String.format(Locale.US, "%.2f кВт", safe / 1000.0)
    }

    private fun tenthKwh(value: Int?): String {
        val safe = value ?: 0
        return String.format(Locale.US, "%.1f", safe / 10.0)
    }

    private fun sumTenths(v1: Int?, v2: Int?): String {
        val total = (v1 ?: 0) + (v2 ?: 0)
        return String.format(Locale.US, "%.1f", total / 10.0)
    }

    private fun sum32Tenths(
        low1: Int?,
        high1: Int?,
        low2: Int?,
        high2: Int?
    ): String {
        val part1 = ((high1 ?: 0).toLong() shl 16) or ((low1 ?: 0).toLong() and 0xFFFF)
        val part2 = ((high2 ?: 0).toLong() shl 16) or ((low2 ?: 0).toLong() and 0xFFFF)
        val total = part1 + part2
        return String.format(Locale.US, "%.1f", total / 10.0)
    }
}