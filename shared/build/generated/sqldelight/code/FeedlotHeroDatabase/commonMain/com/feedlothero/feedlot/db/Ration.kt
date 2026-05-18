package com.feedlothero.feedlot.db

import app.cash.sqldelight.ColumnAdapter
import com.feedlothero.feedlot.domain.RationIngredient
import kotlin.Double
import kotlin.Long
import kotlin.String
import kotlin.collections.List

public data class Ration(
  public val id: Long,
  public val name: String,
  public val targetNEG: Double,
  public val targetMinCP: Double,
  public val ingredients: List<RationIngredient>,
  public val mixOrder: List<Long>,
) {
  public class Adapter(
    public val idAdapter: ColumnAdapter<Long, Long>,
    public val ingredientsAdapter: ColumnAdapter<List<RationIngredient>, String>,
    public val mixOrderAdapter: ColumnAdapter<List<Long>, String>,
  )
}
