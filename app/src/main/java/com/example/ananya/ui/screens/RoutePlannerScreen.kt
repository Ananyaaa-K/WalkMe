package com.example.ananya.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ananya.data.model.RouteStop
import com.example.ananya.data.repository.PopularStop
import com.example.ananya.ui.components.RouteSummaryCard
import com.example.ananya.ui.theme.*
import com.example.ananya.util.SafetyCalculator
import com.example.ananya.viewmodel.MapViewModel
import com.example.ananya.viewmodel.RouteViewModel
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.LatLngBounds
import com.google.maps.android.compose.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RoutePlannerScreen(routeViewModel: RouteViewModel, mapViewModel: MapViewModel) {
    val stops by routeViewModel.stops.collectAsState()
    val isSafestMode by routeViewModel.isSafestMode.collectAsState()
    val totalDistance by routeViewModel.totalDistance.collectAsState()
    val estimatedTime by routeViewModel.estimatedTime.collectAsState()
    val routeSafety by routeViewModel.routeSafety.collectAsState()
    val routeHazards by routeViewModel.routeHazards.collectAsState()
    val currentLocation by mapViewModel.currentLocation.collectAsState()
    val hazards by mapViewModel.hazards.collectAsState()
    val weatherType by mapViewModel.weatherType.collectAsState()

    var showAddStopDialog by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }

    // Map tap state
    var tappedLatLng by remember { mutableStateOf<LatLng?>(null) }
    var showMapTapDialog by remember { mutableStateOf(false) }

    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(currentLocation, 13f)
    }

    // Find nearest known place to a tapped point
    fun nearestPlaces(latLng: LatLng): List<PopularStop> {
        return routeViewModel.popularStops
            .sortedBy { SafetyCalculator.distanceInMeters(latLng, it.latLng) }
            .take(3)
    }

    // Editable Start Location
    var customStartName by remember { mutableStateOf("Current Location") }
    var customStartLatLng by remember { mutableStateOf<LatLng?>(null) }
    var isEditingStart by remember { mutableStateOf(false) }

    val travelMode by routeViewModel.travelMode.collectAsState()

    // ── Auto-Zoom to Route ──
    LaunchedEffect(stops, customStartLatLng) {
        if (stops.isNotEmpty()) {
            val builder = LatLngBounds.builder()
            builder.include(customStartLatLng ?: currentLocation)
            stops.forEach { builder.include(it.latLng) }
            val bounds = builder.build()
            cameraPositionState.animate(
                update = CameraUpdateFactory.newLatLngBounds(bounds, 150),
                durationMs = 1000
            )
        }
    }

    BottomSheetScaffold(
        scaffoldState = rememberBottomSheetScaffoldState(),
        sheetContainerColor = DarkSurface,
        sheetPeekHeight = if (stops.isEmpty()) 160.dp else 280.dp,
        sheetShape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
        sheetContent = {
            Column(modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)) {
                // ── Travel Modes Header ──
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    com.example.ananya.util.TravelMode.values().forEach { mode ->
                        val isSelected = mode == travelMode
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = if (isSelected) NeonBlue.copy(alpha = 0.2f) else Color.Transparent,
                            modifier = Modifier.clickable { routeViewModel.setTravelMode(mode, customStartLatLng ?: currentLocation, hazards, weatherType) }
                        ) {
                            Row(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                                Text(mode.emoji, fontSize = 16.sp)
                                if (isSelected) {
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(mode.label, fontSize = 12.sp, color = NeonBlue, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
                HorizontalDivider(color = DarkSurfaceVariant)

                // ── Empty State ──
                if (stops.isEmpty()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable {
                                    isEditingStart = true
                                    showAddStopDialog = true 
                                }
                                .padding(4.dp)
                        ) {
                            Box(modifier = Modifier.size(10.dp).clip(CircleShape).background(NeonGreen))
                            Spacer(modifier = Modifier.width(12.dp))
                            val startText = if (customStartName == "Current Location") "Current Location" else customStartName
                            Text("📍 Start: $startText", fontSize = 13.sp, color = TextPrimaryDark)
                            Spacer(modifier = Modifier.width(8.dp))
                            Icon(Icons.Filled.Edit, contentDescription = "Edit Start", tint = TextSecondaryDark, modifier = Modifier.size(14.dp))
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = NeonGreen.copy(alpha = 0.08f),
                            modifier = Modifier.fillMaxWidth().height(50.dp).clickable { showAddStopDialog = true }
                        ) {
                            Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.Search, contentDescription = null, tint = NeonGreen, modifier = Modifier.size(20.dp))
                                Spacer(modifier = Modifier.width(10.dp))
                                Text("Where do you want to go?", fontSize = 14.sp, color = TextSecondaryDark)
                            }
                        }
                    }
                } 
                // ── Active Stops Panel ──
                else {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = if (!isSafestMode) "Route A → ⚡ Fastest (score ${maxOf(45, routeSafety - 15)})" else "Route A → ⚪ Fastest",
                                fontSize = 13.sp,
                                color = if (!isSafestMode) NeonBlue else TextSecondaryDark,
                                fontWeight = if (!isSafestMode) FontWeight.Bold else FontWeight.Normal,
                                modifier = Modifier.clickable { if (isSafestMode) routeViewModel.toggleMode() }
                            )
                            Text(
                                text = if (isSafestMode) "Route B → 🟢 Safest (score ${maxOf(80, routeSafety)})" else "Route B → ⚪ Safest",
                                fontSize = 13.sp,
                                color = if (isSafestMode) ScoreSafe else TextSecondaryDark,
                                fontWeight = if (isSafestMode) FontWeight.Bold else FontWeight.Normal,
                                modifier = Modifier.clickable { if (!isSafestMode) routeViewModel.toggleMode() }
                            )
                        }
                        TextButton(
                            onClick = { routeViewModel.clearStops(); tappedLatLng = null },
                            colors = ButtonDefaults.textButtonColors(contentColor = NeonRed)
                        ) { Text("Clear all", fontSize = 12.sp) }
                    }

                    HorizontalDivider(color = DarkSurfaceVariant)

                    LazyColumn(
                        modifier = Modifier.weight(1f, fill = false).heightIn(max = 400.dp).padding(horizontal = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        contentPadding = PaddingValues(vertical = 12.dp)
                    ) {
                        item {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .padding(horizontal = 4.dp, vertical = 2.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable {
                                        isEditingStart = true
                                        showAddStopDialog = true 
                                    }
                                    .padding(4.dp)
                            ) {
                                Box(modifier = Modifier.size(10.dp).clip(CircleShape).background(NeonGreen))
                                Spacer(modifier = Modifier.width(12.dp))
                                val startText = if (customStartName == "Current Location") "Start: Current Location" else "Start: $customStartName"
                                Text("📍 $startText", fontSize = 13.sp, fontWeight = FontWeight.Medium, color = TextPrimaryDark)
                                Spacer(modifier = Modifier.width(8.dp))
                                Icon(Icons.Filled.Edit, contentDescription = "Edit Start", tint = TextSecondaryDark, modifier = Modifier.size(14.dp))
                            }
                        }

                        itemsIndexed(stops) { index, stop ->
                            val prevLatLng = if (index == 0) (customStartLatLng ?: currentLocation) else stops[index - 1].latLng
                            val legDist = SafetyCalculator.distanceInMeters(prevLatLng, stop.latLng) / 1000.0
                            val prevName = if (index == 0) customStartName else stops[index - 1].name
                            
                            // Replaced confusing vertical bar with explicit distance labels
                            Row(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp).padding(start = 26.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.ArrowDownward, null, tint = DarkSurfaceVariant, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(String.format("Distance from %s to %s: %.1f km", if(prevName=="Current Location") "Start" else prevName, stop.name, legDist), 
                                    fontSize = 11.sp, color = TextSecondaryDark)
                            }

                            RouteStopCard(stop = stop, onRemove = {
                                routeViewModel.removeStop(index)
                                routeViewModel.updateRouteStats(customStartLatLng ?: currentLocation, hazards, weatherType)
                            })
                        }

                        item {
                            Spacer(modifier = Modifier.height(8.dp))
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = NeonGreen.copy(alpha = 0.08f),
                                modifier = Modifier.fillMaxWidth().height(45.dp).clickable { 
                                    isEditingStart = false
                                    showAddStopDialog = true 
                                }
                            ) {
                                Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Filled.Search, contentDescription = null, tint = NeonGreen, modifier = Modifier.size(20.dp))
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Text("+ Add another stop", fontSize = 14.sp, color = NeonGreen, fontWeight = FontWeight.SemiBold)
                                }
                            }
                        }
                    }

                    HorizontalDivider(color = DarkSurfaceVariant)
                    
                    val guideText = if (isSafestMode) "✅ Optimal safe route" else "⚠️ You are entering a low-light area\n→ Better alternative route available (Safest)"
                    Text(
                        text = guideText,
                        fontSize = 12.sp,
                        color = if (isSafestMode) ScoreSafe else SafeYellow,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp).clickable { if (!isSafestMode) routeViewModel.toggleMode() }
                    )

                    RouteSummaryCard(
                        totalDistance = totalDistance,
                        estimatedTime = estimatedTime,
                        safetyScore = routeSafety,
                        hazardCount = routeHazards,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                    )
                }
            }
        }
    ) { innerPadding ->
        // ── Map ──
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            GoogleMap(
                cameraPositionState = cameraPositionState,
                modifier = Modifier.fillMaxSize(),
                uiSettings = MapUiSettings(zoomControlsEnabled = false, myLocationButtonEnabled = false),
                onMapClick = { latLng ->
                    tappedLatLng = latLng
                    showMapTapDialog = true
                }
            ) {
                if (stops.isNotEmpty()) {
                    val roadPoints = com.example.ananya.util.RouteOptimizer.generateRoadPath(
                        customStartLatLng ?: currentLocation,
                        stops
                    )
                    Polyline(
                        points = roadPoints,
                        color = if (isSafestMode) ScoreSafe else NeonBlue,
                        width = 8f
                    )
                }
                Marker(state = MarkerState(position = customStartLatLng ?: currentLocation), title = "Start")
                tappedLatLng?.let { Marker(state = MarkerState(position = it), title = "Selected location") }
                stops.forEach { stop ->
                    Marker(state = MarkerState(position = stop.latLng), title = "${stop.order}. ${stop.name}")
                }
            }

            if (!showMapTapDialog) {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = DarkSurface.copy(alpha = 0.85f),
                    modifier = Modifier.align(Alignment.TopCenter).padding(top = 10.dp)
                ) {
                    Text("Tap map to pick a location", fontSize = 11.sp, color = TextSecondaryDark, modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp))
                }
            }
        }
    }

    // ── Map Tap Dialog ──
    if (showMapTapDialog && tappedLatLng != null) {
        val nearby = nearestPlaces(tappedLatLng!!)
        AlertDialog(
            onDismissRequest = { showMapTapDialog = false },
            containerColor = DarkSurface,
            title = {
                Text("📍 Selected Location", fontWeight = FontWeight.Bold, color = TextPrimaryDark)
            },
            text = {
                Column {
                    Text(
                        "Use this spot as a stop, or pick a nearby place:",
                        fontSize = 12.sp,
                        color = TextSecondaryDark
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    // Use exact tapped point
                    Button(
                        onClick = {
                            routeViewModel.addStop("Custom Location", tappedLatLng!!)
                            routeViewModel.updateRouteStats(customStartLatLng ?: currentLocation, hazards, weatherType)
                            showMapTapDialog = false
                            tappedLatLng = null
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = NeonGreen)
                    ) {
                        Icon(Icons.Filled.CheckCircle, contentDescription = null,
                            tint = DarkBackground, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Use this location", color = DarkBackground, fontWeight = FontWeight.Bold)
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Nearby places
                    Text("Nearby places:", fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold, color = TextSecondaryDark)
                    Spacer(modifier = Modifier.height(6.dp))

                    nearby.forEach { place ->
                        val dist = SafetyCalculator.distanceInMeters(tappedLatLng!!, place.latLng) / 1000.0
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = DarkSurfaceVariant.copy(alpha = 0.6f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 3.dp)
                                .clickable {
                                    routeViewModel.addStop(place.name, place.latLng)
                                    routeViewModel.updateRouteStats(customStartLatLng ?: currentLocation, hazards, weatherType)
                                    showMapTapDialog = false
                                    tappedLatLng = null
                                }
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                val catColor = when (place.category) {
                                    "University" -> NeonBlue
                                    "Hospital" -> NeonRed
                                    "Transport" -> SafeYellow
                                    else -> NeonGreen
                                }
                                Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(catColor))
                                Spacer(modifier = Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(place.name, fontSize = 13.sp,
                                        fontWeight = FontWeight.Medium, color = TextPrimaryDark)
                                    Text(place.category, fontSize = 10.sp, color = TextSecondaryDark)
                                }
                                Text(String.format("~%.1f km", dist), fontSize = 11.sp,
                                    color = NeonBlue, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showMapTapDialog = false; tappedLatLng = null }) {
                    Text("Cancel", color = TextSecondaryDark)
                }
            }
        )
    }

    // ── Search Dialog ──
    if (showAddStopDialog) {
        AlertDialog(
            onDismissRequest = { showAddStopDialog = false; searchQuery = ""; isEditingStart = false },
            containerColor = DarkSurface,
            title = { Text(if (isEditingStart) "Set Start Location" else "Add a Stop", fontWeight = FontWeight.Bold, color = TextPrimaryDark) },
            text = {
                Column {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text("Search place...", color = TextSecondaryDark) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        leadingIcon = {
                            Icon(Icons.Filled.Search, contentDescription = null, modifier = Modifier.size(20.dp))
                        }
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    if (searchQuery.isEmpty()) {
                        Text("Local places near you", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = TextPrimaryDark, modifier = Modifier.padding(bottom = 6.dp))
                        Row(modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf("Medical", "Grocery", "ATM", "Safe zones").forEach { cat ->
                                SuggestionChip(onClick = { searchQuery = cat },
                                    label = { Text(cat, fontSize = 11.sp) })
                            }
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                    }

                    val filtered = routeViewModel.popularStops.filter {
                        searchQuery.isEmpty() ||
                        it.name.contains(searchQuery, ignoreCase = true) ||
                        it.category.contains(searchQuery, ignoreCase = true)
                    }

                    Text("${filtered.size} locations", fontSize = 11.sp,
                        color = TextSecondaryDark, modifier = Modifier.padding(bottom = 4.dp))

                    LazyColumn(
                        modifier = Modifier.heightIn(max = 320.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        if (filtered.isEmpty() && searchQuery.isNotBlank()) {
                            item {
                                // No results fallback
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = SafeYellow.copy(alpha = 0.08f),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(14.dp)) {
                                        Text("No exact match found", fontWeight = FontWeight.SemiBold,
                                            fontSize = 13.sp, color = SafeYellow)
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Text("→ Tap on the map to select the location",
                                            fontSize = 12.sp, color = TextSecondaryDark)
                                        Text("→ Or add manually with the name you typed",
                                            fontSize = 12.sp, color = TextSecondaryDark)
                                        Spacer(modifier = Modifier.height(10.dp))
                                        Button(
                                            onClick = {
                                                val pinLocation = cameraPositionState.position.target
                                                if (isEditingStart) {
                                                    customStartName = searchQuery.trim()
                                                    customStartLatLng = pinLocation
                                                } else {
                                                    routeViewModel.addStop(searchQuery.trim(), pinLocation)
                                                }
                                                routeViewModel.updateRouteStats(customStartLatLng ?: currentLocation, hazards, weatherType)
                                                showAddStopDialog = false
                                                searchQuery = ""
                                                isEditingStart = false
                                            },
                                            modifier = Modifier.fillMaxWidth(),
                                            shape = RoundedCornerShape(10.dp),
                                            colors = ButtonDefaults.buttonColors(containerColor = NeonBlue)
                                        ) {
                                            Icon(Icons.Filled.Add, null, tint = Color.White,
                                                modifier = Modifier.size(18.dp))
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text("Add \"${searchQuery.trim()}\"", color = Color.White,
                                                fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                        }
                                    }
                                }
                            }
                        }

                        itemsIndexed(filtered) { _, stop ->
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = DarkSurfaceVariant.copy(alpha = 0.5f),
                                modifier = Modifier.fillMaxWidth().clickable {
                                    if (isEditingStart) {
                                        customStartName = stop.name
                                        customStartLatLng = stop.latLng
                                    } else {
                                        routeViewModel.addStop(stop.name, stop.latLng)
                                    }
                                    routeViewModel.updateRouteStats(customStartLatLng ?: currentLocation, hazards, weatherType)
                                    showAddStopDialog = false
                                    searchQuery = ""
                                    isEditingStart = false
                                }
                            ) {
                                Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                    val catColor = when (stop.category) {
                                        "University" -> NeonBlue
                                        "Hospital" -> NeonRed
                                        "Transport" -> SafeYellow
                                        else -> NeonGreen
                                    }
                                    val catIcon = when (stop.category) {
                                        "University" -> Icons.Filled.School
                                        "Hospital" -> Icons.Filled.LocalHospital
                                        "Transport" -> Icons.Filled.DirectionsBus
                                        "Shopping" -> Icons.Filled.ShoppingCart
                                        "Park" -> Icons.Filled.Nature
                                        "Food" -> Icons.Filled.Restaurant
                                        else -> Icons.Filled.Place
                                    }
                                    Icon(catIcon, null, tint = catColor, modifier = Modifier.size(20.dp))
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(stop.name, fontWeight = FontWeight.Medium,
                                            fontSize = 14.sp, color = TextPrimaryDark)
                                        Text(stop.category, fontSize = 11.sp, color = TextSecondaryDark)
                                    }
                                    val dist = SafetyCalculator.distanceInMeters(currentLocation, stop.latLng) / 1000.0
                                    Text(String.format("%.1f km", dist), fontSize = 11.sp,
                                        color = NeonBlue, fontWeight = FontWeight.SemiBold)
                                }
                            }
                        }

                        // "Can't find?" — always shown at bottom when typing
                        if (searchQuery.isNotBlank() && filtered.isNotEmpty()) {
                            item {
                                Spacer(modifier = Modifier.height(8.dp))
                                HorizontalDivider(color = DarkSurfaceVariant)
                                Spacer(modifier = Modifier.height(8.dp))
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = NeonBlue.copy(alpha = 0.07f),
                                    modifier = Modifier.fillMaxWidth().clickable {
                                        val pinLocation = cameraPositionState.position.target
                                        if (isEditingStart) {
                                            customStartName = searchQuery.trim()
                                            customStartLatLng = pinLocation
                                        } else {
                                            routeViewModel.addStop(searchQuery.trim(), pinLocation)
                                        }
                                        routeViewModel.updateRouteStats(customStartLatLng ?: currentLocation, hazards, weatherType)
                                        showAddStopDialog = false
                                        searchQuery = ""
                                        isEditingStart = false
                                    }
                                ) {
                                    Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Filled.Add, null, tint = NeonBlue, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text("Add \"${searchQuery.trim()}\" manually",
                                            fontSize = 13.sp, color = NeonBlue, fontWeight = FontWeight.Medium)
                                    }
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showAddStopDialog = false; searchQuery = ""; isEditingStart = false }) {
                    Text("Cancel", color = TextSecondaryDark)
                }
            }
        )
    }
}

@Composable
private fun RouteStopCard(stop: RouteStop, onRemove: () -> Unit) {
    Surface(shape = RoundedCornerShape(12.dp), color = DarkSurfaceVariant.copy(alpha = 0.5f)) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier.size(28.dp).clip(CircleShape).background(NeonGreen),
                contentAlignment = Alignment.Center
            ) {
                Text("${stop.order}", color = DarkBackground, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            }
            Spacer(modifier = Modifier.width(10.dp))
            Text(stop.name, modifier = Modifier.weight(1f),
                fontWeight = FontWeight.Medium, fontSize = 14.sp, color = TextPrimaryDark)
            IconButton(onClick = onRemove, modifier = Modifier.size(32.dp)) {
                Icon(Icons.Filled.Close, null, tint = NeonRed, modifier = Modifier.size(18.dp))
            }
        }
    }
}
