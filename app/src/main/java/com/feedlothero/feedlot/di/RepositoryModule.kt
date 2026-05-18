package com.feedlothero.feedlot.di

import com.feedlothero.feedlot.data.OfflineBillingRepository
import com.feedlothero.feedlot.data.OfflineCustomerLotRepository
import com.feedlothero.feedlot.data.OfflineFeedCallRepository
import com.feedlothero.feedlot.data.OfflineRationRepository
import com.feedlothero.feedlot.data.OfflineVetRepository
import com.feedlothero.feedlot.domain.BillingRepository
import com.feedlothero.feedlot.domain.CustomerLotRepository
import com.feedlothero.feedlot.domain.FeedCallRepository
import com.feedlothero.feedlot.domain.RationRepository
import com.feedlothero.feedlot.domain.VetRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {
    
    @Binds
    @Singleton
    abstract fun bindRationRepository(
        offlineRationRepository: OfflineRationRepository
    ): RationRepository

    @Binds
    @Singleton
    abstract fun bindFeedCallRepository(
        offlineFeedCallRepository: OfflineFeedCallRepository
    ): FeedCallRepository

    @Binds
    @Singleton
    abstract fun bindCustomerLotRepository(
        offlineCustomerLotRepository: OfflineCustomerLotRepository
    ): CustomerLotRepository

    @Binds
    @Singleton
    abstract fun bindVetRepository(
        offlineVetRepository: OfflineVetRepository
    ): VetRepository

    @Binds
    @Singleton
    abstract fun bindBillingRepository(
        offlineBillingRepository: OfflineBillingRepository
    ): BillingRepository
}
