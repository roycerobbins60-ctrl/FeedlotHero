package com.feedlothero.feedlot.data

import com.feedlothero.feedlot.domain.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.datetime.LocalDate
import javax.inject.Inject

class OfflineBillingRepository @Inject constructor(
    private val feedlotDao: FeedlotDao
) : BillingRepository {
    override fun getFeedingRecordsInRange(start: LocalDate, end: LocalDate): Flow<List<PenFeedingRecord>> =
        feedlotDao.getFeedingRecordsInRange(start, end).map { list -> list.map { it.toDomain() } }

    override fun getLoadMixesInRange(start: LocalDate, end: LocalDate): Flow<List<LoadMix>> =
        feedlotDao.getLoadMixesInRange(start, end).map { list -> list.map { it.toDomain() } }

    override fun getLoadMixIngredientsInRange(start: LocalDate, end: LocalDate): Flow<List<LoadMixIngredient>> =
        feedlotDao.getLoadMixIngredientsInRange(start, end).map { list -> list.map { it.toDomain() } }

    override fun getTreatmentsInRange(start: LocalDate, end: LocalDate): Flow<List<Treatment>> =
        feedlotDao.getTreatmentsInRange(start, end).map { list -> list.map { it.toDomain() } }

    private fun PenFeedingRecordEntity.toDomain() = PenFeedingRecord(id, feedDate, penId, loadMixId, lbsFed, rationId)
    private fun LoadMixEntity.toDomain() = LoadMix(id, mixDate, assignedFeedDate, rationId, penIds, totalTargetLbs, totalActualLbs, remainingLbs, status)
    private fun LoadMixIngredientEntity.toDomain() = LoadMixIngredient(loadMixId, ingredientId, targetLbs, actualLbs)
    private fun TreatmentEntity.toDomain() = Treatment(id, date, lotId, supplyId, dosePerHead, totalUnits, notes)
}
