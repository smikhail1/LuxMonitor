package com.mikhail.luxmonitor.feature_dashboard.vm

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.mikhail.luxmonitor.data.repository.EventsRepository
import com.mikhail.luxmonitor.data.repository.EventsRepositoryImpl
import com.mikhail.luxmonitor.domain.mapper.EventTextResolver
import com.mikhail.luxmonitor.domain.model.EventLogUiItem
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class EventsUiState(
    val loading: Boolean = true,
    val error: String? = null,
    val logs: List<EventLogUiItem> = emptyList()
)

class EventsViewModel(
    context: Context,
    private val repository: EventsRepository = EventsRepositoryImpl(context)
) : ViewModel() {

    private val _uiState = MutableStateFlow(EventsUiState())
    val uiState: StateFlow<EventsUiState> = _uiState.asStateFlow()

    init {
        startPolling()
    }

    private fun startPolling() {
        viewModelScope.launch {
            while (true) {
                loadEvents()
                delay(5000)
            }
        }
    }

    private suspend fun loadEvents() {
        try {
            val events = repository
                .getEvents(limit = 100)
                .map { EventTextResolver.map(it) }

            _uiState.value = EventsUiState(
                loading = false,
                error = null,
                logs = events
            )
        } catch (t: Throwable) {
            _uiState.value = EventsUiState(
                loading = false,
                error = t.message ?: "Не вдалося завантажити журнал подій",
                logs = _uiState.value.logs
            )
        }
    }
}

class EventsViewModelFactory(
    private val context: Context
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(EventsViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return EventsViewModel(context) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}