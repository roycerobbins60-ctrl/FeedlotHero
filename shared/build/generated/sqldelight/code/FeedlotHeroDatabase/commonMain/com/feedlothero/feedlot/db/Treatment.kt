package com.feedlothero.feedlot.db

import app.cash.sqldelight.ColumnAdapter
import kotlin.Double
import kotlin.Long
import kotlin.String

public data class Treatment(
  public val id: Long,
  public val date: String,
  public val lotId: Long,
  public val supplyId: Long,
  public val dosePerHead: Double,
  public val totalUnits: Double,
  public val notes: String,
) {
  public class Adapter(
    public val idAdapter: ColumnAdapter<Long, Long>,
    public val lotIdAdapter: ColumnAdapter<Long, Long>,
    public val supplyIdAdapter: ColumnAdapter<Long, Long>,
  )
}
