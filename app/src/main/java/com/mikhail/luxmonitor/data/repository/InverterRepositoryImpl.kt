package com.mikhail.luxmonitor.data.repository

import android.content.Context
import android.util.Log
import com.mikhail.luxmonitor.data.model.AnalyticsHistoryBarDto
import com.mikhail.luxmonitor.data.model.AnalyticsHistoryResponse
import com.mikhail.luxmonitor.data.model.AnalyticsHistoryTotalsDto
import com.mikhail.luxmonitor.data.model.FxStatusDto
import com.mikhail.luxmonitor.data.model.InverterStatus
import com.mikhail.luxmonitor.data.model.NormalizedStatus
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL

class InverterRepositoryImpl(
    context: Context
) : InverterRepository {

    private val appContext = context.applicationContext
    private val settingsPrefs = SettingsPrefs(appContext)

    override suspend fun getStatus(): InverterStatus = withContext(Dispatchers.IO) {
        val json = httpGet("${baseUrl()}/status")
        parseStatus(json)
    }

    override suspend fun getHistory(period: String): AnalyticsHistoryResponse? = withContext(Dispatchers.IO) {
        runCatching {
            val json = httpGet("${baseUrl()}/history?period=$period")
            parseHistory(json)
        }.onFailure {
            Log.e("LuxMonitor", "getHistory failed", it)
        }.getOrNull()
    }

    override suspend fun getTariff(day: String): Double? = withContext(Dispatchers.IO) {
        runCatching {
            val json = httpGet("${baseUrl()}/tariff?day=$day")
            val root = JSONObject(json)
            root.optDoubleOrNull("tariffUahPerKwh")
        }.onFailure {
            Log.e("LuxMonitor", "getTariff failed", it)
        }.getOrNull()
    }

    override suspend fun setTariff(day: String, tariffUahPerKwh: Double): Boolean = withContext(Dispatchers.IO) {
        runCatching {
            val body = JSONObject()
                .put("day", day)
                .put("tariff_uah_per_kwh", tariffUahPerKwh)

            val json = httpPost("${baseUrl()}/tariff", body.toString())
            JSONObject(json).optBoolean("ok", false)
        }.onFailure {
            Log.e("LuxMonitor", "setTariff failed", it)
        }.getOrDefault(false)
    }

    override suspend fun setRegister(register: Int, value: Int): Boolean = withContext(Dispatchers.IO) {
        runCatching {
            val body = JSONObject()
                .put("register", register)
                .put("value", value)

            val json = httpPost("${baseUrl()}/inverter/set", body.toString())
            JSONObject(json).optBoolean("ok", false)
        }.onFailure {
            Log.e("LuxMonitor", "setRegister failed", it)
        }.getOrDefault(false)
    }

    private fun baseUrl(): String {
        val settings = settingsPrefs.load()
        val host = settings.serverHost.trim()
        val port = settings.serverPort.trim()
        return "http://$host:$port"
    }

    private fun httpGet(url: String): String {
        return requestWithRetry(maxAttempts = 2) {
            val connection = URL(url).openConnection() as HttpURLConnection
            connection.requestMethod = "GET"
            connection.connectTimeout = 5000
            connection.readTimeout = 5000
            connection.setRequestProperty("Accept", "application/json")
            readResponse(connection)
        }
    }

    private fun httpPost(url: String, body: String): String {
        return requestWithRetry(maxAttempts = 2) {
            val connection = URL(url).openConnection() as HttpURLConnection
            connection.requestMethod = "POST"
            connection.connectTimeout = 5000
            connection.readTimeout = 5000
            connection.doOutput = true
            connection.setRequestProperty("Content-Type", "application/json; charset=utf-8")
            connection.setRequestProperty("Accept", "application/json")

            connection.outputStream.bufferedWriter(Charsets.UTF_8).use { it.write(body) }
            readResponse(connection)
        }
    }

    private fun readResponse(connection: HttpURLConnection): String {
        return try {
            val code = connection.responseCode
            val stream = if (code in 200..299) {
                connection.inputStream
            } else {
                connection.errorStream ?: connection.inputStream
            }

            val body = stream.bufferedReader().use { it.readText() }
            if (code !in 200..299) {
                throw IOException("HTTP $code: $body")
            }
            body
        } finally {
            connection.disconnect()
        }
    }

    private inline fun requestWithRetry(maxAttempts: Int, block: () -> String): String {
        var lastError: Throwable? = null

        repeat(maxAttempts) { attempt ->
            try {
                return block()
            } catch (t: Throwable) {
                lastError = t
                Log.e("LuxMonitor", "request attempt ${attempt + 1} failed", t)
            }
        }

        throw lastError ?: IOException("Unknown network error")
    }

    private fun parseStatus(json: String): InverterStatus {
        val root = JSONObject(json)

        val normalizedJson = root.optJSONObject("normalized")
        val normalized = normalizedJson?.let {
            NormalizedStatus(
                mode = it.optStringOrNull("mode"),
                modeCode = it.optIntOrNull("mode_code"),
                hasGrid = it.optBooleanOrNull("has_grid"),
                gridPowerW = it.optIntOrNull("grid_power_w"),
                gridVoltageV = it.optDoubleOrNull("grid_voltage_v"),
                gridFrequencyHz = it.optDoubleOrNull("grid_frequency_hz"),
                batterySocPercent = it.optIntOrNull("battery_soc_percent"),
                batterySohPercent = it.optIntOrNull("battery_soh_percent"),
                batteryVoltageV = it.optDoubleOrNull("battery_voltage_v"),
                batteryPowerW = it.optIntOrNull("battery_power_w"),
                batteryDirection = it.optStringOrNull("battery_direction"),
                batteryTempC = it.optIntOrNull("battery_temp_c"),
                inverterInnerTempC = it.optIntOrNull("inverter_inner_temp_c"),
                heatsink1TempC = it.optIntOrNull("heatsink1_temp_c"),
                heatsink2TempC = it.optIntOrNull("heatsink2_temp_c"),
                homeLoadW = it.optIntOrNull("home_load_w"),
                pv1PowerW = it.optIntOrNull("pv1_power_w"),
                pv2PowerW = it.optIntOrNull("pv2_power_w"),
                exportPowerW = it.optIntOrNull("export_power_w"),
                epsVoltageV = it.optDoubleOrNull("eps_voltage_v"),
                epsFrequencyHz = it.optDoubleOrNull("eps_frequency_hz"),
                epsLoadW = it.optIntOrNull("eps_load_w")
            )
        }

        return InverterStatus(
            timestamp = root.optStringOrNull("timestamp"),
            connected = root.optBoolean("connected"),
            error = root.optStringOrNull("error"),
            normalized = normalized,
            inputRegisters = jsonObjectToMap(root.optJSONObject("input_registers")),
            holdRegisters = jsonObjectToMap(root.optJSONObject("hold_registers"))
        )
    }

    private fun parseHistory(json: String): AnalyticsHistoryResponse {
        val root = JSONObject(json)

        val barsArray = root.optJSONArray("bars") ?: JSONArray()
        val bars = mutableListOf<AnalyticsHistoryBarDto>()
        for (i in 0 until barsArray.length()) {
            val item = barsArray.optJSONObject(i) ?: continue
            bars.add(
                AnalyticsHistoryBarDto(
                    label = item.optStringOrNull("label"),
                    value = item.optDoubleOrNull("value")
                )
            )
        }

        val totalsJson = root.optJSONObject("totals")
        val totals = totalsJson?.let {
            AnalyticsHistoryTotalsDto(
                generationKwh = it.optDoubleOrNull("generationKwh"),
                consumptionKwh = it.optDoubleOrNull("consumptionKwh"),
                batteryKwh = it.optDoubleOrNull("batteryKwh"),
                savingsUah = it.optDoubleOrNull("savingsUah"),
                savingsUsd = it.optDoubleOrNull("savingsUsd")
            )
        }

        val fxJson = root.optJSONObject("fxStatus")
        val fxStatus = fxJson?.let {
            FxStatusDto(
                hasRate = it.optBooleanOrNull("hasRate"),
                rateDate = it.optStringOrNull("rateDate"),
                usdUah = it.optDoubleOrNull("usdUah"),
                source = it.optStringOrNull("source"),
                fetchedAt = it.optStringOrNull("fetchedAt"),
                missingDays = it.optIntOrNull("missingDays")
            )
        }

        return AnalyticsHistoryResponse(
            period = root.optStringOrNull("period"),
            bars = bars,
            totals = totals,
            fxStatus = fxStatus
        )
    }

    private fun jsonObjectToMap(obj: JSONObject?): Map<String, Int> {
        if (obj == null) return emptyMap()

        val result = mutableMapOf<String, Int>()
        val keys = obj.keys()
        while (keys.hasNext()) {
            val key = keys.next()
            if (!obj.isNull(key)) {
                result[key] = obj.optInt(key)
            }
        }
        return result
    }
}

private fun JSONObject.optStringOrNull(key: String): String? {
    if (!has(key) || isNull(key)) return null
    val value = optString(key, "").trim()
    return value.takeIf { it.isNotBlank() && it != "null" }
}

private fun JSONObject.optIntOrNull(key: String): Int? {
    if (!has(key) || isNull(key)) return null
    return try {
        getInt(key)
    } catch (_: Exception) {
        null
    }
}

private fun JSONObject.optDoubleOrNull(key: String): Double? {
    if (!has(key) || isNull(key)) return null
    return try {
        getDouble(key)
    } catch (_: Exception) {
        null
    }
}

private fun JSONObject.optBooleanOrNull(key: String): Boolean? {
    if (!has(key) || isNull(key)) return null
    return try {
        getBoolean(key)
    } catch (_: Exception) {
        null
    }
}