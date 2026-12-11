package com.migvidal.materialwiki.feature.article
import com.migvidal.materialwiki.feature.feed.model.UiImage

data class UiArticle(
    val title: String,
    val summary: String,
    val images: List<UiImage>,
)