package com.migvidal.materialwiki.core.ui.model

import android.os.Parcelable
import com.migvidal.materialwiki.core.network.api.common_model.ImageDescriptor
import com.migvidal.materialwiki.core.ui.components.MostRead
import com.migvidal.materialwiki.feature.feed.Titles
import kotlinx.parcelize.Parcelize
import kotlinx.serialization.Serializable


sealed interface Selectable

@Serializable
@Parcelize
sealed interface NavDto : Parcelable, Selectable

@Parcelize
@Serializable
sealed interface PageNavDto : NavDto {
    val mainImage: ImageDescriptor?
    val mostReadInfo: MostRead?
}

@Parcelize
@Serializable
data class TitledPageDto(
    override val mainImage: ImageDescriptor?,
    override val mostReadInfo: MostRead?,
    val titles: Titles,
) : PageNavDto

@Parcelize
@Serializable
data class IddPageDto(
    override val mainImage: ImageDescriptor?,
    override val mostReadInfo: MostRead?,
    val pageId: Int,
) : PageNavDto

@Parcelize
@Serializable
data class ImageDto(
    val title: String,
    val imageDescriptor: ImageDescriptor,
) : NavDto
