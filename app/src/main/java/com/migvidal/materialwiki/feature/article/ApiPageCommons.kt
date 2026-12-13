package com.migvidal.materialwiki.feature.article

import com.migvidal.materialwiki.core.data.network.api.api_service.core.Page
import kotlinx.serialization.Serializable

@Serializable
sealed interface ApiPage: Page {
    val ns: Int
    val contentmodel: String
    val pagelanguage: String
    val canonicalurl: String?
    val fullurl: String?
}

@Serializable
data class Continue(
    val `continue`: String,
)