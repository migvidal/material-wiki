package com.migvidal.materialwiki.feature.feed

import android.util.Log
import com.migvidal.materialwiki.core.network.api.api_service.wikipedia.WikipediaApi
import com.migvidal.materialwiki.core.network.api.core.ImageDescriptor
import com.migvidal.materialwiki.core.storage.db.ImageEntity
import com.migvidal.materialwiki.core.storage.db.ImagesWrapperEntity
import com.migvidal.materialwiki.core.storage.db.MaterialWikiDatabase
import com.migvidal.materialwiki.core.storage.db.TextEntity
import com.migvidal.materialwiki.core.storage.db.TitleEntity
import com.migvidal.materialwiki.core.storage.files.ImageRepository
import com.migvidal.materialwiki.core.ui.model.DataResponse
import com.migvidal.materialwiki.core.ui.model.RequestStatus
import com.migvidal.materialwiki.core.ui.model.Selectable
import com.migvidal.materialwiki.feature.feed.model.ApiFeed
import com.migvidal.materialwiki.feature.feed.model.Titles
import com.migvidal.materialwiki.feature.feed.model.UiFeed
import com.migvidal.materialwiki.feature.feed.model.toDbEntity
import com.migvidal.materialwiki.feature.feed.model.toDescriptor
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
    private val imageRepository: ImageRepository,
    private val db: MaterialWikiDatabase,
) {
    private val imagesDirUri = imageRepository.imagesDirUri
    private val date: LocalDate
        get() = Clock.System.todayIn(TimeZone.currentSystemDefault())

    private val _status = MutableStateFlow<RequestStatus>(RequestStatus.Success)
    private val dayImageFlow = db.dayImageDao().getByDate(date)
    private val articlesFlow = db.feedArticleDao().getByDate(date)

    val response = combine(
        flow = dayImageFlow, flow2 = articlesFlow, flow3 = _status
    ) { dayImage, articles, status ->
        val uiArticles = articles.mapNotNull { articleTuple ->
            val uiImages = searchForImages(articleTuple.images)
                ?: return@mapNotNull null
            articleTuple.toUiModel(articleImages = uiImages, imagesDirUri = imagesDirUri)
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
        db.clearAllTables()
        imageRepository.deleteAll()
    }

    private suspend fun searchForImages(imgEntity: ImagesWrapperEntity) = imgEntity.id.let {
        db.imagesDao().getById(it)
    }

    private suspend fun cacheFeed(apiFeed: ApiFeed, date: LocalDate) {
        // ImageOfTheDay
        with(apiFeed.image) {
            val img = image.toDescriptor() ?: return@with
            val description = description?.let { cacheTexts(it) }?.first()
            val entity = toDbEntity(
                image = cacheImages(img).first(),
                artist = cacheTexts(artist).first(),
                credit = cacheTexts(credit).first(),
                description = description,
                date = date,
            )
            db.dayImageDao().insert(entity)
        }

        // Featured Article
        with(apiFeed.featuredArticle) {
            val img = originalimage?.toDescriptor() ?: return@with
            val imagesEntity = cacheImagesWrapper(original = img) ?: return@with
            val extractWrapper =
                ApiFeed.ImageOfTheDay.TextWrapper(text = extract, html = extractHtml)
            val entity = toDbEntity(
                images = imagesEntity,
                titles = cacheTitles(titles).first(),
                extract = cacheTexts(extractWrapper).first(),
                isFeatured = true,
                mostRead = null,
                onThisDay = null,
                date = date,
            )
            db.feedArticleDao().insert(entity)
        }
    }


    private suspend fun cacheTexts(vararg textWrappers: ApiFeed.ImageOfTheDay.TextWrapper): List<TextEntity> {
        val entities = textWrappers.map { it.toDbEntity() }
        db.textDao().insert(*entities.toTypedArray())
        return entities
    }

    private suspend fun cacheTitles(vararg apiTitles: Titles): List<TitleEntity> {
        val entities = apiTitles.map { it.toDbEntity() }
        db.titleDao().insert(*entities.toTypedArray())
        return entities
    }

    private suspend fun cacheImages(vararg img: ImageDescriptor): List<ImageEntity> {
        val namesAndImages = img.associateBy { imageRepository.saveImage(it.url) }
        val entities = namesAndImages.mapNotNull { (name, img) ->
            name ?: return@mapNotNull null
            img.toDbEntity(name)
        }
        db.imageDao().insert(*entities.toTypedArray())
        return entities
    }

    private suspend fun cacheImagesWrapper(
        original: ImageDescriptor,
        thumbnail: ImageDescriptor? = null,
    ): ImagesWrapperEntity? {
        val originalEntity = run {
            val originalFileName = imageRepository.saveImage(original.url)
                ?: return null
            original.toDbEntity(originalFileName)
        }
        val thumbEntity = run {
            thumbnail ?: return@run null
            val thumbFileName = imageRepository.saveImage(thumbnail.url)
                ?: return@run null
            thumbnail.toDbEntity(thumbFileName)
        }
        val entities = listOfNotNull(originalEntity, thumbEntity)
        db.imageDao().insert(*entities.toTypedArray())
        val imagesEntity =
            ImagesWrapperEntity(originalId = originalEntity.id, thumbnailId = thumbEntity?.id)
        db.imagesDao().insert(imagesEntity)
        return imagesEntity
    }

    fun selectItem(item: Selectable?) = _selectedItem.update { item }
}

data class FeedResponse(
    override val data: UiFeed? = null,
    override val lastUpdatedAt: Instant = Instant.now(),
    override val status: RequestStatus = RequestStatus.Success,
) : DataResponse<UiFeed?>