package com.mikhail.luxmonitor.domain.mapper

import com.mikhail.luxmonitor.data.model.InverterStatus
import com.mikhail.luxmonitor.domain.model.DashboardSummary
import com.mikhail.luxmonitor.domain.model.EnergyFlowUiState
import com.mikhail.luxmonitor.domain.model.TopCardsUiState
import java.util.Locale

object DashboardMapper {

    private const val BATTERY_CAPACITY_KWH = 16.0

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

        val pv1W = n?.pv1PowerW ?: 0
        val pv2W = n?.pv2PowerW ?: 0
        val pvW = pv1W + pv2W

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
        val batteryTempText = formatTemp(n?.batteryTempC)
        val socText = n?.batterySocPercent?.let { "$it%" } ?: "--%"
        val sohText = n?.batterySohPercent?.let { "$it%" } ?: "--%"
        val remainingKwhText = n?.batterySocPercent?.let {
            String.format(Locale.US, "%.1f кВт·год", BATTERY_CAPACITY_KWH * it / 100.0)
        } ?: "-- кВт·год"

        val batteryPowerDirectionText = when (batteryDirection) {
            "charge" -> "Заряд: ${formatKwLabel(batteryW)}"
            "discharge" -> "Розряд: ${formatKwLabel(batteryW)}"
            else -> "Очікування: ${formatKwLabel(batteryW)}"
        }

        val rawUpsVoltageText = formatVoltage(n?.epsVoltageV)
        val upsVoltageText = if (!hasGrid || upsW > 0) rawUpsVoltageText else "--"
        val upsFreqText = formatHz(n?.epsFrequencyHz)
        val upsSubtitle = "$rawUpsVoltageText • $upsFreqText"

        val loadStatusText = when {
            loadW >= 5500 -> "Critical"
            loadW >= 5000 -> "Warning"
            else -> "Normal"
        }

        return EnergyFlowUiState(
            statusText = statusText,
            statusSubText = statusSubText,

            pvPowerKw = formatKwRaw(pvW),
            pvPowerText = formatKwLabel(pvW),
            pv1PowerText = "PV1: ${pv1W} Вт",
            pv2PowerText = "PV2: ${pv2W} Вт",
            pvActive = pvW > 0,

            batteryPercentText = socText,
            batterySohText = sohText,
            batteryRemainingKwhText = remainingKwhText,
            batteryPowerKw = formatKwRaw(batteryW),
            batteryPowerText = formatKwLabel(batteryW),
            batteryPowerDirectionText = batteryPowerDirectionText,
            batteryVoltageText = batteryVoltageText,
            batteryTempText = batteryTempText,
            batteryDirection = batteryDirection,
            batteryChargeActive = batteryDirection == "charge" && batteryW > 0,
            batteryDischargeActive = batteryDirection == "discharge" && batteryW > 0,

            gridPowerKw = formatKwRaw(gridW),
            gridPowerText = formatKwLabel(gridW),
            gridVoltageText = gridVoltageText,
            gridFrequencyText = gridFreqText,
            gridSubtitle = gridSubtitle,
            gridActive = hasGrid && gridW > 0,
            hasGrid = hasGrid,

            loadPowerKw = formatKwRaw(loadW),
            loadPowerText = formatKwLabel(loadW),
            loadStatusText = loadStatusText,
            loadActive = loadW > 0,

            upsPowerKw = formatKwRaw(upsW),
            upsLoadText = "${upsW} Вт",
            upsVoltageText = upsVoltageText,
            upsSubtitle = upsSubtitle,
            upsActive = upsW > 0 || !hasGrid,

            batteryTemperatureText = formatTemp(n?.batteryTempC),
            inverterTemperatureText = formatTemp(n?.inverterInnerTempC),
            heatsink1TemperatureText = formatTemp(n?.heatsink1TempC),
            heatsink2TemperatureText = formatTemp(n?.heatsink2TempC)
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

    private fun formatTemp(value: Int?): String {
        return value?.let { "$it°" } ?: "--°"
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
