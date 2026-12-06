package com.migvidal.materialwiki.feature.page.image_details

import com.migvidal.materialwiki.core.network.api.api_service.magnus_tools_wiki_commons.MagnusToolsWikiCommonsApi
import com.migvidal.materialwiki.core.ui.model.DataResponse
import com.migvidal.materialwiki.core.ui.model.RequestStatus
import io.ktor.utils.io.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.time.Instant
import javax.inject.Inject

class ImageDetailsProvider @Inject constructor(private val magnus: MagnusToolsWikiCommonsApi) {
    private val _response = MutableStateFlow(ImageDetailsResponse())
    val response = _response.asStateFlow()

    suspend fun fetchByUrl(url: String) {
        val filename = url.split('/').last()
        val withoutJunk = filename.split("?").first()
        fetchByName(withoutJunk)
    }

    suspend fun fetchByName(name: String) {
        _response.update {
            ImageDetailsResponse(status = RequestStatus.Loading)
        }
        runCatching { magnus.getImageInfo(name = name, thumbnailWidth = 120, thumbnailHeight = 120) }
            .onSuccess { handleSuccess(it) }
            .onFailure { handleFailure(it)}
    }

    private fun handleSuccess(imageDetailsModel: MagnusToolsImageDetailsModel) = _response.update {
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
    override val data: MagnusToolsImageDetailsModel? = null,
    override val lastUpdatedAt: Instant = Instant.now(),
    override val status: RequestStatus = RequestStatus.Success,
) : DataResponse<MagnusToolsImageDetailsModel?>