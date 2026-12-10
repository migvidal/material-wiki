package com.migvidal.materialwiki.feature.page.article
import com.migvidal.materialwiki.core.network.api.core.ImageDescriptor
import com.migvidal.materialwiki.feature.feed.model.UiImage

data class Article(
    val title: String,
    val summary: String,
    val images: List<UiImage>,
)