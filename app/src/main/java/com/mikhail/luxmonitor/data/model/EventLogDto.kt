package com.mikhail.luxmonitor.data.model

data class EventLogDto(
    val id: Long,
    val timestamp: String?,
    val level: String?,
    val category: String?,
    val severity: String?,
    val title: String?,
    val message: String?,
    val details: String?,
    val source: String?,
    val confidence: String?,
    val eventKey: String?
)