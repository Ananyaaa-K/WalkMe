package com.example.ananya.data.model

import com.google.android.gms.maps.model.LatLng

data class RouteStop(
    val name: String,
    val latLng: LatLng,
    val order: Int = 0
)
