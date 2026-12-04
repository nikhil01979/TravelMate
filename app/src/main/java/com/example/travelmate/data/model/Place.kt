package com.example.travelmate.data.model

// Place details
data class Place(
    val placeId: String = "",
    val name: String = "",
    val address: String = "",
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val userId: String = ""
)