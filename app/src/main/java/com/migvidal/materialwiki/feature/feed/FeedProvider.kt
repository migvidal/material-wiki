package com.migvidal.materialwiki.feature.feed

import android.util.Log
import com.migvidal.materialwiki.core.data.data_source.DayImageDataSource
import com.migvidal.materialwiki.core.data.data_source.FeedArticleDataSource
import com.migvidal.materialwiki.core.data.network.api.api_service.wikipedia.WikipediaApi
import com.migvidal.materialwiki.core.data.data_source.ImageDataSource
import com.migvidal.materialwiki.core.data.network.ConnectionStatus
import com.migvidal.materialwiki.core.data.network.NetworkManager
import com.migvidal.materialwiki.core.data.storage.datastore.DataStoreManager
import com.migvidal.materialwiki.core.data.storage.db.DbCallbacks
import com.migvidal.materialwiki.core.data.storage.db.daos.FeedArticleTuple
import com.migvidal.materialwiki.core.data.storage.db.daos.ImagesWrapperTuple
import com.migvidal.materialwiki.core.system.SystemDateProvider
import com.migvidal.materialwiki.core.ui.model.DataResponse
import com.migvidal.materialwiki.core.ui.model.RequestStatus
import com.migvidal.materialwiki.core.ui.model.Selectable
import com.migvidal.materialwiki.feature.feed.model.ApiFeed
import com.migvidal.materialwiki.feature.feed.model.UiFeed
import com.migvidal.materialwiki.feature.feed.model.UiFeedArticle
import com.migvidal.materialwiki.feature.feed.model.UiText
import com.migvidal.materialwiki.feature.feed.model.toUiModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.datetime.LocalDate
import java.net.URI
import java.time.Instant
import javax.inject.Inject
import javax.inject.Singleton

@OptIn(ExperimentalCoroutinesApi::class)
@Singleton
class FeedProvider @Inject constructor(
    private val api: WikipediaApi,
    private val imageDataSource: ImageDataSource,
    private val articleDataSource: FeedArticleDataSource,
    private val dayImageDataSource: DayImageDataSource,
    private val dbCallbacks: DbCallbacks,
    private val dataStoreManager: DataStoreManager,
    private val systemDateProvider: SystemDateProvider,
    networkManager: NetworkManager,
) {

    private val scope = CoroutineScope(Dispatchers.IO)
    private val imagesDirUri = imageDataSource.imagesDirUri
    val connectionStatus = networkManager.status
    val isConnected = connectionStatus.value == ConnectionStatus.GAINED

    val systemDate = systemDateProvider.systemDate

    val latestDate = combine(
        flow = connectionStatus,
        flow2 = dataStoreManager.latestDate,
    ) { status, savedDate ->
        if (status == ConnectionStatus.GAINED || savedDate == null) {
            systemDate
        } else {
            savedDate
        }
    }.stateIn(scope = scope, started = SharingStarted.Eagerly, initialValue = systemDate)

    private val _status = MutableStateFlow<RequestStatus>(RequestStatus.Success)
    private val todayDayImageFlow =
        latestDate.flatMapLatest { dayImageDataSource.getDayImageFlow(it) }
    private val todayArticlesFlow =
        latestDate.flatMapLatest { articleDataSource.getArticlesFlow(it) }
    private val todayAllImages =
        latestDate.flatMapLatest { imageDataSource.getImageWrappers(it) }

    val response = combine(
        flow = _status,
        flow2 = todayArticlesFlow,
        flow3 = todayDayImageFlow,
        flow4 = todayAllImages,
        flow5 = latestDate,
    ) { status, articles, dayImage, allImages, date ->
        val uiArticles = articles.mapNotNull { articleTuple ->
            val imagesId = articleTuple.article.imagesWrapperId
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
            api.getFeed(latestDate.value)
        }.onSuccess { data ->
            clearCache()
            runCatching { cacheFeed(apiFeed = data, date = latestDate.value) }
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
        articleDataSource.cacheFeaturedArticles(date = date, apiFeed.featuredArticle)
        articleDataSource.cacheOnThisDay(date = date, *apiFeed.onThisDay.toTypedArray())
        val mostReadArticles = apiFeed.mostread?.articles.orEmpty()
        articleDataSource.cacheMostRead(date = date, *mostReadArticles.toTypedArray())
        dayImageDataSource.cacheDayImage(image = apiFeed.image, date = date)

    }

    suspend fun initializeDate() {
        if (isConnected) {
            dataStoreManager.updateDate(systemDate)
        }
    }

    fun selectItem(item: Selectable?) = _selectedItem.update { item }
}

data class FeedResponse(
    override val data: UiFeed? = null,
    override val lastUpdatedAt: Instant = Instant.now(),
    override val status: RequestStatus = RequestStatus.Success,
) : DataResponse<UiFeed?>