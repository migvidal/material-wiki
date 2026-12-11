package com.migvidal.materialwiki.feature.feed.model

import kotlinx.datetime.LocalDate

data class UiText(val text: String, val html: String?)

data class UiTitles(
    val canonical: String,
    val display: String?,
)

data class UiImage(
    val width: Int,
    val height: Int,
    val fileLocalUri: String,
)

data class UiImages(
    val original: UiImage,
    val thumbnail: UiImage?,
)

data class UiMostReadInfo(
    val views: Int,
    val rank: Int,
)

data class UiOnThisDayInfo(
    val coordinates: UiCoordinates?,
    val onThisDayText: String,
    val onThisDayYear: Int,
)

data class UiCoordinates(
    val latitude: Double,
    val longitude: Double,
)

data class UiFeedArticle(
    val date: LocalDate,
    val titles: UiTitles,
    val images: UiImages,
    val description: String?,
    val extract: UiText,
    val isFeatured: Boolean,
    val mostReadInfo: UiMostReadInfo?,
    val onThisDayInfo: UiOnThisDayInfo?,
)

data class UiDayImage(
    val date: LocalDate,
    val title: String,
    val image: UiImage?,
    val filePage: String?,
    val artist: UiText,
    val credit: UiText,
    val description: UiText?,
)

data class UiFeed(
    val date: LocalDate,
    val articles: List<UiFeedArticle>,
    val dayImage: UiDayImage?,
)