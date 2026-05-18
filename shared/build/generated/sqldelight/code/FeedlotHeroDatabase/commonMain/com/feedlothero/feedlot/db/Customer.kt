package com.feedlothero.feedlot.db

import app.cash.sqldelight.ColumnAdapter
import kotlin.Double
import kotlin.Long
import kotlin.String

public data class Customer(
  public val id: Long,
  public val name: String,
  public val contactInfo: String,
  public val yardageRate: Double,
  public val notes: String,
) {
  public class Adapter(
    public val idAdapter: ColumnAdapter<Long, Long>,
  )
}
