package com.gramayatri.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gramayatri.app.data.models.Alert
import com.gramayatri.app.data.repository.AlertRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AlertViewModel @Inject constructor(
    private val alertRepository: AlertRepository
) : ViewModel() {

    private val _alerts = MutableStateFlow<List<Alert>>(emptyList())
    val alerts: StateFlow<List<Alert>> = _alerts.asStateFlow()

    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _submitEvent = MutableSharedFlow<String>()
    val submitEvent: SharedFlow<String> = _submitEvent.asSharedFlow()

    init {
        viewModelScope.launch {
            try {
                alertRepository.getAlerts().collect {
                    _alerts.value = it
                    _isLoading.value = false
                }
            } catch (e: Exception) {
                alertRepository.getAlertsOffline().collect {
                    _alerts.value = it
                    _isLoading.value = false
                }
            }
        }
    }

    fun submitAlert(alert: Alert) {
        viewModelScope.launch {
            alertRepository.submitAlert(alert)
                .onSuccess { _submitEvent.emit("Alert submitted! Community notified.") }
                .onFailure { _submitEvent.emit("Failed: ${it.message}") }
        }
    }

    val activeAlerts: StateFlow<List<Alert>> = alerts
        .map { it.filter { a -> a.isActive } }
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    val criticalAlerts: StateFlow<List<Alert>> = alerts
        .map { it.filter { a -> a.severity == "CRITICAL" || a.severity == "HIGH" } }
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())
}
