package com.example.plantcare.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.example.plantcare.data.model.LightRequirement
import java.time.LocalDate

/**
 * Tabela "plants" – rośliny użytkowników.
 * Indeks na ownerId przyspiesza pobieranie roślin jednego użytkownika.
 */
@Entity(
    tableName = "plants",
    indices = [Index(value = ["ownerId"])]
)
data class PlantEntity(
    @PrimaryKey val id: String,
    val ownerId: String,                     // właściciel: "local" lub UID z Firebase
    val name: String,
    val species: String,
    val location: String,
    val wateringIntervalDays: Int,
    val lastWatered: LocalDate,              // zapisywane jako liczba dni (Converters)
    val lightRequirement: LightRequirement,  // enum – Room zapisuje go jako tekst
    val notes: String,
    val imageUrl: String?,
    val speciesId: Int?,
    val updatedAt: Long                      // czas ostatniej zmiany (ms) – przyda się do synchronizacji
)