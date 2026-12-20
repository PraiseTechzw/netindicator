package com.praisetechzw.netindicator.ui.stats

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.praisetechzw.netindicator.domain.model.DailyUsageSummary
import com.praisetechzw.netindicator.domain.model.NetworkStats
import com.praisetechzw.netindicator.domain.repository.NetworkRepository
import com.praisetechzw.netindicator.domain.usecase.GetNetworkStatsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class StatsUiState(
    val stats: NetworkStats? = null,
    val isLoading: Boolean = false,
    val selectedRangeDays: Int = 7
)

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class StatsViewModel @Inject constructor(
    private val repository: NetworkRepository,
    private val getStatsUseCase: GetNetworkStatsUseCase
) : ViewModel() {

    private val _selectedRangeDays = MutableStateFlow(7)
    val selectedRangeDays: StateFlow<Int> = _selectedRangeDays.asStateFlow()

    private val _uiState = MutableStateFlow(StatsUiState(isLoading = true))
    val uiState: StateFlow<StatsUiState> = _uiState.asStateFlow()

    val dailyUsage: StateFlow<List<DailyUsageSummary>> =
        _selectedRangeDays
            .flatMapLatest { days -> repository.observeDailyUsageSequence(days) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    init {
        loadStats(7)
    }

    fun selectRange(days: Int) {
        if (_selectedRangeDays.value == days && _uiState.value.stats != null) return
        _selectedRangeDays.value = days
        loadStats(days)
    }

    fun loadStats(days: Int = _selectedRangeDays.value) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, selectedRangeDays = days)
            val stats = getStatsUseCase(days)
            _uiState.value = StatsUiState(stats = stats, isLoading = false, selectedRangeDays = days)
        }
    }
}
