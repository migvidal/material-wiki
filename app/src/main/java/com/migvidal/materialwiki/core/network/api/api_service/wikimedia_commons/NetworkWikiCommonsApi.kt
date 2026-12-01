package com.migvidal.materialwiki.core.network.api.api_service.wikimedia_commons

import com.migvidal.materialwiki.core.network.api.di.WIKIPEDIA_CLIENT
import com.migvidal.materialwiki.core.network.api.di.WIKI_COMMONS_CLIENT
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import javax.inject.Inject
import javax.inject.Named

class NetworkWikiCommonsApi @Inject constructor(@Named(WIKI_COMMONS_CLIENT) private val httpClient: HttpClient) : WikiCommonsApi {
    override suspend fun getImageMetadata(title: String) {
        return httpClient.get("") {
            url.parameters.append(name = "titles", value = title)
        }.body()
    }
}