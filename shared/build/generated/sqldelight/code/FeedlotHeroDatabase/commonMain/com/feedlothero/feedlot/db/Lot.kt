package com.feedlothero.feedlot.db

import app.cash.sqldelight.ColumnAdapter
import kotlin.Double
import kotlin.Long
import kotlin.String

public data class Lot(
  public val id: Long,
  public val customerId: Long,
  public val lotNumber: String,
  public val penId: Long?,
  public val arrivalDate: String,
  public val headCount: Long,
  public val estimatedStartWeightLbs: Double,
  public val notes: String,
) {
  public class Adapter(
    public val idAdapter: ColumnAdapter<Long, Long>,
    public val customerIdAdapter: ColumnAdapter<Long, Long>,
  )
}
