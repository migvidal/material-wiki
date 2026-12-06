package com.migvidal.materialwiki.feature.page.image_details

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.migvidal.materialwiki.core.network.NetworkManager
import com.migvidal.materialwiki.core.network.api.core.ImageDescriptor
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
    @Assisted private val mainImg: ImageDescriptor?,
    @Assisted private val selectedImgUrl: String,
) : ViewModel() {
    val state = combine(
        flow = networkManager.isConnected,
        flow2 = articleProvider.images,
        flow3 = imageProvider.response,
    ) { connected, images, detailsResponse ->

        val allImages = images + listOfNotNull(mainImg)
        val selectedImg = allImages.find { it.url == selectedImgUrl }
        ImageDetailState(
            connected = connected,
            image = selectedImg,
            detailsResponse = detailsResponse,
        )
    }

    fun fetch() {
        viewModelScope.launch {
            imageProvider.fetchByUrl(selectedImgUrl)
        }
    }

    init {
        fetch()
    }

    @AssistedFactory
    interface Factory {
        fun create(url: String, mainImg: ImageDescriptor?): ImageDetailsViewModel
    }
}

data class ImageDetailState(
    val connected: Boolean = true,
    val image: ImageDescriptor? = null,
    val detailsResponse: ImageDetailsResponse = ImageDetailsResponse(),
)