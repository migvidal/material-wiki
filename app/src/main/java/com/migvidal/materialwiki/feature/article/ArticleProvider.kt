package com.migvidal.materialwiki.feature.article

import com.migvidal.materialwiki.core.data.network.api.api_service.wikipedia.WikipediaApi
import com.migvidal.materialwiki.core.ui.model.DataResponse
import com.migvidal.materialwiki.core.ui.model.RequestStatus
import com.migvidal.materialwiki.feature.feed.model.toDescriptor
import io.ktor.utils.io.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.mapNotNull
import kotlinx.coroutines.flow.update
import java.time.Instant
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ArticleProvider @Inject constructor(private val pageApi: WikipediaApi) {
    private val _response = MutableStateFlow(ArticleResponse())
    val response = _response.asStateFlow()
    val images = response.mapNotNull { it.data?.images ?: emptyList() }

    suspend fun fetchByTitle(title: String) {
        fetch { pageApi.getPageByTitle(title) }
    }

    suspend fun fetchById(id: Int) {
        fetch { pageApi.getPageById(id) }
    }

    private suspend fun fetch(method: suspend () -> ApiPage) {
        _response.update { ArticleResponse(status = RequestStatus.Loading) }
        runCatching { method() }
            .onSuccess { handleSuccess(it) }
            .onFailure { handleFailure(it) }
    }

    private suspend fun handleSuccess(apiPage: ApiPage) {
        val page = apiPage.query.pages.firstOrNull()
        if (page == null) {
            _response.update {
                ArticleResponse(status = RequestStatus.Failure())
            }
            return
        }
        val imagesData = page.images?.map { getImage(it) } ?: emptyList()
        val images = imagesData.mapNotNull {
            val img = it.query.pages.firstOrNull()?.imageInfo?.firstOrNull()
                ?: return@mapNotNull null
            img.toDescriptor()
        }

        _response.update {
            ArticleResponse(
                data = UiArticle(
                    title = page.title,
                    summary = page.pageprops?.wikibaseShortDesc ?: "",
                    images = emptyList(),//TODO
                ),
            )
        }
    }

    private suspend fun getImage(imageRef: ApiPage.PageWithPropsAndImages.ApiImageReference) =
        pageApi.getPageByTitle(imageRef.title)

    private fun handleFailure(throwable: Throwable) {
        if (throwable is CancellationException) throw throwable
        _response.update {
            ArticleResponse(
                status = RequestStatus.Failure(
                    message = "Could not load article",
                    throwable = throwable,
                )
            )
        }
    }
}

data class ArticleResponse(
    override val data: UiArticle? = null,
    override val lastUpdatedAt: Instant = Instant.now(),
    override val status: RequestStatus = RequestStatus.Success
) : DataResponse<UiArticle?>