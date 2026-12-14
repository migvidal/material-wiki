package com.migvidal.materialwiki.core.system

import com.migvidal.materialwiki.core.data.network.ConnectionStatus
import com.migvidal.materialwiki.core.data.network.NetworkManager
import com.migvidal.materialwiki.core.data.storage.datastore.DataStoreManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.plus
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.todayIn
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.time.Clock

private const val DATE_FROM_RAW_FEED_JSON = "2026-07-10"

@Singleton
class SystemDateProvider @Inject constructor(
    private val dataStoreManager: DataStoreManager,
    private val networkManager: NetworkManager,
) {
    private val scope = CoroutineScope(Dispatchers.Default) + SupervisorJob()
    private val systemDate: LocalDate
        get() = if (IS_MOCKED) {
            LocalDate.parse(DATE_FROM_RAW_FEED_JSON)
        } else {
            Clock.System.todayIn(TimeZone.currentSystemDefault())
        }

    val lastDateWithConnection = dataStoreManager.latestSavedDate
        .map { it ?: systemDate }
        .stateIn(
            scope = scope,
            started = SharingStarted.Eagerly,
            initialValue = systemDate,
        )

    private fun observeAndCacheDate() {
        scope.launch {
            networkManager.status.collectLatest { status ->
                when (status) {
                    ConnectionStatus.GAINED -> dataStoreManager.updateDate(systemDate)
                    ConnectionStatus.LOSING -> {}
                    ConnectionStatus.LOST -> {}
                }
            }
        }
    }

    init {
        observeAndCacheDate()
    }
}