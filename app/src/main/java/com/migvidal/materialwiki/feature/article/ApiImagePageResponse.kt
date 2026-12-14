package com.migvidal.materialwiki.feature.article

import com.migvidal.materialwiki.core.data.network.api.api_service.core.ApiImage
import com.migvidal.materialwiki.core.data.network.api.api_service.core.Page
import com.migvidal.materialwiki.core.data.network.api.api_service.core.Query
import kotlinx.serialization.SerialName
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
    sealed interface ApiPage: Page {
        val ns: Int
        val contentmodel: String
        val pagelanguage: String
        val canonicalurl: String?
        val fulllurl: String?
    }

    @Serializable
    data class ApiImagePage(
        override val pageid: Int? = null,
        override val title: String,
        override val ns: Int,
        override val contentmodel: String,
        override val pagelanguage: String,
        override val canonicalurl: String? = null,
        override val fulllurl: String? = null,
    ): ApiPage
}