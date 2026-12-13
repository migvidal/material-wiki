package com.migvidal.materialwiki.core.data.network.api.api_service.wikipedia

import com.migvidal.materialwiki.feature.feed.model.ApiFeed
import com.migvidal.materialwiki.feature.article.ApiArticleResponse
import com.migvidal.materialwiki.feature.article.ApiImagePageResponse
import com.migvidal.materialwiki.feature.search.SearchModel
import kotlinx.datetime.LocalDate

interface WikipediaApi {
    suspend fun getArticlePageByTitle(title: String): ApiArticleResponse
    suspend fun getArticlePageById(pageId: Int): ApiArticleResponse
    suspend fun getImagePageByTitle(title: String): ApiImagePageResponse
    suspend fun getSearch(term: String): SearchModel
    suspend fun getFeed(forDate: LocalDate): ApiFeed
}