package com.migvidal.materialwiki.feature.image_details

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.migvidal.materialwiki.feature.feed.model.UiImage
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch

@HiltViewModel(assistedFactory = ImageDetailsViewModel.Factory::class)
class ImageDetailsViewModel @AssistedInject constructor(
    private val imageDetailsProvider: ImageDetailsStateProvider,
    @Assisted private val selectedImgUrl: String,
    @Assisted private val mainImg: UiImage?,
) : ViewModel() {

    fun state(title: String) = imageDetailsProvider.getState(
        title = title,
        originalImage = mainImg,
    )

    fun download() {
        viewModelScope.launch {
            imageDetailsProvider.downloadByUrl(url = selectedImgUrl)
        }
    }

    init {
        download()
    }

    @AssistedFactory
    interface Factory {
        fun create(url: String, mainImg: UiImage?): ImageDetailsViewModel
    }
}