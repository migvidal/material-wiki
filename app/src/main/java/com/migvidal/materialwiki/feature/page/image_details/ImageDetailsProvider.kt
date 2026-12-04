package com.migvidal.materialwiki.feature.page.image_details

import com.migvidal.materialwiki.core.network.api.api_service.wikimedia_commons.WikiCommonsApi
import com.migvidal.materialwiki.core.ui.model.DataResponse
import com.migvidal.materialwiki.core.ui.model.RequestStatus
import com.migvidal.materialwiki.feature.page.article.Article
import com.migvidal.materialwiki.feature.page.article.ArticleResponse
import io.ktor.utils.io.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.time.Instant
import javax.inject.Inject

class ImageDetailsProvider @Inject constructor(private val api: WikiCommonsApi) {
    private val _response = MutableStateFlow(ImageDetailsResponse())
    val response = _response.asStateFlow()

    suspend fun fetchByUrl(url: String) {
        val filename = "File:" + url.split('/').last()
        val withoutJunk = filename.split("?").first()
        fetchByName(withoutJunk)
    }

    suspend fun fetchByName(name: String) {
        _response.update {
            ImageDetailsResponse(status = RequestStatus.Loading)
        }
        runCatching { api.getImageMetadata(name) }
            .onSuccess { handleSuccess(it) }
            .onFailure { handleFailure(it)}
    }

    private fun handleSuccess(imageDetailsModel: ImageDetailsModel) = _response.update {
        ImageDetailsResponse(data = imageDetailsModel)
    }

    private fun handleFailure(throwable: Throwable) = _response.update {
        if (throwable is CancellationException) throw throwable
        ImageDetailsResponse(
            status = RequestStatus.Failure(
                message = "Could not load image info",
                throwable = throwable,
            )
        )
    }

}

data class ImageDetailsResponse(
    override val data: ImageDetailsModel? = null,
    override val lastUpdatedAt: Instant = Instant.now(),
    override val status: RequestStatus = RequestStatus.Success,
) : DataResponse<ImageDetailsModel?>