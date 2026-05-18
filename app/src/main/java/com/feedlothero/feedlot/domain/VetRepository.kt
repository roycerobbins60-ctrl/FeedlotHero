package com.feedlothero.feedlot.domain

import com.feedlothero.feedlot.data.Treatment
import com.feedlothero.feedlot.data.VetSupply
import kotlinx.coroutines.flow.Flow

interface VetRepository {
    fun getActiveVetSupplies(): Flow<List<VetSupply>>
    suspend fun saveVetSupply(supply: VetSupply)
    
    fun getAllTreatments(): Flow<List<Treatment>>
    suspend fun logTreatment(treatment: Treatment)
}
