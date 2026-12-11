package com.migvidal.materialwiki.core.data.network.api.api_service.wikipedia

import com.migvidal.materialwiki.feature.feed.model.ApiFeed
import com.migvidal.materialwiki.feature.article.ApiPage
import com.migvidal.materialwiki.feature.search.SearchModel
import kotlinx.datetime.LocalDate

interface WikipediaApi {
    suspend fun getPageByTitle(title: String): ApiPage
    suspend fun getPageById(pageId: Int): ApiPage
    suspend fun getSearch(term: String): SearchModel
    suspend fun getFeed(forDate: LocalDate): ApiFeed
}