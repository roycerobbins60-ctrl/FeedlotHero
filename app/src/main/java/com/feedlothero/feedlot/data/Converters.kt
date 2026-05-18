package com.feedlothero.feedlot.data

import androidx.room.TypeConverter
import com.feedlothero.feedlot.domain.*
import kotlinx.datetime.LocalDate
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

class Converters {
    @TypeConverter
    fun fromLocalDate(value: LocalDate?): String? = value?.toString()

    @TypeConverter
    fun toLocalDate(value: String?): LocalDate? = value?.let { LocalDate.parse(it) }

    @TypeConverter
    fun fromLoadMixStatus(value: LoadMixStatus?): String? = value?.name

    @TypeConverter
    fun toLoadMixStatus(value: String?): LoadMixStatus? = value?.let { LoadMixStatus.valueOf(it) }

    @TypeConverter
    fun fromLongList(value: List<Long>?): String? = value?.let { Json.encodeToString(it) }

    @TypeConverter
    fun toLongList(value: String?): List<Long>? = value?.let { Json.decodeFromString(it) }

    @TypeConverter
    fun fromRationIngredientList(value: List<RationIngredient>?): String? = value?.let { Json.encodeToString(it) }

    @TypeConverter
    fun toRationIngredientList(value: String?): List<RationIngredient>? = value?.let { Json.decodeFromString(it) }
}
