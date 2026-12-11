package com.migvidal.materialwiki.core.ui.model

import com.migvidal.materialwiki.feature.feed.model.UiImage
import com.migvidal.materialwiki.feature.feed.model.UiMostReadInfo
import com.migvidal.materialwiki.feature.feed.model.UiTitles


sealed interface Selectable

sealed interface NavDto : Selectable

sealed interface PageNavDto : NavDto {
    val mainImage: UiImage?
    val mostReadInfo: UiMostReadInfo?
}


data class TitledPageDto(
    override val mainImage: UiImage?,
    override val mostReadInfo: UiMostReadInfo?,
    val titles: UiTitles,
) : PageNavDto

data class IddPageDto(
    override val mainImage: UiImage?,
    override val mostReadInfo: UiMostReadInfo?,
    val pageId: Int,
) : PageNavDto

data class ImageDto(
    val title: String,
    val image: UiImage?,
) : NavDto
