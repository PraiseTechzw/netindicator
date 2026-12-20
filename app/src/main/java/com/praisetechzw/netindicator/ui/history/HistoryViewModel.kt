package com.praisetechzw.netindicator.ui.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.praisetechzw.netindicator.domain.model.NetworkEvent
import com.praisetechzw.netindicator.domain.model.NetworkType
import com.praisetechzw.netindicator.domain.repository.NetworkRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

enum class EventTypeFilter(val label: String) {
    ALL("All"),
    WIFI("Wi-Fi"),
    MOBILE("Mobile"),
    OTHER("Other")
}

@HiltViewModel
class HistoryViewModel @Inject constructor(
    private val repository: NetworkRepository
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedFilter = MutableStateFlow(EventTypeFilter.ALL)
    val selectedFilter: StateFlow<EventTypeFilter> = _selectedFilter.asStateFlow()

    val events: StateFlow<List<NetworkEvent>> =
        repository.observeRecentEvents(200)
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val filteredEvents: StateFlow<List<NetworkEvent>> = combine(
        events,
        _searchQuery,
        _selectedFilter
    ) { allEvents, query, filter ->
        val normalized = query.trim().lowercase()
        allEvents.filter { event ->
            val matchesFilter = when (filter) {
                EventTypeFilter.ALL -> true
                EventTypeFilter.WIFI -> event.networkType == NetworkType.WIFI
                EventTypeFilter.MOBILE -> event.networkType.name.startsWith("MOBILE")
                EventTypeFilter.OTHER -> event.networkType != NetworkType.WIFI &&
                    !event.networkType.name.startsWith("MOBILE")
            }
            val matchesQuery = if (normalized.isEmpty()) true else {
                event.networkType.name.lowercase().contains(normalized) ||
                    (event.ssid?.lowercase()?.contains(normalized) == true) ||
                    (event.networkOperator?.lowercase()?.contains(normalized) == true) ||
                    (event.ipAddress?.lowercase()?.contains(normalized) == true)
            }
            matchesFilter && matchesQuery
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setFilter(filter: EventTypeFilter) {
        _selectedFilter.value = filter
    }

    fun clearEvents() = viewModelScope.launch {
        repository.clearEvents()
    }
}
