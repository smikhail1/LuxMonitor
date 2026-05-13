package com.mikhail.luxmonitor.feature_dashboard.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.mikhail.luxmonitor.domain.model.EventLogUiItem
import com.mikhail.luxmonitor.feature_dashboard.vm.EventsViewModel
import com.mikhail.luxmonitor.feature_dashboard.vm.EventsViewModelFactory
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private const val NOTIFICATION_PREFS = "lux_event_notification_prefs"
private const val NOTIFICATION_MASTER_KEY = "notifications_master_enabled"
private const val NOTIFICATION_COOLDOWN_MS = 10 * 60 * 1000L

private data class EventScreenNotifyCategoryItem(
    val key: String,
    val title: String,
    val description: String,
    val enabledByDefault: Boolean = true
)

@Composable
fun EventsScreen() {
    val context = LocalContext.current
    val prefs = remember {
        context.getSharedPreferences(NOTIFICATION_PREFS, 0)
    }

    val vm: EventsViewModel = viewModel(factory = EventsViewModelFactory(context))
    val state by vm.uiState.collectAsState()

    var selectedTabIndex by remember { mutableStateOf(0) }
    val tabs = listOf("Журнал", "Сповіщення")

    var bannerEvent by remember { mutableStateOf<EventLogUiItem?>(null) }
    var lastShownBannerId by remember { mutableLongStateOf(-1L) }
    var notificationsEnabled by remember {
        mutableStateOf(prefs.getBoolean(NOTIFICATION_MASTER_KEY, true))
    }

    val lastShownByKind = remember { mutableStateMapOf<String, Long>() }
    val scope = rememberCoroutineScope()

    val categories = remember { notificationCategories() }
    val enabledCategories = remember {
        mutableStateListOf<Boolean>().apply {
            addAll(categories.map { item ->
                prefs.getBoolean(item.prefKey(), item.enabledByDefault)
            })
        }
    }

    fun isCategoryEnabled(categoryKey: String): Boolean {
        val index = categories.indexOfFirst { it.key == categoryKey }
        return if (index >= 0) enabledCategories[index] else true
    }

    fun saveCategory(index: Int, enabled: Boolean) {
        enabledCategories[index] = enabled
        prefs.edit().putBoolean(categories[index].prefKey(), enabled).apply()
    }

    val latestImportantEvent = remember(
        state.logs,
        notificationsEnabled,
        enabledCategories.toList()
    ) {
        if (!notificationsEnabled) {
            null
        } else {
            state.logs.firstOrNull { event ->
                shouldShowEventBanner(
                    event = event,
                    isCategoryEnabled = ::isCategoryEnabled
                )
            }
        }
    }

    LaunchedEffect(latestImportantEvent?.id, notificationsEnabled, enabledCategories.toList()) {
        val event = latestImportantEvent ?: return@LaunchedEffect

        if (event.id == lastShownBannerId) {
            return@LaunchedEffect
        }

        val kind = notificationKind(event)
        val now = System.currentTimeMillis()
        val lastShownAt = lastShownByKind[kind] ?: 0L
        val isCritical = event.severity == "critical"

        if (!isCritical && now - lastShownAt < NOTIFICATION_COOLDOWN_MS) {
            return@LaunchedEffect
        }

        lastShownByKind[kind] = now
        lastShownBannerId = event.id
        bannerEvent = event

        scope.launch {
            delay(if (isCritical) 8000 else 5000)
            if (bannerEvent?.id == event.id) {
                bannerEvent = null
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Card(
                shape = RoundedCornerShape(28.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFF6F7F4)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text(
                        text = "Події",
                        color = Color(0xFF202522),
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Журнал системи та керування сповіщеннями",
                        color = Color(0xFF727A76),
                        fontSize = 13.sp
                    )
                }
            }

            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFF6F7F4)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    TabRow(
                        selectedTabIndex = selectedTabIndex,
                        containerColor = Color.Transparent
                    ) {
                        tabs.forEachIndexed { index, title ->
                            Tab(
                                selected = selectedTabIndex == index,
                                onClick = { selectedTabIndex = index },
                                text = {
                                    Text(
                                        text = title,
                                        fontWeight = if (selectedTabIndex == index) {
                                            FontWeight.SemiBold
                                        } else {
                                            FontWeight.Medium
                                        }
                                    )
                                }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    when (selectedTabIndex) {
                        0 -> EventsLogsTabContent(
                            loading = state.loading,
                            error = state.error,
                            logs = state.logs
                        )

                        1 -> EventsNotificationSettingsTabContent(
                            categories = categories,
                            enabledStates = enabledCategories,
                            notificationsEnabled = notificationsEnabled,
                            onNotificationsEnabledChange = { enabled ->
                                notificationsEnabled = enabled
                                prefs.edit().putBoolean(NOTIFICATION_MASTER_KEY, enabled).apply()
                            },
                            onCategoryEnabledChange = ::saveCategory
                        )
                    }
                }
            }
        }

        EventBannerHost(
            event = bannerEvent,
            onDismiss = { bannerEvent = null }
        )
    }
}

