package com.migvidal.materialwiki.feature.article

import com.migvidal.materialwiki.feature.commons.ImageDataSource
import com.migvidal.materialwiki.core.data.network.api.api_service.core.toDescriptor
import com.migvidal.materialwiki.core.data.network.api.api_service.wikipedia.WikipediaApi
import com.migvidal.materialwiki.core.data.storage.db.ExtendedArticleEntity
import com.migvidal.materialwiki.core.data.storage.db.daos.ExtendedArticleDao
import com.migvidal.materialwiki.core.data.storage.db.daos.ExtendedArticleTuple
import com.migvidal.materialwiki.core.system.SystemDateProvider
import com.migvidal.materialwiki.core.ui.model.RequestStatus
import com.migvidal.materialwiki.core.ui.model.downloadData
import com.migvidal.materialwiki.feature.feed.model.toUiModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ArticleDataSource @Inject constructor(
    private val pageApi: WikipediaApi,
    private val extendedArticleDao: ExtendedArticleDao,
    private val imageDataSource: ImageDataSource,
    private val dateProvider: SystemDateProvider,
) {
    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())
    private val _requestStatus = MutableStateFlow<RequestStatus>(RequestStatus.Success)
    val requestStatus = _requestStatus.asStateFlow()
    fun getArticleFlow(title: String) = extendedArticleDao.getByTitle(title).map {
        it?.toUiModel()
    }

    private suspend fun getDateFlow() = dateProvider.lastDateWithConnection.stateIn(scope)

    suspend fun downloadByTitle(title: String) =
        downloadArticle { pageApi.getArticlePageByTitle(title) }

    suspend fun downloadById(pageId: Int) =
        downloadArticle { pageApi.getArticlePageById(pageId) }

    private suspend fun downloadArticle(method: suspend () -> ApiArticleResponse): ApiArticleResponse.ApiArticlePage? {
        val response = downloadData(
            status = _requestStatus,
            fetchBlock = { method() },
            cacheBlock = cb@{
                val firstPage = it.query.pages.firstOrNull() ?: return@cb null
                clearCache()
                cacheApiArticlePage(
                    canonicalTitle = firstPage.canonicalTitle ?: return@cb null,
                    apiArticlePage = firstPage,
                )
                return@cb firstPage
            }
        )
        return response
    }

    private suspend fun cacheApiArticlePage(
        canonicalTitle: String,
        apiArticlePage: ApiArticleResponse.ApiArticlePage
    ): ExtendedArticleEntity {
        // First, insert the article
        val entity = apiArticlePage.toDbEntity()
        extendedArticleDao.insert(entity)

        // Then, insert the thumbnails owned by the article
        val thumbnails = apiArticlePage.images.mapNotNull { obtainImage(it) }
            .mapNotNull { it.imageinfo.firstOrNull() }
            .mapNotNull { it.thumburls[500] }
            .map { it.toDescriptor(canonicalTitle) }
        imageDataSource.cacheImages(
            date = getDateFlow().value,
            *thumbnails.toTypedArray(),
        )
        return entity

    }

    suspend fun obtainImage(reference: ApiArticleResponse.ApiImageReference): ApiImagePageResponse.ApiImagePage? {
        val response = pageApi.getImagePageByTitle(reference.title)
        val firstPage = response.query.pages.firstOrNull()
        return firstPage
    }

    private fun ExtendedArticleTuple.toUiModel(): UiArticle {
        val imagesDir = imageDataSource.imagesDirUri
        return UiArticle(
            title = article.title,
            summary = article.description ?: "",
            images = images.map { it.toUiModel(imagesDir) })
    }

    private suspend fun clearCache() {
        imageDataSource.deleteImagesWithOwnerArticle()
        extendedArticleDao.deleteAll()
    }
}

private fun ApiArticleResponse.ApiArticlePage.toDbEntity() = ExtendedArticleEntity(
    title = canonicalTitle ?: title,
    description = pageProps?.wikibaseShortDesc,
    wikiBaseItem = pageProps?.wikibaseItem,
    canonicalUrl = canonicalurl,
)

