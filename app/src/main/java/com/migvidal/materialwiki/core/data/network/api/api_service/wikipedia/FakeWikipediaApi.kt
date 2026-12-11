package com.migvidal.materialwiki.core.data.network.api.api_service.wikipedia

import android.content.Context
import android.content.res.Resources
import com.migvidal.materialwiki.R
import com.migvidal.materialwiki.core.data.network.api.api_service.core.FAKE_DELAY
import com.migvidal.materialwiki.feature.feed.model.ApiFeed
import com.migvidal.materialwiki.feature.article.ApiPage
import com.migvidal.materialwiki.feature.search.SearchModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.delay
import kotlinx.datetime.LocalDate
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.decodeFromStream
import javax.inject.Inject

@OptIn(ExperimentalSerializationApi::class)
class FakeWikipediaApi @Inject constructor(@param:ApplicationContext private val context: Context, private val json: Json) :
    WikipediaApi {
    private val resources: Resources = context.resources

    override suspend fun getPageByTitle(title: String): ApiPage {
        val inputStream = resources.openRawResource(R.raw.article)
        delay(FAKE_DELAY)
        return json.decodeFromStream<ApiPage>(inputStream)
    }

    override suspend fun getPageById(pageId: Int): ApiPage {
        val inputStream = resources.openRawResource(R.raw.article)
        delay(FAKE_DELAY)
        return json.decodeFromStream<ApiPage>(inputStream)
    }

    override suspend fun getSearch(term: String): SearchModel {
        val inputStream = resources.openRawResource(R.raw.search)
        delay(FAKE_DELAY)
        return json.decodeFromStream<SearchModel>(inputStream)
    }

    override suspend fun getFeed(forDate: LocalDate): ApiFeed {
        val inputStream = resources.openRawResource(R.raw.feed)
        delay(FAKE_DELAY)
        return json.decodeFromStream<ApiFeed>(inputStream)
    }
}