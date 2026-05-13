package com.mikhail.luxmonitor.feature_dashboard.vm

import android.content.Context
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.mikhail.luxmonitor.data.repository.InverterRepository
import com.mikhail.luxmonitor.data.repository.InverterRepositoryImpl
import com.mikhail.luxmonitor.domain.model.AnalyticsBar
import com.mikhail.luxmonitor.domain.model.AnalyticsPeriod
import com.mikhail.luxmonitor.domain.model.AnalyticsUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.Locale

class AnalyticsViewModel(
    context: Context,
    private val repository: InverterRepository = InverterRepositoryImpl(context)
) : ViewModel() {

    private val _uiState = MutableStateFlow(AnalyticsUiState())
    val uiState: StateFlow<AnalyticsUiState> = _uiState.asStateFlow()

    init {
        loadPeriod(AnalyticsPeriod.DAY)
    }

    fun onPeriodSelected(period: AnalyticsPeriod) {
        loadPeriod(period)
    }

    private fun loadPeriod(period: AnalyticsPeriod) {
        viewModelScope.launch {
            runCatching {
                val history = repository.getHistory(period.toApiValue())
                Log.d("LuxMonitor", "Analytics history = $history")

                if (history == null) {
                    _uiState.value = AnalyticsUiState(
                        selectedPeriod = period,
                        chartBars = emptyList(),
                        totalGenerationKwh = "0.0",
                        totalConsumptionKwh = "0.0",
                        totalBatteryKwh = "0.0",
                        totalSavingsUah = "0.00",
                        totalSavingsUsd = "0.00",
                        fxRateText = "--",
                        fxDateText = "--",
                        fxMissingDaysText = "0"
                    )
                    return@launch
                }

                val bars = history.bars.mapNotNull { dto ->
                    val label = dto.label ?: return@mapNotNull null
                    val value = dto.value ?: return@mapNotNull null
                    AnalyticsBar(label = label, value = value.toFloat())
                }

                val totals = history.totals
                val fx = history.fxStatus

                _uiState.value = AnalyticsUiState(
                    selectedPeriod = period,
                    chartBars = bars,
                    totalGenerationKwh = fmt1(totals?.generationKwh ?: 0.0),
                    totalConsumptionKwh = fmt1(totals?.consumptionKwh ?: 0.0),
                    totalBatteryKwh = fmt1(totals?.batteryKwh ?: 0.0),
                    totalSavingsUah = fmt2(totals?.savingsUah ?: 0.0),
                    totalSavingsUsd = fmt2(totals?.savingsUsd ?: 0.0),
                    fxRateText = fx?.usdUah?.let { fmt2(it) } ?: "--",
                    fxDateText = fx?.rateDate ?: "--",
                    fxMissingDaysText = (fx?.missingDays ?: 0).toString()
                )
            }.onFailure {
                Log.e("LuxMonitor", "Analytics load failed", it)
                _uiState.value = AnalyticsUiState(
                    selectedPeriod = period,
                    chartBars = emptyList(),
                    totalGenerationKwh = "0.0",
                    totalConsumptionKwh = "0.0",
                    totalBatteryKwh = "0.0",
                    totalSavingsUah = "0.00",
                    totalSavingsUsd = "0.00",
                    fxRateText = "--",
                    fxDateText = "--",
                    fxMissingDaysText = "0"
                )
            }
        }
    }

    private fun AnalyticsPeriod.toApiValue(): String {
        return when (this) {
            AnalyticsPeriod.DAY -> "day"
            AnalyticsPeriod.MONTH -> "month"
            AnalyticsPeriod.YEAR -> "year"
            AnalyticsPeriod.LIFETIME -> "lifetime"
        }
    }

    private fun fmt1(value: Double): String {
        return String.format(Locale.US, "%.1f", value)
    }

    private fun fmt2(value: Double): String {
        return String.format(Locale.US, "%.2f", value)
    }
}

class AnalyticsViewModelFactory(
    private val context: Context
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(AnalyticsViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return AnalyticsViewModel(context) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}