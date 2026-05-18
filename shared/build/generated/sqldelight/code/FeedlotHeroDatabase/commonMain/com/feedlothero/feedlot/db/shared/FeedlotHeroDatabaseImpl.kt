package com.feedlothero.feedlot.db.shared

import app.cash.sqldelight.TransacterImpl
import app.cash.sqldelight.db.AfterVersion
import app.cash.sqldelight.db.QueryResult
import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.db.SqlSchema
import com.feedlothero.feedlot.db.Customer
import com.feedlothero.feedlot.db.Daily_feed_plan
import com.feedlothero.feedlot.db.FeedlotHeroDatabase
import com.feedlothero.feedlot.db.FeedlotHeroDatabaseQueries
import com.feedlothero.feedlot.db.Ingredient
import com.feedlothero.feedlot.db.Load_mix
import com.feedlothero.feedlot.db.Load_mix_ingredient
import com.feedlothero.feedlot.db.Lot
import com.feedlothero.feedlot.db.Pen
import com.feedlothero.feedlot.db.Pen_feeding_record
import com.feedlothero.feedlot.db.Ration
import com.feedlothero.feedlot.db.Sync_queue
import com.feedlothero.feedlot.db.Treatment
import com.feedlothero.feedlot.db.Vet_supply
import kotlin.Long
import kotlin.Unit
import kotlin.reflect.KClass

internal val KClass<FeedlotHeroDatabase>.schema: SqlSchema<QueryResult.Value<Unit>>
  get() = FeedlotHeroDatabaseImpl.Schema

internal fun KClass<FeedlotHeroDatabase>.newInstance(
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
): FeedlotHeroDatabase = FeedlotHeroDatabaseImpl(driver, customerAdapter, daily_feed_planAdapter,
    ingredientAdapter, load_mixAdapter, load_mix_ingredientAdapter, lotAdapter, penAdapter,
    pen_feeding_recordAdapter, rationAdapter, sync_queueAdapter, treatmentAdapter,
    vet_supplyAdapter)

