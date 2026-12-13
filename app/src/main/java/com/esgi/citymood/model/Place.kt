package com.esgi.citymood.model

data class Place(
    val id: String,
    val name: String,
    val mood: Mood,
    val budget: Budget,
    val address: String,
    val latitude: Double,
    val longitude: Double,
    val openingHours: String? = null,
    val photoUrl: String? = null
)
