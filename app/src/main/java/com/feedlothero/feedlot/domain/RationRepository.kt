package com.feedlothero.feedlot.domain

import com.feedlothero.feedlot.data.Ingredient
import com.feedlothero.feedlot.data.Ration
import kotlinx.coroutines.flow.Flow

interface RationRepository {
    fun getActiveIngredients(): Flow<List<Ingredient>>
    fun getAllRations(): Flow<List<Ration>>
    suspend fun getRationById(id: Long): Ration?
    suspend fun saveRation(ration: Ration)
}
