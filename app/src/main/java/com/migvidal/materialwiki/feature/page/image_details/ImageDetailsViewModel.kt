package com.migvidal.materialwiki.feature.page.image_details

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.migvidal.materialwiki.core.network.ConnectionStatus
import com.migvidal.materialwiki.core.network.NetworkManager
import com.migvidal.materialwiki.core.network.api.core.ImageDescriptor
import com.migvidal.materialwiki.feature.feed.model.UiImage
import com.migvidal.materialwiki.feature.page.article.ArticleProvider
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@HiltViewModel(assistedFactory = ImageDetailsViewModel.Factory::class)
class ImageDetailsViewModel @AssistedInject constructor(
    private val networkManager: NetworkManager,
    private val imageProvider: ImageDetailsProvider,
    private val articleProvider: ArticleProvider,
    @Assisted private val mainImg: UiImage?,
    @Assisted private val selectedImgUrl: String,
) : ViewModel() {

    private val connectionStatus = networkManager.status
    val state = combine(
        flow = connectionStatus,
        flow2 = articleProvider.images,
        flow3 = imageProvider.response,
    ) { conStatus, images, detailsResponse ->
        val allImages = images + listOfNotNull(mainImg)
        val selectedImg = allImages.find { it.fileLocalUri == selectedImgUrl }
        val connected = conStatus == ConnectionStatus.GAINED
        ImageDetailState(
            connected = connected,
            image = selectedImg,
            detailsResponse = detailsResponse,
        )
    }

    fun fetch() {
        if (connectionStatus.value != ConnectionStatus.GAINED) return
        viewModelScope.launch {
            imageProvider.fetchByUrl(selectedImgUrl)
        }
    }

    init {
        fetch()
    }

    @AssistedFactory
    interface Factory {
        fun create(url: String, mainImg: UiImage?): ImageDetailsViewModel
    }
}

data class ImageDetailState(
    val connected: Boolean = true,
    val image: UiImage? = null,
    val detailsResponse: ImageDetailsResponse = ImageDetailsResponse(),
)