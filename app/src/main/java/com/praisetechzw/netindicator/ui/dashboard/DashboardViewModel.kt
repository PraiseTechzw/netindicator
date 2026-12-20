package com.praisetechzw.netindicator.ui.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.praisetechzw.netindicator.domain.model.DailyUsageSummary
import com.praisetechzw.netindicator.domain.repository.NetworkRepository
import com.praisetechzw.netindicator.engine.NetworkMonitor
import com.praisetechzw.netindicator.engine.NetworkSpeed
import com.praisetechzw.netindicator.engine.NetworkState
import com.praisetechzw.netindicator.engine.NetworkStateDetector
import com.praisetechzw.netindicator.engine.service.ServiceController
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject

data class DashboardUiState(
    val currentSpeed: NetworkSpeed = NetworkSpeed(0, 0, 0),
    val networkState: NetworkState = NetworkState.UNKNOWN,
    val isMonitoring: Boolean = false,
    val todayUsage: DailyUsageSummary? = null,
    val speedHistory: List<Long> = emptyList(),
    val peakSpeedBytesPerSec: Long = 0L
)

@HiltViewModel
class DashboardViewModel @Inject constructor(
    private val repository: NetworkRepository,
    networkMonitor: NetworkMonitor,
    stateDetector: NetworkStateDetector
) : ViewModel() {

    private val maxHistorySamples = 28
    private val historyBuffer = ArrayDeque<Long>()
    private var peakBps = 0L

    private val _uiState = MutableStateFlow(DashboardUiState())
    val uiState: StateFlow<DashboardUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            combine(
                networkMonitor.speedFlow,
                stateDetector.networkStateFlow,
                ServiceController.isRunning,
                repository.observeDailyUsage(LocalDate.now().toEpochDay())
            ) { speed, state, isRunning, usage ->
                if (isRunning) {
                    historyBuffer.addLast(speed.totalBytesPerSec)
                    while (historyBuffer.size > maxHistorySamples) {
                        historyBuffer.removeFirst()
                    }
                    if (speed.totalBytesPerSec > peakBps) {
                        peakBps = speed.totalBytesPerSec
                    }
                }
                DashboardUiState(
                    currentSpeed = speed,
                    networkState = state,
                    isMonitoring = isRunning,
                    todayUsage = usage,
                    speedHistory = historyBuffer.toList(),
                    peakSpeedBytesPerSec = peakBps
                )
            }.collect { combinedState ->
                _uiState.value = combinedState
            }
        }
    }
}
