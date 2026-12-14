package com.migvidal.materialwiki.feature.article

sealed interface ArticleEvent {
    data class ImageClicked(val url: String, val title: String) : ArticleEvent
    data object Refresh : ArticleEvent
}