package com.migvidal.materialwiki.core.network.api.api_service.wikimedia_commons

interface WikiCommonsApi {
    suspend fun getImageMetadata(title: String)
}