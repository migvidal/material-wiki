package com.migvidal.materialwiki.feature.image_details

import com.migvidal.materialwiki.feature.feed.model.UiImage

sealed interface ImageDetailsEvent {
    data class ImageClicked(val image: UiImage): ImageDetailsEvent
    data object Refresh: ImageDetailsEvent
}