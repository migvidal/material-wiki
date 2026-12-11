package com.migvidal.materialwiki.core.data.storage.db

import androidx.room3.ColumnTypeConverter
import kotlinx.datetime.LocalDate

object Converters {
    @ColumnTypeConverter
    fun fromTimestamp(value: String): LocalDate {
        return LocalDate.parse(input = value)
    }

    @ColumnTypeConverter
    fun dateToTimestamp(localDate: LocalDate):String {
        return localDate.toString()
    }
}