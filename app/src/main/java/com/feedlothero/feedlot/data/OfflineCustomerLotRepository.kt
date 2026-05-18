package com.feedlothero.feedlot.data

import com.feedlothero.feedlot.domain.CustomerLotRepository
import com.feedlothero.feedlot.domain.Customer
import com.feedlothero.feedlot.domain.Lot
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class OfflineCustomerLotRepository @Inject constructor(
    private val feedlotDao: FeedlotDao
) : CustomerLotRepository {

    override fun getAllCustomers(): Flow<List<Customer>> = 
        feedlotDao.getAllCustomers().map { list ->
            list.map { it.toDomain() }
        }

    override suspend fun getCustomerById(id: Long): Customer? = 
        feedlotDao.getCustomerById(id)?.toDomain()

    override suspend fun saveCustomer(customer: Customer) = 
        feedlotDao.insertCustomer(customer.toEntity())

    override suspend fun deleteCustomer(id: Long) = 
        feedlotDao.deleteCustomer(id)

    override fun getAllLots(): Flow<List<Lot>> = 
        feedlotDao.getAllLots().map { list ->
            list.map { it.toDomain() }
        }

    override suspend fun getLotById(id: Long): Lot? = 
        feedlotDao.getLotById(id)?.toDomain()

    override suspend fun saveLot(lot: Lot) = 
        feedlotDao.insertLot(lot.toEntity())

    override suspend fun deleteLot(id: Long) = 
        feedlotDao.deleteLot(id)

    override fun getLotsForCustomer(customerId: Long): Flow<List<Lot>> = 
        feedlotDao.getLotsForCustomer(customerId).map { list ->
            list.map { it.toDomain() }
        }

    private fun CustomerEntity.toDomain() = Customer(id, name, contactInfo, yardageRate, notes)
    private fun Customer.toEntity() = CustomerEntity(id, name, contactInfo, yardageRate, notes)

    private fun LotEntity.toDomain() = Lot(id, customerId, lotNumber, penId, arrivalDate, headCount, estimatedStartWeightLbs, notes)
    private fun Lot.toEntity() = LotEntity(id, customerId, lotNumber, penId, arrivalDate, headCount, estimatedStartWeightLbs, notes)
}
