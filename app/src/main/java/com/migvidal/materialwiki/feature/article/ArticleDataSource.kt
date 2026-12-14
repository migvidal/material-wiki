package com.migvidal.materialwiki.feature.article

import com.migvidal.materialwiki.feature.commons.ImageDataSource
import com.migvidal.materialwiki.core.data.network.api.api_service.core.ImageDescriptor
import com.migvidal.materialwiki.core.data.network.api.api_service.wikipedia.WikipediaApi
import com.migvidal.materialwiki.core.data.storage.db.DbCallbacks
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
import kotlinx.coroutines.supervisorScope
import kotlinx.datetime.LocalDate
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
                val title = firstPage.title
                clearCache(title)
                cacheApiArticlePage(firstPage)
                return@cb firstPage
            }
        )
        return response
    }

    private suspend fun cacheApiArticlePage(vararg apiArticlePage: ApiArticleResponse.ApiArticlePage): List<ExtendedArticleEntity> {
        val entities = apiArticlePage.map { articlePage ->
            val obtainedImages = articlePage.images.map { obtainImage(it) }
            val title = articlePage.title
            val imageDescriptors = obtainedImages.mapNotNull { it?.toDescriptor(title) }
            imageDataSource.cacheImages(
                date = getDateFlow().value,
                *imageDescriptors.toTypedArray(),
            )
            articlePage.toDbEntity()
        }
        extendedArticleDao.insert(*entities.toTypedArray())
        return entities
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

    private suspend fun clearCache(imageName: String) {
        extendedArticleDao.deleteAll()
        imageDataSource.deleteFileFromCache(imageName)
    }
}

private fun ApiArticleResponse.ApiArticlePage.toDbEntity() = ExtendedArticleEntity(
    title = title,
    description = pageProps?.wikibaseShortDesc,
    wikiBaseItem = pageProps?.wikibaseItem,
    canonicalUrl = canonicalurl,
)


private fun ApiImagePageResponse.ApiImagePage.toDescriptor(ownerArticleTitle: String): ImageDescriptor? {
    val url = canonicalurl ?: fulllurl ?: return null
    return ImageDescriptor(url = url, ownerArticleTitle = ownerArticleTitle)
}

