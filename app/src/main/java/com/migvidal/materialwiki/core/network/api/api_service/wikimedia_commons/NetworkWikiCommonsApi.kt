package com.migvidal.materialwiki.core.network.api.api_service.wikimedia_commons

import com.migvidal.materialwiki.core.network.api.di.WIKIPEDIA_CLIENT
import com.migvidal.materialwiki.core.network.api.di.WIKI_COMMONS_CLIENT
import com.migvidal.materialwiki.feature.page.image_details.ImageDetailsModel
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.http.ParametersBuilder
import io.ktor.http.encodeURLParameter
import javax.inject.Inject
import javax.inject.Named

class NetworkWikiCommonsApi @Inject constructor(@Named(WIKI_COMMONS_CLIENT) private val httpClient: HttpClient) : WikiCommonsApi {
    override suspend fun getImageMetadata(fileName: String) = httpClient.get("") {
        url.encodedParameters = ParametersBuilder().apply {
            append(name = "titles", value = fileName)
        }
    }.body<ImageDetailsModel>()
}