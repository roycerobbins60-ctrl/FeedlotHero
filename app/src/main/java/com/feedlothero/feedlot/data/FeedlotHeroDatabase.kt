package com.feedlothero.feedlot.data

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters

@Database(
    entities = [
        CustomerEntity::class,
        LotEntity::class,
        PenEntity::class,
        IngredientEntity::class,
        RationEntity::class,
        RationIngredientEntity::class,
        DailyFeedPlanEntity::class,
        LoadMixEntity::class,
        LoadMixIngredientEntity::class,
        PenFeedingRecordEntity::class,
        VetSupplyEntity::class,
        TreatmentEntity::class
    ],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class FeedlotHeroDatabase : RoomDatabase() {
    abstract fun feedlotDao(): FeedlotDao
}
