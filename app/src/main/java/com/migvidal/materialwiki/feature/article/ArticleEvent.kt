package com.migvidal.materialwiki.feature.article

import com.migvidal.materialwiki.feature.feed.model.UiImage
import io.ktor.http.Url

sealed interface ArticleEvent {
    data class ImageClicked(val uiImage: UiImage) : ArticleEvent
    data object Refresh : ArticleEvent
}