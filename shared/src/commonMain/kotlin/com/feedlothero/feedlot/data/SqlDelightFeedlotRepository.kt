package com.feedlothero.feedlot.data

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import com.feedlothero.feedlot.db.FeedlotHeroDatabase
import com.feedlothero.feedlot.domain.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.datetime.LocalDate
import kotlinx.coroutines.IO

class SqlDelightFeedlotRepository(private val db: FeedlotHeroDatabase) : FeedlotRepository {
    private val queries = db.feedlotHeroDatabaseQueries

    override fun getAllCustomers(): Flow<List<Customer>> =
        queries.getAllCustomers().asFlow().mapToList(Dispatchers.IO).map { list ->
            list.map { Customer(it.id, it.name, it.contactInfo, it.yardageRate, it.notes) }
        }

    override suspend fun getCustomerById(id: Long): Customer? =
        queries.getCustomerById(id).executeAsOneOrNull()?.let {
            Customer(it.id, it.name, it.contactInfo, it.yardageRate, it.notes)
        }

    override suspend fun saveCustomer(customer: Customer) {
        queries.insertCustomer(customer.name, customer.contactInfo, customer.yardageRate, customer.notes)
    }

    override fun getAllLots(): Flow<List<Lot>> =
        queries.getAllLots().asFlow().mapToList(Dispatchers.IO).map { list ->
            list.map { Lot(it.id, it.customerId, it.lotNumber, it.penId, LocalDate.parse(it.arrivalDate), it.headCount.toInt(), it.estimatedStartWeightLbs, it.notes) }
        }

    override suspend fun getLotById(id: Long): Lot? =
        queries.getLotById(id).executeAsOneOrNull()?.let {
            Lot(it.id, it.customerId, it.lotNumber, it.penId, LocalDate.parse(it.arrivalDate), it.headCount.toInt(), it.estimatedStartWeightLbs, it.notes)
        }

    override suspend fun saveLot(lot: Lot) {
        queries.insertLot(lot.customerId, lot.lotNumber, lot.penId, lot.arrivalDate.toString(), lot.headCount.toLong(), lot.estimatedStartWeightLbs, lot.notes)
    }

    override fun getLotsForCustomer(customerId: Long): Flow<List<Lot>> =
        queries.getLotsForCustomer(customerId).asFlow().mapToList(Dispatchers.IO).map { list ->
            list.map { Lot(it.id, it.customerId, it.lotNumber, it.penId, LocalDate.parse(it.arrivalDate), it.headCount.toInt(), it.estimatedStartWeightLbs, it.notes) }
        }

    override fun getAllPens(): Flow<List<Pen>> =
        queries.getAllPens().asFlow().mapToList(Dispatchers.IO).map { list ->
            list.map { Pen(it.id, it.penNumber, it.currentRationId) }
        }

    override suspend fun getPenById(id: Long): Pen? =
        queries.getPenById(id).executeAsOneOrNull()?.let {
            Pen(it.id, it.penNumber, it.currentRationId)
        }

    override suspend fun savePen(pen: Pen) {
        queries.insertPen(pen.penNumber, pen.currentRationId)
    }

    override fun getActiveIngredients(): Flow<List<Ingredient>> =
        queries.getActiveIngredients().asFlow().mapToList(Dispatchers.IO).map { list ->
            list.map { Ingredient(it.id, it.name, it.costPerCwt, it.negMcalPerCwt, it.crudeProteinPct, it.ndfPct, it.dmPct, it.fatPct, it.calciumPct, it.phosphorusPct, it.active) }
        }

    override suspend fun saveIngredient(ingredient: Ingredient) {
        queries.insertIngredient(ingredient.name, ingredient.costPerCwt, ingredient.negMcalPerCwt, ingredient.crudeProteinPct, ingredient.ndfPct, ingredient.dmPct, ingredient.fatPct, ingredient.calciumPct, ingredient.phosphorusPct, ingredient.active)
    }

    override fun getAllRations(): Flow<List<Ration>> =
        queries.getAllRations().asFlow().mapToList(Dispatchers.IO).map { list ->
            list.map { Ration(it.id, it.name, it.targetNEG, it.targetMinCP, it.ingredients, it.mixOrder) }
        }

    override suspend fun getRationById(id: Long): Ration? =
        queries.getRationById(id).executeAsOneOrNull()?.let {
            Ration(it.id, it.name, it.targetNEG, it.targetMinCP, it.ingredients, it.mixOrder)
        }

    override suspend fun saveRation(ration: Ration) {
        queries.insertRation(ration.name, ration.targetNEG, ration.targetMinCP, ration.ingredients, ration.mixOrder)
    }

