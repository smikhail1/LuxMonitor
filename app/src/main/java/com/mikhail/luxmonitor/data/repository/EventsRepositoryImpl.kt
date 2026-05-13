package com.mikhail.luxmonitor.data.repository

import android.content.Context
import com.mikhail.luxmonitor.data.model.EventLogDto
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

class EventsRepositoryImpl(
    context: Context
) : EventsRepository {

    private val appContext = context.applicationContext
    private val settingsPrefs = SettingsPrefs(appContext)

    override suspend fun getEvents(
        limit: Int,
        category: String?,
        severity: String?
    ): List<EventLogDto> = withContext(Dispatchers.IO) {
        val url = buildUrl(limit, category, severity)
        val json = httpGet(url)
        parseEvents(json)
    }

    private fun buildUrl(
        limit: Int,
        category: String?,
        severity: String?
    ): String {
        val settings = settingsPrefs.load()
        val host = settings.serverHost.trim()
        val port = settings.serverPort.trim()

        val params = mutableListOf("limit=$limit")

        if (!category.isNullOrBlank()) {
            params.add("category=$category")
        }

        if (!severity.isNullOrBlank()) {
            params.add("severity=$severity")
        }

        return "http://$host:$port/events?${params.joinToString("&")}"
    }

    private fun httpGet(url: String): String {
        val connection = URL(url).openConnection() as HttpURLConnection
        connection.requestMethod = "GET"
        connection.connectTimeout = 5000
        connection.readTimeout = 5000
        connection.setRequestProperty("Accept", "application/json")

        return try {
            val code = connection.responseCode
            val stream = if (code in 200..299) {
                connection.inputStream
            } else {
                connection.errorStream ?: connection.inputStream
            }

            val body = stream.bufferedReader().use { it.readText() }

            if (code !in 200..299) {
                error("HTTP $code: $body")
            }

            body
        } finally {
            connection.disconnect()
        }
    }

    private fun parseEvents(json: String): List<EventLogDto> {
        val root = JSONObject(json)
        val array = root.optJSONArray("events") ?: return emptyList()

        val result = mutableListOf<EventLogDto>()

        for (i in 0 until array.length()) {
            val item = array.optJSONObject(i) ?: continue

            result.add(
                EventLogDto(
                    id = item.optLong("id", 0L),
                    timestamp = item.optStringOrNull("timestamp"),
                    level = item.optStringOrNull("level"),
                    category = item.optStringOrNull("category"),
                    severity = item.optStringOrNull("severity"),
                    title = item.optStringOrNull("title"),
                    message = item.optStringOrNull("message"),
                    details = item.optStringOrNull("details"),
                    source = item.optStringOrNull("source"),
                    confidence = item.optStringOrNull("confidence"),
                    eventKey = item.optStringOrNull("eventKey")
                )
            )
        }

        return result
    }
}

private fun JSONObject.optStringOrNull(key: String): String? {
    if (!has(key) || isNull(key)) return null
    val value = optString(key, "").trim()
    return value.takeIf { it.isNotBlank() && it != "null" }
}