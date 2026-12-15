package com.migvidal.materialwiki.feature.article

import com.migvidal.materialwiki.core.data.network.api.api_service.core.Page
import io.ktor.http.Url
import kotlinx.serialization.Serializable

@Serializable
sealed interface ApiPage: Page {
    val ns: Int
    val contentmodel: String
    val pagelanguage: String
    val canonicalurl: Url?
    val fullurl: Url?
}

@Serializable
data class Continue(
    val `continue`: String,
)