    override fun getFeedPlansForDate(date: LocalDate): Flow<List<DailyFeedPlan>> =
        queries.getFeedPlansForDate(date.toString()).asFlow().mapToList(Dispatchers.IO).map { list ->
            list.map { DailyFeedPlan(it.id, LocalDate.parse(it.feedDate), it.penId, it.rationId, it.plannedAsFedLbs) }
        }

    override suspend fun saveFeedPlan(plan: DailyFeedPlan) {
        queries.insertFeedPlan(plan.feedDate.toString(), plan.penId, plan.rationId, plan.plannedAsFedLbs)
    }

    override fun getLoadMixesForDate(date: LocalDate): Flow<List<LoadMix>> =
        queries.getLoadMixesForDate(date.toString()).asFlow().mapToList(Dispatchers.IO).map { list ->
            list.map { LoadMix(it.id, LocalDate.parse(it.mixDate), LocalDate.parse(it.assignedFeedDate), it.rationId, it.penIds, it.totalTargetLbs, it.totalActualLbs, it.remainingLbs, LoadMixStatus.valueOf(it.status)) }
        }

    override suspend fun createLoadMix(loadMix: LoadMix): Long {
        queries.insertLoadMix(loadMix.mixDate.toString(), loadMix.assignedFeedDate.toString(), loadMix.rationId, loadMix.penIds, loadMix.totalTargetLbs, loadMix.totalActualLbs, loadMix.remainingLbs, loadMix.status.name)
        return queries.lastInsertId().executeAsOne()
    }

    override suspend fun updateLoadMix(loadMix: LoadMix) {
        queries.updateLoadMix(loadMix.mixDate.toString(), loadMix.assignedFeedDate.toString(), loadMix.rationId, loadMix.penIds, loadMix.totalTargetLbs, loadMix.totalActualLbs, loadMix.remainingLbs, loadMix.status.name, loadMix.id)
    }

    override fun getIngredientsForLoadMix(loadMixId: Long): Flow<List<LoadMixIngredient>> =
        queries.getIngredientsForLoadMix(loadMixId).asFlow().mapToList(Dispatchers.IO).map { list ->
            list.map { LoadMixIngredient(it.loadMixId, it.ingredientId, it.targetLbs, it.actualLbs) }
        }

    override suspend fun saveLoadMixIngredients(ingredients: List<LoadMixIngredient>) {
        db.transaction {
            ingredients.forEach {
                queries.insertLoadMixIngredient(it.loadMixId, it.ingredientId, it.targetLbs, it.actualLbs)
            }
        }
    }

    override fun getFeedingHistoryForPen(penId: Long): Flow<List<PenFeedingRecord>> =
        queries.getFeedingHistoryForPen(penId).asFlow().mapToList(Dispatchers.IO).map { list ->
            list.map { PenFeedingRecord(it.id, LocalDate.parse(it.feedDate), it.penId, it.loadMixId, it.lbsFed, it.rationId) }
        }

    override suspend fun saveFeedingRecord(record: PenFeedingRecord) {
        queries.insertFeedingRecord(record.feedDate.toString(), record.penId, record.loadMixId, record.lbsFed, record.rationId)
    }

    override fun getActiveVetSupplies(): Flow<List<VetSupply>> =
        queries.getAllVetSupplies().asFlow().mapToList(Dispatchers.IO).map { list ->
            list.map { VetSupply(it.id, it.name, it.unit, it.costPerUnit, it.currentInventory, it.active) }
        }

    override suspend fun saveVetSupply(supply: VetSupply) {
        queries.insertVetSupply(supply.name, supply.unit, supply.costPerUnit, supply.currentInventory, supply.active)
    }

    override fun getAllTreatments(): Flow<List<Treatment>> =
        queries.getAllTreatments().asFlow().mapToList(Dispatchers.IO).map { list ->
            list.map { Treatment(it.id, LocalDate.parse(it.date), it.lotId, it.supplyId, it.dosePerHead, it.totalUnits, it.notes) }
        }

    override suspend fun logTreatment(treatment: Treatment) {
        db.transaction {
            queries.insertTreatment(treatment.date.toString(), treatment.lotId, treatment.supplyId, treatment.dosePerHead, treatment.totalUnits, treatment.notes)
            queries.reduceVetSupplyInventory(treatment.totalUnits, treatment.supplyId)
        }
    }

    override suspend fun getSyncQueue(): List<SyncQueueItem> =
        queries.getSyncQueue().executeAsList().map {
            SyncQueueItem(it.id, it.operation, it.entityType, it.payload, it.createdAt)
        }

    override suspend fun deleteSyncItem(id: Long) {
        queries.deleteSyncItem(id)
    }
}
