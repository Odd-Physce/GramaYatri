package com.gramayatri.app.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gramayatri.app.data.models.Ping
import com.gramayatri.app.data.models.Route
import com.gramayatri.app.data.models.Stop
import com.gramayatri.app.data.repository.AuthRepository
import com.gramayatri.app.data.repository.RouteRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.concurrent.TimeUnit
import javax.inject.Inject

data class StopWithEta(
    val stop: Stop,
    val etaMillis: Long?,
    val isPassed: Boolean,
    val isCurrent: Boolean,
    val etaMinutes: Long? = null,
    val confidenceScore: Float = 1.0f
)

sealed class BusUiState {
    object Loading : BusUiState()
    data class Success(val routes: List<Route>) : BusUiState()
    data class Error(val message: String) : BusUiState()
    object Empty : BusUiState()
    object Offline : BusUiState()
}

@HiltViewModel
class BusViewModel @Inject constructor(
    private val routeRepository: RouteRepository,
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<BusUiState>(BusUiState.Loading)
    val uiState: StateFlow<BusUiState> = _uiState.asStateFlow()

    private val _routes = MutableStateFlow<List<Route>>(emptyList())
    val routes: StateFlow<List<Route>> = _routes.asStateFlow()

    private val _selectedRouteId = MutableStateFlow<String?>(null)

    private var routesJob: kotlinx.coroutines.Job? = null

    private val _isRefreshing = MutableStateFlow(false)
    val isRefreshing: StateFlow<Boolean> = _isRefreshing.asStateFlow()

    private val _pingEvent = MutableSharedFlow<String>()
    val pingEvent: SharedFlow<String> = _pingEvent.asSharedFlow()

    @OptIn(ExperimentalCoroutinesApi::class)
    val selectedRoutePings: StateFlow<List<Ping>> = _selectedRouteId
        .filterNotNull()
        .flatMapLatest { routeRepository.getPingsForRoute(it) }
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    val selectedRouteStopsWithEta: StateFlow<List<StopWithEta>> = combine(
        _routes, _selectedRouteId, selectedRoutePings
    ) { allRoutes, routeId, pings ->
        if (routeId == null) return@combine emptyList()
        val route = allRoutes.find { it.routeId == routeId } ?: return@combine emptyList()
        val stops = route.stops.values.sortedBy { it.order }
        val latestPing = pings.firstOrNull()
        calculateEtas(stops, latestPing)
    }.stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    val selectedRoute: StateFlow<Route?> = combine(_routes, _selectedRouteId) { routes, id ->
        routes.find { it.routeId == id }
    }.stateIn(viewModelScope, SharingStarted.Lazily, null)

    init {
        loadRoutes()
    }

    fun loadRoutes() {
        routesJob?.cancel()
        routesJob = viewModelScope.launch {
            _uiState.value = BusUiState.Loading
            try {
                routeRepository.getRoutes()
                    .catch { e ->
                        Log.e("BusViewModel", "Flow collection error", e)
                        emitAll(routeRepository.getRoutesOffline())
                    }
                    .collect { routes ->
                        _routes.value = routes
                        _uiState.value = if (routes.isEmpty()) BusUiState.Empty else BusUiState.Success(routes)
                    }
            } catch (e: Exception) {
                Log.e("BusViewModel", "Load routes error", e)
                routeRepository.getRoutesOffline().collect { cached ->
                    _routes.value = cached
                    _uiState.value = if (cached.isEmpty()) BusUiState.Error(e.message ?: "Network error")
                    else BusUiState.Offline
                }
            }
        }
    }

    fun refresh() {
        viewModelScope.launch {
            _isRefreshing.value = true
            loadRoutes()
            _isRefreshing.value = false
        }
    }

    fun selectRoute(routeId: String) {
        _selectedRouteId.value = routeId
    }

    fun sendPing(routeId: String, stopId: String, userId: String, userName: String, pingType: String, delayMinutes: Int = 0) {
        viewModelScope.launch {
            val ping = Ping(
                userId = userId,
                stopId = stopId,
                timestamp = System.currentTimeMillis(),
                reporterName = userName,
                pingType = pingType,
                delayMinutes = delayMinutes
            )
            val result = routeRepository.addPing(routeId, ping)
            
            if (result.isSuccess) {
                // Increment contribution
                if (userId.isNotEmpty()) {
                    authRepository.incrementContribution(userId)
                }
                val message = when (pingType) {
                    "PASSED_ME" -> "✅ Bus location reported!"
                    "ON_BUS"    -> "🚌 Riding update sent!"
                    "DELAYED"   -> "⚠️ Delay reported!"
                    "CANCELED"  -> "🚨 Cancellation reported!"
                    else        -> "Report sent!"
                }
                _pingEvent.emit(message)
            } else {
                _pingEvent.emit("❌ Failed to send report. Will retry offline.")
                routeRepository.queuePingOffline(routeId, ping)
            }
        }
    }

    fun toggleFavoriteRoute(userId: String, routeId: String, isFavorite: Boolean) {
        routeRepository.toggleFavoriteRoute(userId, routeId, isFavorite)
    }

    fun saveRoute(route: Route) {
        viewModelScope.launch {
            routeRepository.saveRoute(route)
        }
    }

    private fun calculateEtas(stops: List<Stop>, latestPing: Ping?): List<StopWithEta> {
        if (stops.isEmpty()) return emptyList()
        if (latestPing == null) return stops.map { StopWithEta(it, null, false, false) }

        val pingStopIndex = stops.indexOfFirst { it.stopId == latestPing.stopId }
        if (pingStopIndex == -1) return stops.map { StopWithEta(it, null, false, false) }

        val isPositionReport = latestPing.pingType == "PASSED_ME" || latestPing.pingType == "ON_BUS"
        var accumulatedMins = 0L
        
        return stops.mapIndexed { i, stop ->
            try {
                when {
                    i < pingStopIndex -> StopWithEta(stop, null, isPassed = true, isCurrent = false)
                    i == pingStopIndex -> {
                        val isRecent = (System.currentTimeMillis() - latestPing.timestamp) < TimeUnit.MINUTES.toMillis(5)
                        val delaySecs = TimeUnit.MINUTES.toMillis(latestPing.delayMinutes.toLong())
                        
                        val isCurrentStop = isRecent && isPositionReport
                        val isPassedStop = !isRecent && isPositionReport

                        StopWithEta(
                            stop = stop,
                            etaMillis = latestPing.timestamp + delaySecs,
                            isPassed = isPassedStop,
                            isCurrent = isCurrentStop,
                            etaMinutes = 0,
                            confidenceScore = latestPing.confidence
                        )
                    }
                    else -> {
                        val prevStop = stops.getOrNull(i - 1)
                        accumulatedMins += prevStop?.avgTravelTimeToNext ?: 0L
                        val delaySecs = TimeUnit.MINUTES.toMillis(latestPing.delayMinutes.toLong())
                        val etaMs = latestPing.timestamp + delaySecs + TimeUnit.MINUTES.toMillis(accumulatedMins)
                        StopWithEta(
                            stop = stop,
                            etaMillis = etaMs,
                            isPassed = false,
                            isCurrent = false,
                            etaMinutes = accumulatedMins,
                            confidenceScore = (latestPing.confidence - (i - pingStopIndex) * 0.05f).coerceAtLeast(0.3f)
                        )
                    }
                }
            } catch (e: Exception) {
                StopWithEta(stop, null, false, false)
            }
        }
    }
}
