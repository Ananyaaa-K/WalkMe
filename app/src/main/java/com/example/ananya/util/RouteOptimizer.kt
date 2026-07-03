package com.example.ananya.util

import com.example.ananya.data.model.Hazard
import com.example.ananya.data.model.RouteStop
import com.google.android.gms.maps.model.LatLng
import kotlin.math.ceil

enum class TravelMode(val label: String, val emoji: String, val speedKmh: Double) {
    DRIVING("Driving", "🚗", 35.0),
    TWO_WHEELER("2-Wheeler", "🏍️", 40.0),
    TRANSIT("Transit", "🚌", 25.0),
    WALKING("Walking", "🚶", 5.0)
}

object RouteOptimizer {

    /**
     * Nearest-neighbor algorithm: always go to the closest unvisited stop next.
     */
    fun optimizeRoute(stops: List<RouteStop>, startLocation: LatLng): List<RouteStop> {
        if (stops.size <= 1) return stops

        val optimized = mutableListOf<RouteStop>()
        val remaining = stops.toMutableList()
        var currentLocation = startLocation

        while (remaining.isNotEmpty()) {
            val nearest = remaining.minByOrNull { stop ->
                SafetyCalculator.distanceInMeters(currentLocation, stop.latLng)
            }!!
            optimized.add(nearest)
            currentLocation = nearest.latLng
            remaining.remove(nearest)
        }

        return optimized.mapIndexed { index, stop ->
            stop.copy(order = index + 1)
        }
    }

    /**
     * Total route distance in kilometers.
     */
    fun calculateTotalDistance(stops: List<RouteStop>, startLocation: LatLng): Double {
        if (stops.isEmpty()) return 0.0
        var total = SafetyCalculator.distanceInMeters(startLocation, stops.first().latLng)
        for (i in 0 until stops.size - 1) {
            total += SafetyCalculator.distanceInMeters(stops[i].latLng, stops[i + 1].latLng)
        }
        // Multiply by 1.3 to account for road bends/turns vs straight line
        return (total / 1000.0) * 1.3
    }

    /**
     * Generates a list of LatLng points that simulate a road-following path (grid-style).
     */
    fun generateRoadPath(start: LatLng, stops: List<RouteStop>): List<LatLng> {
        val path = mutableListOf<LatLng>()
        var current = start
        path.add(current)

        stops.forEach { stop ->
            val target = stop.latLng
            
            // Create a mid-point for a 'city turn'
            // We use a slight variation to avoid perfect L-shapes
            val midLat = current.latitude + (target.latitude - current.latitude) * 0.4
            val midLng = current.longitude + (target.longitude - current.longitude) * 0.6
            
            path.add(LatLng(midLat, current.longitude)) // Turn 1
            path.add(LatLng(midLat, midLng))           // Mid section
            path.add(LatLng(target.latitude, midLng))  // Turn 2
            path.add(target)                           // Destination
            
            current = target
        }
        return path
    }

    /**
     * Estimated travel time in minutes based on TravelMode.
     */
    fun estimateTravelTime(distanceKm: Double, mode: TravelMode): Int {
        val timeMins = (distanceKm / mode.speedKmh * 60)
        return ceil(timeMins).toInt().coerceAtLeast(1)
    }

    /**
     * Average safety score across all stops on the route.
     * [weatherType] is forwarded to SafetyCalculator so weather affects the route score.
     */
    fun calculateRouteSafety(stops: List<RouteStop>, hazards: List<Hazard>, weatherType: String = "Clear"): Int {
        if (stops.isEmpty()) return 100
        val scores = stops.map { stop ->
            SafetyCalculator.calculateSafetyScore(stop.latLng, hazards, weatherType).overallScore
        }
        return scores.average().toInt()
    }

    /**
     * Count hazards within a radius along the route.
     */
    fun countRouteHazards(
        stops: List<RouteStop>,
        hazards: List<Hazard>,
        radiusMeters: Double = 300.0
    ): Int {
        return hazards.count { hazard ->
            stops.any { stop ->
                SafetyCalculator.distanceInMeters(stop.latLng, hazard.latLng) <= radiusMeters
            }
        }
    }
}
