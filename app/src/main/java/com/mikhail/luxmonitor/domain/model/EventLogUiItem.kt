package com.mikhail.luxmonitor.domain.model

data class EventLogUiItem(
    val id: Long,
    val timeText: String,
    val category: String,
    val severity: String,
    val title: String,
    val details: String,
    val confidence: String,
    val eventKey: String
)
