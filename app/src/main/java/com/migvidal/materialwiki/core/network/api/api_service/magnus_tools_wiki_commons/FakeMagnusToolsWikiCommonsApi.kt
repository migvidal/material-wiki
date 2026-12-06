package com.migvidal.materialwiki.core.network.api.api_service.magnus_tools_wiki_commons

import android.content.Context
import android.content.res.Resources
import com.migvidal.materialwiki.R
import com.migvidal.materialwiki.core.network.api.core.FAKE_DELAY
import com.migvidal.materialwiki.feature.page.common.PageModel
import com.migvidal.materialwiki.feature.page.image_details.MagnusToolsImageDetailsModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.delay
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.decodeFromStream
import javax.inject.Inject

class FakeMagnusToolsWikiCommonsApi @Inject constructor(
    @param:ApplicationContext private val context: Context,
    private val json: Json,
) : MagnusToolsWikiCommonsApi {
    private val resources: Resources = context.resources

    @OptIn(ExperimentalSerializationApi::class)
    override suspend fun getImageInfo(
        name: String,
        thumbnailWidth: Int,
        thumbnailHeight: Int
    ): MagnusToolsImageDetailsModel {
        val inputStream = resources.openRawResource(R.raw.commons_metadata)
        delay(FAKE_DELAY)
        return json.decodeFromStream<MagnusToolsImageDetailsModel>(inputStream)
    }
}