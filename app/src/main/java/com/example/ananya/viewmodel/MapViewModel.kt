package com.example.ananya.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.ananya.data.model.Hazard
import com.example.ananya.data.model.HazardType
import com.example.ananya.data.model.SafetyInfo
import com.example.ananya.data.repository.HazardRepository
import com.example.ananya.util.LocationHelper
import com.example.ananya.util.SafetyCalculator
import com.example.ananya.util.VoiceAlertHelper
import com.google.android.gms.maps.model.LatLng
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class MapViewModel(application: Application) : AndroidViewModel(application) {
    private val hazardRepository = HazardRepository()
    val locationHelper = LocationHelper(application)

    // Voice alerts — speaks safety warnings when score drops below threshold
    private val voiceAlertHelper = VoiceAlertHelper(application)

    private val _currentLocation = MutableStateFlow(LocationHelper.DEFAULT_LOCATION)
    val currentLocation: StateFlow<LatLng> = _currentLocation.asStateFlow()

    private val _hazards = MutableStateFlow<List<Hazard>>(emptyList())
    val hazards: StateFlow<List<Hazard>> = _hazards.asStateFlow()

    private val _safetyInfo = MutableStateFlow(SafetyInfo())
    val safetyInfo: StateFlow<SafetyInfo> = _safetyInfo.asStateFlow()

    private val _showHeatmap = MutableStateFlow(false)
    val showHeatmap: StateFlow<Boolean> = _showHeatmap.asStateFlow()

    private val _userId = MutableStateFlow("")
    val userId: StateFlow<String> = _userId.asStateFlow()

    private val _weatherType = MutableStateFlow("Clear")
    val weatherType: StateFlow<String> = _weatherType.asStateFlow()

    init {
        val auth = Firebase.auth
        if (auth.currentUser != null) {
            _userId.value = auth.currentUser!!.uid
        } else {
            auth.signInAnonymously().addOnSuccessListener { result ->
                _userId.value = result.user?.uid ?: ""
            }
        }

        viewModelScope.launch {
            hazardRepository.observeHazards().collect { hazardList ->
                _hazards.value = hazardList
                updateSafetyScore(_currentLocation.value)
            }
        }
    }

    fun updateLocation(latLng: LatLng) {
        _currentLocation.value = latLng
        updateSafetyScore(latLng)
    }

    // Called when user taps a spot on the map — updates the safety score for that spot
    fun updateSafetyForLocation(latLng: LatLng) {
        updateSafetyScore(latLng)
    }

    fun setWeather(weather: String) {
        _weatherType.value = weather
        updateSafetyScore(_currentLocation.value)
    }

    fun startLocationUpdates() {
        viewModelScope.launch {
            locationHelper.getLocationUpdates().collect { latLng ->
                _currentLocation.value = latLng
                updateSafetyScore(latLng)
            }
        }
    }

    private fun updateSafetyScore(location: LatLng) {
        val info = SafetyCalculator.calculateSafetyScore(
            location, _hazards.value, _weatherType.value
        )
        _safetyInfo.value = info
        // Speak a voice alert if the area's safety score is low
        voiceAlertHelper.alertLowSafety(info.overallScore)
    }

    fun toggleHeatmap() {
        _showHeatmap.value = !_showHeatmap.value
    }

    fun reportHazard(type: HazardType, latLng: LatLng, onSuccess: () -> Unit, onFailure: () -> Unit) {
        hazardRepository.reportHazard(
            type = type,
            latitude = latLng.latitude,
            longitude = latLng.longitude,
            userId = _userId.value,
            onSuccess = onSuccess,
            onFailure = onFailure
        )
    }

    fun upvoteHazard(hazardId: String) {
        hazardRepository.upvoteHazard(hazardId, _userId.value)
    }

    fun downvoteHazard(hazardId: String) {
        hazardRepository.downvoteHazard(hazardId, _userId.value)
    }

    override fun onCleared() {
        super.onCleared()
        voiceAlertHelper.shutdown()
    }
}

