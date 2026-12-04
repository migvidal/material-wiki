package com.migvidal.materialwiki.feature.page.article

sealed interface ArticleEvent {
    data class ImageClicked(val url: String) : ArticleEvent
    data object Refresh : ArticleEvent
}