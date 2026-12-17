package com.example.plantcare.data.local

import com.example.plantcare.data.local.entity.PlantEntity
import com.example.plantcare.data.model.Plant

/** Encja z bazy → model domenowy. */
fun PlantEntity.toPlant(): Plant = Plant(
    id = id,
    name = name,
    species = species,
    location = location,
    wateringIntervalDays = wateringIntervalDays,
    lastWatered = lastWatered,
    lightRequirement = lightRequirement,
    notes = notes,
    imageUrl = imageUrl,
    speciesId = speciesId
)

/** Model domenowy → encja do zapisu (z właścicielem i czasem zmiany). */
fun Plant.toEntity(
    ownerId: String,
    updatedAt: Long = System.currentTimeMillis()
): PlantEntity = PlantEntity(
    id = id,
    ownerId = ownerId,
    name = name,
    species = species,
    location = location,
    wateringIntervalDays = wateringIntervalDays,
    lastWatered = lastWatered,
    lightRequirement = lightRequirement,
    notes = notes,
    imageUrl = imageUrl,
    speciesId = speciesId,
    updatedAt = updatedAt
)