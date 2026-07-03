package com.example.ananya.data.model

import com.google.android.gms.maps.model.LatLng

data class Hazard(
    val id: String = "",
    val type: HazardType = HazardType.BROKEN_STREETLIGHT,
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val timestamp: Long = 0L,
    val reportedBy: String = "",
    val upvotes: List<String> = emptyList(),
    val downvotes: List<String> = emptyList()
) {
    val latLng: LatLng get() = LatLng(latitude, longitude)
    val netVotes: Int get() = upvotes.size - downvotes.size
}

enum class HazardType(val label: String, val emoji: String, val isPositive: Boolean = false) {
    BROKEN_STREETLIGHT("Broken Streetlight", "💡"),
    AGGRESSIVE_DOGS("Aggressive Dogs", "🐕"),
    UNSAFE_CROWD("Unsafe Crowd", "👥"),
    DARK_ALLEY("Dark Alley", "🌑"),
    NO_SIDEWALK("No Sidewalk", "🚧"),
    POLICE_PRESENCE("Police Checkpoint", "🚓", true),
    WELL_LIT("Well-Lit Area", "🌟", true),
    SAFE_HAVEN("Safe Haven", "🏪", true)
}
