package com.example.plantcare.data.remote.mapper

import com.example.plantcare.data.model.LightRequirement
import com.example.plantcare.data.model.PlantCareInfo
import com.example.plantcare.data.model.SpeciesSummary
import com.example.plantcare.data.model.WateringLevel
import com.example.plantcare.data.remote.dto.ImageDto
import com.example.plantcare.data.remote.dto.SpeciesDetailsDto
import com.example.plantcare.data.remote.dto.SpeciesDto
import com.example.plantcare.data.remote.dto.WateringBenchmarkDto
import kotlinx.serialization.json.JsonElement

// =====================================================================
//  DTO → model domenowy
// =====================================================================

fun SpeciesDto.toSpeciesSummary(): SpeciesSummary {
    val scientific = scientificName.asStringList().firstOrNull()
    return SpeciesSummary(
        id = id,
        commonName = commonName?.takeIf { it.isNotBlank() }?.capitalizeFirst()
            ?: scientific
            ?: "Gatunek #$id",
        scientificName = scientific ?: "",
        family = family.asCleanString() ?: genus.asCleanString(),
        otherNames = otherName.asStringList(),
        imageUrl = defaultImage.bestUrl(),
        watering = watering.toWateringLevel(),
        sunlight = sunlight.asStringList().map(::translateSunlight),
        isPremiumOnly = defaultImage.isUpgradePlaceholder()
    )
}

fun SpeciesDetailsDto.toPlantCareInfo(): PlantCareInfo {
    val scientific = scientificName.asStringList().firstOrNull()
    return PlantCareInfo(
        scientificName = scientific ?: commonName.orEmpty(),
        family = family.asCleanString(),
        description = description.asCleanString(),
        careLevel = careLevel.asCleanString()?.let(::translateCareLevel),
        isToxicToPets = poisonousToPets.asBooleanOrNull(),
        speciesId = id,
        commonName = commonName?.takeIf { it.isNotBlank() }?.capitalizeFirst(),
        otherNames = otherName.asStringList(),
        origin = origin.asStringList(),
        cycle = cycle.asCleanString()?.let(::translateCycle),
        watering = watering.toWateringLevel(),
        wateringBenchmark = wateringBenchmark.toReadableText(),
        sunlight = sunlight.asStringList().map(::translateSunlight),
        isToxicToHumans = poisonousToHumans.asBooleanOrNull(),
        isIndoor = indoor.asBooleanOrNull(),
        imageUrl = defaultImage.bestUrl()
    )
}

fun List<String>.toLightRequirement(): LightRequirement? {
    if (isEmpty()) return null
    val values = map { it.lowercase() }
    return when {
        values.all { it == "pełne słońce" } -> LightRequirement.HIGH
        values.any { it == "cień" || it == "głęboki cień" } -> LightRequirement.LOW
        values.all { it == "półcień" } -> LightRequirement.LOW
        else -> LightRequirement.MEDIUM
    }
}

private fun ImageDto?.bestUrl(): String? {
    if (this == null) return null
    return listOf(mediumUrl, regularUrl, smallUrl, thumbnail, originalUrl)
        .firstOrNull { url ->
            !url.isNullOrBlank() && !url.contains("upgrade_access", ignoreCase = true)
        }
}

private fun ImageDto?.isUpgradePlaceholder(): Boolean {
    if (this == null) return false
    return listOf(mediumUrl, regularUrl, smallUrl, thumbnail, originalUrl)
        .any { it?.contains("upgrade_access", ignoreCase = true) == true }
}

private fun JsonElement?.toWateringLevel(): WateringLevel? =
    when (asCleanString()?.lowercase()) {
        "frequent" -> WateringLevel.FREQUENT
        "average" -> WateringLevel.AVERAGE
        "minimum" -> WateringLevel.MINIMUM
        "none" -> WateringLevel.NONE
        else -> null
    }

private fun WateringBenchmarkDto?.toReadableText(): String? {
    val value = this?.value.asCleanString()?.replace("\"", "") ?: return null
    val unit = when (this?.unit?.lowercase()) {
        "days", "day" -> "dni"
        "week", "weeks" -> "tyg."
        else -> this?.unit.orEmpty()
    }
    return "co ${value.replace("-", "–")} $unit".trim()
}

private fun translateSunlight(raw: String): String =
    when (raw.trim().lowercase()) {
        "full sun" -> "Pełne słońce"
        "part sun/part shade", "part sun", "sun-part shade" -> "Słońce / półcień"
        "part shade" -> "Półcień"
        "filtered shade" -> "Rozproszone światło"
        "full shade" -> "Cień"
        "deep shade" -> "Głęboki cień"
        else -> raw.capitalizeFirst()
    }

private fun translateCareLevel(raw: String): String =
    when (raw.trim().lowercase()) {
        "low" -> "Łatwa"
        "medium", "moderate" -> "Średnia"
        "high" -> "Wymagająca"
        else -> raw.capitalizeFirst()
    }

private fun translateCycle(raw: String): String =
    when (raw.trim().lowercase()) {
        "perennial" -> "Wieloletnia"
        "annual" -> "Jednoroczna"
        "biennial" -> "Dwuletnia"
        "biannual" -> "Dwuletnia"
        else -> raw.capitalizeFirst()
    }