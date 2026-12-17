package com.example.plantcare.data.model
import kotlinx.serialization.Serializable

@Serializable
data class PlantCareInfo(
    val scientificName: String,
    val family: String? = null,
    val description: String? = null,
    val careLevel: String? = null,
    val isToxicToPets: Boolean? = null,

    val speciesId: Int? = null,
    val commonName: String? = null,
    val otherNames: List<String> = emptyList(),
    val origin: List<String> = emptyList(),
    val cycle: String? = null,
    val watering: WateringLevel? = null,
    val wateringBenchmark: String? = null,
    val sunlight: List<String> = emptyList(),
    val isToxicToHumans: Boolean? = null,
    val isIndoor: Boolean? = null,
    val imageUrl: String? = null
)