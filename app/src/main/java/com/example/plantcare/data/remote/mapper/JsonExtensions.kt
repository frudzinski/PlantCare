package com.example.plantcare.data.remote.mapper

import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.intOrNull

private const val PREMIUM_MARKER = "upgrade plan"
private fun String.isPlaceholderText(): Boolean =
    isBlank() || lowercase().contains(PREMIUM_MARKER)

internal fun JsonElement?.asCleanString(): String? {
    val primitive = this as? JsonPrimitive ?: return null
    val text = primitive.contentOrNull?.trim() ?: return null
    return text.takeUnless { it.isPlaceholderText() }
}

internal fun JsonElement?.asStringList(): List<String> = when (this) {
    is JsonArray -> mapNotNull { it.asCleanString() }
    is JsonPrimitive -> listOfNotNull(asCleanString())
    else -> emptyList()
}


internal fun JsonElement?.asBooleanOrNull(): Boolean? {
    val primitive = this as? JsonPrimitive ?: return null
    primitive.booleanOrNull?.let { return it }
    primitive.intOrNull?.let { return it != 0 }
    return when (primitive.contentOrNull?.trim()?.lowercase()) {
        "yes", "true" -> true
        "no", "false" -> false
        else -> null
    }
}

internal fun String.capitalizeFirst(): String =
    replaceFirstChar { if (it.isLowerCase()) it.titlecase() else it.toString() }