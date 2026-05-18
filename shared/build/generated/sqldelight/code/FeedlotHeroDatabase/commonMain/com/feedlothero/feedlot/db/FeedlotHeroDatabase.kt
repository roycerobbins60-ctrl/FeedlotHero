package com.feedlothero.feedlot.db

import app.cash.sqldelight.Transacter
import app.cash.sqldelight.db.QueryResult
import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.db.SqlSchema
import com.feedlothero.feedlot.db.shared.newInstance
import com.feedlothero.feedlot.db.shared.schema
import kotlin.Unit

public interface FeedlotHeroDatabase : Transacter {
  public val feedlotHeroDatabaseQueries: FeedlotHeroDatabaseQueries

  public companion object {
    public val Schema: SqlSchema<QueryResult.Value<Unit>>
      get() = FeedlotHeroDatabase::class.schema

    public operator fun invoke(
      driver: SqlDriver,
      customerAdapter: Customer.Adapter,
      daily_feed_planAdapter: Daily_feed_plan.Adapter,
      ingredientAdapter: Ingredient.Adapter,
      load_mixAdapter: Load_mix.Adapter,
      load_mix_ingredientAdapter: Load_mix_ingredient.Adapter,
      lotAdapter: Lot.Adapter,
      penAdapter: Pen.Adapter,
      pen_feeding_recordAdapter: Pen_feeding_record.Adapter,
      rationAdapter: Ration.Adapter,
      sync_queueAdapter: Sync_queue.Adapter,
      treatmentAdapter: Treatment.Adapter,
      vet_supplyAdapter: Vet_supply.Adapter,
    ): FeedlotHeroDatabase = FeedlotHeroDatabase::class.newInstance(driver, customerAdapter,
        daily_feed_planAdapter, ingredientAdapter, load_mixAdapter, load_mix_ingredientAdapter,
        lotAdapter, penAdapter, pen_feeding_recordAdapter, rationAdapter, sync_queueAdapter,
        treatmentAdapter, vet_supplyAdapter)
  }
}
