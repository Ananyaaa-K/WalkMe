package com.example.ananya.util

import com.example.ananya.data.model.Hazard
import com.example.ananya.data.model.SafetyInfo
import com.example.ananya.data.repository.MockSafetyData
import com.google.android.gms.maps.model.LatLng
import java.util.Calendar
import kotlin.math.*

object SafetyCalculator {

    fun calculateSafetyScore(
        location: LatLng, 
        nearbyHazards: List<Hazard>,
        weatherType: String = "Clear"
    ): SafetyInfo {
        val timeOfDay = getTimeOfDay()
        val isNight = timeOfDay == "Night"

        // Find closest zone
        val closestZone = MockSafetyData.safetyZones.minByOrNull { zone ->
            distanceInMeters(location, zone.center)
        }

        // Procedural baseline generation
        val baseHash = (location.latitude * 1234.56 + location.longitude * 7890.12).toInt()
        val fallbackLighting = 45 + (baseHash % 45).absoluteValue
        val fallbackShop = 40 + ((baseHash / 10) % 50).absoluteValue

        // ── Weather Penalties ──
        val weatherPenalty = when(weatherType) {
            "Rain" -> 12  // Harder to see, slippery roads
            "Fog"  -> 22  // Extremely low visibility
            "Storm" -> 30 // High danger, avoid travel
            else -> 0
        }

        // Individual factor scores
        var lightingScore = when {
            closestZone == null -> fallbackLighting
            distanceInMeters(location, closestZone.center) <= closestZone.radiusMeters ->
                if (isNight) (closestZone.lighting * 0.85).toInt() else closestZone.lighting
            else -> if (isNight) (fallbackLighting * 0.85).toInt() else fallbackLighting
        }.coerceIn(0, 100)

        // Weather reduces effective lighting/visibility
        if (weatherType != "Clear") {
            lightingScore = (lightingScore * 0.8).toInt()
        }

        val shopScore = when {
            closestZone == null -> fallbackShop
            distanceInMeters(location, closestZone.center) <= closestZone.radiusMeters ->
                closestZone.shopDensity
            else -> fallbackShop
        }.coerceIn(0, 100)

        val infraScore = when {
            closestZone == null -> 50
            distanceInMeters(location, closestZone.center) <= closestZone.radiusMeters ->
                closestZone.sidewalkCoverage
            else -> 50
        }.coerceIn(0, 100)

        val crowdScore = when (timeOfDay) {
            "Day"     -> (shopScore * 0.9).toInt().coerceIn(20, 100)
            "Evening" -> (shopScore * 0.75).toInt().coerceIn(15, 100)
            else      -> (shopScore * 0.45).toInt().coerceIn(5, 70)
        }

        // Hazard Calculation
        var hazardPenalty = 0
        var safetyBonus = 0
        nearbyHazards.forEach { hazard ->
            val dist = distanceInMeters(location, hazard.latLng)
            val scoreChange = when {
                dist < 100  -> 20
                dist < 300  -> 12
                dist < 600  -> 6
                else        -> 0
            }
            if (hazard.type.isPositive) safetyBonus += scoreChange
            else hazardPenalty += scoreChange
        }

        val hazardScore = (100 - hazardPenalty + safetyBonus).coerceIn(0, 100)

        // FINAL FORMULA with Weather Factor
        var finalScore = (
            lightingScore * 0.25 +
            crowdScore    * 0.20 +
            shopScore     * 0.15 +
            infraScore    * 0.15 +
            hazardScore   * 0.25
        ).toInt() - weatherPenalty

        finalScore = finalScore.coerceIn(0, 100)

        val weatherNote = if (weatherType != "Clear") " due to $weatherType" else ""
        val recommendation = when {
            finalScore >= 80 -> "Well-lit area with great infrastructure"
            finalScore >= 65 -> "Generally safe${weatherNote}; stay aware"
            finalScore >= 45 -> "Moderate safety${weatherNote}; use main roads"
            finalScore >= 25 -> "Low safety${weatherNote}; avoid shortcuts"
            else             -> "High Risk — Weather/Hazards making travel unsafe"
        }

        return SafetyInfo(
            overallScore  = finalScore,
            lightingScore = lightingScore,
            crowdScore    = crowdScore,
            hazardScore   = hazardScore,
            shopScore     = shopScore,
            timeOfDayFactor = "$timeOfDay | $weatherType",
            recommendation  = recommendation
        )
    }

    fun getTimeOfDay(): String {
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        return when (hour) {
            in 6..16  -> "Day"
            in 17..19 -> "Evening"
            else      -> "Night"
        }
    }

    fun distanceInMeters(a: LatLng, b: LatLng): Double {
        val R = 6371000.0
        val dLat = Math.toRadians(b.latitude - a.latitude)
        val dLon = Math.toRadians(b.longitude - a.longitude)
        val lat1 = Math.toRadians(a.latitude)
        val lat2 = Math.toRadians(b.latitude)
        val aVal = sin(dLat / 2).pow(2) + sin(dLon / 2).pow(2) * cos(lat1) * cos(lat2)
        return R * 2 * atan2(sqrt(aVal), sqrt(1 - aVal))
    }
}
