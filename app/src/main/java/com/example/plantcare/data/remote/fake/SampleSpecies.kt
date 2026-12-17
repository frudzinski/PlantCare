package com.example.plantcare.data.remote.fake

import com.example.plantcare.data.model.PlantCareInfo
import com.example.plantcare.data.model.SpeciesSummary
import com.example.plantcare.data.model.WateringLevel


internal object SampleSpecies {

    data class Entry(val summary: SpeciesSummary, val details: PlantCareInfo)

    val all: List<Entry> = listOf(
        entry(
            id = 1, commonName = "European Silver Fir", scientificName = "Abies alba",
            family = "Pinaceae", otherNames = listOf("Common Silver Fir"),
            watering = WateringLevel.FREQUENT, wateringBenchmark = "co 7–10 dni",
            sunlight = listOf("Pełne słońce"), careLevel = "Średnia",
            toxicToPets = false, toxicToHumans = false, indoor = false,
            origin = listOf("Austria", "Niemcy", "Szwajcaria", "Polska"),
            description = "Zimozielone drzewo iglaste z gór Europy Środkowej i Bałkanów. " +
                    "Ma wąski, piramidalny pokrój i miękkie igły ze srebrzystym spodem."
        ),
        entry(
            id = 5257, commonName = "Swiss cheese plant", scientificName = "Monstera deliciosa",
            family = "Araceae", premiumOnly = true
        ),
        entry(
            id = 5258, commonName = "Variegated Swiss cheese plant",
            scientificName = "Monstera deliciosa 'Variegata'",
            family = "Araceae", premiumOnly = true
        ),
        entry(
            id = 9001, commonName = "Peace lily", scientificName = "Spathiphyllum wallisii",
            family = "Araceae", otherNames = listOf("Skrzydłokwiat"),
            watering = WateringLevel.AVERAGE, wateringBenchmark = "co 5–7 dni",
            sunlight = listOf("Półcień", "Rozproszone światło"), careLevel = "Łatwa",
            toxicToPets = true, toxicToHumans = true,
            description = "Popularna roślina doniczkowa o ciemnozielonych liściach i białych " +
                    "kwiatostanach. Dobrze znosi półcień, sygnalizuje brak wody opadaniem liści."
        ),
        entry(
            id = 9002, commonName = "Snake plant", scientificName = "Dracaena trifasciata",
            family = "Asparagaceae", otherNames = listOf("Sansewieria", "Sansevieria trifasciata"),
            watering = WateringLevel.MINIMUM, wateringBenchmark = "co 14–21 dni",
            sunlight = listOf("Słońce / półcień", "Półcień"), careLevel = "Łatwa",
            toxicToPets = true, toxicToHumans = true,
            description = "Sukulent o sztywnych, mieczowatych liściach. Bardzo odporny, " +
                    "najczęstszym problemem jest przelanie."
        ),
        entry(
            id = 9003, commonName = "Rubber plant", scientificName = "Ficus elastica",
            family = "Moraceae", otherNames = listOf("Fikus sprężysty"),
            watering = WateringLevel.AVERAGE, wateringBenchmark = "co 7–10 dni",
            sunlight = listOf("Rozproszone światło", "Słońce / półcień"), careLevel = "Łatwa",
            toxicToPets = true, toxicToHumans = false,
            description = "Drzewo o dużych, skórzastych i błyszczących liściach. " +
                    "W domu dorasta do 2–3 m, lubi stałe stanowisko."
        ),
        entry(
            id = 9004, commonName = "ZZ plant", scientificName = "Zamioculcas zamiifolia",
            family = "Araceae", otherNames = listOf("Zamiokulkas"),
            watering = WateringLevel.MINIMUM, wateringBenchmark = "co 14–21 dni",
            sunlight = listOf("Półcień", "Rozproszone światło"), careLevel = "Łatwa",
            toxicToPets = true, toxicToHumans = true,
            description = "Roślina z grubymi kłączami magazynującymi wodę. Toleruje słabe " +
                    "światło i rzadkie podlewanie."
        ),
        entry(
            id = 9005, commonName = "Aloe vera", scientificName = "Aloe vera",
            family = "Asphodelaceae", otherNames = listOf("Aloes zwyczajny"),
            watering = WateringLevel.MINIMUM, wateringBenchmark = "co 14–21 dni",
            sunlight = listOf("Pełne słońce", "Słońce / półcień"), careLevel = "Łatwa",
            toxicToPets = true, toxicToHumans = null,   // celowo brak danych – test "Brak danych"
            description = "Sukulent o mięsistych liściach wypełnionych żelem. " +
                    "Potrzebuje jasnego stanowiska i przepuszczalnego podłoża."
        ),
        entry(
            id = 9006, commonName = "Golden pothos", scientificName = "Epipremnum aureum",
            family = "Araceae", otherNames = listOf("Epipremnum złociste"),
            watering = WateringLevel.AVERAGE, wateringBenchmark = "co 7–10 dni",
            sunlight = listOf("Rozproszone światło", "Półcień"), careLevel = "Łatwa",
            toxicToPets = true, toxicToHumans = true,
            description = "Pnącze o sercowatych liściach z żółtymi przebarwieniami. " +
                    "Szybko rośnie i łatwo się ukorzenia w wodzie."
        )
    )

    private fun entry(
        id: Int,
        commonName: String,
        scientificName: String,
        family: String,
        otherNames: List<String> = emptyList(),
        premiumOnly: Boolean = false,
        watering: WateringLevel? = null,
        wateringBenchmark: String? = null,
        sunlight: List<String> = emptyList(),
        careLevel: String? = null,
        toxicToPets: Boolean? = null,
        toxicToHumans: Boolean? = null,
        indoor: Boolean? = true,
        origin: List<String> = emptyList(),
        description: String? = null
    ) = Entry(
        summary = SpeciesSummary(
            id = id,
            commonName = commonName,
            scientificName = scientificName,
            family = family,
            otherNames = otherNames,
            isPremiumOnly = premiumOnly
        ),
        details = PlantCareInfo(
            scientificName = scientificName,
            family = family,
            description = description,
            careLevel = careLevel,
            isToxicToPets = toxicToPets,
            speciesId = id,
            commonName = commonName,
            otherNames = otherNames,
            origin = origin,
            cycle = "Wieloletnia",
            watering = watering,
            wateringBenchmark = wateringBenchmark,
            sunlight = sunlight,
            isToxicToHumans = toxicToHumans,
            isIndoor = indoor
        )
    )
}