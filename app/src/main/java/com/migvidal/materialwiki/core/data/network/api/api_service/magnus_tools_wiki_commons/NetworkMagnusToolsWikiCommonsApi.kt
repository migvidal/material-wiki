package com.migvidal.materialwiki.core.data.network.api.api_service.magnus_tools_wiki_commons

import com.migvidal.materialwiki.core.data.network.api.di.MAGNUS_TOOLS_WIKI_COMMONS_CLIENT
import com.migvidal.materialwiki.feature.image_details.ApiMagnusToolsImageDetailsModel
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import javax.inject.Inject
import javax.inject.Named

class NetworkMagnusToolsWikiCommonsApi @Inject constructor(@Named(MAGNUS_TOOLS_WIKI_COMMONS_CLIENT) private val httpClient: HttpClient) :
    MagnusToolsWikiCommonsApi {
    override suspend fun getImageInfo(
        name: String,
        thumbnailWidth: Int,
        thumbnailHeight: Int
    ) = httpClient.get("commonsapi") {
            url.encodedParameters.apply {
                append(name = "image", value = name)
                append(name = "thumbwidth", value = thumbnailWidth.toString())
                append(name = "thumbwheight", value = thumbnailHeight.toString())
            }
        }.body<ApiMagnusToolsImageDetailsModel>()
}