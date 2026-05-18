package com.feedlothero.feedlot.domain

import kotlinx.coroutines.flow.Flow
import kotlinx.datetime.LocalDate

interface FeedlotRepository {
    // Customers
    fun getAllCustomers(): Flow<List<Customer>>
    suspend fun getCustomerById(id: Long): Customer?
    suspend fun saveCustomer(customer: Customer)
    
    // Lots
    fun getAllLots(): Flow<List<Lot>>
    suspend fun getLotById(id: Long): Lot?
    suspend fun saveLot(lot: Lot)
    fun getLotsForCustomer(customerId: Long): Flow<List<Lot>>

    // Pens
    fun getAllPens(): Flow<List<Pen>>
    suspend fun getPenById(id: Long): Pen?
    suspend fun savePen(pen: Pen)

    // Ingredients
    fun getActiveIngredients(): Flow<List<Ingredient>>
    suspend fun saveIngredient(ingredient: Ingredient)

    // Rations
    fun getAllRations(): Flow<List<Ration>>
    suspend fun getRationById(id: Long): Ration?
    suspend fun saveRation(ration: Ration)

    // Feeding
    fun getFeedPlansForDate(date: LocalDate): Flow<List<DailyFeedPlan>>
    suspend fun saveFeedPlan(plan: DailyFeedPlan)
    
    fun getLoadMixesForDate(date: LocalDate): Flow<List<LoadMix>>
    suspend fun createLoadMix(loadMix: LoadMix): Long
    suspend fun updateLoadMix(loadMix: LoadMix)
    
    fun getIngredientsForLoadMix(loadMixId: Long): Flow<List<LoadMixIngredient>>
    suspend fun saveLoadMixIngredients(ingredients: List<LoadMixIngredient>)

    fun getFeedingHistoryForPen(penId: Long): Flow<List<PenFeedingRecord>>
    suspend fun saveFeedingRecord(record: PenFeedingRecord)

    // Vet
    fun getActiveVetSupplies(): Flow<List<VetSupply>>
    suspend fun saveVetSupply(supply: VetSupply)
    fun getAllTreatments(): Flow<List<Treatment>>
    suspend fun logTreatment(treatment: Treatment)

    // Sync
    suspend fun getSyncQueue(): List<SyncQueueItem>
    suspend fun deleteSyncItem(id: Long)
}

data class SyncQueueItem(
    val id: Long,
    val operation: String,
    val entityType: String,
    val payload: String,
    val createdAt: Long
)

