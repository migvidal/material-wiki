package com.migvidal.materialwiki.feature.feed

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.migvidal.materialwiki.core.ui.model.Selectable
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class FeedViewModel @Inject constructor(
    private val feedProvider: FeedStateProvider,
) : ViewModel() {
    suspend fun feedState() = feedProvider.getState()

    suspend fun downloadFeed() = feedProvider.download()

    fun selectItem(item: Selectable?) = feedProvider.selectItem(item)

    init {
        viewModelScope.launch {
            downloadFeed()
            feedProvider.downloadOnEveryReconnect()
        }
    }
}