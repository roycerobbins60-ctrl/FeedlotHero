package com.feedlothero.feedlot.db

import app.cash.sqldelight.ColumnAdapter
import kotlin.Long
import kotlin.String

public data class Pen(
  public val id: Long,
  public val penNumber: String,
  public val currentRationId: Long?,
) {
  public class Adapter(
    public val idAdapter: ColumnAdapter<Long, Long>,
  )
}
