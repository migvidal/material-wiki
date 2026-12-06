package com.migvidal.materialwiki.feature.page.image_details

import com.migvidal.materialwiki.core.network.api.core.ImageDescriptor

sealed interface ImageDetailsEvent {
    data class ImageClicked(val imageDescriptor: ImageDescriptor): ImageDetailsEvent
    data object Refresh: ImageDetailsEvent
}