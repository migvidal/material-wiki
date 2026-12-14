package com.migvidal.materialwiki.feature.feed

import android.util.Log
import com.migvidal.materialwiki.core.data.network.ConnectionStatus
import com.migvidal.materialwiki.core.data.network.NetworkManager
import com.migvidal.materialwiki.core.data.network.api.api_service.wikipedia.WikipediaApi
import com.migvidal.materialwiki.core.data.storage.db.DbCallbacks
import com.migvidal.materialwiki.core.system.SystemDateProvider
import com.migvidal.materialwiki.core.ui.model.RequestStatus
import com.migvidal.materialwiki.core.ui.model.downloadData
import com.migvidal.materialwiki.feature.commons.ImageDataSource
import com.migvidal.materialwiki.feature.feed.model.UiFeed
import com.migvidal.materialwiki.feature.feed.model.toUiModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.update
import kotlinx.datetime.LocalDate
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
    private val databaseCallbacks: DbCallbacks,
    private val networkManager: NetworkManager,
) {
    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())
    private val _requestStatus = MutableStateFlow<RequestStatus>(RequestStatus.Success)
    val requestStatus = _requestStatus.asStateFlow()

    val dateFlow = systemDateProvider.lastDateWithConnection
    val todayDayImage = dateFlow.flatMapLatest { dayImageDataSource.getDayImageFlow(it) }
    val todayArticles = dateFlow.flatMapLatest { articleDataSource.getArticlesFlow(it) }
    val todayAllImages = dateFlow.flatMapLatest { imageDataSource.getImages(it) }

    val feed = combine(
        flow = dateFlow,
        flow2 = todayArticles,
        flow3 = todayAllImages,
        flow4 = todayDayImage,
    ) { date, articleTuples, imageEntities, dayImageTuple ->
        val imagesDir = imageDataSource.imagesDirUri
        val articles = articleTuples.map { articleTuple ->
            val image = imageEntities.find { it.title == articleTuple.article.thumbnailTitle }
            articleTuple.toUiModel(
                thumbnail = image,
                imagesDirUri = imagesDir,
            )
        }
        UiFeed(date = date, articles = articles, dayImage = dayImageTuple?.toUiModel(imagesDir))
    }

    suspend fun downloadFeed() {
        if (networkManager.status.value != ConnectionStatus.GAINED) return
        val date = dateFlow.value
        downloadData(
            status = _requestStatus,
            fetchBlock = { wikipediaApi.getFeed(date) },
            cacheBlock = {
                clearAllCache()
                dayImageDataSource.cacheDayImage(date = date, image = it.image)
                articleDataSource.cacheFeaturedArticles(date = date, it.featuredArticle)
                articleDataSource.cacheOnThisDay(date = date, *it.onThisDay.toTypedArray())
                val mostRead = it.mostread?.articles.orEmpty().toTypedArray()
                articleDataSource.cacheMostRead(date = date, *mostRead)
            }
        )
    }

    suspend fun clearAllCache() {
        imageDataSource.clearFileCache()
        databaseCallbacks.clearTables()
    }

}