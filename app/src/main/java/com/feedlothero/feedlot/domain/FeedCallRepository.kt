package com.feedlothero.feedlot.domain

import com.feedlothero.feedlot.data.*
import kotlinx.coroutines.flow.Flow
import kotlinx.datetime.LocalDate

interface FeedCallRepository {
    fun getAllPens(): Flow<List<Pen>>
    fun getFeedPlansForDate(date: LocalDate): Flow<List<DailyFeedPlan>>
    fun getLoadMixesForDate(date: LocalDate): Flow<List<LoadMix>>
    fun getAllRations(): Flow<List<Ration>>
    suspend fun createLoadMix(loadMix: LoadMix): Long
    
    suspend fun getLoadMixById(id: Long): LoadMix?
    suspend fun getRationById(id: Long): Ration?
    fun getAllIngredients(): Flow<List<Ingredient>>
    suspend fun saveLoadMixIngredients(ingredients: List<LoadMixIngredient>)
    suspend fun updateLoadMix(loadMix: LoadMix)
    
    suspend fun getPenById(id: Long): Pen?
    suspend fun saveFeedingRecord(record: PenFeedingRecord)
    suspend fun getFeedPlanForPen(penId: Long, date: LocalDate): DailyFeedPlan?
    
    fun getAllPreMixedLoads(): Flow<List<LoadMix>>
    fun getFeedingHistoryForPen(penId: Long): Flow<List<PenFeedingRecord>>
    suspend fun deleteLoadMix(loadMixId: Long)
}