@Composable
private fun EventsLogsTabContent(
    loading: Boolean,
    error: String?,
    logs: List<EventLogUiItem>
) {
    when {
        loading -> {
            Text(
                text = "Завантаження журналу...",
                color = Color(0xFF4F5753),
                fontSize = 14.sp,
                modifier = Modifier.padding(12.dp)
            )
        }

        error != null && logs.isEmpty() -> {
            Text(
                text = "Помилка: $error",
                color = Color(0xFFD9534F),
                fontSize = 14.sp,
                modifier = Modifier.padding(12.dp)
            )
        }

        logs.isEmpty() -> {
            Text(
                text = "Подій поки немає",
                color = Color(0xFF4F5753),
                fontSize = 14.sp,
                modifier = Modifier.padding(12.dp)
            )
        }

        else -> {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(logs) { log ->
                    EventLogCard(log = log)
                }
            }
        }
    }
}

@Composable
private fun EventLogCard(log: EventLogUiItem) {
    val accentColor = when (log.severity) {
        "critical" -> Color(0xFFD9534F)
        "warning" -> Color(0xFFF0AD4E)
        else -> Color(0xFF61B96E)
    }

    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.Top
        ) {
            Box(
                modifier = Modifier
                    .size(12.dp)
                    .background(accentColor, CircleShape)
            )

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = log.title,
                            color = Color(0xFF202522),
                            fontSize = 16.sp,
                            fontWeight = FontWeight.SemiBold
                        )

                        Spacer(modifier = Modifier.height(2.dp))

                        Text(
                            text = "${log.category} • ${log.confidence}",
                            color = Color(0xFF7A827D),
                            fontSize = 12.sp
                        )
                    }

                    Text(
                        text = log.timeText,
                        color = Color(0xFF7A827D),
                        fontSize = 12.sp
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = log.details,
                    color = Color(0xFF4F5753),
                    fontSize = 13.sp,
                    lineHeight = 18.sp
                )
            }
        }
    }
}

@Composable
private fun EventsNotificationSettingsTabContent(
    categories: List<EventScreenNotifyCategoryItem>,
    enabledStates: List<Boolean>,
    notificationsEnabled: Boolean,
    onNotificationsEnabledChange: (Boolean) -> Unit,
    onCategoryEnabledChange: (Int, Boolean) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            EventNotificationMasterCard(
                enabled = notificationsEnabled,
                onEnabledChange = onNotificationsEnabledChange
            )
        }

        items(categories.indices.toList()) { index ->
            EventNotificationCategoryCard(
                item = categories[index],
                enabled = enabledStates[index],
                onEnabledChange = { enabled -> onCategoryEnabledChange(index, enabled) }
            )
        }
    }
}

@Composable
private fun EventNotificationMasterCard(
    enabled: Boolean,
    onEnabledChange: (Boolean) -> Unit
) {
    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Випливаючі сповіщення",
                    color = Color(0xFF202522),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = "Головний вимикач банерів у застосунку. Журнал подій продовжить працювати.",
                    color = Color(0xFF4F5753),
                    fontSize = 13.sp,
                    lineHeight = 18.sp
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Switch(
                checked = enabled,
                onCheckedChange = onEnabledChange
            )
        }
    }
}

@Composable
private fun EventNotificationCategoryCard(
    item: EventScreenNotifyCategoryItem,
    enabled: Boolean,
    onEnabledChange: (Boolean) -> Unit
) {
    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = item.title,
                        color = Color(0xFF202522),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = item.description,
                        color = Color(0xFF4F5753),
                        fontSize = 13.sp,
                        lineHeight = 18.sp
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Switch(
                    checked = enabled,
                    onCheckedChange = onEnabledChange
                )
            }

            Spacer(modifier = Modifier.height(10.dp))
            HorizontalDivider(color = Color(0xFFE8ECE9))
            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = if (enabled) "Сповіщення увімкнено" else "Сповіщення вимкнено",
                color = if (enabled) Color(0xFF2E7D32) else Color(0xFF7A827D),
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

