package com.migvidal.materialwiki.feature.feed

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.migvidal.materialwiki.core.data.network.ConnectionStatus
import com.migvidal.materialwiki.core.ui.model.Selectable
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import javax.inject.Inject

@HiltViewModel
class FeedViewModel @Inject constructor(
    private val feedProvider: FeedProvider,
) : ViewModel() {
    private val connectionStatus = feedProvider.connectionStatus

    private val latestDate = feedProvider.latestDate
    val feedState = combine(
        flow = feedProvider.response,
        flow2 = connectionStatus,
        flow3 = feedProvider.selectedItem,
    ) { response, conStatus, item ->
        val connected = conStatus == ConnectionStatus.GAINED
        FeedState(
            response = response,
            connected = connected,
            selectedItem = item,
            lastUpdatedAt = latestDate.value,
        )
    }

    fun fetchFeed() {
        viewModelScope.launch {
            feedProvider.initializeDate()
            feedProvider.fetchFeed()
        }
    }

    fun observeConnection() {
        viewModelScope.launch {
            connectionStatus.collectLatest {
                if (it == ConnectionStatus.GAINED) fetchFeed()
            }
        }
    }

    fun selectItem(item: Selectable?) = feedProvider.selectItem(item)

    init {
        observeConnection()
        fetchFeed()
    }
}

data class FeedState(
    val response: FeedResponse,
    val connected: Boolean,
    val selectedItem: Selectable? = null,
    val lastUpdatedAt: LocalDate,
)