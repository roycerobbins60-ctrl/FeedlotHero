package com.feedlothero.feedlot.db

import app.cash.sqldelight.ColumnAdapter
import kotlin.Long
import kotlin.String

public data class Sync_queue(
  public val id: Long,
  public val operation: String,
  public val entityType: String,
  public val payload: String,
  public val createdAt: Long,
) {
  public class Adapter(
    public val idAdapter: ColumnAdapter<Long, Long>,
    public val createdAtAdapter: ColumnAdapter<Long, Long>,
  )
}
