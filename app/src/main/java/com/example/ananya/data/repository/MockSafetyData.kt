package com.example.ananya.data.repository

import com.google.android.gms.maps.model.LatLng

data class SafetyZone(
    val center: LatLng,
    val name: String,
    val radiusMeters: Double = 500.0,
    val dayScore: Int,
    val nightScore: Int,
    val lighting: Int,
    val shopDensity: Int,
    val sidewalkCoverage: Int
)

data class PopularStop(
    val name: String,
    val latLng: LatLng,
    val category: String
)

object MockSafetyData {

    // Jaipur safety zones with realistic data
    val safetyZones = listOf(
        SafetyZone(
            center = LatLng(26.9239, 75.8267),
            name = "Hawa Mahal Area",
            dayScore = 85, nightScore = 55,
            lighting = 75, shopDensity = 90, sidewalkCoverage = 60
        ),
        SafetyZone(
            center = LatLng(26.9260, 75.8235),
            name = "City Palace",
            dayScore = 90, nightScore = 65,
            lighting = 80, shopDensity = 85, sidewalkCoverage = 70
        ),
        SafetyZone(
            center = LatLng(26.9124, 75.7873),
            name = "MI Road",
            dayScore = 88, nightScore = 70,
            lighting = 85, shopDensity = 95, sidewalkCoverage = 80
        ),
        SafetyZone(
            center = LatLng(26.9196, 75.7878),
            name = "Ajmeri Gate",
            dayScore = 75, nightScore = 45,
            lighting = 55, shopDensity = 70, sidewalkCoverage = 40
        ),
        SafetyZone(
            center = LatLng(26.8849, 75.8039),
            name = "Jawahar Nagar",
            dayScore = 80, nightScore = 60,
            lighting = 70, shopDensity = 65, sidewalkCoverage = 75
        ),
        SafetyZone(
            center = LatLng(26.9055, 75.8137),
            name = "Johari Bazaar",
            dayScore = 82, nightScore = 50,
            lighting = 65, shopDensity = 95, sidewalkCoverage = 45
        ),
        SafetyZone(
            center = LatLng(26.9481, 75.7392),
            name = "Vaishali Nagar",
            dayScore = 85, nightScore = 68,
            lighting = 78, shopDensity = 80, sidewalkCoverage = 85
        ),
        SafetyZone(
            center = LatLng(26.8500, 75.8050),
            name = "Malviya Nagar",
            dayScore = 87, nightScore = 72,
            lighting = 80, shopDensity = 75, sidewalkCoverage = 80
        ),
        SafetyZone(
            center = LatLng(26.8555, 75.7614),
            name = "Mansarovar",
            dayScore = 83, nightScore = 65,
            lighting = 72, shopDensity = 70, sidewalkCoverage = 78
        ),
        SafetyZone(
            center = LatLng(26.9400, 75.7900),
            name = "Bani Park",
            dayScore = 78, nightScore = 52,
            lighting = 60, shopDensity = 55, sidewalkCoverage = 65
        ),
        SafetyZone(
            center = LatLng(26.9377, 75.8155),
            name = "Nahargarh Foothills",
            radiusMeters = 600.0,
            dayScore = 65, nightScore = 30,
            lighting = 25, shopDensity = 10, sidewalkCoverage = 20
        ),
        SafetyZone(
            center = LatLng(26.8700, 75.8300),
            name = "Eastern Outskirts",
            radiusMeters = 700.0,
            dayScore = 60, nightScore = 28,
            lighting = 20, shopDensity = 15, sidewalkCoverage = 25
        ),
        SafetyZone(
            center = LatLng(26.9020, 75.7910),
            name = "Central Park",
            dayScore = 82, nightScore = 48,
            lighting = 60, shopDensity = 30, sidewalkCoverage = 70
        ),
        SafetyZone(
            center = LatLng(26.8948, 75.8100),
            name = "World Trade Park",
            dayScore = 92, nightScore = 78,
            lighting = 90, shopDensity = 95, sidewalkCoverage = 90
        )
    )

