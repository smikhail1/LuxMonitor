package com.mikhail.luxmonitor.feature_dashboard.vm

import android.content.Context
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.mikhail.luxmonitor.data.repository.InverterRepository
import com.mikhail.luxmonitor.data.repository.InverterRepositoryImpl
import com.mikhail.luxmonitor.data.repository.SettingsPrefs
import com.mikhail.luxmonitor.data.repository.TariffPrefs
import com.mikhail.luxmonitor.domain.mapper.DashboardMapper
import com.mikhail.luxmonitor.domain.model.AlertLevel
import com.mikhail.luxmonitor.domain.model.DashboardUiState
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.Locale

class DashboardViewModel(
    context: Context,
    private val repository: InverterRepository = InverterRepositoryImpl(context)
) : ViewModel() {

    private val appContext = context.applicationContext
    private val tariffPrefs = TariffPrefs(appContext)
    private val settingsPrefs = SettingsPrefs(appContext)

    private val _uiState = MutableStateFlow(DashboardUiState())
    val uiState: StateFlow<DashboardUiState> = _uiState.asStateFlow()

    private var lastAlertKey: String = ""
    private var lastAlertAt: Long = 0L

    companion object {
        private const val DEFAULT_POLL_INTERVAL_MS = 800L
        private const val ALERT_COOLDOWN_MS = 15_000L
    }

    init {
        startPolling()
    }

    private fun startPolling() {
        viewModelScope.launch {
            while (true) {
                try {
                    val raw = repository.getStatus()
                    val summary = DashboardMapper.mapSummary(raw)
                    val flow = DashboardMapper.mapFlow(raw)

                    val tariff = tariffPrefs.getTariffUahPerKwh()
                    val settings = settingsPrefs.load()

                    val todayKwh = summary.consumptionTodayKwh.toDoubleOrNull() ?: 0.0
                    val savingsUah = todayKwh * tariff

                    val loadKw = flow.loadPowerKw.toDoubleOrNull() ?: 0.0
                    val gridVoltage = extractVoltage(flow.gridVoltageText)
                    val hasGrid = flow.hasGrid

                    val warningKw = settings.loadWarningKw.replace(",", ".").toDoubleOrNull() ?: 5.0
                    val criticalKw = settings.loadCriticalKw.replace(",", ".").toDoubleOrNull() ?: 5.5
                    val lowVoltage = settings.gridVoltageLow.replace(",", ".").toDoubleOrNull() ?: 190.0
                    val highVoltage = settings.gridVoltageHigh.replace(",", ".").toDoubleOrNull() ?: 245.0

                    val alert = buildAlert(
                        hasGrid = hasGrid,
                        loadKw = loadKw,
                        gridVoltage = gridVoltage,
                        warningKw = warningKw,
                        criticalKw = criticalKw,
                        lowVoltage = lowVoltage,
                        highVoltage = highVoltage,
                        soundEnabled = settings.soundEnabled
                    )

                    _uiState.value = DashboardUiState(
                        title = "Огляд станції",
                        topCards = DashboardMapper.mapTopCards(raw),
                        flow = flow,
                        todayEnergyText = formatKwh(todayKwh),
                        savingsDayMoneyText = formatMoneyUah(savingsUah),
                        showAlertCard = alert.show,
                        alertTitle = alert.title,
                        alertMessage = alert.message,
                        alertLevel = alert.level,
                        alertEventId = alert.eventId
                    )
                } catch (t: Throwable) {
                    Log.e("LuxMonitor", "Dashboard polling failed", t)
                }

                val pollDelay = settingsPrefs.load()
                    .pollIntervalMs
                    .toLongOrNull()
                    ?.coerceIn(500L, 5000L)
                    ?: DEFAULT_POLL_INTERVAL_MS

                delay(pollDelay)
            }
        }
    }

    private fun buildAlert(
        hasGrid: Boolean,
        loadKw: Double,
        gridVoltage: Double?,
        warningKw: Double,
        criticalKw: Double,
        lowVoltage: Double,
        highVoltage: Double,
        soundEnabled: Boolean
    ): AlertState {
        val candidate = when {
            !hasGrid -> AlertState(
                show = true,
                title = "Мережа відсутня",
                message = "Живлення від мережі зараз недоступне.",
                level = AlertLevel.CRITICAL,
                key = "grid_missing"
            )

            gridVoltage != null && gridVoltage < lowVoltage -> AlertState(
                show = true,
                title = "Низька напруга",
                message = "Напруга мережі ${fmt1(gridVoltage)} В нижче порога ${fmt1(lowVoltage)} В.",
                level = AlertLevel.WARNING,
                key = "low_voltage"
            )

            gridVoltage != null && gridVoltage > highVoltage -> AlertState(
                show = true,
                title = "Висока напруга",
                message = "Напруга мережі ${fmt1(gridVoltage)} В вище порога ${fmt1(highVoltage)} В.",
                level = AlertLevel.WARNING,
                key = "high_voltage"
            )

            loadKw >= criticalKw -> AlertState(
                show = true,
                title = "Критичне навантаження",
                message = "Поточне навантаження ${fmt2(loadKw)} кВт. Це вище критичного порога ${fmt2(criticalKw)} кВт.",
                level = AlertLevel.CRITICAL,
                key = "critical_load"
            )

            loadKw >= warningKw -> AlertState(
                show = true,
                title = "Високе навантаження",
                message = "Поточне навантаження ${fmt2(loadKw)} кВт. Це вище порога попередження ${fmt2(warningKw)} кВт.",
                level = AlertLevel.WARNING,
                key = "warning_load"
            )

            else -> AlertState(false, "", "", AlertLevel.NONE, "")
        }

        if (!candidate.show) {
            lastAlertKey = ""
            return candidate.copy(eventId = 0L)
        }

        if (!soundEnabled) {
            return candidate.copy(eventId = 0L)
        }

        val now = System.currentTimeMillis()
        val shouldTriggerSound =
            candidate.key != lastAlertKey || (now - lastAlertAt) >= ALERT_COOLDOWN_MS

        return if (shouldTriggerSound) {
            lastAlertKey = candidate.key
            lastAlertAt = now
            candidate.copy(eventId = now)
        } else {
            candidate.copy(eventId = 0L)
        }
    }

    private fun extractVoltage(text: String): Double? {
        return text
            .replace("В", "")
            .trim()
            .replace(",", ".")
            .toDoubleOrNull()
    }

    private fun formatKwh(value: Double): String {
        return String.format(Locale.US, "%.1f кВт·год", value)
    }

    private fun formatMoneyUah(value: Double): String {
        return String.format(Locale.US, "%.2f грн", value)
    }

    private fun fmt1(value: Double): String {
        return String.format(Locale.US, "%.1f", value)
    }

    private fun fmt2(value: Double): String {
        return String.format(Locale.US, "%.2f", value)
    }
}

private data class AlertState(
    val show: Boolean,
    val title: String,
    val message: String,
    val level: AlertLevel,
    val key: String,
    val eventId: Long = 0L
)

class DashboardViewModelFactory(
    private val context: Context
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(DashboardViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return DashboardViewModel(context) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}