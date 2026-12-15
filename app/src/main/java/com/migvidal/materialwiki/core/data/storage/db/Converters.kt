package com.migvidal.materialwiki.core.data.storage.db

import androidx.room3.ColumnTypeConverter
import io.ktor.http.Url
import kotlinx.datetime.LocalDate
import kotlin.time.Instant

object Converters {
    @ColumnTypeConverter
    fun instantFromTimestamp(value: String) = Instant.parse(value)

    @ColumnTypeConverter
    fun instantToTimestamp(instant: Instant) = instant.toString()

    @ColumnTypeConverter
    fun dateFromTimestamp(value: String) = LocalDate.parse(input = value)

    @ColumnTypeConverter
    fun dateToTimestamp(localDate: LocalDate) = localDate.toString()

    @ColumnTypeConverter
    fun urlFromString(value: String) = Url(value)

    @ColumnTypeConverter
    fun urlToString(url: Url) = url.toString()
}