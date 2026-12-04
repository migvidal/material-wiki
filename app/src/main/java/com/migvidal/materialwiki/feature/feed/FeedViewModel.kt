package com.migvidal.materialwiki.feature.feed

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.migvidal.materialwiki.core.network.NetworkManager
import com.migvidal.materialwiki.core.ui.model.Selectable
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class FeedViewModel @Inject constructor(
    private val feedProvider: FeedProvider,
    networkManager: NetworkManager,
) : ViewModel() {
    val feedState = combine(
        flow = feedProvider.response,
        flow2 = networkManager.isConnected,
        flow3 = feedProvider.selectedItem,
    ) { response, connected, item ->
        FeedState(response = response, connected = connected, selectedItem = item)
    }

    fun fetchFeed() {
        viewModelScope.launch { feedProvider.fetchFeed() }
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