private fun notificationCategories(): List<EventScreenNotifyCategoryItem> {
    return listOf(
        EventScreenNotifyCategoryItem(
            key = "grid",
            title = "Мережа та ZUBR",
            description = "Відключення мережі, повернення мережі, ризик високої/низької напруги та критичне відсічення."
        ),
        EventScreenNotifyCategoryItem(
            key = "battery",
            title = "Акумулятор",
            description = "Низький SOC, критичний SOC, реальний розряд під час роботи від АКБ. Заряд та idle не показуються."
        ),
        EventScreenNotifyCategoryItem(
            key = "load",
            title = "Навантаження",
            description = "Попередження від 5.0 кВт і критичне навантаження від 5.5 кВт. Вимкнено за замовчуванням.",
            enabledByDefault = false
        ),
        EventScreenNotifyCategoryItem(
            key = "thermal",
            title = "Температура системи",
            description = "Перегрів АКБ, інвертора та повернення температури до норми."
        ),
        EventScreenNotifyCategoryItem(
            key = "inverter",
            title = "Помилки інвертора",
            description = "FaultCode, WarningCode та їх відновлення."
        ),
        EventScreenNotifyCategoryItem(
            key = "system",
            title = "Звʼязок і система",
            description = "Втрата звʼязку з інвертором. Технічний шум сервера, історії, FX та агрегації не показується.",
            enabledByDefault = true
        ),
        EventScreenNotifyCategoryItem(
            key = "settings",
            title = "Зміна налаштувань",
            description = "Тариф, параметри інвертора та інші ручні зміни.",
            enabledByDefault = false
        )
    )
}

private fun EventScreenNotifyCategoryItem.prefKey(): String {
    return "category_${key}_enabled"
}

private fun shouldShowEventBanner(
    event: EventLogUiItem,
    isCategoryEnabled: (String) -> Boolean
): Boolean {
    val kind = notificationKind(event)
    val category = notificationCategoryKey(event)

    if (kind in mutedEventKinds()) {
        return false
    }

    if (kind == "load_critical") {
        return true
    }

    if (!isCategoryEnabled(category)) {
        return false
    }

    return when (event.severity) {
        "critical" -> true
        "warning" -> kind != "load_warning" || isCategoryEnabled("load")
        "info" -> kind in setOf(
            "grid_voltage_normal",
            "grid_restored",
            "load_normal",
            "battery_soc_normal",
            "thermal_normal",
            "inverter_fault_clear",
            "inverter_warning_clear"
        )
        else -> false
    }
}

private fun mutedEventKinds(): Set<String> {
    return setOf(
        "server_started",
        "battery_idle",
        "battery_charge_started",
        "history_bars_failed",
        "history_totals_failed",
        "fx_sync_failed",
        "fx_sync_job_failed",
        "aggregate_failed",
        "post_collect_failed",
        "tariff_updated"
    )
}

