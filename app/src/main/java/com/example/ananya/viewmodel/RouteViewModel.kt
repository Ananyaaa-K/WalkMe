package com.example.ananya.viewmodel

import androidx.lifecycle.ViewModel
import com.example.ananya.data.model.Hazard
import com.example.ananya.data.model.RouteStop
import com.example.ananya.data.repository.MockSafetyData
import com.example.ananya.util.RouteOptimizer
import com.google.android.gms.maps.model.LatLng
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import com.example.ananya.util.TravelMode

class RouteViewModel : ViewModel() {

    private val _stops = MutableStateFlow<List<RouteStop>>(emptyList())
    val stops: StateFlow<List<RouteStop>> = _stops.asStateFlow()

    private val _isSafestMode = MutableStateFlow(true)
    val isSafestMode: StateFlow<Boolean> = _isSafestMode.asStateFlow()
    
    private val _travelMode = MutableStateFlow(TravelMode.DRIVING)
    val travelMode: StateFlow<TravelMode> = _travelMode.asStateFlow()

    private val _totalDistance = MutableStateFlow(0.0)
    val totalDistance: StateFlow<Double> = _totalDistance.asStateFlow()

    private val _estimatedTime = MutableStateFlow(0)
    val estimatedTime: StateFlow<Int> = _estimatedTime.asStateFlow()

    private val _routeSafety = MutableStateFlow(100)
    val routeSafety: StateFlow<Int> = _routeSafety.asStateFlow()

    private val _routeHazards = MutableStateFlow(0)
    val routeHazards: StateFlow<Int> = _routeHazards.asStateFlow()

    val popularStops = MockSafetyData.popularStops

    fun addStop(name: String, latLng: LatLng) {
        val newStop = RouteStop(
            name = name,
            latLng = latLng,
            order = _stops.value.size + 1
        )
        _stops.value = _stops.value + newStop
    }

    fun removeStop(index: Int) {
        if (index < 0 || index >= _stops.value.size) return
        _stops.value = _stops.value.toMutableList().apply {
            removeAt(index)
        }.mapIndexed { i, stop -> stop.copy(order = i + 1) }
    }

    fun optimizeRoute(startLocation: LatLng, hazards: List<Hazard>, weatherType: String = "Clear") {
        val optimized = RouteOptimizer.optimizeRoute(_stops.value, startLocation)
        _stops.value = optimized
        updateRouteStats(startLocation, hazards, weatherType)
    }

    fun toggleMode() {
        _isSafestMode.value = !_isSafestMode.value
    }

    /**
     * Recalculates distance, ETA, safety score, and hazard count for the current route.
     * [weatherType] is forwarded to SafetyCalculator so bad weather reduces the route score.
     */
    fun updateRouteStats(startLocation: LatLng, hazards: List<Hazard>, weatherType: String = "Clear") {
        val distance = RouteOptimizer.calculateTotalDistance(_stops.value, startLocation)
        _totalDistance.value = distance
        _estimatedTime.value = RouteOptimizer.estimateTravelTime(distance, _travelMode.value)
        _routeSafety.value = RouteOptimizer.calculateRouteSafety(_stops.value, hazards, weatherType)
        _routeHazards.value = RouteOptimizer.countRouteHazards(_stops.value, hazards)
    }

    fun clearStops() {
        _stops.value = emptyList()
        _totalDistance.value = 0.0
        _estimatedTime.value = 0
        _routeSafety.value = 100
        _routeHazards.value = 0
    }

    fun setTravelMode(mode: TravelMode, startLocation: LatLng, hazards: List<Hazard>, weatherType: String = "Clear") {
        _travelMode.value = mode
        if (_stops.value.isNotEmpty()) {
            updateRouteStats(startLocation, hazards, weatherType)
        }
    }
}
