package com.migvidal.materialwiki.feature.feed

import com.migvidal.materialwiki.core.data.network.api.api_service.wikipedia.WikipediaApi
import com.migvidal.materialwiki.core.system.SystemDateProvider
import com.migvidal.materialwiki.core.ui.model.RequestStatus
import com.migvidal.materialwiki.core.ui.model.downloadData
import com.migvidal.materialwiki.feature.commons.ImageDataSource
import com.migvidal.materialwiki.feature.feed.model.UiFeed
import com.migvidal.materialwiki.feature.feed.model.toUiModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import javax.inject.Inject
import javax.inject.Singleton

@OptIn(ExperimentalCoroutinesApi::class)
@Singleton
class FeedDataSource @Inject constructor(
    private val wikipediaApi: WikipediaApi,
    private val imageDataSource: ImageDataSource,
    private val articleDataSource: FeedArticleDataSource,
    private val dayImageDataSource: DayImageDataSource,
    private val systemDateProvider: SystemDateProvider,
) {
    private val _requestStatus = MutableStateFlow<RequestStatus>(RequestStatus.Success)
    val requestStatus = _requestStatus.asStateFlow()

    suspend fun getDate() = systemDateProvider.getLastDateWithConnection()

    private suspend fun todayDayImageFlow() =
        getDate().flatMapLatest { dayImageDataSource.getDayImageFlow(it) }

    private suspend fun todayArticles() =
        getDate().flatMapLatest { articleDataSource.getArticlesFlow(it) }

    private suspend fun todayAllImages() =
        getDate().flatMapLatest { imageDataSource.getImageWrappers(it) }

    suspend fun feed() = combine(
        flow = getDate(),
        flow2 = todayArticles(),
        flow3 = todayAllImages(),
        flow4 = todayDayImageFlow(),
    ) { date, articleTuples, imageWrapperTuples, dayImageTuple ->
        val imagesDir = imageDataSource.imagesDirUri
        val articles = articleTuples.mapNotNull { articleTuple ->
            val images =
                imageWrapperTuples.find { it.images.id == articleTuple.article.imagesWrapperId }
            articleTuple.toUiModel(
                articleImages = images ?: return@mapNotNull null,
                imagesDirUri = imagesDir,
            )
        }
        UiFeed(date = date, articles = articles, dayImage = dayImageTuple?.toUiModel(imagesDir))
    }

    suspend fun downloadFeed() {
        val date = getDate().value
        downloadData(
            status = _requestStatus,
            fetchBlock = { wikipediaApi.getFeed(date) },
            cacheBlock = {
                dayImageDataSource.cacheDayImage(date = date, image = it.image)
                articleDataSource.cacheFeaturedArticles(date = date, it.featuredArticle)
                articleDataSource.cacheOnThisDay(date = date, *it.onThisDay.toTypedArray())
                val mostRead = it.mostread?.articles.orEmpty().toTypedArray()
                articleDataSource.cacheMostRead(date = date, *mostRead)
            }
        )
    }

}