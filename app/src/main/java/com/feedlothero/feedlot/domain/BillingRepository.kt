package com.feedlothero.feedlot.domain

import com.feedlothero.feedlot.data.*
import kotlinx.coroutines.flow.Flow
import kotlinx.datetime.LocalDate

interface BillingRepository {
    fun getFeedingRecordsInRange(start: LocalDate, end: LocalDate): Flow<List<PenFeedingRecord>>
    fun getLoadMixesInRange(start: LocalDate, end: LocalDate): Flow<List<LoadMix>>
    fun getLoadMixIngredientsInRange(start: LocalDate, end: LocalDate): Flow<List<LoadMixIngredient>>
    fun getTreatmentsInRange(start: LocalDate, end: LocalDate): Flow<List<Treatment>>
}
