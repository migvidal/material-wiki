package com.migvidal.materialwiki.feature.image_details

import com.migvidal.materialwiki.core.data.network.api.api_service.magnus_tools_wiki_commons.MagnusToolsWikiCommonsApi
import com.migvidal.materialwiki.core.ui.model.DataResponse
import com.migvidal.materialwiki.core.ui.model.RequestStatus
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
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
        magnus.getImageInfo(name = name, thumbnailWidth = 120, thumbnailHeight = 120)
        ImageDetailsResponse(data = imageDetailsModel)
    }

}

data class ImageDetailsResponse(
    override val data: ApiMagnusToolsImageDetailsModel? = null,
    override val lastUpdatedAt: Instant = Instant.now(),
    override val status: RequestStatus = RequestStatus.Success,
) : DataResponse<ApiMagnusToolsImageDetailsModel?>