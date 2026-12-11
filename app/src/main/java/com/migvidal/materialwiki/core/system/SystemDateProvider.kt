package com.migvidal.materialwiki.core.system

import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.todayIn
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.time.Clock

private const val DATE_FROM_RAW_FEED_JSON = "2026-07-10"

@Singleton
class SystemDateProvider @Inject constructor(){
    val systemDate: LocalDate
        get() = if (IS_MOCKED) {
            LocalDate.parse(DATE_FROM_RAW_FEED_JSON)
        } else {
            Clock.System.todayIn(TimeZone.currentSystemDefault())
        }
}