private class FeedlotHeroDatabaseImpl(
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
) : TransacterImpl(driver),
    FeedlotHeroDatabase {
  override val feedlotHeroDatabaseQueries: FeedlotHeroDatabaseQueries =
      FeedlotHeroDatabaseQueries(driver, customerAdapter, lotAdapter, rationAdapter, penAdapter,
      daily_feed_planAdapter, load_mixAdapter, load_mix_ingredientAdapter, vet_supplyAdapter,
      treatmentAdapter, pen_feeding_recordAdapter, sync_queueAdapter, ingredientAdapter)

  public object Schema : SqlSchema<QueryResult.Value<Unit>> {
    override val version: Long
      get() = 1

    override fun create(driver: SqlDriver): QueryResult.Value<Unit> {
      driver.execute(null, """
          |CREATE TABLE customer (
          |    id INTEGER PRIMARY KEY AUTOINCREMENT,
          |    name TEXT NOT NULL,
          |    contactInfo TEXT NOT NULL,
          |    yardageRate REAL NOT NULL,
          |    notes TEXT NOT NULL
          |)
          """.trimMargin(), 0)
      driver.execute(null, """
          |CREATE TABLE lot (
          |    id INTEGER PRIMARY KEY AUTOINCREMENT,
          |    customerId INTEGER NOT NULL,
          |    lotNumber TEXT NOT NULL,
          |    penId INTEGER,
          |    arrivalDate TEXT NOT NULL,
          |    headCount INTEGER NOT NULL,
          |    estimatedStartWeightLbs REAL NOT NULL,
          |    notes TEXT NOT NULL,
          |    FOREIGN KEY(customerId) REFERENCES customer(id) ON DELETE CASCADE
          |)
          """.trimMargin(), 0)
      driver.execute(null, """
          |CREATE TABLE pen (
          |    id INTEGER PRIMARY KEY AUTOINCREMENT,
          |    penNumber TEXT NOT NULL,
          |    currentRationId INTEGER,
          |    FOREIGN KEY(currentRationId) REFERENCES ration(id) ON DELETE SET NULL
          |)
          """.trimMargin(), 0)
      driver.execute(null, """
          |CREATE TABLE ingredient (
          |    id INTEGER PRIMARY KEY AUTOINCREMENT,
          |    name TEXT NOT NULL,
          |    costPerCwt REAL NOT NULL,
          |    negMcalPerCwt REAL NOT NULL,
          |    crudeProteinPct REAL NOT NULL,
          |    ndfPct REAL NOT NULL,
          |    dmPct REAL NOT NULL,
          |    fatPct REAL NOT NULL,
          |    calciumPct REAL NOT NULL,
          |    phosphorusPct REAL NOT NULL,
          |    active INTEGER NOT NULL DEFAULT 1
          |)
          """.trimMargin(), 0)
      driver.execute(null, """
          |CREATE TABLE ration (
          |    id INTEGER PRIMARY KEY AUTOINCREMENT,
          |    name TEXT NOT NULL,
          |    targetNEG REAL NOT NULL,
          |    targetMinCP REAL NOT NULL,
          |    ingredients TEXT NOT NULL,
          |    mixOrder TEXT NOT NULL
          |)
          """.trimMargin(), 0)
      driver.execute(null, """
          |CREATE TABLE daily_feed_plan (
          |    id INTEGER PRIMARY KEY AUTOINCREMENT,
          |    feedDate TEXT NOT NULL,
          |    penId INTEGER NOT NULL,
          |    rationId INTEGER NOT NULL,
          |    plannedAsFedLbs REAL NOT NULL,
          |    FOREIGN KEY(penId) REFERENCES pen(id) ON DELETE CASCADE,
          |    FOREIGN KEY(rationId) REFERENCES ration(id) ON DELETE CASCADE
          |)
          """.trimMargin(), 0)
      driver.execute(null, """
          |CREATE TABLE load_mix (
          |    id INTEGER PRIMARY KEY AUTOINCREMENT,
          |    mixDate TEXT NOT NULL,
          |    assignedFeedDate TEXT NOT NULL,
          |    rationId INTEGER NOT NULL,
          |    penIds TEXT NOT NULL,
          |    totalTargetLbs REAL NOT NULL,
          |    totalActualLbs REAL NOT NULL,
          |    remainingLbs REAL NOT NULL DEFAULT 0.0,
          |    status TEXT NOT NULL, -- Enum name
          |    FOREIGN KEY(rationId) REFERENCES ration(id) ON DELETE CASCADE
          |)
          """.trimMargin(), 0)
      driver.execute(null, """
          |CREATE TABLE load_mix_ingredient (
          |    loadMixId INTEGER NOT NULL,
          |    ingredientId INTEGER NOT NULL,
          |    targetLbs REAL NOT NULL,
          |    actualLbs REAL NOT NULL,
          |    PRIMARY KEY(loadMixId, ingredientId),
          |    FOREIGN KEY(loadMixId) REFERENCES load_mix(id) ON DELETE CASCADE,
          |    FOREIGN KEY(ingredientId) REFERENCES ingredient(id) ON DELETE CASCADE
          |)
          """.trimMargin(), 0)
      driver.execute(null, """
          |CREATE TABLE pen_feeding_record (
          |    id INTEGER PRIMARY KEY AUTOINCREMENT,
          |    feedDate TEXT NOT NULL,
          |    penId INTEGER NOT NULL,
          |    loadMixId INTEGER,
          |    lbsFed REAL NOT NULL,
          |    rationId INTEGER NOT NULL,
          |    FOREIGN KEY(penId) REFERENCES pen(id) ON DELETE CASCADE,
          |    FOREIGN KEY(loadMixId) REFERENCES load_mix(id) ON DELETE SET NULL,
          |    FOREIGN KEY(rationId) REFERENCES ration(id) ON DELETE CASCADE
          |)
          """.trimMargin(), 0)
      driver.execute(null, """
          |CREATE TABLE vet_supply (
          |    id INTEGER PRIMARY KEY AUTOINCREMENT,
          |    name TEXT NOT NULL,
          |    unit TEXT NOT NULL,
          |    costPerUnit REAL NOT NULL,
          |    currentInventory REAL NOT NULL,
          |    active INTEGER NOT NULL DEFAULT 1
          |)
          """.trimMargin(), 0)
      driver.execute(null, """
          |CREATE TABLE treatment (
          |    id INTEGER PRIMARY KEY AUTOINCREMENT,
          |    date TEXT NOT NULL,
          |    lotId INTEGER NOT NULL,
          |    supplyId INTEGER NOT NULL,
          |    dosePerHead REAL NOT NULL,
          |    totalUnits REAL NOT NULL,
          |    notes TEXT NOT NULL,
          |    FOREIGN KEY(lotId) REFERENCES lot(id) ON DELETE CASCADE,
          |    FOREIGN KEY(supplyId) REFERENCES vet_supply(id) ON DELETE RESTRICT
          |)
          """.trimMargin(), 0)
      driver.execute(null, """
          |CREATE TABLE sync_queue (
          |    id INTEGER PRIMARY KEY AUTOINCREMENT,
          |    operation TEXT NOT NULL, -- INSERT, UPDATE, DELETE
          |    entityType TEXT NOT NULL, -- customer, lot, etc.
          |    payload TEXT NOT NULL, -- JSON
          |    createdAt INTEGER NOT NULL
          |)
          """.trimMargin(), 0)
      return QueryResult.Unit
    }

    override fun migrate(
      driver: SqlDriver,
      oldVersion: Long,
      newVersion: Long,
      vararg callbacks: AfterVersion,
    ): QueryResult.Value<Unit> = QueryResult.Unit
  }
}
