package com.feedlothero.feedlot.db

import app.cash.sqldelight.ExecutableQuery
import app.cash.sqldelight.Query
import app.cash.sqldelight.TransacterImpl
import app.cash.sqldelight.db.QueryResult
import app.cash.sqldelight.db.SqlCursor
import app.cash.sqldelight.db.SqlDriver
import com.feedlothero.feedlot.domain.RationIngredient
import kotlin.Any
import kotlin.Boolean
import kotlin.Double
import kotlin.Long
import kotlin.String
import kotlin.collections.List

public class FeedlotHeroDatabaseQueries(
  driver: SqlDriver,
  private val customerAdapter: Customer.Adapter,
  private val lotAdapter: Lot.Adapter,
  private val rationAdapter: Ration.Adapter,
  private val penAdapter: Pen.Adapter,
  private val daily_feed_planAdapter: Daily_feed_plan.Adapter,
  private val load_mixAdapter: Load_mix.Adapter,
  private val load_mix_ingredientAdapter: Load_mix_ingredient.Adapter,
  private val vet_supplyAdapter: Vet_supply.Adapter,
  private val treatmentAdapter: Treatment.Adapter,
  private val pen_feeding_recordAdapter: Pen_feeding_record.Adapter,
  private val sync_queueAdapter: Sync_queue.Adapter,
  private val ingredientAdapter: Ingredient.Adapter,
) : TransacterImpl(driver) {
  public fun <T : Any> getAllCustomers(mapper: (
    id: Long,
    name: String,
    contactInfo: String,
    yardageRate: Double,
    notes: String,
  ) -> T): Query<T> = Query(1_711_545_351, arrayOf("customer"), driver, "FeedlotHeroDatabase.sq",
      "getAllCustomers",
      "SELECT customer.id, customer.name, customer.contactInfo, customer.yardageRate, customer.notes FROM customer") {
      cursor ->
    mapper(
      customerAdapter.idAdapter.decode(cursor.getLong(0)!!),
      cursor.getString(1)!!,
      cursor.getString(2)!!,
      cursor.getDouble(3)!!,
      cursor.getString(4)!!
    )
  }

  public fun getAllCustomers(): Query<Customer> = getAllCustomers { id, name, contactInfo,
      yardageRate, notes ->
    Customer(
      id,
      name,
      contactInfo,
      yardageRate,
      notes
    )
  }

  public fun <T : Any> getCustomerById(id: Long, mapper: (
    id: Long,
    name: String,
    contactInfo: String,
    yardageRate: Double,
    notes: String,
  ) -> T): Query<T> = GetCustomerByIdQuery(id) { cursor ->
    mapper(
      customerAdapter.idAdapter.decode(cursor.getLong(0)!!),
      cursor.getString(1)!!,
      cursor.getString(2)!!,
      cursor.getDouble(3)!!,
      cursor.getString(4)!!
    )
  }

  public fun getCustomerById(id: Long): Query<Customer> = getCustomerById(id) { id_, name,
      contactInfo, yardageRate, notes ->
    Customer(
      id_,
      name,
      contactInfo,
      yardageRate,
      notes
    )
  }

  public fun <T : Any> getAllLots(mapper: (
    id: Long,
    customerId: Long,
    lotNumber: String,
    penId: Long?,
    arrivalDate: String,
    headCount: Long,
    estimatedStartWeightLbs: Double,
    notes: String,
  ) -> T): Query<T> = Query(1_642_111_056, arrayOf("lot"), driver, "FeedlotHeroDatabase.sq",
      "getAllLots",
      "SELECT lot.id, lot.customerId, lot.lotNumber, lot.penId, lot.arrivalDate, lot.headCount, lot.estimatedStartWeightLbs, lot.notes FROM lot") {
      cursor ->
    mapper(
      lotAdapter.idAdapter.decode(cursor.getLong(0)!!),
      lotAdapter.customerIdAdapter.decode(cursor.getLong(1)!!),
      cursor.getString(2)!!,
      cursor.getLong(3),
      cursor.getString(4)!!,
      cursor.getLong(5)!!,
      cursor.getDouble(6)!!,
      cursor.getString(7)!!
    )
  }

  public fun getAllLots(): Query<Lot> = getAllLots { id, customerId, lotNumber, penId, arrivalDate,
      headCount, estimatedStartWeightLbs, notes ->
    Lot(
      id,
      customerId,
      lotNumber,
      penId,
      arrivalDate,
      headCount,
      estimatedStartWeightLbs,
      notes
    )
  }

  public fun <T : Any> getLotById(id: Long, mapper: (
    id: Long,
    customerId: Long,
    lotNumber: String,
    penId: Long?,
    arrivalDate: String,
    headCount: Long,
    estimatedStartWeightLbs: Double,
    notes: String,
  ) -> T): Query<T> = GetLotByIdQuery(id) { cursor ->
    mapper(
      lotAdapter.idAdapter.decode(cursor.getLong(0)!!),
      lotAdapter.customerIdAdapter.decode(cursor.getLong(1)!!),
      cursor.getString(2)!!,
      cursor.getLong(3),
      cursor.getString(4)!!,
      cursor.getLong(5)!!,
      cursor.getDouble(6)!!,
      cursor.getString(7)!!
    )
  }

  public fun getLotById(id: Long): Query<Lot> = getLotById(id) { id_, customerId, lotNumber, penId,
      arrivalDate, headCount, estimatedStartWeightLbs, notes ->
    Lot(
      id_,
      customerId,
      lotNumber,
      penId,
      arrivalDate,
      headCount,
      estimatedStartWeightLbs,
      notes
    )
  }

  public fun <T : Any> getLotsForCustomer(customerId: Long, mapper: (
    id: Long,
    customerId: Long,
    lotNumber: String,
    penId: Long?,
    arrivalDate: String,
    headCount: Long,
    estimatedStartWeightLbs: Double,
    notes: String,
  ) -> T): Query<T> = GetLotsForCustomerQuery(customerId) { cursor ->
    mapper(
      lotAdapter.idAdapter.decode(cursor.getLong(0)!!),
      lotAdapter.customerIdAdapter.decode(cursor.getLong(1)!!),
      cursor.getString(2)!!,
      cursor.getLong(3),
      cursor.getString(4)!!,
      cursor.getLong(5)!!,
      cursor.getDouble(6)!!,
      cursor.getString(7)!!
    )
  }

  public fun getLotsForCustomer(customerId: Long): Query<Lot> = getLotsForCustomer(customerId) { id,
      customerId_, lotNumber, penId, arrivalDate, headCount, estimatedStartWeightLbs, notes ->
    Lot(
      id,
      customerId_,
      lotNumber,
      penId,
      arrivalDate,
      headCount,
      estimatedStartWeightLbs,
      notes
    )
  }

  public fun <T : Any> getActiveIngredients(mapper: (
    id: Long,
    name: String,
    costPerCwt: Double,
    negMcalPerCwt: Double,
    crudeProteinPct: Double,
    ndfPct: Double,
    dmPct: Double,
    fatPct: Double,
    calciumPct: Double,
    phosphorusPct: Double,
    active: Boolean,
  ) -> T): Query<T> = Query(-1_923_057_303, arrayOf("ingredient"), driver, "FeedlotHeroDatabase.sq",
      "getActiveIngredients",
      "SELECT ingredient.id, ingredient.name, ingredient.costPerCwt, ingredient.negMcalPerCwt, ingredient.crudeProteinPct, ingredient.ndfPct, ingredient.dmPct, ingredient.fatPct, ingredient.calciumPct, ingredient.phosphorusPct, ingredient.active FROM ingredient WHERE active = 1") {
      cursor ->
    mapper(
      ingredientAdapter.idAdapter.decode(cursor.getLong(0)!!),
      cursor.getString(1)!!,
      cursor.getDouble(2)!!,
      cursor.getDouble(3)!!,
      cursor.getDouble(4)!!,
      cursor.getDouble(5)!!,
      cursor.getDouble(6)!!,
      cursor.getDouble(7)!!,
      cursor.getDouble(8)!!,
      cursor.getDouble(9)!!,
      cursor.getBoolean(10)!!
    )
  }

  public fun getActiveIngredients(): Query<Ingredient> = getActiveIngredients { id, name,
      costPerCwt, negMcalPerCwt, crudeProteinPct, ndfPct, dmPct, fatPct, calciumPct, phosphorusPct,
      active ->
    Ingredient(
      id,
      name,
      costPerCwt,
      negMcalPerCwt,
      crudeProteinPct,
      ndfPct,
      dmPct,
      fatPct,
      calciumPct,
      phosphorusPct,
      active
    )
  }

  public fun <T : Any> getAllRations(mapper: (
    id: Long,
    name: String,
    targetNEG: Double,
    targetMinCP: Double,
    ingredients: List<RationIngredient>,
    mixOrder: List<Long>,
  ) -> T): Query<T> = Query(1_082_026_818, arrayOf("ration"), driver, "FeedlotHeroDatabase.sq",
      "getAllRations",
      "SELECT ration.id, ration.name, ration.targetNEG, ration.targetMinCP, ration.ingredients, ration.mixOrder FROM ration") {
      cursor ->
    mapper(
      rationAdapter.idAdapter.decode(cursor.getLong(0)!!),
      cursor.getString(1)!!,
      cursor.getDouble(2)!!,
      cursor.getDouble(3)!!,
      rationAdapter.ingredientsAdapter.decode(cursor.getString(4)!!),
      rationAdapter.mixOrderAdapter.decode(cursor.getString(5)!!)
    )
  }

  public fun getAllRations(): Query<Ration> = getAllRations { id, name, targetNEG, targetMinCP,
      ingredients, mixOrder ->
    Ration(
      id,
      name,
      targetNEG,
      targetMinCP,
      ingredients,
      mixOrder
    )
  }

  public fun <T : Any> getRationById(id: Long, mapper: (
    id: Long,
    name: String,
    targetNEG: Double,
    targetMinCP: Double,
    ingredients: List<RationIngredient>,
    mixOrder: List<Long>,
  ) -> T): Query<T> = GetRationByIdQuery(id) { cursor ->
    mapper(
      rationAdapter.idAdapter.decode(cursor.getLong(0)!!),
      cursor.getString(1)!!,
      cursor.getDouble(2)!!,
      cursor.getDouble(3)!!,
      rationAdapter.ingredientsAdapter.decode(cursor.getString(4)!!),
      rationAdapter.mixOrderAdapter.decode(cursor.getString(5)!!)
    )
  }

  public fun getRationById(id: Long): Query<Ration> = getRationById(id) { id_, name, targetNEG,
      targetMinCP, ingredients, mixOrder ->
    Ration(
      id_,
      name,
      targetNEG,
      targetMinCP,
      ingredients,
      mixOrder
    )
  }

  public fun <T : Any> getAllPens(mapper: (
    id: Long,
    penNumber: String,
    currentRationId: Long?,
  ) -> T): Query<T> = Query(1_642_220_424, arrayOf("pen"), driver, "FeedlotHeroDatabase.sq",
      "getAllPens", "SELECT pen.id, pen.penNumber, pen.currentRationId FROM pen") { cursor ->
    mapper(
      penAdapter.idAdapter.decode(cursor.getLong(0)!!),
      cursor.getString(1)!!,
      cursor.getLong(2)
    )
  }

  public fun getAllPens(): Query<Pen> = getAllPens { id, penNumber, currentRationId ->
    Pen(
      id,
      penNumber,
      currentRationId
    )
  }

  public fun <T : Any> getPenById(id: Long, mapper: (
    id: Long,
    penNumber: String,
    currentRationId: Long?,
  ) -> T): Query<T> = GetPenByIdQuery(id) { cursor ->
    mapper(
      penAdapter.idAdapter.decode(cursor.getLong(0)!!),
      cursor.getString(1)!!,
      cursor.getLong(2)
    )
  }

  public fun getPenById(id: Long): Query<Pen> = getPenById(id) { id_, penNumber, currentRationId ->
    Pen(
      id_,
      penNumber,
      currentRationId
    )
  }

  public fun <T : Any> getFeedPlansForDate(feedDate: String, mapper: (
    id: Long,
    feedDate: String,
    penId: Long,
    rationId: Long,
    plannedAsFedLbs: Double,
  ) -> T): Query<T> = GetFeedPlansForDateQuery(feedDate) { cursor ->
    mapper(
      daily_feed_planAdapter.idAdapter.decode(cursor.getLong(0)!!),
      cursor.getString(1)!!,
      daily_feed_planAdapter.penIdAdapter.decode(cursor.getLong(2)!!),
      daily_feed_planAdapter.rationIdAdapter.decode(cursor.getLong(3)!!),
      cursor.getDouble(4)!!
    )
  }

  public fun getFeedPlansForDate(feedDate: String): Query<Daily_feed_plan> =
      getFeedPlansForDate(feedDate) { id, feedDate_, penId, rationId, plannedAsFedLbs ->
    Daily_feed_plan(
      id,
      feedDate_,
      penId,
      rationId,
      plannedAsFedLbs
    )
  }

  public fun <T : Any> getLoadMixesForDate(assignedFeedDate: String, mapper: (
    id: Long,
    mixDate: String,
    assignedFeedDate: String,
    rationId: Long,
    penIds: List<Long>,
    totalTargetLbs: Double,
    totalActualLbs: Double,
    remainingLbs: Double,
    status: String,
  ) -> T): Query<T> = GetLoadMixesForDateQuery(assignedFeedDate) { cursor ->
    mapper(
      load_mixAdapter.idAdapter.decode(cursor.getLong(0)!!),
      cursor.getString(1)!!,
      cursor.getString(2)!!,
      load_mixAdapter.rationIdAdapter.decode(cursor.getLong(3)!!),
      load_mixAdapter.penIdsAdapter.decode(cursor.getString(4)!!),
      cursor.getDouble(5)!!,
      cursor.getDouble(6)!!,
      cursor.getDouble(7)!!,
      cursor.getString(8)!!
    )
  }

  public fun getLoadMixesForDate(assignedFeedDate: String): Query<Load_mix> =
      getLoadMixesForDate(assignedFeedDate) { id, mixDate, assignedFeedDate_, rationId, penIds,
      totalTargetLbs, totalActualLbs, remainingLbs, status ->
    Load_mix(
      id,
      mixDate,
      assignedFeedDate_,
      rationId,
      penIds,
      totalTargetLbs,
      totalActualLbs,
      remainingLbs,
      status
    )
  }

  public fun lastInsertId(): ExecutableQuery<Long> = Query(1_283_093_933, driver,
      "FeedlotHeroDatabase.sq", "lastInsertId", "SELECT last_insert_rowid()") { cursor ->
    cursor.getLong(0)!!
  }

  public fun <T : Any> getIngredientsForLoadMix(loadMixId: Long, mapper: (
    loadMixId: Long,
    ingredientId: Long,
    targetLbs: Double,
    actualLbs: Double,
  ) -> T): Query<T> = GetIngredientsForLoadMixQuery(loadMixId) { cursor ->
    mapper(
      load_mix_ingredientAdapter.loadMixIdAdapter.decode(cursor.getLong(0)!!),
      load_mix_ingredientAdapter.ingredientIdAdapter.decode(cursor.getLong(1)!!),
      cursor.getDouble(2)!!,
      cursor.getDouble(3)!!
    )
  }

  public fun getIngredientsForLoadMix(loadMixId: Long): Query<Load_mix_ingredient> =
      getIngredientsForLoadMix(loadMixId) { loadMixId_, ingredientId, targetLbs, actualLbs ->
    Load_mix_ingredient(
      loadMixId_,
      ingredientId,
      targetLbs,
      actualLbs
    )
  }

  public fun <T : Any> getAllVetSupplies(mapper: (
    id: Long,
    name: String,
    unit: String,
    costPerUnit: Double,
    currentInventory: Double,
    active: Boolean,
  ) -> T): Query<T> = Query(824_781_764, arrayOf("vet_supply"), driver, "FeedlotHeroDatabase.sq",
      "getAllVetSupplies",
      "SELECT vet_supply.id, vet_supply.name, vet_supply.unit, vet_supply.costPerUnit, vet_supply.currentInventory, vet_supply.active FROM vet_supply WHERE active = 1") {
      cursor ->
    mapper(
      vet_supplyAdapter.idAdapter.decode(cursor.getLong(0)!!),
      cursor.getString(1)!!,
      cursor.getString(2)!!,
      cursor.getDouble(3)!!,
      cursor.getDouble(4)!!,
      cursor.getBoolean(5)!!
    )
  }

  public fun getAllVetSupplies(): Query<Vet_supply> = getAllVetSupplies { id, name, unit,
      costPerUnit, currentInventory, active ->
    Vet_supply(
      id,
      name,
      unit,
      costPerUnit,
      currentInventory,
      active
    )
  }

  public fun <T : Any> getAllTreatments(mapper: (
    id: Long,
    date: String,
    lotId: Long,
    supplyId: Long,
    dosePerHead: Double,
    totalUnits: Double,
    notes: String,
  ) -> T): Query<T> = Query(1_135_865_225, arrayOf("treatment"), driver, "FeedlotHeroDatabase.sq",
      "getAllTreatments",
      "SELECT treatment.id, treatment.date, treatment.lotId, treatment.supplyId, treatment.dosePerHead, treatment.totalUnits, treatment.notes FROM treatment ORDER BY date DESC") {
      cursor ->
    mapper(
      treatmentAdapter.idAdapter.decode(cursor.getLong(0)!!),
      cursor.getString(1)!!,
      treatmentAdapter.lotIdAdapter.decode(cursor.getLong(2)!!),
      treatmentAdapter.supplyIdAdapter.decode(cursor.getLong(3)!!),
      cursor.getDouble(4)!!,
      cursor.getDouble(5)!!,
      cursor.getString(6)!!
    )
  }

  public fun getAllTreatments(): Query<Treatment> = getAllTreatments { id, date, lotId, supplyId,
      dosePerHead, totalUnits, notes ->
    Treatment(
      id,
      date,
      lotId,
      supplyId,
      dosePerHead,
      totalUnits,
      notes
    )
  }

  public fun <T : Any> getFeedingHistoryForPen(penId: Long, mapper: (
    id: Long,
    feedDate: String,
    penId: Long,
    loadMixId: Long?,
    lbsFed: Double,
    rationId: Long,
  ) -> T): Query<T> = GetFeedingHistoryForPenQuery(penId) { cursor ->
    mapper(
      pen_feeding_recordAdapter.idAdapter.decode(cursor.getLong(0)!!),
      cursor.getString(1)!!,
      pen_feeding_recordAdapter.penIdAdapter.decode(cursor.getLong(2)!!),
      cursor.getLong(3),
      cursor.getDouble(4)!!,
      pen_feeding_recordAdapter.rationIdAdapter.decode(cursor.getLong(5)!!)
    )
  }

  public fun getFeedingHistoryForPen(penId: Long): Query<Pen_feeding_record> =
      getFeedingHistoryForPen(penId) { id, feedDate, penId_, loadMixId, lbsFed, rationId ->
    Pen_feeding_record(
      id,
      feedDate,
      penId_,
      loadMixId,
      lbsFed,
      rationId
    )
  }

  public fun <T : Any> getSyncQueue(mapper: (
    id: Long,
    operation: String,
    entityType: String,
    payload: String,
    createdAt: Long,
  ) -> T): Query<T> = Query(-1_361_159_229, arrayOf("sync_queue"), driver, "FeedlotHeroDatabase.sq",
      "getSyncQueue",
      "SELECT sync_queue.id, sync_queue.operation, sync_queue.entityType, sync_queue.payload, sync_queue.createdAt FROM sync_queue ORDER BY createdAt ASC") {
      cursor ->
    mapper(
      sync_queueAdapter.idAdapter.decode(cursor.getLong(0)!!),
      cursor.getString(1)!!,
      cursor.getString(2)!!,
      cursor.getString(3)!!,
      sync_queueAdapter.createdAtAdapter.decode(cursor.getLong(4)!!)
    )
  }

  public fun getSyncQueue(): Query<Sync_queue> = getSyncQueue { id, operation, entityType, payload,
      createdAt ->
    Sync_queue(
      id,
      operation,
      entityType,
      payload,
      createdAt
    )
  }

  /**
   * @return The number of rows updated.
   */
  public fun insertCustomer(
    name: String,
    contactInfo: String,
    yardageRate: Double,
    notes: String,
  ): QueryResult<Long> {
    val result = driver.execute(1_152_027_706, """
        |INSERT OR REPLACE INTO customer(name, contactInfo, yardageRate, notes)
        |VALUES (?, ?, ?, ?)
        """.trimMargin(), 4) {
          bindString(0, name)
          bindString(1, contactInfo)
          bindDouble(2, yardageRate)
          bindString(3, notes)
        }
    notifyQueries(1_152_027_706) { emit ->
      emit("customer")
    }
    return result
  }

  /**
   * @return The number of rows updated.
   */
  public fun insertLot(
    customerId: Long,
    lotNumber: String,
    penId: Long?,
    arrivalDate: String,
    headCount: Long,
    estimatedStartWeightLbs: Double,
    notes: String,
  ): QueryResult<Long> {
    val result = driver.execute(1_881_230_709, """
        |INSERT OR REPLACE INTO lot(customerId, lotNumber, penId, arrivalDate, headCount, estimatedStartWeightLbs, notes)
        |VALUES (?, ?, ?, ?, ?, ?, ?)
        """.trimMargin(), 7) {
          bindLong(0, lotAdapter.customerIdAdapter.encode(customerId))
          bindString(1, lotNumber)
          bindLong(2, penId)
          bindString(3, arrivalDate)
          bindLong(4, headCount)
          bindDouble(5, estimatedStartWeightLbs)
          bindString(6, notes)
        }
    notifyQueries(1_881_230_709) { emit ->
      emit("lot")
    }
    return result
  }

  /**
   * @return The number of rows updated.
   */
  public fun deleteLot(id: Long): QueryResult<Long> {
    val result = driver.execute(1_906_986_307, """DELETE FROM lot WHERE id = ?""", 1) {
          bindLong(0, lotAdapter.idAdapter.encode(id))
        }
    notifyQueries(1_906_986_307) { emit ->
      emit("lot")
      emit("treatment")
    }
    return result
  }

  /**
   * @return The number of rows updated.
   */
  public fun insertIngredient(
    name: String,
    costPerCwt: Double,
    negMcalPerCwt: Double,
    crudeProteinPct: Double,
    ndfPct: Double,
    dmPct: Double,
    fatPct: Double,
    calciumPct: Double,
    phosphorusPct: Double,
    active: Boolean,
  ): QueryResult<Long> {
    val result = driver.execute(371_840_813, """
        |INSERT OR REPLACE INTO ingredient(name, costPerCwt, negMcalPerCwt, crudeProteinPct, ndfPct, dmPct, fatPct, calciumPct, phosphorusPct, active)
        |VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
        """.trimMargin(), 10) {
          bindString(0, name)
          bindDouble(1, costPerCwt)
          bindDouble(2, negMcalPerCwt)
          bindDouble(3, crudeProteinPct)
          bindDouble(4, ndfPct)
          bindDouble(5, dmPct)
          bindDouble(6, fatPct)
          bindDouble(7, calciumPct)
          bindDouble(8, phosphorusPct)
          bindBoolean(9, active)
        }
    notifyQueries(371_840_813) { emit ->
      emit("ingredient")
    }
    return result
  }

  /**
   * @return The number of rows updated.
   */
  public fun insertRation(
    name: String,
    targetNEG: Double,
    targetMinCP: Double,
    ingredients: List<RationIngredient>,
    mixOrder: List<Long>,
  ): QueryResult<Long> {
    val result = driver.execute(-1_125_243_617, """
        |INSERT OR REPLACE INTO ration(name, targetNEG, targetMinCP, ingredients, mixOrder)
        |VALUES (?, ?, ?, ?, ?)
        """.trimMargin(), 5) {
          bindString(0, name)
          bindDouble(1, targetNEG)
          bindDouble(2, targetMinCP)
          bindString(3, rationAdapter.ingredientsAdapter.encode(ingredients))
          bindString(4, rationAdapter.mixOrderAdapter.encode(mixOrder))
        }
    notifyQueries(-1_125_243_617) { emit ->
      emit("ration")
    }
    return result
  }

  /**
   * @return The number of rows updated.
   */
  public fun insertPen(penNumber: String, currentRationId: Long?): QueryResult<Long> {
    val result = driver.execute(1_881_234_237, """
        |INSERT OR REPLACE INTO pen(penNumber, currentRationId)
        |VALUES (?, ?)
        """.trimMargin(), 2) {
          bindString(0, penNumber)
          bindLong(1, currentRationId)
        }
    notifyQueries(1_881_234_237) { emit ->
      emit("pen")
    }
    return result
  }

  /**
   * @return The number of rows updated.
   */
  public fun insertFeedPlan(
    feedDate: String,
    penId: Long,
    rationId: Long,
    plannedAsFedLbs: Double,
  ): QueryResult<Long> {
    val result = driver.execute(353_825_347, """
        |INSERT OR REPLACE INTO daily_feed_plan(feedDate, penId, rationId, plannedAsFedLbs)
        |VALUES (?, ?, ?, ?)
        """.trimMargin(), 4) {
          bindString(0, feedDate)
          bindLong(1, daily_feed_planAdapter.penIdAdapter.encode(penId))
          bindLong(2, daily_feed_planAdapter.rationIdAdapter.encode(rationId))
          bindDouble(3, plannedAsFedLbs)
        }
    notifyQueries(353_825_347) { emit ->
      emit("daily_feed_plan")
    }
    return result
  }

  /**
   * @return The number of rows updated.
   */
  public fun insertLoadMix(
    mixDate: String,
    assignedFeedDate: String,
    rationId: Long,
    penIds: List<Long>,
    totalTargetLbs: Double,
    totalActualLbs: Double,
    remainingLbs: Double,
    status: String,
  ): QueryResult<Long> {
    val result = driver.execute(-1_169_788_998, """
        |INSERT OR REPLACE INTO load_mix(mixDate, assignedFeedDate, rationId, penIds, totalTargetLbs, totalActualLbs, remainingLbs, status)
        |VALUES (?, ?, ?, ?, ?, ?, ?, ?)
        """.trimMargin(), 8) {
          bindString(0, mixDate)
          bindString(1, assignedFeedDate)
          bindLong(2, load_mixAdapter.rationIdAdapter.encode(rationId))
          bindString(3, load_mixAdapter.penIdsAdapter.encode(penIds))
          bindDouble(4, totalTargetLbs)
          bindDouble(5, totalActualLbs)
          bindDouble(6, remainingLbs)
          bindString(7, status)
        }
    notifyQueries(-1_169_788_998) { emit ->
      emit("load_mix")
    }
    return result
  }

  /**
   * @return The number of rows updated.
   */
  public fun updateLoadMix(
    mixDate: String,
    assignedFeedDate: String,
    rationId: Long,
    penIds: List<Long>,
    totalTargetLbs: Double,
    totalActualLbs: Double,
    remainingLbs: Double,
    status: String,
    id: Long,
  ): QueryResult<Long> {
    val result = driver.execute(2_140_735_402,
        """UPDATE load_mix SET mixDate = ?, assignedFeedDate = ?, rationId = ?, penIds = ?, totalTargetLbs = ?, totalActualLbs = ?, remainingLbs = ?, status = ? WHERE id = ?""",
        9) {
          bindString(0, mixDate)
          bindString(1, assignedFeedDate)
          bindLong(2, load_mixAdapter.rationIdAdapter.encode(rationId))
          bindString(3, load_mixAdapter.penIdsAdapter.encode(penIds))
          bindDouble(4, totalTargetLbs)
          bindDouble(5, totalActualLbs)
          bindDouble(6, remainingLbs)
          bindString(7, status)
          bindLong(8, load_mixAdapter.idAdapter.encode(id))
        }
    notifyQueries(2_140_735_402) { emit ->
      emit("load_mix")
    }
    return result
  }

  /**
   * @return The number of rows updated.
   */
  public fun insertLoadMixIngredient(
    loadMixId: Long,
    ingredientId: Long,
    targetLbs: Double,
    actualLbs: Double,
  ): QueryResult<Long> {
    val result = driver.execute(-587_866_837, """
        |INSERT OR REPLACE INTO load_mix_ingredient(loadMixId, ingredientId, targetLbs, actualLbs)
        |VALUES (?, ?, ?, ?)
        """.trimMargin(), 4) {
          bindLong(0, load_mix_ingredientAdapter.loadMixIdAdapter.encode(loadMixId))
          bindLong(1, load_mix_ingredientAdapter.ingredientIdAdapter.encode(ingredientId))
          bindDouble(2, targetLbs)
          bindDouble(3, actualLbs)
        }
    notifyQueries(-587_866_837) { emit ->
      emit("load_mix_ingredient")
    }
    return result
  }

  /**
   * @return The number of rows updated.
   */
  public fun insertVetSupply(
    name: String,
    unit: String,
    costPerUnit: Double,
    currentInventory: Double,
    active: Boolean,
  ): QueryResult<Long> {
    val result = driver.execute(-795_554_792, """
        |INSERT OR REPLACE INTO vet_supply(name, unit, costPerUnit, currentInventory, active)
        |VALUES (?, ?, ?, ?, ?)
        """.trimMargin(), 5) {
          bindString(0, name)
          bindString(1, unit)
          bindDouble(2, costPerUnit)
          bindDouble(3, currentInventory)
          bindBoolean(4, active)
        }
    notifyQueries(-795_554_792) { emit ->
      emit("vet_supply")
    }
    return result
  }

  /**
   * @return The number of rows updated.
   */
  public fun reduceVetSupplyInventory(currentInventory: Double, id: Long): QueryResult<Long> {
    val result = driver.execute(-1_970_845_295,
        """UPDATE vet_supply SET currentInventory = currentInventory - ? WHERE id = ?""", 2) {
          bindDouble(0, currentInventory)
          bindLong(1, vet_supplyAdapter.idAdapter.encode(id))
        }
    notifyQueries(-1_970_845_295) { emit ->
      emit("vet_supply")
    }
    return result
  }

  /**
   * @return The number of rows updated.
   */
  public fun insertTreatment(
    date: String,
    lotId: Long,
    supplyId: Long,
    dosePerHead: Double,
    totalUnits: Double,
    notes: String,
  ): QueryResult<Long> {
    val result = driver.execute(-321_783_908, """
        |INSERT OR REPLACE INTO treatment(date, lotId, supplyId, dosePerHead, totalUnits, notes)
        |VALUES (?, ?, ?, ?, ?, ?)
        """.trimMargin(), 6) {
          bindString(0, date)
          bindLong(1, treatmentAdapter.lotIdAdapter.encode(lotId))
          bindLong(2, treatmentAdapter.supplyIdAdapter.encode(supplyId))
          bindDouble(3, dosePerHead)
          bindDouble(4, totalUnits)
          bindString(5, notes)
        }
    notifyQueries(-321_783_908) { emit ->
      emit("treatment")
    }
    return result
  }

  /**
   * @return The number of rows updated.
   */
  public fun insertFeedingRecord(
    feedDate: String,
    penId: Long,
    loadMixId: Long?,
    lbsFed: Double,
    rationId: Long,
  ): QueryResult<Long> {
    val result = driver.execute(1_838_274_585, """
        |INSERT OR REPLACE INTO pen_feeding_record(feedDate, penId, loadMixId, lbsFed, rationId)
        |VALUES (?, ?, ?, ?, ?)
        """.trimMargin(), 5) {
          bindString(0, feedDate)
          bindLong(1, pen_feeding_recordAdapter.penIdAdapter.encode(penId))
          bindLong(2, loadMixId)
          bindDouble(3, lbsFed)
          bindLong(4, pen_feeding_recordAdapter.rationIdAdapter.encode(rationId))
        }
    notifyQueries(1_838_274_585) { emit ->
      emit("pen_feeding_record")
    }
    return result
  }

  /**
   * @return The number of rows updated.
   */
  public fun insertSyncItem(
    operation: String,
    entityType: String,
    payload: String,
    createdAt: Long,
  ): QueryResult<Long> {
    val result = driver.execute(-1_932_701_526, """
        |INSERT INTO sync_queue(operation, entityType, payload, createdAt)
        |VALUES (?, ?, ?, ?)
        """.trimMargin(), 4) {
          bindString(0, operation)
          bindString(1, entityType)
          bindString(2, payload)
          bindLong(3, sync_queueAdapter.createdAtAdapter.encode(createdAt))
        }
    notifyQueries(-1_932_701_526) { emit ->
      emit("sync_queue")
    }
    return result
  }

  /**
   * @return The number of rows updated.
   */
  public fun deleteSyncItem(id: Long): QueryResult<Long> {
    val result = driver.execute(-1_013_841_508, """DELETE FROM sync_queue WHERE id = ?""", 1) {
          bindLong(0, sync_queueAdapter.idAdapter.encode(id))
        }
    notifyQueries(-1_013_841_508) { emit ->
      emit("sync_queue")
    }
    return result
  }

  private inner class GetCustomerByIdQuery<out T : Any>(
    public val id: Long,
    mapper: (SqlCursor) -> T,
  ) : Query<T>(mapper) {
    override fun addListener(listener: Query.Listener) {
      driver.addListener("customer", listener = listener)
    }

    override fun removeListener(listener: Query.Listener) {
      driver.removeListener("customer", listener = listener)
    }

    override fun <R> execute(mapper: (SqlCursor) -> QueryResult<R>): QueryResult<R> =
        driver.executeQuery(-94_444_253,
        """SELECT customer.id, customer.name, customer.contactInfo, customer.yardageRate, customer.notes FROM customer WHERE id = ?""",
        mapper, 1) {
      bindLong(0, customerAdapter.idAdapter.encode(id))
    }

    override fun toString(): String = "FeedlotHeroDatabase.sq:getCustomerById"
  }

  private inner class GetLotByIdQuery<out T : Any>(
    public val id: Long,
    mapper: (SqlCursor) -> T,
  ) : Query<T>(mapper) {
    override fun addListener(listener: Query.Listener) {
      driver.addListener("lot", listener = listener)
    }

    override fun removeListener(listener: Query.Listener) {
      driver.removeListener("lot", listener = listener)
    }

    override fun <R> execute(mapper: (SqlCursor) -> QueryResult<R>): QueryResult<R> =
        driver.executeQuery(-1_387_264_368,
        """SELECT lot.id, lot.customerId, lot.lotNumber, lot.penId, lot.arrivalDate, lot.headCount, lot.estimatedStartWeightLbs, lot.notes FROM lot WHERE id = ?""",
        mapper, 1) {
      bindLong(0, lotAdapter.idAdapter.encode(id))
    }

    override fun toString(): String = "FeedlotHeroDatabase.sq:getLotById"
  }

  private inner class GetLotsForCustomerQuery<out T : Any>(
    public val customerId: Long,
    mapper: (SqlCursor) -> T,
  ) : Query<T>(mapper) {
    override fun addListener(listener: Query.Listener) {
      driver.addListener("lot", listener = listener)
    }

    override fun removeListener(listener: Query.Listener) {
      driver.removeListener("lot", listener = listener)
    }

    override fun <R> execute(mapper: (SqlCursor) -> QueryResult<R>): QueryResult<R> =
        driver.executeQuery(-1_267_056_142,
        """SELECT lot.id, lot.customerId, lot.lotNumber, lot.penId, lot.arrivalDate, lot.headCount, lot.estimatedStartWeightLbs, lot.notes FROM lot WHERE customerId = ?""",
        mapper, 1) {
      bindLong(0, lotAdapter.customerIdAdapter.encode(customerId))
    }

    override fun toString(): String = "FeedlotHeroDatabase.sq:getLotsForCustomer"
  }

  private inner class GetRationByIdQuery<out T : Any>(
    public val id: Long,
    mapper: (SqlCursor) -> T,
  ) : Query<T>(mapper) {
    override fun addListener(listener: Query.Listener) {
      driver.addListener("ration", listener = listener)
    }

    override fun removeListener(listener: Query.Listener) {
      driver.removeListener("ration", listener = listener)
    }

    override fun <R> execute(mapper: (SqlCursor) -> QueryResult<R>): QueryResult<R> =
        driver.executeQuery(832_869_704,
        """SELECT ration.id, ration.name, ration.targetNEG, ration.targetMinCP, ration.ingredients, ration.mixOrder FROM ration WHERE id = ?""",
        mapper, 1) {
      bindLong(0, rationAdapter.idAdapter.encode(id))
    }

    override fun toString(): String = "FeedlotHeroDatabase.sq:getRationById"
  }

  private inner class GetPenByIdQuery<out T : Any>(
    public val id: Long,
    mapper: (SqlCursor) -> T,
  ) : Query<T>(mapper) {
    override fun addListener(listener: Query.Listener) {
      driver.addListener("pen", listener = listener)
    }

    override fun removeListener(listener: Query.Listener) {
      driver.removeListener("pen", listener = listener)
    }

    override fun <R> execute(mapper: (SqlCursor) -> QueryResult<R>): QueryResult<R> =
        driver.executeQuery(1_870_917_720,
        """SELECT pen.id, pen.penNumber, pen.currentRationId FROM pen WHERE id = ?""", mapper, 1) {
      bindLong(0, penAdapter.idAdapter.encode(id))
    }

    override fun toString(): String = "FeedlotHeroDatabase.sq:getPenById"
  }

  private inner class GetFeedPlansForDateQuery<out T : Any>(
    public val feedDate: String,
    mapper: (SqlCursor) -> T,
  ) : Query<T>(mapper) {
    override fun addListener(listener: Query.Listener) {
      driver.addListener("daily_feed_plan", listener = listener)
    }

    override fun removeListener(listener: Query.Listener) {
      driver.removeListener("daily_feed_plan", listener = listener)
    }

    override fun <R> execute(mapper: (SqlCursor) -> QueryResult<R>): QueryResult<R> =
        driver.executeQuery(-245_791_266,
        """SELECT daily_feed_plan.id, daily_feed_plan.feedDate, daily_feed_plan.penId, daily_feed_plan.rationId, daily_feed_plan.plannedAsFedLbs FROM daily_feed_plan WHERE feedDate = ?""",
        mapper, 1) {
      bindString(0, feedDate)
    }

    override fun toString(): String = "FeedlotHeroDatabase.sq:getFeedPlansForDate"
  }

  private inner class GetLoadMixesForDateQuery<out T : Any>(
    public val assignedFeedDate: String,
    mapper: (SqlCursor) -> T,
  ) : Query<T>(mapper) {
    override fun addListener(listener: Query.Listener) {
      driver.addListener("load_mix", listener = listener)
    }

    override fun removeListener(listener: Query.Listener) {
      driver.removeListener("load_mix", listener = listener)
    }

    override fun <R> execute(mapper: (SqlCursor) -> QueryResult<R>): QueryResult<R> =
        driver.executeQuery(474_870_662,
        """SELECT load_mix.id, load_mix.mixDate, load_mix.assignedFeedDate, load_mix.rationId, load_mix.penIds, load_mix.totalTargetLbs, load_mix.totalActualLbs, load_mix.remainingLbs, load_mix.status FROM load_mix WHERE assignedFeedDate = ?""",
        mapper, 1) {
      bindString(0, assignedFeedDate)
    }

    override fun toString(): String = "FeedlotHeroDatabase.sq:getLoadMixesForDate"
  }

  private inner class GetIngredientsForLoadMixQuery<out T : Any>(
    public val loadMixId: Long,
    mapper: (SqlCursor) -> T,
  ) : Query<T>(mapper) {
    override fun addListener(listener: Query.Listener) {
      driver.addListener("load_mix_ingredient", listener = listener)
    }

    override fun removeListener(listener: Query.Listener) {
      driver.removeListener("load_mix_ingredient", listener = listener)
    }

    override fun <R> execute(mapper: (SqlCursor) -> QueryResult<R>): QueryResult<R> =
        driver.executeQuery(859_755_004,
        """SELECT load_mix_ingredient.loadMixId, load_mix_ingredient.ingredientId, load_mix_ingredient.targetLbs, load_mix_ingredient.actualLbs FROM load_mix_ingredient WHERE loadMixId = ?""",
        mapper, 1) {
      bindLong(0, load_mix_ingredientAdapter.loadMixIdAdapter.encode(loadMixId))
    }

    override fun toString(): String = "FeedlotHeroDatabase.sq:getIngredientsForLoadMix"
  }

  private inner class GetFeedingHistoryForPenQuery<out T : Any>(
    public val penId: Long,
    mapper: (SqlCursor) -> T,
  ) : Query<T>(mapper) {
    override fun addListener(listener: Query.Listener) {
      driver.addListener("pen_feeding_record", listener = listener)
    }

    override fun removeListener(listener: Query.Listener) {
      driver.removeListener("pen_feeding_record", listener = listener)
    }

    override fun <R> execute(mapper: (SqlCursor) -> QueryResult<R>): QueryResult<R> =
        driver.executeQuery(-735_039_629,
        """SELECT pen_feeding_record.id, pen_feeding_record.feedDate, pen_feeding_record.penId, pen_feeding_record.loadMixId, pen_feeding_record.lbsFed, pen_feeding_record.rationId FROM pen_feeding_record WHERE penId = ? ORDER BY feedDate DESC""",
        mapper, 1) {
      bindLong(0, pen_feeding_recordAdapter.penIdAdapter.encode(penId))
    }

    override fun toString(): String = "FeedlotHeroDatabase.sq:getFeedingHistoryForPen"
  }
}
