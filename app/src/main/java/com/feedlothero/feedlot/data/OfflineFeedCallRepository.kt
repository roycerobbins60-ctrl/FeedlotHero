package com.feedlothero.feedlot.data

import com.feedlothero.feedlot.domain.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.datetime.LocalDate
import javax.inject.Inject

class OfflineFeedCallRepository @Inject constructor(
    private val feedlotDao: FeedlotDao
) : FeedCallRepository {
    override fun getAllPens(): Flow<List<Pen>> = feedlotDao.getAllPens().map { list -> list.map { it.toDomain() } }
    
    override fun getFeedPlansForDate(date: LocalDate): Flow<List<DailyFeedPlan>> = 
        feedlotDao.getFeedPlansForDate(date).map { list -> list.map { it.toDomain() } }
        
    override fun getLoadMixesForDate(date: LocalDate): Flow<List<LoadMix>> = 
        feedlotDao.getLoadMixesForDate(date).map { list -> list.map { it.toDomain() } }
        
    override fun getAllRations(): Flow<List<Ration>> = feedlotDao.getAllRations().map { list -> list.map { it.toDomain() } }
    
    override suspend fun createLoadMix(loadMix: LoadMix): Long = feedlotDao.insertLoadMix(loadMix.toEntity())

    override suspend fun getLoadMixById(id: Long): LoadMix? = feedlotDao.getLoadMixById(id)?.toDomain()

    override suspend fun getRationById(id: Long): Ration? = feedlotDao.getRationById(id)?.toDomain()

    override fun getAllIngredients(): Flow<List<Ingredient>> = feedlotDao.getAllIngredients().map { list -> list.map { it.toDomain() } }

    override suspend fun saveLoadMixIngredients(ingredients: List<LoadMixIngredient>) = 
        feedlotDao.insertLoadMixIngredients(ingredients.map { it.toEntity() })

    override suspend fun updateLoadMix(loadMix: LoadMix) {
        feedlotDao.insertLoadMix(loadMix.toEntity())
    }

    override suspend fun getPenById(id: Long): Pen? = feedlotDao.getPenById(id)?.toDomain()

    override suspend fun saveFeedingRecord(record: PenFeedingRecord) = feedlotDao.insertFeedingRecord(record.toEntity())

    override suspend fun getFeedPlanForPen(penId: Long, date: LocalDate): DailyFeedPlan? = 
        feedlotDao.getFeedPlanForPen(penId, date)?.toDomain()

    override fun getAllPreMixedLoads(): Flow<List<LoadMix>> = feedlotDao.getAllPreMixedLoads().map { list -> list.map { it.toDomain() } }

    override fun getFeedingHistoryForPen(penId: Long): Flow<List<PenFeedingRecord>> = 
        feedlotDao.getFeedingHistoryForPen(penId).map { list -> list.map { it.toDomain() } }

    override suspend fun deleteLoadMix(loadMixId: Long) = feedlotDao.deleteLoadMix(loadMixId)

    private fun PenEntity.toDomain() = Pen(id, penNumber, currentRationId)
    private fun DailyFeedPlanEntity.toDomain() = DailyFeedPlan(id, feedDate, penId, rationId, plannedAsFedLbs)
    private fun LoadMixEntity.toDomain() = LoadMix(id, mixDate, assignedFeedDate, rationId, penIds, totalTargetLbs, totalActualLbs, remainingLbs, status)
    private fun RationEntity.toDomain() = Ration(id, name, targetNEG, targetMinCP, ingredients, mixOrder)
    private fun IngredientEntity.toDomain() = Ingredient(id, name, costPerCwt, negMcalPerCwt, crudeProteinPct, ndfPct, dmPct, fatPct, calciumPct, phosphorusPct, active)
    private fun LoadMixIngredientEntity.toDomain() = LoadMixIngredient(loadMixId, ingredientId, targetLbs, actualLbs)
    private fun PenFeedingRecordEntity.toDomain() = PenFeedingRecord(id, feedDate, penId, loadMixId, lbsFed, rationId)

    private fun LoadMix.toEntity() = LoadMixEntity(id, mixDate, assignedFeedDate, rationId, penIds, totalTargetLbs, totalActualLbs, remainingLbs, status)
    private fun LoadMixIngredient.toEntity() = LoadMixIngredientEntity(loadMixId, ingredientId, targetLbs, actualLbs)
    private fun PenFeedingRecord.toEntity() = PenFeedingRecordEntity(id, feedDate, penId, loadMixId, lbsFed, rationId)
}
