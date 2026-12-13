package com.esgi.citymood.data.remote.dto

import com.google.gson.annotations.SerializedName

data class GeoapifyResponse(
    val features: List<GeoapifyFeature> = emptyList()
)

data class GeoapifyFeature(
    val properties: GeoapifyProperties? = null
)

data class GeoapifyProperties(
    @SerializedName("place_id")
    val placeId: String? = null,
    val name: String? = null,
    val formatted: String? = null,
    @SerializedName("address_line2")
    val addressLine2: String? = null,
    val lat: Double? = null,
    val lon: Double? = null,
    val categories: List<String> = emptyList(),
    @SerializedName("opening_hours")
    val openingHours: String? = null
)
