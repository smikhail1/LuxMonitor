package com.mikhail.luxmonitor.data.model

data class AnalyticsHistoryResponse(
    val period: String? = null,
    val bars: List<AnalyticsHistoryBarDto> = emptyList(),
    val totals: AnalyticsHistoryTotalsDto? = null,
    val fxStatus: FxStatusDto? = null
)

data class AnalyticsHistoryBarDto(
    val label: String? = null,
    val value: Double? = null
)

data class AnalyticsHistoryTotalsDto(
    val generationKwh: Double? = null,
    val consumptionKwh: Double? = null,
    val batteryKwh: Double? = null,
    val savingsUah: Double? = null,
    val savingsUsd: Double? = null
)

data class FxStatusDto(
    val hasRate: Boolean? = null,
    val rateDate: String? = null,
    val usdUah: Double? = null,
    val source: String? = null,
    val fetchedAt: String? = null,
    val missingDays: Int? = null
)