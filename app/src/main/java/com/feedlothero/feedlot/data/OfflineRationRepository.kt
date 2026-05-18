package com.feedlothero.feedlot.data

import com.feedlothero.feedlot.domain.RationRepository
import com.feedlothero.feedlot.domain.Ration
import com.feedlothero.feedlot.domain.Ingredient
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class OfflineRationRepository @Inject constructor(
    private val feedlotDao: FeedlotDao
) : RationRepository {
    override fun getAllRations(): Flow<List<Ration>> = 
        feedlotDao.getAllRations().map { list -> list.map { it.toDomain() } }

    override suspend fun getRationById(id: Long): Ration? = 
        feedlotDao.getRationById(id)?.toDomain()

    override suspend fun saveRation(ration: Ration) = 
        feedlotDao.insertRation(ration.toEntity())

    override fun getActiveIngredients(): Flow<List<Ingredient>> = 
        feedlotDao.getActiveIngredients().map { list -> list.map { it.toDomain() } }

    private fun RationEntity.toDomain() = Ration(id, name, targetNEG, targetMinCP, ingredients, mixOrder)
    private fun Ration.toEntity() = RationEntity(id, name, targetNEG, targetMinCP, ingredients, mixOrder)
    private fun IngredientEntity.toDomain() = Ingredient(id, name, costPerCwt, negMcalPerCwt, crudeProteinPct, ndfPct, dmPct, fatPct, calciumPct, phosphorusPct, active)
}
