package com.migvidal.materialwiki.feature.image_details

import com.migvidal.materialwiki.core.data.network.ConnectionStatus
import com.migvidal.materialwiki.core.data.network.NetworkManager
import com.migvidal.materialwiki.core.data.storage.db.daos.ImageFileTuple
import com.migvidal.materialwiki.core.getImageNameFromUrl
import com.migvidal.materialwiki.core.ui.model.RequestStatus
import com.migvidal.materialwiki.feature.feed.model.UiImage
import io.ktor.http.Url
import kotlinx.coroutines.flow.combine
import javax.inject.Inject

class ImageDetailsStateProvider @Inject constructor(
    private val dataSource: ImageDetailsDataSource,
    private val networkManager: NetworkManager,
) {

    fun getState(title: String, originalImage: UiImage?) = combine(
        flow = dataSource.requestStatus,
        flow2 = dataSource.imageDetailsFlow(title),
        flow3 = networkManager.status,
    ) { requestStatus, imageDetails, conStatus ->
        ImageDetailsState(
            data = imageDetails,
            originalImage = originalImage,
            connectionStatus = conStatus,
            requestStatus = requestStatus,
        )
    }

    suspend fun downloadByUrl(url: Url) {
        downloadByName(name = getImageNameFromUrl(url))
    }

    suspend fun downloadByName(name: String) {
        dataSource.downloadImageDetails(name = name)
    }
}

data class ImageDetailsState(
    val originalImage: UiImage?,
    val data: ImageFileTuple?,
    val connectionStatus: ConnectionStatus,
    val requestStatus: RequestStatus,
)