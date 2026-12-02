package com.migvidal.materialwiki.core.network.api.api_service.wikimedia_commons

import android.content.Context
import com.migvidal.materialwiki.feature.page.image_details.ImageDetailsModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.serialization.json.Json
import javax.inject.Inject

class FakeOfflineWikiCommonsApi @Inject constructor(
    @param:ApplicationContext private val context: Context,
    private val json: Json,
): WikiCommonsApi{
    override suspend fun getImageMetadata(fileName: String): ImageDetailsModel {
        TODO("Not yet implemented")
    }
}