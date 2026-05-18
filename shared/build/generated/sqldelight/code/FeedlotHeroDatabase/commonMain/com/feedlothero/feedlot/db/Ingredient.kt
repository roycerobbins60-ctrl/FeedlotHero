package com.feedlothero.feedlot.db

import app.cash.sqldelight.ColumnAdapter
import kotlin.Boolean
import kotlin.Double
import kotlin.Long
import kotlin.String

public data class Ingredient(
  public val id: Long,
  public val name: String,
  public val costPerCwt: Double,
  public val negMcalPerCwt: Double,
  public val crudeProteinPct: Double,
  public val ndfPct: Double,
  public val dmPct: Double,
  public val fatPct: Double,
  public val calciumPct: Double,
  public val phosphorusPct: Double,
  public val active: Boolean,
) {
  public class Adapter(
    public val idAdapter: ColumnAdapter<Long, Long>,
  )
}
