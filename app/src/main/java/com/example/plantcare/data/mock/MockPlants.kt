package com.example.plantcare.data.mock

import com.example.plantcare.data.model.LightRequirement
import com.example.plantcare.data.model.Plant
import java.time.LocalDate


object MockPlants {

    private val today: LocalDate = LocalDate.now()

    val plants: List<Plant> = listOf(
        Plant(
            id = "1",
            name = "Monstera",
            species = "Monstera deliciosa",
            location = "Salon",
            wateringIntervalDays = 7,
            lastWatered = today.minusDays(8),
            lightRequirement = LightRequirement.MEDIUM,
            notes = "Przecierać liście z kurzu raz w miesiącu."
        ),
        Plant(
            id = "2",
            name = "Skrzydłokwiat",
            species = "Spathiphyllum wallisii",
            location = "Sypialnia",
            wateringIntervalDays = 4,
            lastWatered = today.minusDays(2),
            lightRequirement = LightRequirement.LOW
        ),
        Plant(
            id = "3",
            name = "Sansewieria",
            species = "Dracaena trifasciata",
            location = "Biuro",
            wateringIntervalDays = 14,
            lastWatered = today.minusDays(5),
            lightRequirement = LightRequirement.LOW,
            notes = "Nie przelewać – zimą podlewać co 3–4 tygodnie."
        ),
        Plant(
            id = "4",
            name = "Fikus sprężysty",
            species = "Ficus elastica",
            location = "Salon",
            wateringIntervalDays = 7,
            lastWatered = today.minusDays(7),
            lightRequirement = LightRequirement.MEDIUM
        ),
        Plant(
            id = "5",
            name = "Zamiokulkas",
            species = "Zamioculcas zamiifolia",
            location = "Przedpokój",
            wateringIntervalDays = 14,
            lastWatered = today.minusDays(3),
            lightRequirement = LightRequirement.LOW
        ),
        Plant(
            id = "6",
            name = "Aloes",
            species = "Aloe vera",
            location = "Kuchnia",
            wateringIntervalDays = 12,
            lastWatered = today.minusDays(1),
            lightRequirement = LightRequirement.HIGH
        ),
        Plant(
            id = "7",
            name = "Epipremnum złociste",
            species = "Epipremnum aureum",
            location = "Łazienka",
            wateringIntervalDays = 6,
            lastWatered = today.minusDays(9),
            lightRequirement = LightRequirement.MEDIUM
        ),
        Plant(
            id = "8",
            name = "Kalatea",
            species = "Goeppertia orbifolia",
            location = "Sypialnia",
            wateringIntervalDays = 5,
            lastWatered = today.minusDays(4),
            lightRequirement = LightRequirement.LOW,
            notes = "Lubi wysoką wilgotność powietrza – zraszać liście."
        )
    )
}