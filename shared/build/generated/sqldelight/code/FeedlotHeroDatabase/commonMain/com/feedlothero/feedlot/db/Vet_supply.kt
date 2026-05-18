package com.feedlothero.feedlot.db

import app.cash.sqldelight.ColumnAdapter
import kotlin.Boolean
import kotlin.Double
import kotlin.Long
import kotlin.String

public data class Vet_supply(
  public val id: Long,
  public val name: String,
  public val unit: String,
  public val costPerUnit: Double,
  public val currentInventory: Double,
  public val active: Boolean,
) {
  public class Adapter(
    public val idAdapter: ColumnAdapter<Long, Long>,
  )
}
