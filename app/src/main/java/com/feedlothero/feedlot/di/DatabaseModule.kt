package com.feedlothero.feedlot.di

import android.content.Context
import androidx.room.Room
import com.feedlothero.feedlot.data.FeedlotHeroDatabase
import com.feedlothero.feedlot.data.FeedlotDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): FeedlotHeroDatabase {
        return Room.databaseBuilder(
            context,
            FeedlotHeroDatabase::class.java,
            "feedlot_hero_db"
        ).build()
    }

    @Provides
    fun provideFeedlotDao(database: FeedlotHeroDatabase): FeedlotDao {
        return database.feedlotDao()
    }
}
