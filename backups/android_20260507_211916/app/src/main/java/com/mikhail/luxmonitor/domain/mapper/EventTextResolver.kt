package com.mikhail.luxmonitor.domain.mapper

import com.mikhail.luxmonitor.data.model.EventLogDto
import com.mikhail.luxmonitor.domain.model.EventLogUiItem
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

object EventTextResolver {

    fun map(dto: EventLogDto): EventLogUiItem {
        val key = dto.eventKey.orEmpty()

        val title = when (key) {
            "server_started" -> "Сервер LuxMonitor запущено"

            "grid_voltage_high_risk" -> "Напруга наблизилась до верхнього порогу захисту"
            "grid_voltage_low_risk" -> "Напруга наблизилась до нижнього порогу захисту"
            "grid_voltage_normal" -> "Напруга мережі нормалізувалась"

            "grid_lost_possible_zubr_high",
            "test_grid_lost_high" -> "Можливе спрацювання захисту за високою напругою"

            "grid_lost_possible_zubr_low",
            "test_grid_lost_low" -> "Можливе спрацювання захисту за низькою напругою"

            "grid_lost" -> "Мережа зникла, перехід на АКБ"
            "grid_restored",
            "test_grid_restored" -> "Мережу відновлено"

            "system_connection_lost" -> "Втрачено звʼязок з інвертором"
            "system_connection_restored" -> "Звʼязок з інвертором відновлено"

            "battery_session_finished" -> "Роботу від АКБ завершено"
            "battery_discharge_started" -> "Почався розряд акумулятора"
            "battery_charge_started" -> "Почався заряд акумулятора"
            "battery_idle" -> "Акумулятор перейшов у режим очікування"

            "battery_soc_warning",
            "test_battery_low" -> "Низький заряд АКБ"

            "battery_soc_critical" -> "Критичний заряд АКБ"
            "battery_soc_normal" -> "Заряд АКБ відновився"

            "load_warning" -> "Високе навантаження"
            "load_critical",
            "test_load_critical" -> "Критичне навантаження"
            "load_normal" -> "Навантаження нормалізувалося"

            "battery_temp_level_warning" -> "Підвищена температура АКБ"
            "battery_temp_level_critical" -> "Критична температура АКБ"
            "battery_temp_level_normal" -> "Температура АКБ нормалізувалась"

            "inverter_temp_level_warning" -> "Підвищена температура інвертора"
            "inverter_temp_level_critical" -> "Критична температура інвертора"
            "inverter_temp_level_normal" -> "Температура інвертора нормалізувалась"

            "inverter_fault_active" -> "Помилка інвертора"
            "inverter_fault_clear" -> "Помилка інвертора зникла"
            "inverter_warning_active" -> "Попередження інвертора"
            "inverter_warning_clear" -> "Попередження інвертора зникло"

            "tariff_updated" -> "Тариф оновлено"

            else -> dto.title ?: dto.message ?: "Подія системи"
        }

        val details = when (key) {
            "grid_voltage_high_risk" ->
                dto.details ?: "Напруга мережі наблизилась до верхньої зони ризику перед можливим відсіченням ZUBR."

            "grid_voltage_low_risk" ->
                dto.details ?: "Напруга мережі наблизилась до нижньої зони ризику перед можливим відсіченням ZUBR."

            "grid_voltage_normal" ->
                dto.details ?: "Напруга повернулась у безпечний діапазон."

            "test_grid_lost_high" ->
                "Тест: мережа зникла після зростання напруги до небезпечної зони. ZUBR міг відключити мережу до того, як інвертор побачив реальне перевищення. Інвертор перейшов на АКБ."

            "test_grid_lost_low" ->
                "Тест: мережа зникла після просідання напруги до небезпечної зони. ZUBR міг відключити мережу до того, як інвертор побачив реальне падіння. Інвертор перейшов на АКБ."

            "server_started" ->
                "HTTP API сервера запущено та готове приймати запити."

            else -> dto.details ?: dto.message ?: ""
        }

        return EventLogUiItem(
            id = dto.id,
            timeText = formatTime(dto.timestamp),
            category = mapCategory(dto.category),
            severity = dto.severity ?: "info",
            title = title,
            details = details,
            confidence = mapConfidence(dto.confidence),
                    eventKey = key
        )
    }

    private fun mapCategory(category: String?): String {
        return when (category) {
            "grid" -> "Мережа"
            "battery" -> "АКБ"
            "load" -> "Навантаження"
            "thermal" -> "Температура"
            "inverter" -> "Інвертор"
            "settings" -> "Налаштування"
            "system" -> "Система"
            else -> "Інше"
        }
    }

    private fun mapConfidence(confidence: String?): String {
        return when (confidence) {
            "possible" -> "Ймовірно"
            "confirmed" -> "Підтверджено"
            else -> "Невідомо"
        }
    }

    private fun formatTime(timestamp: String?): String {
        if (timestamp.isNullOrBlank()) return "--:--"

        return try {
            val clean = timestamp.substringBefore(".")
            val dt = LocalDateTime.parse(clean)
            dt.format(DateTimeFormatter.ofPattern("HH:mm"))
        } catch (_: Exception) {
            timestamp.take(16)
        }
    }
}