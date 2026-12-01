package com.migvidal.materialwiki.core.network.api.api_service.wikimedia_commons

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.serialization.json.Json
import javax.inject.Inject

class FakeOfflineWikiCommonsApi @Inject constructor(
    @param:ApplicationContext private val context: Context,
    private val json: Json,
): WikiCommonsApi{
    override suspend fun getImageMetadata(title: String) {

    }

}