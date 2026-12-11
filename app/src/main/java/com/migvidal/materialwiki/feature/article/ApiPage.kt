package com.migvidal.materialwiki.feature.article

import com.migvidal.materialwiki.core.data.network.api.api_service.core.ApiImage
import com.migvidal.materialwiki.core.data.network.api.api_service.core.Page
import com.migvidal.materialwiki.core.data.network.api.api_service.core.Query
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ApiPage(
    val `continue`: Continue? = null,
    val query: Query<PageWithPropsAndImages>,
) {
    @Serializable
    data class Continue(
        val `continue`: String,
    )

    @Serializable
    data class PageWithPropsAndImages(
        override val title: String,
        override val pageid: Int? = null,
        val ns: Int,
        val pageprops: PageProps? = null,
        @SerialName("canonicalurl") val canonicalUrl: String? = null,
        val images: List<ApiImageReference>? = null,
        @SerialName("imageinfo") val imageInfo: List<ApiImage> = emptyList(),
    ) : Page {

        @Serializable
        data class PageProps(
            @SerialName("page_image_free") val pageImageFree: String? = null,
            @SerialName("wikibase-shortdesc") val wikibaseShortDesc: String? = null,
            @SerialName("wikibase_item") val wikibaseItem: String? = null,
        )

        @Serializable
        data class ApiImageReference(val ns: Int, val title: String)
    }
}