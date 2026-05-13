package com.mikhail.luxmonitor.data.repository

import com.mikhail.luxmonitor.data.model.AnalyticsHistoryResponse
import com.mikhail.luxmonitor.data.model.InverterStatus

interface InverterRepository {
    suspend fun getStatus(): InverterStatus
    suspend fun getHistory(period: String): AnalyticsHistoryResponse?
    suspend fun getTariff(day: String): Double?
    suspend fun setTariff(day: String, tariffUahPerKwh: Double): Boolean
    suspend fun setRegister(register: Int, value: Int): Boolean
}