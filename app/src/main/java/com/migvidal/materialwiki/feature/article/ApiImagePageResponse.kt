package com.migvidal.materialwiki.feature.article

import com.migvidal.materialwiki.core.data.network.api.api_service.core.SourcedApiImage
import com.migvidal.materialwiki.core.data.network.api.api_service.core.Page
import com.migvidal.materialwiki.core.data.network.api.api_service.core.Query
import com.migvidal.materialwiki.core.data.network.api.api_service.core.UrlApiImage
import io.ktor.http.Url
import kotlinx.serialization.Serializable

@Serializable
data class ApiImagePageResponse(
    val `continue`: Continue? = null,
    val query: Query<ApiImagePage>,
) {
    @Serializable
    data class Continue(
        val `continue`: String,
    )

    @Serializable
    data class ApiImagePage(
        override val pageid: Int? = null,
        override val title: String,
        val imagerepository: String,
        val imageinfo: List<ApiImageInfo>,
    ): Page {
        @Serializable
        data class ApiImageInfo(
            val size: Int,
            val width: Int,
            val height: Int,
            val url: Url,
            val descriptionurl: Url,
            val thumburls: Map<Int, UrlApiImage>,
        )
    }
}