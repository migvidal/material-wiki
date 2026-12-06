package com.migvidal.materialwiki.core.network.api.api_service.magnus_tools_wiki_commons

import com.migvidal.materialwiki.feature.page.image_details.MagnusToolsImageDetailsModel

interface MagnusToolsWikiCommonsApi {
    suspend fun getImageInfo(
        name: String,
        thumbnailWidth: Int,
        thumbnailHeight: Int,
    ): MagnusToolsImageDetailsModel
}