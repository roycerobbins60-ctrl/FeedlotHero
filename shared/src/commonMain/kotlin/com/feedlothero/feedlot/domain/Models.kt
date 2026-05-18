package com.feedlothero.feedlot.domain

import kotlinx.datetime.LocalDate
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

@Serializable
data class Customer(
    val id: Long = 0,
    val name: String,
    val contactInfo: String,
    val yardageRate: Double,
    val notes: String
)

@Serializable
data class Lot(
    val id: Long = 0,
    val customerId: Long,
    val lotNumber: String,
    val penId: Long? = null,
    val arrivalDate: LocalDate,
    val headCount: Int,
    val estimatedStartWeightLbs: Double,
    val notes: String
)

@Serializable
data class Pen(
    val id: Long = 0,
    val penNumber: String,
    val currentRationId: Long?
)

@Serializable
data class Ingredient(
    val id: Long = 0,
    val name: String,
    val costPerCwt: Double,
    val negMcalPerCwt: Double,
    val crudeProteinPct: Double,
    val ndfPct: Double,
    val dmPct: Double,
    val fatPct: Double,
    val calciumPct: Double,
    val phosphorusPct: Double,
    val active: Boolean = true
)

@Serializable
data class Ration(
    val id: Long = 0,
    val name: String,
    val targetNEG: Double,
    val targetMinCP: Double,
    val ingredients: List<RationIngredient>,
    val mixOrder: List<Long>
)

@Serializable
data class DailyFeedPlan(
    val id: Long = 0,
    val feedDate: LocalDate,
    val penId: Long,
    val rationId: Long,
    val plannedAsFedLbs: Double
)

@Serializable
data class LoadMix(
    val id: Long = 0,
    val mixDate: LocalDate,
    val assignedFeedDate: LocalDate,
    val rationId: Long,
    val penIds: List<Long>,
    val totalTargetLbs: Double,
    val totalActualLbs: Double,
    val remainingLbs: Double = 0.0,
    val status: LoadMixStatus
)

@Serializable
data class LoadMixIngredient(
    val loadMixId: Long,
    val ingredientId: Long,
    val targetLbs: Double,
    val actualLbs: Double
)

@Serializable
data class PenFeedingRecord(
    val id: Long = 0,
    val feedDate: LocalDate,
    val penId: Long,
    val loadMixId: Long?,
    val lbsFed: Double,
    val rationId: Long
)

@Serializable
data class VetSupply(
    val id: Long = 0,
    val name: String,
    val unit: String,
    val costPerUnit: Double,
    val currentInventory: Double,
    val active: Boolean = true
)

@Serializable
data class Treatment(
    val id: Long = 0,
    val date: LocalDate,
    val lotId: Long,
    val supplyId: Long,
    val dosePerHead: Double,
    val totalUnits: Double,
    val notes: String
)
