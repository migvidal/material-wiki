package com.migvidal.materialwiki.core.data.network.api.api_service.magnus_tools_wiki_commons

import com.migvidal.materialwiki.feature.image_details.ApiMagnusToolsImageDetailsModel

interface MagnusToolsWikiCommonsApi {
    suspend fun getImageInfo(
        name: String,
        thumbnailWidth: Int,
        thumbnailHeight: Int,
    ): ApiMagnusToolsImageDetailsModel
}