package com.mikhail.luxmonitor.data.repository

import com.mikhail.luxmonitor.data.model.EventLogDto

interface EventsRepository {
    suspend fun getEvents(
        limit: Int = 100,
        category: String? = null,
        severity: String? = null
    ): List<EventLogDto>
}