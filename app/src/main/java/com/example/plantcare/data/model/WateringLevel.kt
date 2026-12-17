package com.example.plantcare.data.model

enum class WateringLevel(val label: String, val suggestedIntervalDays: Int) {
    FREQUENT("Częste", 3),
    AVERAGE("Umiarkowane", 7),
    MINIMUM("Rzadkie", 14),
    NONE("Prawie wcale", 30)
}