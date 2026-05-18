package com.feedlothero.feedlot.db

import app.cash.sqldelight.ColumnAdapter
import kotlin.Double
import kotlin.Long
import kotlin.String

public data class Pen_feeding_record(
  public val id: Long,
  public val feedDate: String,
  public val penId: Long,
  public val loadMixId: Long?,
  public val lbsFed: Double,
  public val rationId: Long,
) {
  public class Adapter(
    public val idAdapter: ColumnAdapter<Long, Long>,
    public val penIdAdapter: ColumnAdapter<Long, Long>,
    public val rationIdAdapter: ColumnAdapter<Long, Long>,
  )
}
