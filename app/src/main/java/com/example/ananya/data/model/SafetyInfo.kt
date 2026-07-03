package com.example.ananya.data.model

data class SafetyInfo(
    val overallScore: Int = 50,
    val lightingScore: Int = 50,
    val crowdScore: Int = 50,
    val hazardScore: Int = 50,
    val shopScore: Int = 50,
    val timeOfDayFactor: String = "Day",
    val recommendation: String = "Calculating safety..."
)
