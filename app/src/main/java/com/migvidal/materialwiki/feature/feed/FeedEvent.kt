package com.migvidal.materialwiki.feature.feed

import com.migvidal.materialwiki.core.network.api.core.ImageDescriptor
import com.migvidal.materialwiki.core.ui.components.MostRead
import com.migvidal.materialwiki.feature.feed.model.Titles
import com.migvidal.materialwiki.feature.feed.model.UiImage
import com.migvidal.materialwiki.feature.feed.model.UiMostReadInfo
import com.migvidal.materialwiki.feature.feed.model.UiTitles

sealed interface FeedEvent {

    sealed interface ClickEvent: FeedEvent
    data class ItemClicked(
        val titles: UiTitles,
        val mainImage: UiImage? = null,
        val mostRead: UiMostReadInfo? = null,
    ) : ClickEvent

    data class ImageClicked(val title:String, val image: UiImage) : ClickEvent

    data object Refresh : FeedEvent
}