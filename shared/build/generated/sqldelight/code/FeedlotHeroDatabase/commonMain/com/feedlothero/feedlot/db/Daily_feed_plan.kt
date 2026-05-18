package com.feedlothero.feedlot.db

import app.cash.sqldelight.ColumnAdapter
import kotlin.Double
import kotlin.Long
import kotlin.String

public data class Daily_feed_plan(
  public val id: Long,
  public val feedDate: String,
  public val penId: Long,
  public val rationId: Long,
  public val plannedAsFedLbs: Double,
) {
  public class Adapter(
    public val idAdapter: ColumnAdapter<Long, Long>,
    public val penIdAdapter: ColumnAdapter<Long, Long>,
    public val rationIdAdapter: ColumnAdapter<Long, Long>,
  )
}