    // Pre-defined stops for route planner (Jaipur locations — expanded)
    val popularStops = listOf(
        // === Landmarks & Forts ===
        PopularStop("Hawa Mahal", LatLng(26.9239, 75.8267), "Landmark"),
        PopularStop("City Palace", LatLng(26.9260, 75.8235), "Landmark"),
        PopularStop("Jantar Mantar", LatLng(26.9248, 75.8237), "Landmark"),
        PopularStop("Albert Hall Museum", LatLng(26.9119, 75.8070), "Landmark"),
        PopularStop("Nahargarh Fort", LatLng(26.9377, 75.8155), "Landmark"),
        PopularStop("Amer Fort", LatLng(26.9855, 75.8513), "Landmark"),
        PopularStop("Jaigarh Fort", LatLng(26.9862, 75.8430), "Landmark"),
        PopularStop("Jal Mahal", LatLng(26.9530, 75.8462), "Landmark"),
        PopularStop("Birla Mandir", LatLng(26.8932, 75.8130), "Temple"),
        PopularStop("Govind Dev Ji Temple", LatLng(26.9270, 75.8250), "Temple"),
        PopularStop("Galtaji Temple", LatLng(26.9225, 75.8540), "Temple"),

        // === Universities & Colleges ===
        PopularStop("Suresh Gyan Vihar University", LatLng(26.8303, 75.8651), "University"),
        PopularStop("University of Rajasthan", LatLng(26.9060, 75.7630), "University"),
        PopularStop("MNIT Jaipur", LatLng(26.8629, 75.8127), "University"),
        PopularStop("JECRC University", LatLng(26.7820, 75.8236), "University"),
        PopularStop("Manipal University Jaipur", LatLng(26.8466, 75.5656), "University"),
        PopularStop("Jaipur National University", LatLng(26.8400, 75.6480), "University"),
        PopularStop("LNMIIT", LatLng(26.8834, 75.7309), "University"),
        PopularStop("IIS University", LatLng(26.8635, 75.7605), "University"),
        PopularStop("Amity University Jaipur", LatLng(26.8459, 75.6356), "University"),
        PopularStop("Poornima University", LatLng(26.8509, 75.6517), "University"),
        PopularStop("SKIT Jaipur", LatLng(26.8442, 75.6478), "University"),
        PopularStop("Maharani College", LatLng(26.9135, 75.7987), "University"),
        PopularStop("SMS Medical College", LatLng(26.9040, 75.7950), "University"),
        PopularStop("Rajasthan University of Health Sciences", LatLng(26.8549, 75.8093), "University"),
        PopularStop("Stani Memorial College", LatLng(26.9025, 75.7850), "University"),
        PopularStop("Apex Institute of Engineering", LatLng(26.8320, 75.7310), "University"),
        PopularStop("Jaipur Engineering College", LatLng(26.7925, 75.8807), "University"),
        PopularStop("Banasthali Vidyapith Jaipur Campus", LatLng(26.8900, 75.7780), "University"),
        PopularStop("Seedling Academy", LatLng(26.8395, 75.8350), "University"),
        PopularStop("Kanoria PG Mahila Mahavidyalaya", LatLng(26.9160, 75.7940), "University"),
        PopularStop("St. Xavier's College Jaipur", LatLng(26.8735, 75.8190), "University"),
        PopularStop("Subodh College", LatLng(26.9010, 75.7880), "University"),

        // === Shopping ===
        PopularStop("World Trade Park", LatLng(26.8948, 75.8100), "Shopping"),
        PopularStop("MI Road", LatLng(26.9124, 75.7873), "Shopping"),
        PopularStop("Johari Bazaar", LatLng(26.9055, 75.8137), "Shopping"),
        PopularStop("Bapu Bazaar", LatLng(26.9140, 75.8190), "Shopping"),
        PopularStop("Tripolia Bazaar", LatLng(26.9225, 75.8180), "Shopping"),
        PopularStop("GT Central Mall", LatLng(26.9125, 75.7760), "Shopping"),
        PopularStop("Pink Square Mall", LatLng(26.9065, 75.7910), "Shopping"),
        PopularStop("Crystal Palm Mall", LatLng(26.8510, 75.7640), "Shopping"),
        PopularStop("MGF Metropolitan Mall", LatLng(26.9008, 75.7910), "Shopping"),
        PopularStop("Gaurav Tower", LatLng(26.9108, 75.7870), "Shopping"),
        PopularStop("Raja Park Market", LatLng(26.8860, 75.8120), "Shopping"),
        PopularStop("Elante Galleria Tonk Road", LatLng(26.8750, 75.7930), "Shopping"),

        // === Hospitals ===
        PopularStop("SMS Hospital", LatLng(26.9068, 75.7970), "Hospital"),
        PopularStop("Fortis Escorts Hospital", LatLng(26.8520, 75.8010), "Hospital"),
        PopularStop("Manipal Hospital", LatLng(26.8750, 75.8150), "Hospital"),
        PopularStop("Narayana Multispeciality Hospital", LatLng(26.8200, 75.7680), "Hospital"),
        PopularStop("Mahatma Gandhi Hospital", LatLng(26.8380, 75.7760), "Hospital"),
        PopularStop("Eternal Hospital", LatLng(26.8450, 75.7520), "Hospital"),
        PopularStop("SDMH Hospital", LatLng(26.9095, 75.7950), "Hospital"),
        PopularStop("Rukmani Birla Hospital", LatLng(26.8842, 75.8040), "Hospital"),

        // === Transport ===
        PopularStop("Jaipur Railway Station", LatLng(26.9196, 75.7878), "Transport"),
        PopularStop("Sindhi Camp Bus Stand", LatLng(26.9218, 75.7862), "Transport"),
        PopularStop("Jaipur International Airport", LatLng(26.8242, 75.8122), "Transport"),
        PopularStop("Durgapura Railway Station", LatLng(26.8630, 75.7910), "Transport"),
        PopularStop("Gandhinagar Railway Station", LatLng(26.9310, 75.7870), "Transport"),
        PopularStop("Mansarovar Metro Station", LatLng(26.8550, 75.7600), "Transport"),
        PopularStop("Chandpole Metro Station", LatLng(26.9200, 75.8080), "Transport"),
        PopularStop("Civil Lines Metro Station", LatLng(26.9110, 75.7900), "Transport"),

        // === Parks & Recreation ===
        PopularStop("Central Park", LatLng(26.9020, 75.7910), "Park"),
        PopularStop("Ram Niwas Garden", LatLng(26.9115, 75.8065), "Park"),
        PopularStop("Sisodia Rani Garden", LatLng(26.8980, 75.8530), "Park"),
        PopularStop("Vidyadhar Garden", LatLng(26.9420, 75.8330), "Park"),
        PopularStop("Smriti Van", LatLng(26.9330, 75.7590), "Park"),

        // === Residential Areas ===
        PopularStop("Vaishali Nagar", LatLng(26.9481, 75.7392), "Area"),
        PopularStop("Malviya Nagar", LatLng(26.8500, 75.8050), "Area"),
        PopularStop("Mansarovar", LatLng(26.8555, 75.7614), "Area"),
        PopularStop("Bani Park", LatLng(26.9400, 75.7900), "Area"),
        PopularStop("Jawahar Nagar", LatLng(26.8849, 75.8039), "Area"),
        PopularStop("C-Scheme", LatLng(26.9060, 75.7930), "Area"),
        PopularStop("Tonk Road", LatLng(26.8750, 75.7950), "Area"),
        PopularStop("Sodala", LatLng(26.9260, 75.7720), "Area"),
        PopularStop("Pratap Nagar", LatLng(26.8420, 75.7830), "Area"),
        PopularStop("Jagatpura", LatLng(26.8350, 75.8380), "Area"),
        PopularStop("Sitapura", LatLng(26.7950, 75.8450), "Area"),
        PopularStop("Sanganer", LatLng(26.8180, 75.7900), "Area"),
        PopularStop("Ajmer Road", LatLng(26.9090, 75.7350), "Area"),
        PopularStop("Nirman Nagar", LatLng(26.8860, 75.7630), "Area"),
        PopularStop("Vidyadhar Nagar", LatLng(26.9450, 75.8280), "Area"),

        // === Food & Entertainment ===
        PopularStop("Chokhi Dhani", LatLng(26.7720, 75.8150), "Food"),
        PopularStop("Raj Mandir Cinema", LatLng(26.9090, 75.7960), "Entertainment"),
        PopularStop("Jawahar Kala Kendra", LatLng(26.8970, 75.8020), "Entertainment")
    )
}
