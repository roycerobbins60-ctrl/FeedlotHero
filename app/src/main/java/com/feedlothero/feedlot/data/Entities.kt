package com.feedlothero.feedlot.data

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey
import kotlinx.datetime.LocalDate

@Entity(tableName = "customers")
data class CustomerEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val contactInfo: String,
    val yardageRate: Double,
    val notes: String
)

@Entity(
    tableName = "lots",
    foreignKeys = [
        ForeignKey(
            entity = CustomerEntity::class,
            parentColumns = ["id"],
            childColumns = ["customerId"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class LotEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val customerId: Long,
    val lotNumber: String,
    val penId: Long? = null,
    val arrivalDate: LocalDate,
    val headCount: Int,
    val estimatedStartWeightLbs: Double,
    val notes: String
)

@Entity(
    tableName = "pens",
    foreignKeys = [
        ForeignKey(
            entity = RationEntity::class,
            parentColumns = ["id"],
            childColumns = ["currentRationId"],
            onDelete = ForeignKey.SET_NULL
        )
    ]
)
data class PenEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val penNumber: String,
    val currentRationId: Long?
)

@Entity(tableName = "ingredients")
data class IngredientEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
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

@Entity(tableName = "rations")
data class RationEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val targetNEG: Double,
    val targetMinCP: Double,
    val ingredients: List<com.feedlothero.feedlot.domain.RationIngredient>,
    val mixOrder: List<Long>
)

@Entity(
    tableName = "ration_ingredients",
    primaryKeys = ["rationId", "ingredientId"],
    foreignKeys = [
        ForeignKey(
            entity = RationEntity::class,
            parentColumns = ["id"],
            childColumns = ["rationId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = IngredientEntity::class,
            parentColumns = ["id"],
            childColumns = ["ingredientId"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class RationIngredientEntity(
    val rationId: Long,
    val ingredientId: Long,
    val percentage: Double,
    val minPct: Double,
    val maxPct: Double
)

@Entity(
    tableName = "daily_feed_plans",
    foreignKeys = [
        ForeignKey(
            entity = PenEntity::class,
            parentColumns = ["id"],
            childColumns = ["penId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = RationEntity::class,
            parentColumns = ["id"],
            childColumns = ["rationId"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class DailyFeedPlanEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val feedDate: LocalDate,
    val penId: Long,
    val rationId: Long,
    val plannedAsFedLbs: Double
)

@Entity(
    tableName = "load_mixes",
    foreignKeys = [
        ForeignKey(
            entity = RationEntity::class,
            parentColumns = ["id"],
            childColumns = ["rationId"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class LoadMixEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val mixDate: LocalDate,
    val assignedFeedDate: LocalDate,
    val rationId: Long,
    val penIds: List<Long>,
    val totalTargetLbs: Double,
    val totalActualLbs: Double,
    val remainingLbs: Double = 0.0,
    val status: com.feedlothero.feedlot.domain.LoadMixStatus
)

@Entity(
    tableName = "load_mix_ingredients",
    primaryKeys = ["loadMixId", "ingredientId"],
    foreignKeys = [
        ForeignKey(
            entity = LoadMixEntity::class,
            parentColumns = ["id"],
            childColumns = ["loadMixId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = IngredientEntity::class,
            parentColumns = ["id"],
            childColumns = ["ingredientId"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class LoadMixIngredientEntity(
    val loadMixId: Long,
    val ingredientId: Long,
    val targetLbs: Double,
    val actualLbs: Double
)

@Entity(
    tableName = "pen_feeding_records",
    foreignKeys = [
        ForeignKey(
            entity = PenEntity::class,
            parentColumns = ["id"],
            childColumns = ["penId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = LoadMixEntity::class,
            parentColumns = ["id"],
            childColumns = ["loadMixId"],
            onDelete = ForeignKey.SET_NULL
        ),
        ForeignKey(
            entity = RationEntity::class,
            parentColumns = ["id"],
            childColumns = ["rationId"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class PenFeedingRecordEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val feedDate: LocalDate,
    val penId: Long,
    val loadMixId: Long?,
    val lbsFed: Double,
    val rationId: Long
)

@Entity(tableName = "vet_supplies")
data class VetSupplyEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val unit: String,
    val costPerUnit: Double,
    val currentInventory: Double,
    val active: Boolean = true
)

@Entity(
    tableName = "treatments",
    foreignKeys = [
        ForeignKey(
            entity = LotEntity::class,
            parentColumns = ["id"],
            childColumns = ["lotId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = VetSupplyEntity::class,
            parentColumns = ["id"],
            childColumns = ["supplyId"],
            onDelete = ForeignKey.RESTRICT
        )
    ]
)
data class TreatmentEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val date: LocalDate,
    val lotId: Long,
    val supplyId: Long,
    val dosePerHead: Double,
    val totalUnits: Double,
    val notes: String
)
