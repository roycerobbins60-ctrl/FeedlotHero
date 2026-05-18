package com.feedlothero.feedlot.db

import app.cash.sqldelight.ColumnAdapter
import com.feedlothero.feedlot.domain.RationIngredient
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

object ColumnAdapters {
    val identityLongAdapter = object : ColumnAdapter<Long, Long> {
        override fun decode(databaseValue: Long): Long = databaseValue
        override fun encode(value: Long): Long = value
    }

    val longListAdapter = object : ColumnAdapter<List<Long>, String> {
        override fun decode(databaseValue: String): List<Long> =
            if (databaseValue.isBlank()) emptyList()
            else databaseValue.split(",").filter { it.isNotBlank() }.map { it.trim().toLong() }

        override fun encode(value: List<Long>): String = value.joinToString(",")
    }

    val rationIngredientsAdapter = object : ColumnAdapter<List<RationIngredient>, String> {
        override fun decode(databaseValue: String): List<RationIngredient> =
            if (databaseValue.isBlank()) emptyList() else Json.decodeFromString(databaseValue)

        override fun encode(value: List<RationIngredient>): String =
            Json.encodeToString(value)
    }

    val booleanAdapter = object : ColumnAdapter<Boolean, Long> {
        override fun decode(databaseValue: Long): Boolean = databaseValue == 1L
        override fun encode(value: Boolean): Long = if (value) 1L else 0L
    }
}
