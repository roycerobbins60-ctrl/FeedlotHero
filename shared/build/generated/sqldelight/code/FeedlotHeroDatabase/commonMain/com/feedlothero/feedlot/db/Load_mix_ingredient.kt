package com.feedlothero.feedlot.db

import app.cash.sqldelight.ColumnAdapter
import kotlin.Double
import kotlin.Long

public data class Load_mix_ingredient(
  public val loadMixId: Long,
  public val ingredientId: Long,
  public val targetLbs: Double,
  public val actualLbs: Double,
) {
  public class Adapter(
    public val loadMixIdAdapter: ColumnAdapter<Long, Long>,
    public val ingredientIdAdapter: ColumnAdapter<Long, Long>,
  )
}
