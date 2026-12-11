package com.migvidal.materialwiki.feature.feed

import android.util.Log
import com.migvidal.materialwiki.core.data.data_source.DayImageDataSource
import com.migvidal.materialwiki.core.data.data_source.FeedArticleDataSource
import com.migvidal.materialwiki.core.data.network.api.api_service.wikipedia.WikipediaApi
import com.migvidal.materialwiki.core.data.data_source.ImageDataSource
import com.migvidal.materialwiki.core.data.storage.db.DbCallbacks
import com.migvidal.materialwiki.core.ui.model.DataResponse
import com.migvidal.materialwiki.core.ui.model.RequestStatus
import com.migvidal.materialwiki.core.ui.model.Selectable
import com.migvidal.materialwiki.feature.feed.model.ApiFeed
import com.migvidal.materialwiki.feature.feed.model.UiFeed
import com.migvidal.materialwiki.feature.feed.model.toUiModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.todayIn
import java.time.Instant
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.time.Clock

@Singleton
class FeedProvider @Inject constructor(
    private val api: WikipediaApi,
    private val imageDataSource: ImageDataSource,
    private val articleDataSource: FeedArticleDataSource,
    private val dayImageDataSource: DayImageDataSource,
    private val dbCallbacks: DbCallbacks,
) {
    private val imagesDirUri = imageDataSource.imagesDirUri
    private val date: LocalDate
        get() = Clock.System.todayIn(TimeZone.currentSystemDefault())

    private val _status = MutableStateFlow<RequestStatus>(RequestStatus.Success)
    private val todayDayImageFlow = dayImageDataSource.getDayImageFlow(date)
    private val todayArticlesFlow = articleDataSource.getArticlesFlow(date)
    private val todayAllImages = imageDataSource.getImageWrappers(date)

    val response = combine(
        flow = _status,
        flow2 = todayArticlesFlow,
        flow3 = todayDayImageFlow,
        flow4 = todayAllImages,
    ) { status, articles, dayImage, allImages ->
        val uiArticles = articles.mapNotNull { articleTuple ->
            val imagesId = articleTuple.article.imagesId
            val imagesTuple = allImages.find { it.images.id == imagesId } ?: return@mapNotNull null
            articleTuple.toUiModel(articleImages = imagesTuple, imagesDirUri = imagesDirUri)
        }
        val dayImage = dayImage?.toUiModel(imagesDirUri)
        val uiFeed = UiFeed(
            date = date,
            dayImage = dayImage,
            articles = uiArticles
        )
        FeedResponse(data = uiFeed, status = status)
    }

    private val _selectedItem = MutableStateFlow<Selectable?>(null)
    val selectedItem = _selectedItem.asStateFlow()

    suspend fun fetchFeed() {
        _status.update { RequestStatus.Loading }
        runCatching {
            api.getFeed(date)
        }.onSuccess { data ->
            clearCache()
            runCatching { cacheFeed(apiFeed = data, date = date) }
                .onSuccess {
                    _status.update { RequestStatus.Success }
                }
                .onFailure { t -> handleFailure(t) }
        }.onFailure { t -> handleFailure(t) }
    }

    private fun handleFailure(throwable: Throwable) {
        val message = "Error fetching feed"
        Log.e("FeedProvider", message, throwable)
        if (throwable is CancellationException) throw throwable
        _status.update {
            RequestStatus.Failure(throwable = throwable, message = message)
        }
    }

    private suspend fun clearCache() {
        dbCallbacks.clearTables()
        imageDataSource.clearFileCache()
    }

    private suspend fun cacheFeed(apiFeed: ApiFeed, date: LocalDate) {
        articleDataSource.cacheArticle(article = apiFeed.featuredArticle, date = date)
        dayImageDataSource.cacheDayImage(image = apiFeed.image, date = date)
    }


    fun selectItem(item: Selectable?) = _selectedItem.update { item }
}

data class FeedResponse(
    override val data: UiFeed? = null,
    override val lastUpdatedAt: Instant = Instant.now(),
    override val status: RequestStatus = RequestStatus.Success,
) : DataResponse<UiFeed?>