package com.feedlothero.feedlot.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface FeedlotDao {
    @Query("SELECT * FROM customers")
    fun getAllCustomers(): Flow<List<CustomerEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCustomer(customer: CustomerEntity)

    @Query("SELECT * FROM customers WHERE id = :id")
    suspend fun getCustomerById(id: Long): CustomerEntity?

    @Query("DELETE FROM customers WHERE id = :id")
    suspend fun deleteCustomer(id: Long)

    // Lots
    @Query("SELECT * FROM lots")
    fun getAllLots(): Flow<List<LotEntity>>

    @Query("SELECT * FROM lots WHERE id = :id")
    suspend fun getLotById(id: Long): LotEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLot(lot: LotEntity)

    @Query("DELETE FROM lots WHERE id = :id")
    suspend fun deleteLot(id: Long)

    @Query("SELECT * FROM lots WHERE customerId = :customerId")
    fun getLotsForCustomer(customerId: Long): Flow<List<LotEntity>>

    // Ingredients
    @Query("SELECT * FROM ingredients WHERE active = 1")
    fun getActiveIngredients(): Flow<List<IngredientEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertIngredient(ingredient: IngredientEntity)

    // Rations
    @Query("SELECT * FROM rations")
    fun getAllRations(): Flow<List<RationEntity>>

    @Query("SELECT * FROM rations WHERE id = :id")
    suspend fun getRationById(id: Long): RationEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRation(ration: RationEntity)

    // Pens
    @Query("SELECT * FROM pen_feeding_records WHERE feedDate BETWEEN :startDate AND :endDate")
    fun getFeedingRecordsInRange(startDate: kotlinx.datetime.LocalDate, endDate: kotlinx.datetime.LocalDate): Flow<List<PenFeedingRecordEntity>>

    @Query("SELECT * FROM load_mixes WHERE assignedFeedDate BETWEEN :startDate AND :endDate")
    fun getLoadMixesInRange(startDate: kotlinx.datetime.LocalDate, endDate: kotlinx.datetime.LocalDate): Flow<List<LoadMixEntity>>

    @Query("SELECT * FROM load_mix_ingredients WHERE loadMixId IN (SELECT id FROM load_mixes WHERE assignedFeedDate BETWEEN :startDate AND :endDate)")
    fun getLoadMixIngredientsInRange(startDate: kotlinx.datetime.LocalDate, endDate: kotlinx.datetime.LocalDate): Flow<List<LoadMixIngredientEntity>>

    @Query("SELECT * FROM treatments WHERE date BETWEEN :startDate AND :endDate")
    fun getTreatmentsInRange(startDate: kotlinx.datetime.LocalDate, endDate: kotlinx.datetime.LocalDate): Flow<List<TreatmentEntity>>

    @Query("SELECT * FROM pens")
    fun getAllPens(): Flow<List<PenEntity>>

    @Query("SELECT * FROM pens WHERE id = :id")
    suspend fun getPenById(id: Long): PenEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPen(pen: PenEntity)

    // Daily Feed Plans
    @Query("SELECT * FROM daily_feed_plans WHERE feedDate = :date")
    fun getFeedPlansForDate(date: kotlinx.datetime.LocalDate): Flow<List<DailyFeedPlanEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFeedPlan(plan: DailyFeedPlanEntity)

    // Load Mixes
    @Query("SELECT * FROM load_mixes WHERE assignedFeedDate = :date")
    fun getLoadMixesForDate(date: kotlinx.datetime.LocalDate): Flow<List<LoadMixEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLoadMix(loadMix: LoadMixEntity): Long

    @Query("SELECT * FROM load_mixes WHERE remainingLbs > 0 ORDER BY assignedFeedDate ASC")
    fun getAllPreMixedLoads(): Flow<List<LoadMixEntity>>

    @Query("SELECT * FROM load_mixes WHERE id = :id")
    suspend fun getLoadMixById(id: Long): LoadMixEntity?

    @Query("DELETE FROM load_mixes WHERE id = :id")
    suspend fun deleteLoadMix(id: Long)

    @Query("SELECT * FROM load_mix_ingredients WHERE loadMixId = :loadMixId")
    fun getIngredientsForLoadMix(loadMixId: Long): Flow<List<LoadMixIngredientEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLoadMixIngredients(ingredients: List<LoadMixIngredientEntity>)

    @Query("SELECT * FROM ingredients")
    fun getAllIngredients(): Flow<List<IngredientEntity>>

    @Query("SELECT * FROM ingredients WHERE id = :id")
    suspend fun getIngredientById(id: Long): IngredientEntity?

    // Feeding Records
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFeedingRecord(record: PenFeedingRecordEntity)

    @Query("SELECT * FROM pen_feeding_records WHERE penId = :penId ORDER BY feedDate DESC")
    fun getFeedingHistoryForPen(penId: Long): Flow<List<PenFeedingRecordEntity>>

    @Query("SELECT * FROM daily_feed_plans WHERE penId = :penId AND feedDate = :date LIMIT 1")
    suspend fun getFeedPlanForPen(penId: Long, date: kotlinx.datetime.LocalDate): DailyFeedPlanEntity?

    // Vet Supplies
    @Query("SELECT * FROM vet_supplies WHERE active = 1")
    fun getActiveVetSupplies(): Flow<List<VetSupplyEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertVetSupply(supply: VetSupplyEntity)

    @Query("UPDATE vet_supplies SET currentInventory = currentInventory - :amount WHERE id = :id")
    suspend fun reduceVetSupplyInventory(id: Long, amount: Double)

    // Treatments
    @Query("SELECT * FROM treatments ORDER BY date DESC")
    fun getAllTreatments(): Flow<List<TreatmentEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTreatment(treatment: TreatmentEntity)
}
