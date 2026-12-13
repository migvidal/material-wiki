package com.migvidal.materialwiki.feature.feed

import com.migvidal.materialwiki.core.data.network.ConnectionStatus
import com.migvidal.materialwiki.core.data.network.NetworkManager
import com.migvidal.materialwiki.core.ui.model.RequestStatus
import com.migvidal.materialwiki.core.ui.model.Selectable
import com.migvidal.materialwiki.feature.feed.model.UiFeed
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.datetime.LocalDate
import javax.inject.Inject
import javax.inject.Singleton

@OptIn(ExperimentalCoroutinesApi::class)
@Singleton
class FeedStateProvider @Inject constructor(
    private val feedDataSource: FeedDataSource,
    private val networkManager: NetworkManager,
) {
    private val _selectedItem = MutableStateFlow<Selectable?>(null)

    suspend fun getState() = combine(
        flow = networkManager.status,
        flow2 = feedDataSource.requestStatus,
        flow3 = feedDataSource.feed(),
        flow4 = _selectedItem,
        flow5 = feedDataSource.getDate(),
    ) { conStatus, requestStatus, feed, selectedItem, date ->
        FeedState(
            data = feed,
            connectionStatus = conStatus,
            requestStatus = requestStatus,
            selectedItem = selectedItem,
            lastUpdatedAt = date,
        )
    }

    suspend fun download() = feedDataSource.downloadFeed()

    suspend fun downloadOnEveryReconnect() {
        networkManager.status.collectLatest { status ->
            when (status) {
                ConnectionStatus.GAINED -> download()
                ConnectionStatus.LOSING -> {}
                ConnectionStatus.LOST -> {}
            }
        }
    }

    fun selectItem(item: Selectable?) = _selectedItem.update { item }

}

data class FeedState(
    val data: UiFeed,
    val connectionStatus: ConnectionStatus,
    val requestStatus: RequestStatus,
    val selectedItem: Selectable? = null,
    val lastUpdatedAt: LocalDate,
)