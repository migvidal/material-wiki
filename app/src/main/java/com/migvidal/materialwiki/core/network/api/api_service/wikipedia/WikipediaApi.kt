package com.migvidal.materialwiki.core.network.api.api_service.wikipedia

import com.migvidal.materialwiki.feature.feed.model.ApiFeed
import com.migvidal.materialwiki.feature.page.common.PageModel
import com.migvidal.materialwiki.feature.search.SearchModel
import kotlinx.datetime.LocalDate

interface WikipediaApi {
    suspend fun getPageByTitle(title: String): PageModel
    suspend fun getPageById(pageId: Int): PageModel
    suspend fun getSearch(term: String): SearchModel
    suspend fun getFeed(forDate: LocalDate): ApiFeed
}