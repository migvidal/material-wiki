package com.migvidal.materialwiki.feature.feed

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.migvidal.materialwiki.core.data.network.ConnectionStatus
import com.migvidal.materialwiki.core.data.network.NetworkManager
import com.migvidal.materialwiki.core.ui.model.Selectable
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class FeedViewModel @Inject constructor(
    private val feedProvider: FeedProvider,
    private val networkManager: NetworkManager,
) : ViewModel() {
    private val connectionStatus = networkManager.status
    val feedState = combine(
        flow = feedProvider.response,
        flow2 = connectionStatus,
        flow3 = feedProvider.selectedItem,
    ) { response, conStatus, item ->
        val connected = conStatus == ConnectionStatus.GAINED
        FeedState(response = response, connected = connected, selectedItem = item)
    }

    fun fetchFeed() {
        if (connectionStatus.value == ConnectionStatus.GAINED) {
            viewModelScope.launch { feedProvider.fetchFeed() }
        }
    }

    fun selectItem(item: Selectable?) = feedProvider.selectItem(item)

    init {
        fetchFeed()
    }
}

data class FeedState(
    val response: FeedResponse,
    val connected: Boolean,
    val selectedItem: Selectable? = null,
)