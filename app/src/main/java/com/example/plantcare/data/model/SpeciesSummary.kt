package com.example.plantcare.data.model

data class SpeciesSummary(
    val id: Int,
    val commonName: String,
    val scientificName: String,
    val family: String? = null,
    val otherNames: List<String> = emptyList(),
    val imageUrl: String? = null,
    val watering: WateringLevel? = null,
    val sunlight: List<String> = emptyList(),
    val isPremiumOnly: Boolean = false
)