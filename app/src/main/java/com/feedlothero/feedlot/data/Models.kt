package com.feedlothero.feedlot.data

import kotlinx.serialization.Serializable

@Serializable
enum class LoadMixStatus {
    MIXING, MIXED, FEEDING, COMPLETED
}

@Serializable
data class RationIngredient(
    val ingredientId: Long,
    val percentage: Double,
    val minPct: Double,
    val maxPct: Double
)
