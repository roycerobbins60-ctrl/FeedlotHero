package com.feedlothero.feedlot.data

import com.feedlothero.feedlot.domain.VetRepository
import com.feedlothero.feedlot.domain.VetSupply
import com.feedlothero.feedlot.domain.Treatment
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class OfflineVetRepository @Inject constructor(
    private val feedlotDao: FeedlotDao
) : VetRepository {
    override fun getActiveVetSupplies(): Flow<List<VetSupply>> = 
        feedlotDao.getActiveVetSupplies().map { list -> list.map { it.toDomain() } }

    override suspend fun saveVetSupply(supply: VetSupply) = 
        feedlotDao.insertVetSupply(supply.toEntity())

    override fun getAllTreatments(): Flow<List<Treatment>> = 
        feedlotDao.getAllTreatments().map { list -> list.map { it.toDomain() } }

    override suspend fun logTreatment(treatment: Treatment) {
        feedlotDao.insertTreatment(treatment.toEntity())
        feedlotDao.reduceVetSupplyInventory(treatment.supplyId, treatment.totalUnits)
    }

    private fun VetSupplyEntity.toDomain() = VetSupply(id, name, unit, costPerUnit, currentInventory, active)
    private fun VetSupply.toEntity() = VetSupplyEntity(id, name, unit, costPerUnit, currentInventory, active)

    private fun TreatmentEntity.toDomain() = Treatment(id, date, lotId, supplyId, dosePerHead, totalUnits, notes)
    private fun Treatment.toEntity() = TreatmentEntity(id, date, lotId, supplyId, dosePerHead, totalUnits, notes)
}
