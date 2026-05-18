package com.feedlothero.feedlot.domain

import com.feedlothero.feedlot.data.Customer
import com.feedlothero.feedlot.data.Lot
import kotlinx.coroutines.flow.Flow

interface CustomerLotRepository {
    fun getAllCustomers(): Flow<List<Customer>>
    suspend fun getCustomerById(id: Long): Customer?
    suspend fun saveCustomer(customer: Customer)
    suspend fun deleteCustomer(id: Long)

    fun getAllLots(): Flow<List<Lot>>
    suspend fun getLotById(id: Long): Lot?
    suspend fun saveLot(lot: Lot)
    suspend fun deleteLot(id: Long)
    fun getLotsForCustomer(customerId: Long): Flow<List<Lot>>
}
