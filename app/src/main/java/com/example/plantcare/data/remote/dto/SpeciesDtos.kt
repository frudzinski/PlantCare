package com.example.plantcare.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonElement


@Serializable
data class SpeciesListResponseDto(
    val data: List<SpeciesDto> = emptyList(),
    @SerialName("current_page") val currentPage: Int = 1,
    @SerialName("last_page") val lastPage: Int = 1,
    val total: Int = 0
)

@Serializable
data class SpeciesDto(
    val id: Int,
    @SerialName("common_name") val commonName: String? = null,
    @SerialName("scientific_name") val scientificName: JsonElement? = null,
    @SerialName("other_name") val otherName: JsonElement? = null,
    val family: JsonElement? = null,
    val genus: JsonElement? = null,
    val watering: JsonElement? = null,
    val sunlight: JsonElement? = null,
    @SerialName("default_image") val defaultImage: ImageDto? = null
)

@Serializable
data class SpeciesDetailsDto(
    val id: Int,
    @SerialName("common_name") val commonName: String? = null,
    @SerialName("scientific_name") val scientificName: JsonElement? = null,
    @SerialName("other_name") val otherName: JsonElement? = null,
    val family: JsonElement? = null,
    val origin: JsonElement? = null,
    val cycle: JsonElement? = null,
    val watering: JsonElement? = null,
    @SerialName("watering_general_benchmark") val wateringBenchmark: WateringBenchmarkDto? = null,
    val sunlight: JsonElement? = null,
    @SerialName("care_level") val careLevel: JsonElement? = null,
    val indoor: JsonElement? = null,
    @SerialName("poisonous_to_humans") val poisonousToHumans: JsonElement? = null,
    @SerialName("poisonous_to_pets") val poisonousToPets: JsonElement? = null,
    val description: JsonElement? = null,
    @SerialName("default_image") val defaultImage: ImageDto? = null
)

@Serializable
data class WateringBenchmarkDto(
    val value: JsonElement? = null,
    val unit: String? = null
)

@Serializable
data class ImageDto(
    @SerialName("original_url") val originalUrl: String? = null,
    @SerialName("regular_url") val regularUrl: String? = null,
    @SerialName("medium_url") val mediumUrl: String? = null,
    @SerialName("small_url") val smallUrl: String? = null,
    val thumbnail: String? = null
)