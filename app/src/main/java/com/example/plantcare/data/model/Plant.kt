package com.example.plantcare.data.model

import java.time.LocalDate
import java.time.temporal.ChronoUnit

enum class LightRequirement(val label: String) {
    LOW("Półcień"),
    MEDIUM("Jasne, rozproszone"),
    HIGH("Pełne słońce")
}

data class Plant(
    val id: String,
    val name: String,
    val species: String,
    val location: String,
    val wateringIntervalDays: Int,
    val lastWatered: LocalDate,
    val lightRequirement: LightRequirement,
    val notes: String = "",
    val imageUrl: String? = null,
    val speciesId: Int? = null
) {
    val daysSinceWatering: Long
        get() = ChronoUnit.DAYS.between(lastWatered, LocalDate.now())

    val needsWatering: Boolean
        get() = daysSinceWatering >= wateringIntervalDays
}