private fun notificationKind(event: EventLogUiItem): String {
    val key = event.eventKey.trim()
    if (key.isNotEmpty()) {
        return when (key) {
            "test_grid_lost_high" -> "grid_lost_possible_zubr_high"
            "test_grid_lost_low" -> "grid_lost_possible_zubr_low"
            "test_grid_restored" -> "grid_restored"
            "test_battery_low" -> "battery_soc_warning"
            "test_load_critical" -> "load_critical"
            else -> key
        }
    }

    val category = notificationCategoryKey(event)
    val title = event.title.lowercase()
    val details = event.details.lowercase()
    val text = "$title $details"

    if ("сервер luxmonitor запущ" in text) return "server_started"
    if ("history bars failed" in text) return "history_bars_failed"
    if ("history totals failed" in text) return "history_totals_failed"
    if ("fx sync" in text) return "fx_sync_failed"
    if ("aggregate" in text) return "aggregate_failed"
    if ("post-collect" in text) return "post_collect_failed"
    if ("тариф" in text) return "tariff_updated"

    if (category == "grid") {
        if (("критично" in text || "critical" in text) && ("висока" in text || "высок" in text || "верх" in text)) {
            return "grid_voltage_high_cutoff"
        }
        if (("критично" in text || "critical" in text) && ("низька" in text || "низк" in text || "ниж" in text)) {
            return "grid_voltage_low_cutoff"
        }
        if (("верх" in text || "висок" in text || "высок" in text) && ("напруг" in text || "напряж" in text)) {
            return "grid_voltage_high_risk"
        }
        if (("ниж" in text || "низьк" in text || "низк" in text) && ("напруг" in text || "напряж" in text)) {
            return "grid_voltage_low_risk"
        }
        if ("нормал" in text) return "grid_voltage_normal"
        if ("віднов" in text || "восстанов" in text) return "grid_restored"
        if ("пропал" in text || "зник" in text || "отключ" in text || "відключ" in text) return "grid_lost"
    }

    if (category == "battery") {
        if ("очікуван" in text || "ожидан" in text || "idle" in text) return "battery_idle"
        if ("заряд" in text && event.severity == "info") return "battery_charge_started"
        if ("розряд" in text || "разряд" in text) return "battery_discharge_started"
        if ("крит" in text || event.severity == "critical") return "battery_soc_critical"
        if ("низ" in text || event.severity == "warning") return "battery_soc_warning"
        if ("віднов" in text || "восстанов" in text || "нормал" in text) return "battery_soc_normal"
    }

    if (category == "load") {
        if ("крит" in text || event.severity == "critical") return "load_critical"
        if ("нормал" in text || "сниз" in text || "зниз" in text) return "load_normal"
        return "load_warning"
    }

    if (category == "thermal") {
        if ("нормал" in text) return "thermal_normal"
        if ("крит" in text || event.severity == "critical") return "thermal_critical"
        return "thermal_warning"
    }

    if (category == "inverter") {
        if ("исчез" in text || "зник" in text || "clear" in text) {
            return if ("warning" in text || "поперед" in text || "предуп" in text) {
                "inverter_warning_clear"
            } else {
                "inverter_fault_clear"
            }
        }
        if ("warning" in text || "поперед" in text || "предуп" in text) return "inverter_warning_active"
        return "inverter_fault_active"
    }

    if (category == "system") {
        if ("втрата" in text || "потер" in text || "connection_lost" in text) return "system_connection_lost"
        return "system_noise"
    }

    return "${category}_${event.severity}_${event.title}"
}

private fun notificationCategoryKey(event: EventLogUiItem): String {
    val kind = notificationKindFromKeyOnly(event.eventKey)

    if (kind != null) {
        return when {
            kind.startsWith("grid_") -> "grid"
            kind.startsWith("battery_") -> "battery"
            kind.startsWith("load_") -> "load"
            kind.startsWith("thermal_") ||
                kind.startsWith("battery_temp_") ||
                kind.startsWith("inverter_temp_") -> "thermal"
            kind.startsWith("inverter_") -> "inverter"
            kind.startsWith("tariff_") -> "settings"
            kind.startsWith("system_") ||
                kind.startsWith("server_") ||
                kind.startsWith("history_") ||
                kind.startsWith("fx_") ||
                kind.startsWith("aggregate_") ||
                kind.startsWith("post_collect_") -> "system"
            else -> "system"
        }
    }

    val raw = event.category.lowercase()
    val title = event.title.lowercase()
    val details = event.details.lowercase()
    val text = "$raw $title $details"

    return when {
        "grid" in text || "мереж" in text || "сеть" in text || "напруг" in text || "напряж" in text -> "grid"
        "battery" in text || "акб" in text || "акум" in text || "заряд" in text -> "battery"
        "load" in text || "навантаж" in text || "нагруз" in text || "потреб" in text -> "load"
        "thermal" in text || "темпера" in text || "перегр" in text -> "thermal"
        "inverter" in text || "інвертор" in text || "инвертор" in text || "fault" in text || "warningcode" in text -> "inverter"
        "settings" in text || "налашт" in text || "настрой" in text || "тариф" in text -> "settings"
        else -> "system"
    }
}

private fun notificationKindFromKeyOnly(eventKey: String): String? {
    val key = eventKey.trim()
    if (key.isEmpty()) return null

    return when (key) {
        "test_grid_lost_high" -> "grid_lost_possible_zubr_high"
        "test_grid_lost_low" -> "grid_lost_possible_zubr_low"
        "test_grid_restored" -> "grid_restored"
        "test_battery_low" -> "battery_soc_warning"
        "test_load_critical" -> "load_critical"
        else -> key
    }
}