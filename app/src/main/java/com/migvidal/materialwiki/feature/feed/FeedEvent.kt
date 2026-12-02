package com.migvidal.materialwiki.feature.feed

import com.migvidal.materialwiki.core.network.api.common_model.ImageDescriptor
import com.migvidal.materialwiki.core.ui.components.MostRead

sealed interface FeedEvent {

    sealed interface ClickEvent: FeedEvent
    data class ItemClicked(
        val titles: Titles,
        val mainImage: ImageDescriptor? = null,
        val mostRead: MostRead? = null,
    ) : ClickEvent

    data class ImageClicked(val title:String, val image: ImageDescriptor) : ClickEvent

    data object Refresh : FeedEvent
}