package com.migvidal.materialwiki.feature.article

import com.migvidal.materialwiki.core.data.network.api.api_service.core.Query
import com.migvidal.materialwiki.core.getCanonicalTitleFromUrl
import com.migvidal.materialwiki.core.getImageNameFromUrl
import io.ktor.http.Url
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ApiArticleResponse(
    val `continue`: Continue? = null,
    val query: Query<ApiArticlePage>,
) {
    @Serializable
    data class ApiArticlePage(
        override val pageid: Int? = null,
        override val title: String,
        override val ns: Int,
        override val contentmodel: String,
        override val pagelanguage: String,
        override val canonicalurl: Url? = null,
        override val fullurl: Url?,
        @SerialName("pageprops") val pageProps: PageProps? = null,
        val images: List<ApiImageReference> = emptyList(),
    ) : ApiPage {
        val canonicalTitle = fullurl?.let { getCanonicalTitleFromUrl(it) }
    }

    @Serializable
    data class PageProps(
        @SerialName("page_image_free") val pageImageFree: String? = null,
        @SerialName("wikibase-shortdesc") val wikibaseShortDesc: String? = null,
        @SerialName("wikibase_item") val wikibaseItem: String? = null,
    )

    @Serializable
    data class ApiImageReference(val ns: Int, val title: String)
}