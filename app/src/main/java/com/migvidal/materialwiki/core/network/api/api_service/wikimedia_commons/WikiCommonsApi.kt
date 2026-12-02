package com.migvidal.materialwiki.core.network.api.api_service.wikimedia_commons

import com.migvidal.materialwiki.feature.page.image_details.ImageDetailsModel

interface WikiCommonsApi {
    suspend fun getImageMetadata(fileName: String): ImageDetailsModel
}