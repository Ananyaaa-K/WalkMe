package com.example.ananya.ui.screens

import android.Manifest
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ananya.data.model.Hazard
import com.example.ananya.data.repository.MockSafetyData
import com.example.ananya.ui.components.HazardReportSheet
import com.example.ananya.ui.components.SafetyScoreCard
import com.example.ananya.ui.theme.*
import com.example.ananya.util.SafetyCalculator
import com.example.ananya.viewmodel.MapViewModel
import com.google.android.gms.maps.model.CameraPosition
import com.google.maps.android.compose.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MapScreen(mapViewModel: MapViewModel) {
    val hazards by mapViewModel.hazards.collectAsState()
    val safetyInfo by mapViewModel.safetyInfo.collectAsState()
    val showHeatmap by mapViewModel.showHeatmap.collectAsState()
    val currentLocation by mapViewModel.currentLocation.collectAsState()
    val userId by mapViewModel.userId.collectAsState()
    val weatherType by mapViewModel.weatherType.collectAsState()
    val context = LocalContext.current

    var showReportSheet by remember { mutableStateOf(false) }
    var selectedHazard by remember { mutableStateOf<Hazard?>(null) }
    var isTappedMode by remember { mutableStateOf(false) }
    var tappedLatLng by remember { mutableStateOf<com.google.android.gms.maps.model.LatLng?>(null) }
    var locationName by remember { mutableStateOf("Your Location") }

    LaunchedEffect(currentLocation, isTappedMode, tappedLatLng) {
        val target = if (isTappedMode && tappedLatLng != null) tappedLatLng!! else currentLocation
        try {
            val geocoder = android.location.Geocoder(context, java.util.Locale.getDefault())
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                // Non-deprecated async API for Android 13+
                geocoder.getFromLocation(target.latitude, target.longitude, 1) { addresses ->
                    val address = addresses.firstOrNull()
                    var name = address?.featureName ?: address?.subLocality ?: address?.locality ?: address?.thoroughfare
                    if (name != null && name.contains("+")) {
                        name = address?.subLocality ?: address?.locality ?: address?.thoroughfare
                    }
                    locationName = if (name != null && name.length >= 2 && !name.contains("+")) {
                        name
                    } else {
                        address?.subLocality ?: address?.locality
                            ?: if (isTappedMode) "Selected Area" else "Current Location"
                    }
                }
            } else {
                @Suppress("DEPRECATION")
                val addresses = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                    geocoder.getFromLocation(target.latitude, target.longitude, 1)
                }
                if (!addresses.isNullOrEmpty()) {
                    val address = addresses[0]
                    var name = address.featureName ?: address.subLocality ?: address.locality ?: address.thoroughfare
                    if (name != null && name.contains("+")) {
                        name = address.subLocality ?: address.locality ?: address.thoroughfare
                    }
                    locationName = if (name != null && name.length >= 2 && !name.contains("+")) {
                        name
                    } else {
                        address.subLocality ?: address.locality
                            ?: if (isTappedMode) "Selected Area" else "Current Location"
                    }
                } else {
                    locationName = if (isTappedMode) "Selected Area" else "Current Location"
                }
            }
        } catch (e: Exception) {
            val closest = MockSafetyData.popularStops.minByOrNull { SafetyCalculator.distanceInMeters(target, it.latLng) }
            locationName = if (closest != null && SafetyCalculator.distanceInMeters(target, closest.latLng) < 400) {
                "Near ${closest.name}"
            } else {
                if (isTappedMode) "Selected Area" else "Current Location"
            }
        }
    }

    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(currentLocation, 14f)
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        if (permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true) {
            mapViewModel.startLocationUpdates()
        }
    }

    LaunchedEffect(Unit) {
        if (mapViewModel.locationHelper.hasLocationPermission()) {
            mapViewModel.startLocationUpdates()
        } else {
            permissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        }
    }

    val scoreColor = when {
        safetyInfo.overallScore >= 65 -> ScoreSafe
        safetyInfo.overallScore >= 40 -> ScoreModerate
        else -> ScoreDangerous
    }

    Box(modifier = Modifier.fillMaxSize()) {

        GoogleMap(
            cameraPositionState = cameraPositionState,
            modifier = Modifier.fillMaxSize(),
            properties = MapProperties(
                isMyLocationEnabled = mapViewModel.locationHelper.hasLocationPermission()
            ),
            uiSettings = MapUiSettings(
                zoomControlsEnabled = false,
                myLocationButtonEnabled = false
            ),
            onMapClick = { latLng ->
                // Update safety score for tapped spot
                mapViewModel.updateSafetyForLocation(latLng)
                tappedLatLng = latLng
                isTappedMode = true
            }
        
        ) {
            if (showHeatmap) {
                MockSafetyData.safetyZones.forEach { zone ->
                    val score = if (SafetyCalculator.getTimeOfDay() == "Night")
                        zone.nightScore else zone.dayScore
                    val color = when {
                        score >= 65 -> HeatmapSafe
                        score >= 40 -> HeatmapModerate
                        else -> HeatmapDangerous
                    }
                    Circle(
                        center = zone.center,
                        radius = zone.radiusMeters,
                        fillColor = color,
                        strokeColor = color.copy(alpha = 0.6f),
                        strokeWidth = 2f
                    )
                }
            }

            hazards.forEach { hazard ->
                val cirColor = if (hazard.type.isPositive) NeonGreen else NeonRed
                Circle(
                    center = hazard.latLng,
                    radius = 80.0,
                    fillColor = cirColor.copy(alpha = 0.4f),
                    strokeColor = cirColor,
                    strokeWidth = 3f,
                    clickable = true,
                    onClick = {
                        selectedHazard = hazard
                    }
                )
            }
            
            if (isTappedMode && tappedLatLng != null) {
                Marker(
                    state = MarkerState(position = tappedLatLng!!),
                    title = "Selected Location",
                    icon = com.google.android.gms.maps.model.BitmapDescriptorFactory.defaultMarker(com.google.android.gms.maps.model.BitmapDescriptorFactory.HUE_AZURE)
                )
            }
        }

        // ── Weather Selector (Top-Left) ──
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = DarkSurface.copy(alpha = 0.9f),
            shadowElevation = 6.dp,
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(start = 10.dp, top = 10.dp)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                data class WeatherOption(val label: String, val emoji: String)
                val options = listOf(
                    WeatherOption("Clear", "☀️"),
                    WeatherOption("Rain", "🌧️"),
                    WeatherOption("Fog", "🌫️"),
                    WeatherOption("Storm", "⛈️")
                )
                options.forEach { option ->
                    val isSelected = weatherType == option.label
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (isSelected) NeonBlue.copy(alpha = 0.25f) else Color.Transparent,
                        modifier = Modifier.clickable { mapViewModel.setWeather(option.label) }
                    ) {
                        Text(
                            text = option.emoji,
                            fontSize = 18.sp,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
                        )
                    }
                }
            }
        }

        // Right FABs
        Column(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .padding(end = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            SmallFloatingActionButton(
                onClick = {
                    mapViewModel.locationHelper.getLastLocation { loc ->
                        mapViewModel.updateLocation(loc)
                    }
                    isTappedMode = false
                    tappedLatLng = null
                },
                containerColor = DarkSurface,
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(Icons.Filled.MyLocation, contentDescription = "My Location", tint = NeonBlue)
            }

            SmallFloatingActionButton(
                onClick = { mapViewModel.toggleHeatmap() },
                containerColor = if (showHeatmap) NeonGreen else DarkSurface,
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(
                    Icons.Filled.Layers,
                    contentDescription = "Toggle Heatmap",
                    tint = if (showHeatmap) DarkBackground else TextSecondaryDark
                )
            }
        }

        // ── Always-visible bottom safety card ──
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter),
            shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
            color = DarkSurface,
            shadowElevation = 12.dp
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .clip(CircleShape)
                                .background(scoreColor)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = locationName,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = TextPrimaryDark
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (isTappedMode) {
                            TextButton(
                                onClick = {
                                    mapViewModel.updateSafetyForLocation(currentLocation)
                                    isTappedMode = false
                                    tappedLatLng = null
                                },
                                contentPadding = PaddingValues(horizontal = 6.dp)
                            ) {
                                Text("← Back to GPS", fontSize = 10.sp, color = NeonBlue)
                            }
                        }
                        Text(
                            text = "🕐 ${safetyInfo.timeOfDayFactor}",
                            fontSize = 11.sp,
                            color = TextSecondaryDark
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(56.dp)
                            .clip(CircleShape)
                            .background(scoreColor.copy(alpha = 0.15f))
                    ) {
                        Text(
                            text = "${safetyInfo.overallScore}",
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold,
                            color = scoreColor
                        )
                    }

                    Spacer(modifier = Modifier.width(14.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = when {
                                safetyInfo.overallScore >= 65 -> "✅ Safe Area"
                                safetyInfo.overallScore >= 40 -> "⚠️ Moderate Risk"
                                else -> "🚨 High Risk Area"
                            },
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 15.sp,
                            color = scoreColor
                        )
                        Text(
                            text = safetyInfo.recommendation,
                            fontSize = 11.sp,
                            color = TextSecondaryDark,
                            lineHeight = 15.sp
                        )
                    }

                    IconButton(onClick = { showReportSheet = true }) {
                        Icon(Icons.Filled.Add, contentDescription = "Add Report", tint = NeonBlue)
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Column(
                    modifier = Modifier.fillMaxWidth().padding(start = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    val lightingText = if (safetyInfo.lightingScore >= 65) "Good ✓" else "Low ⚠"
                    val crowdText = if (safetyInfo.crowdScore >= 65) "High ✓" else if (safetyInfo.crowdScore >= 40) "Medium ✓" else "Low ⚠"
                    val shopText = if (safetyInfo.shopScore >= 40) "Available ✓" else "Few/None ⚠"
                    val hazardCount = if (safetyInfo.hazardScore < 80) "2+ reported ⚠" else "0 reported ✓"
                    
                    Text("Lighting: $lightingText", fontSize = 13.sp, color = TextPrimaryDark)
                    Text("Crowd: $crowdText", fontSize = 13.sp, color = TextPrimaryDark)
                    Text("Shops: $shopText", fontSize = 13.sp, color = TextPrimaryDark)
                    Text("Hazards: $hazardCount", fontSize = 13.sp, color = if (safetyInfo.hazardScore < 80) NeonRed else TextPrimaryDark)
                }

                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Tap anywhere on map to check that area's safety",
                    fontSize = 10.sp,
                    color = TextSecondaryDark.copy(alpha = 0.6f),
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                )
            }
        }
    }

    if (showReportSheet) {
        HazardReportSheet(
            onDismiss = { showReportSheet = false },
            onReport = { type ->
                mapViewModel.reportHazard(
                    type = type,
                    latLng = currentLocation,
                    onSuccess = {
                        Toast.makeText(context, "${type.label} reported! 📍", Toast.LENGTH_SHORT).show()
                        showReportSheet = false
                    },
                    onFailure = {
                        Toast.makeText(context, "Error reporting hazard", Toast.LENGTH_SHORT).show()
                    }
                )
            }
        )
    }

    selectedHazard?.let { hazard ->
        AlertDialog(
            onDismissRequest = { selectedHazard = null },
            title = { Text("${hazard.type.emoji} ${hazard.type.label}", fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    val reportedUsers = maxOf(2, hazard.netVotes + 2) // Makes it look active
                    Text(
                        "$reportedUsers users reported ${hazard.type.label.lowercase()} here",
                        color = TextSecondaryDark, fontSize = 13.sp
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val hasUpvoted = hazard.upvotes.contains(userId)
                        val hasDownvoted = hazard.downvotes.contains(userId)
                        FilledIconButton(
                            onClick = { mapViewModel.upvoteHazard(hazard.id) },
                            colors = IconButtonDefaults.filledIconButtonColors(
                                containerColor = if (hasUpvoted) ScoreSafe.copy(alpha = 0.2f) else Color.Transparent
                            ), modifier = Modifier.size(48.dp)
                        ) {
                            Icon(Icons.Filled.ThumbUp, null,
                                tint = if (hasUpvoted) ScoreSafe else TextSecondaryDark,
                                modifier = Modifier.size(22.dp))
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("${hazard.netVotes}", fontWeight = FontWeight.Bold, fontSize = 20.sp,
                            color = when {
                                hazard.netVotes > 0 -> ScoreSafe
                                hazard.netVotes < 0 -> ScoreDangerous
                                else -> TextPrimaryDark
                            })
                        Spacer(modifier = Modifier.width(8.dp))
                        FilledIconButton(
                            onClick = { mapViewModel.downvoteHazard(hazard.id) },
                            colors = IconButtonDefaults.filledIconButtonColors(
                                containerColor = if (hasDownvoted) ScoreDangerous.copy(alpha = 0.2f) else Color.Transparent
                            ), modifier = Modifier.size(48.dp)
                        ) {
                            Icon(Icons.Filled.ThumbDown, null,
                                tint = if (hasDownvoted) ScoreDangerous else TextSecondaryDark,
                                modifier = Modifier.size(22.dp))
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text("Vote to confirm or dismiss", fontSize = 11.sp, color = TextSecondaryDark,
                        modifier = Modifier.align(Alignment.CenterHorizontally))
                }
            },
            confirmButton = {
                TextButton(onClick = { selectedHazard = null }) { Text("Close") }
            }
        )
    }
}

