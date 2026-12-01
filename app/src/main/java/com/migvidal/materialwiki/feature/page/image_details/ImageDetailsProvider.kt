package com.migvidal.materialwiki.feature.page.image_details

import com.migvidal.materialwiki.core.network.api.api_service.wikimedia_commons.WikiCommonsApi
import javax.inject.Inject

class ImageDetailsProvider @Inject constructor (private val api: WikiCommonsApi) {
    suspend fun fetch() {
        api.getImageMetadata("quasimodo")
    }
}