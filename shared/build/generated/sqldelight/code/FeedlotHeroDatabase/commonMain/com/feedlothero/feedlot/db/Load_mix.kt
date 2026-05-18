package com.feedlothero.feedlot.db

import app.cash.sqldelight.ColumnAdapter
import kotlin.Double
import kotlin.Long
import kotlin.String
import kotlin.collections.List

public data class Load_mix(
  public val id: Long,
  public val mixDate: String,
  public val assignedFeedDate: String,
  public val rationId: Long,
  public val penIds: List<Long>,
  public val totalTargetLbs: Double,
  public val totalActualLbs: Double,
  public val remainingLbs: Double,
  public val status: String,
) {
  public class Adapter(
    public val idAdapter: ColumnAdapter<Long, Long>,
    public val rationIdAdapter: ColumnAdapter<Long, Long>,
    public val penIdsAdapter: ColumnAdapter<List<Long>, String>,
  )
}
