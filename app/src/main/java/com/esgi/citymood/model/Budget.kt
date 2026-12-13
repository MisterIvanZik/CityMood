package com.esgi.citymood.model

enum class Budget(
    val symbol: String,
    val label: String
) {
    ECO(symbol = "€", label = "Éco"),
    MODERATE(symbol = "€€", label = "Modéré"),
    CHIC(symbol = "€€€", label = "Chic")
}
